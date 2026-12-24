package com.tiffin.app.data.repository

import com.tiffin.app.data.store.AppStateStore
import com.tiffin.app.domain.model.Entitlement
import com.tiffin.app.domain.model.TrialStartResult
import com.tiffin.app.domain.policy.EntitlementResolver
import com.tiffin.app.domain.repository.EntitlementRepository
import java.time.Clock
import java.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow

internal class DefaultEntitlementRepository(
    private val store: AppStateStore,
    private val clock: Clock,
    private val tickerIntervalMs: Long = 30_000L,
) : EntitlementRepository {

    override val entitlement: Flow<Entitlement> = combine(
        store.trialStartedAt,
        store.paidActivatedAt,
        tickerFlow(),
    ) { trialStartedAt, paidActivatedAt, _ ->
        val resolution = EntitlementResolver.resolve(
            trialStartedAt = trialStartedAt,
            paidActivatedAt = paidActivatedAt,
            now = clock.instant(),
        )
        if (resolution.shouldPersistActivation) {
            val paid = resolution.entitlement as? Entitlement.Paid
            if (paid != null) {
                persistActivation(paid.activatedAt)
            }
        }
        resolution.entitlement
    }.catch {
        emit(Entitlement.Free)
    }.distinctUntilChanged()

    override suspend fun startTrial(): TrialStartResult = try {
        val startedAt = clock.instant()
        val persistedStart = store.startTrialIfAbsent(startedAt)
        TrialStartResult.Success(
            trialStartedAt = persistedStart,
            trialEndsAt = persistedStart.plus(EntitlementResolver.TRIAL_DURATION),
        )
    } catch (exception: CancellationException) {
        throw exception
    } catch (_: Exception) {
        TrialStartResult.Failure
    }

    private suspend fun persistActivation(activatedAt: Instant) {
        try {
            store.markPaid(activatedAt)
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            // The next ticker emission retries the durable conversion.
        }
    }

    private fun tickerFlow(): Flow<Unit> = flow {
        while (true) {
            emit(Unit)
            delay(tickerIntervalMs)
        }
    }
}

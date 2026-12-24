package com.tiffin.app.data.repository

import com.tiffin.app.data.store.AppStateStore
import com.tiffin.app.domain.repository.LaunchRepository
import kotlinx.coroutines.CancellationException

internal class DefaultLaunchRepository(
    private val store: AppStateStore,
) : LaunchRepository {
    override suspend fun recordLaunch(): Int = try {
        store.incrementLaunchCount()
    } catch (exception: CancellationException) {
        throw exception
    } catch (_: Exception) {
        1
    }
}

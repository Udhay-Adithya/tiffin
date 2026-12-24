package com.tiffin.app.ui.paywall

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tiffin.app.analytics.Analytics
import com.tiffin.app.analytics.AnalyticsEvent
import com.tiffin.app.analytics.trackSafely
import com.tiffin.app.di.AppContainer
import com.tiffin.app.domain.model.Entitlement
import com.tiffin.app.domain.model.PaywallTrigger
import com.tiffin.app.domain.model.TrialStartResult
import com.tiffin.app.domain.policy.EntitlementResolver
import com.tiffin.app.domain.policy.NamedDateFormatter
import com.tiffin.app.domain.policy.PaywallCopy
import com.tiffin.app.domain.usecase.ObserveEntitlementUseCase
import com.tiffin.app.domain.usecase.StartTrialUseCase
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PaywallViewModel(
    private val trigger: PaywallTrigger,
    private val kitchenId: String?,
    private val observeEntitlement: ObserveEntitlementUseCase,
    private val startTrial: StartTrialUseCase,
    private val analytics: Analytics,
    private val clock: Clock,
    private val zoneId: ZoneId,
    private val locale: Locale,
) : ViewModel() {

    private val _state = MutableStateFlow<PaywallUiState>(PaywallUiState.Checking)
    val state: StateFlow<PaywallUiState> = _state.asStateFlow()

    private var purchaseJob: Job? = null
    private var paywallShownTracked = false

    init {
        viewModelScope.launch {
            val entitlement = observeEntitlement().first()
            if (entitlement is Entitlement.Free) {
                val offer = buildOffer(reference = Instant.now(clock))
                _state.value = PaywallUiState.Idle(offer)
                trackPaywallShown(offer.previewEndsAt)
            } else {
                _state.value = PaywallUiState.AlreadyEntitled
            }
        }
    }

    fun startTrialPurchase() {
        if (purchaseJob?.isActive == true) return
        val current = _state.value as? PaywallUiState.Idle ?: return

        _state.value = PaywallUiState.Processing(current.offer)
        purchaseJob = viewModelScope.launch {
            when (val result = startTrial()) {
                is TrialStartResult.Success -> {
                    val bindingNamedDate = NamedDateFormatter.format(
                        instant = result.trialEndsAt,
                        zone = zoneId,
                        locale = locale,
                    )
                    analytics.trackSafely(
                        AnalyticsEvent.PurchaseCompleted(
                            trigger = trigger,
                            kitchenId = kitchenId,
                            trialEndsOn = result.trialEndsAt.toString(),
                        ),
                    )
                    _state.value = PaywallUiState.Success(
                        bindingEndsAt = result.trialEndsAt,
                        bindingNamedDate = bindingNamedDate,
                    )
                }

                TrialStartResult.Failure -> _state.value = PaywallUiState.Error
            }
        }
    }

    fun retry() {
        if (_state.value !is PaywallUiState.Error) return
        _state.value = PaywallUiState.Idle(buildOffer(reference = Instant.now(clock)))
    }

    private fun buildOffer(reference: Instant): PaywallUiState.Offer {
        val previewEndsAt = reference.plus(EntitlementResolver.TRIAL_DURATION)
        val namedDate = NamedDateFormatter.format(
            instant = previewEndsAt,
            zone = zoneId,
            locale = locale,
        )
        return PaywallUiState.Offer(
            previewEndsAt = previewEndsAt,
            namedDate = namedDate,
            disclosure = PaywallCopy.disclosure(namedDate),
        )
    }

    private fun trackPaywallShown(previewEndsAt: Instant) {
        if (paywallShownTracked) return
        paywallShownTracked = true
        analytics.trackSafely(
            AnalyticsEvent.PaywallShown(
                trigger = trigger,
                trialEndsOn = previewEndsAt.toString(),
            ),
        )
    }

    companion object {
        fun factory(
            container: AppContainer,
            trigger: PaywallTrigger,
            kitchenId: String?,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                PaywallViewModel(
                    trigger = trigger,
                    kitchenId = kitchenId,
                    observeEntitlement = container.observeEntitlement,
                    startTrial = container.startTrial,
                    analytics = container.analytics,
                    clock = container.clock,
                    zoneId = container.zoneId,
                    locale = container.locale,
                )
            }
        }
    }
}

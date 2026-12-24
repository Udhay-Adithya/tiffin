package com.tiffin.app.ui.startup

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tiffin.app.analytics.Analytics
import com.tiffin.app.analytics.AnalyticsEvent
import com.tiffin.app.analytics.trackSafely
import com.tiffin.app.di.AppContainer
import com.tiffin.app.domain.model.Entitlement
import com.tiffin.app.domain.policy.PaywallPolicy
import com.tiffin.app.domain.usecase.ObserveEntitlementUseCase
import com.tiffin.app.domain.usecase.RecordLaunchUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(
    private val recordLaunch: RecordLaunchUseCase,
    private val observeEntitlement: ObserveEntitlementUseCase,
    private val analytics: Analytics,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow<StartupUiState>(StartupUiState.Loading)
    val state: StateFlow<StartupUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            resolveStartup()
        }
    }

    fun onLaunchPaywallHandled() {
        savedStateHandle[KEY_PAYWALL_PENDING] = false
        _state.update { current ->
            if (current is StartupUiState.Ready) {
                current.copy(openPaywallOnLaunch = false)
            } else {
                current
            }
        }
    }

    private suspend fun resolveStartup() {
        val alreadyRecorded = savedStateHandle[KEY_LAUNCH_RECORDED] ?: false
        if (alreadyRecorded) {
            val entitlement = observeEntitlement().first()
            val pendingPaywall = savedStateHandle[KEY_PAYWALL_PENDING] ?: false
            val openPaywall = pendingPaywall && entitlement is Entitlement.Free
            savedStateHandle[KEY_PAYWALL_PENDING] = openPaywall
            _state.value = StartupUiState.Ready(
                launchNumber = savedStateHandle[KEY_LAUNCH_NUMBER] ?: 0,
                entitlement = entitlement,
                openPaywallOnLaunch = openPaywall,
            )
            return
        }

        val launchNumber = recordLaunch()
        savedStateHandle[KEY_LAUNCH_RECORDED] = true
        savedStateHandle[KEY_LAUNCH_NUMBER] = launchNumber

        val entitlement = observeEntitlement().first()
        analytics.trackSafely(
            AnalyticsEvent.AppOpened(
                launchNumber = launchNumber,
                entitlement = entitlement.key,
            ),
        )

        val openPaywall = PaywallPolicy.shouldShowLaunchPaywall(
            launchNumber = launchNumber,
            entitlement = entitlement,
        )
        savedStateHandle[KEY_PAYWALL_PENDING] = openPaywall
        _state.value = StartupUiState.Ready(
            launchNumber = launchNumber,
            entitlement = entitlement,
            openPaywallOnLaunch = openPaywall,
        )
    }

    companion object {
        private const val KEY_LAUNCH_RECORDED = "launch_recorded"
        private const val KEY_LAUNCH_NUMBER = "launch_number"
        private const val KEY_PAYWALL_PENDING = "open_paywall_pending"

        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                MainViewModel(
                    recordLaunch = container.recordLaunch,
                    observeEntitlement = container.observeEntitlement,
                    analytics = container.analytics,
                    savedStateHandle = createSavedStateHandle(),
                )
            }
        }
    }
}

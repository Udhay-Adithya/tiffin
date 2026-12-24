package com.tiffin.app.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tiffin.app.analytics.Analytics
import com.tiffin.app.analytics.AnalyticsEvent
import com.tiffin.app.analytics.trackSafely
import com.tiffin.app.di.AppContainer
import com.tiffin.app.domain.model.DeliverySlot
import com.tiffin.app.domain.model.Entitlement
import com.tiffin.app.domain.model.Kitchen
import com.tiffin.app.domain.model.KitchenDetailResult
import com.tiffin.app.domain.model.Weekday
import com.tiffin.app.domain.policy.NamedDateFormatter
import com.tiffin.app.domain.usecase.GetKitchenUseCase
import com.tiffin.app.domain.usecase.ObserveDeliverySlotUseCase
import com.tiffin.app.domain.usecase.ObserveEntitlementUseCase
import com.tiffin.app.domain.usecase.SelectDeliverySlotUseCase
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class KitchenDetailViewModel(
    private val kitchenId: String,
    private val getKitchen: GetKitchenUseCase,
    private val observeEntitlement: ObserveEntitlementUseCase,
    private val observeSlot: ObserveDeliverySlotUseCase,
    private val selectSlot: SelectDeliverySlotUseCase,
    private val analytics: Analytics,
    private val clock: Clock,
    private val zoneId: ZoneId,
    private val locale: Locale,
) : ViewModel() {

    private val _state = MutableStateFlow<KitchenDetailUiState>(KitchenDetailUiState.Loading)
    val state: StateFlow<KitchenDetailUiState> = _state.asStateFlow()

    private var detailViewedTracked = false

    init {
        viewModelScope.launch {
            when (val result = getKitchen(kitchenId)) {
                is KitchenDetailResult.Found -> observeContent(result.kitchen)
                KitchenDetailResult.NotFound -> _state.value = KitchenDetailUiState.Error
                is KitchenDetailResult.Failed -> _state.value = KitchenDetailUiState.Error
            }
        }
    }

    fun selectDeliverySlot(slot: DeliverySlot) {
        viewModelScope.launch {
            selectSlot(kitchenId = kitchenId, slot = slot)
        }
    }

    private suspend fun observeContent(kitchen: Kitchen) {
        combine(
            observeEntitlement(),
            observeSlot(kitchenId),
        ) { entitlement, selectedSlot -> entitlement to selectedSlot }
            .catch { _state.value = KitchenDetailUiState.Error }
            .collect { (entitlement, selectedSlot) ->
                val trial = entitlement as? Entitlement.Trial
                val namedPlanDate = trial?.endsAt?.let { endsAt ->
                    NamedDateFormatter.format(instant = endsAt, zone = zoneId, locale = locale)
                }
                _state.value = KitchenDetailUiState.Content(
                    kitchen = kitchen,
                    entitlement = entitlement,
                    namedPlanDate = namedPlanDate,
                    selectedSlot = selectedSlot,
                    today = Weekday.from(LocalDate.now(clock)),
                )
                if (!detailViewedTracked) {
                    detailViewedTracked = true
                    analytics.trackSafely(
                        AnalyticsEvent.KitchenDetailViewed(
                            kitchenId = kitchenId,
                            entitlement = entitlement.key,
                        ),
                    )
                }
            }
    }

    companion object {
        fun factory(
            container: AppContainer,
            kitchenId: String,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                KitchenDetailViewModel(
                    kitchenId = kitchenId,
                    getKitchen = container.getKitchen,
                    observeEntitlement = container.observeEntitlement,
                    observeSlot = container.observeSlot,
                    selectSlot = container.selectSlot,
                    analytics = container.analytics,
                    clock = container.clock,
                    zoneId = container.zoneId,
                    locale = container.locale,
                )
            }
        }
    }
}

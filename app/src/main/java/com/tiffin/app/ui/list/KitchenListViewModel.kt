package com.tiffin.app.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tiffin.app.di.AppContainer
import com.tiffin.app.domain.model.KitchenCatalogResult
import com.tiffin.app.domain.model.LoadScenario
import com.tiffin.app.domain.repository.DebugControls
import com.tiffin.app.domain.usecase.GetKitchensUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class KitchenListViewModel(
    private val getKitchens: GetKitchensUseCase,
    private val debugControls: DebugControls,
) : ViewModel() {

    private val _state = MutableStateFlow<KitchenListUiState>(KitchenListUiState.Loading)
    val state: StateFlow<KitchenListUiState> = _state.asStateFlow()

    val debugScenario: StateFlow<LoadScenario> = debugControls.loadScenario

    private var loadJob: Job? = null

    init {
        load()
    }

    fun retry() {
        load()
    }

    fun setDebugScenario(scenario: LoadScenario) {
        debugControls.setLoadScenario(scenario)
        loadJob?.cancel()
        loadJob = null
        load()
    }

    fun resetOnboarding() {
        viewModelScope.launch {
            debugControls.resetOnboarding()
        }
    }

    private fun load() {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            _state.value = KitchenListUiState.Loading
            _state.value = when (val result = getKitchens()) {
                is KitchenCatalogResult.Loaded -> KitchenListUiState.Content(result.kitchens)
                KitchenCatalogResult.Empty -> KitchenListUiState.Empty
                is KitchenCatalogResult.Failed -> KitchenListUiState.Error
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                KitchenListViewModel(
                    getKitchens = container.getKitchens,
                    debugControls = container.debugControls,
                )
            }
        }
    }
}

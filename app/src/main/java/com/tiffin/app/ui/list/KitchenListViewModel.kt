package com.tiffin.app.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tiffin.app.di.AppContainer
import com.tiffin.app.domain.model.Kitchen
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

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val debugScenario: StateFlow<LoadScenario> = debugControls.loadScenario

    private var allKitchens: List<Kitchen> = emptyList()
    private var loadJob: Job? = null

    init {
        load()
    }

    fun retry() {
        load()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        if (_state.value is KitchenListUiState.Content) {
            _state.value = KitchenListUiState.Content(filterKitchens(allKitchens, query))
        }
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
                is KitchenCatalogResult.Loaded -> {
                    allKitchens = result.kitchens
                    KitchenListUiState.Content(filterKitchens(result.kitchens, _searchQuery.value))
                }

                KitchenCatalogResult.Empty -> {
                    allKitchens = emptyList()
                    KitchenListUiState.Empty
                }

                is KitchenCatalogResult.Failed -> {
                    allKitchens = emptyList()
                    KitchenListUiState.Error
                }
            }
        }
    }

    private fun filterKitchens(kitchens: List<Kitchen>, query: String): List<Kitchen> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return kitchens
        return kitchens.filter { kitchen ->
            kitchen.name.contains(trimmed, ignoreCase = true) ||
                kitchen.cuisine.contains(trimmed, ignoreCase = true) ||
                kitchen.area.contains(trimmed, ignoreCase = true)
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

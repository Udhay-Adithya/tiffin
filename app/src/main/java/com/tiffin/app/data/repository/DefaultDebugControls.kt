package com.tiffin.app.data.repository

import com.tiffin.app.data.store.AppStateStore
import com.tiffin.app.domain.model.LoadScenario
import com.tiffin.app.domain.repository.DebugControls
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class DefaultDebugControls(
    private val store: AppStateStore,
) : DebugControls {
    private val _loadScenario = MutableStateFlow(LoadScenario.NORMAL)
    override val loadScenario: StateFlow<LoadScenario> = _loadScenario.asStateFlow()

    override fun setLoadScenario(scenario: LoadScenario) {
        _loadScenario.value = scenario
    }

    override suspend fun resetOnboarding(): Boolean = try {
        store.clearAll()
        true
    } catch (exception: CancellationException) {
        throw exception
    } catch (_: Exception) {
        false
    }
}

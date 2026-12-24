package com.tiffin.app.domain.repository

import com.tiffin.app.domain.model.LoadScenario
import kotlinx.coroutines.flow.StateFlow

interface DebugControls {
    val loadScenario: StateFlow<LoadScenario>

    fun setLoadScenario(scenario: LoadScenario)

    suspend fun resetOnboarding(): Boolean
}

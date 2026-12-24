package com.tiffin.app.domain.repository

import com.tiffin.app.domain.model.Entitlement
import com.tiffin.app.domain.model.TrialStartResult
import kotlinx.coroutines.flow.Flow

interface EntitlementRepository {
    val entitlement: Flow<Entitlement>

    suspend fun startTrial(): TrialStartResult
}

package com.tiffin.app.domain.usecase

import com.tiffin.app.domain.model.TrialStartResult
import com.tiffin.app.domain.repository.EntitlementRepository

class StartTrialUseCase(
    private val entitlementRepository: EntitlementRepository,
) {
    suspend operator fun invoke(): TrialStartResult = entitlementRepository.startTrial()
}

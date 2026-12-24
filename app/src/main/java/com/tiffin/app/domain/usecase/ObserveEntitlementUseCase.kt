package com.tiffin.app.domain.usecase

import com.tiffin.app.domain.model.Entitlement
import com.tiffin.app.domain.repository.EntitlementRepository
import kotlinx.coroutines.flow.Flow

class ObserveEntitlementUseCase(
    private val entitlementRepository: EntitlementRepository,
) {
    operator fun invoke(): Flow<Entitlement> = entitlementRepository.entitlement
}

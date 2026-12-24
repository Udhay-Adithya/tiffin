package com.tiffin.app.domain.usecase

import com.tiffin.app.domain.repository.LaunchRepository

class RecordLaunchUseCase(
    private val launchRepository: LaunchRepository,
) {
    suspend operator fun invoke(): Int = launchRepository.recordLaunch()
}

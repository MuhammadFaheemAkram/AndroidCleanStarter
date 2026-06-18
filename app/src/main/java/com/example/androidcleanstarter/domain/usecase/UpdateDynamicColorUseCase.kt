package com.example.androidcleanstarter.domain.usecase

import com.example.androidcleanstarter.domain.repository.SettingsRepository
import javax.inject.Inject

class UpdateDynamicColorUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(enabled: Boolean) =
        settingsRepository.updateDynamicColor(enabled)
}

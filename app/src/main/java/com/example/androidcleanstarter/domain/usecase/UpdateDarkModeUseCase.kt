package com.example.androidcleanstarter.domain.usecase

import com.example.androidcleanstarter.domain.repository.SettingsRepository
import javax.inject.Inject

class UpdateDarkModeUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(enabled: Boolean) = settingsRepository.updateDarkMode(enabled)
}

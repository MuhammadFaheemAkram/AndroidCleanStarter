package com.example.androidcleanstarter.domain.usecase

import com.example.androidcleanstarter.domain.model.AppSettings
import com.example.androidcleanstarter.domain.repository.SettingsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveSettingsUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke(): Flow<AppSettings> = settingsRepository.observeSettings()
}

package co.bitfuse.androidcleanstarter.domain.usecase

import co.bitfuse.androidcleanstarter.domain.model.AppSettings
import co.bitfuse.androidcleanstarter.domain.repository.SettingsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveSettingsUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke(): Flow<AppSettings> = settingsRepository.observeSettings()
}

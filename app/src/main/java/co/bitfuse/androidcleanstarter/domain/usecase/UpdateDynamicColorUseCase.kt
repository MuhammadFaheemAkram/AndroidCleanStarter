package co.bitfuse.androidcleanstarter.domain.usecase

import co.bitfuse.androidcleanstarter.domain.repository.SettingsRepository
import javax.inject.Inject

class UpdateDynamicColorUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(enabled: Boolean) =
        settingsRepository.updateDynamicColor(enabled)
}

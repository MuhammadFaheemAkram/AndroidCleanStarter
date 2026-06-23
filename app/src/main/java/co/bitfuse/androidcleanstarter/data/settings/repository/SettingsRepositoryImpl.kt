package co.bitfuse.androidcleanstarter.data.settings.repository

import co.bitfuse.androidcleanstarter.data.settings.local.SettingsPreferencesDataSource
import co.bitfuse.androidcleanstarter.domain.model.AppSettings
import co.bitfuse.androidcleanstarter.domain.repository.SettingsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepositoryImpl @Inject constructor(
    private val preferencesDataSource: SettingsPreferencesDataSource,
) : SettingsRepository {
    override fun observeSettings(): Flow<AppSettings> = preferencesDataSource.preferences
        .map { preferences ->
            AppSettings(
                darkModeEnabled = preferences.darkModeEnabled,
                dynamicColorEnabled = preferences.dynamicColorEnabled,
            )
        }

    override suspend fun updateDarkMode(enabled: Boolean) {
        preferencesDataSource.updateDarkMode(enabled)
    }

    override suspend fun updateDynamicColor(enabled: Boolean) {
        preferencesDataSource.updateDynamicColor(enabled)
    }
}

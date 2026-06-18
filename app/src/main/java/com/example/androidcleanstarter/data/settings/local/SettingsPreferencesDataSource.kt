package com.example.androidcleanstarter.data.settings.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.edit
import com.example.androidcleanstarter.core.datastore.SettingsDataStore
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

interface SettingsPreferencesDataSource {
    val preferences: Flow<SettingsPreferences>

    suspend fun updateDarkMode(enabled: Boolean)

    suspend fun updateDynamicColor(enabled: Boolean)

    suspend fun completeFirstLaunch()
}

class DataStoreSettingsPreferencesDataSource @Inject constructor(
    @param:SettingsDataStore private val dataStore: DataStore<Preferences>,
) : SettingsPreferencesDataSource {
    override val preferences: Flow<SettingsPreferences> = dataStore.data
        .catch { throwable ->
            if (throwable is IOException) emit(emptyPreferences()) else throw throwable
        }
        .map { values ->
            SettingsPreferences(
                darkModeEnabled = values[DARK_MODE_ENABLED] ?: false,
                dynamicColorEnabled = values[DYNAMIC_COLOR_ENABLED] ?: true,
                isFirstLaunch = values[IS_FIRST_LAUNCH] ?: true,
            )
        }

    override suspend fun updateDarkMode(enabled: Boolean) {
        dataStore.edit { it[DARK_MODE_ENABLED] = enabled }
    }

    override suspend fun updateDynamicColor(enabled: Boolean) {
        dataStore.edit { it[DYNAMIC_COLOR_ENABLED] = enabled }
    }

    override suspend fun completeFirstLaunch() {
        dataStore.edit { it[IS_FIRST_LAUNCH] = false }
    }

    private companion object {
        val DARK_MODE_ENABLED = booleanPreferencesKey("dark_mode_enabled")
        val DYNAMIC_COLOR_ENABLED = booleanPreferencesKey("dynamic_color_enabled")
        val IS_FIRST_LAUNCH = booleanPreferencesKey("is_first_launch")
    }
}

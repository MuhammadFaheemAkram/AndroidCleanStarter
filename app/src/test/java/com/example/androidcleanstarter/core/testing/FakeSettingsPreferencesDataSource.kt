package com.example.androidcleanstarter.core.testing

import com.example.androidcleanstarter.data.settings.local.SettingsPreferences
import com.example.androidcleanstarter.data.settings.local.SettingsPreferencesDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSettingsPreferencesDataSource(
    initialPreferences: SettingsPreferences = SettingsPreferences(
        darkModeEnabled = false,
        dynamicColorEnabled = true,
        isFirstLaunch = true,
    ),
) : SettingsPreferencesDataSource {
    private val preferencesFlow = MutableStateFlow(initialPreferences)

    override val preferences: Flow<SettingsPreferences> = preferencesFlow

    override suspend fun updateDarkMode(enabled: Boolean) {
        preferencesFlow.value = preferencesFlow.value.copy(darkModeEnabled = enabled)
    }

    override suspend fun updateDynamicColor(enabled: Boolean) {
        preferencesFlow.value = preferencesFlow.value.copy(dynamicColorEnabled = enabled)
    }

    override suspend fun completeFirstLaunch() {
        preferencesFlow.value = preferencesFlow.value.copy(isFirstLaunch = false)
    }
}

package com.example.androidcleanstarter.data.settings.repository

import com.example.androidcleanstarter.core.testing.FakeSettingsPreferencesDataSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsRepositoryImplTest {
    @Test
    fun updateDarkMode_emitsUpdatedDomainSettings() = runTest {
        val repository = SettingsRepositoryImpl(FakeSettingsPreferencesDataSource())

        repository.updateDarkMode(true)

        val settings = repository.observeSettings().first { it.darkModeEnabled }
        assertTrue(settings.darkModeEnabled)
        assertTrue(settings.dynamicColorEnabled)
    }

    @Test
    fun updateDynamicColor_emitsUpdatedDomainSettings() = runTest {
        val repository = SettingsRepositoryImpl(FakeSettingsPreferencesDataSource())

        repository.updateDynamicColor(false)

        val settings = repository.observeSettings().first { !it.dynamicColorEnabled }
        assertFalse(settings.darkModeEnabled)
        assertFalse(settings.dynamicColorEnabled)
    }
}

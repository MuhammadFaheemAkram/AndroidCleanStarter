package com.example.androidcleanstarter.data.settings.local

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreSettingsPreferencesDataSourceTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun updates_arePersistedAndEmitted() = runTest {
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { File(temporaryFolder.root, "test.preferences_pb") },
        )
        val dataSource = DataStoreSettingsPreferencesDataSource(dataStore)

        val initial = dataSource.preferences.first()
        assertFalse(initial.darkModeEnabled)
        assertTrue(initial.dynamicColorEnabled)
        assertTrue(initial.isFirstLaunch)

        dataSource.updateDarkMode(true)
        dataSource.updateDynamicColor(false)
        dataSource.completeFirstLaunch()

        val updated = dataSource.preferences.first { preferences ->
            preferences.darkModeEnabled &&
                !preferences.dynamicColorEnabled &&
                !preferences.isFirstLaunch
        }
        assertTrue(updated.darkModeEnabled)
        assertFalse(updated.dynamicColorEnabled)
        assertFalse(updated.isFirstLaunch)
    }
}

package com.example.androidcleanstarter.feature.settings

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import com.example.androidcleanstarter.core.designsystem.theme.AndroidCleanStarterTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SettingsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun darkModeToggle_existsAndSendsUpdatedValue() {
        var darkModeEnabled = false
        composeRule.setContent {
            AndroidCleanStarterTheme(dynamicColor = false) {
                SettingsScreen(
                    uiState = SettingsUiState(isLoading = false),
                    contentPadding = PaddingValues(),
                    onDarkModeChange = { darkModeEnabled = it },
                    onDynamicColorChange = {},
                    onClearData = {},
                )
            }
        }

        val darkModeToggle = composeRule.onNode(
            hasText("Dark mode") and hasClickAction(),
        )
        darkModeToggle.assertIsDisplayed()
        darkModeToggle.performClick()
        composeRule.runOnIdle { assertTrue(darkModeEnabled) }
    }
}

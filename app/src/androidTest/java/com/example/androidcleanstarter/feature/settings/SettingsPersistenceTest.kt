package com.example.androidcleanstarter.feature.settings

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import com.example.androidcleanstarter.MainActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SettingsPersistenceTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun darkModeChoice_survivesActivityRecreation() {
        composeRule.onNode(hasText("Settings") and hasClickAction()).performClick()
        waitForDarkModeToggle()
        val expectedAfterToggle = !isDarkModeEnabled()

        darkModeToggle().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            isDarkModeEnabled() == expectedAfterToggle
        }

        composeRule.activityRule.scenario.recreate()

        waitForDarkModeToggle()
        assertEquals(expectedAfterToggle, isDarkModeEnabled())
    }

    private fun darkModeToggle() = composeRule.onNode(
        hasText("Dark mode") and hasClickAction(),
    )

    private fun waitForDarkModeToggle() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodes(hasText("Dark mode") and hasClickAction())
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
    }

    private fun isDarkModeEnabled(): Boolean =
        darkModeToggle().fetchSemanticsNode().config[SemanticsProperties.ToggleableState] ==
            ToggleableState.On
}

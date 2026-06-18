package com.example.androidcleanstarter.feature.tasks

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import com.example.androidcleanstarter.core.designsystem.theme.AndroidCleanStarterTheme
import org.junit.Rule
import org.junit.Test

class TasksScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun emptyState_displaysMessageAndAddAction() {
        composeRule.setContent {
            AndroidCleanStarterTheme(dynamicColor = false) {
                TasksScreen(
                    uiState = TasksUiState(),
                    contentPadding = PaddingValues(),
                    onRefresh = {},
                    onToggleTask = {},
                    onRequestDeleteTask = {},
                    onAddTask = {},
                )
            }
        }

        composeRule.onNodeWithText("No tasks yet").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Add task").assertIsDisplayed()
    }
}

package com.example.androidcleanstarter.feature.addtask

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.androidcleanstarter.core.designsystem.theme.AndroidCleanStarterTheme
import org.junit.Rule
import org.junit.Test

class AddTaskScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun titleValidationError_isDisplayed() {
        composeRule.setContent {
            AndroidCleanStarterTheme(dynamicColor = false) {
                AddTaskScreen(
                    uiState = AddTaskUiState(titleError = "Title is required"),
                    contentPadding = PaddingValues(),
                    onTitleChange = {},
                    onDescriptionChange = {},
                    onSave = {},
                )
            }
        }

        composeRule.onNodeWithText("Title is required").assertIsDisplayed()
        composeRule.onNodeWithText("Save task").assertIsDisplayed()
    }
}

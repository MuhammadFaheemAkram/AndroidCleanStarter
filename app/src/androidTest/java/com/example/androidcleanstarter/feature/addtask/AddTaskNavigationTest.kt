package com.example.androidcleanstarter.feature.addtask

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.androidcleanstarter.MainActivity
import org.junit.Rule
import org.junit.Test

class AddTaskNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun addTask_savesAndNavigatesBackToTasks() {
        val taskTitle = "UI task ${System.nanoTime()}"
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithContentDescription("Add task")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeRule.onNodeWithContentDescription("Add task").performClick()
        composeRule.onNodeWithText("Title").performTextInput(taskTitle)
        composeRule.onNodeWithText("Save task").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText(taskTitle)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithText(taskTitle).assertIsDisplayed()
        composeRule.onAllNodesWithText("Tasks")[0].assertIsDisplayed()
    }
}

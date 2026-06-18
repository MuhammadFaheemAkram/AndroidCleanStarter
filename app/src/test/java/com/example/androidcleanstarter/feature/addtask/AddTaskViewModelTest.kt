package com.example.androidcleanstarter.feature.addtask

import com.example.androidcleanstarter.core.testing.FakeTaskRepository
import com.example.androidcleanstarter.core.testing.MainDispatcherRule
import com.example.androidcleanstarter.domain.usecase.AddTaskUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AddTaskViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun saveWithBlankTitle_exposesTitleValidationError() = runTest {
        val repository = FakeTaskRepository()
        val viewModel = AddTaskViewModel(AddTaskUseCase(repository))

        viewModel.updateTitle("   ")
        viewModel.saveTask()

        assertEquals(TITLE_REQUIRED_MESSAGE, viewModel.uiState.value.titleError)
        assertFalse(viewModel.uiState.value.isSaving)
        assertTrue(repository.addedTasks.isEmpty())
    }

    @Test
    fun successfulSave_emitsNavigateBackEffect() = runTest {
        val repository = FakeTaskRepository()
        val viewModel = AddTaskViewModel(AddTaskUseCase(repository))
        viewModel.updateTitle("New task")
        viewModel.updateDescription("Task details")

        viewModel.saveTask()

        assertEquals(AddTaskEffect.NavigateBack, viewModel.effects.first())
        assertEquals(listOf("New task" to "Task details"), repository.addedTasks)
        assertFalse(viewModel.uiState.value.isSaving)
    }

    @Test
    fun repositoryFailure_emitsSnackbarEffect() = runTest {
        val repository = FakeTaskRepository().apply {
            addError = IllegalStateException("Storage unavailable")
        }
        val viewModel = AddTaskViewModel(AddTaskUseCase(repository))
        viewModel.updateTitle("New task")

        viewModel.saveTask()

        assertEquals(
            AddTaskEffect.ShowSnackbar("Storage unavailable"),
            viewModel.effects.first(),
        )
        assertFalse(viewModel.uiState.value.isSaving)
    }
}

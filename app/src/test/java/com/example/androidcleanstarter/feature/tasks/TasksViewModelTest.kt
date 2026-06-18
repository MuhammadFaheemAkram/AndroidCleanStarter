package com.example.androidcleanstarter.feature.tasks

import com.example.androidcleanstarter.core.testing.FakeTaskRepository
import com.example.androidcleanstarter.core.testing.MainDispatcherRule
import com.example.androidcleanstarter.domain.model.Task
import com.example.androidcleanstarter.domain.usecase.DeleteTaskUseCase
import com.example.androidcleanstarter.domain.usecase.ObserveTasksUseCase
import com.example.androidcleanstarter.domain.usecase.RefreshTasksUseCase
import com.example.androidcleanstarter.domain.usecase.ToggleTaskCompletionUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TasksViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun init_refreshesTasksAndExposesSuccessState() = runTest {
        val repository = FakeTaskRepository().apply {
            refreshedTasks = listOf(task(id = "task-1", title = "Learn StateFlow"))
        }

        val viewModel = viewModel(repository)

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.isRefreshing)
        assertEquals(1, repository.refreshCallCount)
        assertEquals("Learn StateFlow", state.tasks.single().title)
        assertTrue(state.tasks.single().createdDate.isNotBlank())
        assertNull(state.errorMessage)
    }

    @Test
    fun toggleTask_updatesCompletionThroughUseCase() = runTest {
        val repository = FakeTaskRepository().apply {
            refreshedTasks = listOf(task(id = "task-1", isCompleted = false))
        }
        val viewModel = viewModel(repository)

        viewModel.toggleTask("task-1")

        assertEquals(listOf("task-1" to true), repository.completionUpdates)
        assertTrue(viewModel.uiState.value.tasks.single().isCompleted)
    }

    @Test
    fun refreshFailure_exposesErrorState() = runTest {
        val repository = FakeTaskRepository().apply {
            refreshError = IllegalStateException("Network unavailable")
        }

        val viewModel = viewModel(repository)

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.isRefreshing)
        assertEquals("Network unavailable", state.errorMessage)
    }

    private fun viewModel(repository: FakeTaskRepository) = TasksViewModel(
        observeTasksUseCase = ObserveTasksUseCase(repository),
        refreshTasksUseCase = RefreshTasksUseCase(repository),
        toggleTaskCompletionUseCase = ToggleTaskCompletionUseCase(repository),
        deleteTaskUseCase = DeleteTaskUseCase(repository),
    )

    private fun task(
        id: String,
        title: String = "Task",
        isCompleted: Boolean = false,
    ) = Task(
        id = id,
        title = title,
        description = "Description",
        isCompleted = isCompleted,
        createdAt = 1_735_689_600_000L,
    )
}

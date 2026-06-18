package com.example.androidcleanstarter.domain.usecase

import com.example.androidcleanstarter.core.testing.FakeTaskRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ToggleTaskCompletionUseCaseTest {
    private val repository = FakeTaskRepository()
    private val useCase = ToggleTaskCompletionUseCase(repository)

    @Test
    fun incompleteTask_updatesRepositoryToCompleted() = runTest {
        useCase(taskId = "task-1", currentCompletion = false)

        assertEquals(listOf("task-1" to true), repository.completionUpdates)
    }

    @Test
    fun completedTask_updatesRepositoryToIncomplete() = runTest {
        useCase(taskId = "task-1", currentCompletion = true)

        assertEquals(listOf("task-1" to false), repository.completionUpdates)
    }
}

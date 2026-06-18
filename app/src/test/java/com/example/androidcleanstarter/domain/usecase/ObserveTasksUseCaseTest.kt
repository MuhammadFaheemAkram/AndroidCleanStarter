package com.example.androidcleanstarter.domain.usecase

import com.example.androidcleanstarter.core.testing.FakeTaskRepository
import com.example.androidcleanstarter.domain.model.Task
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveTasksUseCaseTest {
    @Test
    fun invoke_emitsTasksFromRepository() = runTest {
        val expected = listOf(
            Task(
                id = "task-1",
                title = "Observe Flow",
                description = "Test the stream boundary",
                isCompleted = false,
                createdAt = 1L,
            ),
        )
        val useCase = ObserveTasksUseCase(FakeTaskRepository(initialTasks = expected))

        assertEquals(expected, useCase().first())
    }
}

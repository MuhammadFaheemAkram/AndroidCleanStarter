package com.example.androidcleanstarter.domain.usecase

import com.example.androidcleanstarter.core.testing.FakeTaskRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AddTaskUseCaseTest {
    @Test
    fun blankTitle_returnsValidationErrorWithoutSaving() = runTest {
        val repository = FakeTaskRepository()
        val useCase = AddTaskUseCase(repository)

        val result = useCase(title = "   ", description = "Description")

        assertEquals(AddTaskResult.EmptyTitle, result)
        assertTrue(repository.addedTasks.isEmpty())
    }

    @Test
    fun validInput_trimsValuesAndSavesTask() = runTest {
        val repository = FakeTaskRepository()
        val useCase = AddTaskUseCase(repository)

        val result = useCase(
            title = "  Learn Compose  ",
            description = "  Build a form  ",
        )

        assertEquals(AddTaskResult.Success, result)
        assertEquals(listOf("Learn Compose" to "Build a form"), repository.addedTasks)
    }
}

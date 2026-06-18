package com.example.androidcleanstarter.domain.usecase

import com.example.androidcleanstarter.core.testing.FakeTaskRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DeleteTaskUseCaseTest {
    @Test
    fun invoke_deletesMatchingTaskFromRepository() = runTest {
        val repository = FakeTaskRepository()
        val useCase = DeleteTaskUseCase(repository)

        useCase("task-1")

        assertEquals(listOf("task-1"), repository.deletedTaskIds)
    }
}

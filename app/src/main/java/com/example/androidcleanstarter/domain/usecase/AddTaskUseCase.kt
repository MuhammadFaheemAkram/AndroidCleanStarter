package com.example.androidcleanstarter.domain.usecase

import com.example.androidcleanstarter.domain.repository.TaskRepository
import javax.inject.Inject

sealed interface AddTaskResult {
    data object Success : AddTaskResult
    data object EmptyTitle : AddTaskResult
}

class AddTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    suspend operator fun invoke(title: String, description: String): AddTaskResult {
        val normalizedTitle = title.trim()
        if (normalizedTitle.isEmpty()) return AddTaskResult.EmptyTitle

        taskRepository.addTask(
            title = normalizedTitle,
            description = description.trim(),
        )
        return AddTaskResult.Success
    }
}

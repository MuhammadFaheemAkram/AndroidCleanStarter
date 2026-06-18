package com.example.androidcleanstarter.domain.usecase

import com.example.androidcleanstarter.domain.repository.TaskRepository
import javax.inject.Inject

class ToggleTaskCompletionUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    suspend operator fun invoke(taskId: String, currentCompletion: Boolean) {
        taskRepository.updateTaskCompletion(
            taskId = taskId,
            isCompleted = !currentCompletion,
        )
    }
}

package com.example.androidcleanstarter.domain.usecase

import com.example.androidcleanstarter.domain.repository.TaskRepository
import javax.inject.Inject

class DeleteTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    suspend operator fun invoke(taskId: String) = taskRepository.deleteTask(taskId)
}

package com.example.androidcleanstarter.domain.usecase

import com.example.androidcleanstarter.domain.repository.TaskRepository
import javax.inject.Inject

class RefreshTasksUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    suspend operator fun invoke() = taskRepository.refreshTasks()
}

package com.example.androidcleanstarter.domain.usecase

import com.example.androidcleanstarter.domain.model.Task
import com.example.androidcleanstarter.domain.repository.TaskRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveTasksUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    operator fun invoke(): Flow<List<Task>> = taskRepository.observeTasks()
}

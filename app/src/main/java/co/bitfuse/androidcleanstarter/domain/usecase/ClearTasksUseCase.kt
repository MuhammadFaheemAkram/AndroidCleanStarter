package co.bitfuse.androidcleanstarter.domain.usecase

import co.bitfuse.androidcleanstarter.domain.repository.TaskRepository
import javax.inject.Inject

class ClearTasksUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    suspend operator fun invoke() = taskRepository.clearTasks()
}

package co.bitfuse.androidcleanstarter.domain.usecase

import co.bitfuse.androidcleanstarter.domain.repository.TaskRepository
import javax.inject.Inject

class DeleteTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    suspend operator fun invoke(taskId: String) = taskRepository.deleteTask(taskId)
}

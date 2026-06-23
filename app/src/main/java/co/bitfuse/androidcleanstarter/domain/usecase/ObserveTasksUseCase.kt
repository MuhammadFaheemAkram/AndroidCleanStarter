package co.bitfuse.androidcleanstarter.domain.usecase

import co.bitfuse.androidcleanstarter.domain.model.Task
import co.bitfuse.androidcleanstarter.domain.repository.TaskRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveTasksUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    operator fun invoke(): Flow<List<Task>> = taskRepository.observeTasks()
}

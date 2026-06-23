package co.bitfuse.androidcleanstarter.data.task.repository

import co.bitfuse.androidcleanstarter.core.common.dispatcher.IoDispatcher
import co.bitfuse.androidcleanstarter.data.task.local.TaskDao
import co.bitfuse.androidcleanstarter.data.task.local.TaskEntity
import co.bitfuse.androidcleanstarter.data.task.mapper.toDomain
import co.bitfuse.androidcleanstarter.data.task.mapper.toEntity
import co.bitfuse.androidcleanstarter.data.task.remote.TaskApiService
import co.bitfuse.androidcleanstarter.domain.model.Task
import co.bitfuse.androidcleanstarter.domain.repository.TaskRepository
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao,
    private val taskApiService: TaskApiService,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : TaskRepository {
    override fun observeTasks(): Flow<List<Task>> = taskDao.observeTasks()
        .map { entities -> entities.map(TaskEntity::toDomain) }
        .flowOn(ioDispatcher)

    override suspend fun refreshTasks() = withContext(ioDispatcher) {
        val remoteTasks = taskApiService.getTasks().map { dto -> dto.toDomain().toEntity() }
        taskDao.insertTasks(remoteTasks)
    }

    override suspend fun addTask(title: String, description: String) = withContext(ioDispatcher) {
        taskDao.insertTask(
            TaskEntity(
                id = UUID.randomUUID().toString(),
                title = title.trim(),
                description = description.trim(),
                isCompleted = false,
                createdAt = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun updateTaskCompletion(taskId: String, isCompleted: Boolean) =
        withContext(ioDispatcher) {
            val task = taskDao.getTaskById(taskId) ?: return@withContext
            taskDao.updateTask(task.copy(isCompleted = isCompleted))
        }

    override suspend fun deleteTask(taskId: String) = withContext(ioDispatcher) {
        taskDao.deleteTask(taskId)
    }

    override suspend fun clearTasks() = withContext(ioDispatcher) {
        taskDao.clearTasks()
    }
}

package com.example.androidcleanstarter.core.testing

import com.example.androidcleanstarter.domain.model.Task
import com.example.androidcleanstarter.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeTaskRepository(
    initialTasks: List<Task> = emptyList(),
) : TaskRepository {
    private val tasksFlow = MutableStateFlow(initialTasks)

    var refreshedTasks: List<Task> = initialTasks
    var refreshError: Throwable? = null
    var addError: Throwable? = null
    var refreshCallCount = 0
        private set
    val completionUpdates = mutableListOf<Pair<String, Boolean>>()
    val deletedTaskIds = mutableListOf<String>()
    val addedTasks = mutableListOf<Pair<String, String>>()
    val currentTasks: List<Task>
        get() = tasksFlow.value

    override fun observeTasks(): Flow<List<Task>> = tasksFlow

    override suspend fun refreshTasks() {
        refreshCallCount += 1
        refreshError?.let { throw it }
        tasksFlow.value = refreshedTasks
    }

    override suspend fun addTask(title: String, description: String) {
        addError?.let { throw it }
        addedTasks += title to description
    }

    override suspend fun updateTaskCompletion(taskId: String, isCompleted: Boolean) {
        completionUpdates += taskId to isCompleted
        tasksFlow.value = tasksFlow.value.map { task ->
            if (task.id == taskId) task.copy(isCompleted = isCompleted) else task
        }
    }

    override suspend fun deleteTask(taskId: String) {
        deletedTaskIds += taskId
        tasksFlow.value = tasksFlow.value.filterNot { it.id == taskId }
    }

    override suspend fun clearTasks() {
        tasksFlow.value = emptyList()
    }
}

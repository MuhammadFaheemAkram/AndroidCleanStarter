package com.example.androidcleanstarter.domain.repository

import com.example.androidcleanstarter.domain.model.Task
import kotlinx.coroutines.flow.Flow

/** Domain contract that hides local and remote data-source details. */
interface TaskRepository {
    fun observeTasks(): Flow<List<Task>>

    suspend fun refreshTasks()

    suspend fun addTask(title: String, description: String)

    suspend fun updateTaskCompletion(taskId: String, isCompleted: Boolean)

    suspend fun deleteTask(taskId: String)

    suspend fun clearTasks()
}

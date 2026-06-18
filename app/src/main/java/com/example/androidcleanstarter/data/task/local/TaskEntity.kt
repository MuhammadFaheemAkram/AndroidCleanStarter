package com.example.androidcleanstarter.data.task.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** SQLite-shaped task model owned by the local data source. */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val createdAt: Long,
)

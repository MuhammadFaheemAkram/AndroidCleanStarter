package com.example.androidcleanstarter.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.androidcleanstarter.data.task.local.TaskDao
import com.example.androidcleanstarter.data.task.local.TaskEntity

@Database(
    entities = [TaskEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
}

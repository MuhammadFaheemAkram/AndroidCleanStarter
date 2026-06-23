package co.bitfuse.androidcleanstarter.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import co.bitfuse.androidcleanstarter.data.task.local.TaskDao
import co.bitfuse.androidcleanstarter.data.task.local.TaskEntity

@Database(
    entities = [TaskEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
}

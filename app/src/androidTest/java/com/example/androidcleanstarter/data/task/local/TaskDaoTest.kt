package com.example.androidcleanstarter.data.task.local

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.androidcleanstarter.core.database.AppDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskDaoTest {
    private lateinit var database: AppDatabase
    private lateinit var taskDao: TaskDao

    @Before
    fun createDatabase() {
        val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        taskDao = database.taskDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun insertTask_observeTasksReturnsInsertedTask() = runBlocking {
        val task = task(id = "one", createdAt = 100L)

        taskDao.insertTask(task)

        assertEquals(listOf(task), taskDao.observeTasks().first())
    }

    @Test
    fun updateTask_changesCompletionState() = runBlocking {
        val task = task(id = "one", isCompleted = false)
        taskDao.insertTask(task)

        taskDao.updateTask(task.copy(isCompleted = true))

        assertTrue(taskDao.getTaskById("one")?.isCompleted == true)
    }

    @Test
    fun deleteTask_removesOnlyMatchingTask() = runBlocking {
        taskDao.insertTasks(listOf(task(id = "one"), task(id = "two")))

        taskDao.deleteTask("one")

        val remaining = taskDao.observeTasks().first()
        assertEquals(listOf("two"), remaining.map(TaskEntity::id))
        assertFalse(remaining.any { it.id == "one" })
    }

    @Test
    fun clearTasks_removesEveryTask() = runBlocking {
        taskDao.insertTasks(listOf(task(id = "one"), task(id = "two")))

        taskDao.clearTasks()

        assertTrue(taskDao.observeTasks().first().isEmpty())
    }

    private fun task(
        id: String,
        isCompleted: Boolean = false,
        createdAt: Long = 1L,
    ) = TaskEntity(
        id = id,
        title = "Task $id",
        description = "Description $id",
        isCompleted = isCompleted,
        createdAt = createdAt,
    )
}

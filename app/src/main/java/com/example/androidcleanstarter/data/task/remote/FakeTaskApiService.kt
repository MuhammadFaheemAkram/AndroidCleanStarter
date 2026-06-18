package com.example.androidcleanstarter.data.task.remote

import kotlinx.coroutines.delay
import javax.inject.Inject

private const val SHOULD_THROW_ERROR = false

class FakeTaskApiService @Inject constructor() : TaskApiService {
    override suspend fun getTasks(): List<TaskDto> {
        delay(800)
        if (SHOULD_THROW_ERROR) {
            error("Simulated network error")
        }
        return DemoTaskData.tasks
    }
}

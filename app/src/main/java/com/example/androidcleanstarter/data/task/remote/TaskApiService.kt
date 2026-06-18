package com.example.androidcleanstarter.data.task.remote

/** Retrofit-style boundary kept independent from the fake implementation. */
interface TaskApiService {
    suspend fun getTasks(): List<TaskDto>
}

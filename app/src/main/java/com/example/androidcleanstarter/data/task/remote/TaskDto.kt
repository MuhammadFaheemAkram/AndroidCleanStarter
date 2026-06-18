package com.example.androidcleanstarter.data.task.remote

/** Network-shaped task model. A real Retrofit service can deserialize into this type. */
data class TaskDto(
    val id: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val createdAt: Long,
)

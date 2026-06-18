package com.example.androidcleanstarter.domain.model

/** Framework-free task model used by business and presentation layers. */
data class Task(
    val id: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val createdAt: Long,
)

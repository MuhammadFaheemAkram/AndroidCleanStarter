package com.example.androidcleanstarter.data.task.mapper

import com.example.androidcleanstarter.data.task.local.TaskEntity
import com.example.androidcleanstarter.data.task.remote.TaskDto
import com.example.androidcleanstarter.domain.model.Task

fun TaskDto.toDomain(): Task = Task(
    id = id,
    title = title,
    description = description,
    isCompleted = isCompleted,
    createdAt = createdAt,
)

fun TaskEntity.toDomain(): Task = Task(
    id = id,
    title = title,
    description = description,
    isCompleted = isCompleted,
    createdAt = createdAt,
)

fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id,
    title = title,
    description = description,
    isCompleted = isCompleted,
    createdAt = createdAt,
)

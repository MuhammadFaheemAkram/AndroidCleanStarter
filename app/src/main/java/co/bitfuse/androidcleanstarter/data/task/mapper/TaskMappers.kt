package co.bitfuse.androidcleanstarter.data.task.mapper

import co.bitfuse.androidcleanstarter.data.task.local.TaskEntity
import co.bitfuse.androidcleanstarter.data.task.remote.TaskDto
import co.bitfuse.androidcleanstarter.domain.model.Task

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

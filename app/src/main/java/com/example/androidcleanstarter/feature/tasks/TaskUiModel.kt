package com.example.androidcleanstarter.feature.tasks

import com.example.androidcleanstarter.domain.model.Task
import java.text.DateFormat
import java.util.Date

data class TaskUiModel(
    val id: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val createdDate: String,
)

internal fun Task.toUiModel(): TaskUiModel = TaskUiModel(
    id = id,
    title = title,
    description = description,
    isCompleted = isCompleted,
    createdDate = DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(createdAt)),
)

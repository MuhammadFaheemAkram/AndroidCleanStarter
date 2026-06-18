package com.example.androidcleanstarter.feature.tasks

data class TasksUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val tasks: List<TaskUiModel> = emptyList(),
    val errorMessage: String? = null,
)

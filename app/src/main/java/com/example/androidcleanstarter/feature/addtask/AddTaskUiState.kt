package com.example.androidcleanstarter.feature.addtask

data class AddTaskUiState(
    val title: String = "",
    val description: String = "",
    val titleError: String? = null,
    val isSaving: Boolean = false,
)

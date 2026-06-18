package com.example.androidcleanstarter.feature.addtask

sealed interface AddTaskEffect {
    data object NavigateBack : AddTaskEffect
    data class ShowSnackbar(val message: String) : AddTaskEffect
}

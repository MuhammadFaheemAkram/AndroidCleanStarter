package com.example.androidcleanstarter.feature.settings

sealed interface SettingsEffect {
    data class ShowSnackbar(val message: String) : SettingsEffect
}

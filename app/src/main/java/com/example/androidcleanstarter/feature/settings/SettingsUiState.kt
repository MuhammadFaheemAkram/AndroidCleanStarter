package com.example.androidcleanstarter.feature.settings

data class SettingsUiState(
    val isLoading: Boolean = true,
    val darkModeEnabled: Boolean = false,
    val dynamicColorEnabled: Boolean = true,
    val isClearingData: Boolean = false,
)

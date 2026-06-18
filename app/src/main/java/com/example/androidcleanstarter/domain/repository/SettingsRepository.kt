package com.example.androidcleanstarter.domain.repository

import com.example.androidcleanstarter.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeSettings(): Flow<AppSettings>

    suspend fun updateDarkMode(enabled: Boolean)

    suspend fun updateDynamicColor(enabled: Boolean)
}

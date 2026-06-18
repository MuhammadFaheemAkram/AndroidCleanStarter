package com.example.androidcleanstarter.di

import com.example.androidcleanstarter.data.task.repository.TaskRepositoryImpl
import com.example.androidcleanstarter.data.settings.repository.SettingsRepositoryImpl
import com.example.androidcleanstarter.domain.repository.SettingsRepository
import com.example.androidcleanstarter.domain.repository.TaskRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindTaskRepository(
        implementation: TaskRepositoryImpl,
    ): TaskRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        implementation: SettingsRepositoryImpl,
    ): SettingsRepository
}

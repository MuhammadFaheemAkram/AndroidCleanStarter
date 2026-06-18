package com.example.androidcleanstarter.di

import com.example.androidcleanstarter.data.task.remote.FakeTaskApiService
import com.example.androidcleanstarter.data.task.remote.TaskApiService
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkModule {
    @Binds
    @Singleton
    abstract fun bindTaskApiService(
        implementation: FakeTaskApiService,
    ): TaskApiService
}

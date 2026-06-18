package com.example.androidcleanstarter.feature.settings

import com.example.androidcleanstarter.core.testing.FakeSettingsPreferencesDataSource
import com.example.androidcleanstarter.core.testing.FakeTaskRepository
import com.example.androidcleanstarter.core.testing.MainDispatcherRule
import com.example.androidcleanstarter.data.settings.repository.SettingsRepositoryImpl
import com.example.androidcleanstarter.domain.model.Task
import com.example.androidcleanstarter.domain.usecase.ClearTasksUseCase
import com.example.androidcleanstarter.domain.usecase.ObserveSettingsUseCase
import com.example.androidcleanstarter.domain.usecase.UpdateDarkModeUseCase
import com.example.androidcleanstarter.domain.usecase.UpdateDynamicColorUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SettingsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun updateDarkMode_exposesUpdatedSetting() = runTest {
        val viewModel = viewModel()

        viewModel.updateDarkMode(true)

        assertTrue(viewModel.uiState.value.darkModeEnabled)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun clearLocalData_removesTasksAndEmitsConfirmation() = runTest {
        val taskRepository = FakeTaskRepository(initialTasks = listOf(task()))
        val viewModel = viewModel(taskRepository)

        viewModel.clearLocalData()

        assertTrue(taskRepository.currentTasks.isEmpty())
        assertTrue(viewModel.effects.first() is SettingsEffect.ShowSnackbar)
        assertFalse(viewModel.uiState.value.isClearingData)
    }

    private fun viewModel(
        taskRepository: FakeTaskRepository = FakeTaskRepository(),
    ): SettingsViewModel {
        val settingsRepository = SettingsRepositoryImpl(FakeSettingsPreferencesDataSource())
        return SettingsViewModel(
            observeSettingsUseCase = ObserveSettingsUseCase(settingsRepository),
            updateDarkModeUseCase = UpdateDarkModeUseCase(settingsRepository),
            updateDynamicColorUseCase = UpdateDynamicColorUseCase(settingsRepository),
            clearTasksUseCase = ClearTasksUseCase(taskRepository),
        )
    }

    private fun task() = Task(
        id = "task-1",
        title = "Task",
        description = "Description",
        isCompleted = false,
        createdAt = 1L,
    )
}

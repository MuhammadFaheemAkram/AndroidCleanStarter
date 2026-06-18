package com.example.androidcleanstarter.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidcleanstarter.domain.usecase.ClearTasksUseCase
import com.example.androidcleanstarter.domain.usecase.ObserveSettingsUseCase
import com.example.androidcleanstarter.domain.usecase.UpdateDarkModeUseCase
import com.example.androidcleanstarter.domain.usecase.UpdateDynamicColorUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val SETTINGS_ERROR_MESSAGE = "Unable to update settings"
private const val CLEAR_SUCCESS_MESSAGE = "Local tasks cleared"
private const val CLEAR_ERROR_MESSAGE = "Unable to clear local tasks"

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val observeSettingsUseCase: ObserveSettingsUseCase,
    private val updateDarkModeUseCase: UpdateDarkModeUseCase,
    private val updateDynamicColorUseCase: UpdateDynamicColorUseCase,
    private val clearTasksUseCase: ClearTasksUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState = _uiState.asStateFlow()

    private val _effects = Channel<SettingsEffect>(capacity = Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            observeSettingsUseCase()
                .catch { throwable ->
                    _uiState.update { it.copy(isLoading = false) }
                    showSnackbar(throwable.message ?: SETTINGS_ERROR_MESSAGE)
                }
                .collect { settings ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            darkModeEnabled = settings.darkModeEnabled,
                            dynamicColorEnabled = settings.dynamicColorEnabled,
                        )
                    }
                }
        }
    }

    fun updateDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            runCatching { updateDarkModeUseCase(enabled) }
                .onFailure { showSnackbar(it.message ?: SETTINGS_ERROR_MESSAGE) }
        }
    }

    fun updateDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            runCatching { updateDynamicColorUseCase(enabled) }
                .onFailure { showSnackbar(it.message ?: SETTINGS_ERROR_MESSAGE) }
        }
    }

    fun clearLocalData() {
        if (_uiState.value.isClearingData) return

        viewModelScope.launch {
            _uiState.update { it.copy(isClearingData = true) }
            runCatching { clearTasksUseCase() }
                .onSuccess { showSnackbar(CLEAR_SUCCESS_MESSAGE) }
                .onFailure { showSnackbar(it.message ?: CLEAR_ERROR_MESSAGE) }
            _uiState.update { it.copy(isClearingData = false) }
        }
    }

    private suspend fun showSnackbar(message: String) {
        _effects.send(SettingsEffect.ShowSnackbar(message))
    }
}

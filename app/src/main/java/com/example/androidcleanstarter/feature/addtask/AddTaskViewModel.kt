package com.example.androidcleanstarter.feature.addtask

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidcleanstarter.domain.usecase.AddTaskResult
import com.example.androidcleanstarter.domain.usecase.AddTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal const val TITLE_REQUIRED_MESSAGE = "Title is required"
private const val SAVE_ERROR_MESSAGE = "Unable to save task"

@HiltViewModel
class AddTaskViewModel @Inject constructor(
    private val addTaskUseCase: AddTaskUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AddTaskUiState())
    val uiState = _uiState.asStateFlow()

    private val _effects = Channel<AddTaskEffect>(capacity = Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun updateTitle(title: String) {
        _uiState.update {
            it.copy(
                title = title,
                titleError = null,
            )
        }
    }

    fun updateDescription(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun saveTask() {
        if (_uiState.value.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, titleError = null) }
            try {
                when (
                    addTaskUseCase(
                        title = _uiState.value.title,
                        description = _uiState.value.description,
                    )
                ) {
                    AddTaskResult.EmptyTitle -> _uiState.update {
                        it.copy(
                            isSaving = false,
                            titleError = TITLE_REQUIRED_MESSAGE,
                        )
                    }
                    AddTaskResult.Success -> {
                        _uiState.update { it.copy(isSaving = false) }
                        _effects.send(AddTaskEffect.NavigateBack)
                    }
                }
            } catch (throwable: Throwable) {
                _uiState.update { it.copy(isSaving = false) }
                _effects.send(
                    AddTaskEffect.ShowSnackbar(
                        throwable.message ?: SAVE_ERROR_MESSAGE,
                    ),
                )
            }
        }
    }
}

package com.example.androidcleanstarter.feature.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidcleanstarter.domain.usecase.DeleteTaskUseCase
import com.example.androidcleanstarter.domain.usecase.ObserveTasksUseCase
import com.example.androidcleanstarter.domain.usecase.RefreshTasksUseCase
import com.example.androidcleanstarter.domain.usecase.ToggleTaskCompletionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class TasksViewModel @Inject constructor(
    private val observeTasksUseCase: ObserveTasksUseCase,
    private val refreshTasksUseCase: RefreshTasksUseCase,
    private val toggleTaskCompletionUseCase: ToggleTaskCompletionUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TasksUiState(isLoading = true))
    val uiState = _uiState.asStateFlow()

    init {
        observeTasks()
        refresh(initialLoad = true)
    }

    fun refresh() {
        refresh(initialLoad = false)
    }

    fun toggleTask(taskId: String) {
        val task = _uiState.value.tasks.firstOrNull { it.id == taskId } ?: return
        viewModelScope.launch {
            runCatching {
                toggleTaskCompletionUseCase(taskId, task.isCompleted)
            }.onFailure(::showError)
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            runCatching {
                deleteTaskUseCase(taskId)
            }.onFailure(::showError)
        }
    }

    private fun observeTasks() {
        viewModelScope.launch {
            observeTasksUseCase()
                .catch { throwable -> showError(throwable) }
                .collect { tasks ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = currentState.isLoading && tasks.isEmpty(),
                            tasks = tasks.map { it.toUiModel() },
                        )
                    }
                }
        }
    }

    private fun refresh(initialLoad: Boolean) {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = initialLoad && currentState.tasks.isEmpty(),
                    isRefreshing = !initialLoad,
                    errorMessage = null,
                )
            }
            runCatching {
                refreshTasksUseCase()
            }.onSuccess {
                _uiState.update {
                    it.copy(isLoading = false, isRefreshing = false, errorMessage = null)
                }
            }.onFailure(::showError)
        }
    }

    private fun showError(throwable: Throwable) {
        _uiState.update {
            it.copy(
                isLoading = false,
                isRefreshing = false,
                errorMessage = throwable.message ?: "Something went wrong",
            )
        }
    }
}

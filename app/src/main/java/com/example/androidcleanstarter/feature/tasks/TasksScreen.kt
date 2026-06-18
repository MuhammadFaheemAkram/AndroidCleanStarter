package com.example.androidcleanstarter.feature.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.androidcleanstarter.R
import com.example.androidcleanstarter.core.designsystem.component.ConfirmationDialog
import com.example.androidcleanstarter.core.designsystem.component.StarterEmptyState
import com.example.androidcleanstarter.core.designsystem.component.StarterErrorState
import com.example.androidcleanstarter.core.designsystem.component.StarterLoadingState
import com.example.androidcleanstarter.core.designsystem.component.TaskCard

@Composable
fun TasksRoute(
    contentPadding: PaddingValues,
    viewModel: TasksViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingDeleteTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    val pendingDeleteTask = uiState.tasks.firstOrNull { it.id == pendingDeleteTaskId }

    TasksScreen(
        uiState = uiState,
        contentPadding = contentPadding,
        onRefresh = viewModel::refresh,
        onToggleTask = viewModel::toggleTask,
        onRequestDeleteTask = { pendingDeleteTaskId = it },
    )

    pendingDeleteTask?.let { task ->
        ConfirmationDialog(
            title = stringResource(R.string.delete_task_title),
            message = stringResource(R.string.delete_task_message, task.title),
            confirmLabel = stringResource(R.string.delete),
            dismissLabel = stringResource(R.string.cancel),
            onConfirm = {
                viewModel.deleteTask(task.id)
                pendingDeleteTaskId = null
            },
            onDismiss = { pendingDeleteTaskId = null },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TasksScreen(
    uiState: TasksUiState,
    contentPadding: PaddingValues,
    onRefresh: () -> Unit,
    onToggleTask: (String) -> Unit,
    onRequestDeleteTask: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding),
    ) {
        when {
            uiState.isLoading && uiState.tasks.isEmpty() -> StarterLoadingState(
                label = stringResource(R.string.tasks_loading),
            )
            uiState.errorMessage != null && uiState.tasks.isEmpty() -> StarterErrorState(
                title = stringResource(R.string.tasks_error_title),
                message = uiState.errorMessage,
                retryLabel = stringResource(R.string.retry),
                onRetry = onRefresh,
                modifier = Modifier.fillMaxSize(),
            )
            uiState.tasks.isEmpty() -> StarterEmptyState(
                title = stringResource(R.string.tasks_empty_title),
                message = stringResource(R.string.tasks_empty_message),
            )
            else -> TaskList(
                uiState = uiState,
                onRefresh = onRefresh,
                onToggleTask = onToggleTask,
                onRequestDeleteTask = onRequestDeleteTask,
            )
        }
    }
}

@Composable
private fun TaskList(
    uiState: TasksUiState,
    onRefresh: () -> Unit,
    onToggleTask: (String) -> Unit,
    onRequestDeleteTask: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        uiState.errorMessage?.let { message ->
            item(key = "error") {
                Box(modifier = Modifier.fillMaxWidth()) {
                    StarterErrorState(
                        title = stringResource(R.string.tasks_error_title),
                        message = message,
                        retryLabel = stringResource(R.string.retry),
                        onRetry = onRefresh,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
        items(
            items = uiState.tasks,
            key = TaskUiModel::id,
        ) { task ->
            TaskCard(
                title = task.title,
                description = task.description,
                isCompleted = task.isCompleted,
                createdDate = task.createdDate,
                completionLabel = stringResource(
                    if (task.isCompleted) R.string.completed else R.string.not_completed,
                ),
                deleteLabel = stringResource(R.string.delete_task),
                onToggleCompletion = { onToggleTask(task.id) },
                onDelete = { onRequestDeleteTask(task.id) },
            )
        }
    }
}

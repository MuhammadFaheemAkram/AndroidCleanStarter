package com.example.androidcleanstarter.feature.addtask

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.androidcleanstarter.R
import com.example.androidcleanstarter.core.designsystem.component.StarterButton
import com.example.androidcleanstarter.core.designsystem.component.StarterTextField

@Composable
fun AddTaskRoute(
    contentPadding: PaddingValues,
    onNavigateBack: () -> Unit,
    viewModel: AddTaskViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                AddTaskEffect.NavigateBack -> onNavigateBack()
                is AddTaskEffect.ShowSnackbar -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AddTaskScreen(
            uiState = uiState,
            contentPadding = contentPadding,
            onTitleChange = viewModel::updateTitle,
            onDescriptionChange = viewModel::updateDescription,
            onSave = viewModel::saveTask,
        )
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(contentPadding),
        )
    }
}

@Composable
internal fun AddTaskScreen(
    uiState: AddTaskUiState,
    contentPadding: PaddingValues,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        StarterTextField(
            value = uiState.title,
            onValueChange = onTitleChange,
            label = stringResource(R.string.task_title),
            modifier = Modifier.fillMaxWidth(),
            errorMessage = uiState.titleError,
            singleLine = true,
        )
        StarterTextField(
            value = uiState.description,
            onValueChange = onDescriptionChange,
            label = stringResource(R.string.task_description),
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            maxLines = 8,
        )
        StarterButton(
            text = stringResource(
                if (uiState.isSaving) R.string.saving_task else R.string.save_task,
            ),
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
            isLoading = uiState.isSaving,
        )
    }
}

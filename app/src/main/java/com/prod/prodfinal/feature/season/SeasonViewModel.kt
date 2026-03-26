package com.prod.prodfinal.feature.season

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.domain.model.SeasonTask
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.usecase.CompleteSeasonTaskUseCase
import com.prod.prodfinal.domain.usecase.GetSeasonTasksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SeasonViewModel @Inject constructor(
    private val getSeasonTasksUseCase: GetSeasonTasksUseCase,
    private val completeSeasonTaskUseCase: CompleteSeasonTaskUseCase,
    private val debugLogger: DebugLogger
) : ViewModel() {

    private val _tasksState = MutableStateFlow<UiState<List<SeasonTask>>>(UiState.Loading)
    val tasksState: StateFlow<UiState<List<SeasonTask>>> = _tasksState.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>()
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    init {
        loadTasks()
    }

    fun loadTasks() {
        viewModelScope.launch {
            getSeasonTasksUseCase()
                .onStart { _tasksState.value = UiState.Loading }
                .catch { e ->
                    debugLogger.log(
                        tag = "SeasonViewModel",
                        message = buildString {
                            appendLine("loadTasks error: ${e.message}")
                            appendLine("Stack: ${e.stackTraceToString()}")
                        }
                    )
                    _tasksState.value = UiState.Error("load_failed")
                }
                .collect { tasks ->
                    _tasksState.value = if (tasks.isEmpty()) UiState.Empty else UiState.Success(tasks)
                }
        }
    }

    fun completeTask(taskId: String) {
        viewModelScope.launch {
            completeSeasonTaskUseCase(taskId)
                .onSuccess { reward ->
                    loadTasks()
                    _snackbarMessage.emit("Задание выполнено! +${reward} монет")
                }
                .onFailure { e ->
                    debugLogger.log(
                        tag = "SeasonViewModel",
                        message = buildString {
                            appendLine("completeTask error: ${e.message}")
                            appendLine("Stack: ${e.stackTraceToString()}")
                        }
                    )
                    _snackbarMessage.emit("Возникли технические неполадки")
                }
        }
    }
}

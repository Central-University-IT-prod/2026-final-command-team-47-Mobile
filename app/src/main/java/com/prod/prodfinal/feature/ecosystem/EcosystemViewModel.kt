package com.prod.prodfinal.feature.ecosystem

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.domain.model.EcosystemTask
import com.prod.prodfinal.domain.usecase.ClaimTaskUseCase
import com.prod.prodfinal.domain.usecase.GetEcosystemTasksUseCase
import com.prod.prodfinal.domain.usecase.SimulateTaskUseCase
import com.prod.prodfinal.debug.DebugLogger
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
class EcosystemViewModel @Inject constructor(
    private val getEcosystemTasksUseCase: GetEcosystemTasksUseCase,
    private val claimTaskUseCase: ClaimTaskUseCase,
    private val simulateTaskUseCase: SimulateTaskUseCase,
    private val debugLogger: DebugLogger
) : ViewModel() {

    private val _tasksState = MutableStateFlow<UiState<List<EcosystemTask>>>(UiState.Loading)
    val tasksState: StateFlow<UiState<List<EcosystemTask>>> = _tasksState.asStateFlow()

    private val _loadingTaskId = MutableStateFlow<String?>(null)
    val loadingTaskId: StateFlow<String?> = _loadingTaskId.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>()
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    init {
        loadTasks()
    }

    fun loadTasks() {
        viewModelScope.launch {
            getEcosystemTasksUseCase()
                .onStart { _tasksState.value = UiState.Loading }
                .catch { e ->
                    debugLogger.log(
                        tag = "EcosystemViewModel",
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

    fun claimTask(taskId: String) {
        if (_loadingTaskId.value != null) return
        viewModelScope.launch {
            _loadingTaskId.value = taskId
            claimTaskUseCase(taskId)
                .onSuccess { result ->
                    _loadingTaskId.value = null
                    _snackbarMessage.emit("Получено ${result.rewardCoins} монет! Баланс: ${result.coinsBalance}")
                    loadTasks()
                }
                .onFailure { e ->
                    debugLogger.log(
                        tag = "EcosystemViewModel",
                        message = buildString {
                            appendLine("claimTask error: ${e.message}")
                            appendLine("Stack: ${e.stackTraceToString()}")
                        }
                    )
                    _loadingTaskId.value = null
                    _snackbarMessage.emit("Возникли технические неполадки")
                }
        }
    }

    fun simulateTask(taskId: String) {
        if (_loadingTaskId.value != null) return
        viewModelScope.launch {
            _loadingTaskId.value = taskId
            simulateTaskUseCase(taskId)
                .onSuccess {
                    _loadingTaskId.value = null
                    _snackbarMessage.emit("Прогресс обновлён: ${it.currentProgress}/${it.targetProgress}")
                    loadTasks()
                }
                .onFailure { e ->
                    debugLogger.log(
                        tag = "EcosystemViewModel",
                        message = buildString {
                            appendLine("simulateTask error: ${e.message}")
                            appendLine("Stack: ${e.stackTraceToString()}")
                        }
                    )
                    _loadingTaskId.value = null
                    _snackbarMessage.emit("Возникли технические неполадки")
                }
        }
    }
}

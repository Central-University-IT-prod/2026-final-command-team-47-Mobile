package com.prod.prodfinal.feature.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.domain.model.Progress
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.usecase.GetProgressUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProgressViewModel @Inject constructor(
    private val getProgressUseCase: GetProgressUseCase,
    private val debugLogger: DebugLogger
) : ViewModel() {

    private val _progressState = MutableStateFlow<UiState<Progress>>(UiState.Loading)
    val progressState: StateFlow<UiState<Progress>> = _progressState.asStateFlow()

    init {
        loadProgress()
    }

    fun loadProgress() {
        viewModelScope.launch {
            getProgressUseCase()
                .onStart { _progressState.value = UiState.Loading }
                .catch { e ->
                    debugLogger.log(
                        tag = "ProgressViewModel",
                        message = buildString {
                            appendLine("loadProgress error: ${e.message}")
                            appendLine("Stack: ${e.stackTraceToString()}")
                        }
                    )
                    _progressState.value = UiState.Error("load_failed")
                }
                .collect { progress -> _progressState.value = UiState.Success(progress) }
        }
    }
}

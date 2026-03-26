package com.prod.prodfinal.core.util

/**
 * Unified UI state wrapper emitted by ViewModels via `StateFlow<UiState<T>>`.
 *
 * - [Loading] — initial state; show a progress indicator. Emitted before the first data arrives.
 * - [Success] — data is ready; render the content.
 * - [Error]   — a recoverable error; show [Error.message] with a retry action.
 * - [Empty]   — request succeeded but there is nothing to display (e.g. empty deck, no match active).
 *               Distinguished from [Error] so the UI can show a contextual empty-state illustration
 *               rather than an error message.
 */
sealed class UiState<out T> {
    data object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
    data object Empty : UiState<Nothing>()
}

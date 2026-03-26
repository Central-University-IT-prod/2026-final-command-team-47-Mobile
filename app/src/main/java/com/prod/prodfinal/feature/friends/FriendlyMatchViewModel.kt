package com.prod.prodfinal.feature.friends

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.model.Friend
import com.prod.prodfinal.domain.model.MatchMode
import com.prod.prodfinal.domain.usecase.GetDeckUseCase
import com.prod.prodfinal.domain.usecase.GetFriendsUseCase
import com.prod.prodfinal.domain.usecase.StartMatchUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FriendlyMatchViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getFriendsUseCase: GetFriendsUseCase,
    private val getDeckUseCase: GetDeckUseCase,
    private val startMatchUseCase: StartMatchUseCase,
    private val debugLogger: DebugLogger
) : ViewModel() {

    private val userId: String = checkNotNull(savedStateHandle["userId"])

    private val _friendState = MutableStateFlow<UiState<Friend>>(UiState.Loading)
    val friendState: StateFlow<UiState<Friend>> = _friendState.asStateFlow()

    private val _navigateToMatch = MutableSharedFlow<Unit>()
    val navigateToMatch: SharedFlow<Unit> = _navigateToMatch.asSharedFlow()

    private val _isStarting = MutableStateFlow(false)
    val isStarting: StateFlow<Boolean> = _isStarting.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun clearError() {
        _errorMessage.value = null
    }

    init {
        viewModelScope.launch {
            getFriendsUseCase()
                .catch { e ->
                    debugLogger.log(
                        tag = "FriendlyMatchViewModel",
                        message = buildString {
                            appendLine("loadFriend error: ${e.message}")
                            appendLine("Stack: ${e.stackTraceToString()}")
                        }
                    )
                    _friendState.value = UiState.Error("load_failed")
                }
                .collect { friends ->
                    val friend = friends.find { it.userId == userId }
                    _friendState.value = if (friend != null) UiState.Success(friend) else UiState.Empty
                }
        }
    }

    fun startMatch() {
        viewModelScope.launch {
            if (_isStarting.value) return@launch
            _isStarting.value = true
            _errorMessage.value = null
            try {
                val deck = getDeckUseCase.getActiveDeck().first()
                val hand = deck.cards.take(5)
                if (hand.size < 5) {
                    _errorMessage.value = "Колода должна содержать 5 карт"
                    return@launch
                }
                startMatchUseCase(
                    playerHand = hand,
                    matchMode = MatchMode.NORMAL,
                    vsBot = false,
                    friendId = userId
                ).catch { e ->
                    debugLogger.log(tag = "FriendlyMatchViewModel", message = "startMatch error: ${e.message}")
                    val msg = when {
                        e.message?.contains("friend match context", ignoreCase = true) == true ->
                            "Сервис друзей временно недоступен. Попробуйте позже."
                        e.message?.contains("Expected at least one element") == true ->
                            "Не удалось начать матч. Попробуйте позже."
                        else -> e.message ?: "Не удалось начать матч"
                    }
                    _errorMessage.value = msg
                    throw e
                }.first()
                _navigateToMatch.emit(Unit)
            } catch (e: Exception) {
                debugLogger.log(tag = "FriendlyMatchViewModel", message = "startMatch error: ${e.message}")
                _errorMessage.value = e.message ?: "Не удалось начать матч"
            } finally {
                _isStarting.value = false
            }
        }
    }
}

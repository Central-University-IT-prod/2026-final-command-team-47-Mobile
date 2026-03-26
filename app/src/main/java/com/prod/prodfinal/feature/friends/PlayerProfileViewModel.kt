package com.prod.prodfinal.feature.friends

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.domain.model.Player
import com.prod.prodfinal.domain.usecase.AddFriendUseCase
import com.prod.prodfinal.domain.usecase.GetFriendProfileUseCase
import com.prod.prodfinal.domain.usecase.RemoveFriendUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlayerProfileUiState(
    val profile: UiState<Player>,
    val isFriend: Boolean = false,
    val isAddingFriend: Boolean = false
)

@HiltViewModel
class PlayerProfileViewModel @Inject constructor(
    private val getFriendProfileUseCase: GetFriendProfileUseCase,
    private val addFriendUseCase: AddFriendUseCase,
    private val removeFriendUseCase: RemoveFriendUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val userId: String = checkNotNull(savedStateHandle["userId"])
    private val fallbackUsername: String = savedStateHandle.get<String>("username") ?: ""
    private val fallbackRating: Int = savedStateHandle.get<Int>("rating") ?: 0
    private val fallbackWins: Int = savedStateHandle.get<Int>("wins") ?: 0
    private val fallbackLosses: Int = savedStateHandle.get<Int>("losses") ?: 0
    private val fallbackWinRate: Float = savedStateHandle.get<Float>("winRate") ?: 0f
    private val fallbackRankTitle: String = savedStateHandle.get<String>("rankTitle") ?: ""

    private val _state = MutableStateFlow(PlayerProfileUiState(profile = UiState.Loading))
    val state: StateFlow<PlayerProfileUiState> = _state.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>()
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(profile = UiState.Loading)
            try {
                val player = getFriendProfileUseCase(userId)
                if (player != null) {
                    _state.value = PlayerProfileUiState(
                        profile = UiState.Success(player),
                        isFriend = true
                    )
                } else {
                    if (fallbackUsername.isNotBlank()) {
                        val fallbackPlayer = Player(
                            id = userId,
                            username = fallbackUsername,
                            avatarUrl = "",
                            rank = 1,
                            rankTitle = fallbackRankTitle,
                            rating = fallbackRating,
                            wins = fallbackWins,
                            losses = fallbackLosses,
                            winRate = fallbackWinRate,
                            totalCards = 0,
                            coins = 0,
                            matchesPlayed = fallbackWins + fallbackLosses
                        )
                        _state.value = PlayerProfileUiState(
                            profile = UiState.Success(fallbackPlayer),
                            isFriend = false
                        )
                    } else {
                        _state.value = _state.value.copy(profile = UiState.Empty)
                    }
                }
            } catch (e: Exception) {
                if (fallbackUsername.isNotBlank()) {
                    val fallbackPlayer = Player(
                        id = userId,
                        username = fallbackUsername,
                        avatarUrl = "",
                        rank = 1,
                        rankTitle = fallbackRankTitle,
                        rating = fallbackRating,
                        wins = fallbackWins,
                        losses = fallbackLosses,
                        winRate = fallbackWinRate,
                        totalCards = 0,
                        coins = 0,
                        matchesPlayed = fallbackWins + fallbackLosses
                    )
                    _state.value = PlayerProfileUiState(
                        profile = UiState.Success(fallbackPlayer),
                        isFriend = false
                    )
                } else {
                    _state.value = _state.value.copy(
                        profile = UiState.Error(e.message ?: "Ошибка загрузки")
                    )
                }
            }
        }
    }

    fun addFriend(username: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isAddingFriend = true)
            try {
                addFriendUseCase(username)
                _snackbarMessage.emit("Заявка отправлена")
                load()
            } catch (e: Exception) {
                _snackbarMessage.emit(e.message ?: "Ошибка")
            } finally {
                _state.value = _state.value.copy(isAddingFriend = false)
            }
        }
    }

    fun removeFriend() {
        viewModelScope.launch {
            try {
                removeFriendUseCase(userId)
                _snackbarMessage.emit("Друг удалён")
                _state.value = _state.value.copy(isFriend = false)
                load()
            } catch (e: Exception) {
                _snackbarMessage.emit(e.message ?: "Ошибка")
            }
        }
    }
}

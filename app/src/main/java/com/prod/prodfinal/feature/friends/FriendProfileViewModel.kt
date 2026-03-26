package com.prod.prodfinal.feature.friends

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.domain.model.Player
import com.prod.prodfinal.domain.usecase.GetFriendProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FriendProfileViewModel @Inject constructor(
    private val getFriendProfileUseCase: GetFriendProfileUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val userId: String = checkNotNull(savedStateHandle["userId"])

    private val _state = MutableStateFlow<UiState<Player>>(UiState.Loading)
    val state: StateFlow<UiState<Player>> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            try {
                val player = getFriendProfileUseCase(userId)
                _state.value = if (player != null) UiState.Success(player) else UiState.Empty
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "load_failed")
            }
        }
    }
}

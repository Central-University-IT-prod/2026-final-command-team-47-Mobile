package com.prod.prodfinal.feature.friends

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.domain.model.Friend
import com.prod.prodfinal.domain.model.FriendRequest
import com.prod.prodfinal.domain.usecase.AcceptFriendRequestUseCase
import com.prod.prodfinal.domain.usecase.AddFriendUseCase
import com.prod.prodfinal.domain.usecase.GetFriendsUseCase
import com.prod.prodfinal.domain.usecase.GetIncomingFriendRequestsUseCase
import com.prod.prodfinal.domain.usecase.GetOutgoingFriendRequestsUseCase
import com.prod.prodfinal.domain.usecase.RejectFriendRequestUseCase
import com.prod.prodfinal.domain.usecase.RemoveFriendUseCase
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
class FriendsViewModel @Inject constructor(
    private val getFriendsUseCase: GetFriendsUseCase,
    private val addFriendUseCase: AddFriendUseCase,
    private val removeFriendUseCase: RemoveFriendUseCase,
    private val getOutgoingFriendRequestsUseCase: GetOutgoingFriendRequestsUseCase,
    private val getIncomingFriendRequestsUseCase: GetIncomingFriendRequestsUseCase,
    private val acceptFriendRequestUseCase: AcceptFriendRequestUseCase,
    private val rejectFriendRequestUseCase: RejectFriendRequestUseCase,
    private val debugLogger: DebugLogger
) : ViewModel() {

    private val _friendsState = MutableStateFlow<UiState<List<Friend>>>(UiState.Loading)
    val friendsState: StateFlow<UiState<List<Friend>>> = _friendsState.asStateFlow()

    private val _outgoingRequests = MutableStateFlow<List<FriendRequest>>(emptyList())
    val outgoingRequests: StateFlow<List<FriendRequest>> = _outgoingRequests.asStateFlow()

    private val _incomingRequests = MutableStateFlow<List<FriendRequest>>(emptyList())
    val incomingRequests: StateFlow<List<FriendRequest>> = _incomingRequests.asStateFlow()

    private val _showAddDialog = MutableStateFlow(false)
    val showAddDialog: StateFlow<Boolean> = _showAddDialog.asStateFlow()

    private val _isAdding = MutableStateFlow(false)
    val isAdding: StateFlow<Boolean> = _isAdding.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>()
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    init {
        loadFriends()
        loadFriendRequests()
    }

    fun loadFriendRequests() {
        viewModelScope.launch {
            _outgoingRequests.value = getOutgoingFriendRequestsUseCase()
            _incomingRequests.value = getIncomingFriendRequestsUseCase()
        }
    }

    fun loadFriends() {
        viewModelScope.launch {
            // Trigger a network refresh (no-op for mock impl)
            runCatching { getFriendsUseCase.refresh() }
            getFriendsUseCase()
                .onStart { _friendsState.value = UiState.Loading }
                .catch { e ->
                    debugLogger.log(
                        tag = "FriendsViewModel",
                        message = buildString {
                            appendLine("loadFriends error: ${e.message}")
                            appendLine("Stack: ${e.stackTraceToString()}")
                        }
                    )
                    _friendsState.value = UiState.Error("load_failed")
                }
                .collect { friends ->
                    _friendsState.value = if (friends.isEmpty()) UiState.Empty else UiState.Success(friends)
                }
        }
    }

    fun showAddDialog() {
        _showAddDialog.value = true
    }

    fun dismissAddDialog() {
        _showAddDialog.value = false
    }

    fun addFriend(username: String) {
        if (_isAdding.value) return
        viewModelScope.launch {
            _isAdding.value = true
            try {
                addFriendUseCase(username)
                _isAdding.value = false
                _showAddDialog.value = false
                loadFriends()
                loadFriendRequests()
                _snackbarMessage.emit("Запрос отправлен пользователю $username")
            } catch (e: Exception) {
                debugLogger.log(
                    tag = "FriendsViewModel",
                    message = buildString {
                        appendLine("addFriend error: ${e.message}")
                        appendLine("Stack: ${e.stackTraceToString()}")
                    }
                )
                _isAdding.value = false
                _showAddDialog.value = false
                _snackbarMessage.emit(e.message ?: "Возникли технические неполадки")
            }
        }
    }

    fun removeFriend(userId: String) {
        viewModelScope.launch {
            try {
                removeFriendUseCase(userId)
                loadFriends()
                loadFriendRequests()
            } catch (e: Exception) {
                debugLogger.log(
                    tag = "FriendsViewModel",
                    message = buildString {
                        appendLine("removeFriend error: ${e.message}")
                        appendLine("Stack: ${e.stackTraceToString()}")
                    }
                )
            }
        }
    }

    fun challengeFriend(friendName: String) {
        viewModelScope.launch {
            _snackbarMessage.emit("Дружеские матчи скоро появятся!")
        }
    }

    fun acceptFriendRequest(requesterId: String) {
        viewModelScope.launch {
            try {
                acceptFriendRequestUseCase(requesterId)
                loadFriends()
                loadFriendRequests()
                _snackbarMessage.emit("Заявка принята")
            } catch (e: Exception) {
                debugLogger.log(
                    tag = "FriendsViewModel",
                    message = buildString {
                        appendLine("acceptFriendRequest error: ${e.message}")
                        appendLine("Stack: ${e.stackTraceToString()}")
                    }
                )
                _snackbarMessage.emit(e.message ?: "Не удалось принять заявку")
            }
        }
    }

    fun rejectFriendRequest(requesterId: String) {
        viewModelScope.launch {
            try {
                rejectFriendRequestUseCase(requesterId)
                loadFriendRequests()
                _snackbarMessage.emit("Заявка отклонена")
            } catch (e: Exception) {
                debugLogger.log(
                    tag = "FriendsViewModel",
                    message = buildString {
                        appendLine("rejectFriendRequest error: ${e.message}")
                        appendLine("Stack: ${e.stackTraceToString()}")
                    }
                )
                _snackbarMessage.emit(e.message ?: "Не удалось отклонить заявку")
            }
        }
    }
}

package com.prod.prodfinal.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.domain.model.Achievement
import com.prod.prodfinal.domain.model.CurrentSeason
import com.prod.prodfinal.domain.model.LeaderboardEntry
import com.prod.prodfinal.domain.model.Player
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.usecase.GetCurrentSeasonUseCase
import com.prod.prodfinal.domain.usecase.GetLeaderboardUseCase
import com.prod.prodfinal.domain.usecase.GetPlayerProfileUseCase
import com.prod.prodfinal.domain.usecase.GetProgressUseCase
import com.prod.prodfinal.data.repository.ProfileRefreshTrigger
import com.prod.prodfinal.domain.usecase.auth.LogoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val player: Player,
    val achievements: List<Achievement>,
    val season: CurrentSeason? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getPlayerProfileUseCase: GetPlayerProfileUseCase,
    private val getProgressUseCase: GetProgressUseCase,
    private val getCurrentSeasonUseCase: GetCurrentSeasonUseCase,
    private val profileRefreshTrigger: ProfileRefreshTrigger,
    private val getLeaderboardUseCase: GetLeaderboardUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val debugLogger: DebugLogger
) : ViewModel() {

    private val _profileState = MutableStateFlow<UiState<ProfileUiState>>(UiState.Loading)
    val profileState: StateFlow<UiState<ProfileUiState>> = _profileState.asStateFlow()

    private val _leaderboardState = MutableStateFlow<UiState<List<LeaderboardEntry>>>(UiState.Loading)
    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> = _leaderboardState.asStateFlow()

    private val _leaderboardUsername = MutableStateFlow("")
    val leaderboardUsername: StateFlow<String> = _leaderboardUsername.asStateFlow()

    private val _leaderboardMinRating = MutableStateFlow<Int?>(null)
    val leaderboardMinRating: StateFlow<Int?> = _leaderboardMinRating.asStateFlow()

    private val _leaderboardMaxRating = MutableStateFlow<Int?>(null)
    val leaderboardMaxRating: StateFlow<Int?> = _leaderboardMaxRating.asStateFlow()

    private val _leaderboardSortBy = MutableStateFlow("rating")
    val leaderboardSortBy: StateFlow<String> = _leaderboardSortBy.asStateFlow()

    private val _leaderboardSortDir = MutableStateFlow("desc")
    val leaderboardSortDir: StateFlow<String> = _leaderboardSortDir.asStateFlow()

    private val _logoutEvent = MutableSharedFlow<Unit>()
    val logoutEvent: SharedFlow<Unit> = _logoutEvent.asSharedFlow()

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    fun setSelectedTab(index: Int) {
        _selectedTab.value = index
    }

    init {
        viewModelScope.launch {
            merge(flowOf(Unit), profileRefreshTrigger.trigger).collect {
                loadProfile()
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            logoutUseCase()
            _logoutEvent.emit(Unit)
        }
    }

    fun loadProfile() {
        viewModelScope.launch {
            combine(
                getPlayerProfileUseCase(),
                getProgressUseCase()
            ) { player, progress ->
                val season = getCurrentSeasonUseCase()
                ProfileUiState(
                    player = player,
                    achievements = progress.achievements,
                    season = season
                )
            }
                .onStart { _profileState.value = UiState.Loading }
                .catch { e ->
                    debugLogger.log(
                        tag = "ProfileViewModel",
                        message = buildString {
                            appendLine("loadProfile error: ${e.message}")
                            appendLine("Stack: ${e.stackTraceToString()}")
                        }
                    )
                    _profileState.value = UiState.Error("load_failed")
                }
                .collect { data -> _profileState.value = UiState.Success(data) }
        }
    }

    fun setLeaderboardUsername(value: String) {
        _leaderboardUsername.value = value
    }

    fun setLeaderboardMinRating(value: Int?) {
        _leaderboardMinRating.value = value
    }

    fun setLeaderboardMaxRating(value: Int?) {
        _leaderboardMaxRating.value = value
    }

    fun setLeaderboardSortBy(value: String) {
        _leaderboardSortBy.value = value
    }

    fun setLeaderboardSortDir(value: String) {
        _leaderboardSortDir.value = value
    }

    fun loadLeaderboard() {
        viewModelScope.launch {
            _leaderboardState.value = UiState.Loading
            try {
                val username = _leaderboardUsername.value.ifBlank { null }
                val entries = getLeaderboardUseCase(
                    username = username,
                    minRating = _leaderboardMinRating.value,
                    maxRating = _leaderboardMaxRating.value,
                    sortBy = _leaderboardSortBy.value,
                    sortDir = _leaderboardSortDir.value
                )
                _leaderboardState.value = UiState.Success(entries)
            } catch (e: Exception) {
                debugLogger.log(
                    tag = "ProfileViewModel",
                    message = "loadLeaderboard error: ${e.message}\n${e.stackTraceToString()}"
                )
                _leaderboardState.value = UiState.Error(e.message ?: "Ошибка загрузки")
            }
        }
    }
}

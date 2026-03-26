package com.prod.prodfinal.debug

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.prodfinal.core.cache.ApiCache
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.data.api.CardsCatalogApi
import com.prod.prodfinal.data.api.MatchApi
import com.prod.prodfinal.data.api.PlayerApi
import com.prod.prodfinal.data.api.ShopApi
import com.prod.prodfinal.data.api.dto.AllServicesHealthDto
import com.prod.prodfinal.data.api.dto.HealthResponseDto
import com.prod.prodfinal.data.api.dto.ServiceHealthResult
import com.prod.prodfinal.data.local.datasource.AuthSessionDataStore
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.MatchState
import com.prod.prodfinal.domain.model.Player
import com.prod.prodfinal.core.preferences.PlayerPreferences
import com.prod.prodfinal.data.repository.CardsRefreshTrigger
import com.prod.prodfinal.data.repository.ProfileRefreshTrigger
import com.prod.prodfinal.domain.repository.CardsRepository
import com.prod.prodfinal.domain.repository.MatchRepository
import com.prod.prodfinal.domain.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DebugUiState(
    val playerState: UiState<Player> = UiState.Loading,
    val cardsState: UiState<List<Card>> = UiState.Loading,
    val matchState: UiState<MatchState> = UiState.Empty,
    val healthState: UiState<AllServicesHealthDto> = UiState.Empty
)

@HiltViewModel
class DebugViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val cardsRepository: CardsRepository,
    private val matchRepository: MatchRepository,
    private val playerPreferences: PlayerPreferences,
    private val matchApi: MatchApi,
    private val playerApi: PlayerApi,
    private val cardsCatalogApi: CardsCatalogApi,
    private val shopApi: ShopApi,
    private val authSessionDataStore: AuthSessionDataStore,
    private val debugLogInterceptor: DebugLogInterceptor,
    private val debugLogger: DebugLogger,
    private val mockInterceptor: MockInterceptor,
    private val apiCache: ApiCache,
    private val cardsRefreshTrigger: CardsRefreshTrigger,
    private val profileRefreshTrigger: ProfileRefreshTrigger
) : ViewModel() {

    private val _uiState = MutableStateFlow(DebugUiState())
    val uiState: StateFlow<DebugUiState> = _uiState.asStateFlow()

    val sessionInfo: StateFlow<String> = authSessionDataStore.sessionFlow
        .map { session ->
            if (session == null) "Не авторизован"
            else "userId=${session.userId}\nusername=${session.username}\ncreatedAt=${session.createdAt}"
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, "Загрузка...")

    val unifiedLogs: StateFlow<List<UnifiedLogEntry>> = combine(
        debugLogInterceptor.logs.map { logs -> logs.map { UnifiedLogEntry.Api(it) } },
        debugLogger.entries.map { entries -> entries.map { UnifiedLogEntry.Error(it) } }
    ) { api, errors ->
        (api + errors).sortedByDescending { it.timestampMillis }.take(200)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        loadAll()
    }

    fun loadAll() {
        viewModelScope.launch {
            profileRepository.getProfile()
                .catch { e ->
                    debugLogger.log(tag = "DebugViewModel", message = "loadProfile error: ${e.message}\n${e.stackTraceToString()}")
                    _uiState.value = _uiState.value.copy(playerState = UiState.Error("load_failed"))
                }
                .collect { player -> _uiState.value = _uiState.value.copy(playerState = UiState.Success(player)) }
        }
        viewModelScope.launch {
            cardsRepository.getCards()
                .catch { e ->
                    debugLogger.log(tag = "DebugViewModel", message = "loadCards error: ${e.message}\n${e.stackTraceToString()}")
                    _uiState.value = _uiState.value.copy(cardsState = UiState.Error("load_failed"))
                }
                .collect { cards -> _uiState.value = _uiState.value.copy(cardsState = UiState.Success(cards)) }
        }
        viewModelScope.launch {
            matchRepository.getMatchState()
                .collect { state ->
                    _uiState.value = _uiState.value.copy(
                        matchState = if (state != null) UiState.Success(state) else UiState.Empty
                    )
                }
        }
    }

    fun resetMatch() {
        viewModelScope.launch {
            try {
                matchRepository.resetMatch()
            } catch (e: Exception) {
                debugLogger.log(tag = "DebugViewModel", message = "resetMatch error: ${e.message}")
            }
        }
    }

    fun simulateError() {
        _uiState.value = _uiState.value.copy(
            matchState = UiState.Error("simulated_error")
        )
    }

    fun checkHealth() {
        _uiState.value = _uiState.value.copy(healthState = UiState.Loading)
        viewModelScope.launch {
            val matchResult = runCatching { matchApi.health() }
                .fold(
                    onSuccess = { ServiceHealthResult.Success(it) },
                    onFailure = { e ->
                        debugLogger.log(tag = "DebugViewModel", message = "Match health error: ${e.message}")
                        ServiceHealthResult.Error(e.message ?: "network_error")
                    }
                )
            val playerResult = runCatching { playerApi.health() }
                .fold(
                    onSuccess = { ServiceHealthResult.Success(it) },
                    onFailure = { e ->
                        debugLogger.log(tag = "DebugViewModel", message = "Player health error: ${e.message}")
                        ServiceHealthResult.Error(e.message ?: "network_error")
                    }
                )
            val cardsResult = runCatching { cardsCatalogApi.health() }
                .fold(
                    onSuccess = { ServiceHealthResult.Success(it) },
                    onFailure = { e ->
                        debugLogger.log(tag = "DebugViewModel", message = "Cards health error: ${e.message}")
                        ServiceHealthResult.Error(e.message ?: "network_error")
                    }
                )
            val shopResult = runCatching { shopApi.health() }
                .fold(
                    onSuccess = { ServiceHealthResult.Success(it) },
                    onFailure = { e ->
                        debugLogger.log(tag = "DebugViewModel", message = "Shop health error: ${e.message}")
                        ServiceHealthResult.Error(e.message ?: "network_error")
                    }
                )
            _uiState.value = _uiState.value.copy(
                healthState = UiState.Success(
                    AllServicesHealthDto(
                        match = matchResult,
                        player = playerResult,
                        cards = cardsResult,
                        shop = shopResult
                    )
                )
            )
        }
    }

    fun clearAllLogs() {
        debugLogInterceptor.clearLogs()
        debugLogger.clear()
    }

    private val _useLocalBot = MutableStateFlow(playerPreferences.useLocalBot())
    val useLocalBot: StateFlow<Boolean> = _useLocalBot.asStateFlow()

    fun setUseLocalBot(use: Boolean) {
        playerPreferences.setUseLocalBot(use)
        _useLocalBot.value = use
    }

    private val _useMockData = MutableStateFlow(mockInterceptor.isEnabled)
    val useMockData: StateFlow<Boolean> = _useMockData.asStateFlow()

    fun setUseMockData(use: Boolean) {
        mockInterceptor.isEnabled = use
        _useMockData.value = use
        apiCache.invalidateAll()
        viewModelScope.launch {
            cardsRefreshTrigger.emit()
            profileRefreshTrigger.emit()
        }
        loadAll()
    }
}

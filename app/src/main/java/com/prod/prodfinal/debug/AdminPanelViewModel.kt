package com.prod.prodfinal.debug

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.prodfinal.core.network.ApiResult
import com.prod.prodfinal.core.util.ErrorMapper
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.data.api.dto.shop.AdminBoosterResponseDto
import com.prod.prodfinal.data.api.dto.shop.AdminEcosystemTaskResponseDto
import com.prod.prodfinal.data.api.dto.shop.DropPoolEntryRequestDto
import com.prod.prodfinal.data.api.dto.shop.DropPoolEntryResponseDto
import com.prod.prodfinal.data.local.datasource.AuthSessionDataStore
import com.prod.prodfinal.domain.model.BoosterPack
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity
import com.prod.prodfinal.domain.model.EcosystemTask
import com.prod.prodfinal.domain.repository.AdminRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BoosterDraft(
    val name: String,
    val description: String?,
    val priceCoins: Int,
    val cardsPerPack: Int,
    val guaranteedCards: Int,
    val enabled: Boolean,
    val displayOrder: Int
)

data class AdminPanelUiState(
    val cardsState: UiState<List<Card>> = UiState.Loading,
    val storefrontBoosters: List<BoosterPack> = emptyList(),
    val ecosystemTasks: List<EcosystemTask> = emptyList(),
    val adminBoosters: List<AdminBoosterResponseDto> = emptyList(),
    val adminTasks: List<AdminEcosystemTaskResponseDto> = emptyList(),
    val showCreateCardDialog: Boolean = false,
    val showBoosterDialog: Boolean = false,
    val editingBooster: AdminBoosterResponseDto? = null,
    val boosterErrorMessage: String? = null,
    val showTaskDialog: Boolean = false,
    val editingTask: AdminEcosystemTaskResponseDto? = null,
    val showDropPoolDialog: Boolean = false,
    val dropPoolBooster: AdminBoosterResponseDto? = null,
    val dropPoolDraft: BoosterDraft? = null,
    val dropPoolEntries: List<DropPoolEntryResponseDto> = emptyList(),
    val dropPoolSaveState: UiState<Unit> = UiState.Loading,
    val showSeasonDialog: Boolean = false,
    val showRolloverDialog: Boolean = false,
    val seasonErrorMessage: String? = null
)

@HiltViewModel
class AdminPanelViewModel @Inject constructor(
    private val adminRepository: AdminRepository,
    private val authSessionDataStore: AuthSessionDataStore,
    private val debugLogger: DebugLogger
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminPanelUiState())
    val uiState: StateFlow<AdminPanelUiState> = _uiState.asStateFlow()

    init {
        loadAll()
    }

    fun loadAll() {
        viewModelScope.launch {
            adminRepository.getCards()
                .onStart { _uiState.value = _uiState.value.copy(cardsState = UiState.Loading) }
                .catch { e ->
                    debugLogger.log(
                        tag = "AdminPanelViewModel",
                        message = buildString {
                            appendLine("loadAll error: ${e.message}")
                            appendLine("Stack: ${e.stackTraceToString()}")
                        }
                    )
                    _uiState.value = _uiState.value.copy(cardsState = UiState.Error("load_failed"))
                }
                .collect { cards ->
                    val boosters = runCatching { adminRepository.getStorefrontBoosters() }.getOrElse { emptyList() }
                    val tasks = runCatching { adminRepository.getEcosystemTasks() }.getOrElse { emptyList() }
                    val adminBoosters = runCatching { adminRepository.listAdminBoosters() }.getOrElse { emptyList() }
                    val adminTasks = runCatching { adminRepository.listAdminTasks() }.getOrElse { emptyList() }
                    _uiState.update { state ->
                        state.copy(
                            cardsState = if (cards.isEmpty()) UiState.Empty else UiState.Success(cards),
                            storefrontBoosters = boosters,
                            ecosystemTasks = tasks,
                            adminBoosters = adminBoosters,
                            adminTasks = adminTasks
                        )
                    }
                }
        }
    }

    fun showCreateCardDialog() {
        _uiState.value = _uiState.value.copy(showCreateCardDialog = true)
    }

    fun dismissCreateCardDialog() {
        _uiState.value = _uiState.value.copy(showCreateCardDialog = false)
    }

    fun createCard(
        id: String,
        name: String,
        rarity: CardRarity,
        top: Int,
        bottom: Int,
        left: Int,
        right: Int,
        artworkUrl: String?
    ) {
        viewModelScope.launch {
            try {
                adminRepository.createCard(id, name, rarity, top, bottom, left, right, artworkUrl)
                _uiState.value = _uiState.value.copy(showCreateCardDialog = false)
                loadAll()
            } catch (e: Exception) {
                debugLogger.log(
                    tag = "AdminPanelViewModel",
                    message = buildString {
                        appendLine("createCard error: ${e.message}")
                        appendLine("Stack: ${e.stackTraceToString()}")
                    }
                )
            }
        }
    }

    fun unlockCard(cardId: String) {
        viewModelScope.launch {
            try {
                adminRepository.unlockCard(cardId)
                _uiState.update { state ->
                    val updated = (state.cardsState as? UiState.Success)?.data?.map { card ->
                        if (card.id == cardId) card.copy(isLocked = false) else card
                    } ?: return@update state
                    state.copy(cardsState = UiState.Success(updated))
                }
            } catch (e: Exception) {
                debugLogger.log(
                    tag = "AdminPanelViewModel",
                    message = buildString {
                        appendLine("unlockCard error: ${e.message}")
                        appendLine("Stack: ${e.stackTraceToString()}")
                    }
                )
            }
        }
    }

    fun updateCard(cardId: String, top: Int, bottom: Int, left: Int, right: Int, reason: String) {
        viewModelScope.launch {
            try {
                val session = authSessionDataStore.sessionFlow.first()
                val authorId = session?.userId ?: "unknown"
                adminRepository.updateCard(cardId, top, bottom, left, right, authorId, reason)
                loadAll()
            } catch (e: Exception) {
                debugLogger.log(
                    tag = "AdminPanelViewModel",
                    message = buildString {
                        appendLine("updateCard error: ${e.message}")
                        appendLine("Stack: ${e.stackTraceToString()}")
                    }
                )
            }
        }
    }

    fun showCreateBoosterDialog() {
        _uiState.value = _uiState.value.copy(showBoosterDialog = true, editingBooster = null)
    }

    fun showEditBoosterDialog(booster: AdminBoosterResponseDto) {
        _uiState.value = _uiState.value.copy(showBoosterDialog = true, editingBooster = booster)
    }

    fun dismissBoosterDialog() {
        _uiState.value = _uiState.value.copy(showBoosterDialog = false, editingBooster = null, boosterErrorMessage = null)
    }

    fun proceedToDropPool(draft: BoosterDraft) {
        _uiState.value = _uiState.value.copy(
            showBoosterDialog = false,
            editingBooster = null,
            boosterErrorMessage = null,
            showDropPoolDialog = true,
            dropPoolBooster = null,
            dropPoolDraft = draft,
            dropPoolEntries = emptyList(),
            dropPoolSaveState = UiState.Success(Unit)
        )
    }

    fun upsertBooster(
        id: String?,
        name: String,
        description: String?,
        priceCoins: Int,
        cardsPerPack: Int,
        guaranteedCards: Int,
        enabled: Boolean,
        displayOrder: Int
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(boosterErrorMessage = null) }
            val cardIds = runCatching { adminRepository.getDropPool(id!!).map { it.cardId } }.getOrElse {
                _uiState.update { state -> state.copy(boosterErrorMessage = "Не удалось загрузить пул карт: ${it.message}") }
                return@launch
            }
            when (val result = adminRepository.upsertBooster(id, name, description, priceCoins, cardsPerPack, guaranteedCards, cardIds, enabled, displayOrder)) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(showBoosterDialog = false, editingBooster = null, boosterErrorMessage = null)
                    loadAll()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(boosterErrorMessage = result.message) }
                }
                is ApiResult.NetworkError -> {
                    _uiState.update { it.copy(boosterErrorMessage = ErrorMapper.mapNetworkError(result.throwable)) }
                }
            }
        }
    }

    fun showCreateTaskDialog() {
        _uiState.value = _uiState.value.copy(showTaskDialog = true, editingTask = null)
    }

    fun showEditTaskDialog(task: AdminEcosystemTaskResponseDto) {
        _uiState.value = _uiState.value.copy(showTaskDialog = true, editingTask = task)
    }

    fun dismissTaskDialog() {
        _uiState.value = _uiState.value.copy(showTaskDialog = false, editingTask = null)
    }

    fun upsertTask(
        id: String?,
        title: String,
        description: String?,
        actionLabel: String,
        rewardCoins: Int,
        targetProgress: Int,
        simulationProgressStep: Int,
        enabled: Boolean,
        displayOrder: Int
    ) {
        viewModelScope.launch {
            try {
                adminRepository.upsertTask(id, title, description, actionLabel, rewardCoins, targetProgress, simulationProgressStep, enabled, displayOrder)
                _uiState.value = _uiState.value.copy(showTaskDialog = false, editingTask = null)
                loadAll()
            } catch (e: Exception) {
                debugLogger.log(
                    tag = "AdminPanelViewModel",
                    message = buildString {
                        appendLine("upsertTask error: ${e.message}")
                        appendLine("Stack: ${e.stackTraceToString()}")
                    }
                )
            }
        }
    }

    fun showDropPoolDialog(booster: AdminBoosterResponseDto) {
        _uiState.value = _uiState.value.copy(
            showDropPoolDialog = true,
            dropPoolBooster = booster,
            dropPoolDraft = null,
            dropPoolEntries = emptyList(),
            dropPoolSaveState = UiState.Loading
        )
        viewModelScope.launch {
            val entries = adminRepository.getDropPool(booster.id)
            _uiState.update { it.copy(dropPoolEntries = entries, dropPoolSaveState = UiState.Success(Unit)) }
        }
    }

    fun dismissDropPoolDialog() {
        _uiState.value = _uiState.value.copy(
            showDropPoolDialog = false,
            dropPoolBooster = null,
            dropPoolDraft = null,
            dropPoolEntries = emptyList()
        )
    }

    fun saveDropPool(entries: List<DropPoolEntryRequestDto>) {
        val booster = _uiState.value.dropPoolBooster
        val draft = _uiState.value.dropPoolDraft
        if (booster == null && draft == null) return
        viewModelScope.launch {
            _uiState.update { it.copy(dropPoolSaveState = UiState.Loading) }
            val boosterId = if (draft != null) {
                val cardIds = entries.map { it.cardId }.distinct()
                if (cardIds.isEmpty()) {
                    _uiState.update { it.copy(dropPoolSaveState = UiState.Error("Добавьте хотя бы одну карту в пул")) }
                    return@launch
                }
                when (val createResult = adminRepository.upsertBooster(
                    null, draft.name, draft.description, draft.priceCoins,
                    draft.cardsPerPack, draft.guaranteedCards, cardIds,
                    draft.enabled, draft.displayOrder
                )) {
                    is ApiResult.Success -> createResult.data.id
                    is ApiResult.Error -> {
                        _uiState.update { it.copy(dropPoolSaveState = UiState.Error(createResult.message)) }
                        return@launch
                    }
                    is ApiResult.NetworkError -> {
                        _uiState.update { it.copy(dropPoolSaveState = UiState.Error(ErrorMapper.mapNetworkError(createResult.throwable))) }
                        return@launch
                    }
                }
            } else {
                booster!!.id
            }
            when (val result = adminRepository.replaceDropPool(boosterId, entries)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            dropPoolEntries = result.data,
                            dropPoolSaveState = UiState.Success(Unit)
                        )
                    }
                    dismissDropPoolDialog()
                    loadAll()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(dropPoolSaveState = UiState.Error(result.message)) }
                }
                is ApiResult.NetworkError -> {
                    _uiState.update {
                        it.copy(
                            dropPoolSaveState = UiState.Error(
                                ErrorMapper.mapNetworkError(result.throwable)
                            )
                        )
                    }
                }
            }
        }
    }

    fun showSeasonDialog() {
        _uiState.value = _uiState.value.copy(showSeasonDialog = true, seasonErrorMessage = null)
    }

    fun showRolloverDialog() {
        _uiState.value = _uiState.value.copy(showRolloverDialog = true, seasonErrorMessage = null)
    }

    fun dismissSeasonDialog() {
        _uiState.value = _uiState.value.copy(showSeasonDialog = false, seasonErrorMessage = null)
    }

    fun dismissRolloverDialog() {
        _uiState.value = _uiState.value.copy(showRolloverDialog = false, seasonErrorMessage = null)
    }

    fun upsertSeason(name: String, startsAt: String, endsAt: String) {
        viewModelScope.launch {
            adminRepository.upsertSeason(name, startsAt, endsAt)
                .onSuccess {
                    dismissSeasonDialog()
                }
                .onFailure { e ->
                    _uiState.update { it.copy(seasonErrorMessage = e.message ?: "Ошибка") }
                }
        }
    }

    fun rolloverSeason(name: String, startsAt: String, endsAt: String) {
        viewModelScope.launch {
            adminRepository.rolloverSeason(name, startsAt, endsAt)
                .onSuccess {
                    dismissRolloverDialog()
                }
                .onFailure { e ->
                    _uiState.update { it.copy(seasonErrorMessage = e.message ?: "Ошибка") }
                }
        }
    }
}

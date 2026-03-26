package com.prod.prodfinal.feature.shop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.domain.model.BoosterPack
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.usecase.GetBoosterPacksUseCase
import com.prod.prodfinal.domain.usecase.GetPlayerProfileUseCase
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.usecase.PurchaseBoosterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val PURCHASE_ANIMATION_DELAY_MS = 800L

sealed class PurchaseState {
    data object Idle : PurchaseState()
    data object Purchasing : PurchaseState()
    data class Success(val cards: List<Card>) : PurchaseState()
    data object Error : PurchaseState()
}

@HiltViewModel
class ShopViewModel @Inject constructor(
    private val getBoosterPacksUseCase: GetBoosterPacksUseCase,
    private val getPlayerProfileUseCase: GetPlayerProfileUseCase,
    private val purchaseBoosterUseCase: PurchaseBoosterUseCase,
    private val debugLogger: DebugLogger
) : ViewModel() {

    private val _packsState = MutableStateFlow<UiState<List<BoosterPack>>>(UiState.Loading)
    val packsState: StateFlow<UiState<List<BoosterPack>>> = _packsState.asStateFlow()

    private val _playerCoins = MutableStateFlow(0)
    val playerCoins: StateFlow<Int> = _playerCoins.asStateFlow()

    private val _purchaseState = MutableStateFlow<PurchaseState>(PurchaseState.Idle)
    val purchaseState: StateFlow<PurchaseState> = _purchaseState.asStateFlow()

    init {
        loadPacks()
        viewModelScope.launch {
            getPlayerProfileUseCase().collect { player ->
                _playerCoins.value = player.coins
            }
        }
    }

    fun loadPacks() {
        viewModelScope.launch {
            getBoosterPacksUseCase()
                .onStart { _packsState.value = UiState.Loading }
                .catch { e ->
                    debugLogger.log(
                        tag = "ShopViewModel",
                        message = buildString {
                            appendLine("loadPacks error: ${e.message}")
                            appendLine("Stack: ${e.stackTraceToString()}")
                        }
                    )
                    _packsState.value = UiState.Error("load_failed")
                }
                .collect { packs ->
                    _packsState.value = if (packs.isEmpty()) UiState.Empty else UiState.Success(packs)
                }
        }
    }

    fun purchasePack(packId: String) {
        if (_purchaseState.value is PurchaseState.Purchasing) return
        viewModelScope.launch {
            _purchaseState.value = PurchaseState.Purchasing
            delay(PURCHASE_ANIMATION_DELAY_MS)
            purchaseBoosterUseCase(packId)
                .onSuccess { cards ->
                    _purchaseState.value = PurchaseState.Success(cards)
                    refreshCoins()
                }
                .onFailure { e ->
                    debugLogger.log(
                        tag = "ShopViewModel",
                        message = buildString {
                            appendLine("purchasePack error: ${e.message}")
                            appendLine("Stack: ${e.stackTraceToString()}")
                        }
                    )
                    _purchaseState.value = PurchaseState.Error
                }
        }
    }

    fun dismissPurchase() {
        _purchaseState.value = PurchaseState.Idle
    }

    fun refreshCoins() {
        viewModelScope.launch {
            getPlayerProfileUseCase().collect { player ->
                _playerCoins.value = player.coins
            }
        }
    }
}

package com.prod.prodfinal.feature.collection

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.repository.CardsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CardDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val cardsRepository: CardsRepository,
    private val debugLogger: DebugLogger
) : ViewModel() {

    private val cardId: String = savedStateHandle["cardId"] ?: ""

    private val _cardState = MutableStateFlow<UiState<Card>>(UiState.Loading)
    val cardState: StateFlow<UiState<Card>> = _cardState.asStateFlow()

    init {
        loadCard()
    }

    fun loadCard() {
        viewModelScope.launch {
            cardsRepository.getCardById(cardId)
                .catch { e ->
                    debugLogger.log(
                        tag = "CardDetailViewModel",
                        message = buildString {
                            appendLine("loadCard error: ${e.message}")
                            appendLine("Stack: ${e.stackTraceToString()}")
                        }
                    )
                    _cardState.value = UiState.Error("load_failed")
                }
                .collect { card -> _cardState.value = UiState.Success(card) }
        }
    }
}

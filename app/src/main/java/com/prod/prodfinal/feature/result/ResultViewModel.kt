package com.prod.prodfinal.feature.result

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.usecase.PersistMatchResultUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MatchResult(
    val isWin: Boolean,
    val playerScore: Int,
    val enemyScore: Int,
    val ratingChange: Int,
    val coinsReward: Int
)

@HiltViewModel
class ResultViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val persistMatchResultUseCase: PersistMatchResultUseCase,
    private val debugLogger: DebugLogger
) : ViewModel() {

    private val isWin: Boolean = savedStateHandle["won"] ?: false
    private val playerScore: Int = savedStateHandle["playerScore"] ?: 0
    private val enemyScore: Int = savedStateHandle["enemyScore"] ?: 0

    private val _result = MutableStateFlow(
        MatchResult(
            isWin = isWin,
            playerScore = playerScore,
            enemyScore = enemyScore,
            ratingChange = if (isWin) 25 else -15,
            coinsReward = if (isWin) 100 else 20
        )
    )
    val result: StateFlow<MatchResult> = _result.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val data = persistMatchResultUseCase(isWin)
                _result.value = MatchResult(
                    isWin = isWin,
                    playerScore = playerScore,
                    enemyScore = enemyScore,
                    ratingChange = data.ratingChange,
                    coinsReward = data.coinsEarned
                )
            } catch (e: Exception) {
                debugLogger.log(tag = "ResultViewModel", message = "persistMatchResult failed: ${e.message}")
            }
        }
    }
}

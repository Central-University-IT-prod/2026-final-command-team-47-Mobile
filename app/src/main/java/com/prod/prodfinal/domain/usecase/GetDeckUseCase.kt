package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.Deck
import com.prod.prodfinal.domain.repository.DeckRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetDeckUseCase @Inject constructor(
    private val repository: DeckRepository
) {
    operator fun invoke(id: String): Flow<Deck?> = repository.getDeck(id)
    fun getActiveDeck(): Flow<Deck> = repository.getActiveDeck()
}

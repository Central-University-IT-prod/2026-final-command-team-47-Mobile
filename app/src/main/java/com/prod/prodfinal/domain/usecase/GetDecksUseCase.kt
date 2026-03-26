package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.Deck
import com.prod.prodfinal.domain.repository.DeckRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetDecksUseCase @Inject constructor(
    private val repository: DeckRepository
) {
    operator fun invoke(): Flow<List<Deck>> = repository.getDecks()
}

package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.repository.DeckRepository
import javax.inject.Inject

class UpdateDeckUseCase @Inject constructor(
    private val repository: DeckRepository
) {
    operator fun invoke(deckId: String, name: String, cardIds: List<String>) =
        repository.saveDeck(deckId, name, cardIds)
}

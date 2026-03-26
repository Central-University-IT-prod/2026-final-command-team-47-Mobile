package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.repository.DeckRepository
import javax.inject.Inject

class SetActiveDeckUseCase @Inject constructor(
    private val repository: DeckRepository
) {
    operator fun invoke(deckId: String) = repository.setActiveDeckId(deckId)
}

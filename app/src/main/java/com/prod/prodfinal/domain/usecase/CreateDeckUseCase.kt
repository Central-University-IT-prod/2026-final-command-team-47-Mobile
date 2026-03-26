package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.repository.DeckRepository
import javax.inject.Inject

class CreateDeckUseCase @Inject constructor(
    private val repository: DeckRepository
) {
    suspend operator fun invoke(name: String): String = repository.createDeck(name)
}

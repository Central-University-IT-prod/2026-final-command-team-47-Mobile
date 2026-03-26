package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.repository.CardsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCardsUseCase @Inject constructor(
    private val repository: CardsRepository
) {
    operator fun invoke(): Flow<List<Card>> = repository.getCards()
}

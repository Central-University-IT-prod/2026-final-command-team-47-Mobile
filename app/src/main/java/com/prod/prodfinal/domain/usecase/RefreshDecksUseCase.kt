package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.repository.DeckRepository
import javax.inject.Inject

class RefreshDecksUseCase @Inject constructor(
    private val repository: DeckRepository
) {
    operator fun invoke() = repository.refresh()
}

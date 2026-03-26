package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.repository.ShopRepository
import javax.inject.Inject

class PurchaseBoosterUseCase @Inject constructor(
    private val repository: ShopRepository
) {
    suspend operator fun invoke(packId: String): Result<List<Card>> =
        repository.purchaseBooster(packId)
}

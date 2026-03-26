package com.prod.prodfinal.domain.repository

import com.prod.prodfinal.domain.model.BoosterPack
import com.prod.prodfinal.domain.model.Card
import kotlinx.coroutines.flow.Flow

interface ShopRepository {
    fun getBoosterPacks(): Flow<List<BoosterPack>>
    suspend fun purchaseBooster(packId: String): Result<List<Card>>
}

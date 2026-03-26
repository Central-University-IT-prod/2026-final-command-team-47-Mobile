package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.BoosterPack
import com.prod.prodfinal.domain.repository.ShopRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetBoosterPacksUseCase @Inject constructor(
    private val repository: ShopRepository
) {
    operator fun invoke(): Flow<List<BoosterPack>> = repository.getBoosterPacks()
}

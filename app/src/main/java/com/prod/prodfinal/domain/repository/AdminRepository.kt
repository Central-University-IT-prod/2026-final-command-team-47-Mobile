package com.prod.prodfinal.domain.repository

import com.prod.prodfinal.core.network.ApiResult
import com.prod.prodfinal.data.api.dto.shop.AdminBoosterResponseDto
import com.prod.prodfinal.data.api.dto.shop.AdminEcosystemTaskResponseDto
import com.prod.prodfinal.data.api.dto.shop.DropPoolEntryRequestDto
import com.prod.prodfinal.data.api.dto.shop.DropPoolEntryResponseDto
import com.prod.prodfinal.domain.model.BoosterPack
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity
import com.prod.prodfinal.domain.model.EcosystemTask
import kotlinx.coroutines.flow.Flow

interface AdminRepository {
    fun getCards(): Flow<List<Card>>
    suspend fun createCard(
        id: String,
        name: String,
        rarity: CardRarity,
        top: Int,
        bottom: Int,
        left: Int,
        right: Int,
        artworkUrl: String?
    ): Card?
    suspend fun updateCard(
        cardId: String,
        top: Int,
        bottom: Int,
        left: Int,
        right: Int,
        authorId: String,
        reason: String
    )
    suspend fun unlockCard(cardId: String)
    suspend fun getStorefrontBoosters(): List<BoosterPack>
    suspend fun getEcosystemTasks(): List<EcosystemTask>
    suspend fun listAdminBoosters(): List<AdminBoosterResponseDto>
    suspend fun upsertBooster(
        id: String?,
        name: String,
        description: String?,
        priceCoins: Int,
        cardsPerPack: Int,
        guaranteedCards: Int,
        cardIds: List<String>,
        enabled: Boolean,
        displayOrder: Int
    ): ApiResult<AdminBoosterResponseDto>
    suspend fun getDropPool(boosterId: String): List<DropPoolEntryResponseDto>
    suspend fun replaceDropPool(
        boosterId: String,
        entries: List<DropPoolEntryRequestDto>
    ): ApiResult<List<DropPoolEntryResponseDto>>
    suspend fun listAdminTasks(): List<AdminEcosystemTaskResponseDto>
    suspend fun upsertTask(
        id: String?,
        title: String,
        description: String?,
        actionLabel: String,
        rewardCoins: Int,
        targetProgress: Int,
        simulationProgressStep: Int,
        enabled: Boolean,
        displayOrder: Int
    ): AdminEcosystemTaskResponseDto?

    suspend fun upsertSeason(name: String, startsAt: String, endsAt: String): Result<Unit>
    suspend fun rolloverSeason(name: String, startsAt: String, endsAt: String): Result<Unit>
}

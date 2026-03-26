package com.prod.prodfinal.data.repository

import com.prod.prodfinal.core.network.ApiResult
import com.prod.prodfinal.core.network.safeApiCall
import com.prod.prodfinal.data.api.CardsCatalogApi
import com.prod.prodfinal.data.api.PlayerApi
import com.prod.prodfinal.data.api.SeasonApi
import com.prod.prodfinal.data.api.ShopApi
import com.prod.prodfinal.data.api.dto.catalog.CreateCardRequestDto
import com.prod.prodfinal.data.api.dto.player.UnlockCardRequestDto
import com.prod.prodfinal.data.api.dto.catalog.PatchCardRequestDto
import com.prod.prodfinal.data.api.dto.shop.DropPoolEntryRequestDto
import com.prod.prodfinal.data.api.dto.shop.ReplaceDropPoolRequestDto
import com.prod.prodfinal.data.api.dto.shop.UpsertBoosterRequestDto
import com.prod.prodfinal.data.api.dto.season.AdminUpsertSeasonRequestDto
import com.prod.prodfinal.data.api.dto.shop.UpsertEcosystemTaskRequestDto
import com.prod.prodfinal.data.mock.MockAdminDataSource
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.model.BoosterPack
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity
import com.prod.prodfinal.domain.model.EcosystemTask
import com.prod.prodfinal.domain.repository.AdminRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class AdminRepositoryImpl @Inject constructor(
    private val cardsCatalogApi: CardsCatalogApi,
    private val playerApi: PlayerApi,
    private val shopApi: ShopApi,
    private val seasonApi: SeasonApi,
    private val cardsRefreshTrigger: CardsRefreshTrigger,
    private val mockAdminDataSource: MockAdminDataSource,
    private val debugLogger: DebugLogger
) : AdminRepository {

    override fun getCards(): Flow<List<Card>> = flow {
        val catalogResult = safeApiCall(debugLogger, "AdminRepo") {
            cardsCatalogApi.getCards(limit = 100)
        }
        val ownedIds = runCatching {
            (safeApiCall(debugLogger, "AdminRepo") { playerApi.getPlayerCards() } as? ApiResult.Success)
                ?.data?.map { it.id }?.toSet() ?: emptySet()
        }.getOrElse { emptySet() }
        when (catalogResult) {
            is ApiResult.Success -> emit(catalogResult.data.map { it.toDomain(isLocked = it.id !in ownedIds) })
            is ApiResult.Error -> {
                debugLogger.log("getCards error ${catalogResult.code}: ${catalogResult.message}", "AdminRepo")
                emit(emptyList())
            }
            is ApiResult.NetworkError -> {
                debugLogger.log("getCards network error: ${catalogResult.throwable.message}", "AdminRepo")
                emit(emptyList())
            }
        }
    }

    override suspend fun createCard(
        id: String,
        name: String,
        rarity: CardRarity,
        top: Int,
        bottom: Int,
        left: Int,
        right: Int,
        artworkUrl: String?
    ): Card? {
        val result = safeApiCall(debugLogger, "AdminRepo") {
            cardsCatalogApi.createCard(
                CreateCardRequestDto(
                    id = id,
                    name = name,
                    rarity = rarity.name,
                    topPower = top,
                    rightPower = right,
                    bottomPower = bottom,
                    leftPower = left,
                    artworkUrl = artworkUrl
                )
            )
        }
        return when (result) {
            is ApiResult.Success -> {
                cardsRefreshTrigger.emit()
                result.data.toDomain()
            }
            is ApiResult.Error -> {
                debugLogger.log("createCard error ${result.code}: ${result.message}", "AdminRepo")
                null
            }
            is ApiResult.NetworkError -> {
                debugLogger.log("createCard network error: ${result.throwable.message}", "AdminRepo")
                null
            }
        }
    }

    override suspend fun updateCard(
        cardId: String,
        top: Int,
        bottom: Int,
        left: Int,
        right: Int,
        authorId: String,
        reason: String
    ) {
        val result = safeApiCall(debugLogger, "AdminRepo") {
            cardsCatalogApi.patchCard(
                cardId,
                PatchCardRequestDto(
                    topPower = top,
                    rightPower = right,
                    bottomPower = bottom,
                    leftPower = left,
                    authorId = authorId,
                    reason = reason
                )
            )
        }
        when (result) {
            is ApiResult.Success -> cardsRefreshTrigger.emit()
            is ApiResult.Error -> debugLogger.log(
                "updateCard error ${result.code}: ${result.message}", "AdminRepo"
            )
            is ApiResult.NetworkError -> debugLogger.log(
                "updateCard network error: ${result.throwable.message}", "AdminRepo"
            )
        }
    }

    override suspend fun unlockCard(cardId: String) {
        val result = safeApiCall(debugLogger, "AdminRepo") {
            playerApi.unlockCard(UnlockCardRequestDto(cardId = cardId))
        }
        when (result) {
            is ApiResult.Success -> cardsRefreshTrigger.emit()
            is ApiResult.Error -> debugLogger.log(
                "unlockCard error ${result.code}: ${result.message}", "AdminRepo"
            )
            is ApiResult.NetworkError -> debugLogger.log(
                "unlockCard network error: ${result.throwable.message}", "AdminRepo"
            )
        }
    }

    override suspend fun getStorefrontBoosters(): List<BoosterPack> {
        return when (val result = safeApiCall(debugLogger, "AdminRepo") { shopApi.getStorefront() }) {
            is ApiResult.Success -> result.data.map { it.toBoosterPack() }
            is ApiResult.Error -> {
                debugLogger.log("getStorefront error ${result.code}: ${result.message}", "AdminRepo")
                emptyList()
            }
            is ApiResult.NetworkError -> {
                debugLogger.log("getStorefront network error: ${result.throwable.message}", "AdminRepo")
                emptyList()
            }
        }
    }

    override suspend fun getEcosystemTasks(): List<EcosystemTask> {
        return when (val result = safeApiCall(debugLogger, "AdminRepo") { shopApi.getTasks() }) {
            is ApiResult.Success -> result.data.map { it.toDomain() }
            is ApiResult.Error -> {
                debugLogger.log("getTasks error ${result.code}: ${result.message}", "AdminRepo")
                emptyList()
            }
            is ApiResult.NetworkError -> {
                debugLogger.log("getTasks network error: ${result.throwable.message}", "AdminRepo")
                emptyList()
            }
        }
    }

    override suspend fun listAdminBoosters(): List<com.prod.prodfinal.data.api.dto.shop.AdminBoosterResponseDto> {
        return when (val result = safeApiCall(debugLogger, "AdminRepo") {
            shopApi.listAdminBoosters()
        }) {
            is ApiResult.Success -> result.data
            is ApiResult.Error -> {
                debugLogger.log("listAdminBoosters error ${result.code}: ${result.message}", "AdminRepo")
                emptyList()
            }
            is ApiResult.NetworkError -> {
                debugLogger.log("listAdminBoosters network error: ${result.throwable.message}", "AdminRepo")
                emptyList()
            }
        }
    }

    override suspend fun upsertBooster(
        id: String?,
        name: String,
        description: String?,
        priceCoins: Int,
        cardsPerPack: Int,
        guaranteedCards: Int,
        cardIds: List<String>,
        enabled: Boolean,
        displayOrder: Int
    ): ApiResult<com.prod.prodfinal.data.api.dto.shop.AdminBoosterResponseDto> {
        val result = safeApiCall(debugLogger, "AdminRepo") {
            shopApi.upsertBooster(
                UpsertBoosterRequestDto(
                    id = id,
                    name = name,
                    description = description,
                    priceCoins = priceCoins,
                    cardsPerPack = cardsPerPack,
                    guaranteedCards = guaranteedCards,
                    cardIds = cardIds,
                    enabled = enabled,
                    displayOrder = displayOrder
                )
            )
        }
        return when (result) {
            is ApiResult.Success -> ApiResult.Success(result.data)
            is ApiResult.Error -> {
                debugLogger.log("upsertBooster error ${result.code}: ${result.message}", "AdminRepo")
                ApiResult.Error(result.code, result.message)
            }
            is ApiResult.NetworkError -> {
                debugLogger.log("upsertBooster network error: ${result.throwable.message}", "AdminRepo")
                ApiResult.NetworkError(result.throwable)
            }
        }
    }

    override suspend fun getDropPool(boosterId: String): List<com.prod.prodfinal.data.api.dto.shop.DropPoolEntryResponseDto> {
        return when (val result = safeApiCall(debugLogger, "AdminRepo") {
            shopApi.getDropPool(boosterId)
        }) {
            is ApiResult.Success -> result.data
            is ApiResult.Error -> {
                debugLogger.log("getDropPool error ${result.code}: ${result.message}", "AdminRepo")
                emptyList()
            }
            is ApiResult.NetworkError -> {
                debugLogger.log("getDropPool network error: ${result.throwable.message}", "AdminRepo")
                emptyList()
            }
        }
    }

    override suspend fun replaceDropPool(
        boosterId: String,
        entries: List<DropPoolEntryRequestDto>
    ): ApiResult<List<com.prod.prodfinal.data.api.dto.shop.DropPoolEntryResponseDto>> {
        val result = safeApiCall(debugLogger, "AdminRepo") {
            shopApi.replaceDropPool(boosterId, ReplaceDropPoolRequestDto(entries = entries))
        }
        return when (result) {
            is ApiResult.Success -> ApiResult.Success(result.data)
            is ApiResult.Error -> {
                debugLogger.log("replaceDropPool error ${result.code}: ${result.message}", "AdminRepo")
                ApiResult.Error(result.code, result.message)
            }
            is ApiResult.NetworkError -> {
                debugLogger.log("replaceDropPool network error: ${result.throwable.message}", "AdminRepo")
                ApiResult.NetworkError(result.throwable)
            }
        }
    }

    override suspend fun listAdminTasks(): List<com.prod.prodfinal.data.api.dto.shop.AdminEcosystemTaskResponseDto> {
        return when (val result = safeApiCall(debugLogger, "AdminRepo") {
            shopApi.listAdminTasks()
        }) {
            is ApiResult.Success -> result.data
            is ApiResult.Error -> {
                debugLogger.log("listAdminTasks error ${result.code}: ${result.message}", "AdminRepo")
                emptyList()
            }
            is ApiResult.NetworkError -> {
                debugLogger.log("listAdminTasks network error: ${result.throwable.message}", "AdminRepo")
                emptyList()
            }
        }
    }

    override suspend fun upsertTask(
        id: String?,
        title: String,
        description: String?,
        actionLabel: String,
        rewardCoins: Int,
        targetProgress: Int,
        simulationProgressStep: Int,
        enabled: Boolean,
        displayOrder: Int
    ): com.prod.prodfinal.data.api.dto.shop.AdminEcosystemTaskResponseDto? {
        val result = safeApiCall(debugLogger, "AdminRepo") {
            shopApi.upsertTask(
                UpsertEcosystemTaskRequestDto(
                    id = id?.takeIf { it.isNotBlank() },
                    title = title,
                    description = description?.takeIf { it.isNotBlank() } ?: "—",
                    actionLabel = actionLabel,
                    rewardCoins = rewardCoins,
                    targetProgress = targetProgress,
                    simulationProgressStep = simulationProgressStep,
                    enabled = enabled,
                    displayOrder = displayOrder
                )
            )
        }
        return when (result) {
            is ApiResult.Success -> result.data
            is ApiResult.Error -> {
                debugLogger.log("upsertTask error ${result.code}: ${result.message}", "AdminRepo")
                null
            }
            is ApiResult.NetworkError -> {
                debugLogger.log("upsertTask network error: ${result.throwable.message}", "AdminRepo")
                null
            }
        }
    }

    override suspend fun upsertSeason(name: String, startsAt: String, endsAt: String): Result<Unit> {
        return runCatching {
            seasonApi.upsertSeason(
                AdminUpsertSeasonRequestDto(name = name, startsAt = startsAt, endsAt = endsAt)
            )
        }.map { }
    }

    override suspend fun rolloverSeason(name: String, startsAt: String, endsAt: String): Result<Unit> {
        return runCatching {
            seasonApi.rolloverSeason(
                AdminUpsertSeasonRequestDto(name = name, startsAt = startsAt, endsAt = endsAt)
            )
        }.map { }
    }
}

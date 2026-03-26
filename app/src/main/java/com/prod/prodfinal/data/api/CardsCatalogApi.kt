package com.prod.prodfinal.data.api

import com.prod.prodfinal.data.api.dto.HealthResponseDto
import com.prod.prodfinal.data.api.dto.catalog.CardResponseDto
import com.prod.prodfinal.data.api.dto.catalog.CreateCardRequestDto
import com.prod.prodfinal.data.api.dto.catalog.PatchCardRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CardsCatalogApi {

    @GET("api/v1/health")
    suspend fun health(): HealthResponseDto

    @GET("api/v1/cards")
    suspend fun getCards(
        @Query("rarity") rarity: String? = null,
        @Query("query") query: String? = null,
        @Query("limit") limit: Int = 100,
        @Query("offset") offset: Int = 0
    ): List<CardResponseDto>

    @GET("api/v1/cards/{cardId}")
    suspend fun getCardById(@Path("cardId") cardId: String): CardResponseDto

    /** Batch fetch cards by IDs — up to 20 IDs, comma-separated. */
    @GET("api/v1/cards/batch")
    suspend fun getCardsByIds(@Query("ids") ids: String): List<CardResponseDto>

    @POST("api/v1/admin/cards")
    suspend fun createCard(@Body request: CreateCardRequestDto): CardResponseDto

    @PATCH("api/v1/admin/cards/{cardId}")
    suspend fun patchCard(
        @Path("cardId") cardId: String,
        @Body request: PatchCardRequestDto
    ): CardResponseDto
}

package com.prod.prodfinal.data.api

import com.prod.prodfinal.data.api.dto.HealthResponseDto
import com.prod.prodfinal.data.api.dto.shop.AdminBoosterResponseDto
import com.prod.prodfinal.data.api.dto.shop.AdminEcosystemTaskResponseDto
import com.prod.prodfinal.data.api.dto.shop.DropPoolEntryResponseDto
import com.prod.prodfinal.data.api.dto.shop.EcosystemTaskResponseDto
import com.prod.prodfinal.data.api.dto.shop.PurchaseBoosterResponseDto
import com.prod.prodfinal.data.api.dto.shop.ReplaceDropPoolRequestDto
import com.prod.prodfinal.data.api.dto.shop.SimulateTaskResponseDto
import com.prod.prodfinal.data.api.dto.shop.StorefrontBoosterResponseDto
import com.prod.prodfinal.data.api.dto.shop.TaskClaimResponseDto
import com.prod.prodfinal.data.api.dto.shop.UpsertBoosterRequestDto
import com.prod.prodfinal.data.api.dto.shop.UpsertEcosystemTaskRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PUT
import retrofit2.http.POST
import retrofit2.http.Path

interface ShopApi {

    @GET("api/v1/health")
    suspend fun health(): HealthResponseDto

    /** Public storefront — no auth required. */
    @GET("api/v1/shop/storefront")
    suspend fun getStorefront(): List<StorefrontBoosterResponseDto>

    /** Purchase booster — requires Bearer JWT. X-Request-Id optional for idempotency. */
    @POST("api/v1/shop/boosters/{boosterId}/purchase")
    suspend fun purchaseBooster(
        @Path("boosterId") boosterId: String,
        @Header("X-Request-Id") requestId: String? = null
    ): PurchaseBoosterResponseDto

    /** Get ecosystem tasks — requires Bearer JWT. */
    @GET("api/v1/ecosystem/tasks")
    suspend fun getTasks(): List<EcosystemTaskResponseDto>

    /** Simulate task progress — requires Bearer JWT. */
    @POST("api/v1/ecosystem/tasks/{taskId}/simulate")
    suspend fun simulateTask(@Path("taskId") taskId: String): SimulateTaskResponseDto

    /** Claim task reward — requires Bearer JWT. X-Request-Id for idempotency. */
    @POST("api/v1/ecosystem/tasks/{taskId}/claim")
    suspend fun claimTask(
        @Path("taskId") taskId: String,
        @Header("X-Request-Id") requestId: String
    ): TaskClaimResponseDto

    /** Admin: list boosters — requires Bearer JWT. */
    @GET("api/v1/admin/shop/boosters")
    suspend fun listAdminBoosters(): List<AdminBoosterResponseDto>

    /** Admin: create or update booster — requires Bearer JWT. */
    @POST("api/v1/admin/shop/boosters")
    suspend fun upsertBooster(@Body request: UpsertBoosterRequestDto): AdminBoosterResponseDto

    /** Admin: get booster drop pool — requires Bearer JWT. */
    @GET("api/v1/admin/shop/boosters/{boosterId}/drop-pool")
    suspend fun getDropPool(@Path("boosterId") boosterId: String): List<DropPoolEntryResponseDto>

    /** Admin: replace booster drop pool — requires Bearer JWT. */
    @PUT("api/v1/admin/shop/boosters/{boosterId}/drop-pool")
    suspend fun replaceDropPool(
        @Path("boosterId") boosterId: String,
        @Body request: ReplaceDropPoolRequestDto
    ): List<DropPoolEntryResponseDto>

    /** Admin: list ecosystem tasks — requires Bearer JWT. */
    @GET("api/v1/admin/ecosystem/tasks")
    suspend fun listAdminTasks(): List<AdminEcosystemTaskResponseDto>

    /** Admin: create or update ecosystem task — requires Bearer JWT. */
    @POST("api/v1/admin/ecosystem/tasks")
    suspend fun upsertTask(@Body request: UpsertEcosystemTaskRequestDto): AdminEcosystemTaskResponseDto
}

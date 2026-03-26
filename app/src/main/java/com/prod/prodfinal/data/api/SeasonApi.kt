package com.prod.prodfinal.data.api

import com.prod.prodfinal.data.api.dto.season.AdminSeasonResponseDto
import com.prod.prodfinal.data.api.dto.season.AdminUpsertSeasonRequestDto
import com.prod.prodfinal.data.api.dto.season.CurrentSeasonResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface SeasonApi {

    @GET("api/v1/season/current")
    suspend fun getCurrentSeason(
        @Query("topSize") topSize: Int = 50
    ): CurrentSeasonResponseDto

    @PUT("api/v1/admin/season")
    suspend fun upsertSeason(@Body request: AdminUpsertSeasonRequestDto): AdminSeasonResponseDto

    @POST("api/v1/admin/season/rollover")
    suspend fun rolloverSeason(@Body request: AdminUpsertSeasonRequestDto): AdminSeasonResponseDto
}

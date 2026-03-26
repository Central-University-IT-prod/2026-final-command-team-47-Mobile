package com.prod.prodfinal.data.api

import com.prod.prodfinal.data.api.dto.CompleteTaskResponseDto
import com.prod.prodfinal.data.api.dto.HealthResponseDto
import com.prod.prodfinal.data.api.dto.LeaderboardEntryDto
import com.prod.prodfinal.data.api.dto.MakeMoveRequestDto
import com.prod.prodfinal.data.api.dto.MatchmakingResponseDto
import com.prod.prodfinal.data.api.dto.CancelMatchmakingResponseDto
import com.prod.prodfinal.data.api.dto.MatchFindRequestDto
import com.prod.prodfinal.data.api.dto.MatchResponseDto
import com.prod.prodfinal.data.api.dto.MatchResultDto
import com.prod.prodfinal.data.api.dto.PersistMatchResultRequestDto
import com.prod.prodfinal.data.api.dto.SeasonResponseDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface MatchApi {

    @POST("api/v1/matches/find")
    suspend fun findMatch(
        @Body request: MatchFindRequestDto
    ): MatchmakingResponseDto

    /** Removes player from matchmaking queue. Per OpenAPI: DELETE /api/v1/matches/matchmaking */
    @DELETE("api/v1/matches/matchmaking")
    suspend fun cancelMatchmaking(): CancelMatchmakingResponseDto

    @GET("api/v1/matches/{matchId}")
    suspend fun getMatch(@Path("matchId") matchId: String): MatchResponseDto

    @GET("api/v1/matches/active")
    suspend fun getActiveMatches(): List<MatchResponseDto>

    @POST("api/v1/matches/{matchId}/moves")
    suspend fun makeMove(
        @Path("matchId") matchId: String,
        @Body request: MakeMoveRequestDto
    ): MatchResponseDto

    // NOTE: /api/v1/matches/{matchId}/join is DEPRECATED — do NOT use
    @DELETE("api/v1/matches/{matchId}/cancel")
    suspend fun cancelMatch(
        @Path("matchId") matchId: String,
        @Query("playerId") playerId: String
    ): MatchResponseDto

    @POST("api/v1/matches/{matchId}/result")
    suspend fun persistMatchResult(
        @Path("matchId") matchId: String,
        @Body request: PersistMatchResultRequestDto
    ): MatchResultDto

    @GET("api/v1/health")
    suspend fun health(): HealthResponseDto

    // Season & Leaderboard
    @GET("api/v1/season/current")
    suspend fun getCurrentSeason(): SeasonResponseDto

    @GET("api/v1/leaderboard")
    suspend fun getLeaderboard(@Query("limit") limit: Int = 50): List<LeaderboardEntryDto>

    @POST("api/v1/season/tasks/{taskId}/complete")
    suspend fun completeSeasonTask(@Path("taskId") taskId: String): CompleteTaskResponseDto
}

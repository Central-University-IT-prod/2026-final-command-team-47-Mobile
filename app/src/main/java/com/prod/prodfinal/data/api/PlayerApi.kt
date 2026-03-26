package com.prod.prodfinal.data.api

import com.prod.prodfinal.data.api.dto.HealthResponseDto
import com.prod.prodfinal.data.api.dto.catalog.CardResponseDto
import com.prod.prodfinal.data.api.dto.player.AddFriendRequestDto
import com.prod.prodfinal.data.api.dto.player.DeckResponseDto
import com.prod.prodfinal.data.api.dto.player.FriendProfileResponseDto
import com.prod.prodfinal.data.api.dto.player.LeaderboardResponseDto
import com.prod.prodfinal.data.api.dto.player.ProgressResponseDto
import com.prod.prodfinal.data.api.dto.player.FriendDto
import com.prod.prodfinal.data.api.dto.player.FriendRequestDto
import com.prod.prodfinal.data.api.dto.player.LoginRequestDto
import com.prod.prodfinal.data.api.dto.player.UnlockCardRequestDto
import com.prod.prodfinal.data.api.dto.player.RefreshTokenRequestDto
import com.prod.prodfinal.data.api.dto.player.RegisterRequestDto
import com.prod.prodfinal.data.api.dto.player.TokenResponseDto
import com.prod.prodfinal.data.api.dto.player.UpsertDeckRequestDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface PlayerApi {

    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequestDto): TokenResponseDto

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequestDto): TokenResponseDto

    @POST("api/v1/auth/token/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequestDto): TokenResponseDto

    @DELETE("api/v1/users/me")
    suspend fun deleteCurrentUser(): Unit

    @GET("api/v1/health")
    suspend fun health(): HealthResponseDto

    @GET("api/v1/progress")
    suspend fun getProgress(): ProgressResponseDto

    @GET("api/v1/cards")
    suspend fun getPlayerCards(): List<CardResponseDto>

    @POST("api/v1/cards")
    suspend fun unlockCard(@Body request: UnlockCardRequestDto)

    @GET("api/v1/decks")
    suspend fun getDecks(): List<DeckResponseDto>

    @POST("api/v1/decks")
    suspend fun createDeck(@Body request: UpsertDeckRequestDto): DeckResponseDto

    @PUT("api/v1/decks/{deckId}")
    suspend fun updateDeck(
        @Path("deckId") deckId: String,
        @Body request: UpsertDeckRequestDto
    ): DeckResponseDto

    @DELETE("api/v1/decks/{deckId}")
    suspend fun deleteDeck(@Path("deckId") deckId: String)

    @POST("api/v1/decks/{deckId}/activate")
    suspend fun activateDeck(@Path("deckId") deckId: String): DeckResponseDto

    // Friends
    @GET("api/v1/players/me/friends")
    suspend fun getFriends(): List<FriendDto>

    @POST("api/v1/players/me/friends")
    suspend fun addFriend(@Body request: AddFriendRequestDto): FriendRequestDto

    @DELETE("api/v1/players/me/friends/{friendId}")
    suspend fun removeFriend(@Path("friendId") friendId: String)

    // Friend requests — API has only incoming. Outgoing not in spec; return empty.
    @GET("api/v1/players/me/friend-requests/incoming")
    suspend fun getIncomingFriendRequests(): List<FriendRequestDto>

    @POST("api/v1/players/me/friend-requests/{requesterId}/accept")
    suspend fun acceptFriendRequest(@Path("requesterId") requesterId: String): FriendDto

    // Reject not in User Service API spec; kept for future backend support
    @POST("api/v1/players/me/friend-requests/{requesterId}/reject")
    suspend fun rejectFriendRequest(@Path("requesterId") requesterId: String)

    @GET("api/v1/players/me/friends/{friendId}/profile")
    suspend fun getFriendProfile(@Path("friendId") friendId: String): FriendProfileResponseDto

    @GET("api/v1/players/leaderboard")
    suspend fun getLeaderboard(
        @retrofit2.http.Query("username") username: String? = null,
        @retrofit2.http.Query("minRating") minRating: Int? = null,
        @retrofit2.http.Query("maxRating") maxRating: Int? = null,
        @retrofit2.http.Query("sortBy") sortBy: String? = "rating",
        @retrofit2.http.Query("sortDir") sortDir: String? = "desc",
        @retrofit2.http.Query("limit") limit: Int = 50,
        @retrofit2.http.Query("offset") offset: Int = 0
    ): LeaderboardResponseDto
}

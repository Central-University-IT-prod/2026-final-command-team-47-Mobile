package com.prod.prodfinal.core.network.di

import com.prod.prodfinal.core.network.ApiConstants
import com.prod.prodfinal.core.network.AuthInterceptor
import com.prod.prodfinal.core.network.RetryInterceptor
import com.prod.prodfinal.core.network.TokenRefreshInterceptor
import com.prod.prodfinal.core.network.di.RetryClient
import com.prod.prodfinal.core.network.di.SeasonRetrofit
import com.prod.prodfinal.debug.DebugLogInterceptor
import com.prod.prodfinal.debug.MockInterceptor
import com.prod.prodfinal.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.ConnectionPool
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    @RetryClient
    fun provideRetryOkHttpClient(
        authInterceptor: AuthInterceptor,
        debugLogInterceptor: DebugLogInterceptor,
        mockInterceptor: MockInterceptor
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(mockInterceptor)
        .addInterceptor(authInterceptor)
        .addInterceptor(RetryInterceptor())
        .addInterceptor(debugLogInterceptor)
        .applyDebugLogging()
        .connectionPool(ConnectionPool(5, 5, TimeUnit.MINUTES))
        .connectTimeout(ApiConstants.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(ApiConstants.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(ApiConstants.WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
        tokenRefreshInterceptor: TokenRefreshInterceptor,
        debugLogInterceptor: DebugLogInterceptor,
        mockInterceptor: MockInterceptor
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(mockInterceptor)
        .addInterceptor(authInterceptor)
        .addInterceptor(tokenRefreshInterceptor)
        .addInterceptor(RetryInterceptor())
        .addInterceptor(debugLogInterceptor)
        .applyDebugLogging()
        .connectionPool(ConnectionPool(5, 5, TimeUnit.MINUTES))
        .connectTimeout(ApiConstants.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(ApiConstants.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(ApiConstants.WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    /** Attaches HttpLoggingInterceptor only in debug builds — prevents token leakage in release. */
    private fun OkHttpClient.Builder.applyDebugLogging(): OkHttpClient.Builder = apply {
        if (BuildConfig.DEBUG) {
            addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
        }
    }

    @Provides
    @Singleton
    @MatchRetrofit
    fun provideMatchRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(ApiConstants.MATCH_SERVICE_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    @CardsRetrofit
    fun provideCardsRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(ApiConstants.CARDS_CATALOG_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    @PlayerRetrofit
    fun providePlayerRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(ApiConstants.PLAYER_SERVICE_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    @ShopRetrofit
    fun provideShopRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(ApiConstants.SHOP_SERVICE_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    @SeasonRetrofit
    fun provideSeasonRetrofit(
        okHttpClient: OkHttpClient,
        json: Json
    ): Retrofit {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(ApiConstants.SEASON_SERVICE_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }
}

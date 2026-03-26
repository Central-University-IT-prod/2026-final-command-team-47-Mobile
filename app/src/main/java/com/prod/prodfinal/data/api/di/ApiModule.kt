package com.prod.prodfinal.data.api.di

import com.prod.prodfinal.data.api.CardsCatalogApi
import com.prod.prodfinal.data.api.MatchApi
import com.prod.prodfinal.data.api.PlayerApi
import com.prod.prodfinal.data.api.SeasonApi
import com.prod.prodfinal.data.api.ShopApi
import com.prod.prodfinal.core.network.di.CardsRetrofit
import com.prod.prodfinal.core.network.di.MatchRetrofit
import com.prod.prodfinal.core.network.di.PlayerRetrofit
import com.prod.prodfinal.core.network.di.SeasonRetrofit
import com.prod.prodfinal.core.network.di.ShopRetrofit
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ApiModule {

    @Provides
    @Singleton
    fun provideCardsCatalogApi(@CardsRetrofit retrofit: Retrofit): CardsCatalogApi =
        retrofit.create(CardsCatalogApi::class.java)

    @Provides
    @Singleton
    fun providePlayerApi(@PlayerRetrofit retrofit: Retrofit): PlayerApi =
        retrofit.create(PlayerApi::class.java)

    @Provides
    @Singleton
    fun provideMatchApi(@MatchRetrofit retrofit: Retrofit): MatchApi =
        retrofit.create(MatchApi::class.java)

    @Provides
    @Singleton
    fun provideShopApi(@ShopRetrofit retrofit: Retrofit): ShopApi =
        retrofit.create(ShopApi::class.java)

    @Provides
    @Singleton
    fun provideSeasonApi(@SeasonRetrofit retrofit: Retrofit): SeasonApi =
        retrofit.create(SeasonApi::class.java)
}

package com.prod.prodfinal.domain.di

import com.prod.prodfinal.data.repository.AdminRepositoryImpl
import com.prod.prodfinal.data.repository.RealCardsRepositoryImpl
import com.prod.prodfinal.data.repository.RealDeckRepositoryImpl
import com.prod.prodfinal.data.repository.RealEcosystemRepositoryImpl
import com.prod.prodfinal.data.repository.RealLeaderboardRepositoryImpl
import com.prod.prodfinal.data.repository.RealFriendsRepositoryImpl
import com.prod.prodfinal.data.repository.LocalBotMatchRepository
import com.prod.prodfinal.data.repository.RealMatchRepositoryImpl
import com.prod.prodfinal.data.repository.RealProfileRepositoryImpl
import com.prod.prodfinal.data.repository.RealProgressRepositoryImpl
import com.prod.prodfinal.data.repository.RealSeasonRepositoryImpl
import com.prod.prodfinal.data.repository.RealShopRepositoryImpl
import com.prod.prodfinal.domain.repository.AdminRepository
import com.prod.prodfinal.domain.repository.CardsRepository
import com.prod.prodfinal.domain.repository.DeckRepository
import com.prod.prodfinal.domain.repository.EcosystemRepository
import com.prod.prodfinal.domain.repository.FriendsRepository
import com.prod.prodfinal.domain.repository.LeaderboardRepository
import com.prod.prodfinal.domain.repository.MatchRepository
import com.prod.prodfinal.domain.repository.ProfileRepository
import com.prod.prodfinal.domain.repository.ProgressRepository
import com.prod.prodfinal.domain.repository.SeasonRepository
import com.prod.prodfinal.domain.repository.ShopRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindProfileRepository(impl: RealProfileRepositoryImpl): ProfileRepository

    @Binds
    @Singleton
    abstract fun bindAdminRepository(impl: AdminRepositoryImpl): AdminRepository

    @Binds
    @Singleton
    abstract fun bindCardsRepository(impl: RealCardsRepositoryImpl): CardsRepository

    @Binds
    @Singleton
    abstract fun bindDeckRepository(impl: RealDeckRepositoryImpl): DeckRepository

    @Binds
    @Singleton
    abstract fun bindMatchRepository(impl: LocalBotMatchRepository): MatchRepository

    @Binds
    @Singleton
    abstract fun bindProgressRepository(impl: RealProgressRepositoryImpl): ProgressRepository

    @Binds
    @Singleton
    abstract fun bindLeaderboardRepository(impl: RealLeaderboardRepositoryImpl): LeaderboardRepository

    @Binds
    @Singleton
    abstract fun bindFriendsRepository(impl: RealFriendsRepositoryImpl): FriendsRepository

    @Binds
    @Singleton
    abstract fun bindShopRepository(impl: RealShopRepositoryImpl): ShopRepository

    @Binds
    @Singleton
    abstract fun bindSeasonRepository(impl: RealSeasonRepositoryImpl): SeasonRepository

    @Binds
    @Singleton
    abstract fun bindEcosystemRepository(impl: RealEcosystemRepositoryImpl): EcosystemRepository
}

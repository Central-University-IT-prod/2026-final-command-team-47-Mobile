package com.prod.prodfinal.data.local.di

import android.content.Context
import androidx.room.Room
import com.prod.prodfinal.data.local.GameDatabase
import com.prod.prodfinal.data.local.dao.CardDao
import com.prod.prodfinal.data.local.dao.DeckDao
import com.prod.prodfinal.data.local.dao.PlayerDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): GameDatabase {
        return Room.databaseBuilder(
            context,
            GameDatabase::class.java,
            "game_database"
        )
            .fallbackToDestructiveMigration(true)
            .build()
    }

    @Provides
    @Singleton
    fun provideCardDao(database: GameDatabase): CardDao = database.cardDao()

    @Provides
    @Singleton
    fun providePlayerDao(database: GameDatabase): PlayerDao = database.playerDao()

    @Provides
    @Singleton
    fun provideDeckDao(database: GameDatabase): DeckDao = database.deckDao()
}

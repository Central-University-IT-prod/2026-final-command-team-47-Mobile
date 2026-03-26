package com.prod.prodfinal.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.prod.prodfinal.data.local.converter.Converters
import com.prod.prodfinal.data.local.dao.CardDao
import com.prod.prodfinal.data.local.dao.DeckDao
import com.prod.prodfinal.data.local.dao.PlayerDao
import com.prod.prodfinal.data.local.dao.UserDao
import com.prod.prodfinal.data.local.entity.CardEntity
import com.prod.prodfinal.data.local.entity.DeckEntity
import com.prod.prodfinal.data.local.entity.PlayerEntity
import com.prod.prodfinal.data.local.entity.UserEntity

@Database(
    entities = [CardEntity::class, PlayerEntity::class, DeckEntity::class, UserEntity::class],
    version = 8,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class GameDatabase : RoomDatabase() {
    abstract fun cardDao(): CardDao
    abstract fun playerDao(): PlayerDao
    abstract fun deckDao(): DeckDao
    abstract fun userDao(): UserDao
}

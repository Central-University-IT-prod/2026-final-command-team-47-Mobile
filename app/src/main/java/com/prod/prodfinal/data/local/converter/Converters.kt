package com.prod.prodfinal.data.local.converter

import androidx.room.TypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Converters {

    @TypeConverter
    fun fromLongList(value: List<Long>): String = Json.encodeToString(value)

    @TypeConverter
    fun toLongList(value: String): List<Long> = Json.decodeFromString(value)
}

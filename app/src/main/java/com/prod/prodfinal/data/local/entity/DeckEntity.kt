package com.prod.prodfinal.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.prod.prodfinal.domain.model.Deck

@Entity(tableName = "decks")
data class DeckEntity(
    @PrimaryKey val id: Long,
    @ColumnInfo(name = "string_id") val stringId: String = "",
    val name: String,
    val cardIds: String,
    @ColumnInfo(name = "is_active") val isActive: Boolean = false
) {
    companion object {
        fun fromDomain(deck: Deck): DeckEntity = DeckEntity(
            id = deck.id.toLongOrNull() ?: deck.id.hashCode().toLong(),
            stringId = deck.id,
            name = deck.name,
            cardIds = deck.cards.joinToString(",") { it.id },
            isActive = deck.isActive
        )
    }
}

package com.prod.prodfinal.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity

@Entity(
    tableName = "cards",
    indices = [Index(value = ["rarity"]), Index(value = ["isLocked"])]
)
data class CardEntity(
    @PrimaryKey val id: String,
    val name: String,
    val rarity: String,
    val top: Int,
    val bottom: Int,
    val left: Int,
    val right: Int,
    val isLocked: Boolean = false,
    val artworkUrl: String? = null
) {
    fun toDomain(): Card = Card(
        id = id,
        name = name,
        top = top,
        bottom = bottom,
        left = left,
        right = right,
        rarity = CardRarity.valueOf(rarity),
        isLocked = isLocked,
        artworkUrl = artworkUrl
    )

    companion object {
        fun fromDomain(card: Card): CardEntity = CardEntity(
            id = card.id,
            name = card.name,
            rarity = card.rarity.name,
            top = card.top,
            bottom = card.bottom,
            left = card.left,
            right = card.right,
            isLocked = card.isLocked,
            artworkUrl = card.artworkUrl
        )
    }
}

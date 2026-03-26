package com.prod.prodfinal.feature.collection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.prod.prodfinal.core.design.theme.PRODFinalTheme
import com.prod.prodfinal.core.ui.components.CardView
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity
import org.junit.Rule
import org.junit.Test

class CollectionScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val testCards = listOf(
        Card("yandex", "Яндекс", top = 8, bottom = 8, left = 8, right = 8, rarity = CardRarity.EPIC),
        Card("avito", "Авито", top = 6, bottom = 6, left = 6, right = 6, rarity = CardRarity.RARE),
        Card("gosuslugi", "Госуслуги", top = 1, bottom = 1, left = 1, right = 1, rarity = CardRarity.COMMON)
    )

    @Test
    fun collectionScreen_displaysCards() {
        composeTestRule.setContent {
            PRODFinalTheme {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(testCards) { card ->
                        CardView(card = card)
                    }
                }
            }
        }

        composeTestRule.onNodeWithText("Яндекс").assertIsDisplayed()
        composeTestRule.onNodeWithText("Авито").assertIsDisplayed()
        composeTestRule.onNodeWithText("Госуслуги").assertIsDisplayed()
    }

    @Test
    fun collectionScreen_filterChipsWork() {
        composeTestRule.setContent {
            PRODFinalTheme {
                var selectedRarity by remember { mutableStateOf<CardRarity?>(null) }
                val filtered = selectedRarity?.let { r -> testCards.filter { it.rarity == r } } ?: testCards

                Column(modifier = Modifier.fillMaxSize()) {
                    FilterChip(selected = selectedRarity == null, onClick = { selectedRarity = null }, label = { Text("Все") })
                    CardRarity.entries.forEach { rarity ->
                        FilterChip(selected = selectedRarity == rarity, onClick = { selectedRarity = rarity }, label = { Text(rarity.name) })
                    }
                    LazyVerticalGrid(columns = GridCells.Fixed(2), contentPadding = PaddingValues(12.dp)) {
                        items(filtered) { card -> CardView(card = card) }
                    }
                }
            }
        }

        composeTestRule.onNodeWithText("Яндекс").assertIsDisplayed()

        composeTestRule.onNodeWithText("COMMON").performClick()
        composeTestRule.onNodeWithText("Госуслуги").assertIsDisplayed()
    }
}

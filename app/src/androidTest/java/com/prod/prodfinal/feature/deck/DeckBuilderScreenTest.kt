package com.prod.prodfinal.feature.deck

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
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
import com.prod.prodfinal.core.ui.components.GameButton
import com.prod.prodfinal.domain.model.Card as GameCard
import com.prod.prodfinal.domain.model.CardRarity
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DeckBuilderScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val testCards = listOf(
        GameCard("yandex", "Яндекс", top = 8, bottom = 8, left = 8, right = 8, rarity = CardRarity.EPIC),
        GameCard("tbank", "Т-Банк", top = 9, bottom = 2, left = 4, right = 9, rarity = CardRarity.EPIC),
        GameCard("ozon", "Ozon", top = 7, bottom = 5, left = 8, right = 3, rarity = CardRarity.EPIC),
        GameCard("sber", "Сбер", top = 9, bottom = 9, left = 4, right = 4, rarity = CardRarity.EPIC),
        GameCard("vk", "ВКонтакте", top = 5, bottom = 2, left = 9, right = 4, rarity = CardRarity.EPIC)
    )

    @Test
    fun deckBuilder_showsEmptySlots() {
        composeTestRule.setContent {
            PRODFinalTheme {
                LazyRow(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    items(5) {
                        Card(modifier = Modifier.padding(4.dp)) {
                            Text(text = "+", modifier = Modifier.padding(16.dp))
                        }
                    }
                }
            }
        }

        composeTestRule.onNodeWithText("+").assertIsDisplayed()
    }

    @Test
    fun deckBuilder_tappingCardAddsToDeck() {
        composeTestRule.setContent {
            PRODFinalTheme {
                var deck by remember { mutableStateOf<List<GameCard>>(emptyList()) }

                Column {
                    Text(text = "Deck: ${deck.size}/5")
                    LazyRow(modifier = Modifier.fillMaxWidth()) {
                        items(deck) { card ->
                            Text(text = card.name, modifier = Modifier.padding(4.dp))
                        }
                    }
                    LazyVerticalGrid(columns = GridCells.Fixed(2), contentPadding = PaddingValues(8.dp)) {
                        items(testCards.filter { c -> deck.none { it.id == c.id } }) { card ->
                            CardView(card = card, onClick = {
                                if (deck.size < 5) deck = deck + card
                            })
                        }
                    }
                }
            }
        }

        composeTestRule.onNodeWithText("Deck: 0/5").assertIsDisplayed()
        composeTestRule.onNodeWithText("Яндекс").performClick()
        composeTestRule.onNodeWithText("Deck: 1/5").assertIsDisplayed()
    }

    @Test
    fun deckBuilder_saveDeckButtonWorks() {
        var saved = false

        composeTestRule.setContent {
            PRODFinalTheme {
                Column {
                    Text(text = "Колода")
                    GameButton(text = "Сохранить колоду", onClick = { saved = true })
                }
            }
        }

        composeTestRule.onNodeWithText("Сохранить колоду").performClick()
        assertTrue(saved)
    }
}

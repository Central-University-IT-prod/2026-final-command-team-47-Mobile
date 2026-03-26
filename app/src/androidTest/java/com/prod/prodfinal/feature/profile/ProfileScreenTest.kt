package com.prod.prodfinal.feature.profile

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.prod.prodfinal.core.design.theme.PRODFinalTheme
import com.prod.prodfinal.domain.model.Player
import org.junit.Rule
import org.junit.Test

class ProfileScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val testPlayer = Player(
        id = "1",
        username = "CardMaster",
        avatarUrl = "https://example.com/avatar.png",
        rank = 5,
        rankTitle = "Золото",
        rating = 1250,
        wins = 28,
        losses = 14,
        winRate = 28f / 42,
        totalCards = 35,
        coins = 1500,
        matchesPlayed = 42
    )

    @Test
    fun profileScreen_displaysPlayerData() {
        composeTestRule.setContent {
            PRODFinalTheme {
                ProfileContent(
                    player = testPlayer,
                    onNavigateToProgress = {},
                    onNavigateToFriends = {},
                    onNavigateToShop = {},
                    onNavigateToEcosystem = {},
                    modifier = Modifier
                )
            }
        }

        composeTestRule.onNodeWithText("CardMaster").assertIsDisplayed()
        composeTestRule.onNodeWithText("1250").assertIsDisplayed()
        composeTestRule.onNodeWithText("1500").assertIsDisplayed()
        composeTestRule.onNodeWithText("42").assertIsDisplayed()
    }
}

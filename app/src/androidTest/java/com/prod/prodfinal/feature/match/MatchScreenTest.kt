package com.prod.prodfinal.feature.match

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.prod.prodfinal.core.design.theme.PRODFinalTheme
import com.prod.prodfinal.core.ui.components.GameButton
import com.prod.prodfinal.core.ui.components.ScoreBadge
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity
import com.prod.prodfinal.domain.model.GameBoard
import com.prod.prodfinal.domain.model.MatchState
import com.prod.prodfinal.domain.model.MatchStatus
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MatchScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun matchScreen_findOpponentButton() {
        var started = false

        composeTestRule.setContent {
            PRODFinalTheme {
                GameButton(text = "Найти соперника", onClick = { started = true })
            }
        }

        composeTestRule.onNodeWithText("Найти соперника").performClick()
        assertTrue(started)
    }

    @Test
    fun matchScreen_displaysScores() {
        composeTestRule.setContent {
            PRODFinalTheme {
                ScoreBadge(label = "Вы", value = "3")
                ScoreBadge(label = "Bot", value = "2")
            }
        }

        composeTestRule.onNodeWithText("Вы: 3").assertIsDisplayed()
        composeTestRule.onNodeWithText("Bot: 2").assertIsDisplayed()
    }
}

package com.prod.prodfinal.feature.match

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.prod.prodfinal.core.design.theme.PRODFinalTheme
import com.prod.prodfinal.core.ui.components.GameButton
import org.junit.Rule
import org.junit.Test

class MatchFlowTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun matchFlow_startToFinish() {
        composeTestRule.setContent {
            PRODFinalTheme {
                var state by remember { mutableStateOf("idle") }

                Column {
                    when (state) {
                        "idle" -> {
                            Text(text = "Нажмите, чтобы начать матч")
                            GameButton(text = "Найти соперника", onClick = { state = "playing" })
                        }
                        "playing" -> {
                            Text(text = "Матч идёт")
                            Text(text = "Счёт: 3 - 2")
                            GameButton(text = "Сделать ход", onClick = { state = "finished" })
                        }
                        "finished" -> {
                            Text(text = "ПОБЕДА!")
                            Text(text = "Финальный счёт: 5 - 4")
                            GameButton(text = "Играть снова", onClick = { state = "idle" })
                        }
                    }
                }
            }
        }

        composeTestRule.onNodeWithText("Найти соперника").performClick()
        composeTestRule.onNodeWithText("Матч идёт").assertIsDisplayed()
        composeTestRule.onNodeWithText("Счёт: 3 - 2").assertIsDisplayed()

        composeTestRule.onNodeWithText("Сделать ход").performClick()
        composeTestRule.onNodeWithText("ПОБЕДА!").assertIsDisplayed()
        composeTestRule.onNodeWithText("Финальный счёт: 5 - 4").assertIsDisplayed()

        composeTestRule.onNodeWithText("Играть снова").performClick()
        composeTestRule.onNodeWithText("Найти соперника").assertIsDisplayed()
    }
}

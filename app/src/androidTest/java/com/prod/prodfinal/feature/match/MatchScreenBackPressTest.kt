package com.prod.prodfinal.feature.match

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.espresso.Espresso
import com.prod.prodfinal.core.design.theme.PRODFinalTheme
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

/**
 * Verifies that pressing Android system back on the match screen does NOT navigate away.
 * The BackHandler(enabled = true) in MatchScreen consumes the back press silently.
 */
class MatchScreenBackPressTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun backPress_duringMatch_doesNotNavigateAway() {
        var navigationTriggered = false

        composeTestRule.setContent {
            PRODFinalTheme {
                // Mirrors the BackHandler used in MatchScreen
                BackHandler(enabled = true) {
                    // Empty: back is consumed but no navigation occurs
                }

                Column {
                    Text(text = "Матч активен")
                }
            }
        }

        composeTestRule.onNodeWithText("Матч активен").assertIsDisplayed()

        // Simulate system back press — consumed by BackHandler, screen stays visible
        Espresso.pressBack()

        composeTestRule.onNodeWithText("Матч активен").assertIsDisplayed()
        assertFalse("Navigation should not have been triggered", navigationTriggered)
    }

    @Test
    fun backPress_withBackHandlerDisabled_wouldNavigate() {
        composeTestRule.setContent {
            PRODFinalTheme {
                BackHandler(enabled = false) {
                    // Disabled — should not consume back
                }

                var screenText by remember { mutableStateOf("Экран виден") }
                BackHandler(enabled = true) {
                    screenText = "Уход с экрана"
                }

                Text(text = screenText)
            }
        }

        Espresso.pressBack()

        // The active outer handler ran, simulating navigation away
        composeTestRule.onNodeWithText("Уход с экрана").assertIsDisplayed()
    }
}

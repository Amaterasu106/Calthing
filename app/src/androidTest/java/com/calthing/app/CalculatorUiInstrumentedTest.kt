package com.calthing.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class CalculatorUiInstrumentedTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun endToEndCalculationAndThemeToggle() {
        composeRule.onNodeWithText("CALC(1)").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("7").performClick()
        composeRule.onNodeWithContentDescription("Multiply").performClick()
        composeRule.onNodeWithContentDescription("6").performClick()
        composeRule.onNodeWithContentDescription("Equals").performClick()

        composeRule.onNodeWithText("42").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Toggle Theme").performClick()
        composeRule.onNodeWithText("42").assertIsDisplayed()
    }
}

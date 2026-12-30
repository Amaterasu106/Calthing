package com.calthing.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.calthing.app.data.repository.HistoryRecord
import com.calthing.app.domain.CalculatorAction
import com.calthing.app.domain.CalculatorEngine
import com.calthing.app.domain.CalculatorState
import com.calthing.app.theme.CalthingTheme
import kotlinx.coroutines.flow.MutableSharedFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CalculatorScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun calculatorFlowPrecisionAndErrorRecovery() {
        val engine = CalculatorEngine(clock = { 1_700_000_000_000L })

        composeRule.setContent {
            var calcState by remember { mutableStateOf(CalculatorState()) }
            var history by remember { mutableStateOf(emptyList<HistoryRecord>()) }
            var isDark by remember { mutableStateOf(true) }
            var historyOpen by remember { mutableStateOf(false) }
            val events = remember { MutableSharedFlow<CalculatorUiEvent>() }

            CalthingTheme(darkTheme = isDark) {
                CalculatorScreen(
                    uiState = CalculatorUiState(
                        calculator = calcState,
                        history = history,
                        isDarkMode = isDark,
                        isHistorySheetOpen = historyOpen
                    ),
                    events = events,
                    onAction = { action ->
                        val out = engine.reduce(calcState, action)
                        calcState = out.state
                        out.completedCalculation?.let { done ->
                            history = listOf(
                                HistoryRecord(
                                    id = (history.size + 1).toLong(),
                                    expression = done.expression,
                                    result = done.result,
                                    timestampMillis = done.timestampMillis
                                )
                            ) + history
                        }
                        if (action is CalculatorAction.RestoreFromHistory) {
                            historyOpen = false
                        }
                    },
                    onToggleTheme = { isDark = !isDark },
                    onOpenHistory = { historyOpen = true },
                    onDismissHistory = { historyOpen = false },
                    onClearHistory = { history = emptyList() },
                    onUndoClearHistory = {}
                )
            }
        }

        // Verify brand header & status indicators
        composeRule.onNodeWithText("CALC(1)").assertIsDisplayed()
        composeRule.onNodeWithText("READY").assertIsDisplayed()
        composeRule.onNodeWithText("DOT//MATRIX").assertIsDisplayed()

        // 0.1 + 0.2 = 0.3
        composeRule.onNodeWithContentDescription("0").performClick()
        composeRule.onNodeWithContentDescription("Decimal Point").performClick()
        composeRule.onNodeWithContentDescription("1").performClick()
        composeRule.onNodeWithContentDescription("Add").performClick()
        composeRule.onNodeWithText("OP +").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("0").performClick()
        composeRule.onNodeWithContentDescription("Decimal Point").performClick()
        composeRule.onNodeWithContentDescription("2").performClick()
        composeRule.onNodeWithContentDescription("Equals").performClick()

        composeRule.onNodeWithText("0.3").assertIsDisplayed()
        composeRule.onNodeWithText("0.1 + 0.2 =").assertIsDisplayed()

        // Division by zero -> DIV/0 -> recover on digit
        composeRule.onNodeWithContentDescription("5").performClick()
        composeRule.onNodeWithContentDescription("Divide").performClick()
        composeRule.onNodeWithContentDescription("0").performClick()
        composeRule.onNodeWithContentDescription("Equals").performClick()

        composeRule.onNodeWithText("DIV/0").assertIsDisplayed()
        composeRule.onNodeWithText("ERR").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("9").performClick()
        composeRule.onNodeWithText("READY").assertIsDisplayed()

        // Open History sheet and verify record exists, then clear
        composeRule.onNodeWithContentDescription("Toggle History").performClick()
        composeRule.onNodeWithText("HISTORY").assertIsDisplayed()
        composeRule.onNodeWithText("= 0.3").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Clear History").performClick()
        composeRule.onNodeWithText("NO RECORDS YET").assertIsDisplayed()
    }
}

package com.calthing.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class CalculatorEngineTest {

    private val engine = CalculatorEngine(clock = { 1_700_000_000_000L })

    private fun runActions(vararg actions: CalculatorAction): EngineOutput {
        var output = EngineOutput(CalculatorState())
        for (action in actions) {
            output = engine.reduce(output.state, action)
        }
        return output
    }

    @Test
    fun bigDecimalAdditionExactZeroPointOnePlusZeroPointTwo() {
        val output = runActions(
            CalculatorAction.Digit(0),
            CalculatorAction.Decimal,
            CalculatorAction.Digit(1),
            CalculatorAction.Operator(CalcOperator.ADD),
            CalculatorAction.Digit(0),
            CalculatorAction.Decimal,
            CalculatorAction.Digit(2),
            CalculatorAction.Equals
        )
        assertEquals("0.3", output.state.displayValue)
        assertEquals("0.1 + 0.2 =", output.state.expressionPreview)
        assertEquals("READY", output.state.statusLabel)
        assertNotNull(output.completedCalculation)
        assertEquals("0.1 + 0.2", output.completedCalculation?.expression)
        assertEquals("0.3", output.completedCalculation?.result)
    }

    @Test
    fun divisionByZeroSetsErrorAndRecoversOnNextDigit() {
        val divZero = runActions(
            CalculatorAction.Digit(5),
            CalculatorAction.Operator(CalcOperator.DIVIDE),
            CalculatorAction.Digit(0),
            CalculatorAction.Equals
        )
        assertTrue(divZero.state.isError)
        assertEquals(CalculatorError.DIV_BY_ZERO, divZero.state.error)
        assertEquals("DIV/0", divZero.state.displayValue)
        assertEquals("ERR", divZero.state.statusLabel)
        assertNull(divZero.completedCalculation)

        val recovered = engine.reduce(divZero.state, CalculatorAction.Digit(7))
        assertFalse(recovered.state.isError)
        assertEquals("7", recovered.state.displayValue)
        assertEquals("READY", recovered.state.statusLabel)
    }

    @Test
    fun chainedOperatorEvaluationUpdatesLivePreview() {
        val mid = runActions(
            CalculatorAction.Digit(5),
            CalculatorAction.Operator(CalcOperator.ADD),
            CalculatorAction.Digit(3),
            CalculatorAction.Operator(CalcOperator.MULTIPLY)
        )
        assertEquals("8", mid.state.displayValue)
        assertEquals("8 ×", mid.state.expressionPreview)
        assertEquals("OP ×", mid.state.statusLabel)

        var output = engine.reduce(mid.state, CalculatorAction.Digit(2))
        output = engine.reduce(output.state, CalculatorAction.Equals)
        assertEquals("16", output.state.displayValue)
        assertEquals("8 × 2 =", output.state.expressionPreview)
    }

    @Test
    fun swappingOperatorBeforeSecondOperandUpdatesActiveOperator() {
        val output = runActions(
            CalculatorAction.Digit(9),
            CalculatorAction.Operator(CalcOperator.ADD),
            CalculatorAction.Operator(CalcOperator.SUBTRACT),
            CalculatorAction.Digit(4),
            CalculatorAction.Equals
        )
        assertEquals("5", output.state.displayValue)
        assertEquals("9 − 4 =", output.state.expressionPreview)
    }

    @Test
    fun percentStandaloneAndWithAddition() {
        val standalone = runActions(
            CalculatorAction.Digit(5),
            CalculatorAction.Digit(0),
            CalculatorAction.Percent
        )
        assertEquals("0.5", standalone.state.displayValue)

        val addedPercent = runActions(
            CalculatorAction.Digit(2),
            CalculatorAction.Digit(0),
            CalculatorAction.Digit(0),
            CalculatorAction.Operator(CalcOperator.ADD),
            CalculatorAction.Digit(1),
            CalculatorAction.Digit(0),
            CalculatorAction.Percent,
            CalculatorAction.Equals
        )
        assertEquals("220", addedPercent.state.displayValue)
    }

    @Test
    fun negateTogglesPositiveAndNegativeAndKeepsZeroClean() {
        val zeroNegated = runActions(CalculatorAction.Negate)
        assertEquals("0", zeroNegated.state.displayValue)

        val negated = runActions(
            CalculatorAction.Digit(4),
            CalculatorAction.Digit(2),
            CalculatorAction.Negate
        )
        assertEquals("-42", negated.state.displayValue)

        val unnegated = engine.reduce(negated.state, CalculatorAction.Negate)
        assertEquals("42", unnegated.state.displayValue)
    }

    @Test
    fun backspaceHandlesDigitsDecimalsAndNegativeSingleDigit() {
        val typed = runActions(
            CalculatorAction.Digit(1),
            CalculatorAction.Digit(2),
            CalculatorAction.Backspace
        )
        assertEquals("1", typed.state.displayValue)

        val singleNeg = runActions(
            CalculatorAction.Digit(5),
            CalculatorAction.Negate,
            CalculatorAction.Backspace
        )
        assertEquals("0", singleNeg.state.displayValue)
    }

    @Test
    fun repeatedEqualsContinuesOperation() {
        val first = runActions(
            CalculatorAction.Digit(5),
            CalculatorAction.Operator(CalcOperator.ADD),
            CalculatorAction.Digit(3),
            CalculatorAction.Equals
        )
        assertEquals("8", first.state.displayValue)

        val second = engine.reduce(first.state, CalculatorAction.Equals)
        assertEquals("11", second.state.displayValue)
        assertEquals("8 + 3 =", second.state.expressionPreview)
    }

    @Test
    fun numberFormatterCommasAndScientificNotation() {
        assertEquals("1,234,567", NumberFormatter.formatTypingInput("1234567"))
        assertEquals("1,234.", NumberFormatter.formatTypingInput("1234."))
        assertEquals("-1,234.50", NumberFormatter.formatTypingInput("-1234.50"))

        val large = NumberFormatter.formatResult(BigDecimal("1000000000000"))
        assertTrue(large.contains("E"))

        val tiny = NumberFormatter.formatResult(BigDecimal("0.00000005"))
        assertTrue(tiny.contains("E"))
    }

    @Test
    fun overflowProducesErrorAndRecoversOnDecimal() {
        // 1e14 ^ 2 = 1e28 (still within 1e300), multiply repeatedly to exceed 1e300
        var state = CalculatorState()
        state = engine.reduce(state, CalculatorAction.Digit(1)).state
        repeat(14) {
            state = engine.reduce(state, CalculatorAction.Digit(0)).state
        }
        repeat(23) {
            if (state.isError) return@repeat
            state = engine.reduce(state, CalculatorAction.Operator(CalcOperator.MULTIPLY)).state
            state = engine.reduce(state, CalculatorAction.Digit(1)).state
            repeat(14) {
                state = engine.reduce(state, CalculatorAction.Digit(0)).state
            }
            state = engine.reduce(state, CalculatorAction.Equals).state
        }
        assertTrue(state.isError)
        assertEquals(CalculatorError.OVERFLOW, state.error)
        assertEquals("ERROR", state.displayValue)

        val recovered = engine.reduce(state, CalculatorAction.Decimal)
        assertFalse(recovered.state.isError)
        assertEquals("0.", recovered.state.displayValue)
    }

    @Test
    fun restoreFromHistorySetsDisplayAndPreview() {
        val restored = runActions(
            CalculatorAction.RestoreFromHistory(
                expression = "12 × 5",
                result = "60"
            )
        )
        assertEquals("60", restored.state.displayValue)
        assertEquals("12 × 5 =", restored.state.expressionPreview)
        assertTrue(restored.state.isJustEvaluated)
    }
}

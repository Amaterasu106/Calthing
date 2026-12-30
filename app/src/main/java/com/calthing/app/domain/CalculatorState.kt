package com.calthing.app.domain

import java.math.BigDecimal

data class CalculatorState(
    val displayValue: String = "0",
    val expressionPreview: String = "",
    val activeOperator: CalcOperator? = null,
    val error: CalculatorError? = null,
    val isJustEvaluated: Boolean = false,
    internal val leftOperand: BigDecimal? = null,
    internal val pendingOperator: CalcOperator? = null,
    internal val currentInput: String = "0",
    internal val isEnteringRightOperand: Boolean = false,
    internal val lastRepeatedOperand: BigDecimal? = null,
    internal val lastRepeatedOperator: CalcOperator? = null
) {
    val statusLabel: String
        get() = when {
            error != null -> "ERR"
            activeOperator != null -> activeOperator.statusCode
            else -> "READY"
        }

    val isError: Boolean
        get() = error != null
}

data class CompletedCalculation(
    val expression: String,
    val result: String,
    val timestampMillis: Long
)

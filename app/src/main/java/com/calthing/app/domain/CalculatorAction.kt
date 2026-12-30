package com.calthing.app.domain

sealed interface CalculatorAction {
    data class Digit(val value: Int) : CalculatorAction
    data object Decimal : CalculatorAction
    data class Operator(val operator: CalcOperator) : CalculatorAction
    data object Equals : CalculatorAction
    data object AllClear : CalculatorAction
    data object Backspace : CalculatorAction
    data object Percent : CalculatorAction
    data object Negate : CalculatorAction
    data class RestoreFromHistory(
        val expression: String,
        val result: String
    ) : CalculatorAction
}

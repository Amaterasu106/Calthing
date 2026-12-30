package com.calthing.app.domain

enum class CalcOperator(
    val symbol: String,
    val statusCode: String,
    val accessibilityLabel: String
) {
    DIVIDE("÷", "OP ÷", "Divide"),
    MULTIPLY("×", "OP ×", "Multiply"),
    SUBTRACT("−", "OP −", "Subtract"),
    ADD("+", "OP +", "Add")
}

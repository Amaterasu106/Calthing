package com.calthing.app.domain

enum class CalculatorError(val displayLabel: String) {
    DIV_BY_ZERO("DIV/0"),
    OVERFLOW("ERROR")
}

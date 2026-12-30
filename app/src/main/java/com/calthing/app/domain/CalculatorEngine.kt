package com.calthing.app.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

data class EngineOutput(
    val state: CalculatorState,
    val completedCalculation: CompletedCalculation? = null
)

class CalculatorEngine(
    private val clock: () -> Long = System::currentTimeMillis
) {
    companion object {
        private const val MAX_INPUT_DIGITS = 15
        private val MATH_CONTEXT = MathContext(16, RoundingMode.HALF_UP)
        private val HUNDRED = BigDecimal(100)
        private val MAX_MAGNITUDE = BigDecimal("1E+300")
    }

    fun reduce(state: CalculatorState, action: CalculatorAction): EngineOutput {
        return when (action) {
            is CalculatorAction.Digit -> EngineOutput(handleDigit(state, action.value))
            is CalculatorAction.Decimal -> EngineOutput(handleDecimal(state))
            is CalculatorAction.Operator -> EngineOutput(handleOperator(state, action.operator))
            is CalculatorAction.Equals -> handleEquals(state)
            is CalculatorAction.AllClear -> EngineOutput(CalculatorState())
            is CalculatorAction.Backspace -> EngineOutput(handleBackspace(state))
            is CalculatorAction.Percent -> EngineOutput(handlePercent(state))
            is CalculatorAction.Negate -> EngineOutput(handleNegate(state))
            is CalculatorAction.RestoreFromHistory -> EngineOutput(handleRestore(action))
        }
    }

    private fun handleDigit(state: CalculatorState, digit: Int): CalculatorState {
        require(digit in 0..9) { "Digit must be 0..9" }

        val base = if (state.isError || state.isJustEvaluated) {
            CalculatorState()
        } else {
            state
        }

        val nextInput = if (base.pendingOperator != null && !base.isEnteringRightOperand) {
            digit.toString()
        } else {
            val current = base.currentInput
            val digitCount = current.count { it.isDigit() }
            if (digitCount >= MAX_INPUT_DIGITS) {
                return base
            }
            when {
                current == "0" -> digit.toString()
                current == "-0" -> "-$digit"
                else -> current + digit.toString()
            }
        }

        val nextEnteringRight = base.pendingOperator != null
        return base.copy(
            displayValue = NumberFormatter.formatTypingInput(nextInput),
            currentInput = nextInput,
            isEnteringRightOperand = nextEnteringRight,
            isJustEvaluated = false,
            lastRepeatedOperand = null,
            lastRepeatedOperator = null
        )
    }

    private fun handleDecimal(state: CalculatorState): CalculatorState {
        val base = if (state.isError || state.isJustEvaluated) {
            CalculatorState()
        } else {
            state
        }

        val nextInput = if (base.pendingOperator != null && !base.isEnteringRightOperand) {
            "0."
        } else if (base.currentInput.contains('.')) {
            return base
        } else {
            val digitCount = base.currentInput.count { it.isDigit() }
            if (digitCount >= MAX_INPUT_DIGITS) return base
            base.currentInput + "."
        }

        return base.copy(
            displayValue = NumberFormatter.formatTypingInput(nextInput),
            currentInput = nextInput,
            isEnteringRightOperand = base.pendingOperator != null,
            isJustEvaluated = false,
            lastRepeatedOperand = null,
            lastRepeatedOperator = null
        )
    }

    private fun handleOperator(state: CalculatorState, operator: CalcOperator): CalculatorState {
        if (state.isError) return state

        // If user just pressed another operator before typing right operand, swap operator
        if (state.pendingOperator != null && !state.isEnteringRightOperand) {
            val left = state.leftOperand ?: BigDecimal.ZERO
            val formattedLeft = NumberFormatter.formatResult(left)
            return state.copy(
                activeOperator = operator,
                pendingOperator = operator,
                expressionPreview = "$formattedLeft ${operator.symbol}",
                lastRepeatedOperand = null,
                lastRepeatedOperator = null
            )
        }

        val currentVal = parseCurrentValue(state)
            ?: return errorState(CalculatorError.OVERFLOW)

        // If there is already a pending operation with a typed right operand, chain-evaluate
        if (state.pendingOperator != null && state.leftOperand != null && state.isEnteringRightOperand) {
            val computed = evaluateBinary(state.leftOperand, state.pendingOperator, currentVal)
                ?: return errorState(
                    if (state.pendingOperator == CalcOperator.DIVIDE && currentVal.compareTo(BigDecimal.ZERO) == 0) {
                        CalculatorError.DIV_BY_ZERO
                    } else {
                        CalculatorError.OVERFLOW
                    }
                )

            if (isOverflow(computed)) {
                return errorState(CalculatorError.OVERFLOW)
            }

            val formattedResult = NumberFormatter.formatResult(computed)
            return CalculatorState(
                displayValue = formattedResult,
                expressionPreview = "$formattedResult ${operator.symbol}",
                activeOperator = operator,
                leftOperand = computed,
                pendingOperator = operator,
                currentInput = toEditablePlain(computed),
                isEnteringRightOperand = false,
                isJustEvaluated = false
            )
        }

        // Fresh operator after a number or after Equals
        val formattedLeft = NumberFormatter.formatResult(currentVal)
        return state.copy(
            displayValue = formattedLeft,
            expressionPreview = "$formattedLeft ${operator.symbol}",
            activeOperator = operator,
            leftOperand = currentVal,
            pendingOperator = operator,
            currentInput = toEditablePlain(currentVal),
            isEnteringRightOperand = false,
            isJustEvaluated = false,
            lastRepeatedOperand = null,
            lastRepeatedOperator = null
        )
    }

    private fun handleEquals(state: CalculatorState): EngineOutput {
        if (state.isError) return EngineOutput(state)

        // Case 1: Pending binary operation
        val pendingOp = state.pendingOperator
        val left = state.leftOperand
        if (pendingOp != null && left != null) {
            val right = if (state.isEnteringRightOperand) {
                parseCurrentValue(state) ?: return EngineOutput(errorState(CalculatorError.OVERFLOW))
            } else {
                // Pressing = immediately after operator (e.g. 5 + =) uses left operand as right operand
                left
            }

            val result = evaluateBinary(left, pendingOp, right)
                ?: return EngineOutput(
                    errorState(
                        if (pendingOp == CalcOperator.DIVIDE && right.compareTo(BigDecimal.ZERO) == 0) {
                            CalculatorError.DIV_BY_ZERO
                        } else {
                            CalculatorError.OVERFLOW
                        }
                    )
                )

            if (isOverflow(result)) {
                return EngineOutput(errorState(CalculatorError.OVERFLOW))
            }

            val formattedLeft = NumberFormatter.formatResult(left)
            val formattedRight = NumberFormatter.formatResult(right)
            val formattedResult = NumberFormatter.formatResult(result)
            val expr = "$formattedLeft ${pendingOp.symbol} $formattedRight"

            val nextState = CalculatorState(
                displayValue = formattedResult,
                expressionPreview = "$expr =",
                activeOperator = null,
                leftOperand = result,
                pendingOperator = null,
                currentInput = toEditablePlain(result),
                isEnteringRightOperand = false,
                isJustEvaluated = true,
                lastRepeatedOperand = right,
                lastRepeatedOperator = pendingOp
            )
            val record = CompletedCalculation(
                expression = expr,
                result = formattedResult,
                timestampMillis = clock()
            )
            return EngineOutput(nextState, record)
        }

        // Case 2: Repeated '=' press (e.g. 5 + 3 = 8, then = -> 11)
        val repeatOp = state.lastRepeatedOperator
        val repeatRight = state.lastRepeatedOperand
        if (state.isJustEvaluated && repeatOp != null && repeatRight != null) {
            val currentLeft = parseCurrentValue(state)
                ?: return EngineOutput(errorState(CalculatorError.OVERFLOW))
            val result = evaluateBinary(currentLeft, repeatOp, repeatRight)
                ?: return EngineOutput(
                    errorState(
                        if (repeatOp == CalcOperator.DIVIDE && repeatRight.compareTo(BigDecimal.ZERO) == 0) {
                            CalculatorError.DIV_BY_ZERO
                        } else {
                            CalculatorError.OVERFLOW
                        }
                    )
                )

            if (isOverflow(result)) {
                return EngineOutput(errorState(CalculatorError.OVERFLOW))
            }

            val formattedLeft = NumberFormatter.formatResult(currentLeft)
            val formattedRight = NumberFormatter.formatResult(repeatRight)
            val formattedResult = NumberFormatter.formatResult(result)
            val expr = "$formattedLeft ${repeatOp.symbol} $formattedRight"

            val nextState = CalculatorState(
                displayValue = formattedResult,
                expressionPreview = "$expr =",
                activeOperator = null,
                leftOperand = result,
                pendingOperator = null,
                currentInput = toEditablePlain(result),
                isEnteringRightOperand = false,
                isJustEvaluated = true,
                lastRepeatedOperand = repeatRight,
                lastRepeatedOperator = repeatOp
            )
            val record = CompletedCalculation(
                expression = expr,
                result = formattedResult,
                timestampMillis = clock()
            )
            return EngineOutput(nextState, record)
        }

        return EngineOutput(state)
    }

    private fun handleBackspace(state: CalculatorState): CalculatorState {
        if (state.isError) return CalculatorState()
        if (state.isJustEvaluated) {
            return CalculatorState()
        }
        if (state.pendingOperator != null && !state.isEnteringRightOperand) {
            return state
        }

        val current = state.currentInput
        val nextInput = when {
            current.length <= 1 -> "0"
            current.length == 2 && current.startsWith("-") -> "0"
            else -> current.dropLast(1)
        }

        return state.copy(
            displayValue = NumberFormatter.formatTypingInput(nextInput),
            currentInput = nextInput
        )
    }

    private fun handlePercent(state: CalculatorState): CalculatorState {
        if (state.isError) return state

        val current = if (state.pendingOperator != null && !state.isEnteringRightOperand) {
            state.leftOperand ?: BigDecimal.ZERO
        } else {
            parseCurrentValue(state) ?: return errorState(CalculatorError.OVERFLOW)
        }

        val computed = when (state.pendingOperator) {
            CalcOperator.ADD, CalcOperator.SUBTRACT -> {
                val base = state.leftOperand ?: BigDecimal.ZERO
                base.multiply(current, MATH_CONTEXT).divide(HUNDRED, MATH_CONTEXT)
            }
            else -> current.divide(HUNDRED, MATH_CONTEXT)
        }

        if (isOverflow(computed)) {
            return errorState(CalculatorError.OVERFLOW)
        }

        val normalized = NumberFormatter.normalizeZero(computed)
        val formatted = NumberFormatter.formatResult(normalized)
        return state.copy(
            displayValue = formatted,
            currentInput = toEditablePlain(normalized),
            isEnteringRightOperand = state.pendingOperator != null,
            isJustEvaluated = false,
            expressionPreview = if (state.isJustEvaluated) "" else state.expressionPreview
        )
    }

    private fun handleNegate(state: CalculatorState): CalculatorState {
        if (state.isError) return CalculatorState()

        if (state.pendingOperator != null && !state.isEnteringRightOperand) {
            val negatedLeft = (state.leftOperand ?: BigDecimal.ZERO).negate()
            val normalized = NumberFormatter.normalizeZero(negatedLeft)
            return state.copy(
                displayValue = NumberFormatter.formatResult(normalized),
                currentInput = toEditablePlain(normalized),
                isEnteringRightOperand = true
            )
        }

        val current = state.currentInput
        val parsed = current.toBigDecimalOrNull()
        if (parsed != null && parsed.compareTo(BigDecimal.ZERO) == 0 && !current.contains('.')) {
            return state.copy(
                displayValue = "0",
                currentInput = "0"
            )
        }

        val toggled = if (current.startsWith("-")) {
            current.substring(1)
        } else {
            "-$current"
        }

        return state.copy(
            displayValue = if (state.isJustEvaluated) {
                val v = toggled.toBigDecimalOrNull() ?: BigDecimal.ZERO
                NumberFormatter.formatResult(v)
            } else {
                NumberFormatter.formatTypingInput(toggled)
            },
            currentInput = toggled,
            expressionPreview = if (state.isJustEvaluated) "" else state.expressionPreview,
            isJustEvaluated = false
        )
    }

    private fun handleRestore(action: CalculatorAction.RestoreFromHistory): CalculatorState {
        val parsed = NumberFormatter.parseFormattedOrRaw(action.result)
            ?: return CalculatorState()
        val normalized = NumberFormatter.normalizeZero(parsed)
        val formatted = NumberFormatter.formatResult(normalized)
        val cleanExpr = action.expression.trim().let {
            if (it.endsWith("=")) it else "$it ="
        }
        return CalculatorState(
            displayValue = formatted,
            expressionPreview = cleanExpr,
            activeOperator = null,
            error = null,
            isJustEvaluated = true,
            leftOperand = normalized,
            pendingOperator = null,
            currentInput = toEditablePlain(normalized),
            isEnteringRightOperand = false
        )
    }

    private fun parseCurrentValue(state: CalculatorState): BigDecimal? {
        val raw = state.currentInput.let {
            if (it.endsWith(".")) it.dropLast(1) else it
        }
        return raw.toBigDecimalOrNull()
    }

    private fun evaluateBinary(
        left: BigDecimal,
        op: CalcOperator,
        right: BigDecimal
    ): BigDecimal? {
        return try {
            val res = when (op) {
                CalcOperator.ADD -> left.add(right, MATH_CONTEXT)
                CalcOperator.SUBTRACT -> left.subtract(right, MATH_CONTEXT)
                CalcOperator.MULTIPLY -> left.multiply(right, MATH_CONTEXT)
                CalcOperator.DIVIDE -> {
                    if (right.compareTo(BigDecimal.ZERO) == 0) {
                        return null
                    }
                    left.divide(right, MATH_CONTEXT)
                }
            }
            NumberFormatter.normalizeZero(res)
        } catch (_: ArithmeticException) {
            null
        }
    }

    private fun isOverflow(value: BigDecimal): Boolean {
        return value.abs() >= MAX_MAGNITUDE
    }

    private fun toEditablePlain(value: BigDecimal): String {
        val normalized = NumberFormatter.normalizeZero(value)
        return if (normalized.compareTo(BigDecimal.ZERO) == 0) {
            "0"
        } else {
            normalized.toPlainString()
        }
    }

    private fun errorState(error: CalculatorError): CalculatorState {
        return CalculatorState(
            displayValue = error.displayLabel,
            expressionPreview = "",
            activeOperator = null,
            error = error,
            isJustEvaluated = false
        )
    }
}

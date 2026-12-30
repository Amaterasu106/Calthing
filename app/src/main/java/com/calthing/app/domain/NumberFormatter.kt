package com.calthing.app.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object NumberFormatter {
    private val symbols = DecimalFormatSymbols(Locale.US)
    private val sciThresholdLarge = BigDecimal("1E+12")
    private val sciThresholdSmall = BigDecimal("1E-7")

    fun formatTypingInput(raw: String): String {
        if (raw.isEmpty()) return "0"
        if (raw == "-") return "-0"

        val isNegative = raw.startsWith("-")
        val unsigned = if (isNegative) raw.substring(1) else raw
        val dotIndex = unsigned.indexOf('.')

        val integerPart = if (dotIndex >= 0) unsigned.substring(0, dotIndex) else unsigned
        val fractionalPart = if (dotIndex >= 0) unsigned.substring(dotIndex) else ""

        val formattedInt = addThousandsCommas(integerPart.ifEmpty { "0" })
        return buildString {
            if (isNegative) append('-')
            append(formattedInt)
            append(fractionalPart)
        }
    }

    fun formatResult(value: BigDecimal): String {
        val normalized = normalizeZero(value)
        if (normalized.compareTo(BigDecimal.ZERO) == 0) {
            return "0"
        }

        val absVal = normalized.abs()
        return if (absVal >= sciThresholdLarge || absVal < sciThresholdSmall) {
            val sciFormat = DecimalFormat("0.######E0", symbols).apply {
                roundingMode = RoundingMode.HALF_UP
            }
            val formatted = sciFormat.format(normalized)
            // Ensure positive exponents display clearly like 1.23E+12 or standard 1.23E12
            formatted
        } else {
            val rounded = normalized.setScale(10, RoundingMode.HALF_UP).stripTrailingZeros()
            val plain = rounded.toPlainString()
            formatTypingInput(plain)
        }
    }

    fun parseFormattedOrRaw(text: String): BigDecimal? {
        val cleaned = text.replace(",", "").trim()
        return cleaned.toBigDecimalOrNull()
    }

    fun normalizeZero(value: BigDecimal): BigDecimal {
        return if (value.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            value.stripTrailingZeros()
        }
    }

    private fun addThousandsCommas(digits: String): String {
        if (digits.length <= 3) return digits
        val sb = StringBuilder(digits.length + digits.length / 3)
        var count = 0
        for (i in digits.length - 1 downTo 0) {
            sb.append(digits[i])
            count++
            if (count % 3 == 0 && i > 0) {
                sb.append(',')
            }
        }
        return sb.reverse().toString()
    }
}

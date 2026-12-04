package com.example.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.abs

enum class CurrencyOption(
    val code: String,
    val symbol: String,
    val displayName: String,
    val usesIndianGrouping: Boolean = false,
) {
    INR("INR", "₹", "Indian Rupee (₹)", usesIndianGrouping = true),
    USD("USD", "$", "US Dollar ($)"),
    EUR("EUR", "€", "Euro (€)"),
    GBP("GBP", "£", "British Pound (£)"),
    AED("AED", "AED ", "UAE Dirham (AED)"),
    SAR("SAR", "SAR ", "Saudi Riyal (SAR)");

    companion object {
        fun fromCode(code: String?): CurrencyOption {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: INR
        }
    }
}

object CurrencyFormatter {

    /**
     * Parses a user-entered decimal string (e.g., "2000", "1,500.50", "500") into exact minor units
     * (paise/cents). Returns null if invalid or negative.
     */
    fun parseToMinorUnits(rawInput: String): Long? {
        val cleaned = rawInput.trim().replace(",", "")
        if (cleaned.isEmpty()) return null
        return try {
            val decimal = BigDecimal(cleaned)
            if (decimal < BigDecimal.ZERO) return null
            // Reject absurdly large numbers that could overflow Long when multiplied by 100
            if (decimal > BigDecimal("999999999999")) return null
            decimal.multiply(BigDecimal(100))
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact()
        } catch (_: Exception) {
            null
        }
    }

    /** Formats minor units into editable plain decimal string (e.g., "2000" or "2000.50"). */
    fun minorToInputString(minorUnits: Long): String {
        val whole = minorUnits / 100
        val frac = abs(minorUnits % 100)
        return if (frac == 0L) {
            whole.toString()
        } else {
            "$whole.${frac.toString().padStart(2, '0')}"
        }
    }

    /** Formats minor units into plain numeric decimal for CSV / JSON export (e.g. "2000.00"). */
    fun minorToDecimalString(minorUnits: Long): String {
        val sign = if (minorUnits < 0) "-" else ""
        val absVal = abs(minorUnits)
        val whole = absVal / 100
        val frac = absVal % 100
        return "$sign$whole.${frac.toString().padStart(2, '0')}"
    }

    /**
     * Formats minor units for UI display using the selected currency.
     * Hides trailing ".00" by default for clean financial scanning (e.g., ₹2,000 instead of ₹2,000.00),
     * while preserving non-zero decimals (e.g., ₹2,000.50).
     */
    fun format(
        minorUnits: Long,
        currency: CurrencyOption = CurrencyOption.INR,
        alwaysShowDecimals: Boolean = false,
    ): String {
        val isNegative = minorUnits < 0
        val absMinor = abs(minorUnits)
        val whole = absMinor / 100
        val frac = absMinor % 100

        val groupedWhole = if (currency.usesIndianGrouping) {
            formatIndianInteger(whole)
        } else {
            formatWesternInteger(whole)
        }

        val decimalPart = if (alwaysShowDecimals || frac != 0L) {
            ".${frac.toString().padStart(2, '0')}"
        } else {
            ""
        }

        val prefix = if (isNegative) "-${currency.symbol}" else currency.symbol
        return "$prefix$groupedWhole$decimalPart"
    }

    /** Compact axis formatting for charts (e.g., ₹12.5k, ₹1.2L). */
    fun formatCompact(minorUnits: Long, currency: CurrencyOption = CurrencyOption.INR): String {
        val value = minorUnits / 100.0
        val absVal = abs(value)
        val sign = if (value < 0) "-" else ""
        return when {
            currency.usesIndianGrouping && absVal >= 100_000.0 -> {
                val lakhs = absVal / 100_000.0
                val formatted = if (lakhs % 1.0 == 0.0) "${lakhs.toInt()}L" else String.format(Locale.US, "%.1fL", lakhs)
                "$sign${currency.symbol}$formatted"
            }
            absVal >= 1_000_000.0 -> {
                val m = absVal / 1_000_000.0
                val formatted = if (m % 1.0 == 0.0) "${m.toInt()}M" else String.format(Locale.US, "%.1fM", m)
                "$sign${currency.symbol}$formatted"
            }
            absVal >= 1_000.0 -> {
                val k = absVal / 1_000.0
                val formatted = if (k % 1.0 == 0.0) "${k.toInt()}k" else String.format(Locale.US, "%.1fk", k)
                "$sign${currency.symbol}$formatted"
            }
            else -> format(minorUnits, currency)
        }
    }

    private fun formatIndianInteger(value: Long): String {
        val s = value.toString()
        if (s.length <= 3) return s
        val lastThree = s.takeLast(3)
        val remaining = s.dropLast(3)
        val sb = StringBuilder()
        var i = remaining.length
        while (i > 0) {
            val start = maxOf(0, i - 2)
            if (sb.isNotEmpty()) sb.insert(0, ',')
            sb.insert(0, remaining.substring(start, i))
            i = start
        }
        return "$sb,$lastThree"
    }

    private fun formatWesternInteger(value: Long): String {
        val s = value.toString()
        if (s.length <= 3) return s
        val sb = StringBuilder()
        var count = 0
        for (i in s.length - 1 downTo 0) {
            if (count > 0 && count % 3 == 0) sb.append(',')
            sb.append(s[i])
            count++
        }
        return sb.reverse().toString()
    }
}

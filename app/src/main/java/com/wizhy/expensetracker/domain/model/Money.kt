package com.wizhy.expensetracker.domain.model

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale
import kotlin.math.pow

data class CurrencyInfo(
    val code: String,
    val symbol: String,
    val displayName: String,
    val minorUnitDigits: Int,
)

object SupportedCurrencies {
    val INR = CurrencyInfo("INR", "₹", "Indian Rupee", 2)
    val USD = CurrencyInfo("USD", "$", "US Dollar", 2)
    val EUR = CurrencyInfo("EUR", "€", "Euro", 2)
    val GBP = CurrencyInfo("GBP", "£", "British Pound", 2)
    val JPY = CurrencyInfo("JPY", "¥", "Japanese Yen", 0)
    val AED = CurrencyInfo("AED", "AED", "UAE Dirham", 2)
    val SGD = CurrencyInfo("SGD", "S$", "Singapore Dollar", 2)
    val KWD = CurrencyInfo("KWD", "KD", "Kuwaiti Dinar", 3)

    val all: List<CurrencyInfo> = listOf(INR, USD, EUR, GBP, JPY, AED, SGD, KWD)

    fun byCode(code: String): CurrencyInfo {
        val upper = code.uppercase(Locale.ROOT)
        return all.firstOrNull { it.code == upper } ?: run {
            val jdkCurrency = runCatching { Currency.getInstance(upper) }.getOrNull()
            CurrencyInfo(
                code = upper,
                symbol = jdkCurrency?.symbol ?: upper,
                displayName = jdkCurrency?.displayName ?: upper,
                minorUnitDigits = jdkCurrency?.defaultFractionDigits?.coerceAtLeast(0) ?: 2,
            )
        }
    }
}

@JvmInline
value class Money(val amountMinor: Long)

object MoneyCalculator {
    /**
     * Upper bound (~9.99 billion in 2-decimal currencies) to prevent arithmetic overflow
     * when summing many transactions.
     */
    const val MAX_AMOUNT_MINOR: Long = 999_999_999_999L

    fun add(a: Long, b: Long): Long = Math.addExact(a, b)

    fun subtract(a: Long, b: Long): Long = Math.subtractExact(a, b)

    fun sum(values: Iterable<Long>): Long {
        var total = 0L
        for (v in values) {
            total = Math.addExact(total, v)
        }
        return total
    }

    /**
     * Parses a user-entered decimal string (e.g., "1250.50") into exact minor units
     * using BigDecimal (never Float/Double). Returns null if invalid or out of bounds.
     */
    fun parseToMinorUnits(
        rawInput: String,
        currencyCode: String,
        allowZero: Boolean = false,
        allowNegative: Boolean = false,
    ): Long? {
        val trimmed = rawInput.trim().replace(",", "")
        if (trimmed.isEmpty()) return null
        val scale = SupportedCurrencies.byCode(currencyCode).minorUnitDigits
        return try {
            val bd = BigDecimal(trimmed)
            if (!allowNegative && bd < BigDecimal.ZERO) return null
            if (!allowZero && bd.compareTo(BigDecimal.ZERO) == 0) return null
            val scaled = bd.movePointRight(scale)
            // Reject fractional minor units (e.g., 10.123 for INR)
            if (scaled.stripTrailingZeros().scale() > 0) return null
            val minor = scaled.longValueExact()
            if (kotlin.math.abs(minor) > MAX_AMOUNT_MINOR) return null
            minor
        } catch (_: Exception) {
            null
        }
    }

    fun format(amountMinor: Long, currencyCode: String): String {
        val info = SupportedCurrencies.byCode(currencyCode)
        val scale = info.minorUnitDigits
        val divisor = 10.0.pow(scale).toLong().coerceAtLeast(1L)
        val isNegative = amountMinor < 0
        val absMinor = kotlin.math.abs(amountMinor)
        val major = absMinor / divisor
        val minor = absMinor % divisor

        val locale = if (info.code == "INR") Locale.forLanguageTag("en-IN") else Locale.US
        val intFormatter = NumberFormat.getIntegerInstance(locale)
        val majorFormatted = intFormatter.format(major)

        val amountStr = if (scale == 0) {
            "${info.symbol}$majorFormatted"
        } else {
            val minorStr = minor.toString().padStart(scale, '0')
            "${info.symbol}$majorFormatted.$minorStr"
        }
        return if (isNegative) "-$amountStr" else amountStr
    }

    fun percentage(numerator: Long, denominator: Long): Int {
        if (denominator <= 0L || numerator <= 0L) return 0
        return BigDecimal(numerator)
            .multiply(BigDecimal(100))
            .divide(BigDecimal(denominator), 0, RoundingMode.HALF_UP)
            .toInt()
    }
}

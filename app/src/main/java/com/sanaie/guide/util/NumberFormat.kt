package com.sanaie.guide.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

object NumberFormat {
    private val symbols = DecimalFormatSymbols(Locale.US)

    fun format(value: Double, maxDecimals: Int = 2): String {
        if (value.isNaN() || value.isInfinite()) return "—"
        val pattern = if (maxDecimals <= 0) "#,##0" else "#,##0.${"#".repeat(maxDecimals)}"
        val rounded = if (abs(value) < 1e-9) 0.0 else value
        return DecimalFormat(pattern, symbols).format(rounded)
    }

    fun formatInt(value: Int): String = DecimalFormat("#,##0", symbols).format(value)

    fun formatLong(value: Long): String = DecimalFormat("#,##0", symbols).format(value)

    fun parseUserNumber(raw: String): Double? {
        val cleaned = raw
            .trim()
            .replace(',', '.')
            .replace('٫', '.')
            .replace("٠", "0")
            .replace("١", "1")
            .replace("٢", "2")
            .replace("٣", "3")
            .replace("٤", "4")
            .replace("٥", "5")
            .replace("٦", "6")
            .replace("٧", "7")
            .replace("٨", "8")
            .replace("٩", "9")
        if (cleaned.isEmpty() || cleaned == "." || cleaned == "-") return null
        return cleaned.toDoubleOrNull()
    }
}

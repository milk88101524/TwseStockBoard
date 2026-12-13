package dev.milk.twsestockboard.presentation

import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object StockNumberFormatter {
    fun formatCount(value: BigDecimal?): String {
        return if (value == null) "-" else DecimalFormat(
            "#,##0",
            DecimalFormatSymbols(Locale.US)
        ).format(value)
    }
}
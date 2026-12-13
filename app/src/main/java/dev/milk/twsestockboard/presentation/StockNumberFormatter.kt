package dev.milk.twsestockboard.presentation

import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object StockNumberFormatter {
    fun formatCount(value: BigDecimal?): String {
        return if (value == null) "-" else COUNT_FORMAT.format(value)
    }

    fun formatChange(value: BigDecimal): String = value.let { CHANGE_FORMAT.format(it) }

    private val COUNT_FORMAT = DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US))
    private val CHANGE_FORMAT = DecimalFormat("0.00", DecimalFormatSymbols(Locale.US))
}
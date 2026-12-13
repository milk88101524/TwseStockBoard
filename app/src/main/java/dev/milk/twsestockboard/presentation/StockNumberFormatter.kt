package dev.milk.twsestockboard.presentation

import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object StockNumberFormatter {
    private val COUNT_FORMAT = DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US))
    private val CHANGE_FORMAT = DecimalFormat("+0.00;-0.00", DecimalFormatSymbols(Locale.US))
    private val ZERO_CHANGE_FORMAT = DecimalFormat("0.00", DecimalFormatSymbols(Locale.US))

    fun formatCount(value: BigDecimal?): String = value?.let { COUNT_FORMAT.format(it) } ?: "-"

    fun formatChange(value: BigDecimal?): String = value?.let {
        if (it.signum() == 0) ZERO_CHANGE_FORMAT.format(it) else CHANGE_FORMAT.format(it)
    } ?: "-"
}
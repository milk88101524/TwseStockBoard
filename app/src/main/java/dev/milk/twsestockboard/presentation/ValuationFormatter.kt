package dev.milk.twsestockboard.presentation

import java.math.BigDecimal

object ValuationFormatter {
    fun format(value: BigDecimal?): String = value?.toPlainString() ?: "-"
    fun formatPercent(value: BigDecimal?): String = value?.toPlainString()?.let { "$it%" } ?: "-"
}
package dev.milk.twsestockboard.domain

import java.math.BigDecimal

object PriceParser {
    fun parse(text: String): BigDecimal? = text.toBigDecimalOrNull()
}
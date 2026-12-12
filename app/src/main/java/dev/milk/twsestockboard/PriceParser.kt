package dev.milk.twsestockboard

import java.math.BigDecimal

object PriceParser {
    fun parse(text: String): BigDecimal = BigDecimal(text)
}
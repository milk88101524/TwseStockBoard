package dev.milk.twsestockboard.domain

import java.math.BigDecimal

data class Stock(
    val date: String,
    val code: String,
    val name: String,
    val tradeVolume: BigDecimal?,
    val tradeValue: BigDecimal?,
    val openingPrice: BigDecimal?,
    val highestPrice: BigDecimal?,
    val lowestPrice: BigDecimal?,
    val closingPrice: BigDecimal?,
    val change: BigDecimal?,
    val transaction: BigDecimal?,
    val monthlyAveragePrice: BigDecimal?,
    val peRatio: BigDecimal?,
    val dividendYield: BigDecimal?,
    val pbRatio: BigDecimal?,
)
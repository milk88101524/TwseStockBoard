package dev.milk.twsestockboard.domain

import java.math.BigDecimal

fun stock(
    date: String = "1151212",
    code: String = "2330",
    name: String = "台積電",
    tradeVolume: BigDecimal = BigDecimal("75500000"),
    tradeValue: BigDecimal = BigDecimal("80230835936"),
    openingPrice: BigDecimal = BigDecimal("1055.00"),
    highestPrice: BigDecimal = BigDecimal("1065.00"),
    lowestPrice: BigDecimal = BigDecimal("1050.00"),
    closingPrice: BigDecimal = BigDecimal("1060.00"),
    change: BigDecimal = BigDecimal("5.0000"),
    transaction: BigDecimal = BigDecimal("100000"),
    monthlyAveragePrice: BigDecimal? = BigDecimal("1040.50"),
    peRatio: BigDecimal? = BigDecimal("25.30"),
    dividendYield: BigDecimal? = BigDecimal("1.70"),
    pbRatio: BigDecimal? = BigDecimal("7.20"),
) = Stock(
    date = date,
    code = code,
    name = name,
    tradeVolume = tradeVolume,
    tradeValue = tradeValue,
    openingPrice = openingPrice,
    highestPrice = highestPrice,
    lowestPrice = lowestPrice,
    closingPrice = closingPrice,
    change = change,
    transaction = transaction,
    monthlyAveragePrice = monthlyAveragePrice,
    peRatio = peRatio,
    dividendYield = dividendYield,
    pbRatio = pbRatio
)
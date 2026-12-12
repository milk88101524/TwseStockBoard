package dev.milk.twsestockboard.data

import dev.milk.twsestockboard.data.dto.StockDayAvgDto
import dev.milk.twsestockboard.data.dto.StockDayDto
import dev.milk.twsestockboard.data.dto.ValuationDto

fun dayDto(
    date: String = "1151212",
    code: String = "2330",
    name: String = "台積電",
    tradeVolume: String = "75500000",
    tradeValue: String = "80230835936",
    openingPrice: String = "1055.00",
    highestPrice: String = "1065.00",
    lowestPrice: String = "1050.00",
    closingPrice: String = "1060.00",
    change: String = "5.0000",
    transaction: String = "100000",
) = StockDayDto(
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
)

fun avgDto(
    date: String = "1151212",
    code: String = "2330",
    name: String = "台積電",
    closingPrice: String = "1060.00",
    monthlyAveragePrice: String = "1040.50",
) = StockDayAvgDto(
    date = date,
    code = code,
    name = name,
    closingPrice = closingPrice,
    monthlyAveragePrice = monthlyAveragePrice
)

fun valuationDto(
    date: String = "1151212",
    code: String = "2330",
    name: String = "台積電",
    peRatio: String = "25.30",
    dividendYield: String = "1.70",
    pbRatio: String = "7.20",
) = ValuationDto(
    date = date,
    code = code,
    name = name,
    peRatio = peRatio,
    dividendYield = dividendYield,
    pbRatio = pbRatio
)
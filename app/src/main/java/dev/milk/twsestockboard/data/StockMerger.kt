package dev.milk.twsestockboard.data

import dev.milk.twsestockboard.data.dto.StockDayAvgDto
import dev.milk.twsestockboard.data.dto.StockDayDto
import dev.milk.twsestockboard.data.dto.ValuationDto
import dev.milk.twsestockboard.domain.PriceParser
import dev.milk.twsestockboard.domain.Stock

object StockMerger {
    fun merge(
        dayAll: List<StockDayDto>,
        avgAll: List<StockDayAvgDto>,
        valuations: List<ValuationDto>
    ): List<Stock> {
        val avgByCode = avgAll.associateBy { it.code }
        val valuationsByCode = valuations.associateBy { it.code }

        return dayAll.map { day ->
            val avg = avgByCode[day.code]
            val valuation = valuationsByCode[day.code]

            Stock(
                date = day.date,
                code = day.code,
                name = day.name,
                tradeVolume = PriceParser.parse(day.tradeVolume),
                tradeValue = PriceParser.parse(day.tradeValue),
                openingPrice = PriceParser.parse(day.openingPrice),
                highestPrice = PriceParser.parse(day.highestPrice),
                lowestPrice = PriceParser.parse(day.lowestPrice),
                closingPrice = PriceParser.parse(day.closingPrice),
                change = PriceParser.parse(day.change),
                transaction = PriceParser.parse(day.transaction),
                monthlyAveragePrice = avg?.monthlyAveragePrice?.let { PriceParser.parse(it) },
                peRatio = valuation?.peRatio?.let { PriceParser.parse(it) },
                dividendYield = valuation?.dividendYield?.let { PriceParser.parse(it) },
                pbRatio = valuation?.pbRatio?.let { PriceParser.parse(it) }
            )
        }
    }
}
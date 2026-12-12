package dev.milk.twsestockboard.data

import dev.milk.twsestockboard.data.dto.StockDayAvgDto
import dev.milk.twsestockboard.data.dto.StockDayDto
import dev.milk.twsestockboard.data.dto.ValuationDto
import dev.milk.twsestockboard.domain.Stock

object StockMerger {
    fun merge(
        dayAll: List<StockDayDto>,
        avgAll: List<StockDayAvgDto>,
        valuations: List<ValuationDto>
    ): List<Stock> = emptyList()
}
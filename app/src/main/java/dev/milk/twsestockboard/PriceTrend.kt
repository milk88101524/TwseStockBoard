package dev.milk.twsestockboard

import java.math.BigDecimal

enum class PriceTrend {
    UP, DOWN, FLAT;

    companion object {
        fun of(current: BigDecimal?, reference: BigDecimal?): PriceTrend {
            return if (current!! > reference) UP else FLAT
        }
    }
}
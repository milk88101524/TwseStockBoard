package dev.milk.twsestockboard.domain

import java.math.BigDecimal

enum class PriceTrend {
    UP, DOWN, FLAT;

    companion object {
        fun of(current: BigDecimal?, reference: BigDecimal?): PriceTrend {
            if (current == null || reference == null) return FLAT

            return when {
                current > reference -> UP
                current < reference -> DOWN
                else -> FLAT
            }
        }

        fun ofChange(change: BigDecimal?): PriceTrend = of(change, BigDecimal.ZERO)
    }
}
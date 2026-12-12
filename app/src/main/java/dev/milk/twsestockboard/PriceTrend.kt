package dev.milk.twsestockboard

import java.math.BigDecimal

enum class PriceTrend {
    UP, DOWN, FLAT;

    companion object {
        fun of(current: BigDecimal?, reference: BigDecimal?): PriceTrend {
            return if (current != null && reference != null) {
                if (current > reference) UP else if (current < reference) DOWN else FLAT
            } else {
                FLAT
            }
        }
    }
}
package dev.milk.twsestockboard.presentation

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.color.MaterialColors
import dev.milk.twsestockboard.R
import dev.milk.twsestockboard.databinding.ItemStockBinding
import dev.milk.twsestockboard.domain.PriceTrend
import dev.milk.twsestockboard.domain.Stock

class StockAdapter(
    private val onClick: (Stock) -> Unit
) : ListAdapter<Stock, StockAdapter.StockViewHolder>(DIFF_CALLBACK) {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): StockViewHolder {
        val binding = ItemStockBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return StockViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StockViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class StockViewHolder(
        private val binding: ItemStockBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(stock: Stock) {
            binding.textCode.text = stock.code
            binding.textName.text = stock.name
            binding.textChange.text = StockNumberFormatter.formatChange(stock.change)
            binding.textTransaction.text = StockNumberFormatter.formatCount(stock.transaction)
            binding.textClosingPrice.text = ValuationFormatter.format(stock.closingPrice)
            binding.textHighestPrice.text = ValuationFormatter.format(stock.highestPrice)
            binding.textLowestPrice.text = ValuationFormatter.format(stock.lowestPrice)
            binding.textMonthlyAveragePrice.text =
                ValuationFormatter.format(stock.monthlyAveragePrice)
            binding.textOpeningPrice.text = ValuationFormatter.format(stock.openingPrice)
            binding.textTradeValue.text = StockNumberFormatter.formatCount(stock.tradeValue)
            binding.textTradeVolume.text = StockNumberFormatter.formatCount(stock.tradeVolume)

            binding.textClosingPrice.setTextColor(
                colorOf(PriceTrend.of(stock.closingPrice, stock.monthlyAveragePrice))
            )
            binding.textChange.setTextColor(colorOf(PriceTrend.ofChange(stock.change)))
            binding.root.setOnClickListener { onClick(stock) }
        }

        private fun colorOf(trend: PriceTrend): Int = when (trend) {
            PriceTrend.UP -> ContextCompat.getColor(binding.root.context, R.color.price_up)
            PriceTrend.DOWN -> ContextCompat.getColor(binding.root.context, R.color.price_down)
            PriceTrend.FLAT -> MaterialColors.getColor(
                binding.root,
                com.google.android.material.R.attr.colorOnSurface
            )
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Stock>() {
            override fun areItemsTheSame(
                oldItem: Stock,
                newItem: Stock
            ): Boolean = oldItem.code == newItem.code

            override fun areContentsTheSame(
                oldItem: Stock,
                newItem: Stock
            ): Boolean = oldItem == newItem
        }
    }
}

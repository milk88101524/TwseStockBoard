package dev.milk.twsestockboard.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dev.milk.twsestockboard.R
import dev.milk.twsestockboard.TwseStockBoardApplication
import dev.milk.twsestockboard.databinding.FragmentStockListBinding
import dev.milk.twsestockboard.domain.SortOrder
import dev.milk.twsestockboard.domain.Stock
import dev.milk.twsestockboard.theme.ThemeMode
import kotlinx.coroutines.launch

class StockListFragment : Fragment() {
    private var _binding: FragmentStockListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: StockListViewModel by viewModels {
        (requireActivity().application as TwseStockBoardApplication).container.stockListViewModelFactory
    }
    private var renderedSortOrder: SortOrder? = null
    private var valuationDialog: AlertDialog? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStockListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter =
            StockAdapter { stock -> viewModel.onEvent(StockListEvent.StockClicked(stock)) }

        binding.recyclerStocks.adapter = adapter
        binding.btnRetry.setOnClickListener { viewModel.onEvent(StockListEvent.Retry) }
        binding.toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_sort -> {
                    SortBottomSheet().show(childFragmentManager, "sort"); true
                }

                R.id.action_theme -> {
                    showThemeDialog(); true
                }

                else -> false
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    // loading
                    binding.progress.isVisible = state is StockListUiState.Loading
                    // success
                    binding.recyclerStocks.isVisible = state is StockListUiState.Success
                    // error
                    binding.layoutError.isVisible = state is StockListUiState.Error

                    if (state is StockListUiState.Success) {
                        val sortChanged =
                            renderedSortOrder != null && renderedSortOrder != state.sortOrder
                        adapter.submitList(state.stocks) {
                            if (sortChanged) _binding?.recyclerStocks?.scrollToPosition(0)
                        }
                        renderedSortOrder = state.sortOrder
                        renderValuation(state.selectedStock)
                    }
                }
            }
        }
    }

    private fun renderValuation(stock: Stock?) {
        if (stock == null) {
            valuationDialog?.dismiss()
            valuationDialog = null
            return
        }
        if (valuationDialog != null) return

        valuationDialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("${stock.code} ${stock.name}")
            .setMessage(
                getString(
                    R.string.valuation_message,
                    ValuationFormatter.format(stock.peRatio),
                    ValuationFormatter.formatPercent(stock.dividendYield),
                    ValuationFormatter.format(stock.pbRatio)
                )
            )
            .setPositiveButton(R.string.action_close, null)
            .setOnDismissListener {
                valuationDialog = null
                viewModel.onEvent(StockListEvent.ValuationDismissed)
            }
            .show()
    }

    private fun showThemeDialog() {
        val themeStore =
            (requireActivity().application as TwseStockBoardApplication).container.themeStore
        val modes = ThemeMode.entries
        val labels = arrayOf(
            getString(R.string.theme_system),
            getString(R.string.theme_light),
            getString(R.string.theme_dark)
        )

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.action_theme)
            .setSingleChoiceItems(labels, modes.indexOf(themeStore.load())) { dialog, which ->
                val mode = modes[which]
                themeStore.save(mode)
                dialog.dismiss()
                AppCompatDelegate.setDefaultNightMode(mode.nightMode)
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        valuationDialog?.setOnDismissListener(null)
        valuationDialog?.dismiss()
        valuationDialog = null
        _binding = null
    }
}
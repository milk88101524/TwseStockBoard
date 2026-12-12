package dev.milk.twsestockboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import dev.milk.twsestockboard.databinding.FragmentStockListBinding
import dev.milk.twsestockboard.presentation.StockListViewModel

class StockListFragment : Fragment() {
    private var _binding: FragmentStockListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: StockListViewModel by viewModels {
        (requireActivity().application as TwseStockBoardApplication).container.stockListViewModelFactory
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStockListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
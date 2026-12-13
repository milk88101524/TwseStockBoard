package dev.milk.twsestockboard.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import dev.milk.twsestockboard.R
import dev.milk.twsestockboard.TwseStockBoardApplication
import dev.milk.twsestockboard.databinding.SheetSortBinding
import dev.milk.twsestockboard.domain.SortOrder

class SortBottomSheet : BottomSheetDialogFragment() {
    private var _binding: SheetSortBinding? = null
    private val binding get() = _binding!!
    private val viewModel: StockListViewModel by viewModels(
        ownerProducer = { requireParentFragment() },
        factoryProducer = { (requireActivity().application as TwseStockBoardApplication).container.stockListViewModelFactory }
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = SheetSortBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val current = (viewModel.uiState.value as? StockListUiState.Success)?.sortOrder
        binding.radioGroupSort.check(
            if (current == SortOrder.ASCENDING) R.id.radio_ascending else R.id.radio_descending
        )

        binding.radioGroupSort.setOnCheckedChangeListener { _, checkedId ->
            val order = if (checkedId == R.id.radio_ascending) SortOrder.ASCENDING else SortOrder.DESCENDING
            viewModel.onEvent(StockListEvent.SortSelected(order))
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
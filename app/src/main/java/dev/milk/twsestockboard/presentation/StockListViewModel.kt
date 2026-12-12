package dev.milk.twsestockboard.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.milk.twsestockboard.domain.SortOrder
import dev.milk.twsestockboard.domain.StockRepository
import dev.milk.twsestockboard.domain.StockSorter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StockListViewModel(
    private val repo: StockRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<StockListUiState>(StockListUiState.Loading)
    val uiState: StateFlow<StockListUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun onEvent(event: StockListEvent) {
        when (event) {
            StockListEvent.Retry -> load()
            is StockListEvent.SortSelected -> {}
        }
    }

    private fun load() {
        _uiState.value = StockListUiState.Loading

        viewModelScope.launch {
            repo.getStocks()
                .onSuccess { stocks ->
                    _uiState.value = StockListUiState.Success(
                        StockSorter.sort(stocks, SortOrder.DESCENDING),
                        SortOrder.DESCENDING
                    )
                }
                .onFailure {
                    _uiState.value = StockListUiState.Error
                }
        }
    }
}
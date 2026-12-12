package dev.milk.twsestockboard.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.milk.twsestockboard.domain.SortOrder
import dev.milk.twsestockboard.domain.StockRepository
import dev.milk.twsestockboard.domain.StockSorter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StockListViewModel(
    private val repo: StockRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val _uiState = MutableStateFlow<StockListUiState>(StockListUiState.Loading)
    val uiState: StateFlow<StockListUiState> = _uiState.asStateFlow()
    private var sortOrder = SortOrder.DESCENDING

    init {
        load()
    }

    fun onEvent(event: StockListEvent) {
        when (event) {
            StockListEvent.Retry -> load()
            is StockListEvent.SortSelected -> {
                sortOrder = event.sortOrder

                updateSuccess {
                    it.copy(
                        stocks = StockSorter.sort(it.stocks, sortOrder),
                        sortOrder = sortOrder
                    )
                }
            }

            is StockListEvent.StockClicked -> {
                updateSuccess {
                    it.copy(
                        selectedStock = event.stock
                    )
                }
            }

            StockListEvent.ValuationDismissed -> {
                updateSuccess {
                    it.copy(
                        selectedStock = null
                    )
                }
            }
        }
    }

    private fun load() {
        _uiState.value = StockListUiState.Loading

        viewModelScope.launch {
            repo.getStocks()
                .onSuccess { stocks ->
                    _uiState.value = StockListUiState.Success(
                        StockSorter.sort(stocks, sortOrder),
                        sortOrder
                    )
                }
                .onFailure {
                    _uiState.value = StockListUiState.Error
                }
        }
    }

    private fun updateSuccess(transform: (StockListUiState.Success) -> StockListUiState.Success) {
        _uiState.update { state ->
            if (state is StockListUiState.Success) transform(state) else state
        }
    }
}
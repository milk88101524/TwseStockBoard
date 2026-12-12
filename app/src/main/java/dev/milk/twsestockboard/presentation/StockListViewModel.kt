package dev.milk.twsestockboard.presentation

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
    private val repo: StockRepository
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

                _uiState.update { state ->
                    if (state is StockListUiState.Success) {
                        state.copy(
                            stocks = StockSorter.sort(state.stocks, sortOrder),
                            sortOrder = sortOrder
                        )
                    } else {
                        state
                    }
                }
            }

            is StockListEvent.StockClicked -> {
                _uiState.update { state ->
                    if (state is StockListUiState.Success) {
                        state.copy(
                            selectedStock = event.stock
                        )
                    } else {
                        state
                    }
                }
            }

            StockListEvent.ValuationDismissed -> {
                _uiState.update { state ->
                    if (state is StockListUiState.Success) {
                        state.copy(
                            selectedStock = null
                        )
                    } else {
                        state
                    }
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
}
package dev.milk.twsestockboard.presentation

import androidx.lifecycle.ViewModel
import dev.milk.twsestockboard.domain.StockRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class StockListViewModel(
    private val repo: StockRepository
): ViewModel() {
    private val _uiState = MutableStateFlow<StockListUiState>(StockListUiState.Loading)
    val uiState: StateFlow<StockListUiState> = _uiState.asStateFlow()
}
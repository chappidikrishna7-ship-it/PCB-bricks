package com.example.pcbbricks.ui.pages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pcbbricks.model.StockDashboardData
import com.example.pcbbricks.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AdminStockState {
    object Loading : AdminStockState()
    data class Success(val data: StockDashboardData) : AdminStockState()
    data class Error(val message: String) : AdminStockState()
}

class AdminStockViewModel : ViewModel() {
    private val _state = MutableStateFlow<AdminStockState>(AdminStockState.Loading)
    val state: StateFlow<AdminStockState> = _state

    fun fetchStockDashboard() {
        viewModelScope.launch {
            _state.value = AdminStockState.Loading
            try {
                val response = RetrofitClient.apiService.getStockDashboard()
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true) {
                        body.data?.let {
                            _state.value = AdminStockState.Success(it)
                        } ?: run {
                            _state.value = AdminStockState.Error("No data found")
                        }
                    } else {
                        _state.value = AdminStockState.Error("Failed to fetch dashboard data")
                    }
                } else {
                    _state.value = AdminStockState.Error(response.message())
                }
            } catch (e: Exception) {
                _state.value = AdminStockState.Error(e.message ?: "Unknown error")
            }
        }
    }
}

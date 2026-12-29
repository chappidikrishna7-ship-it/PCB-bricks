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
                // Mock Data for the Graphs
                val mockData = StockDashboardData(
                    monthly_stock = listOf(
                        com.example.pcbbricks.model.MonthlyStock("Cement Bricks", "1,200"),
                        com.example.pcbbricks.model.MonthlyStock("Red Bricks", "8,500"),
                        com.example.pcbbricks.model.MonthlyStock("Concrete", "450"),
                        com.example.pcbbricks.model.MonthlyStock("Sand", "2,300")
                    ),
                    weekly_chart = listOf(
                        com.example.pcbbricks.model.WeeklyChartData("Mon", "20", "50"),
                        com.example.pcbbricks.model.WeeklyChartData("Tue", "45", "40"),
                        com.example.pcbbricks.model.WeeklyChartData("Wed", "30", "60"),
                        com.example.pcbbricks.model.WeeklyChartData("Thu", "55", "30"),
                        com.example.pcbbricks.model.WeeklyChartData("Fri", "40", "45"),
                        com.example.pcbbricks.model.WeeklyChartData("Sat", "70", "20"),
                        com.example.pcbbricks.model.WeeklyChartData("Sun", "15", "80")
                    ),
                    trending_products = listOf(
                        com.example.pcbbricks.model.TrendingProduct("Cement Bricks", 40),
                        com.example.pcbbricks.model.TrendingProduct("Red Bricks", 30),
                        com.example.pcbbricks.model.TrendingProduct("Sand", 20),
                        com.example.pcbbricks.model.TrendingProduct("Concrete", 10)
                    )
                )
                
                // Simulate network delay
                kotlinx.coroutines.delay(1000)
                _state.value = AdminStockState.Success(mockData)
                
            } catch (e: Exception) {
                _state.value = AdminStockState.Error(e.message ?: "Unknown error")
            }
        }
    }
}

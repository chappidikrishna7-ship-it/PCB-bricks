package com.example.pcbbricks.ui.orders

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pcbbricks.model.OrderData
import com.example.pcbbricks.network.RetrofitClient
import com.example.pcbbricks.network.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class OrdersState {
    object Loading : OrdersState()
    data class Success(val orders: List<OrderData>) : OrdersState()
    data class Error(val message: String) : OrdersState()
}

class OrdersViewModel : ViewModel() {
    private val _state = MutableStateFlow<OrdersState>(OrdersState.Loading)
    val state = _state.asStateFlow()

    private var currentMockOrders = listOf(
        OrderData(id = "101", order_number = "ORD-2026-001", customer_name = "Ramesh Kumar", product_name = "Cement Bricks", quantity = "500", total_amount = "25000", status = "pending", address = "12 Main St, Chennai"),
        OrderData(id = "102", order_number = "ORD-2026-002", customer_name = "Suresh Pillai", product_name = "Red Bricks", quantity = "1000", total_amount = "80000", status = "confirmed", address = "45 Temple Road, Madurai"),
        OrderData(id = "103", order_number = "ORD-2026-003", customer_name = "Vijay Singh", product_name = "Concrete Mix", quantity = "50", total_amount = "15000", status = "shipped", address = "9 Industrial Estate, Coimbatore"),
        OrderData(id = "104", order_number = "ORD-2026-004", customer_name = "Anitha", product_name = "Sand", quantity = "200", total_amount = "12000", status = "delivered", address = "77 Park Ave, Salem")
    )

    fun fetchAdminOrders() {
        viewModelScope.launch {
            _state.value = OrdersState.Loading
            try {
                kotlinx.coroutines.delay(800)
                _state.value = OrdersState.Success(currentMockOrders)
            } catch (e: Exception) {
                _state.value = OrdersState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: String) {
        // Update locally for demonstration
        currentMockOrders = currentMockOrders.map { 
            if (it.id == orderId) it.copy(status = newStatus) else it 
        }
        _state.value = OrdersState.Success(currentMockOrders)
    }

    fun fetchCustomerOrders(context: Context) {
        viewModelScope.launch {
            _state.value = OrdersState.Loading
            try {
                // Mock Customer Orders Data
                val mockOrders = listOf(
                    OrderData(id = "105", order_number = "ORD-2026-005", product_name = "Cement Bricks", quantity = "200", total_amount = "10000", status = "pending", address = "Your Home Address"),
                    OrderData(id = "106", order_number = "ORD-2026-006", product_name = "M-Sand", quantity = "100", total_amount = "5000", status = "delivered", address = "Your Home Address")
                )
                kotlinx.coroutines.delay(800)
                _state.value = OrdersState.Success(mockOrders)
            } catch (e: Exception) {
                _state.value = OrdersState.Error(e.message ?: "Unknown error")
            }
        }
    }
}

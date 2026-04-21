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

    fun fetchAdminOrders() {
        viewModelScope.launch {
            _state.value = OrdersState.Loading
            try {
                val response = RetrofitClient.apiService.getAdminOrders()
                if (response.isSuccessful && response.body()?.success == true) {
                    _state.value = OrdersState.Success(response.body()?.data ?: emptyList())
                } else {
                    _state.value = OrdersState.Error(response.body()?.message ?: "Failed to load orders")
                }
            } catch (e: Exception) {
                _state.value = OrdersState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun fetchCustomerOrders(context: Context) {
        val sessionManager = SessionManager(context)
        val userId = sessionManager.getUserId() ?: ""
        if (userId.isEmpty()) {
            _state.value = OrdersState.Error("User not logged in")
            return
        }

        viewModelScope.launch {
            _state.value = OrdersState.Loading
            try {
                val response = RetrofitClient.apiService.getOrders(userId)
                if (response.isSuccessful && response.body()?.success == true) {
                    _state.value = OrdersState.Success(response.body()?.data ?: emptyList())
                } else {
                    _state.value = OrdersState.Error(response.body()?.message ?: "Failed to load orders")
                }
            } catch (e: Exception) {
                _state.value = OrdersState.Error(e.message ?: "Unknown error")
            }
        }
    }
}

package com.example.pcbbricks.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pcbbricks.model.ProductDetailData
import com.example.pcbbricks.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ProductDetailState {
    object Loading : ProductDetailState()
    data class Success(val product: ProductDetailData) : ProductDetailState()
    data class Error(val message: String) : ProductDetailState()
}

class ProductDetailViewModel : ViewModel() {
    private val _state = MutableStateFlow<ProductDetailState>(ProductDetailState.Loading)
    val state = _state.asStateFlow()

    fun fetchProductDetails(productId: String) {
        viewModelScope.launch {
            _state.value = ProductDetailState.Loading
            try {
                val response = RetrofitClient.apiService.getProductDetails(productId)
                if (response.isSuccessful && response.body()?.success == true) {
                    val data = response.body()?.data
                    if (data != null) {
                        _state.value = ProductDetailState.Success(data)
                    } else {
                        _state.value = ProductDetailState.Error("Product data is null")
                    }
                } else {
                    _state.value = ProductDetailState.Error(response.body()?.message ?: "Failed to fetch details")
                }
            } catch (e: Exception) {
                _state.value = ProductDetailState.Error(e.message ?: "Unknown error")
            }
        }
    }
}

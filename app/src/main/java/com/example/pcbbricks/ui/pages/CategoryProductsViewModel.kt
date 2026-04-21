package com.example.pcbbricks.ui.pages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pcbbricks.network.RetrofitClient
import com.example.pcbbricks.ui.home.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class CategoryProductsState {
    object Loading : CategoryProductsState()
    data class Success(val products: List<Product>) : CategoryProductsState()
    data class Error(val message: String) : CategoryProductsState()
}

class CategoryProductsViewModel : ViewModel() {
    private val _state = MutableStateFlow<CategoryProductsState>(CategoryProductsState.Loading)
    val state: StateFlow<CategoryProductsState> = _state.asStateFlow()

    fun fetchProductsByCategory(categoryId: String) {
        viewModelScope.launch {
            _state.value = CategoryProductsState.Loading
            try {
                val response = RetrofitClient.apiService.getProducts(categoryId)
                if (response.isSuccessful && response.body()?.success == true) {
                    val productList = response.body()?.data?.map {
                        Product(it.id, it.name, it.image)
                    } ?: emptyList()
                    _state.value = CategoryProductsState.Success(productList)
                } else {
                    _state.value = CategoryProductsState.Error("Failed to fetch products: ${response.message()}")
                }
            } catch (e: Exception) {
                _state.value = CategoryProductsState.Error("Network error: ${e.message}")
            }
        }
    }
}

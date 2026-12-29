package com.example.pcbbricks.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pcbbricks.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import kotlinx.coroutines.flow.combine
import com.example.pcbbricks.model.CategoryData

import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

sealed class HomeState {
    object Loading : HomeState()
    data class Success(
        val products: List<Product>,
        val categories: List<CategoryData> = emptyList(),
        val filteredProducts: List<Product> = emptyList(),
        val filteredCategories: List<CategoryData> = emptyList(),
        val isSearching: Boolean = false,
        val userName: String? = null,
        val userAddress: String? = null
    ) : HomeState()
    data class Error(val message: String) : HomeState()
}

class HomeViewModel : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _products = MutableStateFlow(ProductRepository.products.toList())
    private val _categories = MutableStateFlow<List<CategoryData>>(emptyList())
    private val _isLoading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)
    private val _userName = MutableStateFlow<String?>(null)
    private val _userAddress = MutableStateFlow<String?>(null)

    @Suppress("UNCHECKED_CAST")
    val homeState: StateFlow<HomeState> = combine(
        _products,
        _categories,
        _searchQuery,
        _isLoading,
        _error,
        _userName,
        _userAddress
    ) { args ->
        val products = args[0] as List<Product>
        val categories = args[1] as List<CategoryData>
        val query = args[2] as String
        val loading = args[3] as Boolean
        val error = args[4] as String?
        val name = args[5] as String?
        val address = args[6] as String?

        if (error != null) {
            HomeState.Error(error)
        } else if (loading && products.isEmpty() && categories.isEmpty()) {
            HomeState.Loading
        } else {
            val isSearching = query.isNotEmpty()
            val filteredProducts = if (isSearching) {
                products.filter { it.name.contains(query, ignoreCase = true) }
            } else {
                products
            }
            val filteredCategories = if (isSearching) {
                categories.filter { it.name.contains(query, ignoreCase = true) }
            } else {
                categories
            }
            HomeState.Success(
                products = products,
                categories = categories,
                filteredProducts = filteredProducts,
                filteredCategories = filteredCategories,
                isSearching = isSearching,
                userName = name,
                userAddress = address
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000),
        if (ProductRepository.products.isNotEmpty()) {
            HomeState.Success(products = ProductRepository.products.toList())
        } else {
            HomeState.Loading
        }
    )

    init {
        fetchData()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun initSession(context: android.content.Context) {
        val sessionManager = com.example.pcbbricks.network.SessionManager(context)
        _userName.value = sessionManager.getUserName()
        fetchUserLocation(sessionManager.getUserId())
    }

    private fun fetchUserLocation(userId: String?) {
        if (userId == null) return
        viewModelScope.launch {
            try {
                // Location fetching logic can be added here
            } catch (_: Exception) {
            }
        }
    }

    fun fetchData() {
        viewModelScope.launch {
            if (_products.value.isEmpty()) {
                _isLoading.value = true
            }
            _error.value = null
            try {
                val productResponse = RetrofitClient.apiService.getProducts()
                val categoryResponse = RetrofitClient.apiService.getCategories()

                if (productResponse.isSuccessful && productResponse.body()?.success == true) {
                    val productList = productResponse.body()?.data?.map {
                        Product(it.id, it.name, it.image)
                    } ?: emptyList()
                    _products.value = productList
                    ProductRepository.products.clear()
                    ProductRepository.products.addAll(productList)
                }

                if (categoryResponse.isSuccessful && categoryResponse.body()?.success == true) {
                    _categories.value = categoryResponse.body()?.data ?: emptyList()
                }
            } catch (e: Exception) {
                if (_products.value.isEmpty()) {
                    _error.value = "Network error: ${e.message}"
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun fetchProducts() {
        fetchData()
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            try {
                // Optimistic UI update
                val currentProducts = _products.value.toMutableList()
                currentProducts.removeAll { it.id == productId }
                _products.value = currentProducts
                ProductRepository.deleteProduct(productId)

                // API call to delete from backend
                val response = RetrofitClient.apiService.deleteProduct(productId)
                if (!response.isSuccessful || response.body()?.success == false) {
                    // Revert on failure
                    fetchData()
                    _error.value = response.body()?.message ?: "Failed to delete product"
                }
            } catch (e: Exception) {
                // Revert on failure
                fetchData()
                _error.value = "Network error: ${e.message}"
            }
        }
    }
}

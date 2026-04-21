package com.example.pcbbricks.ui.pages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pcbbricks.model.CategoryData
import com.example.pcbbricks.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class CategoriesState {
    object Loading : CategoriesState()
    data class Success(val categories: List<CategoryData>) : CategoriesState()
    data class Error(val message: String) : CategoriesState()
}

class AllCategoriesViewModel : ViewModel() {
    private val _state = MutableStateFlow<CategoriesState>(CategoriesState.Loading)
    val state: StateFlow<CategoriesState> = _state.asStateFlow()

    init {
        fetchCategories()
    }

    fun fetchCategories() {
        viewModelScope.launch {
            _state.value = CategoriesState.Loading
            try {
                val response = RetrofitClient.apiService.getCategories()
                if (response.isSuccessful && response.body()?.success == true) {
                    _state.value = CategoriesState.Success(response.body()?.data ?: emptyList())
                } else {
                    _state.value = CategoriesState.Error(response.body()?.message ?: "Failed to load categories")
                }
            } catch (e: Exception) {
                _state.value = CategoriesState.Error(e.message ?: "Unknown error")
            }
        }
    }
}

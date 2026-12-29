package com.example.pcbbricks.ui.home

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pcbbricks.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream

sealed class AddProductState {
    object Idle : AddProductState()
    object Loading : AddProductState()
    data class Success(val message: String) : AddProductState()
    data class Error(val message: String) : AddProductState()
}

class AddProductViewModel : ViewModel() {
    private val _state = MutableStateFlow<AddProductState>(AddProductState.Idle)
    val state: StateFlow<AddProductState> = _state.asStateFlow()

    private val _selectedImageUri = MutableStateFlow<Uri?>(null)
    val selectedImageUri: StateFlow<Uri?> = _selectedImageUri.asStateFlow()

    private val _categories = MutableStateFlow<List<com.example.pcbbricks.model.CategoryData>>(emptyList())
    val categories: StateFlow<List<com.example.pcbbricks.model.CategoryData>> = _categories.asStateFlow()

    init {
        fetchCategories()
    }

    fun fetchCategories() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.getCategories()
                if (response.isSuccessful && response.body()?.success == true) {
                    _categories.value = response.body()?.data ?: emptyList()
                }
            } catch (e: Exception) {
                // Silent fail for categories or handle appropriately
            }
        }
    }

    fun onImageSelected(uri: Uri?) {
        _selectedImageUri.value = uri
    }

    fun addProduct(context: Context, name: String, price: String, description: String, discount: String, stock: String, categoryId: String = "1", districts: String = "") {
        if (name.isBlank() || price.isBlank()) {
            _state.value = AddProductState.Error("Name and Price are required.")
            return
        }

        viewModelScope.launch {
            _state.value = AddProductState.Loading
            try {
                val namePart = name.toRequestBody("text/plain".toMediaTypeOrNull())
                val pricePart = price.toRequestBody("text/plain".toMediaTypeOrNull())
                val descPart = description.toRequestBody("text/plain".toMediaTypeOrNull())
                val discountPart = discount.toRequestBody("text/plain".toMediaTypeOrNull())
                val stockPart = stock.toRequestBody("text/plain".toMediaTypeOrNull())
                val categoryIdPart = categoryId.toRequestBody("text/plain".toMediaTypeOrNull())
                val districtsPart = districts.toRequestBody("text/plain".toMediaTypeOrNull())

                val imagePart = _selectedImageUri.value?.let { uri ->
                    prepareFilePart(context, "image", uri)
                }

                val response = RetrofitClient.apiService.addProduct(
                    name = namePart,
                    price = pricePart,
                    description = descPart,
                    discount = discountPart,
                    stock = stockPart,
                    categoryId = categoryIdPart,
                    districts = districtsPart,
                    loadingCharge = "1.50".toRequestBody("text/plain".toMediaTypeOrNull()),
                    transportUnder80 = "70.0".toRequestBody("text/plain".toMediaTypeOrNull()),
                    transportAbove80 = "120.0".toRequestBody("text/plain".toMediaTypeOrNull()),
                    image = imagePart
                )

                if (response.isSuccessful && response.body()?.success == true) {
                    _state.value = AddProductState.Success(response.body()?.message ?: "Product Added")
                } else {
                    _state.value = AddProductState.Error(response.body()?.message ?: "Failed.")
                }
            } catch (e: Exception) {
                _state.value = AddProductState.Error("Error: ${e.message}")
            }
        }
    }

    fun resetState() {
        _state.value = AddProductState.Idle
        _selectedImageUri.value = null
    }

    private fun prepareFilePart(context: Context, partName: String, fileUri: Uri): MultipartBody.Part? {
        val file = getFileFromUri(context, fileUri) ?: return null
        val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
        return MultipartBody.Part.createFormData(partName, file.name, requestFile)
    }

    private fun getFileFromUri(context: Context, uri: Uri): File? {
        val contentResolver = context.contentResolver
        val tempFile = File(context.cacheDir, "temp_image_${System.currentTimeMillis()}.jpg")
        
        try {
            val inputStream = contentResolver.openInputStream(uri) ?: return null
            val outputStream = FileOutputStream(tempFile)
            inputStream.copyTo(outputStream)
            inputStream.close()
            outputStream.close()
            return tempFile
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
}



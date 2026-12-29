package com.example.pcbbricks.ui.pages

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pcbbricks.model.CategoryData
import com.example.pcbbricks.model.ProductDetailData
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

sealed class EditProductState {
    object Idle : EditProductState()
    object Loading : EditProductState()
    data class Success(val message: String) : EditProductState()
    data class Error(val message: String) : EditProductState()
}

class EditProductViewModel : ViewModel() {
    private val _state = MutableStateFlow<EditProductState>(EditProductState.Idle)
    val state: StateFlow<EditProductState> = _state.asStateFlow()

    private val _product = MutableStateFlow<ProductDetailData?>(null)
    val product: StateFlow<ProductDetailData?> = _product.asStateFlow()

    private val _categories = MutableStateFlow<List<CategoryData>>(emptyList())
    val categories: StateFlow<List<CategoryData>> = _categories.asStateFlow()

    private val _selectedImageUri = MutableStateFlow<Uri?>(null)
    val selectedImageUri: StateFlow<Uri?> = _selectedImageUri.asStateFlow()

    fun fetchProductDetails(productId: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.getProductDetails(productId)
                if (response.isSuccessful && response.body()?.success == true) {
                    _product.value = response.body()?.data
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun fetchCategories() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.getCategories()
                if (response.isSuccessful && response.body()?.success == true) {
                    _categories.value = response.body()?.data ?: emptyList()
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun onImageSelected(uri: Uri?) {
        _selectedImageUri.value = uri
    }

    fun updateProduct(
        context: Context,
        productId: String,
        name: String,
        price: String,
        description: String,
        discount: String,
        stock: String,
        categoryId: String,
        districts: String, loadingCharge: String, transportUnder80: String, transportAbove80: String) {
        viewModelScope.launch {
            _state.value = EditProductState.Loading
            try {
                val idPart = productId.toRequestBody("text/plain".toMediaTypeOrNull())
                val namePart = name.toRequestBody("text/plain".toMediaTypeOrNull())
                val pricePart = price.replace(",", "").toRequestBody("text/plain".toMediaTypeOrNull())
                val descPart = description.toRequestBody("text/plain".toMediaTypeOrNull())
                val discountPart = discount.toRequestBody("text/plain".toMediaTypeOrNull())
                val stockPart = stock.toRequestBody("text/plain".toMediaTypeOrNull())
                val catPart = categoryId.toRequestBody("text/plain".toMediaTypeOrNull())
                val districtsPart = districts.toRequestBody("text/plain".toMediaTypeOrNull())
                val loadingChargePart = loadingCharge.toRequestBody("text/plain".toMediaTypeOrNull())
                val transportUnder80Part = transportUnder80.toRequestBody("text/plain".toMediaTypeOrNull())
                val transportAbove80Part = transportAbove80.toRequestBody("text/plain".toMediaTypeOrNull())

                var imagePart: MultipartBody.Part? = null
                _selectedImageUri.value?.let { uri ->
                    val file = uriToFile(context, uri)
                    if (file != null) {
                        val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                        imagePart = MultipartBody.Part.createFormData("image", file.name, requestFile)
                    }
                }

                val response = RetrofitClient.apiService.updateProduct(
                    idPart, namePart, pricePart, descPart, discountPart, stockPart, catPart, districtsPart, loadingChargePart, transportUnder80Part, transportAbove80Part, imagePart
                )

                if (response.isSuccessful && response.body()?.success == true) {
                    _state.value = EditProductState.Success(response.body()?.message ?: "Updated successfully")
                } else {
                    _state.value = EditProductState.Error(response.body()?.message ?: "Update failed")
                }
            } catch (e: Exception) {
                _state.value = EditProductState.Error(e.message ?: "Unknown error")
            }
        }
    }

    private fun uriToFile(context: Context, uri: Uri): File? {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val file = File(context.cacheDir, "temp_image_${System.currentTimeMillis()}.jpg")
        val outputStream = FileOutputStream(file)
        inputStream.copyTo(outputStream)
        inputStream.close()
        outputStream.close()
        return file
    }

    fun resetState() {
        _state.value = EditProductState.Idle
    }
}




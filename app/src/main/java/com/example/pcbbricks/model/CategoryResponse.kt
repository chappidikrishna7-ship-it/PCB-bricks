package com.example.pcbbricks.model

data class CategoryResponse(
    val success: Boolean,
    val data: List<CategoryData>,
    val message: String? = null
)

data class CategoryData(
    val id: String,
    val name: String,
    val image: String?,
    val status: String?
)

package com.example.pcbbricks.model

data class ProductDetailResponse(
    val success: Boolean,
    val message: String? = null,
    val data: ProductDetailData? = null
)

data class ProductDetailData(
    val id: String,
    val name: String,
    val description: String?,
    val price: Double,
    val discount: Double,
    val final_price: Double,
    val stock: Int,
    val image: String?,
    val category_id: Int
)

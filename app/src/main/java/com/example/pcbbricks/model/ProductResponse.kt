package com.example.pcbbricks.model

data class ProductResponse(
    val success: Boolean,
    val data: List<ProductData>
)

data class ProductData(
    val id: String, // PHP usually returns ID as string in JSON encoded arrays unless forced to int
    val name: String,
    val image: String,
    val description: String?,
    val discount: String?,
    val price: String?,
    val districts: String?
)

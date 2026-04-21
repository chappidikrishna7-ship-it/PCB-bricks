package com.example.pcbbricks.model

data class OrderResponse(
    val success: Boolean,
    val data: List<OrderData>,
    val message: String? = null
)

data class OrderData(
    val id: String,
    val order_number: String? = null,
    val customer_name: String? = null,
    val product_name: String,
    val product_image: String? = null,
    val quantity: String,
    val total_amount: String? = null,
    val total_price: String? = null,
    val status: String,
    val created_at: String? = null,
    val order_date: String? = null,
    val address: String? = null
)

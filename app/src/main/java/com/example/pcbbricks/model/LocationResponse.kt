package com.example.pcbbricks.model

data class LocationResponse(
    val success: Boolean,
    val message: String? = null,
    val data: LocationData? = null
)

data class LocationData(
    val address: String,
    val city: String,
    val state: String,
    val pincode: String
)

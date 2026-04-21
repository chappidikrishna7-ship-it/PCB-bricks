package com.example.pcbbricks.model

data class SignUpResponse(
    val success: Boolean,
    val message: String,
    val requires_verification: Boolean? = false,
    val email: String? = null,
    val debug_otp: String? = null
)

package com.example.pcbbricks.model

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val data: UserData? = null,
    val requires_verification: Boolean? = false,
    val email: String? = null
)

data class UserData(
    val id: String,
    val name: String,
    val email: String,
    val role: String
)

package com.example.pcbbricks.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pcbbricks.model.LoginRequest
import com.example.pcbbricks.model.UserData
import com.example.pcbbricks.network.RetrofitClient
import com.example.pcbbricks.network.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.content.Context

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(val userData: UserData?) : LoginState()
    data class Error(val message: String) : LoginState()
}

class LoginViewModel : ViewModel() {
    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    fun login(context: Context, email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = LoginState.Error("Email and password cannot be empty")
            return
        }

        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            try {
                val response = RetrofitClient.apiService.login(LoginRequest(email, password))
                if (response.isSuccessful && response.body()?.success == true) {
                    val userData = response.body()?.data
                    if (userData != null) {
                        SessionManager(context).saveSession(userData.id, userData.name, userData.email, userData.role)
                    }
                    _loginState.value = LoginState.Success(userData)
                } else {
                    val errorMsg = if (response.body()?.message != null) {
                        response.body()?.message
                    } else if (!response.isSuccessful) {
                        "Server Error: ${response.code()} ${response.message()}"
                    } else {
                        "Login failed: Unknown error"
                    }
                    _loginState.value = LoginState.Error(errorMsg ?: "Login failed")
                }
            } catch (e: Exception) {
                val msg = e.message ?: "Unknown network error"
                _loginState.value = LoginState.Error("Connection Error: $msg. Check if your BASE_URL (${RetrofitClient.BASE_URL}) is reachable.")
            }
        }
    }

    fun adminLogin(context: Context, email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = LoginState.Error("Email and password cannot be empty")
            return
        }

        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            try {
                val response = RetrofitClient.apiService.adminLogin(LoginRequest(email, password))
                if (response.isSuccessful && response.body()?.success == true) {
                    val userData = response.body()?.data
                    if (userData != null) {
                        val sessionManager = SessionManager(context)
                        sessionManager.saveSession(userData.id, userData.name, userData.email, userData.role)
                    }
                    _loginState.value = LoginState.Success(userData)
                } else {
                    val errorMsg = if (response.body()?.message != null) {
                        response.body()?.message
                    } else if (!response.isSuccessful) {
                        "Server Error: ${response.code()} ${response.message()}"
                    } else {
                        "Login failed: Unknown error"
                    }
                    _loginState.value = LoginState.Error(errorMsg ?: "Login failed")
                }
            } catch (e: Exception) {
                val msg = e.message ?: "Unknown network error"
                _loginState.value = LoginState.Error("Connection Error: $msg. Check if your BASE_URL (${RetrofitClient.BASE_URL}) is reachable.")
            }
        }
    }

    fun resetState() {
        _loginState.value = LoginState.Idle
    }
}

package com.example.pcbbricks.ui.signup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pcbbricks.model.SignUpRequest
import com.example.pcbbricks.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SignUpState {
    object Idle : SignUpState()
    object Loading : SignUpState()
    data class Success(val message: String) : SignUpState()
    data class Error(val message: String) : SignUpState()
}

class SignUpViewModel : ViewModel() {
    private val _signUpState = MutableStateFlow<SignUpState>(SignUpState.Idle)
    val signUpState: StateFlow<SignUpState> = _signUpState.asStateFlow()

    fun signUp(name: String, email: String, pass: String) {
        if (name.isBlank() || email.isBlank() || pass.isBlank()) {
            _signUpState.value = SignUpState.Error("All fields are required")
            return
        }

        viewModelScope.launch {
            _signUpState.value = SignUpState.Loading
            try {
                // SignUpRequest uses 'password' as property name as corrected previously
                val response = RetrofitClient.apiService.register(SignUpRequest(name, email, pass))
                if (response.isSuccessful && response.body()?.success == true) {
                    _signUpState.value = SignUpState.Success(response.body()?.message ?: "Registration successful")
                } else {
                    val errorMsg = if (response.body()?.message != null) {
                        response.body()?.message
                    } else if (!response.isSuccessful) {
                        val serverMessage = try {
                            val raw = response.errorBody()?.string()
                            if (!raw.isNullOrBlank()) {
                                org.json.JSONObject(raw).optString("message").takeIf { it.isNotBlank() }
                            } else {
                                null
                            }
                        } catch (_: Exception) {
                            null
                        }
                        serverMessage ?: "Server Error: ${response.code()} ${response.message()}"
                    } else {
                        "Registration failed: Unknown error"
                    }
                    _signUpState.value = SignUpState.Error(errorMsg ?: "Registration failed")
                }
            } catch (e: Exception) {
                _signUpState.value = SignUpState.Error(e.message ?: "Network error. Check connection.")
            }
        }
    }

    fun resetState() {
        _signUpState.value = SignUpState.Idle
    }
}

package com.example.pcbbricks.ui.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.pcbbricks.network.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ProfileState(
    val name: String = "",
    val email: String = "",
    val role: String = "",
    val isLoggedIn: Boolean = true
)

class ProfileViewModel : ViewModel() {
    private val _state = MutableStateFlow(ProfileState())
    val state = _state.asStateFlow()

    fun loadProfile(context: Context) {
        val sessionManager = SessionManager(context)
        _state.value = ProfileState(
            name = sessionManager.getUserName() ?: "User",
            email = sessionManager.getUserEmail() ?: "",
            role = sessionManager.getUserRole() ?: "",
            isLoggedIn = sessionManager.isLoggedIn()
        )
    }

    fun logout(context: Context) {
        SessionManager(context).logout()
        _state.value = _state.value.copy(isLoggedIn = false)
    }
}

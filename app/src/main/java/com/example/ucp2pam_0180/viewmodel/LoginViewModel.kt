package com.example.ucp2pam_0180.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0180.repository.AuthRepository
import com.example.ucp2pam_0180.utils.ErrorHandler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    fun onEmailChange(value: String) {
        uiState = uiState.copy(email = value.trim(), errorMessage = null)
    }

    fun onPasswordChange(value: String) {
        uiState = uiState.copy(password = value, errorMessage = null)
    }

    private fun validasi(): String? = when {
        uiState.email.isBlank() || uiState.password.isBlank() -> "Email dan password wajib diisi"
        !Patterns.EMAIL_ADDRESS.matcher(uiState.email).matches() -> "Format email tidak valid"
        else -> null
    }

    fun login() {
        val error = validasi()
        if (error != null) {
            uiState = uiState.copy(errorMessage = error)
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            uiState = try {
                authRepository.login(uiState.email, uiState.password)
                uiState.copy(isLoading = false, isSuccess = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                uiState.copy(isLoading = false, errorMessage = ErrorHandler.getMessage(e))
            }
        }
    }
}

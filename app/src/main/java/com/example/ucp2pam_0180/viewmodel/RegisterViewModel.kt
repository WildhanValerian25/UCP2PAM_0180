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

data class RegisterUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val konfirmasiPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {

    var uiState by mutableStateOf(RegisterUiState())
        private set

    fun onUsernameChange(value: String) {
        uiState = uiState.copy(username = value.trim(), errorMessage = null)
    }

    fun onEmailChange(value: String) {
        uiState = uiState.copy(email = value.trim(), errorMessage = null)
    }

    fun onPasswordChange(value: String) {
        uiState = uiState.copy(password = value, errorMessage = null)
    }

    fun onKonfirmasiChange(value: String) {
        uiState = uiState.copy(konfirmasiPassword = value, errorMessage = null)
    }

    /** Aturan disamakan dengan validasi backend (auth.validation.js) */
    private fun validasi(): String? = with(uiState) {
        when {
            username.isBlank() || email.isBlank() || password.isBlank() -> "Semua field wajib diisi"
            username.length < 3 -> "Username minimal 3 karakter"
            username.contains(" ") -> "Username tidak boleh mengandung spasi"
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Format email tidak valid"
            password.length < 8 -> "Password minimal 8 karakter"
            password != konfirmasiPassword -> "Konfirmasi password tidak sama"
            else -> null
        }
    }

    fun register() {
        val error = validasi()
        if (error != null) {
            uiState = uiState.copy(errorMessage = error)
            return
        }
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            uiState = try {
                val response = authRepository.register(uiState.username, uiState.email, uiState.password)
                uiState.copy(isLoading = false, successMessage = response.message)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                uiState.copy(isLoading = false, errorMessage = ErrorHandler.getMessage(e))
            }
        }
    }
}

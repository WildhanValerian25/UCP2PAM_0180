package com.example.ucp2pam_0180.repository

import com.example.ucp2pam_0180.data.local.TokenManager
import com.example.ucp2pam_0180.data.model.LoginRequest
import com.example.ucp2pam_0180.data.model.LoginResponse
import com.example.ucp2pam_0180.data.model.RegisterRequest
import com.example.ucp2pam_0180.data.model.RegisterResponse
import com.example.ucp2pam_0180.data.remote.ApiService
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val token: Flow<String?>
    val username: Flow<String?>
    suspend fun login(email: String, password: String): LoginResponse
    suspend fun register(username: String, email: String, password: String): RegisterResponse
    suspend fun logout()
}

class NetworkAuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) : AuthRepository {

    override val token: Flow<String?> = tokenManager.token
    override val username: Flow<String?> = tokenManager.username

    override suspend fun login(email: String, password: String): LoginResponse {
        val response = apiService.login(LoginRequest(email, password))
        // Token disimpan agar request berikutnya otomatis membawa Bearer token
        tokenManager.saveSession(response.token, response.user.username)
        return response
    }

    override suspend fun register(username: String, email: String, password: String): RegisterResponse =
        apiService.register(RegisterRequest(username, email, password))

    override suspend fun logout() {
        tokenManager.clearSession()
    }
}

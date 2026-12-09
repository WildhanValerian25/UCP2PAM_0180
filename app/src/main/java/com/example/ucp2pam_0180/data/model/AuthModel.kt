package com.example.ucp2pam_0180.data.model

/** Body untuk POST /auth/login */
data class LoginRequest(
    val email: String,
    val password: String
)

/** Body untuk POST /auth/register */
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class User(
    val id: String,
    val username: String,
    val email: String? = null
)

/** Response login: { message, token, user } */
data class LoginResponse(
    val message: String,
    val token: String,
    val user: User
)

/** Response register: { message, data } */
data class RegisterResponse(
    val message: String,
    val data: User?
)

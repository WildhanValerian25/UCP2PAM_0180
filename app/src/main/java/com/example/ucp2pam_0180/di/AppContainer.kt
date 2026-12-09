package com.example.ucp2pam_0180.di

import android.content.Context
import com.example.ucp2pam_0180.data.local.TokenManager
import com.example.ucp2pam_0180.data.remote.ApiService
import com.example.ucp2pam_0180.data.remote.RetrofitClient
import com.example.ucp2pam_0180.repository.AuthRepository
import com.example.ucp2pam_0180.repository.HewanRepository
import com.example.ucp2pam_0180.repository.NetworkAuthRepository
import com.example.ucp2pam_0180.repository.NetworkHewanRepository

/** Container dependency manual (dipakai oleh PenyediaViewModel) */
interface AppContainer {
    val authRepository: AuthRepository
    val hewanRepository: HewanRepository
}

class DefaultAppContainer(context: Context) : AppContainer {

    private val tokenManager = TokenManager(context)

    private val apiService: ApiService by lazy {
        RetrofitClient.create(tokenManager)
    }

    override val authRepository: AuthRepository by lazy {
        NetworkAuthRepository(apiService, tokenManager)
    }

    override val hewanRepository: HewanRepository by lazy {
        NetworkHewanRepository(apiService)
    }
}

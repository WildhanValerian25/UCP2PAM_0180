package com.example.ucp2pam_0180.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0180.repository.AuthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Mengecek apakah token tersimpan, untuk menentukan halaman awal */
class SessionViewModel(private val authRepository: AuthRepository) : ViewModel() {

    /** null = masih membaca DataStore, true = sudah login, false = belum login */
    val isLoggedIn: StateFlow<Boolean?> = authRepository.token
        .map { !it.isNullOrBlank() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val username: StateFlow<String> = authRepository.username
        .map { it.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }
}

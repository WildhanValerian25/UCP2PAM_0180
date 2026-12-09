package com.example.ucp2pam_0180.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ucp2pam_0180.TernakApp

/** Factory tunggal untuk membuat semua ViewModel beserta repository-nya */
object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer { SessionViewModel(aplikasiTernak().container.authRepository) }
        initializer { LoginViewModel(aplikasiTernak().container.authRepository) }
        initializer { RegisterViewModel(aplikasiTernak().container.authRepository) }
        initializer { HomeViewModel(aplikasiTernak().container.hewanRepository) }
        initializer { DetailViewModel(createSavedStateHandle(), aplikasiTernak().container.hewanRepository) }
        initializer { FormViewModel(createSavedStateHandle(), aplikasiTernak().container.hewanRepository) }
    }
}

fun CreationExtras.aplikasiTernak(): TernakApp =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TernakApp)

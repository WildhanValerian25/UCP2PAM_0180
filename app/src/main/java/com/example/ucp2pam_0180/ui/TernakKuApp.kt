package com.example.ucp2pam_0180.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam_0180.ui.navigation.DestinasiHome
import com.example.ucp2pam_0180.ui.navigation.DestinasiLogin
import com.example.ucp2pam_0180.ui.navigation.TernakNavHost
import com.example.ucp2pam_0180.viewmodel.PenyediaViewModel
import com.example.ucp2pam_0180.viewmodel.SessionViewModel

@Composable
fun TernakKuApp(
    sessionViewModel: SessionViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val isLoggedIn by sessionViewModel.isLoggedIn.collectAsStateWithLifecycle()

    when (val status = isLoggedIn) {
        // Masih membaca token dari DataStore
        null -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        else -> {
            // Halaman awal ditentukan sekali saja saat aplikasi dibuka
            val startDestination = remember {
                if (status) DestinasiHome.route else DestinasiLogin.route
            }
            TernakNavHost(startDestination = startDestination, sessionViewModel = sessionViewModel)
        }
    }
}

package com.example.ucp2pam_0180.ui.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2pam_0180.ui.screen.DetailScreen
import com.example.ucp2pam_0180.ui.screen.FormScreen
import com.example.ucp2pam_0180.ui.screen.HomeScreen
import com.example.ucp2pam_0180.ui.screen.LoginScreen
import com.example.ucp2pam_0180.ui.screen.RegisterScreen
import com.example.ucp2pam_0180.viewmodel.SessionViewModel

@Composable
fun TernakNavHost(
    startDestination: String,
    sessionViewModel: SessionViewModel,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val username by sessionViewModel.username.collectAsStateWithLifecycle()

    /** Hapus token lalu kembali ke Login dan bersihkan back stack */
    val keluarKeLogin: (String) -> Unit = { pesan ->
        sessionViewModel.logout()
        Toast.makeText(context, pesan, Toast.LENGTH_SHORT).show()
        navController.navigate(DestinasiLogin.route) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }
    val sesiBerakhir: () -> Unit = { keluarKeLogin("Sesi berakhir, silakan login ulang") }

    NavHost(navController = navController, startDestination = startDestination) {

        composable(DestinasiLogin.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                onRegisterClick = { navController.navigate(DestinasiRegister.route) }
            )
        }

        composable(DestinasiRegister.route) {
            RegisterScreen(
                onRegisterSuccess = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(DestinasiHome.route) {
            HomeScreen(
                username = username,
                onAddClick = { navController.navigate(DestinasiForm.createRoute()) },
                onItemClick = { id -> navController.navigate(DestinasiDetail.createRoute(id)) },
                onLogout = { keluarKeLogin("Berhasil logout") },
                onSessionExpired = sesiBerakhir
            )
        }

        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.HEWAN_ID) { type = NavType.IntType })
        ) {
            DetailScreen(
                onNavigateBack = { navController.popBackStack() },
                onEditClick = { id -> navController.navigate(DestinasiForm.createRoute(id)) },
                onDeleted = { navController.popBackStack() },
                onSessionExpired = sesiBerakhir
            )
        }

        composable(
            route = DestinasiForm.routeWithArgs,
            arguments = listOf(navArgument(DestinasiForm.HEWAN_ID) {
                type = NavType.IntType
                defaultValue = DestinasiForm.TANPA_ID
            })
        ) {
            FormScreen(
                onNavigateBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
                onSessionExpired = sesiBerakhir
            )
        }
    }
}

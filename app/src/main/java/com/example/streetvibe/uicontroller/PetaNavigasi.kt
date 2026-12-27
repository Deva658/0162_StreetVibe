package com.example.streetvibe.uicontroller

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.streetvibe.uicontroller.route.DestinasiDetailProduk
import com.example.streetvibe.uicontroller.route.DestinasiHome
import com.example.streetvibe.uicontroller.route.DestinasiLogin
import com.example.streetvibe.uicontroller.route.DestinasiRegister
import com.example.streetvibe.view.HalamanDetailProduk
import com.example.streetvibe.view.HalamanHome
import com.example.streetvibe.view.HalamanLogin
import com.example.streetvibe.view.HalamanRegister
import com.example.streetvibe.viewmodel.AuthViewModel
import com.example.streetvibe.viewmodel.HomeViewModel
import com.example.streetvibe.viewmodel.provider.PenyediaViewModel

@Composable
fun StreetVibeNavApp(
    modifier: Modifier = Modifier,
    startDestination: String = DestinasiLogin.route,
    navController: NavHostController = rememberNavController()
) {
    HostNavigasi(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    )
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    // Dipakai bersama oleh Login & Register agar email + pesan sukses register ikut terbawa
    val authViewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            HalamanLogin(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }

        composable(DestinasiRegister.route) {
            HalamanRegister(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    Toast.makeText(
                        context,
                        "Registrasi berhasil, silakan masuk",
                        Toast.LENGTH_SHORT
                    ).show()
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(DestinasiHome.route) {
            val homeViewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanHome(
                viewModel = homeViewModel,
                onProductClick = { idProduk ->
                    navController.navigate("${DestinasiDetailProduk.route}/$idProduk")
                },
                onLogoutSuccess = {
                    authViewModel.clearMessages()
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = DestinasiDetailProduk.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiDetailProduk.itemIdArg) {
                    type = NavType.IntType
                }
            )
        ) {
            HalamanDetailProduk(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onBeliClick = {
                    // Dihubungkan ke halaman Checkout pada tahap 50% kedua minggu depan
                    Toast.makeText(
                        context,
                        "Fitur Checkout dikerjakan pada tahap berikutnya",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }
    }
}
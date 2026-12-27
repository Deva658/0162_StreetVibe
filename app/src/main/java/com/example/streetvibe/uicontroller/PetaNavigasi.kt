package com.example.streetvibe.uicontroller

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.example.streetvibe.uicontroller.route.DestinasiProfil
import com.example.streetvibe.uicontroller.route.DestinasiRegister
import com.example.streetvibe.view.HalamanDetailProduk
import com.example.streetvibe.view.HalamanHome
import com.example.streetvibe.view.HalamanLogin
import com.example.streetvibe.view.HalamanProfil
import com.example.streetvibe.view.HalamanRegister
import com.example.streetvibe.viewmodel.AuthViewModel
import com.example.streetvibe.viewmodel.HomeViewModel
import com.example.streetvibe.viewmodel.ProfileViewModel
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

        composable(DestinasiHome.route) { backStackEntry ->
            val homeViewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
            val profileUpdated by backStackEntry.savedStateHandle
                .getStateFlow("profile_updated", false)
                .collectAsState()

            LaunchedEffect(profileUpdated) {
                if (profileUpdated) {
                    homeViewModel.refreshUserAndCatalog()
                    backStackEntry.savedStateHandle["profile_updated"] = false
                }
            }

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
                },
                onNavigateToProfile = {
                    navController.navigate(DestinasiProfil.route)
                },
                onNavigateToSeller = {
                    Toast.makeText(
                        context,
                        "Etalase Seller dikerjakan pada Tahap 4",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }

        composable(DestinasiProfil.route) {
            val profileViewModel: ProfileViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanProfil(
                viewModel = profileViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onProfileChanged = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("profile_updated", true)
                },
                onNavigateToSeller = {
                    Toast.makeText(
                        context,
                        "Etalase Seller dikerjakan pada Tahap 4",
                        Toast.LENGTH_SHORT
                    ).show()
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
                    Toast.makeText(
                        context,
                        "Fitur Checkout dikerjakan pada Tahap 5",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }
    }
}
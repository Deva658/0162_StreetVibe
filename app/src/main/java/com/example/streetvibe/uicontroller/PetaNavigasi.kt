package com.example.streetvibe.uicontroller

import android.net.Uri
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
import com.example.streetvibe.R
import com.example.streetvibe.StreetVibeApp
import com.example.streetvibe.uicontroller.route.DestinasiCheckout
import com.example.streetvibe.uicontroller.route.DestinasiDetailProduk
import com.example.streetvibe.uicontroller.route.DestinasiDetailTransaksi
import com.example.streetvibe.uicontroller.route.DestinasiEReceipt
import com.example.streetvibe.uicontroller.route.DestinasiEtalaseSeller
import com.example.streetvibe.uicontroller.route.DestinasiFormProduk
import com.example.streetvibe.uicontroller.route.DestinasiHome
import com.example.streetvibe.uicontroller.route.DestinasiKelolaKategori
import com.example.streetvibe.uicontroller.route.DestinasiLogin
import com.example.streetvibe.uicontroller.route.DestinasiProfil
import com.example.streetvibe.uicontroller.route.DestinasiRegister
import com.example.streetvibe.uicontroller.route.DestinasiRiwayatTransaksi
import com.example.streetvibe.view.HalamanCheckout
import com.example.streetvibe.view.HalamanDetailProduk
import com.example.streetvibe.view.HalamanDetailTransaksi
import com.example.streetvibe.view.HalamanEReceipt
import com.example.streetvibe.view.HalamanEtalaseSeller
import com.example.streetvibe.view.HalamanFormProduk
import com.example.streetvibe.view.HalamanHome
import com.example.streetvibe.view.HalamanKelolaKategori
import com.example.streetvibe.view.HalamanLogin
import com.example.streetvibe.view.HalamanProfil
import com.example.streetvibe.view.HalamanRegister
import com.example.streetvibe.view.HalamanRiwayatTransaksi
import com.example.streetvibe.viewmodel.AuthViewModel
import com.example.streetvibe.viewmodel.CategoryViewModel
import com.example.streetvibe.viewmodel.CheckoutViewModel
import com.example.streetvibe.viewmodel.DetailTransaksiViewModel
import com.example.streetvibe.viewmodel.EReceiptViewModel
import com.example.streetvibe.viewmodel.FormProdukViewModel
import com.example.streetvibe.viewmodel.HomeViewModel
import com.example.streetvibe.viewmodel.ProfileViewModel
import com.example.streetvibe.viewmodel.SellerProductsViewModel
import com.example.streetvibe.viewmodel.TransactionListViewModel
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
    val app = context.applicationContext as StreetVibeApp
    val authViewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)

    // Redirect otomatis ke Login jika refresh token ditolak server (401/403)
    LaunchedEffect(app) {
        app.container.sessionExpiredEvents.collect {
            if (navController.currentDestination?.route != DestinasiLogin.route) {
                authViewModel.clearMessages()
                Toast.makeText(
                    context,
                    context.getString(R.string.msg_session_expired),
                    Toast.LENGTH_SHORT
                ).show()
                navController.navigate(DestinasiLogin.route) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            LaunchedEffect(Unit) {
                authViewModel.clearMessages()
            }
            HalamanLogin(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = {
                    authViewModel.clearMessages()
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
                        context.getString(R.string.msg_register_success),
                        Toast.LENGTH_SHORT
                    ).show()
                    authViewModel.clearMessages()
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToLogin = {
                    authViewModel.clearMessages()
                    navController.popBackStack()
                }
            )
        }

        composable(DestinasiHome.route) { backStackEntry ->
            val homeViewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
            val catalogUpdated by backStackEntry.savedStateHandle
                .getStateFlow("profile_updated", false)
                .collectAsState()

            LaunchedEffect(catalogUpdated) {
                if (catalogUpdated) {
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
                onNavigateToTransactions = {
                    navController.navigate(DestinasiRiwayatTransaksi.route)
                },
                onNavigateToSeller = {
                    navController.navigate(DestinasiEtalaseSeller.route)
                }
            )
        }

        composable(DestinasiProfil.route) {
            val profileViewModel: ProfileViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanProfil(
                viewModel = profileViewModel,
                onAccountDeleted = {
                    authViewModel.clearMessages()
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                onProfileChanged = {
                    runCatching {
                        navController.getBackStackEntry(DestinasiHome.route)
                            .savedStateHandle["profile_updated"] = true
                    }
                },
                onNavigateToSeller = {
                    navController.navigate(DestinasiEtalaseSeller.route)
                }
            )
        }

        composable(DestinasiEtalaseSeller.route) { backStackEntry ->
            val sellerViewModel: SellerProductsViewModel = viewModel(factory = PenyediaViewModel.Factory)
            val sellerUpdated by backStackEntry.savedStateHandle
                .getStateFlow("seller_products_updated", false)
                .collectAsState()

            LaunchedEffect(sellerUpdated) {
                if (sellerUpdated) {
                    sellerViewModel.loadSellerProducts()
                    backStackEntry.savedStateHandle["seller_products_updated"] = false
                }
            }

            HalamanEtalaseSeller(
                viewModel = sellerViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onAddProduct = {
                    navController.navigate("${DestinasiFormProduk.route}/0")
                },
                onEditProduct = { idProduk ->
                    navController.navigate("${DestinasiFormProduk.route}/$idProduk")
                },
                onManageCategories = {
                    navController.navigate(DestinasiKelolaKategori.route)
                },
                onDataChanged = {
                    runCatching {
                        navController.getBackStackEntry(DestinasiHome.route)
                            .savedStateHandle["profile_updated"] = true
                    }
                }
            )
        }

        composable(
            route = DestinasiFormProduk.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiFormProduk.itemIdArg) {
                    type = NavType.IntType
                }
            )
        ) {
            val formViewModel: FormProdukViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanFormProduk(
                viewModel = formViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onSaveSuccess = { message ->
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("seller_products_updated", true)
                    runCatching {
                        navController.getBackStackEntry(DestinasiHome.route)
                            .savedStateHandle["profile_updated"] = true
                    }
                    navController.popBackStack()
                }
            )
        }

        composable(DestinasiKelolaKategori.route) {
            val categoryViewModel: CategoryViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanKelolaKategori(
                viewModel = categoryViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onDataChanged = {
                    runCatching {
                        navController.getBackStackEntry(DestinasiHome.route)
                            .savedStateHandle["profile_updated"] = true
                    }
                    runCatching {
                        navController.getBackStackEntry(DestinasiEtalaseSeller.route)
                            .savedStateHandle["seller_products_updated"] = true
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
                onBeliClick = { product ->
                    navController.navigate("${DestinasiCheckout.route}/${product.idProduk}")
                }
            )
        }

        composable(
            route = DestinasiCheckout.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiCheckout.itemIdArg) {
                    type = NavType.IntType
                }
            )
        ) {
            val checkoutViewModel: CheckoutViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanCheckout(
                viewModel = checkoutViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onOrderSuccess = { idTransaksi, message ->
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    runCatching {
                        navController.getBackStackEntry(DestinasiHome.route)
                            .savedStateHandle["profile_updated"] = true
                    }
                    runCatching {
                        navController.getBackStackEntry(DestinasiEtalaseSeller.route)
                            .savedStateHandle["seller_products_updated"] = true
                    }
                    runCatching {
                        navController.getBackStackEntry(DestinasiRiwayatTransaksi.route)
                            .savedStateHandle["transactions_updated"] = true
                    }
                    navController.navigate("${DestinasiDetailTransaksi.route}/$idTransaksi") {
                        popUpTo(DestinasiDetailProduk.routeWithArgs) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(DestinasiRiwayatTransaksi.route) { backStackEntry ->
            val txViewModel: TransactionListViewModel = viewModel(factory = PenyediaViewModel.Factory)
            val txUpdated by backStackEntry.savedStateHandle
                .getStateFlow("transactions_updated", false)
                .collectAsState()

            LaunchedEffect(txUpdated) {
                if (txUpdated) {
                    txViewModel.refreshAll()
                    backStackEntry.savedStateHandle["transactions_updated"] = false
                }
            }

            HalamanRiwayatTransaksi(
                viewModel = txViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onTransactionClick = { idTransaksi ->
                    navController.navigate("${DestinasiDetailTransaksi.route}/$idTransaksi")
                },
                onOpenReceipt = { kodeStruk ->
                    navController.navigate("${DestinasiEReceipt.route}/${Uri.encode(kodeStruk)}")
                }
            )
        }

        composable(
            route = DestinasiDetailTransaksi.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiDetailTransaksi.itemIdArg) {
                    type = NavType.IntType
                }
            )
        ) {
            val detailTxViewModel: DetailTransaksiViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanDetailTransaksi(
                viewModel = detailTxViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onOpenReceipt = { kodeStruk ->
                    navController.navigate("${DestinasiEReceipt.route}/${Uri.encode(kodeStruk)}")
                },
                onStatusChanged = { newStatus ->
                    runCatching {
                        navController.getBackStackEntry(DestinasiRiwayatTransaksi.route)
                            .savedStateHandle["transactions_updated"] = true
                    }
                    if (newStatus.equals("Dibatalkan", ignoreCase = true)) {
                        runCatching {
                            navController.getBackStackEntry(DestinasiHome.route)
                                .savedStateHandle["profile_updated"] = true
                        }
                        runCatching {
                            navController.getBackStackEntry(DestinasiEtalaseSeller.route)
                                .savedStateHandle["seller_products_updated"] = true
                        }
                    }
                },
                onReceiptSaved = {
                    runCatching {
                        navController.getBackStackEntry(DestinasiRiwayatTransaksi.route)
                            .savedStateHandle["transactions_updated"] = true
                    }
                }
            )
        }

        composable(
            route = DestinasiEReceipt.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiEReceipt.kodeStrukArg) {
                    type = NavType.StringType
                }
            )
        ) {
            val receiptViewModel: EReceiptViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanEReceipt(
                viewModel = receiptViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onReceiptDeleted = {
                    runCatching {
                        navController.getBackStackEntry(DestinasiRiwayatTransaksi.route)
                            .savedStateHandle["transactions_updated"] = true
                    }
                    navController.popBackStack()
                }
            )
        }
    }
}
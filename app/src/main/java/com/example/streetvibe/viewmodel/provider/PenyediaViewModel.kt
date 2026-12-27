package com.example.streetvibe.viewmodel.provider

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.streetvibe.StreetVibeApp
import com.example.streetvibe.viewmodel.AuthViewModel
import com.example.streetvibe.viewmodel.CategoryViewModel
import com.example.streetvibe.viewmodel.CheckoutViewModel
import com.example.streetvibe.viewmodel.DetailProdukViewModel
import com.example.streetvibe.viewmodel.DetailTransaksiViewModel
import com.example.streetvibe.viewmodel.EReceiptViewModel
import com.example.streetvibe.viewmodel.FormProdukViewModel
import com.example.streetvibe.viewmodel.HomeViewModel
import com.example.streetvibe.viewmodel.ProfileViewModel
import com.example.streetvibe.viewmodel.SellerProductsViewModel
import com.example.streetvibe.viewmodel.TransactionListViewModel

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            AuthViewModel(
                authRepository = streetVibeApp().container.authRepository
            )
        }
        initializer {
            HomeViewModel(
                productRepository = streetVibeApp().container.productRepository,
                authRepository = streetVibeApp().container.authRepository,
                baseUrl = streetVibeApp().container.baseUrl
            )
        }
        initializer {
            DetailProdukViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                productRepository = streetVibeApp().container.productRepository,
                authRepository = streetVibeApp().container.authRepository,
                baseUrl = streetVibeApp().container.baseUrl
            )
        }
        initializer {
            ProfileViewModel(
                authRepository = streetVibeApp().container.authRepository
            )
        }
        initializer {
            SellerProductsViewModel(
                productRepository = streetVibeApp().container.productRepository,
                authRepository = streetVibeApp().container.authRepository,
                baseUrl = streetVibeApp().container.baseUrl
            )
        }
        initializer {
            FormProdukViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                productRepository = streetVibeApp().container.productRepository,
                baseUrl = streetVibeApp().container.baseUrl
            )
        }
        initializer {
            CategoryViewModel(
                productRepository = streetVibeApp().container.productRepository
            )
        }
        initializer {
            CheckoutViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                productRepository = streetVibeApp().container.productRepository,
                transactionRepository = streetVibeApp().container.transactionRepository,
                authRepository = streetVibeApp().container.authRepository,
                baseUrl = streetVibeApp().container.baseUrl
            )
        }
        initializer {
            TransactionListViewModel(
                transactionRepository = streetVibeApp().container.transactionRepository
            )
        }
        initializer {
            DetailTransaksiViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                transactionRepository = streetVibeApp().container.transactionRepository,
                authRepository = streetVibeApp().container.authRepository,
                baseUrl = streetVibeApp().container.baseUrl
            )
        }
        initializer {
            EReceiptViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                transactionRepository = streetVibeApp().container.transactionRepository
            )
        }
    }
}

fun CreationExtras.streetVibeApp(): StreetVibeApp =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as StreetVibeApp)
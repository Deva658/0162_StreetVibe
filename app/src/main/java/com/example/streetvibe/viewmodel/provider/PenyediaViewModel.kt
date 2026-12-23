package com.example.streetvibe.viewmodel.provider

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.streetvibe.StreetVibeApp
import com.example.streetvibe.viewmodel.AuthViewModel
import com.example.streetvibe.viewmodel.DetailProdukViewModel
import com.example.streetvibe.viewmodel.HomeViewModel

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
                baseUrl = streetVibeApp().container.baseUrl
            )
        }
    }
}

fun CreationExtras.streetVibeApp(): StreetVibeApp =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as StreetVibeApp)
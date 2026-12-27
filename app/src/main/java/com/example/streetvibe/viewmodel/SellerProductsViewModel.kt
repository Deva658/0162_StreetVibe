package com.example.streetvibe.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.streetvibe.modeldata.ProductData
import com.example.streetvibe.repositori.AuthRepository
import com.example.streetvibe.repositori.ProductRepository
import kotlinx.coroutines.launch

data class SellerProductsUiState(
    val allProducts: List<ProductData> = emptyList(),
    val selectedStatusFilter: String? = null, // null = Semua, "Tersedia", "Terjual"
    val isLoading: Boolean = false,
    val isDeleting: Boolean = false,
    val loadErrorMessage: String? = null,
    val snackbarMessage: String? = null,
    val productPendingDelete: ProductData? = null
) {
    val displayedProducts: List<ProductData>
        get() = if (selectedStatusFilter == null) {
            allProducts
        } else {
            allProducts.filter { it.status.equals(selectedStatusFilter, ignoreCase = true) }
        }
}

class SellerProductsViewModel(
    private val productRepository: ProductRepository,
    private val authRepository: AuthRepository,
    val baseUrl: String = "http://10.0.2.2:3000/"
) : ViewModel() {

    var uiState by mutableStateOf(SellerProductsUiState())
        private set

    init {
        loadSellerProducts()
    }

    fun loadSellerProducts() {
        val sellerId = authRepository.getSavedUser()?.idUser
        if (sellerId == null) {
            uiState = uiState.copy(
                isLoading = false,
                loadErrorMessage = "Sesi pengguna tidak ditemukan"
            )
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, loadErrorMessage = null)
            productRepository.getProducts(
                status = "all",
                idSeller = sellerId
            ).onSuccess { list ->
                uiState = uiState.copy(
                    isLoading = false,
                    allProducts = list,
                    loadErrorMessage = null
                )
            }.onFailure { err ->
                uiState = uiState.copy(
                    isLoading = false,
                    loadErrorMessage = err.message
                )
            }
        }
    }

    fun onStatusFilterChange(status: String?) {
        uiState = uiState.copy(selectedStatusFilter = status)
    }

    fun requestDelete(product: ProductData) {
        uiState = uiState.copy(productPendingDelete = product)
    }

    fun dismissDeleteDialog() {
        uiState = uiState.copy(productPendingDelete = null)
    }

    fun confirmDelete(onDataChanged: () -> Unit) {
        val target = uiState.productPendingDelete ?: return
        uiState = uiState.copy(productPendingDelete = null, isDeleting = true)

        viewModelScope.launch {
            productRepository.deleteProduct(target.idProduk)
                .onSuccess { response ->
                    uiState = uiState.copy(
                        isDeleting = false,
                        allProducts = uiState.allProducts.filterNot { it.idProduk == target.idProduk },
                        snackbarMessage = response.message
                    )
                    onDataChanged()
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isDeleting = false,
                        snackbarMessage = err.message
                    )
                }
        }
    }

    fun clearSnackbar() {
        uiState = uiState.copy(snackbarMessage = null)
    }
}
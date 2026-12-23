package com.example.streetvibe.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.streetvibe.modeldata.CategoryData
import com.example.streetvibe.modeldata.ProductData
import com.example.streetvibe.modeldata.UserData
import com.example.streetvibe.repositori.AuthRepository
import com.example.streetvibe.repositori.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = false,
    val categories: List<CategoryData> = emptyList(),
    val products: List<ProductData> = emptyList(),
    val selectedKategori: String? = null,
    val currentUser: UserData? = null,
    val baseUrl: String = "",
    val errorMessage: String? = null
)

class HomeViewModel(
    private val productRepository: ProductRepository,
    private val authRepository: AuthRepository,
    private val baseUrl: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HomeUiState(
            currentUser = authRepository.getSavedUser(),
            baseUrl = baseUrl
        )
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHomeData()
    }

    fun loadHomeData() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    currentUser = authRepository.getSavedUser()
                )
            }

            val categoriesResult = productRepository.getCategories()
            val categories = categoriesResult.getOrElse { _uiState.value.categories }

            val productsResult = productRepository.getProducts(
                kategori = _uiState.value.selectedKategori
            )
            productsResult.fold(
                onSuccess = { products ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            categories = categories,
                            products = products,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            categories = categories,
                            errorMessage = error.message ?: "Gagal memuat katalog produk"
                        )
                    }
                }
            )
        }
    }

    fun selectCategory(namaKategori: String?) {
        _uiState.update { it.copy(selectedKategori = namaKategori) }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = productRepository.getProducts(kategori = namaKategori)
            result.fold(
                onSuccess = { products ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            products = products,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal memfilter produk"
                        )
                    }
                }
            )
        }
    }
}
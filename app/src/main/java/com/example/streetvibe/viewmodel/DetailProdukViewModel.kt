package com.example.streetvibe.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.streetvibe.modeldata.ProductData
import com.example.streetvibe.repositori.AuthRepository
import com.example.streetvibe.repositori.ProductRepository
import com.example.streetvibe.uicontroller.route.DestinasiDetailProduk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailProdukUiState(
    val isLoading: Boolean = false,
    val product: ProductData? = null,
    val isOwnProduct: Boolean = false,
    val baseUrl: String = "",
    val errorMessage: String? = null
)

class DetailProdukViewModel(
    savedStateHandle: SavedStateHandle,
    private val productRepository: ProductRepository,
    private val authRepository: AuthRepository,
    private val baseUrl: String
) : ViewModel() {

    private val idProduk: Int = savedStateHandle.get<Int>(DestinasiDetailProduk.itemIdArg) ?: 0

    private val _uiState = MutableStateFlow(DetailProdukUiState(baseUrl = baseUrl))
    val uiState: StateFlow<DetailProdukUiState> = _uiState.asStateFlow()

    init {
        loadDetail()
    }

    fun loadDetail() {
        if (idProduk <= 0) {
            _uiState.update { it.copy(errorMessage = "ID produk tidak valid") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = productRepository.getProductById(idProduk)
            result.fold(
                onSuccess = { product ->
                    val currentUserId = authRepository.getSavedUser()?.idUser
                    val isOwn = currentUserId != null && product.idSeller == currentUserId
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            product = product,
                            isOwnProduct = isOwn,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isOwnProduct = false,
                            errorMessage = error.message ?: "Gagal memuat detail produk"
                        )
                    }
                }
            )
        }
    }
}
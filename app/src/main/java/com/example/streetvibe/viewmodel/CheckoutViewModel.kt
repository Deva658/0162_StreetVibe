package com.example.streetvibe.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.streetvibe.R
import com.example.streetvibe.modeldata.CreateTransactionItemRequest
import com.example.streetvibe.modeldata.CreateTransactionRequest
import com.example.streetvibe.modeldata.ProductData
import com.example.streetvibe.repositori.AuthRepository
import com.example.streetvibe.repositori.ProductRepository
import com.example.streetvibe.repositori.TransactionRepository
import com.example.streetvibe.uicontroller.route.DestinasiCheckout
import kotlinx.coroutines.launch

data class CheckoutUiState(
    val product: ProductData? = null,
    val alamatPengiriman: String = "",
    val selectedMetode: String = CheckoutViewModel.METODE_OPTIONS.first(),
    val selectedKurir: String = CheckoutViewModel.KURIR_OPTIONS.first(),
    @get:StringRes val alamatErrorRes: Int? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val loadErrorMessage: String? = null,
    val snackbarMessage: String? = null,
    @get:StringRes val snackbarMessageRes: Int? = null
)

class CheckoutViewModel(
    savedStateHandle: SavedStateHandle,
    private val productRepository: ProductRepository,
    private val transactionRepository: TransactionRepository,
    private val authRepository: AuthRepository,
    val baseUrl: String
) : ViewModel() {

    private val idProduk: Int = savedStateHandle.get<Int>(DestinasiCheckout.itemIdArg) ?: 0

    var uiState by mutableStateOf(
        CheckoutUiState(
            alamatPengiriman = authRepository.getSavedUser()?.alamat.orEmpty()
        )
    )
        private set

    init {
        loadProduct()
    }

    fun loadProduct() {
        if (idProduk <= 0) {
            uiState = uiState.copy(loadErrorMessage = "Produk tidak ditemukan")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, loadErrorMessage = null)
            productRepository.getProductById(idProduk)
                .onSuccess { product ->
                    uiState = uiState.copy(
                        isLoading = false,
                        product = product,
                        loadErrorMessage = null
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        loadErrorMessage = err.message
                    )
                }
        }
    }

    fun onAlamatChange(value: String) {
        uiState = uiState.copy(alamatPengiriman = value, alamatErrorRes = null)
    }

    fun onMetodeSelect(metode: String) {
        uiState = uiState.copy(selectedMetode = metode)
    }

    fun onKurirSelect(kurir: String) {
        uiState = uiState.copy(selectedKurir = kurir)
    }

    fun clearSnackbar() {
        uiState = uiState.copy(snackbarMessage = null, snackbarMessageRes = null)
    }

    fun submitOrder(onSuccess: (idTransaksi: Int, message: String) -> Unit) {
        val product = uiState.product ?: return
        val isTersedia = product.status.equals("Tersedia", ignoreCase = true) && product.stok > 0
        if (!isTersedia) {
            uiState = uiState.copy(snackbarMessageRes = R.string.err_product_sold_out)
            return
        }

        val alamatTrimmed = uiState.alamatPengiriman.trim()
        if (alamatTrimmed.isEmpty()) {
            uiState = uiState.copy(alamatErrorRes = R.string.err_alamat_required)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true)
            val request = CreateTransactionRequest(
                metodePembayaran = uiState.selectedMetode,
                alamatPengiriman = alamatTrimmed,
                kurir = uiState.selectedKurir,
                items = listOf(
                    CreateTransactionItemRequest(
                        idProduk = product.idProduk,
                        jumlah = 1
                    )
                )
            )
            transactionRepository.createTransaction(request)
                .onSuccess { response ->
                    uiState = uiState.copy(isSubmitting = false)
                    onSuccess(
                        response.transaction.idTransaksi,
                        response.message ?: "Pesanan berhasil dibuat"
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isSubmitting = false,
                        snackbarMessage = err.message
                    )
                }
        }
    }

    companion object {
        val METODE_OPTIONS = listOf("Transfer Bank", "E-Wallet", "QRIS", "COD")
        val KURIR_OPTIONS = listOf("JNE", "J&T", "SiCepat", "AnterAja", "POS Indonesia")
    }
}
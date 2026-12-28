package com.example.streetvibe.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.streetvibe.R
import com.example.streetvibe.modeldata.LocalEReceipt
import com.example.streetvibe.modeldata.LocalEReceiptItem
import com.example.streetvibe.modeldata.TransactionDetailResponse
import com.example.streetvibe.repositori.AuthRepository
import com.example.streetvibe.repositori.TransactionRepository
import com.example.streetvibe.uicontroller.route.DestinasiDetailTransaksi
import kotlinx.coroutines.launch

data class DetailTransaksiUiState(
    val detail: TransactionDetailResponse? = null,
    val isBuyerOfOrder: Boolean = false,
    val isSellerOfOrder: Boolean = false,
    val resiInput: String = "",
    @get:StringRes val resiErrorRes: Int? = null,
    val isReceiptSaved: Boolean = false,
    val isLoading: Boolean = false,
    val isUpdating: Boolean = false,
    val showCancelDialog: Boolean = false,
    val showCompleteDialog: Boolean = false,
    val loadErrorMessage: String? = null,
    val snackbarMessage: String? = null,
    @get:StringRes val snackbarMessageRes: Int? = null
) {
    val effectiveKodeStruk: String
        get() = detail?.let { d ->
            d.eReceipt?.kodeStruk?.takeIf { it.isNotBlank() }
                ?: "SV-TX-${d.transaction.idTransaksi}"
        }.orEmpty()
}

class DetailTransaksiViewModel(
    savedStateHandle: SavedStateHandle,
    private val transactionRepository: TransactionRepository,
    private val authRepository: AuthRepository,
    val baseUrl: String
) : ViewModel() {

    private val idTransaksi: Int =
        savedStateHandle.get<Int>(DestinasiDetailTransaksi.itemIdArg) ?: 0

    var uiState by mutableStateOf(DetailTransaksiUiState())
        private set

    init {
        loadDetail()
    }

    fun loadDetail() {
        if (idTransaksi <= 0) {
            uiState = uiState.copy(loadErrorMessage = "Transaksi tidak ditemukan")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, loadErrorMessage = null)
            transactionRepository.getTransactionById(idTransaksi)
                .onSuccess { detail ->
                    val currentUser = authRepository.getSavedUser()
                    val currentUserId = currentUser?.idUser
                    val isBuyer = currentUserId != null && detail.transaction.idBuyer == currentUserId
                    val isSeller = currentUserId != null &&
                            detail.items.any { it.idSeller == currentUserId }
                    val kodeStruk = detail.eReceipt?.kodeStruk?.takeIf { it.isNotBlank() }
                        ?: "SV-TX-${detail.transaction.idTransaksi}"

                    uiState = uiState.copy(
                        isLoading = false,
                        detail = detail,
                        isBuyerOfOrder = isBuyer,
                        isSellerOfOrder = isSeller,
                        resiInput = uiState.resiInput.ifBlank {
                            detail.transaction.nomorResi.orEmpty()
                        },
                        isReceiptSaved = transactionRepository.hasLocalReceipt(kodeStruk),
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

    fun onResiInputChange(value: String) {
        uiState = uiState.copy(resiInput = value, resiErrorRes = null)
    }

    fun requestCancelDialog() {
        uiState = uiState.copy(showCancelDialog = true)
    }

    fun dismissCancelDialog() {
        uiState = uiState.copy(showCancelDialog = false)
    }

    fun requestCompleteDialog() {
        uiState = uiState.copy(showCompleteDialog = true)
    }

    fun dismissCompleteDialog() {
        uiState = uiState.copy(showCompleteDialog = false)
    }

    fun clearSnackbar() {
        uiState = uiState.copy(snackbarMessage = null, snackbarMessageRes = null)
    }

    fun processOrder(onStatusChanged: (String) -> Unit) {
        updateStatus(status = "Diproses Penjual", resi = null, onStatusChanged = onStatusChanged)
    }

    fun shipOrder(onStatusChanged: (String) -> Unit) {
        val resiTrimmed = uiState.resiInput.trim()
        val resiErr = when {
            resiTrimmed.isEmpty() -> R.string.err_resi_required
            !RESI_REGEX.matches(resiTrimmed) -> R.string.err_resi_invalid
            else -> null
        }
        if (resiErr != null) {
            uiState = uiState.copy(resiErrorRes = resiErr)
            return
        }
        updateStatus(status = "Dikirim", resi = resiTrimmed, onStatusChanged = onStatusChanged)
    }

    fun confirmCompleteOrder(onStatusChanged: (String) -> Unit) {
        uiState = uiState.copy(showCompleteDialog = false)
        updateStatus(status = "Selesai", resi = null, onStatusChanged = onStatusChanged)
    }

    fun confirmCancelOrder(onStatusChanged: (String) -> Unit) {
        uiState = uiState.copy(showCancelDialog = false)
        updateStatus(status = "Dibatalkan", resi = null, onStatusChanged = onStatusChanged)
    }

    private fun updateStatus(
        status: String,
        resi: String?,
        onStatusChanged: (String) -> Unit
    ) {
        val currentDetail = uiState.detail ?: return
        viewModelScope.launch {
            uiState = uiState.copy(isUpdating = true)
            transactionRepository.updateTransactionStatus(
                id = currentDetail.transaction.idTransaksi,
                statusTransaksi = status,
                nomorResi = resi
            ).onSuccess { response ->
                val updatedTx = response.transaction.copy(
                    namaBuyer = response.transaction.namaBuyer ?: currentDetail.transaction.namaBuyer,
                    emailBuyer = response.transaction.emailBuyer ?: currentDetail.transaction.emailBuyer,
                    noHpBuyer = response.transaction.noHpBuyer ?: currentDetail.transaction.noHpBuyer
                )
                uiState = uiState.copy(
                    isUpdating = false,
                    detail = currentDetail.copy(transaction = updatedTx),
                    resiInput = updatedTx.nomorResi.orEmpty(),
                    snackbarMessage = response.message
                )
                onStatusChanged(updatedTx.statusTransaksi)
            }.onFailure { err ->
                uiState = uiState.copy(
                    isUpdating = false,
                    snackbarMessage = err.message
                )
            }
        }
    }

    fun saveOfflineReceipt(onSaved: () -> Unit) {
        val detail = uiState.detail ?: return
        val kodeStruk = uiState.effectiveKodeStruk
        val tx = detail.transaction
        val localReceipt = LocalEReceipt(
            catatan = transactionRepository.getLocalReceiptByKode(kodeStruk)?.catatan.orEmpty(),
            kodeStruk = kodeStruk,
            waktuCetak = detail.eReceipt?.waktuCetak?.takeIf { it.isNotBlank() }
                ?: tx.tanggalTransaksi.orEmpty(),
            idTransaksi = tx.idTransaksi,
            tanggalTransaksi = tx.tanggalTransaksi.orEmpty(),
            namaBuyer = tx.namaBuyer ?: authRepository.getSavedUser()?.nama.orEmpty(),
            alamatPengiriman = tx.alamatPengiriman.orEmpty(),
            kurir = tx.kurir.orEmpty(),
            nomorResi = tx.nomorResi,
            metodePembayaran = tx.metodePembayaran,
            statusTransaksi = tx.statusTransaksi,
            totalHarga = tx.totalHarga,
            items = detail.items.map { item ->
                LocalEReceiptItem(
                    namaProduk = item.namaProduk,
                    brand = item.brand,
                    kategori = item.namaKategori ?: "-",
                    ukuran = item.ukuran,
                    kondisi = item.kondisi,
                    jumlah = item.jumlah,
                    hargaSatuan = item.hargaSatuan,
                    subtotal = item.subtotal
                )
            },
            savedAt = System.currentTimeMillis()
        )

        transactionRepository.saveLocalReceipt(localReceipt)
            .onSuccess {
                uiState = uiState.copy(
                    isReceiptSaved = true,
                    snackbarMessageRes = R.string.msg_receipt_saved
                )
                onSaved()
            }
            .onFailure { err ->
                uiState = uiState.copy(snackbarMessage = err.message)
            }
    }

    companion object {
        private val RESI_REGEX = Regex("^[A-Za-z0-9-]{6,30}$")
    }
}
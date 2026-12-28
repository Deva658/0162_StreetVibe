package com.example.streetvibe.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.streetvibe.modeldata.LocalEReceipt
import com.example.streetvibe.repositori.TransactionRepository
import com.example.streetvibe.uicontroller.route.DestinasiEReceipt

data class EReceiptUiState(
    val receipt: LocalEReceipt? = null,
    val showDeleteDialog: Boolean = false,
    val catatanInput: String = receipt?.catatan.orEmpty(),
    val catatanTersimpan: Boolean = false
)

class EReceiptViewModel(
    savedStateHandle: SavedStateHandle,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val kodeStruk: String =
        savedStateHandle.get<String>(DestinasiEReceipt.kodeStrukArg).orEmpty()

    var uiState by mutableStateOf(
        EReceiptUiState(
            receipt = if (kodeStruk.isNotBlank()) {
                transactionRepository.getLocalReceiptByKode(kodeStruk)
            } else {
                null
            }
        )
    )
        private set

    fun onCatatanChange(value: String) {
        uiState = uiState.copy(catatanInput = value.take(200), catatanTersimpan = false)
    }

    fun saveCatatan() {
        val updated = uiState.receipt?.copy(catatan = uiState.catatanInput.trim()) ?: return
        transactionRepository.saveLocalReceipt(updated)
            .onSuccess { uiState = uiState.copy(receipt = updated, catatanTersimpan = true) }
    }

    fun requestDelete() {
        uiState = uiState.copy(showDeleteDialog = true)
    }

    fun dismissDeleteDialog() {
        uiState = uiState.copy(showDeleteDialog = false)
    }

    fun confirmDelete(onDeleted: () -> Unit) {
        val target = uiState.receipt ?: return
        uiState = uiState.copy(showDeleteDialog = false)
        if (transactionRepository.deleteLocalReceipt(target.kodeStruk)) {
            onDeleted()
        }
    }
}
package com.example.streetvibe.viewmodel

import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.Job
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.streetvibe.R
import com.example.streetvibe.modeldata.LocalEReceipt
import com.example.streetvibe.modeldata.TransactionSummaryData
import com.example.streetvibe.repositori.TransactionRepository
import kotlinx.coroutines.launch

data class TransactionListUiState(
    val selectedTab: Int = 0, // 0 = Pesanan Online, 1 = Arsip E-Receipt Offline
    val allTransactions: List<TransactionSummaryData> = emptyList(),
    val selectedStatusFilter: String? = null,
    val localReceipts: List<LocalEReceipt> = emptyList(),
    val isLoading: Boolean = false,
    val loadErrorMessage: String? = null,
    @get:StringRes val snackbarMessageRes: Int? = null,
    val receiptPendingDelete: LocalEReceipt? = null,
    val searchQuery: String = "",
    val orderPendingDelete: Int? = null,
    val receiptQuery: String = ""
) {
    val displayedReceipts: List<LocalEReceipt>
        get() = localReceipts.filter { r ->
            r.kodeStruk.contains(receiptQuery, true) || r.catatan.contains(receiptQuery, true) ||
                    r.items.any { it.namaProduk.contains(receiptQuery, true) }
        }

    val displayedTransactions: List<TransactionSummaryData>
        get() = when (val filter = selectedStatusFilter) {
            null -> allTransactions
            TransactionListViewModel.STATUS_MENUNGGU -> allTransactions.filter { tx ->
                val s = tx.statusTransaksi.lowercase()
                s.contains("menunggu") || s.contains("pending")
            }
            TransactionListViewModel.STATUS_DIPROSES -> allTransactions.filter { tx ->
                tx.statusTransaksi.lowercase().contains("diproses")
            }
            else -> allTransactions.filter {
                it.statusTransaksi.equals(filter, ignoreCase = true)
            }
        }
}

class TransactionListViewModel(
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    var uiState by mutableStateOf(TransactionListUiState())
        private set

    init {
        refreshAll()
    }

    fun refreshAll() {
        loadLocalReceipts()
        loadTransactions()
    }

    private var searchJob: Job? = null

    fun onSearchChange(value: String) {
        uiState = uiState.copy(searchQuery = value)
        loadTransactions(delayMillis = 400)
    }

    fun onReceiptQueryChange(value: String) {
        uiState = uiState.copy(receiptQuery = value)
    }

    fun requestDeleteOrder(id: Int?) {
        uiState = uiState.copy(orderPendingDelete = id)
    }

    fun confirmDeleteOrder() {
        val id = uiState.orderPendingDelete ?: return
        requestDeleteOrder(null)
        viewModelScope.launch {
            transactionRepository.deleteTransaction(id)
                .onSuccess {
                    uiState = uiState.copy(snackbarMessageRes = R.string.msg_order_deleted)
                    loadTransactions()
                }
                .onFailure { uiState = uiState.copy(snackbarMessageRes = R.string.msg_order_delete_failed) }
        }
    }

    fun loadTransactions(delayMillis: Long = 0) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(delayMillis)
            uiState = uiState.copy(isLoading = delayMillis == 0L, loadErrorMessage = null)
            // Fetch semua transaksi lalu filter di client agar cocok dengan variasi label status backend
            transactionRepository.getTransactions(search = uiState.searchQuery.trim().ifEmpty { null })
                .also { ensureActive() }
                .onSuccess { list ->
                    uiState = uiState.copy(
                        isLoading = false,
                        allTransactions = list,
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

    fun loadLocalReceipts() {
        uiState = uiState.copy(
            localReceipts = transactionRepository.getLocalReceipts()
        )
    }

    fun onTabSelect(index: Int) {
        uiState = uiState.copy(selectedTab = index)
        if (index == 1) {
            loadLocalReceipts()
        }
    }

    fun onStatusFilterChange(status: String?) {
        uiState = uiState.copy(selectedStatusFilter = status)
    }

    fun requestDeleteReceipt(receipt: LocalEReceipt) {
        uiState = uiState.copy(receiptPendingDelete = receipt)
    }

    fun dismissDeleteDialog() {
        uiState = uiState.copy(receiptPendingDelete = null)
    }

    fun confirmDeleteReceipt() {
        val target = uiState.receiptPendingDelete ?: return
        uiState = uiState.copy(receiptPendingDelete = null)
        val deleted = transactionRepository.deleteLocalReceipt(target.kodeStruk)
        if (deleted) {
            loadLocalReceipts()
            uiState = uiState.copy(snackbarMessageRes = R.string.msg_receipt_deleted)
        }
    }

    fun clearSnackbar() {
        uiState = uiState.copy(snackbarMessageRes = null)
    }

    companion object {
        const val STATUS_MENUNGGU = "Menunggu"
        const val STATUS_DIPROSES = "Diproses"
        val STATUS_FILTERS = listOf(
            "Menunggu",
            "Diproses",
            "Dikirim",
            "Selesai",
            "Dibatalkan"
        )
    }
}
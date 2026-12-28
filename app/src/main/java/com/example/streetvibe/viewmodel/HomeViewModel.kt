package com.example.streetvibe.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.streetvibe.R
import com.example.streetvibe.modeldata.CategoryData
import com.example.streetvibe.modeldata.ProductData
import com.example.streetvibe.modeldata.UserData
import com.example.streetvibe.repositori.AuthRepository
import com.example.streetvibe.repositori.ProductRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class ProductFilterState(
    val ukuran: String? = null,
    val kondisi: String? = null,
    val minHarga: String = "",
    val maxHarga: String = ""
) {
    val activeCount: Int
        get() = listOf(
            !ukuran.isNullOrBlank(),
            !kondisi.isNullOrBlank(),
            minHarga.isNotBlank(),
            maxHarga.isNotBlank()
        ).count { it }
}

data class HomeUiState(
    val user: UserData? = null,
    val categories: List<CategoryData> = emptyList(),
    val products: List<ProductData> = emptyList(),
    val selectedCategoryId: Int? = null,
    val searchQuery: String = "",
    val appliedFilter: ProductFilterState = ProductFilterState(),
    val draftFilter: ProductFilterState = ProductFilterState(),
    @get:StringRes val filterErrorRes: Int? = null,
    val showFilterSheet: Boolean = false,
    val showLogoutDialog: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class HomeViewModel(
    private val productRepository: ProductRepository,
    private val authRepository: AuthRepository,
    val baseUrl: String = "http://10.0.2.2:3000/"
) : ViewModel() {

    var uiState by mutableStateOf(
        HomeUiState(user = authRepository.getSavedUser())
    )
        private set

    private var searchDebounceJob: Job? = null
    private var loadProductsJob: Job? = null

    init {
        refreshUserAndCatalog()
    }

    fun refreshUserAndCatalog() {
        uiState = uiState.copy(user = authRepository.getSavedUser())
        loadCategories()
        loadProducts()
    }

    fun loadCategories() {
        viewModelScope.launch {
            productRepository.getCategories().onSuccess { list ->
                uiState = uiState.copy(categories = list)
            }
        }
    }

    fun loadProducts() {
        val filter = uiState.appliedFilter
        val minHargaVal = filter.minHarga.toDoubleOrNull()
        val maxHargaVal = filter.maxHarga.toDoubleOrNull()
        val kategoriParam = uiState.selectedCategoryId?.toString()
        val searchParam = uiState.searchQuery.trim().ifEmpty { null }

        loadProductsJob?.cancel()
        loadProductsJob = viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            try {
                productRepository.getProducts(
                    kategori = kategoriParam,
                    search = searchParam,
                    ukuran = filter.ukuran?.trim()?.ifEmpty { null },
                    kondisi = filter.kondisi?.trim()?.ifEmpty { null },
                    minHarga = minHargaVal,
                    maxHarga = maxHargaVal,
                    status = "Tersedia"
                ).onSuccess { list ->
                    uiState = uiState.copy(
                        isLoading = false,
                        products = list
                    )
                }.onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message
                    )
                }
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    // ==================== Kategori & Search ====================

    fun onSelectCategory(categoryId: Int?) {
        if (uiState.selectedCategoryId == categoryId) return
        uiState = uiState.copy(selectedCategoryId = categoryId)
        loadProducts()
    }

    fun onSearchQueryChange(query: String) {
        uiState = uiState.copy(searchQuery = query)
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            loadProducts()
        }
    }

    fun onSearchSubmit() {
        searchDebounceJob?.cancel()
        loadProducts()
    }

    fun onClearSearch() {
        searchDebounceJob?.cancel()
        if (uiState.searchQuery.isEmpty()) return
        uiState = uiState.copy(searchQuery = "")
        loadProducts()
    }

    // ==================== Multi-Filter Bottom Sheet ====================

    fun openFilterSheet() {
        uiState = uiState.copy(
            draftFilter = uiState.appliedFilter,
            filterErrorRes = null,
            showFilterSheet = true
        )
    }

    fun dismissFilterSheet() {
        uiState = uiState.copy(showFilterSheet = false, filterErrorRes = null)
    }

    fun onDraftUkuranChange(value: String?) {
        uiState = uiState.copy(
            draftFilter = uiState.draftFilter.copy(ukuran = value)
        )
    }

    fun onDraftKondisiChange(value: String?) {
        val next = if (uiState.draftFilter.kondisi == value) null else value
        uiState = uiState.copy(
            draftFilter = uiState.draftFilter.copy(kondisi = next)
        )
    }

    fun onDraftMinHargaChange(value: String) {
        val digits = value.filter { it.isDigit() }
        uiState = uiState.copy(
            draftFilter = uiState.draftFilter.copy(minHarga = digits),
            filterErrorRes = null
        )
    }

    fun onDraftMaxHargaChange(value: String) {
        val digits = value.filter { it.isDigit() }
        uiState = uiState.copy(
            draftFilter = uiState.draftFilter.copy(maxHarga = digits),
            filterErrorRes = null
        )
    }

    fun applyFilter() {
        val draft = uiState.draftFilter
        val minVal = draft.minHarga.toDoubleOrNull()
        val maxVal = draft.maxHarga.toDoubleOrNull()

        if (minVal != null && maxVal != null && minVal > maxVal) {
            uiState = uiState.copy(filterErrorRes = R.string.err_harga_range)
            return
        }

        uiState = uiState.copy(
            appliedFilter = draft,
            filterErrorRes = null,
            showFilterSheet = false
        )
        loadProducts()
    }

    fun resetFilters() {
        searchDebounceJob?.cancel()
        uiState = uiState.copy(
            selectedCategoryId = null,
            searchQuery = "",
            draftFilter = ProductFilterState(),
            appliedFilter = ProductFilterState(),
            filterErrorRes = null,
            showFilterSheet = false
        )
        loadProducts()
    }

    fun removeSingleFilter(type: String) {
        val current = uiState.appliedFilter
        val updated = when (type) {
            FILTER_UKURAN -> current.copy(ukuran = null)
            FILTER_KONDISI -> current.copy(kondisi = null)
            FILTER_HARGA -> current.copy(minHarga = "", maxHarga = "")
            else -> current
        }
        uiState = uiState.copy(appliedFilter = updated)
        loadProducts()
    }

    // ==================== Konfirmasi Logout ====================

    fun requestLogout() {
        uiState = uiState.copy(showLogoutDialog = true)
    }

    fun dismissLogoutDialog() {
        uiState = uiState.copy(showLogoutDialog = false)
    }

    fun confirmLogout(onLoggedOut: () -> Unit) {
        uiState = uiState.copy(showLogoutDialog = false)
        searchDebounceJob?.cancel()
        loadProductsJob?.cancel()
        viewModelScope.launch {
            authRepository.logout()
            onLoggedOut()
        }
    }

    override fun onCleared() {
        searchDebounceJob?.cancel()
        loadProductsJob?.cancel()
        super.onCleared()
    }

    companion object {
        private const val SEARCH_DEBOUNCE_MS = 400L
        const val FILTER_UKURAN = "ukuran"
        const val FILTER_KONDISI = "kondisi"
        const val FILTER_HARGA = "harga"

        val KONDISI_OPTIONS = listOf("Like New", "Very Good", "Good", "Fair")
        val UKURAN_QUICK_OPTIONS = listOf(
            "S", "M", "L", "XL", "XXL", "All Size",
            "28", "30", "32", "34",
            "39", "40", "41", "42", "43"
        )
    }
}
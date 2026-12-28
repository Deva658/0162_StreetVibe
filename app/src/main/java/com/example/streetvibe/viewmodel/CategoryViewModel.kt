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
import com.example.streetvibe.modeldata.CategoryData
import com.example.streetvibe.repositori.ProductRepository
import kotlinx.coroutines.launch

data class CategoryUiState(
    val categories: List<CategoryData> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val loadErrorMessage: String? = null,
    val snackbarMessage: String? = null,
    val showFormDialog: Boolean = false,
    val editingCategory: CategoryData? = null,
    val namaInput: String = "",
    val deskripsiInput: String = "",
    @get:StringRes val namaErrorRes: Int? = null,
    val categoryPendingDelete: CategoryData? = null,
    val searchQuery: String = ""
)

class CategoryViewModel(
    private val productRepository: ProductRepository
) : ViewModel() {

    var uiState by mutableStateOf(CategoryUiState())
        private set

    init {
        loadCategories()
    }

    private var searchJob: Job? = null

    fun onSearchChange(value: String) {
        uiState = uiState.copy(searchQuery = value)
        loadCategories(delayMillis = 400)
    }

    fun loadCategories(delayMillis: Long = 0) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(delayMillis)
            uiState = uiState.copy(isLoading = delayMillis == 0L, loadErrorMessage = null)
            productRepository.getCategories(uiState.searchQuery.trim().ifEmpty { null })
                .also { ensureActive() }
                .onSuccess { list ->
                    uiState = uiState.copy(
                        isLoading = false,
                        categories = list,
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

    fun openAddDialog() {
        uiState = uiState.copy(
            showFormDialog = true,
            editingCategory = null,
            namaInput = "",
            deskripsiInput = "",
            namaErrorRes = null
        )
    }

    fun openEditDialog(category: CategoryData) {
        uiState = uiState.copy(
            showFormDialog = true,
            editingCategory = category,
            namaInput = category.namaKategori,
            deskripsiInput = category.deskripsi.orEmpty(),
            namaErrorRes = null
        )
    }

    fun dismissFormDialog() {
        uiState = uiState.copy(showFormDialog = false, namaErrorRes = null)
    }

    fun onNamaInputChange(value: String) {
        uiState = uiState.copy(namaInput = value, namaErrorRes = null)
    }

    fun onDeskripsiInputChange(value: String) {
        uiState = uiState.copy(deskripsiInput = value)
    }

    fun saveCategory(onDataChanged: () -> Unit) {
        val namaTrimmed = uiState.namaInput.trim()
        if (namaTrimmed.isEmpty()) {
            uiState = uiState.copy(namaErrorRes = R.string.err_field_required)
            return
        }

        val deskripsiTrimmed = uiState.deskripsiInput.trim().ifEmpty { null }
        val editing = uiState.editingCategory

        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true)
            val result = if (editing == null) {
                productRepository.createCategory(namaTrimmed, deskripsiTrimmed)
            } else {
                productRepository.updateCategory(editing.idKategori, namaTrimmed, deskripsiTrimmed)
            }

            result.onSuccess { response ->
                uiState = uiState.copy(
                    isSaving = false,
                    showFormDialog = false,
                    snackbarMessage = response.message
                )
                onDataChanged()
                loadCategories()
            }.onFailure { err ->
                uiState = uiState.copy(
                    isSaving = false,
                    snackbarMessage = err.message
                )
            }
        }
    }

    fun requestDeleteCategory(category: CategoryData) {
        uiState = uiState.copy(categoryPendingDelete = category)
    }

    fun dismissDeleteDialog() {
        uiState = uiState.copy(categoryPendingDelete = null)
    }

    fun confirmDeleteCategory(onDataChanged: () -> Unit) {
        val target = uiState.categoryPendingDelete ?: return
        uiState = uiState.copy(categoryPendingDelete = null, isSaving = true)

        viewModelScope.launch {
            productRepository.deleteCategory(target.idKategori)
                .onSuccess { response ->
                    uiState = uiState.copy(
                        isSaving = false,
                        categories = uiState.categories.filterNot { it.idKategori == target.idKategori },
                        snackbarMessage = response.message
                    )
                    onDataChanged()
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isSaving = false,
                        snackbarMessage = err.message
                    )
                }
        }
    }

    fun clearSnackbar() {
        uiState = uiState.copy(snackbarMessage = null)
    }
}

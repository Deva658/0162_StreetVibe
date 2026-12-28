package com.example.streetvibe.viewmodel

import android.content.Context
import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.streetvibe.R
import com.example.streetvibe.modeldata.CategoryData
import com.example.streetvibe.repositori.ImageCompressor
import com.example.streetvibe.repositori.ProductRepository
import com.example.streetvibe.uicontroller.route.DestinasiFormProduk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

data class FormProdukUiState(
    val isEditMode: Boolean = false,
    val categories: List<CategoryData> = emptyList(),
    val selectedCategoryId: Int? = null,
    val namaProduk: String = "",
    val brand: String = "",
    val ukuran: String = "",
    val kondisi: String = "Very Good",
    val harga: String = "",
    val deskripsi: String = "",
    val status: String = "Tersedia",
    val existingImageUrl: String? = null,
    val selectedImageFile: File? = null,
    val selectedImageMimeType: String? = null,
    val isCompressingImage: Boolean = false,
    @get:StringRes val namaErrorRes: Int? = null,
    @get:StringRes val brandErrorRes: Int? = null,
    @get:StringRes val categoryErrorRes: Int? = null,
    @get:StringRes val ukuranErrorRes: Int? = null,
    @get:StringRes val hargaErrorRes: Int? = null,
    @get:StringRes val fotoErrorRes: Int? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val loadErrorMessage: String? = null,
    val snackbarMessage: String? = null
)

class FormProdukViewModel(
    savedStateHandle: SavedStateHandle,
    private val productRepository: ProductRepository,
    val baseUrl: String = "http://10.0.2.2:3000/"
) : ViewModel() {

    private val idProduk: Int = savedStateHandle.get<Int>(DestinasiFormProduk.itemIdArg) ?: 0
    val isEditMode: Boolean = idProduk > 0
    private var compressJob: Job? = null

    var uiState by mutableStateOf(FormProdukUiState(isEditMode = isEditMode))
        private set

    init {
        loadInitialData()
    }

    fun loadInitialData() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, loadErrorMessage = null)

            val catResult = productRepository.getCategories()
            val categories = catResult.getOrElse { err ->
                uiState = uiState.copy(isLoading = false, loadErrorMessage = err.message)
                return@launch
            }

            if (!isEditMode) {
                uiState = uiState.copy(
                    isLoading = false,
                    categories = categories,
                    selectedCategoryId = uiState.selectedCategoryId ?: categories.firstOrNull()?.idKategori
                )
                return@launch
            }

            productRepository.getProductById(idProduk)
                .onSuccess { product ->
                    uiState = uiState.copy(
                        isLoading = false,
                        categories = categories,
                        selectedCategoryId = product.idKategori,
                        namaProduk = product.namaProduk,
                        brand = product.brand,
                        ukuran = product.ukuran,
                        kondisi = product.kondisi,
                        harga = formatHargaInput(product.harga),
                        deskripsi = product.deskripsi.orEmpty(),
                        status = product.status.ifBlank { "Tersedia" },
                        existingImageUrl = product.gambarUrl,
                        loadErrorMessage = null
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        categories = categories,
                        loadErrorMessage = err.message
                    )
                }
        }
    }

    fun onNamaProdukChange(value: String) {
        uiState = uiState.copy(namaProduk = value, namaErrorRes = null)
    }

    fun onBrandChange(value: String) {
        uiState = uiState.copy(brand = value, brandErrorRes = null)
    }

    fun onCategorySelect(categoryId: Int) {
        uiState = uiState.copy(selectedCategoryId = categoryId, categoryErrorRes = null)
    }

    fun onUkuranChange(value: String) {
        uiState = uiState.copy(ukuran = value, ukuranErrorRes = null)
    }

    fun onKondisiChange(value: String) {
        uiState = uiState.copy(kondisi = value)
    }

    fun onHargaChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }
        uiState = uiState.copy(harga = digitsOnly, hargaErrorRes = null)
    }

    fun onDeskripsiChange(value: String) {
        uiState = uiState.copy(deskripsi = value)
    }

    fun onStatusChange(value: String) {
        uiState = uiState.copy(status = value)
    }

    fun onImageUriSelected(context: Context, uri: Uri) {
        val appContext = context.applicationContext
        compressJob?.cancel()
        uiState = uiState.copy(
            isCompressingImage = true,
            fotoErrorRes = null
        )

        compressJob = viewModelScope.launch {
            try {
                val fileKompres = ImageCompressor.kompresKeFile(appContext, uri)
                if (!isActive) {
                    cleanupTempFile(fileKompres)
                    return@launch
                }
                val previousFile = uiState.selectedImageFile
                uiState = uiState.copy(
                    selectedImageFile = fileKompres,
                    selectedImageMimeType = "image/jpeg",
                    isCompressingImage = false,
                    fotoErrorRes = null
                )
                if (previousFile != fileKompres) {
                    cleanupTempFile(previousFile)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isCompressingImage = false,
                    snackbarMessage = e.message ?: appContext.getString(R.string.err_gambar_proses)
                )
            }
        }
    }

    fun onImagePicked(file: File, mimeType: String) {
        compressJob?.cancel()
        val previousFile = uiState.selectedImageFile
        uiState = uiState.copy(
            selectedImageFile = file,
            selectedImageMimeType = mimeType,
            isCompressingImage = false,
            fotoErrorRes = null
        )
        if (previousFile != file) {
            cleanupTempFile(previousFile)
        }
    }

    fun onImagePickError(@StringRes errorRes: Int) {
        uiState = uiState.copy(fotoErrorRes = errorRes)
    }

    fun clearPickedImage() {
        compressJob?.cancel()
        val previousFile = uiState.selectedImageFile
        uiState = uiState.copy(
            selectedImageFile = null,
            selectedImageMimeType = null,
            isCompressingImage = false,
            fotoErrorRes = null
        )
        cleanupTempFile(previousFile)
    }

    fun clearSnackbar() {
        uiState = uiState.copy(snackbarMessage = null)
    }

    fun saveProduct(onSuccess: (String) -> Unit) {
        if (uiState.isSaving || uiState.isCompressingImage) return

        val namaTrimmed = uiState.namaProduk.trim()
        val brandTrimmed = uiState.brand.trim()
        val ukuranTrimmed = uiState.ukuran.trim()
        val categoryId = uiState.selectedCategoryId
        val hargaVal = uiState.harga.toDoubleOrNull()

        val namaErr = if (namaTrimmed.isEmpty()) R.string.err_field_required else null
        val brandErr = if (brandTrimmed.isEmpty()) R.string.err_field_required else null
        val catErr = if (categoryId == null) R.string.err_field_required else null
        val ukuranErr = if (ukuranTrimmed.isEmpty()) R.string.err_field_required else null
        val hargaErr = if (hargaVal == null || hargaVal <= 0.0) R.string.err_harga_invalid else null

        if (listOf(namaErr, brandErr, catErr, ukuranErr, hargaErr).any { it != null }) {
            uiState = uiState.copy(
                namaErrorRes = namaErr,
                brandErrorRes = brandErr,
                categoryErrorRes = catErr,
                ukuranErrorRes = ukuranErr,
                hargaErrorRes = hargaErr
            )
            return
        }

        val finalCategoryId = categoryId ?: return
        val finalHarga = hargaVal ?: return

        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true)
            val result = if (isEditMode) {
                productRepository.updateProduct(
                    idProduk = idProduk,
                    idKategori = finalCategoryId,
                    namaProduk = namaTrimmed,
                    brand = brandTrimmed,
                    deskripsi = uiState.deskripsi.trim(),
                    ukuran = ukuranTrimmed,
                    kondisi = uiState.kondisi,
                    harga = finalHarga,
                    status = uiState.status,
                    imageFile = uiState.selectedImageFile,
                    imageMimeType = uiState.selectedImageMimeType
                )
            } else {
                productRepository.createProduct(
                    idKategori = finalCategoryId,
                    namaProduk = namaTrimmed,
                    brand = brandTrimmed,
                    deskripsi = uiState.deskripsi.trim().ifEmpty { null },
                    ukuran = ukuranTrimmed,
                    kondisi = uiState.kondisi,
                    harga = finalHarga,
                    imageFile = uiState.selectedImageFile,
                    imageMimeType = uiState.selectedImageMimeType
                )
            }

            result.onSuccess { response ->
                val uploadedFile = uiState.selectedImageFile
                uiState = uiState.copy(
                    isSaving = false,
                    selectedImageFile = null,
                    selectedImageMimeType = null
                )
                cleanupTempFile(uploadedFile)
                onSuccess(response.message)
            }.onFailure { err ->
                uiState = uiState.copy(
                    isSaving = false,
                    snackbarMessage = err.message
                )
            }
        }
    }

    override fun onCleared() {
        compressJob?.cancel()
        cleanupTempFile(uiState.selectedImageFile)
        super.onCleared()
    }

    private fun cleanupTempFile(file: File?) {
        if (file != null && file.exists()) {
            runCatching { file.delete() }
        }
    }

    private fun formatHargaInput(value: Double): String {
        return if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
    }

    companion object {
        val KONDISI_OPTIONS = listOf("Like New", "Very Good", "Good", "Fair")
        val STATUS_OPTIONS = listOf("Tersedia", "Terjual")
        val UKURAN_QUICK_OPTIONS = listOf(
            "S", "M", "L", "XL", "XXL", "All Size",
            "28", "30", "32", "34",
            "39", "40", "41", "42", "43"
        )
    }
}
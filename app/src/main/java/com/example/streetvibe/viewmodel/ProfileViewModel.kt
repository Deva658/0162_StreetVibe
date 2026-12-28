package com.example.streetvibe.viewmodel

import com.example.streetvibe.modeldata.SellerData
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.streetvibe.R
import com.example.streetvibe.modeldata.UpdateProfileRequest
import com.example.streetvibe.modeldata.UserData
import com.example.streetvibe.repositori.AuthRepository
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: UserData? = null,
    val nama: String = "",
    val email: String = "",
    val noHp: String = "",
    val alamat: String = "",
    @get:StringRes val namaErrorRes: Int? = null,
    @get:StringRes val noHpErrorRes: Int? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val showSellerDialog: Boolean = false,
    val loadErrorMessage: String? = null,
    val snackbarMessage: String? = null,
    val showSearchDialog: Boolean = false,
    val showDeleteDialog: Boolean = false,
    val sellerQuery: String = "",
    val sellers: List<SellerData> = emptyList()
)

class ProfileViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    var uiState by mutableStateOf(
        authRepository.getSavedUser().let { saved ->
            ProfileUiState(
                user = saved,
                nama = saved?.nama.orEmpty(),
                email = saved?.email.orEmpty(),
                noHp = saved?.noHp.orEmpty(),
                alamat = saved?.alamat.orEmpty()
            )
        }
    )
        private set

    init {
        loadProfile()
    }

    fun showSearch(show: Boolean) {
        uiState = uiState.copy(showSearchDialog = show, sellerQuery = "", sellers = emptyList())
        if (show) onSellerQueryChange("")
    }

    fun onSellerQueryChange(value: String) {
        uiState = uiState.copy(sellerQuery = value)
        viewModelScope.launch {
            authRepository.searchSellers(value.trim())
                .onSuccess { if (uiState.sellerQuery == value) uiState = uiState.copy(sellers = it) }
                .onFailure { uiState = uiState.copy(snackbarMessage = it.message) }
        }
    }

    fun showDelete(show: Boolean) {
        uiState = uiState.copy(showDeleteDialog = show)
    }

    fun deleteAccount(onDeleted: () -> Unit) {
        showDelete(false)
        viewModelScope.launch {
            authRepository.deleteAccount()
                .onSuccess { onDeleted() }
                .onFailure { uiState = uiState.copy(snackbarMessage = it.message) }
        }
    }

    fun loadProfile() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, loadErrorMessage = null)
            authRepository.getProfile()
                .onSuccess { user ->
                    uiState = uiState.copy(
                        user = user,
                        nama = user.nama,
                        email = user.email,
                        noHp = user.noHp.orEmpty(),
                        alamat = user.alamat.orEmpty(),
                        isLoading = false,
                        loadErrorMessage = null
                    )
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        loadErrorMessage = if (uiState.user == null) err.message else null,
                        snackbarMessage = if (uiState.user != null) err.message else null
                    )
                }
        }
    }

    fun onNamaChange(value: String) {
        val trimmed = value.trim()
        val liveErr = if (trimmed.isNotEmpty() && !VALID_NAME_REGEX.matches(trimmed)) {
            R.string.err_nama_invalid
        } else {
            null
        }
        uiState = uiState.copy(nama = value, namaErrorRes = liveErr)
    }

    fun onNoHpChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(MAX_PHONE_DIGITS)
        uiState = uiState.copy(noHp = digitsOnly, noHpErrorRes = null)
    }

    fun onAlamatChange(value: String) {
        uiState = uiState.copy(alamat = value)
    }

    fun clearSnackbar() {
        uiState = uiState.copy(snackbarMessage = null)
    }

    fun saveProfile(onProfileChanged: () -> Unit) {
        val namaTrimmed = uiState.nama.trim()
        val noHpTrimmed = uiState.noHp.trim()
        val alamatTrimmed = uiState.alamat.trim()

        val namaErr = when {
            namaTrimmed.isEmpty() -> R.string.err_nama_required
            !VALID_NAME_REGEX.matches(namaTrimmed) -> R.string.err_nama_invalid
            namaTrimmed.length < MIN_NAME_LENGTH -> R.string.err_nama_short
            else -> null
        }
        val noHpErr = if (noHpTrimmed.isNotEmpty() && noHpTrimmed.length !in MIN_PHONE_DIGITS..MAX_PHONE_DIGITS) {
            R.string.err_no_hp_invalid
        } else {
            null
        }

        if (namaErr != null || noHpErr != null) {
            uiState = uiState.copy(namaErrorRes = namaErr, noHpErrorRes = noHpErr)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true)
            authRepository.updateProfile(
                UpdateProfileRequest(
                    nama = namaTrimmed,
                    noHp = noHpTrimmed,
                    alamat = alamatTrimmed
                )
            ).onSuccess { response ->
                val updated = response.user
                uiState = uiState.copy(
                    user = updated,
                    nama = updated.nama,
                    email = updated.email,
                    noHp = updated.noHp.orEmpty(),
                    alamat = updated.alamat.orEmpty(),
                    isSaving = false,
                    snackbarMessage = response.message
                )
                onProfileChanged()
            }.onFailure { err ->
                uiState = uiState.copy(
                    isSaving = false,
                    snackbarMessage = err.message
                )
            }
        }
    }

    fun requestActivateSeller() {
        uiState = uiState.copy(showSellerDialog = true)
    }

    fun dismissSellerDialog() {
        uiState = uiState.copy(showSellerDialog = false)
    }

    fun confirmActivateSeller(onSellerActivated: () -> Unit) {
        uiState = uiState.copy(showSellerDialog = false, isSaving = true)
        viewModelScope.launch {
            // Hanya mengirim role agar field lain dipertahankan lewat COALESCE di backend
            authRepository.updateProfile(
                UpdateProfileRequest(role = "seller")
            ).onSuccess { response ->
                val updated = response.user
                uiState = uiState.copy(
                    user = updated,
                    nama = updated.nama,
                    email = updated.email,
                    noHp = updated.noHp.orEmpty(),
                    alamat = updated.alamat.orEmpty(),
                    isSaving = false,
                    snackbarMessage = response.message
                )
                onSellerActivated()
            }.onFailure { err ->
                uiState = uiState.copy(
                    isSaving = false,
                    snackbarMessage = err.message
                )
            }
        }
    }

    companion object {
        private val VALID_NAME_REGEX = Regex("^[\\p{L}][\\p{L}\\s.'-]*$")
        private const val MIN_NAME_LENGTH = 3
        private const val MIN_PHONE_DIGITS = 10
        private const val MAX_PHONE_DIGITS = 15
    }
}
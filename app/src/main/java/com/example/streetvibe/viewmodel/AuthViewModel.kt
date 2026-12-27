package com.example.streetvibe.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.streetvibe.R
import com.example.streetvibe.modeldata.LoginRequest
import com.example.streetvibe.modeldata.RegisterRequest
import com.example.streetvibe.modeldata.UserData
import com.example.streetvibe.repositori.AuthRepository
import kotlinx.coroutines.launch

data class LoginFormState(
    val email: String = "",
    val password: String = "",
    @StringRes val emailErrorRes: Int? = null,
    @StringRes val passwordErrorRes: Int? = null
)

data class RegisterFormState(
    val nama: String = "",
    val email: String = "",
    val noHp: String = "",
    val alamat: String = "",
    val password: String = "",
    val konfirmasiPassword: String = "",
    val role: String = "buyer",
    @StringRes val namaErrorRes: Int? = null,
    @StringRes val emailErrorRes: Int? = null,
    @StringRes val noHpErrorRes: Int? = null,
    @StringRes val passwordErrorRes: Int? = null,
    @StringRes val konfirmasiPasswordErrorRes: Int? = null
)

data class AuthUiState(
    val loginForm: LoginFormState = LoginFormState(),
    val registerForm: RegisterFormState = RegisterFormState(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val currentUser: UserData? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    var uiState by mutableStateOf(
        AuthUiState(currentUser = authRepository.getSavedUser())
    )
        private set

    // ==================== Update Field Login ====================

    fun onLoginEmailChange(value: String) {
        uiState = uiState.copy(
            loginForm = uiState.loginForm.copy(email = value, emailErrorRes = null),
            errorMessage = null
        )
    }

    fun onLoginPasswordChange(value: String) {
        uiState = uiState.copy(
            loginForm = uiState.loginForm.copy(password = value, passwordErrorRes = null),
            errorMessage = null
        )
    }

    // ==================== Update Field Register ====================

    fun onRegisterNamaChange(value: String) {
        val trimmed = value.trim()
        val liveErr = if (trimmed.isNotEmpty() && !VALID_NAME_REGEX.matches(trimmed)) {
            R.string.err_nama_invalid
        } else {
            null
        }
        uiState = uiState.copy(
            registerForm = uiState.registerForm.copy(nama = value, namaErrorRes = liveErr),
            errorMessage = null
        )
    }

    fun onRegisterEmailChange(value: String) {
        uiState = uiState.copy(
            registerForm = uiState.registerForm.copy(email = value, emailErrorRes = null),
            errorMessage = null
        )
    }

    fun onRegisterNoHpChange(value: String) {
        // Filter otomatis agar hanya menerima digit dan maksimal 15 angka
        val digitsOnly = value.filter { it.isDigit() }.take(MAX_PHONE_DIGITS)
        uiState = uiState.copy(
            registerForm = uiState.registerForm.copy(noHp = digitsOnly, noHpErrorRes = null),
            errorMessage = null
        )
    }

    fun onRegisterAlamatChange(value: String) {
        uiState = uiState.copy(
            registerForm = uiState.registerForm.copy(alamat = value),
            errorMessage = null
        )
    }

    fun onRegisterPasswordChange(value: String) {
        val form = uiState.registerForm
        val mismatchRes = if (form.konfirmasiPassword.isNotEmpty() && form.konfirmasiPassword != value) {
            R.string.err_password_mismatch
        } else {
            null
        }
        uiState = uiState.copy(
            registerForm = form.copy(
                password = value,
                passwordErrorRes = null,
                konfirmasiPasswordErrorRes = mismatchRes
            ),
            errorMessage = null
        )
    }

    fun onRegisterKonfirmasiPasswordChange(value: String) {
        val form = uiState.registerForm
        val mismatchRes = if (value.isNotEmpty() && value != form.password) {
            R.string.err_password_mismatch
        } else {
            null
        }
        uiState = uiState.copy(
            registerForm = form.copy(
                konfirmasiPassword = value,
                konfirmasiPasswordErrorRes = mismatchRes
            ),
            errorMessage = null
        )
    }

    fun onRegisterRoleChange(role: String) {
        uiState = uiState.copy(
            registerForm = uiState.registerForm.copy(role = role)
        )
    }

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }

    // ==================== Aksi Login & Register ====================

    fun login(onSuccess: () -> Unit) {
        val form = uiState.loginForm
        val emailTrimmed = form.email.trim()

        val emailErr = when {
            emailTrimmed.isEmpty() -> R.string.err_email_required
            !EMAIL_REGEX.matches(emailTrimmed) -> R.string.err_email_invalid
            else -> null
        }
        val passwordErr = if (form.password.isEmpty()) {
            R.string.err_password_required
        } else {
            null
        }

        if (emailErr != null || passwordErr != null) {
            uiState = uiState.copy(
                loginForm = form.copy(
                    emailErrorRes = emailErr,
                    passwordErrorRes = passwordErr
                )
            )
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            authRepository.login(
                LoginRequest(email = emailTrimmed, password = form.password)
            ).onSuccess { response ->
                uiState = uiState.copy(
                    isLoading = false,
                    currentUser = response.user,
                    loginForm = LoginFormState()
                )
                onSuccess()
            }.onFailure { err ->
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = err.message
                )
            }
        }
    }

    fun register(onSuccess: () -> Unit) {
        val form = uiState.registerForm
        val namaTrimmed = form.nama.trim()
        val emailTrimmed = form.email.trim()
        val noHpTrimmed = form.noHp.trim()
        val alamatTrimmed = form.alamat.trim()

        val namaErr = when {
            namaTrimmed.isEmpty() -> R.string.err_nama_required
            !VALID_NAME_REGEX.matches(namaTrimmed) -> R.string.err_nama_invalid
            namaTrimmed.length < MIN_NAME_LENGTH -> R.string.err_nama_short
            else -> null
        }
        val emailErr = when {
            emailTrimmed.isEmpty() -> R.string.err_email_required
            !EMAIL_REGEX.matches(emailTrimmed) -> R.string.err_email_invalid
            else -> null
        }
        val noHpErr = if (noHpTrimmed.isNotEmpty() && noHpTrimmed.length !in MIN_PHONE_DIGITS..MAX_PHONE_DIGITS) {
            R.string.err_no_hp_invalid
        } else {
            null
        }
        val passwordErr = when {
            form.password.isEmpty() -> R.string.err_password_required
            form.password.length < MIN_PASSWORD_LENGTH -> R.string.err_password_short
            else -> null
        }
        val confirmErr = if (form.konfirmasiPassword != form.password) {
            R.string.err_password_mismatch
        } else {
            null
        }

        if (listOf(namaErr, emailErr, noHpErr, passwordErr, confirmErr).any { it != null }) {
            uiState = uiState.copy(
                registerForm = form.copy(
                    namaErrorRes = namaErr,
                    emailErrorRes = emailErr,
                    noHpErrorRes = noHpErr,
                    passwordErrorRes = passwordErr,
                    konfirmasiPasswordErrorRes = confirmErr
                )
            )
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            authRepository.register(
                RegisterRequest(
                    nama = namaTrimmed,
                    email = emailTrimmed,
                    password = form.password,
                    noHp = noHpTrimmed.ifEmpty { null },
                    alamat = alamatTrimmed.ifEmpty { null },
                    role = form.role
                )
            ).onSuccess { response ->
                uiState = uiState.copy(
                    isLoading = false,
                    successMessage = response.message,
                    registerForm = RegisterFormState(),
                    loginForm = LoginFormState(email = emailTrimmed)
                )
                onSuccess()
            }.onFailure { err ->
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = err.message
                )
            }
        }
    }

    fun isLoggedIn(): Boolean = authRepository.isLoggedIn()

    companion object {
        private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
        private val VALID_NAME_REGEX = Regex("^[\\p{L}][\\p{L}\\s.'-]*$")
        private const val MIN_NAME_LENGTH = 3
        private const val MIN_PASSWORD_LENGTH = 8
        private const val MIN_PHONE_DIGITS = 10
        private const val MAX_PHONE_DIGITS = 15
    }
}
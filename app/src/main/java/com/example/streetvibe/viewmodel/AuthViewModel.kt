package com.example.streetvibe.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.streetvibe.modeldata.LoginRequest
import com.example.streetvibe.modeldata.RegisterRequest
import com.example.streetvibe.modeldata.UserData
import com.example.streetvibe.repositori.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val loginSuccess: Boolean = false,
    val registerSuccess: Boolean = false,
    val currentUser: UserData? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val emailRegex = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

    private val _uiState = MutableStateFlow(
        AuthUiState(currentUser = authRepository.getSavedUser())
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Email dan kata sandi wajib diisi") }
            return
        }
        if (!emailRegex.matches(cleanEmail)) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid") }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, loginSuccess = false)
            }
            val result = authRepository.login(
                LoginRequest(email = cleanEmail, password = password)
            )
            result.fold(
                onSuccess = { response ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loginSuccess = true,
                            currentUser = response.user,
                            successMessage = response.message,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loginSuccess = false,
                            errorMessage = error.message ?: "Login gagal"
                        )
                    }
                }
            )
        }
    }

    fun register(
        nama: String,
        email: String,
        password: String,
        noHp: String,
        alamat: String,
        role: String
    ) {
        val cleanNama = nama.trim()
        val cleanEmail = email.trim()

        if (cleanNama.isEmpty() || cleanEmail.isEmpty() || password.isEmpty()) {
            _uiState.update {
                it.copy(errorMessage = "Nama, email, dan kata sandi wajib diisi")
            }
            return
        }
        if (!emailRegex.matches(cleanEmail)) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid") }
            return
        }
        if (password.length < 8) {
            _uiState.update { it.copy(errorMessage = "Kata sandi minimal 8 karakter") }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, registerSuccess = false)
            }
            val result = authRepository.register(
                RegisterRequest(
                    nama = cleanNama,
                    email = cleanEmail,
                    password = password,
                    noHp = noHp.trim().ifEmpty { null },
                    alamat = alamat.trim().ifEmpty { null },
                    role = role.lowercase()
                )
            )
            result.fold(
                onSuccess = { response ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            registerSuccess = true,
                            successMessage = response.message,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            registerSuccess = false,
                            errorMessage = error.message ?: "Registrasi gagal"
                        )
                    }
                }
            )
        }
    }

    fun logout(onFinished: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            authRepository.logout()
            _uiState.update { AuthUiState() }
            onFinished()
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun consumeLoginSuccess() {
        _uiState.update { it.copy(loginSuccess = false) }
    }

    fun consumeRegisterSuccess() {
        _uiState.update { it.copy(registerSuccess = false) }
    }
}
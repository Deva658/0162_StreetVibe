package com.example.streetvibe.repositori

import com.example.streetvibe.modeldata.SellerData
import com.example.streetvibe.apiservice.StreetVibeApiService
import com.example.streetvibe.modeldata.AuthResponse
import com.example.streetvibe.modeldata.LoginRequest
import com.example.streetvibe.modeldata.MessageResponse
import com.example.streetvibe.modeldata.RegisterRequest
import com.example.streetvibe.modeldata.RegisterResponse
import com.example.streetvibe.modeldata.UpdateProfileRequest
import com.example.streetvibe.modeldata.UpdateProfileResponse
import com.example.streetvibe.modeldata.UserData
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

interface AuthRepository {
    suspend fun register(request: RegisterRequest): Result<RegisterResponse>
    suspend fun login(request: LoginRequest): Result<AuthResponse>
    suspend fun getProfile(): Result<UserData>
    suspend fun updateProfile(request: UpdateProfileRequest): Result<UpdateProfileResponse>
    suspend fun logout(): Result<Unit>
    suspend fun searchSellers(query: String): Result<List<SellerData>>
    suspend fun deleteAccount(): Result<Unit>
    fun getSavedUser(): UserData?
    fun isLoggedIn(): Boolean
    fun clearLocalSession()
}

class NetworkAuthRepository(
    private val apiService: StreetVibeApiService,
    private val fileStorageHelper: FileStorageHelper,
    private val json: Json
) : AuthRepository {

    override suspend fun register(request: RegisterRequest): Result<RegisterResponse> {
        return try {
            Result.success(apiService.register(request))
        } catch (e: HttpException) {
            Result.failure(Exception(parseHttpError(e, "Registrasi gagal")))
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server API"))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
        }
    }

    override suspend fun login(request: LoginRequest): Result<AuthResponse> {
        return try {
            val response = apiService.login(request)
            fileStorageHelper.saveSession(
                accessToken = response.accessToken,
                refreshToken = response.refreshToken,
                user = response.user
            )
            Result.success(response)
        } catch (e: HttpException) {
            Result.failure(Exception(parseHttpError(e, "Email atau kata sandi salah")))
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server API"))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
        }
    }

    override suspend fun getProfile(): Result<UserData> {
        return try {
            val user = apiService.getProfile()
            fileStorageHelper.updateUser(user)
            Result.success(user)
        } catch (e: HttpException) {
            Result.failure(Exception(parseHttpError(e, "Gagal memuat profil")))
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server API"))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
        }
    }

    override suspend fun updateProfile(request: UpdateProfileRequest): Result<UpdateProfileResponse> {
        return try {
            val response = apiService.updateProfile(request)
            if (!response.accessToken.isNullOrBlank() && !response.refreshToken.isNullOrBlank()) {
                fileStorageHelper.saveSession(
                    accessToken = response.accessToken,
                    refreshToken = response.refreshToken,
                    user = response.user
                )
            } else {
                fileStorageHelper.updateUser(response.user)
            }
            Result.success(response)
        } catch (e: HttpException) {
            Result.failure(Exception(parseHttpError(e, "Gagal memperbarui profil")))
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server API"))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
        }
    }

    override suspend fun searchSellers(query: String): Result<List<SellerData>> = try {
        Result.success(apiService.getSellers(query))
    } catch (e: HttpException) {
        Result.failure(Exception(parseHttpError(e, "Gagal mencari penjual")))
    } catch (e: IOException) {
        Result.failure(Exception("Gagal terhubung ke server API"))
    }

    override suspend fun deleteAccount(): Result<Unit> = try {
        apiService.deleteAccount()
        fileStorageHelper.clearSession()
        Result.success(Unit)
    } catch (e: HttpException) {
        Result.failure(Exception(parseHttpError(e, "Gagal menghapus akun")))
    } catch (e: IOException) {
        Result.failure(Exception("Gagal terhubung ke server API"))
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            apiService.logout()
            fileStorageHelper.clearSession()
            Result.success(Unit)
        } catch (_: Exception) {
            fileStorageHelper.clearSession()
            Result.success(Unit)
        }
    }

    override fun getSavedUser(): UserData? = fileStorageHelper.getUser()

    override fun isLoggedIn(): Boolean = fileStorageHelper.isLoggedIn()

    override fun clearLocalSession() = fileStorageHelper.clearSession()

    private fun parseHttpError(e: HttpException, fallback: String): String {
        return try {
            val raw = e.response()?.errorBody()?.string() ?: return fallback
            json.decodeFromString<MessageResponse>(raw).message
        } catch (_: Exception) {
            fallback
        }
    }
}
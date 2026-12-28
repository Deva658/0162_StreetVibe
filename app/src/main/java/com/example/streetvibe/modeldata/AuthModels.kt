package com.example.streetvibe.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String,
    @SerialName("no_hp") val noHp: String? = null,
    val alamat: String? = null,
    val role: String = "buyer"
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RefreshTokenRequest(
    val refreshToken: String
)

@Serializable
data class UpdateProfileResponse(
    val message: String,
    val user: UserData,
    val accessToken: String? = null,
    val refreshToken: String? = null
)

@Serializable
data class UpdateProfileRequest(
    val nama: String? = null,
    @SerialName("no_hp") val noHp: String? = null,
    val alamat: String? = null,
    val role: String? = null
)

@Serializable
data class UserData(
    @SerialName("id_user") val idUser: Int,
    val nama: String,
    val email: String,
    @SerialName("no_hp") val noHp: String? = null,
    val alamat: String? = null,
    val role: String
)

@Serializable
data class RegisterResponse(
    val message: String,
    val user: UserData
)

@Serializable
data class AuthResponse(
    val message: String,
    val accessToken: String,
    val refreshToken: String,
    val token: String? = null,
    val user: UserData
)

@Serializable
data class RefreshResponse(
    val message: String,
    val accessToken: String,
    val token: String? = null
)

@Serializable
data class MessageResponse(
    val message: String
)

@Serializable
data class SellerData(val nama: String, val alamat: String)
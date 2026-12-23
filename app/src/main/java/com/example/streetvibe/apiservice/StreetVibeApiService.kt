package com.example.streetvibe.apiservice

import com.example.streetvibe.modeldata.AuthResponse
import com.example.streetvibe.modeldata.CategoryData
import com.example.streetvibe.modeldata.LoginRequest
import com.example.streetvibe.modeldata.MessageResponse
import com.example.streetvibe.modeldata.ProductData
import com.example.streetvibe.modeldata.RegisterRequest
import com.example.streetvibe.modeldata.RegisterResponse
import com.example.streetvibe.modeldata.UserData
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface StreetVibeApiService {

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): RegisterResponse

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @GET("api/auth/profile")
    suspend fun getProfile(): UserData

    @POST("api/auth/logout")
    suspend fun logout(): MessageResponse

    @GET("api/products/categories")
    suspend fun getCategories(): List<CategoryData>

    @GET("api/products")
    suspend fun getProducts(
        @Query("kategori") kategori: String? = null,
        @Query("search") search: String? = null,
        @Query("ukuran") ukuran: String? = null,
        @Query("kondisi") kondisi: String? = null,
        @Query("min_harga") minHarga: Double? = null,
        @Query("max_harga") maxHarga: Double? = null,
        @Query("status") status: String? = null,
        @Query("id_seller") idSeller: Int? = null
    ): List<ProductData>

    @GET("api/products/{id}")
    suspend fun getProductById(@Path("id") id: Int): ProductData
}
package com.example.streetvibe.apiservice

import com.example.streetvibe.modeldata.SellerData
import com.example.streetvibe.modeldata.AuthResponse
import com.example.streetvibe.modeldata.CategoryData
import com.example.streetvibe.modeldata.CategoryRequest
import com.example.streetvibe.modeldata.CategoryResponse
import com.example.streetvibe.modeldata.CreateTransactionRequest
import com.example.streetvibe.modeldata.LoginRequest
import com.example.streetvibe.modeldata.MessageResponse
import com.example.streetvibe.modeldata.ProductData
import com.example.streetvibe.modeldata.ProductMutationResponse
import com.example.streetvibe.modeldata.RegisterRequest
import com.example.streetvibe.modeldata.RegisterResponse
import com.example.streetvibe.modeldata.TransactionDetailResponse
import com.example.streetvibe.modeldata.TransactionSummaryData
import com.example.streetvibe.modeldata.UpdateProfileRequest
import com.example.streetvibe.modeldata.UpdateProfileResponse
import com.example.streetvibe.modeldata.UpdateTransactionStatusRequest
import com.example.streetvibe.modeldata.UpdateTransactionStatusResponse
import com.example.streetvibe.modeldata.UserData
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface StreetVibeApiService {

    // Autentikasi & Profil
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): RegisterResponse

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @GET("api/auth/profile")
    suspend fun getProfile(): UserData

    @PUT("api/auth/profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): UpdateProfileResponse

    @GET("api/auth/sellers")
    suspend fun getSellers(@Query("search") search: String): List<SellerData>

    @DELETE("api/auth/profile")
    suspend fun deleteAccount(): MessageResponse

    @POST("api/auth/logout")
    suspend fun logout(): MessageResponse

    // Kategori
    @GET("api/products/categories")
    suspend fun getCategories(@Query("search") search: String? = null): List<CategoryData>

    @POST("api/products/categories")
    suspend fun createCategory(@Body request: CategoryRequest): CategoryResponse

    @PUT("api/products/categories/{id}")
    suspend fun updateCategory(
        @Path("id") id: Int,
        @Body request: CategoryRequest
    ): CategoryResponse

    @DELETE("api/products/categories/{id}")
    suspend fun deleteCategory(@Path("id") id: Int): MessageResponse

    // Katalog & CRUD Produk
    @GET("api/products")
    suspend fun getProducts(
        @Query("kategori") kategori: String? = null,
        @Query("search") search: String? = null,
        @Query("ukuran") ukuran: String? = null,
        @Query("kondisi") kondisi: String? = null,
        @Query("min_harga") minHarga: Long? = null,
        @Query("max_harga") maxHarga: Long? = null,
        @Query("status") status: String? = null,
        @Query("id_seller") idSeller: Int? = null
    ): List<ProductData>

    @GET("api/products/{id}")
    suspend fun getProductById(@Path("id") id: Int): ProductData

    @Multipart
    @POST("api/products")
    suspend fun createProduct(
        @Part("id_kategori") idKategori: RequestBody,
        @Part("nama_produk") namaProduk: RequestBody,
        @Part("brand") brand: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody?,
        @Part("ukuran") ukuran: RequestBody,
        @Part("kondisi") kondisi: RequestBody,
        @Part("harga") harga: RequestBody,
        @Part("gambar_url") gambarUrl: RequestBody? = null,
        @Part gambar: MultipartBody.Part? = null
    ): ProductMutationResponse

    @Multipart
    @PUT("api/products/{id}")
    suspend fun updateProduct(
        @Path("id") id: Int,
        @Part("id_kategori") idKategori: RequestBody? = null,
        @Part("nama_produk") namaProduk: RequestBody? = null,
        @Part("brand") brand: RequestBody? = null,
        @Part("deskripsi") deskripsi: RequestBody? = null,
        @Part("ukuran") ukuran: RequestBody? = null,
        @Part("kondisi") kondisi: RequestBody? = null,
        @Part("harga") harga: RequestBody? = null,
        @Part("status") status: RequestBody? = null,
        @Part("gambar_url") gambarUrl: RequestBody? = null,
        @Part gambar: MultipartBody.Part? = null
    ): ProductMutationResponse

    @DELETE("api/products/{id}")
    suspend fun deleteProduct(@Path("id") id: Int): MessageResponse

    // Transaksi & E-Receipt
    @POST("api/transactions")
    suspend fun createTransaction(
        @Body request: CreateTransactionRequest
    ): TransactionDetailResponse

    @DELETE("api/transactions/{id}")
    suspend fun deleteTransaction(@Path("id") id: Int): MessageResponse

    @GET("api/transactions")
    suspend fun getTransactions(
        @Query("status") status: String? = null,
        @Query("search") search: String? = null
    ): List<TransactionSummaryData>

    @GET("api/transactions/{id}")
    suspend fun getTransactionById(
        @Path("id") id: Int
    ): TransactionDetailResponse

    @PUT("api/transactions/{id}/status")
    suspend fun updateTransactionStatus(
        @Path("id") id: Int,
        @Body request: UpdateTransactionStatusRequest
    ): UpdateTransactionStatusResponse
}
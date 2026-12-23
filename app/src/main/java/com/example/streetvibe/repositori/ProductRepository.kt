package com.example.streetvibe.repositori

import com.example.streetvibe.apiservice.StreetVibeApiService
import com.example.streetvibe.modeldata.CategoryData
import com.example.streetvibe.modeldata.MessageResponse
import com.example.streetvibe.modeldata.ProductData
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

interface ProductRepository {
    suspend fun getCategories(): Result<List<CategoryData>>
    suspend fun getProducts(
        kategori: String? = null,
        search: String? = null,
        ukuran: String? = null,
        kondisi: String? = null,
        minHarga: Double? = null,
        maxHarga: Double? = null,
        status: String? = null,
        idSeller: Int? = null
    ): Result<List<ProductData>>
    suspend fun getProductById(id: Int): Result<ProductData>
}

class NetworkProductRepository(
    private val apiService: StreetVibeApiService,
    private val json: Json
) : ProductRepository {

    override suspend fun getCategories(): Result<List<CategoryData>> {
        return try {
            Result.success(apiService.getCategories())
        } catch (e: HttpException) {
            Result.failure(Exception(parseHttpError(e, "Gagal memuat kategori")))
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server API"))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
        }
    }

    override suspend fun getProducts(
        kategori: String?,
        search: String?,
        ukuran: String?,
        kondisi: String?,
        minHarga: Double?,
        maxHarga: Double?,
        status: String?,
        idSeller: Int?
    ): Result<List<ProductData>> {
        return try {
            Result.success(
                apiService.getProducts(
                    kategori = kategori,
                    search = search,
                    ukuran = ukuran,
                    kondisi = kondisi,
                    minHarga = minHarga,
                    maxHarga = maxHarga,
                    status = status,
                    idSeller = idSeller
                )
            )
        } catch (e: HttpException) {
            Result.failure(Exception(parseHttpError(e, "Gagal memuat katalog produk")))
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server API"))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
        }
    }

    override suspend fun getProductById(id: Int): Result<ProductData> {
        return try {
            Result.success(apiService.getProductById(id))
        } catch (e: HttpException) {
            Result.failure(Exception(parseHttpError(e, "Produk tidak ditemukan")))
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server API"))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
        }
    }

    private fun parseHttpError(e: HttpException, fallback: String): String {
        return try {
            val raw = e.response()?.errorBody()?.string() ?: return fallback
            json.decodeFromString<MessageResponse>(raw).message
        } catch (_: Exception) {
            fallback
        }
    }
}
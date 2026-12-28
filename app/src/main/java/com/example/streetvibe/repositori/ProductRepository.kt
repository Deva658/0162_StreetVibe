package com.example.streetvibe.repositori

import com.example.streetvibe.apiservice.StreetVibeApiService
import com.example.streetvibe.modeldata.CategoryData
import com.example.streetvibe.modeldata.CategoryRequest
import com.example.streetvibe.modeldata.CategoryResponse
import com.example.streetvibe.modeldata.MessageResponse
import com.example.streetvibe.modeldata.ProductData
import com.example.streetvibe.modeldata.ProductMutationResponse
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.File
import java.io.IOException

interface ProductRepository {
    suspend fun getCategories(search: String? = null): Result<List<CategoryData>>
    suspend fun createCategory(namaKategori: String, deskripsi: String?): Result<CategoryResponse>
    suspend fun updateCategory(id: Int, namaKategori: String, deskripsi: String?): Result<CategoryResponse>
    suspend fun deleteCategory(id: Int): Result<MessageResponse>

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

    suspend fun createProduct(
        idKategori: Int,
        namaProduk: String,
        brand: String,
        deskripsi: String?,
        ukuran: String,
        kondisi: String,
        harga: Double,
        imageFile: File? = null,
        imageMimeType: String? = null
    ): Result<ProductMutationResponse>

    suspend fun updateProduct(
        idProduk: Int,
        idKategori: Int? = null,
        namaProduk: String? = null,
        brand: String? = null,
        deskripsi: String? = null,
        ukuran: String? = null,
        kondisi: String? = null,
        harga: Double? = null,
        status: String? = null,
        imageFile: File? = null,
        imageMimeType: String? = null
    ): Result<ProductMutationResponse>

    suspend fun deleteProduct(idProduk: Int): Result<MessageResponse>
}

class NetworkProductRepository(
    private val apiService: StreetVibeApiService,
    private val json: Json
) : ProductRepository {

    override suspend fun getCategories(search: String?): Result<List<CategoryData>> {
        return try {
            Result.success(apiService.getCategories(search))
        } catch (e: HttpException) {
            Result.failure(Exception(parseHttpError(e, "Gagal memuat kategori")))
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server API"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
        }
    }

    override suspend fun createCategory(
        namaKategori: String,
        deskripsi: String?
    ): Result<CategoryResponse> {
        return try {
            Result.success(
                apiService.createCategory(
                    CategoryRequest(
                        namaKategori = namaKategori.trim(),
                        deskripsi = deskripsi?.trim()?.ifEmpty { null }
                    )
                )
            )
        } catch (e: HttpException) {
            Result.failure(Exception(parseHttpError(e, "Gagal menambahkan kategori")))
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server API"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
        }
    }

    override suspend fun updateCategory(
        id: Int,
        namaKategori: String,
        deskripsi: String?
    ): Result<CategoryResponse> {
        return try {
            Result.success(
                apiService.updateCategory(
                    id = id,
                    request = CategoryRequest(
                        namaKategori = namaKategori.trim(),
                        deskripsi = deskripsi?.trim()?.ifEmpty { null }
                    )
                )
            )
        } catch (e: HttpException) {
            Result.failure(Exception(parseHttpError(e, "Gagal memperbarui kategori")))
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server API"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
        }
    }

    override suspend fun deleteCategory(id: Int): Result<MessageResponse> {
        return try {
            Result.success(apiService.deleteCategory(id))
        } catch (e: HttpException) {
            Result.failure(Exception(parseHttpError(e, "Gagal menghapus kategori")))
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server API"))
        } catch (e: CancellationException) {
            throw e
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
                    minHarga = toQueryPriceLong(minHarga, "Harga minimum"),
                    maxHarga = toQueryPriceLong(maxHarga, "Harga maksimum"),
                    status = status,
                    idSeller = idSeller
                )
            )
        } catch (e: IllegalArgumentException) {
            Result.failure(e)
        } catch (e: HttpException) {
            Result.failure(Exception(parseHttpError(e, "Gagal memuat katalog produk")))
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server API"))
        } catch (e: CancellationException) {
            throw e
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
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
        }
    }

    override suspend fun createProduct(
        idKategori: Int,
        namaProduk: String,
        brand: String,
        deskripsi: String?,
        ukuran: String,
        kondisi: String,
        harga: Double,
        imageFile: File?,
        imageMimeType: String?
    ): Result<ProductMutationResponse> {
        return try {
            val imagePart = buildValidatedImagePart(imageFile, imageMimeType)
            Result.success(
                apiService.createProduct(
                    idKategori = idKategori.toString().toPlainPart(),
                    namaProduk = namaProduk.trim().toPlainPart(),
                    brand = brand.trim().toPlainPart(),
                    deskripsi = deskripsi?.trim()?.takeIf { it.isNotEmpty() }?.toPlainPart(),
                    ukuran = ukuran.trim().toPlainPart(),
                    kondisi = kondisi.toPlainPart(),
                    harga = toHargaLongString(harga).toPlainPart(),
                    gambar = imagePart
                )
            )
        } catch (e: IllegalArgumentException) {
            Result.failure(e)
        } catch (e: HttpException) {
            Result.failure(Exception(parseHttpError(e, "Gagal menambahkan produk")))
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server API"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
        }
    }

    override suspend fun updateProduct(
        idProduk: Int,
        idKategori: Int?,
        namaProduk: String?,
        brand: String?,
        deskripsi: String?,
        ukuran: String?,
        kondisi: String?,
        harga: Double?,
        status: String?,
        imageFile: File?,
        imageMimeType: String?
    ): Result<ProductMutationResponse> {
        return try {
            val imagePart = buildValidatedImagePart(imageFile, imageMimeType)
            Result.success(
                apiService.updateProduct(
                    id = idProduk,
                    idKategori = idKategori?.toString()?.toPlainPart(),
                    namaProduk = namaProduk?.trim()?.toPlainPart(),
                    brand = brand?.trim()?.toPlainPart(),
                    deskripsi = deskripsi?.trim()?.toPlainPart(),
                    ukuran = ukuran?.trim()?.toPlainPart(),
                    kondisi = kondisi?.toPlainPart(),
                    harga = harga?.let { toHargaLongString(it).toPlainPart() },
                    status = status?.toPlainPart(),
                    gambar = imagePart
                )
            )
        } catch (e: IllegalArgumentException) {
            Result.failure(e)
        } catch (e: HttpException) {
            Result.failure(Exception(parseHttpError(e, "Gagal memperbarui produk")))
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server API"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
        }
    }

    override suspend fun deleteProduct(idProduk: Int): Result<MessageResponse> {
        return try {
            Result.success(apiService.deleteProduct(idProduk))
        } catch (e: HttpException) {
            Result.failure(Exception(parseHttpError(e, "Gagal menghapus produk")))
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server API"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
        }
    }

    private fun String.toPlainPart(): RequestBody =
        this.toRequestBody("text/plain".toMediaType())

    private fun buildValidatedImagePart(
        imageFile: File?,
        imageMimeType: String?
    ): MultipartBody.Part? {
        if (imageFile == null) return null
        if (imageFile.length() > MAX_IMAGE_BYTES) {
            throw IllegalArgumentException("Ukuran foto maksimal 2 MB")
        }
        val mime = (imageMimeType ?: "image/jpeg").lowercase()
        if (mime !in ALLOWED_MIME_TYPES) {
            throw IllegalArgumentException("Format foto harus JPG, JPEG, PNG, atau WEBP")
        }
        val body = imageFile.asRequestBody(mime.toMediaTypeOrNull())
        return MultipartBody.Part.createFormData("gambar", imageFile.name, body)
    }

    private fun parseHttpError(e: HttpException, fallback: String): String {
        return try {
            val raw = e.response()?.errorBody()?.string() ?: return fallback
            json.decodeFromString<MessageResponse>(raw).message
        } catch (_: Exception) {
            fallback
        }
    }

    private fun toHargaLongString(harga: Double): String {
        if (!harga.isFinite() || harga <= 0.0 || harga > Int.MAX_VALUE.toDouble()) {
            throw IllegalArgumentException("Harga harus antara Rp 1 sampai Rp 2.147.483.647")
        }
        if (harga % 1.0 != 0.0) {
            throw IllegalArgumentException("Harga harus berupa bilangan bulat tanpa desimal")
        }
        return harga.toLong().toString()
    }

    private fun toQueryPriceLong(value: Double?, label: String): Long? {
        if (value == null) return null
        if (!value.isFinite() || value < 0.0 || value > Int.MAX_VALUE.toDouble()) {
            throw IllegalArgumentException("$label harus antara Rp 0 sampai Rp 2.147.483.647")
        }
        if (value % 1.0 != 0.0) {
            throw IllegalArgumentException("$label harus berupa bilangan bulat tanpa desimal")
        }
        return value.toLong()
    }

    companion object {
        const val MAX_IMAGE_BYTES = 2L * 1024L * 1024L
        private val ALLOWED_MIME_TYPES = setOf(
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/webp"
        )
    }
}
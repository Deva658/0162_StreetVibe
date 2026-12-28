package com.example.streetvibe.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CategoryData(
    @SerialName("id_kategori") val idKategori: Int,
    @SerialName("nama_kategori") val namaKategori: String,
    val deskripsi: String? = null
)

@Serializable
data class ProductData(
    @SerialName("id_produk") val idProduk: Int,
    @SerialName("id_seller") val idSeller: Int,
    @SerialName("id_kategori") val idKategori: Int,
    @SerialName("nama_produk") val namaProduk: String,
    val brand: String = "Unbranded",
    val deskripsi: String? = null,
    val ukuran: String,
    val kondisi: String,
    val harga: Double,
    val stok: Int = 1,
    val status: String = "Tersedia",
    @SerialName("gambar_url") val gambarUrl: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("nama_kategori") val namaKategori: String? = null,
    @SerialName("nama_seller") val namaSeller: String? = null,
    @SerialName("no_hp_seller") val noHpSeller: String? = null,
    @SerialName("alamat_seller") val alamatSeller: String? = null
) {
    fun resolveImageUrl(baseUrl: String): String? {
        if (gambarUrl.isNullOrBlank()) return null
        return if (gambarUrl.startsWith("http", ignoreCase = true)) {
            gambarUrl
        } else {
            "${baseUrl.trimEnd('/')}/${gambarUrl.trimStart('/')}"
        }
    }
}

@Serializable
data class CategoryRequest(
    @SerialName("nama_kategori") val namaKategori: String,
    val deskripsi: String? = null
)

@Serializable
data class CategoryResponse(
    val message: String,
    val category: CategoryData
)

@Serializable
data class ProductMutationResponse(
    val message: String,
    val product: ProductData
)
package com.example.streetvibe.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateTransactionItemRequest(
    @SerialName("id_produk") val idProduk: Int,
    val jumlah: Int = 1
)

@Serializable
data class CreateTransactionRequest(
    @SerialName("metode_pembayaran") val metodePembayaran: String,
    @SerialName("alamat_pengiriman") val alamatPengiriman: String,
    val kurir: String,
    val items: List<CreateTransactionItemRequest>
)

@Serializable
data class UpdateTransactionStatusRequest(
    @SerialName("status_transaksi") val statusTransaksi: String,
    @SerialName("nomor_resi") val nomorResi: String? = null
)

@Serializable
data class TransactionSummaryData(
    @SerialName("id_transaksi") val idTransaksi: Int,
    @SerialName("id_buyer") val idBuyer: Int,
    @SerialName("nama_buyer") val namaBuyer: String? = null,
    @SerialName("no_hp_buyer") val noHpBuyer: String? = null,
    @SerialName("tanggal_transaksi") val tanggalTransaksi: String? = null,
    @SerialName("total_harga") val totalHarga: Double,
    @SerialName("metode_pembayaran") val metodePembayaran: String,
    @SerialName("alamat_pengiriman") val alamatPengiriman: String? = null,
    val kurir: String? = null,
    @SerialName("nomor_resi") val nomorResi: String? = null,
    @SerialName("status_transaksi") val statusTransaksi: String,
    @SerialName("kode_struk") val kodeStruk: String? = null,
    @SerialName("waktu_cetak") val waktuCetak: String? = null
)

@Serializable
data class TransactionData(
    @SerialName("id_transaksi") val idTransaksi: Int,
    @SerialName("id_buyer") val idBuyer: Int,
    @SerialName("nama_buyer") val namaBuyer: String? = null,
    @SerialName("email_buyer") val emailBuyer: String? = null,
    @SerialName("no_hp_buyer") val noHpBuyer: String? = null,
    @SerialName("alamat_pengiriman") val alamatPengiriman: String? = null,
    val kurir: String? = null,
    @SerialName("nomor_resi") val nomorResi: String? = null,
    @SerialName("tanggal_transaksi") val tanggalTransaksi: String? = null,
    @SerialName("total_harga") val totalHarga: Double,
    @SerialName("metode_pembayaran") val metodePembayaran: String,
    @SerialName("status_transaksi") val statusTransaksi: String
)

@Serializable
data class TransactionItemData(
    @SerialName("id_detail") val idDetail: Int? = null,
    @SerialName("id_produk") val idProduk: Int,
    val jumlah: Int = 1,
    val subtotal: Double,
    @SerialName("nama_produk") val namaProduk: String,
    val brand: String,
    val ukuran: String,
    val kondisi: String,
    @SerialName("harga_satuan") val hargaSatuan: Double,
    @SerialName("gambar_url") val gambarUrl: String? = null,
    @SerialName("id_seller") val idSeller: Int? = null,
    @SerialName("nama_kategori") val namaKategori: String? = null,
    @SerialName("nama_seller") val namaSeller: String? = null
)

@Serializable
data class EReceiptData(
    @SerialName("id_receipt") val idReceipt: Int? = null,
    @SerialName("id_transaksi") val idTransaksi: Int? = null,
    @SerialName("kode_struk") val kodeStruk: String? = null,
    @SerialName("waktu_cetak") val waktuCetak: String? = null
)

@Serializable
data class TransactionDetailResponse(
    val message: String? = null,
    val transaction: TransactionData,
    val items: List<TransactionItemData> = emptyList(),
    @SerialName("e_receipt") val eReceipt: EReceiptData? = null
)

@Serializable
data class UpdateTransactionStatusResponse(
    val message: String,
    val transaction: TransactionData
)

@Serializable
data class LocalEReceiptItem(
    val namaProduk: String,
    val brand: String,
    val kategori: String,
    val ukuran: String,
    val kondisi: String,
    val jumlah: Int,
    val hargaSatuan: Double,
    val subtotal: Double
)

@Serializable
data class LocalEReceipt(
    val kodeStruk: String,
    val waktuCetak: String,
    val idTransaksi: Int,
    val tanggalTransaksi: String,
    val namaBuyer: String,
    val alamatPengiriman: String,
    val kurir: String,
    val nomorResi: String? = null,
    val metodePembayaran: String,
    val statusTransaksi: String,
    val totalHarga: Double,
    val items: List<LocalEReceiptItem>,
    val savedAt: Long,
    val catatan: String = ""
)
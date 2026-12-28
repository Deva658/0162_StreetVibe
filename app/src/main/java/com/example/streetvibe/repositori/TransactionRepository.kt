package com.example.streetvibe.repositori

import com.example.streetvibe.apiservice.StreetVibeApiService
import com.example.streetvibe.modeldata.CreateTransactionRequest
import com.example.streetvibe.modeldata.LocalEReceipt
import com.example.streetvibe.modeldata.MessageResponse
import com.example.streetvibe.modeldata.TransactionDetailResponse
import com.example.streetvibe.modeldata.TransactionSummaryData
import com.example.streetvibe.modeldata.UpdateTransactionStatusRequest
import com.example.streetvibe.modeldata.UpdateTransactionStatusResponse
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

interface TransactionRepository {
    suspend fun createTransaction(request: CreateTransactionRequest): Result<TransactionDetailResponse>
    suspend fun getTransactions(status: String? = null, search: String? = null): Result<List<TransactionSummaryData>>
    suspend fun deleteTransaction(id: Int): Result<String>
    suspend fun getTransactionById(id: Int): Result<TransactionDetailResponse>
    suspend fun updateTransactionStatus(
        id: Int,
        statusTransaksi: String,
        nomorResi: String? = null
    ): Result<UpdateTransactionStatusResponse>

    fun saveLocalReceipt(receipt: LocalEReceipt): Result<String>
    fun getLocalReceipts(): List<LocalEReceipt>
    fun getLocalReceiptByKode(kodeStruk: String): LocalEReceipt?
    fun hasLocalReceipt(kodeStruk: String): Boolean
    fun deleteLocalReceipt(kodeStruk: String): Boolean
}

class NetworkTransactionRepository(
    private val apiService: StreetVibeApiService,
    private val fileStorageHelper: FileStorageHelper,
    private val json: Json
) : TransactionRepository {

    override suspend fun createTransaction(
        request: CreateTransactionRequest
    ): Result<TransactionDetailResponse> {
        return try {
            Result.success(apiService.createTransaction(request))
        } catch (e: HttpException) {
            Result.failure(Exception(parseHttpError(e, "Gagal memproses checkout")))
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server API"))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
        }
    }

    override suspend fun getTransactions(status: String?, search: String?): Result<List<TransactionSummaryData>> {
        return try {
            Result.success(apiService.getTransactions(status, search))
        } catch (e: HttpException) {
            Result.failure(Exception(parseHttpError(e, "Gagal memuat riwayat transaksi")))
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server API"))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
        }
    }

    override suspend fun deleteTransaction(id: Int): Result<String> {
        return try {
            Result.success(apiService.deleteTransaction(id).message)
        } catch (e: HttpException) {
            Result.failure(Exception(parseHttpError(e, "Gagal menghapus pesanan")))
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server API"))
        }
    }

    override suspend fun getTransactionById(id: Int): Result<TransactionDetailResponse> {
        return try {
            Result.success(apiService.getTransactionById(id))
        } catch (e: HttpException) {
            Result.failure(Exception(parseHttpError(e, "Transaksi tidak ditemukan")))
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server API"))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
        }
    }

    override suspend fun updateTransactionStatus(
        id: Int,
        statusTransaksi: String,
        nomorResi: String?
    ): Result<UpdateTransactionStatusResponse> {
        return try {
            Result.success(
                apiService.updateTransactionStatus(
                    id = id,
                    request = UpdateTransactionStatusRequest(
                        statusTransaksi = statusTransaksi,
                        nomorResi = nomorResi?.trim()?.ifEmpty { null }
                    )
                )
            )
        } catch (e: HttpException) {
            Result.failure(Exception(parseHttpError(e, "Gagal memperbarui status pesanan")))
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server API"))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
        }
    }

    override fun saveLocalReceipt(receipt: LocalEReceipt): Result<String> {
        return try {
            val savedFile = fileStorageHelper.saveReceipt(receipt)
            Result.success(savedFile.name)
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal menyimpan E-Receipt"))
        }
    }

    override fun getLocalReceipts(): List<LocalEReceipt> = fileStorageHelper.getAllReceipts()

    override fun getLocalReceiptByKode(kodeStruk: String): LocalEReceipt? =
        fileStorageHelper.getReceiptByKode(kodeStruk)

    override fun hasLocalReceipt(kodeStruk: String): Boolean =
        fileStorageHelper.receiptExists(kodeStruk)

    override fun deleteLocalReceipt(kodeStruk: String): Boolean =
        fileStorageHelper.deleteReceipt(kodeStruk)

    private fun parseHttpError(e: HttpException, fallback: String): String {
        return try {
            val raw = e.response()?.errorBody()?.string() ?: return fallback
            json.decodeFromString<MessageResponse>(raw).message
        } catch (_: Exception) {
            fallback
        }
    }
}

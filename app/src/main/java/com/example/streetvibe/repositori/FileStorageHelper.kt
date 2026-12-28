package com.example.streetvibe.repositori

import android.content.Context
import com.example.streetvibe.modeldata.LocalEReceipt
import com.example.streetvibe.modeldata.UserData
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class SessionData(
    val accessToken: String,
    val refreshToken: String,
    val user: UserData
)

class FileStorageHelper(private val context: Context) {

    private val sessionLock = Any()

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        prettyPrint = true
    }

    private val sessionFile: File
        get() = File(context.filesDir, SESSION_FILE_NAME)

    private val sessionTempFile: File
        get() = File(context.filesDir, "$SESSION_FILE_NAME.tmp")

    private val receiptsDir: File
        get() = File(context.filesDir, RECEIPTS_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }

    // ==================== Sesi JWT (Thread-Safe & Atomik) ====================

    fun saveSession(accessToken: String, refreshToken: String, user: UserData) {
        synchronized(sessionLock) {
            val session = SessionData(
                accessToken = accessToken,
                refreshToken = refreshToken,
                user = user
            )
            val encoded = json.encodeToString(session)
            val tmpFile = sessionTempFile
            tmpFile.writeText(encoded)
            if (!tmpFile.renameTo(sessionFile)) {
                try {
                    sessionFile.writeText(encoded)
                } finally {
                    if (tmpFile.exists()) tmpFile.delete()
                }
            }
        }
    }

    fun getSession(): SessionData? = synchronized(sessionLock) {
        return try {
            if (!sessionFile.exists()) return null
            val content = sessionFile.readText()
            if (content.isBlank()) return null
            json.decodeFromString<SessionData>(content)
        } catch (_: Exception) {
            null
        }
    }

    fun updateAccessToken(newAccessToken: String) = synchronized(sessionLock) {
        val current = getSession() ?: return
        saveSession(
            accessToken = newAccessToken,
            refreshToken = current.refreshToken,
            user = current.user
        )
    }

    fun updateUser(updatedUser: UserData) = synchronized(sessionLock) {
        val current = getSession() ?: return
        saveSession(
            accessToken = current.accessToken,
            refreshToken = current.refreshToken,
            user = updatedUser
        )
    }

    fun getAccessToken(): String? = getSession()?.accessToken

    fun getRefreshToken(): String? = getSession()?.refreshToken

    fun getUser(): UserData? = getSession()?.user

    fun isLoggedIn(): Boolean = !getAccessToken().isNullOrBlank()

    fun clearSession() = synchronized(sessionLock) {
        if (sessionFile.exists()) {
            sessionFile.delete()
        }
        if (sessionTempFile.exists()) {
            sessionTempFile.delete()
        }
    }

    // ==================== Arsip Lokal E-Receipt (Terisolasi per idUser) ====================

    private fun userReceiptsDir(): File? {
        val userId = getUser()?.idUser ?: return null
        return File(receiptsDir, "user_$userId").apply {
            if (!exists()) mkdirs()
        }
    }

    private fun receiptFile(kodeStruk: String): File? {
        val dir = userReceiptsDir() ?: return null
        val safeName = kodeStruk.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        return File(dir, "$safeName.json")
    }

    fun saveReceipt(receipt: LocalEReceipt): File {
        val file = receiptFile(receipt.kodeStruk)
            ?: throw IllegalStateException("Silakan login terlebih dahulu untuk menyimpan E-Receipt")
        file.writeText(json.encodeToString(receipt))
        return file
    }

    fun getAllReceipts(): List<LocalEReceipt> {
        val dir = userReceiptsDir() ?: return emptyList()
        val files = dir.listFiles { f -> f.isFile && f.extension == "json" }
            ?: return emptyList()
        return files.mapNotNull { file ->
            try {
                json.decodeFromString<LocalEReceipt>(file.readText())
            } catch (_: Exception) {
                null
            }
        }.sortedByDescending { it.savedAt }
    }

    fun getReceiptByKode(kodeStruk: String): LocalEReceipt? {
        return try {
            val file = receiptFile(kodeStruk) ?: return null
            if (!file.exists()) return null
            json.decodeFromString<LocalEReceipt>(file.readText())
        } catch (_: Exception) {
            null
        }
    }

    fun receiptExists(kodeStruk: String): Boolean =
        receiptFile(kodeStruk)?.exists() == true

    fun deleteReceipt(kodeStruk: String): Boolean {
        val file = receiptFile(kodeStruk) ?: return false
        return if (file.exists()) file.delete() else false
    }

    companion object {
        private const val SESSION_FILE_NAME = "streetvibe_session.json"
        private const val RECEIPTS_DIR_NAME = "receipts"
    }
}
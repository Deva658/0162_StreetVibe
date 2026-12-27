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

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        prettyPrint = true
    }

    private val sessionFile: File
        get() = File(context.filesDir, SESSION_FILE_NAME)

    private val receiptsDir: File
        get() = File(context.filesDir, RECEIPTS_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }

    // ==================== Sesi JWT ====================

    fun saveSession(accessToken: String, refreshToken: String, user: UserData) {
        val session = SessionData(
            accessToken = accessToken,
            refreshToken = refreshToken,
            user = user
        )
        sessionFile.writeText(json.encodeToString(session))
    }

    fun getSession(): SessionData? {
        return try {
            if (!sessionFile.exists()) return null
            val content = sessionFile.readText()
            if (content.isBlank()) return null
            json.decodeFromString<SessionData>(content)
        } catch (e: Exception) {
            null
        }
    }

    fun updateAccessToken(newAccessToken: String) {
        val current = getSession() ?: return
        saveSession(
            accessToken = newAccessToken,
            refreshToken = current.refreshToken,
            user = current.user
        )
    }

    fun updateUser(updatedUser: UserData) {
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

    fun clearSession() {
        if (sessionFile.exists()) {
            sessionFile.delete()
        }
    }

    // ==================== Arsip Lokal E-Receipt (Offline) ====================

    private fun receiptFile(kodeStruk: String): File {
        val safeName = kodeStruk.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        return File(receiptsDir, "$safeName.json")
    }

    fun saveReceipt(receipt: LocalEReceipt): File {
        val file = receiptFile(receipt.kodeStruk)
        file.writeText(json.encodeToString(receipt))
        return file
    }

    fun getAllReceipts(): List<LocalEReceipt> {
        val files = receiptsDir.listFiles { f -> f.isFile && f.extension == "json" }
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
            val file = receiptFile(kodeStruk)
            if (!file.exists()) return null
            json.decodeFromString<LocalEReceipt>(file.readText())
        } catch (_: Exception) {
            null
        }
    }

    fun receiptExists(kodeStruk: String): Boolean = receiptFile(kodeStruk).exists()

    fun deleteReceipt(kodeStruk: String): Boolean {
        val file = receiptFile(kodeStruk)
        return if (file.exists()) file.delete() else false
    }

    companion object {
        private const val SESSION_FILE_NAME = "streetvibe_session.json"
        private const val RECEIPTS_DIR_NAME = "receipts"
    }
}
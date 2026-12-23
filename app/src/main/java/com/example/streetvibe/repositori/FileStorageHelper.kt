package com.example.streetvibe.repositori

import android.content.Context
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
    }

    private val sessionFile: File
        get() = File(context.filesDir, SESSION_FILE_NAME)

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

    fun getAccessToken(): String? = getSession()?.accessToken

    fun getRefreshToken(): String? = getSession()?.refreshToken

    fun getUser(): UserData? = getSession()?.user

    fun isLoggedIn(): Boolean = !getAccessToken().isNullOrBlank()

    fun clearSession() {
        if (sessionFile.exists()) {
            sessionFile.delete()
        }
    }

    companion object {
        private const val SESSION_FILE_NAME = "streetvibe_session.json"
    }
}
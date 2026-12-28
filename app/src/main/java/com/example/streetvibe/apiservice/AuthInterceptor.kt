package com.example.streetvibe.apiservice

import com.example.streetvibe.modeldata.RefreshResponse
import com.example.streetvibe.modeldata.RefreshTokenRequest
import com.example.streetvibe.repositori.FileStorageHelper
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route

class AuthInterceptor(
    private val fileStorageHelper: FileStorageHelper
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        val isPublicAuthEndpoint =
            path.endsWith("/auth/login") ||
                    path.endsWith("/auth/register") ||
                    path.endsWith("/auth/refresh")

        if (isPublicAuthEndpoint) {
            return chain.proceed(originalRequest)
        }

        val token = fileStorageHelper.getAccessToken()
        val request = if (!token.isNullOrBlank()) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }

        return chain.proceed(request)
    }
}

class TokenAuthenticator(
    private val baseUrl: String,
    private val fileStorageHelper: FileStorageHelper,
    private val bareClient: OkHttpClient,
    private val json: Json,
    private val onSessionExpired: () -> Unit = {}
) : Authenticator {

    @Synchronized
    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) return null

        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh")
        ) {
            return null
        }

        val refreshToken = fileStorageHelper.getRefreshToken()?.takeIf { it.isNotBlank() }
            ?: return null
        val currentAccessToken = fileStorageHelper.getAccessToken()
        val failedHeader = response.request.header("Authorization")

        if (!currentAccessToken.isNullOrBlank() && failedHeader != "Bearer $currentAccessToken") {
            return response.request.newBuilder()
                .header("Authorization", "Bearer $currentAccessToken")
                .build()
        }

        val payload = json.encodeToString(RefreshTokenRequest(refreshToken))
        val body = payload.toRequestBody("application/json; charset=utf-8".toMediaType())
        val refreshRequest = Request.Builder()
            .url("${baseUrl.trimEnd('/')}/api/auth/refresh")
            .post(body)
            .build()

        return try {
            bareClient.newCall(refreshRequest).execute().use { refreshResponse ->
                if (!refreshResponse.isSuccessful) {
                    if (refreshResponse.code == 401 || refreshResponse.code == 403) {
                        fileStorageHelper.clearSession()
                        onSessionExpired()
                    }
                    return null
                }

                val responseBody = refreshResponse.body?.string() ?: return null
                val parsed = json.decodeFromString<RefreshResponse>(responseBody)
                fileStorageHelper.updateAccessToken(parsed.accessToken)

                response.request.newBuilder()
                    .header("Authorization", "Bearer ${parsed.accessToken}")
                    .build()
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
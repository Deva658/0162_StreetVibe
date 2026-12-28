package com.example.streetvibe.repositori

import android.content.Context
import com.example.streetvibe.BuildConfig
import com.example.streetvibe.apiservice.AuthInterceptor
import com.example.streetvibe.apiservice.StreetVibeApiService
import com.example.streetvibe.apiservice.TokenAuthenticator
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

interface ContainerApp {
    val baseUrl: String
    val fileStorageHelper: FileStorageHelper
    val authRepository: AuthRepository
    val productRepository: ProductRepository
    val transactionRepository: TransactionRepository
    val sessionExpiredEvents: SharedFlow<Unit>
}

class DefaultContainerApp(context: Context) : ContainerApp {

    override val baseUrl: String = "http://10.0.2.2:3000/"

    private val _sessionExpiredEvents = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    override val sessionExpiredEvents: SharedFlow<Unit> = _sessionExpiredEvents.asSharedFlow()

    private val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    override val fileStorageHelper: FileStorageHelper by lazy {
        FileStorageHelper(context.applicationContext)
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
        redactHeader("Authorization")
    }

    private val bareClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(fileStorageHelper))
            .authenticator(
                TokenAuthenticator(
                    baseUrl = baseUrl,
                    fileStorageHelper = fileStorageHelper,
                    bareClient = bareClient,
                    json = json,
                    onSessionExpired = {
                        _sessionExpiredEvents.tryEmit(Unit)
                    }
                )
            )
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    private val apiService: StreetVibeApiService by lazy {
        retrofit.create(StreetVibeApiService::class.java)
    }

    override val authRepository: AuthRepository by lazy {
        NetworkAuthRepository(
            apiService = apiService,
            fileStorageHelper = fileStorageHelper,
            json = json
        )
    }

    override val productRepository: ProductRepository by lazy {
        NetworkProductRepository(
            apiService = apiService,
            json = json
        )
    }

    override val transactionRepository: TransactionRepository by lazy {
        NetworkTransactionRepository(
            apiService = apiService,
            fileStorageHelper = fileStorageHelper,
            json = json
        )
    }
}
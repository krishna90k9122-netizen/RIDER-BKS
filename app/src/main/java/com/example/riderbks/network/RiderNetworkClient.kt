package com.example.riderbks.network

import com.example.riderbks.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RiderNetworkClient {

    @Volatile
    private var currentBaseUrl: String = BuildConfig.DEFAULT_BASE_URL

    @Volatile
    private var authTokenProvider: () -> String? = { null }

    @Volatile
    private var cachedService: RiderApiService? = null

    fun configure(
        baseUrl: String,
        tokenProvider: () -> String?
    ) {
        val normalized = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        authTokenProvider = tokenProvider
        if (normalized != currentBaseUrl || cachedService == null) {
            currentBaseUrl = normalized
            cachedService = buildService(normalized)
        }
    }

    fun service(): RiderApiService {
        return cachedService ?: buildService(currentBaseUrl).also { cachedService = it }
    }

    private fun buildService(baseUrl: String): RiderApiService {
        val authInterceptor = Interceptor { chain ->
            val token = authTokenProvider()
            val req = if (!token.isNullOrBlank()) {
                chain.request().newBuilder()
                    .header("Authorization", "Bearer $token")
                    .header("X-Client-Role", "RIDER")
                    .build()
            } else {
                chain.request().newBuilder()
                    .header("X-Client-Role", "RIDER")
                    .build()
            }
            chain.proceed(req)
        }

        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RiderApiService::class.java)
    }
}

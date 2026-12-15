package com.example.inframonitor.data.network

import com.example.inframonitor.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

object RetrofitClient {
    private const val DEFAULT_HTTPS_URL = "https://api-infra.andr3sdev7.com/"
    
    private var currentBaseUrl: String = DEFAULT_HTTPS_URL
    private var currentApiKey: String? = null
    private var _instance: ServerApi? = null

    fun updateBaseUrl(rawUrl: String) {
        val sanitized = sanitizeUrl(rawUrl)
        currentBaseUrl = sanitized
        _instance = null
        try { client.connectionPool.evictAll() } catch (e: Exception) {}
    }

    fun updateApiKey(apiKey: String?) {
        val cleanKey = apiKey?.trim()
        currentApiKey = cleanKey
        _instance = null
        try { client.connectionPool.evictAll() } catch (e: Exception) {}
    }


    fun resetInstance() {
        _instance = null
    }


    fun getCurrentApiKey(): String? = currentApiKey

    fun getBaseUrl(): String = currentBaseUrl

    fun getWsBaseUrl(): String {
        return currentBaseUrl
            .replace("https://", "wss://")
            .replace("http://", "ws://")
    }

    private fun sanitizeUrl(rawUrl: String): String {
        var trimmed = rawUrl.trim()
        if (trimmed.isBlank()) return DEFAULT_HTTPS_URL

        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            trimmed = "https://$trimmed"
        }

        while (trimmed.endsWith("/")) {
            trimmed = trimmed.dropLast(1)
        }

        if (trimmed.endsWith("/api/v1")) {
            trimmed = trimmed.substring(0, trimmed.length - 7)
        }

        while (trimmed.endsWith("/")) {
            trimmed = trimmed.dropLast(1)
        }

        return "$trimmed/"
    }


    private val logging = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val requestBuilder = original.newBuilder()
        
        currentApiKey?.takeIf { it.isNotBlank() }?.let { token ->
            // Inyección Global de Token en header X-API-Key y Authorization
            requestBuilder.header("X-API-Key", token)
            requestBuilder.header("Authorization", "Bearer $token")
        }
        
        chain.proceed(requestBuilder.build())
    }

    private val client: OkHttpClient by lazy {
        try {
            val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
                override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {}
                override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {}
                override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
            })

            val sslContext = SSLContext.getInstance("SSL")
            sslContext.init(null, trustAllCerts, java.security.SecureRandom())
            val sslSocketFactory = sslContext.socketFactory

            OkHttpClient.Builder()
                .sslSocketFactory(sslSocketFactory, trustAllCerts[0] as X509TrustManager)
                .hostnameVerifier { _, _ -> true }
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .pingInterval(25, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .addInterceptor(authInterceptor)
                .build()
        } catch (e: Exception) {
            OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .pingInterval(25, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .addInterceptor(authInterceptor)
                .build()
        }

    }

    val instance: ServerApi
        get() {
            if (_instance == null) {
                _instance = Retrofit.Builder()
                    .baseUrl(currentBaseUrl)
                    .client(client)
                    .addConverterFactory(ScalarsConverterFactory.create())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(ServerApi::class.java)
            }
            return _instance!!
        }
}

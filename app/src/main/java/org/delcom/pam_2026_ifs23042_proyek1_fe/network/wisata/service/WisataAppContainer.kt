package org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.service

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.delcom.pam_2026_ifs23042_proyek1_fe.BuildConfig
import org.delcom.pam_2026_ifs23042_proyek1_fe.prefs.AuthTokenPref
import retrofit2.Retrofit
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.X509TrustManager

class WisataAppContainer(
    private val authTokenPref: AuthTokenPref
) : IWisataAppContainer {

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    private val trustAllCerts = object : X509TrustManager {
        override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {}
        override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {}
        override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
    }

    private val sslContext = SSLContext.getInstance("SSL").apply {
        init(null, arrayOf(trustAllCerts), SecureRandom())
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor { chain ->
            val token = runBlocking { authTokenPref.authToken.first() }
            val request = chain.request().newBuilder()
            if (token.isNotEmpty()) {
                request.addHeader("Authorization", "Bearer $token")
            }
            chain.proceed(request.build())
        }
        .hostnameVerifier { _, _ -> true }
        .sslSocketFactory(sslContext.socketFactory, trustAllCerts)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(client)
        .addConverterFactory(
            json.asConverterFactory("application/json".toMediaType())
        )
        .build()

    override val wisataRepository: IWisataRepository by lazy {
        WisataRepository(retrofit.create(WisataApiService::class.java))
    }
}
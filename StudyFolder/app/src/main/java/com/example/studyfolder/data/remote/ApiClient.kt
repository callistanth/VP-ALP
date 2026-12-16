package com.example.studyfolder.data.remote

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** Satu objek Retrofit untuk seluruh aplikasi (Week 7). */
object ApiClient {
    /**
     * Emulator: 10.0.2.2 = localhost laptop.
     * HP asli: ganti dengan IP laptop di Wi-Fi yang sama, mis. "http://192.168.1.10:3000/".
     */
    const val BASE_URL = "http://10.0.182.14:3000/" // HP asli (IP laptop). Emulator: "http://10.0.2.2:3000/"

    private val json = Json {
        ignoreUnknownKeys = true // backend juga mengirim createdAt, tidak dipakai di app
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    val api: StudyApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(StudyApi::class.java)
    }

    /** "/uploads/a.jpg" -> "http://10.0.2.2:3000/uploads/a.jpg" */
    fun fullUrl(path: String): String = BASE_URL + path.removePrefix("/")
}

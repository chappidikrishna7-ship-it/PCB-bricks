package com.example.pcbbricks.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // --- CONNECTION SETTINGS ---
    
    // 1. Local XAMPP over Wi-Fi (phone: 10.62.37.160, PC: 10.62.37.216)
    // Points directly to the XAMPP project folder (C:\xampp\htdocs\Bricks\).
    const val BASE_URL = "http://10.62.37.216/Bricks/"
    // Alternative for USB-only debugging (`adb reverse tcp:80 tcp:80`):
    // const val BASE_URL = "http://127.0.0.1/Bricks/"
    // Previous Dev Tunnel URL (returned 404 when tunnel was inactive):
    // const val BASE_URL = "https://cpf2wgjz-80.inc1.devtunnels.ms/Bricks/"

    // Points directly to the project root. Subfolders like 'api/auth/' are added in ApiService.kt.
    private const val API_URL = BASE_URL

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    val apiService: ApiService by lazy {
        val gson = com.google.gson.GsonBuilder()
            .setLenient()
            .create()

        Retrofit.Builder()
            .baseUrl(API_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }
}

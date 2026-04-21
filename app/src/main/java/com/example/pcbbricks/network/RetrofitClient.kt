package com.example.pcbbricks.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // --- CONNECTION SETTINGS ---
    
    // 1. For Dev Tunnel (Recommended - Works over internet)
    const val BASE_URL = "https://cpf2wgjz-80.inc1.devtunnels.ms/Bricks/"

    // 2. For Physical Phone (Must be on same Wi-Fi and PC IP must match)
    // const val BASE_URL = "http://10.106.112.216/Bricks/"
    
    // 3. For Android Emulator:
    // const val BASE_URL = "http://10.0.2.2/Bricks/"

    // Removed "api/" because endpoints in ApiService already specify their subfolders (like auth/login.php)
    // If your files are directly inside the Bricks/ folder, this is correct.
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

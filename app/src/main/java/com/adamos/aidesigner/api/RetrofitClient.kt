package com.adamos.aidesigner.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(120, TimeUnit.SECONDS)
        .build()

    // Retrofit is kept here for any future standard API integrations
    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://api.pollinations.ai/") // Placeholder
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}

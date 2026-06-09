package com.example.waterreminder.data.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface WeatherApi {

    @GET("v3/weather/weatherInfo")
    suspend fun getWeather(
        @Query("key") key: String = "496395921faaaf01dc972b4944955ea1",
        @Query("city") city: String,
        @Query("extensions") extensions: String = "base"
    ): WeatherResponse

    @GET("v3/weather/weatherInfo")
    suspend fun getForecast(
        @Query("key") key: String = "496395921faaaf01dc972b4944955ea1",
        @Query("city") city: String,
        @Query("extensions") extensions: String = "all"
    ): ForecastResponse

    @GET("v3/config/district")
    suspend fun searchDistricts(
        @Query("key") key: String = "496395921faaaf01dc972b4944955ea1",
        @Query("keywords") keywords: String,
        @Query("subdistrict") subdistrict: Int = 0
    ): DistrictResponse

    companion object {
        private const val BASE_URL = "https://restapi.amap.com/"

        fun create(): WeatherApi {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

            val client = OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(WeatherApi::class.java)
        }
    }
}

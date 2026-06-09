package com.example.waterreminder.data.network

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    val status: String,
    val info: String,
    @SerializedName("lives") val lives: List<LiveWeather>?
)

data class LiveWeather(
    val province: String,
    val city: String,
    val adcode: String,
    val weather: String,
    val temperature: String,
    val humidity: String,
    @SerializedName("winddirection") val windDirection: String,
    @SerializedName("windpower") val windPower: String,
    @SerializedName("reporttime") val reportTime: String
)

// Forecast (extensions=all)
data class ForecastResponse(
    val status: String,
    val info: String,
    @SerializedName("forecasts") val forecasts: List<Forecast>?
)

data class Forecast(
    val city: String,
    val adcode: String,
    @SerializedName("casts") val casts: List<DayForecast>?
)

data class DayForecast(
    val date: String,
    @SerializedName("dayweather") val dayWeather: String,
    @SerializedName("nightweather") val nightWeather: String,
    @SerializedName("daytemp") val dayTemp: String,
    @SerializedName("nighttemp") val nightTemp: String,
    @SerializedName("daywind") val dayWind: String,
    @SerializedName("nightwind") val nightWind: String
)

// MiMo Chat API
data class ChatRequest(
    val model: String,
    val messages: List<ChatMessage>
)

data class ChatMessage(
    val role: String,
    val content: String
)

data class ChatResponse(
    val choices: List<ChatChoice>?
)

data class ChatChoice(
    val message: ChatMessage?
)

// District search
data class DistrictResponse(
    val status: String,
    val info: String,
    val districts: List<District>?
)

data class District(
    val name: String,
    val adcode: String,
    val citycode: String,
    val level: String
)

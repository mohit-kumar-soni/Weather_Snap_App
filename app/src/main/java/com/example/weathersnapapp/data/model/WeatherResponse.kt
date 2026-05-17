package com.example.weathersnapapp.data.model

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    @SerializedName("current") val current: Current? = null
)
data class Current(
    val temperature_2m: Double,
    val relative_humidity_2m: Int,
    val apparent_temperature: Double,
    val is_day: Int,
    val weather_code: Int,
    val surface_pressure: Double,
    val wind_speed_10m: Double
)

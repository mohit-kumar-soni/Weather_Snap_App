package com.example.weathersnapapp.data.remote

import com.example.weathersnapapp.data.model.CityResponse
import com.example.weathersnapapp.data.model.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApi {
    @GET("https://geocoding-api.open-meteo.com/v1/search")
    suspend fun searchCity(
        @Query("name") name: String,
        @Query("count") count: Int = 10
    ): CityResponse

    @GET("https://api.open-meteo.com/v1/forecast")
    suspend fun getWeatherData(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        // Detailed data for screenshots (Humidity, Pressure, Wind)
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,weather_code,surface_pressure,wind_speed_10m",
        @Query("timezone") timezone: String = "auto"
    ): WeatherResponse
}

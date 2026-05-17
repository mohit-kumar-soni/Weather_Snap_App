package com.example.weathersnapapp.data.model

import com.google.gson.annotations.SerializedName

data class CityResponse(
    @SerializedName("results") val results: List<City>? = null
)

data class City(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String? = null,
    val admin1: String? = null
)

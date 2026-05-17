package com.example.weathersnapapp.data.repository

import com.example.weathersnapapp.data.local.CityDao
import com.example.weathersnapapp.data.local.CityEntity
import com.example.weathersnapapp.data.local.ReportDao
import com.example.weathersnapapp.data.local.ReportEntity
import com.example.weathersnapapp.data.model.City
import com.example.weathersnapapp.data.model.WeatherResponse
import com.example.weathersnapapp.data.remote.WeatherApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepository @Inject constructor(
    private val api: WeatherApi,
    private val cityDao: CityDao,
    private val reportDao: ReportDao
) {
    val savedCities: Flow<List<City>> = cityDao.getAllCities().map { entities ->
        entities.map { it.toCity() }
    }

    val allReports: Flow<List<ReportEntity>> = reportDao.getAllReports()

    suspend fun searchCity(name: String): List<City> {
        return try {
            val response = api.searchCity(name)
            response.results ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getWeatherData(lat: Double, lon: Double): WeatherResponse? {
        return try {
            api.getWeatherData(lat, lon)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun saveCity(city: City) {
        cityDao.insertCity(city.toEntity())
    }

    suspend fun deleteCity(city: City) {
        cityDao.deleteCity(city.toEntity())
    }

    suspend fun saveReport(report: ReportEntity) {
        reportDao.insertReport(report)
    }

    suspend fun deleteReport(reportId: Int) {
        reportDao.deleteReport(reportId)
    }

    private fun CityEntity.toCity() = City(id, name, latitude, longitude, country, admin1)
    private fun City.toEntity() = CityEntity(id, name, latitude, longitude, country, admin1)
}

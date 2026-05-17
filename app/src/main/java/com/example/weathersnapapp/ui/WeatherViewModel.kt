package com.example.weathersnapapp.ui

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weathersnapapp.data.local.ReportEntity
import com.example.weathersnapapp.data.model.City
import com.example.weathersnapapp.data.model.WeatherResponse
import com.example.weathersnapapp.data.repository.WeatherRepository
import com.example.weathersnapapp.utils.ImageUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val repository: WeatherRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<City>>(emptyList())
    val searchResults = _searchResults.asStateFlow()

    private val _selectedCity = MutableStateFlow<City?>(null)
    val selectedCity = _selectedCity.asStateFlow()

    private val _weatherData = MutableStateFlow<WeatherResponse?>(null)
    val weatherData = _weatherData.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _capturedImageUri = MutableStateFlow<Uri?>(null)
    val capturedImageUri = _capturedImageUri.asStateFlow()

    val savedCities = repository.savedCities
    val savedReports = repository.allReports

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        if (query.length > 2) {
            viewModelScope.launch {
                _searchResults.value = repository.searchCity(query)
            }
        } else {
            _searchResults.value = emptyList()
        }
    }

    fun selectCity(city: City) {
        _selectedCity.value = city
        _searchResults.value = emptyList()
        _searchQuery.value = city.name
        fetchWeather(city.latitude, city.longitude)
    }

    fun clearSelection() {
        _selectedCity.value = null
        _weatherData.value = null
        _searchQuery.value = ""
        _capturedImageUri.value = null
    }

    private fun fetchWeather(lat: Double, lon: Double) {
        viewModelScope.launch {
            _isLoading.value = true
            _weatherData.value = repository.getWeatherData(lat, lon)
            _isLoading.value = false
        }
    }

    fun onImageCaptured(uri: Uri) {
        _capturedImageUri.value = uri
    }

    fun saveReport(
        context: Context,
        notes: String,
        onSuccess: () -> Unit
    ) {
        val city = _selectedCity.value
        val weather = _weatherData.value?.current
        val uri = _capturedImageUri.value

        if (city == null || weather == null || uri == null) {
            Toast.makeText(context, "Data missing: City, Weather or Photo", Toast.LENGTH_LONG).show()
            return
        }

        viewModelScope.launch {
            try {
                val originalFile = File(uri.path ?: "")
                val originalSize = if (originalFile.exists()) originalFile.length() else 0
                
                val compressedFile = ImageUtils.compressImage(context, uri)
                
                if (compressedFile != null) {
                    val report = ReportEntity(
                        cityName = city.name,
                        temperature = "${weather.temperature_2m.toInt()}°C",
                        condition = com.example.weathersnapapp.utils.WeatherMapper.getWeatherDescription(weather.weather_code),
                        humidity = "${weather.relative_humidity_2m}%",
                        windSpeed = "${weather.wind_speed_10m} m/s",
                        pressure = weather.surface_pressure.toInt().toString(),
                        imagePath = compressedFile.absolutePath,
                        originalSize = originalSize,
                        compressedSize = compressedFile.length(),
                        notes = notes
                    )
                    repository.saveReport(report)
                    _capturedImageUri.value = null // Clear for next report
                    Toast.makeText(context, "Report saved successfully!", Toast.LENGTH_SHORT).show()
                    onSuccess()
                } else {
                    Toast.makeText(context, "Image compression failed", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error saving report: ${e.message}", Toast.LENGTH_LONG).show()
                e.printStackTrace()
            }
        }
    }

    fun deleteReport(report: ReportEntity) {
        viewModelScope.launch {
            // Delete image file first
            val file = File(report.imagePath)
            if (file.exists()) {
                file.delete()
            }
            // Delete from DB
            repository.deleteReport(report.id)
        }
    }
}

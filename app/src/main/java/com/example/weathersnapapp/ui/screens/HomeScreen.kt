package com.example.weathersnapapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weathersnapapp.ui.WeatherViewModel
import com.example.weathersnapapp.ui.theme.*
import com.example.weathersnapapp.utils.WeatherMapper

@Composable
fun HomeScreen(
    viewModel: WeatherViewModel = hiltViewModel(),
    onNavigateToReports: () -> Unit,
    onNavigateToCreateReport: () -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()
    val weatherData by viewModel.weatherData.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        HeaderSection(title = "WeatherSnap",
            subtitle = "Live weather reports with camera evidence",
            buttonText = "Reports", onButtonClick = onNavigateToReports)

        Spacer(modifier = Modifier.height(16.dp))

        // Search Section
        SearchSection(
            query = searchQuery,
            onQueryChange = { viewModel.onSearchQueryChange(it) },
            onSearchClick = { /* Already handled by onQueryChange */ },
            results = searchResults,
            onCitySelect = { viewModel.selectCity(it) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Weather Info Card
        selectedCity?.let { city ->
            weatherData?.current?.let { weather ->
                WeatherInfoCard(
                    cityName = "${city.name}, ${city.country}",
                    temp = "${weather.temperature_2m.toInt()}°C",
                    condition = WeatherMapper.getWeatherDescription(weather.weather_code),
                    humidity = "${weather.relative_humidity_2m}%",
                    wind = "${weather.wind_speed_10m} m/s",
                    pressure = weather.surface_pressure.toInt().toString()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Readiness Indicator
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = CardBackground
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Report readiness", color = TextSecondary)
                        Text("Camera and Room DB enabled", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Create Report Button
                Button(
                    onClick = onNavigateToCreateReport,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentOrange)
                ) {
                    Text("Create Report", color = Color.Black, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun HeaderSection(title: String, subtitle: String, buttonText: String, onButtonClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.horizontalGradient(
                        listOf(LightOlive.copy(alpha = 0.8f),
                            AccentOrange.copy(alpha = 0.5f))
                    )
                )
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Text(subtitle, fontSize = 12.sp, color = Color.Black.copy(alpha = 0.7f))
                }
                Button(
                    onClick = onButtonClick,
                    colors = ButtonDefaults.buttonColors(containerColor = DarkGreen.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    Text(buttonText, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun SearchSection(query: String, onQueryChange: (String) -> Unit, onSearchClick: () -> Unit, results: List<com.example.weathersnapapp.data.model.City>, onCitySelect: (com.example.weathersnapapp.data.model.City) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CardBackground
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.weight(1f),
                    label = { Text("City") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentOrange,
                        unfocusedBorderColor = TextSecondary
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onSearchClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentOrange)
                ) {
                    Text("Search", color = Color.Black)
                }
            }
            Text("Enter more than 2 letters to start city suggestions.", fontSize = 12.sp,
                color = TextSecondary, modifier = Modifier.padding(top = 4.dp))
            
            if (results.isNotEmpty()) {
                LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                    items(results) { city ->
                        Text(
                            text = "${city.name}, ${city.country}",
                            modifier = Modifier.fillMaxWidth().clickable { onCitySelect(city) }.padding(vertical = 12.dp),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherInfoCard(cityName: String, temp: String, condition: String, humidity: String, wind: String, pressure: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CardBackground
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(cityName, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(condition, color = TextSecondary)
                }
                Text(temp, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = LightOlive)
            }
            Spacer(modifier = Modifier.height(20.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WeatherDetailBox("Humidity", humidity, Color(0xFF4CAF50), Modifier.weight(1f))
                WeatherDetailBox("Wind", wind, Color(0xFF2196F3), Modifier.weight(1f))
                WeatherDetailBox("Pressure", pressure, Color(0xFFFF9800), Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun WeatherDetailBox(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = Color.White.copy(alpha = 0.05f)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, fontSize = 10.sp, color = TextSecondary)
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = valueColor)
        }
    }
}

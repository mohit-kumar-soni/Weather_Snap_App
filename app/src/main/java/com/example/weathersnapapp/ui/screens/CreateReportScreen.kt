package com.example.weathersnapapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.weathersnapapp.ui.WeatherViewModel
import com.example.weathersnapapp.ui.theme.*
import com.example.weathersnapapp.utils.WeatherMapper

@Composable
fun CreateReportScreen(
    viewModel: WeatherViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onNavigateToCamera: () -> Unit
) {
    val context = LocalContext.current
    val capturedImageUri by viewModel.capturedImageUri.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()
    val weatherData by viewModel.weatherData.collectAsState()
    
    var notes by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        HeaderSection(title = "Create Report",
            subtitle = "Capture, compress, annotate",
            buttonText = "Back", onButtonClick = onBack)

        Spacer(modifier = Modifier.height(16.dp))

        // Weather Card (Static)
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
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Photo Preview Section
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = CardBackground
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (capturedImageUri != null) {
                        AsyncImage(
                            model = capturedImageUri,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text("Photo preview", color = TextSecondary)
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = onNavigateToCamera,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentOrange)
                ) {
                    Text("Capture Photo", color = Color.Black)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Field Notes Section
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = CardBackground
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Field Notes", fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    placeholder = { Text("Notes", color = TextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OliveGreen,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Save Button
        Button(
            onClick = {
                viewModel.saveReport(context, notes) {
                    onBack()
                }
            },
            enabled = capturedImageUri != null,
            modifier = Modifier.fillMaxWidth().height(56.dp).navigationBarsPadding(),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentOrange)
        ) {
            Text("Save Report", color = Color.Black)
        }
    }
}

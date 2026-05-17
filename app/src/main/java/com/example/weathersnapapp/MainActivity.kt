package com.example.weathersnapapp

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.weathersnapapp.ui.WeatherViewModel
import com.example.weathersnapapp.ui.screens.CameraScreen
import com.example.weathersnapapp.ui.screens.CreateReportScreen
import com.example.weathersnapapp.ui.screens.HomeScreen
import com.example.weathersnapapp.ui.screens.ReportsListScreen
import com.example.weathersnapapp.ui.theme.WeatherSnapAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.WHITE,
                Color.WHITE
            )
        )
        
        setContent {
            WeatherSnapAppTheme(darkTheme = true) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ComposeColor.White)
                ) {
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .background(ComposeColor.White)
                    )

                    Surface(
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        val navController = rememberNavController()
                        val viewModel: WeatherViewModel = hiltViewModel(this@MainActivity)
                        
                        NavHost(navController = navController, startDestination = "home") {
                            composable("home") { 
                                HomeScreen(
                                    viewModel = viewModel,
                                    onNavigateToReports = { navController.navigate("reports") },
                                    onNavigateToCreateReport = { navController.navigate("create_report") }
                                ) 
                            }
                            composable("reports") { 
                                ReportsListScreen(
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() }
                                ) 
                            }
                            composable("create_report") { 
                                CreateReportScreen(
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() },
                                    onNavigateToCamera = { navController.navigate("camera") }
                                ) 
                            }
                            composable("camera") {
                                CameraScreen(
                                    viewModel = viewModel,
                                    onImageCaptured = { navController.popBackStack() },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

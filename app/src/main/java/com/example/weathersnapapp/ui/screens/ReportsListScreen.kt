package com.example.weathersnapapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.weathersnapapp.data.local.ReportEntity
import com.example.weathersnapapp.ui.WeatherViewModel
import com.example.weathersnapapp.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ReportsListScreen(
    viewModel: WeatherViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val reports by viewModel.savedReports.collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .statusBarsPadding()
    ) {
        HeaderSection(
            title = "Saved Reports",
            subtitle = "${reports.size} report${if (reports.size != 1) "s" else ""} stored locally",
            buttonText = "Back",
            onButtonClick = onBack
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (reports.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No reports found", color = TextSecondary)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(reports) { report ->
                    ReportItem(
                        report = report,
                        onDelete = { viewModel.deleteReport(report) }
                    )
                }
            }
        }
    }
}

@Composable
fun ReportItem(report: ReportEntity,
               onDelete: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CardBackground
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Image Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                AsyncImage(
                    model = report.imagePath,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().background(Color.Black),
                    contentScale = ContentScale.Crop
                )

                // Delete Icon Button overlay
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
//                        .background(Color.Black.copy(alpha = 0f),
//                            RoundedCornerShape(8.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color.Red,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Info Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(report.cityName, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(report.condition, color = TextSecondary, fontSize = 14.sp)
                    val date = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(report.timestamp))
                    Text(date, color = TextSecondary, fontSize = 12.sp)
                }

                // Temp Badge
                Surface(
                    color = Color(0xFF4C4E00), // Olive variant for badge
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        report.temperature,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = OliveGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Compression Stats
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SizeBox("Original", formatSize(report.originalSize), Color(0xFF795548), Modifier.weight(1f))
                SizeBox("Compressed", formatSize(report.compressedSize), Color(0xFF388E3C), Modifier.weight(1f))
            }

            if (report.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = Color.White.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        report.notes,
                        modifier = Modifier.padding(8.dp),
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
fun SizeBox(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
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

fun formatSize(bytes: Long): String {
    return if (bytes < 1024 * 1024) {
        "${bytes / 1024} KB"
    } else {
        String.format("%.1f MB", bytes / (1024.0 * 1024.0))
    }
}

package com.example.weathersnapapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cityName: String,
    val temperature: String,
    val condition: String,
    val humidity: String,
    val windSpeed: String,
    val pressure: String,
    val imagePath: String, // Compressed image path
    val originalSize: Long,
    val compressedSize: Long,
    val notes: String,
    val timestamp: Long = System.currentTimeMillis()
)

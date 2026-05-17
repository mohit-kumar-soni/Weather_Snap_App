package com.example.weathersnapapp.di

import android.content.Context
import androidx.room.Room
import com.example.weathersnapapp.data.local.AppDatabase
import com.example.weathersnapapp.data.local.CityDao
import com.example.weathersnapapp.data.local.ReportDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "weather_snap_db"
        )
        .fallbackToDestructiveMigration() // Version change ke liye
        .build()
    }

    @Provides
    fun provideCityDao(database: AppDatabase): CityDao {
        return database.cityDao()
    }

    @Provides
    fun provideReportDao(database: AppDatabase): ReportDao {
        return database.reportDao()
    }
}

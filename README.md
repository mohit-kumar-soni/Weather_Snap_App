# WeatherSnapApp 🌦️📸

WeatherSnapApp is a modern Android application that allows users to fetch live weather data for any city and create detailed reports with **custom camera evidence**. This project demonstrates the implementation of a complete field-reporting workflow, focusing on performance, clean architecture, and modern Android development practices.

## 🚀 Features

- **Live Weather Search:** Search for any city globally using the Open-Meteo Geocoding API.
- **Real-time Data:** Fetches Temperature, Humidity, Wind Speed, and Pressure.
- **Custom In-App Camera:** Built with **CameraX** (LifecycleCameraController) for a seamless capture experience without leaving the app.
- **Image Optimization:** Automatic 80% JPEG compression on captured photos to save device storage while maintaining evidence quality.
- **Local Persistence:** Reports are stored locally using **Room Database**, including weather metadata, compressed image paths, and user notes.
- **Report Management:** View a history of all saved reports with compression stats (Original vs. Compressed size) and the ability to delete them.
- **Modern UI/UX:** Fully built with **Jetpack Compose**, featuring a dark theme, edge-to-edge display, and a clean white status bar.

## 🛠️ Tech Stack

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose
- **Architecture:** MVVM (Model-View-ViewModel) + Clean Architecture
- **Dependency Injection:** Hilt (Dagger-Hilt)
- **Networking:** Retrofit & GSON
- **API:** [Open-Meteo](https://open-meteo.com/) (No API Key required)
- **Database:** Room
- **Camera:** CameraX
- **Image Loading:** Coil
- **Concurrency:** Kotlin Coroutines & Flow

## 📋 How to Run

1. Clone the repository:
   ```bash
   git clone https://github.com/yourusername/WeatherSnapApp.git
   ```
2. Open the project in **Android Studio (Ladybug or newer)**.
3. Sync Gradle and build the project.
4. Run the app on a physical device (recommended for Camera functionality) or an emulator with camera support.

## 💡 Key Implementations

- **Shared ViewModel Scoping:** The `WeatherViewModel` is scoped to the `MainActivity` lifecycle to ensure data consistency (like the captured photo URI) across the navigation flow.
- **Efficient Image Storage:** Photos are saved to the internal cache and only the file path is stored in the Room DB to prevent database bloating.
- **Runtime Permissions:** Robust handling of Camera permissions within the Compose flow.


```

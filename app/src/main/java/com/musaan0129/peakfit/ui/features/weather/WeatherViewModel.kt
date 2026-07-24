package com.musaan0129.peakfit.ui.features.weather

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musaan0129.peakfit.ui.features.sensor.WeatherApiClient
import com.musaan0129.peakfit.ui.features.sensor.WeatherResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class WeatherUiState {
    object Idle : WeatherUiState()
    object Loading : WeatherUiState()
    data class Success(val data: WeatherResponse) : WeatherUiState()
    data class Error(val message: String) : WeatherUiState()
}

class WeatherViewModel : ViewModel() {
    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Idle)
    val weatherState = _weatherState.asStateFlow()

    fun fetchWeatherForLocation(lat: Double, lon: Double) {
        _weatherState.value = WeatherUiState.Loading

        viewModelScope.launch {
            try {
                val response = WeatherApiClient.service.getFullForecast(
                    latitude = lat,
                    longitude = lon
                )
                _weatherState.value = WeatherUiState.Success(response)
            } catch (e: Exception) {
                Log.e("WeatherViewModel", "Gagal mengambil cuaca: ${e.message}")
                _weatherState.value = WeatherUiState.Error("Gagal mengambil data cuaca. Periksa internet Anda.")
            }
        }
    }
}

// --- HELPER FUNCTIONS ---
fun getWeatherStatus(weatherCode: Int): String {
    return when (weatherCode) {
        0 -> "Cerah"
        1, 2, 3 -> "Berawan"
        45, 48 -> "Berkabut"
        51, 53, 55 -> "Gerimis"
        61, 63, 65 -> "Hujan"
        71, 73, 75 -> "Salju"
        80, 81, 82 -> "Hujan Deras"
        95, 96, 99 -> "Badai Petir"
        else -> "Tidak Diketahui"
    }
}

fun getWeatherEmoji(weatherCode: Int): String {
    return when (weatherCode) {
        0 -> "☀️"
        1, 2 -> "🌤️"
        3 -> "☁️"
        45, 48 -> "🌫️"
        51, 53, 55, 61, 63, 65 -> "🌧️"
        71, 73, 75 -> "❄️"
        80, 81, 82 -> "⛈️"
        95, 96, 99 -> "🌩️"
        else -> "❓"
    }
}
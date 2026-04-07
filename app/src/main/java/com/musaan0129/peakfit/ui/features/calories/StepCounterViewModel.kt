package com.musaan0129.peakfit.ui.features.calories

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// Ganti jadi AndroidViewModel agar bisa mengakses context/SharedPreferences
class StepCounterViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs: SharedPreferences = application.getSharedPreferences("steps_pref", Context.MODE_PRIVATE)

    private val _steps = MutableStateFlow(prefs.getInt("steps_today", 0))
    val steps = _steps.asStateFlow()

    private val _calories = MutableStateFlow(calculateCalories(_steps.value))
    val calories = _calories.asStateFlow()

    // Listener ini akan otomatis memperbarui UI saat Foreground Service menambah langkah
    private val prefListener = SharedPreferences.OnSharedPreferenceChangeListener { sharedPreferences, key ->
        if (key == "steps_today") {
            val currentSteps = sharedPreferences.getInt(key, 0)
            _steps.value = currentSteps
            _calories.value = calculateCalories(currentSteps)
        }
    }

    init {
        // Mulai pantau perubahan data dari Service
        prefs.registerOnSharedPreferenceChangeListener(prefListener)
    }

    private fun calculateCalories(steps: Int): Int {
        return (steps * 0.04).toInt() // 1 langkah = ~0.04 kalori terbakar
    }

    override fun onCleared() {
        super.onCleared()
        // Jangan lupa dilepas agar tidak memory leak
        prefs.unregisterOnSharedPreferenceChangeListener(prefListener)
    }
}
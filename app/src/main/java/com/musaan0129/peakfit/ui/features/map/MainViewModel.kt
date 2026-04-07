package com.musaan0129.peakfit.ui.features.map

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore
import com.musaan0129.peakfit.data.model.Mountain
import com.musaan0129.peakfit.data.model.Adventure
import com.musaan0129.peakfit.data.model.AdventureType
import com.musaan0129.peakfit.data.source.local.prepareMapFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.maplibre.android.geometry.LatLng // Gunakan LatLng bawaan MapLibre
import java.util.UUID

// KOREKSI 1 & 2: Tambahkan Idle, lon, dan pastikan strukturnya lengkap
sealed class MapUiState {
    object Idle : MapUiState()
    object Loading : MapUiState()
    data class Ready(
        val path: String,
        val lat: Double,
        val lon: Double, // <-- Ditambahkan
        val name: String
    ) : MapUiState()
    data class Error(val msg: String) : MapUiState()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private var startTime: Long = 0

    private var currentSelectedMountain: Mountain? = null

    private val _mountains = MutableStateFlow<List<Mountain>>(emptyList())
    val mountains = _mountains.asStateFlow()

    private val _mapUiState = MutableStateFlow<MapUiState>(MapUiState.Idle)
    val mapUiState = _mapUiState.asStateFlow()

    private val _isTracking = MutableStateFlow(false)
    val isTracking = _isTracking.asStateFlow()

    // KOREKSI 4: Ganti Coordinate menjadi LatLng
    private val _userPath = MutableStateFlow<List<LatLng>>(emptyList())
    val userPath = _userPath.asStateFlow()

    private val _currentLocation = MutableStateFlow<LatLng?>(null)
    val currentLocation = _currentLocation.asStateFlow()

    init {
        fetchMountainsFromFirebase()
    }

    fun fetchMountainsFromFirebase() {
        viewModelScope.launch {
            try {
                Firebase.firestore.collection("mountains")
                    .get()
                    .addOnSuccessListener { result ->
                        val mountainList = result.mapNotNull { document ->
                            document.toObject(Mountain::class.java).copy(id = document.id)
                        }
                        _mountains.value = mountainList
                        Log.d("MainViewModel", "Berhasil memuat ${mountainList.size} gunung.")
                    }
                    .addOnFailureListener { exception ->
                        Log.e("MainViewModel", "Gagal memuat gunung: ", exception)
                    }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error fetching data: ${e.message}")
            }
        }
    }

    fun selectAndLoadMountain(mountain: Mountain) {
        currentSelectedMountain = mountain

        viewModelScope.launch {
            _mapUiState.value = MapUiState.Loading

            val context = getApplication<Application>().applicationContext
            val assetName = mountain.assetFileName

            val path = prepareMapFile(context, assetName)

            if (path != null) {
                // KOREKSI 3: Pastikan semua parameter MapUiState.Ready terisi
                _mapUiState.value = MapUiState.Ready(
                    path = path,
                    lat = mountain.startLat,
                    lon = mountain.startLon,
                    name = mountain.name
                )
                Log.d("MainViewModel", "Peta siap di: $path")
            } else {
                _mapUiState.value = MapUiState.Error("File peta gagal disiapkan.")
            }
        }
    }


    fun startTracking() {
        _isTracking.value = true
        _userPath.value = emptyList()
        startTime = System.currentTimeMillis()
    }

    fun stopTracking() {
        val mountain = currentSelectedMountain ?: return

        val endTime = System.currentTimeMillis()
        val durationSeconds = (endTime - startTime) / 1000
        val distance = calculateTotalDistance(_userPath.value)
        val steps = (distance * 1.3).toInt()
        val calories = (durationSeconds / 60 * 7).toInt()

        val adventureData = Adventure(
            id = UUID.randomUUID().toString(),
            mountainName = mountain.name,
            mountainId = mountain.id,
            timestamp = startTime,
            durationSeconds = durationSeconds,
            steps = steps,
            distanceMeters = distance,
            caloriesBurned = calories,
            peakElevation = mountain.elevation,
            type = AdventureType.HIKING
        )

        saveActivityToFirebase(adventureData)
        _isTracking.value = false
    }

    private fun saveActivityToFirebase(data: Adventure) {
        val userId = Firebase.auth.currentUser?.uid ?: return
        val db = Firebase.firestore

        db.collection("users").document(userId).collection("activities").add(data)

        db.collection("users").document(userId).update(
            "totalDistance", FieldValue.increment(data.distanceMeters / 1000),
            "totalHikes", FieldValue.increment(1)
        )
    }

    // KOREKSI 4: Disesuaikan dengan LatLng MapLibre
    private fun calculateTotalDistance(path: List<LatLng>): Double {
        var total = 0.0
        for (i in 0 until path.size - 1) {
            val start = path[i]
            val end = path[i + 1]
            val results = FloatArray(1)
            android.location.Location.distanceBetween(
                start.latitude, start.longitude,
                end.latitude, end.longitude,
                results
            )
            total += results[0]
        }
        return total
    }

    // KOREKSI 4: Disesuaikan dengan LatLng MapLibre
    fun updateLocation(lat: Double, lon: Double) {
        val newCoord = LatLng(lat, lon)

        _currentLocation.value = newCoord

        if (_isTracking.value) {
            val currentList = _userPath.value.toMutableList()
            currentList.add(newCoord)
            _userPath.value = currentList
        }
    }
}
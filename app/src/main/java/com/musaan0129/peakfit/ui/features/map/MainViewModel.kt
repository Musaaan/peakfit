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
import com.musaan0129.peakfit.data.source.local.prepareMapFile
import com.musaan0129.peakfit.ui.features.sensor.HeartRateManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.maplibre.android.geometry.LatLng
import java.util.UUID

sealed class MapUiState {
    object Idle : MapUiState()
    object Loading : MapUiState()
    data class Ready(
        val path: String,
        val lat: Double,
        val lon: Double,
        val name: String
    ) : MapUiState()
    data class Error(val msg: String) : MapUiState()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private var startTime: Long = 0

    // Perbaikan StateFlow untuk mountain
    private val _currentSelectedMountain = MutableStateFlow<Mountain?>(null)
    val currentSelectedMountain: StateFlow<Mountain?> = _currentSelectedMountain.asStateFlow()

    private var activeAdventureId: String? = null

    private val _mountains = MutableStateFlow<List<Mountain>>(emptyList())
    val mountains = _mountains.asStateFlow()

    private val _mapUiState = MutableStateFlow<MapUiState>(MapUiState.Idle)
    val mapUiState = _mapUiState.asStateFlow()

    private val _isTracking = MutableStateFlow(false)
    val isTracking = _isTracking.asStateFlow()

    private val _userPath = MutableStateFlow<List<LatLng>>(emptyList())
    val userPath = _userPath.asStateFlow()

    private val _currentLocation = MutableStateFlow<LatLng?>(null)
    val currentLocation = _currentLocation.asStateFlow()
    private val _currentAltitude = MutableStateFlow<Double>(0.0)
    val currentAltitude = _currentAltitude.asStateFlow()

    private var activeRoutePoints: List<LatLng> = emptyList()

    private val _isOffRouteAlert = MutableStateFlow(false)
    val isOffRouteAlert = _isOffRouteAlert.asStateFlow()

    private val hrManager = HeartRateManager(application)

    val currentHeartRate = hrManager.heartRate
    val hrConnectionState = hrManager.connectionState

    private var hasDismissedOffRoute = false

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
        _currentSelectedMountain.value = mountain // Perbaikan pemanggilan value

        viewModelScope.launch {
            _mapUiState.value = MapUiState.Loading
            val context = getApplication<Application>().applicationContext
            val assetName = mountain.assetFileName
            val path = prepareMapFile(context, assetName)

            try {
                val geoJsonString = context.assets.open("${mountain.name}.geojson").bufferedReader().use { it.readText() }
                activeRoutePoints = extractRouteFromGeoJson(geoJsonString)
            } catch (e: Exception) {
                Log.e("MainViewModel", "File GeoJSON tidak ditemukan: ${e.message}")
            }

            if (path != null) {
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

    fun startTracking(adventureId: String? = null) {
        _isTracking.value = true
        _userPath.value = emptyList()
        startTime = System.currentTimeMillis()
        activeAdventureId = adventureId
    }

    fun stopTracking() {
        val mountain = currentSelectedMountain.value ?: return // Perbaikan pemanggilan value
        val userId = Firebase.auth.currentUser?.uid ?: return
        val db = Firebase.firestore

        val endTime = System.currentTimeMillis()
        val durationSeconds = (endTime - startTime) / 1000
        val distance = calculateTotalDistance(_userPath.value)
        val steps = (distance * 1.3).toInt()
        val calories = (durationSeconds / 60 * 7).toInt()

        val isNewAdventure = activeAdventureId == null
        val finalAdventureId = activeAdventureId ?: UUID.randomUUID().toString()

        val savedRoute = _userPath.value.map { latLng ->
            mapOf("lat" to latLng.latitude, "lon" to latLng.longitude)
        }

        val adventureUpdateData = mutableMapOf<String, Any>(
            "id" to finalAdventureId,
            "mountainName" to mountain.name,
            "mountainId" to mountain.id,
            "photoUrl" to mountain.coverImageUrl,
            "durationSeconds" to durationSeconds,
            "steps" to steps,
            "distanceMeters" to distance.toFloat(),
            "caloriesBurned" to calories,
            "peakElevation" to mountain.elevation,
            "isFinished" to true,
            "status" to "COMPLETED",
            "routePoints" to savedRoute
        )

        if (isNewAdventure) {
            adventureUpdateData["timestamp"] = startTime
            adventureUpdateData["type"] = "TEKTOK"
            adventureUpdateData["elevationGain"] = 0.0
            adventureUpdateData["currentAltitude"] = 0.0
        }

        db.collection("users").document(userId)
            .collection("activities").document(finalAdventureId)
            .set(adventureUpdateData, com.google.firebase.firestore.SetOptions.merge())
            .addOnSuccessListener {
                Log.d("MainViewModel", "Pendakian berhasil di-update dengan status COMPLETED")
            }

        db.collection("users").document(userId).update(
            "totalDistance", FieldValue.increment(distance / 1000.0),
            "totalHikes", FieldValue.increment(1)
        )

        _isTracking.value = false
        activeAdventureId = null
    }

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

    fun updateLocation(lat: Double, lon: Double, altitude: Double = 0.0) {
        val newCoord = LatLng(lat, lon)
        _currentLocation.value = newCoord

        if (_isTracking.value) {

            _currentAltitude.value = altitude

            val currentList = _userPath.value.toMutableList()
            currentList.add(newCoord)
            _userPath.value = currentList

            checkOffRoute(lat, lon)
        }
    }

    private fun checkOffRoute(userLat: Double, userLon: Double) {
        if (activeRoutePoints.isEmpty()) return

        var minDistance = Float.MAX_VALUE
        val results = FloatArray(1)

        // Cari jarak terdekat dari lokasi user ke titik mana pun di jalur GeoJSON
        for (point in activeRoutePoints) {
            android.location.Location.distanceBetween(
                userLat, userLon,
                point.latitude, point.longitude,
                results
            )
            if (results[0] < minDistance) {
                minDistance = results[0]
            }
        }

        // Batas toleransi 100 meter
        if (minDistance > 100f) {
            if (!hasDismissedOffRoute) {
                _isOffRouteAlert.value = true // Picu getaran & dialog
            }
        } else {
            // Jika user kembali ke jalur (jarak < 100m), reset status agar bisa bunyi lagi nanti
            hasDismissedOffRoute = false
            _isOffRouteAlert.value = false
        }
    }

    fun dismissOffRouteAlert() {
        _isOffRouteAlert.value = false
        hasDismissedOffRoute = true
    }

    fun connectHeartRateSensor() {
        hrManager.startScan()
    }

    override fun onCleared() {
        super.onCleared()
        hrManager.disconnect()
    }

    private fun extractRouteFromGeoJson(geoJsonString: String): List<LatLng> {
        val routeCoords = mutableListOf<LatLng>()
        try {
            val featureCollection = org.maplibre.geojson.FeatureCollection.fromJson(geoJsonString)
            featureCollection.features()?.forEach { feature ->
                if (feature.getStringProperty("type") == "rute") {
                    val geometry = feature.geometry()
                    if (geometry is org.maplibre.geojson.LineString) {
                        geometry.coordinates().forEach { point ->
                            routeCoords.add(LatLng(point.latitude(), point.longitude()))
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("MainViewModel", "Gagal parsing GeoJSON: ${e.message}")
        }
        return routeCoords
    }
}
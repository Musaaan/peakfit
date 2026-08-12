package com.musaan0129.peakfit.ui.features.map

import android.app.Application
import android.content.Context
import android.location.Location
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.SetOptions
import com.musaan0129.peakfit.data.model.Mountain
import com.musaan0129.peakfit.data.model.MountainDetail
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

    // --- TAMBAHAN UNTUK KALORI & TELEMETRI ---
    internal var totalElevationGain: Double = 0.0
    private var previousAltitudeForGain: Double? = null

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

    private val _currentAltitude = MutableStateFlow(0.0)
    val currentAltitude = _currentAltitude.asStateFlow()

    internal var activeRoutePoints: List<LatLng> = emptyList()

    private val _isOffRouteAlert = MutableStateFlow(false)
    val isOffRouteAlert = _isOffRouteAlert.asStateFlow()

    private val hrManager = HeartRateManager(application)
    val currentHeartRate = hrManager.heartRate
    val hrConnectionState = hrManager.connectionState

    private var hasDismissedOffRoute = false

    private val _isNavigationActive = MutableStateFlow(false)
    val isNavigationActive = _isNavigationActive.asStateFlow()

    private val _nextDestinationName = MutableStateFlow("")
    val nextDestinationName = _nextDestinationName.asStateFlow()

    private val _remainingDistance = MutableStateFlow(0.0)
    val remainingDistance = _remainingDistance.asStateFlow()

    private val _navigationBearing = MutableStateFlow(0f)
    val navigationBearing = _navigationBearing.asStateFlow()

    private val _autoStopTrigger = MutableStateFlow(false)
    val autoStopTrigger = _autoStopTrigger.asStateFlow()

    private var maxAltitudeReached = 0.0

    private var targetRouteIndex: Int = -1

    init {
        fetchMountainsFromFirebase()

        viewModelScope.launch {
            com.musaan0129.peakfit.service.LocationFlow.locationFlow.collect { location ->
                if (_isTracking.value) {
                    updateLocation(location.latitude, location.longitude, location.altitude)
                }
            }
        }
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
                    }
                    .addOnFailureListener { exception ->
                        Log.e("MainViewModel", "Gagal memuat gunung: ", exception)
                    }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error fetching data: ${e.message}")
            }
        }
    }

    fun selectAndLoadMountain(mountain: Mountain, selectedGeoJsonFile: String? = null) {
        _currentSelectedMountain.value = mountain

        viewModelScope.launch {
            _mapUiState.value = MapUiState.Loading
            val appContext = getApplication<Application>().applicationContext
            val assetName = mountain.assetFileName
            val path = prepareMapFile(appContext, assetName)

            val geoJsonFileName = if (!selectedGeoJsonFile.isNullOrEmpty()) {
                if (selectedGeoJsonFile.endsWith(".geojson")) selectedGeoJsonFile else "$selectedGeoJsonFile.geojson"
            } else {
                "${mountain.name}.geojson"
            }

            try {
                val geoJsonString = appContext.assets.open(geoJsonFileName).bufferedReader().use { it.readText() }
                activeRoutePoints = extractRouteFromGeoJson(geoJsonString)
                Log.d("MainViewModel", "Berhasil memuat GeoJSON rute: $geoJsonFileName")
            } catch (e: Exception) {
                Log.e("MainViewModel", "File GeoJSON ($geoJsonFileName) tidak ditemukan: ${e.message}")
            }

            if (path != null) {
                _mapUiState.value = MapUiState.Ready(path, mountain.startLat, mountain.startLon, mountain.name)
            } else {
                _mapUiState.value = MapUiState.Error("File peta gagal disiapkan.")
            }
        }
    }

    fun startNavigationTo(detail: MountainDetail) {
        _nextDestinationName.value = detail.name
        _isNavigationActive.value = true
        targetRouteIndex = findNearestRouteIndex(detail.latitude, detail.longitude)
        _currentLocation.value?.let { loc -> updateNavigationMetrics(loc.latitude, loc.longitude) }
    }

    fun stopNavigation() {
        _isNavigationActive.value = false
        targetRouteIndex = -1
        _remainingDistance.value = 0.0
    }

    fun startTracking(adventureId: String? = null) {
        _isTracking.value = true
        _userPath.value = emptyList()
        startTime = System.currentTimeMillis()
        activeAdventureId = adventureId

        // Reset metrik untuk pendakian baru
        totalElevationGain = 0.0
        previousAltitudeForGain = null

        val userId = Firebase.auth.currentUser?.uid
        if (userId != null && adventureId != null) {
            Firebase.firestore.collection("users").document(userId)
                .collection("activities").document(adventureId)
                .update("status", "ACTIVE")
        }

        val intent = android.content.Intent(getApplication(), com.musaan0129.peakfit.service.TrackingService::class.java).apply {
            action = com.musaan0129.peakfit.service.TrackingService.ACTION_START
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            getApplication<Application>().startForegroundService(intent)
        } else {
            getApplication<Application>().startService(intent)
        }
    }

    // --- FUNGSI PERHITUNGAN KALORI ACSM ---
    internal fun calculateCaloriesBurned(
        distanceMeters: Double,
        durationSeconds: Long,
        elevationGain: Double,
        beratBadan: Double,
        bebanTas: Double,
        steps: Int
    ): Int {
        if (durationSeconds <= 0 || beratBadan <= 0) return 0

        val totalWeight = beratBadan + bebanTas
        val durationMinutes = durationSeconds / 60.0
        val estimatedStepDistance = steps * 0.6
        val effectiveDistance = if (distanceMeters < estimatedStepDistance * 0.5) estimatedStepDistance else distanceMeters

        val speedMperMin = effectiveDistance / durationMinutes
        val grade = if (effectiveDistance > 0 && elevationGain > 0) {
            (elevationGain / effectiveDistance).coerceAtMost(0.40)
        } else 0.0

        val vo2 = (0.1 * speedMperMin) + (1.8 * speedMperMin * grade) + 3.5
        val kcalPerMin = (vo2 * totalWeight) / 200.0

        return (kcalPerMin * durationMinutes).toInt()
    }

    // --- TAMBAHAN PARAMETER BERAT & BEBAN DI FUNGSI STOP ---
    fun stopTracking(beratBadan: Double, bebanTas: Double) {
        val userId = Firebase.auth.currentUser?.uid ?: return
        val db = Firebase.firestore

        val mountain = currentSelectedMountain.value
        val mountainName = mountain?.name ?: "Pendakian Bebas"
        val mountainId = mountain?.id ?: "unknown"
        val peakElevation = mountain?.elevation ?: 0
        val photoUrl = mountain?.coverImageUrl ?: ""

        val endTime = System.currentTimeMillis()
        val durationSeconds = (endTime - startTime) / 1000
        val distance = calculateTotalDistance(_userPath.value)
        val steps = (distance * 1.3).toInt()

        // PANGGIL ACSM KALKULATOR
        val calories = calculateCaloriesBurned(
            distanceMeters = distance,
            durationSeconds = durationSeconds,
            elevationGain = totalElevationGain,
            beratBadan = beratBadan,
            bebanTas = bebanTas,
            steps = steps
        )

        val isNewAdventure = activeAdventureId == null
        val finalAdventureId = activeAdventureId ?: UUID.randomUUID().toString()

        val savedRoute = _userPath.value.map { mapOf("lat" to it.latitude, "lon" to it.longitude) }

        val adventureUpdateData = mutableMapOf(
            "id" to finalAdventureId,
            "mountainName" to mountainName,
            "mountainId" to mountainId,
            "photoUrl" to photoUrl,
            "durationSeconds" to durationSeconds,
            "steps" to steps,
            "distanceMeters" to distance.toFloat(),
            "caloriesBurned" to calories,
            "elevationGain" to totalElevationGain,
            "highestAltitudeReached" to maxAltitudeReached,
            "peakElevation" to peakElevation,
            "isFinished" to true,
            "status" to "COMPLETED",
            "routePoints" to savedRoute
        )

        if (isNewAdventure) {
            adventureUpdateData["timestamp"] = startTime
            adventureUpdateData["type"] = "TEKTOK"
            adventureUpdateData["currentAltitude"] = 0.0
        }

        db.collection("users").document(userId)
            .collection("activities").document(finalAdventureId)
            .set(adventureUpdateData, SetOptions.merge())

        db.collection("users").document(userId).update(
            "totalDistance", FieldValue.increment(distance / 1000.0),
            "totalHikes", FieldValue.increment(1)
        )

        _isTracking.value = false
        activeAdventureId = null
        val intent = android.content.Intent(getApplication(), com.musaan0129.peakfit.service.TrackingService::class.java).apply {
            action = com.musaan0129.peakfit.service.TrackingService.ACTION_STOP
        }
        getApplication<Application>().startService(intent)
        stopNavigation()
        maxAltitudeReached = 0.0
        _autoStopTrigger.value = false
        _isTracking.value = false
    }

    fun updateLocation(lat: Double, lon: Double, altitude: Double = 0.0) {
        val newCoord = LatLng(lat, lon)
        _currentLocation.value = newCoord

        if (_isTracking.value) {
            _currentAltitude.value = altitude
            val currentList = _userPath.value.toMutableList()
            currentList.add(newCoord)
            _userPath.value = currentList

            if (altitude > maxAltitudeReached) {
                maxAltitudeReached = altitude
            }

            if (previousAltitudeForGain != null) {
                val diff = altitude - previousAltitudeForGain!!
                if (diff > 0) totalElevationGain += diff
            }
            previousAltitudeForGain = altitude

            checkOffRoute(lat, lon)

            if (activeRoutePoints.isNotEmpty()) {

                val puncak = activeRoutePoints.last()
                val totalDist = calculateTotalDistance(_userPath.value)

                if (totalDist > 500) {
                    val results = FloatArray(1)
                    Location.distanceBetween(lat, lon, puncak.latitude, puncak.longitude, results)
                    if (results[0] < 10f && !_autoStopTrigger.value) {
                        Log.d("MainViewModel", "Pengguna mencapai puncak! Memicu Auto-Stop.")
                        _autoStopTrigger.value = true
                    }
                }
            }
        }

        if (_isNavigationActive.value && targetRouteIndex != -1) {
            updateNavigationMetrics(lat, lon)
        }
    }

    private fun updateNavigationMetrics(lat: Double, lon: Double) {
        val currentLocationLoc = Location("").apply { latitude = lat; longitude = lon }
        val routePairs = activeRoutePoints.map { Pair(it.latitude, it.longitude) }
        val distance = calculateRemainingRouteDistance(currentLocationLoc, routePairs, targetRouteIndex)
        _remainingDistance.value = distance

        val nearestIndex = findNearestRouteIndex(lat, lon)
        if (nearestIndex < activeRoutePoints.size - 1) {
            val nextPoint = activeRoutePoints[nearestIndex + 1]
            val nextLocation = Location("").apply { latitude = nextPoint.latitude; longitude = nextPoint.longitude }
            _navigationBearing.value = currentLocationLoc.bearingTo(nextLocation)
        }

        if (distance in 0.1..15.0) stopNavigation()
    }

    private fun findNearestRouteIndex(lat: Double, lon: Double): Int {
        if (activeRoutePoints.isEmpty()) return -1
        var minDistance = Float.MAX_VALUE
        var index = 0
        val results = FloatArray(1)

        for (i in activeRoutePoints.indices) {
            Location.distanceBetween(lat, lon, activeRoutePoints[i].latitude, activeRoutePoints[i].longitude, results)
            if (results[0] < minDistance) {
                minDistance = results[0]
                index = i
            }
        }
        return index
    }

    fun calculateTotalDistance(path: List<LatLng>): Double {
        var total = 0.0
        for (i in 0 until path.size - 1) {
            val start = path[i]
            val end = path[i + 1]
            val results = FloatArray(1)
            Location.distanceBetween(start.latitude, start.longitude, end.latitude, end.longitude, results)
            total += results[0]
        }
        return total
    }

    private fun checkOffRoute(userLat: Double, userLon: Double) {
        if (activeRoutePoints.isEmpty()) return
        var minDistance = Float.MAX_VALUE
        val results = FloatArray(1)

        for (point in activeRoutePoints) {
            Location.distanceBetween(userLat, userLon, point.latitude, point.longitude, results)
            if (results[0] < minDistance) minDistance = results[0]
        }

        if (minDistance > 100f) {
            if (!hasDismissedOffRoute) _isOffRouteAlert.value = true
        } else {
            hasDismissedOffRoute = false
            _isOffRouteAlert.value = false
        }
    }

    fun dismissOffRouteAlert() {
        _isOffRouteAlert.value = false
        hasDismissedOffRoute = true
    }

    fun connectHeartRateSensor() = hrManager.startScan()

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
                        geometry.coordinates().forEach { point -> routeCoords.add(LatLng(point.latitude(), point.longitude())) }
                    }
                }
            }
        } catch (e: Exception) { Log.e("MainViewModel", "Gagal parsing GeoJSON: ${e.message}") }
        return routeCoords
    }

    private fun calculateRemainingRouteDistance(currentLocation: Location, routeCoordinates: List<Pair<Double, Double>>, targetPosIndex: Int): Double {
        if (routeCoordinates.isEmpty() || targetPosIndex >= routeCoordinates.size || targetPosIndex == -1) return 0.0
        var nearestNodeIndex = 0
        var minDistance = Float.MAX_VALUE
        for (i in routeCoordinates.indices) {
            val nodeLocation = Location("").apply { latitude = routeCoordinates[i].first; longitude = routeCoordinates[i].second }
            val distance = currentLocation.distanceTo(nodeLocation)
            if (distance < minDistance) { minDistance = distance; nearestNodeIndex = i }
        }
        if (nearestNodeIndex >= targetPosIndex) return 0.0
        var remainingDistance = 0.0
        val nearestNodeLocation = Location("").apply { latitude = routeCoordinates[nearestNodeIndex].first; longitude = routeCoordinates[nearestNodeIndex].second }
        remainingDistance += currentLocation.distanceTo(nearestNodeLocation)
        for (i in nearestNodeIndex until targetPosIndex) {
            val nodeA = Location("").apply { latitude = routeCoordinates[i].first; longitude = routeCoordinates[i].second }
            val nodeB = Location("").apply { latitude = routeCoordinates[i + 1].first; longitude = routeCoordinates[i + 1].second }
            remainingDistance += nodeA.distanceTo(nodeB)
        }
        return remainingDistance
    }

    internal fun enableTrackingForTest() {
        _isTracking.value = true
        _userPath.value = emptyList()
        totalElevationGain = 0.0
        previousAltitudeForGain = null
    }
}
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
    private var currentSelectedMountain: Mountain? = null

    // Untuk menyimpan ID rencana pendakian aktif yang dilempar dari beranda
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

    // KOREKSI UTAMA 1: Fungsi startTracking menerima parameter adventureId dari Rencana
    fun startTracking(adventureId: String? = null) {
        _isTracking.value = true
        _userPath.value = emptyList()
        startTime = System.currentTimeMillis()
        activeAdventureId = adventureId // Simpan ID rencana jika dilanjutkan dari Home
    }

    // KOREKSI UTAMA 2: Mengubah logic stop menjadi meng-update dokumen rencana yang ada
    fun stopTracking() {
        val mountain = currentSelectedMountain ?: return
        val userId = Firebase.auth.currentUser?.uid ?: return
        val db = Firebase.firestore

        val endTime = System.currentTimeMillis()
        val durationSeconds = (endTime - startTime) / 1000
        val distance = calculateTotalDistance(_userPath.value)
        val steps = (distance * 1.3).toInt()
        val calories = (durationSeconds / 60 * 7).toInt()

        val isNewAdventure = activeAdventureId == null
        val finalAdventureId = activeAdventureId ?: UUID.randomUUID().toString()

        // Gunakan mutableMapOf agar bisa ditambah jika ini pendakian mendadak
        val adventureUpdateData = mutableMapOf<String, Any>(
            "id" to finalAdventureId,
            "mountainName" to mountain.name,
            "mountainId" to mountain.id,
            "durationSeconds" to durationSeconds,
            "steps" to steps,
            "distanceMeters" to distance.toFloat(), // Float/Double
            "caloriesBurned" to calories,
            "peakElevation" to mountain.elevation,
            "isFinished" to true,
            "status" to "COMPLETED"
        )

        // JIKA PENDAKIAN MENDADAK (Langsung dari Equipment tanpa Rencana),
        // lengkapi struktur data agar sama dengan dokumen Rencana
        if (isNewAdventure) {
            adventureUpdateData["timestamp"] = startTime
            adventureUpdateData["type"] = "TEKTOK" // Nilai default
            adventureUpdateData["elevationGain"] = 0.0
            adventureUpdateData["currentAltitude"] = 0.0
        }

        // Simpan atau Perbarui Dokumen di sub-collection user -> activities
        db.collection("users").document(userId)
            .collection("activities").document(finalAdventureId)
            .set(adventureUpdateData, com.google.firebase.firestore.SetOptions.merge()) // Gunakan merge agar aman
            .addOnSuccessListener {
                Log.d("MainViewModel", "Pendakian berhasil di-update dengan status COMPLETED")
            }

        // Akumulasi statistik profil user
        db.collection("users").document(userId).update(
            "totalDistance", FieldValue.increment(distance / 1000.0),
            "totalHikes", FieldValue.increment(1)
        )

        _isTracking.value = false
        activeAdventureId = null // Reset ID setelah selesai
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
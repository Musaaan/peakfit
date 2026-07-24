package com.musaan0129.peakfit.ui.features.gohike

import android.location.Location
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.android.gms.location.LocationCallback
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.musaan0129.peakfit.data.model.Adventure
import com.musaan0129.peakfit.data.model.EquipmentItem
import com.musaan0129.peakfit.data.source.dummy.campingEquipmentList
import com.musaan0129.peakfit.data.source.dummy.tektokEquipmentList
import com.musaan0129.peakfit.util.LocationUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Data class baru untuk menampung seluruh ringkasan statistik
data class RingkasanStats(
    val distanceMeters: Double = 0.0,
    val durationSeconds: Long = 0L,
    val caloriesBurned: Int = 0,
    val steps: Int = 0
)

class AdventureViewModel : ViewModel() {

    private val _plannedAdventures = MutableStateFlow<List<Adventure>>(emptyList())
    val plannedAdventures = _plannedAdventures.asStateFlow()

    var isTracking by mutableStateOf(false)
        private set

    var currentAltitude by mutableStateOf("0 mdpl")
        private set

    var currentElevationGain by mutableDoubleStateOf(0.0)
        private set

    private var previousAltitude: Double? = null
    private var currentAdventureId: String? = null

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private var locationCallback: LocationCallback? = null
    private var locationUtils: LocationUtils? = null

    // State flow baru menggunakan data class RingkasanStats
    private val _totalStats = MutableStateFlow(RingkasanStats())
    val totalStats: StateFlow<RingkasanStats> = _totalStats.asStateFlow()

    init {
        fetchPlannedAdventures()
        fetchTotalRingkasanStatistik() // Memuat total statistik saat ViewModel dibuat
    }

    private fun fetchTotalRingkasanStatistik() {
        val userId = auth.currentUser?.uid ?: return

        // Kita listen ke perubahan collection activities untuk mengkalkulasi ulang
        db.collection("users").document(userId).collection("activities")
            .whereEqualTo("status", "COMPLETED")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }

                var totalDist = 0.0
                var totalDur = 0L
                var totalCal = 0
                var totalSteps = 0

                snapshot?.documents?.forEach { doc ->
                    totalDist += doc.getDouble("distanceMeters") ?: 0.0
                    totalDur += doc.getLong("durationSeconds") ?: 0L
                    totalCal += doc.getLong("caloriesBurned")?.toInt() ?: 0
                    totalSteps += doc.getLong("steps")?.toInt() ?: 0
                }

                _totalStats.value = RingkasanStats(totalDist, totalDur, totalCal, totalSteps)
            }
    }

    private fun fetchPlannedAdventures() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId).collection("activities")
            .whereEqualTo("status", "PLANNED")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                val plans = snapshot?.mapNotNull { it.toObject(Adventure::class.java) } ?: emptyList()
                _plannedAdventures.value = plans.sortedBy { it.timestamp }
            }
    }

    fun startAdventure(
        utils: LocationUtils,
        mountainId: String = "unknown",
        mountainName: String = "Pendakian Bebas"
    ) {
        this.locationUtils = utils
        isTracking = true
        currentElevationGain = 0.0
        previousAltitude = null

        val newId = java.util.UUID.randomUUID().toString()
        currentAdventureId = newId

        val adventureType = if (isCampingMode) "CAMPING" else "TEKTOK"
        val userId = auth.currentUser?.uid
        if (userId != null) {
            val initialData = hashMapOf(
                "id" to newId,
                "mountainId" to mountainId,
                "mountainName" to mountainName,
                "type" to adventureType,
                "timestamp" to System.currentTimeMillis(),
                "elevationGain" to 0.0,
                "currentAltitude" to 0.0,
                "distanceMeters" to 0,
                "caloriesBurned" to 0,
                "durationSeconds" to 0,
                "steps" to 0,
                "isFinished" to false,
                "status" to "ACTIVE" // Status diubah agar berbeda dengan PLANNED/COMPLETED
            )

            db.collection("users").document(userId)
                .collection("activities").document(newId)
                .set(initialData)
        }

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: com.google.android.gms.location.LocationResult) {
                super.onLocationResult(result)
                result.lastLocation?.let { processLocationUpdate(it) }
            }
        }
        utils.requestLocationUpdates(locationCallback!!)
    }

    private fun processLocationUpdate(location: Location) {
        val alt = location.altitude
        if (previousAltitude != null) {
            val diff = alt - previousAltitude!!
            if (diff > 0) {
                currentElevationGain += diff
            }
        }
        previousAltitude = alt
        currentAltitude = "${String.format("%.1f", alt)} mdpl"
        updateFirestore(currentElevationGain, alt, location.latitude, location.longitude)
    }

    private fun updateFirestore(gain: Double, currentAlt: Double, lat: Double, lng: Double) {
        val userId = auth.currentUser?.uid ?: return
        val activityId = currentAdventureId ?: return

        val updates = mapOf(
            "elevationGain" to gain,
            "currentAltitude" to currentAlt,
            "lastLatitude" to lat,
            "lastLongitude" to lng,
            "lastUpdated" to System.currentTimeMillis()
        )

        db.collection("users").document(userId)
            .collection("activities").document(activityId)
            .update(updates)
            .addOnFailureListener { e ->
                e.printStackTrace()
            }
    }

    fun stopAdventure() {
        isTracking = false
        locationCallback?.let { callback ->
            locationUtils?.removeLocationUpdates(callback)
        }
        val userId = auth.currentUser?.uid
        val activityId = currentAdventureId
        if(userId != null && activityId != null) {
            db.collection("users").document(userId)
                .collection("activities").document(activityId)
                .update(
                    "isFinished", true,
                    "status", "COMPLETED" // Update status agar dihitung di total ringkasan
                )
        }
    }

    private val _currentEquipment = mutableStateListOf<EquipmentItem>()
    val currentEquipment: List<EquipmentItem> get() = _currentEquipment
    var isCampingMode by mutableStateOf(true)
        private set

    fun loadEquipmentForMountain() {
        setTripMode(true)
    }

    fun setTripMode(isCamping: Boolean) {
        isCampingMode = isCamping
        _currentEquipment.clear()
        val sourceList = if (isCamping) campingEquipmentList else tektokEquipmentList
        sourceList.forEach { item ->
            _currentEquipment.add(item.copy(isChecked = false))
        }
    }

    fun toggleEquipmentCheck(itemId: String, isChecked: Boolean) {
        val index = _currentEquipment.indexOfFirst { it.id == itemId }
        if (index != -1) {
            _currentEquipment[index] = _currentEquipment[index].copy(isChecked = isChecked)
        }
    }

    fun validateEquipment(): Boolean {
        return if (isCampingMode) {
            _currentEquipment.filter { it.isEssential }.all { it.isChecked }
        } else {
            _currentEquipment.filter { it.isEssential }.all { it.isChecked }
        }
    }

    fun savePlannedAdventure(
        mountainId: String,
        mountainName: String,
        plannedDateMillis: Long,
        onComplete: () -> Unit
    ) {
        val newId = java.util.UUID.randomUUID().toString()
        val userId = auth.currentUser?.uid ?: return
        val adventureType = if (isCampingMode) "CAMPING" else "TEKTOK"

        val plannedData = hashMapOf(
            "id" to newId,
            "mountainId" to mountainId,
            "mountainName" to mountainName,
            "type" to adventureType,
            "timestamp" to plannedDateMillis,
            "elevationGain" to 0.0,
            "currentAltitude" to 0.0,
            "distanceMeters" to 0,
            "caloriesBurned" to 0,
            "durationSeconds" to 0,
            "steps" to 0,
            "isFinished" to false,
            "status" to "PLANNED"
        )

        db.collection("users").document(userId)
            .collection("activities").document(newId)
            .set(plannedData)
            .addOnSuccessListener {
                onComplete()
            }
    }
}
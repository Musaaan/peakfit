package com.musaan0129.peakfit.ui.features.gohike

import android.location.Location
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.android.gms.location.LocationCallback
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.musaan0129.peakfit.data.model.Adventure
import com.musaan0129.peakfit.data.model.EquipmentItem
import com.musaan0129.peakfit.data.source.dummy.campingEquipmentList
import com.musaan0129.peakfit.data.source.dummy.tektokEquipmentList
import com.musaan0129.peakfit.util.LocationUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

// =================================================================
// 1. DATA CLASS STATISTIK PENCAPAIAN
// =================================================================
data class RingkasanStats(
    val distanceMeters: Double = 0.0,
    val durationSeconds: Long = 0L,
    val caloriesBurned: Int = 0,
    val steps: Int = 0,
    val totalHikes: Int = 0,
    val completedRoutes: List<String> = emptyList(),
    val totalPlans: Int = 0
)

class AdventureViewModel : ViewModel() {

    private val _plannedAdventures = MutableStateFlow<List<Adventure>>(emptyList())
    val plannedAdventures = _plannedAdventures.asStateFlow()

    var isTracking by mutableStateOf(false)
        private set

    // --- STATE TELEMETRI UNTUK UI ---
    var currentAltitude by mutableStateOf("0 mdpl")
        private set
    var currentElevationGain by mutableDoubleStateOf(0.0)
        private set
    var currentDistance by mutableDoubleStateOf(0.0)
        private set
    var currentDuration by mutableLongStateOf(0L)
        private set
    var currentSteps by mutableIntStateOf(0)
        private set
    var currentCalories by mutableIntStateOf(0)
        private set

    private var previousAltitude: Double? = null
    private var currentAdventureId: String? = null

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private var locationCallback: LocationCallback? = null
    private var locationUtils: LocationUtils? = null

    private val _totalStats = MutableStateFlow(RingkasanStats())
    val totalStats: StateFlow<RingkasanStats> = _totalStats.asStateFlow()

    private val _currentEquipment = mutableStateListOf<EquipmentItem>()
    val currentEquipment: List<EquipmentItem> get() = _currentEquipment

    var isCampingMode by mutableStateOf(true)
        private set

    init {
        fetchPlannedAdventures()
        fetchTotalRingkasanStatistik()
    }

    // =================================================================
    // 2. SISTEM PERHITUNGAN KALORI ACSM
    // =================================================================
    private fun calculateCaloriesBurned(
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

        // Safeguard: Jika sinyal GPS hilang, gunakan langkah sebagai estimasi
        val estimatedStepDistance = steps * 0.6
        val effectiveDistance = if (distanceMeters < estimatedStepDistance * 0.5) {
            estimatedStepDistance
        } else {
            distanceMeters
        }

        val speedMperMin = effectiveDistance / durationMinutes

        val grade = if (effectiveDistance > 0 && elevationGain > 0) {
            (elevationGain / effectiveDistance).coerceAtMost(0.40)
        } else {
            0.0
        }

        val vo2 = (0.1 * speedMperMin) + (1.8 * speedMperMin * grade) + 3.5

        val kcalPerMin = (vo2 * totalWeight) / 200.0

        return (kcalPerMin * durationMinutes).toInt()
    }

    fun updateLiveTelemetrics(
        location: Location,
        distanceMeters: Double,
        durationSeconds: Long,
        steps: Int,
        beratBadan: Double,
        bebanTas: Double
    ) {
        if (!isTracking) return

        val alt = location.altitude

        // Kalkulasi Elevation Gain
        if (previousAltitude != null) {
            val diff = alt - previousAltitude!!
            if (diff > 0) currentElevationGain += diff
        }
        previousAltitude = alt
        currentAltitude = "${String.format("%.1f", alt)} mdpl"

        // Update state lokal untuk UI
        currentDistance = distanceMeters
        currentDuration = durationSeconds
        currentSteps = steps

        // Kalkulasi Kalori
        currentCalories = calculateCaloriesBurned(
            distanceMeters = distanceMeters,
            durationSeconds = durationSeconds,
            elevationGain = currentElevationGain,
            beratBadan = beratBadan,
            bebanTas = bebanTas,
            steps = steps
        )

        // Simpan ke Firestore
        updateFirestore(location.latitude, location.longitude)
    }

    private fun updateFirestore(lat: Double, lng: Double) {
        val userId = auth.currentUser?.uid ?: return
        val activityId = currentAdventureId ?: return

        val updates = mapOf(
            "elevationGain" to currentElevationGain,
            "currentAltitude" to (previousAltitude ?: 0.0),
            "lastLatitude" to lat,
            "lastLongitude" to lng,
            "distanceMeters" to currentDistance,
            "durationSeconds" to currentDuration,
            "steps" to currentSteps,
            "caloriesBurned" to currentCalories,
            "lastUpdated" to System.currentTimeMillis()
        )

        db.collection("users").document(userId)
            .collection("activities").document(activityId)
            .update(updates)
            .addOnFailureListener { e -> e.printStackTrace() }
    }

    // =================================================================
    // 4. MANAJEMEN PENDAKIAN (START / STOP / SUMMARY)
    // =================================================================
    private fun fetchTotalRingkasanStatistik() {
        val userId = auth.currentUser?.uid ?: return

        db.collection("users").document(userId).collection("activities")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener

                var totalDist = 0.0
                var totalDur = 0L
                var totalCal = 0
                var totalSteps = 0

                var totalHikes = 0
                var totalPlans = 0
                val routes = mutableListOf<String>()

                snapshot?.documents?.forEach { doc ->
                    val status = doc.getString("status")

                    if (status == "COMPLETED") {
                        totalHikes++
                        totalDist += doc.getDouble("distanceMeters") ?: 0.0
                        totalDur += doc.getLong("durationSeconds") ?: 0L
                        totalCal += doc.getLong("caloriesBurned")?.toInt() ?: 0
                        totalSteps += doc.getLong("steps")?.toInt() ?: 0

                        doc.getString("mountainName")?.let { name ->
                            if (name.isNotBlank()) routes.add(name)
                        }
                    } else if (status == "PLANNED") {
                        totalPlans++
                    }
                }

                _totalStats.value = RingkasanStats(totalDist, totalDur, totalCal, totalSteps, totalHikes, routes, totalPlans)
            }
    }

    private fun fetchPlannedAdventures() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId).collection("activities")
            .whereEqualTo("status", "PLANNED")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val plans = snapshot?.mapNotNull { it.toObject(Adventure::class.java) } ?: emptyList()
                _plannedAdventures.value = plans.sortedBy { it.timestamp }
            }
    }

    fun startAdventure(
        utils: LocationUtils,
        adventureId: String? = null,
        mountainId: String = "unknown",
        mountainName: String = "Pendakian Bebas"
    ) {
        this.locationUtils = utils
        isTracking = true

        // Reset state
        currentElevationGain = 0.0
        currentDistance = 0.0
        currentDuration = 0L
        currentSteps = 0
        currentCalories = 0
        previousAltitude = null

        val newId = adventureId ?: UUID.randomUUID().toString()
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
                "status" to "ACTIVE"
            )

            db.collection("users").document(userId)
                .collection("activities").document(newId)
                .set(initialData, SetOptions.merge())
        }

        locationCallback = object : LocationCallback() {
        }
        utils.requestLocationUpdates(locationCallback!!)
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
                    "status", "COMPLETED"
                )
        }
    }

    // =================================================================
    // 5. MANAJEMEN PERALATAN (EQUIPMENT)
    // =================================================================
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
        return _currentEquipment.filter { it.isEssential }.all { it.isChecked }
    }

    fun loadEquipmentForAdventure(adventureId: String?, isCamping: Boolean) {
        val userId = auth.currentUser?.uid

        if (adventureId.isNullOrEmpty() || userId == null) {
            setTripMode(isCamping)
            return
        }

        db.collection("users").document(userId).collection("activities").document(adventureId)
            .get()
            .addOnSuccessListener { document ->
                if (!document.exists()) {
                    setTripMode(isCamping)
                    return@addOnSuccessListener
                }

                val rawList = document.get("checkedEquipmentIds") as? List<*>
                val checkedIds = rawList?.mapNotNull { it?.toString() } ?: emptyList()

                val savedType = document.getString("type")
                val finalIsCamping = if (savedType != null) (savedType == "CAMPING") else isCamping
                isCampingMode = finalIsCamping

                val activeSource = if (finalIsCamping) campingEquipmentList else tektokEquipmentList

                _currentEquipment.clear()
                activeSource.forEach { item ->
                    _currentEquipment.add(item.copy(isChecked = checkedIds.contains(item.id)))
                }
            }
            .addOnFailureListener { setTripMode(isCamping) }
    }

    fun savePlannedAdventure(
        adventureId: String? = null,
        mountainId: String,
        mountainName: String,
        routeId: String,
        routeName: String,
        geojsonFileName: String,
        plannedDateMillis: Long,
        onComplete: () -> Unit
    ) {
        val newId = adventureId ?: UUID.randomUUID().toString()
        val userId = auth.currentUser?.uid ?: return
        val adventureType = if (isCampingMode) "CAMPING" else "TEKTOK"
        val checkedEquipmentIds = _currentEquipment.filter { it.isChecked }.map { it.id }

        val plannedData = mapOf(
            "id" to newId,
            "mountainId" to mountainId,
            "mountainName" to mountainName,
            "routeId" to routeId,
            "routeName" to routeName,
            "geojsonFileName" to geojsonFileName,
            "type" to adventureType,
            "timestamp" to plannedDateMillis,
            "elevationGain" to 0.0,
            "currentAltitude" to 0.0,
            "distanceMeters" to 0,
            "caloriesBurned" to 0,
            "durationSeconds" to 0,
            "steps" to 0,
            "isFinished" to false,
            "status" to "PLANNED",
            "checkedEquipmentIds" to checkedEquipmentIds
        )

        db.collection("users").document(userId)
            .collection("activities").document(newId)
            .set(plannedData, SetOptions.merge())
            .addOnSuccessListener { onComplete() }
    }
}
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
import com.musaan0129.peakfit.data.model.EquipmentItem
import com.musaan0129.peakfit.data.source.dummy.campingEquipmentList
import com.musaan0129.peakfit.data.source.dummy.tektokEquipmentList
import com.musaan0129.peakfit.util.LocationUtils

class AdventureViewModel : ViewModel() {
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

        // Tentukan Tipe berdasarkan State isCampingMode
        // Pastikan string ini SAMA PERSIS dengan nama di Enum AdventureType
        val adventureType = if (isCampingMode) "CAMPING" else "TEKTOK"

        val userId = auth.currentUser?.uid
        if (userId != null) {
            val initialData = hashMapOf(
                "id" to newId,
                "mountainId" to mountainId,
                "mountainName" to mountainName,

                "type" to adventureType, // <--- UPDATE DI SINI (Jangan hardcode "HIKING")

                "timestamp" to System.currentTimeMillis(),
                "elevationGain" to 0.0,
                "currentAltitude" to 0.0,
                "distanceMeters" to 0,
                "caloriesBurned" to 0,
                "durationSeconds" to 0,
                "steps" to 0,
                "isFinished" to false
            )

            db.collection("users").document(userId)
                .collection("activities").document(newId)
                .set(initialData)
        }

        // ... (Kode Request Location Updates tetap sama)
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
                .update("isFinished", true)
        }
    }

    //Penggabungan Equipment dan Type pendakian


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
        if (isCampingMode) {
            return _currentEquipment.filter { it.isEssential }.all { it.isChecked }
        } else {
            return _currentEquipment.filter { it.isEssential }.all { it.isChecked }
        }
    }
}
package com.musaan0129.peakfit.ui.features.gohike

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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AdventureViewModel : ViewModel() {

    private val _isTracking = MutableStateFlow(false)
    val isTracking: StateFlow<Boolean> = _isTracking.asStateFlow()

    var isCampingMode by mutableStateOf(false)
        private set

    val currentEquipment = mutableStateListOf<EquipmentItem>()

    var currentAltitude by mutableStateOf("0 mdpl")
        private set

    var currentElevationGain by mutableDoubleStateOf(0.0)
        private set

    private var previousAltitude: Double? = null
    var currentAdventureId: String? = null

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private var locationCallback: LocationCallback? = null
    private var locationUtils: LocationUtils? = null

    fun setTripMode(isCamping: Boolean) {
        isCampingMode = isCamping
        loadEquipmentForMountain()
    }

    fun loadEquipmentForMountain() {
        currentEquipment.clear()
        val list = if (isCampingMode) campingEquipmentList else tektokEquipmentList
        currentEquipment.addAll(list)
    }

    fun toggleEquipmentCheck(id: String, isChecked: Boolean) {
        val index = currentEquipment.indexOfFirst { it.id == id }
        if (index != -1) {
            currentEquipment[index] = currentEquipment[index].copy(isChecked = isChecked)
        }
    }

    fun validateEquipment(): Boolean {
        return currentEquipment.filter { it.isEssential }.all { it.isChecked }
    }

    fun savePlannedAdventure(
        mountainId: String,
        mountainName: String,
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
            "timestamp" to System.currentTimeMillis(),
            "elevationGain" to 0.0,
            "currentAltitude" to 0.0,
            "distanceMeters" to 0.0,
            "caloriesBurned" to 0,
            "durationSeconds" to 0L,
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

    fun startAdventure(
        utils: LocationUtils,
        mountainId: String = "unknown",
        mountainName: String = "Pendakian Bebas",
        existingPlanId: String? = null
    ) {
        this.locationUtils = utils
        _isTracking.value = true
        currentElevationGain = 0.0
        previousAltitude = null

        val userId = auth.currentUser?.uid
        if (userId != null) {
            if (existingPlanId != null) {
                currentAdventureId = existingPlanId
                db.collection("users").document(userId)
                    .collection("activities").document(existingPlanId)
                    .update("status", "ONGOING")
            } else {
                val newId = java.util.UUID.randomUUID().toString()
                currentAdventureId = newId
                val adventureType = if (isCampingMode) "CAMPING" else "TEKTOK"

                val initialData = hashMapOf(
                    "id" to newId,
                    "mountainId" to mountainId,
                    "mountainName" to mountainName,
                    "type" to adventureType,
                    "timestamp" to System.currentTimeMillis(),
                    "elevationGain" to 0.0,
                    "currentAltitude" to 0.0,
                    "distanceMeters" to 0.0,
                    "caloriesBurned" to 0,
                    "durationSeconds" to 0L,
                    "steps" to 0,
                    "status" to "ONGOING"
                )
                db.collection("users").document(userId)
                    .collection("activities").document(newId)
                    .set(initialData)
            }
        }
    }

    fun stopTracking() {
        _isTracking.value = false
        val userId = auth.currentUser?.uid
        val adventureId = currentAdventureId
        if (userId != null && adventureId != null) {
            db.collection("users").document(userId)
                .collection("activities").document(adventureId)
                .update("status", "COMPLETED")
        }
    }
}
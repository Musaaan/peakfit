package com.musaan0129.peakfit.data.model

import com.google.firebase.firestore.PropertyName

data class Adventure(
    val id: String = "",
    val mountainId: String = "",
    val mountainName: String = "",
    val timestamp: Long = 0L,
    val durationSeconds: Long = 0L,
    val steps: Int = 0,
    val distanceMeters: Double = 0.0,
    val caloriesBurned: Int = 0,
    val peakElevation: Int = 0,
    val elevationGain: Int = 0,

    val type: AdventureType = AdventureType.HIKING,

    @get:PropertyName("photoUrl")
    @set:PropertyName("photoUrl")

    var photoUrl: String? = "",
    var status: String = "COMPLETED"
)

enum class AdventureType {
    CAMPING,
    HIKING,
    TEKTOK
}
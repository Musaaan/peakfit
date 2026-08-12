package com.musaan0129.peakfit.data.model

import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName

enum class AdventureType {
    HIKING, CAMPING, TEKTOK
}

@IgnoreExtraProperties
data class Adventure(
    var id: String = "",
    var mountainId: String = "",
    var mountainName: String = "",
    var routeId: String = "",
    var routeName: String = "",
    @get:PropertyName("geojson_file_name")
    @set:PropertyName("geojson_file_name")
    var geojsonFileName: String = "",
    var timestamp: Long = 0L,
    var distanceMeters: Float = 0f,
    var durationSeconds: Long = 0L,
    var caloriesBurned: Int = 0,
    var steps: Int = 0,
    var elevationGain: Double = 0.0,
    var peakElevation: Double = 0.0,
    var type: AdventureType = AdventureType.HIKING,

    @get:PropertyName("photoUrl")
    @set:PropertyName("photoUrl")
    var photoUrl: String? = "",
    var status: String = "COMPLETED",

    var routePoints: List<Map<String, Double>> = emptyList()
)

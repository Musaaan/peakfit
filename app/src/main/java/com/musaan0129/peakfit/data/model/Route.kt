package com.musaan0129.peakfit.data.model

import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName

@IgnoreExtraProperties
data class Route(
    var id: String = "",
    var name: String = "",

    @get:PropertyName("geojson_file_name")
    @set:PropertyName("geojson_file_name")
    var geojsonFileName: String = "",

    var distanceKm: Double = 0.0,
    var estimatedHours: Double = 0.0,
    var difficulty: String = "Sedang",
    val description: String = "",
    val details: List<MountainDetail> = emptyList()
)
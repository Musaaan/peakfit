package com.musaan0129.peakfit.data.model // Sesuaikan package

import com.google.firebase.firestore.PropertyName

data class Mountain(
    var id: String = "",

    val name: String = "",
    val province: String = "",
    val description: String = "",
    val elevation: Int = 0,

    val difficulty: Double = 0.0,

    @get:PropertyName("asset_file_name")
    @set:PropertyName("asset_file_name")
    var assetFileName: String = "",

    val startLat: Double = 0.0,
    val startLon: Double = 0.0,

    @get:PropertyName("cover_image_url")
    val coverImageUrl: String = ""
)
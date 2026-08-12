package com.musaan0129.peakfit.data.model

import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class MountainDetail(
    var name: String = "",
    var type: String = "",
    var description: String = "",
    var distance: Double = 0.0,

    var latitude: Double = 0.0,
    var longitude: Double = 0.0,

    @get:PropertyName("cover_image_url")
    @set:PropertyName("cover_image_url")
    var coverImageUrl: String = ""

)

@IgnoreExtraProperties
data class Mountain(
    var id: String = "",
    var name: String = "",
    var province: String = "",
    var description: String = "",
    var elevation: Int = 0,

    @get:PropertyName("asset_file_name")
    @set:PropertyName("asset_file_name")
    var assetFileName: String = "",

    var startLat: Double = 0.0,
    var startLon: Double = 0.0,

    @get:PropertyName("cover_image_url")
    @set:PropertyName("cover_image_url")
    var coverImageUrl: String = "",

    var details: List<MountainDetail> = emptyList(),
    var routes: List<Route> = emptyList()
)
package com.musaan0129.peakfit.data.model

data class EquipmentItem(
    val id: String,
    val name: String,
    val isEssential: Boolean = false,
    var isChecked: Boolean = false,
    val description: String = "",
    val priceRange: String = "",
    val imageResId: Int? = null,
    val weightKg: Double = 0.0 ,
)
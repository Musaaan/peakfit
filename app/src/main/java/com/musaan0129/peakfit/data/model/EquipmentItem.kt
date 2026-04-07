package com.musaan0129.peakfit.data.model

data class EquipmentItem(
    val id: String,
    val name: String,
    val isEssential: Boolean = false,
    var isChecked: Boolean = false
)

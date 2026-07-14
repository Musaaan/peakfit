package com.musaan0129.peakfit.data.seeder

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore


fun seedMountainsToFirebase() {
    val db = Firebase.firestore

    val mtTelkom = mapOf(
        "name" to "Fakultas Ilmu Terapan",
        "location" to "Bandung",
        "elevation" to 700.0,
        "startLat" to -6.973307,
        "startLon" to 107.630441,
        "assetFileName" to "mt_telkom.mbtiles"
    )

    val mtPuntang = mapOf(
        "name" to "Gunung Puntang",
        "location" to "Bandung",
        "elevation" to 2050.0,
        "startLat" to -6.775833,
        "startLon" to 107.551389,
        "assetFileName" to "mt_puntang.mbtiles"
    )

    val mtSangar = mapOf(
        "name" to "Gunung Sangar",
        "location" to "KabupatenBandung",
        "elevation" to 2050.0,
        "startLat" to -6.775833,
        "startLon" to 107.551389,
        "assetFileName" to "mt_sangar.mbtiles"
    )

    db.collection("mountains").document("mt_telkom").set(mtTelkom)
    db.collection("mountains").document("mt_puntang").set(mtPuntang)
    db.collection("mountains").document("mt_sangar").set(mtSangar)
        .addOnSuccessListener {
            Log.d("Seeder", "Data gunung berhasil di-restore ke Firebase!")
        }
}
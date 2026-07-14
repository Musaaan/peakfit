package com.musaan0129.peakfit.ui.features.profile

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.firestore
import com.musaan0129.peakfit.data.model.Mountain
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = Firebase.firestore

    private val _userFlow = MutableStateFlow(auth.currentUser)
    val userFlow = _userFlow.asStateFlow()

    // State untuk akumulasi data profile
    private val _userStats = MutableStateFlow<Map<String, Any>>(emptyMap())
    val userStats = _userStats.asStateFlow()

    init {
        auth.addAuthStateListener { _userFlow.value = it.currentUser }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun ensureUserProfileExists(user: FirebaseUser) {
        val userRef = db.collection("users").document(user.uid)
        userRef.get().addOnSuccessListener { doc ->
            if (!doc.exists()) {
                val data = hashMapOf(
                    "displayName" to user.displayName,
                    "photoUrl" to user.photoUrl.toString(),
                    "tier" to "Ranger Pemula",
                    "totalDistance" to 0.0,
                    "totalHikes" to 0
                )
                userRef.set(data)
            }
        }
        // Listen data untuk profile screen
        userRef.addSnapshotListener { snapshot, _ ->
            _userStats.value = snapshot?.data ?: emptyMap()
        }
    }

    // 👇 LETAKKAN FUNGSI INI DI SINI (Di dalam kelas, sebelum tanda kurung kurawal penutup kelas)
    fun restoreMountainData() {
        // Membuat objek gunung sesuai dengan model Mountain terbaru Anda
        val mtTelkom = Mountain(
            id = "mt_telkom",
            name = "Fakultas Ilmu Terapan",
            province = "Jawa Barat",
            description = "Lokasi simulasi uji coba navigasi PeakFit.",
            elevation = 700,
            assetFileName = "mt_telkom.mbtiles",
            startLat = -6.973307,
            startLon = 107.630441,
            coverImageUrl = ""
        )

        // Mengirim ke Firestore menggunakan instance db yang sudah ada di atas
        db.collection("mountains").document(mtTelkom.id).set(mtTelkom)
            .addOnSuccessListener {
                Log.d("FirebaseSeeder", "Data mt_telkom berhasil dipulihkan!")
            }
            .addOnFailureListener { e ->
                Log.e("FirebaseSeeder", "Gagal memulihkan data: ${e.message}")
            }
    }
} // 👈 INI ADALAH KURUNG PENUTUP KELAS
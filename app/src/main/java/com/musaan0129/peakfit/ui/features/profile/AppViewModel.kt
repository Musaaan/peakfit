package com.musaan0129.peakfit.ui.features.profile

import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.musaan0129.peakfit.data.model.Mountain
import com.musaan0129.peakfit.data.model.MountainDetail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // --- STATE AUTENTIKASI ---
    private val _userFlow = MutableStateFlow<FirebaseUser?>(auth.currentUser)
    val userFlow: StateFlow<FirebaseUser?> = _userFlow.asStateFlow()

    // --- STATE PROFIL FISIK ---
    private val _beratBadan = MutableStateFlow(65.0) // Default 65 kg
    val beratBadan: StateFlow<Double> = _beratBadan.asStateFlow()

    private val _tinggiBadan = MutableStateFlow(170.0) // Default 170 cm
    val tinggiBadan: StateFlow<Double> = _tinggiBadan.asStateFlow()

    private val _bebanBawaan = MutableStateFlow(0.0)
    val bebanBawaan: StateFlow<Double> = _bebanBawaan.asStateFlow()

    // --- TAMBAHAN: STATE STATISTIK PENDAKIAN ---
    // Inisialisasi dengan data default agar UI tidak error saat memuat pertama kali
    private val _userStats = MutableStateFlow<Map<String, Any>>(
        mapOf("totalDistance" to 0, "totalHikes" to 0, "tier" to "Pemula")
    )
    val userStats: StateFlow<Map<String, Any>> = _userStats.asStateFlow()

    init {
        // Pantau status login secara realtime
        auth.addAuthStateListener { firebaseAuth ->
            _userFlow.value = firebaseAuth.currentUser
            if (firebaseAuth.currentUser != null) {
                fetchUserProfile()
                fetchUserStats() // Panggil ini jika Anda ingin mengambil data dari Firebase
            }
        }
    }

    // --- TAMBAHAN: FUNGSI RESTORE DATA ---
    fun restoreMountainData() {
        val db = FirebaseFirestore.getInstance() // Pastikan variabel db sudah diinisialisasi di ViewModel

        // ==========================================
        // 1. DATA GUNUNG PUNTANG
        // ==========================================
        val puntangDetails = listOf(
            MountainDetail(
                name = "Basecamp",
                type = "basecamp",
                description = "Lokasi perizinan (Simaksi), parkir kendaraan, dan warung logistik terakhir sebelum memulai pendakian. Pastikan tiket dan perbekalan lengkap di sini.",
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Pos 1",
                type = "pos",
                description = "Area istirahat pertama. Kondisi jalur masih tanah landai. Terdapat sumber air kecil di sebelah kiri jalur.",
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Pos 2",
                type = "pos",
                description = "Tempat yang cukup luas untuk mendirikan 2-3 tenda darurat. Jalur mulai menanjak curam setelah melewati pos ini.",
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Pintu Rimba",
                type = "pos",
                description = "Batas antara perkebunan warga dan hutan lebat. Perhatikan cuaca sebelum masuk lebih dalam.",
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Pos 3",
                type = "pos",
                description = "Pos terakhir sebelum puncak. Hati-hati dengan angin kencang. Tidak ada sumber air.",
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Puncak",
                type = "puncak",
                description = "Puncak Mega Gunung Puntang. Nikmati pemandangan Bandung Selatan dari ketinggian. Ruang sangat terbatas.",
                coverImageUrl = ""
            )
        )

        val mtPuntang = Mountain(
            id = "mt_sangar",
            name = "Gunung Sangar",
            province = "Jawa Barat",
            description = "Kawasan wisata alam dan pegunungan bersejarah di Bandung Selatan.",
            elevation = 1690,
            assetFileName = "Sangar.mbtiles",
            startLat = -7.114728,
            startLon = 107.604212,
            coverImageUrl = "gunung_sangar",
            details = puntangDetails
        )

        // ==========================================
        // 2. DATA SIMULASI FAKULTAS ILMU TERAPAN
        // ==========================================
        val telkomDetails = listOf(
            MountainDetail(
                name = "Kontrakan",
                type = "basecamp",
                description = "Titik awal simulasi navigasi. Pastikan koneksi GPS dan kesiapan perangkat aplikasi PeakFit sudah optimal.",
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Gapura Telkom",
                type = "pos",
                description = "Gerbang utama masuk area kampus.",
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Gate 1",
                type = "pos",
                description = "Akses masuk pejalan kaki dan kendaraan.",
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Portal Parkiran",
                type = "pos",
                description = "Area parkir sebelum menuju gedung fakultas.",
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Pintu Masuk",
                type = "pos",
                description = "Pintu masuk utama gedung Fakultas Ilmu Terapan.",
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "PBB",
                type = "pos",
                description = "Titik koordinasi dan pos pantau gedung.",
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Tempat Bimbingan",
                type = "puncak",
                description = "Titik akhir simulasi (Puncak). Ruang bimbingan untuk evaluasi aplikasi PPA EduSys dan PeakFit.",
                coverImageUrl = ""
            )
        )

        val mtTelkom = Mountain(
            id = "mt_telkom",
            name = "Fakultas Ilmu Terapan",
            province = "Jawa Barat",
            description = "Lokasi simulasi uji coba navigasi PeakFit di lingkungan kampus.",
            elevation = 700,
            assetFileName = "mt_telkom.mbtiles",
            startLat = -6.9733715,
            startLon = 107.638839,
            coverImageUrl = "fakultas_ilmu_terapan",
            details = telkomDetails
        )

        db.collection("mountains").document(mtPuntang.id).set(mtPuntang)
            .addOnSuccessListener { Log.d("FirebaseSeeder", "Data ${mtPuntang.name} beserta detailnya berhasil dipulihkan!") }
            .addOnFailureListener { e -> Log.e("FirebaseSeeder", "Gagal memulihkan Puntang: ${e.message}") }

        // Simpan Simulasi Telkom
        db.collection("mountains").document(mtTelkom.id).set(mtTelkom)
            .addOnSuccessListener { Log.d("FirebaseSeeder", "Data ${mtTelkom.name} beserta detailnya berhasil dipulihkan!") }
            .addOnFailureListener { e -> Log.e("FirebaseSeeder", "Gagal memulihkan Telkom: ${e.message}") }
    }

    // (Opsional) Fungsi untuk mengambil statistik asli dari Firebase
    private fun fetchUserStats() {
        val userId = auth.currentUser?.uid ?: return
        // Ganti "user_stats" dengan nama collection/document yang sesuai di database Anda
        db.collection("users").document(userId).collection("stats").document("summary")
            .addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null && snapshot.exists()) {
                    _userStats.value = snapshot.data ?: emptyMap()
                }
            }
    }

    // --- FUNGSI AUTENTIKASI & INISIALISASI PENGGUNA ---
    fun ensureUserProfileExists(user: FirebaseUser) {
        val userRef = db.collection("users").document(user.uid)
        userRef.get().addOnSuccessListener { document ->
            if (!document.exists()) {
                val defaultData = hashMapOf(
                    "uid" to user.uid,
                    "email" to user.email,
                    "beratBadan" to 65.0,
                    "tinggiBadan" to 170.0
                )
                userRef.set(defaultData)
            }
        }
    }

    // --- FUNGSI PROFIL FISIK ---
    private fun fetchUserProfile() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener

                if (snapshot != null && snapshot.exists()) {
                    _beratBadan.value = snapshot.getDouble("beratBadan") ?: 65.0
                    _tinggiBadan.value = snapshot.getDouble("tinggiBadan") ?: 170.0
                    _bebanBawaan.value = snapshot.getDouble("bebanBawaan") ?: 0.0
                }
            }
    }

    fun updatePhysicalProfile(berat: Double, tinggi: Double,beban: Double, onComplete: () -> Unit = {}) {
        val userId = auth.currentUser?.uid ?: return

        val updates = mapOf(
            "beratBadan" to berat,
            "tinggiBadan" to tinggi,
            "bebanBawaan" to beban
        )

        db.collection("users").document(userId)
            .update(updates)
            .addOnSuccessListener {
                onComplete()
            }
            .addOnFailureListener {
                it.printStackTrace()
            }
    }
}
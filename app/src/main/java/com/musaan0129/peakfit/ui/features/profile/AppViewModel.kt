package com.musaan0129.peakfit.ui.features.profile

import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.musaan0129.peakfit.data.model.Mountain
import com.musaan0129.peakfit.data.model.MountainDetail
import com.musaan0129.peakfit.data.model.Route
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
    private val _userStats = MutableStateFlow<Map<String, Any>>(
        mapOf("totalDistance" to 0, "totalHikes" to 0, "tier" to "Pemula")
    )
    val userStats: StateFlow<Map<String, Any>> = _userStats.asStateFlow()

    init {
        auth.addAuthStateListener { firebaseAuth ->
            _userFlow.value = firebaseAuth.currentUser
            if (firebaseAuth.currentUser != null) {
                fetchUserProfile()
                fetchUserStats()
            }
        }
    }


    fun restoreMountainData() {
        val db = FirebaseFirestore.getInstance()

        // ==========================================
        // 1. DATA GUNUNG SANGAR (BERDASARKAN GEOJSON)
        // ==========================================
        val puntangDetails = listOf(
            MountainDetail(
                name = "Basecamp",
                type = "basecamp",
                description = "Lokasi perizinan (Simaksi), parkir kendaraan, dan warung logistik terakhir sebelum memulai pendakian. Pastikan tiket dan perbekalan lengkap di sini.",
                distance = 0.0,
                latitude = -7.0908476,
                longitude = 107.6378929,
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Pos 1",
                type = "pos",
                description = "Area istirahat pertama. Kondisi jalur masih tanah landai. Terdapat sumber air kecil di sebelah kiri jalur.",
                distance = 852.0,
                latitude = -7.09721,
                longitude = 107.6369413,
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Pos 2",
                type = "pos",
                description = "Tempat yang cukup luas untuk mendirikan 2-3 tenda darurat. Jalur mulai menanjak curam setelah melewati pos ini.",
                distance = 485.0,
                latitude = -7.1008907,
                longitude = 107.6375315,
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Pintu Rimba",
                type = "pos",
                description = "Batas antara perkebunan warga dan hutan lebat. Perhatikan cuaca sebelum masuk lebih dalam.",
                distance = 118.0,
                latitude = -7.1018455,
                longitude = 107.6372754,
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Pos 3",
                type = "pos",
                description = "Pos terakhir sebelum puncak. Hati-hati dengan angin kencang. Tidak ada sumber air.",
                distance = 184.0,
                latitude = -7.103113,
                longitude = 107.6381178,
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Puncak",
                type = "puncak",
                description = "Puncak Gunung Sangar. Nikmati pemandangan dari ketinggian. Ruang sangat terbatas.",
                distance = 436.0,
                latitude = -7.1057115,
                longitude = 107.636263,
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
            startLat = -7.0908476,
            startLon = 107.6378929,
            coverImageUrl = "gunung_sangar",
            details = puntangDetails
        )

        // ==========================================
        // 2. DATA SIMULASI FAKULTAS ILMU TERAPAN (BERDASARKAN GEOJSON)
        // ==========================================
        val telkomDetails = listOf(
            MountainDetail(
                name = "Kontrakan",
                type = "basecamp",
                description = "Titik awal simulasi navigasi. Pastikan koneksi GPS dan kesiapan perangkat aplikasi PeakFit sudah optimal.",
                distance = 0.0,
                latitude = -6.973371523979566,
                longitude = 107.638839755356,
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Gapura Telkom",
                type = "pos",
                description = "Gerbang utama masuk area kampus.",
                distance = 45.0,
                latitude = -6.972837149110447,
                longitude = 107.63605589287226,
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Gate 1",
                type = "pos",
                description = "Akses masuk pejalan kaki dan kendaraan.",
                distance = 305.0,
                latitude = -6.972132004427792,
                longitude = 107.63354010032896,
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Portal Parkiran",
                type = "pos",
                description = "Area parkir sebelum menuju gedung fakultas.",
                distance = 152.0,
                latitude = -6.972554852335577,
                longitude = 107.6323878369571,
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Pintu Masuk",
                type = "pos",
                description = "Pintu masuk utama gedung Fakultas Ilmu Terapan.",
                distance = 48.0,
                latitude = -6.972909423142255,
                longitude = 107.63255153801884,
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "PBB",
                type = "pos",
                description = "Titik koordinasi dan pos pantau gedung.",
                distance = 285.0,
                latitude = -6.972757329407315,
                longitude = 107.63632906690174,
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Tempat Bimbingan",
                type = "puncak",
                description = "Titik akhir simulasi (Puncak). Ruang bimbingan untuk evaluasi aplikasi PPA EduSys dan PeakFit.",
                distance = 28.0,
                latitude = -6.973126519513158,
                longitude = 107.63253013523877,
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
            startLat = -6.973371523979566,
            startLon = 107.638839755356,
            coverImageUrl = "fakultas_ilmu_terapan",
            details = telkomDetails
        )

        // ==========================================
        // 3. DATA GUNUNG GUNTUR (GARUT - 2 RUTE)
        // ==========================================

        // --- RUTE 1: VIA CITIIS ---
        val citiisDetails = listOf(
            MountainDetail(
                name = "Basecamp Citiis",
                type = "basecamp",
                description = "Pos pendaftaran SIMAKSI, tempat parkir kendaraan, warung logistik, dan titik awal pendakian jalur Citiis.",
                distance = 0.0,
                latitude = -7.1618,
                longitude = 107.8488,
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Pos 1 (Curug Citiis)",
                type = "pos",
                description = "Area dekat sumber air Curug Citiis. Jalur mulai menanjak melewati kawasan berbatu.",
                distance = 950.0,
                latitude = -7.1580,
                longitude = 107.8420,
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Pos 2 (Tambang Pasir)",
                type = "pos",
                description = "Area bekas penambangan pasir. Jalur terbuka tanpa peneduh pohon.",
                distance = 700.0,
                latitude = -7.1530,
                longitude = 107.8380,
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Pos 3 (Landihan)",
                type = "pos",
                description = "Area camp favorit sebelum menanjak ke savana puncak. Lokasi mata air terakhir.",
                distance = 650.0,
                latitude = -7.1480,
                longitude = 107.8340,
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Puncak 1 (Kabuyutan)",
                type = "puncak",
                description = "Puncak pertama Gunung Guntur setelah melewati tanjakan terjal berkerikil.",
                distance = 800.0,
                latitude = -7.1430,
                longitude = 107.8300,
                coverImageUrl = ""
            )
        )

        val routeCitiis = Route(
            id = "route_citiis",
            name = "Via Citiis",
            geojsonFileName = "guntur_citiis.geojson",
            description = "Rute klasik paling populer dengan ketersediaan air melimpah di Curug Citiis dan area camp Pos 3 yang luas.",
            details = citiisDetails
        )

        // --- RUTE 2: VIA CIKAHURIPAN ---
        val cikahuripanDetails = listOf(
            MountainDetail(
                name = "Basecamp Cikahuripan",
                type = "basecamp",
                description = "Pos pendaftaran jalur Cikahuripan. Suasana pedesaan dengan fasilitas tempat parkir dan pemukiman warga.",
                distance = 0.0,
                latitude = -7.1720,
                longitude = 107.8410,
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Pos 1 (Kebun Teh)",
                type = "pos",
                description = "Melewati perkebunan teh warga. Medan masih relatif landai dan asri.",
                distance = 850.0,
                latitude = -7.1660,
                longitude = 107.8370,
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Pos 2 (Mata Air Cikahuripan)",
                type = "pos",
                description = "Pos di dekat aliran sumber mata air jernih. Tempat istirahat yang teduh di bawah pepohonan pinus.",
                distance = 750.0,
                latitude = -7.1590,
                longitude = 107.8330,
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Pos 3 (Batas Hutan)",
                type = "pos",
                description = "Batas vegetasi pepohonan pinus sebelum memasuki area bukit savana tebuka.",
                distance = 800.0,
                latitude = -7.1520,
                longitude = 107.8290,
                coverImageUrl = ""
            ),
            MountainDetail(
                name = "Puncak Utama Guntur",
                type = "puncak",
                description = "Puncak tertinggi Gunung Guntur dengan pemandangan kaldera terbuka dan panorama Kota Garut.",
                distance = 900.0,
                latitude = -7.1430,
                longitude = 107.8300,
                coverImageUrl = ""
            )
        )

        val routeCikahuripan = Route(
            id = "route_cikahuripan",
            name = "Via Cikahuripan",
            geojsonFileName = "guntur_cikahuripan.geojson",
            description = "Rute alternatif yang relatif lebih teduh dengan suasana perkebunan teh dan hutan pinus.",
            details = cikahuripanDetails
        )

        val mtGuntur = Mountain(
            id = "mt_guntur",
            name = "Gunung Guntur",
            province = "Jawa Barat",
            description = "Gunung berapi aktif di Kabupaten Garut dengan medan khas savana terbuka, lanskap kaldera, dan panorama indah.",
            elevation = 2249,
            assetFileName = "Guntur.mbtiles",
            startLat = -7.1618, // Titik awal default Basecamp Citiis
            startLon = 107.8488,
            coverImageUrl = "gunung_guntur",
            details = citiisDetails, // Default details
            routes = listOf(routeCitiis, routeCikahuripan) // Menambahkan list rute
        )

        // ==========================================
        // WRITE KE FIREBASE FIRESTORE
        // ==========================================

        // 1. Gunung Sangar
        db.collection("mountains").document(mtPuntang.id).set(mtPuntang)
            .addOnSuccessListener { Log.d("FirebaseSeeder", "Data ${mtPuntang.name} berhasil dipulihkan!") }
            .addOnFailureListener { e -> Log.e("FirebaseSeeder", "Gagal memulihkan Puntang: ${e.message}") }

        // 2. Fakultas Ilmu Terapan
        db.collection("mountains").document(mtTelkom.id).set(mtTelkom)
            .addOnSuccessListener { Log.d("FirebaseSeeder", "Data ${mtTelkom.name} berhasil dipulihkan!") }
            .addOnFailureListener { e -> Log.e("FirebaseSeeder", "Gagal memulihkan Telkom: ${e.message}") }

        // 3. Gunung Guntur (Termasuk dokumen utama & subcollection routes bila diperlukan)
        db.collection("mountains").document(mtGuntur.id).set(mtGuntur)
            .addOnSuccessListener {
                Log.d("FirebaseSeeder", "Data ${mtGuntur.name} beserta rute berhasil dipulihkan!")

                // Opsional: Simpan rute ke Subcollection `/mountains/mt_guntur/routes/` jika struktur Firestore Anda menggunakannya
                val routesRef = db.collection("mountains").document(mtGuntur.id).collection("routes")
                routesRef.document(routeCitiis.id).set(routeCitiis)
                routesRef.document(routeCikahuripan.id).set(routeCikahuripan)
            }
            .addOnFailureListener { e -> Log.e("FirebaseSeeder", "Gagal memulihkan Guntur: ${e.message}") }
    }

    private fun fetchUserStats() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId).collection("stats").document("summary")
            .addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null && snapshot.exists()) {
                    _userStats.value = snapshot.data ?: emptyMap()
                }
            }
    }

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
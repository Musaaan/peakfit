package com.musaan0129.peakfit.ui.features.map

import android.app.Application
import android.util.Log
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class CalorieCalculatorTest {

    private val TAG = "PEAKFIT_TEST"
    private lateinit var viewModel: MainViewModel

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Application>()

        if (FirebaseApp.getApps(context).isEmpty()) {
            val dummyOptions = FirebaseOptions.Builder()
                .setApplicationId("1:1234567890:android:peakfittestid")
                .setApiKey("AIzaSyFakeApiKeyForRobolectricTesting123")
                .setProjectId("peakfit-unittest")
                .build()
            FirebaseApp.initializeApp(context, dummyOptions)
        }

        viewModel = MainViewModel(context)
    }

    @Test
    fun testCalorieCalculation_ACSMFormula_returnsAccurateBurnedCalories() {
        Log.i(TAG, "==================================================")
        Log.i(TAG, "[TEST START] Menguji Kalkulasi Kalori ACSM...")

        // 1. PARAMETER SIMULASI PENDAKIAN
        val distanceMeters = 1000.0  // Jarak: 1.000 meter (1 km)
        val durationSeconds = 1200L   // Durasi: 1.200 detik (20 menit)
        val elevationGain = 100.0    // Elevasi: 100 meter (kemiringan/grade 10%)
        val beratBadan = 60.0        // Berat Badan: 60 kg
        val bebanTas = 10.0          // Beban Tas: 10 kg (Total Beban = 70 kg)
        val steps = 1300             // Langkah: 1.300 langkah

        Log.i(TAG, "[INPUT] Jarak: $distanceMeters m, Durasi: ${durationSeconds/60} menit, Elevasi: $elevationGain m")
        Log.i(TAG, "[INPUT] Berat Badan: $beratBadan kg, Beban Tas: $bebanTas kg, Langkah: $steps")

        val caloriesBurned = viewModel.calculateCaloriesBurned(
            distanceMeters = distanceMeters,
            durationSeconds = durationSeconds,
            elevationGain = elevationGain,
            beratBadan = beratBadan,
            bebanTas = bebanTas,
            steps = steps
        )

        Log.i(TAG, "--------------------------------------------------")
        Log.i(TAG, "[RESULT] Total Kalori Terhitung: $caloriesBurned kcal")

        /*
         * HITUNGAN MANUAL ACSM SEBAGAI ACUAN VALIDASI:
         * - Speed (m/min) = 1000m / 20min = 50.0 m/min
         * - Grade         = 100m / 1000m = 0.10 (10%)
         * - VO2           = (0.1 * 50) + (1.8 * 50 * 0.10) + 3.5 = 5.0 + 9.0 + 3.5 = 17.5 ml/kg/min
         * - kcal/min      = (17.5 * 70kg) / 200 = 6.125 kcal/min
         * - Total Kalori  = 6.125 * 20 min = 122.5 -> Dibulatkan menjadi 122 kcal
         */

        assertEquals(122, caloriesBurned)

        Log.i(TAG, "--------------------------------------------------")
        Log.i(TAG, "[VERIFIED] Perhitungan Kalori ACSM Sesuai dengan Formula Standar!")
        Log.i(TAG, "[TEST SUCCESS] Skenario Kalkulasi Kalori LULUS!")
        Log.i(TAG, "==================================================")
    }

    @Test
    fun testCalorieCalculation_zeroDurationOrWeight_returnsZero() {
        val resultZeroWeight = viewModel.calculateCaloriesBurned(1000.0, 1200L, 100.0, 0.0, 10.0, 1300)
        val resultZeroDuration = viewModel.calculateCaloriesBurned(1000.0, 0L, 100.0, 60.0, 10.0, 1300)

        assertEquals(0, resultZeroWeight)
        assertEquals(0, resultZeroDuration)
    }
}
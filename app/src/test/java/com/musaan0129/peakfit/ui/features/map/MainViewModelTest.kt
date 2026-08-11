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
@Config(manifest = Config.NONE) // 1. MENGHILANGKAN WARNING MANIFEST
class LocationTrackerTest {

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
    fun testGPSLocationAndAltitudeTracking_calculatesDistanceAndElevationGainCorrectly() {
        Log.i(TAG, "==================================================")
        Log.i(TAG, "[TEST START] Menguji Pelacakan GPS & Altitude (Elevasi)...")

        viewModel.enableTrackingForTest()

        val lat1 = -7.289100
        val lon1 = 107.609100
        val alt1 = 1000.0

        viewModel.updateLocation(lat1, lon1, alt1)
        Log.i(TAG, "[STEP 1] Titik Awal   : Lat $lat1, Lon $lon1, Alt $alt1 m")

        val lat2 = -7.288650
        val lon2 = 107.609100
        val alt2 = 1050.0

        viewModel.updateLocation(lat2, lon2, alt2)
        Log.i(TAG, "[STEP 2] Titik Bergerak: Lat $lat2, Lon $lon2, Alt $alt2 m")

        val userPath = viewModel.userPath.value
        val totalDistance = viewModel.calculateTotalDistance(userPath)
        val currentAltitude = viewModel.currentAltitude.value
        val totalElevationGain = viewModel.totalElevationGain

        Log.i(TAG, "--------------------------------------------------")
        Log.i(TAG, "[RESULT] Total Jarak Terhitung    : $totalDistance meter")
        Log.i(TAG, "[RESULT] Ketinggian Saat Ini      : $currentAltitude mdpl")
        Log.i(TAG, "[RESULT] Total Elevation Gain (+): $totalElevationGain meter")

        assertEquals(50.0, totalDistance, 5.0)
        assertEquals(1050.0, currentAltitude, 0.1)
        assertEquals(50.0, totalElevationGain, 0.1)

        Log.i(TAG, "--------------------------------------------------")
        Log.i(TAG, "[VERIFIED] Perhitungan Jarak dan Elevasi pada MainViewModel Sesuai!")
        Log.i(TAG, "[TEST SUCCESS] Skenario Pelacakan GPS & Altitude LULUS!")
        Log.i(TAG, "==================================================")
    }
}
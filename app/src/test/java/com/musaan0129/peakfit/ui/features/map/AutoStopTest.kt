package com.musaan0129.peakfit.ui.features.map

import android.app.Application
import android.util.Log
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.maplibre.android.geometry.LatLng
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class AutoStopTest {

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
    fun testAutoStopTrigger_activatesOnlyWhenDistanceOver500mAndNearPeak() {
        Log.i(TAG, "==================================================")
        Log.i(TAG, "[TEST START] Menguji Fitur Penghentian Otomatis (Auto-Stop)...")

        // 1. SETUP RUTE DAN TITIK PUNCAK (GeoJSON.last)
        val startPoint = LatLng(-7.289100, 107.609100)
        val peakPoint = LatLng(-7.283000, 107.609100) // Berjarak ~670 meter ke Utara
        viewModel.activeRoutePoints = listOf(startPoint, peakPoint)

        viewModel.enableTrackingForTest()

        viewModel.updateLocation(startPoint.latitude, startPoint.longitude, 1000.0)

        Log.i(TAG, "[SKENARIO A] Titik Awal (Jarak < 500m). Status Auto-Stop: ${viewModel.autoStopTrigger.value}")
        assertFalse(viewModel.autoStopTrigger.value)

        val midPoint = LatLng(-7.283600, 107.609100)
        viewModel.updateLocation(midPoint.latitude, midPoint.longitude, 1200.0)

        val totalDist = viewModel.calculateTotalDistance(viewModel.userPath.value)
        Log.i(TAG, "[SKENARIO B] Total Jarak: ${totalDist}m (> 500m), Jarak ke Puncak > 10m. Status Auto-Stop: ${viewModel.autoStopTrigger.value}")
        assertFalse(viewModel.autoStopTrigger.value)

        viewModel.updateLocation(peakPoint.latitude, peakPoint.longitude, 1300.0)

        Log.i(TAG, "[SKENARIO C] Tiba di Puncak (< 10m). Status Auto-Stop: ${viewModel.autoStopTrigger.value}")
        assertTrue(viewModel.autoStopTrigger.value)

        Log.i(TAG, "--------------------------------------------------")
        Log.i(TAG, "[VERIFIED] Pemicu Auto-Stop Berhasil Aktif Presisi di Puncak!")
        Log.i(TAG, "[TEST SUCCESS] Skenario Penghentian Otomatis LULUS!")
        Log.i(TAG, "==================================================")
    }
}
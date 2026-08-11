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
class OffRouteAlertTest {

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
    fun testOffRouteAlert_triggersWhenUserIsMoreThan100mFromRoute() {
        Log.i(TAG, "==================================================")
        Log.i(TAG, "[TEST START] Menguji Deteksi Peringatan Keluar Jalur (Off-Route Alert)...")

        // 1. SETUP RUTE RESMI (Jalur Acuan Pendakian)
        val routePoint1 = LatLng(-7.289100, 107.609100)
        val routePoint2 = LatLng(-7.288000, 107.609100)
        viewModel.activeRoutePoints = listOf(routePoint1, routePoint2)

        viewModel.enableTrackingForTest()

        viewModel.updateLocation(-7.289050, 107.609100, 1000.0)

        Log.i(TAG, "[SKENARIO A] Posisi di jalur resmi. Status Alert: ${viewModel.isOffRouteAlert.value}")
        assertFalse(viewModel.isOffRouteAlert.value)

        viewModel.updateLocation(-7.289100, 107.611000, 1000.0)

        Log.i(TAG, "[SKENARIO B] Menyimpang > 100m. Status Alert: ${viewModel.isOffRouteAlert.value}")
        assertTrue(viewModel.isOffRouteAlert.value)

        viewModel.dismissOffRouteAlert()

        Log.i(TAG, "[SKENARIO C] Pengguna menekan Dismiss. Status Alert: ${viewModel.isOffRouteAlert.value}")
        assertFalse(viewModel.isOffRouteAlert.value)

        viewModel.updateLocation(-7.289100, 107.609100, 1000.0)

        Log.i(TAG, "[SKENARIO D] Kembali ke jalur resmi. Status Alert: ${viewModel.isOffRouteAlert.value}")
        assertFalse(viewModel.isOffRouteAlert.value)

        Log.i(TAG, "--------------------------------------------------")
        Log.i(TAG, "[VERIFIED] Fitur Off-Route Alert Berhasil Memvalidasi Ambang Batas 100m!")
        Log.i(TAG, "[TEST SUCCESS] Skenario Peringatan Keluar Jalur LULUS!")
        Log.i(TAG, "==================================================")
    }
}
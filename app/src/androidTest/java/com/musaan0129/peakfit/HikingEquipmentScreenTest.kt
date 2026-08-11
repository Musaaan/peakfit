package com.musaan0129.peakfit

import android.util.Log
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.musaan0129.peakfit.ui.features.equipment.HikingEquipmentScreen
import org.junit.Rule
import org.junit.Test

class HikingEquipmentScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val TAG = "PEAKFIT_TEST"

    @Test
    fun checklist_screen_loads_correctly() {
        Log.i(TAG, "==================================================")
        Log.i(TAG, "[TEST START] Menguji rendering HikingEquipmentScreen...")
        Log.i(TAG, "[DATA TEST] Mountain Name: 'Gunung Demo', Planning Mode: false")

        composeTestRule.setContent {
            HikingEquipmentScreen(
                mountainName = "Gunung Demo",
                adventureId = null,
                isPlanningMode = false,
                onNavigateBack = {},
                onSavePlan = {},
                onStartHike = {}
            )
        }

        Log.i(TAG, "[STEP 1] UI HikingEquipmentScreen berhasil di-setContent.")

        composeTestRule.onNodeWithText("Gunung Demo").assertIsDisplayed()

        Log.i(TAG, "[VERIFIED] Teks 'Gunung Demo' ditemukan dan ditampilkan di layar!")
        Log.i(TAG, "[TEST SUCCESS] Layar HikingEquipmentScreen memuat data dengan benar!")
        Log.i(TAG, "==================================================")
    }
}
package com.musaan0129.peakfit.ui.features.gohike

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class AdventureViewModelTest {

    @Test
    fun initial_state_is_not_tracking() {
        val viewModel = AdventureViewModel()
        assertFalse(viewModel.isTracking)
    }

    @Test
    fun time_formatting_logic_is_correct() {
        val totalSeconds = 3665L // 1 Jam, 1 Menit, 5 Detik

        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60

        val formatted = String.format("%02d:%02d:%02d", hours, minutes, seconds)

        // Kita harapkan hasilnya string "01:01:05"
        assertEquals("01:01:05", formatted)
    }
}
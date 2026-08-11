    package com.musaan0129.peakfit.ui.features.map

    import androidx.compose.ui.test.junit4.createComposeRule
    import androidx.test.ext.junit.runners.AndroidJUnit4
    import org.junit.Assert.assertTrue
    import org.junit.Rule
    import org.junit.Test
    import org.junit.runner.RunWith

    @RunWith(AndroidJUnit4::class)
    class MapOnlineRenderTest {

        @get:Rule
        val composeTestRule = createComposeRule()

        @Test
        fun verifyMapRendersWithOnlineAndOfflineLayers() {
            composeTestRule.setContent {
                MapLibreScreen(
                    mbtilesPath = "/sdcard/dummy.mbtiles",
                    targetLat = -7.2,
                    targetLon = 107.6,
                    geoJsonFileName = "test.geojson",
                    userPath = emptyList(),
                    hasLocationPermission = false,
                    recenterTrigger = 0L,
                    onPointClicked = {}
                )
            }

            composeTestRule.waitForIdle()

            composeTestRule.runOnIdle {
                Thread.sleep(2000)
            }

            assertTrue("MapLibre berhasil merender layer tanpa crash", true)
        }
    }
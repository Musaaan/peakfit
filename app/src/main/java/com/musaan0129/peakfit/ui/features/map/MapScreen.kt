package com.musaan0129.peakfit.ui.features.map

import android.Manifest
import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.RasterLayer
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.android.style.sources.RasterSource

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MapScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier,
    onFinished: () -> Unit // Callback untuk navigasi ke riwayat
) {
    val mapUiState by viewModel.mapUiState.collectAsState()
    val isTracking by viewModel.isTracking.collectAsState() // Pantau status tracking

    val locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)

    LaunchedEffect(Unit) {
        if (!locationPermissionState.status.isGranted) {
            locationPermissionState.launchPermissionRequest()
        }
    }

    when (val state = mapUiState) {
        is MapUiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is MapUiState.Ready -> {
            // Gunakan Box agar tombol bisa mengambang (overlay) di atas peta
            Box(modifier = Modifier.fillMaxSize()) {

                // 1. Tampilkan Peta
                MapLibreScreen(
                    mbtilesPath = state.path,
                    targetLat = state.lat,
                    targetLon = state.lon,
                    geoJsonFileName = "${state.name}.geojson"
                )

                // 2. Overlay UI: Indikator & Tombol di bagian bawah layar
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    // Indikator Tracking Aktif
                    if (isTracking) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.Black.copy(alpha = 0.6f))
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "🔴 Merekam Jejak Pendakian...",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Tombol Aksi (Mulai / Berhenti)
                    if (!isTracking) {
                        Button(
                            onClick = { viewModel.startTracking() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)) // Hijau
                        ) {
                            Text("MULAI PENDAKIAN", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    } else {
                        Button(
                            onClick = {
                                viewModel.stopTracking() // Simpan data ke Firebase
                                onFinished() // Lanjut Navigasi ke ListAdventureScreen
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)) // Merah
                        ) {
                            Text("SELESAIKAN PENDAKIAN", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
        is MapUiState.Error -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "Error: ${state.msg}", color = Color.Red)
            }
        }
        else -> {}
    }
}

@Composable
fun MapLibreScreen(
    mbtilesPath: String,
    targetLat: Double,
    targetLon: Double,
    geoJsonFileName: String
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var mapView by remember { mutableStateOf<MapView?>(null) }
    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView?.onStart()
                Lifecycle.Event.ON_RESUME -> mapView?.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView?.onPause()
                Lifecycle.Event.ON_STOP -> mapView?.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView?.onDestroy()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            mapView?.onDestroy()
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(targetLat, targetLon) {
        mapLibreMap?.cameraPosition = CameraPosition.Builder()
            .target(LatLng(targetLat, targetLon))
            .zoom(14.0)
            .build()
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            MapLibre.getInstance(ctx)
            MapView(ctx).apply {
                mapView = this
                getMapAsync { map ->
                    mapLibreMap = map
                    map.cameraPosition = CameraPosition.Builder()
                        .target(LatLng(targetLat, targetLon))
                        .zoom(14.0)
                        .build()

                    setupMapStyle(ctx, map, mbtilesPath, geoJsonFileName)
                }
            }
        },
        update = { view ->
            view.getMapAsync { map ->
                setupMapStyle(context, map, mbtilesPath, geoJsonFileName)
            }
        }
    )
}

private fun setupMapStyle(context: Context, map: MapLibreMap, mbtilesPath: String, geoJsonName: String) {
    val mbtilesUri = "mbtiles:///$mbtilesPath"
    val geoJsonData = loadGeoJsonFromAsset(context, geoJsonName)

    map.setStyle(Style.Builder()) { style ->
        try {
            val rasterSource = RasterSource("source-mbtiles", mbtilesUri, 256)
            style.addSource(rasterSource)
            val rasterLayer = RasterLayer("layer-mbtiles", "source-mbtiles")
            style.addLayer(rasterLayer)

            if (geoJsonData != null) {
                val geoJsonSource = GeoJsonSource("source-geojson", geoJsonData)
                style.addSource(geoJsonSource)

                val lineLayer = LineLayer("layer-jalur", "source-geojson")
                lineLayer.setProperties(
                    PropertyFactory.lineColor(android.graphics.Color.RED),
                    PropertyFactory.lineWidth(6f),
                    PropertyFactory.lineDasharray(arrayOf(2f, 2f)),
                    PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                    PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
                )
                lineLayer.setFilter(Expression.eq(Expression.get("type"), "rute"))
                style.addLayer(lineLayer)

                val circleLayer = CircleLayer("layer-titik", "source-geojson")
                circleLayer.setProperties(
                    PropertyFactory.circleRadius(10f),
                    PropertyFactory.circleColor(
                        Expression.match(
                            Expression.get("type"),
                            Expression.literal("basecamp"), Expression.color(android.graphics.Color.BLUE),
                            Expression.literal("puncak"), Expression.color(android.graphics.Color.MAGENTA),
                            Expression.literal("pos"), Expression.color(android.graphics.Color.YELLOW),
                            Expression.color(android.graphics.Color.WHITE)
                        )
                    ),
                    PropertyFactory.circleStrokeWidth(3f),
                    PropertyFactory.circleStrokeColor(android.graphics.Color.BLACK)
                )
                circleLayer.setFilter(Expression.neq(Expression.get("type"), "rute"))
                style.addLayer(circleLayer)

                val labelLayer = SymbolLayer("layer-label", "source-geojson")
                labelLayer.setProperties(
                    PropertyFactory.textField(Expression.get("name")),
                    PropertyFactory.textSize(14f),
                    PropertyFactory.textColor(android.graphics.Color.BLACK),
                    PropertyFactory.textHaloColor(android.graphics.Color.WHITE),
                    PropertyFactory.textHaloWidth(2f),
                    PropertyFactory.textOffset(arrayOf(0f, 2f)),
                    PropertyFactory.textAnchor(Property.TEXT_ANCHOR_TOP)
                )
                labelLayer.setFilter(Expression.neq(Expression.get("type"), "rute"))
                style.addLayer(labelLayer)

            }
        } catch (e: Exception) {
            Log.e("MapDebug", "Kesalahan render: ${e.message}")
        }
    }
}

private fun loadGeoJsonFromAsset(context: Context, fileName: String): String? {
    return try {
        context.assets.open(fileName).bufferedReader().use { it.readText() }
    } catch (ex: Exception) {
        null
    }
}
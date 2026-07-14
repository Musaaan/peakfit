package com.musaan0129.peakfit.ui.features.map

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.os.Looper
import android.util.Log
import android.widget.Toast // Tambahan Import
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures // Tambahan Import
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput // Tambahan Import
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
import com.google.android.gms.location.*
import com.musaan0129.peakfit.data.model.Adventure
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.location.LocationComponentActivationOptions
import org.maplibre.android.location.modes.CameraMode
import org.maplibre.android.location.modes.RenderMode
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
import org.maplibre.android.style.sources.TileSet
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MapScreen(
    viewModel: MainViewModel,
    adventureId: String? = null,
    modifier: Modifier = Modifier,
    onFinished: () -> Unit
) {
    val mapUiState by viewModel.mapUiState.collectAsState()
    val isTracking by viewModel.isTracking.collectAsState()

    // State lokal untuk mengatur Jeda
    var isPaused by remember { mutableStateOf(false) }

    val userPath by viewModel.userPath.collectAsState()
    val currentLocation by viewModel.currentLocation.collectAsState()

    val locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    val context = LocalContext.current

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    LaunchedEffect(Unit) {
        if (!locationPermissionState.status.isGranted) {
            locationPermissionState.launchPermissionRequest()
        }
    }

    // 1. KUNCI PERUBAHAN: GPS hanya aktif jika isTracking TRUE dan isPaused FALSE
    val isActivelyTracking = isTracking && !isPaused

    DisposableEffect(isActivelyTracking) {
        var locationCallback: LocationCallback? = null

        if (isActivelyTracking && locationPermissionState.status.isGranted) {
            val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000L)
                .setMinUpdateDistanceMeters(2f)
                .build()

            locationCallback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    for (location in result.locations) {
                        viewModel.updateLocation(location.latitude, location.longitude)
                    }
                }
            }

            try {
                fusedLocationClient.requestLocationUpdates(
                    locationRequest,
                    locationCallback,
                    Looper.getMainLooper()
                )
            } catch (e: SecurityException) {
                Log.e("MapScreen", "Gagal mendapat lokasi: ${e.message}")
            }
        }

        onDispose {
            locationCallback?.let {
                fusedLocationClient.removeLocationUpdates(it)
            }
        }
    }

    when (val state = mapUiState) {
        is MapUiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is MapUiState.Ready -> {
            Box(modifier = Modifier.fillMaxSize()) {
                MapLibreScreen(
                    mbtilesPath = state.path,
                    targetLat = state.lat,
                    targetLon = state.lon,
                    geoJsonFileName = "${state.name}.geojson",
                    userPath = userPath,
                    hasLocationPermission = locationPermissionState.status.isGranted
                )

                // Overlay UI Bawah
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Indikator Status
                    if (isTracking) {
                        val statusText = if (isPaused) "⏸️ Pendakian Dijeda" else "🔴 Merekam Jejak Pendakian..."
                        val statusColor = if (isPaused) Color(0xFFFFA000) else Color.Black.copy(alpha = 0.6f)

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(statusColor)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = statusText,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // 2. KUNCI PERUBAHAN: Logika 3 Tombol (Mulai, Jeda, Lanjut/Selesai)
                    if (!isTracking) {
                        // KONDISI 1: Belum Mulai
                        Button(
                            onClick = {
                                viewModel.startTracking()
                                isPaused = false
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                        ) {
                            Text("MULAI PENDAKIAN", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    } else if (!isPaused) {
                        // KONDISI 2: Sedang Tracking Berjalan
                        Button(
                            onClick = { isPaused = true },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFA000)) // Warna Orange/Amber
                        ) {
                            Text("JEDA PENDAKIAN", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        }
                    } else {
                        // KONDISI 3: Sedang Dijeda (Muncul 2 Tombol)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Tombol Lanjutkan
                            Button(
                                onClick = { isPaused = false },
                                modifier = Modifier.weight(1f).height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                            ) {
                                Text("LANJUTKAN", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                            }

                            // Tombol Hold untuk Selesai
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFFD32F2F))
                                    .pointerInput(Unit) {
                                        detectTapGestures(
                                            onLongPress = {
                                                // Eksekusi jika ditekan lama
                                                viewModel.stopTracking()
                                                isPaused = false
                                                onFinished()
                                            },
                                            onTap = {
                                                // Beri tahu user jika hanya ditekan biasa
                                                Toast.makeText(context, "Tahan tombol untuk menyelesaikan", Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("TAHAN SELESAI", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                            }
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

// ... [Kode MapLibreScreen dan setupMapStyle di bawahnya TETAP SAMA seperti sebelumnya, tidak ada yang diubah] ...
@SuppressLint("MissingPermission")
@Composable
fun MapLibreScreen(
    mbtilesPath: String,
    targetLat: Double,
    targetLon: Double,
    geoJsonFileName: String,
    userPath: List<LatLng>,
    hasLocationPermission: Boolean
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

    LaunchedEffect(userPath, mapLibreMap) {
        mapLibreMap?.style?.let { style ->
            val source = style.getSourceAs<GeoJsonSource>("source-user-trail")
            if (source != null && userPath.size >= 2) {
                val points = userPath.map { Point.fromLngLat(it.longitude, it.latitude) }
                val lineString = LineString.fromLngLats(points)
                source.setGeoJson(lineString)
            }
        }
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

                    setupMapStyle(ctx, map, mbtilesPath, geoJsonFileName, hasLocationPermission)
                }
            }
        }
    )
}

@SuppressLint("MissingPermission")
private fun setupMapStyle(
    context: Context,
    map: MapLibreMap,
    mbtilesPath: String,
    geoJsonName: String,
    hasLocationPermission: Boolean
) {
    val mbtilesUri = "mbtiles:///$mbtilesPath"
    val geoJsonData = loadGeoJsonFromAsset(context, geoJsonName)

    map.setStyle(Style.Builder()) { style ->
        try {
            val osmTileSet = TileSet("2.1.0", "https://tile.openstreetmap.org/{z}/{x}/{y}.png")
            val osmSource = RasterSource("source-osm-online", osmTileSet, 256)
            style.addSource(osmSource)
            style.addLayer(RasterLayer("layer-osm-online", "source-osm-online"))

            val rasterSourceOffline = RasterSource("source-mbtiles-offline", mbtilesUri, 256)
            style.addSource(rasterSourceOffline)
            style.addLayerAbove(RasterLayer("layer-mbtiles-offline", "source-mbtiles-offline"), "layer-osm-online")

            if (geoJsonData != null) {
                val geoJsonSource = GeoJsonSource("source-geojson", geoJsonData)
                style.addSource(geoJsonSource)

                val lineLayer = LineLayer("layer-jalur", "source-geojson").withProperties(
                    PropertyFactory.lineColor(android.graphics.Color.parseColor("#4CAF50")),
                    PropertyFactory.lineWidth(4f),
                    PropertyFactory.lineDasharray(arrayOf(2f, 2f))
                )
                lineLayer.setFilter(Expression.eq(Expression.get("type"), "rute"))
                style.addLayerAbove(lineLayer, "layer-mbtiles-offline")

                val circleLayer = CircleLayer("layer-titik", "source-geojson").withProperties(
                    PropertyFactory.circleRadius(8f),
                    PropertyFactory.circleColor(
                        Expression.match(
                            Expression.get("type"),
                            Expression.literal("basecamp"), Expression.color(android.graphics.Color.BLUE),
                            Expression.literal("puncak"), Expression.color(android.graphics.Color.MAGENTA),
                            Expression.literal("pos"), Expression.color(android.graphics.Color.YELLOW),
                            Expression.color(android.graphics.Color.WHITE)
                        )
                    ),
                    PropertyFactory.circleStrokeWidth(2f),
                    PropertyFactory.circleStrokeColor(android.graphics.Color.BLACK)
                )
                circleLayer.setFilter(Expression.neq(Expression.get("type"), "rute"))
                style.addLayerAbove(circleLayer, "layer-jalur")
            }

            style.addSource(GeoJsonSource("source-user-trail"))
            val userTrailLayer = LineLayer("layer-user-trail", "source-user-trail").withProperties(
                PropertyFactory.lineColor(android.graphics.Color.BLUE),
                PropertyFactory.lineWidth(5f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
            style.addLayer(userTrailLayer)

            if (hasLocationPermission) {
                val locationComponent = map.locationComponent
                val locationComponentOptions = org.maplibre.android.location.LocationComponentActivationOptions
                    .builder(context, style)
                    .build()

                locationComponent.activateLocationComponent(locationComponentOptions)
                locationComponent.isLocationComponentEnabled = true
                locationComponent.cameraMode = org.maplibre.android.location.modes.CameraMode.TRACKING
                locationComponent.renderMode = org.maplibre.android.location.modes.RenderMode.COMPASS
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
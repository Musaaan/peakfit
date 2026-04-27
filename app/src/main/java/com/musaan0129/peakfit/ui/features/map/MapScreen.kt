package com.musaan0129.peakfit.ui.features.map

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.os.Looper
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
import com.google.android.gms.location.*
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
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point
import org.maplibre.android.style.sources.TileSet

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MapScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier,
    onFinished: () -> Unit
) {
    val mapUiState by viewModel.mapUiState.collectAsState()
    val isTracking by viewModel.isTracking.collectAsState()

    // 1. Ambil state real-time dari ViewModel
    val userPath by viewModel.userPath.collectAsState()
    val currentLocation by viewModel.currentLocation.collectAsState()

    val locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    val context = LocalContext.current

    // 2. Siapkan penangkap lokasi GPS dari Google Play Services
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    LaunchedEffect(Unit) {
        if (!locationPermissionState.status.isGranted) {
            locationPermissionState.launchPermissionRequest()
        }
    }

    // 3. Logika untuk mengaktifkan dan mematikan GPS secara dinamis
    DisposableEffect(isTracking) {
        var locationCallback: LocationCallback? = null

        if (isTracking && locationPermissionState.status.isGranted) {
            // Konfigurasi GPS: Update setiap 3 detik atau jika bergeser 2 meter
            val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000L)
                .setMinUpdateDistanceMeters(2f)
                .build()

            locationCallback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    for (location in result.locations) {
                        // Kirim koordinat baru ke ViewModel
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
                // Tampilkan Peta dengan data jejak dinamis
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

                    if (!isTracking) {
                        Button(
                            onClick = { viewModel.startTracking() },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                        ) {
                            Text("MULAI PENDAKIAN", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    } else {
                        Button(
                            onClick = {
                                viewModel.stopTracking()
                                onFinished()
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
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

    // Mengupdate garis jejak secara dinamis saat userPath bertambah
    LaunchedEffect(userPath, mapLibreMap) {
        mapLibreMap?.style?.let { style ->
            val source = style.getSourceAs<GeoJsonSource>("source-user-trail")
            if (source != null && userPath.size >= 2) { // Butuh minimal 2 titik untuk membuat garis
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
            // ==========================================
            // 1. PETA ONLINE (Lapisan Paling Bawah)
            // ==========================================
            // Menggunakan OpenStreetMap (OSM) gratis untuk navigasi jalan raya ke Basecamp
            val osmTileSet = TileSet("2.1.0", "https://tile.openstreetmap.org/{z}/{x}/{y}.png")
            val osmSource = RasterSource("source-osm-online", osmTileSet, 256)
            style.addSource(osmSource)
            style.addLayer(RasterLayer("layer-osm-online", "source-osm-online"))

            // ==========================================
            // 2. PETA OFFLINE (Ditumpuk di atas Peta Online)
            // ==========================================
            val rasterSourceOffline = RasterSource("source-mbtiles-offline", mbtilesUri, 256)
            style.addSource(rasterSourceOffline)
            // addLayerAbove memastikan MBTiles tidak tertutup peta online
            style.addLayerAbove(RasterLayer("layer-mbtiles-offline", "source-mbtiles-offline"), "layer-osm-online")

            // ==========================================
            // 3. LAYER RUTE STATIS (GEOJSON)
            // ==========================================
            if (geoJsonData != null) {
                val geoJsonSource = GeoJsonSource("source-geojson", geoJsonData)
                style.addSource(geoJsonSource)

                // Garis Rute Pendakian
                val lineLayer = LineLayer("layer-jalur", "source-geojson").withProperties(
                    PropertyFactory.lineColor(android.graphics.Color.parseColor("#4CAF50")),
                    PropertyFactory.lineWidth(4f),
                    PropertyFactory.lineDasharray(arrayOf(2f, 2f))
                )
                lineLayer.setFilter(Expression.eq(Expression.get("type"), "rute"))
                style.addLayerAbove(lineLayer, "layer-mbtiles-offline")

                // Titik Marker (Pos/Basecamp/Puncak)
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

            // ==========================================
            // 4. LAYER JEJAK PENGGUNA (TRACKING)
            // ==========================================
            style.addSource(GeoJsonSource("source-user-trail"))
            val userTrailLayer = LineLayer("layer-user-trail", "source-user-trail").withProperties(
                PropertyFactory.lineColor(android.graphics.Color.BLUE),
                PropertyFactory.lineWidth(5f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
            style.addLayer(userTrailLayer)

            // ==========================================
            // 5. MARKER GPS PENGGUNA & KOMPAS
            // ==========================================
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

            Log.d("MapDebug", "Hybrid Map (Online + Offline) Berhasil Di-render!")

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
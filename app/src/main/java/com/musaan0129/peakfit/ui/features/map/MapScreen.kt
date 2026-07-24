package com.musaan0129.peakfit.ui.features.map

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Height
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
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
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.musaan0129.peakfit.data.model.MountainDetail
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
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.android.style.sources.RasterSource
import org.maplibre.android.style.sources.TileSet
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.AlertDialog
import com.google.accompanist.permissions.rememberMultiplePermissionsState

data class MapPointInfo(
    val name: String,
    val type: String
)

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    viewModel: MainViewModel,
    adventureId: String?,
    modifier: Modifier = Modifier,
    onFinished: () -> Unit
) {
    val mapUiState by viewModel.mapUiState.collectAsState()
    val isTracking by viewModel.isTracking.collectAsState()
    val currentMountain by viewModel.currentSelectedMountain.collectAsState()

    var isPaused by remember { mutableStateOf(false) }
    var recenterTrigger by remember { mutableStateOf(0L) }

    // Tambahkan state ini untuk kontrol dialog legenda
    var showLegendDialog by remember { mutableStateOf(false) }

    val userPath by viewModel.userPath.collectAsState()
    val currentLocation by viewModel.currentLocation.collectAsState()
    val currentAltitude by viewModel.currentAltitude.collectAsState()

    val locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    var selectedDetail by remember { mutableStateOf<MountainDetail?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val isOffRouteAlert by viewModel.isOffRouteAlert.collectAsState()
    val vibrator = remember { context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator }

    val currentHeartRate by viewModel.currentHeartRate.collectAsState()
    val hrConnectionState by viewModel.hrConnectionState.collectAsState()

    val blePermissionState = rememberMultiplePermissionsState(
        permissions = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            listOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            listOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    )

    LaunchedEffect(Unit) {
        if (!locationPermissionState.status.isGranted) {
            locationPermissionState.launchPermissionRequest()
        }
    }

    LaunchedEffect(isOffRouteAlert) {
        if (isOffRouteAlert) {
            val pattern = longArrayOf(0, 500, 500)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(pattern, 0)
            }
        } else {
            vibrator.cancel()
        }
    }

    DisposableEffect(Unit) {
        onDispose { vibrator.cancel() }
    }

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
                        viewModel.updateLocation(
                            lat = location.latitude,
                            lon = location.longitude,
                            altitude = location.altitude
                        )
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
                // 1. KOMPONEN PETA UTAMA
                MapLibreScreen(
                    mbtilesPath = state.path,
                    targetLat = state.lat,
                    targetLon = state.lon,
                    geoJsonFileName = "${state.name}.geojson",
                    userPath = userPath,
                    hasLocationPermission = locationPermissionState.status.isGranted,
                    recenterTrigger = recenterTrigger,
                    onPointClicked = { pointInfo ->
                        val detailFromFirebase = currentMountain?.details?.find {
                            it.name.equals(pointInfo.name, ignoreCase = true)
                        }

                        selectedDetail = detailFromFirebase ?: MountainDetail(
                            name = pointInfo.name,
                            type = pointInfo.type,
                            description = "Belum ada informasi tambahan untuk titik ini di database.",
                            coverImageUrl = ""
                        )
                    }
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp, start = 16.dp, end = 16.dp)
                ) {
                    if (isTracking) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .clip(RoundedCornerShape(50)) // Bentuk Pil (Kapsul)
                                .background(Color.White.copy(alpha = 0.9f))
                                .clickable {
                                    if (blePermissionState.allPermissionsGranted) {
                                        viewModel.connectHeartRateSensor()
                                    } else {
                                        blePermissionState.launchMultiplePermissionRequest()
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Bagian Ketinggian
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Height, contentDescription = null, tint = Color.Blue, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${currentAltitude.toInt()} m",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                            }

                            // Garis Pemisah
                            Box(modifier = Modifier.width(1.dp).height(20.dp).background(Color.LightGray))

                            // Bagian Heart Rate
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.Red, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = if (currentHeartRate > 0) "$currentHeartRate" else "--",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    )
                                    if (hrConnectionState != "Terhubung") {
                                        Text(text = hrConnectionState, fontSize = 8.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    // --- BARIS SEJAJAR: LEGENDA (KIRI) & RECENTER (KANAN) ---
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween, // Kunci agar menempel ujung ke ujung
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // KIRI: Tombol Legenda Peta
                        FloatingActionButton(
                            onClick = { showLegendDialog = true },
                            containerColor = Color.White.copy(alpha = 0.9f),
                            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
                        ) {
                            Icon(Icons.Default.Map, contentDescription = "Legenda Peta", tint = Color.DarkGray)
                        }

                        // KANAN: Tombol Kembali ke Lokasi Saya
                        if (locationPermissionState.status.isGranted) {
                            FloatingActionButton(
                                onClick = { recenterTrigger = System.currentTimeMillis() },
                                containerColor = Color.White,
                                contentColor = Color(0xFF1976D2),
                                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
                            ) {
                                Icon(Icons.Default.MyLocation, contentDescription = "Kembali ke Lokasi")
                            }
                        } else {
                            // Spacer bayangan jika GPS belum diizinkan agar tombol Legenda tidak bergeser ke tengah
                            Spacer(modifier = Modifier.size(56.dp))
                        }
                    }

                    // Teks Status Pendakian
                    if (isTracking) {
                        val statusText = if (isPaused) "⏸️ Pendakian Dijeda" else "🔴 Merekam Jejak Pendakian..."
                        val statusColor = if (isPaused) Color(0xFFFFA000) else Color.Black.copy(alpha = 0.6f)

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(statusColor)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(text = statusText, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Tombol Kontrol (Mulai/Jeda/Selesai)
                    if (!isTracking) {
                        Button(
                            onClick = {
                                viewModel.startTracking(adventureId = adventureId)
                                isPaused = false
                                recenterTrigger = System.currentTimeMillis()
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                        ) {
                            Text("MULAI PENDAKIAN", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    } else if (!isPaused) {
                        Button(
                            onClick = { isPaused = true },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFA000))
                        ) {
                            Text("JEDA PENDAKIAN", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = {
                                    isPaused = false
                                    recenterTrigger = System.currentTimeMillis()
                                },
                                modifier = Modifier.weight(1f).height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                            ) {
                                Text("LANJUTKAN", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFFD32F2F))
                                    .pointerInput(Unit) {
                                        detectTapGestures(
                                            onLongPress = {
                                                viewModel.stopTracking()
                                                isPaused = false
                                                onFinished()
                                            },
                                            onTap = {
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

            // 4. BOTTOM SHEET DETAIL TITIK
            if (selectedDetail != null) {
                ModalBottomSheet(
                    onDismissRequest = { selectedDetail = null },
                    sheetState = sheetState,
                    containerColor = Color.White
                ) {
                    PointDetailBottomSheetContent(detail = selectedDetail!!)
                }
            }

            // 5. ALERT DIALOG OFF ROUTE
            if (isOffRouteAlert) {
                AlertDialog(
                    onDismissRequest = { /* Kosongkan */ },
                    icon = { Icon(Icons.Default.Warning, contentDescription = "Peringatan", tint = Color.Red, modifier = Modifier.size(40.dp)) },
                    title = { Text("Keluar Jalur!", fontWeight = FontWeight.ExtraBold, color = Color.Red) },
                    text = {
                        Text(
                            text = "Anda terlalu jauh dari rute pendakian (terpaut lebih dari 100 meter). Silakan periksa kembali peta dan arah Anda.",
                            fontSize = 15.sp,
                            lineHeight = 22.sp
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                vibrator.cancel()
                                viewModel.dismissOffRouteAlert()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                        ) {
                            Text("Ya, Matikan Getaran", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    },
                    containerColor = Color.White,
                    shape = RoundedCornerShape(16.dp)
                )
            }

            // 6. DIALOG LEGENDA PETA
            if (showLegendDialog) {
                AlertDialog(
                    onDismissRequest = { showLegendDialog = false },
                    confirmButton = {
                        TextButton(onClick = { showLegendDialog = false }) {
                            Text("Tutup", fontWeight = FontWeight.Bold)
                        }
                    },
                    title = { Text("Legenda Peta", fontWeight = FontWeight.Bold) },
                    text = {
                        MapLegend(modifier = Modifier.fillMaxWidth())
                    },
                    containerColor = Color.White
                )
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
    hasLocationPermission: Boolean,
    recenterTrigger: Long,
    onPointClicked: (MapPointInfo) -> Unit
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

    LaunchedEffect(recenterTrigger) {
        if (recenterTrigger > 0L) {
            mapLibreMap?.locationComponent?.let { locationComponent ->
                if (locationComponent.isLocationComponentActivated) {
                    locationComponent.cameraMode = org.maplibre.android.location.modes.CameraMode.TRACKING
                }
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

                    map.addOnMapClickListener { point ->
                        val screenPoint = map.projection.toScreenLocation(point)
                        val features = map.queryRenderedFeatures(screenPoint, "layer-titik")

                        if (features.isNotEmpty()) {
                            val feature = features.first()
                            val name = feature.getStringProperty("name") ?: "Titik Pendakian"
                            val type = feature.getStringProperty("type") ?: "pos"

                            onPointClicked(MapPointInfo(name, type))
                            true
                        } else {
                            false
                        }
                    }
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

@Composable
fun AltitudeIndicator(altitude: Double, modifier: Modifier = Modifier) {
    // Fungsi ini dipertahankan secara utuh jika di kemudian hari Anda ingin
    // memakainya kembali di layar terpisah.
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Elevasi",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${altitude.toInt()} mdpl",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black
            )
        }
    }
}

@Composable
fun MapLegend(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp) // Dihapus bayangannya karena masuk ke dalam Dialog
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HorizontalDivider(modifier = Modifier.padding(bottom = 4.dp))

            LegendItem(label = "Basecamp") {
                Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color.Blue))
            }
            LegendItem(label = "Pos Pendakian") {
                Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color.Yellow))
            }
            LegendItem(label = "Puncak") {
                Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color.Magenta))
            }
            LegendItem(label = "Rute Gunung") {
                Canvas(modifier = Modifier.size(width = 24.dp, height = 4.dp)) {
                    drawLine(
                        color = Color(0xFF4CAF50),
                        start = Offset(0f, size.height / 2),
                        end = Offset(size.width, size.height / 2),
                        strokeWidth = 6f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )
                }
            }
            LegendItem(label = "Jejak Anda") {
                Box(modifier = Modifier.size(width = 24.dp, height = 4.dp).background(Color.Blue))
            }
        }
    }
}

@Composable
fun LegendItem(label: String, icon: @Composable () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.width(28.dp), contentAlignment = Alignment.Center) {
            icon()
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label, fontSize = 12.sp, color = Color.DarkGray)
    }
}

@Composable
fun PointDetailBottomSheetContent(detail: MountainDetail) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, bottom = 48.dp, top = 8.dp)
    ) {
        val iconColor = when (detail.type.lowercase()) {
            "basecamp" -> Color.Blue
            "puncak" -> Color.Magenta
            "pos" -> Color(0xFFFBC02D)
            else -> Color.Gray
        }

        val typeLabel = when (detail.type.lowercase()) {
            "basecamp" -> "Titik Awal"
            "puncak" -> "Titik Tertinggi"
            else -> "Pos Istirahat"
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(iconColor))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = detail.name,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = typeLabel,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (detail.coverImageUrl.isNotBlank()) {
            val imageResId = getDrawableId(context, detail.coverImageUrl)

            if (imageResId != 0) {
                Image(
                    painter = painterResource(id = imageResId),
                    contentDescription = "Foto ${detail.name}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        Text("Informasi Titik", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = detail.description,
            fontSize = 14.sp,
            color = Color.DarkGray,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { /* TODO: Aksi navigasi ke titik tertentu */ },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))
        ) {
            Text("Jadikan Titik Tujuan", fontWeight = FontWeight.Bold)
        }
    }
}

fun getDrawableId(context: Context, resourceName: String): Int {
    return context.resources.getIdentifier(resourceName, "drawable", context.packageName)
}
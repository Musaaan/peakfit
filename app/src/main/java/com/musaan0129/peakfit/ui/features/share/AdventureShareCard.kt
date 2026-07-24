package com.musaan0129.peakfit.ui.features.share

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.musaan0129.peakfit.data.model.Adventure
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ShareAdventureDialog(
    adventure: Adventure,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val graphicsLayer = rememberGraphicsLayer()

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Preview Postingan",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp)
            )

            // Container untuk Capture Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(9f / 16f)
                    .clip(RoundedCornerShape(20.dp)) // Sudut lebih membulat (Modern)
                    .drawWithContent {
                        graphicsLayer.record {
                            this@drawWithContent.drawContent()
                        }
                        drawLayer(graphicsLayer)
                    }
            ) {
                AdventureShareCard(adventure = adventure)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    coroutineScope.launch {
                        val bitmap = graphicsLayer.toImageBitmap().asAndroidBitmap()
                        ShareHelper.shareToWhatsApp(
                            context, bitmap, adventure.mountainName, adventure.distanceMeters.toDouble()
                        )
                        onDismiss()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)) // Modern Forest Green
            ) {
                Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Bagikan ke WhatsApp", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            TextButton(onClick = onDismiss, modifier = Modifier.padding(top = 8.dp)) {
                Text("Batal", color = Color.Gray, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun AdventureShareCard(adventure: Adventure) {
    val indonesiaLocale = Locale.forLanguageTag("id-ID")
    val dateString = SimpleDateFormat("dd MMM yyyy", indonesiaLocale).format(Date(adventure.timestamp))

    val hours = adventure.durationSeconds / 3600
    val minutes = (adventure.durationSeconds % 3600) / 60
    val durationString = if (hours > 0) "${hours}j ${minutes}m" else "${minutes}m"

    val accentGreen = Color(0xFF00E676) // Bright Neon/Lime Green untuk aksen rute & teks
    val darkForestBg = Color(0xFF071A0E) // Warna hijau sangat gelap (hampir hitam) untuk gradient bawah

    val context = LocalContext.current

    // Mendapatkan ID Resource Drawable dari string nama file
    val imageResId = remember(adventure.photoUrl) {
        val resName = adventure.photoUrl ?: ""
        context.resources.getIdentifier(resName, "drawable", context.packageName)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1B3B2A))
    ) {
        // 1. GAMBAR BACKGROUND
        // seperti ini cara pemanggilan gambar yang sudah sesuai
        if (imageResId != 0) {
            Image(
                painter = painterResource(id = imageResId),
                contentDescription = "Background Pendakian",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (!adventure.photoUrl.isNullOrEmpty()) {
            AsyncImage(
                model = adventure.photoUrl,
                contentDescription = "Background Pendakian",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Image,
                    contentDescription = null,
                    modifier = Modifier.size(150.dp),
                    tint = Color.White.copy(alpha = 0.1f)
                )            }
        }

        // 2. GRADIENT OVERLAY (Nuansa Hijau Gelap)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.2f),
                            darkForestBg.copy(alpha = 0.95f)
                        ),
                        startY = 200f
                    )
                )
        )

        // 3. MENGGAMBAR RUTE JALUR
        if (adventure.routePoints.isNotEmpty() && adventure.routePoints.size > 1) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val minLat = adventure.routePoints.minOf { it["lat"] ?: 0.0 }
                val maxLat = adventure.routePoints.maxOf { it["lat"] ?: 0.0 }
                val minLon = adventure.routePoints.minOf { it["lon"] ?: 0.0 }
                val maxLon = adventure.routePoints.maxOf { it["lon"] ?: 0.0 }

                val latRange = maxLat - minLat
                val lonRange = maxLon - minLon

                val padding = 100f
                val canvasWidth = size.width - (padding * 2)
                val canvasHeight = (size.height / 2.5f) // Disesuaikan agar tidak terlalu ke bawah

                val scaleX = if (lonRange > 0) canvasWidth / lonRange else 1.0
                val scaleY = if (latRange > 0) canvasHeight / latRange else 1.0
                val scale = minOf(scaleX, scaleY).toFloat()

                val actualDrawWidth = (lonRange * scale).toFloat()
                val actualDrawHeight = (latRange * scale).toFloat()

                val offsetX = padding + (canvasWidth - actualDrawWidth) / 2f
                val offsetY = padding + (canvasHeight - actualDrawHeight) / 2f

                val path = Path()

                adventure.routePoints.forEachIndexed { index, point ->
                    val lat = point["lat"] ?: 0.0
                    val lon = point["lon"] ?: 0.0

                    val x = (offsetX + ((lon - minLon) * scale)).toFloat()
                    val y = (offsetY + ((maxLat - lat) * scale)).toFloat()

                    if (index == 0) {
                        path.moveTo(x, y)
                    } else {
                        path.lineTo(x, y)
                    }
                }

                // Shadow line
                drawPath(
                    path = path,
                    color = Color.Black.copy(alpha = 0.6f),
                    style = Stroke(width = 20f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Neon Green Line
                drawPath(
                    path = path,
                    color = accentGreen,
                    style = Stroke(width = 12f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }

        // 4. WATERMARK LOGO
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.align(Alignment.TopEnd).padding(20.dp)
        ) {
            Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(accentGreen))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "PEAKFIT",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                letterSpacing = 2.sp
            )
        }

        // 5. TEKS & KOTAK STATISTIK (Glassmorphism UI)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Text(
                text = "MISI SELESAI",
                color = accentGreen,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )

            Text(
                text = adventure.mountainName.uppercase(),
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                lineHeight = 36.sp,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            Text(
                text = dateString,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            // Panel Statistik (Transparan/Glassmorphism)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(alpha = 0.1f))
                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        ShareStatItem("JARAK", "${String.format(indonesiaLocale, "%.1f", adventure.distanceMeters.toDouble() / 1000.0)} KM")
                        ShareStatItem("ELEVASI", "${String.format(indonesiaLocale, "%.0f", adventure.elevationGain)} M")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        ShareStatItem("WAKTU", durationString)
                        ShareStatItem("KALORI", "${adventure.caloriesBurned} KCAL")
                    }
                }
            }
        }
    }
}

@Composable
fun ShareStatItem(label: String, value: String) {
    Column {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )
        Text(
            text = value,
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
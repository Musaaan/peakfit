package com.musaan0129.peakfit.ui.features.share

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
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
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Preview Postingan",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // KOTAK PREVIEW (Rasio 9:16 untuk IG Story / WA Status)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(9f / 16f)
                    .clip(RoundedCornerShape(16.dp))
                    .drawWithContent {
                        // Merekam kanvas ini menjadi gambar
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
                        // Panggil ShareHelper tanpa langsung onDismiss, agar proses Intent tidak terputus
                        ShareHelper.shareToWhatsApp(
                            context, bitmap, adventure.mountainName, adventure.distanceMeters
                        )
                        onDismiss() // Tutup dialog setelah intent terpanggil
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D3B)) // CoralOrange
            ) {
                Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Bagikan ke WhatsApp", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            TextButton(onClick = onDismiss, modifier = Modifier.padding(top = 8.dp)) {
                Text("Batal", color = Color.Gray)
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1B3B2A)) // Warna dasar hijau gelap
    ) {
        // Dekorasi Ikon Gunung Latar Belakang
        Box(
            modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(150.dp), tint = Color.White.copy(alpha = 0.1f))
        }

        // Overlay Gradient (Gelap di bagian bawah)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.95f)),
                        startY = 300f
                    )
                )
        )

        // Logo Kanan Atas
        Text(
            text = "PEAKFIT",
            color = Color.White,
            fontWeight = FontWeight.Black,
            fontSize = 16.sp,
            letterSpacing = 2.sp,
            modifier = Modifier.align(Alignment.TopEnd).padding(20.dp)
        )

        // Teks dan Data Pendakian
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            // UKURAN FONT DIKECILKAN AGAR NAMA PANJANG MUAT
            Text(
                text = adventure.mountainName.uppercase(),
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                lineHeight = 32.sp
            )

            Text(
                text = "MISI SELESAI • $dateString",
                color = Color(0xFFFF6D3B),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                ShareStatItem("JARAK", "${String.format(indonesiaLocale, "%.1f", adventure.distanceMeters.toDouble() / 1000.0)} KM")
                ShareStatItem("GAIN", "${String.format(indonesiaLocale, "%.0f", adventure.elevationGain.toDouble())} M")
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                ShareStatItem("WAKTU", durationString)
                ShareStatItem("KALORI", "${adventure.caloriesBurned} KCAL")
            }
        }
    }
}

@Composable
fun ShareStatItem(label: String, value: String) {
    Column {
        Text(text = label, color = Color.LightGray, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
        Text(text = value, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
    }
}
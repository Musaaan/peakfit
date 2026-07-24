package com.musaan0129.peakfit.ui.features.listadventure

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.musaan0129.peakfit.data.model.Adventure
import com.musaan0129.peakfit.data.model.AdventureType
import com.musaan0129.peakfit.ui.features.equipment.CoralOrange
import com.musaan0129.peakfit.ui.features.equipment.EmeraldHighlight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListAdventureItem(
    adventure: Adventure,
    surfaceColor: Color,
    textColor: Color,
    onClick: () -> Unit = {}
) {
    val indonesiaLocale = Locale.forLanguageTag("id-ID")

    // Penyesuaian warna ikon agar lebih kontras di dark mode
    val (icon, color, label) = when (adventure.type) {
        AdventureType.CAMPING -> Triple(
            Icons.Default.Home,
            Color(0xFFEF5350), // Merah yang lebih soft untuk dark mode
            "Camping"
        )
        AdventureType.TEKTOK -> Triple(
            Icons.Default.Timer,
            CoralOrange, // Menggunakan warna kustom kita
            "Tek-tok"
        )
        else -> Triple(
            Icons.Default.Terrain,
            EmeraldHighlight, // Menggunakan warna kustom kita
            "Hiking"
        )
    }

    val dateString = try {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", indonesiaLocale)
        sdf.format(Date(adventure.timestamp))
    } catch (_: Exception) { "-" }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp), // Radius lebih besar (Bento style)
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp), // Hilangkan shadow bawaan
        colors = CardDefaults.cardColors(containerColor = surfaceColor), // Gunakan Glassmorphism
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Ikon Kiri
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Info Tengah
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = adventure.mountainName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = textColor // Adaptif terhadap mode gelap/terang
                )

                Spacer(modifier = Modifier.height(4.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(color.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        color = color,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = dateString,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            // Info Kanan (Gain)
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "+${String.format(indonesiaLocale, "%.0f", adventure.elevationGain.toDouble())}m",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = EmeraldHighlight // Mengganti hijau gelap menjadi Emerald agar terlihat di Dark Mode
                )
                Text(
                    text = "Gain",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        }
    }
}
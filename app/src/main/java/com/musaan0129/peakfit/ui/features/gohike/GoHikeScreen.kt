package com.musaan0129.peakfit.ui.features.gohike

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.musaan0129.peakfit.R
import com.musaan0129.peakfit.ui.components.PlannedAdventureCard
import com.musaan0129.peakfit.ui.features.listadventure.ListAdventureViewModel
import com.musaan0129.peakfit.ui.theme.PeakFitTheme
import java.util.Locale

@Composable
fun GoHikeScreen(
    modifier: Modifier = Modifier,
    viewModel: ListAdventureViewModel = viewModel(),
    onNewAdventureClicked: () -> Unit,
    onResumeAdventureClicked: (String) -> Unit
) {
    val allAdventures by viewModel.activities.collectAsState()

    val plannedHike = remember(allAdventures) { allAdventures.find { it.status == "PLANNED" } }
    val completedHikes = remember(allAdventures) { allAdventures.filter { it.status == "COMPLETED" } }

    val totalDistanceKm = completedHikes.sumOf { it.distanceMeters.toDouble() } / 1000.0
    val totalDurationHours = completedHikes.sumOf { it.durationSeconds } / 3600

    val isDark = isSystemInDarkTheme()
    val bgTop = if (isDark) Color(0xFF1B3B2A) else Color(0xFFC8E6C9)
    val bgBottom = if (isDark) Color(0xFF121212) else Color(0xFFF5F5F5)
    val textColorPrimary = if (isDark) Color.White else Color(0xFF1A1A1A)
    val textColorSecondary = if (isDark) Color.White.copy(alpha = 0.7f) else Color.DarkGray
    val cardBgColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.6f)
    val cardBorder = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.1f) else Color.White)
    val accentGreen = if (isDark) Color(0xFF4CAF50) else Color(0xFF2E7D32)
    val iconColor = if (isDark) Color.White else Color(0xFF2E5B48)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(brush = Brush.verticalGradient(colors = listOf(bgTop, bgBottom)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_removebg_preview),
                        contentDescription = "Logo PeakFit",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(50.dp).clip(CircleShape).background(Color.White)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Hi, Pendaki!", color = textColorSecondary, style = MaterialTheme.typography.labelLarge)
                        Text("Siap Berpetualang?", color = textColorPrimary, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }
                IconButton(onClick = { /* TODO */ }, modifier = Modifier.background(cardBgColor, CircleShape)) {
                    Icon(Icons.Outlined.Notifications, contentDescription = "Notifikasi", tint = textColorPrimary)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = cardBgColor),
                shape = RoundedCornerShape(24.dp), border = cardBorder, modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Terrain, contentDescription = null, tint = accentGreen, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "\"Mending naik gunung bersama orang tua, daripada naik jabatan karena orang tua.\"",
                        color = textColorPrimary.copy(alpha = 0.9f), fontStyle = FontStyle.Italic,
                        style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center, lineHeight = 24.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Ringkasan Aktivitas", color = textColorPrimary,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatCard(
                    icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                    label = "Total Jarak",
                    value = String.format(Locale.getDefault(), "%.1f km", totalDistanceKm), // Data Dinamis
                    bgColor = cardBgColor, borderColor = cardBorder, iconTint = iconColor, textColor = textColorPrimary, modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(16.dp))
                StatCard(
                    icon = Icons.Default.Timer,
                    label = "Durasi",
                    value = "$totalDurationHours Jam",
                    bgColor = cardBgColor, borderColor = cardBorder, iconTint = iconColor, textColor = textColorPrimary, modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            if (plannedHike != null) {
                Text("Lanjutkan Persiapan Anda", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(bottom = 8.dp))
                PlannedAdventureCard(
                    adventure = plannedHike,
                    onClickResume = { onResumeAdventureClicked(plannedHike.id) }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            Button(
                onClick = onNewAdventureClicked,
                modifier = Modifier.fillMaxWidth().height(60.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentGreen, contentColor = Color.White),
                shape = CircleShape,
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp, pressedElevation = 4.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (plannedHike != null) "Mulai Pendakian Baru" else "Mulai Petualangan Baru",
                    fontSize = 18.sp, fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
@Composable
fun StatCard(
    icon: ImageVector,
    label: String,
    value: String,
    bgColor: Color,
    borderColor: BorderStroke,
    iconTint: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = bgColor),
        shape = RoundedCornerShape(20.dp),
        border = borderColor
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = value,
                color = textColor,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                color = textColor.copy(alpha = 0.6f),
                fontSize = 14.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GoHikeScreenPreview() {
    PeakFitTheme {
        GoHikeScreen(
            onNewAdventureClicked = {},
            onResumeAdventureClicked = {}
        )
    }
}
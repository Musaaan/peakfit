package com.musaan0129.peakfit.ui.features.gohike

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.musaan0129.peakfit.R
import com.musaan0129.peakfit.data.model.Adventure
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GoHikeScreen(
    modifier: Modifier = Modifier,
    viewModel: AdventureViewModel = viewModel(),
    onPlannedAdventureClicked: (Adventure) -> Unit = {},
    onNewAdventureClicked: () -> Unit
) {
    val isDark = isSystemInDarkTheme()

    // Ambil data dari ViewModel secara realtime
    val plannedAdventures by viewModel.plannedAdventures.collectAsState()
    val totalStats by viewModel.totalStats.collectAsState()

    // Sistem Warna
    val bgTop = if (isDark) Color(0xFF1B3B2A) else Color(0xFFC8E6C9)
    val bgBottom = if (isDark) Color(0xFF121212) else Color(0xFFF5F5F5)
    val textColorPrimary = if (isDark) Color.White else Color(0xFF1A1A1A)
    val textColorSecondary = if (isDark) Color.White.copy(alpha = 0.7f) else Color.DarkGray
    val cardBgColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.6f)
    val cardBorder = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.1f) else Color.White)
    val accentGreen = if (isDark) Color(0xFF4CAF50) else Color(0xFF2E7D32)
    val iconColor = if (isDark) Color.White else Color(0xFF2E5B48)

    // Format nilai
    val totalKm = String.format(Locale.getDefault(), "%.1f km", totalStats.distanceMeters / 1000.0)

    // Konversi detik ke jam dan menit
    val totalJam = totalStats.durationSeconds / 3600
    val totalMenit = (totalStats.durationSeconds % 3600) / 60
    val formattedDuration = if (totalJam > 0) "${totalJam}j ${totalMenit}m" else "${totalMenit}m"

    val totalKaloriFormat = "${totalStats.caloriesBurned} kcal"
    val totalLangkahFormat = "${totalStats.steps}"

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(brush = Brush.verticalGradient(colors = listOf(bgTop, bgBottom)))
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                    Button(
                        onClick = onNewAdventureClicked,
                        modifier = Modifier.fillMaxWidth().height(60.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentGreen,
                            contentColor = Color.White
                        ),
                        shape = CircleShape,
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Mulai Petualangan Baru", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(top = 24.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // --- HEADER ---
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
                }

                Spacer(modifier = Modifier.height(32.dp))

                // --- KARTU MOTIVASI ---
                Card(
                    colors = CardDefaults.cardColors(containerColor = cardBgColor),
                    shape = RoundedCornerShape(24.dp),
                    border = cardBorder,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Terrain, contentDescription = null, tint = accentGreen, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "\"Mending naik gunung bersama orang tua, daripada naik jabatan karena orang tua.\"",
                            color = textColorPrimary.copy(alpha = 0.9f),
                            fontStyle = FontStyle.Italic,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            lineHeight = 24.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // --- SEKSI RENCANA PENDAKIAN (DINAMIS) ---
                val activePlans = plannedAdventures.filter { it.status == "PLANNED" }
                if (activePlans.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Rencana Anda", color = textColorPrimary, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text("${activePlans.size} Rencana", color = accentGreen, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }

                    activePlans.forEach { adventure ->
                        PlannedAdventureCard(
                            adventure = adventure,
                            bgColor = cardBgColor,
                            borderColor = cardBorder,
                            textColor = textColorPrimary,
                            accentColor = accentGreen,
                            onClick = { onPlannedAdventureClicked(adventure) }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }

                // --- RINGKASAN AKTIVITAS KESELURUHAN ---
                Text(
                    text = "Ringkasan Aktivitas",
                    color = textColorPrimary,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                )

                // Baris 1: Jarak & Durasi
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatCard(
                        icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                        label = "Jarak",
                        value = totalKm,
                        bgColor = cardBgColor,
                        borderColor = cardBorder,
                        iconTint = iconColor,
                        textColor = textColorPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    StatCard(
                        icon = Icons.Default.Timer,
                        label = "Waktu",
                        value = formattedDuration,
                        bgColor = cardBgColor,
                        borderColor = cardBorder,
                        iconTint = iconColor,
                        textColor = textColorPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Baris 2: Kalori & Langkah
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatCard(
                        icon = Icons.Default.LocalFireDepartment, // Ikon api
                        label = "Kalori",
                        value = totalKaloriFormat,
                        bgColor = cardBgColor,
                        borderColor = cardBorder,
                        iconTint = Color.Red.copy(alpha = 0.8f),
                        textColor = textColorPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    StatCard(
                        icon = Icons.AutoMirrored.Filled.DirectionsWalk, // Ikon langkah
                        label = "Langkah",
                        value = totalLangkahFormat,
                        bgColor = cardBgColor,
                        borderColor = cardBorder,
                        iconTint = iconColor,
                        textColor = textColorPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun PlannedAdventureCard(
    adventure: Adventure,
    bgColor: Color,
    borderColor: BorderStroke,
    textColor: Color,
    accentColor: Color,
    onClick: () -> Unit
) {
    val indonesiaLocale = Locale("id", "ID")
    val dateFormat = SimpleDateFormat("EEEE, dd MMM yyyy", indonesiaLocale)
    val dateString = if (adventure.timestamp > 0) dateFormat.format(Date(adventure.timestamp)) else "Tanggal belum ditentukan"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = bgColor),
        shape = RoundedCornerShape(20.dp),
        border = borderColor
    ) {
        Row(
            modifier = Modifier.padding(20.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = adventure.mountainName.ifEmpty { "Pendakian Baru" },
                    color = textColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = dateString,
                        color = textColor.copy(alpha = 0.8f),
                        fontSize = 13.sp
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(accentColor.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Mulai Rencana",
                    tint = accentColor
                )
            }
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
            modifier = Modifier.padding(16.dp), // Dikurangi sedikit agar muat 4 card
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = value,
                color = textColor,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp // Sedikit dikecilkan agar tidak terpotong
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
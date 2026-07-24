package com.musaan0129.peakfit.ui.features.listadventure

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.musaan0129.peakfit.data.model.Adventure
import com.musaan0129.peakfit.ui.components.AdventureDetailSheet
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListAdventureScreen(
    viewModel: ListAdventureViewModel = viewModel()
) {
    val adventures by viewModel.activities.collectAsState()
    var selectedAdventure by remember { mutableStateOf<Adventure?>(null) }
    var showSheet by remember { mutableStateOf(false) }

    // --- TEMA DINAMIS ---
    val isDark = isSystemInDarkTheme()
    val bgTop = if (isDark) Color(0xFF1B3B2A) else Color(0xFFC8E6C9)
    val bgBottom = if (isDark) Color(0xFF121212) else Color(0xFFF5F5F5)
    val textColorPrimary = if (isDark) Color.White else Color(0xFF1A1A1A)

    // Warna Kartu (Glassmorphism)
    val cardBgColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.6f)
    val cardBorder = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.1f) else Color.White)
    val accentOrange = Color(0xFFFF6D3B)
    val accentGreen = if (isDark) Color(0xFF4CAF50) else Color(0xFF2E7D32)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Riwayat Pendakian", fontWeight = FontWeight.Bold, fontSize = 24.sp)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = textColorPrimary
                )
            )
        },
        containerColor = Color.Transparent // Agar Background Box tembus
    ) { innerPadding ->
        // Latar Belakang Gradien Utama
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
                .padding(innerPadding)
        ) {
            if (adventures.isEmpty()) {
                // Tampilan Kosong (Empty State) yang Modern
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(RoundedCornerShape(32.dp))
                            .background(cardBgColor)
                            .border(cardBorder, RoundedCornerShape(32.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(64.dp), tint = accentGreen.copy(alpha = 0.5f))
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Belum ada jejak",
                        color = textColorPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    Text(
                        text = "Mulai petualangan pertamamu sekarang!",
                        color = textColorPrimary.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(adventures) { adventure ->
                        ListAdventureItem(
                            adventure = adventure,
                            cardBgColor = cardBgColor,
                            cardBorder = cardBorder,
                            textColorPrimary = textColorPrimary,
                            accentOrange = accentOrange,
                            accentGreen = accentGreen,
                            onClick = {
                                selectedAdventure = adventure
                                showSheet = true
                            }
                        )
                    }
                }
            }

            if (showSheet && selectedAdventure != null) {
                AdventureDetailSheet(
                    adventure = selectedAdventure!!,
                    onDismiss = {
                        showSheet = false
                        selectedAdventure = null
                    }
                )
            }
        }
    }
}

@Composable
fun ListAdventureItem(
    adventure: Adventure,
    cardBgColor: Color,
    cardBorder: BorderStroke,
    textColorPrimary: Color,
    accentOrange: Color,
    accentGreen: Color,
    onClick: () -> Unit
) {
    val indonesiaLocale = Locale("id", "ID")
    val dateFormat = SimpleDateFormat("dd MMM yyyy", indonesiaLocale)
    val dateString = if (adventure.timestamp > 0) dateFormat.format(Date(adventure.timestamp)) else "-"

    val hours = adventure.durationSeconds / 3600
    val minutes = (adventure.durationSeconds % 3600) / 60
    val timeString = if (hours > 0) "${hours}j ${minutes}m" else "${minutes}m"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBgColor),
        border = cardBorder,
        elevation = CardDefaults.cardElevation(0.dp) // Efek flat glass
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Header: Tanggal & Tipe
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateString,
                    color = accentOrange,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(accentGreen.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = adventure.type.name,
                        color = accentGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Nama Gunung
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = adventure.mountainName,
                    color = textColorPrimary,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                    contentDescription = "Detail",
                    tint = textColorPrimary.copy(alpha = 0.3f),
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Bento Grid Statistik
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatItemCompact(
                    icon = Icons.Default.DirectionsWalk,
                    value = String.format(indonesiaLocale, "%.1f km", adventure.distanceMeters / 1000.0),
                    textColor = textColorPrimary
                )
                StatItemCompact(
                    icon = Icons.Default.Terrain,
                    value = "${adventure.elevationGain.toInt()} m",
                    textColor = textColorPrimary
                )
                StatItemCompact(
                    icon = Icons.Default.Timer,
                    value = timeString,
                    textColor = textColorPrimary
                )
                StatItemCompact(
                    icon = Icons.Default.LocalFireDepartment,
                    value = "${adventure.caloriesBurned}",
                    textColor = textColorPrimary
                )
            }
        }
    }
}

@Composable
fun StatItemCompact(icon: ImageVector, value: String, textColor: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = textColor.copy(alpha = 0.5f),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = value,
            color = textColor,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
        )
    }
}
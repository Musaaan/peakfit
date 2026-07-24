package com.musaan0129.peakfit.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Height
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.musaan0129.peakfit.data.model.Adventure
import com.musaan0129.peakfit.ui.features.share.ShareAdventureDialog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdventureDetailSheet(
    adventure: Adventure,
    onDismiss: () -> Unit
) {
    val scrollState = rememberScrollState()
    var showShareDialog by remember { mutableStateOf(false) }

    val indonesiaLocale = Locale("id", "ID")

    val formattedDate = remember(adventure.timestamp) {
        val sdf = SimpleDateFormat("EEEE, dd MMMM yyyy", indonesiaLocale)
        if (adventure.timestamp > 0) sdf.format(Date(adventure.timestamp)) else "-"
    }

    val durationFormatted = remember(adventure.durationSeconds) {
        val hours = adventure.durationSeconds / 3600
        val minutes = (adventure.durationSeconds % 3600) / 60
        if (hours > 0) "${hours}j ${minutes}m" else "${minutes}m"
    }

    // --- TEMA DINAMIS ---
    val isDark = isSystemInDarkTheme()
    val sheetBgColor = if (isDark) Color(0xFF121212) else Color(0xFFF9F9F9)
    val textColorPrimary = if (isDark) Color.White else Color(0xFF1A1A1A)
    val textColorSecondary = if (isDark) Color.LightGray else Color.DarkGray

    // Warna Kartu (Glassmorphism / Flat)
    val cardBgColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 1f)
    val cardBorder = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.1f) else Color(0xFFE0E0E0))
    val accentOrange = Color(0xFFFF6D3B)
    val accentGreen = if (isDark) Color(0xFF4CAF50) else Color(0xFF2E7D32)

    val context = LocalContext.current

    // Mendapatkan ID Resource Drawable dari string nama file
    val imageResId = remember(adventure.photoUrl) {
        val resName = adventure.photoUrl ?: ""
        context.resources.getIdentifier(resName, "drawable", context.packageName)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = sheetBgColor,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(bottom = 32.dp)
        ) {
            // --- HEADER GAMBAR ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(cardBgColor)
                    .border(cardBorder, RoundedCornerShape(24.dp))
            ) {
                // seperti ini cara pemanggilan gambar yang sudah sesuai
                if (imageResId != 0) {
                    Image(
                        painter = painterResource(id = imageResId),
                        contentDescription = "Foto Cover",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (!adventure.photoUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = adventure.photoUrl,
                        contentDescription = "Foto Cover",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Terrain,
                        contentDescription = null,
                        modifier = Modifier
                            .size(80.dp)
                            .align(Alignment.Center),
                        tint = textColorPrimary.copy(alpha = 0.2f)
                    )
                }

                // Label Tipe Pendakian (Senada dengan List Screen)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .clip(RoundedCornerShape(50))
                        .background(accentGreen.copy(alpha = 0.9f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = adventure.type.name,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- JUDUL DAN TANGGAL ---
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    text = adventure.mountainName,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = textColorPrimary
                )
                Text(
                    text = formattedDate,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = accentOrange,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 24.dp, horizontal = 24.dp),
                thickness = DividerDefaults.Thickness,
                color = textColorPrimary.copy(alpha = 0.1f)
            )

            Text(
                text = "Statistik Perjalanan",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = textColorPrimary,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
            )

            // --- GRID STATISTIK ---
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(Modifier.fillMaxWidth()) {
                    StatBox(
                        icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                        label = "Jarak",
                        value = "${String.format(indonesiaLocale, "%.1f", adventure.distanceMeters.toDouble() / 1000.0)} km",
                        cardBgColor = cardBgColor,
                        cardBorder = cardBorder,
                        textColorPrimary = textColorPrimary,
                        textColorSecondary = textColorSecondary,
                        accentColor = accentGreen,
                        modifier = Modifier.weight(1f)
                    )
                    StatBox(
                        icon = Icons.Default.AccessTime,
                        label = "Durasi",
                        value = durationFormatted,
                        cardBgColor = cardBgColor,
                        cardBorder = cardBorder,
                        textColorPrimary = textColorPrimary,
                        textColorSecondary = textColorSecondary,
                        accentColor = accentGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth()) {
                    StatBox(
                        icon = Icons.Default.LocalFireDepartment,
                        label = "Kalori",
                        value = "${adventure.caloriesBurned} kcal",
                        cardBgColor = cardBgColor,
                        cardBorder = cardBorder,
                        textColorPrimary = textColorPrimary,
                        textColorSecondary = textColorSecondary,
                        accentColor = accentOrange,
                        modifier = Modifier.weight(1f)
                    )
                    StatBox(
                        icon = Icons.Default.Height,
                        label = "Langkah",
                        value = "${adventure.steps}",
                        cardBgColor = cardBgColor,
                        cardBorder = cardBorder,
                        textColorPrimary = textColorPrimary,
                        textColorSecondary = textColorSecondary,
                        accentColor = accentGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth()) {
                    StatBox(
                        icon = Icons.Default.Terrain,
                        label = "Ketinggian Puncak",
                        value = "${adventure.peakElevation.toInt()} mdpl",
                        cardBgColor = cardBgColor,
                        cardBorder = cardBorder,
                        textColorPrimary = textColorPrimary,
                        textColorSecondary = textColorSecondary,
                        accentColor = accentGreen,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- TOMBOL SHARE ---
            Button(
                onClick = { showShareDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentOrange,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Bagikan",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Bagikan Pencapaian", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showShareDialog) {
        ShareAdventureDialog(
            adventure = adventure,
            onDismiss = { showShareDialog = false }
        )
    }
}

@Composable
fun StatBox(
    icon: ImageVector,
    label: String,
    value: String,
    cardBgColor: Color,
    cardBorder: BorderStroke,
    textColorPrimary: Color,
    textColorSecondary: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .padding(8.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(cardBgColor)
            .border(cardBorder, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column(horizontalAlignment = Alignment.Start) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = value,
                color = textColorPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                color = textColorSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}
package com.musaan0129.peakfit.ui.features.achievement

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Height
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.musaan0129.peakfit.ui.features.gohike.AdventureViewModel
import com.musaan0129.peakfit.ui.features.profile.AppViewModel

@Composable
fun CaloriesScreen(
    modifier: Modifier = Modifier,
    adventureViewModel: AdventureViewModel = viewModel(),
    appViewModel: AppViewModel = viewModel() // Inject AppViewModel
) {
    val isDark = isSystemInDarkTheme()

    // Sistem Warna Peak Fit
    val bgTop = if (isDark) Color(0xFF1B3B2A) else Color(0xFFC8E6C9)
    val bgBottom = if (isDark) Color(0xFF121212) else Color(0xFFF5F5F5)
    val textColorPrimary = if (isDark) Color.White else Color(0xFF1A1A1A)
    val cardBgColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.6f)
    val cardBorder = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.1f) else Color.White)
    val accentGreen = if (isDark) Color(0xFF4CAF50) else Color(0xFF2E7D32)

    // Data dari ViewModel
    val totalStats by adventureViewModel.totalStats.collectAsState()
    val totalKm = totalStats.distanceMeters / 1000.0

    // Data Fisik dari Firestore
    val beratBadan by appViewModel.beratBadan.collectAsState()
    val tinggiBadan by appViewModel.tinggiBadan.collectAsState()

    // Pastikan AppViewModel Anda memiliki StateFlow untuk bebanBawaan,
    // jika belum, sementara kita bisa mock default 0.0 di ViewModel Anda
    val bebanBawaan by appViewModel.bebanBawaan.collectAsState()

    // State untuk memunculkan Dialog Edit
    var showEditDialog by remember { mutableStateOf(false) }

    // Kalkulasi BMI
    val bmi = if (tinggiBadan > 0) beratBadan / ((tinggiBadan / 100) * (tinggiBadan / 100)) else 0.0
    val bmiStatus = when {
        bmi == 0.0 -> "Data Kosong"
        bmi < 18.5 -> "Kurus"
        bmi < 24.9 -> "Normal"
        bmi < 29.9 -> "Gemuk"
        else -> "Obesitas"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(brush = Brush.verticalGradient(colors = listOf(bgTop, bgBottom)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- HEADER ---
            Text(
                text = "Profil Fisik",
                style = MaterialTheme.typography.headlineMedium,
                color = textColorPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)
            )

            // --- KARTU DATA DIRI ---
            Card(
                colors = CardDefaults.cardColors(containerColor = cardBgColor),
                shape = RoundedCornerShape(24.dp),
                border = cardBorder,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Kondisi & Beban",
                            style = MaterialTheme.typography.titleMedium,
                            color = textColorPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { showEditDialog = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = accentGreen)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Menggunakan Grid 2x2 agar 4 item terlihat rapi
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        PhysicalStatItem(icon = Icons.Default.Height, value = "${tinggiBadan.toInt()} cm", label = "Tinggi", textColor = textColorPrimary, iconTint = accentGreen)
                        PhysicalStatItem(icon = Icons.Default.MonitorWeight, value = "${beratBadan.toInt()} kg", label = "Berat Badan", textColor = textColorPrimary, iconTint = accentGreen)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        PhysicalStatItem(icon = Icons.Default.Backpack, value = "${bebanBawaan} kg", label = "Beban Tas", textColor = textColorPrimary, iconTint = accentGreen)
                        PhysicalStatItem(icon = Icons.Default.AccessibilityNew, value = bmiStatus, label = "BMI", textColor = textColorPrimary, iconTint = accentGreen)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- HEADER PENCAPAIAN ---
            Text(
                text = "Pencapaian Anda",
                style = MaterialTheme.typography.titleLarge,
                color = textColorPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                textAlign = TextAlign.Start
            )

            // --- KARTU BADGE ---
            BadgeCard(
                title = "Pemula",
                description = "Telah memulai petualangan pertama di alam.",
                icon = Icons.Default.Star,
                isUnlocked = totalKm > 0.0,
                progress = if (totalKm > 0) 1f else 0f,
                target = "Selesaikan 1 Pendakian",
                cardBgColor = cardBgColor,
                borderColor = cardBorder,
                textColor = textColorPrimary,
                accentColor = accentGreen
            )

            Spacer(modifier = Modifier.height(16.dp))

            BadgeCard(
                title = "Penjelajah",
                description = "Menempuh total jarak lebih dari 50 KM.",
                icon = Icons.Default.FitnessCenter,
                isUnlocked = totalKm >= 50.0,
                progress = (totalKm / 50.0).toFloat().coerceIn(0f, 1f),
                target = "${totalKm.toInt()} / 50 KM",
                cardBgColor = cardBgColor,
                borderColor = cardBorder,
                textColor = textColorPrimary,
                accentColor = accentGreen
            )

            Spacer(modifier = Modifier.height(16.dp))

            BadgeCard(
                title = "Adventurer",
                description = "Luar biasa! Menempuh total jarak 200 KM.",
                icon = Icons.Default.EmojiEvents,
                isUnlocked = totalKm >= 200.0,
                progress = (totalKm / 200.0).toFloat().coerceIn(0f, 1f),
                target = "${totalKm.toInt()} / 200 KM",
                cardBgColor = cardBgColor,
                borderColor = cardBorder,
                textColor = textColorPrimary,
                accentColor = accentGreen
            )

            Spacer(modifier = Modifier.height(32.dp))
        }

        // --- DIALOG EDIT DATA ---
        if (showEditDialog) {
            EditPhysicalProfileDialog(
                currentBerat = beratBadan,
                currentTinggi = tinggiBadan,
                currentBeban = bebanBawaan, // Parameter baru
                onDismiss = { showEditDialog = false },
                onSave = { newBerat, newTinggi, newBeban ->
                    appViewModel.updatePhysicalProfile(newBerat, newTinggi, newBeban) {
                        showEditDialog = false
                    }
                }
            )
        }
    }
}

@Composable
fun EditPhysicalProfileDialog(
    currentBerat: Double,
    currentTinggi: Double,
    currentBeban: Double,
    onDismiss: () -> Unit,
    onSave: (Double, Double, Double) -> Unit // Update parameter lambda
) {
    var beratInput by remember { mutableStateOf(currentBerat.toString()) }
    var tinggiInput by remember { mutableStateOf(currentTinggi.toString()) }
    var bebanInput by remember { mutableStateOf(currentBeban.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Edit Kondisi & Beban") },
        text = {
            Column {
                OutlinedTextField(
                    value = tinggiInput,
                    onValueChange = { tinggiInput = it },
                    label = { Text("Tinggi Badan (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = beratInput,
                    onValueChange = { beratInput = it },
                    label = { Text("Berat Badan (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = bebanInput,
                    onValueChange = { bebanInput = it },
                    label = { Text("Berat Tas / Bawaan (kg)") },
                    placeholder = { Text("Default: 0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val berat = beratInput.toDoubleOrNull() ?: currentBerat
                    val tinggi = tinggiInput.toDoubleOrNull() ?: currentTinggi
                    val beban = bebanInput.toDoubleOrNull() ?: currentBeban
                    onSave(berat, tinggi, beban)
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
fun PhysicalStatItem(
    icon: ImageVector,
    value: String,
    label: String,
    textColor: Color,
    iconTint: Color
) {
    Column(
        modifier = Modifier.width(80.dp), // Beri lebar tetap agar rata di grid
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = value, color = textColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(text = label, color = textColor.copy(alpha = 0.7f), fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun BadgeCard(
    title: String,
    description: String,
    icon: ImageVector,
    isUnlocked: Boolean,
    progress: Float,
    target: String,
    cardBgColor: Color,
    borderColor: BorderStroke,
    textColor: Color,
    accentColor: Color
) {
    val alphaColor = if (isUnlocked) 1f else 0.4f

    Card(
        colors = CardDefaults.cardColors(containerColor = cardBgColor),
        shape = RoundedCornerShape(20.dp),
        border = borderColor,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(if (isUnlocked) accentColor.copy(alpha = 0.2f) else Color.Gray.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isUnlocked) icon else Icons.Default.WorkspacePremium,
                    contentDescription = null,
                    tint = if (isUnlocked) accentColor else Color.Gray,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = textColor.copy(alpha = alphaColor),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    color = textColor.copy(alpha = alphaColor - 0.2f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Progress Bar
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (isUnlocked) accentColor else Color.Gray,
                        trackColor = Color.Gray.copy(alpha = 0.3f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = target,
                        color = textColor.copy(alpha = alphaColor),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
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
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.filled.*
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
    appViewModel: AppViewModel = viewModel()
) {
    val isDark = isSystemInDarkTheme()

    val bgTop = if (isDark) Color(0xFF1B3B2A) else Color(0xFFC8E6C9)
    val bgBottom = if (isDark) Color(0xFF121212) else Color(0xFFF5F5F5)
    val textColorPrimary = if (isDark) Color.White else Color(0xFF1A1A1A)
    val cardBgColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.6f)
    val cardBorder = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.1f) else Color.White)
    val accentGreen = if (isDark) Color(0xFF4CAF50) else Color(0xFF2E7D32)

    val totalStats by adventureViewModel.totalStats.collectAsState()

    val beratBadan by appViewModel.beratBadan.collectAsState()
    val tinggiBadan by appViewModel.tinggiBadan.collectAsState()
    val bebanBawaan by appViewModel.bebanBawaan.collectAsState()

    var showEditDialog by remember { mutableStateOf(false) }

    val bmi = if (tinggiBadan > 0) beratBadan / ((tinggiBadan / 100) * (tinggiBadan / 100)) else 0.0
    val bmiStatus = when {
        bmi == 0.0 -> "Data Kosong"
        bmi < 18.5 -> "Kurus"
        bmi < 24.9 -> "Normal"
        bmi < 29.9 -> "Gemuk"
        else -> "Obesitas"
    }

    val totalHikes = totalStats.totalHikes
    val totalCalories = totalStats.caloriesBurned.toDouble()
    val totalPlans = totalStats.totalPlans
    val completedRoutes = totalStats.completedRoutes
    Box(
        modifier = modifier.fillMaxSize().background(brush = Brush.verticalGradient(colors = listOf(bgTop, bgBottom)))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Profil Fisik", style = MaterialTheme.typography.headlineMedium, color = textColorPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp, bottom = 24.dp))

            Card(colors = CardDefaults.cardColors(containerColor = cardBgColor), shape = RoundedCornerShape(24.dp), border = cardBorder, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Kondisi & Beban", style = MaterialTheme.typography.titleMedium, color = textColorPrimary, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { showEditDialog = true }) { Icon(Icons.Default.Edit, contentDescription = "Edit", tint = accentGreen) }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        PhysicalStatItem(Icons.Default.Height, "${tinggiBadan.toInt()} cm", "Tinggi", textColorPrimary, accentGreen)
                        PhysicalStatItem(Icons.Default.MonitorWeight, "${beratBadan.toInt()} kg", "Berat Badan", textColorPrimary, accentGreen)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        PhysicalStatItem(Icons.Default.Backpack, String.format("%.1f kg", bebanBawaan), "Beban Tas", textColorPrimary, accentGreen)
                        PhysicalStatItem(Icons.Default.AccessibilityNew, bmiStatus, "BMI", textColorPrimary, accentGreen)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // =================================================================
            // DAFTAR ACHIEVEMENT BADGES
            // =================================================================

            Text("Pencapaian Anda", style = MaterialTheme.typography.titleLarge, color = textColorPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), textAlign = TextAlign.Start)

            // --- KATEGORI: PENDAKIAN ---
            Text("Kuantitas Pendakian", style = MaterialTheme.typography.labelLarge, color = accentGreen, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), textAlign = TextAlign.Start)

            BadgeCard("Langkah Pertama", "Menyelesaikan 1 pendakian.",
                Icons.AutoMirrored.Filled.DirectionsWalk, totalHikes >= 1, (totalHikes / 1f).coerceIn(0f, 1f), "$totalHikes / 1", cardBgColor, cardBorder, textColorPrimary, accentGreen)
            Spacer(modifier = Modifier.height(12.dp))

            BadgeCard("Pendaki Giat", "Menyelesaikan 3 pendakian.", Icons.Default.Hiking, totalHikes >= 3, (totalHikes / 3f).coerceIn(0f, 1f), "$totalHikes / 3", cardBgColor, cardBorder, textColorPrimary, accentGreen)
            Spacer(modifier = Modifier.height(12.dp))

            BadgeCard("Veteran Gunung", "Menyelesaikan 5 pendakian.", Icons.Default.Landscape, totalHikes >= 5, (totalHikes / 5f).coerceIn(0f, 1f), "$totalHikes / 5", cardBgColor, cardBorder, textColorPrimary, accentGreen)

            Spacer(modifier = Modifier.height(24.dp))

            // --- KATEGORI: KALORI ---
            Text("Kebugaran & Kalori", style = MaterialTheme.typography.labelLarge, color = accentGreen, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), textAlign = TextAlign.Start)

            BadgeCard("Pemanasan", "Membakar 200 kalori.", Icons.Default.LocalFireDepartment, totalCalories >= 200, (totalCalories / 200f).toFloat().coerceIn(0f, 1f), "${totalCalories.toInt()} / 200", cardBgColor, cardBorder, textColorPrimary, accentGreen)
            Spacer(modifier = Modifier.height(12.dp))

            BadgeCard("Pembakar Lemak", "Membakar 600 kalori.", Icons.Default.Whatshot, totalCalories >= 600, (totalCalories / 600f).toFloat().coerceIn(0f, 1f), "${totalCalories.toInt()} / 600", cardBgColor, cardBorder, textColorPrimary, accentGreen)
            Spacer(modifier = Modifier.height(12.dp))

            BadgeCard("Mesin Kalori", "Membakar 1000 kalori.", Icons.Default.FitnessCenter, totalCalories >= 1000, (totalCalories / 1000f).toFloat().coerceIn(0f, 1f), "${totalCalories.toInt()} / 1000", cardBgColor, cardBorder, textColorPrimary, accentGreen)

            Spacer(modifier = Modifier.height(24.dp))

            // --- KATEGORI: UNIK & KHUSUS ---
            Text("Pencapaian Unik", style = MaterialTheme.typography.labelLarge, color = accentGreen, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), textAlign = TextAlign.Start)

            val isFitComplete = completedRoutes.any { it.contains("fakultas ilmu terapan", ignoreCase = true) }
            BadgeCard("Semangat Kuliah", "Menyelesaikan rute Fakultas Ilmu Terapan.", Icons.Default.School, isFitComplete, if (isFitComplete) 1f else 0f, if (isFitComplete) "Selesai" else "Belum", cardBgColor, cardBorder, textColorPrimary, accentGreen)
            Spacer(modifier = Modifier.height(12.dp))

            val isSangarComplete = completedRoutes.any { it.contains("sangar", ignoreCase = true) }
            BadgeCard("Sangar", "Menyelesaikan rute pendakian Sangar.", Icons.Default.Terrain, isSangarComplete, if (isSangarComplete) 1f else 0f, if (isSangarComplete) "Selesai" else "Belum", cardBgColor, cardBorder, textColorPrimary, accentGreen)
            Spacer(modifier = Modifier.height(12.dp))

            BadgeCard("Wacana", "Membuat 5 rencana pendakian.",
                Icons.AutoMirrored.Filled.EventNote, totalPlans >= 5, (totalPlans / 5f).coerceIn(0f, 1f), "$totalPlans / 5", cardBgColor, cardBorder, textColorPrimary, accentGreen)

            Spacer(modifier = Modifier.height(32.dp)) // Jarak bawah agar aman dari navigasi
        }

        if (showEditDialog) {
            EditPhysicalProfileDialog(
                currentBerat = beratBadan,
                currentTinggi = tinggiBadan,
                onDismiss = { showEditDialog = false },
                onSave = { newBerat, newTinggi ->
                    appViewModel.updatePhysicalProfile(newBerat, newTinggi, bebanBawaan) {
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
    onDismiss: () -> Unit,
    onSave: (Double, Double) -> Unit
) {
    var beratInput by remember { mutableStateOf(currentBerat.toString()) }
    var tinggiInput by remember { mutableStateOf(currentTinggi.toString()) }

    val isDark = isSystemInDarkTheme()
    val accentGreen = if (isDark) Color(0xFF4CAF50) else Color(0xFF2E7D32)
    val infoBgColor = if (isDark) Color(0xFF1B3B2A).copy(alpha = 0.5f) else Color(0xFFE8F5E9)
    val infoTextColor = if (isDark) Color.White.copy(alpha = 0.8f) else Color.DarkGray

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Edit Kondisi Fisik") },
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
                Spacer(modifier = Modifier.height(20.dp))

                // --- KOTAK INFORMASI OTOMATISASI BEBAN BAWAAN ---
                Card(
                    colors = CardDefaults.cardColors(containerColor = infoBgColor),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Info",
                            tint = accentGreen,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Beban Tas kini dihitung otomatis berdasarkan perlengkapan yang Anda pilih di menu Persiapan Alat.",
                            style = MaterialTheme.typography.bodySmall,
                            color = infoTextColor,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val berat = beratInput.toDoubleOrNull() ?: currentBerat
                    val tinggi = tinggiInput.toDoubleOrNull() ?: currentTinggi
                    onSave(berat, tinggi)
                },
                colors = ButtonDefaults.buttonColors(containerColor = accentGreen)
            ) {
                Text("Simpan", fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = Color.Gray)
            }
        },
        shape = RoundedCornerShape(20.dp)
    )
}

@Composable
fun PhysicalStatItem(icon: ImageVector, value: String, label: String, textColor: Color, iconTint: Color) {
    Column(modifier = Modifier.width(80.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(iconTint.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) { Icon(imageVector = icon, contentDescription = null, tint = iconTint) }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = value, color = textColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(text = label, color = textColor.copy(alpha = 0.7f), fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun BadgeCard(title: String, description: String, icon: ImageVector, isUnlocked: Boolean, progress: Float, target: String, cardBgColor: Color, borderColor: BorderStroke, textColor: Color, accentColor: Color) {
    val alphaColor = if (isUnlocked) 1f else 0.4f
    Card(colors = CardDefaults.cardColors(containerColor = cardBgColor), shape = RoundedCornerShape(20.dp), border = borderColor, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(20.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(60.dp).clip(CircleShape).background(if (isUnlocked) accentColor.copy(alpha = 0.2f) else Color.Gray.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                Icon(imageVector = if (isUnlocked) icon else Icons.Default.WorkspacePremium, contentDescription = null, tint = if (isUnlocked) accentColor else Color.Gray, modifier = Modifier.size(32.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, color = textColor.copy(alpha = alphaColor), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = description, color = textColor.copy(alpha = alphaColor - 0.2f), fontSize = 13.sp, lineHeight = 18.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)), color = if (isUnlocked) accentColor else Color.Gray, trackColor = Color.Gray.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = target, color = textColor.copy(alpha = alphaColor), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
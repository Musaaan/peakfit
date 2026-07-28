package com.musaan0129.peakfit.ui.features.equipment

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.musaan0129.peakfit.data.model.EquipmentItem
import com.musaan0129.peakfit.ui.features.gohike.AdventureViewModel
import com.musaan0129.peakfit.ui.features.profile.AppViewModel // Pastikan ini di-import

val CoralOrange = Color(0xFFFF6B35)
val GlassSurfaceDark = Color(0xFF2D372E).copy(alpha = 0.7f)
val GlassSurfaceLight = Color(0xFFF0F4F1).copy(alpha = 0.8f)
val EmeraldHighlight = Color(0xFF2A9D8F)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HikingEquipmentScreen(
    mountainName: String?,
    adventureId: String? = null,
    isPlanningMode: Boolean,
    onNavigateBack: () -> Unit,
    onSavePlan: () -> Unit,
    onStartHike: () -> Unit,
    adventureViewModel: AdventureViewModel = viewModel(),
    appViewModel: AppViewModel = viewModel()
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        if (adventureViewModel.currentEquipment.isEmpty()) {
            adventureViewModel.loadEquipmentForAdventure(adventureId, isPlanningMode)
        }
    }

    val equipmentList = adventureViewModel.currentEquipment
    val essentialItems = equipmentList.filter { it.isEssential }
    val optionalItems = equipmentList.filter { !it.isEssential }
    val isCamping = adventureViewModel.isCampingMode

    // --- KALKULASI OTOMATIS BEBAN BAWAAN ---
    val totalWeight = equipmentList.filter { it.isChecked }.sumOf { it.weightKg }

    val isSystemInDarkTheme = isSystemInDarkTheme()
    val surfaceColor = if (isSystemInDarkTheme) GlassSurfaceDark else GlassSurfaceLight
    val textColor = if (isSystemInDarkTheme) Color.White else Color.Black
    val dividerColor = if (isSystemInDarkTheme) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.1f)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Persiapan Alat", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        bottomBar = {
            Surface(
                color = if (isSystemInDarkTheme) Color(0xFF121212) else Color.White,
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Indikator Berat Total
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Estimasi Beban Tas:", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                        Text(String.format("%.1f Kg", totalWeight), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = textColor)
                    }

                    // Logika Tombol Tergantung Flow (Rencana vs Mendaki)
                    Button(
                        onClick = {
                            // Update beban bawaan ke profil secara otomatis setiap kali menekan tombol ini
                            val currentTinggi = appViewModel.tinggiBadan.value
                            val currentBerat = appViewModel.beratBadan.value
                            appViewModel.updatePhysicalProfile(currentBerat, currentTinggi, totalWeight) {}

                            if (isPlanningMode) {
                                // Jika mode Rencana, BISA SIMPAN meskipun belum centang semua
                                onSavePlan()
                                Toast.makeText(context, "Rencana Tersimpan!", Toast.LENGTH_SHORT).show()
                            } else {
                                // Jika mode Langsung Mendaki / Lanjut dari rencana, VALIDASI KETAT
                                if (adventureViewModel.validateEquipment()) {
                                    onStartHike()
                                } else {
                                    val message = if (isCamping) "Peralatan wajib camping belum lengkap!" else "Peralatan wajib tek-tok belum lengkap!"
                                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = if (isPlanningMode) EmeraldHighlight else CoralOrange)
                    ) {
                        Text(
                            text = if (isPlanningMode) "SIMPAN RENCANA" else "SIAP MENDAKI",
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(Modifier.padding(vertical = 8.dp)) {
                    Text(mountainName ?: "Pilih Destinasi", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = textColor)
                    Spacer(Modifier.height(4.dp))
                    Text("Peralatan yang dicentang akan otomatis masuk ke perhitungan Kalori.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    Spacer(Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(16.dp)).background(surfaceColor).padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val tektokBgColor by animateColorAsState(if (!isCamping) EmeraldHighlight else Color.Transparent, label = "tektok")
                        val campingBgColor by animateColorAsState(if (isCamping) EmeraldHighlight else Color.Transparent, label = "camping")

                        Box(modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(12.dp)).background(tektokBgColor).clickable { adventureViewModel.setTripMode(false) }, contentAlignment = Alignment.Center) {
                            Text("Tek-Tok (1 Hari)", color = if (!isCamping) Color.White else Color.Gray, fontWeight = FontWeight.Bold)
                        }
                        Box(modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(12.dp)).background(campingBgColor).clickable { adventureViewModel.setTripMode(true) }, contentAlignment = Alignment.Center) {
                            Text("Camping (Inap)", color = if (isCamping) Color.White else Color.Gray, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Text("PERLENGKAPAN WAJIB (${essentialItems.count { it.isChecked }}/${essentialItems.size})", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = CoralOrange, modifier = Modifier.padding(top = 16.dp, bottom = 4.dp))
            }
            items(essentialItems) { item ->
                ExpandableEquipmentCard(
                    item = item, surfaceColor = surfaceColor, textColor = textColor, dividerColor = dividerColor,
                    onCheckedChange = { adventureViewModel.toggleEquipmentCheck(item.id, it) }
                )
            }

            if (optionalItems.isNotEmpty()) {
                item {
                    Text("OPSIONAL", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.Gray, modifier = Modifier.padding(top = 16.dp, bottom = 4.dp))
                }
                items(optionalItems) { item ->
                    ExpandableEquipmentCard(
                        item = item, surfaceColor = surfaceColor, textColor = textColor, dividerColor = dividerColor,
                        onCheckedChange = { adventureViewModel.toggleEquipmentCheck(item.id, it) }
                    )
                }
            }
        }
    }
}

// ... Sisanya biarkan sama seperti ExpandableEquipmentCard yang sudah kita buat sebelumnya ...

@Composable
fun ExpandableEquipmentCard(
    item: EquipmentItem,
    surfaceColor: Color,
    textColor: Color,
    dividerColor: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { expanded = !expanded }
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = item.isChecked,
                    onCheckedChange = { onCheckedChange(it) },
                    colors = CheckboxDefaults.colors(
                        checkedColor = EmeraldHighlight,
                        uncheckedColor = Color.Gray
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = if (item.isChecked) FontWeight.Normal else FontWeight.Bold
                        ),
                        color = textColor
                    )
                    if (item.isEssential) {
                        Text("Wajib dibawa", style = MaterialTheme.typography.labelSmall, color = CoralOrange)
                    }
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Tutup detail" else "Lihat detail",
                    tint = Color.Gray
                )
            }

            if (expanded) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = dividerColor)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    // --- Tampilan Gambar ---
                    if (item.imageResId != null) {
                        Image(
                            painter = painterResource(id = item.imageResId),
                            contentDescription = "Gambar ${item.name}",
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        // Placeholder jika tidak ada gambar
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Gray.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Image, contentDescription = null, tint = Color.Gray)
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // --- Tampilan Informasi (Deskripsi & Harga) ---
                    Column {
                        val descText = item.description.ifBlank { "Detail mengenai peralatan ini belum tersedia." }
                        Text(
                            text = descText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = textColor.copy(alpha = 0.8f)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        val priceText = item.priceRange.ifBlank { "-" }
                        if (priceText != "-") {
                            Text(
                                text = "Kisaran: $priceText",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldHighlight // Menggunakan EmeraldHighlight (Hijau) agar terlihat seperti nominal harga
                            )
                        }
                    }
                }
            }
        }
    }
}
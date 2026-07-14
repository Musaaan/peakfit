package com.musaan0129.peakfit.ui.features.equipment

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.musaan0129.peakfit.data.model.EquipmentItem
import com.musaan0129.peakfit.ui.features.gohike.AdventureViewModel

// --- Palet Warna Kustom ---
val CoralOrange = Color(0xFFFF6B35)
val GlassSurfaceDark = Color(0xFF2D372E).copy(alpha = 0.7f)
val GlassSurfaceLight = Color(0xFFF0F4F1).copy(alpha = 0.8f)
val EmeraldHighlight = Color(0xFF2A9D8F)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HikingEquipmentScreen(
    mountainId: String?,
    mountainName: String?,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToMap: () -> Unit,
    viewModel: AdventureViewModel = viewModel()
) {
    val context = LocalContext.current

    // --- STATE UNTUK DIALOG ---
    var showOptionDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    LaunchedEffect(Unit) {
        if (viewModel.currentEquipment.isEmpty()) {
            viewModel.loadEquipmentForMountain()
        }
    }

    val equipmentList = viewModel.currentEquipment
    val essentialItems = equipmentList.filter { it.isEssential }
    val optionalItems = equipmentList.filter { !it.isEssential }
    val isCamping = viewModel.isCampingMode

    val isSystemInDarkTheme = androidx.compose.foundation.isSystemInDarkTheme()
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
            Surface(color = Color.Transparent, modifier = Modifier.padding(16.dp)) {
                Button(
                    onClick = {
                        if (viewModel.validateEquipment()) {
                            // Validasi berhasil, tampilkan dialog pilihan jadwal
                            showOptionDialog = true
                        } else {
                            val message = if (isCamping) "Semua peralatan wajib camping harus dibawa!" else "Peralatan wajib tek-tok belum lengkap."
                            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = CoralOrange)
                ) {
                    Text(
                        text = if (isCamping) "SIMPAN PERSIAPAN CAMPING" else "SIMPAN PERSIAPAN TEK-TOK",
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(Modifier.padding(vertical = 8.dp)) {
                    Text(mountainName ?: "Pilih Destinasi", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = textColor)
                    Spacer(Modifier.height(4.dp))
                    Text("Sesuaikan bawaan dengan mode pendakian Anda.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    Spacer(Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(16.dp)).background(surfaceColor).padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val tektokBgColor by animateColorAsState(if (!isCamping) EmeraldHighlight else Color.Transparent, label = "tektok")
                        val campingBgColor by animateColorAsState(if (isCamping) EmeraldHighlight else Color.Transparent, label = "camping")

                        Box(modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(12.dp)).background(tektokBgColor).clickable { viewModel.setTripMode(false) }, contentAlignment = Alignment.Center) {
                            Text("Tek-Tok (1 Hari)", color = if (!isCamping) Color.White else Color.Gray, fontWeight = FontWeight.Bold)
                        }
                        Box(modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(12.dp)).background(campingBgColor).clickable { viewModel.setTripMode(true) }, contentAlignment = Alignment.Center) {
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
                    onCheckedChange = { viewModel.toggleEquipmentCheck(item.id, it) }
                )
            }

            if (optionalItems.isNotEmpty()) {
                item {
                    Text("OPSIONAL", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.Gray, modifier = Modifier.padding(top = 16.dp, bottom = 4.dp))
                }
                items(optionalItems) { item ->
                    ExpandableEquipmentCard(
                        item = item, surfaceColor = surfaceColor, textColor = textColor, dividerColor = dividerColor,
                        onCheckedChange = { viewModel.toggleEquipmentCheck(item.id, it) }
                    )
                }
            }
        }
    }

    if (showOptionDialog) {
        AlertDialog(
            onDismissRequest = { showOptionDialog = false },
            title = { Text("Kapan Anda akan mendaki?", fontWeight = FontWeight.Bold) },
            text = { Text("Pilih 'Sekarang' untuk langsung memulai navigasi di peta, atau pilih tanggal untuk menyimpannya sebagai rencana di Beranda.") },
            confirmButton = {
                Button(
                    onClick = {
                        showOptionDialog = false
                        onNavigateToMap()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldHighlight)
                ) {
                    Text("Sekarang (Peta)")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showOptionDialog = false
                        showDatePicker = true
                    }
                ) {
                    Text("Pilih Tanggal", color = EmeraldHighlight)
                }
            }
        )
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val selectedDateMillis = datePickerState.selectedDateMillis ?: System.currentTimeMillis()

                    // Simpan data rencana ke Firestore
                    viewModel.savePlannedAdventure(
                        mountainId = mountainId ?: "unknown",
                        mountainName = mountainName ?: "Pendakian",
                        plannedDateMillis = selectedDateMillis,
                        onComplete = {
                            showDatePicker = false
                            Toast.makeText(context, "Rencana pendakian tersimpan di Beranda!", Toast.LENGTH_SHORT).show()
                            onNavigateToHome()
                        }
                    )
                }) {
                    Text("Simpan Rencana", fontWeight = FontWeight.Bold, color = CoralOrange)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal", color = Color.Gray)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}


    @Composable
    fun ExpandableEquipmentCard(
        item: EquipmentItem,
        surfaceColor: Color,
        textColor: Color,
        dividerColor: Color,
        onCheckedChange: (Boolean) -> Unit
    ) {
        // State untuk melacak apakah kartu sedang dibuka atau ditutup
        var expanded by remember { mutableStateOf(false) }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { expanded = !expanded } // Klik seluruh area kartu untuk expand
                .animateContentSize( // Animasi halus saat ukuran kartu berubah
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
                // --- Baris Atas (Selalu Terlihat) ---
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = item.isChecked,
                        onCheckedChange = { onCheckedChange(it) }, // Klik spesifik di checkbox untuk check/uncheck
                        colors = CheckboxDefaults.colors(checkedColor = EmeraldHighlight, uncheckedColor = Color.Gray)
                    )
                    Spacer(modifier = Modifier.width(8.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = if (item.isChecked) FontWeight.Normal else FontWeight.Bold),
                            color = textColor
                        )
                        if (item.isEssential) {
                            Text("Wajib dibawa", style = MaterialTheme.typography.labelSmall, color = CoralOrange)
                        }
                    }

                    // Ikon panah yang berubah arah sesuai state expanded
                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = if (expanded) "Tutup detail" else "Lihat detail",
                        tint = Color.Gray
                    )
                }

                // --- Area Detail (Hanya terlihat saat expanded = true) ---
                if (expanded) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = dividerColor)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        // TODO: [GANTI GAMBAR DISINI]
                        // Ganti Box ini dengan Image() dari Coil (AsyncImage) atau painterResource jika gambar lokal.
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Gray.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            // Ini ikon placeholder sementara
                            Icon(imageVector = Icons.Default.Image, contentDescription = null, tint = Color.Gray)

                            /* Contoh penggunaan jika nanti sudah ada gambar asli:
                            AsyncImage(
                                model = item.imageUrl, // Asumsi Anda menambahkan field imageUrl di data class
                                contentDescription = item.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            */
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // TODO: [GANTI DESKRIPSI DISINI]
                        // Anda bisa menambahkan field 'description' pada data class EquipmentItem Anda nanti
                        Text(
                            text = "Deskripsi singkat mengenai ${item.name} akan tampil di sini. Pastikan membawa barang dengan kualitas yang memadai.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = textColor.copy(alpha = 0.8f),
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
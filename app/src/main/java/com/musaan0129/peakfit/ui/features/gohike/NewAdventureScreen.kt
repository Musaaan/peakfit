    package com.musaan0129.peakfit.ui.features.gohike

    import androidx.compose.foundation.BorderStroke
    import androidx.compose.foundation.background
    import androidx.compose.foundation.clickable
    import androidx.compose.foundation.layout.Arrangement
    import androidx.compose.foundation.layout.Box
    import androidx.compose.foundation.layout.Column
    import androidx.compose.foundation.layout.PaddingValues
    import androidx.compose.foundation.layout.Row
    import androidx.compose.foundation.layout.Spacer
    import androidx.compose.foundation.layout.fillMaxSize
    import androidx.compose.foundation.layout.fillMaxWidth
    import androidx.compose.foundation.layout.height
    import androidx.compose.foundation.layout.padding
    import androidx.compose.foundation.layout.size
    import androidx.compose.foundation.layout.width
    import androidx.compose.foundation.lazy.LazyColumn
    import androidx.compose.foundation.lazy.items
    import androidx.compose.foundation.rememberScrollState
    import androidx.compose.foundation.shape.RoundedCornerShape
    import androidx.compose.foundation.verticalScroll
    import androidx.compose.material.icons.Icons
    import androidx.compose.material.icons.automirrored.filled.ArrowBack
    import androidx.compose.material.icons.filled.Image
    import androidx.compose.material.icons.filled.LocationOn
    import androidx.compose.material.icons.filled.Map
    import androidx.compose.material.icons.filled.Park
    import androidx.compose.material.icons.filled.Terrain
    import androidx.compose.material3.Button
    import androidx.compose.material3.ButtonDefaults
    import androidx.compose.material3.Card
    import androidx.compose.material3.CardDefaults
    import androidx.compose.material3.ExperimentalMaterial3Api
    import androidx.compose.material3.HorizontalDivider
    import androidx.compose.material3.Icon
    import androidx.compose.material3.IconButton
    import androidx.compose.material3.MaterialTheme
    import androidx.compose.material3.ModalBottomSheet
    import androidx.compose.material3.Scaffold
    import androidx.compose.material3.Text
    import androidx.compose.material3.TopAppBar
    import androidx.compose.material3.TopAppBarDefaults
    import androidx.compose.material3.rememberModalBottomSheetState
    import androidx.compose.runtime.Composable
    import androidx.compose.runtime.collectAsState
    import androidx.compose.runtime.getValue
    import androidx.compose.runtime.mutableStateOf
    import androidx.compose.runtime.remember
    import androidx.compose.runtime.setValue
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.draw.clip
    import androidx.compose.ui.graphics.Brush
    import androidx.compose.ui.graphics.Color
    import androidx.compose.ui.text.font.FontWeight
    import androidx.compose.ui.unit.dp
    import androidx.compose.ui.unit.sp
    import com.musaan0129.peakfit.data.model.Mountain
    import com.musaan0129.peakfit.ui.features.map.MainViewModel
    import java.text.NumberFormat
    import java.util.Locale

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun NewAdventureScreen(
        viewModel: MainViewModel,
        onNavigateBack: () -> Unit,
        onMountainSelected: (String, String) -> Unit
    ) {
        val mountains by viewModel.mountains.collectAsState()

        var selectedMountain by remember { mutableStateOf<Mountain?>(null) }
        var showBottomSheet by remember { mutableStateOf(false) }

        val bgTop = Color(0xFF1B3B2A)
        val bgBottom = Color(0xFF121212)

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "Pilih Destinasi",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 24.sp
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
                    .padding(innerPadding)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(mountains) { mountain ->
                        MountainCardItem(
                            mountain = mountain,
                            onClick = {
                                selectedMountain = mountain
                                showBottomSheet = true
                            }
                        )
                    }
                }
            }
        }

        // --- BOTTOM SHEET ---
        if (showBottomSheet && selectedMountain != null) {
            // PERBAIKAN: skipPartiallyExpanded = true agar sheet langsung terbuka penuh dan rapi
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

            ModalBottomSheet(
                onDismissRequest = { },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                MountainDetailSheetContent(
                    mountain = selectedMountain!!,
                    onConfirm = {
                        viewModel.selectAndLoadMountain(selectedMountain!!)
                        onMountainSelected(selectedMountain!!.id, selectedMountain!!.name)
                    }
                )
            }
        }
    }

    @Composable
    fun MountainCardItem(
        mountain: Mountain,
        onClick: () -> Unit
    ) {
        val titleColor = if (mountain.name.contains("Puntang", true)) Color(0xFF2196F3) else Color(0xFFFF9800)
        val cardBg = Color.White.copy(alpha = 0.1f)
        val cardBorder = Color.White.copy(alpha = 0.2f)

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clickable { onClick() },
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, cardBorder),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.1f),
                                    Color.Black.copy(alpha = 0.8f)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = mountain.name,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = titleColor,
                            lineHeight = 36.sp
                        )
                        Text(
                            text = "Provinsi: ${mountain.province}",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Default.Park, contentDescription = "Camping", tint = Color.White, modifier = Modifier.size(28.dp))
                            Icon(Icons.Default.Terrain, contentDescription = "Hiking", tint = Color.White, modifier = Modifier.size(28.dp))
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Terrain, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                // PERBAIKAN: Ketinggian dinamis dari database
                                val formattedElevation = NumberFormat.getNumberInstance(Locale("id", "ID")).format(mountain.elevation)
                                Text(text = "~$formattedElevation mdpl", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(50))
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Favorit Pendaki",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun MountainDetailSheetContent(
        mountain: Mountain,
        onConfirm: () -> Unit
    ) {
        // PERBAIKAN UTAMA: Tambahkan Scroll State
        val scrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                // Terapkan scroll di sini agar isi yang panjang bisa digeser
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp) // Tambahan padding bawah agar tombol tidak mepet
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Image, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                Text("Gambar Gunung", modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = mountain.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 4.dp)) {
                Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Provinsi ${mountain.province}", color = Color.Gray, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Keterangan Wilayah",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            // PERBAIKAN: Deskripsi dinamis dari database
            Text(
                text = mountain.description.ifBlank { "Belum ada deskripsi untuk gunung ini." },
                fontSize = 14.sp,
                color = Color.DarkGray,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Preview Rute Peta",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE0F2F1)),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Map, contentDescription = null, tint = Color(0xFF00796B))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Peta Offline Tersedia", color = Color(0xFF00796B), fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D3B)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(text = "Pilih Destinasi Ini", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
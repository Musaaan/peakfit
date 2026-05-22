package com.musaan0129.peakfit.ui.features.listadventure

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.musaan0129.peakfit.data.model.Adventure
import com.musaan0129.peakfit.ui.components.AdventureDetailSheet

// --- Palet Warna Kustom ---
val CoralOrange = Color(0xFFFF6B35)
val EmeraldHighlight = Color(0xFF2A9D8F)
val GlassSurfaceDark = Color(0xFF2D372E).copy(alpha = 0.7f)
val GlassSurfaceLight = Color(0xFFF0F4F1).copy(alpha = 0.8f)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListAdventureScreen(
    viewModel: ListAdventureViewModel = viewModel()
) {
    val allAdventures by viewModel.activities.collectAsState()
    var selectedAdventure by remember { mutableStateOf<Adventure?>(null) }
    var showSheet by remember { mutableStateOf(false) }

    // HANYA AMBIL YANG SUDAH SELESAI
    val completedAdventures = allAdventures.filter { it.status == "COMPLETED" }

    // Deteksi Tema
    val isSystemInDarkTheme = isSystemInDarkTheme()
    val surfaceColor = if (isSystemInDarkTheme) GlassSurfaceDark else GlassSurfaceLight
    val textColor = if (isSystemInDarkTheme) Color.White else Color.Black

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Pendakian", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = textColor
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            if (completedAdventures.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Belum ada jejak.\nMulai petualangan pertamamu!",
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(completedAdventures) { adventure ->
                        ListAdventureItem(
                            adventure = adventure,
                            surfaceColor = surfaceColor,
                            textColor = textColor,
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
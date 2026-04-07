package com.musaan0129.peakfit.ui.features.calories

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.musaan0129.peakfit.data.source.service.StepCounterService
import androidx.core.content.edit

@Composable
fun CaloriesScreen(viewModel: StepCounterViewModel = viewModel()) {
    val context = LocalContext.current

    // Membaca data yang sudah disediakan oleh ViewModel (yang bersumber dari SharedPreferences)
    val steps by viewModel.steps.collectAsState()
    val calories by viewModel.calories.collectAsState()

    // Menggunakan SharedPreferences untuk mengingat apakah Service sedang berjalan atau tidak
    val sharedPrefs = remember { context.getSharedPreferences("steps_pref", Context.MODE_PRIVATE) }
    var isTracking by remember { mutableStateOf(sharedPrefs.getBoolean("is_tracking", false)) }

    // Cara yang benar meminta permission di Jetpack Compose
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                startStepService(context)
                isTracking = true
                sharedPrefs.edit { putBoolean("is_tracking", true) }
            } else {
                // Tampilkan Toast opsional jika user menolak izin
                android.widget.Toast.makeText(context, "Izin aktivitas fisik dibutuhkan", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Pembakaran Kalori",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "$steps",
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.ExtraBold
        )
        Text("Langkah", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "$calories kcal",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(48.dp))

        if (!isTracking) {
            Button(
                onClick = {
                    // Mulai Android 10 (Q), butuh izin ACTIVITY_RECOGNITION
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                    } else {
                        // Di bawah Android 10, langsung jalankan service
                        startStepService(context)
                        isTracking = true
                        sharedPrefs.edit { putBoolean("is_tracking", true) }
                    }
                },
                modifier = Modifier.fillMaxWidth(0.7f).height(50.dp)
            ) {
                Text("Mulai Tracking", fontSize = 16.sp)
            }
        } else {
            Button(
                onClick = {
                    stopStepService(context)
                    isTracking = false
                    sharedPrefs.edit { putBoolean("is_tracking", false) }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth(0.7f).height(50.dp)
            ) {
                Text("Berhenti", fontSize = 16.sp)
            }
        }
    }
}

// Fungsi helper untuk menyalakan Foreground Service
private fun startStepService(context: Context) {
    val intent = Intent(context, StepCounterService::class.java)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        context.startForegroundService(intent)
    } else {
        context.startService(intent)
    }
}

// Fungsi helper untuk mematikan Foreground Service
private fun stopStepService(context: Context) {
    val intent = Intent(context, StepCounterService::class.java)
    context.stopService(intent)
}
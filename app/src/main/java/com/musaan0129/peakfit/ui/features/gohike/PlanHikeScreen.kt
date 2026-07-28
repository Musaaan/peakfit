package com.musaan0129.peakfit.ui.features.gohike

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.musaan0129.peakfit.ui.features.weather.WeatherUiState
import com.musaan0129.peakfit.ui.features.weather.getWeatherEmoji
import com.musaan0129.peakfit.ui.features.weather.getWeatherStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanHikeScreen(
    mountainName: String,
    weatherState: WeatherUiState,
    onConfirmHike: (Long?) -> Unit // Ubah menjadi Long? untuk menampung Millis
) {
    val isDark = isSystemInDarkTheme()
    val bgTop = if (isDark) Color(0xFF1B3B2A) else Color(0xFFC8E6C9)
    val bgBottom = if (isDark) Color(0xFF121212) else Color(0xFFF5F5F5)
    val textColorPrimary = if (isDark) Color.White else Color(0xFF1A1A1A)
    val cardBgColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.6f)
    val cardBorder = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.1f) else Color.White)
    val accentGreen = if (isDark) Color(0xFF4CAF50) else Color(0xFF2E7D32)

    // State untuk DatePicker
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedDateText by remember { mutableStateOf("Hari Ini") }
    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }
    val datePickerState = rememberDatePickerState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = Brush.verticalGradient(colors = listOf(bgTop, bgBottom)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            // --- HEADER ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = accentGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = mountainName,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColorPrimary
                        )
                    }
                    Text(
                        text = "Rencana: $selectedDateText",
                        fontSize = 14.sp,
                        color = textColorPrimary.copy(alpha = 0.7f),
                        modifier = Modifier.padding(start = 24.dp, top = 4.dp)
                    )
                }

                IconButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentGreen.copy(alpha = 0.1f))
                ) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = "Pilih Tanggal", tint = accentGreen)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- STATE CUACA ---
            when (weatherState) {
                is WeatherUiState.Loading -> {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = accentGreen)
                    }
                }
                is WeatherUiState.Error -> {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(weatherState.message, color = Color.Red, textAlign = TextAlign.Center)
                    }
                }
                is WeatherUiState.Success -> {
                    val hourly = weatherState.data.hourly
                    val daily = weatherState.data.daily

                    // KARTU 24 JAM
                    Card(
                        colors = CardDefaults.cardColors(containerColor = cardBgColor),
                        border = cardBorder,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = accentGreen, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("24 Jam Kedepan", color = textColorPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            }
                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                val itemsCount = minOf(24, hourly.time.size)
                                for (i in 0 until itemsCount) {
                                    val timeString = hourly.time[i].substringAfter("T")
                                    HourlyItem(
                                        time = timeString,
                                        temp = "${hourly.temperature[i].toInt()}°",
                                        weatherCode = hourly.weatherCode[i],
                                        textColor = textColorPrimary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // KARTU 7 HARI
                    Card(
                        colors = CardDefaults.cardColors(containerColor = cardBgColor),
                        border = cardBorder,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = accentGreen, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("7 Hari Kedepan", color = textColorPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            }
                            Spacer(modifier = Modifier.height(16.dp))

                            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                val daysCount = minOf(7, daily.time.size)
                                items(daysCount) { index ->
                                    val dateString = daily.time[index].substring(5)
                                    val status = getWeatherStatus(daily.weatherCode[index])
                                    DailyItem(
                                        date = dateString,
                                        status = status,
                                        tempMin = "${daily.tempMin[index].toInt()}°",
                                        tempMax = "${daily.tempMax[index].toInt()}°",
                                        weatherCode = daily.weatherCode[index],
                                        textColor = textColorPrimary
                                    )
                                }
                            }
                        }
                    }
                }
                else -> { Spacer(modifier = Modifier.weight(1f)) }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- TOMBOL KONFIRMASI ---
            Button(
                onClick = { onConfirmHike(selectedDateMillis) }, // Kirim waktu spesifik (atau null)
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
            ) {
                Text(
                    text = if (selectedDateMillis == null) "LANJUTKAN KE PERALATAN" else "SIMPAN JADWAL",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }
    }

    // --- MODAL DATE PICKER ---
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        selectedDateMillis = millis
                        // Format ke teks agar mudah dibaca, misal: "25 Jul 2026"
                        val sdf = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
                        sdf.format(Date(millis))
                    }
                }) {
                    Text("Pilih", color = accentGreen, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    // Opsi untuk mereset kembali ke "Hari Ini"
                    selectedDateMillis = null
                }) {
                    Text("Hari Ini Saja", color = Color.Gray)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

// ... (Helper HourlyItem & DailyItem biarkan sama seperti sebelumnya) ...
@Composable
fun HourlyItem(time: String, temp: String, weatherCode: Int, textColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = time, color = textColor.copy(alpha = 0.7f), fontSize = 13.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = getWeatherEmoji(weatherCode), fontSize = 24.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = temp, color = textColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
fun DailyItem(date: String, status: String, tempMin: String, tempMax: String, weatherCode: Int, textColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = date, color = textColor.copy(alpha = 0.8f), fontSize = 15.sp, modifier = Modifier.weight(1f))
        Row(
            modifier = Modifier.weight(1.5f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = getWeatherEmoji(weatherCode), fontSize = 18.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = status, color = textColor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
        Text(
            text = "$tempMin / $tempMax",
            color = textColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End
        )
    }
}
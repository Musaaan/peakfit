package com.musaan0129.peakfit.ui.features.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.firebase.ui.auth.AuthUI
import com.google.firebase.auth.FirebaseAuth
import com.musaan0129.peakfit.navigation.NavRoutes
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun ProfileScreen(
    navController: NavHostController,
    appViewModel: AppViewModel = viewModel()
) {
    val context = LocalContext.current
    val stats by appViewModel.userStats.collectAsState()
    val scrollState = rememberScrollState()

    val currentUser = FirebaseAuth.getInstance().currentUser
    val name = currentUser?.displayName ?: "Pengguna"
    val email = currentUser?.email ?: "-"
    val photoUrl = currentUser?.photoUrl

    val totalDistance = stats["totalDistance"]?.toString() ?: "0"
    val totalHikes = stats["totalHikes"]?.toString() ?: "0"
    val tier = stats["tier"]?.toString() ?: "Pemula"

    val joinDate = remember(currentUser) {
        val timestamp = currentUser?.metadata?.creationTimestamp
        if (timestamp != null) {
            val date = Date(timestamp)
            val formatter = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
            formatter.format(date)
        } else {
            "-"
        }
    }

    // --- SISTEM TEMA PEAK FIT ---
    val isDark = isSystemInDarkTheme()
    val bgTop = if (isDark) Color(0xFF1B3B2A) else Color(0xFFC8E6C9)
    val bgBottom = if (isDark) Color(0xFF121212) else Color(0xFFF5F5F5)
    val textColorPrimary = if (isDark) Color.White else Color(0xFF1A1A1A)
    val textColorSecondary = if (isDark) Color.White.copy(alpha = 0.7f) else Color.DarkGray
    val cardBgColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.6f)
    val cardBorder = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.1f) else Color.White)
    val accentGreen = if (isDark) Color(0xFF4CAF50) else Color(0xFF2E7D32)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = Brush.verticalGradient(colors = listOf(bgTop, bgBottom)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- HEADER (Top Bar) ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp, bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = textColorPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = "Profil Anda",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColorPrimary,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            // --- BAGIAN FOTO & INFO UTAMA (Centered) ---
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(cardBgColor)
                    .padding(4.dp) // Memberikan efek border luar
            ) {
                AsyncImage(
                    model = photoUrl,
                    contentDescription = "Foto Profil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(Color.LightGray)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = name,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = textColorPrimary
            )
            Text(
                text = email,
                fontSize = 14.sp,
                color = textColorSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Badge Status/Tier
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentGreen.copy(alpha = 0.2f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = null,
                    tint = accentGreen,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = tier,
                    fontSize = 14.sp,
                    color = accentGreen,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Spacer(modifier = Modifier.height(32.dp))

            // --- DETAIL PENDAKI (LIST) ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = cardBorder,
                colors = CardDefaults.cardColors(containerColor = cardBgColor)
            ) {
                Column(modifier = Modifier.padding(24.dp).fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Informasi Akun",
                            fontWeight = FontWeight.Bold,
                            color = textColorPrimary,
                            fontSize = 18.sp
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(accentGreen.copy(alpha = 0.2f))
                                .clickable { navController.navigate(NavRoutes.EditProfile.route) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Edit",
                                color = accentGreen,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    DetailItem(Icons.Default.Person, "Nama Lengkap", name, textColorPrimary, textColorSecondary, accentGreen)
                    DetailItem(Icons.Default.Email, "Email", email, textColorPrimary, textColorSecondary, accentGreen)
                    DetailItem(Icons.Default.DateRange, "Bergabung sejak", joinDate, textColorPrimary, textColorSecondary, accentGreen)
                    DetailItem(Icons.AutoMirrored.Filled.TrendingUp, "Status Saat Ini", tier, textColorPrimary, textColorSecondary, accentGreen)
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // --- TOMBOL KELUAR & RESTORE ---
            Button(
                onClick = {
                    AuthUI.getInstance().signOut(context).addOnCompleteListener {
                        // Handle sign out completion
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = CircleShape, // Gunakan rounded penuh mengikuti GoHikeScreen
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
            ) {
                Text("Keluar Akun", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

//            Button(
//                onClick = { appViewModel.restoreMountainData() },
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(55.dp),
//                shape = CircleShape,
//                colors = ButtonDefaults.buttonColors(containerColor = cardBgColor),
//                border = cardBorder
//            ) {
//                Text("Restore Data Gunung", color = textColorPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
//            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}


@Composable
fun StatCard(
    icon: ImageVector,
    title: String,
    value: String,
    cardBgColor: Color,
    cardBorder: BorderStroke,
    textColorPrimary: Color,
    textColorSecondary: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        border = cardBorder,
        colors = CardDefaults.cardColors(containerColor = cardBgColor),
        modifier = modifier
            .aspectRatio(0.9f) // Sedikit lebih tinggi agar teks tidak berdesakan
            .let {
                if (onClick != null) it.clickable { onClick() } else it
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp), tint = accentColor)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = value,
                fontSize = 15.sp,
                color = textColorPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                fontSize = 12.sp,
                color = textColorSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun DetailItem(
    icon: ImageVector,
    title: String,
    value: String,
    textColorPrimary: Color,
    textColorSecondary: Color,
    accentColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Color.Transparent), // Optional transparent bg for icon
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp), tint = accentColor)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = title, color = textColorSecondary, fontSize = 13.sp)
            Text(text = value, color = textColorPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
    }
}

@Preview(showBackground = true, name = "Profile Screen Preview")
@Composable
fun ProfileScreenPreview() {
    ProfileScreen(
        navController = rememberNavController(),
        appViewModel = viewModel()
    )
}
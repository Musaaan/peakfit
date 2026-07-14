    package com.musaan0129.peakfit.ui.features.auth

    import android.content.Intent
    import android.graphics.drawable.AdaptiveIconDrawable
    import android.os.Build
    import androidx.activity.compose.rememberLauncherForActivityResult
    import androidx.annotation.DrawableRes
    import androidx.annotation.StringRes
    import androidx.compose.foundation.BorderStroke
    import androidx.compose.foundation.Image
    import androidx.compose.foundation.background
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
    import androidx.compose.foundation.shape.CircleShape
    import androidx.compose.foundation.shape.RoundedCornerShape
    import androidx.compose.material3.Button
    import androidx.compose.material3.ButtonDefaults
    import androidx.compose.material3.Icon
    import androidx.compose.material3.Text
    import androidx.compose.runtime.Composable
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.draw.clip
    import androidx.compose.ui.graphics.Brush
    import androidx.compose.ui.graphics.Color
    import androidx.compose.ui.graphics.asImageBitmap
    import androidx.compose.ui.graphics.painter.BitmapPainter
    import androidx.compose.ui.graphics.painter.Painter
    import androidx.compose.ui.layout.ContentScale
    import androidx.compose.ui.platform.LocalContext
    import androidx.compose.ui.platform.LocalResources
    import androidx.compose.ui.res.painterResource
    import androidx.compose.ui.res.stringResource
    import androidx.compose.ui.text.font.FontWeight
    import androidx.compose.ui.text.style.TextAlign
    import androidx.compose.ui.unit.dp
    import androidx.compose.ui.unit.sp
    import androidx.core.content.res.ResourcesCompat
    import androidx.core.graphics.drawable.toBitmap
    import com.firebase.ui.auth.AuthUI
    import com.firebase.ui.auth.FirebaseAuthUIActivityResultContract
    import com.musaan0129.peakfit.R

    @Composable
    private fun adaptiveIconPainterResource(@DrawableRes id: Int): Painter {
        val res = LocalResources.current
        val theme = LocalContext.current.theme

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val adaptiveIcon = ResourcesCompat.getDrawable(res, id, theme)
                    as? AdaptiveIconDrawable
            if (adaptiveIcon != null) {
                BitmapPainter(adaptiveIcon.toBitmap().asImageBitmap())
            } else {
                painterResource(id)
            }
        } else {
            painterResource(id)
        }
    }

    @Composable
    fun WelcomeScreen(
        @DrawableRes appLogo: Int,
        @StringRes appName: Int,
        modifier: Modifier = Modifier
    ) {
        val contract = FirebaseAuthUIActivityResultContract()
        val launcher = rememberLauncherForActivityResult(contract) { }

        // 1. Deteksi Tema Sistem (Terang / Gelap)
        val isDarkTheme = isSystemInDarkTheme()

        // 2. Tentukan Warna Tombol berdasarkan Tema
        val buttonBgColor = if (isDarkTheme) Color.Black else Color.White
        val buttonTextColor = if (isDarkTheme) Color.White else Color.Black

        // Opsional: Garis tepi agar tombol hitam tetap terlihat jelas di background gelap
        val buttonBorder = if (isDarkTheme) BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)) else null

        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.background_peakfit),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.2f),
                                Color.Black.copy(alpha = 0.7f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.weight(1f))

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.45f)
                        .aspectRatio(1f)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = adaptiveIconPainterResource(appLogo),
                        contentDescription = stringResource(appName),
                        modifier = Modifier.fillMaxSize(0.9f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(appName),
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "Hi Pendaki, Siap untuk puncak baru?\nSilahkan masuk dengan akun Google",
                    textAlign = TextAlign.Center,
                    fontSize = 16.sp,
                    color = Color.White,
                    lineHeight = 24.sp,
                    modifier = Modifier.padding(bottom = 32.dp)
                )

                // 3. Terapkan warna dinamis pada tombol
                Button(
                    onClick = { launcher.launch(getSigninIntent()) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(50),
                    border = buttonBorder, // Garis tepi khusus dark mode
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonBgColor, // Background dinamis
                        contentColor = buttonTextColor  // Warna isi/teks dinamis
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.google_logo), // Jangan lupa ganti ke logo Google
                            contentDescription = "Google Icon",
                            modifier = Modifier.size(24.dp),
                            tint = Color.Unspecified
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Masuk dengan Google",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = buttonTextColor // Teks mengikuti tema dinamis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

            }
        }
    }

    private fun getSigninIntent(): Intent {
        return AuthUI.getInstance()
            .createSignInIntentBuilder()
            .setAvailableProviders(
                arrayListOf(AuthUI.IdpConfig.GoogleBuilder().build())
            )
            .build()
    }
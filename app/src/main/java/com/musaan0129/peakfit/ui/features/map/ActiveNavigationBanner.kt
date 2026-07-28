package com.musaan0129.peakfit.ui.features.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ActiveNavigationBanner(
    nextDestinationName: String,
    remainingDistance: Double,
    bearingAngle: Float,
    modifier: Modifier = Modifier
) {
    val distanceText = if (remainingDistance >= 1000) {
        String.format("%.1f km", remainingDistance / 1000)
    } else {
        String.format("%.0f m", remainingDistance)
    }

    val navBackgroundColor = Color(0xFF0F5B54)

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(navBackgroundColor)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.ArrowUpward,
            contentDescription = "Arah navigasi",
            tint = Color.White,
            modifier = Modifier
                .size(40.dp)
                .rotate(bearingAngle)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = "Ke $nextDestinationName",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = distanceText,
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
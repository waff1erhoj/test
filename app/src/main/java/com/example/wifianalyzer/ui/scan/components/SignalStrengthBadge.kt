package com.example.wifianalyzer.ui.scan.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wifianalyzer.data.model.SignalQuality
import com.example.wifianalyzer.theme.Green500
import com.example.wifianalyzer.theme.Orange600
import com.example.wifianalyzer.theme.Red500
import com.example.wifianalyzer.theme.Yellow600

@Composable
fun SignalStrengthBadge(rssi: Int, modifier: Modifier = Modifier) {
    val (label, color) = when {
        rssi >= -50 -> "Excellent" to Green500
        rssi >= -70 -> "Good" to Yellow600
        rssi >= -80 -> "Fair" to Orange600
        else -> "Poor" to Red500
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = "$rssi dBm",
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

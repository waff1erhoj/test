package com.example.wifianalyzer.ui.chart.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.example.wifianalyzer.data.model.RssiSample
import com.example.wifianalyzer.theme.Blue500
import com.example.wifianalyzer.theme.Green500
import com.example.wifianalyzer.theme.Orange600
import com.example.wifianalyzer.theme.Red500

@Composable
fun SignalLineChart(
    samples: List<RssiSample>,
    modifier: Modifier = Modifier
) {
    val bgColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    val axisColor = MaterialTheme.colorScheme.outline

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
    ) {
        if (samples.size < 2) return@Canvas

        val padding = 40f
        val chartWidth = size.width - padding * 2
        val chartHeight = size.height - padding * 2

        val rssiValues = samples.map { it.rssi }
        val minRssi = (rssiValues.minOrNull() ?: -100) - 5
        val maxRssi = (rssiValues.maxOrNull() ?: -30) + 5

        // Draw axis
        drawLine(
            color = axisColor,
            start = Offset(padding, padding),
            end = Offset(padding, size.height - padding),
            strokeWidth = 2f
        )
        drawLine(
            color = axisColor,
            start = Offset(padding, size.height - padding),
            end = Offset(size.width - padding, size.height - padding),
            strokeWidth = 2f
        )

        // Threshold lines
        val thresholds = listOf(-50, -70, -80)
        val thresholdColors = listOf(Green500, Orange600, Red500)
        thresholds.forEachIndexed { i, threshold ->
            val y = padding + chartHeight * (1f - (threshold - minRssi).toFloat() / (maxRssi - minRssi))
            drawLine(
                color = thresholdColors[i].copy(alpha = 0.3f),
                start = Offset(padding, y),
                end = Offset(size.width - padding, y),
                strokeWidth = 1f
            )
        }

        // Y-axis labels
        val labelPaint = android.graphics.Paint().apply {
            color = 0xFF757575.toInt()
            textSize = 24f
            textAlign = android.graphics.Paint.Align.RIGHT
        }
        listOf(minRssi, -50, -70, -80, maxRssi).distinct().forEach { value ->
            val y = padding + chartHeight * (1f - (value - minRssi).toFloat() / (maxRssi - minRssi))
            drawContext.canvas.nativeCanvas.drawText(
                "${value}dBm", padding - 8f, y + 8f, labelPaint
            )
        }

        // Draw line path
        val path = Path()
        samples.forEachIndexed { index, sample ->
            val x = padding + chartHeight * index.toFloat() / (samples.size - 1)
            val y = padding + chartHeight * (1f - (sample.rssi - minRssi).toFloat() / (maxRssi - minRssi))
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        drawPath(
            path = path,
            color = Blue500,
            style = Stroke(width = 3f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )

        // Draw data points
        samples.forEachIndexed { index, sample ->
            val x = padding + chartHeight * index.toFloat() / (samples.size - 1)
            val y = padding + chartHeight * (1f - (sample.rssi - minRssi).toFloat() / (maxRssi - minRssi))
            val pointColor = when {
                sample.rssi >= -50 -> Green500
                sample.rssi >= -70 -> Orange600
                else -> Red500
            }
            drawCircle(color = pointColor, radius = 4f, center = Offset(x, y))
        }
    }
}

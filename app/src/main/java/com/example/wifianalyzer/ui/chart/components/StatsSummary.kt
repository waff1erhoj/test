package com.example.wifianalyzer.ui.chart.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.wifianalyzer.data.model.RssiSample

@Composable
fun StatsSummary(samples: List<RssiSample>, modifier: Modifier = Modifier) {
    if (samples.isEmpty()) return

    val rssiValues = samples.map { it.rssi }
    val current = rssiValues.last()
    val avg = rssiValues.average().toInt()
    val min = rssiValues.minOrNull() ?: 0
    val max = rssiValues.maxOrNull() ?: 0
    val linkSpeed = samples.last().linkSpeed

    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "信号统计",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatItem("当前", "$current dBm")
                StatItem("平均", "$avg dBm")
                StatItem("最小", "$min dBm")
                StatItem("最大", "$max dBm")
                StatItem("链路速度", "$linkSpeed Mbps")
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

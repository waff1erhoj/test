package com.example.wifianalyzer.ui.diagnostics.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.wifianalyzer.data.model.PingResult
import com.example.wifianalyzer.theme.Green500
import com.example.wifianalyzer.theme.Orange600
import com.example.wifianalyzer.theme.Red500

@Composable
fun PingResultCard(pingResult: PingResult?, isPinging: Boolean, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (isPinging) {
                Text("Ping 测试进行中...", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            } else if (pingResult != null) {
                val statusColor = if (pingResult.isSuccess) Green500 else Red500
                Row {
                    Text("目标: ", fontWeight = FontWeight.Medium)
                    Text(pingResult.host)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row {
                    Text("状态: ", fontWeight = FontWeight.Medium)
                    Text(
                        text = if (pingResult.isSuccess) "可达" else "不可达",
                        color = statusColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (pingResult.isSuccess) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row {
                        StatItem("发送", "${pingResult.transmitted}")
                        Spacer(modifier = Modifier.width(16.dp))
                        StatItem("接收", "${pingResult.received}")
                        Spacer(modifier = Modifier.width(16.dp))
                        StatItem("丢包率", "${pingResult.lossPercent.toInt()}%")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row {
                        StatItem("最小", "${kotlin.math.round(pingResult.minLatency * 10) / 10} ms")
                        Spacer(modifier = Modifier.width(16.dp))
                        StatItem("最大", "${kotlin.math.round(pingResult.maxLatency * 10) / 10} ms")
                        Spacer(modifier = Modifier.width(16.dp))
                        StatItem("平均", "${kotlin.math.round(pingResult.avgLatency * 10) / 10} ms")
                    }
                }
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

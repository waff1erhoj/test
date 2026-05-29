package com.example.wifianalyzer.ui.diagnostics.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.wifianalyzer.data.model.DnsResult
import com.example.wifianalyzer.theme.Green500
import com.example.wifianalyzer.theme.Red500

@Composable
fun DnsResultCard(dnsResult: DnsResult?, isResolving: Boolean, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (isResolving) {
                Text("DNS 解析中...", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            } else if (dnsResult != null) {
                Row {
                    Text("域名: ", fontWeight = FontWeight.Medium)
                    Text(dnsResult.hostname)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row {
                    Text("状态: ", fontWeight = FontWeight.Medium)
                    Text(
                        text = if (dnsResult.isSuccess) "解析成功" else "解析失败",
                        color = if (dnsResult.isSuccess) Green500 else Red500,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (dnsResult.isSuccess) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row {
                        Text("耗时: ", fontWeight = FontWeight.Medium)
                        Text("${kotlin.math.round(dnsResult.resolutionTimeMs * 10) / 10} ms", color = Green500)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("解析结果:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    dnsResult.addresses.forEach { addr ->
                        Text(
                            text = "  $addr",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                } else {
                    dnsResult.errorMessage?.let {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = it, color = Red500, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

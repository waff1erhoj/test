package com.example.wifianalyzer.ui.diagnostics

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wifianalyzer.ui.diagnostics.components.DnsResultCard
import com.example.wifianalyzer.ui.diagnostics.components.PingResultCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiagnosticsScreen(viewModel: DiagnosticsViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("网络诊断") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Ping section
            SectionHeader("Ping 测试", "测试目标主机的可达性和延迟")
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = uiState.pingHost,
                onValueChange = { viewModel.updatePingHost(it) },
                label = { Text("目标主机") },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("8.8.8.8") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { viewModel.startPing() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isPinging && uiState.pingHost.isNotBlank()
            ) {
                Text(if (uiState.isPinging) "Pinging..." else "开始 Ping")
            }
            uiState.pingError?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(8.dp))
            PingResultCard(pingResult = uiState.pingResult, isPinging = uiState.isPinging)

            Spacer(modifier = Modifier.height(24.dp))

            // DNS section
            SectionHeader("DNS 解析", "将域名解析为 IP 地址")
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = uiState.dnsHost,
                onValueChange = { viewModel.updateDnsHost(it) },
                label = { Text("域名") },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("www.google.com") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { viewModel.startDnsLookup() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isDnsResolving && uiState.dnsHost.isNotBlank()
            ) {
                Text(if (uiState.isDnsResolving) "解析中..." else "开始解析")
            }
            uiState.dnsError?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(8.dp))
            DnsResultCard(dnsResult = uiState.dnsResult, isResolving = uiState.isDnsResolving)

            Spacer(modifier = Modifier.height(24.dp))

            // Public IP section
            SectionHeader("公网 IP", "查看当前网络的公网 IP 地址")
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { viewModel.fetchPublicIp() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isFetchingIp
            ) {
                Text(if (uiState.isFetchingIp) "获取中..." else "刷新 IP")
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (uiState.publicIp.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("公网 IP 地址", style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = uiState.publicIp,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            uiState.ipError?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SectionHeader(title: String, description: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold
    )
    Text(
        text = description,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

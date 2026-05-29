package com.example.wifianalyzer.ui.diagnostics

import androidx.lifecycle.viewModelScope
import com.example.wifianalyzer.data.model.DnsResult
import com.example.wifianalyzer.data.model.PingResult
import com.example.wifianalyzer.data.repository.NetworkDiagnosticsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DiagnosticsUiState(
    val pingHost: String = "8.8.8.8",
    val dnsHost: String = "www.google.com",
    val pingResult: PingResult? = null,
    val dnsResult: DnsResult? = null,
    val publicIp: String = "",
    val isPinging: Boolean = false,
    val isDnsResolving: Boolean = false,
    val isFetchingIp: Boolean = false,
    val pingError: String? = null,
    val dnsError: String? = null,
    val ipError: String? = null
)

class DiagnosticsViewModel : androidx.lifecycle.ViewModel() {

    private val repository = NetworkDiagnosticsRepository()
    private val _uiState = MutableStateFlow(DiagnosticsUiState())
    val uiState: StateFlow<DiagnosticsUiState> = _uiState.asStateFlow()

    fun updatePingHost(host: String) {
        _uiState.value = _uiState.value.copy(pingHost = host)
    }

    fun updateDnsHost(host: String) {
        _uiState.value = _uiState.value.copy(dnsHost = host)
    }

    fun startPing() {
        val host = _uiState.value.pingHost.ifBlank { return }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isPinging = true, pingError = null)
            try {
                val result = repository.ping(host)
                _uiState.value = _uiState.value.copy(
                    pingResult = result,
                    isPinging = false,
                    pingError = if (!result.isSuccess) "Ping 失败，请检查网络连接" else null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isPinging = false,
                    pingError = e.message ?: "Ping 出错"
                )
            }
        }
    }

    fun startDnsLookup() {
        val host = _uiState.value.dnsHost.ifBlank { return }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isDnsResolving = true, dnsError = null)
            try {
                val result = repository.dnsLookup(host)
                _uiState.value = _uiState.value.copy(
                    dnsResult = result,
                    isDnsResolving = false,
                    dnsError = if (!result.isSuccess) result.errorMessage else null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isDnsResolving = false,
                    dnsError = e.message ?: "DNS 解析出错"
                )
            }
        }
    }

    fun fetchPublicIp() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isFetchingIp = true, ipError = null)
            try {
                val ip = repository.getPublicIp()
                _uiState.value = _uiState.value.copy(
                    publicIp = ip,
                    isFetchingIp = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isFetchingIp = false,
                    ipError = e.message ?: "获取公网 IP 失败"
                )
            }
        }
    }
}

package com.example.wifianalyzer.ui.scan

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.wifianalyzer.data.model.WifiNetwork
import com.example.wifianalyzer.data.repository.WifiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class WifiScanUiState(
    val networks: List<WifiNetwork> = emptyList(),
    val isScanning: Boolean = false,
    val isWifiEnabled: Boolean = true,
    val isConnected: Boolean = false,
    val currentSsid: String = "",
    val errorMessage: String? = null
)

class WifiScanViewModel(application: Application) : AndroidViewModel(application) {

    private val wifiRepository = WifiRepository(application)
    private val _uiState = MutableStateFlow(WifiScanUiState())
    val uiState: StateFlow<WifiScanUiState> = _uiState.asStateFlow()

    init {
        refreshScan()
    }

    fun refreshScan() {
        _uiState.value = _uiState.value.copy(
            isScanning = true,
            isWifiEnabled = true,
            errorMessage = null
        )
        try {
            val networks = wifiRepository.getScanResults()
            _uiState.value = _uiState.value.copy(
                networks = networks,
                isScanning = false,
                isConnected = wifiRepository.isWifiConnected(),
                currentSsid = wifiRepository.getCurrentSsid()
            )
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                isScanning = false,
                errorMessage = e.message ?: "Scan failed"
            )
        }
    }
}

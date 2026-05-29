package com.example.wifianalyzer.ui.chart

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.wifianalyzer.data.model.RssiSample
import com.example.wifianalyzer.data.repository.WifiRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class ChartUiState(
    val samples: List<RssiSample> = emptyList(),
    val isConnected: Boolean = false,
    val currentSsid: String = "",
    val isMonitoring: Boolean = false
)

class SignalChartViewModel(application: Application) : AndroidViewModel(application) {

    private val wifiRepository = WifiRepository(application)
    private val _uiState = MutableStateFlow(ChartUiState())
    val uiState: StateFlow<ChartUiState> = _uiState.asStateFlow()
    private var monitorJob: Job? = null

    init {
        startMonitoring()
    }

    fun startMonitoring() {
        if (monitorJob?.isActive == true) return
        monitorJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isMonitoring = true)
            while (isActive) {
                val isConnected = wifiRepository.isWifiConnected()
                if (isConnected) {
                    val sample = wifiRepository.getCurrentConnectionSample()
                    val samples = (_uiState.value.samples + sample).takeLast(60)
                    _uiState.value = _uiState.value.copy(
                        samples = samples,
                        isConnected = true,
                        currentSsid = wifiRepository.getCurrentSsid()
                    )
                } else {
                    _uiState.value = _uiState.value.copy(isConnected = false)
                }
                delay(1000L)
            }
        }
    }

    fun stopMonitoring() {
        monitorJob?.cancel()
        monitorJob = null
        _uiState.value = _uiState.value.copy(isMonitoring = false)
    }

    fun clearSamples() {
        _uiState.value = _uiState.value.copy(samples = emptyList())
    }

    override fun onCleared() {
        super.onCleared()
        stopMonitoring()
    }
}

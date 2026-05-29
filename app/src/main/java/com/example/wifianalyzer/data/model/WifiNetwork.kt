package com.example.wifianalyzer.data.model

data class WifiNetwork(
    val ssid: String,
    val bssid: String,
    val signalLevel: Int,      // 0-4
    val rssi: Int,             // dBm
    val frequency: Int,        // MHz
    val channel: Int,
    val security: String,
    val isCurrent: Boolean = false
) {
    val frequencyBand: String
        get() = if (frequency < 2500) "2.4 GHz" else "5 GHz"

    val signalQuality: SignalQuality
        get() = when {
            rssi >= -50 -> SignalQuality.EXCELLENT
            rssi >= -70 -> SignalQuality.GOOD
            rssi >= -80 -> SignalQuality.FAIR
            else -> SignalQuality.POOR
        }
}

enum class SignalQuality { EXCELLENT, GOOD, FAIR, POOR }

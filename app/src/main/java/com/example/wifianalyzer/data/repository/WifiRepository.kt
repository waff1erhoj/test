package com.example.wifianalyzer.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import com.example.wifianalyzer.data.model.RssiSample
import com.example.wifianalyzer.data.model.WifiNetwork
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WifiRepository(private val context: Context) {

    private val wifiManager: WifiManager
        get() = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager

    fun getScanResults(): List<WifiNetwork> {
        if (!wifiManager.isWifiEnabled) return emptyList()
        wifiManager.startScan()
        val currentBssid = wifiManager.connectionInfo?.bssid ?: ""
        return wifiManager.scanResults.map { result ->
            WifiNetwork(
                ssid = result.SSID.ifEmpty { "<hidden>" },
                bssid = result.BSSID,
                signalLevel = WifiManager.calculateSignalLevel(result.level, 5),
                rssi = result.level,
                frequency = result.frequency,
                channel = frequencyToChannel(result.frequency),
                security = parseSecurity(result.capabilities),
                isCurrent = result.BSSID == currentBssid
            )
        }.sortedByDescending { it.rssi }
    }

    fun getCurrentRssi(): Int {
        return wifiManager.connectionInfo?.rssi ?: -100
    }

    fun getCurrentLinkSpeed(): Int {
        return wifiManager.connectionInfo?.linkSpeed ?: 0
    }

    fun getCurrentFrequency(): Int {
        return wifiManager.connectionInfo?.frequency ?: 0
    }

    fun getCurrentSsid(): String {
        return wifiManager.connectionInfo?.ssid?.trim('"') ?: ""
    }

    fun getCurrentConnectionSample(): RssiSample {
        return RssiSample(
            rssi = getCurrentRssi(),
            linkSpeed = getCurrentLinkSpeed(),
            frequency = getCurrentFrequency()
        )
    }

    fun isWifiConnected(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    private fun frequencyToChannel(freq: Int): Int {
        return if (freq in 2412..2484) {
            (freq - 2412) / 5 + 1
        } else if (freq in 5170..5825) {
            (freq - 5170) / 5 + 34
        } else {
            0
        }
    }

    private fun parseSecurity(capabilities: String): String {
        return when {
            capabilities.contains("WPA3") -> "WPA3"
            capabilities.contains("WPA2") -> "WPA2"
            capabilities.contains("WPA") -> "WPA"
            capabilities.contains("WEP") -> "WEP"
            capabilities.contains("OWE") -> "OWE"
            capabilities.contains("EAP") -> "802.1X EAP"
            capabilities == "[ESS]" -> "Open"
            else -> capabilities
        }
    }
}

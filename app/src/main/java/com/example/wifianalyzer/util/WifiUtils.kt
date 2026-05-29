package com.example.wifianalyzer.util

import android.net.wifi.WifiManager

fun WifiManager.refreshScanResults(): Boolean {
    if (!isWifiEnabled) return false
    return startScan()
}

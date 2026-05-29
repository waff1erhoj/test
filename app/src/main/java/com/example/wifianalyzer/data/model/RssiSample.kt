package com.example.wifianalyzer.data.model

data class RssiSample(
    val rssi: Int,
    val linkSpeed: Int,  // Mbps
    val frequency: Int,  // MHz
    val timestamp: Long = System.currentTimeMillis()
)

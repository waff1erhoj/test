package com.example.wifianalyzer.data.model

data class PingResult(
    val host: String,
    val transmitted: Int,
    val received: Int,
    val lossPercent: Float,
    val minLatency: Float,     // ms
    val maxLatency: Float,
    val avgLatency: Float,
    val isSuccess: Boolean
)

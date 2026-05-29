package com.example.wifianalyzer.data.model

data class DnsResult(
    val hostname: String,
    val addresses: List<String>,
    val resolutionTimeMs: Float,
    val isSuccess: Boolean,
    val errorMessage: String? = null
)

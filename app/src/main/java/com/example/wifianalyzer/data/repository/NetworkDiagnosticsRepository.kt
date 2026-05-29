package com.example.wifianalyzer.data.repository

import com.example.wifianalyzer.data.model.DnsResult
import com.example.wifianalyzer.data.model.PingResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.TimeUnit

class NetworkDiagnosticsRepository {

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()

    suspend fun ping(host: String, count: Int = 4): PingResult = withContext(Dispatchers.IO) {
        val target = host.trim()
        if (target.isEmpty()) {
            return@withContext PingResult(host, count, 0, 100f, 0f, 0f, 0f, false)
        }
        try {
            val latencies = mutableListOf<Float>()
            var received = 0
            repeat(count) {
                try {
                    val start = System.nanoTime()
                    Socket().use { socket ->
                        socket.connect(InetSocketAddress(target, 443), 3000)
                    }
                    latencies.add((System.nanoTime() - start) / 1_000_000f)
                    received++
                } catch (_: Throwable) { }
            }
            if (latencies.isEmpty()) {
                PingResult(target, count, 0, 100f, 0f, 0f, 0f, false)
            } else {
                PingResult(
                    target, count, received,
                    ((count - received).toFloat() / count) * 100f,
                    latencies.minOrNull() ?: 0f,
                    latencies.maxOrNull() ?: 0f,
                    latencies.average().toFloat(),
                    received > 0
                )
            }
        } catch (_: Throwable) {
            PingResult(target, count, 0, 100f, 0f, 0f, 0f, false)
        }
    }

    suspend fun dnsLookup(hostname: String): DnsResult = withContext(Dispatchers.IO) {
        val target = hostname.trim()
        if (target.isEmpty()) {
            return@withContext DnsResult(hostname, emptyList(), 0f, false, "Hostname is empty")
        }
        try {
            val start = System.nanoTime()
            val addresses = InetAddress.getAllByName(target)
            val elapsed = (System.nanoTime() - start) / 1_000_000f
            DnsResult(target, addresses.map { it.hostAddress ?: "unknown" }, elapsed, true)
        } catch (t: Throwable) {
            DnsResult(target, emptyList(), 0f, false, t.message ?: "Unknown error")
        }
    }

    suspend fun getPublicIp(): String = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder().url("https://api.ipify.org").build()
            val response = okHttpClient.newCall(request).execute()
            response.body?.string() ?: "Unavailable"
        } catch (t: Throwable) {
            "Error: ${t.message}"
        }
    }
}

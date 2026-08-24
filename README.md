# WiFi Analyzer · WiFi 网络分析与诊断工具

一个基于 **Kotlin + Jetpack Compose** 的 Android 应用，集 **WiFi 热点扫描**、**实时信号强度监控** 与 **网络连通性诊断** 三大能力于一体，用于网络环境的可视化分析与故障排查。

> 项目作者：黄子俊 ｜ 网络工程方向 · 个人项目

---

## 功能概览

### 1. WiFi 热点扫描

- 列出周边所有 WiFi 热点，并按信号强度（RSSI）降序排列
- 展示每个热点的 **SSID / BSSID / 信号强度(dBm) / 频率 / 信道 / 加密方式**，并高亮当前已连接的热点
- 自动完成 **2.4G / 5G 频段到信道号的换算**（`2412~2484MHz → 1~13`，`5170~5825MHz → 34~165`）
- 识别常见无线安全协议：`WPA3 / WPA2 / WPA / WEP / OWE / 802.1X EAP / Open`
- 根据 RSSI 阈值（`-50 / -70 / -80 dBm`）将信号划分为「优秀 / 良好 / 一般 / 差」四档

### 2. 实时信号图表

- 通过协程实现 **每秒一次** 的信号采样循环，维护 **60 点滑动窗口**
- 使用 Compose `Canvas` 自绘折线图，叠加三档信号阈值参考线（绿/橙/红）
- 统计当前、平均、最小、最大信号强度，以及实时 **链路速率（Mbps）**
- 采样在 `ViewModel.onCleared()` 时自动取消，避免内存泄漏

### 3. 网络诊断

- **TCP Ping**：基于 `Socket.connect()`（端口 443）测量到目标主机的 RTT，统计最小/最大/平均延迟与丢包率
- **DNS 解析**：通过 `InetAddress` 解析域名，测量解析耗时并列出全部解析结果
- **公网 IP 查询**：内置多源容错策略，依次尝试 `api.ip.sb → ifconfig.me → api.ipify.org`，单源失败自动切换

---

## 技术栈

| 分类 | 技术 |
|------|------|
| 语言 | Kotlin 1.9 |
| UI | Jetpack Compose + Material 3 |
| 架构 | MVVM + StateFlow（单向数据流） |
| 导航 | Navigation Compose（底部导航栏 + 状态保存） |
| 异步 | Kotlin Coroutines |
| 网络 | OkHttp 4.12 |
| 权限 | Accompanist Permissions |
| 构建 | Android Gradle Plugin 8.2，JDK 17 |

---

## 架构设计

项目采用 **MVVM（Model-View-ViewModel）** 分层，UI 层通过 `StateFlow` 单向订阅 ViewModel 状态：

```
┌─────────────────────────────────────────┐
│  UI 层（Compose Screen / Component）      │
│    collectAsState() 订阅状态，纯声明式渲染  │
└──────────────────┬──────────────────────┘
                   │ StateFlow<UiState>
┌──────────────────▼──────────────────────┐
│  ViewModel 层                             │
│    业务逻辑 / 协程调度 / 状态合并            │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│  Repository 层                            │
│    WifiRepository / NetworkDiagnostics   │
│    封装系统 API 与网络 I/O（Dispatchers.IO）│
└─────────────────────────────────────────┘
```

核心设计要点：

- **职责分离**：`WifiRepository` 封装 `WifiManager` / `ConnectivityManager` 系统调用；`NetworkDiagnosticsRepository` 统一网络诊断逻辑，全部在 `Dispatchers.IO` 上执行，不阻塞主线程
- **状态不可变**：每个 `UiState` 均为 `data class`，通过 `copy()` 生成新状态，保证 UI 状态可预测
- **实时监控**：信号采样使用 `viewModelScope.launch { while(isActive) { ...; delay(1000) } }`，随 ViewModel 生命周期自动取消

---

## 项目结构

```
app/src/main/java/com/example/wifianalyzer/
├── MainActivity.kt                # 入口 Activity
├── WifiAnalyzerApp.kt             # Application 类
├── navigation/
│   └── AppNavigation.kt           # 底部导航 + NavHost
├── theme/                         # Material 3 主题
├── data/
│   ├── model/                     # WifiNetwork / RssiSample / PingResult / DnsResult
│   └── repository/
│       ├── WifiRepository.kt      # 扫描结果 / RSSI / 链路速率 / 频率 / 安全协议
│       └── NetworkDiagnosticsRepository.kt  # Ping / DNS / 公网 IP
├── ui/
│   ├── scan/                      # WiFi 扫描页
│   ├── chart/                     # 信号图表页
│   └── diagnostics/               # 网络诊断页
└── util/
    ├── WifiUtils.kt
    └── PermissionHelper.kt
```

---

## 构建与运行

**环境要求**

- Android Studio（Hedgehog 及以上）
- JDK 17
- Android 8.0（API 26）及以上设备

**步骤**

```bash
git clone <仓库地址>
# 用 Android Studio 打开项目，等待 Gradle 同步完成后直接运行
```

> 依赖仓库已配置阿里云镜像源（见 `settings.gradle.kts`），国内网络可正常同步。

**权限说明**

| 权限 | 用途 |
|------|------|
| `ACCESS_FINE_LOCATION` | 获取 WiFi 扫描结果（Android 6.0+ 要求） |
| `ACCESS_WIFI_STATE` / `CHANGE_WIFI_STATE` | 读取 WiFi 状态、发起扫描 |
| `ACCESS_NETWORK_STATE` | 判断当前是否连接 WiFi |
| `INTERNET` | 公网 IP 查询 |
| `NEARBY_WIFI_DEVICES` | Android 13+ 附近的 WiFi 设备 |

首次进入扫描页需授予「位置」权限，否则无法获取扫描结果。

---

## 核心实现说明

- **频率 → 信道换算**（`WifiRepository.frequencyToChannel`）：根据 IEEE 802.11 频段划分，将中心频率映射到信道号，兼容 2.4G 与 5G。
- **安全协议识别**（`WifiRepository.parseSecurity`）：从 `WifiManager` 返回的 `capabilities` 字符串中解析出 `WPA3 / WPA2 / WPA / WEP / OWE / 802.1X EAP / Open`。
- **TCP Ping 测速**（`NetworkDiagnosticsRepository.ping`）：利用 `System.nanoTime()` 计时 `Socket.connect()` 的三次握手耗时，作为 RTT 近似值，规避普通应用无法发送原始 ICMP 报文的限制。
- **公网 IP 多源容错**（`NetworkDiagnosticsRepository.getPublicIp`）：顺序尝试多个公共服务，任一返回合法 IP 即停止，提升可用性。

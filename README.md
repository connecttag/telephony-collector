# ConnectTag Telephony Collector

[![JitPack](https://jitpack.io/v/connecttag/telephony-collector.svg)](https://jitpack.io/#connecttag/telephony-collector)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)

A lightweight and comprehensive Android library for collecting SIM card details, telephony state, multi-SIM configurations, active subscriptions, carrier info, and network signal strengths.

---

## 🚀 Features

- 📱 **Multi-SIM & Subscription Detection**: Inspect all active SIM slots, physical SIM cards, and eSIMs.
- 📶 **Network & Signal Metrics**: Extract LTE, GSM, and CDMA signal levels (dBm) and network generation types (GPRS, LTE, 5G NR).
- 🔒 **Graceful Permission Handling**: Typed `CollectionResult` returning `Available`, `PermissionDenied`, or `Unsupported`.
- ⚡ **Zero External Heavy Dependencies**: Only Android standard framework and Kotlinx Serialization.
- 📦 **JitPack & Maven Ready**: Preconfigured for instant integration.

---

## 📦 Installation

### 1. Add JitPack repository

In `settings.gradle.kts`:
```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = java.net.URI("https://jitpack.io") }
    }
}
```

### 2. Add Dependency

In your module's `build.gradle.kts`:
```kotlin
dependencies {
    implementation("com.github.connecttag:telephony-collector:1.0.0")
}
```

---

## 🛠️ Usage

### Initialize Collector

```kotlin
val collector: ITelephonyCollector = TelephonyCollectorImpl(context)

when (val result = collector.collectSimCardsInfo()) {
    is CollectionResult.Available -> {
        val info = result.value
        println("Is Multi-SIM: ${info.isMultiSim}, SIM Count: ${info.simCount}")
        info.simCards?.forEach { sim ->
            println("Slot ${sim.slotIndex}: ${sim.carrierName} (${sim.countryIso}) - Network: ${sim.networkType}")
            println("Signal strength: ${sim.signalStrength?.lteSignal} dBm")
        }
    }
    is CollectionResult.PermissionDenied -> {
        println("Missing permissions: ${result.permissions.joinToString()}")
    }
    is CollectionResult.Unsupported -> {
        println("Telephony feature not supported on this device")
    }
    is CollectionResult.Error -> {
        println("Error collecting info: ${result.cause.message}")
    }
}
```

---

## 📄 License

```text
Copyright 2026 Connect Tag

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0
```

# Bio-Laguna — Android Monitor App

Early hypoxia detection for Colombian Caribbean water bodies.

[![Android](https://img.shields.io/badge/Platform-Android%207.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202024.09-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Supabase](https://img.shields.io/badge/Backend-Supabase-3ECF8E?style=flat-square&logo=supabase&logoColor=white)](https://supabase.com)
[![License](https://img.shields.io/badge/License-MIT-lightgrey?style=flat-square)](LICENSE)

---

## Table of Contents

- [Overview](#overview)
- [System Architecture](#system-architecture)
- [Features](#features)
- [Screenshots](#screenshots)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [Environment Variables](#environment-variables)
- [Data Models](#data-models)
- [Oxygen Status System](#oxygen-status-system)
- [Screens Reference](#screens-reference)
- [Permissions](#permissions)
- [Author](#author)

---

## Overview

The Bio-Laguna Android app is the mobile interface of a low-cost IoT early-warning system built to predict hypoxia events in Colombian Caribbean water bodies such as Bahía de Cartagena and Ciénaga Grande de Santa Marta.

Hypoxia — critically low dissolved oxygen (DO < 4 mg/L) — triggers mass fish die-offs that devastate local fishing communities. The Bio-Laguna system replaces expensive industrial dissolved oxygen sensors with low-cost pH, temperature, and turbidity sensors, using machine learning to estimate DO and predict hypoxic conditions up to 8 hours in advance.

The mobile app connects to a cloud backend (Supabase + Hugging Face) and surfaces sensor data, AI predictions, and a Virtual Biologist chat assistant in a clean, accessible interface targeting fishing community users.

---

## System Architecture

![System Architecture](docs/architecture/iot_architecture.svg)

---

## Features

**Interactive Map**
Real-time geographic visualization of registered buoys over OpenStreetMap tiles. Markers are color-coded by oxygen status. Tapping a marker opens a bottom sheet with live temperature, pH, turbidity, and estimated dissolved oxygen readings.

**Virtual Biologist Chat**
Conversational AI assistant backed by GPT-4o-Mini connected to the Bio-Laguna MCP server. Users select one or more buoys to scope the conversation, then ask questions in plain language. The assistant retrieves live sensor data and hypoxia predictions in real time without requiring technical knowledge from the user.

**Add Buoy**
Register a monitoring device by entering its ID manually or by scanning the QR code printed on the buoy casing. CameraX and Google ML Kit handle the camera pipeline and barcode decoding. The device ID is validated against the Supabase registry before saving.

**My Buoys**
Manage registered devices and saved favourites. Displays connection status and the latest metric summary per buoy. Supports adding and removing devices.

**Real-time Sync**
Automatic data refresh every 5 minutes, aligned with the IoT buoy transmission interval. Kotlin Coroutines and StateFlow keep the UI reactive without blocking the main thread.

**Hypoxia Alert Banner**
A prominent banner appears whenever a monitored buoy enters WARNING or CRITICAL oxygen state. Color-coded by severity level.

---

## Screenshots

| Map View | Buoy Detail | Chat Assistant |
|:---:|:---:|:---:|
| ![Map Screen](docs/screenshots/map_screen.png) | ![Buoy Detail](docs/screenshots/buoy_detail.png) | ![Chat](docs/screenshots/chat_screen.png) |

| My Buoys | Add Buoy | QR Scanner |
|:---:|:---:|:---:|
| ![My Buoys](docs/screenshots/my_buoys.png) | ![Add Buoy](docs/screenshots/add_buoy.png) | ![QR Scanner](docs/screenshots/qr_scanner.png) |

---

## Tech Stack

| Layer | Technology | Version |
|---|---|---|
| Language | Kotlin | 2.0.0 |
| UI Framework | Jetpack Compose | BOM 2024.09.00 |
| Design System | Material 3 | via Compose BOM |
| Navigation | Navigation Compose | 2.8.3 |
| Map | OSMDroid (OpenStreetMap) | 6.1.18 |
| Camera | CameraX | 1.3.4 |
| QR Scanning | Google ML Kit Barcode | 17.3.0 |
| Async | Kotlin Coroutines + StateFlow | — |
| Date / Time | kotlinx-datetime | — |
| Networking | Ktor Client (OkHttp engine) | — |
| Serialization | kotlinx.serialization | — |
| Backend / DB | Supabase (PostgreSQL) | Kotlin SDK |
| Build System | Gradle KTS | 8.7 |
| Android Plugin | AGP | 8.5.2 |
| Min SDK | Android 7.0 (API 24) | — |
| Target SDK | Android 14 (API 34) | — |

---

## Project Structure

```
app/src/main/java/com/biolagoon/monitor/
├── BioLagoonApp.kt                    # Application class — OSMDroid init
├── MainActivity.kt                    # Single activity, NavHost entry point
├── navigation/
│   └── Destination.kt                 # Sealed class defining all routes
├── ui/
│   ├── theme/
│   │   ├── Color.kt                   # Hydro-editorial color palette
│   │   ├── Type.kt                    # Typography scale
│   │   ├── Shape.kt                   # Shape tokens
│   │   └── Theme.kt                   # MaterialTheme configuration
│   ├── components/                    # Shared composables
│   │   ├── BioBottomBar.kt
│   │   ├── MetricCard.kt
│   │   ├── OxygenAlertBanner.kt
│   │   ├── PillButton.kt
│   │   ├── SearchField.kt
│   │   ├── SectionHeader.kt
│   │   └── StatusBadge.kt
│   └── screens/
│       ├── map/                       # Screen 1 — Live map
│       │   ├── MapScreen.kt
│       │   ├── MapViewModel.kt
│       │   └── components/
│       │       ├── OsmMapView.kt
│       │       └── BuoyInfoSheet.kt
│       ├── chat/                      # Screen 2 — Virtual Biologist
│       │   ├── ChatScreen.kt
│       │   ├── ChatViewModel.kt
│       │   └── components/
│       │       ├── MessageBubble.kt
│       │       └── BuoyMultiSelector.kt
│       ├── addbuoy/                   # Screen 3 — Register a buoy
│       │   ├── AddBuoyScreen.kt
│       │   ├── AddBuoyViewModel.kt
│       │   └── components/
│       │       └── QrScannerPreview.kt
│       └── mybuoys/                   # Screen 4 — Device management
│           ├── MyBuoysScreen.kt
│           └── MyBuoysViewModel.kt
└── data/
    ├── model/
    │   ├── BuoyStatus.kt
    │   ├── SensorReading.kt
    │   ├── ChatMessage.kt
    │   └── LatLon.kt
    ├── remote/model/
    │   └── DeviceLocationDto.kt
    ├── repository/
    │   ├── ChatRepository.kt
    │   └── FakeChatRepository.kt
    └── di/
        └── ServiceLocator.kt
```

---

## Getting Started

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 11 or newer
- Android SDK with API 34 installed
- Android device or emulator running API 24 or higher (Pixel 6 API 34 recommended)

### 1. Clone the repository

```bash
git clone https://github.com/Valentinadlh/bio-laguna-android.git
cd bio-laguna-android
```

### 2. Configure environment variables

Create a `local.properties` file at the project root (next to `settings.gradle.kts`):

```properties
# local.properties — do not commit this file
sdk.dir=/path/to/your/Android/sdk

SUPABASE_URL=https://your-project-ref.supabase.co
SUPABASE_ANON_KEY=your-supabase-anon-key
```

These values are injected into `BuildConfig` at compile time and are never hardcoded in source files.

### 3. Open in Android Studio

1. Select **File → Open** and choose the `App Mobile` root folder.
2. Wait for Gradle Sync to complete.
3. Accept any SDK or build-tools installation prompts.
4. Press **Run** to build and deploy to a device or emulator.

> If sync fails with `gradle-wrapper.jar not found`, generate the wrapper once:
> ```powershell
> gradle wrapper --gradle-version 8.7
> ```

---

## Environment Variables

| Variable | Description | Source |
|---|---|---|
| `SUPABASE_URL` | Supabase project URL | Dashboard → Settings → API |
| `SUPABASE_ANON_KEY` | Supabase anonymous public key | Dashboard → Settings → API |

Both are read from `local.properties` by `app/build.gradle.kts` and exposed as `BuildConfig` fields.

---

## Data Models

### SensorReading

```kotlin
data class SensorReading(
    val temperatureC: Double,       // Water temperature in °C
    val pH: Double,                 // pH scale 0–14
    val turbidityNtu: Double,       // Turbidity in NTU
    val inferredOxygenMgL: Double,  // Dissolved oxygen estimated by ML model (mg/L)
    val timestamp: Instant
)
```

### BuoyStatus

```kotlin
enum class BuoyStatus {
    STABLE,          // DO > 6 mg/L
    WARNING_LOW_O2,  // DO 4–6 mg/L
    CRITICAL,        // DO < 4 mg/L — hypoxia threshold
    OFFLINE          // No recent transmission
}
```

### ChatMessage

```kotlin
data class ChatMessage(
    val role: Role,   // USER or ASSISTANT
    val text: String,
    val timestamp: Instant
)
```

---

## Oxygen Status System

Dissolved oxygen status is computed by the TCN-LSTM classifier hosted on Hugging Face Spaces and stored in Supabase alongside every sensor reading. No on-device inference is performed.

| Status | DO Range | Map Marker | UI Alert |
|---|---|---|---|
| `STABLE` | > 6 mg/L | Green | None |
| `WARNING_LOW_O2` | 4 – 6 mg/L | Amber | Yellow banner |
| `CRITICAL` | < 4 mg/L | Red | Red banner |
| `OFFLINE` | No data | Grey | Connectivity notice |

The 4 mg/L hypoxia threshold follows the internationally accepted criterion for aquatic ecosystem stress, consistent with the Bio-Laguna ML dataset of 51,425 records collected in controlled lab conditions.

---

## Screens Reference

### Map (`/map`)

Full-screen OSMDroid map with OpenStreetMap tiles. A floating header with a search field allows filtering visible buoys by name. Tapping a buoy marker opens a modal bottom sheet showing current temperature, pH, turbidity, estimated DO, status badge, and timestamp of the last received reading.

### Chat (`/chat`)

A multi-buoy selector at the top scopes the conversation to specific devices. A scrollable message list renders user and assistant turns. The composer includes a text field and a send button; the view auto-scrolls on new messages. The backend proxies requests to GPT-4o-Mini via the Bio-Laguna MCP server.

### Add Buoy (`/add_buoy`)

Supports two registration flows: manual entry of a device ID (e.g., `BIO-A1`) or QR scan via CameraX and ML Kit, which extracts the device ID automatically from the label printed on the physical buoy. The ID is validated against the Supabase `devices` table before saving.

### My Buoys (`/my_buoys`)

Lists owned devices and saved favourites. Shows connection status and a compact metric summary per buoy. A floating action button navigates to Add Buoy.

---

## Permissions

| Permission | Purpose |
|---|---|
| `INTERNET` | OSM map tiles, Supabase API, downloadable fonts |
| `ACCESS_COARSE_LOCATION` | Approximate user location for map centering |
| `ACCESS_FINE_LOCATION` | Precise GPS for buoy proximity sorting |
| `CAMERA` | QR code scanner on the Add Buoy screen |

Location permissions are requested at runtime on Android 6.0 and above. Camera permission is requested when the user navigates to the QR scanner.

---

## Author

Bio-Laguna was designed, developed, and is solely maintained by **Valentina De la Hoz** — sole creator and author of the entire project: concept, architecture, mobile app, and backend integration.

- GitHub: [@Valentinadlh](https://github.com/Valentinadlh)

This is an independent personal project. All work, code, and design are the author's own.

---

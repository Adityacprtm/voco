# Voco

**Automated Islamic Prayer Time & Google Cast Azan Player for Always-On Android Devices**

Voco is a native Android application (`dev.adityacprtm.voco`) built to run 24/7 on a dedicated home Android device and automatically stream Azan audio to **Google Nest, Google Home, and Chromecast** speakers on your local Wi-Fi network — complete with offline schedule caching, exact Doze-safe alarms, and automatic speaker volume restoration.

---

## Features

- **Offline-First Prayer Engine**
  - Defaults to **MyQuran API v2 (Kemenag RI)** with Indonesian city/kabupaten search, and falls back to **Aladhan API** for global coordinates.
  - Caches 60 days (current + next month) in **Room**, ensuring Azan continues uninterrupted even if internet connectivity drops.
  - Live countdown timer to the next prayer with per-prayer enable toggles (**Subuh, Dzuhur, Ashar, Maghrib, Isya**) and fine-grained minute offsets (`-15` to `+15` min).
- **Automated Google Cast Streaming**
  - Local Wi-Fi mDNS discovery via **AndroidX MediaRouter** and **Google Cast SDK** (`DEFAULT_MEDIA_RECEIVER_APPLICATION_ID`).
  - Persists your target speaker or speaker group (`routeId`) in **Jetpack DataStore** for unattended reconnection before every prayer.
  - Embedded **Ktor CIO** local HTTP server with `PartialContent` (HTTP Range) support to serve built-in or custom local MP3 files over LAN.
  - **Test Cast** button on the dashboard for instant 10-second verification.
- **Smart Volume Restoration**
  - Captures the Cast speaker's current volume and mute state before Azan, raises it to your configured Azan volume, waits for playback completion (`MediaStatus.IDLE_REASON_FINISHED`), and restores the original speaker volume automatically.
- **Always-On Reliability**
  - `AlarmManager.setExactAndAllowWhileIdle()` for exact-second triggers across Android Doze mode.
  - `mediaPlayback` Foreground Service with a partial `WakeLock` during active Cast streaming.
  - `BOOT_COMPLETED` / `MY_PACKAGE_REPLACED` / `TIME_SET` / `TIMEZONE_CHANGED` BroadcastReceiver for automatic alarm recovery after reboots or clock changes.
  - Daily midnight `WorkManager` sync (`HiltWorker`) to top up the offline Room cache and verify scheduled alarms.
  - Built-in **Device Health** indicator checking Exact Alarm permission, Notifications, Battery Optimization exemption, and Wi-Fi LAN IP reachability.

---

## Tech Stack

| Layer | Libraries & Frameworks |
| --- | --- |
| **Language & Async** | Kotlin 2.2, Coroutines, Flow |
| **UI** | Jetpack Compose (BOM `2026.09.00`), Material 3, Navigation Compose |
| **Architecture & DI** | Clean Architecture + MVVM, Dagger Hilt `2.60.1` (KSP), AndroidX Hilt `1.3.0` |
| **Local Storage** | Room `2.8.5`, Jetpack DataStore Preferences `1.2.1` |
| **Networking** | Retrofit `3.0.0`, OkHttp `5.5.1`, Kotlinx Serialization |
| **Local Streaming & Cast** | Ktor Server CIO `3.6.1` (`PartialContent`), Google Cast SDK `23.0.0`, MediaRouter `1.8.1` |
| **Background Scheduling** | `AlarmManager`, WorkManager `2.12.0`, Foreground Service (`mediaPlayback`) |

---

## Project Structure

```text
app/src/main/java/dev/adityacprtm/voco/
├── domain/        # Pure models, repository interfaces, and use cases
├── data/          # MyQuran & Aladhan Retrofit APIs, Room DB, DataStore, repository impls
├── cast/          # CastOptionsProvider, MediaRouter discovery, CastAzanController, Ktor CIO server
├── scheduler/     # Exact AlarmManager scheduler, BroadcastReceivers, Foreground Service, WorkManager
├── di/            # Hilt modules (Network, Database, Repositories)
└── presentation/  # Material 3 Theme, Navigation, Dashboard & Settings screens + ViewModels
```

---

## Setup & Audio Assets

### 1. Replace Placeholder Azan MP3s (Optional)
The repository includes minimal silent placeholder MP3s so the project compiles out of the box:
- `app/src/main/res/raw/azan_regular.mp3`
- `app/src/main/res/raw/azan_fajr.mp3`

Replace these files with your preferred MP3 recitations, or select custom local MP3 files at runtime via **Voco Settings → Azan Audio Assets** (Storage Access Framework).

### 2. Build & Test
Open the project in **Android Studio** (JDK 17, Android SDK 36):

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

### 3. Always-On Device Checklist
On your dedicated home Android device, open Voco and complete any prompts shown in the **Device Health** banner:
1. Grant **Alarms & Reminders** (`SCHEDULE_EXACT_ALARM`)
2. Allow **Notifications** (`POST_NOTIFICATIONS`)
3. Disable **Battery Optimization** for Voco
4. Connect both the Android device and your Google Nest / Home speaker to the same Wi-Fi LAN

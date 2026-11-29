<div align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="design/icons/voco_icon_dark_1024.png" />
    <source media="(prefers-color-scheme: light)" srcset="design/icons/voco_icon_light_1024.png" />
    <img src="design/icons/voco_icon_dark_1024.png" alt="Voco App Icon" width="96" height="96" />
  </picture>

  <h1>Voco</h1>

  <p>
    <strong>Automated Islamic Prayer Time &amp; Google Cast Azan Player for Always-On Android Devices</strong>
  </p>

  <p>
    <a href="https://github.com/Adityacprtm/voco/actions/workflows/build-apk.yml">
      <img src="https://github.com/Adityacprtm/voco/actions/workflows/build-apk.yml/badge.svg" alt="Build Android APK" />
    </a>
    <a href="https://github.com/Adityacprtm/voco/releases/latest">
      <img src="https://img.shields.io/github/v/release/Adityacprtm/voco?label=release&color=10b981" alt="Latest Release" />
    </a>
    <img src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3DDC84?logo=android&logoColor=white" alt="Android 8.0+ (API 26)" />
    <a href="LICENSE">
      <img src="https://img.shields.io/badge/license-MIT-blue.svg" alt="MIT License" />
    </a>
  </p>

  <p>
    <a href="https://voco.adityacprtm.dev">Website</a>
    &middot;
    <a href="https://github.com/Adityacprtm/voco/releases/latest">Download APK</a>
    &middot;
    <a href="https://github.com/Adityacprtm/voco/issues">Report Bug / Request Feature</a>
    &middot;
    <a href="SECURITY.md">Security Policy</a>
  </p>
</div>

---

Voco is a native Android application (`dev.adityacprtm.voco`) built to run 24/7 on a dedicated home Android device and automatically stream Azan audio to **Google Nest, Google Home, and Chromecast** speakers on your local Wi-Fi network — complete with 60-day offline schedule caching, Doze-safe exact alarms, and automatic speaker volume restoration. Zero cloud backend, zero accounts, and zero tracking.

---

## Features

- **Offline-First Prayer Engine**
  - Defaults to **MyQuran API v2 (Kemenag RI)** with Indonesian city/kabupaten search, and falls back to **Aladhan API** for global coordinates.
  - Caches **60 days** (current + next month) in **Room**, ensuring Azan continues uninterrupted even if internet connectivity drops.
  - Live countdown timer to the next prayer with per-prayer enable toggles (**Subuh, Dzuhur, Ashar, Maghrib, Isya**) and fine-grained minute offsets (`-15` to `+15` min).
- **Automated Google Cast Streaming**
  - Local Wi-Fi mDNS discovery via **AndroidX MediaRouter** and **Google Cast SDK** (`DEFAULT_MEDIA_RECEIVER_APPLICATION_ID`) with Wi-Fi multicast lock handling.
  - Persists your target speaker or speaker group (`routeId`) in **Jetpack DataStore** for unattended reconnection before every prayer.
  - Embedded **Ktor CIO** local HTTP server with `PartialContent` (HTTP Range) support to serve built-in or custom local MP3 files over LAN.
  - **Test Cast** button on the dashboard for instant 10-second verification.
- **Smart Volume Restoration**
  - Captures the Cast speaker's current volume and mute state before Azan, adjusts it to your configured Azan volume, waits for playback completion (`MediaStatus.IDLE_REASON_FINISHED`), and restores the original speaker volume automatically.
- **Always-On Reliability**
  - `AlarmManager.setExactAndAllowWhileIdle()` for exact-second triggers across Android Doze mode.
  - `mediaPlayback` Foreground Service with a partial `WakeLock` and brief screen-wake during Cast discovery when the screen is off.
  - `BOOT_COMPLETED` / `MY_PACKAGE_REPLACED` / `TIME_SET` / `TIMEZONE_CHANGED` `BroadcastReceiver` for automatic alarm recovery after reboots or clock changes.
  - Daily midnight `WorkManager` sync (`HiltWorker`) to top up the offline Room cache and verify scheduled alarms.
  - Built-in **Device Health** indicator checking Exact Alarm permission, Notifications, Battery Optimization exemption, and Wi-Fi LAN IP reachability.

---

## Download & Setup

### 1. Install the APK
Download the latest signed APK from [GitHub Releases](https://github.com/Adityacprtm/voco/releases/latest) (requires **Android 8.0 / API 26** or higher) and install it on your dedicated home Android device.

### 2. Complete the Always-On Device Checklist
Open Voco and resolve any items flagged in the **Device Health** banner:
1. Grant **Alarms & Reminders** (`SCHEDULE_EXACT_ALARM`)
2. Allow **Notifications** (`POST_NOTIFICATIONS`)
3. Disable **Battery Optimization** for Voco
4. Connect both the Android device and your Google Nest / Home / Chromecast speaker to the same Wi-Fi LAN

### 3. Pick Your Location & Speaker
1. Select your Indonesian city/kabupaten (MyQuran) or coordinates (Aladhan).
2. Choose your target Cast speaker or speaker group and run **Test Cast**.
3. *(Optional)* Customize Azan audio files via **Settings → Azan Audio Assets** using Android's Storage Access Framework (SAF).

---

## Tech Stack

| Layer | Libraries & Frameworks |
| --- | --- |
| **Language & Async** | Kotlin `2.3.0`, Coroutines `1.10.2`, Flow |
| **Android UI** | Jetpack Compose (BOM `2026.09.00`), Material 3, Navigation Compose `2.10.2` |
| **Architecture & DI** | Clean Architecture + MVVM, Dagger Hilt `2.60.1` (KSP `2.3.6`), AndroidX Hilt `1.3.0` |
| **Local Storage** | Room `2.8.5`, Jetpack DataStore Preferences `1.2.1` |
| **Networking** | Retrofit `3.0.0`, OkHttp `5.5.1`, Kotlinx Serialization `1.8.1` |
| **Local Streaming & Cast** | Ktor Server CIO `3.6.1` (`PartialContent`), Google Cast SDK `23.0.0`, MediaRouter `1.8.1` |
| **Background Scheduling** | `AlarmManager`, WorkManager `2.12.0`, Foreground Service (`mediaPlayback`) |
| **Landing Website (`web/`)** | Astro, Tailwind CSS, TypeScript (deployed on Vercel) |

---

## Repository Structure

```text
voco/
├── app/                                # Native Android application (dev.adityacprtm.voco)
│   └── src/main/java/dev/adityacprtm/voco/
│       ├── domain/                     # Pure models, repository interfaces, and use cases
│       ├── data/                       # MyQuran & Aladhan Retrofit APIs, Room DB, DataStore
│       ├── cast/                       # CastOptionsProvider, MediaRouter, CastAzanController, Ktor CIO server
│       ├── scheduler/                  # Exact AlarmManager, BroadcastReceivers, Foreground Service, WorkManager
│       ├── di/                         # Hilt modules (Network, Database, Repositories)
│       └── presentation/               # Material 3 Theme, Navigation, Dashboard & Settings UI
├── web/                                # Astro + Tailwind landing site (voco.adityacprtm.dev)
├── design/                             # App icon assets (dark, light, tinted, Play Store)
└── .github/workflows/                  # CI (APK build/test, web PR typecheck) & signed Release workflows
```

---

## Building from Source

### Android App (`app/`)
**Prerequisites:** JDK 17, Android SDK 37 (`compileSdk 37`, `targetSdk 36`, `minSdk 26`), and Gradle `9.3.1` (or Android Studio).

```bash
# Run unit tests
gradle testDebugUnitTest

# Build debug APK
gradle assembleDebug
```

Built-in Azan audio assets live in `app/src/main/res/raw/azan_regular.mp3` and `app/src/main/res/raw/azan_fajr.mp3`. You can replace them at build time or select custom local MP3 files at runtime in **Settings → Azan Audio Assets**.

### Landing Website (`web/`)
**Prerequisites:** Node.js 22+ and `pnpm`.

```bash
cd web
pnpm install
pnpm dev      # Local dev server
pnpm check    # Astro + TypeScript check
pnpm build    # Production static build
```

---

## Contributing & Security

- Contributions are welcome! Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request.
- To report a security vulnerability privately, see [SECURITY.md](SECURITY.md).

## License

Voco is released under the [MIT License](LICENSE).

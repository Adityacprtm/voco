# Voco — Automated Islamic Prayer Time & Google Cast Azan Player

**Voco** is a native Android application (`dev.adityacprtm.voco`) built for always-on home Android devices to automatically cast Azan audio to Google Nest, Google Home, or Chromecast speakers on the local Wi-Fi network.

## Highlights
- **Offline-First Prayer Engine:** Fetches 60 days (current + next month) from **MyQuran API v2** (Kemenag RI) with automatic fallback to **Aladhan API**, cached in Room.
- **Google Cast + Embedded HTTP Audio Server:** Streams built-in or user-selected MP3 files over LAN using an embedded **Ktor CIO** server with HTTP Range (`PartialContent`) support.
- **Smart Volume Restoration:** Captures the Cast speaker's volume/mute state before Azan, sets the configured Azan volume, waits for `MediaStatus.IDLE_REASON_FINISHED`, and restores the original volume.
- **Always-On Reliability:** Exact alarms via `AlarmManager.setExactAndAllowWhileIdle()`, Foreground Service (`mediaPlayback`) with WakeLock, `BOOT_COMPLETED` / `TIME_SET` / `TIMEZONE_CHANGED` rescheduling, and daily midnight `WorkManager` sync.

## Replacing Placeholder Audio Assets
The repository ships with tiny valid silent MP3 placeholders at:
- `app/src/main/res/raw/azan_regular.mp3`
- `app/src/main/res/raw/azan_fajr.mp3`

Replace both files with your preferred high-quality MP3 recitations (or choose custom local MP3 files at runtime from **Voco Settings → Azan Audio Assets**).

## Building
Open the project in **Android Studio** (JDK 17, Android SDK 35) and run `./gradlew assembleDebug` or `./gradlew testDebugUnitTest`.

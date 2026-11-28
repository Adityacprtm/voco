# Security Policy

## Supported Versions

Security updates are provided for the latest release line of **Voco** (`dev.adityacprtm.voco`):

| Version | Supported |
| --- | --- |
| `1.1.x` (`main`) | :white_check_mark: Yes |
| `1.0.x` (latest release) | :white_check_mark: Yes (fixed in next release) |
| `< 1.0.0` | :x: No |

We recommend always running the latest APK/AAB from [GitHub Releases](https://github.com/Adityacprtm/voco/releases).

---

## Reporting a Vulnerability

**Please do not report security vulnerabilities through public GitHub issues, discussions, or pull requests.**

Instead, report vulnerabilities privately using **GitHub Private Vulnerability Reporting**:

1. Go to the [Security Advisories](https://github.com/Adityacprtm/voco/security/advisories/new) page for this repository.
2. Click **"Report a vulnerability"** and provide as much detail as possible:
   - Affected component (`app/` Android app, `web/` landing site, or `.github/workflows/` CI/CD)
   - Affected version, release tag, or commit hash
   - Device model and Android version / API level (for Android issues)
   - Clear step-by-step reproduction instructions or proof of concept
   - Potential impact and any suggested remediation

### What to Expect

- **Acknowledgment:** You should receive an initial response within **5 business days**.
- **Triage & Updates:** We will investigate, confirm whether the issue is in scope, and keep you updated on the fix timeline.
- **Coordinated Disclosure:** Once a fix is prepared and released, we will publish a security advisory and credit you if you wish. Please allow reasonable time to release a fix before disclosing details publicly.

---

## Scope

### In Scope

- **Android Application (`app/`):**
  - Embedded Ktor CIO local audio server (`LocalAudioHttpServer`) — e.g., path traversal, arbitrary file/URI read, request smuggling, or denial of service.
  - Storage Access Framework (SAF) custom audio URI handling.
  - Android component security (`AndroidManifest.xml` exported activities, services, and broadcast receivers) and intent handling.
  - Outbound API handling (`api.myquran.com`, `api.aladhan.com`) and response parsing.
  - Local data handling in Room (`VocoDatabase`) and Jetpack DataStore (`voco_settings`).
- **Landing Website (`web/`):**
  - Astro static site and security header / routing configuration (`web/vercel.json`).
- **Build & Release Pipeline (`.github/workflows/`):**
  - GitHub Actions workflow security, dependency supply chain, and APK/AAB release signing.

### Out of Scope / Known Design Trade-offs

- **Cleartext HTTP on the local Wi-Fi LAN during Cast playback:** To stream Azan MP3s to Google Nest / Home / Chromecast speakers via the Default Media Receiver, `LocalAudioHttpServer` temporarily binds to `0.0.0.0` (ports `8765–8775`) over HTTP only while casting is active and stops immediately after playback completes. Simply reporting that local Cast streaming uses unauthenticated LAN HTTP is expected behavior; however, vulnerabilities that allow reading unauthorized files or crashing the app/service through this server **are** in scope.
- **Third-party services & SDKs:** Vulnerabilities solely within external prayer-time APIs (`api.myquran.com`, `api.aladhan.com`), Google Play Services / Google Cast SDK, or Android OS itself should be reported to their respective vendors.
- **Local / physical device compromise:** Voco is designed to run on a dedicated home Android device and does not store user credentials, payment data, or personal accounts. Issues requiring physical access, ADB access, or a rooted device are generally out of scope.

---

## Security Notes for Users

- **Official Downloads:** Only install Voco APKs from [GitHub Releases](https://github.com/Adityacprtm/voco/releases) or build directly from source.
- **Network Privacy:** External prayer-time API requests enforce HTTPS (`cleartextTrafficPermitted="false"` in `network_security_config.xml`). Voco has no user accounts, cloud backend, or third-party analytics.
- **Trusted Networks:** Because Voco streams audio over your local network to Cast speakers, run it on a trusted home Wi-Fi network.

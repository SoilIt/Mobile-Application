<p align="center">
  <img src="app/src/main/res/drawable/logo.png" width="88" alt="SoilIt Logo" />
</p>

<h1 align="center">SoilIt Mobile</h1>

<p align="center">
  An offline-first Android companion for Indonesian soil screening, practical agronomy estimates, and ESP32 soil telemetry.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=flat-square" alt="Kotlin 2.0.21" />
  <img src="https://img.shields.io/badge/Jetpack_Compose-Strong_Skipping-4285F4?style=flat-square" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Android-API_24%E2%80%9335-3DDC84?style=flat-square" alt="Android API 24-35" />
  <img src="https://img.shields.io/badge/Release_APK-12.66_MB_(per--ABI)-16794B?style=flat-square" alt="Release APK 12.66 MB" />
  <img src="https://img.shields.io/badge/Languages-ID_%7C_EN-5A606D?style=flat-square" alt="Bilingual ID and EN" />
</p>

---

## Why SoilIt Exists

Farming in Indonesia rarely happens next to a soil laboratory or under steady 5G coverage. Most day-to-day land decisions—picking a crop rotation, estimating how much dolomite lime to spread on acidic soil, or checking whether topsoil is drying out—happen out in the field, often offline and on modest **2–3 GB RAM Android phones**.

SoilIt started as a **Bangkit 2023 Capstone** project and has since been rebuilt from the ground up around three practical constraints:

1. **Useful without internet.** Soil classification, all 11 Indonesian soil profiles, 220 crop recommendations, 4 agronomic calculators, scan history, and PDF lab sheets all work locally on the device.
2. **Calm, readable interface.** Built with bundled **Plus Jakarta Sans** typography, crisp grouped surfaces, tabular numbers that do not jitter when dragging sliders, and instant **Bahasa Indonesia ↔ English** + **Light / True OLED Dark** switching.
3. **Respectful of older hardware.** Lazy on-demand TensorFlow Lite loading, strict bitmap/camera memory ceilings, and R8 Full-Mode ABI splits keep the app lightweight enough to sit comfortably on entry-level Android devices.

---

## Screenshots

Captured directly from the production R8-minified release build (`v2.2.0`) running on Android 16:

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/screenshots/home-light.webp" width="250" alt="Home Dashboard Light Mode" /><br />
      <sub><strong>Home (Light • Bahasa Indonesia)</strong><br />Latest scan, top-3 crop pills & live IoT strip</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/screenshots/home-dark.webp" width="250" alt="Home Dashboard OLED Dark Mode" /><br />
      <sub><strong>Home (OLED Dark • English)</strong><br />True <code>#000000</code> dark mode & 1-tap language switch</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/screenshots/scanner.webp" width="250" alt="AI Soil Scanner" /><br />
      <sub><strong>AI Soil Scanner (CameraX)</strong><br />Live viewfinder, gallery picker & built-in soil test samples</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <img src="docs/screenshots/lab-report.webp" width="250" alt="Soil Lab Report" /><br />
      <sub><strong>Soil Lab Report</strong><br />Top-5 confidence distribution, NPK profile & A4 PDF export</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/screenshots/soil-atlas.webp" width="250" alt="11 Indonesian Soil Atlas" /><br />
      <sub><strong>11 Indonesian Soil Atlas</strong><br />220 curated crop matches, pH bands & treatment plans</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/screenshots/calculator.webp" width="250" alt="Agronomic Calculators" /><br />
      <sub><strong>Agronomic Calculators</strong><br />NPK, Dolomite/pH, Irrigation & Spacing with Copy/Share</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <img src="docs/screenshots/iot-monitor.webp" width="250" alt="IoT Soil Telemetry Monitor" /><br />
      <sub><strong>IoT Soil Telemetry</strong><br />ESP32 DHT11 + FC28 live polling & offline field simulator</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/screenshots/model-hub.webp" width="250" alt="AI Model Hub and OTA" /><br />
      <sub><strong>AI Model Hub & OTA</strong><br />On-Device / Hybrid / Cloud modes & periodic model sync</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/screenshots/settings.webp" width="250" alt="Settings and Memory Health" /><br />
      <sub><strong>Settings & Memory Health</strong><br />Instant theme/language switch, live heap readout & cache clear</sub>
    </td>
  </tr>
</table>

---

## What SoilIt Does (and Honest Scope)

### 1. On-Device Soil Screening, Hybrid Escalation & OTA Model Updates
- Runs our bundled **MobileNetV2 FP32 TensorFlow Lite** model (`modelsoildetection.tflite`, 11 Indonesian soil classes) locally using the XNNPACK CPU delegate.
- **Three runtime inference modes** in the **AI Model Hub**:
  - **On-Device TFLite** — 100% offline local inference.
  - **Hybrid Auto** — runs locally first; if Top-1 confidence falls below your threshold (default `72%`) and you have signal, cross-checks with a Cloud `/predict` endpoint.
  - **Cloud API** — sends soil photos directly to your inference server, falling back to local TFLite automatically if offline.
- **Periodic OTA Updates (`WorkManager`)** — polls a JSON manifest ([`docs/model_manifest.example.json`](docs/model_manifest.example.json)), streams `.tflite` + `labels.txt` in a single `8 KB` pass while computing **SHA-256**, verifies tensor shapes with a lightweight dry-run load, and atomically swaps the model—plus 1-tap local `.tflite` file import and rollback to the bundled baseline.

> **A note on field accuracy:** Smartphone camera soil classification is genuinely sensitive to direct sunlight, harsh shadows, surface moisture, and camera white balance. SoilIt is designed as a **rapid field screening aid**, not a replacement for certified chemical laboratory soil testing. For that reason, the app always displays the full **Top-5 probability distribution** rather than hiding uncertainty behind a single label, and pairs visual classification with reference pH/NPK ranges, sensor telemetry, and agronomic calculators.

### 2. Indonesian Soil Atlas (11 Soils • 220 Curated Crops)
Bilingual scientific reference covering all 11 major soil classes in the SoilIt dataset (`Aluvial`, `Gambut`, `Humus`, `Kapur`, `Laterit`, `Liat`, `Litosol`, `Organosol`, `Pasir`, `Regosol`, `Vulkanik`), each paired with pH ranges, N/P/K baselines, drainage notes, a 4-step soil conditioning plan, and **20 curated crop recommendations** sourced from [`SoilIt/Machine-Learning-Application`](https://github.com/SoilIt/Machine-Learning-Application).

### 3. Practical Field Calculators
Four rule-of-thumb calculators tuned around Indonesian soil fertility & buffer characteristics:
- **NPK & Organic Compost** — Urea (46% N), SP-36, KCl, and organic compost scaled by soil fertility and area, with split-application timing.
- **pH Amendment** — Dolomite lime for acidic soils (e.g., Gambut/Laterit) vs. elemental sulfur for alkaline limestone soils (Kapur).
- **Precision Irrigation** — Estimated daily liters/ha, ETc (mm/day), and watering interval, with 1-tap auto-fill from the latest IoT sensor reading.
- **Planting Spacing & Yield** — Plant population, +10% nursery/seedling buffer, and estimated harvest output.
- Every calculator includes 1-tap **Copy** and **Share** formatted cleanly for WhatsApp or field notes.

### 4. IoT Sensor Monitor (ESP32 DHT11 + FC28)
Connects over HTTP to [`SoilIt/IoT-Application`](https://github.com/SoilIt/IoT-Application) for live soil moisture and temperature readings with a dual sparkline trend and `Good / Average / Bad` microclimate classification. When you do not have hardware nearby, switch to **Field Simulator** (Optimal, Midday Drought, Waterlogged, Highland presets + manual sliders) to test end-to-end workflows.

### 5. Offline History & A4 PDF Lab Sheets
Every scan is persisted locally in **Room** with field-level summary stats and optional cloud sync to [`SoilIt/Backend-Application`](https://github.com/SoilIt/Backend-Application). Any scan can be exported as a clean A4 **PDF Lab Report** (typeset with Plus Jakarta Sans) via Scoped Storage and `FileProvider`.

---

## Engineering Notes & Measured Trade-Offs

Designing for 2 GB RAM devices meant treating memory, startup work, and APK bytes as first-class design constraints rather than an afterthought:

- **Zero-startup-tax container (`SoilItApp`):** Neither Room, OkHttp, Gson, Coil, nor TensorFlow Lite initialize during `Application.onCreate()`. Dependencies flow lazily into `SoilItRepository`, and Coil shares a single compact `OkHttpClient` (`ConnectionPool(3, 30s)`) instead of spinning up its own socket pool.
- **Lazy TFLite & reusable buffers (`SoilInferenceEngine`):** Native TFLite + XNNPACK load only when the user enters the scanner, reuse pre-allocated input/output buffers across frames (eliminating per-frame GC spikes), drop excess live frames via `tryLock()` instead of queuing bitmaps, and proactively release native memory on `onTrimMemory()` or scanner teardown on low-RAM phones.
- **Bounded camera & image pipelines (`ScannerScreen`, `BitmapDecoder`):** Gallery photos decode through a single `ParcelFileDescriptor` (`Os.lseek`) with 2-pass `inJustDecodeBounds` + `inSampleSize` capped at `640px`. CameraX caps capture (`960×720`) and runs live analysis in `480×360` `RGBA_8888` directly (skipping YUV→JPEG double copies).
- **APK packaging trade-offs (`app/build.gradle`):**
  - `assets/modelsoildetection.tflite` (`9.08 MB`) is intentionally kept uncompressed (`noCompress`) so Android can memory-map (`mmap`) weights straight from storage without copying 9.5 MB into heap RAM.
  - Native JNI libraries (`libtensorflowlite_jni.so`) use `useLegacyPackaging = true` + per-ABI splits (`armeabi-v7a`, `arm64-v8a`, `x86_64`, `universal`) alongside R8 Full-Mode and `resourceConfigurations ['en', 'in']`—leaving the official FP32 model intact while trimming the entire app around it down to **~3.6–3.8 MB**.

### Measured Benchmarks

Recorded on an Android 16 `x86_64` emulator (`medium_phone`) from the R8 Full-Mode release build (`v2.2.0`) via Gradle outputs and `adb shell dumpsys meminfo`. Real-world latency and RAM will naturally vary by SoC, OS version, and vendor camera HAL.

| Metric | Early v2.0 (Debug) | **v2.2 (R8 Full-Mode Release)** | Notes |
|---|---:|---:|---|
| **Release APK (`armeabi-v7a`)** | `49.20 MB` | **`12.66 MB`** | `-74.3%` — includes `9.08 MB` FP32 `.tflite` model |
| **Release APK (`arm64-v8a`)** | `49.20 MB` | **`12.84 MB`** | Only `3.76 MB` non-model overhead (`1.98 MB` single `classes.dex`) |
| **Release APK (`universal`)** | `49.20 MB` | **`17.46 MB`** | All 3 ABIs (`armeabi-v7a`, `arm64-v8a`, `x86_64`) |
| **Idle Startup Total PSS** | `~105+ MB` | **`38.4 – 42.6 MB`** | Java heap `~5.9 – 6.6 MB`, 0 MB TFLite until first scan |
| **Post-Full-Tour Total PSS** | Unbounded | **`51.4 MB`** | After visiting all 9 screens + live CameraX + TFLite inference |
| **Cold Launch (`TotalTime`)** | `10,473 ms` | **`2,562 ms`** | Measured via `am start -W` with Baseline Profile |

---

## Building & Running Locally

**Requirements:** JDK 17, Android SDK 35 (`minSdk 24`, `targetSdk 35`).

```bash
# 1. Run unit tests (11 soils x 20 crops, NPK/pH math, IoT classifier, Cloud parser)
./gradlew testDebugUnitTest

# 2. Build debug APKs (per-ABI + universal)
./gradlew assembleDebug

# 3. Build R8 Full-Mode minified release APKs (per-ABI + universal)
./gradlew assembleRelease
```

Outputs are written to `app/build/outputs/apk/release/`:
- `app-armeabi-v7a-release.apk` — 32-bit / entry-level 2 GB RAM devices
- `app-arm64-v8a-release.apk` — modern 64-bit Android phones
- `app-x86_64-release.apk` — Android emulators
- `app-universal-release.apk` — single multi-ABI package

> Note: `release` currently uses `signingConfigs.debug` so anyone cloning the repo can build, install, and verify R8 behavior out of the box. Swap in your own release keystore before publishing to Google Play.

---

## Integration Contracts

<details>
<summary><strong>OTA Model Manifest Schema (<code>manifest.json</code>)</strong></summary>

Host a JSON manifest (e.g., on GitHub Raw, Cloud Storage, or your backend) matching [`docs/model_manifest.example.json`](docs/model_manifest.example.json):

```json
{
  "version": "1.1.0",
  "versionCode": 110,
  "modelName": "SoilIt MobileNetV2",
  "architecture": "MobileNetV2 FP32",
  "inputSize": 224,
  "accuracy": "93.2%",
  "releaseNotes": "Improved outdoor lighting robustness",
  "modelUrl": "https://example.com/models/soilit_v1_1.tflite",
  "labelsUrl": "https://example.com/models/labels.txt",
  "sha256": "<64-char-hex-sha256>",
  "sizeBytes": 9520312
}
```

</details>

<details>
<summary><strong>Cloud Inference API (<code>POST /predict</code>)</strong></summary>

Accepts `multipart/form-data` with field `file` (JPEG soil image) and returns JSON (several common schemas are supported by `SoilItNetworkClient`):

```json
{
  "model_version": "2.1.0",
  "predictions": [
    { "label": "vulkanik", "confidence": 0.92 },
    { "label": "humus", "confidence": 0.05 }
  ]
}
```

</details>

<details>
<summary><strong>ESP32 IoT Telemetry JSON</strong></summary>

The IoT monitor polls a configurable HTTP endpoint returning soil temperature (°C) and moisture (%):

```json
{
  "temperature": 25.4,
  "moisture": 48.0
}
```

</details>

---

## SoilIt Ecosystem

| Repository | Role |
|---|---|
| [`SoilIt/Mobile-Application`](https://github.com/SoilIt/Mobile-Application) | This Android application (Kotlin + Compose + TFLite) |
| [`SoilIt/Machine-Learning-Application`](https://github.com/SoilIt/Machine-Learning-Application) | Soil image classification model training & 220-crop agronomy dataset |
| [`SoilIt/Backend-Application`](https://github.com/SoilIt/Backend-Application) | REST API for scan history sync & agronomy campaigns |
| [`SoilIt/IoT-Application`](https://github.com/SoilIt/IoT-Application) | ESP32 firmware for DHT11 temperature & FC28 soil moisture sensors |
| [`SoilIt/website`](https://github.com/SoilIt/website) | SoilIt web portal |

## Team

Built with care by the **SoilIt Team (Bangkit 2023)**:

**Aisy Al Fawwaz** · **Hany Yesica Sihombing** · **Viony Elizabeth** · **Rama Dwiyantara Perkasa** · **Adiva Veronia** · **Naily Syarifah**

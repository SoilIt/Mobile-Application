# SoilIt v2.2 — Precision Soil Intelligence (Android Kotlin + Compose)

<p align="center">
  <img src="app/src/main/res/drawable/logo.png" width="120" alt="SoilIt Logo" />
</p>

**SoilIt v2.2** is a ground-up **Apple iOS Human Interface Guidelines (HIG)** architectural, visual, and extreme low-RAM performance redesign of the SoilIt Android application — engineered with bundled **Plus Jakarta Sans** typography, **R8 Full-Mode** shrinking, **per-ABI APK splits (`12.65 MB` for `armeabi-v7a` / `12.84 MB` for `arm64-v8a` including the 9.5 MB TFLite model)**, and **~38–51 MB total PSS RAM** for silky-smooth **60 FPS** responsiveness even on **2 GB RAM Android devices**.

---

## Engineering Highlights in v2.2

### 1. Authentic Apple iOS HIG Design System + Plus Jakarta Sans Typography
- **Bundled Plus Jakarta Sans (`Regular / Medium / SemiBold / Bold`, 253 KB total)**: Calibrated optical tracking, generous `21–23sp` editorial line heights, `PlatformTextStyle(includeFontPadding = false)`, and tabular numerals (`tnum`) across all live telemetry, pH, fertility, and fertilizer figures.
- **Refined Surface Hierarchy**: Calm Apple pearl canvas (`#F4F5F7` Light / `#000000` True OLED Dark), pure white/charcoal `18dp` inset cards with whisper-thin `0.5dp` hairline borders, soft obsidian ink (`#111318`), and restrained signature botanical emerald (`#16794B` / `#34D97B`).
- **Tactile Custom iOS Controls**: Spring-animated sliding-pill segmented controls (`IosSegmentedControl`), 4dp thin-track circular-knob sliders (`IosSlider`), true iOS toggle switches (`IosSwitch`), clearable `IosSearchBar`, SF-Symbols-inspired lock-free custom vectors (`IosIcons`), tactile haptic feedback, and a clean opaque docked tab bar with active soft pill indicators.
- **Full Reactive Bilingual UI**: Instant Bahasa Indonesia / English switching + Light / OLED Dark / System appearance without recreating activities.

### 2. Extreme 2 GB RAM, Zero-GC & Minimal APK Footprint Architecture
- **Production APK Shrinking (`-74%` vs v2.0)**: R8 Full-Mode + unified resource shrinking + `resourceConfigurations ['en', 'in']` + per-ABI splits (`armeabi-v7a`, `arm64-v8a`, `x86_64`, `universal`) + compressed native libs (`useLegacyPackaging = true`) + dead legacy asset purge -> **single `classes.dex` (`1.98 MB`)** and **`12.65–12.84 MB` total per-ABI Release APK** (only **`3.57–3.76 MB`** app overhead outside the 9.08 MB `.tflite` model!).
- **Zero-Startup-Tax Container (`SoilItApp`)**: Fully `Lazy<T>` DI injection into `SoilItRepository`, shared single compact `OkHttpClient` (`ConnectionPool(3, 30s)`) reused by Coil, `ReportDrawn()` TTFD tracking, and `onTrimMemory()` reclaiming both TFLite native memory and Coil RAM caches (`38.4 MB` idle startup PSS; `51.3 MB` post-full-tour PSS).
- **Zero-Allocation TFLite & Single-Pass OTA (`SoilInferenceEngine`, `ModelUpdateManager`)**: Lazy on-demand interpreter, pre-allocated reusable `ByteBuffer`/`FloatBuffer`/1 KB `FLOAT_LUT`/`IntArray`/output `FloatArray`, non-blocking `tryLock()` live-frame backpressure, single-pass `8 KB` streaming SHA-256 OTA downloads, and non-XNNPACK dry-run tensor validation.
- **2 GB RAM CameraX & Single-FD Bitmap Pipeline (`ScannerScreen`, `BitmapDecoder`)**: Bounded `960×720` `ImageCapture`, `480×360` `OUTPUT_IMAGE_FORMAT_RGBA_8888` `ImageAnalysis` (eliminating YUV->JPEG double-copies), single-FD `ParcelFileDescriptor` + `Os.lseek` EXIF-aware bounded decoder (`<=640px`), and deterministic `Bitmap.recycle()` in `finally`.
- **60 FPS Compose Virtualization**: Scoped `StateFlow` collection (`WhileSubscribed(5_000)`), `key` + `contentType` across all `LazyColumn`/`LazyRow` lists, virtualized crop/atlas/history rows (`<64 KB` Coil thumbnails), `@Immutable` domain models, Compose Strong Skipping Mode, and live **Memory & Cache Diagnostics** (`Clear Image Cache`) in Settings.

### 3. Hybrid AI Inference Engine & Periodic OTA Model Updates
- **On-Device TFLite (`MobileNetV2`, 11 Indonesian soil classes)** with XNNPACK multi-threaded acceleration, EXIF-aware center cropping, Top-5 probability breakdown, and inference latency telemetry — works **100% offline** in the field.
- **3 Flexible Inference Modes** switchable live in the **AI Model Hub**:
  - **On-Device TFLite**: Fast local edge inference on the phone.
  - **Hybrid Auto**: Runs on-device TFLite first; automatically escalates low-confidence predictions to a configurable Cloud Inference API when online (with seamless offline fallback).
  - **Cloud API**: Sends soil images to your deployed ML inference endpoint (`/predict`) with automatic fallback to on-device TFLite if offline.
- **Periodic OTA Model Updates (`ModelUpdateManager` + `WorkManager`)**:
  - Checks a configurable JSON **Model Registry Manifest** (see [`docs/model_manifest.example.json`](docs/model_manifest.example.json)).
  - Streams `.tflite` + `labels.txt` updates with live progress, verifies **SHA-256 integrity**, runs a **TFLite dry-run tensor validation**, and **atomically swaps** the active model with zero app reinstall.
  - Supports **Daily / Weekly / Manual** background sync (with Wi-Fi-only toggle), **1-tap Local `.tflite` File Import** from device storage, and **1-tap Rollback to Bundled Model**.

### 4. Complete Indonesian Soil Atlas (11 Soils & 220 Curated Crops)
- Full bilingual (**Bahasa Indonesia & English**) scientific profiles for all 11 Indonesian soil classes (`Aluvial`, `Gambut`, `Humus`, `Kapur`, `Laterit`, `Liat`, `Litosol`, `Organosol`, `Pasir`, `Regosol`, `Vulkanik`).
- Includes all **220 curated crop recommendations** from [`SoilIt/Machine-Learning-Application`](https://github.com/SoilIt/Machine-Learning-Application) with search, category filters, water need, harvest cycle, pH range, NPK baseline, and 4-step conditioning plans.

### 5. Precision Agronomic Calculator Suite
- **NPK & Organic Fertilizer Dosage Calculator** (Urea, SP-36, KCl, Compost + split-application schedule adjusted by soil fertility).
- **Soil pH Amendment Calculator** (Dolomite Lime for acidic soils vs Elemental Sulfur for alkaline soils, scaled by soil buffer capacity).
- **Precision Irrigation Calculator** (Daily Liters/ha, ETc mm/day, watering interval — 1-tap auto-fill from IoT Monitor).
- **Planting Spacing & Yield Estimator** (Plant population, +10% seedling buffer, estimated yield).

### 6. IoT Soil Telemetry Monitor (ESP32 DHT11 + FC28)
- Live HTTP JSON sensor polling compatible with [`SoilIt/IoT-Application`](https://github.com/SoilIt/IoT-Application) + built-in **Field Simulator** (Optimal, Drought, Overwatered, Highland presets + live sliders).
- Animated dual arc gauges, real-time dual sparkline chart, corrected Good/Average/Bad evaluation, and 1-tap attach to soil scan reports.

### 7. Offline-First Field History & Branded A4 PDF Lab Reports
- Every scan persists locally in **Room** with field analytics (total scans, average fertility index, dominant soil class) and optional cloud sync to [`SoilIt/Backend-Application`](https://github.com/SoilIt/Backend-Application).
- Scoped-Storage compliant A4 **PDF Lab Report** generation & share via `FileProvider`.

---

## OTA Model Manifest Schema

Host a `manifest.json` file (e.g., on GitHub Raw, Cloud Storage, or your API) following [`docs/model_manifest.example.json`](docs/model_manifest.example.json):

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

## Cloud Inference API Contract (`POST /predict`)

Accepts `multipart/form-data` with field `file` (JPEG image) and returns JSON:

```json
{
  "model_version": "2.1.0",
  "predictions": [
    { "label": "vulkanik", "confidence": 0.92 },
    { "label": "humus", "confidence": 0.05 }
  ]
}
```

## Build & Run Locally

```bash
./gradlew testDebugUnitTest assembleDebug
```

Requires **JDK 17** and **Android SDK 35** (`minSdk 24`, `targetSdk 35`).

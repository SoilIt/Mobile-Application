# SoilIt v2.1 — Precision Soil Intelligence (Android Kotlin + Compose)

<p align="center">
  <img src="app/src/main/res/drawable/logo.png" width="120" alt="SoilIt Logo" />
</p>

**SoilIt v2.1** is a ground-up **Apple iOS Human Interface Guidelines (HIG)** architectural, visual, and performance redesign of the SoilIt Android application — engineered for silky-smooth **60 FPS** responsiveness even on **2 GB RAM Android devices**, powered by **Kotlin 2.0**, **Jetpack Compose (Strong Skipping Mode)**, **CameraX**, **TensorFlow Lite**, **Room**, **DataStore**, and **WorkManager**.

---

## Engineering Highlights in v2.1

### 1. Authentic Apple iOS HIG Design System
- **Quiet, High-Craft Minimalism**: Crisp iOS grouped canvas (`#F2F2F7` Light / `#000000` True OLED Dark), white inset grouped cards (`#FFFFFF` / `#1C1C1E`), `0.5dp` hairline dividers, tabular numeric typography, and a restrained signature emerald accent (`#1A7A4C` / `#32D778`).
- **Custom iOS Controls**: Animated sliding-pill segmented controls (`IosSegmentedControl`), 4dp thin-track circular-knob sliders (`IosSlider`), true iOS toggle switches (`IosSwitch`), SF-Symbols-inspired custom vector icons (`IosIcons` — replacing 20 MB `material-icons-extended`), and a clean docked bottom tab bar with an integrated center Scan pill.
- **Full Reactive Bilingual UI**: Instant Bahasa Indonesia / English switching + Light / OLED Dark / System appearance without recreating activities.

### 2. Ultra-Lean 2 GB RAM & Low-Latency Architecture
- **Lazy Zero-Startup-Tax Container (`SoilItApp`)**: Zero Room, OkHttp, or TensorFlow Lite allocations during `Application.onCreate()`.
- **On-Demand TFLite Lifecycle (`SoilInferenceEngine`)**: Native TFLite Interpreter + XNNPACK buffers load only when scanning, reuse pre-allocated `ByteBuffer` and `IntArray` buffers (zero per-frame GC spikes), deterministically recycle intermediate bitmaps, scale down to 2 threads on low-RAM devices, and proactively release native memory on `onTrimMemory`, `onLowMemory`, and scanner exit.
- **OOM-Proof 2-Pass Bitmap Decoder (`BitmapDecoder`)**: Uses `inJustDecodeBounds` + power-of-2 `inSampleSize` capped at `640px` before decoding high-MP gallery or CameraX JPEGs.
- **Strict Image Cache Budget**: Bounded Coil cache (`10%` heap cap, `RGB_565` hardware-friendly bitmaps, zero crossfade on low-RAM devices, 24 MB disk cache).
- **Scoped Compose Recomposition**: Every navigation destination collects only its own `StateFlow` slice with `collectAsStateWithLifecycle()`, lifecycle-paused IoT simulator, `@Immutable` domain models, and Compose Compiler Strong Skipping Mode enabled.
- **Lean Packaging**: Removed unused Retrofit, Firebase Auth, duplicate 9.5 MB TFLite asset, and 20 MB extended icon pack (`~34.2 MB` unminified multi-ABI debug APK including the 9.5 MB TFLite model).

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

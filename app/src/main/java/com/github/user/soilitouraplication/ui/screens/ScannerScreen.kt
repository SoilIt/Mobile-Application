package com.github.user.soilitouraplication.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.github.user.soilitouraplication.data.catalog.SoilCatalog
import com.github.user.soilitouraplication.data.model.AppSettings
import com.github.user.soilitouraplication.data.model.InferenceMode
import com.github.user.soilitouraplication.data.model.InferenceResult
import com.github.user.soilitouraplication.ui.components.IosIcons
import com.github.user.soilitouraplication.ui.theme.IosEmeraldDark
import com.github.user.soilitouraplication.util.BitmapDecoder
import com.github.user.soilitouraplication.util.LocalLanguage
import com.github.user.soilitouraplication.util.LocalStrings
import com.github.user.soilitouraplication.util.SampleSoilGenerator
import com.github.user.soilitouraplication.util.SoilDemoSample
import java.util.concurrent.Executors

/**
 * Apple iOS Camera / Live Text inspired Soil Scanner.
 * - Pure black precision chrome
 * - Bounded 640px JPEG decoding (zero OOM on 2 GB RAM devices)
 * - Releases live analyzer cleanly on dispose
 */
@Composable
fun ScannerScreen(
    settings: AppSettings,
    isAnalyzing: Boolean,
    livePrediction: InferenceResult?,
    onBack: () -> Unit,
    onChangeInferenceMode: (InferenceMode) -> Unit,
    onCaptureBitmap: (Bitmap) -> Unit,
    onGalleryUriSelected: (Uri) -> Unit,
    onDemoSampleSelected: (SoilDemoSample) -> Unit,
    onLiveFrame: (Bitmap) -> Unit,
    onDisposeScanner: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val strings = LocalStrings.current
    val lang = LocalLanguage.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onGalleryUriSelected(uri) }

    var flashEnabled by remember { mutableStateOf(false) }
    var liveAutoScan by remember { mutableStateOf(false) }
    var cameraRef by remember { mutableStateOf<Camera?>(null) }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose {
            onDisposeScanner()
            cameraExecutor.shutdown()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (hasCameraPermission) {
            IosCameraPreview(
                liveAutoScan = liveAutoScan,
                imageCapture = imageCapture,
                cameraExecutor = cameraExecutor,
                onCameraReady = { cam ->
                    cameraRef = cam
                    cam.cameraControl.enableTorch(flashEnabled)
                },
                onLiveFrame = onLiveFrame,
                lifecycleOwner = lifecycleOwner
            )
            MinimalIosViewfinder(
                hint = strings.scannerHint,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 104.dp)
            )
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 32.dp)
                    .padding(bottom = 120.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1C1C1E)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = IosIcons.Camera,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = strings.cameraPermissionTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = strings.cameraPermissionDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFAEAEB2),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = IosEmeraldDark,
                        contentColor = Color.Black
                    )
                ) {
                    Text(strings.grantPermission, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Top Translucent iOS Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xCC000000), Color.Transparent)))
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0x731C1C1E))
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = IosIcons.ChevronLeft,
                        contentDescription = strings.back,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                val nextMode = when (settings.inferenceMode) {
                    InferenceMode.ON_DEVICE_TFLITE -> InferenceMode.HYBRID_AUTO
                    InferenceMode.HYBRID_AUTO -> InferenceMode.CLOUD_API
                    InferenceMode.CLOUD_API -> InferenceMode.ON_DEVICE_TFLITE
                }
                val modeLabel = when (settings.inferenceMode) {
                    InferenceMode.ON_DEVICE_TFLITE -> "On-Device TFLite"
                    InferenceMode.HYBRID_AUTO -> "Hybrid AI"
                    InferenceMode.CLOUD_API -> "Cloud API"
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x991C1C1E))
                        .clickable { onChangeInferenceMode(nextMode) }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(IosEmeraldDark)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "$modeLabel • ${settings.activeModel.version.removeSuffix("-bundled")}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White
                    )
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (flashEnabled) Color(0xFFFFD60A) else Color(0x731C1C1E))
                        .clickable {
                            flashEnabled = !flashEnabled
                            cameraRef?.cameraControl?.enableTorch(flashEnabled)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = IosIcons.Bolt,
                        contentDescription = "Flash",
                        tint = if (flashEnabled) Color.Black else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (liveAutoScan && livePrediction != null) {
                Spacer(Modifier.height(12.dp))
                val p = SoilCatalog.findByKey(livePrediction.topPrediction.soilKey)
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xCC1C1C1E))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${p.name.get(lang)}  ${(livePrediction.topPrediction.confidence * 100).toInt()}%  (${livePrediction.latencyMs}ms)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = IosEmeraldDark
                    )
                }
            }
        }

        // Bottom iOS Camera Deck
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xE6000000), Color.Black)))
                .navigationBarsPadding()
                .padding(top = 14.dp, bottom = 18.dp)
        ) {
            Text(
                text = strings.sampleDeckTitle.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color(0xFFAEAEB2),
                modifier = Modifier.padding(horizontal = 18.dp)
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SampleSoilGenerator.samples, key = { it.id }) { sample ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xCC1C1C1E))
                            .clickable(enabled = !isAnalyzing) { onDemoSampleSelected(sample) }
                            .padding(start = 7.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Color(sample.baseColor))
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = sample.label.get(lang),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Gallery
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable(enabled = !isAnalyzing) {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1C1C1E)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(IosIcons.Photo, contentDescription = strings.galleryButton, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(strings.galleryButton, style = MaterialTheme.typography.labelSmall, color = Color(0xFFAEAEB2))
                }

                // Authentic iOS Concentric Shutter Ring
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .border(3.dp, Color.White, CircleShape)
                        .padding(5.dp)
                        .clip(CircleShape)
                        .background(if (isAnalyzing) Color(0xFF636366) else Color.White)
                        .clickable(enabled = !isAnalyzing && hasCameraPermission) {
                            imageCapture.takePicture(
                                cameraExecutor,
                                object : ImageCapture.OnImageCapturedCallback() {
                                    override fun onCaptureSuccess(image: ImageProxy) {
                                        val bmp = imageProxyToBoundedBitmap(image)
                                        image.close()
                                        if (bmp != null) onCaptureBitmap(bmp)
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        exception.printStackTrace()
                                    }
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isAnalyzing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.5.dp,
                            color = Color.White
                        )
                    }
                }

                // Live AI Toggle
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { liveAutoScan = !liveAutoScan }
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (liveAutoScan) IosEmeraldDark else Color(0xFF1C1C1E)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = IosIcons.Sparkles,
                            contentDescription = strings.liveAutoScan,
                            tint = if (liveAutoScan) Color.Black else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.liveAutoScan,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (liveAutoScan) IosEmeraldDark else Color(0xFFAEAEB2)
                    )
                }
            }
        }

        if (isAnalyzing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x88000000)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xEE1C1C1E)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 26.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = IosEmeraldDark, strokeWidth = 2.5.dp, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.height(12.dp))
                        Text(strings.analyzingSoil, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun IosCameraPreview(
    liveAutoScan: Boolean,
    imageCapture: ImageCapture,
    cameraExecutor: java.util.concurrent.ExecutorService,
    onCameraReady: (Camera) -> Unit,
    onLiveFrame: (Bitmap) -> Unit,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner
) {
    val context = LocalContext.current
    val previewView = remember { PreviewView(context) }

    DisposableEffect(liveAutoScan) {
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            runCatching {
                val provider = future.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                provider.unbindAll()
                val useCases = mutableListOf<androidx.camera.core.UseCase>(preview, imageCapture)
                if (liveAutoScan) {
                    var lastMs = 0L
                    val analysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                        .build()
                    analysis.setAnalyzer(cameraExecutor) { proxy ->
                        val now = System.currentTimeMillis()
                        if (now - lastMs >= 900L) {
                            lastMs = now
                            runCatching { onLiveFrame(proxy.toBitmap()) }
                        }
                        proxy.close()
                    }
                    useCases.add(analysis)
                }
                val cam = provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    *useCases.toTypedArray()
                )
                onCameraReady(cam)
            }
        }, ContextCompat.getMainExecutor(context))
        onDispose {}
    }

    AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
}

@Composable
private fun MinimalIosViewfinder(
    hint: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(modifier = Modifier.size(228.dp)) {
            val len = 28.dp.toPx()
            val stroke = 2.5.dp.toPx()
            val c = Color.White.copy(alpha = 0.88f)
            val w = size.width
            val h = size.height
            drawLine(c, Offset(0f, len), Offset(0f, 0f), stroke, StrokeCap.Round)
            drawLine(c, Offset(0f, 0f), Offset(len, 0f), stroke, StrokeCap.Round)
            drawLine(c, Offset(w - len, 0f), Offset(w, 0f), stroke, StrokeCap.Round)
            drawLine(c, Offset(w, 0f), Offset(w, len), stroke, StrokeCap.Round)
            drawLine(c, Offset(0f, h - len), Offset(0f, h), stroke, StrokeCap.Round)
            drawLine(c, Offset(0f, h), Offset(len, h), stroke, StrokeCap.Round)
            drawLine(c, Offset(w - len, h), Offset(w, h), stroke, StrokeCap.Round)
            drawLine(c, Offset(w, h - len), Offset(w, h), stroke, StrokeCap.Round)
        }
        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color(0x99000000))
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text(hint, style = MaterialTheme.typography.labelSmall, color = Color.White)
        }
    }
}

private fun imageProxyToBoundedBitmap(image: ImageProxy): Bitmap? {
    val buffer = image.planes.firstOrNull()?.buffer ?: return null
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    return BitmapDecoder.decodeBoundedFromJpegBytes(
        bytes = bytes,
        rotationDegrees = image.imageInfo.rotationDegrees,
        maxDimension = 640
    )
}

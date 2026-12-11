package com.github.user.soilitouraplication.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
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
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.github.user.soilitouraplication.util.LocalLanguage
import com.github.user.soilitouraplication.util.LocalStrings
import com.github.user.soilitouraplication.util.SampleSoilGenerator
import com.github.user.soilitouraplication.util.SoilDemoSample
import java.util.concurrent.Executors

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
    onClearLivePrediction: () -> Unit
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
    ) { granted ->
        hasCameraPermission = granted
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onGalleryUriSelected(uri)
    }

    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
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
            onClearLivePrediction()
            cameraExecutor.shutdown()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D1410))
    ) {
        // 1. Live CameraX Preview OR Dark Botanical Fallback Canvas
        if (hasCameraPermission) {
            CameraXLiveView(
                lensFacing = lensFacing,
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
            // Precision animated soil reticle overlay
            AnimatedTargetingReticle(
                hint = strings.scannerHint,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 96.dp)
            )
        } else {
            // Clean Permission Card (never blocks Gallery or Sample Soil Deck!)
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 28.dp)
                    .padding(bottom = 110.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF214A32)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Science,
                        contentDescription = null,
                        tint = Color(0xFFD5EBC4),
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = strings.cameraPermissionTitle,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = strings.cameraPermissionDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.78f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD5EBC4),
                        contentColor = Color(0xFF133322)
                    )
                ) {
                    Text(
                        text = strings.grantPermission,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // 2. Top HUD Bar (Back, Engine Switcher, Flash, Live AI Toggle)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.74f), Color.Transparent)
                    )
                )
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.back,
                        tint = Color.White
                    )
                }

                // Cycle Inference Mode Pill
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
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onChangeInferenceMode(nextMode) },
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF1F4E35).copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, Color(0xFFD5EBC4).copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFD5EBC4),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "$modeLabel • ${settings.activeModel.version}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = {
                            flashEnabled = !flashEnabled
                            cameraRef?.cameraControl?.enableTorch(flashEnabled)
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (flashEnabled) Color(0xFFD5EBC4)
                                else Color.White.copy(alpha = 0.14f)
                            )
                    ) {
                        Icon(
                            imageVector = if (flashEnabled) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                            contentDescription = "Flash",
                            tint = if (flashEnabled) Color(0xFF133322) else Color.White
                        )
                    }
                }
            }

            // Live AI HUD Banner when active
            if (liveAutoScan && livePrediction != null) {
                Spacer(Modifier.height(10.dp))
                val liveProfile = SoilCatalog.findByKey(livePrediction.topPrediction.soilKey)
                Surface(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, Color(0xFF9ED670))
                ) {
                    Text(
                        text = "${liveProfile.name.get(lang)}  •  ${(livePrediction.topPrediction.confidence * 100).toInt()}% (${livePrediction.latencyMs}ms)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFD5EBC4),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // 3. Bottom Control Deck: Sample Test Strip + Shutter/Gallery/Live Controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xE80D1410), Color(0xFF0D1410))
                    )
                )
                .navigationBarsPadding()
                .padding(top = 18.dp, bottom = 18.dp)
        ) {
            // Instant 1-tap Demo Sample Soil Deck (runs REAL MobileNetV2 TFLite model!)
            Text(
                text = strings.sampleDeckTitle,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color(0xFFD5EBC4),
                modifier = Modifier.padding(horizontal = 18.dp)
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SampleSoilGenerator.samples, key = { it.id }) { sample ->
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !isAnalyzing) { onDemoSampleSelected(sample) },
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Color(sample.baseColor))
                                    .border(1.5.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = sample.label.get(lang),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Primary Capture Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Gallery Picker
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = !isAnalyzing) {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .padding(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = strings.galleryButton,
                            tint = Color.White
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.galleryButton,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }

                // Shutter Button
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .clip(CircleShape)
                        .border(4.dp, Color(0xFFD5EBC4), CircleShape)
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(if (isAnalyzing) Color.Gray else Color.White)
                        .clickable(enabled = !isAnalyzing && hasCameraPermission) {
                            imageCapture.takePicture(
                                cameraExecutor,
                                object : ImageCapture.OnImageCapturedCallback() {
                                    override fun onCaptureSuccess(image: ImageProxy) {
                                        val bmp = imageProxyToRotatedBitmap(image)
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
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 3.dp,
                            color = Color(0xFF1F4E35)
                        )
                    }
                }

                // Live AI / Flip Camera
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            if (hasCameraPermission) {
                                liveAutoScan = !liveAutoScan
                                if (!liveAutoScan) onClearLivePrediction()
                            } else {
                                lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                                    CameraSelector.LENS_FACING_FRONT
                                } else {
                                    CameraSelector.LENS_FACING_BACK
                                }
                            }
                        }
                        .padding(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(
                                if (liveAutoScan) Color(0xFF9ED670)
                                else Color.White.copy(alpha = 0.14f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (hasCameraPermission) Icons.Rounded.AutoAwesome else Icons.Rounded.Cameraswitch,
                            contentDescription = strings.liveAutoScan,
                            tint = if (liveAutoScan) Color(0xFF133322) else Color.White
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.liveAutoScan,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (liveAutoScan) Color(0xFF9ED670) else Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // 4. Full-screen analyzing indicator overlay
        if (isAnalyzing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF1A241E),
                    border = BorderStroke(1.dp, Color(0xFF9ED670).copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = Color(0xFF9ED670))
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = strings.analyzingSoil,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraXLiveView(
    lensFacing: Int,
    liveAutoScan: Boolean,
    imageCapture: ImageCapture,
    cameraExecutor: java.util.concurrent.ExecutorService,
    onCameraReady: (Camera) -> Unit,
    onLiveFrame: (Bitmap) -> Unit,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner
) {
    val context = LocalContext.current
    val previewView = remember { PreviewView(context) }

    DisposableEffect(lensFacing, liveAutoScan) {
        val future = ProcessCameraProvider.getInstance(context)
        val listener = Runnable {
            runCatching {
                val provider = future.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val selector = CameraSelector.Builder()
                    .requireLensFacing(lensFacing)
                    .build()

                provider.unbindAll()
                val useCases = mutableListOf<androidx.camera.core.UseCase>(preview, imageCapture)

                if (liveAutoScan) {
                    var lastAnalyzeMs = 0L
                    val analysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                        .build()
                    analysis.setAnalyzer(cameraExecutor) { proxy ->
                        val now = System.currentTimeMillis()
                        if (now - lastAnalyzeMs >= 700L) {
                            lastAnalyzeMs = now
                            runCatching {
                                val bmp = proxy.toBitmap()
                                onLiveFrame(bmp)
                            }
                        }
                        proxy.close()
                    }
                    useCases.add(analysis)
                }

                val cam = provider.bindToLifecycle(
                    lifecycleOwner,
                    selector,
                    *useCases.toTypedArray()
                )
                onCameraReady(cam)
            }
        }
        future.addListener(listener, ContextCompat.getMainExecutor(context))
        onDispose { }
    }

    AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun AnimatedTargetingReticle(
    hint: String,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "scanLaser")
    val sweep by infinite.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sweep"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(236.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cornerLen = 34.dp.toPx()
                val strokeW = 4.dp.toPx()
                val bracketColor = Color(0xFFD5EBC4)
                val w = size.width
                val h = size.height

                // 4 corner brackets
                // Top-left
                drawLine(bracketColor, Offset(0f, cornerLen), Offset(0f, 0f), strokeW, StrokeCap.Round)
                drawLine(bracketColor, Offset(0f, 0f), Offset(cornerLen, 0f), strokeW, StrokeCap.Round)
                // Top-right
                drawLine(bracketColor, Offset(w - cornerLen, 0f), Offset(w, 0f), strokeW, StrokeCap.Round)
                drawLine(bracketColor, Offset(w, 0f), Offset(w, cornerLen), strokeW, StrokeCap.Round)
                // Bottom-left
                drawLine(bracketColor, Offset(0f, h - cornerLen), Offset(0f, h), strokeW, StrokeCap.Round)
                drawLine(bracketColor, Offset(0f, h), Offset(cornerLen, h), strokeW, StrokeCap.Round)
                // Bottom-right
                drawLine(bracketColor, Offset(w - cornerLen, h), Offset(w, h), strokeW, StrokeCap.Round)
                drawLine(bracketColor, Offset(w, h - cornerLen), Offset(w, h), strokeW, StrokeCap.Round)

                // Animated laser sweep line
                val laserY = h * sweep
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, Color(0xCC9ED670), Color.Transparent)
                    ),
                    start = Offset(12.dp.toPx(), laserY),
                    end = Offset(w - 12.dp.toPx(), laserY),
                    strokeWidth = 2.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Surface(
            shape = RoundedCornerShape(50),
            color = Color.Black.copy(alpha = 0.56f)
        ) {
            Text(
                text = hint,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }
    }
}

private fun imageProxyToRotatedBitmap(image: ImageProxy): Bitmap? {
    val buffer = image.planes.firstOrNull()?.buffer ?: return null
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
    val rotation = image.imageInfo.rotationDegrees
    if (rotation == 0) return raw
    val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
    return Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
}

package com.github.user.soilitouraplication.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.SystemClock
import android.util.Size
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
import androidx.camera.core.UseCase
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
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
import java.util.concurrent.Executor
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

// Hoisted HUD chrome tokens (zero per-recomposition Brush/Color/Shape allocations)
private const val LIVE_FRAME_INTERVAL_MS = 900L
private const val SAMPLE_CHIP_CONTENT_TYPE = "soil_sample_chip"

private val CameraCapsuleBg = Color.Black.copy(alpha = 0.58f)
private val CameraCapsuleBorder = Color.White.copy(alpha = 0.18f)
private val CameraLiveCapsuleBorder = IosEmeraldDark.copy(alpha = 0.48f)
private val CameraSwatchRing = Color.White.copy(alpha = 0.24f)
private val CameraProgressCapsuleBg = Color.Black.copy(alpha = 0.72f)
private val CameraProgressTrack = Color.White.copy(alpha = 0.14f)
private val CameraShutterTrack = Color.White.copy(alpha = 0.22f)
private val CameraOverlayScrim = Color.Black.copy(alpha = 0.46f)
private val CameraFlashYellow = Color(0xFFFFD60A)
private val CameraLabelSecondary = Color(0xFFD1D1D6)
private val CameraShutterBusyFill = Color(0xFF7C7C80)
private val ViewfinderCornerDefault = Color.White.copy(alpha = 0.90f)
private val ViewfinderCornerShadow = Color.Black.copy(alpha = 0.34f)

private val CameraTopScrim = Brush.verticalGradient(
    listOf(Color(0xCC000000), Color(0x4D000000), Color.Transparent)
)
private val CameraBottomScrim = Brush.verticalGradient(
    listOf(Color.Transparent, Color(0xBF000000), Color(0xEB000000), Color.Black)
)
private val CapsuleShape = RoundedCornerShape(50)
private val ProgressCapsuleShape = RoundedCornerShape(24.dp)
private val PermissionButtonShape = RoundedCornerShape(14.dp)

/**
 * Apple iOS Camera / Live Text inspired Soil Scanner.
 * - Pure black precision chrome with frosted translucent glass HUD capsules
 * - Bounded 960×720 ImageCapture & 480×360 RGBA_8888 ImageAnalysis (zero OOM on 2 GB RAM devices)
 * - Deterministic CameraX unbindAll() + single-thread executor teardown on dispose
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
    val haptic = LocalHapticFeedback.current
    val strings = LocalStrings.current
    val lang = LocalLanguage.current
    val mainExecutor = remember(context) { ContextCompat.getMainExecutor(context) }

    val currentOnCaptureBitmap by rememberUpdatedState(onCaptureBitmap)
    val currentOnDisposeScanner by rememberUpdatedState(onDisposeScanner)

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
    var isCapturing by remember { mutableStateOf(false) }
    var cameraRef by remember { mutableStateOf<Camera?>(null) }

    val isBusy = isAnalyzing || isCapturing
    val isScreenActive = remember { AtomicBoolean(true) }
    val cameraProviderRef = remember { AtomicReference<ProcessCameraProvider?>(null) }

    // Bounded 960×720 4:3 capture avoids 12MP–48MP Camera2 HAL buffers on 2 GB RAM devices
    val imageCapture = remember {
        val captureSelector = ResolutionSelector.Builder()
            .setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
            .setResolutionStrategy(
                ResolutionStrategy(
                    Size(960, 720),
                    ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                )
            )
            .build()
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .setResolutionSelector(captureSelector)
            .setJpegQuality(88)
            .build()
    }

    val cameraExecutor = remember {
        Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "SoilIt-CameraX").apply { isDaemon = true }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            isScreenActive.set(false)
            runCatching { cameraProviderRef.getAndSet(null)?.unbindAll() }
            cameraRef = null
            currentOnDisposeScanner()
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
                isBusy = isBusy,
                imageCapture = imageCapture,
                cameraExecutor = cameraExecutor,
                mainExecutor = mainExecutor,
                isScreenActive = isScreenActive,
                cameraProviderRef = cameraProviderRef,
                onCameraReady = { cam ->
                    cameraRef = cam
                    if (cam != null && cam.cameraInfo.hasFlashUnit()) {
                        cam.cameraControl.enableTorch(flashEnabled)
                    }
                },
                onLiveFrame = onLiveFrame,
                lifecycleOwner = lifecycleOwner
            )
            MinimalIosViewfinder(
                hint = strings.scannerHint,
                isLiveActive = liveAutoScan,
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
                        .background(CameraCapsuleBg)
                        .border(0.5.dp, CameraCapsuleBorder, CircleShape),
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
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    },
                    shape = PermissionButtonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = IosEmeraldDark,
                        contentColor = Color.Black
                    )
                ) {
                    Text(strings.grantPermission, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Top Translucent iOS Camera HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CameraTopScrim)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back frosted circular button
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(CameraCapsuleBg)
                        .border(0.5.dp, CameraCapsuleBorder, CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onBack()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = IosIcons.ChevronLeft,
                        contentDescription = strings.back,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Inference Mode Frosted Glass Pill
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
                val versionTag = remember(settings.activeModel.version) {
                    settings.activeModel.version.removeSuffix("-bundled")
                }
                Row(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .padding(horizontal = 10.dp)
                        .clip(CapsuleShape)
                        .background(CameraCapsuleBg)
                        .border(0.5.dp, CameraCapsuleBorder, CapsuleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onChangeInferenceMode(nextMode)
                        }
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
                        text = "$modeLabel • $versionTag",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Torch frosted circular button
                val torchBg by animateColorAsState(
                    targetValue = if (flashEnabled) CameraFlashYellow else CameraCapsuleBg,
                    animationSpec = tween(160),
                    label = "torchBg"
                )
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(torchBg)
                        .border(
                            width = 0.5.dp,
                            color = if (flashEnabled) Color.Transparent else CameraCapsuleBorder,
                            shape = CircleShape
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            flashEnabled = !flashEnabled
                            val cam = cameraRef
                            if (cam != null && cam.cameraInfo.hasFlashUnit()) {
                                cam.cameraControl.enableTorch(flashEnabled)
                            }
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

            // Live AI real-time prediction pill (smooth fade/scale, zero HUD jump)
            AnimatedVisibility(
                visible = liveAutoScan && livePrediction != null,
                enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.94f, animationSpec = tween(180)),
                exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.96f, animationSpec = tween(140)),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 12.dp)
            ) {
                val prediction = livePrediction
                if (prediction != null) {
                    val profile = remember(prediction.topPrediction.soilKey) {
                        SoilCatalog.findByKey(prediction.topPrediction.soilKey)
                    }
                    val confidencePct = (prediction.topPrediction.confidence * 100f).toInt().coerceIn(0, 100)
                    Row(
                        modifier = Modifier
                            .clip(CapsuleShape)
                            .background(CameraCapsuleBg)
                            .border(0.5.dp, CameraLiveCapsuleBorder, CapsuleShape)
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(Color(profile.primarySwatchHex))
                                .border(0.5.dp, CameraSwatchRing, CircleShape)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = profile.name.get(lang),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "$confidencePct% • ${prediction.latencyMs}ms",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = IosEmeraldDark,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Bottom iOS Camera Deck
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(CameraBottomScrim)
                .navigationBarsPadding()
                .padding(top = 14.dp, bottom = 18.dp)
        ) {
            Text(
                text = strings.sampleDeckTitle.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.6.sp
                ),
                color = CameraLabelSecondary,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = SampleSoilGenerator.samples,
                    key = { it.id },
                    contentType = { SAMPLE_CHIP_CONTENT_TYPE }
                ) { sample ->
                    Row(
                        modifier = Modifier
                            .clip(CapsuleShape)
                            .background(CameraCapsuleBg)
                            .border(0.5.dp, CameraCapsuleBorder, CapsuleShape)
                            .clickable(enabled = !isBusy) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDemoSampleSelected(sample)
                            }
                            .padding(start = 7.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Color(sample.baseColor))
                                .border(0.5.dp, CameraSwatchRing, CircleShape)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = sample.label.get(lang),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                            color = Color.White,
                            maxLines = 1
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
                // Gallery Picker
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable(enabled = !isBusy) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(CameraCapsuleBg)
                            .border(0.5.dp, CameraCapsuleBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = IosIcons.Photo,
                            contentDescription = strings.galleryButton,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = strings.galleryButton,
                        style = MaterialTheme.typography.labelSmall,
                        color = CameraLabelSecondary
                    )
                }

                // Authentic iOS Concentric Animated Shutter Ring
                IosShutterButton(
                    enabled = !isBusy && hasCameraPermission,
                    isBusy = isBusy,
                    onShutterClick = {
                        if (isBusy || !hasCameraPermission || cameraExecutor.isShutdown) return@IosShutterButton
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        isCapturing = true
                        try {
                            imageCapture.takePicture(
                                cameraExecutor,
                                object : ImageCapture.OnImageCapturedCallback() {
                                    override fun onCaptureSuccess(image: ImageProxy) {
                                        val bmp = try {
                                            imageProxyToBoundedBitmap(image)
                                        } finally {
                                            image.close()
                                        }
                                        if (!isScreenActive.get()) {
                                            if (bmp != null && !bmp.isRecycled) bmp.recycle()
                                            return
                                        }
                                        mainExecutor.execute {
                                            isCapturing = false
                                            if (bmp != null) {
                                                if (isScreenActive.get()) {
                                                    currentOnCaptureBitmap(bmp)
                                                } else if (!bmp.isRecycled) {
                                                    bmp.recycle()
                                                }
                                            }
                                        }
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        mainExecutor.execute {
                                            isCapturing = false
                                        }
                                    }
                                }
                            )
                        } catch (_: Throwable) {
                            isCapturing = false
                        }
                    }
                )

                // Live AI Toggle
                val liveBg by animateColorAsState(
                    targetValue = if (liveAutoScan) IosEmeraldDark else CameraCapsuleBg,
                    animationSpec = tween(160),
                    label = "liveAiBg"
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        liveAutoScan = !liveAutoScan
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(liveBg)
                            .border(
                                width = 0.5.dp,
                                color = if (liveAutoScan) Color.Transparent else CameraCapsuleBorder,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = IosIcons.Sparkles,
                            contentDescription = strings.liveAutoScan,
                            tint = if (liveAutoScan) Color.Black else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = strings.liveAutoScan,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (liveAutoScan) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (liveAutoScan) IosEmeraldDark else CameraLabelSecondary
                    )
                }
            }
        }

        // Refined Translucent Apple Progress Capsule Overlay (zero layout shift)
        AnimatedVisibility(
            visible = isAnalyzing,
            enter = fadeIn(tween(160)),
            exit = fadeOut(tween(140)),
            modifier = Modifier.fillMaxSize()
        ) {
            val scrimInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CameraOverlayScrim)
                    .clickable(interactionSource = scrimInteraction, indication = null) {},
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 32.dp)
                        .clip(ProgressCapsuleShape)
                        .background(CameraProgressCapsuleBg)
                        .border(0.5.dp, CameraCapsuleBorder, ProgressCapsuleShape)
                        .padding(horizontal = 26.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(
                        color = IosEmeraldDark,
                        trackColor = CameraProgressTrack,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = strings.analyzingSoil,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun IosShutterButton(
    enabled: Boolean,
    isBusy: Boolean,
    onShutterClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val outerScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "shutterOuterScale"
    )
    val innerScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.84f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "shutterInnerScale"
    )
    val discColor by animateColorAsState(
        targetValue = if (isBusy) CameraShutterBusyFill else Color.White,
        animationSpec = tween(150),
        label = "shutterDiscColor"
    )

    Box(
        modifier = Modifier
            .size(74.dp)
            .graphicsLayer {
                scaleX = outerScale
                scaleY = outerScale
            }
            .clip(CircleShape)
            .border(3.dp, Color.White, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onShutterClick
            )
            .padding(5.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = innerScale
                    scaleY = innerScale
                }
                .clip(CircleShape)
                .background(discColor),
            contentAlignment = Alignment.Center
        ) {
            if (isBusy) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.5.dp,
                    color = Color.White,
                    trackColor = CameraShutterTrack
                )
            }
        }
    }
}

@Composable
private fun IosCameraPreview(
    liveAutoScan: Boolean,
    isBusy: Boolean,
    imageCapture: ImageCapture,
    cameraExecutor: ExecutorService,
    mainExecutor: Executor,
    isScreenActive: AtomicBoolean,
    cameraProviderRef: AtomicReference<ProcessCameraProvider?>,
    onCameraReady: (Camera?) -> Unit,
    onLiveFrame: (Bitmap) -> Unit,
    lifecycleOwner: LifecycleOwner
) {
    val context = LocalContext.current
    val currentOnCameraReady by rememberUpdatedState(onCameraReady)
    val isBusyFlag = remember { AtomicBoolean(isBusy) }
    val latestOnLiveFrame = remember { AtomicReference(onLiveFrame) }
    SideEffect {
        isBusyFlag.set(isBusy)
        latestOnLiveFrame.set(onLiveFrame)
    }

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.PERFORMANCE
        }
    }

    val previewResolutionSelector = remember {
        ResolutionSelector.Builder()
            .setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
            .setResolutionStrategy(
                ResolutionStrategy(
                    Size(1280, 960),
                    ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                )
            )
            .build()
    }

    // Bounded 480×360 RGBA_8888 stream (~691 KB/frame) eliminates YUV->NV21->JPEG double-copy churn
    val analysisResolutionSelector = remember {
        ResolutionSelector.Builder()
            .setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
            .setResolutionStrategy(
                ResolutionStrategy(
                    Size(480, 360),
                    ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                )
            )
            .build()
    }

    DisposableEffect(lifecycleOwner, liveAutoScan) {
        val disposed = AtomicBoolean(false)
        var activeAnalysis: ImageAnalysis? = null
        val future = ProcessCameraProvider.getInstance(context)

        future.addListener({
            if (disposed.get() || !isScreenActive.get()) return@addListener
            runCatching {
                val provider = future.get()
                if (disposed.get() || !isScreenActive.get()) {
                    provider.unbindAll()
                    return@runCatching
                }
                cameraProviderRef.set(provider)

                val selector = when {
                    provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                    provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
                    else -> return@runCatching
                }

                val preview = Preview.Builder()
                    .setResolutionSelector(previewResolutionSelector)
                    .build()
                    .also { it.surfaceProvider = previewView.surfaceProvider }

                provider.unbindAll()
                val useCases = mutableListOf<UseCase>(preview, imageCapture)

                if (liveAutoScan) {
                    var lastAnalyzedMs = 0L
                    val analysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                        .setOutputImageRotationEnabled(true)
                        .setResolutionSelector(analysisResolutionSelector)
                        .build()

                    analysis.setAnalyzer(cameraExecutor) { proxy ->
                        try {
                            if (disposed.get() || isBusyFlag.get() || !isScreenActive.get()) {
                                return@setAnalyzer
                            }
                            val now = SystemClock.elapsedRealtime()
                            if (now - lastAnalyzedMs < LIVE_FRAME_INTERVAL_MS) {
                                return@setAnalyzer
                            }
                            lastAnalyzedMs = now
                            val frameBitmap = runCatching { proxy.toBitmap() }.getOrNull()
                                ?: return@setAnalyzer
                            try {
                                latestOnLiveFrame.get().invoke(frameBitmap)
                            } catch (_: Throwable) {
                                if (!frameBitmap.isRecycled) frameBitmap.recycle()
                            }
                        } finally {
                            proxy.close()
                        }
                    }
                    activeAnalysis = analysis
                    useCases.add(analysis)
                }

                val cam = provider.bindToLifecycle(
                    lifecycleOwner,
                    selector,
                    *useCases.toTypedArray()
                )
                currentOnCameraReady(cam)
            }
        }, mainExecutor)

        onDispose {
            disposed.set(true)
            activeAnalysis?.clearAnalyzer()
            activeAnalysis = null
            runCatching {
                if (future.isDone && !future.isCancelled) {
                    future.get().unbindAll()
                } else {
                    cameraProviderRef.get()?.unbindAll()
                }
            }
            currentOnCameraReady(null)
        }
    }

    AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
}

@Composable
private fun MinimalIosViewfinder(
    hint: String,
    isLiveActive: Boolean,
    modifier: Modifier = Modifier
) {
    val cornerColor by animateColorAsState(
        targetValue = if (isLiveActive) IosEmeraldDark else ViewfinderCornerDefault,
        animationSpec = tween(220),
        label = "reticleColor"
    )

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(modifier = Modifier.size(228.dp)) {
            val len = 28.dp.toPx()
            val stroke = 2.5.dp.toPx()
            val shadowStroke = 4.5.dp.toPx()
            val w = size.width
            val h = size.height

            // Subtle contrast backing for crisp legibility over bright sand or limestone
            drawLine(ViewfinderCornerShadow, Offset(0f, len), Offset(0f, 0f), shadowStroke, StrokeCap.Round)
            drawLine(ViewfinderCornerShadow, Offset(0f, 0f), Offset(len, 0f), shadowStroke, StrokeCap.Round)
            drawLine(ViewfinderCornerShadow, Offset(w - len, 0f), Offset(w, 0f), shadowStroke, StrokeCap.Round)
            drawLine(ViewfinderCornerShadow, Offset(w, 0f), Offset(w, len), shadowStroke, StrokeCap.Round)
            drawLine(ViewfinderCornerShadow, Offset(0f, h - len), Offset(0f, h), shadowStroke, StrokeCap.Round)
            drawLine(ViewfinderCornerShadow, Offset(0f, h), Offset(len, h), shadowStroke, StrokeCap.Round)
            drawLine(ViewfinderCornerShadow, Offset(w - len, h), Offset(w, h), shadowStroke, StrokeCap.Round)
            drawLine(ViewfinderCornerShadow, Offset(w, h - len), Offset(w, h), shadowStroke, StrokeCap.Round)

            // Crisp Apple Live Text precision corner brackets
            drawLine(cornerColor, Offset(0f, len), Offset(0f, 0f), stroke, StrokeCap.Round)
            drawLine(cornerColor, Offset(0f, 0f), Offset(len, 0f), stroke, StrokeCap.Round)
            drawLine(cornerColor, Offset(w - len, 0f), Offset(w, 0f), stroke, StrokeCap.Round)
            drawLine(cornerColor, Offset(w, 0f), Offset(w, len), stroke, StrokeCap.Round)
            drawLine(cornerColor, Offset(0f, h - len), Offset(0f, h), stroke, StrokeCap.Round)
            drawLine(cornerColor, Offset(0f, h), Offset(len, h), stroke, StrokeCap.Round)
            drawLine(cornerColor, Offset(w - len, h), Offset(w, h), stroke, StrokeCap.Round)
            drawLine(cornerColor, Offset(w, h - len), Offset(w, h), stroke, StrokeCap.Round)
        }
        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .clip(CapsuleShape)
                .background(CameraCapsuleBg)
                .border(0.5.dp, CameraCapsuleBorder, CapsuleShape)
                .padding(horizontal = 14.dp, vertical = 7.dp)
        ) {
            Text(
                text = hint,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

private fun imageProxyToBoundedBitmap(image: ImageProxy): Bitmap? {
    val buffer = image.planes.firstOrNull()?.buffer ?: return null
    buffer.rewind()
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    return BitmapDecoder.decodeBoundedFromJpegBytes(
        bytes = bytes,
        rotationDegrees = image.imageInfo.rotationDegrees,
        maxDimension = 640
    )
}

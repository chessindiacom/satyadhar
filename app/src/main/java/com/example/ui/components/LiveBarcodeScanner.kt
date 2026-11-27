package com.example.ui.components

import android.graphics.Bitmap
import android.util.Log
import android.view.MotionEvent
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Camera
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.AshokaChakraBlue
import com.example.ui.theme.AshokaNavyDeep
import com.example.ui.theme.GlassCardElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TirangaGreenBright
import com.example.ui.theme.TirangaSaffron
import com.example.ui.theme.TirangaWhite
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Upgraded CameraX + ML Kit Scanner with:
 * - Flashlight / Torch toggle (for dim kirana shops & curved bottles)
 * - Tap-to-Focus (FocusMeteringAction on glossy Indian foil packets)
 * - 1x / 2x Zoom toggle
 * - Dual Mode: Live Barcode Scanning OR 1-tap Live Back-Label OCR capture
 */
@OptIn(ExperimentalGetImage::class)
@Composable
fun LiveBarcodeScannerView(
    ocrCaptureMode: Boolean = false,
    onBarcodeScanned: (String) -> Unit,
    onCaptureOcrBitmap: (Bitmap) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val barcodeScanner = remember { BarcodeScanning.getClient() }
    val hasDetected = remember { AtomicBoolean(false) }

    var cameraError by remember { mutableStateOf<String?>(null) }
    var boundProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var torchEnabled by remember { mutableStateOf(false) }
    var zoomRatio by remember { mutableFloatStateOf(1f) }
    var focusHint by remember { mutableStateOf("Tap screen to focus") }

    val transition = rememberInfiniteTransition(label = "scan_laser")
    val laserProgress by transition.animateFloat(
        initialValue = 0.16f,
        targetValue = 0.84f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_y"
    )

    DisposableEffect(Unit) {
        onDispose {
            runCatching { boundCamera?.cameraControl?.enableTorch(false) }
            runCatching { boundProvider?.unbindAll() }
            runCatching { barcodeScanner.close() }
            runCatching { cameraExecutor.shutdown() }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(270.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(AshokaNavyDeep)
            .border(
                1.5.dp,
                if (ocrCaptureMode) AshokaChakraBlue else TirangaSaffron.copy(alpha = 0.75f),
                RoundedCornerShape(20.dp)
            )
    ) {
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    setOnTouchListener { view, event ->
                        if (event.action == MotionEvent.ACTION_UP) {
                            val point = meteringPointFactory.createPoint(event.x, event.y)
                            val action = FocusMeteringAction.Builder(point)
                                .setAutoCancelDuration(3, TimeUnit.SECONDS)
                                .build()
                            boundCamera?.cameraControl?.startFocusAndMetering(action)
                            focusHint = "Focusing..."
                            view.performClick()
                        }
                        true
                    }
                }
                previewViewRef = previewView

                val providerFuture = ProcessCameraProvider.getInstance(ctx)
                providerFuture.addListener({
                    runCatching {
                        val cameraProvider = providerFuture.get()
                        boundProvider = cameraProvider

                        val preview = Preview.Builder().build().also {
                            it.surfaceProvider = previewView.surfaceProvider
                        }

                        val analysis = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()
                            .also { imageAnalysis ->
                                imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
                                    val mediaImage = imageProxy.image
                                    if (!ocrCaptureMode && mediaImage != null && !hasDetected.get()) {
                                        val inputImage = InputImage.fromMediaImage(
                                            mediaImage,
                                            imageProxy.imageInfo.rotationDegrees
                                        )
                                        barcodeScanner.process(inputImage)
                                            .addOnSuccessListener { barcodes ->
                                                val value = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue
                                                if (value != null && hasDetected.compareAndSet(false, true)) {
                                                    ContextCompat.getMainExecutor(ctx).execute {
                                                        runCatching { cameraProvider.unbindAll() }
                                                        onBarcodeScanned(value)
                                                    }
                                                }
                                            }
                                            .addOnCompleteListener { imageProxy.close() }
                                    } else {
                                        imageProxy.close()
                                    }
                                }
                            }

                        cameraProvider.unbindAll()
                        boundCamera = cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            analysis
                        )
                    }.onFailure { err ->
                        Log.w("LiveBarcodeScanner", "Camera bind failed: ${err.message}")
                        cameraError = "Camera unavailable on this device. Use Search by Name or sample buttons below."
                    }
                }, ContextCompat.getMainExecutor(ctx))
                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        // Tricolor Scan Laser
        if (!ocrCaptureMode) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val yPos = size.height * laserProgress
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(TirangaSaffron, TirangaWhite, TirangaGreenBright)
                    ),
                    start = Offset(size.width * 0.12f, yPos),
                    end = Offset(size.width * 0.88f, yPos),
                    strokeWidth = 3.dp.toPx()
                )
            }
        }

        // Top-Right Hardware Controls: Flashlight Torch + 1x/2x Zoom
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = {
                    val nextZoom = if (zoomRatio < 1.5f) 2.0f else 1.0f
                    zoomRatio = nextZoom
                    val maxZoom = boundCamera?.cameraInfo?.zoomState?.value?.maxZoomRatio ?: 2.0f
                    boundCamera?.cameraControl?.setZoomRatio(nextZoom.coerceAtMost(maxZoom))
                },
                shape = RoundedCornerShape(12.dp),
                color = GlassCardElevated,
                border = BorderStroke(1.dp, AshokaChakraBlue.copy(alpha = 0.6f)),
                modifier = Modifier.testTag("camera_zoom_toggle_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ZoomIn,
                        contentDescription = "Toggle zoom",
                        tint = AshokaChakraBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (zoomRatio < 1.5f) "1x" else "2x",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
            }

            Surface(
                onClick = {
                    val nextTorch = !torchEnabled
                    torchEnabled = nextTorch
                    boundCamera?.cameraControl?.enableTorch(nextTorch)
                },
                shape = RoundedCornerShape(12.dp),
                color = if (torchEnabled) TirangaSaffron else GlassCardElevated,
                border = BorderStroke(1.dp, TirangaSaffron),
                modifier = Modifier.testTag("camera_torch_toggle_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (torchEnabled) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                        contentDescription = "Toggle flashlight",
                        tint = if (torchEnabled) AshokaNavyDeep else TirangaSaffron,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Bottom hint or OCR Capture trigger
        if (ocrCaptureMode) {
            Button(
                onClick = {
                    val bmp = previewViewRef?.bitmap
                    if (bmp != null) {
                        onCaptureOcrBitmap(bmp)
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp)
                    .height(46.dp)
                    .testTag("camera_capture_ocr_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TirangaGreenBright,
                    contentColor = AshokaNavyDeep
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(imageVector = Icons.Rounded.Camera, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Capture Ingredients Label",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        } else {
            Surface(
                shape = RoundedCornerShape(50),
                color = AshokaNavyDeep.copy(alpha = 0.75f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
            ) {
                Text(
                    text = "$focusHint • Align barcode inside frame",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }

        if (cameraError != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AshokaNavyDeep.copy(alpha = 0.9f))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = cameraError.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TirangaSaffron
                )
            }
        }
    }
}

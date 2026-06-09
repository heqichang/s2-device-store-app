package io.github.heqichang.devciestore.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.LocalActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

@Composable
fun rememberLifecycleEvent(lifecycleOwner: LifecycleOwner): Lifecycle.Event {
    var lifecycleEvent by remember { mutableStateOf(Lifecycle.Event.ON_ANY) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            lifecycleEvent = event
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    return lifecycleEvent
}

@Composable
fun BarcodeScannerScreen(
    onBarcodeScanned: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleEvent = rememberLifecycleEvent(lifecycleOwner)

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var isScanning by remember { mutableStateOf(true) }

    LaunchedEffect(hasCameraPermission) {
        if (!hasCameraPermission && activity != null) {
            ActivityCompat.requestPermissions(
                activity,
                arrayOf(Manifest.permission.CAMERA),
                REQUEST_CAMERA_PERMISSION
            )
        }
    }

    LaunchedEffect(lifecycleEvent) {
        if (lifecycleEvent == Lifecycle.Event.ON_RESUME) {
            hasCameraPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (hasCameraPermission) {
            CameraPreview(
                isScanning = isScanning,
                scanBoxRatio = SCAN_BOX_RATIO,
                onBarcodeDetected = { barcode ->
                    if (isScanning) {
                        isScanning = false
                        vibrate(context)
                        onBarcodeScanned(barcode)
                    }
                }
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "需要相机权限才能扫描条形码",
                    color = Color.White,
                    fontSize = 16.sp
                )
            }
        }

        ScanOverlay(
            isScanning = isScanning,
            onBack = onBack
        )
    }
}

@Composable
private fun CameraPreview(
    isScanning: Boolean,
    scanBoxRatio: Float,
    onBarcodeDetected: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    val executor = remember { Executors.newSingleThreadExecutor() }
    var previewView by remember { mutableStateOf<PreviewView?>(null) }

    val barcodeScanner = remember {
        BarcodeScanning.getClient(
            com.google.mlkit.vision.barcode.BarcodeScannerOptions.Builder()
                .setBarcodeFormats(
                    Barcode.FORMAT_CODE_128,
                    Barcode.FORMAT_CODE_39,
                    Barcode.FORMAT_CODE_93,
                    Barcode.FORMAT_EAN_13,
                    Barcode.FORMAT_EAN_8,
                    Barcode.FORMAT_UPC_A,
                    Barcode.FORMAT_UPC_E,
                    Barcode.FORMAT_ITF,
                    Barcode.FORMAT_CODABAR
                )
                .build()
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            executor.shutdownNow()
            barcodeScanner.close()
        }
    }

    LaunchedEffect(isScanning, previewView) {
        if (!isScanning) return@LaunchedEffect
        val pv = previewView ?: return@LaunchedEffect

        val cameraProvider = cameraProviderFuture.get()
        cameraProvider.unbindAll()

        val preview = Preview.Builder().build().also {
            it.setSurfaceProvider(pv.surfaceProvider)
        }

        val imageAnalysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .also { analysis ->
                analysis.setAnalyzer(executor) { imageProxy ->
                    processImageProxy(
                        barcodeScanner = barcodeScanner,
                        imageProxy = imageProxy,
                        previewView = pv,
                        scanBoxRatio = scanBoxRatio,
                        onBarcodeDetected = onBarcodeDetected
                    )
                }
            }

        try {
            cameraProvider.bindToLifecycle(
                lifecycleOwner,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview,
                imageAnalysis
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).also {
                previewView = it
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

private fun processImageProxy(
    barcodeScanner: com.google.mlkit.vision.barcode.BarcodeScanner,
    imageProxy: ImageProxy,
    previewView: PreviewView,
    scanBoxRatio: Float,
    onBarcodeDetected: (String) -> Unit
) {
    val mediaImage = imageProxy.image
    if (mediaImage != null) {
        val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        barcodeScanner.process(inputImage)
            .addOnSuccessListener { barcodes ->
                val sensorRect = computeSensorScanRect(
                    sensorWidth = mediaImage.width,
                    sensorHeight = mediaImage.height,
                    rotationDegrees = imageProxy.imageInfo.rotationDegrees,
                    viewWidth = previewView.width,
                    viewHeight = previewView.height,
                    scanBoxRatio = scanBoxRatio
                ) ?: return@addOnSuccessListener

                for (barcode in barcodes) {
                    val boundingBox = barcode.boundingBox
                    if (boundingBox != null) {
                        val cx = boundingBox.exactCenterX()
                        val cy = boundingBox.exactCenterY()
                        if (sensorRect.contains(cx, cy)) {
                            barcode.rawValue?.let { value ->
                                onBarcodeDetected(value)
                                return@addOnSuccessListener
                            }
                        }
                    } else {
                        barcode.rawValue?.let { value ->
                            onBarcodeDetected(value)
                            return@addOnSuccessListener
                        }
                    }
                }
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    } else {
        imageProxy.close()
    }
}

private fun computeSensorScanRect(
    sensorWidth: Int,
    sensorHeight: Int,
    rotationDegrees: Int,
    viewWidth: Int,
    viewHeight: Int,
    scanBoxRatio: Float
): android.graphics.RectF? {
    if (viewWidth == 0 || viewHeight == 0) return null

    val sw = sensorWidth.toFloat()
    val sh = sensorHeight.toFloat()
    val vw = viewWidth.toFloat()
    val vh = viewHeight.toFloat()

    val isRotated = rotationDegrees == 90 || rotationDegrees == 270
    val effW = if (isRotated) sh else sw
    val effH = if (isRotated) sw else sh

    val scale = maxOf(vw / effW, vh / effH)
    val scaledW = effW * scale
    val scaledH = effH * scale
    val offsetX = (scaledW - vw) / 2f
    val offsetY = (scaledH - vh) / 2f

    val scanBoxSize = minOf(vw, vh) * scanBoxRatio
    val scanLeft = (vw - scanBoxSize) / 2f
    val scanTop = (vh - scanBoxSize) / 2f
    val scanRight = scanLeft + scanBoxSize
    val scanBottom = scanTop + scanBoxSize

    val imgLeft = (scanLeft + offsetX) / scale
    val imgTop = (scanTop + offsetY) / scale
    val imgRight = (scanRight + offsetX) / scale
    val imgBottom = (scanBottom + offsetY) / scale

    return when (rotationDegrees) {
        90 -> android.graphics.RectF(
            imgTop,
            effW - imgRight,
            imgBottom,
            effW - imgLeft
        )
        270 -> android.graphics.RectF(
            effH - imgBottom,
            imgLeft,
            effH - imgTop,
            imgRight
        )
        180 -> android.graphics.RectF(
            effW - imgRight,
            effH - imgBottom,
            effW - imgLeft,
            effH - imgTop
        )
        else -> android.graphics.RectF(imgLeft, imgTop, imgRight, imgBottom)
    }
}

@Composable
private fun ScanOverlay(
    isScanning: Boolean,
    onBack: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scanLine")
    val scanLineProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLineProgress"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "返回",
            tint = Color.White,
            modifier = Modifier
                .statusBarsPadding()
                .padding(16.dp)
                .size(32.dp)
                .clickable(onClick = onBack)
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val scanBoxSize = minOf(canvasWidth, canvasHeight) * SCAN_BOX_RATIO
            val left = (canvasWidth - scanBoxSize) / 2
            val top = (canvasHeight - scanBoxSize) / 2

            drawScrim(left, top, scanBoxSize, canvasWidth, canvasHeight)
            drawScanCorners(left, top, scanBoxSize)

            if (isScanning) {
                drawScanLine(left, top, scanBoxSize, scanLineProgress)
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "将条形码放入框内扫描",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (!isScanning) {
                Text(
                    text = "扫描成功",
                    color = Color(0xFF4CAF50),
                    fontSize = 14.sp
                )
            }
        }
    }
}

private fun DrawScope.drawScrim(
    left: Float,
    top: Float,
    scanBoxSize: Float,
    canvasWidth: Float,
    canvasHeight: Float
) {
    val scrimColor = Color(0x99000000)

    val path = Path().apply {
        addRect(androidx.compose.ui.geometry.Rect(Offset.Zero, Size(canvasWidth, canvasHeight)))
        addRect(androidx.compose.ui.geometry.Rect(Offset(left, top), Size(scanBoxSize, scanBoxSize)))
        close()
    }

    drawPath(
        path = path,
        color = scrimColor,
        blendMode = BlendMode.SrcOver
    )

    drawContext.canvas.nativeCanvas.apply {
        val paint = android.graphics.Paint().apply {
            xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.CLEAR)
            style = android.graphics.Paint.Style.FILL
        }
        drawRoundRect(left, top, left + scanBoxSize, top + scanBoxSize, 0f, 0f, paint)
    }
}

private fun DrawScope.drawScanCorners(
    left: Float,
    top: Float,
    scanBoxSize: Float
) {
    val cornerLength = scanBoxSize * 0.08f
    val cornerWidth = 4f
    val cornerColor = Color(0xFF4CAF50)

    val corners = listOf(
        Triple(Offset(left, top), Offset(left + cornerLength, top), Offset(left, top + cornerLength)),
        Triple(Offset(left + scanBoxSize, top), Offset(left + scanBoxSize - cornerLength, top), Offset(left + scanBoxSize, top + cornerLength)),
        Triple(Offset(left, top + scanBoxSize), Offset(left + cornerLength, top + scanBoxSize), Offset(left, top + scanBoxSize - cornerLength)),
        Triple(Offset(left + scanBoxSize, top + scanBoxSize), Offset(left + scanBoxSize - cornerLength, top + scanBoxSize), Offset(left + scanBoxSize, top + scanBoxSize - cornerLength))
    )

    corners.forEach { (corner, hEnd, vEnd) ->
        drawLine(cornerColor, corner, hEnd, strokeWidth = cornerWidth)
        drawLine(cornerColor, corner, vEnd, strokeWidth = cornerWidth)
    }
}

private fun DrawScope.drawScanLine(
    left: Float,
    top: Float,
    scanBoxSize: Float,
    progress: Float
) {
    val lineHeight = top + scanBoxSize * progress
    val lineColor = Color(0x804CAF50)

    drawLine(
        color = lineColor,
        start = Offset(left + 8f, lineHeight),
        end = Offset(left + scanBoxSize - 8f, lineHeight),
        strokeWidth = 2f
    )
}

private fun vibrate(context: android.content.Context) {
    val vibrator = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(VibratorManager::class.java)
        vibratorManager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Vibrator::class.java)
    }
    vibrator?.let {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            it.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            it.vibrate(200)
        }
    }
}

private const val SCAN_BOX_RATIO = 0.6f
private const val REQUEST_CAMERA_PERMISSION = 1001

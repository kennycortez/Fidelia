package com.fidelia.ui.owner.scan

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fidelia.ui.components.EmptyState
import com.fidelia.ui.components.FideliaTopBar
import com.fidelia.ui.theme.Brand500
import com.fidelia.ui.theme.Emerald500

@Composable
fun ScanQRScreen(
    onResult: () -> Unit,
    viewModel: ScanViewModel = viewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.state.collectAsState()

    var hasCameraPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    // Navegar al resultado cuando se termine de procesar
    LaunchedEffect(state) {
        if (state is ScanUiState.Success || state is ScanUiState.Failure) {
            onResult()
        }
    }

    Scaffold(topBar = { FideliaTopBar(title = "Escanear QR") }) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                !hasCameraPermission -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                    ) {
                        EmptyState(
                            icon = Icons.Default.CameraAlt,
                            title = "Permiso de cámara requerido",
                            subtitle = "Necesitamos acceso a la cámara para escanear los QR de los clientes"
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                            Text("Conceder permiso")
                        }
                    }
                }

                state is ScanUiState.Processing -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            androidx.compose.material3.CircularProgressIndicator(color = Brand500, modifier = Modifier.size(56.dp))
                            Spacer(Modifier.height(16.dp))
                            Text("Validando QR...", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                else -> {
                    // ── Cámara ────────────────────────────────────
                    AndroidView(
                        factory = { ctx ->
                            PreviewView(ctx).apply {
                                val cameraFuture = ProcessCameraProvider.getInstance(ctx)
                                cameraFuture.addListener({
                                    val provider = cameraFuture.get()
                                    val preview = Preview.Builder().build().also {
                                        it.setSurfaceProvider(surfaceProvider)
                                    }
                                    val analyzer = ImageAnalysis.Builder()
                                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                        .build()
                                        .also { analysis ->
                                            analysis.setAnalyzer(
                                                ContextCompat.getMainExecutor(ctx),
                                                BarcodeAnalyzer { raw -> viewModel.processQRCode(raw) }
                                            )
                                        }
                                    runCatching {
                                        provider.unbindAll()
                                        provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analyzer)
                                    }
                                }, ContextCompat.getMainExecutor(ctx))
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // ── Overlay de escaneo ────────────────────────
                    ScanOverlay()

                    // ── Instrucción inferior ──────────────────────
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 48.dp, start = 32.dp, end = 32.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black.copy(alpha = 0.55f))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Apunta la cámara al QR del cliente",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScanOverlay() {
    val infiniteTransition = rememberInfiniteTransition(label = "scan_line")
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Reverse),
        label = "scan_y"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val overlayColor = Color.Black.copy(alpha = 0.55f)
        val cutoutSize = size.width * 0.72f
        val left = (size.width - cutoutSize) / 2f
        val top = (size.height - cutoutSize) / 2f
        val cornerRadius = 24.dp.toPx()

        // Overlay oscuro con recorte
        drawRect(overlayColor)
        drawRoundRect(
            color = Color.Transparent,
            topLeft = Offset(left, top),
            size = Size(cutoutSize, cutoutSize),
            cornerRadius = CornerRadius(cornerRadius),
            blendMode = BlendMode.Clear
        )

        // Borde del recuadro
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(left, top),
            size = Size(cutoutSize, cutoutSize),
            cornerRadius = CornerRadius(cornerRadius),
            style = Stroke(width = 2.dp.toPx())
        )

        // Esquinas en verde
        val cornerLen = 40.dp.toPx()
        val sw = 4.dp.toPx()
        listOf(
            Triple(Offset(left, top + cornerRadius), Offset(left, top + cornerLen), Offset(left + cornerRadius, top)),
            Triple(Offset(left + cutoutSize, top + cornerRadius), Offset(left + cutoutSize, top + cornerLen), Offset(left + cutoutSize - cornerRadius, top)),
            Triple(Offset(left, top + cutoutSize - cornerRadius), Offset(left, top + cutoutSize - cornerLen), Offset(left + cornerRadius, top + cutoutSize)),
            Triple(Offset(left + cutoutSize, top + cutoutSize - cornerRadius), Offset(left + cutoutSize, top + cutoutSize - cornerLen), Offset(left + cutoutSize - cornerRadius, top + cutoutSize))
        ).forEach { (a, b, c) ->
            drawLine(Emerald500, a, b, strokeWidth = sw)
            drawLine(Emerald500, c, Offset(c.x + if (c.x > size.width / 2) -cornerLen + cornerRadius else cornerLen - cornerRadius, c.y), strokeWidth = sw)
        }

        // Línea de escaneo animada
        val lineY = top + cutoutSize * scanLineY
        drawLine(
            color = Emerald500.copy(alpha = 0.8f),
            start = Offset(left + cornerRadius, lineY),
            end = Offset(left + cutoutSize - cornerRadius, lineY),
            strokeWidth = 2.dp.toPx()
        )
    }
}


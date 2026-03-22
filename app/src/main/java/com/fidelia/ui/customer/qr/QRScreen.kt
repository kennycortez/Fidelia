package com.fidelia.ui.customer.qr

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fidelia.ui.components.FideliaTopBar
import com.fidelia.ui.components.PulsingDot
import com.fidelia.ui.components.QRCodeImage
import com.fidelia.ui.theme.Brand500
import com.fidelia.ui.theme.Emerald500
import com.fidelia.ui.theme.Gray100
import com.fidelia.ui.theme.Gray400

@Composable
fun QRScreen(viewModel: QRViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            FideliaTopBar(
                title = "Mi QR de Sellos",
                actions = {
                    IconButton(onClick = { viewModel.generateNewToken() }) {
                        Icon(Icons.Default.Refresh, "Refrescar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // ── Encabezado ─────────────────────────────────────────
            Text(
                "Muestra este QR al dueño del negocio",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(32.dp))

            // ── QR Box ─────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    state.isLoading -> {
                        Box(modifier = Modifier.size(260.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Brand500, strokeWidth = 3.dp)
                        }
                    }
                    state.error != null -> {
                        Column(
                            modifier = Modifier.size(260.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.QrCode, null, tint = Gray400, modifier = Modifier.size(64.dp))
                            Spacer(Modifier.height(12.dp))
                            Text(
                                state.error ?: "Error desconocido",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    state.qrContent != null -> {
                        AnimatedContent(
                            targetState = state.qrContent,
                            transitionSpec = { fadeIn(tween(400)) togetherWith fadeOut(tween(300)) },
                            label = "qr_anim"
                        ) { content ->
                            QRCodeImage(
                                content = content!!,
                                modifier = Modifier.size(260.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // ── Indicador de tiempo ────────────────────────────────
            if (state.qrContent != null && !state.isLoading) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PulsingDot(Emerald500)
                        Text(
                            "QR activo · expira en ${state.secondsLeft}s",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    LinearProgressIndicator(
                        progress = { state.secondsLeft / 60f },
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(4.dp)
                            .clip(CircleShape),
                        color = if (state.secondsLeft > 15) Emerald500 else MaterialTheme.colorScheme.error,
                        trackColor = Gray100,
                        strokeCap = StrokeCap.Round
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            // ── Instrucción ─────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brand500.copy(alpha = 0.08f))
                    .padding(16.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("💡 ¿Cómo funciona?", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = Brand500)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "1. El dueño abre su app y toca \"Escanear QR\"\n2. Escanea este código con su cámara\n3. ¡Recibes tu sello automáticamente!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Start
                    )
                }
            }
        }
    }
}


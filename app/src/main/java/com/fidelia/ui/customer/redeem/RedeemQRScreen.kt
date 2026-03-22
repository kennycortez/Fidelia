package com.fidelia.ui.customer.redeem

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fidelia.ui.components.FideliaTopBar
import com.fidelia.ui.components.PulsingDot
import com.fidelia.ui.components.QRCodeImage
import com.fidelia.ui.theme.Amber500
import com.fidelia.ui.theme.Brand500
import com.fidelia.ui.theme.Emerald500
import com.fidelia.ui.theme.Gray100

@Composable
fun RedeemQRScreen(
    businessId: String,
    onBack: () -> Unit,
    viewModel: RedeemViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(businessId) { viewModel.generateRedeemToken(businessId) }

    Scaffold(
        topBar = {
            FideliaTopBar(
                title = "QR de Canje",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { viewModel.generateRedeemToken(businessId) }) {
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
            // ── Badge de canje ─────────────────────────────────────
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(Amber500.copy(alpha = 0.15f))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.CardGiftcard, null, tint = Amber500, modifier = Modifier.size(18.dp))
                Text("Canje de Recompensa", style = MaterialTheme.typography.labelLarge, color = Amber500, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(8.dp))

            Text(
                "Pide al dueño que escanee este código",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))

            // ── QR ─────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    state.isLoading -> CircularProgressIndicator(color = Amber500, modifier = Modifier.size(260.dp).padding(100.dp))
                    state.qrContent != null -> {
                        AnimatedContent(
                            targetState = state.qrContent,
                            transitionSpec = { fadeIn(tween(400)) togetherWith fadeOut(tween(300)) },
                            label = "redeem_qr"
                        ) { content ->
                            QRCodeImage(content = content!!, modifier = Modifier.size(260.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // ── Countdown ──────────────────────────────────────────
            if (state.qrContent != null && !state.isLoading) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PulsingDot(Amber500)
                        Text(
                            "Listo para escanear · expira en ${state.secondsLeft}s",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    LinearProgressIndicator(
                        progress = { state.secondsLeft / 120f },
                        modifier = Modifier.fillMaxWidth(0.7f).height(4.dp).clip(CircleShape),
                        color = Amber500,
                        trackColor = Gray100,
                        strokeCap = StrokeCap.Round
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            // ── Nota de seguridad ──────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Amber500.copy(alpha = 0.08f))
                    .padding(16.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("🔒 QR de uso único", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = Amber500)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Este código expira en 2 minutos y solo puede ser escaneado una vez. Se generará uno nuevo automáticamente.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}


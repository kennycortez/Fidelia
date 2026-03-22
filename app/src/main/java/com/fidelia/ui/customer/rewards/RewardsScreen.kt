package com.fidelia.ui.customer.rewards

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fidelia.ui.components.EmptyState
import com.fidelia.ui.components.FideliaButton
import com.fidelia.ui.components.FideliaTopBar
import com.fidelia.ui.theme.Amber500
import com.fidelia.ui.theme.Brand500
import com.fidelia.ui.theme.Emerald500

@Composable
fun RewardsScreen(
    businessId: String,
    onRedeem: () -> Unit,
    onBack: () -> Unit,
    viewModel: RewardsViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(businessId) { viewModel.load(businessId) }

    Scaffold(
        topBar = { FideliaTopBar(title = "Mis Recompensas", onBack = onBack) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            when (val s = state) {
                is RewardsState.Loading -> {
                    CircularProgressIndicator(color = Brand500, modifier = Modifier.align(Alignment.Center))
                }
                is RewardsState.NotFound -> {
                    EmptyState(
                        icon = Icons.Default.Star,
                        title = "Sin sellos aún",
                        subtitle = "Visita este negocio y pide tu primer sello",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                is RewardsState.Error -> {
                    EmptyState(
                        icon = Icons.Default.Star,
                        title = "Error",
                        subtitle = s.message,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                is RewardsState.Success -> {
                    val card = s.card
                    val animatedProgress by animateFloatAsState(
                        targetValue = card.progress,
                        animationSpec = tween(1000),
                        label = "progress"
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(Modifier.height(16.dp))

                        // ── Nombre del negocio ─────────────────────
                        Text(
                            card.businessName,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            card.rewardDescription,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(40.dp))

                        // ── Circular progress ──────────────────────
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(180.dp)) {
                            CircularProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier.size(180.dp),
                                color = if (card.canRedeem) Emerald500 else Brand500,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                strokeWidth = 14.dp,
                                strokeCap = StrokeCap.Round
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "${card.currentStamps}",
                                    style = MaterialTheme.typography.displayMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (card.canRedeem) Emerald500 else Brand500
                                )
                                Text(
                                    "de ${card.stampGoal}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(Modifier.height(32.dp))

                        // ── Sellos visuales (grid) ─────────────────
                        StampsGrid(current = card.currentStamps, goal = card.stampGoal)

                        Spacer(Modifier.height(32.dp))

                        // ── Estado / CTA ───────────────────────────
                        if (card.canRedeem) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Emerald500.copy(alpha = 0.1f))
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("🎉 ¡Completaste tu tarjeta!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Emerald500)
                                    Spacer(Modifier.height(4.dp))
                                    Text("Pide al dueño que escanee tu QR de canje", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                            FideliaButton(text = "🎁 Generar QR de Canje", onClick = onRedeem)
                        } else {
                            val remaining = card.stampGoal - card.currentStamps
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Brand500.copy(alpha = 0.08f))
                                    .padding(16.dp)
                            ) {
                                Text(
                                    "Te faltan $remaining sello${if (remaining != 1) "s" else ""} para tu recompensa",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Brand500,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StampsGrid(current: Int, goal: Int) {
    val columns = minOf(goal, 5)
    val rows = (goal + columns - 1) / columns

    Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        repeat(rows) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(columns) { col ->
                    val idx = row * columns + col
                    if (idx < goal) {
                        val filled = idx < current
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (filled) Amber500 else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (filled) Text("⭐", fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }
}


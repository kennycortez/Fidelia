package com.fidelia.ui.owner.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Loyalty
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fidelia.ui.components.FideliaCard
import com.fidelia.ui.components.FideliaTopBar
import com.fidelia.ui.components.MetricCard
import com.fidelia.ui.theme.Amber500
import com.fidelia.ui.theme.Brand500
import com.fidelia.ui.theme.Emerald500

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerDashboardScreen(viewModel: OwnerDashboardViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    val user = viewModel.currentUser

    Scaffold(
        topBar = {
            FideliaTopBar(
                title = "Dashboard",
                actions = { IconButton(onClick = { viewModel.load() }) { Icon(Icons.Default.Refresh, "Refrescar") } }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Brand500)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Saludo ──────────────────────────────────────────
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier.size(48.dp).clip(CircleShape).background(Brand500),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (user?.displayName?.take(1) ?: "O").uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            color = androidx.compose.ui.graphics.Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column {
                        Text(
                            "Hola, ${user?.displayName?.substringBefore(" ") ?: "Dueño"}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            state.business?.name ?: "Sin negocio configurado",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // ── Métricas de hoy ──────────────────────────────────
            item {
                Text("Hoy", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        label = "Sellos hoy",
                        value = "${state.metrics.stampsToday}",
                        icon = Icons.Default.Loyalty,
                        tint = Brand500,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        label = "Canjes hoy",
                        value = "${state.metrics.redeemedToday}",
                        icon = Icons.Default.CardGiftcard,
                        tint = Amber500,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ── Métricas totales ─────────────────────────────────
            item {
                Text("Total", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        label = "Total sellos",
                        value = "${state.metrics.stampsSent}",
                        icon = Icons.Default.Today,
                        tint = Emerald500,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        label = "Clientes",
                        value = "${state.metrics.totalCustomers}",
                        icon = Icons.Default.Groups,
                        tint = Brand500,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ── Acción rápida ─────────────────────────────────────
            item {
                FideliaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Acción rápida", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brand500.copy(alpha = 0.08f))
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Default.QrCodeScanner, null, tint = Brand500, modifier = Modifier.size(28.dp))
                            Column {
                                Text("Dar sello", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = Brand500)
                                Text("Ve a la pestaña Escanear", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}


package com.fidelia.ui.customer.home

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fidelia.ui.components.EmptyState
import com.fidelia.ui.components.FideliaTopBar
import com.fidelia.ui.components.StampProgressCard
import com.fidelia.ui.theme.Brand500

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeCustomerScreen(
    onBusinessClick: (businessId: String) -> Unit,
    viewModel: HomeCustomerViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    val user = viewModel.currentUser

    Scaffold(
        topBar = {
            FideliaTopBar(
                title = "Mis Negocios",
                actions = {
                    IconButton(onClick = { viewModel.loadCards() }) {
                        Icon(Icons.Default.Refresh, "Actualizar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // ── Saludo ────────────────────────────────────────────
            user?.let { u ->
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text(
                        text = "Hola, ${u.displayName?.substringBefore(" ") ?: "👋"}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Acumula sellos y gana recompensas",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // ── Contenido ─────────────────────────────────────────
            when (val s = state) {
                is HomeCustomerState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        androidx.compose.material3.CircularProgressIndicator(color = Brand500)
                    }
                }
                is HomeCustomerState.Error -> {
                    EmptyState(
                        icon = Icons.Default.Refresh,
                        title = "Error al cargar",
                        subtitle = s.message,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                is HomeCustomerState.Success -> {
                    if (s.cards.isEmpty()) {
                        EmptyState(
                            icon = Icons.Default.CardGiftcard,
                            title = "Aún no tienes sellos",
                            subtitle = "Visita un negocio y pide que escaneen tu QR para comenzar a acumular",
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        PullToRefreshBox(
                            isRefreshing = false,
                            onRefresh = { viewModel.loadCards() }
                        ) {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Resumen de recompensas disponibles
                                val available = s.cards.count { it.canRedeem }
                                if (available > 0) {
                                    item {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                                .padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.secondary),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("🎁", fontSize = androidx.compose.ui.unit.TextUnit(20f, androidx.compose.ui.unit.TextUnitType.Sp))
                                            }
                                            Column {
                                                Text(
                                                    "$available recompensa${if (available > 1) "s" else ""} disponible${if (available > 1) "s" else ""}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                                )
                                                Text(
                                                    "¡Ya puedes canjearlas!",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                                )
                                            }
                                        }
                                    }
                                }

                                items(s.cards, key = { it.businessId }) { card ->
                                    StampProgressCard(
                                        card = card,
                                        onClick = { onBusinessClick(card.businessId) }
                                    )
                                }

                                item { Spacer(Modifier.height(8.dp)) }
                            }
                        }
                    }
                }
            }
        }
    }
}


package com.fidelia.ui.owner.history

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Loyalty
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import com.fidelia.data.model.Transaction
import com.fidelia.data.model.TransactionType
import com.fidelia.ui.components.EmptyState
import com.fidelia.ui.components.FideliaTopBar
import com.fidelia.ui.theme.Amber500
import com.fidelia.ui.theme.Brand500
import com.fidelia.ui.theme.Emerald500
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun HistoryScreen(viewModel: HistoryViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            FideliaTopBar(
                title = "Historial",
                actions = { IconButton(onClick = { viewModel.load() }) { Icon(Icons.Default.Refresh, "Refrescar") } }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(padding)) {
            when (val s = state) {
                is HistoryState.Loading -> CircularProgressIndicator(color = Brand500, modifier = Modifier.align(Alignment.Center))
                is HistoryState.Error -> EmptyState(Icons.Default.History, "Error", s.message, modifier = Modifier.fillMaxSize())
                is HistoryState.Success -> {
                    if (s.transactions.isEmpty()) {
                        EmptyState(
                            icon = Icons.Default.History,
                            title = "Sin transacciones",
                            subtitle = "Aquí aparecerán los sellos y canjes realizados",
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(0.dp)
                        ) {
                            items(s.transactions, key = { it.id }) { tx ->
                                TransactionItem(tx)
                                HorizontalDivider(modifier = Modifier.padding(start = 72.dp))
                            }
                            item { Spacer(Modifier.height(16.dp)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionItem(tx: Transaction) {
    val isStamp = tx.type == TransactionType.STAMP
    val tint = if (isStamp) Brand500 else Amber500
    val icon = if (isStamp) Icons.Default.Loyalty else Icons.Default.CardGiftcard
    val label = if (isStamp) "+${tx.stampsAmount} sello${if (tx.stampsAmount > 1) "s" else ""}" else "Canje"

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Ícono
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(tint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp)) }

        Column(modifier = Modifier.weight(1f)) {
            Text(tx.customerName.ifBlank { "Cliente" }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
            Text(tx.timestamp?.let { formatTimestamp(it) } ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        // Badge
        Box(
            modifier = Modifier.clip(CircleShape).background(tint.copy(alpha = 0.12f)).padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = tint, fontWeight = FontWeight.SemiBold)
        }
    }
}

private fun formatTimestamp(ts: Timestamp): String {
    val sdf = SimpleDateFormat("dd MMM · HH:mm", Locale("es", "MX"))
    return sdf.format(ts.toDate())
}


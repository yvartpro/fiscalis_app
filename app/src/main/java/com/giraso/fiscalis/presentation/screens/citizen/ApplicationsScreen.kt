package com.giraso.fiscalis.presentation.screens.citizen

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.giraso.fiscalis.domain.model.CitizenApplication
import com.giraso.fiscalis.presentation.CitizenViewModel
import com.giraso.fiscalis.presentation.components.PrimaryButton
import com.giraso.fiscalis.presentation.designsystem.*
import com.giraso.fiscalis.utils.ConversionUtils

@Composable
fun ApplicationsScreen(viewModel: CitizenViewModel, onOpenReceipt: (String) -> Unit = {}) {
    val applicationsState by viewModel.applicationsState.collectAsState()
    val rate by viewModel.rate.collectAsState()
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf("Toutes") }
    val filters = listOf("Toutes", "En attente", "Payées", "Expirées")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        // Filters
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filters.forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter) },
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        when {
            applicationsState.isLoading -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(5) { ShimmerCard(height = 100.dp) }
                }
            }
            applicationsState.error != null -> {
                EmptyState(
                    icon = Icons.Default.History,
                    title = "Erreur",
                    description = applicationsState.error ?: "Impossible de charger vos demandes",
                    actionText = "Réessayer",
                    onActionClick = { viewModel.loadApplications() }
                )
            }
            applicationsState.data.orEmpty().isEmpty() -> {
                EmptyState(
                    icon = Icons.Default.History,
                    title = "Aucune demande",
                    description = "Vous n'avez pas encore effectué de demande de document."
                )
            }
            else -> {
                val filteredApps = when (selectedFilter) {
                    "En attente" -> applicationsState.data.orEmpty().filter { it.displayStatus == "PENDING_PAYMENT" || it.displayStatus == "PENDING" }
                    "Payées" -> applicationsState.data.orEmpty().filter { it.displayStatus == "PAID" || it.displayStatus == "READY" }
                    "Expirées" -> applicationsState.data.orEmpty().filter { it.displayStatus == "EXPIRED" }
                    else -> applicationsState.data.orEmpty()
                }

                if (filteredApps.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Aucune demande dans cette catégorie", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 32.dp)
                    ) {
                        items(filteredApps) { app ->
                            ModernApplicationCard(
                                application = app,
                                rate = rate,
                                onClick = {
                                    val status = app.displayStatus
                                    if (status != "PAID" && status != "READY" && status != "DELIVERED") {
                                        onOpenReceipt(app.uuid)
                                    }
                                },
                                onDownload = {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, viewModel.downloadUrl(app.uuid).toUri()))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModernApplicationCard(
    application: CitizenApplication,
    rate: Double?,
    onClick: () -> Unit,
    onDownload: () -> Unit
) {
    val bifAmount = rate?.let { ConversionUtils.satsToBif(application.totalSats, it) }
    val displayPrice = if (bifAmount != null) "${ConversionUtils.formatBif(bifAmount)} BIF" else "${application.totalSats} Sats"
    
    val statusUpper = application.displayStatus
    val canDownload = statusUpper == "PAID" || statusUpper == "READY" || statusUpper == "DELIVERED"

    FiscalisCard(
        onClick = onClick,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = application.displayName,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = application.receipt,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(status = statusUpper)
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Montant",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = displayPrice,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                
                if (canDownload) {
                    IconButton(
                        onClick = onDownload,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Télécharger",
                            modifier = Modifier.size(20.dp),
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

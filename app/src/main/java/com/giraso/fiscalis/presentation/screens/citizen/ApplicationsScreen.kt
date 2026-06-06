package com.giraso.fiscalis.presentation.screens.citizen

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.giraso.fiscalis.domain.model.CitizenApplication
import com.giraso.fiscalis.presentation.CitizenViewModel
import com.giraso.fiscalis.presentation.components.PrimaryButton
import com.giraso.fiscalis.utils.ConversionUtils

@Composable
fun ApplicationsScreen(viewModel: CitizenViewModel, onOpenReceipt: (String) -> Unit = {}) {
    val applicationsState by viewModel.applicationsState.collectAsState()
    val rate by viewModel.rate.collectAsState()
    val context = LocalContext.current

    when {
        applicationsState.isLoading -> LoadingSurface()
        applicationsState.error != null -> RetrySurface(applicationsState.error ?: "Erreur", viewModel::loadApplications)
        applicationsState.data.orEmpty().isEmpty() -> Text("Aucune demande pour le moment.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(applicationsState.data.orEmpty()) { app ->
                ApplicationCard(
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
                    },
                )
            }
        }
    }
}

@Composable
private fun ApplicationCard(
    application: CitizenApplication,
    rate: Double?,
    onClick: () -> Unit = {},
    onDownload: () -> Unit
) {
    val bifAmount = rate?.let { ConversionUtils.satsToBif(application.totalSats, it) }
    val displayPrice = if (bifAmount != null) "${ConversionUtils.formatBif(bifAmount)} BIF" else "${application.totalSats} Sats"

    Card(
        shape = RoundedCornerShape(16.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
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
                StatusBadge(application.displayStatus)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = displayPrice,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                val statusUpper = application.displayStatus
                if (statusUpper == "PAID" || statusUpper == "READY" || statusUpper == "DELIVERED") {
                    PrimaryButton(
                        text = "Télécharger",
                        icon = Icons.Default.Download,
                        onClick = onDownload,
                        modifier = Modifier.height(36.dp)
                    )
                }
            }
        }
    }
}

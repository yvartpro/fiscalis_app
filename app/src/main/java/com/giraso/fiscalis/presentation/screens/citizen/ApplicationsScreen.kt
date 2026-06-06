package com.giraso.fiscalis.presentation.screens.citizen

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(viewModel.downloadUrl(app.uuid))))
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

    Card(shape = RoundedCornerShape(8.dp), onClick = onClick) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(application.displayName, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(application.receipt, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("•", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(displayPrice, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
                StatusBadge(application.displayStatus)
            }
            val statusUpper = application.displayStatus
            if (statusUpper == "PAID" || statusUpper == "READY" || statusUpper == "DELIVERED") {
                PrimaryButton(
                    text = "Télécharger Quittance",
                    icon = Icons.Default.Download,
                    onClick = onDownload,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

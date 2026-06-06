package com.giraso.fiscalis.presentation.screens.citizen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.giraso.fiscalis.domain.model.GovernmentDocument
import com.giraso.fiscalis.presentation.CitizenViewModel
import com.giraso.fiscalis.utils.ConversionUtils

@Composable
fun DocumentsScreen(
    viewModel: CitizenViewModel,
    snackbar: SnackbarHostState,
    onSubmitted: (String) -> Unit = {}
) {
    val documentsState by viewModel.documentsState.collectAsState()
    val applicationState by viewModel.applicationState.collectAsState()
    val rate by viewModel.rate.collectAsState()
    var selected by remember { mutableStateOf<GovernmentDocument?>(null) }

    LaunchedEffect(Unit) { viewModel.loadDocuments() }
    LaunchedEffect(applicationState.error) {
        applicationState.error?.let { snackbar.showSnackbar(it) }
    }

    selected?.let { document ->
        RequestScreen(
            document = document,
            viewModel = viewModel,
            onClose = { selected = null },
            onSubmitted = { uuid ->
                selected = null
                onSubmitted(uuid)
            }
        )
        return
    }

    when {
        documentsState.isLoading -> LoadingSurface()
        documentsState.error != null -> RetrySurface(documentsState.error ?: "Erreur", viewModel::loadDocuments)
        else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(documentsState.data.orEmpty()) { document ->
                DocumentCard(document = document, rate = rate, onClick = { selected = document })
            }
        }
    }
}

@Composable
private fun DocumentCard(document: GovernmentDocument, rate: Double?, onClick: () -> Unit) {
    val bifAmount = rate?.let { ConversionUtils.satsToBif(document.sats, it) }
    val displayPrice = if (bifAmount != null) "${ConversionUtils.formatBif(bifAmount)} BIF" else "${document.sats} Sats"
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.AutoMirrored.Filled.Article, null, tint = MaterialTheme.colorScheme.primary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = document.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = document.description ?: "${document.formFields.size} champ(s) requis",
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = displayPrice,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

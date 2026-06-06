package com.giraso.fiscalis.presentation.screens.citizen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.giraso.fiscalis.domain.model.GovernmentDocument
import com.giraso.fiscalis.presentation.CitizenViewModel
import com.giraso.fiscalis.presentation.designsystem.*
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
    var searchQuery by remember { mutableStateOf("") }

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            placeholder = { Text("Rechercher un document...") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                focusedBorderColor = MaterialTheme.colorScheme.primary
            ),
            singleLine = true
        )

        when {
            documentsState.isLoading -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(5) { ShimmerCard(height = 100.dp) }
                }
            }
            documentsState.error != null -> {
                EmptyState(
                    icon = Icons.AutoMirrored.Filled.Article,
                    title = "Erreur de chargement",
                    description = documentsState.error ?: "Impossible de charger les documents",
                    actionText = "Réessayer",
                    onActionClick = { viewModel.loadDocuments() }
                )
            }
            else -> {
                val filteredDocs = documentsState.data.orEmpty().filter {
                    it.name.contains(searchQuery, ignoreCase = true) ||
                    it.category?.contains(searchQuery, ignoreCase = true) == true
                }

                if (filteredDocs.isEmpty()) {
                    EmptyState(
                        icon = Icons.Default.Search,
                        title = "Aucun résultat",
                        description = "Aucun document ne correspond à votre recherche \"$searchQuery\""
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 32.dp)
                    ) {
                        items(filteredDocs) { document ->
                            ModernDocumentCard(
                                document = document,
                                rate = rate,
                                onClick = { selected = document }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModernDocumentCard(
    document: GovernmentDocument,
    rate: Double?,
    onClick: () -> Unit
) {
    val bifAmount = rate?.let { ConversionUtils.satsToBif(document.sats, it) }
    val displayPrice = if (bifAmount != null) "${ConversionUtils.formatBif(bifAmount)} BIF" else "${document.sats} Sats"
    
    FiscalisCard(
        onClick = onClick,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Article,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(28.dp)
                )
            }
            
            Column(modifier = Modifier.weight(1f)) {
                if (document.category != null) {
                    Text(
                        text = document.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = document.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = displayPrice,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Icon(
                imageVector = Icons.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline
            )
        }
    }
}

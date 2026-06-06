package com.giraso.fiscalis.presentation.screens.citizen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.giraso.fiscalis.presentation.CitizenViewModel
import com.giraso.fiscalis.presentation.designsystem.*
import com.giraso.fiscalis.ui.theme.*

@Composable
fun DashboardScreen(
    viewModel: CitizenViewModel,
    onStartRequest: () -> Unit,
    onViewApplications: () -> Unit,
    onOpenReceipt: (String) -> Unit
) {
    val profileState by viewModel.profileState.collectAsState()
    val applicationsState by viewModel.applicationsState.collectAsState()
    val rate by viewModel.rate.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
        viewModel.loadApplications()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
    ) {
        // Welcome Section
        item {
            Column {
                Text(
                    text = "Bonjour,",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = profileState.data?.fullName ?: "Citoyen",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Quick Stats / Summary Card
        item {
            val pendingCount = applicationsState.data?.count { it.displayStatus == "PENDING_PAYMENT" || it.displayStatus == "PENDING" } ?: 0
            
            FiscalisCard(
                containerColor = MaterialTheme.colorScheme.primary,
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "Demandes en cours",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        text = "$pendingCount",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    if (pendingCount > 0) {
                        Button(
                            onClick = onViewApplications,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = DeepBlue
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Voir les détails", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Quick Actions Grid
        item {
            SectionHeader(title = "Actions Rapides")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                QuickActionCard(
                    icon = Icons.Default.AddBox,
                    title = "Nouvelle\nDemande",
                    containerColor = SoftTeal,
                    contentColor = ModernTealDark,
                    modifier = Modifier.weight(1f),
                    onClick = onStartRequest
                )
                QuickActionCard(
                    icon = Icons.AutoMirrored.Filled.Article,
                    title = "Mes\nDocuments",
                    containerColor = SoftBlue,
                    contentColor = DeepBlue,
                    modifier = Modifier.weight(1f),
                    onClick = onViewApplications
                )
            }
        }

        // Recent Activity
        item {
            SectionHeader(
                title = "Activités Récentes",
                actionText = "Tout voir",
                onActionClick = onViewApplications
            )
        }

        val recentApps = applicationsState.data?.take(3) ?: emptyList()
        if (recentApps.isEmpty() && !applicationsState.isLoading) {
            item {
                Text(
                    text = "Aucune activité récente",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
        } else {
            items(recentApps) { app ->
                RecentActivityItem(
                    application = app,
                    onClick = {
                        val status = app.displayStatus
                        if (status != "PAID" && status != "READY" && status != "DELIVERED") {
                            onOpenReceipt(app.uuid)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun QuickActionCard(
    icon: ImageVector,
    title: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(110.dp),
        color = containerColor,
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun RecentActivityItem(
    application: com.giraso.fiscalis.domain.model.CitizenApplication,
    onClick: () -> Unit
) {
    FiscalisCard(
        modifier = Modifier.padding(vertical = 4.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = application.displayName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = application.receipt,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusBadge(status = application.displayStatus)
        }
    }
}

package com.giraso.fiscalis.presentation.screens.citizen

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.giraso.fiscalis.presentation.CitizenViewModel
import com.giraso.fiscalis.presentation.designsystem.*
import com.giraso.fiscalis.ui.theme.*
import com.giraso.fiscalis.utils.ConversionUtils
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentReceiptScreen(uuid: String, viewModel: CitizenViewModel, onClose: () -> Unit) {
    val receiptState by viewModel.receiptState.collectAsState()
    val applicationState by viewModel.applicationState.collectAsState()
    val paymentStatus by viewModel.paymentStatus.collectAsState()
    val rate by viewModel.rate.collectAsState()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    LaunchedEffect(uuid) {
        if (applicationState.data?.application?.uuid != uuid) {
            viewModel.loadReceipt(uuid)
        }
    }

    val data = if (applicationState.data?.application?.uuid == uuid) {
        applicationState.data
    } else {
        receiptState.data
    }

    val isLoading = receiptState.isLoading && (applicationState.data?.application?.uuid != uuid)
    val error = if (applicationState.data?.application?.uuid == uuid) null else receiptState.error

    LaunchedEffect(Unit) {
        delay(15000)
        if (paymentStatus?.uppercase() != "PAID") {
            onClose()
        }
    }

    LaunchedEffect(paymentStatus) {
        if (paymentStatus?.uppercase() == "PAID") {
            delay(1500)
            onClose()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Paiement Lightning") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when {
                isLoading -> LoadingSurface()
                error != null -> {
                    EmptyState(
                        icon = Icons.Default.Payments,
                        title = "Erreur",
                        description = error,
                        actionText = "Réessayer",
                        onActionClick = { viewModel.loadReceipt(uuid) }
                    )
                }
                data != null -> {
                    val payload = data
                    val invoice = payload.activeInvoice?.paymentRequest
                    
                    if (invoice != null) {
                        // Amount Header
                        val bifAmount = rate?.let { ConversionUtils.satsToBif(payload.application.totalSats, it) }
                        
                        Text(
                            text = "Montant à régler",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (bifAmount != null) "${ConversionUtils.formatBif(bifAmount)} BIF" else "${payload.application.totalSats} Sats",
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        if (bifAmount != null) {
                            Text(
                                text = "(${payload.application.totalSats} Sats)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // QR & Payment Actions
                        PaymentScreen(
                            application = payload.application,
                            status = paymentStatus ?: payload.application.displayStatus,
                            invoice = invoice,
                            onCopy = { clipboard.setText(AnnotatedString(invoice)) },
                            onOpenWallet = {
                                context.startActivity(Intent(Intent.ACTION_VIEW, "lightning:$invoice".toUri()))
                            },
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // Details Card
                        FiscalisCard(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = "Détails de la demande",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                ReceiptDetailRow("Document", payload.application.displayName)
                                ReceiptDetailRow("Référence", payload.application.receipt)
                                ReceiptDetailRow("ID National", payload.application.serviceCode ?: "N/A")
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Text(
                            text = "Veuillez scanner le QR code ou cliquer sur 'Wallet' pour payer avec votre application Bitcoin préférée.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    } else {
                        EmptyState(
                            icon = Icons.Default.Close,
                            title = "Facture introuvable",
                            description = "Nous n'avons pas pu récupérer les détails de paiement."
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReceiptDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}

package com.giraso.fiscalis.presentation.screens.citizen

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.giraso.fiscalis.presentation.CitizenViewModel
import kotlinx.coroutines.delay

@Composable
fun PaymentReceiptScreen(uuid: String, viewModel: CitizenViewModel, onClose: () -> Unit) {
    val receiptState by viewModel.receiptState.collectAsState()
    val applicationState by viewModel.applicationState.collectAsState()
    val paymentStatus by viewModel.paymentStatus.collectAsState()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    LaunchedEffect(uuid) {
        // If the application was just created and matches the uuid, use that data
        if (applicationState.data?.application?.uuid != uuid) {
            viewModel.loadReceipt(uuid)
        }
    }
    
    val data = if (applicationState.data?.application?.uuid == uuid) {
        applicationState.data
    } else {
        receiptState.data
    }

    val isLoading = receiptState.isLoading && applicationState.data?.application?.uuid != uuid
    val error = if (applicationState.data?.application?.uuid == uuid) null else receiptState.error

    // Auto-close after 15 seconds if not paid (as requested)
    LaunchedEffect(Unit) {
        delay(15000)
        if (paymentStatus?.uppercase() != "PAID") {
            onClose()
        }
    }

    // Auto-close immediately after paid
    LaunchedEffect(paymentStatus) {
        if (paymentStatus?.uppercase() == "PAID") {
            delay(1000)
            onClose()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextButton(onClick = onClose, modifier = Modifier.align(Alignment.Start)) {
            Text("Retour")
        }

        when {
            isLoading -> LoadingSurface()
            error != null -> RetrySurface(error ?: "Erreur") {
                viewModel.loadReceipt(uuid)
            }
            data != null -> {
                val payload = data!!
                
                payload.activeInvoice?.paymentRequest?.let { invoice ->
                    Text(payload.application.displayName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    
                    PaymentScreen(
                        application = payload.application,
                        status = paymentStatus ?: payload.application.displayStatus,
                        invoice = invoice,
                        onCopy = { clipboard.setText(AnnotatedString(invoice)) },
                        onOpenWallet = {
                            context.startActivity(Intent(Intent.ACTION_VIEW, "lightning:$invoice".toUri()))
                        }
                    )
                } ?: run {
                    Text("Aucune information de paiement trouvée.", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

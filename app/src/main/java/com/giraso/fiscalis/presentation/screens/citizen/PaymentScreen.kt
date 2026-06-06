package com.giraso.fiscalis.presentation.screens.citizen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.giraso.fiscalis.domain.model.CitizenApplication
import com.giraso.fiscalis.presentation.components.PrimaryButton
import com.giraso.fiscalis.presentation.components.SecondaryButton
import com.giraso.fiscalis.utils.QrCodeGenerator

@Composable
fun PaymentScreen(
    application: CitizenApplication,
    status: String,
    onCopy: () -> Unit,
    onOpenWallet: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val qrBitmap = remember(application.invoice) { QrCodeGenerator.generateQrBitmap(application.invoice) }
            Image(bitmap = qrBitmap, contentDescription = "Lightning invoice QR code", modifier = Modifier.size(240.dp))
            Text("Statut: $status", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Text(application.invoice, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SecondaryButton(text = "Copier", icon = Icons.Default.ContentCopy, onClick = onCopy, modifier = Modifier.weight(1f))
                PrimaryButton(text = "Wallet", icon = Icons.Default.Wallet, onClick = onOpenWallet, modifier = Modifier.weight(1f))
            }
        }
    }
}

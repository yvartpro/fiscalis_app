package com.giraso.fiscalis.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.giraso.fiscalis.utils.QrCodeGenerator

@Composable
fun QrScreen(paymentRequest: String, onCopy: (String) -> Unit, onClose: ()-> Unit) {
    val clipboardManager = LocalClipboardManager.current

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (paymentRequest.isBlank()) {
            Text("Create an invoice from the cart to generate a QR code.")
        } else {
            val qrBitmap = remember(paymentRequest) { QrCodeGenerator.generateQrBitmap(
                paymentRequest
            ) }
            Image(bitmap = qrBitmap, contentDescription = "Invoice QR code", modifier = Modifier.size(280.dp))

            Text(text = paymentRequest, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(horizontal = 8.dp))

            Button(
                onClick = {
                    clipboardManager.setText(AnnotatedString(paymentRequest))
                    onCopy(paymentRequest)
                    onClose()
                },
            ) {
                Text("Copy Bolt11")
            }
        }
    }
}

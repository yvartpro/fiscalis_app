package com.giraso.fiscalis.presentation.screens.citizen

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.giraso.fiscalis.domain.model.GovernmentDocument
import com.giraso.fiscalis.presentation.CitizenViewModel
import com.giraso.fiscalis.presentation.components.DatePickerInput
import com.giraso.fiscalis.presentation.components.PrimaryButton
import com.giraso.fiscalis.presentation.components.TextInput
import com.giraso.fiscalis.utils.ConversionUtils
import androidx.core.net.toUri

@Composable
fun RequestScreen(
    document: GovernmentDocument,
    viewModel: CitizenViewModel,
    onClose: () -> Unit,
    onSubmitted: (String) -> Unit = {}
) {
    val applicationState by viewModel.applicationState.collectAsState()
    val rate by viewModel.rate.collectAsState()
    val fieldValues = remember(document.code) { mutableStateMapOf<String, String>() }

    val bifAmount = rate?.let { ConversionUtils.satsToBif(document.sats, it) }
    val displayPrice = if (bifAmount != null) "${ConversionUtils.formatBif(bifAmount)} BIF" else "${document.sats} Sats"

    val handleClose = {
        viewModel.resetApplicationState()
        onClose()
    }

    androidx.compose.runtime.LaunchedEffect(applicationState.data) {
        applicationState.data?.let {
            onSubmitted(it.application.uuid)
        }
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(horizontal = 16.dp)) {
        item {
            TextButton(onClick = handleClose) { Text("Retour aux documents") }
            Text(document.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(displayPrice, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        }
        items(document.formFields) { field ->
            val key = fieldKey(field)
            if (field.type.lowercase() == "date") {
                DatePickerInput(
                    value = fieldValues[key].orEmpty(),
                    onValueChange = { fieldValues[key] = it },
                    label = field.label,
                    placeholder = field.placeholder.orEmpty()
                )
            } else {
                TextInput(
                    value = fieldValues[key].orEmpty(),
                    onValueChange = { fieldValues[key] = it },
                    label = field.label,
                    placeholder = field.placeholder.orEmpty(),
                    keyboardType = keyboardTypeFor(field),
                    singleLine = field.type != "textarea",
                )
            }
        }
        item {
            val valid = document.formFields.all { field ->
                val key = fieldKey(field)
                !field.required || fieldValues[key]?.trim().orEmpty().length >= (field.minLength ?: 1)
            }
            PrimaryButton(
                text = "Envoyer la demande",
                icon = Icons.Default.Payments,
                enabled = valid && !applicationState.isLoading,
                loading = applicationState.isLoading,
                modifier = Modifier.fillMaxWidth(),
            ) {
                viewModel.submitApplication(document, fieldValues)
            }
        }

        /* applicationState.data?.takeIf { it.invoice?.paymentRequest?.isNotBlank() == true }?.let { payload ->
            item {
                PaymentScreen(
                    application = payload.application,
                    status = paymentStatus ?: payload.application.status,
                    invoice = payload.invoice?.paymentRequest ?: "",
                    onCopy = { clipboard.setText(AnnotatedString(payload.invoice?.paymentRequest ?: "")) },
                    onOpenWallet = {
                        context.startActivity(Intent(Intent.ACTION_VIEW,
                            "lightning:${payload.invoice?.paymentRequest}".toUri()))
                    },
                )
            }
        } */
    }
}

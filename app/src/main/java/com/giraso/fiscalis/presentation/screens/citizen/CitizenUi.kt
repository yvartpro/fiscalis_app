package com.giraso.fiscalis.presentation.screens.citizen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.giraso.fiscalis.domain.model.DocumentField
import com.giraso.fiscalis.presentation.components.FiscalisLoadingDots
import com.giraso.fiscalis.presentation.components.SecondaryButton

@Composable
fun StatusBadge(status: String) {
    val color = when (status.uppercase()) {
        "PAID", "READY", "DELIVERED" -> MaterialTheme.colorScheme.primary
        "PROCESSING" -> MaterialTheme.colorScheme.tertiary
        "EXPIRED" -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.secondary
    }
    Surface(
        color = color.copy(alpha = 0.15f),
        contentColor = color,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = status.uppercase(),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun LoadingSurface() {
    Box(modifier = Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
        Box(modifier = Modifier.size(72.dp)) {
            FiscalisLoadingDots()
        }
    }
}

@Composable
fun RetrySurface(message: String, onRetry: () -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth().padding(20.dp),
    ) {
        Text(message, color = MaterialTheme.colorScheme.error)
        SecondaryButton(text = "Reessayer", icon = Icons.Default.Refresh, onClick = onRetry)
    }
}

fun fieldKey(field: DocumentField): String = field.key

fun keyboardTypeFor(field: DocumentField): KeyboardType = when (field.type.lowercase()) {
    "number", "numeric", "integer" -> KeyboardType.Number
    "phone" -> KeyboardType.Phone
    else -> KeyboardType.Text
}

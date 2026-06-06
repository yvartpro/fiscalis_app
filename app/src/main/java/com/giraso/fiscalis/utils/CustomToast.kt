package com.giraso.fiscalis.utils

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

enum class ToastType {
  SUCCESS,
  INFO,
  ERROR
}

@Composable
fun CustomToast(
  modifier: Modifier = Modifier,
  message: String,
  type: ToastType,
  visible: Boolean,
) {
  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(),
    exit = fadeOut(),
    modifier = modifier.fillMaxWidth()
  ) {
    val backgroundColor = when (type) {
      ToastType.SUCCESS -> MaterialTheme.colorScheme.primaryContainer
      ToastType.ERROR -> MaterialTheme.colorScheme.errorContainer
      ToastType.INFO -> MaterialTheme.colorScheme.secondaryContainer
    }
    val contentColor = when (type) {
      ToastType.SUCCESS -> MaterialTheme.colorScheme.onPrimaryContainer
      ToastType.ERROR -> MaterialTheme.colorScheme.onErrorContainer
      ToastType.INFO -> MaterialTheme.colorScheme.onSecondaryContainer
    }
    val icon = when (type) {
      ToastType.SUCCESS -> Icons.Default.CheckCircle
      ToastType.ERROR -> Icons.Default.Warning
      ToastType.INFO -> Icons.Default.Info
    }

    Box(
      modifier = Modifier
        .padding(16.dp),
      contentAlignment = Alignment.TopCenter
    ) {
      Row(
        modifier = Modifier
          .clip(RoundedCornerShape(8.dp))
          .background(backgroundColor)
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = contentColor
        )
        Text(
          text = message,
          color = contentColor,
          style = MaterialTheme.typography.bodyMedium
        )
      }
    }
  }
}

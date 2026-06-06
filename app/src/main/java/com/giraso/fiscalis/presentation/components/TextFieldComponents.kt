package com.giraso.fiscalis.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorPainter
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SearchTextField(
  modifier: Modifier = Modifier,
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  onClearSearch: () -> Unit
) {
  OutlinedTextField(
    modifier = modifier,
    value = value,
    onValueChange = onValueChange,
    placeholder = { Text(placeholder) },
    trailingIcon = {
      if (value.isNotEmpty()) {
        IconButton(onClick = { onClearSearch() }) {
          Icon(imageVector = Icons.Default.Search, contentDescription = "")
        }
      } else {
        IconButton(onClick = { }) {
          Icon(imageVector = Icons.Default.Search, contentDescription = "")
        }
      }
    },
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
    shape = RoundedCornerShape(percent = 30),
    singleLine = true
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerInput(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = ""
) {
    var showDialog by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    val focusManager = LocalFocusManager.current

    if (showDialog) {
        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        onValueChange(formatter.format(Date(millis)))
                    }
                    showDialog = false
                }) {
                    Text("Confirmer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Annuler")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    TextInput(
        modifier = modifier
            .onFocusChanged { 
                if (it.isFocused) {
                    showDialog = true
                    focusManager.clearFocus()
                }
            },
        value = value,
        onValueChange = { },
        label = label,
        placeholder = placeholder,
        readOnly = true,
        leading = Icons.Default.CalendarToday
    )
}

@Composable
fun TextInput(
  modifier: Modifier = Modifier,
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  placeholder: String = "",
  leading: Any? = null,
  trailing: Any? = null,
  readOnly: Boolean = false,
  keyboardType: KeyboardType = KeyboardType.Text,
  imeAction: ImeAction = ImeAction.Next,
  onImeAction: (() -> Unit)? = null,
  visualTransformation: VisualTransformation = VisualTransformation.None,
  enabled: Boolean = true,
  isText: Boolean = false,
  isPhone: Boolean = false,
  code: String? = null,
  singleLine: Boolean = true,
) {
  val keyBoardController = LocalSoftwareKeyboardController.current
  OutlinedTextField(
    modifier = modifier.fillMaxWidth(),
    value = value,
    onValueChange = { newValue ->
      if (isPhone) {
        val filtered = newValue.filter { it.isDigit() }
        if (filtered.length <= 9) {
          onValueChange(filtered)
        }
      } else {
        onValueChange(newValue)
      }
    },
    label = { Text(label, fontSize = 12.sp) },
    readOnly = readOnly,
    placeholder = { if (placeholder.isNotEmpty()) Text(placeholder) },
    leadingIcon = {
      when {
        isPhone && code != null -> {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            (leading as? Painter)?.let {
              Icon(
                painter = it,
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(20.dp)
              )
            }
            Text(
              text = code,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        isText && leading is String -> {
          Text(
            text = leading,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
            fontSize = 12.sp
          )
        }

        leading is ImageVector -> {
          Icon(
            imageVector = leading,
            contentDescription = null,
            //tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(24.dp)
          )
        }

        leading is Int -> {
          Icon(
            painter = painterResource(leading),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.size(24.dp)
          )
        }

        else -> {} // no icon
      }
    },
    trailingIcon = {
      trailing?.let {
        Icon(
          painter = trailing as VectorPainter,
          contentDescription = null,
          tint = Color.Unspecified,
          modifier = Modifier.size(24.dp)
        )
      }
    },
    keyboardOptions = KeyboardOptions(
      keyboardType = keyboardType,
      imeAction = imeAction
    ),
    keyboardActions = KeyboardActions(onDone = {
      onImeAction?.invoke()
      keyBoardController?.hide()
    }),
    visualTransformation = visualTransformation,
    shape = RoundedCornerShape(percent = 25),
    singleLine = singleLine,
    enabled = enabled
  )
}

package com.giraso.fiscalis.presentation.screens.citizen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.giraso.fiscalis.presentation.CitizenViewModel
import com.giraso.fiscalis.presentation.components.PrimaryButton
import com.giraso.fiscalis.presentation.components.TextInput
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(viewModel: CitizenViewModel, snackbar: SnackbarHostState) {
    val authState by viewModel.authState.collectAsState()
    var mode by remember { mutableStateOf(AuthMode.Login) }
    var fullname by remember { mutableStateOf("") }
    var nationalId by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(authState.error) {
        authState.error?.let { snackbar.showSnackbar(it) }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Text("Fiscalis", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                Text(
                    "Demandez vos documents administratifs et payez par Lightning.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = mode == AuthMode.Login,
                        onClick = { mode = AuthMode.Login },
                        label = { Text("Connexion") },
                    )
                    FilterChip(
                        selected = mode == AuthMode.Register,
                        onClick = { mode = AuthMode.Register },
                        label = { Text("Inscription") },
                    )
                }
            }
            if (mode == AuthMode.Register) {
                item {
                    TextInput(
                        value = fullname,
                        onValueChange = { fullname = it },
                        label = "Nom complet",
                        leading = Icons.Default.AccountCircle,
                    )
                }
                item {
                    TextInput(
                        value = nationalId,
                        onValueChange = { nationalId = it },
                        label = "CNI",
                        leading = Icons.Default.Badge,
                    )
                }
            }
            item {
                TextInput(
                    value = phone,
                    onValueChange = { phone = it },
                    label = "Telephone",
                    leading = Icons.Default.Phone,
                    keyboardType = KeyboardType.Phone,
                    isPhone = true,
                    code = "+257",
                )
            }
            item {
                TextInput(
                    value = password,
                    onValueChange = { password = it },
                    label = "Mot de passe",
                    leading = Icons.Default.Lock,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardType = KeyboardType.Password,
                )
            }
            item {
                val valid = phone.length >= 8 && password.length >= 4 &&
                    (mode == AuthMode.Login || (fullname.length >= 3 && nationalId.length >= 4))
                PrimaryButton(
                    text = if (mode == AuthMode.Login) "Se connecter" else "Creer le compte",
                    icon = Icons.Default.Login,
                    loading = authState.isLoading,
                    enabled = valid && !authState.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (mode == AuthMode.Login) {
                        viewModel.login(phone, password)
                    } else {
                        viewModel.register(fullname, nationalId, phone, password)
                    }
                    scope.launch { snackbar.currentSnackbarData?.dismiss() }
                }
            }
        }
    }
}

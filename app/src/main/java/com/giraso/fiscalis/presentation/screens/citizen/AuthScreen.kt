package com.giraso.fiscalis.presentation.screens.citizen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.giraso.fiscalis.presentation.CitizenViewModel
import com.giraso.fiscalis.presentation.components.PrimaryButton
import com.giraso.fiscalis.presentation.components.TextInput

@Composable
fun AuthScreen(viewModel: CitizenViewModel, snackbar: SnackbarHostState) {
    val authState by viewModel.authState.collectAsState()
    var mode by remember { mutableStateOf(AuthMode.Login) }
    var fullname by remember { mutableStateOf("") }
    var nationalId by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val isLogin = mode == AuthMode.Login
    val title = if (isLogin) "Bienvenue" else "Creer votre compte"
    val subtitle = if (isLogin) {
        "Connectez-vous pour demander et suivre vos documents administratifs."
    } else {
        "Renseignez vos informations pour acceder aux services Fiscalis."
    }
    val valid = phone.length >= 8 && password.length >= 4 &&
        (isLogin || (fullname.trim().length >= 3 && nationalId.trim().length >= 4))
    val submit = {
        if (valid && !authState.isLoading) {
            if (isLogin) {
                viewModel.login(phone, password)
            } else {
                viewModel.register(fullname, nationalId, phone, password)
            }
            snackbar.currentSnackbarData?.dismiss()
        }
    }

    LaunchedEffect(authState.error) {
        authState.error?.let { snackbar.showSnackbar(it) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                item {
                    AuthHeader(title = title, subtitle = subtitle)
                }
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        shadowElevation = 1.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Text(
                                text = if (isLogin) "Connexion" else "Inscription",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = if (isLogin) "Utilisez votre numero de telephone et votre mot de passe." else "Ces informations serviront a preparer vos demandes.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            if (!isLogin) {
                                TextInput(
                                    value = fullname,
                                    onValueChange = { fullname = it },
                                    label = "Nom complet",
                                    leading = Icons.Default.AccountCircle,
                                )
                                TextInput(
                                    value = nationalId,
                                    onValueChange = { nationalId = it },
                                    label = "CNI",
                                    leading = Icons.Default.Badge,
                                )
                            }

                            TextInput(
                                value = phone,
                                onValueChange = { phone = it },
                                label = "Telephone",
                                leading = Icons.Default.Phone,
                                keyboardType = KeyboardType.Phone,
                                isPhone = true,
                                code = "+257",
                            )
                            TextInput(
                                value = password,
                                onValueChange = { password = it },
                                label = "Mot de passe",
                                leading = Icons.Default.Lock,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done,
                                onImeAction = submit,
                            )

                            PrimaryButton(
                                text = if (isLogin) "Se connecter" else "Creer le compte",
                                icon = if (isLogin) Icons.Default.Login else Icons.Default.PersonAdd,
                                loading = authState.isLoading,
                                enabled = valid && !authState.isLoading,
                                modifier = Modifier.fillMaxWidth(),
                                shapeRadius = 14,
                                onClick = submit,
                            )

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            AuthModeLink(
                                isLogin = isLogin,
                                onToggle = {
                                    mode = if (isLogin) AuthMode.Register else AuthMode.Login
                                    password = ""
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthHeader(title: String, subtitle: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier.size(52.dp),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Badge,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            Column {
                Text("Fiscalis", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(
                    "Services citoyens",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AuthModeLink(isLogin: Boolean, onToggle: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = if (isLogin) "Pas encore inscrit ?" else "Deja inscrit ?",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(onClick = onToggle, modifier = Modifier.height(40.dp)) {
            Text(
                text = if (isLogin) "Creer un compte" else "Se connecter",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

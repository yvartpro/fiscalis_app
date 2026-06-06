package com.giraso.fiscalis.presentation.screens.citizen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.giraso.fiscalis.R
import com.giraso.fiscalis.presentation.CitizenViewModel
import com.giraso.fiscalis.presentation.components.PrimaryButton
import com.giraso.fiscalis.presentation.components.TextInput
import com.giraso.fiscalis.presentation.designsystem.*
import com.giraso.fiscalis.ui.theme.*

@Composable
fun AuthScreen(viewModel: CitizenViewModel, snackbar: SnackbarHostState) {
    val authState by viewModel.authState.collectAsState()
    var mode by remember { mutableStateOf(AuthMode.Login) }
    var fullname by remember { mutableStateOf("") }
    var nationalId by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val isLogin = mode == AuthMode.Login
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo & Brand
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = null,
                    modifier = Modifier.size(50.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Bienvenue sur Fiscalis",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Text(
                text = if (isLogin) "Connectez-vous pour accéder à vos documents" else "Créez votre compte citoyen en quelques instants",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Form
            FiscalisCard(
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (!isLogin) {
                        TextInput(
                            value = fullname,
                            onValueChange = { fullname = it },
                            label = "Nom complet",
                            leading = Icons.Default.Person,
                        )
                        TextInput(
                            value = nationalId,
                            onValueChange = { nationalId = it },
                            label = "CNI (ID National)",
                            leading = Icons.Default.Badge,
                        )
                    }

                    TextInput(
                        value = phone,
                        onValueChange = { phone = it },
                        label = "Numéro de téléphone",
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

                    Spacer(modifier = Modifier.height(8.dp))

                    PrimaryButton(
                        text = if (isLogin) "Se connecter" else "Créer mon compte",
                        icon = if (isLogin) Icons.AutoMirrored.Filled.Login else Icons.Default.PersonAdd,
                        loading = authState.isLoading,
                        enabled = valid && !authState.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = submit,
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Toggle Mode
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isLogin) "Pas encore de compte ?" else "Déjà inscrit ?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = {
                    mode = if (isLogin) AuthMode.Register else AuthMode.Login
                }) {
                    Text(
                        text = if (isLogin) "Inscrivez-vous" else "Connectez-vous",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

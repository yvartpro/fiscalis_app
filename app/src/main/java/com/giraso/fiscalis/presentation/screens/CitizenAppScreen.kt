package com.giraso.fiscalis.presentation.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.giraso.fiscalis.domain.model.CitizenApplication
import com.giraso.fiscalis.domain.model.DocumentField
import com.giraso.fiscalis.domain.model.GovernmentDocument
import com.giraso.fiscalis.presentation.CitizenViewModel
import com.giraso.fiscalis.presentation.components.FiscalisLoadingDots
import com.giraso.fiscalis.presentation.components.PrimaryButton
import com.giraso.fiscalis.presentation.components.SecondaryButton
import com.giraso.fiscalis.presentation.components.TextInput
import com.giraso.fiscalis.utils.QrCodeGenerator
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

private enum class AuthMode { Login, Register }
private enum class CitizenTab { Documents, Applications }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitizenAppScreen(viewModel: CitizenViewModel = koinViewModel()) {
    val isAuthenticated by viewModel.isAuthenticated.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    if (!isAuthenticated) {
        AuthScreen(viewModel, snackbar)
        return
    }

    var tab by remember { mutableStateOf(CitizenTab.Documents) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Fiscalis") },
                actions = {
                    TextButton(onClick = viewModel::logout) {
                        Text("Quitter")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = tab == CitizenTab.Documents,
                    onClick = { tab = CitizenTab.Documents },
                    label = { Text("Documents") },
                    leadingIcon = { Icon(Icons.Default.Article, null, Modifier.size(18.dp)) },
                )
                FilterChip(
                    selected = tab == CitizenTab.Applications,
                    onClick = {
                        tab = CitizenTab.Applications
                        viewModel.loadApplications()
                    },
                    label = { Text("Demandes") },
                    leadingIcon = { Icon(Icons.Default.ReceiptLong, null, Modifier.size(18.dp)) },
                )
            }

            when (tab) {
                CitizenTab.Documents -> DocumentCatalog(viewModel, snackbar)
                CitizenTab.Applications -> ApplicationsDashboard(viewModel)
            }
        }
    }
}

@Composable
private fun AuthScreen(viewModel: CitizenViewModel, snackbar: SnackbarHostState) {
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
                    FilterChip(selected = mode == AuthMode.Login, onClick = { mode = AuthMode.Login }, label = { Text("Connexion") })
                    FilterChip(selected = mode == AuthMode.Register, onClick = { mode = AuthMode.Register }, label = { Text("Inscription") })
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

@Composable
private fun DocumentCatalog(viewModel: CitizenViewModel, snackbar: SnackbarHostState) {
    val documentsState by viewModel.documentsState.collectAsState()
    val applicationState by viewModel.applicationState.collectAsState()
    var selected by remember { mutableStateOf<GovernmentDocument?>(null) }

    LaunchedEffect(Unit) { viewModel.loadDocuments() }
    LaunchedEffect(applicationState.error) {
        applicationState.error?.let { snackbar.showSnackbar(it) }
    }

    selected?.let { document ->
        RequestAndPaymentPanel(
            document = document,
            viewModel = viewModel,
            onClose = { selected = null },
        )
        return
    }

    when {
        documentsState.isLoading -> LoadingSurface()
        documentsState.error != null -> RetrySurface(documentsState.error ?: "Erreur", viewModel::loadDocuments)
        else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(documentsState.data.orEmpty()) { document ->
                DocumentCard(document = document, onClick = { selected = document })
            }
        }
    }
}

@Composable
private fun DocumentCard(document: GovernmentDocument, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.Article, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(document.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    document.description ?: document.memo ?: "${document.formFields.size} champ(s) requis",
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text("${document.priceBif} BIF", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun RequestAndPaymentPanel(document: GovernmentDocument, viewModel: CitizenViewModel, onClose: () -> Unit) {
    val applicationState by viewModel.applicationState.collectAsState()
    val paymentStatus by viewModel.paymentStatus.collectAsState()
    val fieldValues = remember(document.id) { mutableStateMapOf<String, String>() }
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            TextButton(onClick = onClose) { Text("Retour aux documents") }
            Text(document.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("${document.priceBif} BIF", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        }
        items(document.formFields) { field ->
            val key = field.key ?: field.name ?: field.label.lowercase().replace(" ", "_")
            TextInput(
                value = fieldValues[key].orEmpty(),
                onValueChange = { fieldValues[key] = it },
                label = field.label,
                placeholder = field.placeholder.orEmpty(),
                keyboardType = keyboardTypeFor(field),
                singleLine = field.type != "textarea",
            )
        }
        item {
            val valid = document.formFields.all { field ->
                val key = field.key ?: field.name ?: field.label.lowercase().replace(" ", "_")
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

        applicationState.data?.takeIf { it.invoice.isNotBlank() }?.let { app ->
            item {
                PaymentCard(
                    application = app,
                    status = paymentStatus ?: app.status,
                    onCopy = { clipboard.setText(AnnotatedString(app.invoice)) },
                    onOpenWallet = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("lightning:${app.invoice}")))
                    },
                )
            }
        }
    }
}

@Composable
private fun PaymentCard(application: CitizenApplication, status: String, onCopy: () -> Unit, onOpenWallet: () -> Unit) {
    Card(shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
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

@Composable
private fun ApplicationsDashboard(viewModel: CitizenViewModel) {
    val applicationsState by viewModel.applicationsState.collectAsState()
    val context = LocalContext.current

    when {
        applicationsState.isLoading -> LoadingSurface()
        applicationsState.error != null -> RetrySurface(applicationsState.error ?: "Erreur", viewModel::loadApplications)
        applicationsState.data.orEmpty().isEmpty() -> Text("Aucune demande pour le moment.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(applicationsState.data.orEmpty()) { app ->
                ApplicationCard(
                    application = app,
                    onDownload = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(viewModel.downloadUrl(app.id))))
                    },
                )
            }
        }
    }
}

@Composable
private fun ApplicationCard(application: CitizenApplication, onDownload: () -> Unit) {
    Card(shape = RoundedCornerShape(8.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(application.displayName, fontWeight = FontWeight.SemiBold)
                    application.applicationId?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                StatusBadge(application.status)
            }
            if (application.status == "READY") {
                PrimaryButton(text = "Telecharger", icon = Icons.Default.Download, onClick = onDownload, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun StatusBadge(status: String) {
    val color = when (status) {
        "PAID", "READY", "DELIVERED" -> MaterialTheme.colorScheme.primary
        "PROCESSING" -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.secondary
    }
    Surface(color = color.copy(alpha = 0.12f), contentColor = color, shape = RoundedCornerShape(50)) {
        Text(status, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun LoadingSurface() {
    Box(modifier = Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
        Box(modifier = Modifier.size(72.dp)) {
            FiscalisLoadingDots()
        }
    }
}

@Composable
private fun RetrySurface(message: String, onRetry: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(20.dp)) {
        Text(message, color = MaterialTheme.colorScheme.error)
        SecondaryButton(text = "Reessayer", icon = Icons.Default.Refresh, onClick = onRetry)
    }
}

private fun keyboardTypeFor(field: DocumentField): KeyboardType = when (field.type.lowercase()) {
    "number", "numeric", "integer" -> KeyboardType.Number
    "phone" -> KeyboardType.Phone
    "date" -> KeyboardType.Number
    else -> KeyboardType.Text
}

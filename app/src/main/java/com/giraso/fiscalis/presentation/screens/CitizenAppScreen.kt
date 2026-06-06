package com.giraso.fiscalis.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.giraso.fiscalis.presentation.CitizenViewModel
import com.giraso.fiscalis.presentation.screens.citizen.ApplicationsScreen
import com.giraso.fiscalis.presentation.screens.citizen.AuthScreen
import com.giraso.fiscalis.presentation.screens.citizen.CitizenTab
import com.giraso.fiscalis.presentation.screens.citizen.DocumentsScreen
import com.giraso.fiscalis.presentation.screens.citizen.PaymentReceiptScreen
import org.koin.androidx.compose.koinViewModel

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
    var selectedReceiptUuid by remember { mutableStateOf<String?>(null) }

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
                    leadingIcon = { Icon(Icons.Default.Article, null) },
                )
                FilterChip(
                    selected = tab == CitizenTab.Applications,
                    onClick = {
                        tab = CitizenTab.Applications
                        viewModel.loadApplications()
                    },
                    label = { Text("Demandes") },
                    leadingIcon = { Icon(Icons.Default.ReceiptLong, null) },
                )
            }

            when (tab) {
                CitizenTab.Documents -> DocumentsScreen(
                    viewModel = viewModel,
                    snackbar = snackbar,
                    onSubmitted = { uuid ->
                        selectedReceiptUuid = uuid
                        tab = CitizenTab.Receipt
                    }
                )
                CitizenTab.Applications -> ApplicationsScreen(viewModel, onOpenReceipt = { uuid ->
                    selectedReceiptUuid = uuid
                    tab = CitizenTab.Receipt
                })
                CitizenTab.Receipt -> selectedReceiptUuid?.let { uuid ->
                    PaymentReceiptScreen(uuid = uuid, viewModel = viewModel, onClose = {
                        viewModel.resetApplicationState()
                        tab = CitizenTab.Applications
                        selectedReceiptUuid = null
                    })
                }
            }
        }
    }
}

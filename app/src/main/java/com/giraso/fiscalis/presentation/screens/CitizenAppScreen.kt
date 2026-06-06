package com.giraso.fiscalis.presentation.screens

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.giraso.fiscalis.R
import com.giraso.fiscalis.presentation.CitizenViewModel
import com.giraso.fiscalis.presentation.components.SmoothBottomBar
import com.giraso.fiscalis.presentation.components.SmoothBottomBarItem
import com.giraso.fiscalis.presentation.screens.citizen.*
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

    var tab by remember { mutableStateOf(CitizenTab.Dashboard) }
    var selectedReceiptUuid by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            if (tab != CitizenTab.Receipt) {
                CenterAlignedTopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.logo),
                                contentDescription = "Fiscalis Logo",
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "FISCALIS",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                letterSpacing = androidx.compose.ui.unit.TextUnit.Unspecified // To avoid issues with some types
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        },
        bottomBar = {
            if (tab != CitizenTab.Receipt) {
                SmoothBottomBar(
                    items = listOf(
                        SmoothBottomBarItem("Accueil", Icons.Default.Dashboard, CitizenTab.Dashboard.name),
                        SmoothBottomBarItem("Services", Icons.AutoMirrored.Filled.Article, CitizenTab.Documents.name),
                        SmoothBottomBarItem("Demandes", Icons.AutoMirrored.Filled.ReceiptLong, CitizenTab.Applications.name),
                        SmoothBottomBarItem("Profil", Icons.Default.Person, CitizenTab.Profile.name),
                    ),
                    currentRoute = tab.name,
                    onItemClick = { item ->
                        val newTab = CitizenTab.valueOf(item.route)
                        tab = newTab
                        if (newTab == CitizenTab.Applications) viewModel.loadApplications()
                        if (newTab == CitizenTab.Dashboard) {
                            viewModel.loadProfile()
                            viewModel.loadApplications()
                        }
                    }
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            Crossfade(targetState = tab, label = "ScreenTransition") { currentTab ->
                when (newTabToCorrectEnum(currentTab)) {
                    CitizenTab.Dashboard -> DashboardScreen(
                        viewModel = viewModel,
                        onStartRequest = { tab = CitizenTab.Documents },
                        onViewApplications = { tab = CitizenTab.Applications },
                        onOpenReceipt = { uuid ->
                            selectedReceiptUuid = uuid
                            tab = CitizenTab.Receipt
                        }
                    )
                    CitizenTab.Documents -> DocumentsScreen(
                        viewModel = viewModel,
                        snackbar = snackbar,
                        onSubmitted = { uuid ->
                            selectedReceiptUuid = uuid
                            tab = CitizenTab.Receipt
                        }
                    )
                    CitizenTab.Applications -> ApplicationsScreen(
                        viewModel = viewModel, 
                        onOpenReceipt = { uuid ->
                            selectedReceiptUuid = uuid
                            tab = CitizenTab.Receipt
                        }
                    )
                    CitizenTab.Profile -> ProfileScreen(viewModel)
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
}

// Helper to handle the enum properly in Crossfade
private fun newTabToCorrectEnum(tab: CitizenTab): CitizenTab = tab

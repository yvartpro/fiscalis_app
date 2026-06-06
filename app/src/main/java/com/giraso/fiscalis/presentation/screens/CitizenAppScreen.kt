package com.giraso.fiscalis.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.giraso.fiscalis.R
import com.giraso.fiscalis.presentation.CitizenViewModel
import com.giraso.fiscalis.presentation.components.SmoothBottomBar
import com.giraso.fiscalis.presentation.components.SmoothBottomBarItem
import com.giraso.fiscalis.presentation.screens.citizen.ApplicationsScreen
import com.giraso.fiscalis.presentation.screens.citizen.AuthScreen
import com.giraso.fiscalis.presentation.screens.citizen.CitizenTab
import com.giraso.fiscalis.presentation.screens.citizen.DocumentsScreen
import com.giraso.fiscalis.presentation.screens.citizen.PaymentReceiptScreen
import com.giraso.fiscalis.presentation.screens.citizen.ProfileScreen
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
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.logo),
                            contentDescription = "Fiscalis Logo",
                            modifier = Modifier.size(32.dp)
                        )
                        Box(modifier = Modifier.padding(start = 8.dp)) {
                            Text("Fiscalis")
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (tab != CitizenTab.Receipt) {
                SmoothBottomBar(
                    items = listOf(
                        SmoothBottomBarItem("Documents", Icons.AutoMirrored.Filled.Article, CitizenTab.Documents.name),
                        SmoothBottomBarItem("Demandes", Icons.AutoMirrored.Filled.ReceiptLong, CitizenTab.Applications.name),
                        SmoothBottomBarItem("Profile", Icons.Default.Person, CitizenTab.Profile.name),
                    ),
                    currentRoute = tab.name,
                    onItemClick = { item ->
                        val newTab = CitizenTab.valueOf(item.route)
                        tab = newTab
                        if (newTab == CitizenTab.Applications) viewModel.loadApplications()
                    }
                )
            }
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

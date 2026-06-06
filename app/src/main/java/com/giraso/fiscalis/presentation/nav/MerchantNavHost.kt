package com.giraso.fiscalis.presentation.nav

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import android.app.Activity
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.giraso.fiscalis.presentation.nav.Routes
import com.giraso.fiscalis.presentation.components.SmoothBottomBar
import com.giraso.fiscalis.presentation.components.SmoothBottomBarItem
import com.giraso.fiscalis.presentation.screens.QrScreen
import com.giraso.fiscalis.utils.ToastType
import com.giraso.fiscalis.utils.ToastViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MerchantNavHost(
    toastViewModel: ToastViewModel,
) {
    val navController = rememberNavController()
    
    val context = LocalContext.current
    var backPressedTime by remember { mutableLongStateOf(0L) }
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route ?: Routes.Products.route

    BackHandler(enabled = currentRoute == Routes.Products.route) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - backPressedTime < 2000) {
            (context as? Activity)?.finish()
        } else {
            backPressedTime = currentTime
            Toast.makeText(context, "Press back again to exit", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
            title = {
                    if (currentRoute == Routes.Products.route) {
                        // Pulsing alpha for the lightning bolt when polling
                        val infiniteTransition = rememberInfiniteTransition(label = "pollPulse")
                        val pulseAlpha by infiniteTransition.animateFloat(
                            initialValue = 1f,
                            targetValue = 0.2f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 800),
                                repeatMode = RepeatMode.Reverse,
                            ),
                            label = "pulseAlpha",
                        )
                    } else {
                        Text(
                            text = when (currentRoute) {
                                Routes.Cart.route -> "Cart"
                                Routes.History.route -> "History"
                                Routes.Qr.route -> "Invoice QR"
                                Routes.Converter.route -> "Converter"
                                else -> "Products"
                            }
                        )
                    }
                },
                navigationIcon = {
                    if (currentRoute == Routes.Cart.route || currentRoute == Routes.Qr.route) {
                        IconButton(onClick = { 
                            navController.popBackStack(Routes.Products.route, inclusive = false)
                        }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = { }
            )
        },
        bottomBar = {
            val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
            if (currentRoute == Routes.Products.route || currentRoute == Routes.History.route || currentRoute == Routes.Converter.route) {
                val bottomBarItems = listOf(
                    SmoothBottomBarItem("Products", Icons.Default.Home, Routes.Products.route),
                    SmoothBottomBarItem("Converter", Icons.Default.CurrencyExchange, Routes.Converter.route),
                    SmoothBottomBarItem("History", Icons.Default.History, Routes.History.route)
                )
                SmoothBottomBar(
                    items = bottomBarItems,
                    currentRoute = currentRoute,
                    onItemClick = { item ->
                        navController.navigate(item.route) {
                            popUpTo(Routes.Products.route) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        },
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Routes.Products.route,
            modifier = Modifier.padding(paddingValues),
        ) {
            composable(Routes.Qr.route) { backStackEntry ->
                val paymentRequest = backStackEntry.arguments?.getString("paymentRequest").orEmpty()
                QrScreen(
                    paymentRequest = paymentRequest,
                    onCopy = { copiedText ->
                        toastViewModel.showToast("Invoice copied to clipboard", ToastType.INFO)
                        copiedText
                    },
                    onClose = { navController.popBackStack(Routes.Products.route, inclusive = false) }
                )
            }
        }
    }
}

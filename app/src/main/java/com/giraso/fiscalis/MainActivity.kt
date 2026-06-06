package com.giraso.fiscalis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.giraso.fiscalis.presentation.screens.CitizenAppScreen
import com.giraso.fiscalis.ui.theme.FiscalisTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FiscalisTheme {
                CitizenAppScreen()
            }
        }
    }
}

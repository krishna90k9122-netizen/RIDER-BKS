package com.example.riderbks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.riderbks.data.RiderViewModel
import com.example.riderbks.notifications.RiderNotificationManager
import com.example.riderbks.ui.navigation.RiderNavGraph
import com.example.riderbks.ui.theme.RIDERBKSTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        RiderNotificationManager.ensureChannels(this)

        setContent {
            val riderViewModel: RiderViewModel = viewModel()
            val state by riderViewModel.uiState.collectAsState()

            RIDERBKSTheme(darkTheme = state.darkModeEnabled) {
                RiderNavGraph(viewModel = riderViewModel)
            }
        }
    }
}

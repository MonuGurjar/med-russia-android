package com.medrussia.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.medrussia.app.ui.MedRussiaApp
import com.medrussia.app.ui.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.medrussia.app.data.remote.platform.TokenManager.getInstance(applicationContext)
        enableEdgeToEdge()

        val deepLinkData = intent?.data?.toString()
        if (!deepLinkData.isNullOrBlank()) {
            authViewModel.handleDeepLink(deepLinkData) {}
        }

        setContent {
            MedRussiaApp(authViewModel = authViewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val deepLinkData = intent.data?.toString()
        if (!deepLinkData.isNullOrBlank()) {
            authViewModel.handleDeepLink(deepLinkData) {}
        }
    }
}

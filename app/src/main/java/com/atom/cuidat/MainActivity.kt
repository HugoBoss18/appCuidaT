package com.atom.cuidat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.atom.cuidat.navigation.NavManager
import com.atom.cuidat.ui.theme.CuidaTTheme
import com.atom.cuidat.viewModel.StartViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val startViewModel: StartViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // TODO: reemplazar por el icono/logo final de cuida+ en el tema de la splash.
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Mantiene la splash mientras se revisa DataStore
        splashScreen.setKeepOnScreenCondition {
            startViewModel.uiState.value.isLoading
        }

        enableEdgeToEdge()
        setContent {
            val startState by startViewModel.uiState.collectAsState()

            CuidaTTheme {
                if (!startState.isLoading) {
                    NavManager(startDestination = startState.startDestination)
                }
            }
        }
    }
}

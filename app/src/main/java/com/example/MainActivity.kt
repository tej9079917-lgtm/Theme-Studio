package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.ui.UniversalThemeStudioApp
import com.example.ui.theme.UniversalThemeStudioTheme
import com.example.viewmodel.AiStudioViewModel
import com.example.viewmodel.StudioViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Step 1: Configure Firebase App Check with launch intent before any UI or ViewModels.
        configureAppCheck(this, intent)

        // Step 2: Enable full edge-to-edge drawing with Material 3 insets.
        enableEdgeToEdge()

        setContent {
            val studioViewModel: StudioViewModel = viewModel()
            val aiStudioViewModel: AiStudioViewModel = viewModel()
            val uiState by studioViewModel.uiState.collectAsStateWithLifecycle()

            UniversalThemeStudioTheme(
                prefs = uiState.preferences,
                activeTheme = uiState.activeTheme
            ) {
                UniversalThemeStudioApp(
                    studioViewModel = studioViewModel,
                    aiStudioViewModel = aiStudioViewModel
                )
            }
        }
    }
}

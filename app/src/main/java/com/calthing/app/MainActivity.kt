package com.calthing.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalView
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calthing.app.theme.CalthingTheme
import com.calthing.app.ui.CalculatorScreen
import com.calthing.app.ui.CalculatorViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: CalculatorViewModel by viewModels { CalculatorViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val view = LocalView.current

            if (!view.isInEditMode) {
                SideEffect {
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = !uiState.isDarkMode
                    controller.isAppearanceLightNavigationBars = !uiState.isDarkMode
                }
            }

            CalthingTheme(darkTheme = uiState.isDarkMode) {
                CalculatorScreen(
                    uiState = uiState,
                    events = viewModel.events,
                    onAction = viewModel::onAction,
                    onToggleTheme = viewModel::toggleTheme,
                    onOpenHistory = { viewModel.setHistorySheetOpen(true) },
                    onDismissHistory = { viewModel.setHistorySheetOpen(false) },
                    onClearHistory = viewModel::clearHistory,
                    onUndoClearHistory = viewModel::undoClearHistory
                )
            }
        }
    }
}

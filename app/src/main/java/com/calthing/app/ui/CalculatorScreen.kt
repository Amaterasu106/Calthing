package com.calthing.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.calthing.app.R
import com.calthing.app.domain.CalculatorAction
import com.calthing.app.theme.CalthingTheme
import com.calthing.app.theme.NothingRed
import com.calthing.app.ui.components.BrandHeader
import com.calthing.app.ui.components.CalculatorDisplay
import com.calthing.app.ui.components.CalculatorKeypad
import com.calthing.app.ui.components.DotGridBackground
import com.calthing.app.ui.components.HistoryBottomSheet
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

@Composable
fun CalculatorScreen(
    uiState: CalculatorUiState,
    events: SharedFlow<CalculatorUiEvent>,
    onAction: (CalculatorAction) -> Unit,
    onToggleTheme: () -> Unit,
    onOpenHistory: () -> Unit,
    onDismissHistory: () -> Unit,
    onClearHistory: () -> Unit,
    onUndoClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalthingTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(events) {
        events.collect { event ->
            when (event) {
                CalculatorUiEvent.ShowHistoryClearedUndo -> {
                    val result = snackbarHostState.showSnackbar(
                        message = context.getString(R.string.history_cleared),
                        actionLabel = context.getString(R.string.undo),
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        onUndoClearHistory()
                    }
                }
            }
        }
    }

    val onCopied: () -> Unit = {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = context.getString(R.string.copied_to_clipboard),
                duration = SnackbarDuration.Short
            )
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = colors.operatorBackground,
                    contentColor = colors.operatorContent,
                    actionColor = NothingRed,
                    shape = RoundedCornerShape(16.dp)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .padding(innerPadding)
        ) {
            DotGridBackground(
                dotColor = colors.dotGrid,
                modifier = Modifier.fillMaxSize()
            )

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                val containerWidth = maxWidth
                val containerHeight = maxHeight
                val isWideOrLandscape = containerWidth >= 600.dp || containerWidth > containerHeight
                val isCompactHeight = containerHeight < 660.dp
                val isCompactLandscape = containerHeight < 520.dp

                if (isWideOrLandscape) {
                    // Adaptive two-pane layout for foldables, tablets, and landscape phones
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 960.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(0.46f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            BrandHeader(
                                isDarkMode = uiState.isDarkMode,
                                hasHistory = uiState.history.isNotEmpty(),
                                onHistoryClick = onOpenHistory,
                                onToggleTheme = onToggleTheme
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            CalculatorDisplay(
                                state = uiState.calculator,
                                onCopiedToClipboard = onCopied,
                                compact = isCompactLandscape,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        CalculatorKeypad(
                            activeOperator = uiState.calculator.activeOperator,
                            onAction = onAction,
                            rowSpacing = if (isCompactLandscape) 8.dp else 10.dp,
                            columnSpacing = 10.dp,
                            compact = isCompactLandscape,
                            modifier = Modifier
                                .weight(0.54f)
                                .fillMaxHeight()
                        )
                    }
                } else {
                    // Ergonomic portrait layout for small & large phones
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 480.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        BrandHeader(
                            isDarkMode = uiState.isDarkMode,
                            hasHistory = uiState.history.isNotEmpty(),
                            onHistoryClick = onOpenHistory,
                            onToggleTheme = onToggleTheme
                        )

                        Spacer(modifier = Modifier.height(if (isCompactHeight) 8.dp else 12.dp))

                        CalculatorDisplay(
                            state = uiState.calculator,
                            onCopiedToClipboard = onCopied,
                            compact = isCompactHeight,
                            modifier = Modifier.weight(if (isCompactHeight) 0.31f else 0.34f)
                        )

                        Spacer(modifier = Modifier.height(if (isCompactHeight) 12.dp else 16.dp))

                        CalculatorKeypad(
                            activeOperator = uiState.calculator.activeOperator,
                            onAction = onAction,
                            rowSpacing = if (isCompactHeight) 8.dp else 12.dp,
                            columnSpacing = if (isCompactHeight) 8.dp else 12.dp,
                            compact = isCompactHeight,
                            modifier = Modifier.weight(if (isCompactHeight) 0.69f else 0.66f)
                        )
                    }
                }
            }

            if (uiState.isHistorySheetOpen) {
                HistoryBottomSheet(
                    records = uiState.history,
                    onSelectRecord = { record ->
                        onAction(
                            CalculatorAction.RestoreFromHistory(
                                expression = record.expression,
                                result = record.result
                            )
                        )
                    },
                    onClearHistory = onClearHistory,
                    onDismiss = onDismissHistory
                )
            }
        }
    }
}

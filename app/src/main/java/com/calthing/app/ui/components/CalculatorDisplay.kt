package com.calthing.app.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calthing.app.R
import com.calthing.app.domain.CalculatorState
import com.calthing.app.theme.CalthingTheme
import com.calthing.app.theme.DotoFontFamily
import com.calthing.app.theme.NothingRed

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CalculatorDisplay(
    state: CalculatorState,
    onCopiedToClipboard: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val colors = CalthingTheme.colors
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    val dotColor by animateColorAsState(
        targetValue = when {
            state.isError -> NothingRed
            state.activeOperator != null -> NothingRed
            else -> colors.statusReadyDot
        },
        label = "statusDotColor"
    )

    val displayColor by animateColorAsState(
        targetValue = if (state.isError) NothingRed else colors.textPrimary,
        label = "displayTextColor"
    )

    val expressionScrollState = rememberScrollState()
    LaunchedEffect(state.expressionPreview) {
        expressionScrollState.scrollTo(expressionScrollState.maxValue)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(colors.card)
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
                onLongClick = {
                    if (!state.isError) {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        if (clipboard != null) {
                            clipboard.setPrimaryClip(ClipData.newPlainText("Calthing Result", state.displayValue))
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onCopiedToClipboard()
                        }
                    }
                }
            )
            .padding(
                horizontal = 20.dp,
                vertical = if (compact) 14.dp else 20.dp
            ),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top status row: active operator indicator dot + status + DOT//MATRIX micro-label
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = state.statusLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = when {
                        state.isError -> NothingRed
                        state.activeOperator != null -> colors.textPrimary
                        else -> colors.textSecondary
                    }
                )
            }

            Text(
                text = stringResource(R.string.micro_label),
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary
            )
        }

        Spacer(modifier = Modifier.height(if (compact) 8.dp else 14.dp))

        // Right-aligned live expression preview + auto-scaling dot-matrix result
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact) 24.dp else 28.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (state.expressionPreview.isNotEmpty()) {
                    Text(
                        text = state.expressionPreview,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = if (compact) 16.sp else 18.sp
                        ),
                        color = colors.textSecondary,
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.End,
                        modifier = Modifier.horizontalScroll(expressionScrollState)
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (compact) 4.dp else 8.dp))

            AutoScalingResultText(
                text = state.displayValue,
                color = displayColor,
                maxFontSize = if (compact) 52.sp else 68.sp,
                minFontSize = 20.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        liveRegion = LiveRegionMode.Polite
                        contentDescription = "Result ${state.displayValue}"
                    }
            )
        }
    }
}

@Composable
private fun AutoScalingResultText(
    text: String,
    color: androidx.compose.ui.graphics.Color,
    maxFontSize: TextUnit,
    minFontSize: TextUnit,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val baseStyle = MaterialTheme.typography.displayLarge.copy(
        fontFamily = DotoFontFamily,
        fontWeight = FontWeight.Black
    )

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.CenterEnd
    ) {
        val availableWidthPx = with(density) { maxWidth.toPx() }

        val fittedFontSize = remember(text, availableWidthPx, maxFontSize, minFontSize) {
            if (availableWidthPx <= 1f) {
                maxFontSize
            } else {
                var candidate = maxFontSize.value
                val minVal = minFontSize.value
                while (candidate > minVal) {
                    val measured = textMeasurer.measure(
                        text = text,
                        style = baseStyle.copy(
                            fontSize = candidate.sp,
                            lineHeight = (candidate * 1.06f).sp
                        ),
                        maxLines = 1,
                        softWrap = false
                    )
                    if (measured.size.width <= availableWidthPx * 0.98f) {
                        break
                    }
                    candidate -= 2f
                }
                candidate.coerceAtLeast(minVal).sp
            }
        }

        Text(
            text = text,
            style = baseStyle.copy(
                fontSize = fittedFontSize,
                lineHeight = (fittedFontSize.value * 1.06f).sp
            ),
            color = color,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

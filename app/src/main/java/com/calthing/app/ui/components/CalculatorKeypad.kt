package com.calthing.app.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calthing.app.R
import com.calthing.app.domain.CalcOperator
import com.calthing.app.domain.CalculatorAction
import com.calthing.app.theme.CalthingTheme
import com.calthing.app.theme.DotoFontFamily
import com.calthing.app.theme.NothingRed
import com.calthing.app.ui.shapes.EightLobeBadgeShape
import com.calthing.app.ui.shapes.FourLobeCloverShape
import kotlin.math.roundToInt

@Composable
fun CalculatorKeypad(
    activeOperator: CalcOperator?,
    onAction: (CalculatorAction) -> Unit,
    modifier: Modifier = Modifier,
    rowSpacing: Dp = 10.dp,
    columnSpacing: Dp = 10.dp,
    compact: Boolean = false
) {
    val labelSize = if (compact) 24.sp else 28.sp
    val operatorSize = if (compact) 28.sp else 32.sp

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(rowSpacing)
    ) {
        // Row 1: AC, Backspace, %, ÷
        KeypadRow(columnSpacing = columnSpacing, modifier = Modifier.weight(1f)) {
            FunctionKey(
                label = "AC",
                contentDesc = stringResource(R.string.cd_all_clear),
                fontSize = if (compact) 20.sp else 22.sp,
                isStrongHaptic = true,
                onClick = { onAction(CalculatorAction.AllClear) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            FunctionIconKey(
                contentDesc = stringResource(R.string.cd_backspace),
                onClick = { onAction(CalculatorAction.Backspace) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            FunctionKey(
                label = "%",
                contentDesc = stringResource(R.string.cd_percent),
                fontSize = labelSize,
                isStrongHaptic = false,
                onClick = { onAction(CalculatorAction.Percent) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            OperatorKey(
                operator = CalcOperator.DIVIDE,
                isSelected = activeOperator == CalcOperator.DIVIDE,
                fontSize = operatorSize,
                onClick = { onAction(CalculatorAction.Operator(CalcOperator.DIVIDE)) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        // Row 2: 7, 8, 9, ×
        KeypadRow(columnSpacing = columnSpacing, modifier = Modifier.weight(1f)) {
            DigitKey(7, labelSize, onAction, Modifier.weight(1f).fillMaxHeight())
            DigitKey(8, labelSize, onAction, Modifier.weight(1f).fillMaxHeight())
            DigitKey(9, labelSize, onAction, Modifier.weight(1f).fillMaxHeight())
            OperatorKey(
                operator = CalcOperator.MULTIPLY,
                isSelected = activeOperator == CalcOperator.MULTIPLY,
                fontSize = operatorSize,
                onClick = { onAction(CalculatorAction.Operator(CalcOperator.MULTIPLY)) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        // Row 3: 4, 5, 6, −
        KeypadRow(columnSpacing = columnSpacing, modifier = Modifier.weight(1f)) {
            DigitKey(4, labelSize, onAction, Modifier.weight(1f).fillMaxHeight())
            DigitKey(5, labelSize, onAction, Modifier.weight(1f).fillMaxHeight())
            DigitKey(6, labelSize, onAction, Modifier.weight(1f).fillMaxHeight())
            OperatorKey(
                operator = CalcOperator.SUBTRACT,
                isSelected = activeOperator == CalcOperator.SUBTRACT,
                fontSize = operatorSize,
                onClick = { onAction(CalculatorAction.Operator(CalcOperator.SUBTRACT)) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        // Row 4: 1, 2, 3, +
        KeypadRow(columnSpacing = columnSpacing, modifier = Modifier.weight(1f)) {
            DigitKey(1, labelSize, onAction, Modifier.weight(1f).fillMaxHeight())
            DigitKey(2, labelSize, onAction, Modifier.weight(1f).fillMaxHeight())
            DigitKey(3, labelSize, onAction, Modifier.weight(1f).fillMaxHeight())
            OperatorKey(
                operator = CalcOperator.ADD,
                isSelected = activeOperator == CalcOperator.ADD,
                fontSize = operatorSize,
                onClick = { onAction(CalculatorAction.Operator(CalcOperator.ADD)) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        // Row 5: ±, 0, ., =
        KeypadRow(columnSpacing = columnSpacing, modifier = Modifier.weight(1f)) {
            FunctionKey(
                label = "±",
                contentDesc = stringResource(R.string.cd_plus_minus),
                fontSize = labelSize,
                isStrongHaptic = false,
                onClick = { onAction(CalculatorAction.Negate) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            DigitKey(0, labelSize, onAction, Modifier.weight(1f).fillMaxHeight())
            NumberKey(
                label = ".",
                contentDesc = stringResource(R.string.cd_decimal),
                fontSize = labelSize,
                onClick = { onAction(CalculatorAction.Decimal) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            EqualsKey(
                fontSize = operatorSize,
                onClick = { onAction(CalculatorAction.Equals) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }
    }
}

@Composable
private fun KeypadRow(
    columnSpacing: Dp,
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(columnSpacing),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
private fun DigitKey(
    digit: Int,
    fontSize: TextUnit,
    onAction: (CalculatorAction) -> Unit,
    modifier: Modifier = Modifier
) {
    NumberKey(
        label = digit.toString(),
        contentDesc = digit.toString(),
        fontSize = fontSize,
        onClick = { onAction(CalculatorAction.Digit(digit)) },
        modifier = modifier
    )
}

/**
 * 1. Numbers (0–9, .): Uniform soft squircle (26% corner radius) that springs toward a fuller circle on press.
 */
@Composable
private fun NumberKey(
    label: String,
    contentDesc: String,
    fontSize: TextUnit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalthingTheme.colors
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val cornerPercent by animateFloatAsState(
        targetValue = if (isPressed) 48f else 26f,
        animationSpec = spring(
            dampingRatio = 0.55f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "numberCorner"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = 0.55f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "numberScale"
    )

    val safePercent = cornerPercent.roundToInt().coerceIn(10, 50)
    val shape = RoundedCornerShape(percent = safePercent)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .graphicsLayer {
                val safeScale = scale.coerceAtLeast(0.5f)
                scaleX = safeScale
                scaleY = safeScale
            }
            .clip(shape)
            .background(colors.numberKey, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button
            ) {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                onClick()
            }
            .semantics { contentDescription = contentDesc }
    ) {
        Text(
            text = label,
            fontFamily = DotoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = fontSize,
            color = colors.textPrimary
        )
    }
}

/**
 * 2. Functions (AC, %, ±): Uniform stadium/pill shape (9999dp radius) that tightens slightly on press.
 */
@Composable
private fun FunctionKey(
    label: String,
    contentDesc: String,
    fontSize: TextUnit,
    isStrongHaptic: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalthingTheme.colors
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1f,
        animationSpec = spring(
            dampingRatio = 0.55f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "functionScale"
    )
    val shape = RoundedCornerShape(9999.dp)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .graphicsLayer {
                val safeScale = scale.coerceAtLeast(0.5f)
                scaleX = safeScale
                scaleY = safeScale
            }
            .clip(shape)
            .background(colors.functionKey, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button
            ) {
                val hapticType = if (isStrongHaptic) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        HapticFeedbackConstants.CONFIRM
                    } else {
                        HapticFeedbackConstants.VIRTUAL_KEY
                    }
                } else {
                    HapticFeedbackConstants.CLOCK_TICK
                }
                view.performHapticFeedback(hapticType)
                onClick()
            }
            .semantics { contentDescription = contentDesc }
    ) {
        Text(
            text = label,
            fontFamily = DotoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = fontSize,
            color = colors.textPrimary
        )
    }
}

@Composable
private fun FunctionIconKey(
    contentDesc: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalthingTheme.colors
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1f,
        animationSpec = spring(
            dampingRatio = 0.55f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "functionIconScale"
    )
    val shape = RoundedCornerShape(9999.dp)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .graphicsLayer {
                val safeScale = scale.coerceAtLeast(0.5f)
                scaleX = safeScale
                scaleY = safeScale
            }
            .clip(shape)
            .background(colors.functionKey, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button
            ) {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                onClick()
            }
            .semantics { contentDescription = contentDesc }
    ) {
        Icon(
            imageVector = CalthingIcons.Backspace,
            contentDescription = null,
            tint = colors.textPrimary,
            modifier = Modifier.size(26.dp)
        )
    }
}

/**
 * 3. Operators (÷, ×, −, +): Uniform 4-lobe clover/cookie custom Compose Shape in inverted monochrome,
 * with a subtle scale-down + 6° rotation spring on press.
 */
@Composable
private fun OperatorKey(
    operator: CalcOperator,
    isSelected: Boolean,
    fontSize: TextUnit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalthingTheme.colors
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.90f
            isSelected -> 0.96f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = 0.5f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "operatorScale"
    )
    val rotation by animateFloatAsState(
        targetValue = if (isPressed) 6f else 0f,
        animationSpec = spring(
            dampingRatio = 0.5f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "operatorRotation"
    )

    val shape = remember { FourLobeCloverShape() }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .graphicsLayer {
                val safeScale = scale.coerceAtLeast(0.5f)
                scaleX = safeScale
                scaleY = safeScale
                rotationZ = rotation
            }
            .clip(shape)
            .background(colors.operatorBackground, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button
            ) {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                onClick()
            }
            .semantics { contentDescription = operator.accessibilityLabel }
    ) {
        Text(
            text = operator.symbol,
            fontFamily = DotoFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = fontSize,
            color = colors.operatorContent
        )
    }
}

/**
 * 4. Equals (=): Custom 8-lobe scalloped badge Shape in solid Nothing Red #D71921
 * with subtle red drop shadow and -8° spring rotation on press.
 */
@Composable
private fun EqualsKey(
    fontSize: TextUnit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalthingTheme.colors
    val view = LocalView.current
    val equalsCd = stringResource(R.string.cd_equals)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1f,
        animationSpec = spring(
            dampingRatio = 0.5f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "equalsScale"
    )
    val rotation by animateFloatAsState(
        targetValue = if (isPressed) -8f else 0f,
        animationSpec = spring(
            dampingRatio = 0.5f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "equalsRotation"
    )

    val shape = remember { EightLobeBadgeShape() }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .graphicsLayer {
                val safeScale = scale.coerceAtLeast(0.5f)
                scaleX = safeScale
                scaleY = safeScale
                rotationZ = rotation
            }
            .drawBehind {
                val glowRadius = (size.minDimension / 2f) * 1.18f
                if (glowRadius > 0f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                NothingRed.copy(alpha = 0.40f),
                                NothingRed.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = glowRadius
                        ),
                        radius = glowRadius,
                        center = center
                    )
                }
            }
            .clip(shape)
            .background(colors.equalsBackground, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button
            ) {
                val hapticType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    HapticFeedbackConstants.CONFIRM
                } else {
                    HapticFeedbackConstants.VIRTUAL_KEY
                }
                view.performHapticFeedback(hapticType)
                onClick()
            }
            .semantics { contentDescription = equalsCd }
    ) {
        Text(
            text = "=",
            fontFamily = DotoFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = fontSize,
            color = colors.equalsContent
        )
    }
}

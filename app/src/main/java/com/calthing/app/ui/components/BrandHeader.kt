package com.calthing.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.calthing.app.R
import com.calthing.app.theme.CalthingTheme
import com.calthing.app.theme.NothingRed

@Composable
fun BrandHeader(
    isDarkMode: Boolean,
    hasHistory: Boolean,
    onHistoryClick: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalthingTheme.colors
    val haptics = LocalHapticFeedback.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Red indicator dot + CALC(1)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.semantics(mergeDescendants = true) {}
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(NothingRed)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.brand_header),
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary
            )
        }

        // Right: History button (with red badge) + Sun/Moon pill toggle
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val historyCd = stringResource(R.string.cd_toggle_history)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = historyCd
                    ) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onHistoryClick()
                    }
                    .semantics { contentDescription = historyCd }
            ) {
                Icon(
                    imageVector = CalthingIcons.HistoryClock,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
                if (hasHistory) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 10.dp, end = 10.dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(NothingRed)
                    )
                }
            }

            ThemePillSwitch(
                isDarkMode = isDarkMode,
                onToggle = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleTheme()
                }
            )
        }
    }
}

@Composable
private fun ThemePillSwitch(
    isDarkMode: Boolean,
    onToggle: () -> Unit
) {
    val colors = CalthingTheme.colors
    val toggleCd = stringResource(R.string.cd_toggle_theme)
    val thumbOffset by animateDpAsState(
        targetValue = if (isDarkMode) 34.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "themeThumbOffset"
    )
    val sunTint by animateColorAsState(
        targetValue = if (!isDarkMode) colors.operatorContent else colors.textSecondary,
        label = "sunTint"
    )
    val moonTint by animateColorAsState(
        targetValue = if (isDarkMode) colors.operatorContent else colors.textSecondary,
        label = "moonTint"
    )

    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = Modifier
            .sizeIn(minWidth = 78.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(9999.dp))
            .background(colors.surface)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Switch
            ) { onToggle() }
            .padding(horizontal = 5.dp)
            .semantics { contentDescription = toggleCd }
    ) {
        // Active pill thumb
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(34.dp)
                .clip(CircleShape)
                .background(colors.operatorBackground)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.width(68.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = CalthingIcons.Sun,
                    contentDescription = null,
                    tint = sunTint,
                    modifier = Modifier.size(16.dp)
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = CalthingIcons.Moon,
                    contentDescription = null,
                    tint = moonTint,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

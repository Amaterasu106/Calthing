package com.calthing.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun DotGridBackground(
    dotColor: Color,
    modifier: Modifier = Modifier,
    spacing: Dp = 18.dp,
    dotRadius: Dp = 1.1.dp
) {
    Canvas(modifier = modifier) {
        val stepPx = spacing.toPx()
        val radiusPx = dotRadius.toPx()
        if (stepPx <= 0f) return@Canvas

        val startX = (size.width % stepPx) / 2f
        val startY = (size.height % stepPx) / 2f

        var y = startY
        while (y < size.height) {
            var x = startX
            while (x < size.width) {
                drawCircle(
                    color = dotColor,
                    radius = radiusPx,
                    center = Offset(x, y)
                )
                x += stepPx
            }
            y += stepPx
        }
    }
}

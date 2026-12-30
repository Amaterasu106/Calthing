package com.calthing.app.ui.shapes

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Material 3 Expressive 4-lobe clover/cookie shape for operator buttons.
 * Lobes peak at 45°, 135°, 225°, 315° with gentle rounded necks at 0°, 90°, 180°, 270°.
 */
class FourLobeCloverShape(
    private val lobeDepth: Float = 0.13f
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = buildScallopedPath(
            size = size,
            lobes = 4,
            amplitude = lobeDepth,
            phaseOffset = (PI / 4.0).toFloat()
        )
        return Outline.Generic(path)
    }
}

/**
 * Material 3 Expressive 8-lobe scalloped badge shape for the Equals button.
 */
class EightLobeBadgeShape(
    private val scallopDepth: Float = 0.085f
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = buildScallopedPath(
            size = size,
            lobes = 8,
            amplitude = scallopDepth,
            phaseOffset = 0f
        )
        return Outline.Generic(path)
    }
}

private fun buildScallopedPath(
    size: Size,
    lobes: Int,
    amplitude: Float,
    phaseOffset: Float
): Path {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val maxRadius = min(size.width, size.height) / 2f
    val baseRadius = maxRadius * (1f - amplitude)
    val steps = lobes * 24

    val path = Path()
    for (i in 0 until steps) {
        val angle = (2.0 * PI * i / steps).toFloat()
        val r = baseRadius + maxRadius * amplitude * cos(lobes * (angle - phaseOffset))
        val x = cx + r * cos(angle)
        val y = cy + r * sin(angle)
        if (i == 0) {
            path.moveTo(x, y)
        } else {
            path.lineTo(x, y)
        }
    }
    path.close()
    return path
}

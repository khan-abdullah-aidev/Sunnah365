package com.sunnah365.learn.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.sunnah365.learn.ui.theme.Dawn

/** The slow "breathe" motif from the design mockup — concentric rings around a
 * soft core, used for the welcome moment and the day-complete celebration.
 * A single continuous scale/opacity pulse stands in for a progress bar or
 * badge: something is alive here, not something being measured. */
@Composable
fun BreathingGlow(
    modifier: Modifier = Modifier,
    ringColor: Color = Dawn.glowRing,
    coreColor: Color = Dawn.glowRing,
    size: androidx.compose.ui.unit.Dp = 118.dp,
) {
    val transition = rememberInfiniteTransition(label = "breathe")
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2500, easing = androidx.compose.animation.core.FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "scale",
    )

    androidx.compose.foundation.Canvas(
        modifier = modifier
            .size(size)
            .scale(scale),
    ) {
        val strokeWidth = 1.5.dp.toPx()
        drawCircle(
            color = ringColor.copy(alpha = 0.5f),
            radius = this.size.minDimension / 2f,
            style = Stroke(width = strokeWidth),
        )
        drawCircle(
            color = ringColor.copy(alpha = 0.75f),
            radius = this.size.minDimension / 2f * 0.56f,
            style = Stroke(width = strokeWidth),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(coreColor, coreColor.copy(alpha = 0f)),
            ),
            radius = this.size.minDimension / 2f * 0.2f,
        )
    }
}

/** The larger radial glow used behind the "day complete" celebration text. */
@Composable
fun CelebrationGlow(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "breatheSlow")
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "scale",
    )
    Box(
        modifier = modifier
            .size(100.dp)
            .scale(scale)
            .background(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0f to Dawn.glowRing,
                        0.7f to Dawn.glowRing.copy(alpha = 0.35f),
                        1f to Color.Transparent,
                    ),
                ),
                shape = CircleShape,
            ),
    )
}

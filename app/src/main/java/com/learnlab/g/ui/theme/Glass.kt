package com.learnlab.g.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Apple "Liquid Glass"-style frosted surface.
 *
 * A translucent panel that lets the (blurred) background bleed through, with a
 * diagonal top-left light sheen, a bright top-weighted edge highlight, and a
 * soft drop shadow so the card floats. Pair with [SmoothCornerShape] for the
 * continuous iOS corners. Foreground content stays fully opaque on top.
 *
 * @param shape       corner shape of the card (use SmoothCornerShape)
 * @param isDark      current theme (drives translucency levels)
 * @param borderBoost extra edge-highlight brightness, e.g. animated on press (0f..~0.25f)
 */
fun Modifier.glassCard(
    shape: Shape,
    isDark: Boolean,
    borderBoost: Float = 0f
): Modifier {
    // Diagonal sheen: brighter at the top-left, fading toward the bottom-right —
    // mimics light passing through glass.
    val fill = if (isDark)
        Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.18f), Color.White.copy(alpha = 0.05f))
        )
    else
        Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0.40f))
        )

    // Edge highlight: bright rim up top, near-invisible at the bottom.
    val edge = if (isDark)
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = (0.55f + borderBoost).coerceAtMost(1f)),
                Color.White.copy(alpha = 0.07f)
            )
        )
    else
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.95f),
                Color.White.copy(alpha = (0.35f + borderBoost).coerceAtMost(1f))
            )
        )

    return this
        .shadow(elevation = 14.dp, shape = shape, clip = false)
        .clip(shape)
        .background(fill, shape)
        .border(1.dp, edge, shape)
}

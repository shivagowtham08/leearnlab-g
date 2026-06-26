package com.learnlab.g.ui.theme

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.min

/**
 * iOS-style "continuous" (squircle) rounded corners.
 *
 * Unlike [androidx.compose.foundation.shape.RoundedCornerShape], which uses
 * circular arcs that meet the straight edges abruptly, this eases the curvature
 * smoothly into the edges — matching Apple's Liquid Glass corner shape.
 *
 * Each corner is a cubic Bézier whose control points sit on the true corner
 * vertex, producing a superellipse-like curve that's tangent-continuous with
 * the adjoining straight edges.
 */
class SmoothCornerShape(private val radius: Dp) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val w = size.width
        val h = size.height
        val r = min(with(density) { radius.toPx() }, min(w, h) / 2f)

        val path = Path().apply {
            moveTo(r, 0f)
            lineTo(w - r, 0f)
            cubicTo(w, 0f, w, 0f, w, r)            // top-right
            lineTo(w, h - r)
            cubicTo(w, h, w, h, w - r, h)          // bottom-right
            lineTo(r, h)
            cubicTo(0f, h, 0f, h, 0f, h - r)       // bottom-left
            lineTo(0f, r)
            cubicTo(0f, 0f, 0f, 0f, r, 0f)         // top-left
            close()
        }
        return Outline.Generic(path)
    }
}

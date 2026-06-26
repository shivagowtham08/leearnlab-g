package com.learnlab.g.ui.lesson.templates

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnlab.g.ui.theme.AppColors

@Composable
fun SlideBadge(label: String, color: Color, c: AppColors) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(color.copy(alpha = if (c.isDark) 0.16f else 0.11f))
            .border(1.dp, color.copy(alpha = 0.38f), RoundedCornerShape(9.dp))
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge.copy(
                color = color,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )
        )
    }
}

// ── Science orbit visual accent (shared) ───────────────────────────────────────

@Composable
fun ScienceOrbitAccent(
    accentColor: Color,
    altColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val cx = size.width * 0.50f
        val cy = size.height * 0.50f

        drawCircle(accentColor.copy(alpha = 0.10f), 130.dp.toPx(), Offset(cx, cy), style = Stroke(1.5.dp.toPx()))
        drawCircle(altColor.copy(alpha = 0.08f),    80.dp.toPx(),  Offset(cx, cy), style = Stroke(1.dp.toPx()))
        drawCircle(accentColor.copy(alpha = 0.12f), 36.dp.toPx(),  Offset(cx, cy), style = Stroke(1.dp.toPx()))
        drawCircle(accentColor.copy(alpha = 0.18f), 12.dp.toPx(),  Offset(cx, cy))

        val orbitPositions = listOf(
            Offset(cx + 130.dp.toPx(), cy),
            Offset(cx, cy - 80.dp.toPx()),
            Offset(cx - 130.dp.toPx(), cy),
            Offset(cx, cy + 80.dp.toPx())
        )
        orbitPositions.forEachIndexed { i, pos ->
            drawCircle(
                color  = if (i % 2 == 0) accentColor.copy(alpha = 0.28f) else altColor.copy(alpha = 0.22f),
                radius = 6.dp.toPx(),
                center = pos
            )
        }
        drawLine(accentColor.copy(alpha = 0.04f), Offset(cx - 160.dp.toPx(), cy), Offset(cx + 160.dp.toPx(), cy), 1.dp.toPx())
        drawLine(accentColor.copy(alpha = 0.04f), Offset(cx, cy - 160.dp.toPx()), Offset(cx, cy + 160.dp.toPx()), 1.dp.toPx())
    }
}

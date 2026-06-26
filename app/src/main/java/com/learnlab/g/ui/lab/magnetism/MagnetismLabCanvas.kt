package com.learnlab.g.ui.lab.magnetism

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.learnlab.g.domain.model.MagnetismLabState
import com.learnlab.g.domain.model.MagnetTarget
import kotlin.math.sqrt

@Composable
fun MagnetismLabCanvas(
    state: MagnetismLabState,
    onDrag: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val tx = 600f; val ty = 300f

    val ox by animateFloatAsState(if (state.attractionActive) (state.magnetX - tx) * 0.35f else 0f, spring(Spring.DampingRatioMediumBouncy), label = "ox")
    val oy by animateFloatAsState(if (state.attractionActive) (state.magnetY - ty) * 0.35f else 0f, spring(Spring.DampingRatioMediumBouncy), label = "oy")
    val needle by animateFloatAsState(state.compassNeedleAngle, tween(300), label = "needle")

    val measurer = rememberTextMeasurer()

    Canvas(
        modifier = modifier.fillMaxSize().pointerInput(Unit) {
            detectDragGestures { change, _ -> change.consume(); onDrag(change.position.x, change.position.y) }
        }
    ) {
        drawMagnet(state.magnetX, state.magnetY, state.magnetFlipped, state.showLabels, measurer)
        drawTarget(tx + ox, ty + oy, state.targetObject, state.showLabels, measurer)
        drawCompass(900f, 300f, needle, state.showLabels, measurer)
        val dist = sqrt((state.magnetX - tx) * (state.magnetX - tx) + (state.magnetY - ty) * (state.magnetY - ty))
        if (dist < 250f && state.targetObject.magnetic) drawField(state.magnetX, state.magnetY, tx + ox, ty + oy)
    }
}

private fun DrawScope.drawMagnet(x: Float, y: Float, flipped: Boolean, label: Boolean, m: TextMeasurer) {
    val w = 120f; val h = 50f
    drawRect(if (!flipped) Color(0xFFE53935) else Color(0xFF1565C0), Offset(x - w / 2, y - h / 2), Size(w / 2, h))
    drawRect(if (!flipped) Color(0xFF1565C0) else Color(0xFFE53935), Offset(x, y - h / 2), Size(w / 2, h))
    if (label) {
        val s = TextStyle(color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        drawText(m, if (!flipped) "N" else "S", Offset(x - 48f, y - 14f), s)
        drawText(m, if (!flipped) "S" else "N", Offset(x + 12f, y - 14f), s)
        drawText(m, "Drag →", Offset(x - 30f, y + 34f), TextStyle(color = Color(0xFF9B8FC4), fontSize = 12.sp))
    }
}

private fun DrawScope.drawTarget(x: Float, y: Float, t: MagnetTarget, label: Boolean, m: TextMeasurer) {
    val c = when (t) {
        MagnetTarget.IRON_NAIL       -> Color(0xFF78909C)
        MagnetTarget.STEEL_PAPERCLIP -> Color(0xFFB0BEC5)
        MagnetTarget.WOOD            -> Color(0xFF8D6E63)
        MagnetTarget.GLASS           -> Color(0xFF80DEEA)
        MagnetTarget.COPPER_COIN     -> Color(0xFFFF8F00)
    }
    drawCircle(c, 30f, Offset(x, y))
    drawCircle(Color.White.copy(alpha = 0.15f), 30f, Offset(x, y), style = Stroke(2f))
    if (label) drawText(m, t.label, Offset(x - 40f, y + 36f), TextStyle(color = Color(0xFFECECFF), fontSize = 13.sp))
}

private fun DrawScope.drawCompass(x: Float, y: Float, angle: Float, label: Boolean, m: TextMeasurer) {
    drawCircle(Color(0xFF263238), 45f, Offset(x, y))
    drawCircle(Color(0xFF37474F), 40f, Offset(x, y), style = Stroke(3f))
    rotate(angle, Offset(x, y)) {
        drawLine(Color(0xFFE53935), Offset(x, y - 32f), Offset(x, y), 5f)
        drawLine(Color(0xFF78909C), Offset(x, y), Offset(x, y + 32f), 5f)
    }
    drawCircle(Color(0xFF607D8B), 5f, Offset(x, y))
    if (label) drawText(m, "Compass", Offset(x - 35f, y + 52f), TextStyle(color = Color(0xFF9B8FC4), fontSize = 12.sp))
}

private fun DrawScope.drawField(fx: Float, fy: Float, tx: Float, ty: Float) {
    for (i in 1..5) {
        val t = i / 5f
        drawCircle(Color(0xFF00D4FF).copy(alpha = 0.12f * (1 - t)), 10f, Offset(fx + (tx - fx) * t, fy + (ty - fy) * t))
    }
}

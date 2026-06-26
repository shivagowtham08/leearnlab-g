package com.learnlab.g.ui.lesson.templates

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnlab.g.domain.model.Slide
import com.learnlab.g.ui.lesson.FigureWebView
import com.learnlab.g.ui.lesson.LessonAmber
import com.learnlab.g.ui.lesson.LessonInk
import com.learnlab.g.ui.lesson.LessonInkSoft
import com.learnlab.g.ui.lesson.LessonOrange

/**
 * Introduce / teach slide — warm amber layout.
 *
 * Layout is automatic:
 *  - [wide] = false (tall/square image) → text on the left, figure plate on the right.
 *  - [wide] = true  (16:9 image)        → figure plate on top, text below.
 *
 * (Until real images carry dimensions, [wide] defaults to false → side-by-side.)
 */
@Composable
fun IntroduceTemplate(
    slide: Slide,
    modifier: Modifier = Modifier,
    wide: Boolean = false,
    figureAttach: Boolean = true
) {
    val hasImage = slide.imageCaption != null || slide.image != null || slide.figure != null
    when {
        // No picture for this slide → clean full-width text, centred.
        !hasImage -> Box(
            modifier         = modifier.fillMaxSize().padding(horizontal = 72.dp, vertical = 36.dp),
            contentAlignment = Alignment.Center
        ) {
            TextColumn(slide, Modifier.fillMaxSize(), ledeMaxWidth = 1080.dp)
        }
        // Wide (16:9) image → figure on top, text below.
        wide -> Column(
            modifier            = modifier.fillMaxSize().padding(horizontal = 44.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Plate(slide, figureAttach, Modifier.fillMaxWidth().weight(1.2f))
            TextColumn(slide, Modifier.fillMaxWidth().weight(1f))
        }
        // Tall / square image → text left, figure right.
        // A wide 16:9 interactive figure (e.g. the science-fair photo) gets a much
        // larger, near-even split so it doesn't read as a tiny strip; plain tall/
        // square images keep the text-heavy split.
        else -> Row(
            modifier              = modifier.fillMaxSize().padding(start = 44.dp, end = 22.dp, top = 28.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(28.dp),
            verticalAlignment     = Alignment.CenterVertically
        ) {
            val isFigure = slide.figure != null
            TextColumn(slide, Modifier.weight(if (isFigure) 1.1f else 1.6f).fillMaxHeight())
            // An interactive figure keeps the photo's 16:9 ratio so the plate has
            // no letterbox bands; a plain placeholder/image keeps the tall plate.
            val plateMod = if (isFigure)
                Modifier.weight(1.25f).aspectRatio(1600f / 893f)
            else
                Modifier.weight(0.85f).fillMaxHeight(0.85f)
            Plate(slide, figureAttach, plateMod)
        }
    }
}

// ── Text column ────────────────────────────────────────────────────────────────

@Composable
private fun TextColumn(
    slide: Slide,
    modifier: Modifier,
    ledeMaxWidth: Dp = 560.dp
) {
    // No scrolling on a smart board — the heading sits on top and the body
    // auto-shrinks to fit the remaining height so everything is visible at once.
    Column(modifier) {
        // Title — last word gradient-emphasised
        Text(
            heading(slide.heading),
            style = MaterialTheme.typography.displaySmall.copy(
                color      = LessonInk,
                fontWeight = FontWeight.Bold,
                lineHeight = 50.sp,
                letterSpacing = (-1).sp
            )
        )

        slide.body?.let { body ->
            Spacer(Modifier.height(20.dp))
            AutoFitText(
                text         = body,
                baseStyle    = MaterialTheme.typography.titleMedium.copy(
                    color      = LessonInkSoft,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.Normal
                ),
                maxLineWidth = ledeMaxWidth,
                modifier     = Modifier.weight(1f).fillMaxWidth()
            )
        }
    }
}

/**
 * Draws [text] at the largest font (down from [baseStyle]'s size) that still fits
 * the available height — so long bodies shrink to fit instead of scrolling.
 * Line height scales with the font so spacing stays proportional.
 */
@Composable
private fun AutoFitText(
    text: String,
    baseStyle: TextStyle,
    maxLineWidth: Dp,
    modifier: Modifier = Modifier,
    minSp: Float = 13f
) {
    BoxWithConstraints(modifier) {
        val measurer = rememberTextMeasurer()
        val density  = LocalDensity.current
        val availW   = minOf(constraints.maxWidth, with(density) { maxLineWidth.toPx() }.toInt())
        val availH   = constraints.maxHeight
        val baseSp   = baseStyle.fontSize.value.let { if (it.isNaN() || it <= 0f) 16f else it }
        val ratio    = baseStyle.lineHeight.let { lh -> if (lh == TextUnit.Unspecified) 1.45f else lh.value / baseSp }
        val fitSp = remember(text, availW, availH, baseSp) {
            var sp = baseSp
            if (availW > 0 && availH > 0) {
                while (sp > minSp) {
                    val res = measurer.measure(
                        AnnotatedString(text),
                        style       = baseStyle.copy(fontSize = sp.sp, lineHeight = (sp * ratio).sp),
                        constraints = Constraints(maxWidth = availW)
                    )
                    if (res.size.height <= availH) break
                    sp -= 1f
                }
            }
            sp
        }
        Text(
            text,
            style    = baseStyle.copy(fontSize = fitSp.sp, lineHeight = (fitSp * ratio).sp),
            modifier = Modifier.widthIn(max = maxLineWidth)
        )
    }
}

private fun heading(text: String) = buildAnnotatedString {
    val words = text.trim().split(" ")
    if (words.size <= 1) {
        withStyle(SpanStyle(brush = Brush.linearGradient(listOf(LessonAmber, LessonOrange)))) {
            append(text)
        }
    } else {
        withStyle(SpanStyle(color = LessonInk)) { append(words.dropLast(1).joinToString(" ")); append(" ") }
        withStyle(SpanStyle(brush = Brush.linearGradient(listOf(LessonAmber, LessonOrange)))) {
            append(words.last())
        }
    }
}

// ── Figure plate ────────────────────────────────────────────────────────────────

@Composable
private fun Plate(slide: Slide, figureAttach: Boolean, modifier: Modifier) {
    // Resolve a real drawable by name if this slide carries one.
    val context = LocalContext.current
    val imageResId = slide.image?.let { name ->
        val id = context.resources.getIdentifier(name, "drawable", context.packageName)
        if (id != 0) id else null
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF3A2410), Color(0xFF2A1608), Color(0xFF1A0E08))
                )
            )
            .border(1.dp, LessonAmber.copy(alpha = 0.20f), RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (slide.figure != null) {
            // Interactive animated figure (self-contained SVG scene in a WebView).
            FigureWebView(
                assetPath = "figures/${slide.figure}.html",
                attach    = figureAttach,
                modifier  = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp))
            )
            // Scrim behind the caption so it stays readable over the scene.
            slide.imageCaption?.let {
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(96.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                            )
                        )
                )
            }
        } else if (imageResId != null) {
            // Real image fills the plate.
            Image(
                painter            = painterResource(imageResId),
                contentDescription = slide.imageCaption,
                contentScale       = ContentScale.Crop,
                modifier           = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp))
            )
            // Scrim behind the caption so it stays readable over the photo.
            slide.imageCaption?.let {
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(96.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                            )
                        )
                )
            }
        } else {
            // Concentric amber rings + glow (placeholder)
            Canvas(Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val base = minOf(size.width, size.height)
                // Glow
                drawCircle(
                    brush  = Brush.radialGradient(
                        listOf(LessonAmber.copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = base * 0.30f
                    ),
                    radius = base * 0.30f,
                    center = Offset(cx, cy)
                )
                drawCircle(LessonAmber.copy(alpha = 0.20f), base * 0.36f, Offset(cx, cy), style = Stroke(1.dp.toPx()))
                drawCircle(LessonAmber.copy(alpha = 0.32f), base * 0.23f, Offset(cx, cy), style = Stroke(1.dp.toPx()))
            }

            // Center figure placeholder
            Box(
                modifier = Modifier.size(96.dp).clip(CircleShape).background(LessonAmber.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center
            ) {
                Text("✦", style = MaterialTheme.typography.displayMedium.copy(color = LessonAmber))
            }

            // Pin (top-left)
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.35f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    "FIGURE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = LessonAmber, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp, fontSize = 10.sp
                    )
                )
            }
        }

        // Caption (bottom) — shown for both real image and placeholder
        slide.imageCaption?.let { cap ->
            Text(
                cap,
                style = MaterialTheme.typography.bodyMedium.copy(color = LessonInkSoft),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            )
        }
    }
}

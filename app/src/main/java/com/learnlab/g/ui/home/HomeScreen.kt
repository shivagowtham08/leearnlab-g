package com.learnlab.g.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnlab.g.ui.subject.LogoPill
import com.learnlab.g.ui.subject.TopBarIconBox
import com.learnlab.g.ui.theme.*

// ── Class data ────────────────────────────────────────────────────────────────

private data class ClassInfo(
    val id:        String,
    val num:       Int,
    val chapters:  Int,
    val subjects1: String,
    val subjects2: String,
    val accent:    Color,
    val accentAlt: Color
)

private val classes = listOf(
    ClassInfo("6",  6,  12, "Science · Maths",   "Social  · English",   Color(0xFF3B82F6), Color(0xFF60A5FA)),
    ClassInfo("7",  7,  11, "Science · Maths",   "Social  · English",   Color(0xFF06B6D4), Color(0xFF22D3EE)),
    ClassInfo("8",  8,  13, "Science · Maths",   "Social  · English",   Color(0xFF8B5CF6), Color(0xFFA78BFA)),
    ClassInfo("9",  9,  15, "Physics  · Maths",  "Civics  · English",   Color(0xFF10B981), Color(0xFF34D399)),
    ClassInfo("10", 10, 16, "Chemistry · Maths", "Biology · English",   Color(0xFF6366F1), Color(0xFF818CF8))
)

// ── Screen ────────────────────────────────────────────────────────────────────

@Composable
fun HomeScreen(
    onClassSelected: (String) -> Unit,
    onSettingsClick: () -> Unit
) {
    val c = LocalAppColors.current

    LearnLabBackground(showArt = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 48.dp)
        ) {

            // ── Top bar ──────────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment    = Alignment.CenterVertically
            ) {
                LogoPill(c)
                TopBarIconBox(c, onClick = onSettingsClick) {
                    Icon(
                        Icons.Default.Settings, "Settings",
                        tint     = c.onSurfaceMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // ── Hero ─────────────────────────────────────────────────────────
            Column(
                modifier            = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment    = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    EyebrowLine(c, reverse = false)
                    Text(
                        "SMART CLASSROOM",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color         = c.accent.copy(alpha = 0.62f),
                            letterSpacing = 4.sp,
                            fontWeight    = FontWeight.Bold
                        )
                    )
                    EyebrowLine(c, reverse = true)
                }
                // Title — "Select Your Grade" with gradient on "Grade"
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(color = c.onSurface)) {
                            append("Select Your ")
                        }
                        withStyle(
                            SpanStyle(brush = Brush.linearGradient(listOf(c.accent, c.accentAlt)))
                        ) {
                            append("Grade")
                        }
                    },
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight    = FontWeight.ExtraBold,
                        letterSpacing = (-0.8).sp
                    )
                )
                Text(
                    "CBSE  ·  NCERT  ·  Classes 6 – 10",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color         = c.onSurfaceMuted,
                        letterSpacing = 0.8.sp
                    )
                )
            }

            Spacer(Modifier.height(16.dp))

            // ── Filter pills ─────────────────────────────────────────────────
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalAlignment     = Alignment.CenterVertically
            ) {
                FilterPill("All Grades",       active = true,  c = c)
                FilterPill("Middle (6–8)",     active = false, c = c)
                FilterPill("Secondary (9–10)", active = false, c = c)
            }

            Spacer(Modifier.height(22.dp))

            // ── Class grid (content-sized rows — no weight(1f) on container) ─
            //   Row 1: Classes 6, 7, 8
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                classes.take(3).forEach { info ->
                    ClassCard(
                        modifier = Modifier.weight(1f),
                        info     = info,
                        c        = c,
                        onClick  = { onClassSelected(info.id) }
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            //   Row 2: Classes 9, 10 (centred via 0.5f spacers)
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(Modifier.weight(0.5f))
                classes.drop(3).forEach { info ->
                    ClassCard(
                        modifier = Modifier.weight(1f),
                        info     = info,
                        c        = c,
                        onClick  = { onClassSelected(info.id) }
                    )
                }
                Spacer(Modifier.weight(0.5f))
            }

            // Absorb leftover space below the grid
            Spacer(Modifier.weight(1f))
        }
    }
}

// ── Class card ────────────────────────────────────────────────────────────────

@Composable
private fun ClassCard(
    modifier: Modifier,
    info: ClassInfo,
    c: AppColors,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale     by animateFloatAsState(if (isPressed) 0.972f else 1f, tween(140), label = "sc")
    val press     by animateFloatAsState(if (isPressed) 0.25f  else 0f, tween(160), label = "pr")

    Box(
        modifier = modifier
            .height(238.dp)                          // ← fixed height: cards no longer stretch
            .scale(scale)
            .glassCard(SmoothCornerShape(34.dp), c.isDark, borderBoost = press)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
    ) {
        // Top-right radial glow
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush  = Brush.radialGradient(
                    listOf(info.accent.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width, 0f),
                    radius = 130.dp.toPx()
                ),
                radius = 130.dp.toPx(),
                center = Offset(size.width, 0f)
            )
        }
        // Top-edge shimmer line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, info.accent.copy(alpha = 0.65f), Color.Transparent)
                    )
                )
        )

        Column(
            modifier            = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── Number + tag + chapter count ─────────────────────────────────
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.Top
            ) {
                // Large gradient class number
                Text(
                    info.num.toString(),
                    style = TextStyle(
                        brush      = Brush.linearGradient(listOf(info.accent, info.accentAlt)),
                        fontSize   = 60.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                // Right side: tag + count
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier            = Modifier.padding(top = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(info.accent.copy(alpha = 0.13f))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            "CLASS ${info.num}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color         = info.accentAlt,
                                fontWeight    = FontWeight.ExtraBold,
                                letterSpacing = 2.sp,
                                fontSize      = 9.sp
                            )
                        )
                    }
                    Text(
                        info.chapters.toString(),
                        style     = MaterialTheme.typography.titleLarge.copy(
                            color = c.onSurface, fontWeight = FontWeight.ExtraBold
                        ),
                        textAlign = TextAlign.End
                    )
                    Text(
                        "chapters",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = c.onSurfaceMuted, fontSize = 10.sp
                        )
                    )
                }
            }

            // ── Divider ──────────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(info.accent.copy(alpha = 0.13f))
            )

            // ── Subject list + Open button ───────────────────────────────────
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        info.subjects1,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = c.onSurfaceMuted, fontSize = 11.sp
                        )
                    )
                    Text(
                        info.subjects2,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = c.onSurfaceMuted, fontSize = 11.sp
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(info.accent.copy(alpha = 0.12f))
                        .border(1.dp, info.accent.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        "Open  →",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = info.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp
                        )
                    )
                }
            }
        }
    }
}

// ── Filter pill ───────────────────────────────────────────────────────────────

@Composable
private fun FilterPill(label: String, active: Boolean, c: AppColors) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (active) c.accent.copy(alpha = 0.14f) else Color.Transparent)
            .border(
                1.dp,
                c.accent.copy(alpha = if (active) 0.45f else 0.18f),
                RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 18.dp, vertical = 6.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall.copy(
                color         = if (active) c.accent else c.onSurfaceMuted,
                fontSize      = 11.sp,
                fontWeight    = FontWeight.SemiBold,
                letterSpacing = 0.5.sp
            )
        )
    }
}

// ── Eyebrow flanking line ─────────────────────────────────────────────────────

@Composable
private fun EyebrowLine(c: AppColors, reverse: Boolean) {
    val colors = if (reverse)
        listOf(c.accent.copy(alpha = 0.52f), Color.Transparent)
    else
        listOf(Color.Transparent, c.accent.copy(alpha = 0.52f))
    Box(
        modifier = Modifier
            .width(52.dp)
            .height(1.dp)
            .background(Brush.horizontalGradient(colors))
    )
}

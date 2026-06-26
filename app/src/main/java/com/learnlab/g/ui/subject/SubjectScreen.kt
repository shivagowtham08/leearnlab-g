package com.learnlab.g.ui.subject

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Science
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnlab.g.ui.theme.*

// ── Subject data ──────────────────────────────────────────────────────────────

private data class SubjectInfo(
    val id:        String,
    val name:      String,
    val desc:      String,
    val tags:      List<String>,
    val chapters:  Int,
    val accent:    Color,
    val accentAlt: Color,
    val icon:      ImageVector
)

private val subjects = listOf(
    SubjectInfo(
        id        = "science",
        name      = "Science",
        desc      = "Forces, matter & life — Physics, Chemistry and Biology.",
        tags      = listOf("Physics", "Chemistry", "Biology"),
        chapters  = 11,
        accent    = Color(0xFF38B6FF),
        accentAlt = Color(0xFF5CE1E6),
        icon      = Icons.Default.Science
    ),
    SubjectInfo(
        id        = "maths",
        name      = "Mathematics",
        desc      = "Numbers, geometry & algebra — the logic of patterns.",
        tags      = listOf("Arithmetic", "Geometry", "Algebra"),
        chapters  = 14,
        accent    = Color(0xFFA78BFA),
        accentAlt = Color(0xFF7C3AED),
        icon      = Icons.Default.Functions
    )
)

// ── Screen ────────────────────────────────────────────────────────────────────

@Composable
fun SubjectScreen(
    classId:           String,
    onSubjectSelected: (String) -> Unit,
    onBack:            () -> Unit,
    onSettings:        () -> Unit
) {
    val c = LocalAppColors.current

    LearnLabBackground(showArt = true) {
        Column(modifier = Modifier.fillMaxSize()) {

            // ── Top bar ──────────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment    = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment    = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TopBarIconBox(c, onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack, "Back",
                            tint     = c.onSurfaceMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    LogoPill(c)
                }
                BreadcrumbPill("Class $classId  ›  Select Subject", c)
                TopBarIconBox(c, onClick = onSettings) {
                    Icon(
                        Icons.Default.Settings, "Settings",
                        tint     = c.onSurfaceMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // ── Page heading ─────────────────────────────────────────────────
            Column(
                modifier            = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Spacer(Modifier.height(8.dp))
                // Tag: dot + "CLASS X · CBSE / NCERT"
                Row(
                    verticalAlignment    = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        Modifier.size(4.dp).clip(CircleShape).background(c.accent)
                    )
                    Text(
                        "CLASS ${classId.uppercase()}  ·  CBSE / NCERT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color         = c.onSurfaceMuted,
                            letterSpacing = 3.sp,
                            fontWeight    = FontWeight.Bold
                        )
                    )
                }
                // Title: "Pick your Subject" — gradient on "Subject"
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(color = c.onSurface)) { append("Pick your ") }
                        withStyle(
                            SpanStyle(brush = Brush.linearGradient(listOf(c.accent, c.accentAlt)))
                        ) { append("Subject") }
                    },
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight    = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp
                    )
                )
                Text(
                    "Choose Science or Maths to explore chapters and lessons",
                    style = MaterialTheme.typography.bodyMedium.copy(color = c.onSurfaceMuted)
                )
            }

            Spacer(Modifier.height(16.dp))

            // ── Stats row ────────────────────────────────────────────────────
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
                verticalAlignment     = Alignment.CenterVertically
            ) {
                StatItem("${subjects.size} subjects", c)
                StatItem("${subjects.sumOf { it.chapters }} chapters", c)
                StatItem("CBSE curriculum", c)
            }

            Spacer(Modifier.height(24.dp))

            // ── Subject cards ────────────────────────────────────────────────
            Row(
                modifier              = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 48.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                subjects.forEach { subj ->
                    SubjectCard(
                        modifier = Modifier.weight(1f),
                        info     = subj,
                        classId  = classId,
                        c        = c,
                        onClick  = { onSubjectSelected(subj.id) }
                    )
                }
            }

            Spacer(Modifier.weight(1f))
        }
    }
}

// ── Subject card ──────────────────────────────────────────────────────────────

@Composable
private fun SubjectCard(
    modifier: Modifier,
    info: SubjectInfo,
    classId: String,
    c: AppColors,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale     by animateFloatAsState(if (isPressed) 0.975f else 1f, tween(150), label = "sc")
    val press     by animateFloatAsState(if (isPressed) 0.22f  else 0f, tween(170), label = "pr")

    Box(
        modifier = modifier
            .height(292.dp)
            .scale(scale)
            .glassCard(SmoothCornerShape(30.dp), c.isDark, borderBoost = press)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
    ) {
        // Top-right radial glow
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush  = Brush.radialGradient(
                    listOf(info.accent.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width, 0f),
                    radius = 150.dp.toPx()
                ),
                radius = 150.dp.toPx(),
                center = Offset(size.width, 0f)
            )
        }
        // Top accent strip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(Brush.horizontalGradient(listOf(info.accent, info.accentAlt)))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            // Row: icon box + class badge
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(info.accent.copy(alpha = 0.12f))
                        .border(1.dp, info.accent.copy(alpha = 0.24f), RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(info.icon, info.name, tint = info.accent, modifier = Modifier.size(24.dp))
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(info.accent.copy(alpha = 0.12f))
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        "CLASS $classId",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color         = info.accent,
                            fontWeight    = FontWeight.ExtraBold,
                            letterSpacing = 2.sp,
                            fontSize      = 9.sp
                        )
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Name
            Text(
                info.name,
                style = MaterialTheme.typography.titleLarge.copy(
                    color = c.onSurface, fontWeight = FontWeight.ExtraBold
                )
            )
            Spacer(Modifier.height(6.dp))
            // Description
            Text(
                info.desc,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = c.onSurfaceMuted, lineHeight = 18.sp
                )
            )
            Spacer(Modifier.height(12.dp))
            // Tags
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                info.tags.forEach { tag -> SubjectTag(tag, c) }
            }

            Spacer(Modifier.weight(1f))   // push divider + bottom row down

            // Divider
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(c.onSurface.copy(alpha = 0.07f))
            )
            Spacer(Modifier.height(14.dp))
            // Count + Open button
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        info.chapters.toString(),
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = c.onSurface, fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        "chapters",
                        style    = MaterialTheme.typography.bodySmall.copy(color = c.onSurfaceMuted),
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(info.accent.copy(alpha = 0.13f))
                        .border(1.dp, info.accent.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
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

@Composable
private fun SubjectTag(text: String, c: AppColors) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(c.onSurface.copy(alpha = 0.05f))
            .border(1.dp, c.onSurface.copy(alpha = 0.09f), RoundedCornerShape(18.dp))
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelSmall.copy(
                color = c.onSurfaceMuted, fontWeight = FontWeight.SemiBold, fontSize = 10.sp
            )
        )
    }
}

@Composable
private fun StatItem(text: String, c: AppColors) {
    Row(
        verticalAlignment    = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(Modifier.size(4.dp).clip(CircleShape).background(c.accent.copy(alpha = 0.45f)))
        Text(
            text,
            style = MaterialTheme.typography.labelMedium.copy(color = c.onSurfaceMuted)
        )
    }
}

// ── Shared navigation components used across all screens ──────────────────────

@Composable
fun TopBarIconBox(
    c: AppColors,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(c.onSurface.copy(alpha = 0.07f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
        content          = content
    )
}

@Composable
fun LogoPill(c: AppColors) {
    Row(
        verticalAlignment    = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .width(3.dp).height(20.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(c.accent)
        )
        Text(
            "Learn Lab G",
            style = MaterialTheme.typography.titleLarge.copy(
                color      = c.onSurface,
                fontWeight = FontWeight.ExtraBold
            )
        )
    }
}

@Composable
fun BreadcrumbPill(text: String, c: AppColors) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall.copy(
            color         = c.onSurfaceMuted,
            letterSpacing = 0.2.sp
        )
    )
}

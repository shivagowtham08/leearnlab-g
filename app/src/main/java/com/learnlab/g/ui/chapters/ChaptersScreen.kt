package com.learnlab.g.ui.chapters

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.learnlab.g.domain.model.Chapter
import com.learnlab.g.ui.subject.BreadcrumbPill
import com.learnlab.g.ui.subject.LogoPill
import com.learnlab.g.ui.subject.TopBarIconBox
import com.learnlab.g.ui.theme.*

@Composable
fun ChaptersScreen(
    classId: String,
    subjectId: String,
    onChapterSelected: (String, String, String) -> Unit,
    onBack: () -> Unit,
    viewModel: ChaptersViewModel = hiltViewModel()
) {
    val uiState by viewModel.state.collectAsState()
    val chapters = uiState.chapters
    LaunchedEffect(classId, subjectId) { viewModel.load(classId, subjectId) }

    val c = LocalAppColors.current
    val subjectLabel = when (subjectId.lowercase()) {
        "science" -> "Science"
        "maths"   -> "Maths"
        else      -> subjectId.replaceFirstChar { it.uppercase() }
    }
    val (accent, accentAlt) = when (subjectId.lowercase()) {
        "science" -> Color(0xFF38B6FF) to Color(0xFF5CE1E6)
        else      -> Color(0xFF9872FF) to Color(0xFFC4B5FD)
    }

    val totalTopics = chapters.sumOf { it.topics.size }
    val totalMin    = chapters.sumOf { ch -> ch.topics.sumOf { it.estimatedMinutes } }
    val hrs = totalMin / 60
    val rem = totalMin % 60
    val durationStr = when {
        hrs > 0 && rem > 0 -> "${hrs}h ${rem}m"
        hrs > 0            -> "${hrs}h"
        else               -> "${rem}m"
    }

    LearnLabBackground {
        Column(modifier = Modifier.fillMaxSize()) {

            // ── Hero ─────────────────────────────────────────────────────────
            Hero(
                classId      = classId,
                subjectLabel = subjectLabel,
                accent       = accent,
                accentAlt    = accentAlt,
                chapterCount = chapters.size,
                durationStr  = durationStr,
                totalTopics  = totalTopics,
                c            = c,
                onBack       = onBack
            )

            // ── Resume / Start bar ────────────────────────────────────────────
            chapters.firstOrNull()?.let { first ->
                StartBar(
                    chapter   = first,
                    accent    = accent,
                    accentAlt = accentAlt,
                    c         = c,
                    onClick   = { onChapterSelected(classId, subjectId, first.id) }
                )
            }

            // ── List header ───────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 48.dp, end = 48.dp, top = 22.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    "ALL CHAPTERS",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color         = c.onSurfaceMuted,
                        letterSpacing = 2.sp,
                        fontWeight    = FontWeight.Bold
                    )
                )
                Text(
                    "${chapters.size} chapters",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = c.onSurfaceMuted.copy(alpha = 0.6f)
                    )
                )
            }

            // ── Chapter list ──────────────────────────────────────────────────
            if (chapters.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(color = accent, strokeWidth = 3.dp)
                    } else {
                        Text(
                            "No chapters available yet",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = c.onSurfaceMuted.copy(alpha = 0.40f)
                            )
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier            = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding      = PaddingValues(start = 48.dp, end = 48.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(chapters) { _, chapter ->
                        ChapterRow(
                            chapter   = chapter,
                            accent    = accent,
                            accentAlt = accentAlt,
                            c         = c,
                            onClick   = { onChapterSelected(classId, subjectId, chapter.id) }
                        )
                    }
                }
            }
        }
    }
}

// ── Hero ─────────────────────────────────────────────────────────────────────

@Composable
private fun Hero(
    classId: String,
    subjectLabel: String,
    accent: Color,
    accentAlt: Color,
    chapterCount: Int,
    durationStr: String,
    totalTopics: Int,
    c: AppColors,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Accent glow top-right
        Canvas(Modifier.matchParentSize()) {
            drawCircle(
                brush  = Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width * 0.86f, 0f),
                    radius = 260.dp.toPx()
                ),
                radius = 260.dp.toPx(),
                center = Offset(size.width * 0.86f, 0f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 48.dp, vertical = 18.dp)
        ) {
            // Top bar
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TopBarIconBox(c, onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack, "Back",
                            tint = c.onSurfaceMuted, modifier = Modifier.size(16.dp)
                        )
                    }
                    LogoPill(c)
                }
                BreadcrumbPill("Class $classId  ›  $subjectLabel  ›  Chapters", c)
            }

            Spacer(Modifier.height(20.dp))

            // Hero row: title (left) + stats (right)
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.Bottom
            ) {
                Column {
                    Text(
                        "CLASS ${classId.uppercase()}  ·  CBSE / NCERT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color         = accentAlt,
                            letterSpacing = 2.5.sp,
                            fontWeight    = FontWeight.Bold
                        )
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        buildAnnotatedString {
                            withStyle(
                                SpanStyle(brush = Brush.linearGradient(listOf(accent, accentAlt)))
                            ) { append(subjectLabel) }
                        },
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight    = FontWeight.ExtraBold,
                            letterSpacing = (-1).sp
                        )
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(28.dp), verticalAlignment = Alignment.CenterVertically) {
                    MiniStat(chapterCount.toString(), "Chapters", accentAlt, c, highlight = true)
                    MiniStat(durationStr, "Duration", accentAlt, c)
                    MiniStat(totalTopics.toString(), "Topics", accentAlt, c)
                }
            }
        }

        // Bottom border
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .align(Alignment.BottomCenter)
                .background(accent.copy(alpha = 0.12f))
        )
    }
}

@Composable
private fun MiniStat(value: String, label: String, accent: Color, c: AppColors, highlight: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            style = MaterialTheme.typography.titleLarge.copy(
                color      = if (highlight) accent else c.onSurface,
                fontWeight = FontWeight.ExtraBold
            )
        )
        Spacer(Modifier.height(3.dp))
        Text(
            label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                color         = c.onSurfaceMuted,
                letterSpacing = 1.sp,
                fontSize      = 9.sp
            )
        )
    }
}

// ── Start / Resume bar ─────────────────────────────────────────────────────────

@Composable
private fun StartBar(
    chapter: Chapter,
    accent: Color,
    accentAlt: Color,
    c: AppColors,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.99f else 1f, tween(120), label = "rs")

    val topicCount = chapter.topics.size
    val min        = chapter.topics.sumOf { it.estimatedMinutes }

    Row(
        modifier = Modifier
            .padding(horizontal = 48.dp)
            .padding(top = 18.dp)
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(accent.copy(alpha = 0.16f), accentAlt.copy(alpha = 0.05f))
                )
            )
            .border(1.dp, accent.copy(alpha = 0.30f), RoundedCornerShape(14.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Play badge
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(accent, accentAlt))),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.PlayArrow, null, tint = c.bgTop, modifier = Modifier.size(22.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "START LEARNING",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = accentAlt, letterSpacing = 2.sp, fontWeight = FontWeight.Bold, fontSize = 9.sp
                )
            )
            Spacer(Modifier.height(2.dp))
            Text(
                chapter.name,
                style    = MaterialTheme.typography.titleMedium.copy(
                    color = c.onSurface, fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "Chapter %02d  ·  %d topics  ·  ~%d min".format(chapter.number, topicCount, min),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = c.onSurfaceMuted, fontSize = 11.sp
                )
            )
        }
        Text(
            "Start  →",
            style = MaterialTheme.typography.titleSmall.copy(
                color = accentAlt, fontWeight = FontWeight.Bold
            )
        )
    }
}

// ── Chapter row ──────────────────────────────────────────────────────────────

@Composable
private fun ChapterRow(
    chapter: Chapter,
    accent: Color,
    accentAlt: Color,
    c: AppColors,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.99f else 1f, tween(120), label = "row")

    val min = chapter.topics.sumOf { it.estimatedMinutes }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isPressed) accent.copy(alpha = 0.10f) else c.onSurface.copy(alpha = 0.03f)
            )
            .border(
                1.dp,
                if (isPressed) accent.copy(alpha = 0.35f) else c.onSurface.copy(alpha = 0.07f),
                RoundedCornerShape(16.dp)
            )
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Number
        Text(
            "%02d".format(chapter.number),
            style    = MaterialTheme.typography.headlineSmall.copy(
                color      = c.onSurfaceMuted.copy(alpha = 0.45f),
                fontWeight = FontWeight.ExtraBold
            ),
            modifier = Modifier.width(46.dp)
        )
        // Divider line
        Box(
            Modifier
                .width(1.dp)
                .height(36.dp)
                .background(c.onSurface.copy(alpha = 0.08f))
        )
        // Title + meta
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                chapter.name,
                style    = MaterialTheme.typography.titleMedium.copy(
                    color = c.onSurface, fontWeight = FontWeight.SemiBold
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment    = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Topic dots — one bar per topic
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(chapter.topics.size.coerceAtMost(6)) {
                        Box(
                            Modifier
                                .width(18.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(c.onSurface.copy(alpha = 0.14f))
                        )
                    }
                }
                Box(Modifier.size(3.dp).clip(CircleShape).background(c.onSurfaceMuted.copy(alpha = 0.5f)))
                Text(
                    "${chapter.topics.size} topics  ·  ~$min min",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = c.onSurfaceMuted, fontSize = 12.sp
                    )
                )
            }
        }
        // Go arrow
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(accent.copy(alpha = if (isPressed) 0.20f else 0.09f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight, null,
                tint     = accentAlt,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

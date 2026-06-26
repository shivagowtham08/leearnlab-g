package com.learnlab.g.ui.lesson

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.learnlab.g.domain.model.Slide
import com.learnlab.g.ui.lesson.battery.BatteryExperiment
import com.learnlab.g.ui.lesson.templates.*

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun LessonScreen(
    classId: String,
    subjectId: String,
    chapterId: String,
    onHome: () -> Unit,
    onBack: () -> Unit,
    onSettings: () -> Unit,
    onStartLab: (String) -> Unit,
    viewModel: LessonViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(classId, subjectId, chapterId) { viewModel.init(classId, subjectId, chapterId) }

    // While a full-screen activity is open, the system back button exits the
    // activity (back to the lesson) instead of leaving the whole lesson.
    BackHandler(enabled = state.showActivity) { viewModel.prev() }

    Box(modifier = Modifier.fillMaxSize().background(LessonBg)) {

        // ── Warm background: amber glows + faint grid ─────────────────────────
        Canvas(Modifier.fillMaxSize()) {
            val g1 = Offset(size.width * 0.88f, size.height * 0.04f)
            drawCircle(
                brush  = Brush.radialGradient(listOf(LessonAmber.copy(alpha = 0.14f), Color.Transparent), g1, 420.dp.toPx()),
                radius = 420.dp.toPx(), center = g1
            )
            val g2 = Offset(size.width * 0.04f, size.height * 0.98f)
            drawCircle(
                brush  = Brush.radialGradient(listOf(LessonOrange.copy(alpha = 0.09f), Color.Transparent), g2, 360.dp.toPx()),
                radius = 360.dp.toPx(), center = g2
            )
            val step = 58.dp.toPx()
            var x = 0f
            while (x < size.width) { drawLine(LessonLine, Offset(x, 0f), Offset(x, size.height), 1f); x += step }
            var y = 0f
            while (y < size.height) { drawLine(LessonLine, Offset(0f, y), Offset(size.width, y), 1f); y += step }
        }

        Column(modifier = Modifier.fillMaxSize()) {

            // ── Top bar (hidden while an activity is full-screen) ──────────────
            if (!state.showActivity) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 26.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier              = Modifier.align(Alignment.CenterStart),
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconBtn(Icons.AutoMirrored.Filled.ArrowBack, "Back", onBack)
                    Brand()
                }
                Row(
                    modifier              = Modifier.align(Alignment.CenterEnd),
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconBtn(Icons.Default.Home, "Home", onHome)
                    IconBtn(Icons.Default.Settings, "Settings", onSettings)
                }
            }
            RowDivider()
            }

            // ── Slide stage ──────────────────────────────────────────────────────
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
              if (state.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = LessonAmber, strokeWidth = 3.dp)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "Loading lesson…",
                            style = MaterialTheme.typography.bodyMedium.copy(color = LessonInkSoft)
                        )
                    }
                }
              } else {
                AnimatedContent(
                    targetState    = Triple(state.currentTopicIndex, state.currentSlideIndex, state.showActivity),
                    transitionSpec = {
                        if (targetState.third) {
                            // Entering the activity: a light fade only. No slide to
                            // stutter, and the heavy WebView is deferred until this
                            // settles (see `attach` below).
                            fadeIn(tween(160)).togetherWith(fadeOut(tween(120)))
                        } else {
                            (fadeIn(tween(260)) + slideInHorizontally(tween(260)) { it / 5 })
                                .togetherWith(fadeOut(tween(160)))
                        }
                    },
                    label = "slide"
                ) { (_, _, showActivity) ->
                    if (showActivity) {
                        // Build the WebView only once this content's entrance
                        // transition has fully settled — never during the animation.
                        val settled = transition.currentState == EnterExitState.Visible
                        ActivityHost(
                            activityId = state.activityId,
                            title      = state.currentTopic?.topicMeta?.name ?: "",
                            attach     = settled,
                            onExit     = viewModel::prev,
                            modifier   = Modifier.fillMaxSize()
                        )
                    } else {
                        val s = state.slide
                        if (s != null) {
                            val mod = Modifier.fillMaxSize()
                            // Defer any figure WebView until the slide-in has settled,
                            // so building it can't stall the entrance animation.
                            val settled = transition.currentState == EnterExitState.Visible
                            when (s.template.lowercase()) {
                                "introduce"               -> IntroduceTemplate(s, mod, wide = s.wide, figureAttach = settled)
                                "observe"                 -> ObserveTemplate(s, mod)
                                "predict"                 -> PredictTemplate(s, mod)
                                "fill_table", "filltable" -> FillTableTemplate(s, mod)
                                "conclude"                -> ConcludeTemplate(s, mod)
                                // Native 3D lab rendered inline as a full-stage slide (Filament,
                                // no WebView). Deferred until the slide-in settles, like figures.
                                "experiment", "lab"       -> when (s.experiment) {
                                    "battery" -> BatteryExperiment(
                                        attach = settled, onExit = {}, embedded = true, modifier = mod
                                    )
                                    else -> IntroduceTemplate(s, mod, wide = s.wide, figureAttach = settled)
                                }
                                // Full-bleed bundled HTML (e.g. an NCERT table) rendered
                                // the same way as experiments — a WebView fills the stage,
                                // self-titled by the HTML, deferred until the slide settles.
                                "web", "table"            -> {
                                    val fig = s.figure
                                    if (fig != null)
                                        FigureWebView("figures/$fig.html", attach = settled, modifier = mod)
                                    else
                                        IntroduceTemplate(s, mod, wide = s.wide, figureAttach = settled)
                                }
                                else                      -> IntroduceTemplate(s, mod, wide = s.wide, figureAttach = settled)
                            }
                        } else if (state.topics.isNotEmpty()) {
                            CenterMessage(
                                state.currentTopic?.topicMeta?.name ?: "",
                                "Lesson content coming soon"
                            )
                        }
                    }
                }
                if (state.totalSlides > 0 && !state.showActivity) {
                    Box(
                        modifier         = Modifier.align(Alignment.TopEnd).padding(end = 26.dp, top = 12.dp).width(78.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        SlideCount(current = state.currentSlideIndex + 1, total = state.totalSlides)
                    }
                }
              }
            }
            // ── Bottom rail — always visible (incl. during an activity) so the
            //    teacher can navigate slides/topics without leaving the experiment.
            //    During an activity, give it a solid background that matches the
            //    experiments' own base background (#0c0907 = their CSS --bg0) so the
            //    rail blends into the experiment with no grid pattern and no seam.
            //    No divider line above the rail either — one continuous surface.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (state.showActivity) Modifier.background(ExperimentBg) else Modifier)
            ) {
                Rail(
                    state          = state,
                    onPrev         = viewModel::prev,
                    onNext         = viewModel::next,
                    onJump         = viewModel::jumpToTopic,
                    onJumpSlide    = viewModel::jumpToSlide,
                    onJumpActivity = viewModel::jumpToActivity
                )
            }
        }

        // The exit button now lives inside each experiment's own header bar
        // (window.LearnLab.exit()); system back is the fallback (BackHandler above).
    }
}

// ── Top-bar pieces ───────────────────────────────────────────────────────────

@Composable
private fun SlideCount(current: Int, total: Int) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            "$current",
            style = MaterialTheme.typography.headlineSmall.copy(
                color = LessonAmber, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp
            )
        )
        Text(
            " / $total",
            style = MaterialTheme.typography.titleLarge.copy(
                color = LessonInkMute, fontWeight = FontWeight.Bold, letterSpacing = 1.sp
            )
        )
    }
}

@Composable
private fun Brand() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.linearGradient(listOf(LessonAmber, LessonOrange))),
            contentAlignment = Alignment.Center
        ) {
            Text("G", style = MaterialTheme.typography.titleMedium.copy(color = LessonBg, fontWeight = FontWeight.Bold))
        }
        Text("Learn Lab G", style = MaterialTheme.typography.titleMedium.copy(color = LessonInk, fontWeight = FontWeight.SemiBold))
    }
}

@Composable
private fun IconBtn(icon: ImageVector, desc: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, LessonLine, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, desc, tint = LessonInkSoft, modifier = Modifier.size(15.dp))
    }
}

@Composable
private fun RowDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(LessonLine))
}

// ── Bottom rail — HTML reference design ──────────────────────────────────────
//
//  [‹ Previous]  01 ■ ■ ■ ✦   02 ■ ■ ■ ✦   03 ■ ■ ■ ✦   [Next ›]
//
//  Each group:  colored topic number  +  dash cells (regular slides)
//               +  star cell pushed to the end (activity slides).
//  Dash states: done (filled) / current (wider + glow) / upcoming (outlined).
//  Star:        always glowing, color = topic color, no state change.

private val railTopicColors = listOf(
    Color(0xFFF5A524),  // amber
    Color(0xFF5FD08A),  // green
    Color(0xFFFF7A59),  // salmon
    Color(0xFF7B9EFF),  // indigo
    Color(0xFFE879F9),  // fuchsia
    Color(0xFF38B2FF),  // sky
    Color(0xFFFBBF24),  // yellow
    Color(0xFF4ADE80),  // emerald
)

@Composable
private fun Rail(
    state: LessonUiState,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onJump: (Int) -> Unit,
    onJumpSlide: (Int, Int) -> Unit,
    onJumpActivity: (Int) -> Unit
) {
    Row(
        modifier              = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp, vertical = 13.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        RailButton("‹  Previous", solid = false, enabled = !state.isFirst, onClick = onPrev)

        // ── Track — horizontally scrollable so every slide is always visible ──
        val scrollState = rememberScrollState()
        LaunchedEffect(state.currentTopicIndex, state.currentSlideIndex, state.showActivity, scrollState.maxValue) {
            // Keep the active group comfortably in view as topics/slides change.
            // Centre it: position the current topic at the middle of the track.
            val n = state.topics.size.coerceAtLeast(1)
            val target = (scrollState.maxValue.toFloat() * (state.currentTopicIndex + 0.5f) / n).toInt()
            scrollState.animateScrollTo(target.coerceIn(0, scrollState.maxValue))
        }
        Row(
            modifier              = Modifier
                .weight(1f)
                // Fade content to transparent at both ends so dashes/glows never bleed
                // under the translucent Previous/Next buttons — works on any background.
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    val fade = 26.dp.toPx()
                    drawRect(
                        brush     = Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.Black), startX = 0f, endX = fade
                        ),
                        blendMode = BlendMode.DstIn
                    )
                    drawRect(
                        brush     = Brush.horizontalGradient(
                            listOf(Color.Black, Color.Transparent),
                            startX = size.width - fade, endX = size.width
                        ),
                        blendMode = BlendMode.DstIn
                    )
                }
                .horizontalScroll(scrollState),
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Leading room ≥ fade width so the first group is fully opaque when scrolled to the start.
            Spacer(Modifier.width(26.dp))
            state.topics.forEachIndexed { topicIdx, entry ->
                val topicColor = railTopicColors[topicIdx % railTopicColors.size]
                val isActive   = topicIdx == state.currentTopicIndex
                val isDone     = topicIdx < state.currentTopicIndex
                val slides     = state.allLessons[topicIdx]?.slides.orEmpty()

                Row(
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Colored topic number — dimmed when not current or done
                    Text(
                        entry.topicMeta.code.ifBlank { "%02d".format(topicIdx + 1) },
                        style = MaterialTheme.typography.labelSmall.copy(
                            color         = topicColor.copy(alpha = if (!isActive && !isDone) 0.32f else 1f),
                            fontWeight    = FontWeight.ExtraBold,
                            fontSize      = 13.sp,
                            letterSpacing = 0.5.sp
                        )
                    )

                    // Cells row — regular dashes first, then a single activity star
                    Row(
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Teach (non-activity) slides → dash cells.
                        // Activity slides are flagged by `section`, not `template`.
                        val teachSlides = slides.filter { it.section != "activity" }
                        val hasAct = state.topicHasActivity(topicIdx)
                        val anchor = state.activityAnchorFor(topicIdx)
                        teachSlides.forEachIndexed { slideIdx, slide ->
                            val isCurrent   = isActive && !state.showActivity && slideIdx == state.currentSlideIndex
                            val isSlideDone = isDone ||
                                (isActive && !state.showActivity && slideIdx < state.currentSlideIndex) ||
                                (isActive && state.showActivity && slideIdx <= anchor)
                            // Table slides get the glowing table glyph; the rest are dashes.
                            val isTable = slide.template.lowercase() in
                                setOf("fill_table", "filltable", "web", "table")
                            if (isTable)
                                TableCell(
                                    topicColor = topicColor,
                                    isCurrent  = isCurrent,
                                    onClick    = { onJumpSlide(topicIdx, slideIdx) }
                                )
                            else
                                DashCell(
                                    isCurrent  = isCurrent,
                                    isDone     = isSlideDone,
                                    topicColor = topicColor,
                                    onClick    = { onJumpSlide(topicIdx, slideIdx) }
                                )
                            // The activity star (✦) sits right after its anchor slide —
                            // last by default, or mid-topic (e.g. litmus: before its table).
                            if (hasAct && slideIdx == anchor) {
                                StarCell(
                                    topicColor = topicColor,
                                    isCurrent  = isActive && state.showActivity,
                                    onClick    = { onJumpActivity(topicIdx) }
                                )
                            }
                        }
                        // Fallback: a topic with an activity but no teach slides.
                        if (hasAct && teachSlides.isEmpty()) {
                            StarCell(
                                topicColor = topicColor,
                                isCurrent  = isActive && state.showActivity,
                                onClick    = { onJumpActivity(topicIdx) }
                            )
                        }
                    }
                }
            }
            // Trailing room ≥ fade width so the last group is fully opaque when scrolled to the end.
            Spacer(Modifier.width(26.dp))
        }

        RailButton("Next  ›", solid = true, enabled = !state.isAtEnd, onClick = onNext)
    }
}

// ── Dash cell (regular slide) ─────────────────────────────────────────────────

@Composable
private fun DashCell(
    isCurrent: Boolean,
    isDone: Boolean,
    topicColor: Color,
    onClick: () -> Unit
) {
    val dashWidth by animateDpAsState(
        targetValue   = if (isCurrent) 30.dp else 18.dp,
        animationSpec = tween(280),
        label         = "dashW"
    )
    // 40×44 dp tap target — dash is centred inside
    Box(
        modifier         = Modifier
            .size(width = 40.dp, height = 44.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Glow behind the current dash
        if (isCurrent) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(
                    brush  = Brush.radialGradient(
                        listOf(topicColor.copy(alpha = 0.45f), Color.Transparent),
                        radius = 22.dp.toPx()
                    ),
                    radius = 22.dp.toPx()
                )
                drawCircle(
                    brush  = Brush.radialGradient(
                        listOf(topicColor.copy(alpha = 0.25f), Color.Transparent),
                        radius = 14.dp.toPx()
                    ),
                    radius = 14.dp.toPx()
                )
            }
        }
        // The dash shape
        Box(
            modifier = Modifier
                .width(dashWidth)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(
                    when {
                        isCurrent -> topicColor
                        isDone    -> topicColor                    // filled, full color
                        else      -> topicColor.copy(alpha = 0.15f)  // faint fill for upcoming
                    }
                )
                .then(
                    // Outlined border for upcoming cells
                    if (!isCurrent && !isDone)
                        Modifier.border(1.5.dp, topicColor.copy(alpha = 0.38f), RoundedCornerShape(3.dp))
                    else Modifier
                )
        )
    }
}

// ── Star cell (activity slide) ────────────────────────────────────────────────

@Composable
private fun StarCell(topicColor: Color, isCurrent: Boolean, onClick: () -> Unit) {
    // 44×44 dp tap target — same height as dash cells, slightly wider
    Box(
        modifier         = Modifier
            .size(44.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Multi-layer radial glow — brighter while the activity is open
        val outer = if (isCurrent) 0.65f else 0.50f
        val inner = if (isCurrent) 0.40f else 0.28f
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush  = Brush.radialGradient(
                    listOf(topicColor.copy(alpha = outer), Color.Transparent),
                    radius = 22.dp.toPx()
                ),
                radius = 22.dp.toPx()
            )
            drawCircle(
                brush  = Brush.radialGradient(
                    listOf(topicColor.copy(alpha = inner), Color.Transparent),
                    radius = 14.dp.toPx()
                ),
                radius = 14.dp.toPx()
            )
        }
        // 4-point star icon (AutoAwesome = exact shape from the HTML SVG)
        Icon(
            imageVector        = Icons.Default.AutoAwesome,
            contentDescription = null,
            tint               = topicColor,
            modifier           = Modifier.size(if (isCurrent) 23.dp else 20.dp)
        )
    }
}

// ── Table cell (table slide — glowing table glyph, per the lesson-bar design) ──

@Composable
private fun TableCell(topicColor: Color, isCurrent: Boolean, onClick: () -> Unit) {
    // 52×44 dp tap target — sized between a dash (40) and the star, like the HTML
    Box(
        modifier         = Modifier
            .size(width = 52.dp, height = 44.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Same multi-layer glow treatment as the star — brighter when current
        val outer = if (isCurrent) 0.60f else 0.45f
        val inner = if (isCurrent) 0.36f else 0.24f
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush  = Brush.radialGradient(
                    listOf(topicColor.copy(alpha = outer), Color.Transparent),
                    radius = 22.dp.toPx()
                ),
                radius = 22.dp.toPx()
            )
            drawCircle(
                brush  = Brush.radialGradient(
                    listOf(topicColor.copy(alpha = inner), Color.Transparent),
                    radius = 14.dp.toPx()
                ),
                radius = 14.dp.toPx()
            )
            // Table glyph from the design SVG: rect(4,5 16×14 rx3) + header rule
            // (y 10.5) + column divider (x 10, header→bottom), scaled to dp.
            val w  = (if (isCurrent) 19 else 17).dp.toPx()
            val h  = w * 14f / 16f
            val l  = (size.width - w) / 2f
            val t  = (size.height - h) / 2f
            val sw = 1.7.dp.toPx()
            val r  = w * 3f / 16f
            drawRoundRect(
                color        = topicColor,
                topLeft      = Offset(l, t),
                size         = Size(w, h),
                cornerRadius = CornerRadius(r, r),
                style        = Stroke(width = sw)
            )
            val headerY = t + h * 5.5f / 14f
            drawLine(topicColor, Offset(l, headerY), Offset(l + w, headerY), sw)
            val colX = l + w * 6f / 16f
            drawLine(topicColor, Offset(colX, headerY), Offset(colX, t + h), sw)
        }
    }
}

@Composable
private fun RailButton(label: String, solid: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val base = if (solid)
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (enabled) Brush.linearGradient(listOf(LessonAmber, LessonOrange))
                else Brush.linearGradient(listOf(Color.White.copy(alpha = 0.05f), Color.White.copy(alpha = 0.05f)))
            )
    else
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, LessonLine, RoundedCornerShape(12.dp))

    Box(
        modifier = base
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 18.dp, vertical = 11.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = when {
                    solid && enabled -> LessonBg
                    enabled          -> LessonInkMute
                    else             -> LessonInkMute.copy(alpha = 0.4f)
                },
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

// ── Activity host — one HTML file per activity ───────────────────────────────────
//
//  Every activity (a Q&A page or an interactive virtual lab) is a single HTML file
//  at  assets/experiments/<activityId>.html , where <activityId> is the topic's
//  `experiment` id from the lesson JSON. To add an activity: drop in the HTML file
//  and set the topic's "experiment" to its name — no Kotlin needed. If the file
//  isn't there yet, a "coming soon" placeholder names the file to create.

@Composable
private fun ActivityHost(
    activityId: String?,
    title: String,
    attach: Boolean,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (activityId == null) {
        Box(modifier, contentAlignment = Alignment.Center) {
            CenterMessage(title, "No activity for this topic")
        }
        return
    }
    // Native (Kotlin/Compose + Filament) experiments take priority over bundled HTML.
    // (The Battery Lab is no longer an activity — it is a full-stage lesson slide; see the
    // "experiment" template in the slide dispatch above.)
    if (activityId == "electric_lamp") {
        ElectricLampExperiment(attach = attach, onExit = onExit, modifier = modifier)
        return
    }
    val ctx       = LocalContext.current
    val assetPath = "experiments/$activityId.html"
    // Cheap one-shot check: does the bundled HTML file exist?
    val htmlExists = remember(assetPath) {
        runCatching { ctx.assets.open(assetPath).close() }.isSuccess
    }
    if (htmlExists) WebExperiment(assetPath, attach = attach, onExit = onExit, modifier = modifier)
    else ActivityComingSoon(title, assetPath, modifier)
}

@Composable
private fun ActivityComingSoon(title: String, assetPath: String, modifier: Modifier = Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier         = Modifier.size(72.dp).clip(CircleShape).background(LessonAmber.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Science, null, tint = LessonAmber, modifier = Modifier.size(34.dp))
            }
            Text(
                "ACTIVITY",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = LessonAmber, fontWeight = FontWeight.Bold, letterSpacing = 3.sp
                )
            )
            Text(title, style = MaterialTheme.typography.headlineSmall.copy(color = LessonInk, fontWeight = FontWeight.Bold))
            Text("This activity is coming soon.", style = MaterialTheme.typography.bodyLarge.copy(color = LessonInkSoft))
            Text(
                "Add  $assetPath",
                style = MaterialTheme.typography.bodySmall.copy(color = LessonInkMute, letterSpacing = 0.3.sp)
            )
        }
    }
}

@Composable
private fun CenterMessage(title: String, subtitle: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            title,
            style    = MaterialTheme.typography.headlineMedium.copy(color = LessonInkSoft, fontWeight = FontWeight.Light),
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        Text(subtitle, style = MaterialTheme.typography.bodyLarge.copy(color = LessonInkMute))
    }
}

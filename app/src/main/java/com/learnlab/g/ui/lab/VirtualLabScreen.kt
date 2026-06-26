package com.learnlab.g.ui.lab

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.learnlab.g.domain.model.MagnetTarget
import com.learnlab.g.ui.lab.magnetism.MagnetismLabCanvas
import com.learnlab.g.ui.theme.*

@Composable
fun VirtualLabScreen(
    labId: String,
    onBack: () -> Unit,
    viewModel: VirtualLabViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val c = LocalAppColors.current
    LaunchedEffect(labId) { viewModel.loadLab(labId) }

    Box(modifier = Modifier.fillMaxSize().background(c.bgTop)) {

        MagnetismLabCanvas(state = state, onDrag = viewModel::moveMagnet, modifier = Modifier.fillMaxSize())

        // ── Instruction strip ─────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(
                    Brush.linearGradient(
                        listOf(c.surfaceCard.copy(alpha = 0.92f), c.accentContainer.copy(alpha = 0.60f)),
                        start = Offset(0f, 0f),
                        end = Offset(Float.POSITIVE_INFINITY, 0f)
                    )
                )
                .border(
                    width = 0.dp,
                    color = c.cardBorder.copy(alpha = 0f),
                    shape = RoundedCornerShape(0.dp)
                )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(c.accent.copy(alpha = 0.18f))
                        .border(1.dp, c.accent.copy(alpha = 0.40f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🧲", style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    "Drag the magnet near each object. Observe what happens!",
                    style = MaterialTheme.typography.titleMedium.copy(color = c.onSurface)
                )
            }
        }

        // ── Object selector — right panel ─────────────────────────────────
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(c.surfaceCard.copy(alpha = 0.80f))
                .border(1.dp, c.cardBorder.copy(alpha = 0.28f), RoundedCornerShape(20.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MagnetTarget.entries.forEach { target ->
                val selected = state.targetObject == target
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected)
                                Brush.horizontalGradient(
                                    listOf(c.accent.copy(alpha = 0.22f), c.accentAlt.copy(alpha = 0.12f))
                                )
                            else Brush.horizontalGradient(listOf(c.surfaceCard, c.surfaceCard))
                        )
                        .border(
                            1.dp,
                            if (selected) c.accent.copy(alpha = 0.55f) else c.cardBorder.copy(alpha = 0.18f),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { viewModel.selectTarget(target) }
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Text(
                        target.label,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = if (selected) c.accent else c.onSurface
                        )
                    )
                }
            }
        }

        // ── Top-right controls ────────────────────────────────────────────
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 64.dp, end = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LabChip("Flip N↔S", c) { viewModel.flipMagnet() }
            LabChip(if (state.showLabels) "Labels ON" else "Labels OFF", c) { viewModel.toggleLabels() }
        }

        // ── FABs ──────────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .size(56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.linearGradient(
                        listOf(c.accent.copy(alpha = 0.9f), c.accentAlt.copy(alpha = 0.7f)),
                        start = Offset(0f, 0f),
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    )
                )
                .clickable { viewModel.reset() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Refresh, "Reset", tint = c.bgTop, modifier = Modifier.size(26.dp))
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(24.dp)
                .size(56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(c.surfaceCard.copy(alpha = 0.88f))
                .border(1.dp, c.cardBorder.copy(alpha = 0.30f), RoundedCornerShape(18.dp))
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = c.onSurface, modifier = Modifier.size(24.dp))
        }

        // ── Conclusion card ───────────────────────────────────────────────
        AnimatedVisibility(
            visible = state.showConclusion,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 96.dp, start = 80.dp, end = 80.dp),
            enter = slideInVertically { it } + fadeIn(),
            exit  = slideOutVertically { it } + fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(c.surfaceCard, c.accentContainer.copy(alpha = if (c.isDark) 0.35f else 0.50f)),
                            start = Offset(0f, 0f),
                            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                        )
                    )
                    .border(1.dp, c.accent.copy(alpha = 0.40f), RoundedCornerShape(20.dp))
            ) {
                Row(
                    modifier = Modifier.padding(24.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Conclusion",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = c.accent, fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            state.conclusionText,
                            style = MaterialTheme.typography.bodyLarge.copy(color = c.onSurface)
                        )
                    }
                    IconButton(onClick = { viewModel.dismissConclusion() }) {
                        Icon(Icons.Default.Close, "Dismiss", tint = c.onSurfaceMuted)
                    }
                }
            }
        }
    }
}

@Composable
private fun LabChip(text: String, c: AppColors, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceCard.copy(alpha = 0.88f))
            .border(
                1.dp,
                Brush.horizontalGradient(
                    listOf(c.accent.copy(alpha = 0.45f), c.accentAlt.copy(alpha = 0.20f))
                ),
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge.copy(color = c.onSurface)
        )
    }
}

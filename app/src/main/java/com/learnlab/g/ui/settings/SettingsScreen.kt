package com.learnlab.g.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.learnlab.g.ui.subject.TopBarIconBox
import com.learnlab.g.ui.theme.*

@Composable
fun SettingsScreen(onBack: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val s     = viewModel.settings
    val c     = LocalAppColors.current
    val isDark by viewModel.isDark.collectAsState()

    LearnLabBackground {
        Column(modifier = Modifier.fillMaxSize()) {

            // ── Top bar ───────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 20.dp),
                verticalAlignment    = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                TopBarIconBox(c, onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = c.onSurfaceMuted, modifier = Modifier.size(16.dp))
                }
                Text(
                    "Settings",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = c.onSurface, fontWeight = FontWeight.ExtraBold
                    )
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 48.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                item { Spacer(Modifier.height(8.dp)) }

                // ── Appearance ────────────────────────────────────────────
                item { SectionLabel("Appearance", c) }
                item { ThemeRow(isDark = isDark, c = c, onToggle = viewModel::toggleDarkTheme) }
                item { RowDivider(c) }

                // ── Display ───────────────────────────────────────────────
                item { SectionLabel("Display", c) }
                item {
                    ToggleRow("Last Bench Mode",  "140% font + max contrast for back-row visibility",    s.lastBenchMode,      c, viewModel::toggleLastBenchMode)
                }
                item { RowDivider(c) }
                item {
                    ToggleRow("High Contrast",    "Black/white theme for sunlit classrooms",              s.highContrast,       c, viewModel::toggleHighContrast)
                }
                item { RowDivider(c) }
                item {
                    ToggleRow("Reduced Animations","Disable motion for low-end boards",                  s.reducedAnimations,  c, viewModel::toggleReducedAnimations)
                }
                item { RowDivider(c) }

                // ── Lesson ────────────────────────────────────────────────
                item { SectionLabel("Lesson", c) }
                item {
                    ToggleRow("Teacher Prompts",  "Hint text visible only from close to the board",      s.teacherPrompts,     c, viewModel::toggleTeacherPrompts)
                }
                item { RowDivider(c) }
                item {
                    ToggleRow("Auto Reveal",      "Answers reveal automatically after a short delay",    s.autoReveal,         c, viewModel::toggleAutoReveal)
                }
                item { RowDivider(c) }

                // ── Lab ───────────────────────────────────────────────────
                item { SectionLabel("Lab & Audio", c) }
                item {
                    ToggleRow("Lab Labels",       "Floating labels on all lab objects",                  s.labLabels,          c, viewModel::toggleLabLabels)
                }
                item { RowDivider(c) }
                item {
                    ToggleRow("Sound Effects",    "Interaction sounds (off by default)",                 s.sound,              c, viewModel::toggleSound)
                }

                item { Spacer(Modifier.height(32.dp)) }
                item {
                    Text(
                        "Learn Lab G  ·  v1.0  ·  CBSE/NCERT Classes 6–10",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = c.onSurfaceMuted.copy(alpha = 0.30f)
                        ),
                        modifier = Modifier.padding(bottom = 48.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(title: String, c: AppColors) {
    Text(
        title.uppercase(),
        style    = MaterialTheme.typography.labelSmall.copy(
            color         = c.onSurfaceMuted.copy(alpha = 0.50f),
            letterSpacing = 1.5.sp,
            fontWeight    = FontWeight.SemiBold
        ),
        modifier = Modifier.padding(top = 28.dp, bottom = 6.dp)
    )
}

@Composable
private fun RowDivider(c: AppColors) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 0.dp)
            .height(1.dp)
            .background(c.onSurface.copy(alpha = 0.06f))
    )
}

@Composable
private fun ThemeRow(isDark: Boolean, c: AppColors, onToggle: () -> Unit) {
    Column(modifier = Modifier.padding(vertical = 16.dp)) {
        Text(
            "Theme",
            style = MaterialTheme.typography.titleMedium.copy(color = c.onSurface, fontWeight = FontWeight.SemiBold)
        )
        Text(
            "Display theme for the classroom board",
            style    = MaterialTheme.typography.bodySmall.copy(color = c.onSurfaceMuted),
            modifier = Modifier.padding(bottom = 14.dp, top = 2.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ThemeChoice(
                label    = "☽  Dark",
                subtitle = "Deep blue, ideal for low-light",
                selected = isDark,
                accent   = Color(0xFF3B82F6),
                c        = c,
                onClick  = { if (!isDark) onToggle() }
            )
            ThemeChoice(
                label    = "◎  Cool Light",
                subtitle = "Sky-blue, ideal for daytime",
                selected = !isDark,
                accent   = Color(0xFF0EA5E9),
                c        = c,
                onClick  = { if (isDark) onToggle() }
            )
        }
    }
}

@Composable
private fun ThemeChoice(
    label: String,
    subtitle: String,
    selected: Boolean,
    accent: Color,
    c: AppColors,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .width(240.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) accent.copy(alpha = if (c.isDark) 0.14f else 0.10f)
                else c.onSurface.copy(alpha = 0.04f)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment    = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(if (selected) accent else c.onSurfaceMuted.copy(alpha = 0.30f))
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                label,
                style = MaterialTheme.typography.titleSmall.copy(
                    color      = if (selected) accent else c.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = if (selected) accent.copy(alpha = 0.70f) else c.onSurfaceMuted
                )
            )
        }
    }
}

@Composable
private fun ToggleRow(title: String, sub: String, checked: Boolean, c: AppColors, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment    = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = c.onSurface, fontWeight = FontWeight.SemiBold
                )
            )
            Text(sub, style = MaterialTheme.typography.bodySmall.copy(color = c.onSurfaceMuted))
        }
        Switch(
            checked        = checked,
            onCheckedChange = { onToggle() },
            colors         = SwitchDefaults.colors(
                checkedThumbColor   = c.accent,
                checkedTrackColor   = c.accent.copy(alpha = 0.25f),
                uncheckedThumbColor = c.onSurfaceMuted.copy(alpha = 0.55f),
                uncheckedTrackColor = c.onSurface.copy(alpha = 0.08f),
            )
        )
    }
}

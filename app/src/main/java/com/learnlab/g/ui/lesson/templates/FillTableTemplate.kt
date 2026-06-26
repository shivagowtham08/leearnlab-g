package com.learnlab.g.ui.lesson.templates

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnlab.g.domain.model.Slide
import com.learnlab.g.ui.theme.*

@Composable
fun FillTableTemplate(slide: Slide, modifier: Modifier = Modifier) {
    val c = LocalAppColors.current
    val revealed = remember { mutableStateMapOf<String, Boolean>() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 56.dp, vertical = 36.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Heading row
        Row(
            verticalAlignment    = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment    = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(c.accent)
                )
                Text(
                    "FILL TABLE",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = c.accent, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp
                    )
                )
            }
            Text(
                slide.heading,
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = c.onSurface, fontWeight = FontWeight.ExtraBold
                )
            )
        }

        // Table — one container, cells subdivided inside
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(c.onSurface.copy(alpha = if (c.isDark) 0.05f else 0.04f))
        ) {
            slide.rows?.forEachIndexed { ri, row ->
                if (ri > 0) {
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(c.onSurface.copy(alpha = 0.07f)))
                }
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Label cell — slightly tinted
                    Box(
                        modifier = Modifier
                            .weight(0.26f)
                            .fillMaxHeight()
                            .background(c.accent.copy(alpha = if (c.isDark) 0.10f else 0.07f))
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            row.label,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = c.onSurface, fontWeight = FontWeight.SemiBold
                            )
                        )
                    }

                    Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(c.onSurface.copy(alpha = 0.07f)))

                    // Data cells
                    val w = if (row.cells.isNotEmpty()) 0.74f / row.cells.size else 0.74f
                    row.cells.forEachIndexed { ci, cell ->
                        if (ci > 0) {
                            Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(c.onSurface.copy(alpha = 0.07f)))
                        }
                        val key        = "$ri-$ci"
                        val isRevealed = revealed[key] == true
                        Box(
                            modifier = Modifier
                                .weight(w)
                                .fillMaxHeight()
                                .background(
                                    if (isRevealed)
                                        c.successGreen.copy(alpha = if (c.isDark) 0.10f else 0.07f)
                                    else
                                        c.onSurface.copy(alpha = 0f)
                                )
                                .clickable { revealed[key] = true }
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedContent(
                                targetState = isRevealed,
                                transitionSpec = { fadeIn(tween(240)).togetherWith(fadeOut(tween(160))) },
                                label        = "cell-$key"
                            ) { shown ->
                                if (shown) {
                                    Text(
                                        cell,
                                        style     = MaterialTheme.typography.bodyLarge.copy(
                                            color      = c.onSurface,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        textAlign = TextAlign.Center
                                    )
                                } else {
                                    Row(
                                        verticalAlignment    = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.TouchApp, null,
                                            tint     = c.onSurfaceMuted.copy(alpha = 0.35f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            "Tap",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = c.onSurfaceMuted.copy(alpha = 0.40f)
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Hint — very subtle
        Row(
            verticalAlignment    = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Default.TouchApp, null, tint = c.onSurfaceMuted.copy(alpha = 0.28f), modifier = Modifier.size(14.dp))
            Text(
                "Tap each cell to reveal the answer",
                style = MaterialTheme.typography.bodySmall.copy(color = c.onSurfaceMuted.copy(alpha = 0.32f))
            )
        }
    }
}

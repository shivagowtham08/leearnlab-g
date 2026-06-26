package com.learnlab.g.ui.lesson.templates

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnlab.g.domain.model.Slide
import com.learnlab.g.ui.theme.*

@Composable
fun ObserveTemplate(slide: Slide, modifier: Modifier = Modifier) {
    val c = LocalAppColors.current

    Row(
        modifier              = modifier
            .fillMaxSize()
            .padding(horizontal = 56.dp, vertical = 40.dp),
        horizontalArrangement = Arrangement.spacedBy(52.dp),
        verticalAlignment     = Alignment.CenterVertically
    ) {
        // ── Left: question stage ──────────────────────────────────────────
        Column(
            modifier            = Modifier.weight(1.3f),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            SlideBadge(label = "OBSERVE", color = Amber500, c = c)

            Spacer(Modifier.height(24.dp))

            Text(
                slide.heading,
                style = MaterialTheme.typography.headlineLarge.copy(
                    color      = c.onSurface,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 52.sp
                )
            )

            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Amber500.copy(alpha = 0.65f))
            )

            slide.body?.let { body ->
                Spacer(Modifier.height(22.dp))
                Text(
                    body,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color      = c.onSurface.copy(alpha = 0.80f),
                        lineHeight = 36.sp
                    )
                )
            }

            Spacer(Modifier.height(32.dp))

            // "What do you notice?" prompt card
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(Amber500.copy(alpha = 0.08f))
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "What do you notice?",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color      = Amber500,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(2.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Amber500.copy(alpha = 0.70f), Amber500.copy(alpha = 0.10f))
                                )
                            )
                    )
                }
            }
        }

        // ── Right: visual stage ───────────────────────────────────────────
        Box(
            modifier         = Modifier.weight(1f).fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            ScienceOrbitAccent(
                accentColor = Amber500,
                altColor    = c.accent
            )
        }
    }
}

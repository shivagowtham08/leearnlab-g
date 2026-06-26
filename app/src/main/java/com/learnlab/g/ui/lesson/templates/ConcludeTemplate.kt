package com.learnlab.g.ui.lesson.templates

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnlab.g.domain.model.Slide
import com.learnlab.g.ui.theme.*

@Composable
fun ConcludeTemplate(slide: Slide, modifier: Modifier = Modifier) {
    val c = LocalAppColors.current

    Row(
        modifier              = modifier
            .fillMaxSize()
            .padding(horizontal = 60.dp, vertical = 44.dp),
        horizontalArrangement = Arrangement.spacedBy(60.dp),
        verticalAlignment     = Alignment.CenterVertically
    ) {
        // ── Left: heading ─────────────────────────────────────────────────
        Column(
            modifier            = Modifier.weight(0.80f),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            SlideBadge(label = "WHAT WE LEARNED", color = c.successGreen, c = c)

            Text(
                slide.heading,
                style = MaterialTheme.typography.headlineLarge.copy(
                    color      = c.onSurface,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 52.sp
                )
            )

            Box(
                modifier = Modifier
                    .width(52.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(c.successGreen, c.successGreen.copy(alpha = 0.20f))
                        )
                    )
            )
        }

        // ── Right: key points ─────────────────────────────────────────────
        Column(
            modifier            = Modifier.weight(1.20f),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            slide.points?.forEachIndexed { i, pointText ->
                ConcludePoint(index = i, text = pointText, c = c)
            }
        }
    }
}

@Composable
private fun ConcludePoint(index: Int, text: String, c: AppColors) {
    Row(
        modifier              = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(c.successGreen.copy(alpha = 0.06f))
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment     = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Numbered badge
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(c.successGreen.copy(alpha = if (c.isDark) 0.20f else 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                (index + 1).toString(),
                style = MaterialTheme.typography.labelMedium.copy(
                    color      = c.successGreen,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize   = 13.sp
                )
            )
        }

        Text(
            text     = text,
            style    = MaterialTheme.typography.bodyLarge.copy(
                color      = c.onSurface.copy(alpha = 0.88f),
                lineHeight = 32.sp
            ),
            modifier = Modifier.weight(1f)
        )
    }
}

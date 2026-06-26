package com.learnlab.g.ui.lesson.templates

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
fun PredictTemplate(slide: Slide, modifier: Modifier = Modifier) {
    val c = LocalAppColors.current
    var revealed by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 96.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Label
        Row(
            verticalAlignment    = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier             = Modifier.padding(bottom = 32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(c.accentAlt)
            )
            Text(
                "PREDICT",
                style = MaterialTheme.typography.labelLarge.copy(
                    color         = c.accentAlt,
                    fontWeight    = FontWeight.ExtraBold,
                    letterSpacing = 3.sp
                )
            )
        }

        // Question
        Text(
            slide.question ?: slide.heading,
            style     = MaterialTheme.typography.headlineLarge.copy(
                color      = c.onSurface,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 54.sp
            ),
            textAlign = TextAlign.Center,
            modifier  = Modifier.widthIn(max = 720.dp).padding(bottom = 40.dp)
        )

        // Reveal toggle
        AnimatedContent(
            targetState = revealed,
            transitionSpec = {
                (fadeIn(tween(320)) + slideInVertically(tween(320)) { it / 4 })
                    .togetherWith(fadeOut(tween(180)))
            },
            label = "reveal"
        ) { isRevealed ->
            if (isRevealed) {
                // Answer — inline, no heavy card
                Row(
                    modifier             = Modifier.widthIn(max = 640.dp),
                    verticalAlignment    = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        Icons.Default.CheckCircle, null,
                        tint     = c.successGreen,
                        modifier = Modifier.size(28.dp).padding(top = 4.dp)
                    )
                    Text(
                        slide.answer ?: "",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color      = c.successGreen,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 44.sp
                        )
                    )
                }
            } else {
                // Reveal button — solid gradient, the only decorated element on this slide
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.horizontalGradient(listOf(c.accent, c.accentAlt.copy(alpha = 0.85f)))
                        )
                        .clickable { revealed = true }
                        .padding(horizontal = 48.dp, vertical = 18.dp)
                ) {
                    Row(
                        verticalAlignment    = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Visibility, null, tint = c.bgTop, modifier = Modifier.size(20.dp))
                        Text(
                            "Tap to Reveal",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color      = c.bgTop,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                }
            }
        }
    }
}

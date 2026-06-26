package com.learnlab.g.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.learnlab.g.R

/**
 * Shared screen background.
 *
 * - [showArt] = true  → the baked science-doodle image (dark / light variant).
 *                        The soft blur is now baked into the PNG itself, so there
 *                        is zero per-frame GPU work behind the content.
 *                        Used on the landing/selection screens (Home, Subject).
 * - [showArt] = false → a plain theme gradient for content-heavy screens
 *                        (Lesson, Chapters, Settings).
 */
@Composable
fun LearnLabBackground(
    modifier: Modifier = Modifier,
    showArt: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val c = LocalAppColors.current

    Box(modifier = modifier.fillMaxSize().background(c.bgBottom)) {
        if (showArt) {
            val bg = if (c.isDark) R.drawable.bg_dark else R.drawable.bg_light
            Image(
                painter            = painterResource(bg),
                contentDescription = null,
                contentScale       = ContentScale.Crop,
                modifier           = Modifier.fillMaxSize()
            )
        } else {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(c.bgTop, c.bgBottom)))
            )
        }
        content()
    }
}

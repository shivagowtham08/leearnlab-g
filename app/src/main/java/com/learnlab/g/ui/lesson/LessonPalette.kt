package com.learnlab.g.ui.lesson

import androidx.compose.ui.graphics.Color

/**
 * Warm "focus mode" palette for the learning / lesson section.
 * Distinct from the app's blue/cyan chrome — module-wide via `internal`.
 */
internal val LessonBg      = Color(0xFF100B07)
// Matches the bundled experiment HTML's own base background (CSS --bg0 #0c0907),
// so the bottom rail blends seamlessly into an open experiment.
internal val ExperimentBg  = Color(0xFF0C0907)
internal val LessonInk     = Color(0xFFF4ECE2)
internal val LessonInkSoft = Color(0xFFC4B6A6)
internal val LessonInkMute = Color(0xFF7A6A55)
internal val LessonAmber   = Color(0xFFF5A623)
internal val LessonOrange  = Color(0xFFE8632C)
internal val LessonLine    = Color(0x1AFFC878)   // rgba(255,200,120,0.10)
internal val LessonDone    = Color(0xFF5CCB7A)

// Cool accent for the Activity worksheet — deliberately contrasts the warm Teach view.
internal val ActivityCyan     = Color(0xFF3AD2C8)
internal val ActivityCyanDeep = Color(0xFF1FA9A0)
internal val ActivityLine     = Color(0x1A3AD2C8)
internal val ActivityCard      = Color(0xFF14211F)

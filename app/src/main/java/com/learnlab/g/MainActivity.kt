package com.learnlab.g

import android.os.Bundle
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.learnlab.g.data.ThemeRepository
import com.learnlab.g.navigation.AppNavGraph
import com.learnlab.g.ui.theme.LearnLabTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var themeRepository: ThemeRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupFullscreen()
        setContent {
            val isDark by themeRepository.isDark.collectAsState()
            LearnLabTheme(isDark = isDark) {
                AppNavGraph()
            }
        }
        prewarmWebView()
    }

    /**
     * The first WebView ever created in a process loads the whole Chromium engine
     * on the UI thread — that's the big freeze the first time an HTML experiment
     * opens. Do it once here, just after the first frame, so the engine is already
     * warm by the time the teacher taps an activity. Subsequent WebViews are cheap.
     */
    private fun prewarmWebView() {
        window.decorView.post {
            runCatching {
                WebView(applicationContext).destroy()
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) setupFullscreen()
    }

    private fun setupFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}

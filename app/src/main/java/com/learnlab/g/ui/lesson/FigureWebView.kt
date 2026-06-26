package com.learnlab.g.ui.lesson

import android.annotation.SuppressLint
import android.view.View
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Hosts a small bundled HTML figure (from assets/figures/) inside a teach-slide
 * figure plate. Unlike [WebExperiment] this is intentionally minimal — no loader,
 * no exit bridge — because the figure is a light self-contained SVG scene.
 *
 * The WebView is only built once [attach] is true (after the slide's entrance
 * transition has settled), so creating it can't stall the slide-in animation.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun FigureWebView(
    assetPath: String,
    attach: Boolean,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxSize()) {
        if (attach) AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    with(settings) {
                        javaScriptEnabled = true
                        useWideViewPort = true
                        loadWithOverviewMode = true
                        allowFileAccess = true
                        allowContentAccess = true
                        builtInZoomControls = false
                        displayZoomControls = false
                        cacheMode = WebSettings.LOAD_CACHE_ELSE_NETWORK
                        // Fully offline — the SVG scene is self-contained.
                        blockNetworkLoads = true
                    }
                    isVerticalScrollBarEnabled = false
                    isHorizontalScrollBarEnabled = false
                    // Default layer = WebView's own fast GL draw path. Never force a
                    // hardware/software layer on a WebView (see note in WebExperiment.kt).
                    setLayerType(View.LAYER_TYPE_NONE, null)
                    // Matches the figure-plate gradient base so there's no flash.
                    setBackgroundColor(0xFF1A0C04.toInt())
                    tag = assetPath
                    loadUrl("file:///android_asset/$assetPath")
                }
            },
            update = { web ->
                if (web.tag != assetPath) {
                    web.tag = assetPath
                    web.loadUrl("file:///android_asset/$assetPath")
                }
            }
        )
    }
}

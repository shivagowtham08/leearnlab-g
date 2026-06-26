package com.learnlab.g.ui.lesson

import android.annotation.SuppressLint
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.learnlab.g.BuildConfig

/**
 * Fraction of the panel's native resolution at which the experiment WebView is
 * rendered before being GPU-upscaled to fill. The board is 4K; the cost of the
 * heavy 3D/WebGL experiments scales with pixel count, so 0.5 (≈a quarter of the
 * pixels) is the single biggest speed lever on the Mali-G52 — a deliberate
 * speed-over-sharpness trade. Set to 1.0 to disable. Surrounding Compose UI
 * stays full 4K. Lower this (e.g. 0.4) if the 3D scenes still aren't smooth.
 */
private const val EXPERIMENT_RENDER_SCALE = 1.0f

/**
 * Hosts a bundled HTML experiment (from assets/) inside the lesson Activity tab.
 *
 * The WebView is rendered full-size and unmodified, so its own touch/drag logic
 * works exactly as authored. Two things keep the open smooth:
 *  1. The Chromium engine is pre-warmed at app launch (see MainActivity).
 *  2. The WebView is not created until [attach] is true — i.e. until the screen's
 *     entrance animation has finished — so building it can't stall the slide-in.
 * A Compose loading overlay covers it until the page reports finished.
 *
 * @param attach when false, only the loader is shown; the WebView is built the
 *               moment this turns true (after the entrance transition settles).
 */
@SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
@Composable
fun WebExperiment(
    assetPath: String,
    attach: Boolean,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val loadingState = remember(assetPath) { mutableStateOf(true) }
    val loading by loadingState
    // Real load progress (0..100) reported by the WebView. The loader shows this
    // instead of a spinning indicator, so it never "stutters" when the WebView is
    // busy on the UI thread — it just reflects actual progress.
    val progressState = remember(assetPath) { mutableStateOf(0) }
    val progress by progressState

    // Safety net: never let the loader stick if onPageFinished is missed — but
    // only start counting once the WebView is actually attached and loading.
    LaunchedEffect(assetPath, attach) {
        if (attach) {
            delay(5000)
            loadingState.value = false
        }
    }

    Box(modifier.fillMaxSize().background(LessonBg)) {
        if (attach) AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                // Remote chrome://inspect debugging only in debug builds — never ship it on.
                if (BuildConfig.DEBUG) WebView.setWebContentsDebuggingEnabled(true)
                val web = WebView(ctx).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                    )
                    with(settings) {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        useWideViewPort = true
                        loadWithOverviewMode = true
                        allowFileAccess = true
                        allowContentAccess = true
                        // Let a file:///android_asset page fetch its own bundled assets
                        // (3D models, textures, .wasm/.bin) from file:// — needed by
                        // Three.js/GLTF loaders. Safe here: network is hard-blocked below.
                        @Suppress("DEPRECATION")
                        allowFileAccessFromFileURLs = true
                        @Suppress("DEPRECATION")
                        allowUniversalAccessFromFileURLs = true
                        mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                        mediaPlaybackRequiresUserGesture = false
                        textZoom = 100
                        builtInZoomControls = false
                        displayZoomControls = false
                        cacheMode = WebSettings.LOAD_CACHE_ELSE_NETWORK
                        // Everything is bundled in assets/ — never touch the network.
                        blockNetworkLoads = true
                    }
                    // IMPORTANT: do NOT force a hardware layer on a WebView. Forcing
                    // LAYER_TYPE_HARDWARE (or _SOFTWARE) makes the WebView render into an
                    // off-screen layer instead of drawing its GL functor straight to the
                    // window surface — on some SoCs (incl. this MediaTek panel) that drops
                    // it onto a slow/software draw path, so even trivial CSS transforms
                    // animate frame-by-frame. LAYER_TYPE_NONE = the default, fast path.
                    setLayerType(View.LAYER_TYPE_NONE, null)
                    setBackgroundColor(0xFF0A1020.toInt())
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            loadingState.value = false
                        }

                        // Serve CDN deps (React/ReactDOM/Babel UMD + three.js ES modules)
                        // that user-supplied bundles load from unpkg.com at runtime. We
                        // mirror them under assets/experiments/vendor/<unpkg-path> and hand
                        // them back locally so the app stays fully offline (blockNetworkLoads
                        // stays on; this is consulted first). The Access-Control-Allow-Origin
                        // header is required: crossorigin <script>s and ES `import`s from a
                        // file:// page are CORS requests that would otherwise be rejected.
                        override fun shouldInterceptRequest(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): WebResourceResponse? {
                            val url = request?.url ?: return null
                            if (!"unpkg.com".equals(url.host, ignoreCase = true)) return null
                            val rel = url.path?.removePrefix("/") ?: return null
                            return try {
                                val stream = ctx.assets.open("experiments/vendor/$rel")
                                val mime = when {
                                    rel.endsWith(".js") || rel.endsWith(".mjs") -> "text/javascript"
                                    rel.endsWith(".json") || rel.endsWith(".map") -> "application/json"
                                    rel.endsWith(".wasm") -> "application/wasm"
                                    rel.endsWith(".css") -> "text/css"
                                    else -> "application/octet-stream"
                                }
                                WebResourceResponse(
                                    mime, "utf-8", 200, "OK",
                                    mapOf("Access-Control-Allow-Origin" to "*"),
                                    stream
                                )
                            } catch (e: Exception) {
                                null // not mirrored -> fall through (network stays blocked)
                            }
                        }
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            progressState.value = newProgress
                        }
                    }
                    // Bridge so the experiment's in-page header exit button can
                    // leave the activity: window.LearnLab.exit()
                    addJavascriptInterface(object {
                        @android.webkit.JavascriptInterface
                        fun exit() { post { onExit() } }
                    }, "LearnLab")
                    tag = assetPath
                    // Loaded AFTER the WebView is sized to its reduced render resolution
                    // (see the layout listener) so the page lays out at the right width
                    // from the start — otherwise the later resize crops/zooms it.
                }
                // Render the WebView at a fraction of the panel's resolution, then
                // scale it back up to fill. For the heavy 3D/WebGL experiments this is
                // the biggest speed win on the Mali-G52 (cost scales with pixels) — a
                // deliberate speed-over-4K-sharpness trade. A View-level scale (NOT a
                // graphics layer) keeps WebView on its fast GL draw path, and Android
                // maps touch through the scale so drag-to-orbit / tap-to-flip stay correct.
                FrameLayout(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    addView(web)
                    val f = EXPERIMENT_RENDER_SCALE
                    var started = false
                    addOnLayoutChangeListener { _, l, t, r, b, _, _, _, _ ->
                        val vw = r - l
                        val vh = b - t
                        if (vw <= 0 || vh <= 0) return@addOnLayoutChangeListener
                        if (f < 0.999f) {
                            val tw = (vw * f).toInt()
                            val th = (vh * f).toInt()
                            val lp = web.layoutParams
                            if (lp.width != tw || lp.height != th) {
                                web.layoutParams = FrameLayout.LayoutParams(tw, th)
                                web.pivotX = 0f
                                web.pivotY = 0f
                                web.scaleX = 1f / f
                                web.scaleY = 1f / f
                            }
                        }
                        // Load only once the WebView has its final (reduced) size, so the
                        // page lays out at the right width instead of being cropped/zoomed.
                        if (!started) {
                            started = true
                            web.post { web.loadUrl("file:///android_asset/$assetPath") }
                        }
                    }
                }
            },
            update = { frame ->
                // Reuse the same WebView when the user switches experiments.
                val web = (frame as FrameLayout).getChildAt(0) as WebView
                if (web.tag != assetPath) {
                    web.tag = assetPath
                    loadingState.value = true
                    progressState.value = 0
                    web.loadUrl("file:///android_asset/$assetPath")
                }
            }
        )

        // Loader overlays the WebView until the HTML is ready, then fades out.
        AnimatedVisibility(visible = loading, exit = fadeOut()) {
            Box(
                Modifier.fillMaxSize().background(LessonBg),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "Preparing activity…",
                        style = MaterialTheme.typography.bodyMedium.copy(color = LessonInkSoft)
                    )
                    Spacer(Modifier.height(14.dp))
                    // Determinate bar driven by real load progress — no self-running
                    // animation to stutter while the WebView works on the UI thread.
                    LinearProgressIndicator(
                        progress = (progress / 100f).coerceIn(0f, 1f),
                        modifier = Modifier.width(220.dp).height(4.dp),
                        color = LessonAmber,
                        trackColor = LessonInkSoft.copy(alpha = 0.18f)
                    )
                }
            }
        }
    }
}

package com.learnlab.g.ui.lesson.battery

import android.util.Log
import android.view.SurfaceView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.filament.utils.Utils

/**
 * Native Kotlin Battery Lab — "Two cells make a battery" (Class 7, Activity 3.3).
 * Real 3D via Google Filament (no WebView / HTML / JS / three.js), Jetpack Compose for the
 * static chrome only.
 *
 * Layout (landscape 16:9):
 *
 *   +-------------------------------------------------------+
 *   | title + subtitle                           [← Back]   |
 *   +---------------------------------------+---------------+
 *   |        Filament 3D experiment         |  status card  |
 *   +---------------------------------------+---------------+
 *   |                control rail                           |
 *   +-------------------------------------------------------+
 *
 * Matches the dispatch signature used by ActivityHost: `BatteryExperiment(attach, onExit, modifier)`.
 * The heavy Filament scene is built only once [attach] is true (after the lesson's entrance
 * transition settles), mirroring [com.learnlab.g.ui.lesson.ElectricLampExperiment].
 */
@Composable
fun BatteryExperiment(
    attach: Boolean,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    embedded: Boolean = false
) {
    Box(modifier.fillMaxSize().background(Color(0xFFE9ECF1))) {
        if (attach) {
            val context = LocalContext.current
            val controller = remember { BatteryExperimentController() }
            val state = controller.state

            // Build the SurfaceView + Filament scene once; dispose with the composition.
            // Construction is guarded so a catchable failure (init, Engine.create, asset load)
            // shows an on-screen cause instead of crashing the whole app.
            val scene = remember {
                runCatching {
                    FilamentInit.ensure()
                    val sv = SurfaceView(context)
                    BatteryScene(
                        context = context,
                        surfaceView = sv,
                        onError = controller::onAssetError
                    ).also { controller.scene = it }
                }.onFailure {
                    Log.e("BatteryLab", "Battery scene construction failed", it)
                    controller.onAssetError("${it.javaClass.simpleName}: ${it.message}")
                }.getOrNull()
            }
            DisposableEffect(Unit) {
                onDispose {
                    scene?.destroy()
                    controller.scene = null
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // --- Header: only as a standalone activity. As a lesson slide (embedded) the
                //     lesson's own top bar + rail provide the title and navigation. ---
                if (!embedded) {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Two Cells Make a Battery",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF11203A)
                            )
                            Text(
                                "Class 7 Science • Electricity — connect + of one cell to − of the next so the bulb glows.",
                                fontSize = 18.sp,
                                color = Color(0xFF54637A)
                            )
                        }
                        BackButton(onExit)
                    }
                }

                // --- Middle: 3D viewport + status card ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFFEDEFF3))
                    ) {
                        if (scene != null) {
                            AndroidView(
                                factory = { scene.surfaceView },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        // Loud, non-silent error if construction or a real model load failed.
                        state.assetError?.let { err ->
                            AssetErrorOverlay(err)
                        }
                    }

                    BatteryStatusCard(
                        state = state,
                        modifier = Modifier
                            .width(340.dp)
                            .fillMaxHeight()
                    )
                }

                // --- Bottom: controls ---
                BatteryControls(
                    switchOn = state.switchOn,
                    onToggleSwitch = controller::toggleSwitch,
                    onFlipA = controller::flipCellA,
                    onFlipB = controller::flipCellB,
                    onSwap = controller::swapCells,
                    onReset = controller::resetExperiment
                )
            }
        } else if (!embedded) {
            // Pre-attach (standalone only): just the Back affordance over the lab background.
            BackButton(onExit, Modifier.align(Alignment.TopEnd).padding(24.dp))
        }
    }
}

@Composable
private fun BackButton(onExit: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color(0xFFFFFFFF))
            .border(1.dp, Color(0x33000000), RoundedCornerShape(999.dp))
            .clickable { onExit() }
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Text("← Back", color = Color(0xFF11203A), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun AssetErrorOverlay(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC1A1014)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(28.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF2A1418))
                .border(1.dp, Color(0xFFE57373), RoundedCornerShape(16.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("3D model failed to load", color = Color(0xFFFF8A80), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(
                "Real battery/bulb model could not be loaded. No placeholder is substituted.",
                color = Color(0xFFFFCDD2), fontSize = 14.sp
            )
            Text(
                message,
                color = Color(0xFFEEEEEE), fontSize = 13.sp, fontFamily = FontFamily.Monospace
            )
        }
    }
}

/** Load Filament's native JNI libs once before any raw Engine.create(). Idempotent + thread-safe. */
private object FilamentInit {
    @Volatile private var done = false
    fun ensure() {
        if (!done) {
            synchronized(this) {
                if (!done) {
                    Utils.init()
                    done = true
                }
            }
        }
    }
}

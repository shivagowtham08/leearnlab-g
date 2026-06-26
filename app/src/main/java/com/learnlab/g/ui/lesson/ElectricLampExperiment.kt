package com.learnlab.g.ui.lesson

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sceneview.Scene
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.node.CylinderNode
import io.github.sceneview.node.ModelNode
import io.github.sceneview.node.Node
import io.github.sceneview.node.SphereNode
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberNodes

private enum class LampMode { FILAMENT, LED }

/**
 * Native Kotlin replacement for the WebView "Flashlight Bulb" experiment
 * (Electric Lamp — Activities 3.4 & 3.5). No WebView / JS / three.js.
 *
 *  • FILAMENT tab → the photoreal incandescent bulb, loaded from the SAME
 *    flashlight-bulb.glb the web version used (Activity 3.4).
 *  • LED tab → a 5 mm through-hole LED built procedurally in Kotlin/Filament —
 *    dome + body + a long leg (+) and a short leg (−) (Activity 3.5).
 *
 * Rendered with SceneView (Jetpack Compose + Google's Filament PBR renderer).
 * Gestures: drag = orbit, pinch = zoom.
 */
@Composable
fun ElectricLampExperiment(
    attach: Boolean,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by remember { mutableStateOf(LampMode.FILAMENT) }
    var autoRotate by remember { mutableStateOf(true) }

    Box(modifier.fillMaxSize().background(Color(0xFF161719))) {
        // Build the (heavy) Filament scene only once the entrance transition settled.
        if (attach) {
            val engine = rememberEngine()
            val modelLoader = rememberModelLoader(engine)
            val materialLoader = rememberMaterialLoader(engine)

            // Pulled back a touch from the web's framing so the bulb isn't clipped
            // in the lesson's (short) activity viewport.
            val cameraNode = rememberCameraNode(engine) {
                position = Position(x = 0.0f, y = 0.15f, z = 3.4f)
                lookAt(Position(0.0f, 0.0f, 0.0f))
            }

            // ── Filament bulb (GLB) ──
            val bulbNode = remember {
                ModelNode(
                    modelInstance = modelLoader.createModelInstance("models/flashlight-bulb.glb"),
                    scaleToUnits = 1.1f,
                    centerOrigin = Position(0.0f, 0.0f, 0.0f)
                )
            }

            // ── Procedural 5 mm LED ──
            val ledRoot = remember {
                // Water-clear epoxy (glossy light tint) + metallic legs.
                val epoxy = materialLoader.createColorInstance(0xFF8FC7F0.toInt(), 0.0f, 0.18f, 0.7f)
                val metal = materialLoader.createColorInstance(0xFFB9BEC8.toInt(), 1.0f, 0.35f, 0.5f)

                val body = CylinderNode(
                    engine = engine, radius = 0.30f, height = 0.62f,
                    center = Position(0f, 0.06f, 0f), materialInstance = epoxy
                )
                val dome = SphereNode(
                    engine = engine, radius = 0.30f,
                    center = Position(0f, 0.37f, 0f), materialInstance = epoxy
                )
                // Flange/rim at the base of the epoxy.
                val flange = CylinderNode(
                    engine = engine, radius = 0.36f, height = 0.07f,
                    center = Position(0f, -0.26f, 0f), materialInstance = epoxy
                )
                // Anode = long leg (+), cathode = short leg (−).
                val legPlus = CylinderNode(
                    engine = engine, radius = 0.035f, height = 0.95f,
                    center = Position(0.11f, -0.74f, 0f), materialInstance = metal
                )
                val legMinus = CylinderNode(
                    engine = engine, radius = 0.035f, height = 0.66f,
                    center = Position(-0.11f, -0.60f, 0f), materialInstance = metal
                )
                Node(engine = engine).apply {
                    addChildNode(body)
                    addChildNode(dome)
                    addChildNode(flange)
                    addChildNode(legPlus)
                    addChildNode(legMinus)
                }
            }

            val childNodes = rememberNodes { add(bulbNode) }
            // Swap the visible model when the tab changes.
            remember(mode) {
                childNodes.clear()
                childNodes.add(if (mode == LampMode.FILAMENT) bulbNode else ledRoot)
                mode
            }

            val spin = remember { floatArrayOf(0f) }

            Scene(
                modifier = Modifier.fillMaxSize(),
                engine = engine,
                modelLoader = modelLoader,
                cameraNode = cameraNode,
                childNodes = childNodes,
                onFrame = {
                    if (autoRotate) {
                        spin[0] += 0.35f
                        val r = Rotation(x = 0.0f, y = spin[0], z = 0.0f)
                        if (mode == LampMode.FILAMENT) bulbNode.rotation = r else ledRoot.rotation = r
                    }
                }
            )
        }

        // ── Header (mode-aware) ──
        Column(
            modifier = Modifier.align(Alignment.TopStart).padding(start = 20.dp, top = 70.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = if (mode == LampMode.FILAMENT) "FLASHLIGHT BULB" else "LED · 5 MM",
                color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp
            )
            Text(
                text = if (mode == LampMode.FILAMENT) "glTF binary · Filament PBR · 3.8V"
                       else "procedural · through-hole · long leg = +",
                color = Color(0x99FFFFFF), fontSize = 11.sp,
                fontFamily = FontFamily.Monospace, letterSpacing = 1.sp
            )
        }

        // ── FILAMENT / LED tabs ──
        Row(
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TabPill("FILAMENT", mode == LampMode.FILAMENT) { mode = LampMode.FILAMENT }
            TabPill("LED", mode == LampMode.LED) { mode = LampMode.LED }
        }

        // ── Pause / auto-rotate (top-right) ──
        Box(
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
                .clip(RoundedCornerShape(999.dp)).background(Color(0x33FFFFFF))
                .clickable { autoRotate = !autoRotate }
                .padding(horizontal = 16.dp, vertical = 9.dp)
        ) {
            Text(if (autoRotate) "Pause" else "Auto-rotate", color = Color.White, fontSize = 13.sp)
        }

        Text(
            text = "drag to orbit · pinch to zoom",
            color = Color(0x66FFFFFF), fontSize = 11.sp, fontFamily = FontFamily.Monospace,
            modifier = Modifier.align(Alignment.BottomStart).padding(20.dp)
        )

        // ── Back → lesson ──
        Box(
            modifier = Modifier.align(Alignment.TopStart).padding(14.dp)
                .clip(RoundedCornerShape(999.dp)).background(Color(0xB8140828))
                .border(1.dp, Color(0x8C7B4EE0), RoundedCornerShape(999.dp))
                .clickable { onExit() }
                .padding(horizontal = 16.dp, vertical = 9.dp)
        ) {
            Text("← Back", color = Color(0xFFECE8FF), fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TabPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) Color(0xFFECE8FF) else Color(0x22FFFFFF))
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = if (selected) Color(0xFF161719) else Color(0xCCFFFFFF),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}

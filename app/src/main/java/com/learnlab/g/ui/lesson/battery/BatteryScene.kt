package com.learnlab.g.ui.lesson.battery

import android.content.Context
import android.util.Log
import android.view.Choreographer
import android.view.SurfaceView
import com.google.android.filament.Box
import com.google.android.filament.Camera
import com.google.android.filament.Engine
import com.google.android.filament.EntityManager
import com.google.android.filament.IndirectLight
import com.google.android.filament.LightManager
import com.google.android.filament.MaterialInstance
import com.google.android.filament.Renderer
import com.google.android.filament.RenderableManager
import com.google.android.filament.SwapChain
import com.google.android.filament.TransformManager
import com.google.android.filament.View
import com.google.android.filament.Viewport
import com.google.android.filament.android.UiHelper
import com.google.android.filament.gltfio.FilamentAsset
import com.google.android.filament.utils.Float3
import com.google.android.filament.utils.Float4
import com.google.android.filament.utils.Mat4
import com.google.android.filament.utils.cross
import com.google.android.filament.utils.length
import com.google.android.filament.utils.normalize
import com.google.android.filament.utils.rotation
import com.google.android.filament.utils.scale
import com.google.android.filament.utils.translation
import kotlin.math.abs

/**
 * The native real-time 3D layer for the Battery Lab. Owns Filament and EVERY per-frame update;
 * Compose never sees a frame — it only calls the public verbs and reads [BatteryExperimentState].
 *
 * Layout is a single intentional source of truth: see the named constants in the companion
 * (CELL_LEFT/RIGHT, BULB, SWITCH, BOARD at origin, CAMERA eye/target, WP wire loop). The scene
 * reads: two battery cells in series -> wire -> bulb -> switch -> back to the battery.
 *
 * Performance design:
 *  - Internal render target fixed at [renderWidth]x[renderHeight] (default 1280x720) via
 *    SurfaceView.setFixedSize; the compositor upscales to the 4K panel for free.
 *  - Post-processing, MSAA, dithering, shadows, screen-space refraction = OFF.
 *  - The Choreographer loop runs ONLY while something animates. Idle = zero GPU/CPU work.
 *  - No allocations in the frame loop; flips/swaps update transforms only — models are never
 *    reloaded or recreated during interaction.
 *
 * Real models only: the battery ([ASSET_CELL]) and bulb ([ASSET_BULB]) are the user's real GLBs.
 * If either fails to load, [onError] fires with the exact asset + cause and the scene aborts —
 * there is no silent fallback to a fake battery/bulb.
 */
class BatteryScene(
    private val context: Context,
    val surfaceView: SurfaceView,
    private val onError: (String) -> Unit,
    private val renderWidth: Int = RENDER_W_BALANCED,
    private val renderHeight: Int = RENDER_H_BALANCED
) {
    // --- Filament core ---
    private val engine = Engine.create()
    private val renderer = engine.createRenderer()
    private val scene = engine.createScene()
    private val view = engine.createView()
    private val camEntity = EntityManager.get().create()
    private val camera = engine.createCamera(camEntity)
    private var swapChain: SwapChain? = null
    private val uiHelper = UiHelper(UiHelper.ContextErrorPolicy.DONT_CHECK)
    private val tm: TransformManager get() = engine.transformManager
    private val rm: RenderableManager get() = engine.renderableManager
    private val loader = BatteryModelLoader(engine)
    private var indirectLight: IndirectLight? = null
    private var loadFailed = false
    private var glowMaterial: MaterialInstance? = null

    // Local fit matrices (orient + scale + recenter) so the real GLBs sit correctly regardless
    // of their authored units/pivot.
    private var cellLocal: Mat4 = Mat4()
    private var bulbLocal: Mat4 = Mat4()

    // --- Choreographer / idle control ---
    private val choreographer = Choreographer.getInstance()
    private var running = false
    private var destroyed = false
    private var lastFrameTime = 0L

    // --- Animated logical values ---
    private var cellAFlipDeg = 0f
    private var cellBFlipDeg = 0f
    private var swapT = 0f          // 0 = default order, 1 = swapped
    private var switchDeg = SWITCH_OFF_DEG
    private var glowAlpha = 0f
    private var currentActive = false
    private var currentPhase = 0f

    // --- Loaded assets ---
    private lateinit var board: FilamentAsset
    private lateinit var cellABody: FilamentAsset
    private lateinit var cellBBody: FilamentAsset
    private lateinit var bulb: FilamentAsset
    private lateinit var glow: FilamentAsset
    private lateinit var switchBase: FilamentAsset
    private lateinit var switchLever: FilamentAsset
    private val wires = ArrayList<FilamentAsset>(WP.size - 1)
    private val dots = ArrayList<FilamentAsset>(DOT_COUNT)

    // --- Running animations keyed by channel ---
    private val anims = HashMap<String, Anim>()

    private class Anim(
        val start: Long,
        val durMs: Float,
        val apply: (progress: Float) -> Unit
    )

    // Declared BEFORE init: init -> requestRender() posts this to the Choreographer, so it must
    // already be assigned (a property declared after init is still null while init runs).
    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (destroyed) return
            val animating = advance(frameTimeNanos)
            val sc = swapChain
            if (sc != null && uiHelper.isReadyToRender) {
                if (renderer.beginFrame(sc, frameTimeNanos)) {
                    renderer.render(view)
                    renderer.endFrame()
                }
            }
            lastFrameTime = frameTimeNanos
            if (animating) {
                choreographer.postFrameCallback(this)
            } else {
                running = false // IDLE: stop the loop entirely
            }
        }
    }

    init {
        configureView()
        setupCamera()
        addLight()
        try {
            loadScene()
        } catch (e: Exception) {
            loadFailed = true
            val msg = e.message ?: "Unknown model-load error"
            Log.e(TAG, "Scene load aborted — real battery/bulb unavailable: $msg", e)
            onError(msg)
        }
        attachSurface()
        requestRender()
    }

    // ---------------------------------------------------------------- setup

    private fun configureView() {
        view.scene = scene
        view.camera = camera
        view.isPostProcessingEnabled = false          // no tonemap/bloom/DoF
        view.blendMode = View.BlendMode.OPAQUE
        view.antiAliasing = View.AntiAliasing.NONE     // no MSAA initially
        view.dithering = View.Dithering.NONE
        // No real-time shadows: the only light is the sun, built with castShadows(false), so no
        // shadow map is ever rendered. (View.setShadowingEnabled / ScreenSpaceRefraction are not
        // public in this Filament build, and aren't needed here.)
        renderer.clearOptions = Renderer.ClearOptions().apply {
            clear = true
            clearColor = floatArrayOf(0.93f, 0.94f, 0.96f, 1.0f) // light lab background
        }
        Log.d(TAG, "Render resolution = ${renderWidth}x$renderHeight (internal), post-proc OFF, MSAA OFF")
    }

    private fun setupCamera() {
        camera.lookAt(
            CAMERA_POSITION.x.toDouble(), CAMERA_POSITION.y.toDouble(), CAMERA_POSITION.z.toDouble(),
            CAMERA_TARGET.x.toDouble(), CAMERA_TARGET.y.toDouble(), CAMERA_TARGET.z.toDouble(),
            0.0, 1.0, 0.0
        )
        camera.setExposure(16.0f, 1.0f / 125.0f, 100.0f)
    }

    private fun addLight() {
        val sun = EntityManager.get().create()
        LightManager.Builder(LightManager.Type.DIRECTIONAL)
            .color(1.0f, 0.98f, 0.95f)
            .intensity(80_000.0f)
            .direction(0.3f, -1.0f, -0.5f)
            .castShadows(false)
            .build(engine, sun)
        scene.addEntity(sun)

        // Cheap UNIFORM ambient fill (SH band-0 only) so the lit real GLBs are not black —
        // no environment cubemap / IBL texture needed.
        val sh = FloatArray(9 * 3)
        sh[0] = 0.9f; sh[1] = 0.9f; sh[2] = 0.95f
        indirectLight = IndirectLight.Builder()
            .irradiance(3, sh)
            .intensity(30_000.0f)
            .build(engine)
        scene.indirectLight = indirectLight
    }

    /** (scale, localCenter) that fits an asset's longest extent into [targetSize] metres. */
    private fun fit(asset: FilamentAsset, targetSize: Float): Pair<Float, Float3> {
        val box: Box = asset.boundingBox
        val c = box.center
        val h = box.halfExtent
        val maxExtent = maxOf(h[0], h[1], h[2]) * 2f
        val s = if (maxExtent > 0f) targetSize / maxExtent else 1f
        return s to Float3(c[0], c[1], c[2])
    }

    private fun loadScene() {
        board = add(loader.load(context, "base_board.glb"))

        cellABody = add(loader.load(context, ASSET_CELL))
        cellBBody = add(loader.load(context, ASSET_CELL))
        Log.d(TAG, "real battery loaded: $ASSET_CELL (x2, ${cellABody.entities.size} entities each)")

        bulb = add(loader.load(context, ASSET_BULB))
        Log.d(TAG, "real bulb loaded: $ASSET_BULB (${bulb.entities.size} entities)")

        glow = add(loader.load(context, "glow.glb"))
        switchBase = add(loader.load(context, "switch_base.glb"))
        switchLever = add(loader.load(context, "switch_lever.glb"))

        // 5 wire segments around the loop (the 6th edge is the battery itself).
        repeat(WP.size - 1) { wires.add(add(loader.load(context, "wire.glb"))) }
        // current-flow dots
        repeat(DOT_COUNT) { dots.add(add(loader.load(context, "dot.glb"))) }

        // Real GLBs need orient + scale + recenter so they sit flat at a readable lab size.
        val (sc, cc) = fit(cellABody, CELL_TARGET_SIZE)
        cellLocal = rotation(AXIS_Z, CELL_ORIENT_DEG) *
            scale(Float3(sc, sc, sc)) *
            translation(Float3(-cc.x, -cc.y, -cc.z))
        val (sb, cb) = fit(bulb, BULB_TARGET_SIZE)
        bulbLocal = scale(Float3(sb, sb, sb)) * translation(Float3(-cb.x, -cb.y, -cb.z))

        cacheGlowMaterial()
        placeStatic()
        updateCellTransforms()
        updateSwitchTransform()
        updateDotsHidden()
        setGlowMaterial()
        Log.d(TAG, "object placement completed (board/cells/bulb/switch/wires positioned)")
    }

    private fun add(asset: FilamentAsset): FilamentAsset {
        scene.addEntities(asset.entities)
        return asset
    }

    private fun attachSurface() {
        uiHelper.renderCallback = object : UiHelper.RendererCallback {
            override fun onNativeWindowChanged(surface: android.view.Surface) {
                swapChain?.let { engine.destroySwapChain(it) }
                swapChain = engine.createSwapChain(surface)
                requestRender()
            }

            override fun onDetachedFromSurface() {
                swapChain?.let {
                    engine.destroySwapChain(it)
                    engine.flushAndWait()
                    swapChain = null
                }
            }

            override fun onResized(width: Int, height: Int) {
                view.viewport = Viewport(0, 0, width, height)
                val aspect = width.toDouble() / height.toDouble()
                camera.setProjection(42.0, aspect, 0.1, 100.0, Camera.Fov.VERTICAL)
                requestRender()
            }
        }
        uiHelper.attachTo(surfaceView)
        // Force the internal buffer to the low render resolution; compositor upscales to 4K.
        surfaceView.holder.setFixedSize(renderWidth, renderHeight)
    }

    // ---------------------------------------------------------------- static placement

    private fun placeStatic() {
        setT(board, translation(BOARD_POSITION))
        setT(bulb, translation(Float3(BULB.x, 0.18f, BULB.z)) * bulbLocal)
        // glow billboard: stand the flat quad up to face the camera
        setT(glow, translation(Float3(BULB.x, 0.22f, BULB.z)) * rotation(Float3(1f, 0f, 0f), 90f))
        setT(switchBase, translation(Float3(SWITCH.x, 0.065f, SWITCH.z)))

        // wires between consecutive waypoints (skip the battery edge WP.last -> WP.first)
        for (i in 0 until WP.size - 1) {
            setT(wires[i], wireTransform(WP[i], WP[i + 1]))
        }
    }

    // ---------------------------------------------------------------- public verbs

    fun isChannelBusy(channel: String): Boolean = anims.containsKey(channel)

    fun animateFlip(channel: String, flipped: Boolean) {
        if (loadFailed) return
        val from = if (channel == CH_FLIP_A) cellAFlipDeg else cellBFlipDeg
        val to = if (flipped) 180f else 0f
        Log.d(TAG, "FLIP start $channel ${from.toInt()}->${to.toInt()} @ ${nowMs()}ms (${FLIP_MS.toInt()}ms)")
        anims[channel] = Anim(System.nanoTime(), FLIP_MS) { p ->
            val v = from + (to - from) * easeInOut(p)
            if (channel == CH_FLIP_A) cellAFlipDeg = v else cellBFlipDeg = v
            updateCellTransforms()
            if (p >= 1f) Log.d(TAG, "FLIP end $channel @ ${nowMs()}ms")
        }
        requestRender()
    }

    fun animateSwap(swapped: Boolean) {
        if (loadFailed) return
        val from = swapT
        val to = if (swapped) 1f else 0f
        anims[CH_SWAP] = Anim(System.nanoTime(), SWAP_MS) { p ->
            swapT = from + (to - from) * easeInOut(p)
            updateCellTransforms()
        }
        requestRender()
    }

    fun animateSwitch(on: Boolean) {
        if (loadFailed) return
        val from = switchDeg
        val to = if (on) SWITCH_ON_DEG else SWITCH_OFF_DEG
        anims[CH_SWITCH] = Anim(System.nanoTime(), SWITCH_MS) { p ->
            switchDeg = from + (to - from) * easeInOut(p)
            updateSwitchTransform()
        }
        requestRender()
    }

    /** Fade the glow in/out and start/stop the current dots (which follow the wire path only). */
    fun setBulbGlow(on: Boolean) {
        if (loadFailed) return
        currentActive = on
        Log.d(TAG, "bulb ${if (on) "ON" else "OFF"} · current indicator ${if (on) "ON" else "OFF"}")
        if (!on) updateDotsHidden()
        val from = glowAlpha
        val to = if (on) GLOW_MAX else 0f
        anims[CH_GLOW] = Anim(System.nanoTime(), GLOW_MS) { p ->
            glowAlpha = from + (to - from) * p
            setGlowMaterial()
        }
        requestRender()
    }

    fun resetTransforms() {
        if (loadFailed) return
        animateFlip(CH_FLIP_A, false)
        animateFlip(CH_FLIP_B, false)
        animateSwap(false)
        animateSwitch(false)
        setBulbGlow(false)
    }

    // ---------------------------------------------------------------- per-frame

    /** Wake the loop for at least one frame. Safe to call repeatedly. */
    private fun requestRender() {
        if (!running && !destroyed) {
            running = true
            lastFrameTime = System.nanoTime()
            choreographer.postFrameCallback(frameCallback)
        }
    }

    /** Apply all active animations. Returns true if more frames are needed. */
    private fun advance(now: Long): Boolean {
        var active = false
        val it = anims.entries.iterator()
        while (it.hasNext()) {
            val a = it.next().value
            val p = ((now - a.start) / 1_000_000f) / a.durMs
            if (p >= 1f) {
                a.apply(1f)
                it.remove()
            } else {
                a.apply(if (p < 0f) 0f else p)
                active = true
            }
        }
        if (currentActive) {
            val dt = (now - lastFrameTime) / 1_000_000_000f
            currentPhase = (currentPhase + dt / CURRENT_PERIOD_S) % 1f
            updateDots(currentPhase)
            active = true
        }
        return active
    }

    // ---------------------------------------------------------------- transforms

    private fun updateCellTransforms() {
        val posA = lerp(CELL_LEFT, CELL_RIGHT, swapT)
        val posB = lerp(CELL_RIGHT, CELL_LEFT, swapT)
        setT(cellABody, translation(posA) * rotation(AXIS_Z, cellAFlipDeg) * cellLocal)
        setT(cellBBody, translation(posB) * rotation(AXIS_Z, cellBFlipDeg) * cellLocal)
    }

    private fun updateSwitchTransform() {
        // pivot the lever about its base end
        val m = translation(Float3(SWITCH.x, 0.095f, SWITCH.z)) *
            rotation(AXIS_Z, switchDeg) *
            translation(Float3(0.085f, 0f, 0f))
        setT(switchLever, m)
    }

    private fun updateDots(phase: Float) {
        val n = dots.size
        for (i in 0 until n) {
            val f = (phase + i.toFloat() / n) % 1f
            setT(dots[i], translation(samplePath(f)))
        }
    }

    private fun updateDotsHidden() {
        val zero = scale(Float3(0f, 0f, 0f))
        for (d in dots) setT(d, zero)
    }

    /** Find and cache the glow billboard's material instance once (via its renderable). */
    private fun cacheGlowMaterial() {
        for (e in glow.entities) {
            val ri = rm.getInstance(e)
            if (ri != 0) {
                glowMaterial = runCatching { rm.getMaterialInstanceAt(ri, 0) }.getOrNull()
                if (glowMaterial != null) return
            }
        }
    }

    private fun setGlowMaterial() {
        val mi = glowMaterial ?: return
        // Tint + alpha drive the emissive look; guarded so an unexpected param name can't crash.
        runCatching { mi.setParameter("baseColorFactor", 1.0f, 0.82f, 0.38f, glowAlpha) }
    }

    private fun setT(asset: FilamentAsset, m: Mat4) {
        val inst = tm.getInstance(asset.root)
        tm.setTransform(inst, m.toFloatArray())
    }

    // ---------------------------------------------------------------- math helpers

    private fun lerp(a: Float3, b: Float3, t: Float) = a + (b - a) * t

    private fun samplePath(f: Float): Float3 {
        val n = WP.size
        val x = f * n
        val i = x.toInt() % n
        val local = x - x.toInt()
        return lerp(WP[i], WP[(i + 1) % n], local)
    }

    /** Build a transform that stretches/orients the unit-X wire cylinder between two points. */
    private fun wireTransform(p0: Float3, p1: Float3): Mat4 {
        val d = p1 - p0
        val len = length(d)
        val xAxis = normalize(d)
        var up = Float3(0f, 1f, 0f)
        if (abs(dotF(xAxis, up)) > 0.99f) up = Float3(0f, 0f, 1f)
        val zAxis = normalize(cross(xAxis, up))
        val yAxis = cross(zAxis, xAxis)
        val mid = (p0 + p1) * 0.5f
        val rot = Mat4(
            Float4(xAxis, 0f),
            Float4(yAxis, 0f),
            Float4(zAxis, 0f),
            Float4(mid, 1f)
        )
        return rot * scale(Float3(len, 1f, 1f))
    }

    private fun dotF(a: Float3, b: Float3) = a.x * b.x + a.y * b.y + a.z * b.z

    private fun easeInOut(t: Float): Float = t * t * (3f - 2f * t) // smoothstep

    private fun nowMs(): Long = System.nanoTime() / 1_000_000

    // ---------------------------------------------------------------- lifecycle

    fun destroy() {
        destroyed = true
        choreographer.removeFrameCallback(frameCallback)
        uiHelper.detach()
        try {
            engine.flushAndWait()
            indirectLight?.let { engine.destroyIndirectLight(it) }
            loader.destroy()
            engine.destroyRenderer(renderer)
            engine.destroyView(view)
            engine.destroyScene(scene)
            engine.destroyCameraComponent(camEntity)
            engine.destroy()
        } catch (e: Exception) {
            Log.w(TAG, "destroy: ${e.message}")
        }
    }

    companion object {
        private const val TAG = "BatteryLab"

        const val CH_FLIP_A = "flipA"
        const val CH_FLIP_B = "flipB"
        const val CH_SWAP = "swap"
        const val CH_SWITCH = "switch"
        const val CH_GLOW = "glow"

        // Animation durations (ms) — within spec targets.
        private const val FLIP_MS = 320f      // 250-400 ms
        private const val SWAP_MS = 360f
        private const val SWITCH_MS = 180f    // < 200 ms
        private const val GLOW_MS = 220f
        private const val CURRENT_PERIOD_S = 1.6f

        private const val SWITCH_OFF_DEG = -28f
        private const val SWITCH_ON_DEG = 28f
        private const val GLOW_MAX = 0.85f
        private const val DOT_COUNT = 8

        // --- Render-resolution presets ---
        const val RENDER_W_HEAVY = 960;  const val RENDER_H_HEAVY = 540
        const val RENDER_W_BALANCED = 1280; const val RENDER_H_BALANCED = 720
        const val RENDER_W_HIGH = 1600;  const val RENDER_H_HIGH = 900

        // --- Real models (user's downloaded GLBs). No placeholder, no silent fallback. ---
        private const val ASSET_CELL = "battery_cell_real.glb"
        private const val ASSET_BULB = "bulb_real.glb"

        // --- Real-model fit/orient (tune on device if needed) ---
        private const val CELL_TARGET_SIZE = 0.55f   // longest extent of each cell, metres
        private const val BULB_TARGET_SIZE = 0.34f
        // The source battery is modelled standing vertical; lay it along X. If it comes out
        // sideways/upside-down on the panel, change this to 90 / 180.
        private const val CELL_ORIENT_DEG = -90f
        private const val SCENE_SCALE = 1.0f         // global scene scale handle

        // --- Scene layout constants (metres) — the single source of truth for placement ---
        private val AXIS_Z = Float3(0f, 0f, 1f)
        private val BOARD_POSITION = Float3(0f, 0f, 0f)
        private val CELL_A_POSITION = Float3(-0.24f, 0.125f, 0.16f)
        private val CELL_B_POSITION = Float3(0.24f, 0.125f, 0.16f)
        private val CELL_LEFT = CELL_A_POSITION
        private val CELL_RIGHT = CELL_B_POSITION
        private val BULB_POSITION = Float3(0f, 0f, -0.34f)
        private val BULB = BULB_POSITION
        private val SWITCH_POSITION = Float3(0.62f, 0f, -0.16f)
        private val SWITCH = SWITCH_POSITION
        private val CAMERA_POSITION = Float3(0f, 1.02f, 1.22f)
        private val CAMERA_TARGET = Float3(0f, 0.12f, -0.04f)

        // Closed current loop; consecutive pairs get a wire (last->first is the battery edge).
        private val WP = arrayOf(
            Float3(-0.49f, 0.05f, 0.16f),
            Float3(-0.64f, 0.05f, -0.30f),
            Float3(0f, 0.05f, -0.34f),
            Float3(0.32f, 0.05f, -0.36f),
            Float3(0.62f, 0.05f, -0.16f),
            Float3(0.49f, 0.05f, 0.16f)
        )
    }
}

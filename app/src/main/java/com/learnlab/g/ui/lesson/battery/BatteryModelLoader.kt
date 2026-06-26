package com.learnlab.g.ui.lesson.battery

import android.content.Context
import android.util.Log
import com.google.android.filament.Engine
import com.google.android.filament.gltfio.AssetLoader
import com.google.android.filament.gltfio.FilamentAsset
import com.google.android.filament.gltfio.ResourceLoader
import com.google.android.filament.gltfio.UbershaderProvider
import java.nio.ByteBuffer

/**
 * Loads .glb assets from `assets/battery/` ONCE at scene init — never during interaction.
 *
 *  - gltfio's [UbershaderProvider] means no precompiled `.filamat` packages are needed.
 *    Simple props (board/wire/switch) are unlit; the real battery/bulb are lit PBR and
 *    resolve through the same ubershader.
 *  - Every call returns a fresh [FilamentAsset]; loading one file twice (two cells, five
 *    wire segments) yields independent, separately-transformable assets.
 *  - Failures are LOUD: the exact file name + cause is logged and re-thrown. There is no
 *    silent fallback — the caller decides how to surface a missing real model.
 */
class BatteryModelLoader(
    private val engine: Engine
) {
    private val assetLoader = AssetLoader(engine, UbershaderProvider(engine), engine.entityManager)
    private val resourceLoader = ResourceLoader(engine)

    /** Read `assets/battery/<fileName>` into a direct ByteBuffer and build the GPU asset. */
    fun load(context: Context, fileName: String): FilamentAsset {
        val path = "$ASSET_DIR/$fileName"
        try {
            val bytes = context.assets.open(path).use { it.readBytes() }
            val buffer = ByteBuffer.allocateDirect(bytes.size).apply {
                put(bytes)
                rewind()
            }
            val asset = assetLoader.createAsset(buffer)
                ?: error("AssetLoader returned null (corrupt or unsupported glTF)")
            // GLBs embed their geometry/textures, so this resolves synchronously.
            resourceLoader.loadResources(asset)
            asset.releaseSourceData() // free the parsed glTF; keep only GPU resources
            return asset
        } catch (e: Exception) {
            // Exact, actionable error — no fake model is substituted.
            Log.e(TAG, "ASSET LOAD FAILED: $path — ${e.javaClass.simpleName}: ${e.message}", e)
            throw IllegalStateException("Failed to load battery-lab asset '$path': ${e.message}", e)
        }
    }

    fun destroy() {
        resourceLoader.destroy()
        assetLoader.destroy()
    }

    companion object {
        private const val TAG = "BatteryLab"
        private const val ASSET_DIR = "battery"
    }
}

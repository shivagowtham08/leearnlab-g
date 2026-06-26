package com.learnlab.g.ui.lesson.battery

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Owns the experiment LOGIC and the single piece of Compose-observable state.
 *
 * Threading / performance contract:
 *  - Button taps call these on the UI thread. They are O(1): update the data class, recompute
 *    the circuit, and kick a SHORT animation on the scene. Models are never reloaded and
 *    entities are never recreated during interaction — only transforms are updated.
 *  - Logical state (bulb / voltage / message) updates IMMEDIATELY so the status card and glow
 *    react within one frame. The 3D flip plays out over 250-400 ms independently.
 *  - Repeated taps on a cell that is mid-flip are ignored; taps on a different control are honoured.
 */
class BatteryExperimentController {

    /** The ONLY thing Compose recomposes on. */
    var state by mutableStateOf(BatteryExperimentState())
        private set

    /** Set by the host composable once the Filament scene is created. */
    var scene: BatteryScene? = null

    fun toggleSwitch() {
        logTap("toggleSwitch")
        val on = !state.switchOn
        state = state.copy(switchOn = on)
        recompute()
        scene?.animateSwitch(on)
        pushGlow()
    }

    fun flipCellA() {
        logTap("flipCellA")
        if (scene?.isChannelBusy(BatteryScene.CH_FLIP_A) == true) {
            Log.d(TAG, "flipCellA ignored — already flipping")
            return
        }
        val flipped = !state.cellAFlipped
        state = state.copy(cellAFlipped = flipped)
        recompute()
        scene?.animateFlip(BatteryScene.CH_FLIP_A, flipped)
        pushGlow()
    }

    fun flipCellB() {
        logTap("flipCellB")
        if (scene?.isChannelBusy(BatteryScene.CH_FLIP_B) == true) {
            Log.d(TAG, "flipCellB ignored — already flipping")
            return
        }
        val flipped = !state.cellBFlipped
        state = state.copy(cellBFlipped = flipped)
        recompute()
        scene?.animateFlip(BatteryScene.CH_FLIP_B, flipped)
        pushGlow()
    }

    fun swapCells() {
        logTap("swapCells")
        if (scene?.isChannelBusy(BatteryScene.CH_SWAP) == true) return
        val swapped = !state.cellsSwapped
        state = state.copy(cellsSwapped = swapped)
        recompute()
        scene?.animateSwap(swapped)
        pushGlow()
    }

    fun resetExperiment() {
        logTap("resetExperiment")
        state = state.copy(
            switchOn = false,
            cellAFlipped = false,
            cellBFlipped = false,
            cellsSwapped = false
        )
        scene?.resetTransforms()
        recompute()
        pushGlow()
    }

    /** Surface a model-load error into the observable state (shown by the host overlay). */
    fun onAssetError(message: String) {
        state = state.copy(assetError = message)
    }

    /** Recompute bulb / voltage / message purely from the current orientation + switch. */
    private fun recompute() {
        val s = state
        val bulbOn = s.switchOn && s.cellsAiding
        val voltageText: String
        val message: String
        when {
            !s.switchOn -> {
                voltageText = "Circuit open"
                message = "Switch is OFF. Turn it ON to test the circuit."
            }
            s.cellsAiding -> {
                voltageText = "3 V"
                message = "Correct! + of one cell meets − of the next. The bulb glows."
            }
            else -> {
                voltageText = "0 V"
                message = "One cell is reversed. The cells oppose each other — no glow."
            }
        }
        state = s.copy(bulbOn = bulbOn, voltageText = voltageText, statusMessage = message)
    }

    /** Tell the scene the target glow state; it fades the emissive billboard. */
    private fun pushGlow() {
        scene?.setBulbGlow(state.bulbOn)
    }

    private fun logTap(name: String) {
        Log.d(TAG, "TAP $name @ ${System.nanoTime() / 1_000_000}ms")
    }

    companion object { private const val TAG = "BatteryLab" }
}

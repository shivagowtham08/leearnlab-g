package com.learnlab.g.ui.lesson.battery

/**
 * Immutable snapshot of the experiment. Compose observes ONE State holding this object
 * (see [BatteryExperimentController]); the per-frame 3D animation never touches Compose —
 * it lives entirely inside [BatteryScene].
 *
 * Cell orientation model
 * ----------------------
 * Each cell has a `flipped` boolean. A cell that is NOT flipped sits in its correct default
 * orientation (its + terminal points toward the next cell in series).
 *
 *  - Both cells aligned the same way (both flipped OR both not) -> they AID -> 3 V -> bulb can glow.
 *  - Exactly one cell flipped -> the cells OPPOSE -> 0 V -> bulb off.
 *
 * `cellsSwapped` only exchanges the two cells' positions on the board; for two identical cells
 * it does not change the aiding/opposing result. It is kept as a teaching control.
 */
data class BatteryExperimentState(
    val switchOn: Boolean = false,
    val cellAFlipped: Boolean = false,
    val cellBFlipped: Boolean = false,
    val cellsSwapped: Boolean = false,
    val bulbOn: Boolean = false,
    val voltageText: String = "Circuit open",
    val statusMessage: String = "Switch is OFF. Turn it ON to test the circuit.",
    val assetError: String? = null
) {
    /** True when both cells point the same way and therefore add up in series. */
    val cellsAiding: Boolean get() = (cellAFlipped == cellBFlipped)

    companion object {
        /** Voltage of one dry cell. Two aiding cells in series -> 2 x 1.5 = 3 V. */
        const val CELL_VOLTAGE = 1.5
    }
}

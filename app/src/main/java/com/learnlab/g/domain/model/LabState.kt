package com.learnlab.g.domain.model

data class MagnetismLabState(
    val magnetX: Float = 200f,
    val magnetY: Float = 300f,
    val magnetFlipped: Boolean = false,
    val targetObject: MagnetTarget = MagnetTarget.IRON_NAIL,
    val attractionActive: Boolean = false,
    val compassNeedleAngle: Float = 0f,
    val showConclusion: Boolean = false,
    val conclusionText: String = "",
    val showLabels: Boolean = true
)

enum class MagnetTarget(val label: String, val magnetic: Boolean) {
    IRON_NAIL("Iron Nail", true),
    STEEL_PAPERCLIP("Steel Paperclip", true),
    WOOD("Wood", false),
    GLASS("Glass", false),
    COPPER_COIN("Copper Coin", false)
}

package com.learnlab.g.ui.lab

import androidx.lifecycle.ViewModel
import com.learnlab.g.domain.model.MagnetismLabState
import com.learnlab.g.domain.model.MagnetTarget
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import kotlin.math.atan2
import kotlin.math.sqrt

@HiltViewModel
class VirtualLabViewModel @Inject constructor() : ViewModel() {

    private val _state = MutableStateFlow(MagnetismLabState())
    val state: StateFlow<MagnetismLabState> = _state

    fun loadLab(@Suppress("UNUSED_PARAMETER") labId: String) {
        _state.value = MagnetismLabState()
    }

    fun moveMagnet(x: Float, y: Float) {
        val s = _state.value
        val tx = 600f; val ty = 300f
        val dist = sqrt((x - tx) * (x - tx) + (y - ty) * (y - ty))
        val attracted = s.targetObject.magnetic && dist < 200f
        val compassAngle = if (dist < 350f) Math.toDegrees(atan2((y - ty).toDouble(), (x - tx).toDouble())).toFloat() else 0f
        val triggerConclusion = attracted && !s.showConclusion
        _state.value = s.copy(
            magnetX = x, magnetY = y,
            attractionActive = attracted,
            compassNeedleAngle = compassAngle,
            showConclusion = triggerConclusion || s.showConclusion,
            conclusionText = if (triggerConclusion) conclusionFor(s.targetObject) else s.conclusionText
        )
    }

    fun flipMagnet() { _state.value = _state.value.copy(magnetFlipped = !_state.value.magnetFlipped) }

    fun selectTarget(t: MagnetTarget) { _state.value = _state.value.copy(targetObject = t, attractionActive = false, showConclusion = false) }

    fun toggleLabels() { _state.value = _state.value.copy(showLabels = !_state.value.showLabels) }

    fun reset() { _state.value = MagnetismLabState() }

    fun dismissConclusion() { _state.value = _state.value.copy(showConclusion = false) }

    private fun conclusionFor(t: MagnetTarget) = when (t) {
        MagnetTarget.IRON_NAIL       -> "Iron is magnetic — attracted to the magnet!"
        MagnetTarget.STEEL_PAPERCLIP -> "Steel (iron alloy) is magnetic — attracted!"
        MagnetTarget.WOOD            -> "Wood is non-magnetic — no attraction."
        MagnetTarget.GLASS           -> "Glass is non-magnetic — no attraction."
        MagnetTarget.COPPER_COIN     -> "Copper is non-magnetic — no attraction."
    }
}

package com.learnlab.g.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Slide(
    val template: String,
    val heading: String,
    val body: String? = null,
    val imageCaption: String? = null,   // when present → show image placeholder
    val image: String? = null,          // drawable resource name → show real image instead of placeholder
    val figure: String? = null,         // html asset under assets/figures/ → interactive animated figure
    val wide: Boolean = false,          // true → 16:9 layout (figure on top, text below)
    val question: String? = null,
    val answer: String? = null,
    val rows: List<TableRow>? = null,
    val points: List<String>? = null,
    val experiment: String? = null,     // template "experiment" → native 3D lab id (e.g. "battery"),
                                        // rendered inline as a full-stage slide (no WebView)
    val section: String = "teach"       // "activity" → shown in the Activity tab, not Teach
)

@Serializable
data class TableRow(
    val label: String,
    val cells: List<String>
)

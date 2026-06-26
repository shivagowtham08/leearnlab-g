package com.learnlab.g.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class LessonContent(
    val classId: String,
    val subject: String,
    val chapter: String,
    val topic: String,
    val topicId: String,
    val slides: List<Slide>,
    val labId: String? = null,
    val experiment: String? = null,   // "litmus" | "indicators" | "neutralisation" → interactive Activity lab
    // Teach-slide index AFTER which the activity (✦) appears in the rail/flow.
    // null → activity sits after the LAST teach slide (default). Set e.g. 2 to place
    // the experiment mid-topic (after the 3rd slide), so a result table can follow it.
    val activityAfterSlide: Int? = null,
    val summary: List<String> = emptyList()
)

@Serializable
data class Chapter(
    val id: String,
    val number: Int,
    val name: String,
    val topics: List<TopicMeta>
)

@Serializable
data class TopicMeta(
    val id: String,
    val name: String,
    val estimatedMinutes: Int = 15,
    val labId: String? = null,
    val code: String = "",        // hierarchical label shown in the rail, e.g. "1.1", "2", "3.1"
    val section: String = ""       // main-topic this subtopic belongs to, e.g. "Nature — Our Science Laboratory"
)

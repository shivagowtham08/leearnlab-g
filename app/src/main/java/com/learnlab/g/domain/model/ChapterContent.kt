package com.learnlab.g.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonClassDiscriminator
import kotlinx.serialization.json.JsonObject

@Serializable
data class ChapterContent(
    val id: String,
    val schemaVersion: Int = 1,
    val grade: Int,
    val subject: String,
    val chapter: ChapterMeta,
    val estimatedMinutes: Int = 0,
    val learningOutcomes: List<String> = emptyList(),
    val blocks: List<Block> = emptyList()
)

@Serializable
data class ChapterMeta(
    val number: Int,
    val title: String,
    val subtitle: String? = null,
    val ncertReference: String? = null
)

@Serializable
@JsonClassDiscriminator("type")
sealed class Block

// ── Text & narrative ──────────────────────────────────────────────────────────

@Serializable @SerialName("paragraph")
data class ParagraphBlock(val body: String) : Block()

@Serializable @SerialName("speechBubble")
data class SpeechBubbleBlock(val speakerId: String, val body: String) : Block()

@Serializable @SerialName("quotation")
data class QuotationBlock(val body: String, val attribution: String? = null) : Block()

@Serializable @SerialName("sanskritShloka")
data class SanskritShlokaBlock(
    val devanagari: String,
    val transliteration: String,
    val translation: String,
    val attribution: String? = null
) : Block()

// ── Structure ─────────────────────────────────────────────────────────────────

@Serializable @SerialName("sectionHeader")
data class SectionHeaderBlock(
    val number: String,
    val title: String,
    val anchor: String? = null
) : Block()

@Serializable @SerialName("storyFrame")
data class StoryFrameBlock(
    val scene: String,
    val characters: List<String> = emptyList(),
    val imageRef: String? = null
) : Block()

// ── Vocabulary ────────────────────────────────────────────────────────────────

@Serializable @SerialName("keyTerm")
data class KeyTermBlock(val term: String, val definition: String) : Block()

@Serializable @SerialName("keywordCloud")
data class KeywordCloudBlock(val title: String, val terms: List<String>) : Block()

// ── Callouts & info boxes ─────────────────────────────────────────────────────

@Serializable @SerialName("callout")
data class CalloutBlock(
    val tone: String,
    val title: String? = null,
    val body: String
) : Block()

@Serializable @SerialName("doYouKnow")
data class DoYouKnowBlock(
    val id: String,
    val title: String,
    val body: String,
    val images: List<DoYouKnowImage> = emptyList()
) : Block()

@Serializable
data class DoYouKnowImage(val asset: String, val caption: String)

@Serializable @SerialName("moreToKnow")
data class MoreToKnowBlock(
    val id: String,
    val title: String,
    val body: String,
    val image: String? = null,
    val imageCaption: String? = null
) : Block()

// ── Activities ────────────────────────────────────────────────────────────────

@Serializable @SerialName("activity")
data class ActivityBlock(
    val experimentId: String? = null,
    val ncertReference: String? = null,
    val title: String,
    val intro: String,
    val placement: String = "inline",
    val estimatedMinutes: Int = 0,
    val kind: String = "classroom",
    val tables: List<ActivityTable> = emptyList()
) : Block()

@Serializable
data class ActivityTable(
    val caption: String,
    val headers: List<String>,
    val exampleRows: List<List<String>> = emptyList()
)

// ── Figures & visuals ─────────────────────────────────────────────────────────

@Serializable @SerialName("figure")
data class FigureBlock(
    val id: String,
    val assetType: String,
    val asset: String,
    val caption: String,
    val altText: String? = null,
    val hotspots: List<Hotspot> = emptyList(),
    val capabilities: JsonObject = JsonObject(emptyMap())
) : Block()

@Serializable
data class Hotspot(
    val id: String,
    val x: Double,
    val y: Double,
    val label: String,
    val blurb: String
)

@Serializable @SerialName("figureCollage")
data class FigureCollageBlock(
    val id: String,
    val asset: String,
    val caption: String,
    val altText: String? = null,
    val circles: List<CollageCircle> = emptyList()
) : Block()

@Serializable
data class CollageCircle(
    val id: String,
    val x: Double,
    val y: Double,
    val label: String,
    val moves: String? = null,
    val parts: String? = null
)

@Serializable @SerialName("sideBySideCompare")
data class SideBySideCompareBlock(
    val id: String,
    val caption: String? = null,
    val leftImage: String,
    val leftLabel: String,
    val leftBlurb: String,
    val rightImage: String,
    val rightLabel: String,
    val rightBlurb: String
) : Block()

@Serializable @SerialName("imageWithCallout")
data class ImageWithCalloutBlock(
    val id: String,
    val asset: String,
    val caption: String,
    val side: String = "left"
) : Block()

// ── Tables ────────────────────────────────────────────────────────────────────

@Serializable @SerialName("tableBlock")
data class TableBlock(
    val caption: String,
    val headers: List<String>,
    val rows: List<List<String>>
) : Block()

// ── People & stories ──────────────────────────────────────────────────────────

@Serializable @SerialName("knowScientist")
data class KnowScientistBlock(
    val id: String,
    val name: String,
    val dates: String,
    val portraitAsset: String? = null,
    val biography: String,
    val fields: List<String> = emptyList()
) : Block()

@Serializable @SerialName("successStory")
data class SuccessStoryBlock(
    val id: String,
    val title: String,
    val imageAsset: String? = null,
    val body: String,
    val highlight: String? = null
) : Block()

// ── End-of-chapter ────────────────────────────────────────────────────────────

@Serializable @SerialName("summary")
data class SummaryBlock(val title: String, val points: List<String>) : Block()

@Serializable @SerialName("exercise")
data class ExerciseBlock(
    val id: String,
    val number: String,
    val engine: String,
    val prompt: String,
    val config: JsonObject = JsonObject(emptyMap())
) : Block()

@Serializable @SerialName("learningFurther")
data class LearningFurtherBlock(
    val title: String,
    val projects: List<LearningProject> = emptyList()
) : Block()

@Serializable
data class LearningProject(val id: String, val body: String)

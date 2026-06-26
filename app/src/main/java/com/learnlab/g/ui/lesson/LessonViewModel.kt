package com.learnlab.g.ui.lesson

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnlab.g.domain.model.LessonContent
import com.learnlab.g.domain.model.Slide
import com.learnlab.g.domain.model.TopicMeta
import com.learnlab.g.domain.usecase.GetChaptersUseCase
import com.learnlab.g.domain.usecase.LoadLessonUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class TopicEntry(
    val index: Int,
    val topicMeta: TopicMeta
)

data class LessonUiState(
    val classId: String = "",
    val subjectId: String = "",
    val chapterId: String = "",
    val chapterName: String = "",
    val topics: List<TopicEntry> = emptyList(),
    val allLessons: Map<Int, LessonContent> = emptyMap(),
    val currentTopicIndex: Int = 0,
    val currentLesson: LessonContent? = null,
    val currentSlideIndex: Int = 0,
    val showActivity: Boolean = false,
    val isLoading: Boolean = true
) {
    val currentTopic: TopicEntry? get() = topics.getOrNull(currentTopicIndex)
    val teachSlides: List<Slide> get() = currentLesson?.slides?.filter { it.section != "activity" } ?: emptyList()
    val slide: Slide? get() = teachSlides.getOrNull(currentSlideIndex)
    val totalSlides: Int get() = teachSlides.size

    // ── Activity ───────────────────────────────────────────────────────────────
    // Every activity is one HTML file under assets/experiments/, named by the
    // topic's `experiment` id (a Q&A page or a virtual lab — both are just files).
    // The id resolves to `assets/experiments/<id>.html` (see ActivityHost).
    val activityId: String? get() = currentLesson?.let { it.experiment ?: it.labId }
    val hasActivity: Boolean get() = activityId != null

    val isFirst: Boolean get() = currentTopicIndex == 0 && currentSlideIndex == 0 && !showActivity
    val isLastSlide: Boolean get() = totalSlides > 0 && currentSlideIndex >= totalSlides - 1
    val isLastTopic: Boolean get() = currentTopicIndex >= topics.size - 1

    // ── Activity position ────────────────────────────────────────────────────
    // The activity (✦) sits right after teach-slide `activityAnchor`. By default
    // that's the last slide (the activity ends the topic). A topic can pin it
    // mid-flow via LessonContent.activityAfterSlide — e.g. litmus runs the
    // experiment before its result table.
    val activityAnchor: Int get() = activityAnchorFor(currentTopicIndex)
    // The activity is the topic's final step only when it sits after the last slide.
    val activityIsLast: Boolean get() = hasActivity && activityAnchor >= totalSlides - 1

    // End of the whole lesson: last topic, on its final step (the activity if it
    // ends the topic, otherwise the last teach slide).
    val isAtEnd: Boolean get() =
        isLastTopic && if (activityIsLast) showActivity else (isLastSlide && !showActivity)

    fun teachSlideCount(topicIndex: Int): Int =
        allLessons[topicIndex]?.slides?.count { it.section != "activity" } ?: 0

    /** Teach-slide index after which a topic's activity (✦) appears (clamped to range). */
    fun activityAnchorFor(topicIndex: Int): Int {
        val last = (teachSlideCount(topicIndex) - 1).coerceAtLeast(0)
        return (allLessons[topicIndex]?.activityAfterSlide ?: last).coerceIn(0, last)
    }

    /** The activity id for a topic (its `experiment`, else `labId`), or null if it has none. */
    fun topicActivityId(topicIndex: Int): String? =
        allLessons[topicIndex]?.let { it.experiment ?: it.labId }

    /** A topic has an activity when it declares an activity id. */
    fun topicHasActivity(topicIndex: Int): Boolean =
        topicActivityId(topicIndex) != null
}

@HiltViewModel
class LessonViewModel @Inject constructor(
    private val getChapters: GetChaptersUseCase,
    private val loadLesson: LoadLessonUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(LessonUiState())
    val state: StateFlow<LessonUiState> = _state.asStateFlow()

    fun init(classId: String, subjectId: String, chapterId: String) {
        val s = _state.value
        if (s.classId == classId && s.subjectId == subjectId && s.chapterId == chapterId && s.topics.isNotEmpty()) return

        // Show the loading state immediately; do all disk reads + JSON parsing off
        // the main thread so navigation into a lesson never blocks the UI.
        _state.value = LessonUiState(
            classId = classId,
            subjectId = subjectId,
            chapterId = chapterId,
            isLoading = true
        )

        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                val chapter = getChapters(classId, subjectId).firstOrNull { it.id == chapterId }
                    ?: return@withContext null
                val topics = chapter.topics.mapIndexed { i, t -> TopicEntry(i, t) }
                val allLessons: Map<Int, LessonContent> = topics
                    .mapNotNull { entry ->
                        loadLesson(classId, subjectId, entry.topicMeta.id)?.let { entry.index to it }
                    }
                    .toMap()
                Triple(chapter.name, topics, allLessons)
            }

            // Bail out if a newer navigation already replaced this request.
            val cur = _state.value
            if (cur.classId != classId || cur.subjectId != subjectId || cur.chapterId != chapterId) return@launch

            if (loaded == null) {
                _state.value = cur.copy(isLoading = false)
                return@launch
            }
            val (chapterName, topics, allLessons) = loaded
            _state.value = LessonUiState(
                classId = classId,
                subjectId = subjectId,
                chapterId = chapterId,
                chapterName = chapterName,
                topics = topics,
                allLessons = allLessons,
                currentLesson = allLessons[0],
                isLoading = false
            )
        }
    }

    fun jumpToTopic(index: Int) {
        if (index == _state.value.currentTopicIndex) return
        val s = _state.value
        _state.value = s.copy(
            currentTopicIndex = index,
            currentSlideIndex = 0,
            currentLesson = s.allLessons[index],
            showActivity = false
        )
    }

    fun jumpToSlide(topicIndex: Int, slideIndex: Int) {
        val s = _state.value
        _state.value = s.copy(
            currentTopicIndex = topicIndex,
            currentSlideIndex = slideIndex,
            currentLesson = s.allLessons[topicIndex],
            showActivity = false
        )
    }

    /** Open the in-place activity (the rail star) for a topic. */
    fun jumpToActivity(topicIndex: Int) {
        val s = _state.value
        if (!s.topicHasActivity(topicIndex)) return
        _state.value = s.copy(
            currentTopicIndex = topicIndex,
            currentLesson = s.allLessons[topicIndex],
            showActivity = true
        )
    }

    fun next() {
        val s = _state.value
        when {
            // In the activity → continue to the slide after its anchor, else next topic.
            s.showActivity ->
                if (s.activityAnchor < s.totalSlides - 1)
                    _state.value = s.copy(showActivity = false, currentSlideIndex = s.activityAnchor + 1)
                else if (!s.isLastTopic)
                    goToTopic(s, s.currentTopicIndex + 1)
            // Reached the activity's anchor slide → open the activity (✦).
            s.hasActivity && s.currentSlideIndex == s.activityAnchor ->
                _state.value = s.copy(showActivity = true)
            // Advance within the teach slides.
            !s.isLastSlide ->
                _state.value = s.copy(currentSlideIndex = s.currentSlideIndex + 1)
            // End of the teach slides (activity already passed, or none) → next topic.
            !s.isLastTopic ->
                goToTopic(s, s.currentTopicIndex + 1)
        }
    }

    fun prev() {
        val s = _state.value
        when {
            // From the activity → back to its anchor slide.
            s.showActivity ->
                _state.value = s.copy(showActivity = false, currentSlideIndex = s.activityAnchor)
            // Stepping back onto the slide right after the activity → re-open the activity.
            s.hasActivity && s.currentSlideIndex == s.activityAnchor + 1 ->
                _state.value = s.copy(showActivity = true)
            s.currentSlideIndex > 0 -> _state.value = s.copy(currentSlideIndex = s.currentSlideIndex - 1)
            s.currentTopicIndex > 0 -> {
                val prevIndex = s.currentTopicIndex - 1
                val prevLesson = s.allLessons[prevIndex]
                val prevTeachCount = prevLesson?.slides?.count { it.section != "activity" } ?: 1
                val lastSlide = (prevTeachCount - 1).coerceAtLeast(0)
                _state.value = s.copy(
                    currentTopicIndex = prevIndex,
                    currentSlideIndex = lastSlide,
                    currentLesson = prevLesson,
                    showActivity = false
                )
            }
        }
    }

    private fun goToTopic(s: LessonUiState, index: Int) {
        _state.value = s.copy(
            currentTopicIndex = index,
            currentSlideIndex = 0,
            currentLesson = s.allLessons[index],
            showActivity = false
        )
    }
}

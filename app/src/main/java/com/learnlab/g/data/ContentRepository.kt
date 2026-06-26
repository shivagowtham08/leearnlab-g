package com.learnlab.g.data

import android.content.Context
import com.learnlab.g.domain.model.Chapter
import com.learnlab.g.domain.model.ChapterContent
import com.learnlab.g.domain.model.LessonContent
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContentRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun getChapters(classId: String, subjectId: String): List<Chapter> = try {
        val raw = context.assets.open("content/class$classId/$subjectId/chapters.json")
            .bufferedReader().readText()
        json.decodeFromString(raw)
    } catch (e: Exception) {
        emptyList()
    }

    fun loadLesson(classId: String, subjectId: String, topicId: String): LessonContent? = try {
        val raw = context.assets.open("content/class$classId/$subjectId/$topicId.json")
            .bufferedReader().readText()
        json.decodeFromString(raw)
    } catch (e: Exception) {
        null
    }

    fun loadChapter(grade: Int, subject: String, chapterNumber: Int): ChapterContent? = try {
        val file = "ch%02d".format(chapterNumber)
        val raw = context.assets.open("content/class$grade/$subject/$file.json")
            .bufferedReader().readText()
        json.decodeFromString(raw)
    } catch (e: Exception) {
        null
    }
}

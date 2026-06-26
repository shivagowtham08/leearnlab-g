package com.learnlab.g.domain.usecase

import com.learnlab.g.data.ContentRepository
import com.learnlab.g.domain.model.LessonContent
import javax.inject.Inject

class LoadLessonUseCase @Inject constructor(private val repo: ContentRepository) {
    operator fun invoke(classId: String, subjectId: String, topicId: String): LessonContent? =
        repo.loadLesson(classId, subjectId, topicId)
}

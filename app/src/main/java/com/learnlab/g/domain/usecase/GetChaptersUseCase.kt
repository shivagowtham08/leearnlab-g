package com.learnlab.g.domain.usecase

import com.learnlab.g.data.ContentRepository
import com.learnlab.g.domain.model.Chapter
import javax.inject.Inject

class GetChaptersUseCase @Inject constructor(private val repo: ContentRepository) {
    operator fun invoke(classId: String, subjectId: String): List<Chapter> =
        repo.getChapters(classId, subjectId)
}

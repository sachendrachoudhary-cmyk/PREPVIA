package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity

/** Structural screening only; neither rights clearance nor scientific approval. */
internal object AceStudentMcqPool {
    fun valid(q: QuestionEntity, options: List<QuestionOptionEntity>): Boolean =
        q.questionType.lowercase() in setOf("mcq", "pyq") && q.prompt.isNotBlank() && q.explanation.isNotBlank() &&
        options.size == 4 && options.all { it.questionId == q.id && it.id.isNotBlank() && it.text.isNotBlank() } &&
        options.map { it.id }.toSet().size == 4 && options.map { it.label }.toSet() == setOf("A", "B", "C", "D") &&
        options.map { it.text.trim().replace(Regex("\\s+"), " ") }.toSet().size == 4 && options.count { it.isCorrect } == 1

    suspend fun eligible(db: AppDatabase): List<QuestionEntity> = db.withTransaction {
        val options = db.questionOptionDao().getAllOptionsSync().groupBy { it.questionId }
        db.questionDao().getEligiblePublishedQuestionsSync().filter { valid(it, options[it.id].orEmpty()) }.distinctBy { it.id }
    }

    /** Resolve subjects from curriculum relationships, never from question-name heuristics. */
    suspend fun neet(db: AppDatabase): Map<String, List<QuestionEntity>> = db.withTransaction {
        val chapterSubjects = db.chapterDao().getAllChaptersSync().associate { it.id to it.subjectId }
        val conceptSubjects = db.conceptDao().getAllConceptsSync().associate { it.id to chapterSubjects[it.chapterId] }
        eligible(db).filter { conceptSubjects[it.conceptId] in setOf("subj_bio", "subj_chem", "subj_phys") }
            .groupBy { requireNotNull(conceptSubjects[it.conceptId]) }
    }
}

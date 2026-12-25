package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.AiRequestEntity
import com.example.data.model.ChapterEntity
import com.example.data.model.ConceptContentEntity
import com.example.data.model.ConceptEntity
import com.example.data.model.CourseEntity
import com.example.data.model.DiagnosticEntity
import com.example.data.model.LearnerAttemptEntity
import com.example.data.model.LearnerMasteryEntity
import com.example.data.model.LearnerProfileEntity
import com.example.data.model.MistakeBookEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.SubjectEntity
import com.example.data.model.TutorMessageEntity
import com.example.data.model.TutorSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {
    @Query("SELECT * FROM courses ORDER BY name ASC")
    fun getAllCourses(): Flow<List<CourseEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCourses(courses: List<CourseEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCourse(course: CourseEntity)
}

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects WHERE courseId = :courseId ORDER BY name ASC")
    fun getSubjectsForCourse(courseId: String): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects ORDER BY name ASC")
    fun getAllSubjects(): Flow<List<SubjectEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSubjects(subjects: List<SubjectEntity>)
}

@Dao
interface ChapterDao {
    @Query("SELECT * FROM chapters WHERE subjectId = :subjectId ORDER BY name ASC")
    fun getChaptersForSubject(subjectId: String): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters ORDER BY name ASC")
    fun getAllChapters(): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters ORDER BY name ASC")
    suspend fun getAllChaptersSync(): List<ChapterEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertChapters(chapters: List<ChapterEntity>)
}

@Dao
interface ConceptDao {
    @Query("SELECT * FROM concepts ORDER BY orderIndex ASC")
    fun getAllConcepts(): Flow<List<ConceptEntity>>

    @Query("SELECT * FROM concepts ORDER BY orderIndex ASC")
    suspend fun getAllConceptsSync(): List<ConceptEntity>

    @Query("SELECT * FROM concepts WHERE id = :id LIMIT 1")
    suspend fun getConceptById(id: String): ConceptEntity?

    @Query("SELECT * FROM concepts WHERE chapterId = :chapterId ORDER BY orderIndex ASC")
    fun getConceptsForChapter(chapterId: String): Flow<List<ConceptEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertConcepts(concepts: List<ConceptEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertConcept(concept: ConceptEntity)
}

@Dao
interface ConceptContentDao {
    @Query("SELECT * FROM concept_content WHERE conceptId = :conceptId ORDER BY version DESC LIMIT 1")
    fun getLatestContentForConcept(conceptId: String): Flow<ConceptContentEntity?>

    @Query("SELECT * FROM concept_content WHERE conceptId = :conceptId ORDER BY version DESC LIMIT 1")
    suspend fun getLatestContentForConceptSync(conceptId: String): ConceptContentEntity?

    @Query("""
        SELECT * FROM concept_content
        WHERE conceptId = :conceptId
          AND LOWER(status) = 'published'
          AND ((substr(concept_content.id,1,4) != 'ace_' AND NOT EXISTS (SELECT 1 FROM ace_package_membership m WHERE m.recordType = 'note' AND m.recordId = concept_content.id)) OR EXISTS (SELECT 1 FROM ace_package_membership m JOIN ace_publication_events p ON p.packageId = m.packageId AND p.version = 1 AND p.kind = 'PUBLISH' JOIN ace_package_revisions r ON r.packageId = p.packageId AND r.contentVersion = p.version AND r.sha256 = p.packageSha JOIN ace_approval_evidence a ON a.packageId = p.packageId AND a.version = p.version AND a.decision = 'APPROVE' AND a.packageSha = p.packageSha AND a.snapshotSha = p.snapshotSha WHERE m.recordType = 'note' AND m.recordId = concept_content.id AND NOT EXISTS (SELECT 1 FROM ace_package_revisions newer WHERE newer.packageId = m.packageId AND newer.contentVersion > p.version) AND NOT EXISTS (SELECT 1 FROM ace_publication_events w WHERE w.packageId = m.packageId AND w.version = p.version AND (instr(w.kind,'QUARANTINED:{') = 1 OR instr(w.kind,'RETIRED:{') = 1 OR instr(w.kind,'QUARANTINED:RECORD:note:' || concept_content.id || ':') = 1 OR instr(w.kind,'RETIRED:RECORD:note:' || concept_content.id || ':') = 1))))
        ORDER BY version DESC
        LIMIT 1
    """)
    suspend fun getLatestPublishedContentForConceptSync(
        conceptId: String
    ): ConceptContentEntity?

    @Query("""
        SELECT * FROM concept_content
        WHERE conceptId = :conceptId
          AND LOWER(status) = 'published'
          AND ((substr(concept_content.id,1,4) != 'ace_' AND NOT EXISTS (SELECT 1 FROM ace_package_membership m WHERE m.recordType = 'note' AND m.recordId = concept_content.id)) OR EXISTS (SELECT 1 FROM ace_package_membership m JOIN ace_publication_events p ON p.packageId = m.packageId AND p.version = 1 AND p.kind = 'PUBLISH' JOIN ace_package_revisions r ON r.packageId = p.packageId AND r.contentVersion = p.version AND r.sha256 = p.packageSha JOIN ace_approval_evidence a ON a.packageId = p.packageId AND a.version = p.version AND a.decision = 'APPROVE' AND a.packageSha = p.packageSha AND a.snapshotSha = p.snapshotSha WHERE m.recordType = 'note' AND m.recordId = concept_content.id AND NOT EXISTS (SELECT 1 FROM ace_package_revisions newer WHERE newer.packageId = m.packageId AND newer.contentVersion > p.version) AND NOT EXISTS (SELECT 1 FROM ace_publication_events w WHERE w.packageId = m.packageId AND w.version = p.version AND (instr(w.kind,'QUARANTINED:{') = 1 OR instr(w.kind,'RETIRED:{') = 1 OR instr(w.kind,'QUARANTINED:RECORD:note:' || concept_content.id || ':') = 1 OR instr(w.kind,'RETIRED:RECORD:note:' || concept_content.id || ':') = 1))))
        ORDER BY version DESC
        LIMIT 1
    """)
    fun observeLatestPublishedContent(
        conceptId: String
    ): Flow<ConceptContentEntity?>

    @Query("SELECT * FROM concept_content")
    fun getAllContents(): Flow<List<ConceptContentEntity>>

    @Query("SELECT * FROM concept_content WHERE status = 'published' AND ((substr(concept_content.id,1,4) != 'ace_' AND NOT EXISTS (SELECT 1 FROM ace_package_membership m WHERE m.recordType = 'note' AND m.recordId = concept_content.id)) OR EXISTS (SELECT 1 FROM ace_package_membership m JOIN ace_publication_events p ON p.packageId = m.packageId AND p.version = 1 AND p.kind = 'PUBLISH' JOIN ace_package_revisions r ON r.packageId = p.packageId AND r.contentVersion = p.version AND r.sha256 = p.packageSha JOIN ace_approval_evidence a ON a.packageId = p.packageId AND a.version = p.version AND a.decision = 'APPROVE' AND a.packageSha = p.packageSha AND a.snapshotSha = p.snapshotSha WHERE m.recordType = 'note' AND m.recordId = concept_content.id AND NOT EXISTS (SELECT 1 FROM ace_package_revisions newer WHERE newer.packageId = m.packageId AND newer.contentVersion > p.version) AND NOT EXISTS (SELECT 1 FROM ace_publication_events w WHERE w.packageId = m.packageId AND w.version = p.version AND (instr(w.kind,'QUARANTINED:{') = 1 OR instr(w.kind,'RETIRED:{') = 1 OR instr(w.kind,'QUARANTINED:RECORD:note:' || concept_content.id || ':') = 1 OR instr(w.kind,'RETIRED:RECORD:note:' || concept_content.id || ':') = 1))))")
    fun getAllPublishedContents(): Flow<List<ConceptContentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContent(content: ConceptContentEntity)

    @Update
    suspend fun updateContent(content: ConceptContentEntity)

    @Query("UPDATE concept_content SET status = :status WHERE id = :contentId")
    suspend fun updateContentStatus(contentId: String, status: String)

    @Query("UPDATE concept_content SET status = 'approved', approvedBy = :approvedBy, approvedAt = :approvedAt WHERE id = :contentId")
    suspend fun approveContent(contentId: String, approvedBy: String, approvedAt: Long)

    @Query("UPDATE concept_content SET status = 'published' WHERE id = :contentId")
    suspend fun publishContent(contentId: String)
}

@Dao
interface QuestionDao {
    @Query("SELECT * FROM questions WHERE conceptId = :conceptId ORDER BY generatedAt DESC")
    fun getQuestionsForConcept(conceptId: String): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE conceptId = :conceptId ORDER BY generatedAt DESC")
    suspend fun getQuestionsForConceptSync(conceptId: String): List<QuestionEntity>

    @Query("SELECT * FROM questions ORDER BY generatedAt DESC")
    fun getAllQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions ORDER BY generatedAt DESC")
    suspend fun getAllQuestionsSync(): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE (status = 'published' AND ((substr(questions.id,1,4) != 'ace_' AND NOT EXISTS (SELECT 1 FROM ace_package_membership m WHERE m.recordType = 'question' AND m.recordId = questions.id)) OR EXISTS (SELECT 1 FROM ace_package_membership m JOIN ace_publication_events p ON p.packageId = m.packageId AND p.version = 1 AND p.kind = 'PUBLISH' JOIN ace_package_revisions r ON r.packageId = p.packageId AND r.contentVersion = p.version AND r.sha256 = p.packageSha JOIN ace_approval_evidence a ON a.packageId = p.packageId AND a.version = p.version AND a.decision = 'APPROVE' AND a.packageSha = p.packageSha AND a.snapshotSha = p.snapshotSha WHERE m.recordType = 'question' AND m.recordId = questions.id AND NOT EXISTS (SELECT 1 FROM ace_package_revisions newer WHERE newer.packageId = m.packageId AND newer.contentVersion > p.version) AND NOT EXISTS (SELECT 1 FROM ace_publication_events w WHERE w.packageId = m.packageId AND w.version = p.version AND (instr(w.kind,'QUARANTINED:{') = 1 OR instr(w.kind,'RETIRED:{') = 1 OR instr(w.kind,'QUARANTINED:RECORD:question:' || questions.id || ':') = 1 OR instr(w.kind,'RETIRED:RECORD:question:' || questions.id || ':') = 1))))) OR (status = 'verified' AND substr(id,1,4) != 'ace_' AND NOT EXISTS (SELECT 1 FROM ace_package_membership m WHERE m.recordType = 'question' AND m.recordId = questions.id))")
    fun getActiveQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE LOWER(status) = 'published' AND ((substr(questions.id,1,4) != 'ace_' AND NOT EXISTS (SELECT 1 FROM ace_package_membership m WHERE m.recordType = 'question' AND m.recordId = questions.id)) OR EXISTS (SELECT 1 FROM ace_package_membership m JOIN ace_publication_events p ON p.packageId = m.packageId AND p.version = 1 AND p.kind = 'PUBLISH' JOIN ace_package_revisions r ON r.packageId = p.packageId AND r.contentVersion = p.version AND r.sha256 = p.packageSha JOIN ace_approval_evidence a ON a.packageId = p.packageId AND a.version = p.version AND a.decision = 'APPROVE' AND a.packageSha = p.packageSha AND a.snapshotSha = p.snapshotSha WHERE m.recordType = 'question' AND m.recordId = questions.id AND NOT EXISTS (SELECT 1 FROM ace_package_revisions newer WHERE newer.packageId = m.packageId AND newer.contentVersion > p.version) AND NOT EXISTS (SELECT 1 FROM ace_publication_events w WHERE w.packageId = m.packageId AND w.version = p.version AND (instr(w.kind,'QUARANTINED:{') = 1 OR instr(w.kind,'RETIRED:{') = 1 OR instr(w.kind,'QUARANTINED:RECORD:question:' || questions.id || ':') = 1 OR instr(w.kind,'RETIRED:RECORD:question:' || questions.id || ':') = 1)))) ORDER BY generatedAt DESC")
    suspend fun getEligiblePublishedQuestionsSync(): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE LOWER(status) = 'published' AND ((substr(questions.id,1,4) != 'ace_' AND NOT EXISTS (SELECT 1 FROM ace_package_membership m WHERE m.recordType = 'question' AND m.recordId = questions.id)) OR EXISTS (SELECT 1 FROM ace_package_membership m JOIN ace_publication_events p ON p.packageId = m.packageId AND p.version = 1 AND p.kind = 'PUBLISH' JOIN ace_package_revisions r ON r.packageId = p.packageId AND r.contentVersion = p.version AND r.sha256 = p.packageSha JOIN ace_approval_evidence a ON a.packageId = p.packageId AND a.version = p.version AND a.decision = 'APPROVE' AND a.packageSha = p.packageSha AND a.snapshotSha = p.snapshotSha WHERE m.recordType = 'question' AND m.recordId = questions.id AND NOT EXISTS (SELECT 1 FROM ace_package_revisions newer WHERE newer.packageId = m.packageId AND newer.contentVersion > p.version) AND NOT EXISTS (SELECT 1 FROM ace_publication_events w WHERE w.packageId = m.packageId AND w.version = p.version AND (instr(w.kind,'QUARANTINED:{') = 1 OR instr(w.kind,'RETIRED:{') = 1 OR instr(w.kind,'QUARANTINED:RECORD:question:' || questions.id || ':') = 1 OR instr(w.kind,'RETIRED:RECORD:question:' || questions.id || ':') = 1)))) ORDER BY generatedAt DESC")
    fun observeEligiblePublishedQuestionInventory(): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE conceptId = :conceptId AND LOWER(status) = 'published' AND ((substr(questions.id,1,4) != 'ace_' AND NOT EXISTS (SELECT 1 FROM ace_package_membership m WHERE m.recordType = 'question' AND m.recordId = questions.id)) OR EXISTS (SELECT 1 FROM ace_package_membership m JOIN ace_publication_events p ON p.packageId = m.packageId AND p.version = 1 AND p.kind = 'PUBLISH' JOIN ace_package_revisions r ON r.packageId = p.packageId AND r.contentVersion = p.version AND r.sha256 = p.packageSha JOIN ace_approval_evidence a ON a.packageId = p.packageId AND a.version = p.version AND a.decision = 'APPROVE' AND a.packageSha = p.packageSha AND a.snapshotSha = p.snapshotSha WHERE m.recordType = 'question' AND m.recordId = questions.id AND NOT EXISTS (SELECT 1 FROM ace_package_revisions newer WHERE newer.packageId = m.packageId AND newer.contentVersion > p.version) AND NOT EXISTS (SELECT 1 FROM ace_publication_events w WHERE w.packageId = m.packageId AND w.version = p.version AND (instr(w.kind,'QUARANTINED:{') = 1 OR instr(w.kind,'RETIRED:{') = 1 OR instr(w.kind,'QUARANTINED:RECORD:question:' || questions.id || ':') = 1 OR instr(w.kind,'RETIRED:RECORD:question:' || questions.id || ':') = 1)))) ORDER BY generatedAt DESC")
    fun observeEligiblePublishedQuestions(conceptId: String): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE id = :id AND LOWER(status) = 'published' AND ((substr(questions.id,1,4) != 'ace_' AND NOT EXISTS (SELECT 1 FROM ace_package_membership m WHERE m.recordType = 'question' AND m.recordId = questions.id)) OR EXISTS (SELECT 1 FROM ace_package_membership m JOIN ace_publication_events p ON p.packageId = m.packageId AND p.version = 1 AND p.kind = 'PUBLISH' JOIN ace_package_revisions r ON r.packageId = p.packageId AND r.contentVersion = p.version AND r.sha256 = p.packageSha JOIN ace_approval_evidence a ON a.packageId = p.packageId AND a.version = p.version AND a.decision = 'APPROVE' AND a.packageSha = p.packageSha AND a.snapshotSha = p.snapshotSha WHERE m.recordType = 'question' AND m.recordId = questions.id AND NOT EXISTS (SELECT 1 FROM ace_package_revisions newer WHERE newer.packageId = m.packageId AND newer.contentVersion > p.version) AND NOT EXISTS (SELECT 1 FROM ace_publication_events w WHERE w.packageId = m.packageId AND w.version = p.version AND (instr(w.kind,'QUARANTINED:{') = 1 OR instr(w.kind,'RETIRED:{') = 1 OR instr(w.kind,'QUARANTINED:RECORD:question:' || questions.id || ':') = 1 OR instr(w.kind,'RETIRED:RECORD:question:' || questions.id || ':') = 1)))) LIMIT 1")
    suspend fun getEligiblePublishedQuestionSync(id: String): QuestionEntity?

    @Query("SELECT * FROM questions WHERE id = :id LIMIT 1")
    suspend fun getQuestionByIdSync(id: String): QuestionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuestionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: QuestionEntity)

    /** Seed-only insert that leaves existing questions and their assessment links intact. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertQuestionIfAbsent(question: QuestionEntity)

    @Update
    suspend fun updateQuestion(question: QuestionEntity)

    @Query("UPDATE questions SET status = :status, verifiedAt = :verifiedAt WHERE id = :questionId")
    suspend fun updateQuestionStatus(questionId: String, status: String, verifiedAt: Long? = System.currentTimeMillis())

    @Query("DELETE FROM questions WHERE conceptId = :conceptId")
    suspend fun deleteQuestionsForConcept(conceptId: String)
}

@Dao
interface QuestionOptionDao {
    @Query("SELECT * FROM question_options WHERE questionId = :questionId ORDER BY label ASC")
    fun getOptionsForQuestion(questionId: String): Flow<List<QuestionOptionEntity>>

    @Query("SELECT * FROM question_options WHERE questionId = :questionId ORDER BY label ASC")
    suspend fun getOptionsForQuestionSync(questionId: String): List<QuestionOptionEntity>

    @Query("SELECT * FROM question_options")
    fun getAllOptions(): Flow<List<QuestionOptionEntity>>

    @Query("SELECT * FROM question_options")
    suspend fun getAllOptionsSync(): List<QuestionOptionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOptions(options: List<QuestionOptionEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertOptionsIfAbsent(options: List<QuestionOptionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOption(option: QuestionOptionEntity)

    @Query("DELETE FROM question_options WHERE questionId = :questionId")
    suspend fun deleteOptionsForQuestion(questionId: String)
}

@Dao
interface TutorDao {
    @Query("SELECT * FROM tutor_sessions WHERE conceptId = :conceptId AND studentId = :studentId ORDER BY createdAt DESC LIMIT 1")
    suspend fun getActiveSession(conceptId: String, studentId: String): TutorSessionEntity?

    @Query("SELECT * FROM tutor_sessions WHERE id = :sessionId AND studentId = :studentId LIMIT 1")
    suspend fun getSessionForLearner(sessionId: String, studentId: String): TutorSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: TutorSessionEntity)

    @Query("SELECT tutor_messages.* FROM tutor_messages INNER JOIN tutor_sessions ON tutor_messages.sessionId = tutor_sessions.id WHERE tutor_messages.sessionId = :sessionId AND tutor_sessions.studentId = :studentId ORDER BY tutor_messages.createdAt ASC")
    fun getMessagesForSession(sessionId: String, studentId: String): Flow<List<TutorMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: TutorMessageEntity)
}

@Dao
interface LearnerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: LearnerAttemptEntity)

    @Query("SELECT * FROM learner_attempts WHERE conceptId = :conceptId AND studentId = :studentId ORDER BY createdAt DESC LIMIT 10")
    suspend fun getLast10AttemptsForConcept(conceptId: String, studentId: String): List<LearnerAttemptEntity>

    @Query("SELECT * FROM learner_mastery WHERE studentId = :studentId")
    fun getAllMastery(studentId: String): Flow<List<LearnerMasteryEntity>>

    @Query("SELECT * FROM learner_mastery WHERE conceptId = :conceptId AND studentId = :studentId LIMIT 1")
    suspend fun getMasteryForConcept(conceptId: String, studentId: String): LearnerMasteryEntity?

    @Query("SELECT * FROM learner_mastery WHERE conceptId = :conceptId AND studentId = :studentId LIMIT 1")
    fun observeMasteryForConcept(conceptId: String, studentId: String): Flow<LearnerMasteryEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateMastery(mastery: LearnerMasteryEntity)

    @Query("SELECT * FROM learner_mastery WHERE studentId = :studentId AND revisionDueAt <= :currentTime ORDER BY revisionDueAt ASC")
    fun getDueRevisions(studentId: String, currentTime: Long): Flow<List<LearnerMasteryEntity>>

    @Query("SELECT * FROM learner_attempts WHERE studentId = :studentId")
    fun getAllAttempts(studentId: String): Flow<List<LearnerAttemptEntity>>

    @Query("SELECT * FROM learner_attempts WHERE studentId = :studentId")
    suspend fun getAllAttemptsSync(studentId: String): List<LearnerAttemptEntity>
}

@Dao
interface LearnerProfileDao {
    @Query("SELECT * FROM learner_profile WHERE id = :id LIMIT 1")
    fun getProfile(id: String): Flow<LearnerProfileEntity?>

    @Query("SELECT * FROM learner_profile WHERE id = :id LIMIT 1")
    suspend fun getProfileSync(id: String): LearnerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: LearnerProfileEntity)
}

@Dao
interface DiagnosticDao {
    @Query("SELECT * FROM diagnostics WHERE learnerId = :learnerId ORDER BY takenAt DESC")
    fun getDiagnosticsForLearner(learnerId: String): Flow<List<DiagnosticEntity>>

    @Query("SELECT * FROM diagnostics WHERE learnerId = :learnerId AND conceptId = :conceptId ORDER BY takenAt DESC LIMIT 1")
    fun getDiagnosticForConcept(conceptId: String, learnerId: String): Flow<DiagnosticEntity?>

    @Query("SELECT * FROM diagnostics WHERE learnerId = :learnerId AND conceptId = :conceptId ORDER BY takenAt DESC LIMIT 1")
    suspend fun getDiagnosticForConceptSync(conceptId: String, learnerId: String): DiagnosticEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiagnostic(diagnostic: DiagnosticEntity)
}

@Dao
interface MistakeBookDao {
    @Query("SELECT * FROM mistake_book WHERE learnerId = :learnerId ORDER BY attemptedAt DESC")
    fun getAllMistakes(learnerId: String): Flow<List<MistakeBookEntity>>

    @Query("SELECT * FROM mistake_book WHERE learnerId = :learnerId AND isResolved = 0 ORDER BY attemptedAt DESC")
    fun getUnresolvedMistakes(learnerId: String): Flow<List<MistakeBookEntity>>

    @Query("SELECT * FROM mistake_book WHERE learnerId = :learnerId AND isResolved = 0 ORDER BY attemptedAt DESC")
    suspend fun getUnresolvedMistakesSync(learnerId: String): List<MistakeBookEntity>

    @Query("SELECT * FROM mistake_book WHERE questionId = :questionId AND learnerId = :learnerId LIMIT 1")
    suspend fun getMistakeForQuestion(questionId: String, learnerId: String): MistakeBookEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMistake(mistake: MistakeBookEntity)

    @Query("UPDATE mistake_book SET isResolved = 1, resolvedAt = :resolvedAt WHERE id = :id")
    suspend fun resolveMistake(id: String, resolvedAt: Long)

    @Query("UPDATE mistake_book SET isResolved = 0, resolvedAt = NULL WHERE id = :id")
    suspend fun unresolveMistake(id: String)

    @Query("DELETE FROM mistake_book WHERE id = :id")
    suspend fun deleteMistake(id: String)
}

@Dao
interface AiRequestDao {
    @Query("SELECT * FROM ai_requests ORDER BY createdAt DESC")
    fun getAllAiRequests(): Flow<List<AiRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: AiRequestEntity)

    @Query("SELECT COUNT(*) FROM ai_requests")
    fun getTotalRequestsCount(): Flow<Int>

    @Query("SELECT SUM(tokensIn) FROM ai_requests")
    fun getTotalTokensIn(): Flow<Int?>

    @Query("SELECT SUM(tokensOut) FROM ai_requests")
    fun getTotalTokensOut(): Flow<Int?>

    @Query("SELECT SUM(costUsd) FROM ai_requests")
    fun getTotalCostUsd(): Flow<Double?>
}

@Dao
interface ConceptDependencyDao {
    @Query("SELECT * FROM concept_dependencies WHERE toConceptId = :conceptId")
    fun getPrerequisitesForConcept(conceptId: String): Flow<List<com.example.data.model.ConceptDependencyEntity>>

    @Query("SELECT * FROM concept_dependencies WHERE toConceptId = :conceptId")
    suspend fun getPrerequisitesForConceptSync(conceptId: String): List<com.example.data.model.ConceptDependencyEntity>

    @Query("SELECT * FROM concept_dependencies WHERE fromConceptId = :conceptId")
    fun getDependentsForConcept(conceptId: String): Flow<List<com.example.data.model.ConceptDependencyEntity>>

    @Query("SELECT * FROM concept_dependencies")
    fun getAllDependencies(): Flow<List<com.example.data.model.ConceptDependencyEntity>>

    @Query("SELECT * FROM concept_dependencies")
    suspend fun getAllDependenciesSync(): List<com.example.data.model.ConceptDependencyEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDependencies(dependencies: List<com.example.data.model.ConceptDependencyEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDependency(dependency: com.example.data.model.ConceptDependencyEntity)
}

@Dao
interface NcertFactDao {
    @Query("SELECT * FROM ncert_facts WHERE conceptId = :conceptId")
    fun getFactsForConcept(conceptId: String): Flow<List<com.example.data.model.NcertFactEntity>>

    @Query("SELECT * FROM ncert_facts WHERE conceptId = :conceptId")
    suspend fun getFactsForConceptSync(conceptId: String): List<com.example.data.model.NcertFactEntity>

    @Query("SELECT * FROM ncert_facts WHERE category = :category")
    fun getFactsByCategory(category: String): Flow<List<com.example.data.model.NcertFactEntity>>

    @Query("SELECT * FROM ncert_facts")
    fun getAllFacts(): Flow<List<com.example.data.model.NcertFactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFacts(facts: List<com.example.data.model.NcertFactEntity>)
}

@Dao
interface ContentQueueDao {
    @Query("SELECT * FROM content_generation_queue ORDER BY queuedAt DESC")
    fun getAllQueueItems(): Flow<List<com.example.data.model.ContentQueueItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQueueItem(item: com.example.data.model.ContentQueueItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQueueItems(items: List<com.example.data.model.ContentQueueItemEntity>)

    @Query("UPDATE content_generation_queue SET status = :status, completedAt = :completedAt WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, completedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM content_generation_queue WHERE id = :id")
    suspend fun deleteQueueItem(id: String)
}

@Dao
interface PyqMappingDao {
    @Query("SELECT * FROM pyq_mappings WHERE conceptId = :conceptId")
    fun getPyqsForConcept(conceptId: String): Flow<List<com.example.data.model.PyqMappingEntity>>

    @Query("SELECT * FROM pyq_mappings")
    suspend fun getAllMappingsSync(): List<com.example.data.model.PyqMappingEntity>

    @Query("SELECT * FROM pyq_mappings WHERE questionId = :questionId LIMIT 1")
    suspend fun getPyqForQuestion(questionId: String): com.example.data.model.PyqMappingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPyqMappings(mappings: List<com.example.data.model.PyqMappingEntity>)
}


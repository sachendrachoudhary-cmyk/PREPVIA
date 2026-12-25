package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.AssessmentAttemptEntity
import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentQuestionEntity
import com.example.data.model.AssessmentResultEntity
import com.example.data.model.AssessmentSessionEntity
import kotlinx.coroutines.flow.Flow
import com.example.data.repository.RecoveryTargetPolicy

data class AssessmentQuestionExposure(val questionId: String, val lastShownAt: Long)

@Dao
interface AssessmentDao {

    // ==========================================
    // Assessment Definitions
    // ==========================================
    @Query("SELECT * FROM assessment_definitions WHERE isPublished = 1 AND id NOT IN (" + RecoveryTargetPolicy.HELD_SQL_IDS + ") AND NOT EXISTS (SELECT 1 FROM sunday_exam_definitions e WHERE e.assessmentDefinitionId = assessment_definitions.id) ORDER BY createdAt DESC")
    fun getAllPublishedAssessments(): Flow<List<AssessmentDefinitionEntity>>

    @Query("SELECT * FROM assessment_definitions WHERE isPublished = 1 AND id NOT IN (" + RecoveryTargetPolicy.HELD_SQL_IDS + ") AND NOT EXISTS (SELECT 1 FROM sunday_exam_definitions e WHERE e.assessmentDefinitionId = assessment_definitions.id) ORDER BY createdAt DESC")
    suspend fun getAllPublishedAssessmentsSync(): List<AssessmentDefinitionEntity>

    @Query("SELECT * FROM assessment_definitions WHERE subjectId = :subjectId AND isPublished = 1 AND id NOT IN (" + RecoveryTargetPolicy.HELD_SQL_IDS + ") AND NOT EXISTS (SELECT 1 FROM sunday_exam_definitions e WHERE e.assessmentDefinitionId = assessment_definitions.id) ORDER BY createdAt DESC")
    fun getAssessmentsForSubject(subjectId: String): Flow<List<AssessmentDefinitionEntity>>

    @Query("SELECT * FROM assessment_definitions WHERE chapterId = :chapterId AND isPublished = 1 AND id NOT IN (" + RecoveryTargetPolicy.HELD_SQL_IDS + ") AND NOT EXISTS (SELECT 1 FROM sunday_exam_definitions e WHERE e.assessmentDefinitionId = assessment_definitions.id) ORDER BY createdAt DESC")
    fun getAssessmentsForChapter(chapterId: String): Flow<List<AssessmentDefinitionEntity>>

    @Query("SELECT * FROM assessment_definitions WHERE id = :assessmentId LIMIT 1")
    suspend fun getAssessmentById(assessmentId: String): AssessmentDefinitionEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAssessment(assessment: AssessmentDefinitionEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAssessments(assessments: List<AssessmentDefinitionEntity>)

    /** Inserts one default definition only when its ID is absent. Returns -1 when it already exists. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAssessmentIfAbsent(assessment: AssessmentDefinitionEntity): Long

    /** Seeds defaults without deleting an existing definition or cascading to learner data. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAssessmentsIfAbsent(assessments: List<AssessmentDefinitionEntity>)

    // ==========================================
    // Assessment Questions
    // ==========================================
    @Query("SELECT * FROM assessment_questions WHERE assessmentId = :assessmentId ORDER BY orderIndex ASC")
    suspend fun getQuestionsForAssessment(assessmentId: String): List<AssessmentQuestionEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAssessmentQuestions(questions: List<AssessmentQuestionEntity>)

    @Query("DELETE FROM assessment_questions WHERE assessmentId = :assessmentId")
    suspend fun deleteQuestionsForAssessment(assessmentId: String)

    // ==========================================
    // Assessment Sessions
    // ==========================================
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSession(session: AssessmentSessionEntity)

    @Update
    suspend fun updateSession(session: AssessmentSessionEntity)

    @Query("SELECT * FROM assessment_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getSessionById(sessionId: String): AssessmentSessionEntity?

    @Query("SELECT * FROM assessment_sessions WHERE assessmentId = :assessmentId AND studentId = :studentId ORDER BY startedAt DESC LIMIT 1")
    suspend fun getLatestSessionForAssessment(assessmentId: String, studentId: String = "default_learner"): AssessmentSessionEntity?

    @Query("SELECT * FROM assessment_sessions WHERE studentId = :studentId AND NOT EXISTS (SELECT 1 FROM sunday_exam_definitions e WHERE e.assessmentDefinitionId = assessment_sessions.assessmentId AND e.resultReleaseTime > CAST(strftime('%s', 'now') AS INTEGER) * 1000) ORDER BY startedAt DESC")
    fun getAllSessionsForStudent(studentId: String = "default_learner"): Flow<List<AssessmentSessionEntity>>

    @Query("SELECT * FROM assessment_sessions WHERE studentId = :studentId AND NOT EXISTS (SELECT 1 FROM sunday_exam_definitions e WHERE e.assessmentDefinitionId = assessment_sessions.assessmentId AND e.resultReleaseTime > CAST(strftime('%s', 'now') AS INTEGER) * 1000) ORDER BY startedAt DESC")
    suspend fun getAllSessionsForStudentSync(studentId: String = "default_learner"): List<AssessmentSessionEntity>

    // ==========================================
    // Assessment Attempts / Answers
    // ==========================================
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAttempt(attempt: AssessmentAttemptEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempts(attempts: List<AssessmentAttemptEntity>)

    @Query("SELECT * FROM assessment_attempts WHERE sessionId = :sessionId")
    fun getAttemptsForSession(sessionId: String): Flow<List<AssessmentAttemptEntity>>

    @Query("SELECT * FROM assessment_attempts WHERE sessionId = :sessionId")
    suspend fun getAttemptsForSessionSync(sessionId: String): List<AssessmentAttemptEntity>

    @Query("SELECT * FROM assessment_attempts")
    suspend fun getAllAttemptsSync(): List<AssessmentAttemptEntity>

    @Query("""
        SELECT DISTINCT a.questionId FROM assessment_attempts a
        INNER JOIN assessment_sessions s ON s.id = a.sessionId
        WHERE s.studentId = :studentId AND a.selectedOptionId IS NOT NULL
          AND TRIM(a.selectedOptionId) != ''
    """)
    suspend fun getAnsweredQuestionIds(studentId: String): List<String>

    @Query("""
        SELECT q.questionId AS questionId, MAX(s.startedAt) AS lastShownAt
        FROM assessment_sessions s
        INNER JOIN assessment_questions q ON q.assessmentId = s.assessmentId
        WHERE s.studentId = :studentId AND s.status IN ('SUBMITTED', 'AUTO_SUBMITTED')
        GROUP BY q.questionId
    """)
    suspend fun getCompletedQuestionExposure(studentId: String): List<AssessmentQuestionExposure>

    @Query("SELECT * FROM assessment_attempts WHERE sessionId = :sessionId AND questionId = :questionId LIMIT 1")
    suspend fun getAttempt(sessionId: String, questionId: String): AssessmentAttemptEntity?

    // ==========================================
    // Assessment Results
    // ==========================================
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResult(result: AssessmentResultEntity)

    @Query("SELECT * FROM assessment_results WHERE sessionId = :sessionId LIMIT 1")
    fun getResultForSession(sessionId: String): Flow<AssessmentResultEntity?>

    @Query("SELECT * FROM assessment_results WHERE sessionId = :sessionId LIMIT 1")
    suspend fun getResultForSessionSync(sessionId: String): AssessmentResultEntity?

    @Query("SELECT * FROM assessment_results WHERE studentId = :studentId AND NOT EXISTS (SELECT 1 FROM sunday_exam_definitions e WHERE e.assessmentDefinitionId = assessment_results.assessmentId AND e.resultReleaseTime > CAST(strftime('%s', 'now') AS INTEGER) * 1000) ORDER BY evaluatedAt DESC")
    fun getAllResultsForStudent(studentId: String = "default_learner"): Flow<List<AssessmentResultEntity>>

    @Query("SELECT * FROM assessment_results WHERE studentId = :studentId AND NOT EXISTS (SELECT 1 FROM sunday_exam_definitions e WHERE e.assessmentDefinitionId = assessment_results.assessmentId AND e.resultReleaseTime > CAST(strftime('%s', 'now') AS INTEGER) * 1000) ORDER BY evaluatedAt DESC")
    suspend fun getAllResultsForStudentSync(studentId: String = "default_learner"): List<AssessmentResultEntity>

    @Query("SELECT * FROM assessment_results WHERE studentId = :studentId AND NOT EXISTS (SELECT 1 FROM sunday_exam_definitions e WHERE e.assessmentDefinitionId = assessment_results.assessmentId AND e.resultReleaseTime > CAST(strftime('%s', 'now') AS INTEGER) * 1000) ORDER BY evaluatedAt DESC LIMIT :limit")
    suspend fun getRecentResults(studentId: String = "default_learner", limit: Int = 10): List<AssessmentResultEntity>
}

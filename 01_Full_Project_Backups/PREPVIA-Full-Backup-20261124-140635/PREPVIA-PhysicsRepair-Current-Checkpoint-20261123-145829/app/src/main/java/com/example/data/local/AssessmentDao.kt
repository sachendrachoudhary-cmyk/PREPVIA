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

@Dao
interface AssessmentDao {

    // ==========================================
    // Assessment Definitions
    // ==========================================
    @Query("SELECT * FROM assessment_definitions WHERE isPublished = 1 ORDER BY createdAt DESC")
    fun getAllPublishedAssessments(): Flow<List<AssessmentDefinitionEntity>>

    @Query("SELECT * FROM assessment_definitions WHERE isPublished = 1 ORDER BY createdAt DESC")
    suspend fun getAllPublishedAssessmentsSync(): List<AssessmentDefinitionEntity>

    @Query("SELECT * FROM assessment_definitions WHERE subjectId = :subjectId AND isPublished = 1 ORDER BY createdAt DESC")
    fun getAssessmentsForSubject(subjectId: String): Flow<List<AssessmentDefinitionEntity>>

    @Query("SELECT * FROM assessment_definitions WHERE chapterId = :chapterId AND isPublished = 1 ORDER BY createdAt DESC")
    fun getAssessmentsForChapter(chapterId: String): Flow<List<AssessmentDefinitionEntity>>

    @Query("SELECT * FROM assessment_definitions WHERE id = :assessmentId LIMIT 1")
    suspend fun getAssessmentById(assessmentId: String): AssessmentDefinitionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessment(assessment: AssessmentDefinitionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessments(assessments: List<AssessmentDefinitionEntity>)

    /** Seeds defaults without deleting an existing definition or cascading to learner data. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAssessmentsIfAbsent(assessments: List<AssessmentDefinitionEntity>)

    /** Updates only the assessment's derived counts; unlike REPLACE this preserves child rows. */
    @Query("UPDATE assessment_definitions SET questionCount = :questionCount, maximumMarks = :maximumMarks WHERE id = :assessmentId")
    suspend fun updateAssessmentQuestionTotals(
        assessmentId: String,
        questionCount: Int,
        maximumMarks: Int
    )

    /** A multi-chapter assessment has no single chapterId; clear stale single-chapter metadata. */
    @Query("UPDATE assessment_definitions SET chapterId = :chapterId WHERE id = :assessmentId")
    suspend fun updateAssessmentChapterScope(assessmentId: String, chapterId: String?)

    // ==========================================
    // Assessment Questions
    // ==========================================
    @Query("SELECT * FROM assessment_questions WHERE assessmentId = :assessmentId ORDER BY orderIndex ASC")
    suspend fun getQuestionsForAssessment(assessmentId: String): List<AssessmentQuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessmentQuestions(questions: List<AssessmentQuestionEntity>)

    @Query("DELETE FROM assessment_questions WHERE assessmentId = :assessmentId")
    suspend fun deleteQuestionsForAssessment(assessmentId: String)

    // ==========================================
    // Assessment Sessions
    // ==========================================
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: AssessmentSessionEntity)

    @Update
    suspend fun updateSession(session: AssessmentSessionEntity)

    @Query("SELECT * FROM assessment_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getSessionById(sessionId: String): AssessmentSessionEntity?

    @Query("SELECT * FROM assessment_sessions WHERE assessmentId = :assessmentId AND studentId = :studentId ORDER BY startedAt DESC LIMIT 1")
    suspend fun getLatestSessionForAssessment(assessmentId: String, studentId: String = "default_learner"): AssessmentSessionEntity?

    @Query("SELECT * FROM assessment_sessions WHERE studentId = :studentId ORDER BY startedAt DESC")
    fun getAllSessionsForStudent(studentId: String = "default_learner"): Flow<List<AssessmentSessionEntity>>

    @Query("SELECT * FROM assessment_sessions WHERE studentId = :studentId ORDER BY startedAt DESC")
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

    @Query("SELECT * FROM assessment_results WHERE studentId = :studentId ORDER BY evaluatedAt DESC")
    fun getAllResultsForStudent(studentId: String = "default_learner"): Flow<List<AssessmentResultEntity>>

    @Query("SELECT * FROM assessment_results WHERE studentId = :studentId ORDER BY evaluatedAt DESC")
    suspend fun getAllResultsForStudentSync(studentId: String = "default_learner"): List<AssessmentResultEntity>

    @Query("SELECT * FROM assessment_results WHERE studentId = :studentId ORDER BY evaluatedAt DESC LIMIT :limit")
    suspend fun getRecentResults(studentId: String = "default_learner", limit: Int = 10): List<AssessmentResultEntity>
}

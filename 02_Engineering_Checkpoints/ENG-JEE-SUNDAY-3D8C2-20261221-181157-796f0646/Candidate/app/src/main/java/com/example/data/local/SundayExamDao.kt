package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.SundayExamDefinitionEntity
import com.example.data.model.SundayExamParticipationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SundayExamDao {

    // ==========================================
    // Sunday Exam Definitions
    // ==========================================
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExam(exam: SundayExamDefinitionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExams(exams: List<SundayExamDefinitionEntity>)

    @Update
    suspend fun updateExam(exam: SundayExamDefinitionEntity)

    @Query("SELECT * FROM sunday_exam_definitions WHERE id = :examId LIMIT 1")
    suspend fun getExamById(examId: String): SundayExamDefinitionEntity?

    @Query("SELECT * FROM sunday_exam_definitions WHERE id = :examId LIMIT 1")
    fun observeExamById(examId: String): Flow<SundayExamDefinitionEntity?>

    @Query("SELECT * FROM sunday_exam_definitions ORDER BY scheduledStartTime DESC")
    fun getAllExams(): Flow<List<SundayExamDefinitionEntity>>

    @Query("SELECT * FROM sunday_exam_definitions ORDER BY scheduledStartTime DESC")
    suspend fun getAllExamsSync(): List<SundayExamDefinitionEntity>

    @Query("SELECT * FROM sunday_exam_definitions WHERE status IN ('SCHEDULED', 'LIVE', 'CLOSED', 'PROCESSING_RESULTS') ORDER BY scheduledStartTime ASC LIMIT 1")
    suspend fun getActiveOrUpcomingExamSync(): SundayExamDefinitionEntity?

    @Query("SELECT * FROM sunday_exam_definitions WHERE status IN ('SCHEDULED', 'LIVE', 'CLOSED', 'PROCESSING_RESULTS') ORDER BY scheduledStartTime ASC LIMIT 1")
    fun observeActiveOrUpcomingExam(): Flow<SundayExamDefinitionEntity?>

    @Query("SELECT * FROM sunday_exam_definitions WHERE scheduledStartTime <= :currentTime AND status != 'CANCELLED' ORDER BY scheduledStartTime DESC LIMIT 1")
    suspend fun getMostRecentScheduledExam(currentTime: Long): SundayExamDefinitionEntity?

    // ==========================================
    // Student Participations
    // ==========================================
    @Query("SELECT * FROM sunday_exam_definitions WHERE assessmentDefinitionId = :assessmentId LIMIT 1")
    suspend fun getExamForAssessment(assessmentId: String): SundayExamDefinitionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateParticipation(participation: SundayExamParticipationEntity)

    @Update
    suspend fun updateParticipation(participation: SundayExamParticipationEntity)

    @Query("SELECT * FROM sunday_exam_participations WHERE examId = :examId AND studentId = :studentId LIMIT 1")
    suspend fun getParticipation(examId: String, studentId: String): SundayExamParticipationEntity?

    @Query("SELECT * FROM sunday_exam_participations WHERE examId = :examId AND studentId = :studentId LIMIT 1")
    fun observeParticipation(examId: String, studentId: String): Flow<SundayExamParticipationEntity?>

    @Query("SELECT * FROM sunday_exam_participations WHERE sessionId = :sessionId LIMIT 1")
    suspend fun getParticipationBySessionId(sessionId: String): SundayExamParticipationEntity?

    @Query("SELECT * FROM sunday_exam_participations WHERE examId = :examId ORDER BY score DESC, evaluatedAt ASC")
    suspend fun getParticipationsForExamSync(examId: String): List<SundayExamParticipationEntity>

    @Query("SELECT * FROM sunday_exam_participations WHERE examId = :examId ORDER BY score DESC, evaluatedAt ASC")
    fun observeParticipationsForExam(examId: String): Flow<List<SundayExamParticipationEntity>>

    @Query("SELECT * FROM sunday_exam_participations WHERE studentId = :studentId ORDER BY createdAt DESC")
    fun getAllParticipationsForStudent(studentId: String): Flow<List<SundayExamParticipationEntity>>

    @Query("SELECT * FROM sunday_exam_participations WHERE studentId = :studentId ORDER BY createdAt DESC")
    suspend fun getAllParticipationsForStudentSync(studentId: String): List<SundayExamParticipationEntity>

    @Query("SELECT * FROM sunday_exam_participations WHERE studentId = :studentId AND status IN ('SUBMITTED', 'AUTO_SUBMITTED', 'RESULT_PUBLISHED') ORDER BY createdAt DESC LIMIT :limit")
    suspend fun getSubmittedParticipationsForStudent(studentId: String, limit: Int = 10): List<SundayExamParticipationEntity>
}

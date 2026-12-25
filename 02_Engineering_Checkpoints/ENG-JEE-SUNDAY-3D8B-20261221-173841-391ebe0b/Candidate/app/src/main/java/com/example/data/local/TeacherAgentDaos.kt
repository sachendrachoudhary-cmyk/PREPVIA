package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.TeachingActionEntity
import com.example.data.model.TeachingInteractionEntity
import com.example.data.model.TeachingOutcomeEntity
import com.example.data.model.TeachingSessionEntity
import kotlinx.coroutines.flow.Flow

/**
 * Phase 2C DAOs for AI Teacher Agent & Instructional Orchestration
 */

@Dao
interface TeachingSessionDao {
    @Query("SELECT * FROM teaching_sessions WHERE studentId = :studentId ORDER BY lastActiveAt DESC")
    fun getAllSessions(studentId: String): Flow<List<TeachingSessionEntity>>

    @Query("SELECT * FROM teaching_sessions WHERE studentId = :studentId ORDER BY lastActiveAt DESC")
    suspend fun getAllSessionsSync(studentId: String): List<TeachingSessionEntity>

    @Query("SELECT * FROM teaching_sessions WHERE id = :sessionId LIMIT 1")
    fun observeSession(sessionId: String): Flow<TeachingSessionEntity?>

    @Query("SELECT * FROM teaching_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getSessionById(sessionId: String): TeachingSessionEntity?

    @Query("SELECT * FROM teaching_sessions WHERE studentId = :studentId AND isCompleted = 0 ORDER BY lastActiveAt DESC LIMIT 1")
    suspend fun getActiveSession(studentId: String): TeachingSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: TeachingSessionEntity)

    @Update
    suspend fun updateSession(session: TeachingSessionEntity)

    @Query("DELETE FROM teaching_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: String)
}

@Dao
interface TeachingActionDao {
    @Query("SELECT * FROM teaching_actions WHERE sessionId = :sessionId ORDER BY sequenceOrder ASC")
    fun getActionsForSession(sessionId: String): Flow<List<TeachingActionEntity>>

    @Query("SELECT * FROM teaching_actions WHERE sessionId = :sessionId ORDER BY sequenceOrder ASC")
    suspend fun getActionsForSessionSync(sessionId: String): List<TeachingActionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAction(action: TeachingActionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActions(actions: List<TeachingActionEntity>)
}

@Dao
interface TeachingInteractionDao {
    @Query("SELECT * FROM teaching_interactions WHERE sessionId = :sessionId ORDER BY createdAt ASC")
    fun getInteractionsForSession(sessionId: String): Flow<List<TeachingInteractionEntity>>

    @Query("SELECT * FROM teaching_interactions WHERE sessionId = :sessionId ORDER BY createdAt ASC")
    suspend fun getInteractionsForSessionSync(sessionId: String): List<TeachingInteractionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInteraction(interaction: TeachingInteractionEntity)
}

@Dao
interface TeachingOutcomeDao {
    @Query("SELECT * FROM teaching_outcomes WHERE studentId = :studentId ORDER BY evaluatedAt DESC")
    fun getOutcomesForStudent(studentId: String): Flow<List<TeachingOutcomeEntity>>

    @Query("SELECT * FROM teaching_outcomes WHERE studentId = :studentId ORDER BY evaluatedAt DESC")
    suspend fun getOutcomesForStudentSync(studentId: String): List<TeachingOutcomeEntity>

    @Query("SELECT * FROM teaching_outcomes WHERE sessionId = :sessionId LIMIT 1")
    suspend fun getOutcomeForSession(sessionId: String): TeachingOutcomeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOutcome(outcome: TeachingOutcomeEntity)
}

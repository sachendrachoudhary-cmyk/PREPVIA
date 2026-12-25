package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AdaptiveRecommendationEntity
import com.example.data.model.AdminAdaptiveConfigEntity
import com.example.data.model.ConfidenceCalibrationEntity
import com.example.data.model.LearnerConceptStateEntity
import com.example.data.model.LearningPlanEntity
import com.example.data.model.LearningSessionEntity
import com.example.data.model.MistakeDiagnosisEntity
import com.example.data.model.ReadinessSnapshotEntity
import com.example.data.model.RetentionStateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LearnerConceptStateDao {
    @Query("SELECT * FROM learner_concept_states WHERE studentId = :studentId")
    fun getAllConceptStates(studentId: String): Flow<List<LearnerConceptStateEntity>>

    @Query("SELECT * FROM learner_concept_states WHERE studentId = :studentId")
    suspend fun getAllConceptStatesSync(studentId: String): List<LearnerConceptStateEntity>

    @Query("SELECT * FROM learner_concept_states WHERE conceptId = :conceptId AND studentId = :studentId ORDER BY updatedAt DESC LIMIT 1")
    fun observeConceptState(conceptId: String, studentId: String): Flow<LearnerConceptStateEntity?>

    @Query("SELECT * FROM learner_concept_states WHERE conceptId = :conceptId AND studentId = :studentId ORDER BY updatedAt DESC LIMIT 1")
    suspend fun getConceptState(conceptId: String, studentId: String): LearnerConceptStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateState(state: LearnerConceptStateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateStates(states: List<LearnerConceptStateEntity>)

    @Query("UPDATE learner_concept_states SET difficultyLevel = :difficulty, updatedAt = :updatedAt WHERE conceptId = :conceptId AND studentId = :studentId")
    suspend fun updateDifficulty(conceptId: String, studentId: String, difficulty: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM learner_concept_states WHERE studentId = :studentId")
    suspend fun clearStatesForStudent(studentId: String)
}

@Dao
interface MistakeDiagnosisDao {
    @Query("SELECT * FROM mistake_diagnoses WHERE studentId = :studentId ORDER BY diagnosedAt DESC")
    fun getAllDiagnoses(studentId: String): Flow<List<MistakeDiagnosisEntity>>

    @Query("SELECT * FROM mistake_diagnoses WHERE studentId = :studentId ORDER BY diagnosedAt DESC")
    suspend fun getAllDiagnosesSync(studentId: String): List<MistakeDiagnosisEntity>

    @Query("SELECT * FROM mistake_diagnoses WHERE studentId = :studentId AND recoveryStatus != 'RESOLVED' ORDER BY severity DESC, diagnosedAt DESC")
    fun getUnresolvedDiagnoses(studentId: String): Flow<List<MistakeDiagnosisEntity>>

    @Query("SELECT * FROM mistake_diagnoses WHERE studentId = :studentId AND recoveryStatus != 'RESOLVED' ORDER BY severity DESC, diagnosedAt DESC")
    suspend fun getUnresolvedDiagnosesSync(studentId: String): List<MistakeDiagnosisEntity>

    @Query("SELECT * FROM mistake_diagnoses WHERE questionId = :questionId AND studentId = :studentId LIMIT 1")
    suspend fun getDiagnosisForQuestion(questionId: String, studentId: String): MistakeDiagnosisEntity?

    @Query("SELECT * FROM mistake_diagnoses WHERE conceptId = :conceptId AND studentId = :studentId")
    suspend fun getDiagnosesForConcept(conceptId: String, studentId: String): List<MistakeDiagnosisEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiagnosis(diagnosis: MistakeDiagnosisEntity)

    @Update
    suspend fun updateDiagnosis(diagnosis: MistakeDiagnosisEntity)

    @Query("UPDATE mistake_diagnoses SET recoveryStatus = :status, resolvedAt = :resolvedAt WHERE id = :id")
    suspend fun updateRecoveryStatus(id: String, status: String, resolvedAt: Long? = null)

    @Query("UPDATE mistake_diagnoses SET escalationLevel = escalationLevel + 1, recommendedStrategy = 'deep_remediation' WHERE id = :id")
    suspend fun escalateDiagnosis(id: String)
}

@Dao
interface AdaptiveRecommendationDao {
    @Query("SELECT * FROM adaptive_recommendations WHERE studentId = :studentId ORDER BY priorityScore DESC")
    fun getAllRecommendations(studentId: String): Flow<List<AdaptiveRecommendationEntity>>

    @Query("SELECT * FROM adaptive_recommendations WHERE studentId = :studentId ORDER BY priorityScore DESC")
    suspend fun getAllRecommendationsSync(studentId: String): List<AdaptiveRecommendationEntity>

    @Query("SELECT * FROM adaptive_recommendations WHERE studentId = :studentId AND isPrimaryDailyFocus = 1 LIMIT 1")
    fun getPrimaryDailyRecommendation(studentId: String): Flow<AdaptiveRecommendationEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecommendations(recommendations: List<AdaptiveRecommendationEntity>)

    @Query("DELETE FROM adaptive_recommendations WHERE studentId = :studentId")
    suspend fun clearRecommendations(studentId: String)
}

@Dao
interface LearningSessionDao {
    @Query("SELECT * FROM learning_sessions WHERE studentId = :studentId ORDER BY startedAt DESC")
    fun getAllSessions(studentId: String): Flow<List<LearningSessionEntity>>

    @Query("SELECT * FROM learning_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getSessionById(sessionId: String): LearningSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: LearningSessionEntity)

    @Update
    suspend fun updateSession(session: LearningSessionEntity)
}

@Dao
interface ConfidenceCalibrationDao {
    @Query("SELECT * FROM confidence_calibrations WHERE studentId = :studentId ORDER BY timestamp DESC")
    fun getAllCalibrations(studentId: String): Flow<List<ConfidenceCalibrationEntity>>

    @Query("SELECT * FROM confidence_calibrations WHERE studentId = :studentId")
    suspend fun getAllCalibrationsSync(studentId: String): List<ConfidenceCalibrationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalibration(calibration: ConfidenceCalibrationEntity)
}

@Dao
interface RetentionStateDao {
    @Query("SELECT * FROM retention_states WHERE studentId = :studentId")
    fun getAllRetentionStates(studentId: String): Flow<List<RetentionStateEntity>>

    @Query("SELECT * FROM retention_states WHERE studentId = :studentId")
    suspend fun getAllRetentionStatesSync(studentId: String): List<RetentionStateEntity>

    @Query("SELECT * FROM retention_states WHERE conceptId = :conceptId AND studentId = :studentId ORDER BY updatedAt DESC LIMIT 1")
    suspend fun getRetentionState(conceptId: String, studentId: String): RetentionStateEntity?

    @Query("SELECT * FROM retention_states WHERE studentId = :studentId AND nextScheduledRecall <= :currentTime")
    fun getDueRetentionRecalls(studentId: String, currentTime: Long): Flow<List<RetentionStateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateRetention(retention: RetentionStateEntity)
}

@Dao
interface LearningPlanDao {
    @Query("SELECT * FROM learning_plans WHERE studentId = :studentId ORDER BY generatedAt DESC LIMIT 1")
    fun getLatestPlan(studentId: String): Flow<LearningPlanEntity?>

    @Query("SELECT * FROM learning_plans WHERE studentId = :studentId ORDER BY generatedAt DESC LIMIT 1")
    suspend fun getLatestPlanSync(studentId: String): LearningPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: LearningPlanEntity)
}

@Dao
interface ReadinessSnapshotDao {
    @Query("SELECT * FROM readiness_snapshots WHERE studentId = :studentId ORDER BY calculatedAt DESC LIMIT 1")
    fun getLatestReadiness(studentId: String): Flow<ReadinessSnapshotEntity?>

    @Query("SELECT * FROM readiness_snapshots WHERE studentId = :studentId ORDER BY calculatedAt DESC")
    fun getReadinessHistory(studentId: String): Flow<List<ReadinessSnapshotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshot(snapshot: ReadinessSnapshotEntity)
}

@Dao
interface AdminAdaptiveConfigDao {
    @Query("SELECT * FROM admin_adaptive_configs WHERE id = :id LIMIT 1")
    fun getConfig(id: String = "default_config"): Flow<AdminAdaptiveConfigEntity?>

    @Query("SELECT * FROM admin_adaptive_configs WHERE id = :id LIMIT 1")
    suspend fun getConfigSync(id: String = "default_config"): AdminAdaptiveConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateConfig(config: AdminAdaptiveConfigEntity)
}

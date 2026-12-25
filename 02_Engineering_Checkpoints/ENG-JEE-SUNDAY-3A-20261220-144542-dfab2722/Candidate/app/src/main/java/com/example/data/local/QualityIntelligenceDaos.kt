package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ContentClaimEntity
import com.example.data.model.ContentHealthEntity
import com.example.data.model.ContentVersionEntity
import com.example.data.model.HumanAuditEntity
import com.example.data.model.QualityAuditQueueItemEntity
import com.example.data.model.QualitySignalEntity
import com.example.data.model.QuestionFeedbackEntity
import com.example.data.model.SourceEvidenceEntity
import com.example.data.model.StudentFeedbackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SourceEvidenceDao {
    @Query("SELECT * FROM source_evidence WHERE conceptId = :conceptId")
    fun getEvidenceForConcept(conceptId: String): Flow<List<SourceEvidenceEntity>>

    @Query("SELECT * FROM source_evidence WHERE conceptId = :conceptId")
    suspend fun getEvidenceForConceptSync(conceptId: String): List<SourceEvidenceEntity>

    @Query("SELECT * FROM source_evidence ORDER BY createdAt DESC")
    fun getAllEvidence(): Flow<List<SourceEvidenceEntity>>

    @Query("SELECT * FROM source_evidence ORDER BY createdAt DESC")
    suspend fun getAllEvidenceSync(): List<SourceEvidenceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvidence(evidence: List<SourceEvidenceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSingleEvidence(evidence: SourceEvidenceEntity)

    @Query("UPDATE source_evidence SET evidenceStatus = :status, verifiedBy = :verifiedBy, verifiedAt = :verifiedAt WHERE evidenceId = :evidenceId")
    suspend fun updateEvidenceStatus(evidenceId: String, status: String, verifiedBy: String, verifiedAt: Long = System.currentTimeMillis())
}

@Dao
interface ContentClaimDao {
    @Query("SELECT * FROM content_claims WHERE conceptId = :conceptId ORDER BY priorityLevel ASC")
    fun getClaimsForConcept(conceptId: String): Flow<List<ContentClaimEntity>>

    @Query("SELECT * FROM content_claims WHERE conceptId = :conceptId ORDER BY priorityLevel ASC")
    suspend fun getClaimsForConceptSync(conceptId: String): List<ContentClaimEntity>

    @Query("SELECT * FROM content_claims ORDER BY priorityLevel ASC")
    fun getAllClaims(): Flow<List<ContentClaimEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClaims(claims: List<ContentClaimEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClaim(claim: ContentClaimEntity)

    @Query("UPDATE content_claims SET verificationStatus = :status, notes = :notes WHERE id = :id")
    suspend fun updateClaimVerification(id: String, status: String, notes: String)
}

@Dao
interface HumanAuditDao {
    @Query("SELECT * FROM human_audits WHERE conceptId = :conceptId ORDER BY auditedAt DESC LIMIT 1")
    fun getLatestAuditForConcept(conceptId: String): Flow<HumanAuditEntity?>

    @Query("SELECT * FROM human_audits WHERE conceptId = :conceptId ORDER BY auditedAt DESC LIMIT 1")
    suspend fun getLatestAuditForConceptSync(conceptId: String): HumanAuditEntity?

    @Query("SELECT * FROM human_audits ORDER BY auditedAt DESC")
    fun getAllAudits(): Flow<List<HumanAuditEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAudit(audit: HumanAuditEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAudits(audits: List<HumanAuditEntity>)
}

@Dao
interface QualityAuditQueueDao {
    @Query("SELECT * FROM quality_audit_queue ORDER BY urgencyScore DESC, queuedAt ASC")
    fun getAllQueueItems(): Flow<List<QualityAuditQueueItemEntity>>

    @Query("SELECT * FROM quality_audit_queue ORDER BY urgencyScore DESC, queuedAt ASC")
    suspend fun getAllQueueItemsSync(): List<QualityAuditQueueItemEntity>

    @Query("SELECT * FROM quality_audit_queue WHERE status = 'PENDING' ORDER BY urgencyScore DESC")
    fun getPendingQueueItems(): Flow<List<QualityAuditQueueItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQueueItem(item: QualityAuditQueueItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQueueItems(items: List<QualityAuditQueueItemEntity>)

    @Query("UPDATE quality_audit_queue SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)

    @Query("DELETE FROM quality_audit_queue WHERE id = :id")
    suspend fun deleteQueueItem(id: String)
}

@Dao
interface StudentFeedbackDao {
    @Query("SELECT * FROM student_feedback WHERE conceptId = :conceptId ORDER BY createdAt DESC")
    fun getFeedbackForConcept(conceptId: String): Flow<List<StudentFeedbackEntity>>

    @Query("SELECT * FROM student_feedback ORDER BY createdAt DESC")
    fun getAllFeedback(): Flow<List<StudentFeedbackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedback(feedback: StudentFeedbackEntity)

    @Query("SELECT * FROM student_feedback WHERE isSynced = 0")
    suspend fun getUnsyncedFeedback(): List<StudentFeedbackEntity>

    @Query("UPDATE student_feedback SET isSynced = 1 WHERE id = :id")
    suspend fun markSynced(id: String)
}

@Dao
interface QuestionFeedbackDao {
    @Query("SELECT * FROM question_feedback WHERE questionId = :questionId ORDER BY createdAt DESC")
    fun getFeedbackForQuestion(questionId: String): Flow<List<QuestionFeedbackEntity>>

    @Query("SELECT * FROM question_feedback ORDER BY createdAt DESC")
    fun getAllQuestionFeedback(): Flow<List<QuestionFeedbackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestionFeedback(feedback: QuestionFeedbackEntity)

    @Query("SELECT * FROM question_feedback WHERE isSynced = 0")
    suspend fun getUnsyncedQuestionFeedback(): List<QuestionFeedbackEntity>

    @Query("UPDATE question_feedback SET isSynced = 1 WHERE id = :id")
    suspend fun markSynced(id: String)
}

@Dao
interface ContentHealthDao {
    @Query("SELECT * FROM content_health WHERE conceptId = :conceptId LIMIT 1")
    fun getHealthForConcept(conceptId: String): Flow<ContentHealthEntity?>

    @Query("SELECT * FROM content_health WHERE conceptId = :conceptId LIMIT 1")
    suspend fun getHealthForConceptSync(conceptId: String): ContentHealthEntity?

    @Query("SELECT * FROM content_health")
    fun getAllHealth(): Flow<List<ContentHealthEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHealth(health: ContentHealthEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllHealth(healthList: List<ContentHealthEntity>)
}

@Dao
interface ContentVersionDao {
    @Query("SELECT * FROM content_versions WHERE conceptId = :conceptId ORDER BY versionNumber DESC")
    fun getVersionsForConcept(conceptId: String): Flow<List<ContentVersionEntity>>

    @Query("SELECT * FROM content_versions ORDER BY createdAt DESC")
    fun getAllVersions(): Flow<List<ContentVersionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVersion(version: ContentVersionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVersions(versions: List<ContentVersionEntity>)
}

@Dao
interface QualitySignalDao {
    @Query("SELECT * FROM quality_signals ORDER BY detectedAt DESC")
    fun getAllSignals(): Flow<List<QualitySignalEntity>>

    @Query("SELECT * FROM quality_signals WHERE entityId = :entityId ORDER BY detectedAt DESC")
    fun getSignalsForEntity(entityId: String): Flow<List<QualitySignalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSignal(signal: QualitySignalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSignals(signals: List<QualitySignalEntity>)

    @Query("UPDATE quality_signals SET isResolved = 1 WHERE id = :id")
    suspend fun resolveSignal(id: String)
}

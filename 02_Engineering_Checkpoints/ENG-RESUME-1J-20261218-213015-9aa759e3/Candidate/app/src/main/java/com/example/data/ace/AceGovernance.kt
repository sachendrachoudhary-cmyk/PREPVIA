package com.example.data.ace

import androidx.room.*

/** Local staging registry. A row is not proof of a human identity. */
@Entity(tableName = "ace_reviewers", primaryKeys = ["reviewerId", "subjectId", "role"])
data class AceAcademicReviewerEntity(val reviewerId: String, val subjectId: String, val role: String, val enabled: Boolean)

@Entity(tableName = "ace_package_membership", primaryKeys = ["recordType", "recordId"])
data class AcePackageMembershipEntity(val recordType: String, val recordId: String, val packageId: String)

@Dao
interface AceGovernanceDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReviewer(row: AceAcademicReviewerEntity)
    @Query("SELECT * FROM ace_reviewers WHERE reviewerId = :id AND subjectId = :subject AND role = :role AND enabled = 1 LIMIT 1")
    suspend fun activeReviewer(id: String, subject: String, role: String): AceAcademicReviewerEntity?
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMembership(row: AcePackageMembershipEntity)
    @Query("SELECT * FROM ace_package_membership WHERE recordType = :type AND recordId = :id LIMIT 1")
    suspend fun membership(type: String, id: String): AcePackageMembershipEntity?
}

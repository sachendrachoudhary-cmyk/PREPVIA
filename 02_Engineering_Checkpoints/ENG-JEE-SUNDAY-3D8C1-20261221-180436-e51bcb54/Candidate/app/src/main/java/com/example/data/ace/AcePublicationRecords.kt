package com.example.data.ace

import androidx.room.*

/** Synthetic staging evidence only; never proof of authenticated human review. */
@Entity(tableName="ace_approval_evidence", primaryKeys=["packageId", "version"])
data class AceApprovalEvidenceEntity(val packageId:String, val version:Int, val packageSha:String, val snapshotSha:String, val reviewerId:String, val decision:String, val evidenceRef:String, val reviewedAt:Long)
@Entity(tableName="ace_publication_events", primaryKeys=["packageId", "version", "kind"])
data class AcePublicationEventEntity(val packageId:String, val version:Int, val kind:String, val packageSha:String, val snapshotSha:String, val actorId:String, val occurredAt:Long)
@Dao
interface AcePublicationDao {
    @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insertApproval(row:AceApprovalEvidenceEntity)
    @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insertEvent(row:AcePublicationEventEntity)
    @Query("SELECT * FROM ace_approval_evidence WHERE packageId=:id AND version=:version") suspend fun approval(id:String, version:Int):AceApprovalEvidenceEntity?
    @Query("SELECT * FROM ace_publication_events WHERE packageId=:id AND version=:version AND kind=:kind") suspend fun event(id:String, version:Int, kind:String):AcePublicationEventEntity?
    @Query("SELECT * FROM ace_publication_events WHERE packageId=:id AND version=:version ORDER BY occurredAt, kind") suspend fun events(id:String, version:Int):List<AcePublicationEventEntity>
    @Query("SELECT * FROM ace_package_membership WHERE packageId=:id ORDER BY recordType, recordId") suspend fun members(id:String):List<AcePackageMembershipEntity>
}

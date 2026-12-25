package com.example.data.ace

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Entity(tableName = "ace_package_revisions", primaryKeys = ["packageId", "contentVersion"])
data class AcePackageRevision(
    val packageId: String, val contentVersion: Int, val schemaVersion: Int,
    val sha256: String, val previousVersion: Int?, val status: String,
    val importedAt: Long, val chaptersAdded: Int, val conceptsAdded: Int,
    val notesAdded: Int, val questionsAdded: Int, val changeSummary: String
)

@Dao
interface AcePackageRevisionDao {
    @Query("SELECT * FROM ace_package_revisions WHERE packageId = :id ORDER BY contentVersion DESC LIMIT 1")
    suspend fun latest(id: String): AcePackageRevision?
    @Query("SELECT * FROM ace_package_revisions WHERE packageId = :id ORDER BY contentVersion ASC")
    suspend fun history(id: String): List<AcePackageRevision>
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(revision: AcePackageRevision)
}

package com.example.data.ace

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import org.json.JSONObject
import java.security.MessageDigest
import java.util.Locale

/** Staging-only additive revisions. Never wired to student startup. */
internal class AceVersionedDraftImporter(private val db: AppDatabase) {
    private val bulk = AceBulkDraftImporter(db) // retains the in-memory guard
    data class Result(val skipped: Boolean, val revision: AcePackageRevision)
    suspend fun importDraft(raw: String, expectedSha256: String): Result {
        require(raw.length <= 4_000_000)
        val digest = sha(raw)
        require(expectedSha256.matches(Regex("[0-9a-fA-F]{64}")) && digest.equals(expectedSha256, true))
        val p = JSONObject(raw)
        require(p.keys().asSequence().toSet() == setOf("schemaVersion", "contentVersion", "status", "packageId", "units"))
        require(p.get("schemaVersion") == 2 && p.get("contentVersion") is Int && p.get("status") == "draft")
        val id = p.get("packageId") as? String ?: throw IllegalArgumentException("Package ID must be text")
        require(id.matches(Regex("ace_[a-z0-9_]{1,120}")))
        val version = p.getInt("contentVersion")
        require(version > 0)
        return db.withTransaction {
            val dao = db.acePackageRevisionDao()
            val latest = dao.latest(id)
            if (latest != null && version == latest.contentVersion) {
                require(latest.sha256 == digest) { "Version fingerprint conflict" }
                return@withTransaction Result(true, latest)
            }
            require(if (latest == null) version == 1 else version.toLong() == latest.contentVersion.toLong() + 1L) {
                "Version must start at 1 and advance by exactly one"
            }
            // The accepted v2 importer validates the payload with its original v1 revision contract.
            // Registry retains the original envelope fingerprint and actual package revision.
            val normalized = JSONObject(raw).put("contentVersion", 1).toString()
            val report = bulk.importDraft(normalized, sha(normalized))
            val row = AcePackageRevision(id, version, 2, digest, latest?.contentVersion, "draft",
                System.currentTimeMillis(), report.chaptersAdded, report.conceptsAdded,
                report.notesAdded, report.questionsAdded, "Additive staging import")
            dao.insert(row)
            Result(false, row)
        }
    }
    private fun sha(raw: String) = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        .joinToString("") { String.format(Locale.ROOT, "%02x", it.toInt() and 255) }
}

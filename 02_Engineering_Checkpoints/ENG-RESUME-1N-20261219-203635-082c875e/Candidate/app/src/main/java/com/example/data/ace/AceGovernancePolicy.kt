package com.example.data.ace

import com.example.data.local.AppDatabase

/** Staging policy only; not an authentication service or publication writer. */
internal class AceGovernancePolicy(private val db: AppDatabase) {
    init { require(db.openHelper.databaseName == null) }
    enum class Status { DRAFT, AI_REVIEWED, REVIEW_PENDING, APPROVED, PUBLISHED, QUARANTINED, REJECTED, RETIRED }
    enum class Role { AUTHOR, AI_VALIDATOR, REVIEWER, PUBLISHER }
    // Privileged transitions are intentionally denied until revision-bound evidence exists.
    fun permitsStagingTransition(from: Status, to: Status, role: Role): Boolean = when (role) {
        Role.AI_VALIDATOR -> from == Status.DRAFT && to == Status.AI_REVIEWED
        Role.AUTHOR -> from == Status.AI_REVIEWED && to == Status.REVIEW_PENDING
        else -> false
    }
    suspend fun hasLocalAssignment(id: String, subject: String, role: Role): Boolean {
        if (id.isBlank() || subject.isBlank() || role !in setOf(Role.REVIEWER, Role.PUBLISHER)) return false
        return db.aceGovernanceDao().activeReviewer(id, subject, role.name) != null
    }
}

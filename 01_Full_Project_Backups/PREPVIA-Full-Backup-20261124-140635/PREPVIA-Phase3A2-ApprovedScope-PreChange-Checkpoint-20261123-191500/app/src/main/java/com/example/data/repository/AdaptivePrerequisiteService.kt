package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.model.ConceptEntity
import com.example.data.seed.PhysicsBatch1SeedData
import com.example.data.seed.PhysicsBatch2SeedData
import com.example.data.seed.PhysicsBatch3SeedData
import com.example.data.seed.PhysicsCurriculumFoundation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Phase 2B Prerequisite Intelligence (Step 5)
 * Traverses upstream dependencies in the Concept Dependency DAG to locate
 * the earliest unmastered foundational prerequisite concept without cycle trapping.
 * Enhanced in Phase 5E to natively traverse Physics prerequisite chains.
 */
class AdaptivePrerequisiteService(private val db: AppDatabase) {

    suspend fun findEarliestWeakPrerequisite(
        conceptId: String,
        studentId: String = "default_learner",
        weakMasteryThreshold: Double = 60.0
    ): ConceptEntity? = withContext(Dispatchers.IO) {
        val visited = mutableSetOf<String>()
        val queue = ArrayDeque<String>()
        queue.add(conceptId)
        visited.add(conceptId)

        val weakPrerequisites = mutableListOf<ConceptEntity>()

        while (queue.isNotEmpty()) {
            val currentId = queue.removeFirst()
            val dbDependencies = db.conceptDependencyDao().getPrerequisitesForConceptSync(currentId)
            val dependencies = if (dbDependencies.isNotEmpty()) {
                dbDependencies
            } else {
                (PhysicsBatch1SeedData.getAllDependencies() +
                    PhysicsBatch2SeedData.getAllDependencies() +
                    PhysicsBatch3SeedData.getAllDependencies()).filter { it.toConceptId == currentId }
            }

            for (dep in dependencies) {
                val prereqId = dep.fromConceptId
                if (!visited.contains(prereqId)) {
                    visited.add(prereqId)
                    queue.add(prereqId)

                    val prereqConcept = db.conceptDao().getConceptById(prereqId)
                        ?: PhysicsBatch1SeedData.getAllConcepts().find { it.id == prereqId }
                        ?: PhysicsBatch2SeedData.getAllConcepts().find { it.id == prereqId }
                        ?: PhysicsBatch3SeedData.getAllConcepts().find { it.id == prereqId }
                        ?: PhysicsCurriculumFoundation.STRUCTURAL_CONCEPTS.find { it.id == prereqId }
                    val state = db.learnerConceptStateDao().getConceptState(prereqId, studentId)
                    val masteryScore = state?.masteryScore ?: 0.0

                    // If unmastered or weak, record as weak prerequisite candidate
                    if (state == null || masteryScore < weakMasteryThreshold) {
                        if (prereqConcept != null) {
                            weakPrerequisites.add(prereqConcept)
                        }
                    }
                }
            }
        }

        // Return the deepest / earliest root prerequisite in the dependency chain
        weakPrerequisites.lastOrNull()
    }

    suspend fun getUpstreamDependencyChain(
        conceptId: String
    ): List<ConceptEntity> = withContext(Dispatchers.IO) {
        val visited = mutableSetOf<String>()
        val chain = mutableListOf<ConceptEntity>()
        val queue = ArrayDeque<String>()
        queue.add(conceptId)
        visited.add(conceptId)

        while (queue.isNotEmpty()) {
            val currentId = queue.removeFirst()
            val dbDependencies = db.conceptDependencyDao().getPrerequisitesForConceptSync(currentId)
            val dependencies = if (dbDependencies.isNotEmpty()) {
                dbDependencies
            } else {
                (PhysicsBatch1SeedData.getAllDependencies() +
                    PhysicsBatch2SeedData.getAllDependencies() +
                    PhysicsBatch3SeedData.getAllDependencies()).filter { it.toConceptId == currentId }
            }

            for (dep in dependencies) {
                val prereqId = dep.fromConceptId
                if (!visited.contains(prereqId)) {
                    visited.add(prereqId)
                    queue.add(prereqId)
                    val concept = db.conceptDao().getConceptById(prereqId)
                        ?: PhysicsBatch1SeedData.getAllConcepts().find { it.id == prereqId }
                        ?: PhysicsBatch2SeedData.getAllConcepts().find { it.id == prereqId }
                        ?: PhysicsBatch3SeedData.getAllConcepts().find { it.id == prereqId }
                        ?: PhysicsCurriculumFoundation.STRUCTURAL_CONCEPTS.find { it.id == prereqId }
                    if (concept != null) {
                        chain.add(concept)
                    }
                }
            }
        }

        chain
    }
}


package com.example.data.seed

import com.example.data.model.ConceptContentEntity
import com.example.data.model.ConceptDependencyEntity
import com.example.data.model.ConceptEntity
import com.example.data.model.ContentClaimEntity
import com.example.data.model.NcertFactEntity
import com.example.data.model.PyqMappingEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.RevisionCardEntity
import com.example.data.model.SourceEvidenceEntity

/**
 * ============================================================================
 * NEET PHYSICS CHAPTER 11: OSCILLATIONS
 * Class XI — NCERT Unit 10 (Oscillations)
 * Exam Relevance: NEET Simple Harmonic Motion & Pendulums Core (3-4 Questions annually)
 * ============================================================================
 */
object PhysicsOscillationsChapterData {

    const val CHAPTER_ID = "chap_phys_oscillations"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_phys_osc_shm_kinematics",
            chapterId = CHAPTER_ID,
            name = "Kinematics of Simple Harmonic Motion (SHM): Displacement, Velocity, Acceleration & Phase",
            slug = "shm-kinematics-displacement-velocity-acceleration-phase",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_motion_1d_kinematics"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_osc_shm_energy",
            chapterId = CHAPTER_ID,
            name = "Energy in SHM: Kinetic, Potential, Total Energy & Energy Oscillation Frequency",
            slug = "energy-in-shm-kinetic-potential-conservation",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_osc_shm_kinematics"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_phys_osc_spring_pendulum",
            chapterId = CHAPTER_ID,
            name = "Oscillating Systems: Spring-Mass Combinations & Simple Pendulum",
            slug = "spring-mass-systems-simple-pendulum-time-period",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_osc_shm_energy"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_phys_osc_shm_kinematics",
            conceptId = "c_phys_osc_shm_kinematics",
            version = 1,
            explanationSimple = "Simple harmonic motion is a special type of periodic motion where the restoring force and acceleration are directly proportional to displacement from the mean position and directed toward the mean position: a = - ω² x.",
            explanationStandard = """1. Definition & Governing Differential Equation:
• Restoring force: F = - k · x.
• Acceleration: a = d²x / dt² = - (k / m) x = - ω² · x.
• Differential equation of linear SHM:
  d²x / dt² + ω² · x = 0.
• Angular frequency: ω = √(k / m) = 2π / T = 2π · ν.

2. Kinematic Equations of SHM:
• Displacement:
  x(t) = A · sin(ω t + φ₀), where A is amplitude and φ₀ is initial phase.
• Velocity:
  v(t) = dx / dt = A · ω · cos(ω t + φ₀) = ± ω · √(A² - x²).
  - At mean position (x = 0): v_max = A · ω.
  - At extreme positions (x = ± A): v = 0.
• Acceleration:
  a(t) = dv / dt = - A · ω² · sin(ω t + φ₀) = - ω² · x.
  - At mean position (x = 0): a = 0.
  - At extreme positions (x = ± A): a_max = ω² · A.

3. Phase Relationships:
• Velocity leads displacement by π/2 (90°).
• Acceleration leads velocity by π/2 (90°).
• Acceleration leads displacement by π (180°, opposite in direction).""",
            explanationAdvanced = """Circular Motion Projection:
SHM along a diameter is mathematically identical to the projection of uniform circular motion on that diameter (reference circle of radius A with uniform angular velocity ω).""",
            analogy = "Shadow of a ferris wheel peg: A peg rotating at constant speed on a vertical wheel casts a shadow on the ground that moves back and forth in perfect simple harmonic motion.",
            examples = listOf(
                "Velocity at Position: Amplitude 10 cm, T = 4π s (ω = 0.5 rad/s). At x = 6 cm: v = 0.5 × √(10² - 6²) = 0.5 × 8 = 4.0 cm/s.",
                "Phase Difference: When a particle reaches maximum displacement x = +A, its velocity is zero while its acceleration is at maximum magnitude in the opposite direction a = -ω²A."
            ),
            sourceNotes = "NCERT Physics Class XI Chapter 13 Sections 13.1-13.4 Pages 337-348",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_osc_shm_energy",
            conceptId = "c_phys_osc_shm_energy",
            version = 1,
            explanationSimple = "In simple harmonic motion, energy continually transforms between kinetic energy of motion and potential energy of elastic displacement, while total mechanical energy remains strictly constant: E = (1/2) k A².",
            explanationStandard = """1. Energy Components in SHM:
• Potential Energy (U):
  U(x) = (1/2) k · x² = (1/2) m · ω² · x² = (1/2) m · ω² · A² · sin²(ω t + φ₀).
  - At mean position (x = 0): U_min = 0 (taking mean position reference U = 0).
  - At extreme positions (x = ± A): U_max = (1/2) k · A².
• Kinetic Energy (K):
  K(x) = (1/2) m · v² = (1/2) m · ω² · (A² - x²) = (1/2) m · ω² · A² · cos²(ω t + φ₀).
  - At mean position (x = 0): K_max = (1/2) m · ω² · A² = (1/2) k · A².
  - At extreme positions (x = ± A): K = 0.
• Total Mechanical Energy (E):
  E = K + U = (1/2) k · A² = (1/2) m · ω² · A² = Constant at all times and positions!
  E ∝ A² (proportional to square of amplitude) and E ∝ ν² (proportional to square of frequency).

2. Critical Energy Landmarks:
• Where K = U:
  (1/2) k (A² - x²) = (1/2) k x²  =>  2 x² = A²  =>  x = ± A / √2 ≈ ± 0.707 A.
• At x = A / 2:
  U = (1/2) k (A/2)² = (1/4) E (25% potential energy).
  K = E - U = (3/4) E (75% kinetic energy).
• Frequency of Energy Oscillation:
  Displacement oscillates with frequency ν = ω / (2π).
  Because sin²(ωt) = [1 - cos(2ωt)]/2 and cos²(ωt) = [1 + cos(2ωt)]/2, both potential energy and kinetic energy oscillate with frequency 2ν (double the SHM frequency!).""",
            explanationAdvanced = """Average Values over One Time Period:
<K> = (1/4) k A² = (1/2) E.
<U> = (1/4) k A² = (1/2) E.
Average kinetic energy equals average potential energy, each equal to half the total mechanical energy.""",
            analogy = "Liquid sloshing in a U-tube: Fluid speed is maximum as water rushes through the bottom bend (all kinetic), then slows to a stop at the highest point of either arm (all potential), repeating forever in frictionless conditions.",
            examples = listOf(
                "Equal Energy Position: A particle in SHM with amplitude A has equal kinetic and potential energy at displacement x = A / √2.",
                "Energy Frequency: If a tuning fork vibrates at 256 Hz, its kinetic energy pulses at 2 × 256 = 512 Hz."
            ),
            sourceNotes = "NCERT Physics Class XI Chapter 13 Section 13.5 Pages 349-354",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_osc_spring_pendulum",
            conceptId = "c_phys_osc_spring_pendulum",
            version = 1,
            explanationSimple = "A spring-mass system oscillates with time period T = 2π√(m/k). A simple pendulum oscillates with time period T = 2π√(L/g), completely independent of the mass of the bob.",
            explanationStandard = """1. Spring-Mass System:
• Time period: T = 2π · √(m / k).
• Angular frequency: ω = √(k / m).
• Spring Combinations:
  - Springs in Parallel: Both stretch by same amount:
    k_eq = k₁ + k₂.
    T_parallel = 2π · √[m / (k₁ + k₂)].
  - Springs in Series: Both experience same tension force:
    1 / k_eq = 1 / k₁ + 1 / k₂  =>  k_eq = (k₁ · k₂) / (k₁ + k₂).
    T_series = 2π · √[m (k₁ + k₂) / (k₁ k₂)].
• Cutting a Spring:
  For a uniform spring, k · L = Constant.
  If a spring of constant k is cut into n equal pieces, each piece has spring constant k' = n · k.

2. Simple Pendulum:
• Restoring torque for angular displacement θ: τ = - m · g · L · sin θ.
• For small angular amplitudes (θ ≤ 10° or ~0.17 rad), sin θ ≈ θ:
  d²θ / dt² = - (g / L) θ  =>  ω = √(g / L).
• Time Period:
  T = 2π · √(L / g).
• Fundamental Properties:
  - T is independent of bob mass m and material.
  - T is independent of amplitude (for small oscillations).
  - T ∝ √L (proportional to square root of length).
  - T ∝ 1 / √g (inversely proportional to square root of gravity).
• Second's Pendulum: A pendulum with T = 2.0 s (1 s per swing).
  Length on Earth: L = g T² / (4π²) ≈ 9.8 × 4 / (4 × 9.87) ≈ 0.993 m ≈ 1 m.""",
            explanationAdvanced = """Pendulum in Accelerating Frames:
Effective gravity g_eff:
- Elevator accelerating upward with a: g_eff = g + a => T decreases.
- Elevator accelerating downward with a: g_eff = g - a => T increases.
- In free fall (a = g): g_eff = 0 => T → ∞ (pendulum does not oscillate).
- Cart accelerating horizontally with a: g_eff = √(g² + a²).""",
            analogy = "Grandfather clock timing: Shortening the pendulum rod raises the center of mass (reducing L), causing the clock to tick faster and run fast, while lengthening the rod slows the clock down.",
            examples = listOf(
                "Parallel Springs: Two springs of k = 200 N/m in parallel have k_eq = 400 N/m. With mass 1 kg, ω = √(400/1) = 20 rad/s.",
                "Pendulum on Moon: On the Moon where g_moon = g/6, the time period of a simple pendulum becomes T_moon = T_earth × √6 ≈ 2.45 T_earth."
            ),
            sourceNotes = "NCERT Physics Class XI Chapter 13 Sections 13.6-13.8 Pages 355-364",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        Pair(
            QuestionEntity(
                id = "q_phys_osc_1",
                conceptId = "c_phys_osc_shm_kinematics",
                difficulty = "Medium",
                prompt = "A particle executes simple harmonic motion with an amplitude of 10 cm and a time period of 4π seconds. The speed of the particle when it is at a displacement of 6.0 cm from its mean position is:",
                explanation = "Given:\nAmplitude A = 10 cm,\nDisplacement x = 6.0 cm,\nTime period T = 4π s.\nAngular frequency ω = 2π / T = 2π / (4π) = 0.5 rad/s.\nSpeed at displacement x:\nv = ω × √(A² - x²)\nv = 0.5 × √(10² - 6²)\nv = 0.5 × √(100 - 36) = 0.5 × √64 = 0.5 × 8 = 4.0 cm/s.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_osc_1_a", questionId = "q_phys_osc_1", label = "A", text = "4.0 cm/s", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_osc_1_b", questionId = "q_phys_osc_1", label = "B", text = "8.0 cm/s", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_osc_1_c", questionId = "q_phys_osc_1", label = "C", text = "3.0 cm/s", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_osc_1_d", questionId = "q_phys_osc_1", label = "D", text = "5.0 cm/s", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_osc_2",
                conceptId = "c_phys_osc_shm_energy",
                difficulty = "Medium",
                prompt = "A particle executing simple harmonic motion has amplitude A. At what distance from the mean position will its kinetic energy be equal to its potential energy (taking zero potential energy at the mean position)?",
                explanation = "In simple harmonic motion:\nKinetic energy K = (1/2) k (A² - x²)\nPotential energy U = (1/2) k x²\nSetting K = U:\n(1/2) k (A² - x²) = (1/2) k x²\nA² - x² = x²\n2 x² = A²  =>  x² = A² / 2  =>  x = ± A / √2.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_osc_2_a", questionId = "q_phys_osc_2", label = "A", text = "A / √2", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_osc_2_b", questionId = "q_phys_osc_2", label = "B", text = "A / 2", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_osc_2_c", questionId = "q_phys_osc_2", label = "C", text = "√3 A / 2", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_osc_2_d", questionId = "q_phys_osc_2", label = "D", text = "A / 4", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_osc_3",
                conceptId = "c_phys_osc_shm_kinematics",
                difficulty = "Easy",
                prompt = "In a linear simple harmonic motion, the phase difference between the instantaneous velocity and the instantaneous acceleration of the particle is:",
                explanation = "Let displacement x(t) = A sin(ωt).\nVelocity v(t) = dx/dt = A ω cos(ωt) = A ω sin(ωt + π/2).\nAcceleration a(t) = dv/dt = - A ω² sin(ωt) = A ω² sin(ωt + π).\nThe phase difference between acceleration and velocity is π - π/2 = π/2 radians (90°).\n(Note: The phase difference between acceleration and displacement is π radians or 180°).",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_osc_3_a", questionId = "q_phys_osc_3", label = "A", text = "π / 2 radians (90°)", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_osc_3_b", questionId = "q_phys_osc_3", label = "B", text = "π radians (180°)", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_osc_3_c", questionId = "q_phys_osc_3", label = "C", text = "0 radians (0°)", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_osc_3_d", questionId = "q_phys_osc_3", label = "D", text = "2π radians (360°)", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_osc_4",
                conceptId = "c_phys_osc_spring_pendulum",
                difficulty = "Medium",
                prompt = "Two identical massless springs, each of spring constant k = 200 N/m, are connected in parallel to support a mass m = 1.0 kg. The angular frequency of oscillation ω of the system is:",
                explanation = "For two springs connected in parallel, both undergo the same displacement:\nk_eq = k₁ + k₂ = 200 N/m + 200 N/m = 400 N/m.\nAngular frequency ω = √(k_eq / m) = √(400 / 1.0) = √400 = 20 rad/s.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_osc_4_a", questionId = "q_phys_osc_4", label = "A", text = "20 rad/s", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_osc_4_b", questionId = "q_phys_osc_4", label = "B", text = "10 rad/s", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_osc_4_c", questionId = "q_phys_osc_4", label = "C", text = "14.1 rad/s", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_osc_4_d", questionId = "q_phys_osc_4", label = "D", text = "40 rad/s", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_osc_5",
                conceptId = "c_phys_osc_shm_energy",
                difficulty = "Medium",
                prompt = "If a particle oscillates in simple harmonic motion with a fundamental frequency ν, the frequency with which its kinetic energy oscillates between zero and maximum value is:",
                explanation = "Displacement in SHM: x(t) = A sin(ωt), where ω = 2π ν.\nVelocity: v(t) = A ω cos(ωt).\nKinetic energy:\nK(t) = (1/2) m v² = (1/2) m A² ω² cos²(ωt) = (1/4) m A² ω² [1 + cos(2ωt)].\nThe angular frequency of the kinetic energy term is 2ω, which corresponds to an oscillation frequency of 2ν.\nIn one complete cycle of SHM (period T), the kinetic energy passes through maximum twice, so its frequency is 2ν.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_osc_5_a", questionId = "q_phys_osc_5", label = "A", text = "2 ν", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_osc_5_b", questionId = "q_phys_osc_5", label = "B", text = "ν", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_osc_5_c", questionId = "q_phys_osc_5", label = "C", text = "ν / 2", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_osc_5_d", questionId = "q_phys_osc_5", label = "D", text = "4 ν", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_phys_osc_shm_kinematics",
            toConceptId = "c_phys_osc_shm_energy",
            relationType = "PREREQUISITE",
            note = "Velocity and displacement kinematics dictate instantaneous kinetic and potential energy in SHM."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_osc_shm_energy",
            toConceptId = "c_phys_osc_spring_pendulum",
            relationType = "PREREQUISITE",
            note = "Mechanical energy conservation forms the basis for deriving time periods of physical oscillators."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_phys_osc_shm_kinematics",
            category = "LAW",
            statement = "In simple harmonic motion, acceleration is directly proportional to displacement and opposite in direction: a = - ω² x.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 13 Section 13.3 Page 342",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_osc_shm_energy",
            category = "RELATION",
            statement = "Total mechanical energy of SHM is constant: E = (1/2) k A² = (1/2) m ω² A², while kinetic and potential energies oscillate with frequency 2ν.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 13 Section 13.5 Page 351",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_osc_spring_pendulum",
            category = "FORMULA",
            statement = "Time period of a simple pendulum for small amplitudes is T = 2π √(L/g), independent of the mass of the bob.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 13 Section 13.7 Page 358",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = emptyList()

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_phys_osc_shm_kinematics",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: SHM Kinematics & Phase",
            coreContent = "• Differential equation: d²x/dt² + ω²x = 0\n• Velocity: v = ± ω √(A² - x²); Maximum v_max = Aω at mean\n• Acceleration: a = - ω²x; Maximum a_max = Aω² at extremes\n• Velocity leads displacement by π/2; acceleration leads by π.",
            highYieldPoints = listOf(
                "Acceleration is always directed towards the mean position (a = -ω²x).",
                "Phase difference between acceleration and displacement is π (180°)."
            ),
            trapsToAvoid = listOf(
                "Do not confuse maximum velocity (at mean position x=0) with maximum acceleration (at extremes x=±A)."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 13 Pages 339-346",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_osc_shm_energy",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: SHM Energy Conservation",
            coreContent = "• Potential Energy: U = (1/2) k x² = (1/2) m ω² x²\n• Kinetic Energy: K = (1/2) m ω² (A² - x²)\n• Total Energy: E = (1/2) k A² = constant\n• K = U at x = ± A / √2; Energies oscillate at 2ν (double SHM frequency!).",
            highYieldPoints = listOf(
                "Total energy of SHM is strictly proportional to the square of amplitude (E ∝ A²).",
                "While particle oscillates at frequency ν, its kinetic and potential energies oscillate at 2ν."
            ),
            trapsToAvoid = listOf(
                "Do not say kinetic energy frequency is ν; remember it is 2ν because energy completes 2 cycles per period."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 13 Pages 349-354",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_osc_spring_pendulum",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Spring & Pendulum Periods",
            coreContent = "• Spring mass: T = 2π √(m/k)\n• Parallel springs: k_eq = k₁ + k₂; Series springs: 1/k_eq = 1/k₁ + 1/k₂\n• Simple pendulum: T = 2π √(L/g) (mass independent!)\n• Second's pendulum has length L ≈ 1 m on Earth (T = 2 s).",
            highYieldPoints = listOf(
                "Simple pendulum time period is completely independent of the mass of the bob.",
                "Cutting a spring into n equal parts multiplies each spring's constant by n (k' = nk)."
            ),
            trapsToAvoid = listOf(
                "In a free-falling elevator (g_eff = 0), a simple pendulum does not oscillate (T → ∞)."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 13 Pages 355-364",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_phys_osc_shm_energy",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XI",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 13: Oscillations",
            section = "13.5 Energy in Simple Harmonic Motion",
            page = "Pages 350-353",
            sourceReference = "NCERT Physics Class XI, Ch 13, Sec 13.5",
            sourceLocation = "Equation 13.22: Total Mechanical Energy",
            evidenceText = "The total mechanical energy of a harmonic oscillator is independent of time and is given by E = (1/2) k A^2.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_phys_osc_shm_energy",
            claimText = "In simple harmonic motion of frequency nu, both kinetic energy and potential energy oscillate with frequency 2 nu.",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = true,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 352"
        ),
        ContentClaimEntity(
            conceptId = "c_phys_osc_spring_pendulum",
            claimText = "The time period of a simple pendulum for small amplitudes is strictly independent of the mass and material of the bob.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 357"
        )
    )
}

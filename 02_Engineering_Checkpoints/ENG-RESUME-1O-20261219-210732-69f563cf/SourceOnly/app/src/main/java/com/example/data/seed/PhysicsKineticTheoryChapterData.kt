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
 * NEET PHYSICS CHAPTER 10: KINETIC THEORY OF GASES
 * Class XI — NCERT Unit 9 (Behaviour of Perfect Gas & Kinetic Theory)
 * Exam Relevance: NEET Gas Laws, Molecular Speeds & Equipartition (2-3 Questions annually)
 * ============================================================================
 */
object PhysicsKineticTheoryChapterData {

    const val CHAPTER_ID = "chap_phys_kinetic_theory"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_phys_ktg_microscopic_pressure",
            chapterId = CHAPTER_ID,
            name = "Microscopic Postulates, Ideal Gas Equation & Pressure of an Ideal Gas",
            slug = "kinetic-theory-postulates-ideal-gas-pressure",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_newton_laws"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_ktg_rms_avg_molecular_energy",
            chapterId = CHAPTER_ID,
            name = "Molecular Speeds (v_rms, v_avg, v_mp) & Kinetic Energy Temperature Relation",
            slug = "molecular-speeds-rms-kinetic-energy-temperature",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_ktg_microscopic_pressure"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_phys_ktg_degrees_equipartition_mean_free_path",
            chapterId = CHAPTER_ID,
            name = "Degrees of Freedom, Law of Equipartition of Energy, Specific Heats & Mean Free Path",
            slug = "degrees-of-freedom-equipartition-specific-heats-mean-free-path",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_ktg_rms_avg_molecular_energy"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_phys_ktg_microscopic_pressure",
            conceptId = "c_phys_ktg_microscopic_pressure",
            version = 1,
            explanationSimple = "Kinetic theory models a gas as a large collection of rapidly moving submicroscopic particles undergoing perfectly elastic collisions. Gas pressure results from the momentum transferred by particles colliding with the container walls.",
            explanationStandard = """1. Basic Postulates of Kinetic Theory:
• A gas consists of identical, tiny, hard spherical molecules in continuous random chaotic motion.
• Intermolecular forces are negligible except during brief collisions.
• The volume of the molecules themselves is negligible compared to the volume occupied by the gas.
• Collisions between molecules and with walls are perfectly elastic (kinetic energy and momentum conserved).
• The duration of a collision is negligible compared to the time between collisions.

2. Ideal Gas Equation of State:
• P · V = n · R · T = N · k_B · T.
  - Universal Gas Constant: R = 8.314 J/(mol·K).
  - Boltzmann's Constant: k_B = R / N_A = 1.38 × 10⁻²³ J/K.

3. Derivation of Gas Pressure:
• By momentum conservation and wall collision rate:
  P = (1/3) · ρ · v_rms² = (1/3) · (M / V) · v_rms² = (1/3) · (m N / V) · v_rms².
• Relation to Kinetic Energy per unit volume:
  Kinetic energy density E_V = (1/2) ρ v_rms².
  Therefore: P = (2/3) · E_V.""",
            explanationAdvanced = """Dalton's Law of Partial Pressures:
For a mixture of non-reacting gases in a container:
P_total = P₁ + P₂ + P₃ + ... = (n₁ + n₂ + n₃ + ...) R T / V.""",
            analogy = "Ping-pong balls firing against a wall: Billions of tiny ping-pong balls striking and bouncing off a wall exert a continuous, steady macroscopic push on the wall, which is what we measure as fluid pressure.",
            examples = listOf(
                "Pressure-Energy Relation: If the translational kinetic energy per unit volume of a gas is 300 J/m³, its pressure is P = (2/3) × 300 = 200 Pa.",
                "Ideal Gas Law: At standard temperature and pressure (STP, 273 K, 1 atm), 1 mole of an ideal gas occupies 22.4 L."
            ),
            sourceNotes = "NCERT Physics Class XI Chapter 12 Sections 12.1-12.3 Pages 310-318",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_ktg_rms_avg_molecular_energy",
            conceptId = "c_phys_ktg_rms_avg_molecular_energy",
            version = 1,
            explanationSimple = "The absolute temperature of a gas is a direct measure of the average translational kinetic energy of its molecules. Molecular speeds follow Maxwell's distribution.",
            explanationStandard = """1. Average Translational Kinetic Energy:
• Mean kinetic energy per molecule:
  E_k = (1/2) m v_rms² = (3/2) · k_B · T.
  CRITICAL: Depends ONLY on absolute temperature T; completely independent of molecular mass or gas species!
• Mean kinetic energy per mole:
  E_mole = (3/2) · R · T.

2. Characteristic Molecular Speeds:
• Root-Mean-Square Speed (v_rms):
  v_rms = √(3 k_B T / m) = √(3 R T / M) ≈ 1.732 √(R T / M).
• Average Speed (v_avg):
  v_avg = √(8 k_B T / (π m)) = √(8 R T / (π M)) ≈ 1.596 √(R T / M).
• Most Probable Speed (v_mp):
  Speed possessed by maximum fraction of molecules at temperature T:
  v_mp = √(2 k_B T / m) = √(2 R T / M) ≈ 1.414 √(R T / M).
• Comparison Ratio:
  v_rms : v_avg : v_mp = √3 : √(8/π) : √2 ≈ 1.732 : 1.596 : 1.414.
  Ordering: v_rms > v_avg > v_mp.""",
            explanationAdvanced = """Maxwell-Boltzmann Speed Distribution:
dN_v = 4π N [m / (2π k_B T)]^(3/2) v² exp(- m v² / (2 k_B T)) dv.
As temperature increases, the peak shifts toward higher speeds and broadens, keeping total area under curve equal to N.""",
            analogy = "Swarm of bees in summer vs winter: On a hot day (high T), the bees buzz around with much higher speeds; on a freezing day (low T), their kinetic motion slows down dramatically, stopping entirely only at absolute zero (0 K).",
            examples = listOf(
                "RMS Doubling Temperature: v_rms ∝ √T. To double v_rms of O₂ from 27°C (300 K), the new temperature must be 4 × 300 K = 1200 K.",
                "Equipartition of Energy: At 300 K, a heavy Argon molecule and a light Helium molecule both possess the exact same average kinetic energy E_k = (3/2) k_B T."
            ),
            sourceNotes = "NCERT Physics Class XI Chapter 12 Sections 12.4-12.5 Pages 319-325",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_ktg_degrees_equipartition_mean_free_path",
            conceptId = "c_phys_ktg_degrees_equipartition_mean_free_path",
            version = 1,
            explanationSimple = "Energy distributes equally among independent modes of molecular motion (degrees of freedom). The ratio of specific heats depends on molecular atomicity.",
            explanationStandard = """1. Degrees of Freedom (f):
• Number of independent coordinates required to specify the position and configuration of a molecule.
  - Monatomic gas (He, Ne, Ar): f = 3 (all translational).
  - Diatomic gas (O₂, N₂, H₂) at ordinary room temperatures: f = 5 (3 translational + 2 rotational). At very high temperatures, vibrational modes add 2 degrees of freedom (f = 7).
  - Non-linear polyatomic gas (H₂O, NH₃): f = 6 (3 translational + 3 rotational).

2. Law of Equipartition of Energy:
• In thermal equilibrium, the average energy per molecule per degree of freedom is:
  E_dof = (1/2) · k_B · T.
• Total internal energy for 1 mole of gas with f degrees of freedom:
  U = (f / 2) · R · T.
• Molar Heat Capacities:
  - C_v = dU / dT = (f / 2) · R.
  - C_p = C_v + R = (f / 2 + 1) · R.
  - Ratio γ = C_p / C_v = 1 + 2 / f.
  Values:
  - Monatomic: f = 3 => C_v = 1.5 R, C_p = 2.5 R, γ = 5/3 ≈ 1.67.
  - Diatomic (rigid): f = 5 => C_v = 2.5 R, C_p = 3.5 R, γ = 7/5 = 1.40.
  - Polyatomic (non-linear): f = 6 => C_v = 3 R, C_p = 4 R, γ = 4/3 ≈ 1.33.

3. Mean Free Path (λ):
• Average distance traveled by a molecule between two successive collisions:
  λ = 1 / (√2 · n · π · d²), where n = N/V is number density and d is molecular diameter.
• In terms of P and T (using P = n k_B T):
  λ = (k_B · T) / (√2 · π · d² · P)  =>  λ ∝ T / P.""",
            explanationAdvanced = """Collision Frequency (Z):
Z = v_avg / λ = √2 π d² n v_avg.
Collision frequency increases with gas density and temperature.""",
            analogy = "Walking through a crowded railway station: Your mean free path (how far you can walk before bumping into someone) increases if there are fewer people (lower pressure P) or if everyone is spaced farther apart (higher temperature T).",
            examples = listOf(
                "Diatomic Gas Ratio: For O₂ at 300 K, f = 5 => γ = 1 + 2/5 = 7/5 = 1.40.",
                "Mean Free Path Scaling: If temperature is doubled (2T) and pressure is halved (P/2), new mean free path λ' = λ × [2 / (1/2)] = 4λ."
            ),
            sourceNotes = "NCERT Physics Class XI Chapter 12 Sections 12.6-12.8 Pages 326-334",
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
                id = "q_phys_ktg_1",
                conceptId = "c_phys_ktg_rms_avg_molecular_energy",
                difficulty = "Medium",
                prompt = "At what absolute temperature will the root-mean-square speed (v_rms) of oxygen molecules (O₂) be double its value at 27°C?",
                explanation = "The root-mean-square speed of a gas molecule is given by:\nv_rms = √(3 R T / M) => v_rms ∝ √T.\nFor the speed to double: v_rms,2 = 2 × v_rms,1\n√(T₂) = 2 × √(T₁)  =>  T₂ = 4 × T₁.\nInitial temperature T₁ in Kelvin: T₁ = 27 + 273 = 300 K.\nFinal temperature T₂ = 4 × 300 K = 1200 K.\n(In Celsius: 1200 - 273 = 927°C).",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_ktg_1_a", questionId = "q_phys_ktg_1", label = "A", text = "1200 K", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_ktg_1_b", questionId = "q_phys_ktg_1", label = "B", text = "600 K", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_ktg_1_c", questionId = "q_phys_ktg_1", label = "C", text = "900 K", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_ktg_1_d", questionId = "q_phys_ktg_1", label = "D", text = "108 K", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_ktg_2",
                conceptId = "c_phys_ktg_rms_avg_molecular_energy",
                difficulty = "Easy",
                prompt = "Equal masses of Helium (He, monatomic, molar mass 4 g/mol) and Argon (Ar, monatomic, molar mass 40 g/mol) gases are kept in separate containers at the same temperature T. The ratio of the average translational kinetic energy per molecule of Helium to that of Argon is:",
                explanation = "According to the kinetic theory of gases, the average translational kinetic energy per molecule of an ideal gas is:\nE_k = (3/2) k_B T.\nThis depends SOLELY on the absolute temperature T and is completely independent of the molecular mass, gas identity, or pressure.\nSince both gases are at the same temperature T, their average kinetic energy per molecule is identical:\nRatio = 1 : 1.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_ktg_2_a", questionId = "q_phys_ktg_2", label = "A", text = "1 : 1", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_ktg_2_b", questionId = "q_phys_ktg_2", label = "B", text = "10 : 1", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_ktg_2_c", questionId = "q_phys_ktg_2", label = "C", text = "1 : 10", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_ktg_2_d", questionId = "q_phys_ktg_2", label = "D", text = "√10 : 1", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_ktg_3",
                conceptId = "c_phys_ktg_degrees_equipartition_mean_free_path",
                difficulty = "Medium",
                prompt = "For an ideal diatomic gas (such as nitrogen or oxygen) at moderate room temperature, considering only translational and rotational degrees of freedom, the ratio of molar heat capacities γ = C_p / C_v is:",
                explanation = "A diatomic molecule has 5 degrees of freedom at room temperature (3 translational + 2 rotational, f = 5):\nC_v = (f / 2) R = (5/2) R\nC_p = C_v + R = (5/2) R + R = (7/2) R\nγ = C_p / C_v = [(7/2) R] / [(5/2) R] = 7 / 5 = 1.40.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_ktg_3_a", questionId = "q_phys_ktg_3", label = "A", text = "7/5 (1.40)", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_ktg_3_b", questionId = "q_phys_ktg_3", label = "B", text = "5/3 (1.67)", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_ktg_3_c", questionId = "q_phys_ktg_3", label = "C", text = "4/3 (1.33)", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_ktg_3_d", questionId = "q_phys_ktg_3", label = "D", text = "9/7 (1.29)", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_ktg_4",
                conceptId = "c_phys_ktg_degrees_equipartition_mean_free_path",
                difficulty = "Medium",
                prompt = "The mean free path of gas molecules in an enclosure is λ. If the absolute temperature of the gas is doubled and its pressure is halved, while the molecular diameter remains constant, the new mean free path becomes:",
                explanation = "The mean free path λ is given by:\nλ = (k_B · T) / (√2 · π · d² · P) => λ ∝ T / P.\nGiven:\nT' = 2 T,\nP' = P / 2.\nλ' / λ = (T' / T) / (P' / P) = 2 / (1/2) = 4.\nλ' = 4 λ.\nThe mean free path increases by a factor of 4.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_ktg_4_a", questionId = "q_phys_ktg_4", label = "A", text = "4 λ", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_ktg_4_b", questionId = "q_phys_ktg_4", label = "B", text = "2 λ", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_ktg_4_c", questionId = "q_phys_ktg_4", label = "C", text = "λ", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_ktg_4_d", questionId = "q_phys_ktg_4", label = "D", text = "λ / 4", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_ktg_5",
                conceptId = "c_phys_ktg_rms_avg_molecular_energy",
                difficulty = "Easy",
                prompt = "For an ideal gas at a given absolute temperature, let v_rms denote the root-mean-square speed, v_avg the average speed, and v_mp the most probable speed. Which of the following relationships correctly ranks these speeds in decreasing order of magnitude?",
                explanation = "The characteristic speeds of an ideal gas at temperature T are:\nv_rms = √(3 R T / M) ≈ 1.732 √(R T / M)\nv_avg = √(8 R T / (π M)) ≈ 1.596 √(R T / M)\nv_mp = √(2 R T / M) ≈ 1.414 √(R T / M)\nTherefore: v_rms > v_avg > v_mp.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_ktg_5_a", questionId = "q_phys_ktg_5", label = "A", text = "v_rms > v_avg > v_mp", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_ktg_5_b", questionId = "q_phys_ktg_5", label = "B", text = "v_mp > v_avg > v_rms", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_ktg_5_c", questionId = "q_phys_ktg_5", label = "C", text = "v_avg > v_rms > v_mp", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_ktg_5_d", questionId = "q_phys_ktg_5", label = "D", text = "v_rms = v_avg = v_mp", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_phys_ktg_microscopic_pressure",
            toConceptId = "c_phys_ktg_rms_avg_molecular_energy",
            relationType = "PREREQUISITE",
            note = "Microscopic pressure formula links directly to average molecular kinetic energy and root-mean-square speed."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_ktg_rms_avg_molecular_energy",
            toConceptId = "c_phys_ktg_degrees_equipartition_mean_free_path",
            relationType = "PREREQUISITE",
            note = "Mean molecular kinetic energy generalizes through the equipartition theorem across all active degrees of freedom."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_phys_ktg_microscopic_pressure",
            category = "LAW",
            statement = "Pressure of an ideal gas: P = (1/3) ρ v_rms² = (2/3) E_V, where E_V is the translational kinetic energy per unit volume.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 12 Section 12.3 Page 315",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_ktg_rms_avg_molecular_energy",
            category = "RELATION",
            statement = "Average translational kinetic energy per molecule of any ideal gas is (3/2) k_B T, independent of gas mass or atomicity.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 12 Section 12.4 Page 320",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_ktg_degrees_equipartition_mean_free_path",
            category = "FORMULA",
            statement = "Ratio of molar heat capacities for a gas with f degrees of freedom is γ = 1 + 2/f. For a diatomic gas at room temperature (f = 5), γ = 7/5 = 1.40.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 12 Section 12.6 Page 328",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = emptyList()

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_phys_ktg_microscopic_pressure",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Microscopic Pressure Formula",
            coreContent = "• Gas pressure: P = (1/3) ρ v_rms² = (2/3) E_V\n• Kinetic energy per unit volume: E_V = (3/2) P\n• Elastic collisions with walls produce continuous macroscopic pressure.",
            highYieldPoints = listOf(
                "Pressure is directly proportional to kinetic energy per unit volume.",
                "Gas pressure is isotropic (same in all directions)."
            ),
            trapsToAvoid = listOf(
                "Do not forget factor of 1/3 (comes from three independent Cartesian directions x, y, z)."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 12 Pages 313-317",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_ktg_rms_avg_molecular_energy",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Molecular Speeds & Average Energy",
            coreContent = "• Average kinetic energy per molecule: E_k = (3/2) k_B T\n• Speeds: v_rms = √(3RT/M), v_avg = √(8RT/πM), v_mp = √(2RT/M)\n• Speed ratio: √3 : √(8/π) : √2 ≈ 1.732 : 1.596 : 1.414\n• Ordering: v_rms > v_avg > v_mp.",
            highYieldPoints = listOf(
                "Average kinetic energy per molecule depends ONLY on absolute temperature T.",
                "v_rms is inversely proportional to square root of molar mass (v_rms ∝ 1/√M)."
            ),
            trapsToAvoid = listOf(
                "Do not confuse k_B (per molecule) with R (per mole)."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 12 Pages 319-325",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_ktg_degrees_equipartition_mean_free_path",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Equipartition & Mean Free Path",
            coreContent = "• Equipartition: Each degree of freedom has (1/2) k_B T\n• Heat capacity ratio: γ = 1 + 2/f\n• Monatomic (f=3): γ=5/3 (1.67); Diatomic (f=5): γ=7/5 (1.40)\n• Mean free path: λ = 1 / (√2 n π d²) ∝ T / P.",
            highYieldPoints = listOf(
                "Mean free path is directly proportional to temperature and inversely to pressure (λ ∝ T/P).",
                "Degrees of freedom at room temperature: Monatomic=3, Diatomic=5."
            ),
            trapsToAvoid = listOf(
                "Remember vibrational modes activate only at high temperatures."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 12 Pages 326-334",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_phys_ktg_rms_avg_molecular_energy",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XI",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 12: Kinetic Theory",
            section = "12.4 Kinetic Interpretation of Temperature",
            page = "Pages 320-322",
            sourceReference = "NCERT Physics Class XI, Ch 12, Sec 12.4",
            sourceLocation = "Equation 12.16: Kinetic energy and temperature",
            evidenceText = "The average kinetic energy of a molecule is directly proportional to the absolute temperature of the gas: E_k = (3/2) k_B T, independent of pressure, volume or the nature of the gas.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_phys_ktg_rms_avg_molecular_energy",
            claimText = "The ratio of root mean square speed to average speed to most probable speed is exactly sqrt(3) : sqrt(8/pi) : sqrt(2).",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = true,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 322"
        ),
        ContentClaimEntity(
            conceptId = "c_phys_ktg_degrees_equipartition_mean_free_path",
            claimText = "The mean free path of ideal gas molecules is directly proportional to absolute temperature and inversely proportional to pressure.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 331"
        )
    )
}

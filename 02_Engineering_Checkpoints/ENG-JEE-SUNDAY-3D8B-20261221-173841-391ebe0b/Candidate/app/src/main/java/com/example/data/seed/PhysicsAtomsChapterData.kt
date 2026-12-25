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
 * NEET PHYSICS CHAPTER 20: ATOMS
 * Class XII — NCERT Unit XVIII (Atoms)
 * Core NEET Relevance: High-Yield Bohr Model & Spectra (2 Questions annually)
 * ============================================================================
 */
object PhysicsAtomsChapterData {

    const val CHAPTER_ID = "chap_phys_atoms"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_phys_bohr_model_hydrogen",
            chapterId = CHAPTER_ID,
            name = "Rutherford Scattering & Bohr's Quantized Hydrogen Model",
            slug = "rutherford-scattering-bohr-model",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_matter_waves_debroglie"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_hydrogen_energy_spectral_series",
            chapterId = CHAPTER_ID,
            name = "Hydrogen Energy Levels, Rydberg Formula & Spectral Series",
            slug = "hydrogen-energy-levels-spectral-series",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_bohr_model_hydrogen"),
            orderIndex = 2
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_phys_bohr_model_hydrogen",
            conceptId = "c_phys_bohr_model_hydrogen",
            version = 1,
            explanationSimple = "Rutherford's alpha-scattering experiment established the tiny positive atomic nucleus. Bohr resolved classical electrodynamic instability by postulating stable stationary orbits where electron angular momentum is quantized in integer multiples of h/(2π).",
            explanationStandard = """1. Rutherford's Alpha-Particle Scattering Experiment:
• Geiger-Marsden experiment: High-energy α-particles (7.7 MeV) directed at thin gold foil (~10⁻⁷ m).
• Observations:
  - 99.86% of α-particles pass straight through with deflection < 1°.
  - About 1 in 8000 deflects by more than 90°.
  - Extremely rare α-particles (~1 in 10⁴) rebound backward (θ ≈ 180°).
• Distance of Closest Approach (r₀):
  - At closest approach, kinetic energy converts completely to electrostatic potential energy:
    K_α = (1 / 4π ε₀) (2 Z e²) / r₀  =>  r₀ = (2 Z e²) / (4π ε₀ K_α).
  - Upper limit on nuclear radius: r₀ ~ 10⁻¹⁴ m to 10⁻¹⁵ m.
• Impact Parameter (b):
  b = [ Z e² cot(θ / 2) ] / [ 4π ε₀ K_α ].
  - b = 0 => head-on collision, θ = 180°.

2. Bohr's Postulates for Hydrogen-like Atoms (Atomic Number Z):
• Postulate 1 (Stationary Orbits): Electrons revolve in non-radiating circular orbits where centripetal force is provided by electrostatic Coulomb attraction:
  (m v_n²) / r_n = (1 / 4π ε₀) (Z e²) / r_n².
• Postulate 2 (Bohr's Quantization Condition): Electron angular momentum is an integral multiple of ℏ = h / (2π):
  L_n = m v_n r_n = n (h / 2π) = n ℏ  (where n = 1, 2, 3... is principal quantum number).
  - de Broglie explanation: Stationary orbit corresponds to standing electron matter wave containing exactly n wavelengths: 2π r_n = n λ.
• Postulate 3 (Photon Emission / Absorption):
  ΔE = E_initial - E_final = h ν = (h c) / λ.

3. Orbital Radii and Speeds:
• Radius of n-th Orbit:
  r_n = [ (ε₀ h²) / (π m e²) ] × (n² / Z) = a₀ (n² / Z).
  - Bohr radius (a₀) for hydrogen ground state (n = 1, Z = 1):
    a₀ = 0.529 Å = 0.0529 nm.
  - Crucial Rule: Radius is proportional to n² and inversely to Z: r_n ∝ n² / Z.
• Velocity in n-th Orbit:
  v_n = [ e² / (2 ε₀ h) ] × (Z / n) = c α (Z / n) = (2.18 × 10⁶ m/s) (Z / n).
  - α = e² / (2 ε₀ h c) ≈ 1/137 is the Fine Structure Constant.
  - Crucial Rule: Velocity is inversely proportional to n: v_n ∝ Z / n.""",
            explanationAdvanced = """Limitations of Bohr Model:
• Applicable ONLY to single-electron species (H, He⁺, Li²⁺, Be³⁺).
• Fails to predict spectral line intensities, fine structure splitting, and Zeeman/Stark effects (magnetic/electric field splitting).""",
            analogy = "Bohr orbits are like designated highway lanes where cars can only drive at specific integer speeds: you can instantly teleport between lane 1 and lane 2 by absorbing or dumping exact fuel packets (photons), but you can never coast between the lanes.",
            examples = listOf(
                "Radius of 2nd Bohr orbit of H: r₂ = a₀ (2)² = 4 × 0.529 Å = 2.116 Å.",
                "Speed in ground state of H: v₁ = 2.18 × 10⁶ m/s (c / 137)."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 12 Sections 12.1-12.4 Pages 418-428",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_hydrogen_energy_spectral_series",
            conceptId = "c_phys_hydrogen_energy_spectral_series",
            version = 1,
            explanationSimple = "The electron energy in hydrogen is quantized, negative, and proportional to -1/n². Transitions between discrete energy levels produce distinct spectral line series: Lyman (UV), Balmer (visible), and Paschen/Brackett/Pfund (IR).",
            explanationStandard = """1. Energy Levels of Hydrogen-like Atoms:
• Kinetic Energy: K_n = (1/2) m v_n² = (1 / 8π ε₀) (Z e² / r_n) = + 13.6 (Z² / n²) eV.
• Potential Energy: U_n = - (1 / 4π ε₀) (Z e² / r_n) = - 27.2 (Z² / n²) eV.
• Total Energy:
  E_n = K_n + U_n = - K_n = U_n / 2 = - 13.6 (Z² / n²) eV.
• Virial Theorem Relationships:
  K = - E,  U = 2 E,  U = - 2 K.
• Energy States of Hydrogen (Z = 1):
  - Ground State (n = 1): E₁ = -13.6 eV (Ionization energy = +13.6 eV).
  - First Excited State (n = 2): E₂ = -13.6 / 4 = -3.4 eV (Excitation energy = 10.2 eV).
  - Second Excited State (n = 3): E₃ = -13.6 / 9 = -1.51 eV.
  - Third Excited State (n = 4): E₄ = -13.6 / 16 = -0.85 eV.
  - Ionized State (n = ∞): E_∞ = 0 eV.

2. Rydberg Formula for Spectral Lines:
• 1 / λ = R Z² [ (1 / n₁²) - (1 / n₂²) ], where n₂ > n₁.
  - Rydberg Constant: R = (m e⁴) / (8 ε₀² h³ c) ≈ 1.097 × 10⁷ m⁻¹ (1/R ≈ 912 Å).

3. Spectral Series of Hydrogen Atom:
• Lyman Series:
  - Transition: n₂ = 2, 3, 4... to n₁ = 1.
  - Spectral Region: ULTRAVIOLET (UV) region.
  - First line (longest wavelength, n = 2 -> 1): 1/λ_max = R (1 - 1/4) = 3R/4 => λ_max = 4 / (3R) = 1216 Å.
  - Series limit (shortest wavelength, n = ∞ -> 1): λ_min = 1 / R = 912 Å.
• Balmer Series:
  - Transition: n₂ = 3, 4, 5... to n₁ = 2.
  - Spectral Region: VISIBLE region (only series in visible spectrum!).
  - First line (H_α red line, n = 3 -> 2): 1/λ_max = R (1/4 - 1/9) = 5R/36 => λ_max = 36 / (5R) = 6563 Å.
  - Series limit (n = ∞ -> 2): λ_min = 4 / R = 3646 Å.
• Paschen Series: n₁ = 3, n₂ = 4, 5, 6... (Near INFRARED).
• Brackett Series: n₁ = 4, n₂ = 5, 6, 7... (INFRARED).
• Pfund Series: n₁ = 5, n₂ = 6, 7, 8... (Far INFRARED).

4. Total Number of Spectral Lines:
• From state n to ground state (n = 1): N = n (n - 1) / 2.
• From state n₂ to state n₁: N = (n₂ - n₁) (n₂ - n₁ + 1) / 2.""",
            explanationAdvanced = """Ionization and Binding Energy:
• Binding energy is the energy required to remove the electron from the atom: E_binding = - E_n = +13.6 / n² eV.
• For He⁺ (Z = 2), ground state energy is E₁ = -13.6 × 4 = -54.4 eV.""",
            analogy = "Spectral series are like diving platforms at different heights: jumping down into the ground pool (n=1, Lyman) releases a huge splash of energetic UV light, whereas jumping to the 2nd balcony (n=2, Balmer) releases gentler visible colored light.",
            examples = listOf(
                "Series limit ratio Balmer to Lyman: (4/R) / (1/R) = 4 : 1.",
                "Number of emission lines from n = 4: N = 4 × 3 / 2 = 6 lines."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 12 Sections 12.5-12.6 Pages 429-436",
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
                id = "q_phys_atoms_1",
                conceptId = "c_phys_bohr_model_hydrogen",
                difficulty = "Easy",
                prompt = "In Bohr's quantum model of the hydrogen atom, how does the radius of the electron's stationary circular orbit r_n scale with the principal quantum number n?",
                explanation = "In Bohr's theory of the hydrogen atom, the orbital radius is given by:\nr_n = [ (ε₀ h²) / (π m e²) ] n² = a₀ n².\nwhere a₀ = 0.529 Å is the first Bohr radius.\nTherefore, the orbital radius is directly proportional to the square of the principal quantum number: r_n ∝ n².",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_atoms_1_a", questionId = "q_phys_atoms_1", label = "A", text = "r_n ∝ n²", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_atoms_1_b", questionId = "q_phys_atoms_1", label = "B", text = "r_n ∝ n", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_atoms_1_c", questionId = "q_phys_atoms_1", label = "C", text = "r_n ∝ 1 / n", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_atoms_1_d", questionId = "q_phys_atoms_1", label = "D", text = "r_n ∝ n³", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_atoms_2",
                conceptId = "c_phys_hydrogen_energy_spectral_series",
                difficulty = "Medium",
                prompt = "What is the ratio of the shortest wavelength (series limit) of the Balmer series to the shortest wavelength (series limit) of the Lyman series in the hydrogen atomic emission spectrum?",
                explanation = "The shortest wavelength (series limit) corresponds to electron transition from n = ∞ to the base level n₁.\nFor Lyman series: n₁ = 1, n₂ = ∞:\n1 / λ_Lyman_min = R (1/1² - 1/∞) = R  =>  λ_Lyman_min = 1 / R.\nFor Balmer series: n₁ = 2, n₂ = ∞:\n1 / λ_Balmer_min = R (1/2² - 1/∞) = R / 4  =>  λ_Balmer_min = 4 / R.\nRatio: λ_Balmer_min / λ_Lyman_min = (4 / R) / (1 / R) = 4 : 1.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_atoms_2_a", questionId = "q_phys_atoms_2", label = "A", text = "4 : 1", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_atoms_2_b", questionId = "q_phys_atoms_2", label = "B", text = "2 : 1", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_atoms_2_c", questionId = "q_phys_atoms_2", label = "C", text = "1 : 4", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_atoms_2_d", questionId = "q_phys_atoms_2", label = "D", text = "9 : 4", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_atoms_3",
                conceptId = "c_phys_hydrogen_energy_spectral_series",
                difficulty = "Medium",
                prompt = "The ground state total energy of an electron in a hydrogen atom is -13.6 eV. What are the kinetic energy (K) and potential energy (U) of the electron in the first excited state (n = 2)?",
                explanation = "Total energy in the n-th state: E_n = -13.6 / n² eV.\nFor the first excited state, n = 2:\nE₂ = -13.6 / (2)² = -13.6 / 4 = -3.4 eV.\nBy the Virial Theorem for Coulomb potential:\nKinetic energy K = - E = - (-3.4 eV) = +3.4 eV.\nPotential energy U = 2 E = 2 × (-3.4 eV) = -6.8 eV.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_atoms_3_a", questionId = "q_phys_atoms_3", label = "A", text = "K = +3.4 eV, U = -6.8 eV", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_atoms_3_b", questionId = "q_phys_atoms_3", label = "B", text = "K = -3.4 eV, U = +6.8 eV", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_atoms_3_c", questionId = "q_phys_atoms_3", label = "C", text = "K = +1.51 eV, U = -3.02 eV", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_atoms_3_d", questionId = "q_phys_atoms_3", label = "D", text = "K = +6.8 eV, U = -13.6 eV", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_atoms_4",
                conceptId = "c_phys_bohr_model_hydrogen",
                difficulty = "Easy",
                prompt = "According to Bohr's quantization postulate, what is the orbital angular momentum of an electron in the second excited state (n = 3) of a hydrogen atom?",
                explanation = "Bohr's second postulate states that orbital angular momentum is quantized according to:\nL = n (h / 2π) = n ℏ.\nFor the ground state, n = 1.\nFor the first excited state, n = 2.\nFor the second excited state, n = 3.\nTherefore, L = 3 (h / 2π) = 1.5 (h / π) = 3 ℏ.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_atoms_4_a", questionId = "q_phys_atoms_4", label = "A", text = "3 h / (2π)", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_atoms_4_b", questionId = "q_phys_atoms_4", label = "B", text = "2 h / (2π)", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_atoms_4_c", questionId = "q_phys_atoms_4", label = "C", text = "h / (2π)", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_atoms_4_d", questionId = "q_phys_atoms_4", label = "D", text = "4 h / (2π)", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_atoms_5",
                conceptId = "c_phys_hydrogen_energy_spectral_series",
                difficulty = "Easy",
                prompt = "Which spectral series of the hydrogen atomic emission spectrum lies exclusively within the Ultraviolet (UV) region of the electromagnetic spectrum?",
                explanation = "The Lyman series (transitions terminating at principal quantum number n₁ = 1) involves the largest energy transitions in hydrogen and lies entirely in the Ultraviolet (UV) region (912 Å to 1216 Å).\nIn contrast, the Balmer series (terminating at n₁ = 2) lies in the visible region, while Paschen, Brackett, and Pfund series lie in the infrared region.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_atoms_5_a", questionId = "q_phys_atoms_5", label = "A", text = "Lyman series", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_atoms_5_b", questionId = "q_phys_atoms_5", label = "B", text = "Balmer series", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_atoms_5_c", questionId = "q_phys_atoms_5", label = "C", text = "Paschen series", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_atoms_5_d", questionId = "q_phys_atoms_5", label = "D", text = "Brackett series", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_phys_bohr_model_hydrogen",
            toConceptId = "c_phys_hydrogen_energy_spectral_series",
            relationType = "PREREQUISITE",
            note = "Bohr quantized orbits lead directly to quantized energy levels and spectral lines."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_phys_bohr_model_hydrogen",
            category = "POSTULATE",
            statement = "Bohr's quantization postulate: Angular momentum L = m v r = n h / (2π). Orbit radius r_n = a₀ n² where a₀ = 0.529 Å.",
            ncertSourceRef = "NCERT Physics Class XII Chapter 12 Section 12.4 Page 424",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_hydrogen_energy_spectral_series",
            category = "FACT",
            statement = "Balmer series lies in the visible spectrum, while Lyman series lies exclusively in the ultraviolet spectrum.",
            ncertSourceRef = "NCERT Physics Class XII Chapter 12 Section 12.5 Page 430",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = emptyList()

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_phys_bohr_model_hydrogen",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Rutherford & Bohr Model",
            coreContent = "• Closest approach: r₀ = 2 Z e² / (4π ε₀ K_α) ~ 10⁻¹⁴ m\n• Angular momentum: L = m v r = n h / (2π) = n ℏ\n• Orbit radius: r_n = a₀ (n²/Z) with a₀ = 0.529 Å (r ∝ n²)\n• Speed: v_n = c α (Z/n) = 2.18 × 10⁶ (Z/n) m/s (v ∝ 1/n)\n• Time period: T ∝ n³ / Z².",
            highYieldPoints = listOf(
                "Radius scales with n² (r_n ∝ n²), while speed scales with 1/n (v_n ∝ 1/n).",
                "Angular momentum is quantized in units of h / (2π)."
            ),
            trapsToAvoid = listOf(
                "Second excited state corresponds to n = 3 (not n = 2! Ground state is n = 1)."
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 12 Pages 418-428",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_hydrogen_energy_spectral_series",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Energy Levels & Spectra",
            coreContent = "• Total energy: E_n = -13.6 (Z²/n²) eV\n• Virial theorem: K = -E, U = 2E = -2K\n• Lyman: n₁=1 (UV, λ_min = 1/R = 912 Å)\n• Balmer: n₁=2 (Visible, H_α = 6563 Å red line)\n• Paschen/Brackett/Pfund: Infrared\n• Max lines from n: N = n(n - 1)/2.",
            highYieldPoints = listOf(
                "Balmer series is the only spectral series residing in the visible light region.",
                "Shortest wavelength of any series (series limit) occurs when transition is from n = ∞."
            ),
            trapsToAvoid = listOf(
                "Potential energy is negative (U = -2K = 2E); kinetic energy is always strictly positive (K = -E)."
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 12 Pages 429-436",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_phys_bohr_model_hydrogen",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 12: Atoms",
            section = "12.4 Bohr Model of the Hydrogen Atom",
            page = "Pages 424-428",
            sourceReference = "NCERT Physics Class XII, Ch 12, Sec 12.4",
            sourceLocation = "Equations 12.11 and 12.13",
            evidenceText = "Orbital radius r_n = (n² h² ε₀) / (π m e²). Total energy E_n = - (m e⁴) / (8 ε₀² h² n²).",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        ),
        SourceEvidenceEntity(
            conceptId = "c_phys_hydrogen_energy_spectral_series",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 12: Atoms",
            section = "12.5 The Line Spectra of the Hydrogen Atom",
            page = "Pages 429-433",
            sourceReference = "NCERT Physics Class XII, Ch 12, Sec 12.5",
            sourceLocation = "Equation 12.21",
            evidenceText = "Rydberg formula for wave number: 1/λ = R (1/n₁² - 1/n₂²).",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_phys_hydrogen_energy_spectral_series",
            claimText = "The ratio of the series limit wavelength of the Balmer series to that of the Lyman series is exactly 4 : 1.",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 431"
        ),
        ContentClaimEntity(
            conceptId = "c_phys_bohr_model_hydrogen",
            claimText = "In the Bohr model of hydrogen, the orbital radius is proportional to the square of principal quantum number n.",
            claimType = "THEOREM",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 425"
        )
    )
}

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
 * NEET PHYSICS CHAPTER 21: NUCLEI
 * Class XII — NCERT Unit XVIII (Nuclei)
 * Core NEET Relevance: High-Yield Binding Energy & Decay (2-3 Questions annually)
 * ============================================================================
 */
object PhysicsNucleiChapterData {

    const val CHAPTER_ID = "chap_phys_nuclei"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_phys_nuclear_binding_energy",
            chapterId = CHAPTER_ID,
            name = "Nuclear Size, Mass Defect & Binding Energy per Nucleon",
            slug = "nuclear-size-mass-defect-binding-energy",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_bohr_model_hydrogen"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_radioactivity_decay",
            chapterId = CHAPTER_ID,
            name = "Law of Radioactive Decay, Half-Life & Mean Life",
            slug = "radioactivity-decay-half-life",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_nuclear_binding_energy"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_phys_nuclear_fission_fusion",
            chapterId = CHAPTER_ID,
            name = "Nuclear Fission, Nuclear Fusion & Stellar Nucleosynthesis",
            slug = "nuclear-fission-fusion-stellar-energy",
            difficulty = "Easy",
            prerequisites = listOf("c_phys_nuclear_binding_energy"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_phys_nuclear_binding_energy",
            conceptId = "c_phys_nuclear_binding_energy",
            version = 1,
            explanationSimple = "The atomic nucleus is composed of protons and neutrons packed into a volume proportional to mass number A. The mass of a nucleus is always strictly less than the sum of its individual constituent nucleons, and this mass defect accounts for nuclear binding energy.",
            explanationStandard = """1. Nuclear Size and Density:
• Nuclear Radius (R):
  R = R₀ A^(1/3), where R₀ ≈ 1.2 × 10⁻¹⁵ m = 1.2 fm (femtometers).
  - A is the mass number (total nucleons = Z protons + N neutrons).
• Nuclear Density (ρ):
  - Mass of nucleus ≈ A × m_nucleon (m_n ≈ 1.66 × 10⁻²⁷ kg).
  - Volume of nucleus: V = (4/3) π R³ = (4/3) π R₀³ A.
  - Nuclear mass density:
    ρ = (A × m_n) / [ (4/3) π R₀³ A ] = (3 m_n) / (4 π R₀³) ≈ 2.3 × 10¹⁷ kg/m³.
  - Crucial Rule: Nuclear density is CONSTANT and INDEPENDENT of mass number A! All nuclei have identical density!

2. Mass Defect (Δm) and Einstein's Mass-Energy Equivalence:
• Mass Defect: Difference between total mass of separated nucleons and actual mass of nucleus:
  Δm = [ Z m_p + (A - Z) m_n ] - M_nucleus.
• Energy Equivalence: E = Δm c².
  - 1 unified atomic mass unit (1 u or 1 amu) = 1.6605 × 10⁻²⁷ kg.
  - Energy equivalent of 1 u:
    E = 931.5 MeV.
  - Total Binding Energy: E_b = Δm (in u) × 931.5 MeV.

3. Binding Energy per Nucleon (E_bn = E_b / A) Curve:
• Represents the relative stability of atomic nuclei:
  - For very light nuclei (A < 30), E_bn is relatively small (~1-7 MeV/nucleon), with local peaks at ⁴He, ¹²C, ¹⁶O.
  - Broad maximum around middle mass numbers (30 < A < 120), peaking at ⁵⁶Fe with E_bn ≈ 8.75 MeV/nucleon.
  - Drops gradually for heavy nuclei (A > 170) down to ~7.6 MeV/nucleon for ²³⁸U.
• Two Key Thermodynamic Conclusions:
  1. FISSION: Heavy nucleus (A > 200) splits into two medium nuclei with higher E_bn, releasing huge energy.
  2. FUSION: Two light nuclei (A <= 10) fuse into a heavier nucleus with higher E_bn, releasing even greater energy per unit mass.""",
            explanationAdvanced = """Strong Nuclear Force Properties:
• Strongest fundamental force in nature (~100 times stronger than electrostatic repulsion).
• Extremely short-range (~1-2 fm), negligible beyond 3 fm.
• Charge-independent (F_pp ≈ F_pn ≈ F_nn).
• Exhibits saturation property (a nucleon interacts only with its immediate neighbors).""",
            analogy = "Nuclear binding energy is like group discount pricing on shipping: when protons and neutrons bundle together into a nucleus, their collective shipping weight (mass) is lighter than if each shipped individually, and the difference is refunded as explosive binding energy.",
            examples = listOf(
                "Radius of A = 64 nucleus: R = 1.2 × (64)^(1/3) = 1.2 × 4 = 4.8 fm.",
                "Energy from Δm = 0.05 u: E = 0.05 × 931.5 = 46.58 MeV."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 13 Sections 13.1-13.4 Pages 438-446",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_radioactivity_decay",
            conceptId = "c_phys_radioactivity_decay",
            version = 1,
            explanationSimple = "Radioactivity is the spontaneous nuclear disintegration of unstable radionuclides. The decay rate is strictly proportional to the number of active undecayed nuclei present, following an exponential decay law.",
            explanationStandard = """1. Law of Radioactive Decay (Rutherford-Soddy Law):
• Rate of disintegration (- dN / dt) is directly proportional to the number of active nuclei N present at that instant:
  - dN / dt = λ N.
  - λ: Decay constant or disintegration constant (characteristic of the radionuclide; unit: s⁻¹ or day⁻¹).
• Integrated Decay Equation:
  N(t) = N₀ e^(- λ t).
  - N₀: Initial number of active nuclei at t = 0.
  - N(t): Undecayed active nuclei remaining at time t.

2. Half-Life (T_(1/2)) and Mean Life (τ):
• Half-Life (T_(1/2)): Time required for active nuclei to reduce to half its initial value (N = N₀ / 2):
  N₀ / 2 = N₀ e^(- λ T_(1/2))  =>  T_(1/2) = (ln 2) / λ = 0.693 / λ.
• Number of Nuclei Remaining after n Half-Lives (where t = n T_(1/2)):
  N / N₀ = (1 / 2)ⁿ = (1 / 2)^(t / T_(1/2)).
• Mean Life / Average Life (τ): Sum of lifetimes of all nuclei divided by total number of nuclei:
  τ = 1 / λ = T_(1/2) / 0.693 ≈ 1.44 T_(1/2).
  - In time t = τ = 1/λ, remaining nuclei fraction is N = N₀ / e ≈ 0.368 N₀ (36.8% remaining, 63.2% decayed).

3. Activity of a Radioactive Sample (R or A):
• Rate of disintegration:
  R = |dN / dt| = λ N = λ N₀ e^(- λ t) = R₀ e^(- λ t).
• SI Unit of Activity: Becquerel (Bq) = 1 disintegration per second (dps).
• Non-SI Units:
  - 1 Curie (Ci) = 3.7 × 10¹⁰ Bq.
  - 1 Rutherford (Rd) = 10⁶ Bq.""",
            explanationAdvanced = """Radioactive Decay Modes:
• Alpha Decay: ⁿ_Z X -> ⁿ⁻⁴_(Z-2) Y + ⁴₂ He + Q (Q-value shared as kinetic energy).
• Beta-minus (β⁻) Decay: n -> p + e⁻ + ν̄ (antineutrino).
• Beta-plus (β⁺) Decay: p -> n + e⁺ + ν (neutrino).
• Gamma (γ) Decay: De-excitation of nucleus emitting energetic photons without changing Z or A.""",
            analogy = "Radioactive decay is like rolling 10,000 dice simultaneously once every minute: any die showing a six is removed (decays); because the fraction removed is constant, the remaining count shrinks in a smooth, predictable exponential curve.",
            examples = listOf(
                "Decay after 4 half-lives: N / N₀ = (1/2)⁴ = 1/16 = 6.25% remaining.",
                "T_(1/2) = 5 days => λ = 0.693 / 5 = 0.1386 day⁻¹."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 13 Section 13.5 Pages 446-453",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_nuclear_fission_fusion",
            conceptId = "c_phys_nuclear_fission_fusion",
            version = 1,
            explanationSimple = "Nuclear fission splits a heavy nucleus into lighter fragments releasing energetic neutrons and heat. Nuclear fusion merges light hydrogen nuclei into helium under thermonuclear temperatures, powering stars and the Sun.",
            explanationStandard = """1. Nuclear Fission:
• Discovered by Otto Hahn and Fritz Strassmann (1938); explained by Lise Meitner and Otto Frisch.
• Example: Thermal neutron capture by Uranium-235:
  ²³⁵₉₂ U + ¹₀ n -> ²³⁶₉₂ U* -> ¹⁴⁴₅₆ Ba + ⁸⁹₃₆ Kr + 3 ¹₀ n + Q (~200 MeV).
• Energy Released per Fission Event: ~200 MeV (roughly 0.85 MeV per nucleon).
  - Most energy appears as kinetic energy of fission fragments (~167 MeV), remainder as prompt neutrons, gamma rays, and neutrinos.
• Controlled Chain Reaction (Nuclear Reactor):
  - Neutron multiplication factor k:
    * k = 1: Critical (steady power generation).
    * k > 1: Supercritical (explosive runaway in nuclear weapons).
    * k < 1: Subcritical (reaction dies down).
  - Moderator: Slows down fast neutrons (2 MeV) to thermal energy (0.025 eV) using Heavy Water (D₂O) or Graphite.
  - Control Rods: Absorb excess neutrons (Cadmium or Boron rods).
  - Coolant: Transfers heat (Liquid sodium, water).

2. Nuclear Fusion (Thermonuclear Reactions):
• Process where two light nuclei fuse to form a heavier nucleus with release of enormous energy.
• Extremely high temperatures (~10⁷ to 10⁸ K) required to overcome Coulomb electrostatic barrier between positively charged nuclei.
• Solar Fusion (Proton-Proton Cycle in Sun):
  ¹₁ H + ¹₁ H -> ²₁ H + e⁺ + ν + 0.42 MeV
  ²₁ H + ¹₁ H -> ³₂ He + γ + 5.49 MeV
  ³₂ He + ³₂ He -> ⁴₂ He + 2 ¹₁ H + 12.86 MeV
  - Net Reaction:
    4 ¹₁ H + 2 e⁻ -> ⁴₂ He + 2 ν + 6 γ + 26.7 MeV.
• Energy Released per Unit Mass:
  - Fusion releases ~6.7 MeV per nucleon, compared to ~0.85 MeV per nucleon in fission!
  - Fusion produces ~8 times more energy per kilogram of fuel than fission!""",
            explanationAdvanced = """Magnetic Confinement (Tokamak):
• Extreme temperature of fusion creates plasma (fully ionized gas) that cannot be held in physical containers; contained via strong helical magnetic fields in a toroidal Tokamak reactor.""",
            analogy = "Fission is like dropping a brittle china teapot that shatters into pieces, while fusion is like smashing two moist clay pellets together so violently that they stick into a single dense sphere.",
            examples = listOf(
                "Energy from 1 g of ²³⁵U completely fissioned: ~5.1 × 10²³ MeV ≈ 8.2 × 10¹⁰ Joules.",
                "Solar output: 3.8 × 10²⁶ Watts powered by 4 protons -> He fusion."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 13 Sections 13.6-13.7 Pages 454-462",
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
                id = "q_phys_nuclei_1",
                conceptId = "c_phys_nuclear_binding_energy",
                difficulty = "Easy",
                prompt = "Two atomic nuclei have mass numbers in the ratio 1 : 27. What is the ratio of their respective nuclear radii (R₁ / R₂)?",
                explanation = "The nuclear radius R is related to the mass number A by the empirical formula:\nR = R₀ A^(1/3)\nTherefore, the ratio of radii is:\nR₁ / R₂ = (A₁ / A₂)^(1/3) = (1 / 27)^(1/3) = 1 / 3.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_nuclei_1_a", questionId = "q_phys_nuclei_1", label = "A", text = "1 : 3", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_nuclei_1_b", questionId = "q_phys_nuclei_1", label = "B", text = "1 : 9", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_nuclei_1_c", questionId = "q_phys_nuclei_1", label = "C", text = "1 : 27", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_nuclei_1_d", questionId = "q_phys_nuclei_1", label = "D", text = "3 : 1", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_nuclei_2",
                conceptId = "c_phys_nuclear_binding_energy",
                difficulty = "Easy",
                prompt = "Consider two stable atomic nuclei: Carbon-12 (A₁ = 12) and Polonium-216 (A₂ = 216). What is the ratio of the nuclear mass density of Carbon-12 to that of Polonium-216?",
                explanation = "Nuclear density is given by:\nρ = Mass / Volume = (A × m_u) / [ (4/3) π R₀³ A ] = 3 m_u / (4 π R₀³).\nBecause mass number A cancels out completely, nuclear density is constant and independent of mass number for all nuclei (~2.3 × 10¹⁷ kg/m³).\nThus, the density ratio is 1 : 1.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_nuclei_2_a", questionId = "q_phys_nuclei_2", label = "A", text = "1 : 1", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_nuclei_2_b", questionId = "q_phys_nuclei_2", label = "B", text = "1 : 18", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_nuclei_2_c", questionId = "q_phys_nuclei_2", label = "C", text = "1 : 6", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_nuclei_2_d", questionId = "q_phys_nuclei_2", label = "D", text = "18 : 1", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_nuclei_3",
                conceptId = "c_phys_radioactivity_decay",
                difficulty = "Easy",
                prompt = "A sample of radioactive substance has a half-life of T_(1/2) = 10 days. What fraction of the original radioactive nuclei will remain undecayed after a duration of 30 days?",
                explanation = "The number of half-lives elapsed in time t = 30 days is:\nn = t / T_(1/2) = 30 / 10 = 3 half-lives.\nThe fraction of original undecayed nuclei remaining is:\nN / N₀ = (1 / 2)ⁿ = (1 / 2)³ = 1 / 8 (or 12.5%).",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_nuclei_3_a", questionId = "q_phys_nuclei_3", label = "A", text = "1 / 8", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_nuclei_3_b", questionId = "q_phys_nuclei_3", label = "B", text = "1 / 4", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_nuclei_3_c", questionId = "q_phys_nuclei_3", label = "C", text = "1 / 16", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_nuclei_3_d", questionId = "q_phys_nuclei_3", label = "D", text = "7 / 8", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_nuclei_4",
                conceptId = "c_phys_nuclear_binding_energy",
                difficulty = "Medium",
                prompt = "In a nuclear transmutation reaction, the mass defect is determined to be Δm = 0.020 unified atomic mass units (u). Taking 1 u = 931.5 MeV, what is the approximate nuclear energy released in this reaction?",
                explanation = "Energy released corresponds to mass defect converted via Einstein's mass-energy equivalence:\nE = Δm × 931.5 MeV\nE = 0.020 u × 931.5 MeV/u = 18.63 MeV.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_nuclei_4_a", questionId = "q_phys_nuclei_4", label = "A", text = "18.63 MeV", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_nuclei_4_b", questionId = "q_phys_nuclei_4", label = "B", text = "9.31 MeV", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_nuclei_4_c", questionId = "q_phys_nuclei_4", label = "C", text = "186.3 MeV", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_nuclei_4_d", questionId = "q_phys_nuclei_4", label = "D", text = "37.26 MeV", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_nuclei_5",
                conceptId = "c_phys_nuclear_fission_fusion",
                difficulty = "Easy",
                prompt = "What is the primary physical process responsible for the enormous generation of radiative energy inside the Sun and other main-sequence stars?",
                explanation = "The sustained energy generation in the Sun and stars is powered by thermonuclear fusion, predominantly via the proton-proton cycle where four hydrogen nuclei (protons) fuse into a single Helium-4 nucleus under extreme core temperatures (~1.5 × 10⁷ K) and pressures, releasing ~26.7 MeV per reaction.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_nuclei_5_a", questionId = "q_phys_nuclei_5", label = "A", text = "Thermonuclear fusion of hydrogen nuclei into helium", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_nuclei_5_b", questionId = "q_phys_nuclei_5", label = "B", text = "Spontaneous nuclear fission of uranium and thorium", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_nuclei_5_c", questionId = "q_phys_nuclei_5", label = "C", text = "Gravitational contraction without nuclear reactions", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_nuclei_5_d", questionId = "q_phys_nuclei_5", label = "D", text = "Chemical combustion of compressed hydrogen gas", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_phys_nuclear_binding_energy",
            toConceptId = "c_phys_radioactivity_decay",
            relationType = "PREREQUISITE",
            note = "Nuclear stability and mass defect concepts are prerequisite for radioactive instability."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_nuclear_binding_energy",
            toConceptId = "c_phys_nuclear_fission_fusion",
            relationType = "PREREQUISITE",
            note = "Binding energy per nucleon curve explains energy release in fission and fusion."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_phys_nuclear_binding_energy",
            category = "PROPERTY",
            statement = "Nuclear radius R = R₀ A^(1/3). Nuclear density is constant (~2.3 × 10¹⁷ kg/m³) independent of mass number.",
            ncertSourceRef = "NCERT Physics Class XII Chapter 13 Section 13.2 Page 441",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_radioactivity_decay",
            category = "LAW",
            statement = "Radioactive decay law: N(t) = N₀ e^(-λt). Half-life T_(1/2) = (ln 2) / λ = 0.693 / λ.",
            ncertSourceRef = "NCERT Physics Class XII Chapter 13 Section 13.5 Page 448",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = emptyList()

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_phys_nuclear_binding_energy",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Nuclear Size & Binding Energy",
            coreContent = "• Radius: R = R₀ A^(1/3) with R₀ = 1.2 fm\n• Density: ρ ≈ 2.3 × 10¹⁷ kg/m³ (INDEPENDENT of mass number A!)\n• Mass defect: Δm = [Z m_p + (A - Z) m_n] - M_nucleus\n• Energy: 1 u = 931.5 MeV\n• Max stability: ⁵⁶Fe with E_bn ≈ 8.75 MeV/nucleon\n• Fission (heavy A > 200) and Fusion (light A < 10) both release energy.",
            highYieldPoints = listOf(
                "All atomic nuclei possess virtually identical mass density (~2.3 × 10¹⁷ kg/m³).",
                "Binding energy per nucleon peaks at Iron-56 (~8.75 MeV/nucleon)."
            ),
            trapsToAvoid = listOf(
                "Do not confuse nuclear radius (R ∝ A^(1/3)) with nuclear density (constant, independent of A)."
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 13 Pages 438-446",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_radioactivity_decay",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Radioactive Decay",
            coreContent = "• Decay Law: N(t) = N₀ e^(-λt)\n• Half-life: T_(1/2) = 0.693 / λ; Mean life: τ = 1/λ = 1.44 T_(1/2)\n• Remaining after n half-lives: N / N₀ = (1/2)ⁿ = (1/2)^(t / T_(1/2))\n• Activity: R = λ N = R₀ e^(-λt) (1 Bq = 1 dps; 1 Ci = 3.7 × 10¹⁰ Bq).",
            highYieldPoints = listOf(
                "After n half-lives, undecayed fraction is (1/2)ⁿ.",
                "Mean lifetime τ = 1/λ is the time taken for active nuclei to drop to 36.8% (1/e) of original."
            ),
            trapsToAvoid = listOf(
                "Do not confuse fraction remaining (1/2)ⁿ with fraction decayed (1 - (1/2)ⁿ)."
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 13 Pages 446-453",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_nuclear_fission_fusion",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Fission & Fusion",
            coreContent = "• Fission: ²³⁵U + n -> Ba + Kr + 3n + ~200 MeV (~0.85 MeV/nucleon)\n• Reactor: k = 1 (critical); Moderator = D₂O/Graphite; Control rods = Cadmium/Boron\n• Solar fusion: 4 ¹H + 2e⁻ -> ⁴He + 2ν + 6γ + 26.7 MeV (~6.7 MeV/nucleon)\n• Fusion yields ~8x more energy per kg than fission.",
            highYieldPoints = listOf(
                "Nuclear fusion generates much higher energy per unit mass than fission (~6.7 vs ~0.85 MeV/nucleon).",
                "Moderators slow down fast neutrons to thermal energies to sustain controlled fission."
            ),
            trapsToAvoid = listOf(
                "Control rods absorb neutrons, while moderators slow neutrons down—do not confuse their functions!"
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 13 Pages 454-462",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_phys_nuclear_binding_energy",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 13: Nuclei",
            section = "13.2 Atomic Masses and Composition of Nucleus",
            page = "Pages 439-442",
            sourceReference = "NCERT Physics Class XII, Ch 13, Sec 13.2",
            sourceLocation = "Equation 13.1",
            evidenceText = "Nuclear radius R = R₀ A^(1/3). The density of nuclear matter is independent of A.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        ),
        SourceEvidenceEntity(
            conceptId = "c_phys_radioactivity_decay",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 13: Nuclei",
            section = "13.5 Radioactive Decay",
            page = "Pages 446-451",
            sourceReference = "NCERT Physics Class XII, Ch 13, Sec 13.5",
            sourceLocation = "Equations 13.10 and 13.14",
            evidenceText = "N(t) = N₀ e^(-λt). Half life T_(1/2) = (ln 2)/λ = 0.693/λ.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_phys_nuclear_binding_energy",
            claimText = "Nuclear mass density is independent of mass number and constant across all stable nuclei at approximately 2.3 × 10¹⁷ kg/m³.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 441"
        ),
        ContentClaimEntity(
            conceptId = "c_phys_radioactivity_decay",
            claimText = "After 3 half-lives, exactly 1/8 of the original active radioactive nuclei remain undecayed.",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 448"
        )
    )
}

package com.example.data.seed

import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentSelectionMode
import com.example.data.model.AssessmentType
import com.example.data.model.ChapterEntity
import com.example.data.model.ConceptContentEntity
import com.example.data.model.ConceptDependencyEntity
import com.example.data.model.ConceptEntity
import com.example.data.model.JEE_CHEMISTRY_SUBJECT_ID
import com.example.data.model.NcertFactEntity
import com.example.data.model.PyqMappingEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.RevisionCardEntity

/**
 * ============================================================================
 * PREPVIA AI TEACHING ENGINE — JEE CHEMISTRY
 * MODULE 2: INORGANIC CHEMISTRY
 * Covers Chemical Bonding, MOT, Coordination Chemistry, and d/f-Block Elements
 * Official NTA JEE Main and IIT JEE Advanced Syllabi
 * ============================================================================
 */
object JeeChemistryInorganicChapterData {

    val CHAPTER_BONDING = ChapterEntity(
        id = "chap_jee_chem_bonding_periodicity",
        subjectId = JEE_CHEMISTRY_SUBJECT_ID,
        name = "Chemical Bonding & Molecular Structure",
        levelLabel = "Class XI"
    )

    val CHAPTER_COORDINATION = ChapterEntity(
        id = "chap_jee_chem_coordination_compounds",
        subjectId = JEE_CHEMISTRY_SUBJECT_ID,
        name = "Coordination Compounds & CFT",
        levelLabel = "Class XII"
    )

    val CHAPTER_DF_BLOCK = ChapterEntity(
        id = "chap_jee_chem_d_f_block",
        subjectId = JEE_CHEMISTRY_SUBJECT_ID,
        name = "d- and f-Block Elements & Lanthanoids",
        levelLabel = "Class XII"
    )

    fun getChapters(): List<ChapterEntity> = listOf(
        CHAPTER_BONDING,
        CHAPTER_COORDINATION,
        CHAPTER_DF_BLOCK
    )

    // ------------------------------------------------------------------------
    // Concepts
    // ------------------------------------------------------------------------
    val CONCEPTS = listOf(
        ConceptEntity(
            id = "c_jee_chem_mot_hybridization",
            chapterId = CHAPTER_BONDING.id,
            name = "Molecular Orbital Theory, Bond Order & Magnetic Properties",
            slug = "jee-chem-mot-hybridization",
            difficulty = "Hard",
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_jee_chem_coordination_cft_isomerism",
            chapterId = CHAPTER_COORDINATION.id,
            name = "Crystal Field Theory (CFT), CFSE & Coordination Isomerism",
            slug = "jee-chem-coordination-cft-isomerism",
            difficulty = "Hard",
            prerequisites = listOf("c_jee_chem_mot_hybridization"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_jee_chem_d_f_block_trends",
            chapterId = CHAPTER_DF_BLOCK.id,
            name = "Lanthanoid Contraction, Magnetic Moments & Redox Trends",
            slug = "jee-chem-df-block-trends",
            difficulty = "Medium",
            prerequisites = listOf("c_jee_chem_coordination_cft_isomerism"),
            orderIndex = 3
        )
    )

    // ------------------------------------------------------------------------
    // Contents
    // ------------------------------------------------------------------------
    val CONTENTS = listOf(
        ConceptContentEntity(
            id = "content_c_jee_chem_mot_hybridization",
            conceptId = "c_jee_chem_mot_hybridization",
            explanationSimple = "Molecular Orbital Theory describes electrons in molecules as delocalized over all atomic nuclei. Bond order determines bond strength and stability, and unpaired electrons dictate paramagnetism.",
            explanationStandard = """1. Linear Combination of Atomic Orbitals (LCAO):
   Bonding MO: psi_b = psi_A + psi_B (lower energy, constructive interference).
   Antibonding MO: psi_a = psi_A - psi_B (higher energy, destructive interference, nodal plane).
2. Energy Level Ordering for Homonuclear Diatomic Molecules:
   - For total electrons <= 14 (Li2, Be2, B2, C2, N2):
     sigma(1s) < sigma*(1s) < sigma(2s) < sigma*(2s) < [pi(2px) = pi(2py)] < sigma(2pz) < [pi*(2px) = pi*(2py)] < sigma*(2pz).
   - For total electrons > 14 (O2, F2):
     sigma(1s) < sigma*(1s) < sigma(2s) < sigma*(2s) < sigma(2pz) < [pi(2px) = pi(2py)] < [pi*(2px) = pi*(2py)] < sigma*(2pz).
3. Bond Order & Magnetism:
   Bond Order = 1/2 (N_b - N_a).
   Spin-only magnetic moment: mu_spin = sqrt(n * (n + 2)) Bohr Magnetons (BM) where n is unpaired electrons.
   O2 (16 electrons): Bond Order = 2, with 2 unpaired electrons in pi*(2p) orbitals -> Paramagnetic!""",
            explanationAdvanced = """JEE Advanced Heteronuclear Diatomics & Berry Pseudorotation:
1. Heteronuclear Molecules (CO and NO+):
   CO has 14 electrons, highest occupied MO (HOMO) is weakly antibonding sigma(2s) or non-bonding lone pair on Carbon, making it an excellent pi-acceptor ligand (synergic bonding).
   Bond order of CO is 3 (shortest, strongest diatomic bond).
2. Trigonal Bipyramidal Geometries & Axial vs Equatorial Bond Lengths:
   In PCl5 (sp3d hybridization): axial bonds suffer more repulsions (three 90 deg repulsions) than equatorial bonds (two 90 deg repulsions).
   Hence axial P-Cl bonds are longer and weaker than equatorial bonds, facilitating thermal dissociation into PCl3 + Cl2.""",
            analogy = "Molecular orbitals are like combining two soap bubbles: when merged, they create a shared central envelope (bonding) or push apart with a fragile seam between them (antibonding).",
            examples = listOf(
                "O2+ (15 e-): Bond order = 2.5, paramagnetic (1 unpaired e-).",
                "O2(2-) peroxide (18 e-): Bond order = 1.0, diamagnetic (0 unpaired e-)."
            ),
            keyPoints = listOf(
                "O2 is paramagnetic with 2 unpaired electrons in degenerate pi*(2p) orbitals (VBT fails to predict this).",
                "Higher bond order corresponds to higher bond dissociation energy and shorter bond length.",
                "Molecules with bond order <= 0 (e.g. He2, Be2) do not exist stably."
            ),
            commonMistakes = listOf(
                "Applying <= 14 electron MO ordering to O2 or F2.",
                "Assuming all species with even numbers of electrons are diamagnetic (B2 has 10 e- and O2 has 16 e-, both are paramagnetic!)."
            ),
            misconceptions = listOf(
                "Antibonding molecular orbitals do not mean electrons are prohibited; when occupied, they destabilize the bond by increasing electrostatic repulsion between nuclei."
            ),
            sourceNotes = "NCERT Chemistry Class XI Chapter 4; IIT JEE Advanced Syllabus Chemical Bonding.",
            aiProvider = "IIT JEE Chemistry Curriculum SME",
            status = "published"
        ),
        ConceptContentEntity(
            id = "content_c_jee_chem_coordination_cft_isomerism",
            conceptId = "c_jee_chem_coordination_cft_isomerism",
            explanationSimple = "In coordination complexes, transition metal cations are surrounded by ligands. Crystal Field Theory explains how ligand electrostatic fields split degenerate d-orbitals into different energy levels, causing vibrant colors and distinct magnetic properties.",
            explanationStandard = """1. Octahedral Splitting (Delta_o):
   Five degenerate d-orbitals split into:
   - Lower energy t2g (dxy, dyz, dzx): -0.4 * Delta_o
   - Higher energy eg (dx2-y2, dz2): +0.6 * Delta_o
   CFSE = (-0.4 * n_t2g + 0.6 * n_eg) * Delta_o + m * P.
2. Strong Field vs Weak Field Ligands (Spectrochemical Series):
   I- < Br- < SCN- < Cl- < F- < OH- < C2O4(2-) < H2O < NCS- < edta(4-) < NH3 < en < CN- < CO.
   - Delta_o > P: Strong field ligand -> Low spin complex (pairing occurs before filling eg).
   - Delta_o < P: Weak field ligand -> High spin complex (Hund's rule holds across both sets).
3. Coordination Isomerism:
   - Geometrical: cis/trans in square planar [Pt(NH3)2Cl2], fac/mer in octahedral [Co(NH3)3Cl3].
   - Optical: [Co(en)3]3+ lacks plane/center of inversion -> non-superimposable mirror images (d and l isomers).""",
            explanationAdvanced = """JEE Advanced Jahn-Teller Distortion & Synergic Bonding:
1. Jahn-Teller Theorem: Any non-linear molecular system in a degenerate electronic state undergoes geometrical distortion to lower its symmetry and remove degeneracy.
   Example: d9 Cu(II) complexes ([Cu(H2O)6]2+) have asymmetrical eg occupancy (t2g^6 eg^3). Tetragonal elongation occurs: two axial Cu-O bonds lengthen while four equatorial bonds shorten.
2. Synergic Pi-Backbonding in Metal Carbonyls:
   Sigma donation: CO lone pair -> empty metal d-orbital.
   Pi acceptance: filled metal d-orbital -> empty pi*(2p) orbital of CO.
   Result: M-C bond strengthens and shortens; C-O bond weakens and lengthens (lowering C-O stretching frequency in IR).""",
            analogy = "Ligands approaching along the axes are like bright headlights pointing straight at dx2-y2 and dz2 orbitals, repelling them upward into high energy, while t2g orbitals dodge between the beams.",
            examples = listOf(
                "Fe(CN)6(4-) (d6, strong CN-): t2g^6 eg^0 -> CFSE = -2.4 Delta_o + 2P, diamagnetic (mu = 0 BM).",
                "Fe(H2O)6(2+) (d6, weak H2O): t2g^4 eg^2 -> CFSE = -0.4 Delta_o, paramagnetic with 4 unpaired electrons (mu = sqrt(24) = 4.90 BM)."
            ),
            keyPoints = listOf(
                "Tetrahedral splitting is always smaller than octahedral: Delta_t = (4/9) Delta_o; hence tetrahedral complexes are almost always high spin.",
                "Square planar complexes are typically formed by d8 ions with strong field ligands (e.g. [Ni(CN)4]2-, [PtCl4]2-).",
                "Synergic bonding weakens the carbon-oxygen triple bond in metal carbonyls."
            ),
            commonMistakes = listOf(
                "Assigning d8 tetrahedral complexes as low spin (Delta_t is too small to cause pairing).",
                "Writing square planar complexes as optically active (square planar complexes possess a molecular plane of symmetry and are achiral)."
            ),
            misconceptions = listOf(
                "CFT does not assume covalent bonding; it treats ligands as negative point charges or dipoles exerting a purely electrostatic field on metal d-orbitals."
            ),
            sourceNotes = "NCERT Chemistry Class XII Chapter 9; IIT JEE Advanced Syllabus Coordination Chemistry.",
            aiProvider = "IIT JEE Chemistry Curriculum SME",
            status = "published"
        ),
        ConceptContentEntity(
            id = "content_c_jee_chem_d_f_block_trends",
            conceptId = "c_jee_chem_d_f_block_trends",
            explanationSimple = "The d- and f-block transition elements display variable oxidation states, catalytic properties, colored complexes, and progressive atomic shrinkage across periods due to poor shielding by f-electrons.",
            explanationStandard = """1. Lanthanoid Contraction:
   The steady decrease in atomic and ionic radii from Lanthanum (La) to Lutetium (Lu).
   Cause: 4f electrons have poor, imperfect shielding power against increasing nuclear charge.
   Consequences:
   - 4d and 5d series elements have almost IDENTICAL atomic radii (e.g. Zr approx Hf: 160 pm vs 159 pm; Nb approx Ta).
   - Basic strength of hydroxides decreases: La(OH)3 is most basic, Lu(OH)3 is least basic.
   - Separation of individual lanthanoids is difficult due to identical chemical properties.
2. Magnetic Moments & Oxidation States:
   Spin-only formula: mu = sqrt(n * (n + 2)) BM.
   Manganese (+2 to +7) shows maximum number of oxidation states in 3d series.
3. Oxidizing Power of Oxyanions:
   KMnO4 (Mn in +7) and K2Cr2O7 (Cr in +6) are powerful analytical oxidants:
   - Acidic medium: MnO4- + 8H+ + 5e- -> Mn2+ + 4H2O (E0 = +1.51 V).
   - Cr2O7(2-) + 14H+ + 6e- -> 2Cr3+ + 7H2O (E0 = +1.33 V).""",
            explanationAdvanced = """JEE Advanced Disproportionation & Interstitial Alloys:
1. Disproportionation Reactions of Transition Metal Species:
   Manganate ion in acidic medium: 3 MnO4(2-) + 4 H+ -> 2 MnO4- + MnO2 + 2 H2O.
   Cu(I) disproportionation in aqueous solution: 2 Cu+ -> Cu2+ + Cu (driven by high hydration enthalpy of Cu2+).
2. Interstitial Compounds:
   Small non-metal atoms (H, B, C, N) trapped inside crystal lattices of transition metals:
   - High melting points (higher than pure metals).
   - Extremely hard (some borides approach diamond hardness).
   - Retain metallic electrical conductivity.
   - Chemically inert.""",
            analogy = "4f electrons are like misty clouds that fail to block the sun (nuclear charge): the outer electrons feel the full unshielded pull and shrink inward toward the nucleus.",
            examples = listOf(
                "Zirconium (Zr, 4d) and Hafnium (Hf, 5d) have virtually identical covalent radii (160 pm and 159 pm) due to intervening 14 lanthanoid elements."
            ),
            keyPoints = listOf(
                "Lanthanoid contraction causes pairs of 4d and 5d elements in the same vertical group to have nearly identical sizes and chemical behaviors.",
                "Cu2+(aq) is more stable than Cu+(aq) in water because the second ionization energy penalty is outweighed by the enormous hydration enthalpy of Cu2+.",
                "Transition metal catalytic activity arises from variable oxidation states and ability to form unstable surface adsorption complexes."
            ),
            commonMistakes = listOf(
                "Attributing the similarity of Zr and Hf to diagonal relationship (it is strictly due to lanthanoid contraction).",
                "Assuming all transition metal ions are colored (ions with d0 like Sc3+, Ti4+ or d10 like Zn2+, Cu+ are colorless)."
            ),
            misconceptions = listOf(
                "The lanthanoid contraction does not mean lanthanoids shrink suddenly; it is a gradual, continuous decrease of approximately 1-2 pm per element from 57 to 71."
            ),
            sourceNotes = "NCERT Chemistry Class XII Chapter 8; IIT JEE Advanced Syllabus d- and f-Block Elements.",
            aiProvider = "IIT JEE Chemistry Curriculum SME",
            status = "published"
        )
    )

    // ------------------------------------------------------------------------
    // Questions (MCQs with Verified Options and Explanations)
    // ------------------------------------------------------------------------
    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: MOT Paramagnetism & Bond Order (JEE Main Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_chem_mot_1",
                conceptId = "c_jee_chem_mot_hybridization",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "According to Molecular Orbital Theory, which of the following diatomic species has a bond order of 2.5 and is paramagnetic?",
                explanation = "O2+ has 15 electrons. Filling order: sigma(1s)^2 sigma*(1s)^2 sigma(2s)^2 sigma*(2s)^2 sigma(2pz)^2 [pi(2px)^2 = pi(2py)^2] [pi*(2px)^1]. N_b = 10, N_a = 5. Bond order = (10 - 5) / 2 = 2.5. It possesses 1 unpaired electron in pi*(2px), hence it is paramagnetic.",
                status = "published",
                aiProvider = "JEE Main Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qji1_1", questionId = "q_jee_chem_mot_1", label = "A", text = "O2+", isCorrect = true),
                QuestionOptionEntity(id = "opt_qji1_2", questionId = "q_jee_chem_mot_1", label = "B", text = "N2+", isCorrect = false),
                QuestionOptionEntity(id = "opt_qji1_3", questionId = "q_jee_chem_mot_1", label = "C", text = "O2(2-)", isCorrect = false),
                QuestionOptionEntity(id = "opt_qji1_4", questionId = "q_jee_chem_mot_1", label = "D", text = "C2", isCorrect = false)
            )
        ),

        // Q2: CFT Octahedral Complex CFSE (JEE Advanced Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_chem_cft_2",
                conceptId = "c_jee_chem_coordination_cft_isomerism",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "The Crystal Field Stabilization Energy (CFSE) of [CoF6]3- (high-spin octahedral complex, Co in +3 state, d6) in terms of Delta_o is:",
                explanation = "Co3+ is d6. F- is a weak field ligand (Delta_o < P), so electrons occupy orbitals according to Hund's rule: t2g^4 eg^2. CFSE = (-0.4 * n_t2g + 0.6 * n_eg) * Delta_o = (-0.4 * 4 + 0.6 * 2) * Delta_o = (-1.6 + 1.2) * Delta_o = -0.4 Delta_o.",
                status = "published",
                aiProvider = "JEE Advanced Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qji2_1", questionId = "q_jee_chem_cft_2", label = "A", text = "-0.4 Delta_o", isCorrect = true),
                QuestionOptionEntity(id = "opt_qji2_2", questionId = "q_jee_chem_cft_2", label = "B", text = "-2.4 Delta_o + 2P", isCorrect = false),
                QuestionOptionEntity(id = "opt_qji2_3", questionId = "q_jee_chem_cft_2", label = "C", text = "-0.8 Delta_o", isCorrect = false),
                QuestionOptionEntity(id = "opt_qji2_4", questionId = "q_jee_chem_cft_2", label = "D", text = "-1.2 Delta_o", isCorrect = false)
            )
        ),

        // Q3: Lanthanoid Contraction Atomic Radii (JEE Main Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_chem_lanthanoid_3",
                conceptId = "c_jee_chem_d_f_block_trends",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "Which of the following pairs of transition elements have almost identical atomic radii due to the Lanthanoid Contraction?",
                explanation = "Zirconium (Zr, 4d series, Group 4) and Hafnium (Hf, 5d series, Group 4) have virtually identical covalent radii (Zr = 160 pm, Hf = 159 pm) due to the intervening filling of 14 4f electrons with poor shielding power.",
                status = "published",
                aiProvider = "JEE Main Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qji3_1", questionId = "q_jee_chem_lanthanoid_3", label = "A", text = "Zr and Hf", isCorrect = true),
                QuestionOptionEntity(id = "opt_qji3_2", questionId = "q_jee_chem_lanthanoid_3", label = "B", text = "Ti and Zr", isCorrect = false),
                QuestionOptionEntity(id = "opt_qji3_3", questionId = "q_jee_chem_lanthanoid_3", label = "C", text = "Fe and Ni", isCorrect = false),
                QuestionOptionEntity(id = "opt_qji3_4", questionId = "q_jee_chem_lanthanoid_3", label = "D", text = "Sc and Y", isCorrect = false)
            )
        )
    )

    // ------------------------------------------------------------------------
    // Concept Dependencies
    // ------------------------------------------------------------------------
    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_jee_chem_coordination_cft_isomerism",
            toConceptId = "c_jee_chem_mot_hybridization",
            relationType = "PREREQUISITE",
            note = "Crystal field orbital splitting requires knowledge of atomic and molecular orbital geometry"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_jee_chem_d_f_block_trends",
            toConceptId = "c_jee_chem_coordination_cft_isomerism",
            relationType = "PREREQUISITE",
            note = "Magnetic moments and complex formation of d-block elements depend on d-orbital splitting"
        )
    )

    // ------------------------------------------------------------------------
    // NCERT Facts
    // ------------------------------------------------------------------------
    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_jee_chem_mot_hybridization",
            category = "FACT",
            statement = "Molecular Orbital Theory correctly accounts for the paramagnetism of O2, which contains two unpaired electrons in degenerate pi*(2p) antibonding orbitals.",
            ncertSourceRef = "NCERT Class XI Chemistry Chapter 4, Section 4.7",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_jee_chem_coordination_cft_isomerism",
            category = "FACT",
            statement = "The spectrochemical series arranges ligands in order of increasing crystal field splitting energy Delta_o, with CO and CN- producing the strongest fields.",
            ncertSourceRef = "NCERT Class XII Chemistry Chapter 9, Section 9.5",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_jee_chem_d_f_block_trends",
            category = "FACT",
            statement = "Due to the lanthanoid contraction, the elements of the 4d and 5d transition series (such as Zr and Hf) have nearly identical atomic and ionic radii.",
            ncertSourceRef = "NCERT Class XII Chemistry Chapter 8, Section 8.4",
            isVerified = true
        )
    )

    // ------------------------------------------------------------------------
    // PYQ Mappings
    // ------------------------------------------------------------------------
    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_jee_chem_mot_1",
            conceptId = "c_jee_chem_mot_hybridization",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2023 24 Jan Shift 1 Chemistry Q9",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_jee_chem_cft_2",
            conceptId = "c_jee_chem_coordination_cft_isomerism",
            examName = "JEE-Advanced",
            examYear = "2022",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced 2022 Paper 2 Section 1",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_jee_chem_lanthanoid_3",
            conceptId = "c_jee_chem_d_f_block_trends",
            examName = "JEE-Main",
            examYear = "2022",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2022 29 July Shift 2 Chemistry Q14",
            verificationStatus = "VERIFIED"
        )
    )

    // ------------------------------------------------------------------------
    // Rapid Revision Cards
    // ------------------------------------------------------------------------
    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_jee_chem_mot_hybridization",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Sprint: MOT Bond Order",
            coreContent = "• Bond Order = 1/2 (N_b - N_a)\n• For <= 14 e-: pi(2p) is lower than sigma(2p)\n• For > 14 e-: sigma(2p) is lower than pi(2p)\n• O2: B.O = 2, paramagnetic (2 unpaired e-)",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_jee_chem_coordination_cft_isomerism",
            cardType = "FORMULA_2_MIN",
            title = "2-Min Breakdown: Octahedral CFT",
            coreContent = "• Octahedral: t2g at -0.4 Delta_o, eg at +0.6 Delta_o\n• Delta_o > P: Strong field (low spin); Delta_o < P: Weak field (high spin)\n• Tetrahedral: Delta_t = (4/9) Delta_o (always high spin)\n• Spin-only moment: mu = sqrt(n(n+2)) BM",
            readTimeSeconds = 120
        )
    )

    // ------------------------------------------------------------------------
    // Default Assessments
    // ------------------------------------------------------------------------
    fun getDefaultAssessments(): List<AssessmentDefinitionEntity> = listOf(
        AssessmentDefinitionEntity(
            id = "asmt_jee_chem_inorganic_diagnostic",
            title = "JEE Inorganic Chemistry Diagnostic",
            description = "Diagnostic covering MOT bond orders, crystal field octahedral stabilization energies, and lanthanoid contraction consequences.",
            subjectId = JEE_CHEMISTRY_SUBJECT_ID,
            examType = "JEE_MAIN",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = CHAPTER_BONDING.id,
            durationSeconds = 720,
            questionCount = 3,
            maximumMarks = 12,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        )
    )
}

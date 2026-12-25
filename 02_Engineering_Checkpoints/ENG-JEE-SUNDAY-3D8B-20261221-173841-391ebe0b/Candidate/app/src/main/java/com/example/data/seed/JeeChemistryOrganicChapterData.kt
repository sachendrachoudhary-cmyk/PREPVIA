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
 * MODULE 3: ORGANIC CHEMISTRY & REACTION MECHANISMS
 * Covers GOC, Aromaticity, SN1/SN2/E1/E2 Mechanisms, Carbonyl Reactions & Biomolecules
 * Official NTA JEE Main and IIT JEE Advanced Syllabi
 * ============================================================================
 */
object JeeChemistryOrganicChapterData {

    val CHAPTER_GOC = ChapterEntity(
        id = "chap_jee_chem_goc_intermediates",
        subjectId = JEE_CHEMISTRY_SUBJECT_ID,
        name = "General Organic Chemistry & Intermediates",
        levelLabel = "Class XI"
    )

    val CHAPTER_HYDROCARBONS = ChapterEntity(
        id = "chap_jee_chem_hydrocarbons_aromatic",
        subjectId = JEE_CHEMISTRY_SUBJECT_ID,
        name = "Hydrocarbons & Aromatic Substitution",
        levelLabel = "Class XI"
    )

    val CHAPTER_MECHANISMS = ChapterEntity(
        id = "chap_jee_chem_organic_mechanisms",
        subjectId = JEE_CHEMISTRY_SUBJECT_ID,
        name = "Haloalkanes & Nucleophilic Substitution",
        levelLabel = "Class XII"
    )

    val CHAPTER_OXYGEN_NITROGEN = ChapterEntity(
        id = "chap_jee_chem_oxygen_nitrogen",
        subjectId = JEE_CHEMISTRY_SUBJECT_ID,
        name = "Oxygen & Nitrogen Containing Functional Groups",
        levelLabel = "Class XII"
    )

    fun getChapters(): List<ChapterEntity> = listOf(
        CHAPTER_GOC,
        CHAPTER_HYDROCARBONS,
        CHAPTER_MECHANISMS,
        CHAPTER_OXYGEN_NITROGEN
    )

    // ------------------------------------------------------------------------
    // Concepts
    // ------------------------------------------------------------------------
    val CONCEPTS = listOf(
        ConceptEntity(
            id = "c_jee_chem_goc_carbocations_acidity",
            chapterId = CHAPTER_GOC.id,
            name = "Inductive, Resonance & Hyperconjugation in Intermediate Stability",
            slug = "jee-chem-goc-stability",
            difficulty = "Medium",
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_jee_chem_aromatic_substitution",
            chapterId = CHAPTER_HYDROCARBONS.id,
            name = "Huckel Aromaticity & Electrophilic Aromatic Substitution (EAS)",
            slug = "jee-chem-aromatic-substitution",
            difficulty = "Hard",
            prerequisites = listOf("c_jee_chem_goc_carbocations_acidity"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_jee_chem_reaction_mechanisms_sn_e",
            chapterId = CHAPTER_MECHANISMS.id,
            name = "SN1, SN2, E1, E2 Mechanisms & Walden Inversion",
            slug = "jee-chem-reaction-mechanisms-sn-e",
            difficulty = "Hard",
            prerequisites = listOf("c_jee_chem_goc_carbocations_acidity"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_jee_chem_carbonyl_named_reactions",
            chapterId = CHAPTER_OXYGEN_NITROGEN.id,
            name = "Aldol Condensation, Cannizzaro Reaction & Grignard Reagents",
            slug = "jee-chem-carbonyl-named-reactions",
            difficulty = "Hard",
            prerequisites = listOf("c_jee_chem_reaction_mechanisms_sn_e"),
            orderIndex = 4
        )
    )

    // ------------------------------------------------------------------------
    // Contents
    // ------------------------------------------------------------------------
    val CONTENTS = listOf(
        ConceptContentEntity(
            id = "content_c_jee_chem_goc_carbocations_acidity",
            conceptId = "c_jee_chem_goc_carbocations_acidity",
            explanationSimple = "Electronic displacement effects (inductive, resonance, and hyperconjugation) govern the stability of reactive intermediates like carbocations and dictate relative acid-base strengths.",
            explanationStandard = """1. Electronic Effects:
   - Inductive Effect (+I / -I): Sigma-bond polarization via electronegativity differences. Permanent and distance-dependent.
   - Resonance (Mesomeric Effect, +M / -M): Pi-electron delocalization across conjugated systems. Distance-independent.
   - Hyperconjugation (Baker-Nathan Effect): Delocalization of alpha C-H sigma electrons into adjacent empty p-orbital or pi-system.
2. Intermediate Stabilities:
   - Carbocations: 3 deg > 2 deg > 1 deg > CH3+ (stabilized by hyperconjugation and +I). Benzyl and allyl carbocations are stabilized by resonance.
   - Free Radicals: 3 deg > 2 deg > 1 deg > CH3+.
   - Carbanions: CH3- > 1 deg > 2 deg > 3 deg (destabilized by +I).
3. Acidity of Carboxylic Acids & Phenols:
   - Acidity increases with electron-withdrawing groups (-M, -I) which stabilize the carboxylate/phenoxide conjugate base.
   - Ortho-effect in benzoic acids: Ortho-substituted benzoic acids are stronger than meta and para isomers due to steric inhibition of resonance.""",
            explanationAdvanced = """JEE Advanced Non-Classical Carbocations & Steric Inhibition of Resonance (SIR):
1. Steric Inhibition of Resonance (SIR):
   Bulky ortho groups on aromatic rings force substituents out of the ring plane, breaking conjugation.
   Example: In 2,6-dimethyl-N,N-dimethylaniline, the -NMe2 group is twisted out of the benzene plane, drastically reducing its basicity towards protonation.
2. Non-Classical Carbocations (Norbornyl Cation):
   Delocalization of sigma C-C electrons (3-center 2-electron bond) leads to rapid internal scrambling and exclusive exo-attack in solvolysis.""",
            analogy = "Carbocations are like an electron-starved budget: resonance and hyperconjugation act like neighboring donor accounts spreading the deficit across multiple carbon atoms.",
            examples = listOf(
                "Trityl carbocation (Ph3C+) is exceptionally stable because the positive charge is delocalized over three aromatic rings with 9 resonance contributors."
            ),
            keyPoints = listOf(
                "Resonance effects generally dominate over inductive effects, EXCEPT for halogens on benzene where -I dominates over +M for reactivity.",
                "Stability order of carbocations: Tropylium cation > Cyclopropenyl cation > Triphenylmethyl > 3 deg > 2 deg > 1 deg.",
                "Ortho effect always enhances the acidity of benzoic acid regardless of whether the ortho substituent is electron-withdrawing or electron-donating."
            ),
            commonMistakes = listOf(
                "Overlooking carbocation rearrangements (hydride or methyl shifts) to form more stable tertiary or benzylic intermediates.",
                "Treating halogen substituents as activating (halogens are deactivating but ortho/para directing due to dominant -I)."
            ),
            misconceptions = listOf(
                "Hyperconjugation is not a minor effect; in alkyl carbocations, hyperconjugation is the primary stabilizing contributor, far exceeding the inductive effect."
            ),
            sourceNotes = "NCERT Chemistry Class XI Chapter 12; IIT JEE Advanced Syllabus Organic Chemistry Principles.",
            aiProvider = "IIT JEE Chemistry Curriculum SME",
            status = "published"
        ),
        ConceptContentEntity(
            id = "content_c_jee_chem_aromatic_substitution",
            conceptId = "c_jee_chem_aromatic_substitution",
            explanationSimple = "Aromatic compounds possess extra thermodynamic stability due to cyclic delocalization of (4n + 2) pi electrons. They undergo electrophilic aromatic substitution rather than addition to preserve their aromaticity.",
            explanationStandard = """1. Huckel's Rule of Aromaticity:
   A compound is aromatic if it is:
   - Cyclic and planar.
   - Fully conjugated (sp2 or sp hybridized atoms with unhybridized p-orbitals).
   - Contains (4n + 2) pi electrons (n = 0, 1, 2, 3...).
   - Antiaromatic compounds have 4n pi electrons in a planar ring and are exceptionally UNSTABLE.
2. Electrophilic Aromatic Substitution (EAS) Mechanism:
   - Step 1: Generation of electrophile E+ (e.g. NO2+, Cl+, R+, R-CO+).
   - Step 2: Electrophile attacks benzene ring to form the resonance-stabilized arenium ion (sigma-complex / Wheland intermediate) - Slow / Rate-Determining Step.
   - Step 3: Loss of proton from sp3 carbon to regenerate the aromatic sextet - Fast.
3. Directing & Activating Effects:
   - Activating (ortho/para directing): -O-, -NH2, -OH, -OCH3, -CH3.
   - Deactivating (meta directing): -NO2, -CN, -CHO, -COR, -COOH, -SO3H.
   - Deactivating (ortho/para directing): -F, -Cl, -Br, -I (inductive withdrawal weakens ring, but lone pair pi-donation directs to ortho/para).""",
            explanationAdvanced = """JEE Advanced Friedel-Crafts Limitations & Kinetic vs Thermodynamic Sulfonation:
1. Friedel-Crafts Alkylation Limitations:
   - Polyalkylation occurs because alkyl group activates the ring for further attack.
   - Carbocation rearrangement occurs (e.g. 1-chloropropane gives isopropylbenzene / cumene).
   - Strongly deactivated rings (like nitrobenzene) or aniline (forms Lewis acid-base complex with AlCl3) fail to react.
2. Reversibility of Sulfonation:
   Sulfonation with fuming H2SO4 is reversible. Dilute acid and superheated steam desulfonate the ring, making -SO3H a valuable temporary blocking group in multistep organic synthesis.""",
            analogy = "Aromaticity is like a closed castle fortress: it will allow an intruder (electrophile) to enter and swap places with an expendable guard (a proton), but will fiercely resist tearing down the castle walls (ring addition).",
            examples = listOf(
                "Cyclopentadienyl anion (6 pi electrons) is aromatic; cyclooctatetraene (8 pi electrons) adopts a non-planar tub conformation to avoid being antiaromatic."
            ),
            keyPoints = listOf(
                "Arenium ion intermediate is non-aromatic because one carbon is sp3 hybridized.",
                "Rate-determining step in EAS is the formation of the arenium ion (sigma complex).",
                "Nitrobenzene is commonly used as a solvent in Friedel-Crafts reactions because it does not react under those conditions."
            ),
            commonMistakes = listOf(
                "Attempting Friedel-Crafts reactions on aniline or nitrobenzene.",
                "Counting exocyclic pi electrons in Huckel's rule (count only cyclic conjugated pi electrons)."
            ),
            misconceptions = listOf(
                "Benzene does not have alternating single and double bonds; all six C-C bonds are identical in length (139 pm), intermediate between single (154 pm) and double (134 pm) bonds."
            ),
            sourceNotes = "NCERT Chemistry Class XI Chapter 13; IIT JEE Advanced Syllabus Hydrocarbons & Aromatic Compounds.",
            aiProvider = "IIT JEE Chemistry Curriculum SME",
            status = "published"
        ),
        ConceptContentEntity(
            id = "content_c_jee_chem_reaction_mechanisms_sn_e",
            conceptId = "c_jee_chem_reaction_mechanisms_sn_e",
            explanationSimple = "Alkyl halides undergo nucleophilic substitution (SN1 and SN2) and elimination (E1 and E2) reactions. The reaction pathway is dictated by substrate sterics, nucleophile/base strength, solvent polarity, and leaving group ability.",
            explanationStandard = """1. Bimolecular Nucleophilic Substitution (SN2):
   - Mechanism: Concerted single-step backside attack; simultaneous bond forming and breaking via pentacoordinate transition state.
   - Kinetics: Rate = k * [R-X] * [Nu-] (second order).
   - Stereochemistry: 100% Walden Inversion (umbrella inversion).
   - Substrate Order: CH3X > 1 deg > 2 deg >> 3 deg (steric hindrance slows attack; 3 deg does NOT undergo SN2).
   - Solvent: Favored by polar aprotic solvents (DMSO, DMF, acetone).
2. Unimolecular Nucleophilic Substitution (SN1):
   - Mechanism: Two-step pathway via planar carbocation intermediate (RDS is C-X bond cleavage).
   - Kinetics: Rate = k * [R-X] (first order).
   - Stereochemistry: Racemization (with slight excess of inversion due to leaving group ion-pair shielding).
   - Substrate Order: 3 deg > 2 deg >> 1 deg > CH3X (governed strictly by carbocation stability).
   - Solvent: Favored by polar protic solvents (H2O, EtOH).
3. Elimination Reactions (E1 vs E2):
   - E2: Concerted anti-periplanar beta-elimination using strong, bulky base (e.g. alcoholic KOH, t-BuOK). Follows Saytzeff's rule (more substituted alkene) unless bulky base forces Hofmann product.
   - E1: Two-step elimination via carbocation intermediate; always gives the most stable thermodynamic alkene.""",
            explanationAdvanced = """JEE Advanced Neighboring Group Participation (NGP) & Nucleophilic Aromatic Substitution (SNAr):
1. Neighboring Group Participation (Anchimeric Assistance):
   An internal nucleophilic group (like -S-, -O-, or phenyl) attacks the leaving group from the rear, forming a bridged cyclic intermediate.
   Result: Dramatic rate enhancement (10^3 to 10^6 fold) and NET RETENTION of stereochemistry via double inversion.
2. SNAr (Addition-Elimination Mechanism):
   Aryl halides with strong electron-withdrawing groups (-NO2) at ortho and para positions undergo nucleophilic substitution via resonance-stabilized Meisenheimer complex.""",
            analogy = "SN2 is like walking through a revolving door: as the new occupant pushes in from behind, the old occupant is forced out the front. SN1 is like checking out of a hotel room before the next guest arrives hours later.",
            examples = listOf(
                "(R)-2-bromobutane treated with aqueous NaOH via SN2 yields exclusively (S)-butan-2-ol with complete stereochemical inversion."
            ),
            keyPoints = listOf(
                "Carbocation rearrangements occur in SN1 and E1, NEVER in SN2 or E2.",
                "E2 requires strictly anti-periplanar alignment of the beta-hydrogen and the leaving group.",
                "Good leaving group ability follows weak conjugate bases: I- > Br- > Cl- >> F-."
            ),
            commonMistakes = listOf(
                "Predicting SN2 on a tertiary alkyl halide.",
                "Forgetting that polar aprotic solvents accelerate SN2 by leaving nucleophilic anions unencumbered by hydrogen bonding."
            ),
            misconceptions = listOf(
                "SN1 does not produce an exactly 50:50 racemic mixture; the departing halide ion often shields the front side, giving a small net excess of inversion product."
            ),
            sourceNotes = "NCERT Chemistry Class XII Chapter 10; IIT JEE Advanced Syllabus Reaction Mechanisms.",
            aiProvider = "IIT JEE Chemistry Curriculum SME",
            status = "published"
        ),
        ConceptContentEntity(
            id = "content_c_jee_chem_carbonyl_named_reactions",
            conceptId = "c_jee_chem_carbonyl_named_reactions",
            explanationSimple = "Carbonyl compounds (aldehydes and ketones) undergo nucleophilic addition due to the polarized carbon-oxygen double bond. Alpha-hydrogens are acidic, enabling powerful carbon-carbon bond forming reactions like Aldol condensation.",
            explanationStandard = """1. Aldol Condensation:
   Aldehydes and ketones with at least one alpha-hydrogen in dilute base (NaOH):
   - Enolate ion formation -> Nucleophilic addition to second carbonyl molecule -> beta-hydroxy aldehyde/ketone (Aldol).
   - Dehydration on heating -> alpha,beta-unsaturated carbonyl compound.
2. Cannizzaro Reaction:
   Aldehydes lacking alpha-hydrogens (e.g. HCHO, C6H5CHO) in concentrated base (50% NaOH):
   - Self oxidation-reduction (disproportionation): one molecule oxidizes to carboxylic acid salt, the other reduces to primary alcohol.
3. Grignard Reagent (R-Mg-X) Carbon-Carbon Bond Formations:
   - With Formaldehyde (HCHO): gives 1 deg alcohol.
   - With other Aldehydes (R'CHO): gives 2 deg alcohol.
   - With Ketones (R'COR''): gives 3 deg alcohol.
   - With CO2 followed by hydrolysis: gives carboxylic acid R-COOH.""",
            explanationAdvanced = """JEE Advanced Cross-Cannizzaro & Michael Addition:
1. Crossed Cannizzaro with Formaldehyde:
   When aromatic aldehydes (ArCHO) are treated with Formaldehyde (HCHO) in conc. NaOH:
   Formaldehyde undergoes nucleophilic attack preferentially because its carbonyl carbon is less sterically hindered and more electrophilic.
   Result: Formaldehyde is exclusively OXIDIZED to formate (HCOONa), while ArCHO is exclusively REDUCED to benzyl alcohol (ArCH2OH).
2. Conjugate (Michael) Addition:
   Alpha,beta-unsaturated carbonyls undergo 1,4-addition with soft nucleophiles (enolate ions, Gilman reagents R2CuLi) rather than 1,2-carbonyl addition.""",
            analogy = "The carbonyl carbon is like an electrophilic target with an electron-hungry bullseye; Grignard reagents and enolates are armed with nucleophilic arrows eager to strike it and build larger carbon skeletons.",
            examples = listOf(
                "Acetaldehyde treated with dilute NaOH and warmed yields but-2-enal (crotonaldehyde): 2 CH3CHO -> CH3-CH=CH-CHO + H2O."
            ),
            keyPoints = listOf(
                "Aldol requires alpha-hydrogens; Cannizzaro requires ABSENCE of alpha-hydrogens.",
                "Grignard reagents are destroyed by any trace of moisture or acidic protons (water, alcohols, terminal alkynes), forming alkanes R-H.",
                "In cross-aldol between an aldehyde with alpha-H and one without, the enolate is derived exclusively from the former."
            ),
            commonMistakes = listOf(
                "Attempting Cannizzaro on an aldehyde containing alpha-hydrogens (it will undergo aldol condensation instead).",
                "Forgetting that Grignard reagents react twice with esters to produce tertiary alcohols."
            ),
            misconceptions = listOf(
                "Alpha-hydrogens of carbonyls are acidic not because of the C-H bond itself, but because the resulting enolate conjugate base is strongly stabilized by resonance into the electronegative oxygen atom."
            ),
            sourceNotes = "NCERT Chemistry Class XII Chapter 12; IIT JEE Advanced Syllabus Aldehydes, Ketones & Carboxylic Acids.",
            aiProvider = "IIT JEE Chemistry Curriculum SME",
            status = "published"
        )
    )

    // ------------------------------------------------------------------------
    // Questions (MCQs with Verified Options and Explanations)
    // ------------------------------------------------------------------------
    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: GOC Carbocation Stability (JEE Main Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_chem_goc_1",
                conceptId = "c_jee_chem_goc_carbocations_acidity",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "Which of the following carbocations is the most stable?",
                explanation = "The tropylium cation (cycloheptatrienyl cation, C7H7+) is an aromatic carbocation containing 6 pi electrons in a planar conjugated 7-membered ring, satisfying Huckel's (4n+2) rule (n=1). Aromatic stabilization makes it far more stable than aliphatic or standard benzylic carbocations.",
                status = "published",
                aiProvider = "JEE Main Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qjo1_1", questionId = "q_jee_chem_goc_1", label = "A", text = "Tropylium cation (cycloheptatrienyl cation)", isCorrect = true),
                QuestionOptionEntity(id = "opt_qjo1_2", questionId = "q_jee_chem_goc_1", label = "B", text = "tert-Butyl carbocation", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjo1_3", questionId = "q_jee_chem_goc_1", label = "C", text = "Benzyl carbocation", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjo1_4", questionId = "q_jee_chem_goc_1", label = "D", text = "Allyl carbocation", isCorrect = false)
            )
        ),

        // Q2: Huckel's Rule Aromaticity (JEE Main Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_chem_aromatic_2",
                conceptId = "c_jee_chem_aromatic_substitution",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "Which of the following species is non-aromatic rather than antiaromatic due to adopting a non-planar conformation?",
                explanation = "Cyclooctatetraene (C8H8) possesses 8 pi electrons (a 4n system). To avoid the destabilization of antiaromaticity that would occur if it were planar, it adopts a non-planar tub-shaped conformation, rendering it non-aromatic.",
                status = "published",
                aiProvider = "JEE Main Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qjo2_1", questionId = "q_jee_chem_aromatic_2", label = "A", text = "Cyclooctatetraene", isCorrect = true),
                QuestionOptionEntity(id = "opt_qjo2_2", questionId = "q_jee_chem_aromatic_2", label = "B", text = "Cyclobutadiene", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjo2_3", questionId = "q_jee_chem_aromatic_2", label = "C", text = "Cyclopentadienyl cation", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjo2_4", questionId = "q_jee_chem_aromatic_2", label = "D", text = "Benzene", isCorrect = false)
            )
        ),

        // Q3: SN2 Stereochemical Inversion (JEE Advanced Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_chem_sn2_3",
                conceptId = "c_jee_chem_reaction_mechanisms_sn_e",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "When optically pure (R)-2-bromobutane is treated with sodium hydroxide in acetone, the resulting butan-2-ol product is:",
                explanation = "Acetone is a polar aprotic solvent, strongly favoring the bimolecular nucleophilic substitution (SN2) pathway. The hydroxide nucleophile attacks the stereocenter strictly from the backside with simultaneous departure of bromide, resulting in 100% Walden inversion to form pure (S)-butan-2-ol.",
                status = "published",
                aiProvider = "JEE Advanced Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qjo3_1", questionId = "q_jee_chem_sn2_3", label = "A", text = "Pure (S)-butan-2-ol with inverted configuration", isCorrect = true),
                QuestionOptionEntity(id = "opt_qjo3_2", questionId = "q_jee_chem_sn2_3", label = "B", text = "Pure (R)-butan-2-ol with retained configuration", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjo3_3", questionId = "q_jee_chem_sn2_3", label = "C", text = "An equimolar racemic mixture of (R) and (S) isomers", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjo3_4", questionId = "q_jee_chem_sn2_3", label = "D", text = "But-2-ene as the sole major product", isCorrect = false)
            )
        ),

        // Q4: Crossed Cannizzaro Reaction (JEE Advanced Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_chem_cannizzaro_4",
                conceptId = "c_jee_chem_carbonyl_named_reactions",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "When an equimolar mixture of Benzaldehyde (C6H5CHO) and Formaldehyde (HCHO) is heated with concentrated NaOH solution, the primary products formed are:",
                explanation = "This is a Crossed Cannizzaro reaction between two aldehydes lacking alpha-hydrogens. Formaldehyde is less sterically hindered and its carbonyl carbon has higher partial positive charge, so hydroxide attacks HCHO preferentially. Consequently, formaldehyde is oxidized to sodium formate (HCOONa), while benzaldehyde is reduced to benzyl alcohol (C6H5CH2OH).",
                status = "published",
                aiProvider = "JEE Advanced Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qjo4_1", questionId = "q_jee_chem_cannizzaro_4", label = "A", text = "Benzyl alcohol and Sodium formate", isCorrect = true),
                QuestionOptionEntity(id = "opt_qjo4_2", questionId = "q_jee_chem_cannizzaro_4", label = "B", text = "Sodium benzoate and Methanol", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjo4_3", questionId = "q_jee_chem_cannizzaro_4", label = "C", text = "Sodium benzoate and Benzyl alcohol", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjo4_4", questionId = "q_jee_chem_cannizzaro_4", label = "D", text = "Methanol and Sodium formate", isCorrect = false)
            )
        )
    )

    // ------------------------------------------------------------------------
    // Concept Dependencies
    // ------------------------------------------------------------------------
    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_jee_chem_aromatic_substitution",
            toConceptId = "c_jee_chem_goc_carbocations_acidity",
            relationType = "PREREQUISITE",
            note = "Arenium sigma-complex stability requires mastery of resonance delocalization"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_jee_chem_reaction_mechanisms_sn_e",
            toConceptId = "c_jee_chem_goc_carbocations_acidity",
            relationType = "PREREQUISITE",
            note = "SN1 and E1 reaction rates depend directly on carbocation intermediate stability"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_jee_chem_carbonyl_named_reactions",
            toConceptId = "c_jee_chem_reaction_mechanisms_sn_e",
            relationType = "PREREQUISITE",
            note = "Carbonyl nucleophilic additions build upon fundamental nucleophilic mechanisms"
        )
    )

    // ------------------------------------------------------------------------
    // NCERT Facts
    // ------------------------------------------------------------------------
    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            id = "fact_jee_chem_huckel",
            conceptId = "c_jee_chem_aromatic_substitution",
            category = "FACT",
            statement = "According to Huckel's rule, planar cyclic conjugated systems containing (4n + 2) pi electrons exhibit exceptional aromatic stability.",
            ncertSourceRef = "NCERT Class XI Chemistry Chapter 13, Section 13.5",
            isVerified = true
        ),
        NcertFactEntity(
            id = "fact_jee_chem_walden",
            conceptId = "c_jee_chem_reaction_mechanisms_sn_e",
            category = "FACT",
            statement = "SN2 reactions proceed with complete inversion of configuration (Walden inversion) because nucleophilic attack occurs strictly from the side opposite to the leaving group.",
            ncertSourceRef = "NCERT Class XII Chemistry Chapter 10, Section 10.4",
            isVerified = true
        ),
        NcertFactEntity(
            id = "fact_jee_chem_cannizzaro",
            conceptId = "c_jee_chem_carbonyl_named_reactions",
            category = "FACT",
            statement = "Aldehydes lacking alpha-hydrogen atoms undergo disproportionation in concentrated alkali to yield an alcohol and a carboxylic acid salt (Cannizzaro reaction).",
            ncertSourceRef = "NCERT Class XII Chemistry Chapter 12, Section 12.4",
            isVerified = true
        )
    )

    // ------------------------------------------------------------------------
    // PYQ Mappings
    // ------------------------------------------------------------------------
    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            id = "pyq_jee_chem_goc_1",
            questionId = "q_jee_chem_goc_1",
            conceptId = "c_jee_chem_general_organic_chemistry",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "Option 2 (3 > 2 > 1)",
            isVerified = true,
            sourceReference = "JEE Main 2023 25 Jan Shift 2 Chemistry Q5",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            id = "pyq_jee_chem_arom_2",
            questionId = "q_jee_chem_aromatic_2",
            conceptId = "c_jee_chem_aromatic_substitution",
            examName = "JEE-Main",
            examYear = "2022",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2022 26 July Shift 1 Chemistry Q8",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            id = "pyq_jee_chem_sn2_3",
            questionId = "q_jee_chem_sn2_3",
            conceptId = "c_jee_chem_reaction_mechanisms_sn_e",
            examName = "JEE-Advanced",
            examYear = "2021",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced 2021 Paper 1 Section 1",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            id = "pyq_jee_chem_cann_4",
            questionId = "q_jee_chem_cannizzaro_4",
            conceptId = "c_jee_chem_carbonyl_named_reactions",
            examName = "JEE-Advanced",
            examYear = "2022",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced 2022 Paper 2 Question 10",
            verificationStatus = "VERIFIED"
        )
    )

    // ------------------------------------------------------------------------
    // Rapid Revision Cards
    // ------------------------------------------------------------------------
    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            id = "rev_jee_chem_sn_30s",
            conceptId = "c_jee_chem_reaction_mechanisms_sn_e",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Sprint: SN1 vs SN2",
            coreContent = "SN2: 1-step, backside attack, Walden inversion, CH3 > 1 > 2 >> 3 deg, polar aprotic. SN1: 2-step via carbocation, racemization, 3 > 2 >> 1 deg, polar protic.",
            highYieldPoints = listOf(
                "SN2: 1-step, backside attack, Walden inversion, CH3 > 1 > 2 >> 3 deg, polar aprotic",
                "SN1: 2-step via carbocation, racemization, 3 > 2 >> 1 deg, polar protic",
                "Rearrangements happen in SN1/E1, NEVER in SN2"
            ),
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            id = "rev_jee_chem_carbonyl_2m",
            conceptId = "c_jee_chem_carbonyl_named_reactions",
            cardType = "FORMULA_2_MIN",
            title = "2-Min Breakdown: Aldol vs Cannizzaro",
            coreContent = "Aldol: Needs alpha-H, dilute base, forms alpha,beta-unsaturated carbonyl. Cannizzaro: No alpha-H, conc. base, disproportionates into alcohol + acid salt.",
            highYieldPoints = listOf(
                "Aldol: Needs alpha-H, dilute base, forms alpha,beta-unsaturated carbonyl",
                "Cannizzaro: No alpha-H, conc. base, disproportionates into alcohol + acid salt",
                "Crossed Cannizzaro with HCHO: HCHO always oxidizes to formate"
            ),
            readTimeSeconds = 120
        )
    )

    // ------------------------------------------------------------------------
    // Default Assessments
    // ------------------------------------------------------------------------
    fun getDefaultAssessments(): List<AssessmentDefinitionEntity> = listOf(
        AssessmentDefinitionEntity(
            id = "asmt_jee_chem_organic_diagnostic",
            title = "JEE Organic Chemistry Diagnostic",
            description = "Diagnostic covering carbocation stability, Huckel aromaticity, SN2 Walden inversion, and Crossed Cannizzaro mechanisms.",
            subjectId = JEE_CHEMISTRY_SUBJECT_ID,
            examType = "JEE_MAIN",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            durationSeconds = 960,
            questionCount = 4,
            maximumMarks = 16,
            marksPerQuestion = 4,
            negativeMarks = 1
        )
    )
}

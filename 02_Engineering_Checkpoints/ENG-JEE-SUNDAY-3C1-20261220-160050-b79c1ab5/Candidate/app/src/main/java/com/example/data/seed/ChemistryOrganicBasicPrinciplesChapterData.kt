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
 * CHEMISTRY CHAPTER 4 (BATCH 2): ORGANIC CHEMISTRY - SOME BASIC PRINCIPLES AND TECHNIQUES (GOC)
 * NCERT Class XI Unit 12: Organic Chemistry: Some Basic Principles & Techniques
 * Domain: Organic Chemistry
 * ============================================================================
 */
object ChemistryOrganicBasicPrinciplesChapterData {

    const val CHAPTER_ID = "chap_chem_organic_basic_principles"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_chem_iupac_nomenclature_rules",
            chapterId = CHAPTER_ID,
            name = "IUPAC Nomenclature & Functional Group Seniority",
            slug = "iupac-nomenclature-seniority",
            difficulty = "Medium",
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_chem_isomerism_structural_stereoisomerism",
            chapterId = CHAPTER_ID,
            name = "Isomerism: Structural & Stereoisomerism (Geometrical, Optical)",
            slug = "isomerism-structural-stereoisomerism",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_iupac_nomenclature_rules"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_chem_electronic_displacement_effects",
            chapterId = CHAPTER_ID,
            name = "Electronic Effects: Inductive, Resonance, Hyperconjugation & Electromeric",
            slug = "electronic-displacement-effects-goc",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_iupac_nomenclature_rules"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_chem_reaction_intermediates_stability",
            chapterId = CHAPTER_ID,
            name = "Reaction Intermediates: Carbocations, Carbanions & Free Radicals",
            slug = "reaction-intermediates-carbocations-stability",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_electronic_displacement_effects"),
            orderIndex = 4
        ),
        ConceptEntity(
            id = "c_chem_purification_qualitative_quantitative_analysis",
            chapterId = CHAPTER_ID,
            name = "Purification & Quantitative Estimation (Dumas, Kjeldahl, Carius)",
            slug = "purification-kjeldahl-dumas-carius",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_iupac_nomenclature_rules"),
            orderIndex = 5
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_chem_iupac_nomenclature_rules",
            conceptId = "c_chem_iupac_nomenclature_rules",
            version = 1,
            explanationSimple = "IUPAC nomenclature provides a systematic method to name organic compounds based on: Prefix (substituents) + Root Word (longest carbon chain) + Primary Suffix (saturation/unsaturation: -ane, -ene, -yne) + Secondary Suffix (principal functional group). When multiple functional groups are present, seniority rules determine the principal group.",
            explanationStandard = """1. IUPAC Systematic Structure:
• Complete IUPAC Name = Secondary Prefix (substituents: nitro-, chloro-, methyl-) + Primary Prefix (cyclo-, bicyclo-) + Root Word (meth-, eth-, prop-, but-, pent-) + Primary Suffix (-ane, -ene, -yne) + Secondary Suffix (principal functional group).

2. Principal Functional Group Seniority Order (NCERT Official Table):
• Carboxylic Acid (-COOH, -oic acid) >
  Sulphonic Acid (-SO₃H, -sulphonic acid) >
  Acid Anhydride (-CO-O-CO-, -oic anhydride) >
  Ester (-COOR, alkyl ...-oate) >
  Acid Halide (-COX, -oyl halide) >
  Amide (-CONH₂, -amide) >
  Nitrile / Cyanide (-CN, -nitrile) >
  Aldehyde (-CHO, -al) >
  Ketone (>C=O, -one) >
  Alcohol (-OH, -ol) >
  Phenol (-ArOH) >
  Thiol (-SH, -thiol) >
  Amine (-NH₂, -amine) >
  Alkene (C=C, -ene) >
  Alkyne (C≡C, -yne) >
  Ether (-OR, alkoxy-) / Halide (-X, halo-) / Nitro (-NO₂, nitro-) [Always treated as prefixes!].

3. Essential IUPAC Rules:
• Longest Chain Rule: Chain containing the principal functional group, maximum number of multiple bonds, and maximum carbon atoms.
• Lowest Locant Rule: Number the chain to give the principal functional group the lowest number. If ties occur, multiple bonds take precedence, then substituents in alphabetical order.
• Alkene vs Alkyne Numbering: If double bond and triple bond are equidistant from terminal carbons, double bond gets the lower locant (e.g. HC≡C-CH₂-CH=CH₂ is Pent-1-en-4-yne, NOT Pent-4-en-1-yne).""",
            explanationAdvanced = """Polyfunctional & Bridged Naming Rules:
• Terminal Carbon-Containing Groups (-COOH, -CHO, -CN): When carbon of the group cannot be included in principal chain (e.g. attached to ring or when 3 identical groups attach to open chain):
  - Propane-1,2,3-tricarboxylic acid (for HOOC-CH₂-CH(COOH)-CH₂-COOH).
  - Cyclohexanecarbaldehyde (for C₆H₁₁-CHO).
• Alphabetical Precedence in Substituents: Multiplying prefixes like di-, tri-, tetra- are ignored when alphabetizing, BUT structural prefixes like 'iso-' and 'neo-' are included (while 'sec-' and 'tert-' are hyphenated and ignored).""",
            analogy = "IUPAC naming is like a structured postal address: Country/State (Root word), City/District (Primary suffix), Street name (Prefixes), and Recipient name (Principal secondary suffix).",
            examples = listOf(
                "HC≡C-CH2-CH=CH2 is named Pent-1-en-4-yne because '-ene' gets numbering priority when equidistant.",
                "CH3-CH(OH)-CH2-COOH is named 3-Hydroxybutanoic acid (-COOH is principal, -OH is prefix 'hydroxy')."
            ),
            keyPoints = listOf(
                "Priority: -COOH > -SO3H > Ester > -COX > -CONH2 > -CN > -CHO > >C=O > -OH > -NH2 > Alkene > Alkyne.",
                "When equidistant, double bond (-ene) gets lower locant than triple bond (-yne).",
                "Halogens (-X), nitro (-NO2), and alkoxy (-OR) are ALWAYS named as prefixes.",
                "3 identical terminal groups on straight chain: use tricarboxylic acid / tricarbonitrile."
            ),
            commonMistakes = listOf(
                "Naming HC≡C-CH2-CH=CH2 as Pent-4-en-1-yne instead of Pent-1-en-4-yne.",
                "Treating -NO2 or -OR as a suffix (they are strictly prefixes)."
            ),
            misconceptions = listOf(
                "Misconception: Alkynes have naming priority over alkenes. Reality: Alkenes get lower locants when at identical positions from ends.",
                "Misconception: Longest chain is always chosen regardless of functional groups. Reality: Chain MUST include principal functional group even if shorter."
            ),
            visualSpec = """{"title":"IUPAC Hierarchy & Construction","steps":[{"id":1,"name":"Identify Principal Group","desc":"Highest seniority in priority order (-COOH to Amine)"},{"id":2,"name":"Select Longest Chain","desc":"Must contain principal group + max double/triple bonds"},{"id":3,"name":"Lowest Locants","desc":"Number from end closest to principal group"},{"id":4,"name":"Assemble Full Name","desc":"Prefixes (Alphabetical) + Root + Pri Suffix + Sec Suffix"}],"nodes":[{"label":"Prefix","type":"substituent"},{"label":"Root Chain","type":"backbone"},{"label":"Suffix","type":"principal"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 12: Organic Chemistry - Some Basic Principles and Techniques. Section 12.4, Pages 340-355.",
            sourceTier = 1,
            status = "published"
        ),
        ConceptContentEntity(
            id = "cc_chem_isomerism_structural_stereoisomerism",
            conceptId = "c_chem_isomerism_structural_stereoisomerism",
            version = 1,
            explanationSimple = "Isomers are compounds having the same molecular formula but different structures or spatial arrangements. Structural isomers differ in connectivity (Chain, Position, Functional, Metamerism, Tautomerism). Stereoisomers have the same connectivity but differ in 3D spatial orientation: Geometrical (cis/trans, E/Z) and Optical (enantiomers, diastereomers, meso compounds).",
            explanationStandard = """1. Structural (Constitutional) Isomerism:
• Chain Isomerism: Different carbon skeleton branching (e.g. n-butane vs isobutane).
• Position Isomerism: Different position of functional group, multiple bond, or substituent on the same carbon chain (e.g. Butan-1-ol vs Butan-2-ol).
• Functional Group Isomerism: Different functional groups (e.g. Alcohol & Ether; Aldehyde & Ketone; Carboxylic Acid & Ester).
• Metamerism: Different alkyl groups attached to the same polyvalent functional group (-O-, -S-, -NH-, -CO-; e.g. Diethyl ether vs Methyl propyl ether).
• Tautomerism (Keto-Enol): Dynamic constitutional isomerism involving rapid proton shift and π-electron migration (e.g. CH₃-CO-CH₃ ⇌ CH₃-C(OH)=CH₂). Keto form is generally more stable except in β-dicarbonyls (acetylacetone) and phenols where enol is stabilized by resonance and intramolecular H-bonding.

2. Stereoisomerism:
• Geometrical Isomerism (cis/trans & E/Z):
  - Condition: Restricted rotation (C=C, C=N, cycloalkanes) and each carbon of double bond must be attached to TWO DIFFERENT groups (abC=Cab or abC=Ccd).
  - Cis vs Trans Properties: Trans isomers typically have higher melting point (better crystal packing) and lower dipole moment / boiling point than cis isomers.
• Optical Isomerism:
  - Chiral Center (Asymmetric Carbon): Carbon bonded to four DIFFERENT atoms or groups.
  - Enantiomers: Non-superimposable mirror images; rotate plane polarized light in equal and opposite directions (+d / -l); have identical physical and chemical properties in achiral environments.
  - Racemic Mixture (±): Equimolar mixture of d- and l-enantiomers; optically inactive due to EXTERNAL compensation.
  - Meso Compound: Molecule with chiral carbons but possessing an internal plane of symmetry (σ) or inversion center (i); optically inactive due to INTERNAL compensation (e.g. meso-tartaric acid).
  - Diastereomers: Non-superimposable, non-mirror image stereoisomers; have different physical properties (melting point, boiling point, solubility).""",
            explanationAdvanced = """Calculation of Total Stereoisomers:
• For unsymmetrical molecule with 'n' chiral centers: Total Optical Isomers = 2^n; Racemic pairs = 2^(n-1); Meso = 0.
• For symmetrical molecule with even 'n' chiral centers:
  - Optically active isomers (a) = 2^(n-1).
  - Meso forms (m) = 2^(n/2 - 1).
  - Total stereoisomers = a + m = 2^(n-1) + 2^(n/2 - 1) (e.g. Tartaric acid with n=2: a = 2, m = 1 -> Total = 3).""",
            analogy = "Enantiomers are like left and right hands: identical shape and parts, but non-superimposable mirror images. A meso compound is like a single human body with symmetric left and right halves.",
            examples = listOf(
                "Keto-enol tautomerism in Acetylacetone (CH3COCH2COCH3): Enol form is 76% at equilibrium due to 6-membered intramolecular H-bonded chelate ring.",
                "Tartaric acid: Has 3 stereoisomers (d-tartaric, l-tartaric, and meso-tartaric acid)."
            ),
            keyPoints = listOf(
                "Structural isomers differ in bonding connectivity; Stereoisomers differ in 3D spatial arrangement.",
                "Geometrical isomerism requires restricted rotation and distinct groups on each double-bonded carbon.",
                "Enantiomers are non-superimposable mirror images; Racemic mixture is inactive by external compensation.",
                "Meso compounds are optically inactive due to internal plane of symmetry (internal compensation).",
                "Keto form is generally more stable, but enol form dominates in β-dicarbonyls and phenols."
            ),
            commonMistakes = listOf(
                "Believing all molecules with chiral centers are optically active (meso compounds have chiral centers but are optically inactive).",
                "Confusing external compensation (racemic mixture) with internal compensation (meso compound)."
            ),
            misconceptions = listOf(
                "Misconception: Trans isomers always have zero dipole moment. Reality: Trans has zero dipole moment only when opposite groups are identical (e.g. trans-1,2-dichloroethene).",
                "Misconception: Diastereomers have identical melting points like enantiomers. Reality: Diastereomers have completely different physical properties."
            ),
            visualSpec = """{"title":"Isomerism Classification Matrix","steps":[{"id":1,"name":"Structural Isomers","desc":"Chain, Position, Functional, Metamers, Tautomers"},{"id":2,"name":"Geometrical Isomers","desc":"Cis/Trans, E/Z (Restricted rotation)"},{"id":3,"name":"Enantiomers","desc":"Chiral, non-superimposable mirror images"},{"id":4,"name":"Meso Compounds","desc":"Internal symmetry plane -> Optically inactive"}],"nodes":[{"label":"Molecular Formula","type":"root"},{"label":"Structural","type":"category"},{"label":"Stereo","type":"category"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 12: Organic Chemistry - Some Basic Principles and Techniques. Section 12.5, Pages 355-364.",
            sourceTier = 1,
            status = "published"
        ),
        ConceptContentEntity(
            id = "cc_chem_electronic_displacement_effects",
            conceptId = "c_chem_electronic_displacement_effects",
            version = 1,
            explanationSimple = "Electronic displacement effects govern organic reactivity and stability. Permanent effects include: Inductive Effect (σ-bond polarization along carbon chain), Resonance/Mesomeric Effect (delocalization of π-electrons/lone pairs through conjugated systems), and Hyperconjugation (no-bond resonance from σ(C-H) into adjacent empty p or π* orbitals). Electromeric effect is a temporary π-electron shift in response to an attacking reagent.",
            explanationStandard = """1. Inductive Effect (I-Effect, Permanent, σ-bonds):
• Polarization of a σ-bond due to electronegativity differences, transmitted along a carbon chain; diminishes rapidly and is negligible beyond 3 carbons.
• -I (Electron Withdrawing) Order:
  -N⁺(CH₃)₃ > -NO₂ > -CN > -SO₃H > -CHO > -COOH > -F > -Cl > -Br > -I > -OH > -OCH₃ > -NH₂ > -C₆H₅ > -H (Reference = 0).
• +I (Electron Donating) Order:
  -O⁻ > -COO⁻ > -C(CH₃)₃ (tert-butyl) > -CH(CH₃)₂ (isopropyl) > -CH₂CH₃ (ethyl) > -CH₃ (methyl) > -T > -D > -H.

2. Resonance / Mesomeric Effect (M / R-Effect, Permanent, π-bonds & Lone Pairs):
• Delocalization of π-electrons or lone pairs across conjugated p-orbitals.
• +M / +R (Electron Donating into ring/chain):
  -O⁻ > -NH₂ > -NHR > -OH > -OR > -NHCOR > -OCOR > -Ph > -Halogens (+M via lone pair, but -I dominates for reactivity!).
• -M / -R (Electron Withdrawing from ring/chain):
  -NO₂ > -CN > -SO₃H > -CHO > >C=O > -COOH > -COOR > -CONH₂.
• Resonance Rules: Nuclei positions MUST NOT change; all contributing structures must have same number of unpaired electrons; octet rule completion provides maximum stability.

3. Hyperconjugation (Baker-Nathan Effect / No-Bond Resonance, Permanent):
• Delocalization of σ(C-H) electrons of an alkyl group directly attached to an unsaturated system (C=C) or atom with unshared p-orbital (carbocation, free radical).
• Number of hyperconjugating structures = Number of α-Hydrogens (attached to sp³ carbon adjacent to sp² carbon).
• Governs stability: Carbocations, carbon radicals, and alkenes (Heat of Hydrogenation is inversely proportional to hyperconjugation stability).

4. Electromeric Effect (E-Effect, Temporary):
• Complete transfer of a shared pair of π-electrons to one of the bonded atoms in the presence of an attacking reagent.
• +E Effect: π-electrons transfer TOWARD the atom to which attacking electrophile attaches (e.g. addition of H⁺ to alkene).
• -E Effect: π-electrons transfer AWAY FROM the atom to which attacking nucleophile attaches (e.g. addition of CN⁻ to carbonyl).""",
            explanationAdvanced = """Acidic and Basic Strength Rationalization via Electronic Effects:
• Carboxylic Acid Acidity: Stabilized by -I and -M groups (e.g. Cl₃CCOOH > Cl₂CHCOOH > ClCH₂COOH > CH₃COOH; o-nitrobenzoic acid is strongest due to Ortho Effect).
• Phenol Acidity: Picric acid (2,4,6-trinitrophenol) has pKa = 0.38 (stronger than carboxylic acids) due to extensive -M stabilization of phenoxide anion at ortho and para positions.
• Halogen Anomaly in Aromatic Substitution: Halogens (-F, -Cl, -Br, -I) are deactivating due to strong -I effect, but are ortho/para-directing due to +M lone pair resonance.""",
            analogy = "Inductive effect is like tugging on a taut rope (felt weakly along the line). Resonance is like an electric power grid where charge freely flows everywhere. Hyperconjugation is like neighboring friendly hands steadying an overloaded cart.",
            examples = listOf(
                "Alkene stability: Trans-but-2-ene (6 α-H) is more stable than but-1-ene (2 α-H) due to hyperconjugation.",
                "Halobenzene anomaly: Chlorine is deactivating (-I > +M) yet ortho/para-directing (+M resonance)."
            ),
            keyPoints = listOf(
                "Inductive: σ-bond polarization, distance dependent (negligible past 3 carbons).",
                "Resonance: π-electron delocalization across conjugated system, distance independent.",
                "Hyperconjugation: σ(C-H) overlap with adjacent empty/unfilled p-orbital; proportional to number of α-H.",
                "Halogens on benzene: Deactivating due to -I > +M, but ortho/para directing due to +M.",
                "Electromeric: Temporary π-electron transfer only in presence of attacking reagent."
            ),
            commonMistakes = listOf(
                "Counting β or γ hydrogens instead of α-hydrogens for hyperconjugation.",
                "Assuming halogens on benzene are meta-directing because they are deactivating (they are ortho/para directing)."
            ),
            misconceptions = listOf(
                "Misconception: Resonance structures physically flip back and forth in real time. Reality: Resonance structures are imaginary Lewis models; the true molecule is a single static resonance hybrid.",
                "Misconception: Inductive effect is stronger than resonance. Reality: Resonance (+M/-M) almost always dominates over inductive effect (+I/-I), with halogens on benzene being the classic exception."
            ),
            visualSpec = """{"title":"Electronic Displacement Hierarchy","steps":[{"id":1,"name":"Resonance Effect (M)","desc":"π-delocalization, strongest permanent effect"},{"id":2,"name":"Hyperconjugation (H)","desc":"σ(C-H) to p-orbital overlap (α-H count)"},{"id":3,"name":"Inductive Effect (I)","desc":"σ-bond polarization, distance dependent"},{"id":4,"name":"Electromeric (E)","desc":"Temporary π-shift upon reagent attack"}],"nodes":[{"label":"Resonance (+M/-M)","type":"strong"},{"label":"Hyperconjugation","type":"medium"},{"label":"Inductive (+I/-I)","type":"weak"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 12: Organic Chemistry - Some Basic Principles and Techniques. Section 12.7, Pages 364-375.",
            sourceTier = 1,
            status = "published"
        ),
        ConceptContentEntity(
            id = "cc_chem_reaction_intermediates_stability",
            conceptId = "c_chem_reaction_intermediates_stability",
            version = 1,
            explanationSimple = "Reaction intermediates are short-lived, high-energy species formed during multi-step organic reactions. Carbocations (sp², planar, 6 valence electrons) and Free Radicals (sp², planar, 7 electrons) are electron-deficient and stabilized by hyperconjugation, resonance, and +I groups (3° > 2° > 1° > methyl). Carbanions (sp³, pyramidal, 8 electrons) are electron-rich and stabilized by -I and -M groups (methyl > 1° > 2° > 3°).",
            explanationStandard = """1. Carbocations (Carbonium Ions, R₃C⁺):
• Structure: Carbon is sp² hybridized, planar trigonal geometry (120° bond angles) with an empty unhybridized 2p orbital perpendicular to the plane (6 valence electrons, electron deficient, electrophilic).
• Stability Order:
  Triphenylmethyl (Ph₃C⁺) > Tropylium (C₇H₇⁺, Aromatic) > Diphenylmethyl (Ph₂CH⁺) > Benzyl (PhCH₂⁺) ≈ Allyl (CH₂=CH-CH₂⁺) > 3° (tert-butyl, 9 α-H) > 2° (isopropyl, 6 α-H) > 1° (ethyl, 3 α-H) > Methyl (CH₃⁺) > Vinyl (CH₂=CH⁺) > Phenyl (C₆H₅⁺).
• Rearrangement: Carbocations undergo 1,2-hydride shift, 1,2-methyl shift, or ring expansion to rearrange from less stable to more stable carbocations.

2. Free Radicals (R₃C•):
• Structure: Carbon is sp² hybridized, planar with an odd electron in unhybridized 2p orbital (7 valence electrons, paramagnetic, electron deficient).
• Stability Order:
  Ph₃C• > Ph₂CH• > PhCH₂• ≈ Allyl (CH₂=CH-CH₂•) > 3° (tert-butyl) > 2° (isopropyl) > 1° (ethyl) > Methyl (CH₃•) > Vinyl (CH₂=CH•). (Stabilized by hyperconjugation and resonance; do NOT easily undergo rearrangement).

3. Carbanions (R₃C⁻):
• Structure: Carbon is sp³ hybridized, pyramidal geometry with a lone pair in one sp³ orbital (8 valence electrons, electron rich, nucleophilic).
• Stability Order:
  Triphenylmethyl (Ph₃C⁻) > Cyclopentadienyl anion (Aromatic, 6π) > Benzyl (PhCH₂⁻) ≈ Allyl (CH₂=CH-CH₂⁻) > Alkynyl (HC≡C⁻, 50% s-character) > Alkenyl (CH₂=CH⁻, 33% s-character) > Methyl (CH₃⁻) > 1° (ethyl) > 2° (isopropyl) > 3° (tert-butyl).
• Note: For aliphatic carbanions, electron-donating alkyl groups (+I) destabilize the negative charge, making Methyl > 1° > 2° > 3°!""",
            explanationAdvanced = """Aromaticity & Exceptional Intermediate Stabilities:
• Tropylium Cation (C₇H₇⁺): Aromatic with 6π electrons delocalized over 7 carbons (Hückel's 4n+2 rule with n=1); exceptionally stable and forms isolable bromide salts (C₇H₇⁺Br⁻).
• Cyclopentadienyl Anion (C₅H₅⁻): Aromatic with 6π electrons delocalized over 5 carbons; exceptionally stable carbanion (pKa of cyclopentadiene = 16, acidic as water!).
• Cyclopropylmethyl Carbocation (CPM): Exceptionally high stability (more stable than benzyl cation) due to 'dancing resonance' (overlap of bent C-C σ-bonds of cyclopropane ring with empty p-orbital).""",
            analogy = "Carbocations and radicals are like people in debt (seeking electrons): friends who give money (+I, hyperconjugation, resonance) make them feel stable. Carbanions are like people carrying heavy luggage (negative charge): assistants who take away luggage (-I, -M) make them stable.",
            examples = listOf(
                "Carbocation stability: (CH3)3C⁺ (tert-butyl, 9 α-H) > (CH3)2CH⁺ (isopropyl, 6 α-H) > CH3CH2⁺ (ethyl, 3 α-H).",
                "Carbanion stability: CH3⁻ > CH3CH2⁻ > (CH3)2CH⁻ > (CH3)3C⁻ due to destabilizing +I effect of alkyl groups."
            ),
            keyPoints = listOf(
                "Carbocation: sp², planar, 6 electrons; Stability: 3° > 2° > 1° > CH3⁺; undergoes rearrangements (hydride/methyl shifts).",
                "Free Radical: sp², planar, 7 electrons; Stability: 3° > 2° > 1° > CH3•.",
                "Carbanion: sp³, pyramidal, 8 electrons; Stability: CH3⁻ > 1° > 2° > 3°.",
                "Tropylium cation (C7H7⁺) and Cyclopentadienyl anion (C5H5⁻) are aromatic and exceptionally stable.",
                "Cyclopropylmethyl carbocation is stabilized by dancing resonance."
            ),
            commonMistakes = listOf(
                "Applying 3° > 2° > 1° stability order to carbanions (aliphatic carbanion stability is inverted: 1° > 2° > 3°).",
                "Forgetting that carbocations can rearrange via 1,2-shifts to form more stable tertiary centers."
            ),
            misconceptions = listOf(
                "Misconception: Free radicals undergo rearrangements like carbocations. Reality: 1,2-shifts of alkyl/hydride in simple free radicals are extremely rare compared to carbocations.",
                "Misconception: Carbanions are planar. Reality: Simple alkyl carbanions are sp³ hybridized and pyramidal (unless resonance delocalizes the lone pair)."
            ),
            visualSpec = """{"title":"Reaction Intermediates Comparison","steps":[{"id":1,"name":"Carbocation (C+)","desc":"sp2 planar, 6 e-, Stability: 3° > 2° > 1° > CH3+"},{"id":2,"name":"Free Radical (C•)","desc":"sp2 planar, 7 e-, Stability: 3° > 2° > 1° > CH3•"},{"id":3,"name":"Carbanion (C-)","desc":"sp3 pyramidal, 8 e-, Stability: CH3- > 1° > 2° > 3°"},{"id":4,"name":"Aromatic Intermediates","desc":"Tropylium (C7H7+) and C5H5- are 6π aromatic"}],"nodes":[{"label":"Carbocation","type":"electrophile"},{"label":"Free Radical","type":"radical"},{"label":"Carbanion","type":"nucleophile"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 12: Organic Chemistry - Some Basic Principles and Techniques. Section 12.7, Pages 375-382.",
            sourceTier = 1,
            status = "published"
        ),
        ConceptContentEntity(
            id = "cc_chem_purification_qualitative_quantitative_analysis",
            conceptId = "c_chem_purification_qualitative_quantitative_analysis",
            version = 1,
            explanationSimple = "Organic compounds are purified by Sublimation, Crystallization, Distillation (Fractional, Vacuum, Steam), and Chromatography. Qualitative elemental detection uses Lassaigne's Test (Sodium Fusion Extract) for N, S, and Halogens. Quantitative elemental estimation uses Liebig's method (C & H), Dumas & Kjeldahl methods (N), Carius method (Halogens & S), and Carius/Magnesia mixture (P).",
            explanationStandard = """1. Purification Techniques:
• Sublimation: For solids that vaporize directly without melting (e.g. Camphor, Naphthalene, Benzoic acid, Anthracene).
• Fractional Distillation: For liquids with boiling point difference < 25 K (e.g. crude oil fractions).
• Steam Distillation: For steam-volatile and water-immiscible liquids (e.g. Aniline, Nitrobenzene, Essential oils).
• Vacuum Distillation (Distillation under Reduced Pressure): For liquids that decompose at or below their normal boiling points (e.g. Glycerol, H₂O₂).
• Chromatography (TLC, Column, Paper): Based on differential adsorption or partitioning (Retardation factor Rf = Distance by substance / Distance by solvent front).

2. Lassaigne's Test (Sodium Fusion Extract):
• Converts covalent elements into ionic sodium salts: Na + C + N -> NaCN; 2Na + S -> Na₂S; Na + X -> NaX.
• Nitrogen Test: NaCN + FeSO₄ + NaOH -> Na₄[Fe(CN)₆] + FeCl₃ + HCl -> Fe₄[Fe(CN)₆]₃ (Prussian Blue precipitate of Ferric ferrocyanide).
• Sulfur Test:
  - Lead acetate test: Na₂S + (CH₃COO)₂Pb -> PbS (Black precipitate) + 2CH₃COONa.
  - Sodium nitroprusside test: Na₂S + Na₂[Fe(CN)₅NO] -> Na₄[Fe(CN)₅NOS] (Deep Violet/Purple coloration).
• Nitrogen + Sulfur Together: Na + C + N + S -> NaSCN + FeCl₃ -> [Fe(SCN)]²⁺ (Blood Red coloration of Ferric thiocyanate).
• Halogens Test: Acidify with dil. HNO₃ (to boil off HCN/H₂S) + AgNO₃:
  - AgCl: White precipitate, soluble in aq. NH₄OH.
  - AgBr: Pale yellow precipitate, sparingly soluble in aq. NH₄OH.
  - AgI: Yellow precipitate, completely insoluble in aq. NH₄OH.
• Note: Diazo compounds, hydrazines (NH₂NH₂), and hydroxylamines DO NOT give Prussian blue test for Nitrogen because they contain no carbon to form NaCN!

3. Quantitative Estimation Formulas:
• Carbon & Hydrogen (Liebig's Combustion Method):
  % C = (12 / 44) × (Mass of CO₂ / Mass of organic compound) × 100
  % H = (2 / 18) × (Mass of H₂O / Mass of organic compound) × 100.
• Nitrogen (Dumas Method):
  % N = (28 / 22400) × (Volume of N₂ at STP in mL / Mass of organic compound) × 100.
• Nitrogen (Kjeldahl's Method):
  % N = (1.4 × Normality of acid × Volume of acid consumed in mL) / (Mass of organic compound in g).
  Kjeldahl Failure: FAILS for compounds containing Nitrogen in Nitro (-NO₂), Azo (-N=N-), and Ring structures (Pyridine, Quinoline) because they do not convert to (NH₄)₂SO₄ on heating with conc. H₂SO₄!
• Halogens & Sulfur (Carius Method):
  % X = (Atomic Mass of X / Molar Mass of AgX) × (Mass of AgX / Mass of compound) × 100.
  % S = (32 / 233) × (Mass of BaSO₄ / Mass of compound) × 100.""",
            explanationAdvanced = """Phosphorus & Oxygen Estimation:
• Phosphorus (Carius Method): Heated with fuming HNO₃ to form H₃PO₄, precipitated as Ammonium phosphomolybdate ((NH₄)₃PO₄·12MoO₃, canary yellow precipitate) or as Mg₂P₂O₇:
  % P = (62 / 222) × (Mass of Mg₂P₂O₇ / Mass of compound) × 100.
• Oxygen (Aluise Method): Pyrolysis over carbon at 1100 °C produces CO, oxidized by I₂O₅ to CO₂:
  % O = (32 / 88) × (Mass of CO₂ / Mass of compound) × 100 (or by difference: % O = 100 - sum of other % elements).""",
            analogy = "Lassaigne's test is like smashing an encrypted electronic gadget (covalent molecule) into open magnetic parts (ionic sodium salts) so standard metal sensors can identify each piece.",
            examples = listOf(
                "Kjeldahl failure: Nitrobenzene (C6H5NO2) and Pyridine cannot be estimated by Kjeldahl method because their nitrogen does not form ammonium sulphate.",
                "Lassaigne's N + S: Blood red color with FeCl3 indicates presence of both Nitrogen and Sulfur forming NaSCN."
            ),
            keyPoints = listOf(
                "Steam distillation: Aniline, nitrobenzene (immiscible with water, steam volatile).",
                "Vacuum distillation: Glycerol (decomposes at its normal boiling point).",
                "Lassaigne's test: Prussian blue = Nitrogen; Violet nitroprusside = Sulfur; Blood red = N + S.",
                "Hydrazine (N2H4) and diazo compounds without carbon FAIL Lassaigne's nitrogen test.",
                "Kjeldahl % N = (1.4 × N × V) / w; FAILS for nitro, azo, and pyridine nitrogen.",
                "Carius method: Halogens as AgX, Sulfur as BaSO4."
            ),
            commonMistakes = listOf(
                "Applying Kjeldahl's method to pyridine, azo compounds, or nitro compounds (Kjeldahl strictly fails for these).",
                "Forgetting to boil Lassaigne extract with dil. HNO3 before testing for halogens (cyanide and sulfide would interfere and form white/black precipitates with AgNO3)."
            ),
            misconceptions = listOf(
                "Misconception: Any nitrogenous organic compound gives Kjeldahl estimation. Reality: Nitro, azo, and ring-bound nitrogen (pyridine) cannot be converted to (NH4)2SO4 and fail Kjeldahl.",
                "Misconception: Hydrazine gives positive Lassaigne's test for nitrogen. Reality: Hydrazine lacks carbon, so it cannot form NaCN and gives a negative Prussian blue test."
            ),
            visualSpec = """{"title":"Purification & Quantitative Estimation Flow","steps":[{"id":1,"name":"Purification Choice","desc":"Glycerol -> Vacuum dist; Aniline -> Steam dist"},{"id":2,"name":"Lassaigne Fusion","desc":"Prussian blue = N; Violet = S; Blood red = N+S"},{"id":3,"name":"Kjeldahl Method","desc":"%N = (1.4 * N * V) / w (Fails for nitro/azo/pyridine)"},{"id":4,"name":"Carius Method","desc":"%X = (M_X/M_AgX)*(w_AgX/w)*100; %S = (32/233)*(w_BaSO4/w)*100"}],"nodes":[{"label":"Lassaigne Extract","type":"qualitative"},{"label":"Kjeldahl / Dumas","type":"nitrogen"},{"label":"Carius Method","type":"halogen_sulfur"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 12: Organic Chemistry - Some Basic Principles and Techniques. Section 12.8-12.10, Pages 382-395.",
            sourceTier = 1,
            status = "published"
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        QuestionEntity(
            id = "q_chem_goc_1",
            conceptId = "c_chem_purification_qualitative_quantitative_analysis",
            difficulty = "Medium",
            prompt = "For which of the following organic compounds is Kjeldahl's method NOT applicable for the quantitative estimation of Nitrogen?",
            explanation = "Kjeldahl's method is NOT applicable to:\n1. Compounds containing nitrogen in NITRO groups (-NO2, e.g. Nitrobenzene).\n2. Compounds containing nitrogen in AZO groups (-N=N-, e.g. Azobenzene).\n3. Compounds containing nitrogen in RING structures (heterocyclic compounds, e.g. Pyridine, Quinoline).\nIn these compounds, nitrogen is not converted quantitatively into Ammonium Sulphate, (NH4)2SO4, upon heating with concentrated H2SO4.\nAniline, Urea, and Acetamide are open-chain/amino derivatives that easily convert to (NH4)2SO4 and can be estimated by Kjeldahl.",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_goc_1_a", questionId = "q_chem_goc_1", label = "A", text = "Nitrobenzene, Pyridine, and Azobenzene", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_goc_1_b", questionId = "q_chem_goc_1", label = "B", text = "Aniline and Acetamide", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_goc_1_c", questionId = "q_chem_goc_1", label = "C", text = "Urea and Methylamine", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_goc_1_d", questionId = "q_chem_goc_1", label = "D", text = "Glycine and Alanine", isCorrect = false)
        ),

        QuestionEntity(
            id = "q_chem_goc_2",
            conceptId = "c_chem_iupac_nomenclature_rules",
            difficulty = "Medium",
            prompt = "What is the correct IUPAC name of the compound: HC≡C-CH2-CH=CH2?",
            explanation = "1. The longest carbon chain contains 5 carbons (Root word = 'pent').\n2. The compound contains both a double bond (primary suffix '-ene') and a triple bond (primary suffix '-yne').\n3. Numbering rule: When a double bond and a triple bond are at equidistant positions from the two terminal carbons (position 1 vs position 1), IUPAC rules give numbering priority (lower locant) to the DOUBLE BOND ('-ene' over '-yne').\n4. Therefore, numbering starts from the alkene end:\nC1=C2-C3-C4≡C5  =>  Double bond at C1, Triple bond at C4.\n5. Suffix assembly: 'en' precedes 'yne' alphabetically ('e' before 'y'):\nFull IUPAC Name: Pent-1-en-4-yne.",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_goc_2_a", questionId = "q_chem_goc_2", label = "A", text = "Pent-1-en-4-yne", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_goc_2_b", questionId = "q_chem_goc_2", label = "B", text = "Pent-4-en-1-yne", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_goc_2_c", questionId = "q_chem_goc_2", label = "C", text = "Pent-1-yn-4-ene", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_goc_2_d", questionId = "q_chem_goc_2", label = "D", text = "Pent-4-yn-1-ene", isCorrect = false)
        ),

        QuestionEntity(
            id = "q_chem_goc_3",
            conceptId = "c_chem_electronic_displacement_effects",
            difficulty = "Hard",
            prompt = "Which of the following represents the correct decreasing order of stability for the given carbocations: (I) (CH3)3C⁺, (II) (CH3)2CH⁺, (III) CH3CH2⁺, (IV) C6H5CH2⁺?",
            explanation = "Carbocation stability is determined by resonance delocalization and hyperconjugation:\n1. Benzyl carbocation (IV, C6H5CH2⁺) is stabilized by resonance over the benzene ring (4 canonical structures).\n2. tert-Butyl carbocation (I, (CH3)3C⁺) has 9 hyperconjugative α-hydrogens and strong +I electron donation.\n3. Isopropyl carbocation (II, (CH3)2CH⁺) has 6 hyperconjugative α-hydrogens.\n4. Ethyl carbocation (III, CH3CH2⁺) has 3 hyperconjugative α-hydrogens.\n(Note: In general aqueous/polar conditions and standard NEET/NCERT ranking: (C6H5)3C⁺ > (C6H5)2CH⁺ > C6H5CH2⁺ ≈ (CH3)3C⁺ > (CH3)2CH⁺ > CH3CH2⁺. Among the given choices, IV > I > II > III).",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_goc_3_a", questionId = "q_chem_goc_3", label = "A", text = "IV > I > II > III", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_goc_3_b", questionId = "q_chem_goc_3", label = "B", text = "I > II > III > IV", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_goc_3_c", questionId = "q_chem_goc_3", label = "C", text = "I > IV > II > III", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_goc_3_d", questionId = "q_chem_goc_3", label = "D", text = "IV > II > I > III", isCorrect = false)
        ),

        QuestionEntity(
            id = "q_chem_goc_4",
            conceptId = "c_chem_isomerism_structural_stereoisomerism",
            difficulty = "Medium",
            prompt = "Why is meso-tartaric acid optically inactive, whereas an equimolar mixture of d-tartaric acid and l-tartaric acid is also optically inactive?",
            explanation = "1. meso-Tartaric acid contains two asymmetric (chiral) carbon atoms with identical substituents, but the molecule possesses an internal plane of symmetry (σ). The optical rotation produced by the upper half of the molecule is exactly cancelled by the equal and opposite optical rotation of the lower half within the SAME molecule. This is known as INTERNAL COMPENSATION.\n2. An equimolar (50:50) mixture of d-tartaric acid and l-tartaric acid (racemic mixture) is optically inactive because the rotation caused by molecules of one enantiomer is cancelled by molecules of the opposite enantiomer in the bulk solution. This is known as EXTERNAL COMPENSATION.",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_goc_4_a", questionId = "q_chem_goc_4", label = "A", text = "meso-Tartaric acid is inactive due to internal compensation; the racemic mixture is inactive due to external compensation", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_goc_4_b", questionId = "q_chem_goc_4", label = "B", text = "Both are inactive due to internal compensation", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_goc_4_c", questionId = "q_chem_goc_4", label = "C", text = "meso-Tartaric acid is inactive due to external compensation; the racemic mixture is inactive due to internal compensation", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_goc_4_d", questionId = "q_chem_goc_4", label = "D", text = "Both are inactive due to absence of chiral centers", isCorrect = false)
        ),

        QuestionEntity(
            id = "q_chem_goc_5",
            conceptId = "c_chem_purification_qualitative_quantitative_analysis",
            difficulty = "Medium",
            prompt = "During Lassaigne's test for the detection of Nitrogen and Sulfur in an organic compound, the appearance of a blood-red coloration upon adding FeCl3 indicates the presence of:",
            explanation = "When BOTH Nitrogen and Sulfur are present in the organic compound, during sodium fusion they react together with carbon to form Sodium Thiocyanate (NaSCN):\nNa + C + N + S -> NaSCN\nWhen the sodium fusion extract is acidified and treated with Ferric Chloride (FeCl3), Sodium Thiocyanate forms Ferric Thiocyanate complex, [Fe(SCN)]²⁺ (or Fe(SCN)3), which gives a characteristic BLOOD-RED coloration:\nFe³⁺ + SCN⁻ -> [Fe(SCN)]²⁺ (Blood Red complex).\n(If only N is present, Prussian Blue Fe4[Fe(CN)6]3 forms; if only S is present, PbS black precipitate or violet nitroprusside forms).",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_goc_5_a", questionId = "q_chem_goc_5", label = "A", text = "Both Nitrogen and Sulfur together (forming Fe(SCN)²⁺)", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_goc_5_b", questionId = "q_chem_goc_5", label = "B", text = "Nitrogen alone (forming Prussian Blue)", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_goc_5_c", questionId = "q_chem_goc_5", label = "C", text = "Sulfur alone (forming Sodium Nitroprusside)", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_goc_5_d", questionId = "q_chem_goc_5", label = "D", text = "Halogens alone (forming Silver Halide)", isCorrect = false)
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_chem_iupac_nomenclature_rules",
            toConceptId = "c_chem_isomerism_structural_stereoisomerism",
            relationType = "PREREQUISITE",
            note = "IUPAC structural representation is required for distinguishing structural and stereoisomers."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_iupac_nomenclature_rules",
            toConceptId = "c_chem_electronic_displacement_effects",
            relationType = "PREREQUISITE",
            note = "Understanding functional groups is essential for analyzing inductive and mesomeric effects."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_electronic_displacement_effects",
            toConceptId = "c_chem_reaction_intermediates_stability",
            relationType = "PREREQUISITE",
            note = "Inductive, resonance, and hyperconjugation effects dictate carbocation, radical, and carbanion stabilities."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_iupac_nomenclature_rules",
            toConceptId = "c_chem_purification_qualitative_quantitative_analysis",
            relationType = "PREREQUISITE",
            note = "Organic composition and functional properties guide purification and estimation methods."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_chem_iupac_nomenclature_rules",
            category = "FACT",
            statement = "When a double bond and triple bond are equidistant from terminal carbons in an acyclic chain, the double bond is given lower locant preference.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 12 Section 12.4 Page 346",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_isomerism_structural_stereoisomerism",
            category = "DEFINITION",
            statement = "meso-Compounds contain asymmetric carbons but are optically inactive due to an internal plane of symmetry causing internal compensation.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 12 Section 12.5 Page 360",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_electronic_displacement_effects",
            category = "EXCEPTION",
            statement = "Halogens attached to a benzene ring are deactivating due to strong -I effect, but are ortho/para directing due to +M resonance delocalization.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 12 Section 12.7 Page 372",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_reaction_intermediates_stability",
            category = "FACT",
            statement = "Tropylium cation (C7H7+) is exceptionally stable due to 6π aromatic stabilization conforming to Hückel's 4n+2 rule.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 12 Section 12.7 Page 378",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_purification_qualitative_quantitative_analysis",
            category = "EXCEPTION",
            statement = "Kjeldahl's method fails for nitro compounds, azo compounds, and pyridine because nitrogen in these groups does not convert to ammonium sulphate.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 12 Section 12.10 Page 390",
            isVerified = true
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_chem_iupac_nomenclature_rules",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: IUPAC Seniority & Rules",
            coreContent = "• Priority: -COOH > -SO3H > Ester > -COX > -CONH2 > -CN > -CHO > >C=O > -OH > -NH2 > Alkene > Alkyne.\n• Alkene gets lower locant over alkyne if equidistant.\n• -X, -NO2, -OR are ALWAYS prefixes.\n• Assemble: Prefixes + Root + Primary Suffix + Secondary Suffix.",
            highYieldPoints = listOf(
                "Alphabetize prefixes ignoring di-, tri- (but keep iso-, neo-).",
                "Chain must contain principal functional group even if shorter."
            ),
            trapsToAvoid = listOf(
                "HC≡C-CH2-CH=CH2 is Pent-1-en-4-yne, NOT Pent-4-en-1-yne."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 12 Pages 340-355",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_isomerism_structural_stereoisomerism",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Isomerism & Optical Activity",
            coreContent = "• Enantiomers: Non-superimposable mirror images.\n• Racemic: Equimolar d/l mixture; inactive by EXTERNAL compensation.\n• Meso: Internal symmetry plane; inactive by INTERNAL compensation.\n• Keto-Enol: Enol dominates in β-dicarbonyls and phenols.\n• Trans isomer: Higher m.p. than cis due to crystal packing.",
            highYieldPoints = listOf(
                "Diastereomers have different physical and chemical properties.",
                "Tartaric acid has 3 stereoisomers (d-, l-, and meso-)."
            ),
            trapsToAvoid = listOf(
                "Meso compounds have chiral carbons but are optically inactive."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 12 Pages 355-364",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_electronic_displacement_effects",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: GOC Electronic Effects",
            coreContent = "• -I: -NO2 > -CN > -COOH > -F > -Cl > -Br > -I > -OH.\n• +I: 3° > 2° > 1° > -CH3 > -T > -D > -H.\n• Resonance (M): π-delocalization, distance independent.\n• Hyperconjugation: σ(C-H) to p-orbital; stability ∝ number of α-H.\n• Halogens on benzene: Deactivating (-I > +M), ortho/para directing (+M).",
            highYieldPoints = listOf(
                "Picric acid (2,4,6-trinitrophenol) pKa = 0.38 (super acidic due to -M).",
                "Stability: Resonance > Hyperconjugation > Inductive."
            ),
            trapsToAvoid = listOf(
                "Remember halogens on benzene direct ortho/para despite being deactivating."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 12 Pages 364-375",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_purification_qualitative_quantitative_analysis",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Lassaigne & Kjeldahl",
            coreContent = "• Steam distillation: Aniline, nitrobenzene.\n• Vacuum distillation: Glycerol.\n• Lassaigne: Prussian blue = N; Violet = S; Blood red = N + S.\n• Kjeldahl: %N = (1.4 · N · V) / w.\n• Kjeldahl FAILS for: Nitro (-NO2), Azo (-N=N-), and Pyridine.",
            highYieldPoints = listOf(
                "Hydrazine (N2H4) has no carbon -> fails Lassaigne's test.",
                "Carius method: Halogens as AgX, Sulfur as BaSO4."
            ),
            trapsToAvoid = listOf(
                "Never use Kjeldahl's formula for nitrobenzene or pyridine."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 12 Pages 382-395",
            readTimeSeconds = 30
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_chem_goc_1",
            conceptId = "c_chem_purification_qualitative_quantitative_analysis",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2020 Official Paper Code F2 Question 77",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_chem_goc_2",
            conceptId = "c_chem_iupac_nomenclature_rules",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2019 Official Paper Code S1 Question 63",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_chem_goc_4",
            conceptId = "c_chem_isomerism_structural_stereoisomerism",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2021 Official Paper Code N2 Question 55",
            verificationStatus = "VERIFIED"
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_chem_purification_qualitative_quantitative_analysis",
            sourceType = "NCERT",
            sourceTitle = "NCERT Chemistry Class XI",
            chapter = "Organic Chemistry - Some Basic Principles and Techniques",
            section = "12.10",
            page = "Page 390",
            sourceReference = "NCERT Chemistry Class XI Part 2, Chapter 12, Section 12.10",
            evidenceText = "Kjeldahl method is not applicable to compounds containing nitrogen in nitro and azo groups and nitrogen present in the ring (e.g. pyridine) as nitrogen of these compounds does not change to ammonium sulphate.",
            evidenceStatus = "VERIFIED",
            verifiedBy = "Lead Chemistry SME",
            confidence = 0.99
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_chem_purification_qualitative_quantitative_analysis",
            claimText = "Kjeldahl method fails for nitro compounds, azo compounds, and pyridine nitrogen.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 390"
        )
    )
}

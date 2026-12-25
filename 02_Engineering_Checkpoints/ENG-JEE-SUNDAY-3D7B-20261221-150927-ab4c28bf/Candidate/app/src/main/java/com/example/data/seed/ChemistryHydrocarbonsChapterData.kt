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
 * CHEMISTRY CHAPTER 5 (BATCH 2): HYDROCARBONS
 * NCERT Class XI Unit 13: Hydrocarbons
 * Domain: Organic Chemistry
 * ============================================================================
 */
object ChemistryHydrocarbonsChapterData {

    const val CHAPTER_ID = "chap_chem_hydrocarbons"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_chem_alkanes_conformations_reactions",
            chapterId = CHAPTER_ID,
            name = "Alkanes: Wurtz, Decarboxylation & Ethane/Butane Conformations",
            slug = "alkanes-conformations-reactions",
            difficulty = "Medium",
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_chem_alkenes_markovnikov_anti_ozonolysis",
            chapterId = CHAPTER_ID,
            name = "Alkenes: Markovnikov, Anti-Markovnikov & Ozonolysis",
            slug = "alkenes-markovnikov-ozonolysis",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_alkanes_conformations_reactions"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_chem_alkynes_acidity_polymerization",
            chapterId = CHAPTER_ID,
            name = "Alkynes: Terminal Acidity, Hydration (Kucherov) & Cyclic Polymerization",
            slug = "alkynes-acidity-hydration-polymerization",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_alkenes_markovnikov_anti_ozonolysis"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_chem_aromaticity_huckel_rule",
            chapterId = CHAPTER_ID,
            name = "Aromaticity: Hückel's (4n+2)π Rule, Non-Aromatic & Anti-Aromatic",
            slug = "aromaticity-huckel-rule",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_alkynes_acidity_polymerization"),
            orderIndex = 4
        ),
        ConceptEntity(
            id = "c_chem_benzene_electrophilic_substitution",
            chapterId = CHAPTER_ID,
            name = "Arenes: Electrophilic Aromatic Substitution (Nitration, Friedel-Crafts)",
            slug = "benzene-electrophilic-substitution-arenas",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_aromaticity_huckel_rule"),
            orderIndex = 5
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_chem_alkanes_conformations_reactions",
            conceptId = "c_chem_alkanes_conformations_reactions",
            version = 1,
            explanationSimple = "Alkanes are saturated hydrocarbons containing sp³ carbon atoms. They undergo free radical halogenation, Kolbe electrolysis, and Wurtz synthesis (coupling of alkyl halides via sodium in dry ether). Rotation around the C-C single bond produces conformations: in ethane, the staggered conformation is more stable than eclipsed by 12.55 kJ/mol due to minimal torsional strain.",
            explanationStandard = """1. Preparative Methods of Alkanes:
• Wurtz Reaction: 2R-X + 2Na (dry ether) -> R-R + 2NaX.
  - Best for symmetrical alkanes with even numbers of carbons (e.g. butane from ethyl bromide).
  - Unsuitable for unsymmetrical alkanes (mixture of two alkyl halides produces a mixture of 3 alkanes difficult to separate).
  - Methane (CH₄) CANNOT be synthesized by Wurtz reaction.
• Decarboxylation (Soda-Lime Method):
  - R-COONa + NaOH (CaO, 3:1 ratio, heat) -> R-H + Na₂CO₃.
  - Produces alkane with ONE LESS carbon than parent carboxylate salt. CaO keeps NaOH dry and lowers fusion temperature.
• Kolbe's Electrolytic Method:
  - Electrolysis of concentrated sodium/potassium carboxylate: 2RCOOK + 2H₂O -> R-R + 2CO₂ + 2KOH + H₂.
  - Anode products: Alkane (R-R) + CO₂ gas; Cathode products: H₂ gas; Solution becomes basic (pH increases due to KOH). Methane cannot be prepared.
• Corey-House Synthesis: R₂CuLi + R'X -> R-R' (excellent for unsymmetrical alkanes).

2. Conformations of Alkanes (Newman & Sawhorse Projections):
• Ethane (C₂H₆):
  - Staggered Conformation (Dihedral angle θ = 60°): Minimum torsional strain, maximum spatial distance between C-H electron clouds -> Most stable.
  - Eclipsed Conformation (Dihedral angle θ = 0°): Maximum torsional strain (electron cloud repulsion) -> Least stable by 12.55 kJ/mol (3.0 kcal/mol).
  - Skew conformations: Infinite intermediate states between staggered and eclipsed.
• n-Butane (C₄H₁₀, rotation around C2-C3):
  - Anti-periplanar (θ = 180°): Most stable (zero steric and torsional strain).
  - Gauche (θ = 60° / 300°): Stable, but higher energy than anti due to methyl-methyl steric crowding (gauche interaction ~3.8 kJ/mol).
  - Partially Eclipsed (θ = 120° / 240°): Unstable (torsional + steric strain).
  - Fully Eclipsed (θ = 0°): Least stable (maximum steric strain of overlapping methyls, 19-21 kJ/mol higher than anti).
  - Stability Order: Anti > Gauche > Partially Eclipsed > Fully Eclipsed.
  - Gauche Effect Exception: Ethylene glycol (HO-CH₂-CH₂-OH) and 2-fluoroethanol prefer the GAUCHE conformation due to stabilizing intramolecular hydrogen bonding!""",
            explanationAdvanced = """Free Radical Halogenation Mechanism & Selectivity:
• Initiation: Homolytic cleavage of Cl-Cl or Br-Br under UV light (hν).
• Propagation: X• + R-H -> R• + HX; R• + X₂ -> R-X + X•.
• Termination: Combination of any two radicals (e.g. •CH₃ + •CH₃ -> C₂H₆).
• Reactivity vs Selectivity Principle (Hammond's Postulate):
  - Chlorination: Highly reactive, unselective (Reactivity ratio 3° : 2° : 1° = 5.0 : 3.8 : 1.0). Produces isomeric mixtures.
  - Bromination: Less reactive (endothermic first step), extremely regioselective (Reactivity ratio 3° : 2° : 1° = 1600 : 82 : 1.0). Yields exclusively 3° bromoalkane.""",
            analogy = "Conformations of ethane are like two 3-blade propellers on the same shaft: when blades align directly behind each other (eclipsed), their wind turbulence clashes; when staggered at 60°, they spin with minimum resistance.",
            examples = listOf(
                "Wurtz failure for propane: CH3Br + C2H5Br + Na -> mixture of CH3-CH3, CH3-CH2-CH3, and CH3-CH2-CH2-CH3 (low yield, inseparable).",
                "Kolbe electrolysis of potassium acetate: Yields ethane and CO2 at anode, H2 at cathode, and makes electrolyte alkaline."
            ),
            keyPoints = listOf(
                "Wurtz reaction: Good for symmetrical even-carbon alkanes; Methane cannot be prepared.",
                "Kolbe electrolysis: Alkane + CO2 at anode, H2 at cathode; solution pH rises.",
                "Decarboxylation with soda lime (NaOH + CaO, 3:1) gives alkane with n-1 carbons.",
                "Ethane: Staggered is more stable than eclipsed by 12.55 kJ/mol.",
                "n-Butane stability: Anti > Gauche > Partially Eclipsed > Fully Eclipsed.",
                "Ethylene glycol exception: Gauche conformation is most stable due to intramolecular H-bonding."
            ),
            commonMistakes = listOf(
                "Attempting to synthesize methane using Wurtz reaction or Kolbe electrolysis (both produce R-R coupling and require minimum 2 carbons).",
                "Assuming n-butane's anti conformation is always most stable without checking for intramolecular H-bonding in substituted glycols."
            ),
            misconceptions = listOf(
                "Misconception: Conformational isomers can be easily separated into isolated bottles at room temperature. Reality: Rapid rotation around C-C bond at room temperature interconverts conformers billions of times per second.",
                "Misconception: Bromination and chlorination have the same isomer distribution. Reality: Bromination is exceptionally regioselective for 3° hydrogens (1600:1)."
            ),
            visualSpec = """{"title":"Alkane Reactions & Conformations","steps":[{"id":1,"name":"Wurtz Synthesis","desc":"2RX + 2Na -> R-R (even symmetrical alkanes)"},{"id":2,"name":"Kolbe Electrolysis","desc":"Anode: R-R + CO2; Cathode: H2 (Basic pH)"},{"id":3,"name":"Ethane Newman","desc":"Staggered (θ=60°) is 12.55 kJ/mol more stable than Eclipsed"},{"id":4,"name":"n-Butane Conformers","desc":"Anti > Gauche > Part. Eclipsed > Fully Eclipsed"}],"nodes":[{"label":"Alkyl Halide / Salt","type":"reactant"},{"label":"Alkane (R-R)","type":"product"},{"label":"Newman Projection","type":"structure"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 13: Hydrocarbons. Sections 13.1-13.2, Pages 396-410.",
            sourceTier = 1,
            status = "published"
        ),
        ConceptContentEntity(
            id = "cc_chem_alkenes_markovnikov_anti_ozonolysis",
            conceptId = "c_chem_alkenes_markovnikov_anti_ozonolysis",
            version = 1,
            explanationSimple = "Alkenes contain carbon-carbon double bonds (sp² hybridized) and undergo electrophilic addition reactions. Markovnikov's rule states that the negative part of an addendum adds to the carbon with fewer hydrogens (forming the more stable carbocation intermediate). In the presence of organic peroxides, HBr adds via Anti-Markovnikov's rule (Kharasch Peroxide Effect). Ozonolysis cleaves C=C bonds to yield aldehydes and ketones, revealing double bond locations.",
            explanationStandard = """1. Electrophilic Addition & Markovnikov's Rule:
• Markovnikov's Rule: When an unsymmetrical reagent (HX, H₂O, HOCl) adds to an unsymmetrical alkene, the negative part (nucleophile, X⁻) attaches to that double-bonded carbon which possesses the FEWER number of hydrogen atoms.
• Mechanistic Basis: The electrophile (H⁺) adds first to create the MORE STABLE carbocation intermediate (3° > 2° > 1°).
  - Example: Propene (CH₃-CH=CH₂) + H⁺ -> CH₃-CH⁺-CH₃ (2° carbocation, favored) -> + Br⁻ -> 2-Bromopropane (Major product).
• Carbocation Rearrangement in Electrophilic Addition:
  - 3,3-Dimethylbut-1-ene + HCl -> Initial 2° carbocation undergoes 1,2-methyl shift to form 3° carbocation -> 2-Chloro-2,3-dimethylbutane (Major).

2. Anti-Markovnikov's Addition (Kharasch Peroxide Effect):
• In the presence of organic peroxides (e.g. Benzoyl peroxide, (C₆H₅CO)₂O₂), the addition of HBr (and ONLY HBr!) to unsymmetrical alkenes gives the anti-Markovnikov product:
  CH₃-CH=CH₂ + HBr (peroxide) -> CH₃-CH₂-CH₂Br (1-Bromopropane).
• Free Radical Mechanism: Peroxide homolyses to generate Br• radical; Br• adds first to form the more stable 2° alkyl free radical (CH₃-C•H-CH₂Br), which abstracts H from HBr.
• Why ONLY HBr shows Peroxide Effect?
  - For HF & HCl: H-F and H-Cl bonds are too strong to be homolytically cleaved by alkoxy/peroxy radicals (Step 1 is endothermic).
  - For HI: H-I bond is weak, but I• radicals readily combine with each other to form I₂ molecules rather than adding across double bonds (Step 2 is endothermic).
  - Both propagation steps are EXOTHERMIC ONLY for HBr!

3. Ozonolysis (Reductive & Oxidative):
• Alkene + O₃ (in CH₂Cl₂) -> Ozonide intermediate (5-membered cyclic peroxide).
• Reductive Cleavage (Zn / H₂O or (CH₃)₂S):
  - Cleaves C=C cleanly: =CH₂ gives Formaldehyde (HCHO); =CHR gives Aldehyde (RCHO); =CR₂ gives Ketone (R₂C=O). Zn dust prevents H₂O₂ from oxidizing aldehydes to carboxylic acids!
• Oxidative Cleavage (O₃ / H₂O without Zn or hot alkaline KMnO₄):
  - Aldehydes are further oxidized to Carboxylic Acids (RCOOH); HCHO oxidizes to CO₂ + H₂O; Ketones remain unchanged.
• Determining Alkene Structure from Ozonolysis Products: Connect the two carbonyl carbons (>C=O and O=C<) by a double bond (>C=C<).

4. Hydroxylation (Baeyer's Reagent & Syn/Anti Addition):
• Baeyer's Reagent: Cold, dilute, alkaline KMnO₄ (1% alkaline solution, pink).
  - Adds two -OH groups across C=C via SYN-addition forming vicinal glycols; pink color decolourizes (test for unsaturation).
• Anti-Hydroxylation: Epoxidation with Peracid (RCOOOH) followed by aqueous acid hydrolysis yields trans/anti-diols.""",
            explanationAdvanced = """Stereospecificity of Addition Reactions (CAR & TAM Rules):
• CAR Rule: Cis alkene + Anti addition -> Racemic mixture (± pair of enantiomers).
• TAM Rule: Trans alkene + Anti addition -> Meso compound.
  - Example: Bromination of alkenes proceeds via cyclic bromonium ion (ANTI addition).
    - cis-But-2-ene + Br₂ (anti addition) -> (±)-2,3-dibromobutane (Racemic).
    - trans-But-2-ene + Br₂ (anti addition) -> meso-2,3-dibromobutane.""",
            analogy = "Ozonolysis with Zn is like an accurate paper-shredder that cuts specifically at double bonds and caps the raw ends with oxygen stamps (C=O) without destroying the written text.",
            examples = listOf(
                "Propene + HBr: Gives 2-bromopropane (without peroxide) or 1-bromopropane (with benzoyl peroxide).",
                "Ozonolysis of 2-Methylbut-2-ene: Cleaves CH3-C(CH3)=CH-CH3 + O3/Zn/H2O -> Acetone (CH3COCH3) + Acetaldehyde (CH3CHO)."
            ),
            keyPoints = listOf(
                "Markovnikov addition: Negative addendum attaches to carbon with fewer H atoms (via most stable carbocation).",
                "Peroxide effect (Anti-Markovnikov) is exhibited EXCLUSIVELY by HBr (fails for HF, HCl, and HI).",
                "Reductive ozonolysis (O3, Zn/H2O): Cleaves C=C into aldehydes/ketones without oxidation to acids.",
                "Baeyer's reagent (cold dil. alk. KMnO4): Syn-dihydroxylation yielding vicinal diols.",
                "Bromination occurs via anti-addition through cyclic bromonium ion (trans-alkene gives meso-dibromide)."
            ),
            commonMistakes = listOf(
                "Applying the peroxide effect to HCl or HI (only HBr shows the peroxide effect).",
                "Forgetting that carbocations can rearrange during Markovnikov HX addition to alkenes.",
                "Oxidizing aldehydes to carboxylic acids when Zn/H2O is explicitly stated in ozonolysis."
            ),
            misconceptions = listOf(
                "Misconception: HCl shows anti-Markovnikov addition with peroxides. Reality: H-Cl bond energy is too high for radical propagation, so HCl always follows Markovnikov's rule.",
                "Misconception: Ozonolysis always produces carboxylic acids. Reality: Reductive ozonolysis with Zn/H2O stops cleanly at aldehydes and ketones."
            ),
            visualSpec = """{"title":"Alkene Addition & Ozonolysis Schemes","steps":[{"id":1,"name":"Markovnikov Addition","desc":"HX -> H+ adds first -> Stable Carbocation -> 2°/3° Halide"},{"id":2,"name":"Peroxide Effect (HBr ONLY)","desc":"HBr + R2O2 -> Br• radical -> Anti-Markovnikov 1° Halide"},{"id":3,"name":"Reductive Ozonolysis","desc":"C=C + O3/Zn/H2O -> Aldehydes & Ketones (cleaves double bond)"},{"id":4,"name":"Baeyer's Test","desc":"Cold alk. KMnO4 -> Syn-diol (pink decolourizes)"}],"nodes":[{"label":"Alkene","type":"starting_material"},{"label":"Markovnikov Halide","type":"product"},{"label":"Carbonyl Fragments","type":"product"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 13: Hydrocarbons. Sections 13.3-13.4, Pages 410-425.",
            sourceTier = 1,
            status = "published"
        ),
        ConceptContentEntity(
            id = "cc_chem_alkynes_acidity_polymerization",
            conceptId = "c_chem_alkynes_acidity_polymerization",
            version = 1,
            explanationSimple = "Alkynes contain carbon-carbon triple bonds (sp hybridized, 50% s-character). Terminal alkynes (e.g. ethyne, propyne) are weakly acidic and form metal acetylides with NaNH2 or Tollens' reagent. Alkynes undergo hydration (Kucherov's reaction using dilute H2SO4 and HgSO4) to form carbonyl compounds via enol intermediates, and undergo cyclic polymerization over red hot iron tubes to form benzene.",
            explanationStandard = """1. Acidity of Terminal Alkynes:
• sp Hybridized Carbon: 50% s-character (compared to 33% in sp² and 25% in sp³). Greater s-character holds bonding electrons closer to carbon nucleus, increasing electronegativity (sp > sp² > sp³).
• Order of Acidity: HC≡CH > CH₃-C≡CH ≫ CH₂=CH₂ > CH₃-CH₃.
• Reaction with Strong Bases:
  - Ethyne + NaNH₂ (in liq. NH₃) -> HC≡C⁻Na⁺ (Sodium acetylide) + NH₃(g).
  - Ethyne + 2Na (at 475 K) -> Na⁺⁻C≡C⁻Na⁺ + H₂(g) (liberates hydrogen).
• Diagnostic Tests for Terminal Alkynes (Distinguishing from Internal Alkynes and Alkenes):
  - Ammoniacal Cuprous Chloride [Cu(NH₃)₂]Cl: Terminal alkyne forms RED precipitate of Copper Acetylide (Cu₂C₂).
  - Ammoniacal Silver Nitrate (Tollens' Reagent, [Ag(NH₃)₂]NO₃): Terminal alkyne forms WHITE precipitate of Silver Acetylide (Ag₂C₂).
  - Internal alkynes (e.g. But-2-yne, CH₃-C≡C-CH₃) lack acidic acetylenic hydrogen and DO NOT give these tests!

2. Addition Reactions of Alkynes:
• Hydration of Alkynes (Kucherov Reaction):
  - Reagent: 40% dilute H₂SO₄ + 1% HgSO₄ at 333 K (60 °C).
  - Ethyne (HC≡CH) + H₂O -> [CH₂=CH-OH] (Vinyl alcohol, unstable enol) -> CH₃-CHO (Acetaldehyde, ONLY alkyne giving aldehyde!).
  - All other terminal and unsymmetrical alkynes (Propyne, But-1-yne) give KETONES:
    CH₃-C≡CH + H₂O -> [CH₃-C(OH)=CH₂] -> CH₃-CO-CH₃ (Acetone).
• Partial Reduction of Alkynes (Controlled Stereoselective Hydrogenation):
  - Lindlar's Catalyst (H₂ / Pd-CaCO₃ poisoned with quinoline or lead acetate): Gives CIS-Alkene via syn-addition (e.g. But-2-yne -> cis-But-2-ene).
  - Birch Reduction (Na / Liquid NH₃): Gives TRANS-Alkene via anti-addition (e.g. But-2-yne -> trans-But-2-ene).

3. Cyclic and Linear Polymerization:
• Cyclic Polymerization of Ethyne:
  - 3 HC≡CH passed through a Red Hot Iron Tube at 873 K -> Benzene (C₆H₆).
• Cyclic Polymerization of Propyne:
  - 3 CH₃-C≡CH (Red hot Fe tube, 873 K) -> 1,3,5-Trimethylbenzene (Mesitylene).
• Linear Polymerization: 2 HC≡CH (Cu₂Cl₂ + NH₄Cl) -> CH₂=CH-C≡CH (Vinylacetylene) -> + HCl -> Chloroprene (2-chlorobuta-1,3-diene, precursor of Neoprene synthetic rubber).""",
            explanationAdvanced = """Stereochemical Mechanics of Lindlar vs Birch Reduction:
• Lindlar Hydrogenation: Both hydrogen atoms are delivered simultaneously from the metal catalyst surface to the same side of the triple bond (syn-addition) -> Cis-alkene.
• Birch Reduction: Involves sequential single-electron transfers (SET) from sodium in liquid NH₃ forming a trans-radical anion intermediate that minimizes electron-pair repulsions -> Trans-alkene.""",
            analogy = "Terminal hydrogen on ethyne is like a loosely held coin in an open pocket: a strong magnet (NaNH2 base) easily snatches it away because the sp carbon holds its own electrons tightly.",
            examples = listOf(
                "Kucherov reaction of propyne: CH3-C≡CH + H2O (HgSO4/H2SO4) -> Acetone (CH3COCH3).",
                "Stereoselective reduction: But-2-yne with Lindlar catalyst gives cis-but-2-ene; with Na/liq. NH3 gives trans-but-2-ene."
            ),
            keyPoints = listOf(
                "Terminal alkynes are acidic due to 50% s-character of sp hybridized carbon.",
                "Tollens' reagent (white ppt Ag2C2) and Cu2Cl2 (red ppt Cu2C2) distinguish terminal from internal alkynes.",
                "Kucherov reaction (HgSO4/H2SO4): Ethyne gives acetaldehyde; all other alkynes give ketones.",
                "Lindlar's catalyst (Pd/CaCO3/quinoline) gives CIS-alkene; Birch reduction (Na/liq. NH3) gives TRANS-alkene.",
                "Ethyne passed through red hot iron tube at 873 K yields Benzene."
            ),
            commonMistakes = listOf(
                "Expecting propyne or but-1-yne to yield an aldehyde upon Kucherov hydration (ONLY ethyne gives an aldehyde; all other alkynes give ketones).",
                "Confusing Lindlar reduction product (cis-alkene) with Birch reduction product (trans-alkene)."
            ),
            misconceptions = listOf(
                "Misconception: All alkynes react with Tollens' reagent. Reality: Only TERMINAL alkynes (with -C≡C-H) react with Tollens' and ammoniacal Cu2Cl2.",
                "Misconception: Alkynes are more acidic than water. Reality: Water (pKa = 15.7) is more acidic than ethyne (pKa = 25); ethyne reacts with NaNH2, not with aqueous NaOH."
            ),
            visualSpec = """{"title":"Alkyne Reactions & Transformations","steps":[{"id":1,"name":"Terminal Acidity","desc":"HC≡CH + NaNH2 -> HC≡C-Na+; White ppt with Tollens'"},{"id":2,"name":"Kucherov Hydration","desc":"Hg2+/H+ -> Ethyne gives CH3CHO; Others give Ketones"},{"id":3,"name":"Stereoselective Reduction","desc":"Lindlar -> Cis-Alkene; Na/liq.NH3 -> Trans-Alkene"},{"id":4,"name":"Cyclic Polymerization","desc":"3 HC≡CH (Red hot Fe, 873 K) -> Benzene"}],"nodes":[{"label":"Terminal Alkyne","type":"starting_material"},{"label":"Cis/Trans Alkene","type":"product"},{"label":"Benzene","type":"cyclic_product"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 13: Hydrocarbons. Sections 13.4-13.5, Pages 425-435.",
            sourceTier = 1,
            status = "published"
        ),
        ConceptContentEntity(
            id = "cc_chem_aromaticity_huckel_rule",
            conceptId = "c_chem_aromaticity_huckel_rule",
            version = 1,
            explanationSimple = "Aromaticity confers exceptional thermodynamic stability and resistance to addition reactions. A species is aromatic if it satisfies four Hückel criteria: (1) Cyclic, (2) Planar, (3) Completely conjugated (continuous ring of p-orbitals), and (4) Contains (4n + 2) delocalized π-electrons (where n = 0, 1, 2, 3...; giving 2, 6, 10, 14, 18 π-electrons). Anti-aromatic species are cyclic, planar, fully conjugated with 4n π-electrons, and are exceptionally unstable.",
            explanationStandard = """1. Hückel's Rule of Aromaticity:
• Criterion 1: Cyclic ring system.
• Criterion 2: Planar geometry (all ring atoms must be sp² or sp hybridized so unhybridized p-orbitals align in parallel).
• Criterion 3: Complete cyclic conjugation (alternating double bonds, or p-orbitals containing carbocation, carbanion, or lone pair).
• Criterion 4: Hückel's Number: Contains (4n + 2) π-electrons, where n is a non-negative integer (n = 0 -> 2π; n = 1 -> 6π; n = 2 -> 10π; n = 3 -> 14π).

2. Classification of Cyclic Conjugated Systems:
• Aromatic Compounds: Satisfy all 4 criteria (cyclic, planar, conjugated, (4n+2)π e⁻).
  - High resonance energy, diamagnetic ring current, undergo substitution rather than addition.
  - Examples: Benzene (6π, n=1), Naphthalene (10π, n=2), Anthracene (14π, n=3), Cyclopropenyl cation (2π, n=0), Cyclopentadienyl anion (6π, n=1), Tropylium cation (6π, n=1), Pyridine (6π, lone pair outside π-system), Pyrrole (6π, lone pair in π-system), Furan & Thiophene (6π, one lone pair in π-system).
• Anti-Aromatic Compounds: Cyclic, planar, completely conjugated, BUT contain (4n) π-electrons (where n = 1 -> 4π; n = 2 -> 8π).
  - Highly unstable, paramagnetic ring current, prone to dimerization or distortion.
  - Examples: Cyclobutadiene (4π, n=1, rectangular distortion), Cyclopentadienyl cation (4π, n=1), Cyclopropenyl anion (4π, n=1).
• Non-Aromatic Compounds: Fail at least one of the basic criteria (non-cyclic, non-planar, or interrupted conjugation with sp³ carbon in ring).
  - Stability order: Aromatic > Non-Aromatic > Anti-Aromatic.
  - Cyclooctatetraene (COT, C₈H₈, 8π electrons): Escapes anti-aromaticity by puckering into a non-planar 'TUB SHAPE', rendering it NON-AROMATIC (behaves as normal polyene)!""",
            explanationAdvanced = """Annulenes & Conformational Strain in Aromaticity:
• [10]Annulene: Has 10π electrons (4n+2 with n=2) but is NON-AROMATIC because steric clash between internal hydrogens forces the ring out of planarity.
• [14]Annulene & [18]Annulene: Large enough rings to accommodate internal hydrogens without significant loss of planarity; both are AROMATIC (diamagnetic ring current observed in NMR).
• Azulene (C₁₀H₈): Non-benzenoid aromatic hydrocarbon (fused 7-membered and 5-membered rings) with 10π electrons; has a large dipole moment (1.0 D) due to charge separation into tropylium cation and cyclopentadienyl anion!""",
            analogy = "Aromaticity is like a closed architectural archway where key stones lock together seamlessly: 2, 6, or 10 stones create an indestructible arch (aromatic); 4 or 8 stones create an unstable structure prone to collapse (anti-aromatic).",
            examples = listOf(
                "Cyclopropenyl cation (C3H3⁺): Has 2π electrons (n=0) in a 3-membered ring -> exceptionally stable aromatic cation.",
                "Cyclooctatetraene (COT): Has 8π electrons but assumes a non-planar tub conformation -> Non-aromatic."
            ),
            keyPoints = listOf(
                "Aromatic criteria: Cyclic + Planar + Fully Conjugated + (4n+2)π electrons.",
                "Anti-aromatic criteria: Cyclic + Planar + Fully Conjugated + (4n)π electrons.",
                "Stability ranking: Aromatic > Non-Aromatic > Anti-Aromatic.",
                "Tropylium cation (7-ring, 6π) and Cyclopentadienyl anion (5-ring, 6π) are aromatic.",
                "Cyclooctatetraene (COT) adopts a tub-shape to escape anti-aromaticity (non-aromatic)."
            ),
            commonMistakes = listOf(
                "Classifying Cyclooctatetraene (COT) as anti-aromatic (it adopts a non-planar tub conformation and is NON-AROMATIC).",
                "Counting nitrogen's lone pair in Pyridine as part of the 6π system (pyridine's lone pair occupies an sp² orbital orthogonal to the π-system)."
            ),
            misconceptions = listOf(
                "Misconception: Any molecule with alternating double bonds is aromatic. Reality: It must be planar and contain (4n+2)π electrons (e.g. cyclobutadiene has alternating bonds but is anti-aromatic).",
                "Misconception: Heterocyclic nitrogen always contributes its lone pair to aromaticity. Reality: In pyridine the lone pair is outside the π-system, while in pyrrole it is inside."
            ),
            visualSpec = """{"title":"Hückel Rule & Aromatic Classification","steps":[{"id":1,"name":"Ring & Planarity Check","desc":"Cyclic, all ring atoms sp2/sp, planar"},{"id":2,"name":"Electron Count: (4n+2)π","desc":"2, 6, 10, 14 π-electrons -> AROMATIC (High stability)"},{"id":3,"name":"Electron Count: 4n π","desc":"4, 8, 12 π-electrons -> ANTI-AROMATIC (Unstable)"},{"id":4,"name":"Non-Planar Distortion","desc":"COT puckers into tub-shape -> NON-AROMATIC"}],"nodes":[{"label":"Aromatic (4n+2)π","type":"stable"},{"label":"Non-Aromatic (Interrupted/Non-planar)","type":"neutral"},{"label":"Anti-Aromatic (4n)π","type":"unstable"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 13: Hydrocarbons. Section 13.5, Pages 435-442.",
            sourceTier = 1,
            status = "published"
        ),
        ConceptContentEntity(
            id = "cc_chem_benzene_electrophilic_substitution",
            conceptId = "c_chem_benzene_electrophilic_substitution",
            version = 1,
            explanationSimple = "Arenes (aromatic hydrocarbons) preserve their aromatic stability by undergoing Electrophilic Aromatic Substitution (SEAr) rather than addition. The general mechanism involves: (1) Generation of electrophile (E+), (2) Attack of π-cloud to form resonance-stabilized Arenium ion (Wheland / σ-complex), and (3) Loss of proton (H+) to restore aromaticity. Major reactions include Nitration, Halogenation, Sulphonation, Friedel-Crafts Alkylation, and Acylation.",
            explanationStandard = """1. General Mechanism of Electrophilic Aromatic Substitution (SEAr):
• Step 1: Generation of Electrophile (E⁺): Lewis acid or Bronsted acid generates an electron-deficient active electrophile.
• Step 2: Formation of Arenium Ion (σ-complex / Wheland intermediate): Electrophile attacks the delocalized π-cloud; carbon becomes sp³ hybridized, interrupting aromaticity. The σ-complex is stabilized by resonance across ortho and para positions (slow, rate-determining step).
• Step 3: Deprotonation: Base abstracts the proton from sp³ carbon to regenerate the aromatic 6π ring (fast step).

2. Classic Electrophilic Aromatic Substitution Reactions:
• Nitration:
  - Reagent: Nitrating mixture = Conc. HNO₃ + Conc. H₂SO₄ (1:1 ratio) at 323-333 K.
  - Active Electrophile: Nitronium ion (NO₂⁺).
  - Role of H₂SO₄: Acts as an acid (proton donor) while HNO₃ acts as a BASE:
    HNO₃ + 2H₂SO₄ ⇌ NO₂⁺ + H₃O⁺ + 2HSO₄⁻.
• Halogenation (Chlorination / Bromination):
  - Reagent: Cl₂ or Br₂ with anhydrous Lewis acid (AlCl₃, FeCl₃, FeBr₃) in dark.
  - Active Electrophile: Chloronium ion (Cl⁺) / Bromonium ion (Br⁺) formed as [AlCl₄]⁻·Cl⁺.
• Sulphonation:
  - Reagent: Fuming sulphuric acid (Oleum, H₂S₂O₇ = H₂SO₄ + SO₃).
  - Active Electrophile: Neutral Sulfur Trioxide (SO₃) (polar electrophile with electron-deficient S). Reversible reaction.
• Friedel-Crafts Alkylation:
  - Reagent: Alkyl halide (R-X) + anhydrous AlCl₃.
  - Active Electrophile: Carbocation (R⁺).
  - Limitations: Carbocation rearrangements occur (e.g. 1-chloropropane gives isopropylbenzene / cumene as major product); Polyalkylation occurs (alkyl group activates the ring).
• Friedel-Crafts Acylation:
  - Reagent: Acyl halide (R-CO-Cl) or Acid Anhydride + anhydrous AlCl₃.
  - Active Electrophile: Acylium ion (R-C⁺=O ↔ R-C≡O⁺, resonance stabilized, does NOT rearrange!).
  - Product: Aromatic ketone (e.g. Acetophenone from CH₃COCl + Benzene). Monosubstitution only (acyl group deactivates ring against further attack).
  - Clemmensen / Wolff-Kishner reduction of acyl product yields pure straight-chain alkylbenzene without rearrangement!

3. Directive Influence of Substituents:
• Activating & Ortho/Para Directing (+M > -I or +I/hyperconjugation):
  - -O⁻, -NH₂, -NHR, -OH, -OR, -NHCOR, -CH₃, -C₂H₅.
• Deactivating & Meta Directing (-M and -I):
  - -NO₂, -CN, -COOH, -COOR, -CHO, -COR, -SO₃H, -CCl₃.
• Halogen Anomaly (-F, -Cl, -Br, -I):
  - Deactivating (overall rate slower than benzene due to strong -I effect).
  - Ortho/Para Directing (lone pair +M resonance stabilizes the σ-complex preferentially at ortho and para positions).""",
            explanationAdvanced = """Why Strongly Deactivated Rings & Anilines Fail Friedel-Crafts Reactions:
• Severely deactivated rings containing strong -M meta-directing groups (e.g. Nitrobenzene, Benzoic acid, Benzaldehyde) DO NOT undergo Friedel-Crafts alkylation or acylation because the ring π-cloud is too electron-deficient to attack R⁺/RCO⁺.
• Aniline (C₆H₅NH₂) fails Friedel-Crafts because the basic amino group (-NH₂) forms an acid-base Lewis adduct with anhydrous AlCl₃ catalyst (-N⁺H₂-Al⁻Cl₃), creating a powerful -I and -M deactivating group!""",
            analogy = "Electrophilic aromatic substitution is like a fortress under siege: an attacker (E+) breaks in temporarily disrupting castle life (arenium ion), but the guards throw out an old servant (H+) to reseal the fortress walls (aromatic ring) intact.",
            examples = listOf(
                "Nitration electrophile: In conc. HNO3 + conc. H2SO4, HNO3 acts as a base and accepts a proton to generate NO2⁺.",
                "Friedel-Crafts with 1-chloropropane: Yields Cumene (isopropylbenzene) as major product due to 1,2-hydride shift of 1° to 2° carbocation."
            ),
            keyPoints = listOf(
                "Electrophiles: Nitration -> NO2⁺; Halogenation -> Cl⁺/Br⁺; Sulphonation -> SO3; FC Acylation -> R-C⁺=O.",
                "In nitrating mixture (HNO3 + H2SO4), HNO3 acts as a Brønsted BASE.",
                "Friedel-Crafts alkylation suffers from carbocation rearrangement and polyalkylation.",
                "Friedel-Crafts acylation does NOT rearrange and gives monoacylated product.",
                "Nitrobenzene and Aniline do NOT undergo Friedel-Crafts reactions.",
                "Halobenzenes are deactivating (-I) but ortho/para directing (+M)."
            ),
            commonMistakes = listOf(
                "Assuming HNO3 acts as an acid in nitration (it acts as a base accepting H+ from H2SO4 to form NO2⁺).",
                "Expecting 1-chloropropane to yield 1-propylbenzene in Friedel-Crafts alkylation (it rearranges to isopropylbenzene).",
                "Attempting to carry out Friedel-Crafts reaction on nitrobenzene or aniline (fails completely)."
            ),
            misconceptions = listOf(
                "Misconception: Sulphonation uses HSO3⁺ as electrophile. Reality: The active electrophile in sulphonation is neutral SO3.",
                "Misconception: All ortho/para directors activate the benzene ring. Reality: Halogens (-Cl, -Br) are ortho/para directors that DEACTIVATE the ring."
            ),
            visualSpec = """{"title":"Arenes Electrophilic Aromatic Substitution","steps":[{"id":1,"name":"Generate Electrophile","desc":"HNO3+H2SO4 -> NO2+; RCOCl+AlCl3 -> RCO+"},{"id":2,"name":"Form Arenium Ion","desc":"Electrophile attacks π-cloud -> Wheland σ-complex (Slow RDS)"},{"id":3,"name":"Regenerate Aromaticity","desc":"Base removes H+ -> Substituted Benzene (Fast)"},{"id":4,"name":"FC Limitations","desc":"Nitrobenzene & Aniline FAIL Friedel-Crafts"}],"nodes":[{"label":"Benzene","type":"starting_material"},{"label":"Arenium σ-Complex","type":"intermediate"},{"label":"Substituted Arene","type":"product"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 13: Hydrocarbons. Section 13.5, Pages 442-452.",
            sourceTier = 1,
            status = "published"
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        QuestionEntity(
            id = "q_chem_hydro_1",
            conceptId = "c_chem_benzene_electrophilic_substitution",
            difficulty = "Medium",
            prompt = "In the nitration of benzene using a mixture of concentrated HNO3 and concentrated H2SO4, what is the role of Nitric Acid (HNO3)?",
            explanation = "In the nitrating mixture (conc. HNO3 + conc. H2SO4):\n• Sulfuric acid (H2SO4) is a stronger acid than nitric acid (HNO3) and donates a proton to HNO3.\n• Nitric acid acts as a Brønsted-Lowry BASE by accepting a proton on its hydroxyl group:\nHNO3 + H2SO4 ⇌ H2O⁺-NO2 + HSO4⁻\n• The protonated nitric acid then loses a water molecule to generate the active electrophile, the Nitronium ion (NO2⁺):\nH2O⁺-NO2 ⇌ NO2⁺ + H2O\n• H2O + H2SO4 ⇌ H3O⁺ + HSO4⁻\nOverall: HNO3 + 2H2SO4 ⇌ NO2⁺ + H3O⁺ + 2HSO4⁻.\nThus, Nitric Acid acts as a BASE in this reaction.",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_hydro_1_a", questionId = "q_chem_hydro_1", label = "A", text = "It acts as a Base (proton acceptor)", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_hydro_1_b", questionId = "q_chem_hydro_1", label = "B", text = "It acts as an Acid (proton donor)", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_hydro_1_c", questionId = "q_chem_hydro_1", label = "C", text = "It acts as a Reducing agent", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_hydro_1_d", questionId = "q_chem_hydro_1", label = "D", text = "It acts as a Catalyst", isCorrect = false)
        ),

        QuestionEntity(
            id = "q_chem_hydro_2",
            conceptId = "c_chem_alkenes_markovnikov_anti_ozonolysis",
            difficulty = "Medium",
            prompt = "An alkene 'X' (C6H12) upon reductive ozonolysis with O3 followed by Zn/H2O gives an equimolar mixture of Acetone (Propan-2-one) and Propanal. What is the structural formula and IUPAC name of alkene 'X'?",
            explanation = "1. Reductive ozonolysis cleaves the C=C double bond to yield carbonyl compounds.\n2. The products obtained are:\n• Acetone: CH3-C(=O)-CH3\n• Propanal: O=CH-CH2-CH3\n3. To deduce the structure of alkene 'X', align the two carbonyl groups and remove the oxygen atoms, connecting the carbonyl carbons by a double bond:\nCH3-C(CH3)=O + O=CH-CH2-CH3  =>  CH3-C(CH3)=CH-CH2-CH3\n4. Numbering the longest 5-carbon chain from the left to give the double bond the lowest locant (C2):\nC1(H3)-C2(CH3)=C3H-C4H2-C5H3\n5. IUPAC Name: 2-Methylpent-2-ene.",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_hydro_2_a", questionId = "q_chem_hydro_2", label = "A", text = "2-Methylpent-2-ene", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_hydro_2_b", questionId = "q_chem_hydro_2", label = "B", text = "Hex-2-ene", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_hydro_2_c", questionId = "q_chem_hydro_2", label = "C", text = "3-Methylpent-2-ene", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_hydro_2_d", questionId = "q_chem_hydro_2", label = "D", text = "2,3-Dimethylbut-2-ene", isCorrect = false)
        ),

        QuestionEntity(
            id = "q_chem_hydro_3",
            conceptId = "c_chem_alkynes_acidity_polymerization",
            difficulty = "Hard",
            prompt = "Which of the following reaction sequences correctly converts But-2-yne into trans-But-2-ene and cis-But-2-ene, respectively?",
            explanation = "1. Reduction of an internal alkyne (But-2-yne, CH3-C≡C-CH3) using Sodium in liquid Ammonia (Na / liq. NH3, Birch reduction) proceeds via anti-addition through a trans-radical anion intermediate, yielding trans-But-2-ene.\n2. Reduction of But-2-yne using Hydrogen in the presence of Lindlar's catalyst (Pd / CaCO3 deactivated with Quinoline) proceeds via syn-addition on the catalyst surface, yielding cis-But-2-ene.\nTherefore: Na/liq. NH3 yields trans-But-2-ene; H2/Lindlar catalyst yields cis-But-2-ene.",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_hydro_3_a", questionId = "q_chem_hydro_3", label = "A", text = "Na / liq. NH3 for trans-isomer; H2 / Pd-CaCO3 (Lindlar catalyst) for cis-isomer", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_hydro_3_b", questionId = "q_chem_hydro_3", label = "B", text = "H2 / Lindlar catalyst for trans-isomer; Na / liq. NH3 for cis-isomer", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_hydro_3_c", questionId = "q_chem_hydro_3", label = "C", text = "H2 / Pt for trans-isomer; H2 / Ni at 200 °C for cis-isomer", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_hydro_3_d", questionId = "q_chem_hydro_3", label = "D", text = "Zn / HCl for trans-isomer; LiAlH4 for cis-isomer", isCorrect = false)
        ),

        QuestionEntity(
            id = "q_chem_hydro_4",
            conceptId = "c_chem_aromaticity_huckel_rule",
            difficulty = "Medium",
            prompt = "Why is Cyclooctatetraene (C8H8) NOT anti-aromatic, despite having 8 π-electrons in a closed ring?",
            explanation = "1. For a compound to be anti-aromatic, it must be cyclic, completely conjugated, possess (4n) π-electrons, AND BE PLANAR.\n2. In a flat planar geometry, Cyclooctatetraene (COT) with 8 π-electrons (4n with n=2) would experience extreme anti-aromatic electronic destabilization and angle strain.\n3. To avoid anti-aromaticity, COT flexes and puckers into a NON-PLANAR 'TUB-SHAPED' conformation.\n4. Because it is non-planar, p-orbital overlap is broken and it behaves as a normal, non-aromatic conjugated polyene (NON-AROMATIC, not anti-aromatic).",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_hydro_4_a", questionId = "q_chem_hydro_4", label = "A", text = "It adopts a non-planar tub-shaped conformation, making it non-aromatic", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_hydro_4_b", questionId = "q_chem_hydro_4", label = "B", text = "It has (4n + 2) π-electrons making it aromatic", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_hydro_4_c", questionId = "q_chem_hydro_4", label = "C", text = "It is an inorganic compound", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_hydro_4_d", questionId = "q_chem_hydro_4", label = "D", text = "It contains sp³ carbons in its principal ring", isCorrect = false)
        ),

        QuestionEntity(
            id = "q_chem_hydro_5",
            conceptId = "c_chem_alkanes_conformations_reactions",
            difficulty = "Medium",
            prompt = "What is the correct increasing order of stability for the various conformations of n-butane around its C2-C3 bond?",
            explanation = "Around the C2-C3 bond of n-butane (CH3-CH2-CH2-CH3):\n1. Fully Eclipsed (θ = 0°): Methyl groups eclipse each other; maximum steric hindrance and torsional strain -> LEAST STABLE.\n2. Partially Eclipsed (θ = 120°): Methyl groups eclipse hydrogens; high torsional and moderate steric strain.\n3. Gauche Conformation (θ = 60°): Methyl groups are 60° apart; no torsional strain, but has steric gauche crowding (+3.8 kJ/mol above anti).\n4. Anti-conformation (θ = 180°): Methyl groups are on opposite sides; zero steric crowding, staggered -> MOST STABLE.\nIncreasing order of stability:\nFully Eclipsed < Partially Eclipsed < Gauche < Anti.",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_hydro_5_a", questionId = "q_chem_hydro_5", label = "A", text = "Fully Eclipsed < Partially Eclipsed < Gauche < Anti", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_hydro_5_b", questionId = "q_chem_hydro_5", label = "B", text = "Anti < Gauche < Partially Eclipsed < Fully Eclipsed", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_hydro_5_c", questionId = "q_chem_hydro_5", label = "C", text = "Fully Eclipsed < Gauche < Partially Eclipsed < Anti", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_hydro_5_d", questionId = "q_chem_hydro_5", label = "D", text = "Gauche < Fully Eclipsed < Partially Eclipsed < Anti", isCorrect = false)
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_chem_alkanes_conformations_reactions",
            toConceptId = "c_chem_alkenes_markovnikov_anti_ozonolysis",
            relationType = "PREREQUISITE",
            note = "Alkane elimination and free radical concepts provide foundation for alkene additions."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_alkenes_markovnikov_anti_ozonolysis",
            toConceptId = "c_chem_alkynes_acidity_polymerization",
            relationType = "PREREQUISITE",
            note = "Electrophilic additions across double bonds extend directly to triple bonds in alkynes."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_alkynes_acidity_polymerization",
            toConceptId = "c_chem_aromaticity_huckel_rule",
            relationType = "PREREQUISITE",
            note = "Cyclic trimerization of ethyne into benzene introduces aromatic ring stabilization."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_aromaticity_huckel_rule",
            toConceptId = "c_chem_benzene_electrophilic_substitution",
            relationType = "PREREQUISITE",
            note = "Hückel aromatic stability explains why benzene undergoes substitution (SEAr) rather than addition."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_chem_alkanes_conformations_reactions",
            category = "FACT",
            statement = "The staggered conformation of ethane is 12.55 kJ/mol more stable than the eclipsed conformation due to absence of torsional strain.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 13 Section 13.2 Page 406",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_alkenes_markovnikov_anti_ozonolysis",
            category = "EXCEPTION",
            statement = "The peroxide effect (anti-Markovnikov addition) is observed ONLY with HBr and fails for HF, HCl, and HI because both radical propagation steps are exothermic only for HBr.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 13 Section 13.3 Page 418",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_alkynes_acidity_polymerization",
            category = "FACT",
            statement = "Ethyne reacts with ammoniacal cuprous chloride to give a red precipitate and with ammoniacal silver nitrate to give a white precipitate, while but-2-yne does not.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 13 Section 13.4 Page 428",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_aromaticity_huckel_rule",
            category = "EXCEPTION",
            statement = "Cyclooctatetraene (C8H8) is non-planar and adopts a tub-shape to escape anti-aromaticity, behaving as a non-aromatic polyene.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 13 Section 13.5 Page 438",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_benzene_electrophilic_substitution",
            category = "FACT",
            statement = "In the nitration of benzene, concentrated HNO3 acts as a Brønsted base by accepting a proton from concentrated H2SO4 to generate the active NO2+ electrophile.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 13 Section 13.5 Page 446",
            isVerified = true
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_chem_alkanes_conformations_reactions",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Alkanes & Conformations",
            coreContent = "• Wurtz: 2RX + 2Na -> R-R (even symmetrical alkanes; methane cannot be made).\n• Kolbe electrolysis: R-R + CO2 at anode, H2 at cathode (basic solution).\n• Ethane: Staggered is 12.55 kJ/mol more stable than Eclipsed.\n• n-Butane: Anti > Gauche > Part. Eclipsed > Fully Eclipsed.",
            highYieldPoints = listOf(
                "Ethylene glycol gauche form is most stable due to intramolecular H-bonding.",
                "Bromination is highly regioselective for 3° hydrogens (1600:1)."
            ),
            trapsToAvoid = listOf(
                "Do not try to make methane by Wurtz or Kolbe methods."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 13 Pages 396-410",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_alkenes_markovnikov_anti_ozonolysis",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Alkene Addition & Ozonolysis",
            coreContent = "• Markovnikov: Electrophile adds first -> more stable carbocation.\n• Peroxide effect (Anti-Markovnikov) is ONLY for HBr.\n• Reductive ozonolysis (O3, Zn/H2O): Cleaves C=C into aldehydes and ketones.\n• Baeyer's reagent: Cold dil. alk. KMnO4 gives syn-glycols (pink disappears).",
            highYieldPoints = listOf(
                "CAR rule: Cis + Anti addition -> Racemic mixture.",
                "TAM rule: Trans + Anti addition -> Meso compound."
            ),
            trapsToAvoid = listOf(
                "Never apply peroxide effect to HCl or HI."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 13 Pages 410-425",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_alkynes_acidity_polymerization",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Alkynes & Kucherov Hydration",
            coreContent = "• Acidity: sp (50% s-character) makes terminal alkynes acidic.\n• Red ppt with Cu2Cl2; White ppt with Tollens' reagent.\n• Kucherov (HgSO4/H2SO4): Ethyne -> Acetaldehyde; all other alkynes -> Ketones.\n• Lindlar (Pd/CaCO3) -> Cis-alkene; Na/liq. NH3 -> Trans-alkene.\n• 3 Ethyne (Red hot Fe, 873 K) -> Benzene.",
            highYieldPoints = listOf(
                "Internal alkynes (but-2-yne) do not react with Tollens' reagent.",
                "Propyne trimerization gives Mesitylene (1,3,5-trimethylbenzene)."
            ),
            trapsToAvoid = listOf(
                "Only ethyne gives aldehyde on hydration; propyne gives acetone."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 13 Pages 425-435",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_aromaticity_huckel_rule",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Hückel Rule of Aromaticity",
            coreContent = "• Criteria: Cyclic + Planar + Fully conjugated + (4n+2)π electrons.\n• Aromatic: 2, 6, 10, 14, 18 π-electrons (super stable).\n• Anti-Aromatic: Cyclic, planar, conjugated with 4n π-electrons (unstable).\n• Stability: Aromatic > Non-Aromatic > Anti-Aromatic.\n• COT (8π) is tub-shaped and Non-Aromatic.",
            highYieldPoints = listOf(
                "Tropylium cation (7-ring, 6π) and Cyclopentadienyl anion (5-ring, 6π) are aromatic.",
                "Azulene is a 10π non-benzenoid aromatic with a large dipole moment."
            ),
            trapsToAvoid = listOf(
                "Cyclooctatetraene is NON-AROMATIC, not anti-aromatic."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 13 Pages 435-442",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_benzene_electrophilic_substitution",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Arenes & Electrophilic Substitution",
            coreContent = "• Nitration: Conc HNO3 + conc H2SO4 -> NO2+ (HNO3 acts as base).\n• Sulphonation: SO3 is the active electrophile.\n• FC Alkylation: Carbocation rearranges; Polyalkylation occurs.\n• FC Acylation: RCO+ does NOT rearrange; gives mono-ketone.\n• Nitrobenzene & Aniline FAIL Friedel-Crafts reactions.",
            highYieldPoints = listOf(
                "Halobenzenes are deactivating (-I > +M) yet ortho/para directing (+M).",
                "Cumene (isopropylbenzene) forms from 1-chloropropane via 1,2-hydride shift."
            ),
            trapsToAvoid = listOf(
                "Do not assume HNO3 is an acid in nitration mixture; it acts as a base."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 13 Pages 442-452",
            readTimeSeconds = 30
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_chem_hydro_1",
            conceptId = "c_chem_benzene_electrophilic_substitution",
            examName = "NEET-UG",
            examYear = "2016",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2016 Phase-I Question 64",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_chem_hydro_2",
            conceptId = "c_chem_alkenes_markovnikov_anti_ozonolysis",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2020 Official Paper Code G1 Question 82",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_chem_hydro_3",
            conceptId = "c_chem_alkynes_acidity_polymerization",
            examName = "NEET-UG",
            examYear = "2018",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2018 Official Paper Question 88",
            verificationStatus = "VERIFIED"
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_chem_benzene_electrophilic_substitution",
            sourceType = "NCERT",
            sourceTitle = "NCERT Chemistry Class XI",
            chapter = "Hydrocarbons",
            section = "13.5",
            page = "Page 446",
            sourceReference = "NCERT Chemistry Class XI Part 2, Chapter 13, Section 13.5",
            evidenceText = "In the nitration mixture, nitric acid acts as a base by accepting a proton from sulfuric acid to generate the electrophile nitronium ion (NO2+).",
            evidenceStatus = "VERIFIED",
            verifiedBy = "Lead Chemistry SME",
            confidence = 0.99
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_chem_benzene_electrophilic_substitution",
            claimText = "In nitration of benzene, HNO3 functions as a Brønsted base accepting a proton from H2SO4 to form the NO2+ electrophile.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 446"
        )
    )
}

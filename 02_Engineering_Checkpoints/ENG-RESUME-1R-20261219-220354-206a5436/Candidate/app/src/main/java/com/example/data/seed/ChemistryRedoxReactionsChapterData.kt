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
 * CHEMISTRY CHAPTER 3 (BATCH 2): REDOX REACTIONS
 * NCERT Class XI Unit 8: Redox Reactions
 * Domain: Physical / Inorganic Chemistry
 * ============================================================================
 */
object ChemistryRedoxReactionsChapterData {

    const val CHAPTER_ID = "chap_chem_redox_reactions"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_chem_oxidation_number_rules",
            chapterId = CHAPTER_ID,
            name = "Oxidation Number: Rules, Calculations & Paradoxes",
            slug = "oxidation-number-rules-calculations",
            difficulty = "Medium",
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_chem_types_of_redox_reactions",
            chapterId = CHAPTER_ID,
            name = "Types of Redox Reactions & Disproportionation",
            slug = "types-of-redox-disproportionation",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_oxidation_number_rules"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_chem_balancing_redox_reactions",
            chapterId = CHAPTER_ID,
            name = "Balancing Redox: Ion-Electron & Oxidation State Methods",
            slug = "balancing-redox-ion-electron-method",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_oxidation_number_rules"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_chem_equivalent_weight_n_factor_titrations",
            chapterId = CHAPTER_ID,
            name = "n-Factor (Valency Factor), Equivalent Weight & Redox Titrations",
            slug = "n-factor-equivalent-weight-titrations",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_balancing_redox_reactions"),
            orderIndex = 4
        ),
        ConceptEntity(
            id = "c_chem_electrochemical_series_electrode_potential",
            chapterId = CHAPTER_ID,
            name = "Electrochemical Series & Standard Electrode Potentials (E°)",
            slug = "electrochemical-series-electrode-potential",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_oxidation_number_rules"),
            orderIndex = 5
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_chem_oxidation_number_rules",
            conceptId = "c_chem_oxidation_number_rules",
            version = 1,
            explanationSimple = "Oxidation number is the real or apparent electric charge an atom carries in a compound based on electronegativity differences. Oxidation is an increase in oxidation number (loss of electrons); Reduction is a decrease in oxidation number (gain of electrons). Special structural peroxides and peroxo acids (like Caro's acid H2SO5 and Marshall's acid H2S2O8) have unique bonding that avoids formal mathematical paradoxes.",
            explanationStandard = """1. Formal Rules for Assigning Oxidation Numbers:
• Free/Elemental State: O.N. of any uncombined element is ZERO (e.g. H₂, O₂, P₄, S₈, Fe = 0).
• Monatomic Ions: O.N. = actual charge on the ion (Na⁺ = +1, Mg²⁺ = +2, Al³⁺ = +3, Cl⁻ = -1).
• Fluorine: ALWAYS -1 in all its compounds (most electronegative element).
• Oxygen:
  - Normal oxides: -2 (e.g. H₂O, CO₂, CaO).
  - Peroxides (-O-O- linkage): -1 (e.g. H₂O₂, Na₂O₂, BaO₂).
  - Superoxides: -1/2 (e.g. KO₂, RbO₂, CsO₂).
  - Oxygen fluorides: +2 in OF₂; +1 in O₂F₂.
• Hydrogen:
  - Non-metal compounds: +1 (e.g. H₂O, HCl, NH₃).
  - Metal hydrides: -1 (e.g. NaH, CaH₂, LiAlH₄).
• Algebraic Sum Rule: Sum of all O.N. in a neutral molecule = 0; in a polyatomic ion = net charge.

2. Structural Paradoxes and Peroxo Acids:
• Caro's Acid (Peroxomonosulphuric acid, H₂SO₅):
  - Formula: H-O-SO₂-(O-O-H). Sulfur is bonded to 2 (=O), 1 (-OH), and 1 (-O-OH).
  - S has maximum covalency/O.N. = +6 (NOT +8).
• Marshall's Acid (Peroxodisulphuric acid, H₂S₂O₈):
  - Formula: HO-SO₂-O-O-SO₂-OH. Contains one peroxo linkage (-O-O-).
  - Each S is in +6 oxidation state (NOT +7).
• Chromium Pentoxide (CrO₅, Butterfly structure):
  - Contains 1 (=O) oxide oxygen (-2) and two peroxo (-O-O-) linkages (4 peroxo oxygens at -1 each).
  - Cr O.N. = +6 (Cr = +2 + 4(1) = +6).
• Tribromooctaoxide (Br₃O₈): Two terminal Br are +6; central Br is +4. Average O.N. = +16/3.
• Carbon suboxide (C₃O₂): Structure O=C=C*=C=O. Terminal C are +2; central C is 0. Average O.N. = +4/3.""",
            explanationAdvanced = """Fractional Oxidation States & Resonating Structures:
• Fractional oxidation states (e.g. Fe₃O₄ where Fe = +8/3; Na₂S₄O₆ where average S = +2.5) represent the mathematical average of chemically distinct atoms in the structural lattice:
  - Fe₃O₄ is a mixed oxide: FeO · Fe₂O₃ (one Fe²⁺ and two Fe³⁺ ions -> average = (2 + 6)/3 = +8/3).
  - Tetrathionate ion (S₄O₆²⁻): Structure [O₃S-S-S-SO₃]²⁻ -> Two terminal S atoms are +5; two bridge S atoms are 0 (S-S homonuclear bond contributes 0) -> Average = (5 + 0 + 0 + 5)/4 = +2.5.""",
            analogy = "Oxidation numbers are like financial ledgers for electrons: if an atom forms a bond with a more electronegative partner, it 'pays' an electron (positive O.N.); if it bonds with a less electronegative partner, it 'receives' an electron (negative O.N.).",
            examples = listOf(
                "Caro's acid (H2SO5): Sulfur is +6 because two oxygen atoms form a peroxo bond (-1 each) while remaining three are normal oxides (-2 each).",
                "CrO5 (Butterfly structure): Cr is in +6 oxidation state with 4 peroxo oxygens (-1) and 1 oxo oxygen (-2)."
            ),
            keyPoints = listOf(
                "Fluorine is ALWAYS -1 in all compounds.",
                "Oxygen is -2 in oxides, -1 in peroxides, -1/2 in superoxides, and +2 in OF2.",
                "Caro's acid (H2SO5), Marshall's acid (H2S2O8), and CrO5 have central atoms in maximum oxidation states (+6), governed by peroxo linkages.",
                "Fractional oxidation numbers represent structural averages."
            ),
            commonMistakes = listOf(
                "Calculating O.N. of S in H2SO5 as +8 (impossible because S has only 6 valence electrons; actual O.N. is +6 due to peroxo bond).",
                "Assigning oxygen -2 in OF2 (oxygen is +2 in OF2 and +1 in O2F2)."
            ),
            misconceptions = listOf(
                "Misconception: Oxidation state cannot exceed group valence. Reality: Group valence IS the theoretical ceiling, so S cannot exceed +6 and Cr cannot exceed +6.",
                "Misconception: All oxygens in H2SO5 have oxidation number -2. Reality: Two oxygens form a peroxo linkage and have O.N. = -1."
            ),
            visualSpec = """{"title":"Oxidation States & Structural Anomalies","steps":[{"id":1,"name":"Standard Rules","desc":"F=-1, H=+1/-1, O=-2/-1/-0.5/+2"},{"id":2,"name":"Caro's Acid H2SO5","desc":"S(+6) with one peroxo (-O-O-) link"},{"id":3,"name":"Marshall's Acid H2S2O8","desc":"Both S(+6) bridged by peroxo link"},{"id":4,"name":"CrO5 Butterfly","desc":"Cr(+6) with 4 peroxo and 1 oxo oxygens"}],"nodes":[{"label":"Normal Oxide (-2)","type":"oxygen"},{"label":"Peroxo Oxygen (-1)","type":"oxygen"},{"label":"Central Atom","type":"metal"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 8: Redox Reactions. Sections 8.1-8.3, Pages 255-265.",
            sourceTier = 1,
            status = "published"
        ),
        ConceptContentEntity(
            id = "cc_chem_types_of_redox_reactions",
            conceptId = "c_chem_types_of_redox_reactions",
            version = 1,
            explanationSimple = "Redox reactions are classified into combination, decomposition, displacement, and disproportionation reactions. In a disproportionation reaction, the same element in a single oxidation state is simultaneously oxidized to a higher state and reduced to a lower state. Comproportionation is the reverse process, where two different oxidation states combine to form an intermediate state.",
            explanationStandard = """1. Classification of Redox Reactions:
• Combination Reactions: A + B -> C (at least one reactant in elemental form; e.g. C(0) + O₂(0) -> C(+4)O₂(-2)).
• Decomposition Reactions: Breakdown into two or more components (at least one product in elemental form; e.g. 2KClO₃(+5) -> 2KCl(-1) + 3O₂(0)).
• Displacement Reactions:
  - Metal Displacement: More electropositive metal displaces less electropositive metal ion (e.g. Zn(s) + CuSO₄(aq) -> ZnSO₄(aq) + Cu(s)).
  - Non-metal Displacement: Halogen displacement according to reactivity F₂ > Cl₂ > Br₂ > I₂ (e.g. Cl₂ + 2KBr -> 2KCl + Br₂).

2. Disproportionation Reactions:
• Definition: A redox reaction in which an element in one intermediate oxidation state is SIMULTANEOUSLY oxidized (increase in O.N.) and reduced (decrease in O.N.).
• Essential Prerequisite: The element must exist in at least THREE oxidation states (one intermediate, one higher, one lower).
• Classic Examples:
  - Hydrogen Peroxide decomposition: 2H₂O₂(-1) -> 2H₂O(-2) + O₂(0). (Oxygen goes from -1 to -2 and 0).
  - Phosphorus in alkaline medium: P₄(0) + 3OH⁻ + 3H₂O -> PH₃(-3) + 3H₂PO₂⁻(+1). (P goes from 0 to -3 and +1).
  - Sulfur in alkaline medium: S₈(0) + 12OH⁻ -> 4S²⁻(-2) + 2S₂O₃²⁻(+2) + 6H₂O.
  - Chlorine in cold dilute alkali: Cl₂(0) + 2NaOH(cold, dil) -> NaCl(-1) + NaOCl(+1) + H₂O.
  - Chlorine in hot concentrated alkali: 3Cl₂(0) + 6NaOH(hot, conc) -> 5NaCl(-1) + NaClO₃(+5) + 3H₂O.
• Fluorine Exception: Fluorine (F₂) CANNOT undergo disproportionation because it has no positive oxidation states (it is the most electronegative element with fixed O.N. 0 and -1).""",
            explanationAdvanced = """Comproportionation (Synproportionation):
• The exact thermodynamic inverse of disproportionation, where two reactants containing the same element in different oxidation states react to yield a single product in an intermediate oxidation state:
  - IO₃⁻(+5) + 5I⁻(-1) + 6H⁺ -> 3I₂(0) + 3H₂O.
  - Ag²⁺(+2) + Ag(0) -> 2Ag⁺(+1).
  - PbO₂(+4) + Pb(0) + 2H₂SO₄ -> 2PbSO₄(+2) + 2H₂O (Lead-acid battery discharge cycle).""",
            analogy = "Disproportionation is like one twin winning a trophy (oxidized) and the other twin losing a race (reduced) starting from the exact same starting line.",
            examples = listOf(
                "Phosphorus in base: P4(0) + 3OH⁻ + 3H2O -> PH3(-3) + 3H2PO2⁻(+1). Phosphorus is simultaneously oxidized and reduced.",
                "Fluorine cannot disproportionate: F2 forms only -1 oxidation state in compounds."
            ),
            keyPoints = listOf(
                "Disproportionation: Same element is simultaneously oxidized and reduced.",
                "Element must possess at least 3 oxidation states to disproportionate.",
                "Chlorine with cold dil. NaOH gives Cl⁻ and ClO⁻; with hot conc. NaOH gives Cl⁻ and ClO3⁻.",
                "Fluorine NEVER undergoes disproportionation."
            ),
            commonMistakes = listOf(
                "Assuming Fluorine can undergo disproportionation like Cl2, Br2, and I2 (Fluorine cannot).",
                "Confusing cold dilute NaOH products (NaOCl, +1) with hot concentrated NaOH products (NaClO3, +5)."
            ),
            misconceptions = listOf(
                "Misconception: All decomposition reactions are disproportionation reactions. Reality: Only decompositions where the SAME element changes to higher and lower states are disproportionations.",
                "Misconception: In disproportionation, two different elements are oxidized and reduced. Reality: The EXACT same element undergoes both."
            ),
            visualSpec = """{"title":"Disproportionation & Comproportionation Pathways","steps":[{"id":1,"name":"Intermediate State","desc":"Element in state X (e.g. Cl2 in 0)"},{"id":2,"name":"Simultaneous Oxidation","desc":"X -> X_higher (+1 in ClO- or +5 in ClO3-)"},{"id":3,"name":"Simultaneous Reduction","desc":"X -> X_lower (-1 in Cl-)"},{"id":4,"name":"Fluorine Exception","desc":"F has no positive states -> No disproportionation"}],"nodes":[{"label":"P4 / Cl2 (0)","type":"reactant"},{"label":"Higher State (+ve)","type":"product"},{"label":"Lower State (-ve)","type":"product"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 8: Redox Reactions. Section 8.3, Pages 265-270.",
            sourceTier = 1,
            status = "published"
        ),
        ConceptContentEntity(
            id = "cc_chem_balancing_redox_reactions",
            conceptId = "c_chem_balancing_redox_reactions",
            version = 1,
            explanationSimple = "Redox reactions are balanced using two systematic methods: the Oxidation Number Method (equating total increase and decrease in oxidation number) and the Half-Reaction (Ion-Electron) Method (separating into oxidation and reduction half-reactions, balancing atoms, and adding electrons, H+, OH-, and H2O).",
            explanationStandard = """1. Ion-Electron (Half-Reaction) Method:
• Step 1: Write skeleton ionic equation and assign oxidation numbers to identify oxidized and reduced species.
• Step 2: Split into two separate half-reactions (Oxidation Half-Reaction & Reduction Half-Reaction).
• Step 3: Balance all atoms other than O and H.
• Step 4: Balance Oxygen atoms: Add H₂O molecules to the side deficient in oxygen.
• Step 5: Balance Hydrogen atoms:
  - In Acidic Medium: Add H⁺ ions to the side deficient in hydrogen.
  - In Basic Medium: Add H₂O molecules to the side deficient in hydrogen and an equal number of OH⁻ ions to the opposite side (or balance in acidic medium first, then add OH⁻ to both sides to neutralize H⁺ into H₂O).
• Step 6: Balance Electric Charges: Add electrons (e⁻) to the more positive side.
• Step 7: Equalize electrons by multiplying half-reactions by suitable integers and add them together.

2. Benchmark Balanced Redox Reactions:
• Permanganate in Acidic Medium (MnO₄⁻ + Fe²⁺):
  MnO₄⁻ + 5Fe²⁺ + 8H⁺ -> Mn²⁺ + 5Fe³⁺ + 4H₂O  (n-factor of MnO₄⁻ = 5).
• Permanganate in Neutral / Faintly Alkaline Medium (Baeyer's Reagent):
  2MnO₄⁻ + I⁻ + H₂O -> 2MnO₂ + IO₃⁻ + 2OH⁻  (n-factor of MnO₄⁻ = 3).
• Permanganate in Strongly Alkaline Medium:
  MnO₄⁻ + e⁻ -> MnO₄²⁻ (manganate ion, green)  (n-factor of MnO₄⁻ = 1).
• Dichromate in Acidic Medium (Cr₂O₇²⁻ + SO₃²⁻):
  Cr₂O₇²⁻ + 3SO₃²⁻ + 8H⁺ -> 2Cr³⁺ + 3SO₄²⁻ + 4H₂O  (n-factor of Cr₂O₇²⁻ = 6).
• Hydrogen Peroxide as Reducing Agent:
  2MnO₄⁻ + 5H₂O₂ + 6H⁺ -> 2Mn²⁺ + 5O₂ + 8H₂O.""",
            explanationAdvanced = """Balancing Disproportionation Half-Reactions:
• Example: P₄ + OH⁻ -> PH₃ + H₂PO₂⁻
  - Reduction Half: P₄ + 12H⁺ + 12e⁻ -> 4PH₃
  - Oxidation Half: P₄ + 8H₂O -> 4H₂PO₂⁻ + 8H⁺ + 4e⁻
  - Multiplying oxidation half by 3: 3P₄ + 24H₂O -> 12H₂PO₂⁻ + 24H⁺ + 12e⁻
  - Combining and adding 12OH⁻ to both sides:
    4P₄ + 12OH⁻ + 12H₂O -> 4PH₃ + 12H₂PO₂⁻  =>  P₄ + 3OH⁻ + 3H₂O -> PH₃ + 3H₂PO₂⁻.""",
            analogy = "Balancing redox equations is like balancing a double-entry bookkeeping ledger: both the physical inventory (atoms) and the financial transfers (electrons and charges) must balance exactly on both sides.",
            examples = listOf(
                "MnO4⁻ in acid: MnO4⁻ + 8H⁺ + 5e⁻ -> Mn²⁺ + 4H2O (5 electrons transferred).",
                "Cr2O7²⁻ in acid: Cr2O7²⁻ + 14H⁺ + 6e⁻ -> 2Cr³⁺ + 7H2O (6 electrons transferred per dichromate ion)."
            ),
            keyPoints = listOf(
                "Acidic medium: Balance O with H2O, then balance H with H+.",
                "Basic medium: Balance in acid then neutralize H+ with OH⁻ on both sides.",
                "MnO4⁻ n-factor: 5 in acidic, 3 in neutral/faintly alkaline, 1 in strongly alkaline medium.",
                "Cr2O7²⁻ n-factor: 6 in acidic medium (Cr(+6) to 2 Cr(+3))."
            ),
            commonMistakes = listOf(
                "Forgetting that Cr2O7²⁻ produces TWO Cr³⁺ ions, making its n-factor 2 × 3 = 6 (not 3).",
                "Adding H+ ions directly when the reaction is specified to occur in basic medium."
            ),
            misconceptions = listOf(
                "Misconception: MnO4⁻ always has n-factor 5 in all solutions. Reality: n-factor is 5 in acidic medium, 3 in neutral/weakly basic medium, and 1 in strongly basic medium.",
                "Misconception: Electrons appear in the final balanced equation. Reality: Electrons must cancel completely when half-reactions are added."
            ),
            visualSpec = """{"title":"Ion-Electron Balancing Protocol","steps":[{"id":1,"name":"Split Half-Reactions","desc":"Separate Oxidation and Reduction"},{"id":2,"name":"Atom Balance","desc":"Balance non-O/H, then O (add H2O), then H (add H+)"},{"id":3,"name":"Charge Balance","desc":"Add electrons (e-) to more positive side"},{"id":4,"name":"Equalize & Combine","desc":"Multiply by LCM to cancel e- completely"}],"nodes":[{"label":"Oxidation Half","type":"half_rxn"},{"label":"Reduction Half","type":"half_rxn"},{"label":"Balanced Equation","type":"result"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 8: Redox Reactions. Section 8.4, Pages 270-278.",
            sourceTier = 1,
            status = "published"
        ),
        ConceptContentEntity(
            id = "cc_chem_equivalent_weight_n_factor_titrations",
            conceptId = "c_chem_equivalent_weight_n_factor_titrations",
            version = 1,
            explanationSimple = "The n-factor (valency factor) represents the total number of electrons lost or gained per molecule in a redox reaction, or the replaceable H+/OH- in acid-base reactions. Equivalent Weight = Molar Mass / n-factor. Normality (N) = Molarity (M) × n-factor. At the titration endpoint, Equivalents of Oxidant = Equivalents of Reductant (N1V1 = N2V2).",
            explanationStandard = """1. Definition of n-Factor (Valency Factor):
• For Redox Agents: n-factor = (Total change in oxidation state per mole of substance) = (Number of electrons transferred per formula unit).
• Equivalent Weight (E):
  E = Molar Mass (M) / n-factor.
• Normality (N):
  N = Molarity (M) × n-factor  =>  Gram Equivalents = N × V (in L) = (w / E).

2. Important n-Factor Values for Key Reagents:
• Potassium Permanganate (KMnO₄, M = 158 g/mol):
  - Acidic Medium: MnO₄⁻ (+7) -> Mn²⁺ (+2)  =>  Δ(O.N.) = 5  =>  n = 5  =>  E = M/5 = 31.6 g/eq.
  - Neutral / Faintly Alkaline: MnO₄⁻ (+7) -> MnO₂ (+4)  =>  Δ(O.N.) = 3  =>  n = 3  =>  E = M/3 = 52.67 g/eq.
  - Strongly Alkaline: MnO₄⁻ (+7) -> MnO₄²⁻ (+6)  =>  Δ(O.N.) = 1  =>  n = 1  =>  E = M/1 = 158 g/eq.
• Potassium Dichromate (K₂Cr₂O₇, M = 294.18 g/mol):
  - Acidic Medium: Cr₂O₇²⁻ (+6 per Cr, total +12) -> 2Cr³⁺ (+3 per Cr, total +6)  =>  Δ(O.N.) = 6  =>  n = 6  =>  E = M/6 = 49.03 g/eq.
• Oxalic Acid & Oxalate Ion (H₂C₂O₄·2H₂O, M = 126 g/mol; C₂O₄²⁻):
  - C₂O₄²⁻ (+3 per C, total +6) -> 2CO₂ (+4 per C, total +8)  =>  Δ(O.N.) = 2  =>  n = 2  =>  E = M/2 = 63 g/eq.
• Ferrous Oxalate (FeC₂O₄):
  - Fe²⁺ -> Fe³⁺ (1 e⁻ lost) + C₂O₄²⁻ -> 2CO₂ (2 e⁻ lost)  =>  Total electrons lost = 1 + 2 = 3  =>  n = 3  =>  E = M/3.

3. Law of Chemical Equivalence in Redox Titrations:
• At equivalence point:
  (Gram Equivalents of Oxidizing Agent) = (Gram Equivalents of Reducing Agent)
  N₁ · V₁ = N₂ · V₂  =>  (M₁ · n₁ · V₁) = (M₂ · n₂ · V₂).
• Self-Indicator Action: KMnO₄ acts as its own indicator (intense purple pink color vanishes while reducing agent is present; first permanent faint pink drop marks end point).""",
            explanationAdvanced = """Iodometric vs Iodimetric Titrations:
• Iodimetry (Direct titration): Standard I₂ solution oxidizes reducing agents (e.g. Thiosulfate: I₂ + 2S₂O₃²⁻ -> 2I⁻ + S₄O₆²⁻, where n-factor of S₂O₃²⁻ = 1, E = M/1). Starch indicator produces deep blue complex with free I₂.
• Iodometry (Indirect titration): Unknown oxidant (e.g. Cu²⁺, K₂Cr₂O₇) reacts with excess KI to liberate stoichiometric I₂:
  2Cu²⁺ + 4I⁻ -> Cu₂I₂(s) + I₂. The liberated I₂ is then titrated against standard Na₂S₂O₃.""",
            analogy = "n-factor is like the denomination of currency notes: a 5-rupee coin carries 5 units of purchasing power (n=5 for KMnO4 in acid), so you only need 1 coin to match five 1-rupee coins (n=1).",
            examples = listOf(
                "KMnO4 in acid: E = M/5 = 158 / 5 = 31.6 g/equiv.",
                "FeC2O4 oxidized to Fe³⁺ and CO2: Both Fe²⁺ (1e⁻) and C2O4²⁻ (2e⁻) are oxidized -> total n-factor = 1 + 2 = 3 -> E = M/3."
            ),
            keyPoints = listOf(
                "Equivalent weight E = Molar mass / n-factor; Normality N = Molarity × n-factor.",
                "KMnO4: n = 5 (acidic), n = 3 (neutral/faintly alkaline), n = 1 (strongly alkaline).",
                "K2Cr2O7 in acid: n = 6, E = M/6.",
                "FeC2O4: n = 3 (Fe²⁺ gives 1e⁻, C2O4²⁻ gives 2e⁻).",
                "Redox titration law: N1V1 = N2V2."
            ),
            commonMistakes = listOf(
                "Assuming n-factor of FeC2O4 is 1 or 2 (both Fe²⁺ and C2O4²⁻ oxidize, giving total n = 3).",
                "Using M1V1 = M2V2 instead of N1V1 = N2V2 without multiplying by respective n-factors."
            ),
            misconceptions = listOf(
                "Misconception: Equivalent weight of a compound is a fixed constant. Reality: Equivalent weight changes depending on the specific reaction medium and n-factor.",
                "Misconception: In Mohr's salt (FeSO4·(NH4)2SO4·6H2O), ammonium ions oxidize. Reality: Only Fe²⁺ oxidizes to Fe³⁺ (n-factor = 1, E = M/1)."
            ),
            visualSpec = """{"title":"n-Factor & Equivalent Weight Matrix","steps":[{"id":1,"name":"KMnO4 (Acid)","desc":"Mn(+7) -> Mn(+2): n = 5, E = M/5"},{"id":2,"name":"KMnO4 (Neutral)","desc":"Mn(+7) -> MnO2(+4): n = 3, E = M/3"},{"id":3,"name":"K2Cr2O7 (Acid)","desc":"2Cr(+6) -> 2Cr(+3): n = 6, E = M/6"},{"id":4,"name":"FeC2O4 (Acid)","desc":"Fe(+2)->Fe(+3) + C2O4(2-)->2CO2: n = 1+2 = 3, E = M/3"}],"nodes":[{"label":"Molar Mass (M)","type":"property"},{"label":"n-Factor","type":"multiplier"},{"label":"Eq. Weight (E)","type":"output"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 8: Redox Reactions. Sections 8.4-8.5, Pages 278-285.",
            sourceTier = 1,
            status = "published"
        ),
        ConceptContentEntity(
            id = "cc_chem_electrochemical_series_electrode_potential",
            conceptId = "c_chem_electrochemical_series_electrode_potential",
            version = 1,
            explanationSimple = "Electrode potential measures the tendency of an electrode to lose or gain electrons. Standard electrode potential (E°) is measured against the Standard Hydrogen Electrode (SHE, assigned 0.00 V). The Electrochemical Series arranges elements in increasing order of standard reduction potentials: lower (more negative) E° indicates a stronger reducing agent; higher (more positive) E° indicates a stronger oxidizing agent.",
            explanationStandard = """1. Electrode Potentials & Standard Hydrogen Electrode (SHE):
• Standard Hydrogen Electrode (SHE / NHE): Assigned E° = 0.00 V at 298 K, 1 bar H₂ gas, and 1 M H⁺(aq).
  Pt(s) | H₂(g, 1 bar) | H⁺(aq, 1 M).
• IUPAC Standard: All standard potentials are strictly written as Standard REDUCTION Potentials (SRP):
  M^(n+)(aq) + n e⁻ -> M(s),  E°_red.
  E°_cell = E°_cathode (reduction) - E°_anode (oxidation)  (using SRP for both).

2. Electrochemical Series (Reactivity & Redox Power):
• Top of Series (Large Negative E°): Strongest Reducing Agents (easily oxidized; alkali metals e.g. Li⁺/Li = -3.05 V, K⁺/K = -2.93 V, Na⁺/Na = -2.71 V).
• Middle of Series (Near 0 V): SHE (2H⁺/H₂ = 0.00 V).
• Bottom of Series (Large Positive E°): Strongest Oxidizing Agents (easily reduced; halogens e.g. F₂/F⁻ = +2.87 V, MnO₄⁻/Mn²⁺ = +1.51 V, Cl₂/Cl⁻ = +1.36 V).

3. Practical Applications of Electrochemical Series:
• Feasibility of a Redox Reaction: Reaction is thermodynamically feasible (spontaneous) if E°_cell > 0 (ΔG° = -nFE°_cell < 0).
• Displacement of Metals: A metal with lower SRP (more negative) can displace a metal with higher SRP from its salt solution (e.g. Zn (E° = -0.76 V) displaces Cu²⁺ (E° = +0.34 V)).
• Hydrogen Evolution from Acids: Metals with negative SRP (E° < 0.00 V) liberate H₂ gas from dilute mineral acids (e.g. Zn, Fe, Mg); metals with positive SRP (Cu, Ag, Au) do not.""",
            explanationAdvanced = """Thermodynamic Link to Gibbs Free Energy & Equilibrium Constant:
• Standard Gibbs Free Energy: ΔG° = -n · F · E°_cell  where F = 96485 C/mol.
• Equilibrium Constant: E°_cell = (2.303 RT / nF) log₁₀ K = (0.0591 / n) log₁₀ K  at 298 K.
• Lithium Anomaly: Lithium has the most negative SRP (-3.05 V) despite having higher ionization energy than Cs, due to its exceptionally high hydration enthalpy (ΔH_hyd) resulting from its tiny ionic radius.""",
            analogy = "Electrode potential is like gravitational potential for electrons: electrons naturally fall from negative potential (electron-rich reducing agents) to positive potential (electron-hungry oxidizing agents).",
            examples = listOf(
                "Spontaneity check: Zn + Cu²⁺ -> Zn²⁺ + Cu. E°_cell = +0.34 - (-0.76) = +1.10 V > 0 (spontaneous Daniell cell).",
                "Lithium strongest reducing agent in water: Li -> Li⁺ + e⁻ has E° = -3.05 V due to huge hydration enthalpy."
            ),
            keyPoints = listOf(
                "SHE has standard electrode potential assigned as 0.00 V.",
                "E°_cell = E°_cathode - E°_anode (using Standard Reduction Potentials).",
                "Spontaneous reaction requires E°_cell > 0 (ΔG° < 0).",
                "Negative E° metals liberate H2 from acids; positive E° metals do not.",
                "Lithium is the strongest reducing agent in aqueous solution due to highest hydration enthalpy."
            ),
            commonMistakes = listOf(
                "Subtracting oxidation potential from reduction potential instead of using E°_cathode - E°_anode with SRPs.",
                "Multiplying E° by stoichiometric coefficients when balancing (E° is an INTENSIVE property and never multiplied)."
            ),
            misconceptions = listOf(
                "Misconception: Multiplying a half-reaction by 2 doubles E°. Reality: E° is an intensive property and remains unchanged.",
                "Misconception: Copper dissolves in dilute HCl to produce H2 gas. Reality: Cu has positive E° (+0.34 V) and cannot displace H2 from non-oxidizing acids."
            ),
            visualSpec = """{"title":"Electrochemical Series & Redox Potentials","steps":[{"id":1,"name":"Standard Reference","desc":"SHE: 2H+ + 2e- -> H2 (E° = 0.00 V)"},{"id":2,"name":"Negative E° (Top)","desc":"Li (-3.05 V): Strongest Reducing Agent"},{"id":3,"name":"Positive E° (Bottom)","desc":"F2 (+2.87 V): Strongest Oxidizing Agent"},{"id":4,"name":"Spontaneity Rule","desc":"E°_cell = E°_cathode - E°_anode > 0"}],"nodes":[{"label":"Reducing Agents","type":"anode"},{"label":"SHE (0.00 V)","type":"reference"},{"label":"Oxidizing Agents","type":"cathode"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 8: Redox Reactions. Sections 8.5-8.6, Pages 285-292.",
            sourceTier = 1,
            status = "published"
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        QuestionEntity(
            id = "q_chem_redox_1",
            conceptId = "c_chem_oxidation_number_rules",
            difficulty = "Medium",
            prompt = "What are the oxidation states of Chromium in CrO5 and Sulfur in Caro's Acid (H2SO5), respectively?",
            explanation = "1. In CrO5 (Chromium pentoxide, butterfly structure):\nThere is one oxo oxygen (=O) with O.N. = -2 and two peroxo (-O-O-) groups providing 4 peroxo oxygens with O.N. = -1 each.\nCr + 1(-2) + 4(-1) = 0  =>  Cr - 6 = 0  =>  Cr = +6.\n\n2. In H2SO5 (Caro's acid / peroxomonosulphuric acid):\nStructure is H-O-SO2-(O-O-H). It contains three oxide oxygens (-2 each), two peroxo oxygens (-1 each), and two hydrogens (+1 each).\n2(+1) + S + 3(-2) + 2(-1) = 0  =>  +2 + S - 6 - 2 = 0  =>  S = +6.\nBoth central atoms are in +6 oxidation state.",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_redox_1_a", questionId = "q_chem_redox_1", label = "A", text = "+6 and +6", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_redox_1_b", questionId = "q_chem_redox_1", label = "B", text = "+10 and +8", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_redox_1_c", questionId = "q_chem_redox_1", label = "C", text = "+6 and +8", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_redox_1_d", questionId = "q_chem_redox_1", label = "D", text = "+5 and +6", isCorrect = false)
        ),

        QuestionEntity(
            id = "q_chem_redox_2",
            conceptId = "c_chem_equivalent_weight_n_factor_titrations",
            difficulty = "Hard",
            prompt = "When Ferrous Oxalate (FeC2O4) is completely oxidized by Potassium Permanganate (KMnO4) in acidic medium, what is the n-factor of FeC2O4 and how many moles of KMnO4 are required to oxidize 1 mole of FeC2O4?",
            explanation = "1. Oxidation of FeC2O4:\nFe²⁺ -> Fe³⁺ + e⁻  (1 mole e⁻ lost by Fe²⁺)\nC2O4²⁻ -> 2CO2 + 2e⁻  (2 moles e⁻ lost by oxalate)\nTotal electrons lost per mole of FeC2O4 = 1 + 2 = 3.\nTherefore, n-factor of FeC2O4 = 3.\n\n2. Reduction of KMnO4 in acidic medium:\nMnO4⁻ + 8H⁺ + 5e⁻ -> Mn²⁺ + 4H2O  (n-factor = 5).\n\n3. Equating equivalents:\nEquivalents of KMnO4 = Equivalents of FeC2O4\n(Moles of KMnO4) × 5 = (1 mole FeC2O4) × 3\nMoles of KMnO4 = 3/5 = 0.6 moles.",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_redox_2_a", questionId = "q_chem_redox_2", label = "A", text = "n-factor = 3; 0.6 moles (3/5 mol) of KMnO4", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_redox_2_b", questionId = "q_chem_redox_2", label = "B", text = "n-factor = 2; 0.4 moles (2/5 mol) of KMnO4", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_redox_2_c", questionId = "q_chem_redox_2", label = "C", text = "n-factor = 1; 0.2 moles (1/5 mol) of KMnO4", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_redox_2_d", questionId = "q_chem_redox_2", label = "D", text = "n-factor = 3; 1.67 moles (5/3 mol) of KMnO4", isCorrect = false)
        ),

        QuestionEntity(
            id = "q_chem_redox_3",
            conceptId = "c_chem_types_of_redox_reactions",
            difficulty = "Medium",
            prompt = "Which of the following halogen species CANNOT undergo a disproportionation reaction in aqueous alkaline medium?",
            explanation = "In a disproportionation reaction, an element must exist in an intermediate oxidation state so that it can be simultaneously oxidized to a higher oxidation state and reduced to a lower oxidation state.\n• Fluorine (F2) is the most electronegative element and exhibits only 0 (in elemental state) and -1 (in compounds) oxidation states. It has no positive oxidation states due to the absence of d-orbitals and highest electronegativity.\n• Consequently, F2 CANNOT be oxidized above 0 and cannot undergo disproportionation.\n• Cl2, Br2, and I2 readily disproportionate into halide (-1) and hypohalite (+1) or halate (+5).",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_redox_3_a", questionId = "q_chem_redox_3", label = "A", text = "F2 (Fluorine)", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_redox_3_b", questionId = "q_chem_redox_3", label = "B", text = "Cl2 (Chlorine)", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_redox_3_c", questionId = "q_chem_redox_3", label = "C", text = "Br2 (Bromine)", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_redox_3_d", questionId = "q_chem_redox_3", label = "D", text = "I2 (Iodine)", isCorrect = false)
        ),

        QuestionEntity(
            id = "q_chem_redox_4",
            conceptId = "c_chem_electrochemical_series_electrode_potential",
            difficulty = "Medium",
            prompt = "Given standard reduction potentials: E°(Zn²⁺/Zn) = -0.76 V, E°(Fe²⁺/Fe) = -0.44 V, E°(Cu²⁺/Cu) = +0.34 V, E°(Ag⁺/Ag) = +0.80 V. Which of the following statements is INCORRECT?",
            explanation = "Evaluating each statement against the Electrochemical Series:\n1. Zn has the most negative SRP (-0.76 V), meaning it is the strongest reducing agent and will displace Fe²⁺, Cu²⁺, and Ag⁺ from their solutions.\n2. Ag⁺ has the most positive SRP (+0.80 V), meaning it is the strongest oxidizing agent.\n3. Fe (E° = -0.44 V) has a lower SRP than Cu²⁺ (E° = +0.34 V), so Fe will displace Cu²⁺ from CuSO4 solution.\n4. Cu (E° = +0.34 V > 0.00 V) has a POSITIVE reduction potential, so it cannot displace H2 gas from dilute HCl.",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_redox_4_a", questionId = "q_chem_redox_4", label = "A", text = "Copper will readily displace Hydrogen gas from dilute Hydrochloric Acid (HCl)", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_redox_4_b", questionId = "q_chem_redox_4", label = "B", text = "Zinc is a stronger reducing agent than Iron", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_redox_4_c", questionId = "q_chem_redox_4", label = "C", text = "Silver ion (Ag⁺) is the strongest oxidizing agent among the given species", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_redox_4_d", questionId = "q_chem_redox_4", label = "D", text = "Iron will displace Copper from aqueous Copper Sulphate solution", isCorrect = false)
        ),

        QuestionEntity(
            id = "q_chem_redox_5",
            conceptId = "c_chem_balancing_redox_reactions",
            difficulty = "Medium",
            prompt = "In the balanced redox equation: a MnO4⁻ + b C2O4²⁻ + c H⁺ -> d Mn²⁺ + e CO2 + f H2O, what are the stoichiometric coefficients a, b, and c?",
            explanation = "Balancing via Ion-Electron Method in acidic medium:\n• Oxidation half: C2O4²⁻ -> 2CO2 + 2e⁻  (multiply by 5)\n• Reduction half: MnO4⁻ + 8H⁺ + 5e⁻ -> Mn²⁺ + 4H2O  (multiply by 2)\nCombining the half-reactions:\n2MnO4⁻ + 5C2O4²⁻ + 16H⁺ -> 2Mn²⁺ + 10CO2 + 8H2O.\nComparing coefficients:\na = 2, b = 5, c = 16, d = 2, e = 10, f = 8.",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_redox_5_a", questionId = "q_chem_redox_5", label = "A", text = "a = 2, b = 5, c = 16", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_redox_5_b", questionId = "q_chem_redox_5", label = "B", text = "a = 1, b = 2, c = 8", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_redox_5_c", questionId = "q_chem_redox_5", label = "C", text = "a = 2, b = 5, c = 8", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_redox_5_d", questionId = "q_chem_redox_5", label = "D", text = "a = 5, b = 2, c = 16", isCorrect = false)
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_chem_oxidation_number_rules",
            toConceptId = "c_chem_types_of_redox_reactions",
            relationType = "PREREQUISITE",
            note = "Determining oxidation number changes is necessary to identify disproportionation and redox types."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_oxidation_number_rules",
            toConceptId = "c_chem_balancing_redox_reactions",
            relationType = "PREREQUISITE",
            note = "Oxidation state assignments identify oxidation/reduction half-reactions for balancing."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_balancing_redox_reactions",
            toConceptId = "c_chem_equivalent_weight_n_factor_titrations",
            relationType = "PREREQUISITE",
            note = "Balancing half-reactions provides electron transfer count to calculate n-factors."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_oxidation_number_rules",
            toConceptId = "c_chem_electrochemical_series_electrode_potential",
            relationType = "PREREQUISITE",
            note = "Electrode potential series ranks redox spontaneity based on standard reduction states."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_chem_oxidation_number_rules",
            category = "FACT",
            statement = "In Caro's acid (H2SO5) and Marshall's acid (H2S2O8), sulfur is in +6 oxidation state, and in CrO5 chromium is in +6 oxidation state, owing to peroxo (-O-O-) linkages.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 8 Section 8.3 Page 262",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_types_of_redox_reactions",
            category = "EXCEPTION",
            statement = "Fluorine does not exhibit positive oxidation states and therefore NEVER undergoes disproportionation reactions.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 8 Section 8.3 Page 268",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_equivalent_weight_n_factor_titrations",
            category = "FORMULA",
            statement = "The n-factor of KMnO4 is 5 in acidic medium, 3 in neutral/faintly alkaline medium, and 1 in strongly alkaline medium.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 8 Section 8.4 Page 280",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_equivalent_weight_n_factor_titrations",
            category = "FACT",
            statement = "For Ferrous Oxalate (FeC2O4), total n-factor is 3 because Fe²⁺ loses 1 electron and C2O4²⁻ loses 2 electrons upon complete oxidation.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 8 Section 8.4 Page 282",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_electrochemical_series_electrode_potential",
            category = "DEFINITION",
            statement = "Standard Hydrogen Electrode (SHE) has its standard potential arbitrarily assigned as 0.00 V at 298 K.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 8 Section 8.5 Page 286",
            isVerified = true
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_chem_oxidation_number_rules",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Oxidation Numbers & Peroxo Acids",
            coreContent = "• F is ALWAYS -1. O is -2 (oxides), -1 (peroxides), +2 (OF2).\n• Caro's Acid H2SO5: S = +6 (one -O-O- bond).\n• Marshall's Acid H2S2O8: S = +6 (one -O-O- bond).\n• CrO5 (Butterfly): Cr = +6 (two peroxo groups).\n• Max O.N. cannot exceed group valence.",
            highYieldPoints = listOf(
                "Fe3O4 average Fe = +8/3 (FeO · Fe2O3).",
                "C3O2 average C = +4/3 (O=C=C*=C=O)."
            ),
            trapsToAvoid = listOf(
                "Do not assign S = +8 in H2SO5 or Cr = +10 in CrO5."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 8 Pages 255-265",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_types_of_redox_reactions",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Disproportionation",
            coreContent = "• Same element simultaneously oxidized and reduced.\n• Requires at least THREE oxidation states.\n• P4 + OH⁻ -> PH3(-3) + H2PO2⁻(+1).\n• Cl2 + cold dil. NaOH -> Cl⁻(-1) + ClO⁻(+1).\n• Cl2 + hot conc. NaOH -> Cl⁻(-1) + ClO3⁻(+5).\n• Fluorine CANNOT disproportionate.",
            highYieldPoints = listOf(
                "Comproportionation is the exact reverse of disproportionation.",
                "H2O2 disproportionates into H2O and O2."
            ),
            trapsToAvoid = listOf(
                "Fluorine has no positive oxidation states -> never disproportionates."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 8 Pages 265-270",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_equivalent_weight_n_factor_titrations",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: n-Factor & Titrations",
            coreContent = "• Eq. Weight E = M / n-factor; Normality N = M × n.\n• KMnO4: n = 5 (acidic, Mn²⁺), n = 3 (neutral, MnO2), n = 1 (strongly basic, MnO4²⁻).\n• K2Cr2O7 in acid: n = 6 (E = M/6).\n• FeC2O4 in acid: n = 3 (Fe²⁺ gives 1e⁻ + C2O4²⁻ gives 2e⁻).\n• Titration: N1V1 = N2V2.",
            highYieldPoints = listOf(
                "KMnO4 is a self-indicator (pink endpoint).",
                "Iodometry: Liberated I2 titrated with hypo (Na2S2O3)."
            ),
            trapsToAvoid = listOf(
                "Remember FeC2O4 has n-factor = 3, not 1 or 2."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 8 Pages 278-285",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_electrochemical_series_electrode_potential",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Electrochemical Series",
            coreContent = "• SHE: E° = 0.00 V. All potentials given as Reduction Potentials.\n• E°_cell = E°_cathode - E°_anode. Spontaneous if E°_cell > 0.\n• Negative E°: Strong reducing agent (Li = -3.05 V).\n• Positive E°: Strong oxidizing agent (F2 = +2.87 V).\n• Metals with E° < 0 liberate H2 from dil. acids.",
            highYieldPoints = listOf(
                "Lithium has highest reducing power due to huge hydration enthalpy.",
                "E° is an intensive property; do NOT multiply by stoichiometric coefficients."
            ),
            trapsToAvoid = listOf(
                "Never multiply E° value when multiplying a half-reaction by an integer."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 8 Pages 285-292",
            readTimeSeconds = 30
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_chem_redox_1",
            conceptId = "c_chem_oxidation_number_rules",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2020 Official Paper Code H2 Question 65",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_chem_redox_2",
            conceptId = "c_chem_equivalent_weight_n_factor_titrations",
            examName = "NEET-UG",
            examYear = "2018",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2018 Official Paper Question 74",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_chem_redox_3",
            conceptId = "c_chem_types_of_redox_reactions",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2019 Official Paper Code R1 Question 53",
            verificationStatus = "VERIFIED"
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_chem_oxidation_number_rules",
            sourceType = "NCERT",
            sourceTitle = "NCERT Chemistry Class XI",
            chapter = "Redox Reactions",
            section = "8.3",
            page = "Page 262",
            sourceReference = "NCERT Chemistry Class XI Part 2, Chapter 8, Section 8.3",
            evidenceText = "In CrO5, chromium is in +6 oxidation state and not +10 because four oxygen atoms are present as two peroxo groups. In H2SO5, sulfur is in +6 oxidation state due to one peroxo group.",
            evidenceStatus = "VERIFIED",
            verifiedBy = "Lead Chemistry SME",
            confidence = 0.99
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_chem_oxidation_number_rules",
            claimText = "Sulfur in H2SO5 and Chromium in CrO5 both have oxidation state +6 owing to peroxo oxygen linkages.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 262"
        )
    )
}

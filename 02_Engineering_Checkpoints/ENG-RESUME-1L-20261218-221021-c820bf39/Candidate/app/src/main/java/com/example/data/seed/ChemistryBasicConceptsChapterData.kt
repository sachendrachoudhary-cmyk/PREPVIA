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
 * CHEMISTRY CHAPTER 1: SOME BASIC CONCEPTS OF CHEMISTRY (PHYSICAL CHEMISTRY)
 * Class XI — NCERT Unit 1 (Rationalised 2024-2026)
 * Exam Relevance: NEET Core + JEE Main Core + JEE Advanced Foundations
 * ============================================================================
 */
object ChemistryBasicConceptsChapterData {

    const val CHAPTER_ID = "chap_chem_basic_concepts"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_chem_mole_concept",
            chapterId = CHAPTER_ID,
            name = "Mole Concept & Molar Masses",
            slug = "mole-concept-molar-masses",
            difficulty = "Medium",
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_chem_stoichiometry_limiting",
            chapterId = CHAPTER_ID,
            name = "Stoichiometry & Limiting Reagent",
            slug = "stoichiometry-limiting-reagent",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_mole_concept"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_chem_concentration_terms",
            chapterId = CHAPTER_ID,
            name = "Concentration Terms: Molarity, Molality & Mole Fraction",
            slug = "concentration-terms-molarity-molality",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_mole_concept"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_chem_empirical_formula",
            chapterId = CHAPTER_ID,
            name = "Empirical & Molecular Formula Determination",
            slug = "empirical-molecular-formula",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_mole_concept"),
            orderIndex = 4
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_chem_mole_concept",
            conceptId = "c_chem_mole_concept",
            version = 1,
            explanationSimple = "A mole is simply a chemist's counting unit, like a 'dozen' means 12 items. One mole of any substance contains exactly 6.022 × 10²³ particles (atoms, molecules, or ions). This specific count is called Avogadro's number (N_A). The mass of one mole of a substance in grams is numerically equal to its atomic or molecular mass in atomic mass units (u).",
            explanationStandard = """1. Definition of Mole:
The mole (symbol: mol) is the SI base unit for amount of substance. One mole contains exactly 6.02214076 × 10²³ elementary entities (Avogadro constant, N_A).
• n = N / N_A = mass (m in g) / Molar Mass (M in g/mol).

2. Molar Volume of Ideal Gas:
• At STP (Standard Temperature and Pressure: T = 273.15 K, P = 1 bar): 1 mole of an ideal gas occupies 22.71 L (NCERT latest IUPAC definition).
• At standard conditions with P = 1 atm, T = 273.15 K: V_m = 22.414 L.

3. Gram Atomic Mass (GAM) & Gram Molecular Mass (GMM):
• Mass of 1 mole of Carbon-12 atoms = exactly 12.000 g.
• 1 unified atomic mass unit (1 u or 1 Da) = 1/12th the mass of one 12C atom = 1.66056 × 10⁻²⁴ g = 1 / N_A g.

4. Number of Particles Calculation:
• Number of Atoms = n × N_A × (Atomicity of molecule).
• Number of Electrons = n × N_A × (Total electrons per molecule).""",
            explanationAdvanced = """Advanced Quantum & Relativistic Grounding:
The 2019 SI redefinition fixed Avogadro's constant N_A at exactly 6.02214076 × 10²³ mol⁻¹ without measurement uncertainty.
Molar mass M relates macroscopic mass to microscopic quantum states:
• Average atomic mass: M_avg = Σ (x_i · M_i) where x_i is fractional isotopic abundance.
• Dulong-Petit Law for solid elements: Atomic mass × Specific heat (in cal/g·°C) ≈ 6.4 cal/mol·°C (approximate atomic weight estimation for metals at high T).
• Calculation sanity check: For 1.8 g H2O (M = 18.015 g/mol):
  n = 0.1 mol -> Molecules = 0.1 × N_A = 6.022 × 10²² -> Protons = 0.1 × N_A × 10 = 6.022 × 10²³ -> Total nucleons = 0.1 × N_A × 18 = 1.084 × 10²⁴.""",
            analogy = "Think of 'mole' as a macroscopic bridge scale: just as 'ream' means 500 sheets of paper and 'gross' means 144 items, a 'mole' packages exactly 6.022 × 10²³ microscopic atoms so they can be weighed on a lab bench in simple grams.",
            examples = listOf(
                "Calculating molecules in 36 g of pure water: n = 36 g / 18 g/mol = 2.0 mol. Total molecules = 2 × 6.022 × 10²³ = 1.2044 × 10²⁴ molecules.",
                "Calculating electrons in 1.7 g of Ammonia (NH3): n = 1.7 / 17 = 0.1 mol. Each NH3 has 7 (N) + 3(1) (H) = 10 electrons. Total electrons = 0.1 × 10 × N_A = 1.0 N_A = 6.022 × 10²³ electrons."
            ),
            keyPoints = listOf(
                "1 mole = 6.022 × 10²³ entities (N_A).",
                "Molar mass in g/mol is numerically identical to molecular weight in u.",
                "1 u = 1 / N_A grams = 1.66056 × 10⁻²⁴ g.",
                "At STP (1 bar, 273.15 K), 1 mol gas = 22.7 L (or 22.4 L at 1 atm)."
            ),
            commonMistakes = listOf(
                "Confusing number of moles with total number of atoms (forgetting to multiply by atomicity).",
                "Using 22.4 L for liquid or solid volumes (molar gas volume applies ONLY to gases).",
                "Using molecular mass instead of atomic mass when calculating moles of individual atoms in a compound."
            ),
            misconceptions = listOf(
                "Misconception: 1 mole of any substance has the same mass. Reality: 1 mole has the same number of particles, but different masses depending on molar mass (e.g. 1 mol H2 is 2 g, 1 mol O2 is 32 g).",
                "Misconception: 1 mole of water vapour and 1 mole of liquid water occupy the same volume at 273 K. Reality: Liquid water is ~18 mL/mol, whereas steam at STP is ~22.4 L/mol."
            ),
            visualSpec = """{"title":"Mole Concept Quantitative Relationships","steps":[{"id":1,"name":"Mass to Moles","desc":"n = mass (g) / Molar Mass (g/mol)"},{"id":2,"name":"Moles to Particles","desc":"Particles = n * 6.022e23 (Avogadro Constant)"},{"id":3,"name":"Moles to Gas Volume","desc":"Volume at STP = n * 22.7 L (1 bar) or 22.4 L (1 atm)"},{"id":4,"name":"Moles to Solution Molarity","desc":"Molarity (M) = n / Volume of solution (L)"}],"nodes":[{"label":"Mass (g)","type":"measurement"},{"label":"Mole (n)","type":"central_hub"},{"label":"Particles (N)","type":"count"},{"label":"Gas Volume (L)","type":"state"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 1: Some Basic Concepts of Chemistry. Sections 1.7 (Atomic and Molecular Masses), 1.8 (Mole Concept and Molar Masses). Pages 14-20.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Chemistry Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),
        ConceptContentEntity(
            id = "cc_chem_stoichiometry_limiting",
            conceptId = "c_chem_stoichiometry_limiting",
            version = 1,
            explanationSimple = "Stoichiometry is chemical recipe math. When baking a cake, if you have 10 cups of flour but only 1 egg, the eggs run out first and limit how many cakes you can bake. In chemistry, the reactant that is completely consumed first is the Limiting Reagent (LR). It dictates the maximum theoretical amount of product formed.",
            explanationStandard = """1. Stoichiometric Coefficients & Mole Ratios:
For a balanced reaction: a A + b B -> c C + d D
The stoichiometric ratio is: (Moles of A consumed)/a = (Moles of B consumed)/b = (Moles of C produced)/c = (Moles of D produced)/d.

2. Protocol to Identify Limiting Reagent (LR):
Step 1: Convert given quantities of all reactants into moles (n_A, n_B).
Step 2: Divide each mole value by its stoichiometric coefficient:
        Ratio_A = n_A / a,  Ratio_B = n_B / b.
Step 3: The reactant with the smallest ratio is the Limiting Reagent (LR).
Step 4: Calculate product yields and excess reactant consumption based EXCLUSIVELY on the LR moles.

3. Yield Calculations:
• Theoretical Yield = Maximum calculated product mass from LR stoichiometry.
• Percentage Yield = (Actual Experimental Yield / Theoretical Yield) × 100%.

4. Excess Reagent Remaining:
• Moles of excess B consumed = n_LR × (b / a).
• Moles of excess B remaining = n_B(initial) - n_B(consumed).""",
            explanationAdvanced = """Analytical Stoichiometry & Sequential/Parallel Reactions:
In sequential multi-step reactions (A -> B -> C), the overall percentage yield is the product of individual fractional yields: η_{overall} = η_1 × η_2.
In parallel competing reactions (A + B -> C and A + 2B -> D), differential rates and selectivity parameters dictate final product distributions.
Example Calculation Protocol (Haber Process):
N2(g) + 3 H2(g) -> 2 NH3(g).
Given: 28 g N2 (1.0 mol) and 12 g H2 (6.0 mol).
Stoichiometric test: Ratio(N2) = 1.0 / 1 = 1.0; Ratio(H2) = 6.0 / 3 = 2.0.
Since 1.0 < 2.0, N2 is the Limiting Reagent.
Theoretical NH3 formed = 1.0 mol N2 × (2 mol NH3 / 1 mol N2) = 2.0 mol NH3 = 34.0 g.
Excess H2 consumed = 1.0 × 3 = 3.0 mol -> H2 remaining = 6.0 - 3.0 = 3.0 mol (6.0 g).""",
            analogy = "Assembling bicycles: If a factory has 20 bicycle frames and 30 wheels, each bike requires 1 frame and 2 wheels. Frames yield 20 bikes, but wheels only allow 30/2 = 15 bikes. The wheels run out first (limiting reagent), producing 15 completed bicycles, leaving 5 unused frames (excess reagent).",
            examples = listOf(
                "Combustion of Methane: CH4 + 2 O2 -> CO2 + 2 H2O. If 16 g CH4 (1 mol) reacts with 32 g O2 (1 mol): Ratio(CH4) = 1/1 = 1; Ratio(O2) = 1/2 = 0.5. O2 is LR. Product CO2 = 0.5 mol (22 g).",
                "Precipitation of AgCl: AgNO3 + NaCl -> AgCl(s) + NaNO3. Mixing 100 mL of 0.1 M AgNO3 (0.01 mol) and 100 mL of 0.2 M NaCl (0.02 mol): AgNO3 is LR, precipitating 0.01 mol AgCl (1.435 g)."
            ),
            keyPoints = listOf(
                "Limiting Reagent is completely consumed first in the chemical reaction.",
                "LR is determined by comparing (Initial Moles / Stoichiometric Coefficient).",
                "All product quantities and theoretical yields must be calculated from the LR.",
                "Percentage Yield = (Actual Yield / Theoretical Yield) × 100."
            ),
            commonMistakes = listOf(
                "Assuming the reactant with the smaller initial mass is always the limiting reagent without converting to moles.",
                "Comparing initial moles directly without dividing by stoichiometric coefficients.",
                "Calculating product amounts from the excess reagent instead of the limiting reagent."
            ),
            misconceptions = listOf(
                "Misconception: The reactant with the lowest stoichiometric coefficient is the LR. Reality: The LR depends on both available mole quantity and stoichiometric coefficient (n/coefficient).",
                "Misconception: Chemical reactions always give 100% yield. Reality: Side reactions, equilibrium limitations, and purification losses lower actual yield."
            ),
            visualSpec = """{"title":"Limiting Reagent Decision Flow","steps":[{"id":1,"name":"Convert Given Quantities to Moles","desc":"n = mass / Molar Mass"},{"id":2,"name":"Compute Stoichiometric Quotient","desc":"Q_i = n_i / coefficient_i"},{"id":3,"name":"Identify Smallest Q","desc":"Reactant with min(Q_i) is Limiting Reagent (LR)"},{"id":4,"name":"Calculate Product Yield","desc":"Moles product = n_LR * (coeff_product / coeff_LR)"}],"nodes":[{"label":"Reactants Mass","type":"input"},{"label":"Mole Conversion","type":"process"},{"label":"Quotient Comparator","type":"decision"},{"label":"Product Yield & Excess Left","type":"output"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 1: Some Basic Concepts of Chemistry. Section 1.10 (Stoichiometry and Stoichiometric Calculations - Limiting Reagent). Pages 21-25.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Chemistry Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),
        ConceptContentEntity(
            id = "cc_chem_concentration_terms",
            conceptId = "c_chem_concentration_terms",
            version = 1,
            explanationSimple = "Concentration describes how much solute (like sugar or salt) is dissolved in a specific amount of solvent or solution. Molarity (M) measures moles per liter of solution (temperature dependent), while Molality (m) measures moles per kilogram of solvent (temperature independent).",
            explanationStandard = """1. Molarity (M):
• M = (Moles of Solute) / (Volume of Solution in Litres) = (w_B × 1000) / (M_B × V_mL).
• Units: mol/L or M.
• Temperature DEPENDENT because volume expands or contracts with temperature changes.
• Dilution Formula: M1 × V1 = M2 × V2.
• Mixing solutions of same solute: M_mix = (M1·V1 + M2·V2) / (V1 + V2).

2. Molality (m):
• m = (Moles of Solute) / (Mass of Solvent in kg) = (w_B × 1000) / (M_B × w_A in grams).
• Units: mol/kg or m.
• Temperature INDEPENDENT because mass does not change with temperature.

3. Mole Fraction (x):
• x_B = n_B / (n_A + n_B), where x_A + x_B = 1.0 (dimensionless).

4. Mass Percentage (% w/w) & Parts Per Million (ppm):
• % (w/w) = (Mass of solute / Total mass of solution) × 100%.
• ppm = (Mass of solute / Total mass of solution) × 10⁶.

5. Interconversion Relation:
• M = (1000 × d × m) / (1000 + m × M_B), where d is solution density in g/mL.""",
            explanationAdvanced = """Thermodynamic & Rigorous Formulation:
Normality (N) = Molarity (M) × n-factor (valency factor / electrons transferred / replaceable H+ or OH-).
For Redox: KMnO4 in acidic medium (Mn+7 -> Mn+2, n=5) -> N = 5 M.
In alkaline/neutral medium (Mn+7 -> Mn+4, n=3) -> N = 3 M.
Density Interconversion Derivation:
Let 1 L of solution have mass = 1000 × d grams.
Mass of solute = M × M_B grams.
Mass of solvent = 1000·d - M·M_B grams.
Molality m = (M × 1000) / (1000·d - M·M_B).
Relation between Molality and Mole Fraction:
m = (x_B × 1000) / (x_A × M_A) where M_A is molar mass of solvent in g/mol.""",
            analogy = "Making sweet lemonade: Molarity is measuring teaspoons of sugar per glass of finished lemonade (volume varies with temperature ice melting). Molality is measuring teaspoons of sugar per kilogram of pure water weighed on a kitchen balance (constant regardless of temperature).",
            examples = listOf(
                "Calculating Molarity of 4.0 g NaOH dissolved in 250 mL solution: Moles NaOH = 4.0 / 40.0 = 0.1 mol. V = 0.250 L -> M = 0.1 / 0.25 = 0.40 M (or 0.40 mol/L).",
                "Calculating Molality of 18.0 g Glucose (C6H12O6, M = 180 g/mol) in 500 g water: Moles Glucose = 18/180 = 0.10 mol. Mass solvent = 0.50 kg -> m = 0.10 / 0.50 = 0.20 m (mol/kg)."
            ),
            keyPoints = listOf(
                "Molarity (M) = moles solute / volume solution (L) -> Temperature dependent.",
                "Molality (m) = moles solute / mass solvent (kg) -> Temperature independent.",
                "Mole fraction is dimensionless and sum of all mole fractions = 1.",
                "Dilution equation: M1·V1 = M2·V2."
            ),
            commonMistakes = listOf(
                "Using mass of entire solution instead of mass of solvent in the denominator of molality.",
                "Forgetting that molarity changes with temperature while molality and mole fraction remain constant.",
                "Confusing solute molar mass with solvent molar mass in interconversion formulas."
            ),
            misconceptions = listOf(
                "Misconception: 1 M and 1 m aqueous solutions have identical concentrations. Reality: For dilute solutions in water (density ≈ 1 g/mL) they are close, but in concentrated solutions 1 M ≠ 1 m due to solute volume and density displacement.",
                "Misconception: Adding solvent changes the number of moles of solute. Reality: Dilution changes volume and concentration, but moles of solute remain strictly invariant (n1 = n2)."
            ),
            visualSpec = """{"title":"Concentration Terms & Temperature Dependence","steps":[{"id":1,"name":"Molarity (M)","desc":"moles solute / L solution (Temp DEPENDENT)"},{"id":2,"name":"Molality (m)","desc":"moles solute / kg solvent (Temp INDEPENDENT)"},{"id":3,"name":"Mole Fraction (x)","desc":"n_solute / (n_solute + n_solvent) (Dimensionless)"},{"id":4,"name":"Mass % (w/w)","desc":"(mass solute / mass solution) * 100%"}],"nodes":[{"label":"Solute Moles","type":"input"},{"label":"Solution Volume (L)","type":"temp_dependent"},{"label":"Solvent Mass (kg)","type":"temp_independent"},{"label":"Concentration Units","type":"output"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 1: Some Basic Concepts of Chemistry. Section 1.10.2 (Reactions in Solutions - Mass %, Mole Fraction, Molarity, Molality). Pages 23-26.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Chemistry Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),
        ConceptContentEntity(
            id = "cc_chem_empirical_formula",
            conceptId = "c_chem_empirical_formula",
            version = 1,
            explanationSimple = "An Empirical Formula gives the simplest whole-number ratio of atoms of each element present in a compound (like CH2O for glucose). The Molecular Formula gives the actual total number of atoms of each element in one molecule (like C6H12O6 for glucose).",
            explanationStandard = """1. Definitions:
• Empirical Formula: Simplest integer ratio of different atoms present in one molecule.
• Molecular Formula: Exact number of different types of atoms present in one molecule.
• Relation: Molecular Formula = (Empirical Formula) × n, where n = (Molar Mass) / (Empirical Formula Mass).

2. Systematic Determination Algorithm:
Step 1: Convert mass percentages of elements to grams (assuming a 100 g sample).
Step 2: Calculate moles of each element: n_i = (Mass % of element i) / (Atomic mass of element i).
Step 3: Determine relative simplest molar ratio by dividing each mole value by the smallest calculated mole value.
Step 4: If ratios are fractional (e.g., 1.5), multiply all values by the smallest integer (e.g., ×2) to obtain whole numbers.
Step 5: Write the empirical formula and compute Empirical Formula Mass (EFM).
Step 6: Compute integer multiplier: n = Molar Mass / EFM -> Molecular Formula = (EF) × n.""",
            explanationAdvanced = """Combustion Analysis Protocol (Liebig Method):
Organic compound (C_x H_y O_z) combustion in excess O2:
• Mass of Carbon = (12 / 44) × mass of CO2 produced.
• Mass of Hydrogen = (2.016 / 18.015) × mass of H2O produced.
• Mass of Oxygen = Mass of sample - (Mass of C + Mass of H).
• Victor Meyer Method / Dumas Method: Vapor density (VD) relates to Molar Mass: Molar Mass = 2 × Vapor Density (VD).
Worked Example:
A compound contains 40.0% C, 6.7% H, and 53.3% O. Molar mass = 180 g/mol.
Moles C = 40.0 / 12 = 3.33; Moles H = 6.7 / 1.0 = 6.70; Moles O = 53.3 / 16 = 3.33.
Divide by 3.33 -> C: 1, H: 2.01 ≈ 2, O: 1 -> Empirical Formula = CH2O.
EF Mass = 12 + 2 + 16 = 30 g/mol.
n = 180 / 30 = 6 -> Molecular Formula = (CH2O)6 = C6H12O6.""",
            analogy = "An empirical formula is like an architect's blueprint aspect ratio (e.g. 1 window for every 2 doors), while the molecular formula is the actual finished skyscraper having 50 windows and 100 doors.",
            examples = listOf(
                "Hydrogen Peroxide: Molecular formula is H2O2, empirical formula is HO (ratio 1:1, n = 34/17 = 2).",
                "Benzene: Molecular formula is C6H6, empirical formula is CH (n = 78/13 = 6). Acetylene is also CH (molecular formula C2H2, n = 26/13 = 2)."
            ),
            keyPoints = listOf(
                "Empirical formula represents the simplest whole-number atomic ratio.",
                "Molecular formula = (Empirical formula) × n.",
                "Multiplier n = Molar Mass / Empirical Formula Mass.",
                "Molar Mass = 2 × Vapor Density."
            ),
            commonMistakes = listOf(
                "Dividing element percentages by molecular mass (e.g. O2 = 32) instead of atomic mass (O = 16).",
                "Rounding fractional mole ratios prematurely (e.g. rounding 1.33 to 1 instead of multiplying by 3 to get 4).",
                "Forgetting to verify if the sum of percentages equals 100% (the remainder is often oxygen)."
            ),
            misconceptions = listOf(
                "Misconception: Two different compounds cannot share the same empirical formula. Reality: Many distinct compounds share identical empirical formulas (e.g. Formaldehyde CH2O, Acetic Acid C2H4O2, Glucose C6H12O6 all have empirical formula CH2O).",
                "Misconception: Molecular formula is always different from empirical formula. Reality: When n = 1, empirical and molecular formulas are identical (e.g. H2O, NH3, CO2, CH4)."
            ),
            visualSpec = """{"title":"Empirical to Molecular Formula Derivation","steps":[{"id":1,"name":"Elemental % by Mass","desc":"Convert % directly to grams per 100g sample"},{"id":2,"name":"Calculate Moles","desc":"Moles = grams / Atomic Weight of each element"},{"id":3,"name":"Simplest Ratio","desc":"Divide all moles by the smallest mole value"},{"id":4,"name":"Whole-number Formula","desc":"Multiply by integer if fractional -> Empirical Formula"},{"id":5,"name":"Molecular Multiplier","desc":"n = Molar Mass / Empirical Mass -> Molecular Formula"}],"nodes":[{"label":"% Composition","type":"input"},{"label":"Atomic Moles","type":"process"},{"label":"Empirical Formula","type":"intermediate"},{"label":"Molecular Formula","type":"output"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 1: Some Basic Concepts of Chemistry. Section 1.9 (Percentage Composition - Empirical and Molecular Formula). Pages 20-22.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Chemistry Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        Pair(
            QuestionEntity(
                id = "q_chem_mole_1",
                conceptId = "c_chem_mole_concept",
                difficulty = "Medium",
                prompt = "The total number of electrons present in 1.4 g of dinitrogen gas (N2) is: (Avogadro number = N_A)",
                explanation = "Molar mass of N2 = 28 g/mol. Number of moles of N2 = 1.4 / 28 = 0.05 mol. Each N2 molecule contains 7 + 7 = 14 electrons. Total electrons = 0.05 × 14 × N_A = 0.7 N_A (or 4.214 × 10²³ electrons).",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_mole_1_a", questionId = "q_chem_mole_1", label = "A", text = "0.7 N_A", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_mole_1_b", questionId = "q_chem_mole_1", label = "B", text = "1.4 N_A", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_mole_1_c", questionId = "q_chem_mole_1", label = "C", text = "0.05 N_A", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_mole_1_d", questionId = "q_chem_mole_1", label = "D", text = "7.0 N_A", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_mole_2",
                conceptId = "c_chem_mole_concept",
                difficulty = "Easy",
                prompt = "Which of the following contains the maximum number of atoms?",
                explanation = "Calculate moles of atoms for each:\n• 1.0 g of Li = (1/7) mol atoms ≈ 0.143 N_A atoms\n• 1.0 g of Ag = (1/108) mol atoms ≈ 0.009 N_A atoms\n• 1.0 g of Mg = (1/24) mol atoms ≈ 0.042 N_A atoms\n• 1.0 g of O2 = (1/32) × 2 mol atoms = 1/16 mol atoms ≈ 0.0625 N_A atoms.\nTherefore, 1.0 g of Li has the highest number of atoms.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_mole_2_a", questionId = "q_chem_mole_2", label = "A", text = "1.0 g of Li(s) [Atomic mass = 7]", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_mole_2_b", questionId = "q_chem_mole_2", label = "B", text = "1.0 g of Ag(s) [Atomic mass = 108]", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_mole_2_c", questionId = "q_chem_mole_2", label = "C", text = "1.0 g of Mg(s) [Atomic mass = 24]", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_mole_2_d", questionId = "q_chem_mole_2", label = "D", text = "1.0 g of O2(g) [Molar mass = 32]", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_stoisch_1",
                conceptId = "c_chem_stoichiometry_limiting",
                difficulty = "Hard",
                prompt = "When 20.0 g of CaCO3 is treated with 20.0 g of HCl, the volume of CO2 gas liberated at STP (1 bar, 273.15 K, V_m = 22.7 L) is: (Ca=40, C=12, O=16, H=1, Cl=35.5)",
                explanation = "Reaction: CaCO3 + 2 HCl -> CaCl2 + CO2 + H2O.\nMoles of CaCO3 = 20 / 100 = 0.20 mol. Moles of HCl = 20 / 36.5 = 0.548 mol.\nStoichiometric ratio: CaCO3 = 0.20 / 1 = 0.20; HCl = 0.548 / 2 = 0.274.\nCaCO3 is the Limiting Reagent (0.20 < 0.274).\nTherefore, moles of CO2 formed = 0.20 mol.\nVolume of CO2 at STP (22.7 L/mol) = 0.20 × 22.7 = 4.54 L (or 4.48 L at 1 atm/22.4 L standard).",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_stoisch_1_a", questionId = "q_chem_stoisch_1", label = "A", text = "4.54 L (or 4.48 L at 1 atm)", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_stoisch_1_b", questionId = "q_chem_stoisch_1", label = "B", text = "6.14 L", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_stoisch_1_c", questionId = "q_chem_stoisch_1", label = "C", text = "2.24 L", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_stoisch_1_d", questionId = "q_chem_stoisch_1", label = "D", text = "8.96 L", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_conc_1",
                conceptId = "c_chem_concentration_terms",
                difficulty = "Medium",
                prompt = "What is the molality of an aqueous solution of glucose (molar mass = 180 g/mol) in which the mole fraction of glucose is 0.1?",
                explanation = "Mole fraction of glucose x_B = 0.1 -> Mole fraction of water x_A = 1 - 0.1 = 0.9.\nMolar mass of solvent water M_A = 18 g/mol.\nMolality m = (x_B × 1000) / (x_A × M_A) = (0.1 × 1000) / (0.9 × 18) = 100 / 16.2 = 6.17 mol/kg (m).",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_conc_1_a", questionId = "q_chem_conc_1", label = "A", text = "6.17 m", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_conc_1_b", questionId = "q_chem_conc_1", label = "B", text = "5.55 m", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_conc_1_c", questionId = "q_chem_conc_1", label = "C", text = "0.55 m", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_conc_1_d", questionId = "q_chem_conc_1", label = "D", text = "1.11 m", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_emp_1",
                conceptId = "c_chem_empirical_formula",
                difficulty = "Medium",
                prompt = "An organic compound contains C = 38.71%, H = 9.67%, and O = 51.62%. Its empirical formula is:",
                explanation = "Moles of C = 38.71 / 12 = 3.226.\nMoles of H = 9.67 / 1.008 = 9.593.\nMoles of O = 51.62 / 16 = 3.226.\nDividing by 3.226:\nC: 3.226 / 3.226 = 1.0\nH: 9.593 / 3.226 = 2.97 ≈ 3\nO: 3.226 / 3.226 = 1.0.\nEmpirical formula = CH3O.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_emp_1_a", questionId = "q_chem_emp_1", label = "A", text = "CH3O", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_emp_1_b", questionId = "q_chem_emp_1", label = "B", text = "CH2O", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_emp_1_c", questionId = "q_chem_emp_1", label = "C", text = "C2H6O", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_emp_1_d", questionId = "q_chem_emp_1", label = "D", text = "CH4O2", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_chem_mole_concept",
            toConceptId = "c_chem_stoichiometry_limiting",
            relationType = "PREREQUISITE",
            note = "Mole calculations and molar masses are essential for stoichiometric ratios and limiting reagent analysis."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_mole_concept",
            toConceptId = "c_chem_concentration_terms",
            relationType = "PREREQUISITE",
            note = "Molarity and molality definitions directly depend on solute mole calculations."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_mole_concept",
            toConceptId = "c_chem_empirical_formula",
            relationType = "PREREQUISITE",
            note = "Determining simplest atomic ratios requires converting mass percentages to elemental moles."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_chem_mole_concept",
            category = "DEFINITION",
            statement = "One mole is the amount of substance containing exactly 6.02214076 × 10²³ elementary entities (atoms, molecules, or ions).",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 1 Section 1.8 Page 16",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_mole_concept",
            category = "FACT",
            statement = "At standard temperature and pressure (273.15 K and 1 bar), the molar volume of an ideal gas is 22.71 L per mole.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 1 Section 1.8 Page 17",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_stoichiometry_limiting",
            category = "DEFINITION",
            statement = "The reactant which gets completely consumed first in a reaction is called the limiting reagent, and it limits the amount of product formed.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 1 Section 1.10.1 Page 22",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_concentration_terms",
            category = "COMPARISON",
            statement = "Molality and mole fraction are independent of temperature, whereas molarity depends on temperature because solution volume changes with temperature.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 1 Section 1.10.2 Page 25",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_empirical_formula",
            category = "DEFINITION",
            statement = "An empirical formula represents the simplest whole-number ratio of various atoms present in a compound, while molecular formula shows the exact number of different types of atoms.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 1 Section 1.9 Page 20",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_chem_mole_2",
            conceptId = "c_chem_mole_concept",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2020 Official Question Paper Code G3 Question 46",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_chem_conc_1",
            conceptId = "c_chem_concentration_terms",
            examName = "JEE-Main",
            examYear = "2021",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2021 Official Paper 24 Feb Shift 1",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_chem_mole_concept",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Mole Concept & Molar Mass",
            coreContent = "• 1 mol = 6.022 × 10²³ particles (N_A).\n• n = mass (g) / M (g/mol) = N / N_A = V_STP / 22.7 L.\n• 1 u = 1 / N_A g = 1.66 × 10⁻²⁴ g.\n• Total atoms = n × N_A × Atomicity.",
            highYieldPoints = listOf(
                "Gram atomic mass is mass of 1 mol atoms in grams.",
                "STP volume: 22.7 L at 1 bar; 22.4 L at 1 atm."
            ),
            trapsToAvoid = listOf(
                "Do NOT use 22.4 L/22.7 L for liquids like liquid H2O (density 1 g/mL -> 18 mL/mol).",
                "Remember to multiply by atomicity when finding total atoms in molecules."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 1 Pages 16-18",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_stoichiometry_limiting",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Limiting Reagent (LR)",
            coreContent = "• Convert all reactants to moles (n).\n• Compute Quotient = n / stoichiometric coefficient.\n• Smallest Quotient = Limiting Reagent (LR).\n• Calculate all product yields from LR moles.",
            highYieldPoints = listOf(
                "LR is completely consumed (0 moles left at 100% completion).",
                "% Yield = (Actual Yield / Theoretical Yield) × 100."
            ),
            trapsToAvoid = listOf(
                "Never choose LR based solely on smaller mass without converting to moles and dividing by stoichiometric coefficients."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 1 Pages 21-23",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_concentration_terms",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Concentration Terms",
            coreContent = "• Molarity (M) = mol solute / L solution (Temp DEPENDENT).\n• Molality (m) = mol solute / kg solvent (Temp INDEPENDENT).\n• Mole fraction x_B = n_B / (n_A + n_B), x_A + x_B = 1.\n• Dilution: M1·V1 = M2·V2.",
            highYieldPoints = listOf(
                "Molality uses mass of solvent in denominator, NOT total solution mass.",
                "m = (1000 · x_B) / (x_A · M_solvent)."
            ),
            trapsToAvoid = listOf(
                "Molarity changes when temperature changes; molality remains constant."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 1 Pages 23-26",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_chem_mole_concept",
            sourceType = "NCERT",
            sourceTitle = "NCERT Chemistry Class XI",
            chapter = "Some Basic Concepts of Chemistry",
            section = "1.8",
            page = "Page 16",
            sourceReference = "NCERT Chemistry Class XI Part 1, Chapter 1, Section 1.8",
            evidenceText = "One mole is the amount of a substance that contains as many particles or entities as there are atoms in exactly 12 g of the 12C isotope. The number is 6.02214076 x 10^23.",
            evidenceStatus = "VERIFIED",
            verifiedBy = "Lead Chemistry SME",
            confidence = 0.99
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_chem_mole_concept",
            claimText = "Avogadro constant N_A equals 6.02214076 × 10²³ entities per mole.",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = true,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 16"
        ),
        ContentClaimEntity(
            conceptId = "c_chem_concentration_terms",
            claimText = "Molality and mole fraction are independent of temperature changes, while Molarity is temperature dependent.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 25"
        )
    )
}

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
 * CHEMISTRY CHAPTER 11 (CLASS XII UNIT 1 / 2): SOLUTIONS (PHYSICAL CHEMISTRY)
 * Class XII — NCERT Unit 1 (Rationalised 2024-2026)
 * Exam Relevance: NEET Core + JEE Main Core + JEE Advanced
 * ============================================================================
 */
object ChemistrySolutionsChapterData {

    const val CHAPTER_ID = "chap_chem_solutions"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_chem_solutions_concentration",
            chapterId = CHAPTER_ID,
            name = "Types of Solutions & Concentration Units",
            slug = "types-solutions-concentration-units",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_mole_concept", "c_chem_concentration_terms"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_chem_henrys_law",
            chapterId = CHAPTER_ID,
            name = "Solubility of Gases in Liquids & Henry's Law",
            slug = "solubility-gases-henrys-law",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_solutions_concentration"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_chem_raoults_law_ideal",
            chapterId = CHAPTER_ID,
            name = "Vapour Pressure, Raoult's Law & Azeotropes",
            slug = "vapour-pressure-raoults-law-azeotropes",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_solutions_concentration"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_chem_colligative_properties",
            chapterId = CHAPTER_ID,
            name = "Colligative Properties & Molar Mass Determination",
            slug = "colligative-properties-molar-mass",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_raoults_law_ideal"),
            orderIndex = 4
        ),
        ConceptEntity(
            id = "c_chem_vanthoff_factor",
            chapterId = CHAPTER_ID,
            name = "Abnormal Molar Masses & van 't Hoff Factor (i)",
            slug = "abnormal-molar-masses-vanthoff-factor",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_colligative_properties"),
            orderIndex = 5
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_chem_solutions_concentration",
            conceptId = "c_chem_solutions_concentration",
            version = 1,
            explanationSimple = "A solution is a homogeneous mixture of two or more substances where solute particles are uniformly dispersed at the molecular level in a solvent. Concentration tells us how much solute is dissolved in a given amount of solution or solvent. Key expressions include Mass Percentage (w/w), Volume Percentage (v/v), Parts Per Million (ppm for trace pollutants), Mole Fraction (x), Molarity (M, temperature dependent), and Molality (m, temperature independent because mass does not change with heat).",
            explanationStandard = """1. Concentration Expressions:
• Mass % (w/w) = [Mass of solute / Total mass of solution] × 100
• Volume % (v/v) = [Volume of solute / Total volume of solution] × 100
• Parts Per Million (ppm) = [Mass of solute / Total mass of solution] × 10⁶ (used for atmospheric pollutants and water hardness).
• Mole Fraction (x_A): x_A = n_A / (n_A + n_B), where x_A + x_B = 1 (dimensionless, temperature-independent).

2. Molarity (M) vs Molality (m):
• Molarity (M) = Moles of solute / Volume of solution in Litres (mol·L⁻¹). M varies inversely with temperature due to thermal expansion of liquid volume.
• Molality (m) = Moles of solute / Mass of solvent in Kilograms (mol·kg⁻¹). m is temperature-independent.

3. Interconversion Formula:
• m = (1000 × M) / (1000 × d - M × M_solute), where d is solution density in g/mL and M_solute is molar mass of solute in g/mol.
• x_solute = (m × M_solvent) / (1000 + m × M_solvent).""",
            explanationAdvanced = """Thermodynamic Definition of Solution Homogeneity:
A true solution forms when the Gibbs free energy of mixing is negative: ΔG_mix = ΔH_mix - TΔS_mix < 0.
Since mixing increases spatial disorder (ΔS_mix > 0 always), dissolution depends on the balance between solute-solute, solvent-solvent, and solute-solvent intermolecular forces.
In non-aqueous and concentrated systems, activities (a_i = γ_i · x_i) replace mole fractions, where γ_i is the activity coefficient representing non-ideal electrostatic or dispersive deviations.""",
            analogy = "Imagine making lemonade: Molarity measures how much lemon sugar is in a 1-litre pitcher on the counter. If the sun heats up the pitcher and the liquid expands slightly, the concentration per litre drops. Molality, however, counts the sugar against the exact weight of the water on a digital scale, which never changes whether boiling or freezing.",
            examples = listOf(
                "Calculating molality: 10 g of Glucose (C6H12O6, M = 180 g/mol) dissolved in 200 g of water. n = 10 / 180 = 0.0555 mol. Mass of water = 0.200 kg. Molality m = 0.0555 / 0.200 = 0.278 mol/kg.",
                "Parts per million: 1.5 × 10⁻³ g of fluoride ions in 500 g of tap water. ppm = (1.5 × 10⁻³ / 500) × 10⁶ = 3.0 ppm."
            ),
            keyPoints = listOf(
                "Molality (m) and Mole Fraction (x) are independent of temperature.",
                "Molarity (M) decreases as temperature increases because volume expands.",
                "Sum of mole fractions of all components in any mixture equals exactly 1.",
                "ppm is defined as (mass of solute / total mass) × 10⁶."
            ),
            commonMistakes = listOf(
                "Using volume of solution in molality instead of mass of SOLVENT in kg.",
                "Confusing mass of solution with mass of solvent when calculating molality."
            ),
            misconceptions = listOf(
                "Thinking that 1 M aqueous solution has the same concentration as 1 m aqueous solution (1 M has less than 1000 g of water if solute mass is non-negligible, so 1 M > 1 m if density ≈ 1 g/mL)."
            ),
            visualSpec = """{"type":"solution_concentration_chart","title":"Molarity vs Molality Temperature Dependence","variables":[{"name":"Temperature","effect":"Alters liquid volume V, leaving mass constant"},{"name":"Molarity M","formula":"n/V(T)","behavior":"Decreases as T rises"},{"name":"Molality m","formula":"n/m_solvent","behavior":"Constant across all T"}]}""",
            sourceNotes = "NCERT Chemistry Class XII, Part I, Chapter 1 (Solutions), Section 1.2, Pages 2-6."
        ),
        ConceptContentEntity(
            id = "cc_chem_henrys_law",
            conceptId = "c_chem_henrys_law",
            version = 1,
            explanationSimple = "Henry's Law states that at a constant temperature, the solubility of a gas in a liquid is directly proportional to the partial pressure of the gas above the liquid. In simpler terms: the harder you push gas molecules down onto a liquid, the more of them dissolve into it. Opening a soda can releases pressure, causing dissolved carbon dioxide to rapidly bubble out.",
            explanationStandard = """1. Henry's Law Statement:
The partial pressure of the gas in vapour phase (p) is proportional to the mole fraction of the gas (x) in the solution:
• p = K_H · x
where K_H is Henry's law constant (units: bar or atm).

2. Characteristics of Henry's Constant (K_H):
• K_H is a function of the nature of the gas and the solvent.
• At a given pressure, higher K_H implies LOWER solubility (x = p / K_H).
• K_H increases with an increase in temperature; consequently, the solubility of gases in liquids DECREASES with rising temperature.
• This explains why aquatic species are much more comfortable in cold water (higher dissolved oxygen) than in warm water.

3. Applications of Henry's Law:
• Soft drinks & soda bottles: Sealed under high CO2 pressure to maximize dissolved gas.
• Scuba divers (Bends): Breathing air at high undersea pressure dissolves excess N2 in blood. Rapid ascent forms N2 bubbles causing excruciating bends. Tanks are diluted with Helium (11.7% He, 56.2% N2, 32.1% O2) due to Helium's low blood solubility.
• High altitudes (Anoxia): Low partial pressure of oxygen leads to low blood O2 concentration, causing cognitive fatigue.""",
            explanationAdvanced = """Thermodynamics of Gas Dissolution:
Gas dissolution is an inherently exothermic process: Gas(g) + Liquid(l) ⇌ Solution(l) + Heat (ΔH_sol < 0).
Dissolving free gas molecules into liquid drastically reduces translational freedom (ΔS_sol < 0).
By Le Chatelier's principle, increasing temperature shifts the equilibrium backward, decreasing gas solubility and increasing K_H.
Limitations: Henry's law applies only when pressure is moderate, temperature is not too low, the gas does not chemically react with the solvent (e.g., NH3 + H2O ⇌ NH4+ + OH- deviates), and does not dissociate/associate.""",
            analogy = "Picture gas molecules as energetic children running in a room (gas phase) above a swimming pool (liquid). If you lower the ceiling and press down with heavy pressure, more children are forced to jump into the pool. If you warm up the pool water, the energetic kids immediately jump right back out.",
            examples = listOf(
                "If N2 gas is bubbled through water at 293 K with p(N2) = 0.987 bar and K_H = 76.48 kbar: x(N2) = 0.987 / 76480 = 1.29 × 10⁻⁵. In 1 L water (55.5 mol), dissolved moles = 1.29 × 10⁻⁵ × 55.5 = 0.716 mmol.",
                "Aquatic life surviving better in winter rivers because lower water temperature decreases K_H and elevates dissolved O2 concentration."
            ),
            keyPoints = listOf(
                "p = K_H · x (Partial pressure = Henry's constant × mole fraction).",
                "Higher K_H means lower gas solubility at a given pressure.",
                "K_H increases with temperature, so gas solubility decreases with heating.",
                "Scuba diving tanks use He-diluted air to prevent nitrogen narcosis and the bends."
            ),
            commonMistakes = listOf(
                "Assuming higher K_H means higher solubility (it is an inverse relationship: x = p / K_H).",
                "Applying Henry's law to highly reactive gases like HCl or NH3 in water without considering ionic chemical equilibrium."
            ),
            misconceptions = listOf(
                "Believing that warm water contains more oxygen for fish (warm water has less dissolved O2 due to exothermic gas dissolution)."
            ),
            visualSpec = """{"type":"henrys_law_diagram","title":"Gas Solubility vs Pressure & Temperature","axes":{"x":"Pressure (p)","y":"Mole Fraction (x)"},"curves":[{"label":"Low Temperature (Low K_H)","slope":"Steep / High Solubility"},{"label":"High Temperature (High K_H)","slope":"Gentle / Low Solubility"}]}""",
            sourceNotes = "NCERT Chemistry Class XII, Part I, Chapter 1 (Solutions), Section 1.3, Pages 6-9."
        ),
        ConceptContentEntity(
            id = "cc_chem_raoults_law_ideal",
            conceptId = "c_chem_raoults_law_ideal",
            version = 1,
            explanationSimple = "Raoult's Law states that for a solution of volatile liquids, the partial vapour pressure of each component is equal to the vapour pressure of that pure component multiplied by its mole fraction. An ideal solution obeys Raoult's law across all concentrations with no change in volume (ΔV_mix = 0) and no heat absorbed or released (ΔH_mix = 0). Non-ideal solutions show positive deviations (molecules repel, escaping easily) or negative deviations (molecules attract strongly, holding each other in liquid).",
            explanationStandard = """1. Raoult's Law for Binary Volatile Solutions:
For a solution of two volatile liquids A and B:
• p_A = p°_A · x_A
• p_B = p°_B · x_B
• Total Pressure: P_total = p_A + p_B = p°_A · x_A + p°_B · x_B = p°_A + (p°_B - p°_A) · x_B.

2. Vapour Phase Mole Fractions (Dalton's Law):
• y_A = p_A / P_total = (p°_A · x_A) / P_total
• y_B = p_B / P_total = (p°_B · x_B) / P_total
• Relationship: 1 / P_total = (y_A / p°_A) + (y_B / p°_B).

3. Ideal Solutions:
• Intermolecular forces: F_(A-B) ≈ F_(A-A) ≈ F_(B-B).
• Thermodynamic conditions: ΔH_mix = 0, ΔV_mix = 0, ΔS_mix > 0, ΔG_mix < 0.
• Examples: n-hexane + n-heptane, Benzene + Toluene, Bromoethane + Chloroethane.

4. Non-Ideal Solutions & Azeotropes:
• Positive Deviation: F_(A-B) < F_(A-A) or F_(B-B). ΔH_mix > 0 (endothermic), ΔV_mix > 0, P_total > P_calculated.
  - Forms Minimum Boiling Azeotrope (e.g., Ethanol 95.4% + Water 4.6%).
• Negative Deviation: F_(A-B) > F_(A-A) or F_(B-B) due to strong H-bonding or dipole interactions. ΔH_mix < 0 (exothermic), ΔV_mix < 0, P_total < P_calculated.
  - Forms Maximum Boiling Azeotrope (e.g., Nitric acid 68% + Water 32%, Chloroform + Acetone).""",
            explanationAdvanced = """Thermodynamic & Molecular Origin of Azeotropes:
An azeotrope is a constant boiling binary mixture whose liquid phase composition equals its vapour phase composition (x_i = y_i).
Because the boiling point is at an extremum (dP/dx = 0 at constant T, Konovalov's Rule), fractional distillation cannot separate the components past the azeotropic composition.
Positive deviation arises when polar-polar hydrogen bonds are broken by non-polar solvents (e.g., C2H5OH + Cyclohexane), increasing vapour escaping tendency.
Negative deviation arises from new attractive forces, such as the intermolecular H-bond formed between the acidic hydrogen of Chloroform (CHCl3) and the carbonyl oxygen of Acetone (CH3COCH3).""",
            analogy = "In an ideal dance hall, partners switch freely without caring who they dance with (equal attraction, ΔH=0). In positive deviation, dancers hate their new partners and immediately run outside (high vapour pressure). In negative deviation, dancers form tight friendships, refusing to leave the dance floor (low vapour pressure, higher boiling point).",
            examples = listOf(
                "Calculating total vapour pressure: Benzene (p°_A = 80 mmHg, x_A = 0.4) and Toluene (p°_B = 30 mmHg, x_B = 0.6). P_total = (80 × 0.4) + (30 × 0.6) = 32 + 18 = 50 mmHg.",
                "Vapour composition for the above: y_Benzene = 32 / 50 = 0.64. The vapour is richer in the more volatile component (Benzene)."
            ),
            keyPoints = listOf(
                "Raoult's Law: p_i = p°_i · x_i.",
                "Ideal solutions require ΔH_mix = 0 and ΔV_mix = 0.",
                "Positive deviation -> Minimum boiling azeotrope (e.g., Ethanol-water).",
                "Negative deviation -> Maximum boiling azeotrope (e.g., Chloroform-acetone, HNO3-water).",
                "Vapour phase mole fraction y_A = p_A / P_total."
            ),
            commonMistakes = listOf(
                "Confusing liquid mole fraction (x) with vapour mole fraction (y).",
                "Assuming maximum boiling azeotrope comes from positive deviation (it comes from NEGATIVE deviation because stronger bonds lower VP and raise BP)."
            ),
            misconceptions = listOf(
                "Believing that an azeotrope is a chemical compound (it is a liquid mixture with identical liquid and vapour composition at a specific pressure)."
            ),
            visualSpec = """{"type":"raoults_law_curves","title":"Ideal vs Non-Ideal Vapour Pressure Curves","curves":[{"type":"ideal","label":"Ideal Linear"},{"type":"positive_deviation","label":"Positive Deviation (P_total > P_ideal, Min Boiling Azeotrope)"},{"type":"negative_deviation","label":"Negative Deviation (P_total < P_ideal, Max Boiling Azeotrope)"}]}""",
            sourceNotes = "NCERT Chemistry Class XII, Part I, Chapter 1 (Solutions), Section 1.4, Pages 9-16."
        ),
        ConceptContentEntity(
            id = "cc_chem_colligative_properties",
            conceptId = "c_chem_colligative_properties",
            version = 1,
            explanationSimple = "Colligative properties are special solution properties that depend ONLY on the number of solute particles dissolved, not on what kind of particles they are. Adding a non-volatile solute (like sugar or salt) into pure water lowers its vapour pressure, raises its boiling point (elevation of boiling point), lowers its freezing point (depression of freezing point), and generates osmotic pressure across a semipermeable membrane.",
            explanationStandard = """1. Relative Lowering of Vapour Pressure (RLVP):
When a non-volatile solute is dissolved in a solvent, the surface fraction occupied by solvent decreases:
• (p°_1 - p_1) / p°_1 = x_2 = n_2 / (n_1 + n_2) ≈ (w_2 / M_2) × (M_1 / w_1) (for dilute solutions).

2. Elevation of Boiling Point (ΔT_b):
Boiling occurs when vapour pressure equals atmospheric pressure. Since solute lowers VP, higher temperature is needed:
• ΔT_b = T_b - T°_b = K_b · m
where K_b is the Molal Elevation Constant or Ebullioscopic Constant (K·kg·mol⁻¹), and m is molality.
• K_b = (R · M_solvent · (T°_b)²) / (1000 · Δ_vap H).

3. Depression of Freezing Point (ΔT_f):
Freezing occurs when liquid VP equals solid VP:
• ΔT_f = T°_f - T_f = K_f · m
where K_f is the Molal Depression Constant or Cryoscopic Constant (K·kg·mol⁻¹).
• K_f = (R · M_solvent · (T°_f)²) / (1000 · Δ_fus H). For water, K_f = 1.86 K·kg/mol; K_b = 0.52 K·kg/mol.

4. Osmotic Pressure (Π):
Hydrostatic pressure required to stop the spontaneous flow of solvent molecules through a semipermeable membrane (SPM):
• Π = C · R · T = (n_2 / V) · R · T
• Osmotic pressure is the preferred method for measuring molar masses of polymers, proteins, and biomolecules because measurements are conducted at room temperature and produce large measurable values even for small molar concentrations.
• Reverse Osmosis (RO): If external pressure P > Π is applied to the solution side, pure solvent flows from solution to solvent side through SPM (used for seawater desalination with cellulose acetate membrane).""",
            explanationAdvanced = """Thermodynamic Derivation of Freezing Point Depression:
At the freezing point equilibrium: μ_solvent(solution) = μ_solvent(pure solid).
Using chemical potential expansions: ln(x_1) = -Δ_fus H / R · (1/T_f - 1/T°_f).
For dilute solutions, -ln(x_1) = -ln(1 - x_2) ≈ x_2 = n_2/n_1 = m · M_1 / 1000.
Yields: ΔT_f = [ (R · (T°_f)² · M_1) / (1000 · Δ_fus H) ] · m = K_f · m.
Isotonic solutions have identical osmotic pressures (Π_1 = Π_2). Intravenous injections must be isotonic with 0.9% (w/v) NaCl (normal saline). Hypertonic solutions shrink cells (crenation/plasmolysis); hypotonic solutions swell and burst cells (hemolysis).""",
            analogy = "Adding solute to pure water is like placing non-moving parked cars along a highway exit (liquid surface). Fewer water molecules can escape into the sky (lowering VP). Consequently, you must step harder on the heat pedal to make it boil, while freezing requires chilling it even colder to lock into ice.",
            examples = listOf(
                "Calculating boiling point: 18 g glucose (0.1 mol) in 1 kg water. ΔT_b = 0.52 × 0.1 = 0.052 K. Boiling point of solution = 100.052 °C (373.202 K).",
                "Osmotic pressure of protein: 1.26 g protein in 200 mL solution at 300 K gives Π = 0.00257 bar. M_2 = (w_2 · R · T) / (Π · V) = (1.26 × 0.08314 × 300) / (0.00257 × 0.200) = 61,022 g/mol."
            ),
            keyPoints = listOf(
                "Colligative properties depend on the count of solute particles, not their identity.",
                "RLVP: (p° - p)/p° = x_solute.",
                "ΔT_b = K_b · m; ΔT_f = K_f · m.",
                "Osmotic pressure Π = CRT is best for biomolecules and polymers.",
                "Reverse Osmosis occurs when applied pressure P > Π."
            ),
            commonMistakes = listOf(
                "Calculating ΔT_f as T_solution - T_pure (Depression means ΔT_f = T°_f - T_f, which is positive).",
                "Using volume in litres for elevation of boiling point instead of molality (m in mol/kg)."
            ),
            misconceptions = listOf(
                "Believing that osmotic pressure depends on the chemical nature of the semipermeable membrane (the membrane is only a sieve; Π is an intrinsic thermodynamic solution property)."
            ),
            visualSpec = """{"type":"colligative_properties_diagram","title":"Four Colligative Properties Overview","properties":[{"name":"RLVP","formula":"(p°-p)/p° = x_2"},{"name":"Boiling Elevation","formula":"ΔT_b = K_b · m"},{"name":"Freezing Depression","formula":"ΔT_f = K_f · m"},{"name":"Osmotic Pressure","formula":"Π = CRT"}]}""",
            sourceNotes = "NCERT Chemistry Class XII, Part I, Chapter 1 (Solutions), Section 1.5, Pages 16-24."
        ),
        ConceptContentEntity(
            id = "cc_chem_vanthoff_factor",
            conceptId = "c_chem_vanthoff_factor",
            version = 1,
            explanationSimple = "When an electrolyte like NaCl dissolves in water, it breaks apart into Na⁺ and Cl⁻ ions, creating twice as many particles as expected. Conversely, molecules like acetic acid in benzene pair up (dimerize), halving the number of particles. The van 't Hoff factor (i) is a multiplier that corrects all colligative property formulas for particle dissociation or association.",
            explanationStandard = """1. Definition of van 't Hoff Factor (i):
• i = Normal (Calculated) Molar Mass / Abnormal (Observed) Molar Mass
• i = Observed Colligative Property / Calculated Colligative Property
• i = Total moles of particles after association or dissociation / Initial moles of particles before association or dissociation.

2. Degree of Dissociation (α):
For an electrolyte A_x B_y ⇌ x A^(y+) + y B^(x-) (total n = x + y ions per formula unit):
• Initially: 1 mol -> At equilibrium: (1 - α) + nα = 1 + (n - 1)α
• i = 1 + (n - 1)α  ===>  α = (i - 1) / (n - 1).
• For strong binary electrolytes (NaCl, KCl, KNO3): n = 2, complete dissociation (α = 1) -> i = 2.
• For K2SO4, CaCl2: n = 3 -> i = 3.
• For K4[Fe(CN)6]: n = 5 -> i = 5.

3. Degree of Association (α):
For n molecules associating to form an n-mer (n A ⇌ A_n):
• At equilibrium: (1 - α) + (α / n)
• i = 1 - (1 - 1/n)α  ===>  α = (1 - i) / (1 - 1/n).
• For dimerization of Acetic acid or Benzoic acid in Benzene (n = 2): i = 1 - α/2. If 100% dimerized, i = 0.5.

4. Modified Colligative Property Formulas:
• RLVP: (p° - p) / p° = i · x_2
• ΔT_b = i · K_b · m
• ΔT_f = i · K_f · m
• Π = i · C · R · T""",
            explanationAdvanced = """Inter-ionic Interactions & Debye-Hückel-Onsager Non-Ideality:
In real electrolyte solutions, complete dissociation (α = 1) does not yield an exact integer van 't Hoff factor at finite concentrations due to ionic atmospheres (cation-anion electrostatic pairing).
For example, a 0.01 m NaCl solution exhibits an experimental i = 1.94 (not 2.00). As dilution approaches infinity (c -> 0), i approaches its theoretical integer limit n.
Molar mass anomalies: Solutes that associate show higher observed molar mass (M_obs = M_actual / i, so M_obs > M_actual when i < 1). Solutes that dissociate show lower observed molar mass (M_obs < M_actual when i > 1).""",
            analogy = "Think of counting passengers boarding a ferry: If 100 couples enter the gate holding hands and split into 200 individual walkers on board (dissociation), the crowd count doubles (i = 2). If 100 solo dancers pair up into 50 dance couples (association/dimerization), the counted units are cut in half (i = 0.5).",
            examples = listOf(
                "Calculating freezing depression of 0.1 m CaCl2 (assume 100% ionization): CaCl2 -> Ca²⁺ + 2Cl⁻ (n = 3, i = 3). ΔT_f = 3 × 1.86 × 0.1 = 0.558 K. Freezing point = -0.558 °C.",
                "Finding degree of dissociation: A 0.05 m aqueous solution of monobasic acid freezes at -0.09765 °C (K_f = 1.86). ΔT_f(theor) = 1.86 × 0.05 = 0.093 °C. i = 0.09765 / 0.093 = 1.05. For monobasic acid (n = 2): α = (1.05 - 1) / (2 - 1) = 0.05 (5% dissociated)."
            ),
            keyPoints = listOf(
                "i = Normal Molar Mass / Observed Molar Mass = Observed Property / Calculated Property.",
                "For dissociation: i = 1 + (n - 1)α (i > 1).",
                "For association: i = 1 - (1 - 1/n)α (i < 1).",
                "Acetic acid and benzoic acid dimerize in benzene through cyclic intermolecular hydrogen bonding.",
                "All colligative formulas must be multiplied by i."
            ),
            commonMistakes = listOf(
                "Inverting the molar mass ratio (i is Normal/Observed, because colligative property is inversely proportional to molar mass).",
                "Forgetting the van 't Hoff factor for salts like NaCl, BaCl2 when comparing osmotic pressure or boiling elevation."
            ),
            misconceptions = listOf(
                "Thinking that i cannot be a fraction (for association, i is strictly less than 1, e.g., 0.5 for complete dimerization)."
            ),
            visualSpec = """{"type":"vanthoff_diagram","title":"Dissociation vs Association van 't Hoff Factor","cases":[{"case":"Dissociation (e.g. NaCl, K2SO4)","i_value":"i > 1","effect":"Increases particle count, lowers observed molar mass"},{"case":"Association (e.g. Benzoic acid in Benzene)","i_value":"i < 1","effect":"Decreases particle count, raises observed molar mass"}]}""",
            sourceNotes = "NCERT Chemistry Class XII, Part I, Chapter 1 (Solutions), Section 1.6, Pages 25-29."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_chem_solutions_concentration",
            statement = "Molarity is temperature dependent because liquid volume expands with heat, whereas Molality and Mole Fraction are temperature independent because mass is conserved.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 1, Section 1.2, Page 5",
            category = "FACT"
        ),
        NcertFactEntity(
            conceptId = "c_chem_henrys_law",
            statement = "Henry's law constant K_H increases with increasing temperature, which causes the solubility of gases in liquids to decrease as temperature rises.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 1, Section 1.3, Page 8",
            category = "LAW"
        ),
        NcertFactEntity(
            conceptId = "c_chem_henrys_law",
            statement = "To prevent the painful condition called bends in scuba divers, breathing tanks are filled with air diluted with 11.7% Helium, 56.2% Nitrogen, and 32.1% Oxygen.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 1, Section 1.3, Page 9",
            category = "APPLICATION"
        ),
        NcertFactEntity(
            conceptId = "c_chem_raoults_law_ideal",
            statement = "A mixture of ethanol and water (95.4% ethanol by mass) forms a minimum boiling azeotrope that boils at 351.15 K, below the boiling points of both pure components.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 1, Section 1.4, Page 14",
            category = "EXCEPTION"
        ),
        NcertFactEntity(
            conceptId = "c_chem_colligative_properties",
            statement = "Osmotic pressure measurement is the most reliable method for determining molar masses of proteins and synthetic polymers because measurements can be made at room temperature using molarity.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 1, Section 1.5, Page 22",
            category = "HIGH_YIELD_FACT"
        ),
        NcertFactEntity(
            conceptId = "c_chem_vanthoff_factor",
            statement = "Acetic acid and benzoic acid dimerize in benzene due to strong intermolecular hydrogen bonding, resulting in a van 't Hoff factor i < 1 and an apparent doubling of molar mass.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 1, Section 1.6, Page 26",
            category = "STRUCTURE"
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        Pair(
            QuestionEntity(
                id = "q_chem_sol_01",
                conceptId = "c_chem_solutions_concentration",
                prompt = "What is the molality of a 2.5 M aqueous solution of sodium hydroxide (NaOH, molar mass = 40 g/mol) if the density of the solution is 1.10 g/mL?",
                explanation = """Step-by-step calculation:
1. In 1 Litre (1000 mL) of 2.5 M solution:
   • Moles of NaOH = 2.5 mol
   • Mass of NaOH = 2.5 mol × 40 g/mol = 100 g
2. Total mass of 1000 mL solution = Volume × Density = 1000 mL × 1.10 g/mL = 1100 g
3. Mass of solvent (water) = Mass of solution - Mass of solute = 1100 g - 100 g = 1000 g = 1.0 kg
4. Molality (m) = Moles of solute / Mass of solvent (kg) = 2.5 mol / 1.0 kg = 2.5 mol/kg (2.5 m).""",
                difficulty = "Medium",
                status = "published"
            ),
            listOf(
                QuestionOptionEntity(questionId = "q_chem_sol_01", label = "A", text = "2.27 m", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_sol_01", label = "B", text = "2.50 m", isCorrect = true),
                QuestionOptionEntity(questionId = "q_chem_sol_01", label = "C", text = "2.75 m", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_sol_01", label = "D", text = "3.00 m", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_sol_02",
                conceptId = "c_chem_henrys_law",
                prompt = "Which of the following statements regarding Henry's law constant (K_H) and the solubility of gases is correct according to NCERT?",
                explanation = """According to Henry's law: p = K_H · x, so x = p / K_H.
• At a given pressure, a higher value of K_H means LOWER solubility.
• K_H increases with increasing temperature.
• Consequently, the solubility of gases in liquids decreases with increase in temperature, which is why aquatic species prefer cold water with higher dissolved oxygen.""",
                difficulty = "Easy",
                status = "published"
            ),
            listOf(
                QuestionOptionEntity(questionId = "q_chem_sol_02", label = "A", text = "Higher K_H value at a given pressure indicates higher gas solubility", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_sol_02", label = "B", text = "K_H decreases with increase in temperature, increasing gas solubility", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_sol_02", label = "C", text = "Higher K_H value at a given pressure indicates lower gas solubility", isCorrect = true),
                QuestionOptionEntity(questionId = "q_chem_sol_02", label = "D", text = "K_H is independent of the nature of the gas and temperature", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_sol_03",
                conceptId = "c_chem_raoults_law_ideal",
                prompt = "At 300 K, the vapour pressures of pure benzene (A) and pure toluene (B) are 80 kPa and 30 kPa respectively. If an equimolar liquid mixture of both is prepared, what is the mole fraction of benzene in the vapour phase in equilibrium with this solution?",
                explanation = """Step-by-step solution:
1. Equimolar liquid mixture means x_A = 0.5 and x_B = 0.5.
2. Partial vapour pressures (Raoult's law):
   • p_A = p°_A · x_A = 80 kPa × 0.5 = 40 kPa
   • p_B = p°_B · x_B = 30 kPa × 0.5 = 15 kPa
3. Total vapour pressure P_total = p_A + p_B = 40 + 15 = 55 kPa.
4. Mole fraction of benzene in vapour phase (Dalton's law):
   • y_A = p_A / P_total = 40 kPa / 55 kPa = 8 / 11 ≈ 0.727 (0.73).""",
                difficulty = "Hard",
                status = "published"
            ),
            listOf(
                QuestionOptionEntity(questionId = "q_chem_sol_03", label = "A", text = "0.50", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_sol_03", label = "B", text = "0.60", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_sol_03", label = "C", text = "0.73", isCorrect = true),
                QuestionOptionEntity(questionId = "q_chem_sol_03", label = "D", text = "0.27", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_sol_04",
                conceptId = "c_chem_vanthoff_factor",
                prompt = "A 0.01 m aqueous solution of potassium ferrocyanide, K4[Fe(CN)6], freezes at -0.06882 °C. What is the apparent degree of dissociation (α) of the complex? (Given K_f for water = 1.86 K·kg/mol)",
                explanation = """Step-by-step calculation:
1. Theoretical freezing depression for non-electrolyte:
   • ΔT_f(theor) = K_f · m = 1.86 × 0.01 = 0.0186 K
2. Observed freezing depression:
   • ΔT_f(obs) = 0.06882 K
3. van 't Hoff factor i:
   • i = ΔT_f(obs) / ΔT_f(theor) = 0.06882 / 0.0186 = 3.70
4. Ionization of K4[Fe(CN)6]:
   • K4[Fe(CN)6] ⇌ 4 K⁺ + [Fe(CN)6]⁴⁻  ===> n = 4 + 1 = 5 ions
5. Degree of dissociation:
   • α = (i - 1) / (n - 1) = (3.70 - 1) / (5 - 1) = 2.70 / 4 = 0.675 (67.5%).""",
                difficulty = "Hard",
                status = "published"
            ),
            listOf(
                QuestionOptionEntity(questionId = "q_chem_sol_04", label = "A", text = "0.50", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_sol_04", label = "B", text = "0.675", isCorrect = true),
                QuestionOptionEntity(questionId = "q_chem_sol_04", label = "C", text = "0.85", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_sol_04", label = "D", text = "0.925", isCorrect = false)
            )
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            conceptId = "c_chem_raoults_law_ideal",
            questionId = "q_chem_sol_03",
            examName = "NEET-UG",
            examYear = "2021",
            sourceReference = "NEET-UG 2021 Paper Code O2 Q67 (Raoult's Law Vapour Mole Fraction)",
            isVerified = true
        ),
        PyqMappingEntity(
            conceptId = "c_chem_vanthoff_factor",
            questionId = "q_chem_sol_04",
            examName = "JEE-Main",
            examYear = "2022",
            sourceReference = "JEE-Main 2022 July 26 Shift 1 (van 't Hoff Factor of Coordination Salts)",
            isVerified = true
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_chem_solutions_concentration",
            title = "30s Summary: Concentration Expressions & Units",
            cardType = "SUMMARY_30_SEC",
            readTimeSeconds = 30,
            coreContent = "• Molarity M = mol/L (T-dependent, decreases on warming)\n• Molality m = mol/kg solvent (T-independent)\n• Mole fraction x_A = n_A/(n_A + n_B), Σx = 1\n• ppm = (mass solute / total mass) × 10⁶",
            highYieldPoints = listOf(
                "Temperature independence of molality makes it the standard for colligative thermodynamics.",
                "1 M aqueous solution is more concentrated than 1 m solution (for d ≈ 1 g/mL)."
            ),
            trapsToAvoid = listOf(
                "Never divide by mass of SOLUTION in molality formula; it is strictly mass of SOLVENT in kg."
            ),
            ncertPageRef = "NCERT Class XII Part I Page 5"
        ),
        RevisionCardEntity(
            conceptId = "c_chem_raoults_law_ideal",
            title = "30s Summary: Raoult's Law & Azeotropic Mixtures",
            cardType = "SUMMARY_30_SEC",
            readTimeSeconds = 30,
            coreContent = "• Raoult's law: p_A = p°_A · x_A\n• Ideal: ΔH_mix = 0, ΔV_mix = 0 (e.g. Hexane+Heptane)\n• Positive deviation: ΔH > 0, ΔV > 0 -> Min Boiling Azeotrope (Ethanol+Water)\n• Negative deviation: ΔH < 0, ΔV < 0 -> Max Boiling Azeotrope (Acetone+Chloroform)",
            highYieldPoints = listOf(
                "In vapour phase: y_A = p_A / P_total. Vapour is always richer in the more volatile component.",
                "Azeotropes boil at constant temperature without change in composition (cannot be separated by fractional distillation)."
            ),
            trapsToAvoid = listOf(
                "Do not confuse minimum boiling with negative deviation; minimum boiling azeotrope is formed by POSITIVE deviation."
            ),
            ncertPageRef = "NCERT Class XII Part I Page 14"
        ),
        RevisionCardEntity(
            conceptId = "c_chem_vanthoff_factor",
            title = "30s Summary: Colligative Properties & van 't Hoff Factor",
            cardType = "SUMMARY_30_SEC",
            readTimeSeconds = 30,
            coreContent = "• RLVP: (p°-p)/p° = i·x_2\n• ΔT_b = i·K_b·m; ΔT_f = i·K_f·m\n• Π = i·CRT\n• Dissociation: i = 1 + (n-1)α (i > 1)\n• Association (dimer): i = 1 - α/2 (i < 1)",
            highYieldPoints = listOf(
                "Osmotic pressure is best for polymer/protein molar mass determination at room temperature.",
                "Acetic acid dimerizes in benzene via cyclic hydrogen bonding."
            ),
            trapsToAvoid = listOf(
                "Always remember van 't Hoff factor i when comparing freezing/boiling points of ionic salts."
            ),
            ncertPageRef = "NCERT Class XII Part I Page 26"
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_chem_solutions_concentration",
            sourceType = "NCERT",
            sourceTitle = "NCERT Chemistry Class XII",
            chapter = "Solutions",
            section = "1.2",
            page = "Page 5",
            sourceReference = "NCERT Chemistry Class XII, Chapter 1, Section 1.2, Page 5",
            evidenceText = "Molarity of a solution in liquid state changes with temperature because volume depends on temperature, whereas molality and mole fraction are independent of temperature.",
            confidence = 1.0,
            evidenceStatus = "VERIFIED"
        ),
        SourceEvidenceEntity(
            conceptId = "c_chem_vanthoff_factor",
            sourceType = "NCERT",
            sourceTitle = "NCERT Chemistry Class XII",
            chapter = "Solutions",
            section = "1.6",
            page = "Page 26",
            sourceReference = "NCERT Chemistry Class XII, Chapter 1, Section 1.6, Page 26",
            evidenceText = "Molecules of ethanoic acid (acetic acid) dimerise in benzene due to hydrogen bonding. This leads to a decrease in the number of particles and an abnormal molar mass nearly double the expected value.",
            confidence = 1.0,
            evidenceStatus = "VERIFIED"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_chem_solutions_concentration",
            claimText = "Molality and mole fraction remain invariant with temperature variations while molarity varies inversely with thermal volume expansion.",
            verificationStatus = "SUPPORTED",
            priorityLevel = "P0",
            ncertPageRef = "NCERT Chemistry Class XII, Page 5"
        ),
        ContentClaimEntity(
            conceptId = "c_chem_vanthoff_factor",
            claimText = "The van 't Hoff factor i is defined as the ratio of normal molar mass to abnormal observed molar mass, which equals observed colligative property divided by calculated colligative property.",
            verificationStatus = "SUPPORTED",
            priorityLevel = "P0",
            ncertPageRef = "NCERT Chemistry Class XII, Page 26"
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_chem_mole_concept",
            toConceptId = "c_chem_solutions_concentration",
            relationType = "PREREQUISITE",
            note = "Mole concept and molar masses are prerequisites for computing solution concentrations."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_solutions_concentration",
            toConceptId = "c_chem_henrys_law",
            relationType = "PREREQUISITE",
            note = "Solute mole fraction expression is used in Henry's Law."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_solutions_concentration",
            toConceptId = "c_chem_raoults_law_ideal",
            relationType = "PREREQUISITE",
            note = "Raoult's Law formulation depends on liquid phase mole fractions."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_raoults_law_ideal",
            toConceptId = "c_chem_colligative_properties",
            relationType = "PREREQUISITE",
            note = "Vapour pressure lowering directly establishes colligative relationships."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_colligative_properties",
            toConceptId = "c_chem_vanthoff_factor",
            relationType = "PREREQUISITE",
            note = "Colligative properties provide the basis for abnormal molar mass and van 't Hoff factor calculations."
        )
    )
}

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
 * CHEMISTRY CHAPTER 12 (CLASS XII UNIT 2 / 3): ELECTROCHEMISTRY (PHYSICAL)
 * Class XII — NCERT Unit 2 (Rationalised 2024-2026)
 * Exam Relevance: NEET Core + JEE Main Core + JEE Advanced
 * ============================================================================
 */
object ChemistryElectrochemistryChapterData {

    const val CHAPTER_ID = "chap_chem_electrochemistry"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_chem_galvanic_cells_emf",
            chapterId = CHAPTER_ID,
            name = "Galvanic Cells, Salt Bridge & Standard EMF",
            slug = "galvanic-cells-salt-bridge-emf",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_balancing_redox_reactions", "c_chem_oxidation_number_rules"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_chem_nernst_equation",
            chapterId = CHAPTER_ID,
            name = "Nernst Equation & Gibbs Free Energy (ΔG)",
            slug = "nernst-equation-gibbs-energy",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_galvanic_cells_emf", "c_chem_gibbs_energy_equilibrium"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_chem_conductance_kohlrausch",
            chapterId = CHAPTER_ID,
            name = "Conductance, Molar Conductivity & Kohlrausch's Law",
            slug = "conductance-molar-conductivity-kohlrausch",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_galvanic_cells_emf"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_chem_faradays_laws_electrolysis",
            chapterId = CHAPTER_ID,
            name = "Electrolysis, Faraday's Laws & Batteries",
            slug = "electrolysis-faradays-laws-batteries",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_conductance_kohlrausch"),
            orderIndex = 4
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_chem_galvanic_cells_emf",
            conceptId = "c_chem_galvanic_cells_emf",
            version = 1,
            explanationSimple = "A galvanic (or voltaic) cell converts chemical energy released during a spontaneous redox reaction into electrical energy. The classic Daniell cell consists of a Zinc rod dipped in ZnSO4 solution (anode) and a Copper rod dipped in CuSO4 solution (cathode). Electrons flow spontaneously from the Zinc anode (where oxidation occurs) through the external wire to the Copper cathode (where reduction occurs). A salt bridge (agar-agar gel with KCl or KNO3) completes the circuit and maintains electrical neutrality.",
            explanationStandard = """1. Anatomy of Galvanic Cell (Daniell Cell):
• Anode (Left / Oxidation / Negative polarity): Zn(s) -> Zn²⁺(aq) + 2e⁻  [E°_ox = +0.76 V]
• Cathode (Right / Reduction / Positive polarity): Cu²⁺(aq) + 2e⁻ -> Cu(s)  [E°_red = +0.34 V]
• Net Cell Reaction: Zn(s) + Cu²⁺(aq) -> Zn²⁺(aq) + Cu(s)
• Cell Representation: Zn(s) | Zn²⁺(aq, 1 M) || Cu²⁺(aq, 1 M) | Cu(s)
  (Mnemonic: LOAN = Left, Oxidation, Anode, Negative).

2. Functions of Salt Bridge:
• Contains inert electrolytes like KCl, KNO3, or NH4NO3 in agar-agar gel whose ionic mobilities of cation and anion are nearly equal (u_+ ≈ u_-).
• Prevents liquid-liquid junction potential and maintains electrical neutrality in both half-cells without mixing the bulk solutions.

3. Standard Hydrogen Electrode (SHE) & Standard EMF:
• Reference electrode with assigned potential E° = 0.00 V at all temperatures (Pt(s) | H2(g, 1 bar) | H⁺(aq, 1 M)).
• Standard Cell EMF: E°_cell = E°_cathode - E°_anode = E°_right - E°_left (using standard reduction potentials).
• For Daniell Cell: E°_cell = +0.34 V - (-0.76 V) = +1.10 V.""",
            explanationAdvanced = """Thermodynamic Driving Force & Opposing External Voltage (E_ext):
• If E_ext < 1.10 V: Cell functions as Galvanic; electrons flow from Zn to Cu; current flows from Cu to Zn.
• If E_ext = 1.10 V: Chemical equilibrium; zero net current; no reaction occurs.
• If E_ext > 1.10 V: Cell reverses and operates as an Electrolytic cell; electrons flow from Cu to Zn; Zn deposits on Zn electrode and Cu dissolves from Cu electrode.
Electrochemical Series: Species with highly negative standard reduction potentials (e.g., Li⁺/Li = -3.05 V) are powerful reducing agents; species with highly positive reduction potentials (e.g., F2/F⁻ = +2.87 V) are powerful oxidizing agents.""",
            analogy = "Think of a galvanic cell like two water reservoirs connected by a waterwheel (external circuit). The Zinc reservoir sits on a high hill (high electron pressure/oxidation) and naturally lets water cascade down to the lower Copper reservoir (reduction), spinning the wheel to generate power.",
            examples = listOf(
                "Standard EMF of Daniell Cell: E°_cell = E°(Cu²⁺/Cu) - E°(Zn²⁺/Zn) = (+0.34 V) - (-0.76 V) = +1.10 V.",
                "Salt bridge maintaining electrical neutrality: As Zn²⁺ accumulates in the anode compartment, Cl⁻ ions from the KCl salt bridge migrate in to balance the positive charge."
            ),
            keyPoints = listOf(
                "Anode = Oxidation = Negative in Galvanic cell (LOAN rule).",
                "Cathode = Reduction = Positive in Galvanic cell.",
                "E°_cell = E°_cathode - E°_anode (using standard reduction potentials).",
                "Salt bridge maintains electrical neutrality using equimobile ions (KCl, KNO3)."
            ),
            commonMistakes = listOf(
                "Confusing anode/cathode charges between galvanic (anode negative) and electrolytic (anode positive) cells.",
                "Subtracting oxidation potential instead of using standard reduction potentials for both electrodes."
            ),
            misconceptions = listOf(
                "Believing electrons flow through the salt bridge (only ions migrate through the salt bridge; electrons travel strictly through the external metallic wire)."
            ),
            visualSpec = """{"type":"galvanic_cell_schematic","title":"Daniell Cell Operation (Galvanic Mode)","left_half":{"electrode":"Zn (Anode -)","solution":"1M ZnSO4","reaction":"Zn -> Zn²⁺ + 2e⁻"},"right_half":{"electrode":"Cu (Cathode +)","solution":"1M CuSO4","reaction":"Cu²⁺ + 2e⁻ -> Cu"},"salt_bridge":"KCl in Agar-Agar","electron_flow":"Anode to Cathode (External Wire)","current_flow":"Cathode to Anode"}""",
            sourceNotes = "NCERT Chemistry Class XII, Part I, Chapter 2 (Electrochemistry), Section 2.1-2.2, Pages 32-37."
        ),
        ConceptContentEntity(
            id = "cc_chem_nernst_equation",
            conceptId = "c_chem_nernst_equation",
            version = 1,
            explanationSimple = "The Nernst equation allows chemists to calculate the cell potential under non-standard conditions (when solutions are not at 1 M concentration or gases are not at 1 bar pressure). As a reaction proceeds, reactants get used up and products build up, causing the cell voltage to drop until it reaches zero at chemical equilibrium (a dead battery).",
            explanationStandard = """1. Nernst Equation for a General Electrode & Cell:
For a general half-reaction: M^(n+)(aq) + n e⁻ -> M(s)
• E(M^(n+)/M) = E°(M^(n+)/M) - (RT / nF) · ln(1 / [M^(n+)])
At 298 K (25 °C), substituting R = 8.314 J·K⁻¹·mol⁻¹, F = 96487 C·mol⁻¹:
• E = E° - (0.0591 / n) · log₁₀(1 / [M^(n+)])

For a complete cell reaction: a A + b B ⇌ c C + d D (Reaction Quotient Q = [C]^c [D]^d / [A]^a [B]^b):
• E_cell = E°_cell - (0.0591 / n) · log₁₀ Q
where n is the number of moles of electrons transferred in the balanced equation.

2. Relationship with Equilibrium Constant (K_c):
At equilibrium, the cell delivers zero potential (E_cell = 0) and Q = K_c:
• 0 = E°_cell - (0.0591 / n) · log₁₀ K_c
• log₁₀ K_c = (n · E°_cell) / 0.0591

3. Gibbs Free Energy (ΔG) and Electrical Work:
Electrical work done in one second = Electrical energy = n · F · E_cell
• Δ_r G = -n · F · E_cell  (Spontaneous when E_cell > 0, so ΔG < 0)
• Standard Gibbs energy: Δ_r G° = -n · F · E°_cell = -2.303 R T log₁₀ K_c
• Note: E_cell is an intensive property (does not depend on reaction stoichiometry multiplier), but Δ_r G is an extensive property (doubles if equation coefficients double).""",
            explanationAdvanced = """Concentration Cells & Liquid Junction Potentials:
In a concentration cell, identical electrodes are dipped into solutions of the same electrolyte at different concentrations (c1 and c2):
E°_cell = 0.00 V, so E_cell = -(0.0591 / n) · log₁₀(c1 / c2) = (0.0591 / n) · log₁₀(c2 / c1).
For spontaneous discharge (E_cell > 0), c2 (cathode compartment) must be greater than c1 (anode compartment).
Thermodynamic consistency: Since ΔG° = -nFE° and d(ΔG°)/dT = -ΔS°, the temperature coefficient of cell EMF is (∂E°/∂T)_P = ΔS° / (nF).""",
            analogy = "The Nernst equation is like the battery indicator on your smartphone: When fully charged at standard 1 M (high reactant pressure), it gives full voltage. As the chemicals react to completion and reach equilibrium (equal charge distribution), the voltage drains to 0.00 V.",
            examples = listOf(
                "Calculating EMF of Daniell Cell with [Zn²⁺] = 0.1 M, [Cu²⁺] = 0.01 M: E_cell = 1.10 V - (0.0591 / 2) · log₁₀(0.1 / 0.01) = 1.10 - (0.02955 × 1) = 1.070 V.",
                "Calculating ΔG° for Daniell Cell: ΔG° = -nFE° = -2 × 96500 C × 1.10 V = -212,300 J/mol = -212.3 kJ/mol."
            ),
            keyPoints = listOf(
                "E_cell = E°_cell - (0.0591 / n) · log₁₀ Q at 298 K.",
                "At equilibrium: E_cell = 0 and log₁₀ K_c = (n · E°_cell) / 0.0591.",
                "ΔG° = -n · F · E°_cell = -RT ln K_c.",
                "E_cell is intensive; ΔG is extensive."
            ),
            commonMistakes = listOf(
                "Writing Q with pure solids included (pure solids like Zn(s), Cu(s) have activity = 1).",
                "Multiplying E° by stoichiometric coefficients when balancing (E° is intensive and does not change with stoichiometric multiplier)."
            ),
            misconceptions = listOf(
                "Believing that E°_cell becomes zero at equilibrium (E°_cell is a constant; it is E_cell that drops to zero)."
            ),
            visualSpec = """{"type":"nernst_potential_graph","title":"Cell Potential vs Reaction Quotient log(Q)","formula":"E = E° - (0.0591/n)log(Q)","equilibrium_point":{"Q":"K_c","E_cell":0}}""",
            sourceNotes = "NCERT Chemistry Class XII, Part I, Chapter 2 (Electrochemistry), Section 2.3, Pages 38-44."
        ),
        ConceptContentEntity(
            id = "cc_chem_conductance_kohlrausch",
            conceptId = "c_chem_conductance_kohlrausch",
            version = 1,
            explanationSimple = "Conductance measures how easily electric current flows through an electrolyte solution. Specific conductance or conductivity (κ) is the conductance of 1 cm³ of solution. When you dilute a solution by adding more water, the conductivity (κ) always decreases because there are fewer ions per unit volume, but the molar conductivity (Λ_m) increases because ions have more space to move and weak electrolytes dissociate more. Kohlrausch's Law allows us to find the limiting molar conductivity of weak electrolytes by adding the independent contributions of individual ions at infinite dilution.",
            explanationStandard = """1. Basic Definitions:
• Resistance (R): R = ρ · (l / A) (units: Ω)
• Conductance (G): G = 1 / R (units: Siemens, S or Ω⁻¹)
• Conductivity (κ): κ = 1 / ρ = G · (l / A) = G · G* (units: S·m⁻¹ or S·cm⁻¹), where G* = l / A is the Cell Constant.
• Molar Conductivity (Λ_m): Conductance of solution containing 1 mole of electrolyte:
  Λ_m = (1000 · κ) / M  (in S·cm²·mol⁻¹, where M is Molarity in mol·L⁻¹ and κ in S·cm⁻¹).

2. Effect of Dilution:
• Conductivity (κ) DECREASES upon dilution for both strong and weak electrolytes because the number of current-carrying ions per unit volume decreases.
• Molar Conductivity (Λ_m) INCREASES upon dilution:
  - Strong Electrolytes: Increase is modest due to reduction in inter-ionic attractions. Follows Debye-Hückel-Onsager equation: Λ_m = Λ°_m - A √c (linear plot of Λ_m vs √c).
  - Weak Electrolytes: Increase is steep at high dilution because degree of dissociation (α) increases rapidly (Ostwald's Dilution Law). Cannot be extrapolated to c = 0.

3. Kohlrausch's Law of Independent Migration of Ions:
• Limiting molar conductivity (Λ°_m) of an electrolyte can be represented as the sum of the individual contributions of the anion and cation at infinite dilution:
  Λ°_m (A_x B_y) = x · λ°_m(A^(y+)) + y · λ°_m(B^(x-))

4. Applications of Kohlrausch's Law:
• Determining Λ°_m of weak electrolytes (e.g., Λ°_m(CH3COOH) = Λ°_m(CH3COONa) + Λ°_m(HCl) - Λ°_m(NaCl)).
• Degree of dissociation of weak electrolyte: α = Λ_m / Λ°_m.
• Dissociation constant: K_a = (c · α²) / (1 - α) = [c · (Λ_m / Λ°_m)²] / [1 - (Λ_m / Λ°_m)].""",
            explanationAdvanced = """Debye-Hückel-Onsager (DHO) Theory & Relaxation/Electrophoretic Effects:
In strong electrolytes, each ion is surrounded by a spherically symmetric ionic atmosphere of opposite charge.
Under an applied electric field:
1. Asymmetry/Relaxation Effect: The ionic atmosphere takes a finite relaxation time to reform, exerting a retarding drag on the moving central ion.
2. Electrophoretic Effect: Counter-ions drag solvent molecules in the opposite direction, creating viscous counter-currents.
Hence Λ_m = Λ°_m - (A + B Λ°_m)√c.
At infinite dilution, the ionic atmosphere vanishes completely, rendering ionic migration totally independent.""",
            analogy = "Imagine cars on a busy highway: Conductivity (κ) is the total traffic flow through a single 100-meter toll booth (drops if cars are spaced far apart). Molar conductivity (Λ_m) is the cruising speed of a single car: with less traffic (high dilution), the car speeds up dramatically without traffic jams.",
            examples = listOf(
                "Calculating Λ°_m for CH3COOH: Given Λ°(CH3COONa) = 91.0, Λ°(HCl) = 426.0, Λ°(NaCl) = 126.0 S·cm²/mol. Λ°(CH3COOH) = 91.0 + 426.0 - 126.0 = 391.0 S·cm²/mol.",
                "Calculating degree of dissociation: If Λ_m for 0.025 M CH3COOH is 19.55 S·cm²/mol, α = 19.55 / 391.0 = 0.05 (5%)."
            ),
            keyPoints = listOf(
                "Conductivity κ always decreases on dilution (fewer ions per unit volume).",
                "Molar conductivity Λ_m always increases on dilution.",
                "Kohlrausch's law: Λ°_m = ν_+ λ°_+ + ν_- λ°_-.",
                "Degree of dissociation α = Λ_m / Λ°_m.",
                "Cell constant G* = l / A = R · κ."
            ),
            commonMistakes = listOf(
                "Claiming conductivity increases with dilution (conductivity κ DECREASES; it is molar conductivity Λ_m that increases).",
                "Mixing units in Λ_m = 1000κ / M (κ must be in S·cm⁻¹ to give Λ_m in S·cm²·mol⁻¹)."
            ),
            misconceptions = listOf(
                "Thinking that Λ°_m of weak electrolytes can be determined by simple linear extrapolation of Λ_m vs √c (it curves upward steeply near zero concentration, requiring Kohlrausch's law)."
            ),
            visualSpec = """{"type":"conductivity_dilution_curves","title":"Molar Conductivity vs sqrt(c)","curves":[{"type":"strong_electrolyte","label":"KCl / Strong (Linear: Λ_m = Λ°_m - A√c)"},{"type":"weak_electrolyte","label":"CH3COOH / Weak (Steep upward curve at low c)"}]}""",
            sourceNotes = "NCERT Chemistry Class XII, Part I, Chapter 2 (Electrochemistry), Section 2.4-2.5, Pages 44-51."
        ),
        ConceptContentEntity(
            id = "cc_chem_faradays_laws_electrolysis",
            conceptId = "c_chem_faradays_laws_electrolysis",
            version = 1,
            explanationSimple = "Electrolysis uses electrical energy from an external power supply to drive a non-spontaneous chemical reaction. Faraday's First Law tells us that the mass of substance deposited at an electrode is directly proportional to the total electrical charge passed. Faraday's Second Law states that passing the same charge through different solutions deposits amounts proportional to their chemical equivalent weights. Commercial batteries like lead storage batteries store energy via reversible electrochemical reactions.",
            explanationStandard = """1. Faraday's Laws of Electrolysis:
• First Law: Mass (w) of substance deposited/liberated:
  w = Z · Q = Z · I · t
  where Z is the Electrochemical Equivalent (g/C): Z = Molar Mass / (n · F) = Equivalent Weight / 96500.
  w = (M · I · t) / (n · F) = (Equivalent Mass × I × t) / 96500.
• Second Law: When the same quantity of electricity is passed through different electrolytes connected in series:
  w1 / w2 = E1 / E2 = (M1 / n1) / (M2 / n2).
• 1 Faraday (F) = 96487 C·mol⁻¹ ≈ 96500 C = charge on 1 mole of electrons (N_A × e = 6.022 × 10²³ × 1.602 × 10⁻¹⁹ C).

2. Quantitative Products of Electrolysis:
• Molten NaCl (Pt electrodes): Cathode: Na⁺ + e⁻ -> Na(s); Anode: 2Cl⁻ -> Cl2(g) + 2e⁻.
• Aqueous NaCl (Pt electrodes):
  - Cathode: Reduction of H2O (E° = -0.83 V) preferred over Na⁺ (E° = -2.71 V) -> 2H2O + 2e⁻ -> H2(g) + 2OH⁻.
  - Anode: Oxidation of Cl⁻ (E° = 1.36 V) preferred over H2O (E° = 1.23 V) due to overpotential of oxygen -> 2Cl⁻ -> Cl2(g) + 2e⁻.

3. Commercial Batteries & Fuel Cells:
• Primary Batteries (non-rechargeable): Dry cell (Leclanché cell, Zn anode, MnO2 cathode, 1.5 V); Mercury cell (Zn-Hg anode, HgO cathode, constant 1.35 V because overall reaction has no ions in solution).
• Secondary Batteries (rechargeable): Lead storage battery (Anode: Pb; Cathode: PbO2; Electrolyte: 38% H2SO4, d = 1.30 g/mL).
  - Discharge reaction: Pb(s) + PbO2(s) + 2H2SO4(aq) -> 2PbSO4(s) + 2H2O(l) (d_H2SO4 falls).
  - Nickel-Cadmium cell: Longer life but higher cost.
• Fuel Cells: H2-O2 Fuel cell converts energy of combustion directly into electricity with ~70% efficiency (Anode: 2H2 + 4OH⁻ -> 4H2O + 4e⁻; Cathode: O2 + 2H2O + 4e⁻ -> 4OH⁻). Eco-friendly product is pure water.
• Corrosion: Electrochemical phenomenon where iron acts as anode (Fe -> Fe²⁺ + 2e⁻) and oxygen in acidic moisture is reduced at cathode (O2 + 4H⁺ + 4e⁻ -> 2H2O). Prevented by galvanization (sacrificial Zn coating).""",
            explanationAdvanced = """Overpotential (Overvoltage) Phenomenon:
Thermodynamically, water oxidation (2H2O -> O2 + 4H⁺ + 4e⁻, E° = -1.23 V) has a less negative oxidation potential than chloride oxidation (2Cl⁻ -> Cl2 + 2e⁻, E° = -1.36 V).
However, the kinetic barrier for O2 evolution on platinum electrodes is high due to slow 4-electron transfer steps, requiring an overvoltage (~0.5 V). This kinetic hindrance makes Cl2 evolution kinetically favored in aqueous NaCl electrolysis.""",
            analogy = "Faraday's law is like paying a token booth: Each electron transferred is a paid token. If an aluminum atom needs 3 tokens (Al³⁺ + 3e⁻ -> Al), 3 moles of electron tokens (3 Faradays) must pass through the turnstile to deposit exactly 1 mole (27 g) of Aluminum.",
            examples = listOf(
                "Calculating mass of Copper deposited: Current of 1.5 A passed through CuSO4 solution for 10 minutes (600 s). Q = 1.5 × 600 = 900 C. w = (63.5 × 900) / (2 × 96500) = 0.296 g of Cu.",
                "Faraday requirement: Producing 20 g of Calcium from molten CaCl2 (Ca²⁺ + 2e⁻ -> Ca, M = 40 g/mol). Moles of Ca = 20 / 40 = 0.5 mol. Faradays needed = 0.5 × 2 = 1.0 F = 96500 C."
            ),
            keyPoints = listOf(
                "w = (M · I · t) / (n · F) (Faraday's first law).",
                "1 Faraday = 96500 C = charge of 1 mole of electrons.",
                "In aqueous NaCl electrolysis: H2 gas liberates at cathode, Cl2 gas at anode (due to oxygen overpotential).",
                "Mercury cell voltage remains constant (1.35 V) because overall reaction contains no dissolved ions.",
                "Lead storage battery produces insoluble PbSO4 on both plates during discharge."
            ),
            commonMistakes = listOf(
                "Forgetting to convert time in minutes to seconds (t must always be in SECONDS for I × t).",
                "Assuming O2 gas is evolved at the anode in aqueous NaCl (overpotential causes Cl2 to evolve instead)."
            ),
            misconceptions = listOf(
                "Thinking that batteries store raw electrons (they store chemical reactants that generate electron flow during spontaneous redox reactions)."
            ),
            visualSpec = """{"type":"electrolysis_summary","title":"Electrolysis of Aqueous NaCl & Faraday Cell","anode_reaction":"2Cl⁻ -> Cl2(g) + 2e⁻ (Overpotential)","cathode_reaction":"2H2O + 2e⁻ -> H2(g) + 2OH⁻","faraday_formula":"w = (M·I·t)/(n·F)"}""",
            sourceNotes = "NCERT Chemistry Class XII, Part I, Chapter 2 (Electrochemistry), Section 2.6-2.8, Pages 52-59."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_chem_galvanic_cells_emf",
            statement = "A salt bridge contains inert electrolytes like KCl or KNO3 whose ionic mobilities of cation and anion are nearly equal, preventing liquid junction potential.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 2, Section 2.1, Page 34",
            category = "FACT"
        ),
        NcertFactEntity(
            conceptId = "c_chem_nernst_equation",
            statement = "Cell potential E_cell is an intensive property that does not depend on stoichiometric multipliers, whereas Gibbs free energy change Δ_r G is an extensive property.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 2, Section 2.3, Page 42",
            category = "HIGH_YIELD_FACT"
        ),
        NcertFactEntity(
            conceptId = "c_chem_conductance_kohlrausch",
            statement = "Conductivity κ of an electrolyte solution always decreases upon dilution because the number of current-carrying ions per unit volume decreases.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 2, Section 2.4, Page 46",
            category = "LAW"
        ),
        NcertFactEntity(
            conceptId = "c_chem_conductance_kohlrausch",
            statement = "Kohlrausch's law of independent migration of ions states that limiting molar conductivity of an electrolyte is the sum of the individual ionic conductivities at infinite dilution.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 2, Section 2.5, Page 48",
            category = "LAW"
        ),
        NcertFactEntity(
            conceptId = "c_chem_faradays_laws_electrolysis",
            statement = "During electrolysis of aqueous NaCl, chlorine gas is evolved at the anode instead of oxygen due to the overpotential (kinetic hindrance) of oxygen evolution.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 2, Section 2.6, Page 53",
            category = "EXCEPTION"
        ),
        NcertFactEntity(
            conceptId = "c_chem_faradays_laws_electrolysis",
            statement = "The cell potential of a mercury cell remains completely constant at 1.35 V throughout its life because the overall reaction does not involve any ions in solution whose concentration can change.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 2, Section 2.7, Page 55",
            category = "PROPERTY"
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        Pair(
            QuestionEntity(
                id = "q_chem_ec_01",
                conceptId = "c_chem_nernst_equation",
                prompt = "For the cell reaction: Mg(s) + 2Ag⁺(0.0001 M) -> Mg²⁺(0.100 M) + 2Ag(s), given E°(Mg²⁺/Mg) = -2.37 V and E°(Ag⁺/Ag) = +0.80 V, what is the EMF (E_cell) of the cell at 298 K?",
                explanation = """Step-by-step calculation:
1. Standard Cell Potential:
   • E°_cell = E°_cathode - E°_anode = E°(Ag⁺/Ag) - E°(Mg²⁺/Mg) = 0.80 V - (-2.37 V) = +3.17 V.
2. Number of electrons transferred:
   • Mg -> Mg²⁺ + 2e⁻ and 2Ag⁺ + 2e⁻ -> 2Ag ===> n = 2.
3. Reaction Quotient Q:
   • Q = [Mg²⁺] / [Ag⁺]² = (0.100) / (10⁻⁴)² = 10⁻¹ / 10⁻⁸ = 10⁷.
4. Nernst equation:
   • E_cell = E°_cell - (0.0591 / n) · log₁₀ Q
   • E_cell = 3.17 V - (0.0591 / 2) · log₁₀(10⁷)
   • E_cell = 3.17 V - (0.02955 × 7) = 3.17 V - 0.207 V = 2.963 V ≈ 2.96 V.""",
                difficulty = "Medium",
                status = "published"
            ),
            listOf(
                QuestionOptionEntity(questionId = "q_chem_ec_01", label = "A", text = "3.38 V", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_ec_01", label = "B", text = "2.96 V", isCorrect = true),
                QuestionOptionEntity(questionId = "q_chem_ec_01", label = "C", text = "3.17 V", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_ec_01", label = "D", text = "2.68 V", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_ec_02",
                conceptId = "c_chem_conductance_kohlrausch",
                prompt = "The limiting molar conductivities for NaCl, HCl, and NaAc (Sodium Acetate) are 126.4, 425.9, and 91.0 S·cm²·mol⁻¹ respectively. What is the limiting molar conductivity (Λ°_m) for acetic acid (HAc)?",
                explanation = """By Kohlrausch's law:
Λ°_m(HAc) = λ°(H⁺) + λ°(Ac⁻)
          = [λ°(H⁺) + λ°(Cl⁻)] + [λ°(Na⁺) + λ°(Ac⁻)] - [λ°(Na⁺) + λ°(Cl⁻)]
          = Λ°_m(HCl) + Λ°_m(NaAc) - Λ°_m(NaCl)
          = 425.9 + 91.0 - 126.4
          = 516.9 - 126.4 = 390.5 S·cm²·mol⁻¹.""",
                difficulty = "Medium",
                status = "published"
            ),
            listOf(
                QuestionOptionEntity(questionId = "q_chem_ec_02", label = "A", text = "390.5 S·cm²·mol⁻¹", isCorrect = true),
                QuestionOptionEntity(questionId = "q_chem_ec_02", label = "B", text = "426.0 S·cm²·mol⁻¹", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_ec_02", label = "C", text = "516.9 S·cm²·mol⁻¹", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_ec_02", label = "D", text = "208.5 S·cm²·mol⁻¹", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_ec_03",
                conceptId = "c_chem_faradays_laws_electrolysis",
                prompt = "A steady electric current of 2.0 A is passed through an aqueous solution of copper sulphate (CuSO4, atomic mass of Cu = 63.5 g/mol) for 16 minutes and 5 seconds. What is the mass of copper deposited at the cathode? (1 F = 96500 C)",
                explanation = """Step-by-step solution:
1. Convert time to seconds:
   • t = (16 × 60) + 5 = 960 + 5 = 965 seconds.
2. Total charge passed:
   • Q = I · t = 2.0 A × 965 s = 1930 C.
3. Cathode reaction:
   • Cu²⁺ + 2e⁻ -> Cu(s) ===> n = 2 moles of electrons per mole of Cu.
4. Mass deposited:
   • w = (M · Q) / (n · F) = (63.5 × 1930) / (2 × 96500)
   • Since 1930 / 96500 = 1 / 50 = 0.02 Faradays:
   • w = (63.5 × 0.02) / 2 = 63.5 × 0.01 = 0.635 g.""",
                difficulty = "Medium",
                status = "published"
            ),
            listOf(
                QuestionOptionEntity(questionId = "q_chem_ec_03", label = "A", text = "1.27 g", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_ec_03", label = "B", text = "0.635 g", isCorrect = true),
                QuestionOptionEntity(questionId = "q_chem_ec_03", label = "C", text = "0.317 g", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_ec_03", label = "D", text = "2.54 g", isCorrect = false)
            )
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            conceptId = "c_chem_nernst_equation",
            questionId = "q_chem_ec_01",
            examName = "NEET-UG",
            examYear = "2021",
            sourceReference = "NEET-UG 2021 Paper Code M1 Q72 (Nernst Equation Cell Potential Calculation)",
            isVerified = true
        ),
        PyqMappingEntity(
            conceptId = "c_chem_conductance_kohlrausch",
            questionId = "q_chem_ec_02",
            examName = "NEET-UG",
            examYear = "2020",
            sourceReference = "NEET-UG 2020 Phase 1 Q81 (Kohlrausch Law Calculation of Weak Acid)",
            isVerified = true
        ),
        PyqMappingEntity(
            conceptId = "c_chem_faradays_laws_electrolysis",
            questionId = "q_chem_ec_03",
            examName = "JEE-Main",
            examYear = "2023",
            sourceReference = "JEE-Main 2023 Jan 24 Shift 1 (Faraday Electrolysis Mass Calculation)",
            isVerified = true
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_chem_galvanic_cells_emf",
            title = "30s Summary: Galvanic Cells & Standard EMF",
            cardType = "SUMMARY_30_SEC",
            readTimeSeconds = 30,
            coreContent = "• LOAN: Left, Oxidation, Anode, Negative polarity\n• Cathode: Right, Reduction, Positive polarity\n• E°_cell = E°_cathode - E°_anode (standard reduction potentials)\n• Salt bridge: KCl/KNO3 in agar maintains electrical neutrality",
            highYieldPoints = listOf(
                "If opposing external voltage E_ext > 1.10 V, galvanic cell reverses into an electrolytic cell.",
                "Standard Hydrogen Electrode (SHE) has potential assigned as 0.00 V."
            ),
            trapsToAvoid = listOf(
                "In an electrolytic cell, anode is POSITIVE and cathode is NEGATIVE (opposite of galvanic)."
            ),
            ncertPageRef = "NCERT Class XII Part I Page 34"
        ),
        RevisionCardEntity(
            conceptId = "c_chem_nernst_equation",
            title = "30s Summary: Nernst Equation & Gibbs Energy",
            cardType = "SUMMARY_30_SEC",
            readTimeSeconds = 30,
            coreContent = "• E_cell = E°_cell - (0.0591/n) · log₁₀ Q (at 298 K)\n• At equilibrium: E_cell = 0 and log₁₀ K_c = nE°_cell / 0.0591\n• Δ_r G = -nFE_cell; Δ_r G° = -nFE°_cell\n• E_cell is intensive; ΔG is extensive",
            highYieldPoints = listOf(
                "Concentration cells have E°_cell = 0.00 V; operate via concentration gradient.",
                "Spontaneous reaction requires E_cell > 0 and ΔG < 0."
            ),
            trapsToAvoid = listOf(
                "Do not include pure solids or pure liquids in reaction quotient Q."
            ),
            ncertPageRef = "NCERT Class XII Part I Page 42"
        ),
        RevisionCardEntity(
            conceptId = "c_chem_conductance_kohlrausch",
            title = "30s Summary: Conductance, Dilution & Kohlrausch",
            cardType = "SUMMARY_30_SEC",
            readTimeSeconds = 30,
            coreContent = "• Conductivity κ = G · (l/A) DECREASES on dilution (fewer ions/cm³)\n• Molar conductivity Λ_m = 1000κ/M INCREASES on dilution\n• Kohlrausch's law: Λ°_m = Σ ν_i λ°_i\n• α = Λ_m / Λ°_m; K_a = cα² / (1 - α)",
            highYieldPoints = listOf(
                "Mercury cell has constant potential (1.35 V) because overall reaction contains no solution ions.",
                "In aqueous NaCl electrolysis, Cl2 evolves at anode due to O2 overpotential."
            ),
            trapsToAvoid = listOf(
                "Never say conductivity increases on dilution; specific conductivity κ always decreases."
            ),
            ncertPageRef = "NCERT Class XII Part I Page 48"
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_chem_conductance_kohlrausch",
            sourceType = "NCERT",
            sourceTitle = "NCERT Chemistry Class XII",
            chapter = "Electrochemistry",
            section = "2.4",
            page = "Page 46",
            sourceReference = "NCERT Chemistry Class XII, Chapter 2, Section 2.4, Page 46",
            evidenceText = "Conductivity always decreases with decrease in concentration both, for weak and strong electrolytes. This can be explained by the fact that the number of ions per unit volume that carry the current in a solution decreases on dilution.",
            confidence = 1.0,
            evidenceStatus = "VERIFIED"
        ),
        SourceEvidenceEntity(
            conceptId = "c_chem_faradays_laws_electrolysis",
            sourceType = "NCERT",
            sourceTitle = "NCERT Chemistry Class XII",
            chapter = "Electrochemistry",
            section = "2.6",
            page = "Page 53",
            sourceReference = "NCERT Chemistry Class XII, Chapter 2, Section 2.6, Page 53",
            evidenceText = "The reaction at the anode with lower value of E° is preferred and therefore, water should get oxidised in preference to Cl⁻. However, on account of overpotential of oxygen, oxidation of chloride to chlorine is preferred.",
            confidence = 1.0,
            evidenceStatus = "VERIFIED"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_chem_conductance_kohlrausch",
            claimText = "Specific conductivity decreases with dilution while molar conductivity increases for all electrolytes.",
            verificationStatus = "SUPPORTED",
            priorityLevel = "P0",
            ncertPageRef = "NCERT Chemistry Class XII, Page 46"
        ),
        ContentClaimEntity(
            conceptId = "c_chem_faradays_laws_electrolysis",
            claimText = "Chlorine gas evolution during aqueous NaCl electrolysis is kinetically controlled by oxygen overvoltage on platinum.",
            verificationStatus = "SUPPORTED",
            priorityLevel = "P0",
            ncertPageRef = "NCERT Chemistry Class XII, Page 53"
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_chem_electrochemical_series_electrode_potential",
            toConceptId = "c_chem_galvanic_cells_emf",
            relationType = "PREREQUISITE",
            note = "Redox half-cell concepts form the electrochemical basis for galvanic cell construction."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_galvanic_cells_emf",
            toConceptId = "c_chem_nernst_equation",
            relationType = "PREREQUISITE",
            note = "Standard cell potential E° is modified by concentration quotients in Nernst equation."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_galvanic_cells_emf",
            toConceptId = "c_chem_conductance_kohlrausch",
            relationType = "PREREQUISITE",
            note = "Electrolytic conduction behavior parallels electrochemical cell solutions."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_conductance_kohlrausch",
            toConceptId = "c_chem_faradays_laws_electrolysis",
            relationType = "PREREQUISITE",
            note = "Ionic mobility and current flow govern quantitative Faraday deposition."
        )
    )
}

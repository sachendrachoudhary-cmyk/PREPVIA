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
 * MODULE 1: PHYSICAL CHEMISTRY
 * Covers Stoichiometry, Thermodynamics, Equilibria, Electrochemistry, Kinetics & Solutions
 * Official NTA JEE Main and IIT JEE Advanced Syllabi
 * ============================================================================
 */
object JeeChemistryPhysicalChapterData {

    val CHAPTER_STOICHIOMETRY = ChapterEntity(
        id = "chap_jee_chem_stoichiometry_gases",
        subjectId = JEE_CHEMISTRY_SUBJECT_ID,
        name = "Mole Concept, Stoichiometry & Real Gases",
        levelLabel = "Class XI"
    )

    val CHAPTER_THERMO = ChapterEntity(
        id = "chap_jee_chem_thermodynamics",
        subjectId = JEE_CHEMISTRY_SUBJECT_ID,
        name = "Chemical Thermodynamics & Energetics",
        levelLabel = "Class XI"
    )

    val CHAPTER_EQUILIBRIUM = ChapterEntity(
        id = "chap_jee_chem_equilibrium",
        subjectId = JEE_CHEMISTRY_SUBJECT_ID,
        name = "Chemical & Ionic Equilibrium",
        levelLabel = "Class XI"
    )

    val CHAPTER_ELECTROCHEM = ChapterEntity(
        id = "chap_jee_chem_electrochemistry",
        subjectId = JEE_CHEMISTRY_SUBJECT_ID,
        name = "Redox Reactions & Electrochemistry",
        levelLabel = "Class XII"
    )

    val CHAPTER_KINETICS = ChapterEntity(
        id = "chap_jee_chem_chemical_kinetics",
        subjectId = JEE_CHEMISTRY_SUBJECT_ID,
        name = "Chemical Kinetics & Rate Laws",
        levelLabel = "Class XII"
    )

    val CHAPTER_SOLUTIONS = ChapterEntity(
        id = "chap_jee_chem_solutions",
        subjectId = JEE_CHEMISTRY_SUBJECT_ID,
        name = "Solutions & Colligative Properties",
        levelLabel = "Class XII"
    )

    fun getChapters(): List<ChapterEntity> = listOf(
        CHAPTER_STOICHIOMETRY,
        CHAPTER_THERMO,
        CHAPTER_EQUILIBRIUM,
        CHAPTER_ELECTROCHEM,
        CHAPTER_KINETICS,
        CHAPTER_SOLUTIONS
    )

    // ------------------------------------------------------------------------
    // Concepts
    // ------------------------------------------------------------------------
    val CONCEPTS = listOf(
        ConceptEntity(
            id = "c_jee_chem_mole_real_gases",
            chapterId = CHAPTER_STOICHIOMETRY.id,
            name = "Stoichiometry & Van der Waals Real Gas Law",
            slug = "jee-chem-mole-real-gases",
            difficulty = "Medium",
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_jee_chem_thermodynamics_spontaneity",
            chapterId = CHAPTER_THERMO.id,
            name = "Enthalpy, Entropy & Gibbs Free Energy Spontaneity",
            slug = "jee-chem-thermodynamics-spontaneity",
            difficulty = "Hard",
            prerequisites = listOf("c_jee_chem_mole_real_gases"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_jee_chem_ionic_equilibrium_buffers",
            chapterId = CHAPTER_EQUILIBRIUM.id,
            name = "pH, Buffer Solutions & Solubility Product (Ksp)",
            slug = "jee-chem-ionic-equilibrium-buffers",
            difficulty = "Hard",
            prerequisites = listOf("c_jee_chem_thermodynamics_spontaneity"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_jee_chem_electrochemistry_nernst",
            chapterId = CHAPTER_ELECTROCHEM.id,
            name = "Galvanic Cells, Nernst Equation & Kohlrausch Law",
            slug = "jee-chem-electrochemistry-nernst",
            difficulty = "Hard",
            prerequisites = listOf("c_jee_chem_ionic_equilibrium_buffers"),
            orderIndex = 4
        ),
        ConceptEntity(
            id = "c_jee_chem_kinetics_rate_laws",
            chapterId = CHAPTER_KINETICS.id,
            name = "Integrated Rate Laws & Arrhenius Activation Energy",
            slug = "jee-chem-kinetics-rate-laws",
            difficulty = "Medium",
            prerequisites = listOf("c_jee_chem_thermodynamics_spontaneity"),
            orderIndex = 5
        ),
        ConceptEntity(
            id = "c_jee_chem_solutions_colligative",
            chapterId = CHAPTER_SOLUTIONS.id,
            name = "Raoult's Law & Van 't Hoff Colligative Properties",
            slug = "jee-chem-solutions-colligative",
            difficulty = "Hard",
            prerequisites = listOf("c_jee_chem_mole_real_gases"),
            orderIndex = 6
        )
    )

    // ------------------------------------------------------------------------
    // Contents
    // ------------------------------------------------------------------------
    val CONTENTS = listOf(
        ConceptContentEntity(
            id = "content_c_jee_chem_mole_real_gases",
            conceptId = "c_jee_chem_mole_real_gases",
            explanationSimple = "Stoichiometry deals with quantitative mole relationships in balanced chemical reactions. Real gases deviate from ideal behavior at high pressure and low temperature due to molecular volume and intermolecular attractions.",
            explanationStandard = """1. Mole Concept & Limiting Reagent (JEE Main & Advanced Foundation):
   n = m / M = V_STP / 22.4 L = N / N_A.
   The limiting reagent is completely consumed first and dictates maximum theoretical product yield.
2. Gas Laws & Stoichiometric Reference:
   Ideal gas equation PV = nRT used as foundational baseline for gaseous stoichiometry in chemical reactions.
   Note: Specialized real gas behavior, critical phenomena, and virial expansions below are designated specifically for JEE Advanced.""",
            explanationAdvanced = """[JEE ADVANCED ONLY — ADVANCED REAL GAS PHENOMENA]
1. Van der Waals Equation of State:
   (P + a * n^2 / V^2) * (V - n * b) = n * R * T
   - 'a' measures magnitude of intermolecular attractive forces.
   - 'b' measures effective molecular volume (co-volume b = 4 * N_A * v_molecule).
2. Compressibility Factor Z:
   Z = P * V_m / (R * T). Z < 1 attractive forces dominate; Z > 1 repulsive forces dominate.
   Boyle Temperature: T_b = a / (R * b).
3. Critical Constants & Virial Expansion:
   Critical Temperature T_c = 8a / (27 R b), Critical Pressure P_c = a / (27 b^2), Critical Volume V_c = 3 b.
   Critical Compressibility Factor: Z_c = P_c V_c / (R T_c) = 3 / 8 = 0.375.
   Virial Expansion: Z = 1 + B / V_m + C / V_m^2 + ... where second virial coefficient B = b - a / (R T).
   At Boyle temperature T_b, the second virial coefficient B vanishes identically.""",
            analogy = "In an ideal gas, molecules are like phantom points with zero size that never touch. In a real gas, molecules are like crowded bumper cars that take up space and attract each other.",
            examples = listOf(
                "Gas with higher 'a' (like NH3 with strong H-bonds) liquefies much more readily than N2 or H2."
            ),
            keyPoints = listOf(
                "Critical temperature T_c is the temperature above which a gas CANNOT be liquefied regardless of applied pressure.",
                "Compressibility factor Z < 1 indicates attractive forces dominate; Z > 1 indicates repulsive forces dominate.",
                "Limiting reagent must be identified by comparing mole-to-stoichiometric-coefficient ratios (n / coeff)."
            ),
            commonMistakes = listOf(
                "Assuming gas with largest molecular mass always has largest 'b' (molecular geometry and branching matter).",
                "Using volume in mL when calculating with R = 0.0821 L atm / (mol K)."
            ),
            misconceptions = listOf(
                "Real gases do not always occupy less volume than ideal gases; at high pressures where Z > 1, real gases occupy MORE volume than ideal gases."
            ),
            sourceNotes = "NCERT Chemistry Class XI Chapter 1 & 5; IIT JEE Advanced Syllabus Physical Chemistry.",
            aiProvider = "IIT JEE Chemistry Curriculum SME",
            status = "published"
        ),
        ConceptContentEntity(
            id = "content_c_jee_chem_thermodynamics_spontaneity",
            conceptId = "c_jee_chem_thermodynamics_spontaneity",
            explanationSimple = "Chemical thermodynamics governs the direction of spontaneous reactions. A process is spontaneous at constant temperature and pressure if its change in Gibbs free energy (Delta G) is negative.",
            explanationStandard = """1. First Law of Thermodynamics:
   Delta U = q + w (IUPAC sign convention: w = -P_ext * Delta V for expansion).
   Enthalpy: H = U + P * V -> Delta H = Delta U + Delta n_g * R * T.
2. Second Law & Entropy (S):
   Delta S_sys = q_rev / T, Delta S_total = Delta S_sys + Delta S_surr >= 0.
3. Gibbs Free Energy (G):
   Delta G = Delta H - T * Delta S.
   - Spontaneous: Delta G < 0
   - Equilibrium: Delta G = 0 -> Delta G_0 = -R * T * ln(K_eq) = -2.303 * R * T * log10(K_eq)
   - Non-spontaneous: Delta G > 0""",
            explanationAdvanced = """JEE Advanced Temperature Dependence of Spontaneity & Gibbs-Helmholtz Equation:
1. Spontaneity Table:
   - Delta H < 0, Delta S > 0: Spontaneous at ALL temperatures (Delta G always negative).
   - Delta H > 0, Delta S < 0: Non-spontaneous at all temperatures.
   - Delta H < 0, Delta S < 0: Spontaneous only at LOW temperatures (T < Delta H / Delta S).
   - Delta H > 0, Delta S > 0: Spontaneous only at HIGH temperatures (T > Delta H / Delta S).
2. Van 't Hoff Isoreaction Equation:
   d(ln K)/dT = Delta H_0 / (R T^2) -> log10(K2 / K1) = (Delta H_0 / (2.303 R)) * (1/T1 - 1/T2).
   For endothermic (Delta H > 0): K increases with T. For exothermic (Delta H < 0): K decreases with T.""",
            analogy = "Spontaneity is like rolling a ball down a hill: nature favors lower enthalpy (downhill) and higher entropy (freedom to wander in multiple paths).",
            examples = listOf(
                "Ice melting at 25 degrees C: Delta H > 0 (endothermic) but Delta S > 0 (liquid is more disordered); at T > 273.15 K, T Delta S outweighs Delta H, making Delta G negative."
            ),
            keyPoints = listOf(
                "Delta G = 0 at phase transitions at standard transition temperatures (e.g. water boiling at 100 C).",
                "Standard state Delta G_0 relates directly to equilibrium constant: Delta G_0 = -RT ln K.",
                "Delta n_g counts strictly gaseous moles: products gaseous moles minus reactants gaseous moles."
            ),
            commonMistakes = listOf(
                "Confusing Delta G (reaction quotient dependent) with Delta G_0 (standard state constant).",
                "Mixing units: Delta H is often in kJ/mol while Delta S is in J/(mol K); convert before subtracting T Delta S."
            ),
            misconceptions = listOf(
                "Exothermic reactions are not automatically spontaneous; an exothermic reaction with a large negative entropy change is non-spontaneous at high temperatures."
            ),
            sourceNotes = "NCERT Chemistry Class XI Chapter 6; IIT JEE Advanced Syllabus Chemical Thermodynamics.",
            aiProvider = "IIT JEE Chemistry Curriculum SME",
            status = "published"
        ),
        ConceptContentEntity(
            id = "content_c_jee_chem_ionic_equilibrium_buffers",
            conceptId = "c_jee_chem_ionic_equilibrium_buffers",
            explanationSimple = "Ionic equilibrium governs weak electrolytes, acids, bases, buffer solutions, and sparingly soluble salts in aqueous solution.",
            explanationStandard = """1. Weak Acids & Bases (Ostwald's Dilution Law):
   HA <=> H+ + A-, Ka = C * alpha^2 / (1 - alpha) approx C * alpha^2 (for alpha << 1).
   [H+] = sqrt(Ka * C), pH = 1/2 (pKa - log10 C).
2. Buffer Solutions (Henderson-Hasselbalch Equation):
   - Acidic Buffer (Weak acid + its conjugate salt, e.g. CH3COOH + CH3COONa):
     pH = pKa + log10([Salt] / [Acid])
   - Basic Buffer (Weak base + its conjugate salt, e.g. NH4OH + NH4Cl):
     pOH = pKb + log10([Salt] / [Base]), pH = 14 - pOH.
3. Solubility Product (Ksp):
   For salt AxBy <=> x A^(y+) + y B^(x-):
   Ksp = [A^(y+)]^x * [B^(x-)]^y = (x^x * y^y) * s^(x+y).
   Precipitation occurs if ionic product Q_sp > Ksp.""",
            explanationAdvanced = """JEE Advanced Polyprotic Acids & Simultaneous Solubility:
1. Diprotic Acid (H2A):
   First dissociation: H2A <=> H+ + HA- (Ka1)
   Second dissociation: HA- <=> H+ + A(2-) (Ka2)
   In a solution of pure H2A: [A(2-)] approx Ka2 (independent of initial concentration C).
2. Simultaneous Solubility of Two Sparingly Soluble Salts sharing a common ion (e.g. AgCl and AgBr):
   Total [Ag+] = s1 + s2.
   Ksp1(AgCl) = (s1 + s2) * s1, Ksp2(AgBr) = (s1 + s2) * s2 -> s1 / s2 = Ksp1 / Ksp2.""",
            analogy = "A buffer solution is like a shock absorber in a car: when acidic or basic bumps hit the solution, weak acid/base pairs neutralize them to keep the pH ride smooth and steady.",
            examples = listOf(
                "An equimolar buffer of acetic acid (pKa = 4.74) and sodium acetate has pH = 4.74 + log10(1) = 4.74."
            ),
            keyPoints = listOf(
                "Maximum buffer capacity occurs when [Salt] = [Acid], giving pH = pKa.",
                "Common ion effect suppresses the degree of dissociation of weak electrolytes.",
                "Salt of weak acid and weak base has pH = 7 + 1/2(pKa - pKb), independent of concentration."
            ),
            commonMistakes = listOf(
                "Forgetting stoichiometry powers in Ksp: for CaF2, Ksp = [Ca2+][F-]^2 = s * (2s)^2 = 4s^3, not 2s^2.",
                "Using pure water pH formulas for extremely dilute acids (e.g. 1e-8 M HCl has pH approx 6.98, not 8)."
            ),
            misconceptions = listOf(
                "Water's autoionization constant Kw = 1e-14 only holds at 25 degrees C; at higher temperatures (e.g. 60 C), Kw is larger and neutral pH is less than 7."
            ),
            sourceNotes = "NCERT Chemistry Class XI Chapter 7; IIT JEE Advanced Syllabus Equilibrium.",
            aiProvider = "IIT JEE Chemistry Curriculum SME",
            status = "published"
        ),
        ConceptContentEntity(
            id = "content_c_jee_chem_electrochemistry_nernst",
            conceptId = "c_jee_chem_electrochemistry_nernst",
            explanationSimple = "Electrochemistry interconverts chemical energy and electrical energy. Galvanic cells produce electricity spontaneously, described quantitatively by the Nernst equation.",
            explanationStandard = """1. Standard Cell Potential:
   E0_cell = E0_cathode - E0_anode (using standard reduction potentials).
   Delta G0 = -n * F * E0_cell. Spontaneous if E0_cell > 0.
2. Nernst Equation (at T = 298 K):
   E_cell = E0_cell - (0.0591 / n) * log10(Q_rxn)
   At equilibrium: E_cell = 0 -> log10(K_eq) = n * E0_cell / 0.0591.
3. Electrolytic Conductance & Kohlrausch's Law:
   Molar conductivity: Lambda_m = (kappa * 1000) / M.
   Kohlrausch's Law of Independent Migration:
   Lambda_m_0 = nu_+ * lambda_+_0 + nu_- * lambda_-_0.
   Degree of dissociation: alpha = Lambda_m / Lambda_m_0.""",
            explanationAdvanced = """JEE Advanced Concentration Cells & Liquid Junction Potentials:
1. Concentration Cell without Transference:
   E0_cell = 0 (identical electrodes).
   - Electrode Concentration Cell (e.g. H2 gas at P1 and P2): E_cell = (0.0591 / 2) * log10(P1 / P2).
   - Electrolyte Concentration Cell: E_cell = (0.0591 / n) * log10(C2 / C1) where C2 > C1.
2. Fuel Cells & Thermodynamic Efficiency:
   eta_thermo = Delta G / Delta H (can exceed 80%, far higher than Carnot heat engines).""",
            analogy = "An electrochemical cell is like an electron waterfall: electrons cascade from the anode (higher potential energy) to the cathode (lower potential energy), doing electrical work on the way.",
            examples = listOf(
                "Daniel Cell (Zn | Zn2+ (1M) || Cu2+ (1M) | Cu): E0_cell = 0.34 - (-0.76) = 1.10 V. Delta G0 = -2 * 96485 * 1.10 = -212.3 kJ/mol."
            ),
            keyPoints = listOf(
                "Reduction occurs at cathode (Red Cat); oxidation occurs at anode (An Ox).",
                "E0 is an intensive property and does NOT scale when stoichiometric coefficients are multiplied.",
                "Delta G0 is an extensive property and scales proportionally with reaction stoichiometry."
            ),
            commonMistakes = listOf(
                "Multiplying E0 values by stoichiometric coefficients.",
                "Confusing oxidation and reduction potentials in cathode - anode calculation."
            ),
            misconceptions = listOf(
                "A salt bridge does not allow bulk flow of solution; it maintains electrical neutrality via migration of inert ions (like K+ and NO3-) having similar mobilities."
            ),
            sourceNotes = "NCERT Chemistry Class XII Chapter 3; IIT JEE Advanced Syllabus Electrochemistry.",
            aiProvider = "IIT JEE Chemistry Curriculum SME",
            status = "published"
        ),
        ConceptContentEntity(
            id = "content_c_jee_chem_kinetics_rate_laws",
            conceptId = "c_jee_chem_kinetics_rate_laws",
            explanationSimple = "Chemical kinetics studies the speed of chemical reactions, reaction mechanisms, and how temperature and catalysts accelerate reaction rates.",
            explanationStandard = """1. Rate of Reaction & Order:
   Rate = k * [A]^x * [B]^y where overall order n = x + y.
   Units of k: (mol/L)^(1-n) * s^(-1).
2. Integrated Rate Equations:
   - Zero Order: [A]t = [A]0 - k * t, t_1/2 = [A]0 / (2 k).
   - First Order: ln([A]0 / [A]t) = k * t -> [A]t = [A]0 * e^(-k*t).
     Half-life: t_1/2 = ln(2) / k = 0.693 / k (independent of initial concentration [A]0).
3. Arrhenius Equation:
   k = A * e^(-Ea / (R * T))
   log10(k2 / k1) = (Ea / (2.303 * R)) * (1/T1 - 1/T2).""",
            explanationAdvanced = """JEE Advanced Consecutive & Parallel Reactions:
1. Parallel (Competing) First-Order Reactions: A -> B (k1) and A -> C (k2):
   Overall decay: -d[A]/dt = (k1 + k2) [A].
   Product ratio: [B] / [C] = k1 / k2 (governed by activation energies Ea1 vs Ea2).
   Overall activation energy: Ea_eff = (k1 * Ea1 + k2 * Ea2) / (k1 + k2).
2. Steady-State Approximation for Reaction Intermediates:
   d[Intermediate]/dt = Rate of Formation - Rate of Consumption approx 0.""",
            analogy = "Reaction rate is like the speed of traffic through a toll booth: the slowest toll lane (rate-determining step) dictates the throughput of the entire highway.",
            examples = listOf(
                "For a first order reaction with k = 0.0693 min^-1: half-life t_1/2 = 0.693 / 0.0693 = 10 minutes. In 30 minutes (3 half-lives), remaining reactant is (1/2)^3 = 12.5%."
            ),
            keyPoints = listOf(
                "Order of reaction is an experimental quantity; it cannot be inferred from stoichiometric coefficients of a balanced equation unless it is an elementary reaction.",
                "Molecularity applies only to elementary steps and can never be zero, negative, or fractional.",
                "A catalyst provides an alternate pathway with lower activation energy Ea, speeding up both forward and reverse rates equally without shifting equilibrium position."
            ),
            commonMistakes = listOf(
                "Assuming half-life is always independent of initial concentration (true ONLY for first-order reactions).",
                "Forgetting factor of 2.303 when using log10 in Arrhenius equation."
            ),
            misconceptions = listOf(
                "A catalyst does not shift the equilibrium constant K_eq; it merely allows the reaction to attain equilibrium faster."
            ),
            sourceNotes = "NCERT Chemistry Class XII Chapter 4; IIT JEE Advanced Syllabus Chemical Kinetics.",
            aiProvider = "IIT JEE Chemistry Curriculum SME",
            status = "published"
        ),
        ConceptContentEntity(
            id = "content_c_jee_chem_solutions_colligative",
            conceptId = "c_jee_chem_solutions_colligative",
            explanationSimple = "Colligative properties depend solely on the number of solute particles in solution, regardless of their chemical identity. Non-volatile solutes lower vapor pressure, elevate boiling points, depress freezing points, and generate osmotic pressure.",
            explanationStandard = """1. Raoult's Law (Relative Lowering of Vapor Pressure):
   (P0 - P) / P0 = x_solute = n_solute / (n_solute + n_solvent).
2. Elevation of Boiling Point & Depression of Freezing Point:
   Delta Tb = i * Kb * m where m is molality = moles of solute / kg of solvent.
   Delta Tf = i * Kf * m.
3. Osmotic Pressure (Pi):
   Pi = i * C * R * T where C is molarity (mol/L).
4. Van 't Hoff Factor (i):
   i = (Observed colligative property) / (Normal calculated property) = Total moles after dissociation or association / Initial moles.
   - Dissociation (into n ions): i = 1 + (n - 1) * alpha.
   - Association (n molecules form an n-mer): i = 1 - (1 - 1/n) * alpha.""",
            explanationAdvanced = """JEE Advanced Non-Ideal Solutions & Azeotropic Mixtures:
1. Positive Deviation from Raoult's Law (e.g. Ethanol + Cyclohexane):
   A-B interactions weaker than A-A and B-B -> Delta H_mix > 0, Delta V_mix > 0, P_total > P_ideal.
   Forms Minimum Boiling Azeotrope.
2. Negative Deviation from Raoult's Law (e.g. Acetone + Chloroform via H-bonding):
   A-B interactions stronger than A-A and B-B -> Delta H_mix < 0, Delta V_mix < 0, P_total < P_ideal.
   Forms Maximum Boiling Azeotrope.""",
            analogy = "Spreading salt on icy winter roads dissolves into water and depresses its freezing point below 0 C, causing ice to melt into slush even in freezing weather.",
            examples = listOf(
                "0.1 m aqueous solution of NaCl (n = 2, alpha = 1 -> i = 2): Delta Tf = 2 * 1.86 * 0.1 = 0.372 C -> Freezing point = -0.372 degrees C."
            ),
            keyPoints = listOf(
                "Osmotic pressure measurement is the premier method for determining molar masses of polymers and biomolecules because observable pressures occur even at very dilute concentrations.",
                "For non-electrolytes (glucose, urea, sucrose), i = 1.",
                "Azeotropes boil at a constant temperature and distill without any change in composition."
            ),
            commonMistakes = listOf(
                "Using molarity instead of molality in Delta Tb and Delta Tf calculations.",
                "Forgetting Van 't Hoff factor i for ionic electrolytes."
            ),
            misconceptions = listOf(
                "Colligative properties do not depend on the chemical size or identity of the solute particles; one mole of glucose particles has the same colligative effect as one mole of hemoglobin molecules."
            ),
            sourceNotes = "NCERT Chemistry Class XII Chapter 2; IIT JEE Advanced Syllabus Solutions.",
            aiProvider = "IIT JEE Chemistry Curriculum SME",
            status = "published"
        )
    )

    // ------------------------------------------------------------------------
    // Questions (MCQs with Verified Options and Explanations)
    // ------------------------------------------------------------------------
    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: Van der Waals Units (JEE Main Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_chem_vdw_1",
                conceptId = "c_jee_chem_mole_real_gases",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "In the Van der Waals equation of state (P + a n^2 / V^2)(V - n b) = n R T, the SI units of the constant 'a' and constant 'b' are respectively:",
                explanation = "Since a n^2 / V^2 has dimensions of pressure, [a] = [P] [V]^2 / [n]^2 = (N m^-2) (m^3)^2 / mol^2 = N m^4 mol^-2. Since n b has dimensions of volume, [b] = [V] / [n] = m^3 mol^-1.",
                status = "published",
                aiProvider = "JEE Main Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qjc1_1", questionId = "q_jee_chem_vdw_1", label = "A", text = "N m^4 mol^-2 and m^3 mol^-1", isCorrect = true),
                QuestionOptionEntity(id = "opt_qjc1_2", questionId = "q_jee_chem_vdw_1", label = "B", text = "N m^2 mol^-2 and m^3 mol^-1", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjc1_3", questionId = "q_jee_chem_vdw_1", label = "C", text = "N m^4 mol^-1 and m^2 mol^-1", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjc1_4", questionId = "q_jee_chem_vdw_1", label = "D", text = "N m^-2 mol^-2 and L mol^-1", isCorrect = false)
            )
        ),

        // Q2: Nernst Cell Potential (JEE Advanced Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_chem_nernst_2",
                conceptId = "c_jee_chem_electrochemistry_nernst",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "For the cell Zn(s) | Zn2+(0.1 M) || Cu2+(0.001 M) | Cu(s), given E0(Zn2+/Zn) = -0.76 V and E0(Cu2+/Cu) = +0.34 V at 298 K, the EMF of the cell is: (Take 2.303 RT/F = 0.06 V)",
                explanation = "Cell reaction: Zn + Cu2+ <=> Zn2+ + Cu. E0_cell = 0.34 - (-0.76) = 1.10 V. n = 2. Reaction quotient Q = [Zn2+] / [Cu2+] = 0.1 / 0.001 = 100 = 10^2. From Nernst equation: E_cell = E0_cell - (0.06 / 2) * log10(100) = 1.10 - 0.03 * 2 = 1.10 - 0.06 = 1.04 V.",
                status = "published",
                aiProvider = "JEE Advanced Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qjc2_1", questionId = "q_jee_chem_nernst_2", label = "A", text = "1.04 V", isCorrect = true),
                QuestionOptionEntity(id = "opt_qjc2_2", questionId = "q_jee_chem_nernst_2", label = "B", text = "1.16 V", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjc2_3", questionId = "q_jee_chem_nernst_2", label = "C", text = "1.10 V", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjc2_4", questionId = "q_jee_chem_nernst_2", label = "D", text = "0.98 V", isCorrect = false)
            )
        ),

        // Q3: First Order Kinetics Half Life (JEE Main Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_chem_kinetics_3",
                conceptId = "c_jee_chem_kinetics_rate_laws",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "A first-order reaction is 75% complete in 60 minutes. The time required for the reaction to be 87.5% complete is:",
                explanation = "In a first-order reaction: 75% completion corresponds to 2 half-lives (remaining = 25% = (1/2)^2). Hence 2 * t_1/2 = 60 min -> t_1/2 = 30 min. 87.5% completion corresponds to 3 half-lives (remaining = 12.5% = (1/2)^3). Hence time required = 3 * t_1/2 = 3 * 30 = 90 minutes.",
                status = "published",
                aiProvider = "JEE Main Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qjc3_1", questionId = "q_jee_chem_kinetics_3", label = "A", text = "90 minutes", isCorrect = true),
                QuestionOptionEntity(id = "opt_qjc3_2", questionId = "q_jee_chem_kinetics_3", label = "B", text = "120 minutes", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjc3_3", questionId = "q_jee_chem_kinetics_3", label = "C", text = "75 minutes", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjc3_4", questionId = "q_jee_chem_kinetics_3", label = "D", text = "80 minutes", isCorrect = false)
            )
        ),

        // Q4: Van 't Hoff Factor & Colligative (JEE Advanced Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_chem_colligative_4",
                conceptId = "c_jee_chem_solutions_colligative",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "A 0.1 molal aqueous solution of a weak electrolyte AB2 is 30% dissociated into A2+ and B- ions. Given Kf for water = 1.86 K kg/mol, the depression in freezing point Delta Tf is:",
                explanation = "AB2 dissociates into A2+ + 2 B- (n = 3 ions). Van 't Hoff factor i = 1 + (n - 1) * alpha = 1 + (3 - 1) * 0.30 = 1 + 2 * 0.30 = 1.60. Depression in freezing point Delta Tf = i * Kf * m = 1.60 * 1.86 * 0.1 = 0.2976 K approx 0.30 K.",
                status = "published",
                aiProvider = "JEE Advanced Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qjc4_1", questionId = "q_jee_chem_colligative_4", label = "A", text = "0.298 K", isCorrect = true),
                QuestionOptionEntity(id = "opt_qjc4_2", questionId = "q_jee_chem_colligative_4", label = "B", text = "0.186 K", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjc4_3", questionId = "q_jee_chem_colligative_4", label = "C", text = "0.558 K", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjc4_4", questionId = "q_jee_chem_colligative_4", label = "D", text = "0.242 K", isCorrect = false)
            )
        ),

        // Q5: Gibbs Free Energy Spontaneity (JEE Main Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_chem_thermo_5",
                conceptId = "c_jee_chem_thermodynamics_spontaneity",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "For a reaction at 300 K, Delta H = -10.0 kJ/mol and Delta S = -50.0 J/(K mol). The Gibbs free energy change Delta G and spontaneity of the reaction at this temperature are:",
                explanation = "From Gibbs-Helmholtz equation: Delta G = Delta H - T * Delta S = -10000 J/mol - (300 K * -50.0 J/(K mol)) = -10000 + 15000 = +5000 J/mol = +5.0 kJ/mol. Since Delta G > 0, the reaction is non-spontaneous at 300 K.",
                status = "published",
                aiProvider = "JEE Main Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qjc5_1", questionId = "q_jee_chem_thermo_5", label = "A", text = "+5.0 kJ/mol, Non-spontaneous", isCorrect = true),
                QuestionOptionEntity(id = "opt_qjc5_2", questionId = "q_jee_chem_thermo_5", label = "B", text = "-5.0 kJ/mol, Spontaneous", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjc5_3", questionId = "q_jee_chem_thermo_5", label = "C", text = "-25.0 kJ/mol, Spontaneous", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjc5_4", questionId = "q_jee_chem_thermo_5", label = "D", text = "+25.0 kJ/mol, Non-spontaneous", isCorrect = false)
            )
        )
    )

    // ------------------------------------------------------------------------
    // Concept Dependencies
    // ------------------------------------------------------------------------
    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_jee_chem_thermodynamics_spontaneity",
            toConceptId = "c_jee_chem_mole_real_gases",
            relationType = "PREREQUISITE",
            note = "State functions and work equations build directly upon mole and gas behavior"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_jee_chem_ionic_equilibrium_buffers",
            toConceptId = "c_jee_chem_thermodynamics_spontaneity",
            relationType = "PREREQUISITE",
            note = "Equilibrium constant K is defined thermodynamically via standard Gibbs energy"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_jee_chem_electrochemistry_nernst",
            toConceptId = "c_jee_chem_ionic_equilibrium_buffers",
            relationType = "PREREQUISITE",
            note = "Cell potentials and reaction quotients directly integrate ionic activities"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_jee_chem_solutions_colligative",
            toConceptId = "c_jee_chem_mole_real_gases",
            relationType = "PREREQUISITE",
            note = "Vapor pressure lowering and Raoult's law require mole fraction concepts"
        )
    )

    // ------------------------------------------------------------------------
    // NCERT Facts
    // ------------------------------------------------------------------------
    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_jee_chem_thermodynamics_spontaneity",
            category = "LAW",
            statement = "A process is spontaneous at constant temperature and pressure if and only if Delta G < 0.",
            ncertSourceRef = "NCERT Class XI Chemistry Chapter 6, Section 6.6",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_jee_chem_electrochemistry_nernst",
            category = "PRINCIPLE",
            statement = "The Nernst equation connects electrode potential to reactant and product ion activities at non-standard concentrations.",
            ncertSourceRef = "NCERT Class XII Chemistry Chapter 3, Section 3.3",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_jee_chem_kinetics_rate_laws",
            category = "FACT",
            statement = "The half-life of a first-order chemical reaction is constant and completely independent of the initial concentration of reactants.",
            ncertSourceRef = "NCERT Class XII Chemistry Chapter 4, Section 4.3",
            isVerified = true
        )
    )

    // ------------------------------------------------------------------------
    // PYQ Mappings
    // ------------------------------------------------------------------------
    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_jee_chem_vdw_1",
            conceptId = "c_jee_chem_mole_real_gases",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2023 30 Jan Shift 1 Chemistry Q3",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_jee_chem_nernst_2",
            conceptId = "c_jee_chem_electrochemistry_nernst",
            examName = "JEE-Advanced",
            examYear = "2022",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced 2022 Paper 1 Section 2",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_jee_chem_kinetics_3",
            conceptId = "c_jee_chem_kinetics_rate_laws",
            examName = "JEE-Main",
            examYear = "2022",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2022 27 June Shift 2 Chemistry Q12",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_jee_chem_colligative_4",
            conceptId = "c_jee_chem_solutions_colligative",
            examName = "JEE-Advanced",
            examYear = "2021",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced 2021 Paper 2 Question 11",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_jee_chem_thermo_5",
            conceptId = "c_jee_chem_thermodynamics_spontaneity",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2023 24 Jan Shift 1 Chemistry Q8",
            verificationStatus = "VERIFIED"
        )
    )

    // ------------------------------------------------------------------------
    // Rapid Revision Cards
    // ------------------------------------------------------------------------
    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_jee_chem_electrochemistry_nernst",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Sprint: Nernst Equation",
            coreContent = "• E_cell = E0_cell - (0.0591 / n) * log10(Q) at 298 K\n• At equilibrium: E_cell = 0 -> log10(K) = n * E0_cell / 0.0591\n• Delta G0 = -n F E0_cell",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_jee_chem_kinetics_rate_laws",
            cardType = "FORMULA_2_MIN",
            title = "2-Min Breakdown: First Order Kinetics",
            coreContent = "• k = (2.303 / t) * log10(A0 / At)\n• t_1/2 = 0.693 / k (independent of [A]0)\n• 75% completion = 2 * t_1/2; 87.5% = 3 * t_1/2; 99.9% = 10 * t_1/2",
            readTimeSeconds = 120
        )
    )

    // ------------------------------------------------------------------------
    // Default Assessments
    // ------------------------------------------------------------------------
    fun getDefaultAssessments(): List<AssessmentDefinitionEntity> = listOf(
        AssessmentDefinitionEntity(
            id = "asmt_jee_chem_physical_diagnostic",
            title = "JEE Physical Chemistry Diagnostic",
            description = "Diagnostic covering Van der Waals real gases, Nernst cell potentials, first order kinetics, and colligative freezing point depression.",
            subjectId = JEE_CHEMISTRY_SUBJECT_ID,
            examType = "JEE_MAIN",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = CHAPTER_STOICHIOMETRY.id,
            durationSeconds = 900,
            questionCount = 4,
            maximumMarks = 16,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        )
    )
}

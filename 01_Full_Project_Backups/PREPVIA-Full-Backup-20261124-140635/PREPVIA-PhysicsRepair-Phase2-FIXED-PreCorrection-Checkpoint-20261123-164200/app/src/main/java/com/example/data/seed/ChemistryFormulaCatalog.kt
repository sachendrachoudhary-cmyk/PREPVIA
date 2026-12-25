package com.example.data.seed

import com.example.data.model.ChemistryFormulaMetadata
import com.example.data.model.ChemistrySubDiscipline
import com.example.data.model.NumericalLearningProblem
import com.example.data.model.NumericalProblemStep

/**
 * ============================================================================
 * AI TEACHING ENGINE — PHASE 4D
 * CHEMISTRY FORMULA CATALOG & STRUCTURED METADATA
 *
 * Authoritative, NCERT Rationalised & JEE High-Yield Formulas across:
 * - Solutions
 * - Electrochemistry
 * - Chemical Kinetics
 * - Chemical Thermodynamics
 * - Equilibrium
 * - Some Basic Concepts of Chemistry
 * - Structure of Atom
 * - States of Matter: Gases & Liquids
 * - Redox Reactions
 * - Coordination Compounds
 * ============================================================================
 */
object ChemistryFormulaCatalog {

    val FORMULAS: List<ChemistryFormulaMetadata> = listOf(
        // 1. Basic Concepts: Molarity
        ChemistryFormulaMetadata(
            id = "form_molarity",
            formulaName = "Molarity of Solution",
            formulaExpression = "M = (w_B * 1000) / (M_B * V_mL)",
            latexOrFormatted = "M = \\frac{w_B \\times 1000}{M_B \\times V_{mL}} \\text{ mol/L}",
            chapterId = ChemistryBasicConceptsChapterData.CHAPTER_ID,
            conceptId = "c_chem_mole_concept",
            subDiscipline = ChemistrySubDiscipline.PHYSICAL,
            variableDefinitions = mapOf(
                "w_B" to "Mass of solute (grams)",
                "M_B" to "Molar mass of solute (g/mol)",
                "V_mL" to "Total volume of solution in millilitres (mL)",
                "M" to "Molarity (mol/L or M)"
            ),
            standardUnits = mapOf("M" to "mol/L", "w_B" to "g", "M_B" to "g/mol", "V_mL" to "mL"),
            applicableConditions = listOf("Temperature dependent (volume expands/contracts with temperature)", "Homogeneous liquid solutions"),
            commonTraps = listOf("Using mass of solvent instead of volume of solution", "Forgetting to convert volume from mL to L when using standard formula"),
            neetRelevance = "CRITICAL",
            jeeMainRelevance = "CRITICAL",
            jeeAdvancedRelevance = "HIGH"
        ),

        // 2. Basic Concepts: Molality
        ChemistryFormulaMetadata(
            id = "form_molality",
            formulaName = "Molality of Solution",
            formulaExpression = "m = (w_B * 1000) / (M_B * W_A)",
            latexOrFormatted = "m = \\frac{w_B \\times 1000}{M_B \\times W_A} \\text{ mol/kg}",
            chapterId = ChemistryBasicConceptsChapterData.CHAPTER_ID,
            conceptId = "c_chem_mole_concept",
            subDiscipline = ChemistrySubDiscipline.PHYSICAL,
            variableDefinitions = mapOf(
                "w_B" to "Mass of solute (grams)",
                "M_B" to "Molar mass of solute (g/mol)",
                "W_A" to "Mass of solvent in grams (g)",
                "m" to "Molality (mol/kg or m)"
            ),
            standardUnits = mapOf("m" to "mol/kg", "w_B" to "g", "M_B" to "g/mol", "W_A" to "g"),
            applicableConditions = listOf("Temperature INDEPENDENT (mass does not change with temperature)", "Liquid and solid solutions"),
            commonTraps = listOf("Using mass of solution instead of mass of SOLVENT in denominator", "Confusing with molarity"),
            neetRelevance = "CRITICAL",
            jeeMainRelevance = "CRITICAL",
            jeeAdvancedRelevance = "HIGH"
        ),

        // 3. Atomic Structure: Rydberg Formula
        ChemistryFormulaMetadata(
            id = "form_rydberg",
            formulaName = "Rydberg Formula for Hydrogen Spectral Lines",
            formulaExpression = "1/lambda = R_H * Z^2 * (1/n1^2 - 1/n2^2)",
            latexOrFormatted = "\\bar{\\nu} = \\frac{1}{\\lambda} = R_H Z^2 \\left(\\frac{1}{n_1^2} - \\frac{1}{n_2^2}\\right)",
            chapterId = ChemistryAtomicStructureChapterData.CHAPTER_ID,
            conceptId = "c_chem_bohr_model",
            subDiscipline = ChemistrySubDiscipline.PHYSICAL,
            variableDefinitions = mapOf(
                "\\lambda" to "Wavelength of emitted photon (m)",
                "R_H" to "Rydberg constant (1.097 x 10^7 m^-1 or 109677 cm^-1)",
                "Z" to "Atomic number (Z = 1 for H)",
                "n_1" to "Lower energy level (Lyman=1, Balmer=2, Paschen=3, Brackett=4, Pfund=5)",
                "n_2" to "Higher energy level (n_2 > n_1)"
            ),
            standardUnits = mapOf("lambda" to "m", "R_H" to "m^-1", "nu_bar" to "m^-1"),
            applicableConditions = listOf("Single-electron species only (H, He+, Li2+, Be3+)", "Discrete electronic transitions"),
            commonTraps = listOf("Forgetting Z^2 factor for hydrogen-like ions (He+, Li2+)", "Confusing series lower levels: Balmer is visible with n1 = 2"),
            neetRelevance = "CRITICAL",
            jeeMainRelevance = "CRITICAL",
            jeeAdvancedRelevance = "HIGH"
        ),

        // 4. Atomic Structure: de Broglie Wavelength
        ChemistryFormulaMetadata(
            id = "form_de_broglie",
            formulaName = "de Broglie Wavelength",
            formulaExpression = "lambda = h / (m * v) = h / sqrt(2 * m * K.E.) = h / sqrt(2 * m * q * V)",
            latexOrFormatted = "\\lambda = \\frac{h}{p} = \\frac{h}{mv} = \\frac{h}{\\sqrt{2m(KE)}} = \\frac{h}{\\sqrt{2mqV}}",
            chapterId = ChemistryAtomicStructureChapterData.CHAPTER_ID,
            conceptId = "c_chem_quantum_numbers",
            subDiscipline = ChemistrySubDiscipline.PHYSICAL,
            variableDefinitions = mapOf(
                "h" to "Planck's constant (6.626 x 10^-34 J s)",
                "m" to "Mass of moving particle (kg)",
                "v" to "Velocity of particle (m/s)",
                "p" to "Linear momentum (kg m/s)",
                "V" to "Accelerating potential difference (Volts)",
                "q" to "Charge of particle (Coulombs)"
            ),
            standardUnits = mapOf("lambda" to "m", "h" to "J s", "m" to "kg", "v" to "m/s", "V" to "V"),
            applicableConditions = listOf("Microscopic and macroscopic particles with dual wave-particle nature"),
            commonTraps = listOf("Using mass in grams instead of kilograms in SI system", "Applying electron shortcut lambda = 12.27/sqrt(V) Angstroms to alpha particles or protons without adjusting mass"),
            neetRelevance = "CRITICAL",
            jeeMainRelevance = "CRITICAL",
            jeeAdvancedRelevance = "HIGH"
        ),

        // 5. Thermodynamics: Gibbs-Helmholtz & Free Energy
        ChemistryFormulaMetadata(
            id = "form_gibbs_free_energy",
            formulaName = "Gibbs-Helmholtz Spontaneity Equation",
            formulaExpression = "Delta G = Delta H - T * Delta S",
            latexOrFormatted = "\\Delta G = \\Delta H - T\\Delta S",
            chapterId = ChemistryThermodynamicsChapterData.CHAPTER_ID,
            conceptId = "c_chem_gibbs_energy",
            subDiscipline = ChemistrySubDiscipline.PHYSICAL,
            variableDefinitions = mapOf(
                "Delta G" to "Change in Gibbs free energy (kJ or J)",
                "Delta H" to "Enthalpy change of system (kJ or J)",
                "T" to "Absolute temperature in Kelvin (K)",
                "Delta S" to "Entropy change of system (J/K or kJ/K)"
            ),
            standardUnits = mapOf("Delta G" to "kJ/mol", "Delta H" to "kJ/mol", "T" to "K", "Delta S" to "J/(mol K)"),
            applicableConditions = listOf("Constant temperature and pressure (isobaric & isothermal processes)", "Spontaneous when Delta G < 0, Equilibrium when Delta G = 0"),
            commonTraps = listOf("Mismatching units: Delta H in kJ and Delta S in J (MUST convert J to kJ or vice-versa before subtracting)", "Using temperature in Celsius instead of Kelvin"),
            neetRelevance = "CRITICAL",
            jeeMainRelevance = "CRITICAL",
            jeeAdvancedRelevance = "HIGH"
        ),

        // 6. Thermodynamics: Delta G0 and Equilibrium Constant
        ChemistryFormulaMetadata(
            id = "form_delta_g_equilibrium",
            formulaName = "Standard Free Energy & Equilibrium Constant",
            formulaExpression = "Delta G0 = -2.303 * R * T * log10(K)",
            latexOrFormatted = "\\Delta G^\\circ = -RT \\ln K = -2.303 RT \\log_{10} K",
            chapterId = ChemistryThermodynamicsChapterData.CHAPTER_ID,
            conceptId = "c_chem_gibbs_energy",
            subDiscipline = ChemistrySubDiscipline.PHYSICAL,
            variableDefinitions = mapOf(
                "Delta G0" to "Standard Gibbs free energy change (J/mol)",
                "R" to "Universal gas constant (8.314 J/(mol K))",
                "T" to "Temperature in Kelvin (K)",
                "K" to "Thermodynamic equilibrium constant (dimensionless)"
            ),
            standardUnits = mapOf("Delta G0" to "J/mol", "R" to "J/(mol K)", "T" to "K"),
            applicableConditions = listOf("Standard state conditions (1 bar, 298 K)", "Reversible equilibrium system"),
            commonTraps = listOf("If K > 1, Delta G0 is negative (spontaneous under standard conditions)", "Using R = 2 cal/(mol K) without converting Delta G from Joules"),
            neetRelevance = "HIGH",
            jeeMainRelevance = "CRITICAL",
            jeeAdvancedRelevance = "HIGH"
        ),

        // 7. States of Matter: Ideal Gas Equation
        ChemistryFormulaMetadata(
            id = "form_ideal_gas",
            formulaName = "Ideal Gas Equation",
            formulaExpression = "P * V = n * R * T = (w / M) * R * T",
            latexOrFormatted = "PV = nRT = \\frac{w}{M}RT",
            chapterId = ChemistryStatesOfMatterChapterData.CHAPTER_ID,
            conceptId = "c_chem_ideal_gas",
            subDiscipline = ChemistrySubDiscipline.PHYSICAL,
            variableDefinitions = mapOf(
                "P" to "Pressure of gas (atm, bar, or Pa)",
                "V" to "Volume of gas container (L, dm^3, or m^3)",
                "n" to "Moles of gas",
                "R" to "Universal gas constant (0.0821 L atm/(mol K) or 8.314 J/(mol K))",
                "T" to "Absolute temperature (K)"
            ),
            standardUnits = mapOf("P" to "atm", "V" to "L", "R" to "0.0821 L atm/(mol K)", "T" to "K"),
            applicableConditions = listOf("Ideal gas assumptions (negligible molecular volume & intermolecular attractions)", "Low pressure and high temperature"),
            commonTraps = listOf("Incompatible R value: using R = 8.314 when P is in atm and V is in L", "Forgetting to add 273.15 to convert Celsius into Kelvin"),
            neetRelevance = "CRITICAL",
            jeeMainRelevance = "CRITICAL",
            jeeAdvancedRelevance = "HIGH"
        ),

        // 8. Equilibrium: Relation between Kp and Kc
        ChemistryFormulaMetadata(
            id = "form_kp_kc",
            formulaName = "Relation between Kp and Kc",
            formulaExpression = "Kp = Kc * (R * T)^(Delta n_g)",
            latexOrFormatted = "K_p = K_c (RT)^{\\Delta n_g}",
            chapterId = ChemistryEquilibriumChapterData.CHAPTER_ID,
            conceptId = "c_chem_chemical_equilibrium",
            subDiscipline = ChemistrySubDiscipline.PHYSICAL,
            variableDefinitions = mapOf(
                "Kp" to "Equilibrium constant in terms of partial pressures",
                "Kc" to "Equilibrium constant in terms of molar concentrations",
                "R" to "0.0831 L bar/(mol K) or 0.0821 L atm/(mol K)",
                "T" to "Absolute temperature in Kelvin (K)",
                "Delta n_g" to "Moles of gaseous products minus moles of gaseous reactants (n_p(g) - n_r(g))"
            ),
            standardUnits = mapOf("Kp" to "pressure unit^Delta n_g", "Kc" to "mol/L^Delta n_g"),
            applicableConditions = listOf("Homogeneous/Heterogeneous gaseous equilibria", "Pure solids and pure liquids have activity = 1 and are excluded from Delta n_g"),
            commonTraps = listOf("Including solid or liquid stoichiometric coefficients in Delta n_g", "When Delta n_g = 0, Kp = Kc (independent of T and P)"),
            neetRelevance = "CRITICAL",
            jeeMainRelevance = "CRITICAL",
            jeeAdvancedRelevance = "HIGH"
        ),

        // 9. Solutions: Raoult's Law & Relative Lowering of Vapor Pressure
        ChemistryFormulaMetadata(
            id = "form_rlvp",
            formulaName = "Relative Lowering of Vapor Pressure (RLVP)",
            formulaExpression = "(P0_A - P_s) / P0_A = chi_B = (n_B) / (n_A + n_B)",
            latexOrFormatted = "\\frac{P_A^\\circ - P_s}{P_A^\\circ} = \\chi_B = \\frac{n_B}{n_A + n_B} \\approx \\frac{w_B M_A}{M_B w_A}",
            chapterId = ChemistrySolutionsChapterData.CHAPTER_ID,
            conceptId = "c_chem_raoults_law",
            subDiscipline = ChemistrySubDiscipline.PHYSICAL,
            variableDefinitions = mapOf(
                "P0_A" to "Vapor pressure of pure solvent (mmHg, torr, or bar)",
                "P_s" to "Vapor pressure of solution (mmHg, torr, or bar)",
                "chi_B" to "Mole fraction of non-volatile solute",
                "n_B" to "Moles of solute",
                "n_A" to "Moles of solvent"
            ),
            standardUnits = mapOf("P0_A" to "mmHg", "P_s" to "mmHg", "chi_B" to "dimensionless"),
            applicableConditions = listOf("Dilute solutions obeying Raoult's Law", "Non-volatile, non-electrolyte solute"),
            commonTraps = listOf("Using (P0 - P)/P_s for exact calculations without checking whether dilute approximation applies", "Neglecting van 't Hoff factor 'i' for electrolytes"),
            neetRelevance = "CRITICAL",
            jeeMainRelevance = "CRITICAL",
            jeeAdvancedRelevance = "HIGH"
        ),

        // 10. Solutions: Elevation in Boiling Point & Depression in Freezing Point
        ChemistryFormulaMetadata(
            id = "form_colligative_tb_tf",
            formulaName = "Elevation in Boiling Point and Depression in Freezing Point",
            formulaExpression = "Delta T_b = i * K_b * m and Delta T_f = i * K_f * m",
            latexOrFormatted = "\\Delta T_b = i K_b m = i K_b \\frac{w_B \\times 1000}{M_B \\times W_A}, \\quad \\Delta T_f = i K_f m = i K_f \\frac{w_B \\times 1000}{M_B \\times W_A}",
            chapterId = ChemistrySolutionsChapterData.CHAPTER_ID,
            conceptId = "c_chem_colligative_properties",
            subDiscipline = ChemistrySubDiscipline.PHYSICAL,
            variableDefinitions = mapOf(
                "Delta T_b" to "Elevation in boiling point = T_b - T_b0 (K or °C)",
                "Delta T_f" to "Depression in freezing point = T_f0 - T_f (K or °C)",
                "i" to "van 't Hoff factor = 1 + (n - 1) alpha",
                "K_b" to "Molal boiling point elevation constant / Ebullioscopic constant (K kg/mol)",
                "K_f" to "Molal freezing point depression constant / Cryoscopic constant (K kg/mol)",
                "m" to "Molality of solution (mol/kg)"
            ),
            standardUnits = mapOf("Delta T" to "K", "K_b" to "K kg/mol", "K_f" to "K kg/mol", "m" to "mol/kg"),
            applicableConditions = listOf("Dilute solutions", "Solvent property constants K_b and K_f depend ONLY on the solvent"),
            commonTraps = listOf("Delta T is the DIFFERENCE, not the final boiling/freezing temperature (T_b = T_b0 + Delta T_b, T_f = T_f0 - Delta T_f)", "Forgetting van 't Hoff factor i = 2 for NaCl, i = 3 for CaCl2"),
            neetRelevance = "CRITICAL",
            jeeMainRelevance = "CRITICAL",
            jeeAdvancedRelevance = "HIGH"
        ),

        // 11. Electrochemistry: Nernst Equation
        ChemistryFormulaMetadata(
            id = "form_nernst_equation",
            formulaName = "Nernst Equation for Electrochemical Cell Potential",
            formulaExpression = "E_cell = E0_cell - (0.0591 / n) * log10(Q)",
            latexOrFormatted = "E_{\\text{cell}} = E^\\circ_{\\text{cell}} - \\frac{0.0591}{n} \\log_{10} Q = E^\\circ_{\\text{cell}} - \\frac{0.0591}{n} \\log_{10}\\frac{[\\text{Products}]^p}{[\\text{Reactants}]^r}",
            chapterId = ChemistryElectrochemistryChapterData.CHAPTER_ID,
            conceptId = "c_chem_nernst_equation",
            subDiscipline = ChemistrySubDiscipline.PHYSICAL,
            variableDefinitions = mapOf(
                "E_cell" to "Cell electromotive force / potential at non-standard concentrations (V)",
                "E0_cell" to "Standard cell potential = E0_cathode - E0_anode (V)",
                "n" to "Number of moles of electrons transferred in balanced cell reaction",
                "Q" to "Reaction quotient = [Products]^coefficients / [Reactants]^coefficients (solids activity = 1)"
            ),
            standardUnits = mapOf("E_cell" to "V", "E0_cell" to "V", "n" to "dimensionless"),
            applicableConditions = listOf("Valid at T = 298 K (25 °C)", "Activities of pure solids/liquids are taken as 1"),
            commonTraps = listOf("Writing Q incorrectly (must square or cube concentration terms according to stoichiometric coefficients)", "Using incorrect electron transfer number 'n' (e.g. For Zn + 2Ag+ -> Zn2+ + 2Ag, n = 2)"),
            neetRelevance = "CRITICAL",
            jeeMainRelevance = "CRITICAL",
            jeeAdvancedRelevance = "HIGH"
        ),

        // 12. Electrochemistry: Kohlrausch's Law & Conductance
        ChemistryFormulaMetadata(
            id = "form_kohlrausch_law",
            formulaName = "Kohlrausch's Law of Independent Migration of Ions",
            formulaExpression = "Lambda0_m = nu_+ * lambda0_+ + nu_- * lambda0_-",
            latexOrFormatted = "\\Lambda_m^\\circ = \\nu_+ \\lambda_+^\\circ + \\nu_- \\lambda_-^\\circ, \\quad \\alpha = \\frac{\\Lambda_m}{\\Lambda_m^\\circ}, \\quad K_a = \\frac{c \\alpha^2}{1 - \\alpha}",
            chapterId = ChemistryElectrochemistryChapterData.CHAPTER_ID,
            conceptId = "c_chem_kohlrausch_law",
            subDiscipline = ChemistrySubDiscipline.PHYSICAL,
            variableDefinitions = mapOf(
                "Lambda0_m" to "Limiting molar conductivity of electrolyte at infinite dilution (S cm^2/mol)",
                "lambda0_+" to "Limiting ionic conductivity of cation (S cm^2/mol)",
                "lambda0_-" to "Limiting ionic conductivity of anion (S cm^2/mol)",
                "alpha" to "Degree of dissociation of weak electrolyte",
                "K_a" to "Dissociation constant of weak acid"
            ),
            standardUnits = mapOf("Lambda_m" to "S cm^2/mol", "kappa" to "S/cm or S/m"),
            applicableConditions = listOf("Infinite dilution (zero concentration)", "Electrolytic solutions in aqueous medium"),
            commonTraps = listOf("Not multiplying limiting ionic conductivities by their stoichiometric coefficients (e.g., BaCl2 -> lambda_Ba + 2*lambda_Cl)", "Unit mismatch between S cm^2/mol and S m^2/mol (1 S m^2/mol = 10^4 S cm^2/mol)"),
            neetRelevance = "CRITICAL",
            jeeMainRelevance = "CRITICAL",
            jeeAdvancedRelevance = "HIGH"
        ),

        // 13. Kinetics: Integrated First Order Rate Law & Half-Life
        ChemistryFormulaMetadata(
            id = "form_first_order_kinetics",
            formulaName = "Integrated First-Order Rate Law and Half-Life",
            formulaExpression = "k = (2.303 / t) * log10([A]0 / [A]t) and t_half = 0.693 / k",
            latexOrFormatted = "k = \\frac{2.303}{t}\\log_{10}\\frac{[A]_0}{[A]_t}, \\quad t_{1/2} = \\frac{\\ln 2}{k} = \\frac{0.693}{k}",
            chapterId = ChemistryChemicalKineticsChapterData.CHAPTER_ID,
            conceptId = "c_chem_integrated_rate_laws",
            subDiscipline = ChemistrySubDiscipline.PHYSICAL,
            variableDefinitions = mapOf(
                "k" to "Rate constant (unit for 1st order: s^-1 or min^-1, independent of concentration)",
                "t" to "Elapsed reaction time",
                "[A]0" to "Initial concentration of reactant A at t = 0",
                "[A]t" to "Remaining concentration of reactant A at time t",
                "t_half" to "Half-life time period (independent of initial reactant concentration)"
            ),
            standardUnits = mapOf("k" to "s^-1", "t" to "s", "[A]" to "mol/L", "t_half" to "s"),
            applicableConditions = listOf("First-order chemical reactions and all radioactive decay processes"),
            commonTraps = listOf("[A]t is the REMAINING concentration, NOT the amount reacted ([A]t = [A]0 - x)", "Confusing with zero-order half-life (zero order t_1/2 = [A]0/(2k), directly proportional to [A]0)"),
            neetRelevance = "CRITICAL",
            jeeMainRelevance = "CRITICAL",
            jeeAdvancedRelevance = "HIGH"
        ),

        // 14. Kinetics: Arrhenius Equation
        ChemistryFormulaMetadata(
            id = "form_arrhenius_equation",
            formulaName = "Arrhenius Equation for Temperature Dependence of Rate Constant",
            formulaExpression = "log10(k2 / k1) = (E_a / (2.303 * R)) * ((T2 - T1) / (T1 * T2))",
            latexOrFormatted = "k = A e^{-E_a / RT} \\implies \\log_{10}\\frac{k_2}{k_1} = \\frac{E_a}{2.303 R}\\left(\\frac{T_2 - T_1}{T_1 T_2}\\right)",
            chapterId = ChemistryChemicalKineticsChapterData.CHAPTER_ID,
            conceptId = "c_chem_arrhenius_equation",
            subDiscipline = ChemistrySubDiscipline.PHYSICAL,
            variableDefinitions = mapOf(
                "k_1, k_2" to "Rate constants at absolute temperatures T_1 and T_2",
                "E_a" to "Activation energy of reaction (J/mol or kJ/mol)",
                "A" to "Arrhenius pre-exponential frequency factor",
                "R" to "Universal gas constant (8.314 J/(mol K))",
                "T_1, T_2" to "Absolute temperatures in Kelvin (T_2 > T_1)"
            ),
            standardUnits = mapOf("E_a" to "kJ/mol", "R" to "8.314 J/(mol K)", "T" to "K"),
            applicableConditions = listOf("Temperature-dependent elementary and complex reactions", "Positive activation energy (k increases with T)"),
            commonTraps = listOf("Unit mismatch: E_a given in kJ/mol must be converted to J/mol (multiply by 1000) when using R = 8.314 J/(mol K)", "Inverting temperature difference (T2 - T1)/(T1 * T2)"),
            neetRelevance = "CRITICAL",
            jeeMainRelevance = "CRITICAL",
            jeeAdvancedRelevance = "HIGH"
        ),

        // 15. Coordination Chemistry: Spin-Only Magnetic Moment
        ChemistryFormulaMetadata(
            id = "form_magnetic_moment",
            formulaName = "Spin-Only Magnetic Moment",
            formulaExpression = "mu_s = sqrt(n * (n + 2)) BM",
            latexOrFormatted = "\\mu_s = \\sqrt{n(n + 2)} \\text{ BM (Bohr Magnetons)}",
            chapterId = ChemistryCoordinationCompoundsChapterData.CHAPTER_ID,
            conceptId = "c_chem_crystal_field_theory",
            subDiscipline = ChemistrySubDiscipline.INORGANIC,
            variableDefinitions = mapOf(
                "mu_s" to "Spin-only magnetic moment in Bohr Magnetons (BM)",
                "n" to "Number of unpaired d-electrons in metal ion"
            ),
            standardUnits = mapOf("mu_s" to "BM", "n" to "integer (0 to 5)"),
            applicableConditions = listOf("Transition metal complexes and d-block ions", "Bohr Magneton unit where 1 BM = eh / (4 pi m_e)"),
            commonTraps = listOf("Using total d-electrons instead of UNPAIRED d-electrons", "Failing to account for ligand field strength (strong field paired vs weak field high spin)"),
            neetRelevance = "CRITICAL",
            jeeMainRelevance = "CRITICAL",
            jeeAdvancedRelevance = "HIGH"
        )
    )

    fun getFormulaById(id: String): ChemistryFormulaMetadata? = FORMULAS.find { it.id == id }

    fun getFormulasForChapter(chapterId: String): List<ChemistryFormulaMetadata> =
        FORMULAS.filter { it.chapterId == chapterId }

    fun getFormulasForSubDiscipline(subDiscipline: ChemistrySubDiscipline): List<ChemistryFormulaMetadata> =
        FORMULAS.filter { it.subDiscipline == subDiscipline }
}

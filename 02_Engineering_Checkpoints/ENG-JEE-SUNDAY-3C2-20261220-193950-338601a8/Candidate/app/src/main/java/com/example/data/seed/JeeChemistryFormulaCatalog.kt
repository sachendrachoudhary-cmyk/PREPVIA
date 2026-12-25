package com.example.data.seed

import com.example.data.model.JeeChemistryExamScope
import com.example.data.model.JeeChemistryFormulaMetadata
import com.example.data.model.JeeChemistrySubDiscipline

/**
 * ============================================================================
 * PREPVIA AI TEACHING ENGINE — JEE CHEMISTRY
 * STRUCTURED FORMULA & REACTION CATALOG
 * Covers Physical Chemistry, Inorganic Chemistry, and Organic Chemistry
 * for official NTA JEE Main and IIT JEE Advanced syllabi
 * ============================================================================
 */
object JeeChemistryFormulaCatalog {

    val FORMULAS: List<JeeChemistryFormulaMetadata> = listOf(
        // Chapter 1: Stoichiometry & Gaseous State
        JeeChemistryFormulaMetadata(
            id = "form_jee_chem_van_der_waals",
            formulaName = "Van der Waals Real Gas Equation",
            formulaExpression = "(P + a * n^2 / V^2) * (V - n * b) = n * R * T",
            latexOrFormatted = "\\left(P + \\frac{a n^2}{V^2}\\right)(V - n b) = n R T",
            chapterId = "chap_jee_chem_stoichiometry_gases",
            conceptId = "c_jee_chem_mole_real_gases",
            subDiscipline = JeeChemistrySubDiscipline.PHYSICAL_CHEMISTRY,
            variableDefinitions = mapOf("a" to "Intermolecular attraction constant", "b" to "Excluded volume (co-volume) = 4 * N_A * v_molecule"),
            standardUnits = mapOf("a" to "atm L^2 / mol^2", "b" to "L / mol"),
            domainRestrictions = listOf("Moderate to high pressures where real gas deviates from ideality"),
            boundaryConditions = listOf("At very low P and high T: reduces to PV = nRT; compressibility factor Z = PV/(nRT)"),
            commonTraps = listOf("Using wrong units for R (0.0821 for atm-L vs 8.314 for Pa-m^3)"),
            examRelevance = "CRITICAL",
            examPathway = JeeChemistryExamScope.JEE_ADVANCED
        ),

        // Chapter 2: Atomic Structure
        JeeChemistryFormulaMetadata(
            id = "form_jee_chem_de_broglie_heisenberg",
            formulaName = "De Broglie Wavelength & Heisenberg Uncertainty Principle",
            formulaExpression = "lambda = h / p = h / sqrt(2 * m * q * V), Delta x * Delta p >= h / (4 * pi)",
            latexOrFormatted = "\\lambda = \\frac{h}{p} = \\frac{h}{\\sqrt{2 m q V}}, \\quad \\Delta x \\cdot \\Delta p \\ge \\frac{h}{4\\pi}",
            chapterId = "chap_jee_chem_atomic_structure",
            conceptId = "c_jee_chem_quantum_atomic_model",
            subDiscipline = JeeChemistrySubDiscipline.PHYSICAL_CHEMISTRY,
            variableDefinitions = mapOf("lambda" to "Wavelength", "V" to "Accelerating potential (Volts)", "m" to "Particle mass"),
            standardUnits = mapOf("lambda" to "m or Angstrom", "h" to "6.626e-34 J s"),
            domainRestrictions = listOf("Microscopic particles (electrons, protons, alpha particles)"),
            boundaryConditions = listOf("For electron: lambda approx 12.27 / sqrt(V) Angstroms"),
            commonTraps = listOf("Confusing particle velocity v with frequency nu"),
            examRelevance = "CRITICAL",
            examPathway = JeeChemistryExamScope.DUAL_TRACK
        ),

        // Chapter 3: Chemical Thermodynamics
        JeeChemistryFormulaMetadata(
            id = "form_jee_chem_gibbs_helmholtz",
            formulaName = "Gibbs Free Energy & Equilibrium Spontaneity",
            formulaExpression = "Delta G_0 = Delta H_0 - T * Delta S_0 = -R * T * ln(K_eq) = -n * F * E_0_cell",
            latexOrFormatted = "\\Delta G^\\circ = \\Delta H^\\circ - T\\Delta S^\\circ = -R T \\ln K = -n F E^\\circ_{cell}",
            chapterId = "chap_jee_chem_thermodynamics",
            conceptId = "c_jee_chem_thermodynamics_spontaneity",
            subDiscipline = JeeChemistrySubDiscipline.PHYSICAL_CHEMISTRY,
            variableDefinitions = mapOf("Delta G_0" to "Standard Gibbs free energy", "K_eq" to "Equilibrium constant", "n" to "Electrons transferred"),
            standardUnits = mapOf("Delta G" to "J/mol", "T" to "K", "F" to "96485 C/mol"),
            domainRestrictions = listOf("Constant temperature and pressure"),
            boundaryConditions = listOf("Delta G < 0 for spontaneous; Delta G = 0 at equilibrium; Delta G > 0 non-spontaneous"),
            commonTraps = listOf("Mixing kJ/mol with J/(mol K) when calculating Delta H - T Delta S"),
            examRelevance = "CRITICAL",
            examPathway = JeeChemistryExamScope.DUAL_TRACK
        ),

        // Chapter 4: Chemical & Ionic Equilibrium
        JeeChemistryFormulaMetadata(
            id = "form_jee_chem_henderson_hasselbalch",
            formulaName = "Henderson-Hasselbalch Buffer Equation & Ksp Relation",
            formulaExpression = "pH = pKa + log10([Salt] / [Acid]), Ksp = (x^x * y^y) * s^(x+y)",
            latexOrFormatted = "\\text{pH} = \\text{p}K_a + \\log_{10}\\left(\\frac{[\\text{Conjugate Base}]}{[\\text{Acid}]}\\right), \\quad K_{sp} = x^x y^y s^{x+y}",
            chapterId = "chap_jee_chem_equilibrium",
            conceptId = "c_jee_chem_ionic_equilibrium_buffers",
            subDiscipline = JeeChemistrySubDiscipline.PHYSICAL_CHEMISTRY,
            variableDefinitions = mapOf("s" to "Molar solubility (mol/L)", "pKa" to "-log10(Ka)"),
            standardUnits = mapOf("pH" to "dimensionless", "s" to "mol/L"),
            domainRestrictions = listOf("Buffer range: pH = pKa +- 1; dilute aqueous solutions"),
            boundaryConditions = listOf("Maximum buffer capacity when [Conjugate Base] = [Acid], so pH = pKa"),
            commonTraps = listOf("Forgetting common ion effect when calculating solubility s in presence of electrolyte"),
            examRelevance = "CRITICAL",
            examPathway = JeeChemistryExamScope.DUAL_TRACK
        ),

        // Chapter 5: Electrochemistry & Redox
        JeeChemistryFormulaMetadata(
            id = "form_jee_chem_nernst_equation",
            formulaName = "Nernst Equation for Reversible Electrochemical Cells",
            formulaExpression = "E_cell = E0_cell - (0.0591 / n) * log10(Q_rxn) at 298 K",
            latexOrFormatted = "E_{cell} = E^\\circ_{cell} - \\frac{0.0591}{n} \\log_{10} Q",
            chapterId = "chap_jee_chem_electrochemistry",
            conceptId = "c_jee_chem_electrochemistry_nernst",
            subDiscipline = JeeChemistrySubDiscipline.PHYSICAL_CHEMISTRY,
            variableDefinitions = mapOf("E0_cell" to "Standard reduction cell potential = E_cathode - E_anode", "n" to "Valency / electrons exchanged"),
            standardUnits = mapOf("E_cell" to "V", "n" to "dimensionless"),
            domainRestrictions = listOf("T = 298.15 K (25 degrees C); pure solids and liquids have activity = 1"),
            boundaryConditions = listOf("At equilibrium: E_cell = 0 and Q = K_eq, so log10(K) = n * E0_cell / 0.0591"),
            commonTraps = listOf("Using oxidation potentials instead of standard reduction potentials"),
            examRelevance = "CRITICAL",
            examPathway = JeeChemistryExamScope.DUAL_TRACK
        ),

        // Chapter 6: Chemical Kinetics
        JeeChemistryFormulaMetadata(
            id = "form_jee_chem_arrhenius_kinetics",
            formulaName = "First-Order Integrated Rate Law & Arrhenius Activation Energy",
            formulaExpression = "k = (2.303 / t) * log10(A0 / At), log10(k2 / k1) = (Ea / (2.303 * R)) * (1/T1 - 1/T2)",
            latexOrFormatted = "k = \\frac{2.303}{t}\\log_{10}\\left(\\frac{[A]_0}{[A]_t}\\right), \\quad \\log_{10}\\left(\\frac{k_2}{k_1}\\right) = \\frac{E_a}{2.303 R}\\left(\\frac{1}{T_1} - \\frac{1}{T_2}\\right)",
            chapterId = "chap_jee_chem_chemical_kinetics",
            conceptId = "c_jee_chem_kinetics_rate_laws",
            subDiscipline = JeeChemistrySubDiscipline.PHYSICAL_CHEMISTRY,
            variableDefinitions = mapOf("k" to "Rate constant", "t_half" to "0.693 / k", "Ea" to "Activation energy (J/mol)"),
            standardUnits = mapOf("k" to "s^-1 (first order)", "Ea" to "J/mol"),
            domainRestrictions = listOf("First order elementary or pseudo-first order reaction"),
            boundaryConditions = listOf("Half-life of first-order reaction is completely independent of initial concentration"),
            commonTraps = listOf("Forgetting that a catalyst lowers Ea equally for both forward and reverse reactions"),
            examRelevance = "CRITICAL",
            examPathway = JeeChemistryExamScope.DUAL_TRACK
        ),

        // Chapter 7: Solutions & Colligative Properties
        JeeChemistryFormulaMetadata(
            id = "form_jee_chem_colligative_properties",
            formulaName = "Van 't Hoff Factor & Colligative Properties",
            formulaExpression = "Delta Tb = i * Kb * m, Delta Tf = i * Kf * m, Pi = i * C * R * T, i = 1 + (n - 1) * alpha",
            latexOrFormatted = "\\Delta T_b = i K_b m, \\quad \\Delta T_f = i K_f m, \\quad \\Pi = i C R T, \\quad i = 1 + (n - 1)\\alpha",
            chapterId = "chap_jee_chem_solutions",
            conceptId = "c_jee_chem_solutions_colligative",
            subDiscipline = JeeChemistrySubDiscipline.PHYSICAL_CHEMISTRY,
            variableDefinitions = mapOf("i" to "Van 't Hoff factor", "alpha" to "Degree of dissociation", "n" to "Number of ions per molecule"),
            standardUnits = mapOf("Delta T" to "K or degrees C", "m" to "mol/kg", "Pi" to "atm"),
            domainRestrictions = listOf("Dilute solutions obeying Raoult's law"),
            boundaryConditions = listOf("For dimerization (association): i = 1 - (1 - 1/n) * alpha < 1"),
            commonTraps = listOf("Setting i = 1 for ionic electrolytes like NaCl (i=2), CaCl2 (i=3), K4[Fe(CN)6] (i=5)"),
            examRelevance = "CRITICAL",
            examPathway = JeeChemistryExamScope.DUAL_TRACK
        ),

        // Chapter 8: Inorganic Chemical Bonding & Molecular Orbitals
        JeeChemistryFormulaMetadata(
            id = "form_jee_chem_bond_order_mot",
            formulaName = "Molecular Orbital Bond Order & Magnetic Nature",
            formulaExpression = "Bond Order = 1/2 * (N_b - N_a), mu_spin = sqrt(n * (n + 2)) BM",
            latexOrFormatted = "\\text{Bond Order} = \\frac{1}{2}(N_b - N_a), \\quad \\mu_{spin} = \\sqrt{n(n + 2)} \\text{ BM}",
            chapterId = "chap_jee_chem_chemical_bonding",
            conceptId = "c_jee_chem_mot_hybridization",
            subDiscipline = JeeChemistrySubDiscipline.INORGANIC_CHEMISTRY,
            variableDefinitions = mapOf("N_b" to "Bonding electrons", "N_a" to "Antibonding electrons", "n" to "Number of unpaired electrons"),
            standardUnits = mapOf("mu" to "Bohr Magnetons (BM)"),
            domainRestrictions = listOf("Diatomic homonuclear & heteronuclear species (up to 20 electrons)"),
            boundaryConditions = listOf("If electrons <= 14: pi(2px) = pi(2py) < sigma(2pz); if > 14: sigma(2pz) < pi(2px) = pi(2py)"),
            commonTraps = listOf("O2 has bond order 2 and 2 unpaired electrons in pi*(2p) orbitals -> Paramagnetic!"),
            examRelevance = "CRITICAL",
            examPathway = JeeChemistryExamScope.DUAL_TRACK
        ),

        // Chapter 9: Coordination Compounds
        JeeChemistryFormulaMetadata(
            id = "form_jee_chem_cfse_octahedral",
            formulaName = "Crystal Field Splitting Energy (CFSE) & Spectrochemical Series",
            formulaExpression = "CFSE_octahedral = (-0.4 * n_t2g + 0.6 * n_eg) * Delta_o + m * P",
            latexOrFormatted = "\\text{CFSE}_{oct} = (-0.4 n_{t2g} + 0.6 n_{eg})\\Delta_o + m P",
            chapterId = "chap_jee_chem_coordination_compounds",
            conceptId = "c_jee_chem_coordination_cft_isomerism",
            subDiscipline = JeeChemistrySubDiscipline.INORGANIC_CHEMISTRY,
            variableDefinitions = mapOf("Delta_o" to "Octahedral crystal field splitting", "P" to "Pairing energy"),
            standardUnits = mapOf("CFSE" to "kJ/mol or cm^-1"),
            domainRestrictions = listOf("6-coordinate octahedral transition metal complexes"),
            boundaryConditions = listOf("If Delta_o > P: strong field ligand (low spin pairing); if Delta_o < P: weak field (high spin)"),
            commonTraps = listOf("Spectrochemical order: I- < Br- < SCN- < Cl- < F- < OH- < C2O4(2-) < H2O < NCS- < edta4- < NH3 < en < CN- < CO"),
            examRelevance = "CRITICAL",
            examPathway = JeeChemistryExamScope.JEE_ADVANCED
        ),

        // Chapter 10: Organic Reaction Mechanisms & Stereochemistry
        JeeChemistryFormulaMetadata(
            id = "form_jee_chem_sn1_sn2_kinetics",
            formulaName = "SN1 vs SN2 Mechanisms & Stereochemical Stereocenter Inversion",
            formulaExpression = "Rate_SN2 = k * [R-X] * [Nu-] (Walden Inversion), Rate_SN1 = k * [R-X] (Racemization)",
            latexOrFormatted = "\\text{Rate}_{SN2} = k[RX][Nu^-] \\; (\\text{Inversion}), \\quad \\text{Rate}_{SN1} = k[RX] \\; (\\text{Racemization})",
            chapterId = "chap_jee_chem_organic_mechanisms",
            conceptId = "c_jee_chem_reaction_mechanisms_sn_e",
            subDiscipline = JeeChemistrySubDiscipline.ORGANIC_CHEMISTRY,
            variableDefinitions = mapOf("R-X" to "Alkyl halide substrate", "Nu-" to "Nucleophile"),
            standardUnits = mapOf("Rate" to "mol / (L s)"),
            domainRestrictions = listOf("Polar aprotic solvents favor SN2; polar protic solvents favor SN1"),
            boundaryConditions = listOf("Substrate order SN2: CH3X > 1 deg > 2 deg >> 3 deg (steric hindrance); SN1: 3 deg > 2 deg >> 1 deg (carbocation stability)"),
            commonTraps = listOf("Rearrangements (hydride/methyl shifts) occur in SN1/E1 via carbocation, NEVER in SN2"),
            examRelevance = "CRITICAL",
            examPathway = JeeChemistryExamScope.DUAL_TRACK
        ),

        // Chapter 3: Equilibrium (Ostwald's Dilution Law)
        JeeChemistryFormulaMetadata(
            id = "form_jee_chem_ostwald_dilution",
            formulaName = "Ostwald's Dilution Law for Weak Electrolytes",
            formulaExpression = "alpha = sqrt(Ka / C), [H+] = sqrt(Ka * C)",
            latexOrFormatted = "\\alpha = \\sqrt{\\frac{K_a}{C}}, \\quad [H^+] = \\sqrt{K_a \\cdot C}",
            chapterId = "chap_jee_chem_equilibrium",
            conceptId = "c_jee_chem_ionic_equilibrium_buffers",
            subDiscipline = JeeChemistrySubDiscipline.PHYSICAL_CHEMISTRY,
            variableDefinitions = mapOf("alpha" to "Degree of dissociation", "Ka" to "Acid dissociation constant", "C" to "Initial molar concentration"),
            standardUnits = mapOf("Ka, C, [H+]" to "mol/L (M)"),
            domainRestrictions = listOf("Weak electrolyte with alpha << 1 (typically alpha < 0.05)"),
            boundaryConditions = listOf("If alpha is not negligible compared to 1, use quadratic: Ka = C * alpha^2 / (1 - alpha)"),
            commonTraps = listOf("Using approximation sqrt(Ka/C) when Ka is large or C is extremely dilute"),
            examRelevance = "CRITICAL",
            examPathway = JeeChemistryExamScope.DUAL_TRACK
        ),

        // Chapter 8: d- and f-Block Elements (Spin-Only Magnetic Moment)
        JeeChemistryFormulaMetadata(
            id = "form_jee_chem_spin_only_moment",
            formulaName = "Spin-Only Magnetic Moment of Transition Metal Ions",
            formulaExpression = "mu_s = sqrt(n * (n + 2)) BM",
            latexOrFormatted = "\\mu_s = \\sqrt{n(n + 2)} \\text{ BM}",
            chapterId = "chap_jee_chem_d_f_block",
            conceptId = "c_jee_chem_d_f_block_trends",
            subDiscipline = JeeChemistrySubDiscipline.INORGANIC_CHEMISTRY,
            variableDefinitions = mapOf("n" to "Number of unpaired d-electrons", "mu_s" to "Spin-only magnetic moment"),
            standardUnits = mapOf("mu_s" to "Bohr Magneton (BM)"),
            domainRestrictions = listOf("First row 3d transition metal complexes where orbital contribution is quenched"),
            boundaryConditions = listOf("n=1 -> 1.73 BM, n=2 -> 2.83 BM, n=3 -> 3.87 BM, n=4 -> 4.90 BM, n=5 -> 5.92 BM"),
            commonTraps = listOf("Counting paired electrons instead of unpaired electrons n"),
            examRelevance = "HIGH",
            examPathway = JeeChemistryExamScope.DUAL_TRACK
        )
    )
}

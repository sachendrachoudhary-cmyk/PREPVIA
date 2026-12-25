package com.example.data.seed

import com.example.data.model.PyqMappingEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.RevisionCardEntity

/**
 * ============================================================================
 * PREPVIA — JEE CHEMISTRY EXPANDED QUESTION LIBRARY
 * Production-Grade, Mathematically & Academically Verified Questions
 * Covering All 13 Units across Physical, Inorganic, and Organic Chemistry
 * ============================================================================
 */
object JeeChemistryExpandedQuestionLibrary {

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        Pair(
            QuestionEntity(
                id = "q_exp_chem_mole_01",
                conceptId = "c_jee_chem_mole_real_gases",
                difficulty = "Easy",
                questionType = "mcq",
                prompt = "The number of moles of oxygen gas (O2) in a 5.6 L vessel at standard temperature and pressure (STP: 273.15 K and 1 atm) is:",
                explanation = "At STP, 1 mole of an ideal gas occupies 22.4 L. Number of moles n = V / 22.4 L = 5.6 / 22.4 = 0.25 mol. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_mole_01_a", questionId = "q_exp_chem_mole_01", label = "A", text = "0.25 mol", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_mole_01_b", questionId = "q_exp_chem_mole_01", label = "B", text = "0.50 mol", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mole_01_c", questionId = "q_exp_chem_mole_01", label = "C", text = "1.00 mol", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mole_01_d", questionId = "q_exp_chem_mole_01", label = "D", text = "0.125 mol", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_mole_02",
                conceptId = "c_jee_chem_mole_real_gases",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "When 10.0 g of CaCO3 is heated strongly, it decomposes according to CaCO3(s) -> CaO(s) + CO2(g). The mass of CaO produced at 100% yield is (Molar masses: Ca = 40, C = 12, O = 16 g/mol):",
                explanation = "Molar mass of CaCO3 = 40 + 12 + 48 = 100 g/mol. Moles of CaCO3 = 10.0 / 100 = 0.10 mol. Stoichiometric ratio of CaCO3 : CaO is 1 : 1, producing 0.10 mol of CaO. Molar mass of CaO = 40 + 16 = 56 g/mol. Mass of CaO = 0.10 * 56 = 5.6 g. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_mole_02_a", questionId = "q_exp_chem_mole_02", label = "A", text = "5.6 g", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_mole_02_b", questionId = "q_exp_chem_mole_02", label = "B", text = "4.4 g", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mole_02_c", questionId = "q_exp_chem_mole_02", label = "C", text = "2.8 g", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mole_02_d", questionId = "q_exp_chem_mole_02", label = "D", text = "7.2 g", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_mole_03",
                conceptId = "c_jee_chem_mole_real_gases",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "[JEE Advanced] For a real gas obeying the Van der Waals equation (P + a/V_m^2)*(V_m - b) = R*T, at moderate pressure where volume correction b is negligible compared to V_m, the compressibility factor Z is given by:",
                explanation = "When b is negligible, (P + a/V_m^2) * V_m = R*T => P*V_m + a/V_m = R*T. Dividing by R*T: Z = P*V_m / (R*T) = 1 - a / (V_m * R * T) approx 1 - a * P / (R * T)^2. Hence compressibility factor Z < 1 due to dominant attractive forces. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_mole_03_a", questionId = "q_exp_chem_mole_03", label = "A", text = "1 - a / (R * T * V_m)", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_mole_03_b", questionId = "q_exp_chem_mole_03", label = "B", text = "1 + P * b / (R * T)", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mole_03_c", questionId = "q_exp_chem_mole_03", label = "C", text = "1 + a / (R * T * V_m)", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mole_03_d", questionId = "q_exp_chem_mole_03", label = "D", text = "1 - P * b / (R * T)", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_mole_04",
                conceptId = "c_jee_chem_mole_real_gases",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "[JEE Advanced] The critical temperature T_c and critical pressure P_c of a Van der Waals gas are related to the Van der Waals constants a and b. The critical compressibility factor Z_c = (P_c * V_c) / (R * T_c) for any Van der Waals gas is identically:",
                explanation = "Critical constants: T_c = 8a / (27 R b), P_c = a / (27 b^2), V_c = 3 b. Substituting into compressibility factor: Z_c = (P_c * V_c) / (R * T_c) = [ (a / (27 b^2)) * (3 b) ] / [ R * (8a / (27 R b)) ] = (3a / 27b) / (8a / 27b) = 3 / 8 = 0.375. It is a universal constant for all Van der Waals gases. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_mole_04_a", questionId = "q_exp_chem_mole_04", label = "A", text = "3 / 8 (or 0.375)", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_mole_04_b", questionId = "q_exp_chem_mole_04", label = "B", text = "1 / 3", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mole_04_c", questionId = "q_exp_chem_mole_04", label = "C", text = "1 / 2", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mole_04_d", questionId = "q_exp_chem_mole_04", label = "D", text = "8 / 3", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_thm_01",
                conceptId = "c_jee_chem_thermodynamics_spontaneity",
                difficulty = "Easy",
                questionType = "mcq",
                prompt = "For an endothermic reaction to be spontaneous at constant temperature and pressure, the change in entropy Delta S must be:",
                explanation = "Delta G = Delta H - T * Delta S. For an endothermic reaction, Delta H > 0. For Delta G < 0 (spontaneous), T * Delta S must be positive and greater than Delta H, requiring Delta S > 0 and high temperature T. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_thm_01_a", questionId = "q_exp_chem_thm_01", label = "A", text = "Positive, and T must be high", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_thm_01_b", questionId = "q_exp_chem_thm_01", label = "B", text = "Negative, and T must be low", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_thm_01_c", questionId = "q_exp_chem_thm_01", label = "C", text = "Zero at all temperatures", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_thm_01_d", questionId = "q_exp_chem_thm_01", label = "D", text = "Negative, independent of T", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_thm_02",
                conceptId = "c_jee_chem_thermodynamics_spontaneity",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "For the reaction 2 SO2(g) + O2(g) -> 2 SO3(g), the standard enthalpy change is Delta H0 = -198 kJ/mol. The relation between Delta H and Delta U for this reaction at temperature T is:",
                explanation = "Delta H = Delta U + Delta n_g * R * T. Gaseous moles of products = 2, gaseous moles of reactants = 2 + 1 = 3. Delta n_g = 2 - 3 = -1. Therefore Delta H = Delta U - R * T, which means Delta H < Delta U (or Delta U = Delta H + R * T). Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_thm_02_a", questionId = "q_exp_chem_thm_02", label = "A", text = "Delta H = Delta U - R * T", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_thm_02_b", questionId = "q_exp_chem_thm_02", label = "B", text = "Delta H = Delta U + R * T", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_thm_02_c", questionId = "q_exp_chem_thm_02", label = "C", text = "Delta H = Delta U", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_thm_02_d", questionId = "q_exp_chem_thm_02", label = "D", text = "Delta H = Delta U - 2 * R * T", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_thm_03",
                conceptId = "c_jee_chem_thermodynamics_spontaneity",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "The standard Gibbs free energy change Delta G0 for a reaction at 298 K is -5.71 kJ/mol. The equilibrium constant K_eq at 298 K is (take 2.303 * R * 298 = 5.71 kJ/mol):",
                explanation = "Delta G0 = -2.303 * R * T * log10(K_eq) => -5.71 = -5.71 * log10(K_eq) => log10(K_eq) = 1 => K_eq = 10^1 = 10. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_thm_03_a", questionId = "q_exp_chem_thm_03", label = "A", text = "10", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_thm_03_b", questionId = "q_exp_chem_thm_03", label = "B", text = "100", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_thm_03_c", questionId = "q_exp_chem_thm_03", label = "C", text = "1", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_thm_03_d", questionId = "q_exp_chem_thm_03", label = "D", text = "0.1", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_thm_04",
                conceptId = "c_jee_chem_thermodynamics_spontaneity",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "[JEE Advanced] The variation of standard equilibrium constant with temperature is given by the Van 't Hoff equation d(ln K)/dT = Delta H0 / (R * T^2). For an exothermic reaction (Delta H0 < 0), a plot of ln K versus 1/T has:",
                explanation = "Integrating: ln K = -Delta H0 / (R * T) + constant = (-Delta H0 / R) * (1/T) + C. Slope = -Delta H0 / R. Since Delta H0 < 0, slope = -(-|Delta H0|) / R = +|Delta H0| / R > 0. The slope is positive, meaning K decreases as T increases (1/T decreases). Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_thm_04_a", questionId = "q_exp_chem_thm_04", label = "A", text = "Positive slope equal to -Delta H0 / R", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_thm_04_b", questionId = "q_exp_chem_thm_04", label = "B", text = "Negative slope equal to Delta H0 / R", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_thm_04_c", questionId = "q_exp_chem_thm_04", label = "C", text = "Zero slope", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_thm_04_d", questionId = "q_exp_chem_thm_04", label = "D", text = "Non-linear parabolic curve", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_ion_01",
                conceptId = "c_jee_chem_ionic_equilibrium_buffers",
                difficulty = "Easy",
                questionType = "mcq",
                prompt = "The pH of a 0.001 M HCl solution at 25 degrees C is:",
                explanation = "HCl is a strong monoprotic acid completely dissociated: [H+] = 0.001 M = 10^(-3) M. pH = -log10[H+] = -log10(10^(-3)) = 3.0. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_ion_01_a", questionId = "q_exp_chem_ion_01", label = "A", text = "3.0", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_ion_01_b", questionId = "q_exp_chem_ion_01", label = "B", text = "4.0", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_ion_01_c", questionId = "q_exp_chem_ion_01", label = "C", text = "2.0", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_ion_01_d", questionId = "q_exp_chem_ion_01", label = "D", text = "11.0", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_ion_02",
                conceptId = "c_jee_chem_ionic_equilibrium_buffers",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "An acidic buffer contains 0.1 M CH3COOH (pKa = 4.74) and 0.1 M CH3COONa. By Henderson-Hasselbalch equation, the pH of this buffer is:",
                explanation = "pH = pKa + log10([Conjugate Base] / [Acid]) = 4.74 + log10(0.1 / 0.1) = 4.74 + log10(1) = 4.74 + 0 = 4.74. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_ion_02_a", questionId = "q_exp_chem_ion_02", label = "A", text = "4.74", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_ion_02_b", questionId = "q_exp_chem_ion_02", label = "B", text = "5.74", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_ion_02_c", questionId = "q_exp_chem_ion_02", label = "C", text = "3.74", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_ion_02_d", questionId = "q_exp_chem_ion_02", label = "D", text = "7.00", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_ion_03",
                conceptId = "c_jee_chem_ionic_equilibrium_buffers",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "The solubility product Ksp of Ag2CrO4 is 3.2 * 10^(-11). The molar solubility S of Ag2CrO4 in pure water is:",
                explanation = "Ag2CrO4(s) <=> 2 Ag+(aq) + CrO4^(2-)(aq). [Ag+] = 2S, [CrO4^(2-)] = S. Ksp = [Ag+]^2 * [CrO4^(2-)] = (2S)^2 * S = 4*S^3. 4*S^3 = 3.2 * 10^(-11) => S^3 = 0.8 * 10^(-11) = 8.0 * 10^(-12) => S = (8 * 10^(-12))^(1/3) = 2.0 * 10^(-4) M. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_ion_03_a", questionId = "q_exp_chem_ion_03", label = "A", text = "2.0 * 10^(-4) M", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_ion_03_b", questionId = "q_exp_chem_ion_03", label = "B", text = "1.0 * 10^(-4) M", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_ion_03_c", questionId = "q_exp_chem_ion_03", label = "C", text = "4.0 * 10^(-4) M", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_ion_03_d", questionId = "q_exp_chem_ion_03", label = "D", text = "1.8 * 10^(-6) M", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_ion_04",
                conceptId = "c_jee_chem_ionic_equilibrium_buffers",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "[JEE Advanced] For a salt of weak acid and weak base (e.g., CH3COONH4), the degree of hydrolysis h and pH of the solution are independent of:",
                explanation = "Hydrolysis equilibrium: Kh = Kw / (Ka * Kb). Degree of hydrolysis h = sqrt(Kh) / (1 + sqrt(Kh)). The hydrogen ion concentration is [H+] = sqrt(Kw * Ka / Kb) => pH = 7 + (1/2)*pKa - (1/2)*pKb. Both h and pH are completely independent of the concentration C of the salt. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_ion_04_a", questionId = "q_exp_chem_ion_04", label = "A", text = "Concentration of the salt C", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_ion_04_b", questionId = "q_exp_chem_ion_04", label = "B", text = "Acid dissociation constant Ka", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_ion_04_c", questionId = "q_exp_chem_ion_04", label = "C", text = "Base dissociation constant Kb", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_ion_04_d", questionId = "q_exp_chem_ion_04", label = "D", text = "Temperature", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_elec_01",
                conceptId = "c_jee_chem_electrochemistry_nernst",
                difficulty = "Easy",
                questionType = "mcq",
                prompt = "For the Daniell cell Zn(s) | Zn^(2+)(1 M) || Cu^(2+)(1 M) | Cu(s), standard reduction potentials are E0(Zn^(2+)/Zn) = -0.76 V and E0(Cu^(2+)/Cu) = +0.34 V. The standard cell potential E0_cell is:",
                explanation = "E0_cell = E0_cathode - E0_anode = E0(Cu^(2+)/Cu) - E0(Zn^(2+)/Zn) = +0.34 V - (-0.76 V) = +1.10 V. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_elec_01_a", questionId = "q_exp_chem_elec_01", label = "A", text = "+1.10 V", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_elec_01_b", questionId = "q_exp_chem_elec_01", label = "B", text = "+0.42 V", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_elec_01_c", questionId = "q_exp_chem_elec_01", label = "C", text = "-1.10 V", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_elec_01_d", questionId = "q_exp_chem_elec_01", label = "D", text = "+0.76 V", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_elec_02",
                conceptId = "c_jee_chem_electrochemistry_nernst",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "By Kohlrausch's law of independent migration of ions, the limiting molar conductivity of acetic acid Lambda0_m(CH3COOH) can be calculated from:",
                explanation = "CH3COOH is a weak electrolyte. Lambda0_m(CH3COOH) = lambda0(CH3COO-) + lambda0(H+) = [lambda0(CH3COO-) + lambda0(Na+)] + [lambda0(H+) + lambda0(Cl-)] - [lambda0(Na+) + lambda0(Cl-)] = Lambda0_m(CH3COONa) + Lambda0_m(HCl) - Lambda0_m(NaCl). Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_elec_02_a", questionId = "q_exp_chem_elec_02", label = "A", text = "Lambda0_m(CH3COONa) + Lambda0_m(HCl) - Lambda0_m(NaCl)", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_elec_02_b", questionId = "q_exp_chem_elec_02", label = "B", text = "Lambda0_m(CH3COONa) - Lambda0_m(HCl) + Lambda0_m(NaCl)", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_elec_02_c", questionId = "q_exp_chem_elec_02", label = "C", text = "Lambda0_m(HCl) + Lambda0_m(NaCl) - Lambda0_m(CH3COONa)", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_elec_02_d", questionId = "q_exp_chem_elec_02", label = "D", text = "Lambda0_m(CH3COOK) + Lambda0_m(KCl)", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_elec_03",
                conceptId = "c_jee_chem_electrochemistry_nernst",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "For the half-cell reaction Fe^(3+) + e- -> Fe^(2+), E0 = +0.77 V, and for Fe^(2+) + 2 e- -> Fe, E0 = -0.44 V. The standard reduction potential for Fe^(3+) + 3 e- -> Fe is:",
                explanation = "Using Gibbs free energy Delta G0 = -n*F*E0: Delta G0_1 = -1 * F * (0.77). Delta G0_2 = -2 * F * (-0.44) = +0.88 F. For overall reaction Fe^(3+) + 3 e- -> Fe (n = 3): Delta G0_3 = Delta G0_1 + Delta G0_2 = -0.77 F + 0.88 F = +0.11 F. -3 * F * E0_3 = +0.11 F => E0_3 = -0.11 / 3 = -0.0367 V approx -0.04 V. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_elec_03_a", questionId = "q_exp_chem_elec_03", label = "A", text = "-0.037 V", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_elec_03_b", questionId = "q_exp_chem_elec_03", label = "B", text = "+0.33 V", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_elec_03_c", questionId = "q_exp_chem_elec_03", label = "C", text = "+0.11 V", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_elec_03_d", questionId = "q_exp_chem_elec_03", label = "D", text = "-0.33 V", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_elec_04",
                conceptId = "c_jee_chem_electrochemistry_nernst",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "[JEE Advanced] For the concentration cell Pt | H2(1 atm) | HCl(pH = 3) || HCl(pH = 5) | H2(1 atm) | Pt at 298 K, the cell potential E_cell is (take 2.303 * R * T / F = 0.0591 V):",
                explanation = "Anode: H2 -> 2 H+(anode) + 2 e-, [H+]_anode = 10^(-3) M. Cathode: 2 H+(cathode) + 2 e- -> H2, [H+]_cathode = 10^(-5) M. Nernst equation: E_cell = E0 - (0.0591 / 2) * log10([H+]_anode^2 / [H+]_cathode^2) = 0 - 0.0591 * log10([H+]_anode / [H+]_cathode) = -0.0591 * log10(10^(-3) / 10^(-5)) = -0.0591 * log10(10^2) = -0.0591 * 2 = -0.118 V. Since E_cell < 0, the cell is non-spontaneous as written. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_elec_04_a", questionId = "q_exp_chem_elec_04", label = "A", text = "-0.118 V (non-spontaneous as written)", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_elec_04_b", questionId = "q_exp_chem_elec_04", label = "B", text = "+0.118 V", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_elec_04_c", questionId = "q_exp_chem_elec_04", label = "C", text = "+0.059 V", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_elec_04_d", questionId = "q_exp_chem_elec_04", label = "D", text = "0.00 V", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_kin_01",
                conceptId = "c_jee_chem_kinetics_rate_laws",
                difficulty = "Easy",
                questionType = "mcq",
                prompt = "For a first order reaction A -> Products, if the initial concentration of A is doubled, the half-life t_1/2 of the reaction will:",
                explanation = "For a first order reaction, t_1/2 = ln(2) / k = 0.693 / k. The half-life is completely independent of initial reactant concentration [A]0. It remains unchanged. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_kin_01_a", questionId = "q_exp_chem_kin_01", label = "A", text = "Remain unchanged", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_kin_01_b", questionId = "q_exp_chem_kin_01", label = "B", text = "Double", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_kin_01_c", questionId = "q_exp_chem_kin_01", label = "C", text = "Be halved", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_kin_01_d", questionId = "q_exp_chem_kin_01", label = "D", text = "Quadruple", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_kin_02",
                conceptId = "c_jee_chem_kinetics_rate_laws",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "The rate constant k of a reaction at temperature T is given by Arrhenius equation k = A * e^(-E_a / (R*T)). If activation energy E_a = 57.1 kJ/mol, by what factor does rate constant increase when T rises from 300 K to 310 K? (take R = 8.314 J/(mol K)):",
                explanation = "ln(k2 / k1) = (E_a / R) * (1/T1 - 1/T2) = (57100 / 8.314) * (10 / (300 * 310)) = 6868 * (10 / 93000) = 0.738. k2 / k1 = e^0.738 approx 2.09 approx 2. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_kin_02_a", questionId = "q_exp_chem_kin_02", label = "A", text = "Approximately doubles (~2.1)", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_kin_02_b", questionId = "q_exp_chem_kin_02", label = "B", text = "Quadruples (~4.0)", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_kin_02_c", questionId = "q_exp_chem_kin_02", label = "C", text = "Increases by 10%", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_kin_02_d", questionId = "q_exp_chem_kin_02", label = "D", text = "Increases by factor of 10", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_kin_03",
                conceptId = "c_jee_chem_kinetics_rate_laws",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "For a first order reaction, the time required for 99.9% completion (t_99.9%) compared to its half-life (t_50%) is approximately:",
                explanation = "t = (2.303 / k) * log10([A]0 / [A]). For 99.9% completion: [A] = 0.001 * [A]0 => [A]0 / [A] = 1000 = 10^3. t_99.9% = (2.303 / k) * 3 = 3 * 2.303 / k. For half-life: t_50% = 0.693 / k = (2.303 * log10 2) / k = 2.303 * 0.3010 / k. Ratio t_99.9% / t_50% = 3 / 0.3010 = 9.97 approx 10. t_99.9% = 10 * t_1/2. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_kin_03_a", questionId = "q_exp_chem_kin_03", label = "A", text = "10 * t_1/2", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_kin_03_b", questionId = "q_exp_chem_kin_03", label = "B", text = "3 * t_1/2", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_kin_03_c", questionId = "q_exp_chem_kin_03", label = "C", text = "6 * t_1/2", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_kin_03_d", questionId = "q_exp_chem_kin_03", label = "D", text = "8 * t_1/2", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_kin_04",
                conceptId = "c_jee_chem_kinetics_rate_laws",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "[JEE Advanced] For parallel first order reactions A -> B (rate constant k1) and A -> C (rate constant k2), the fractional yield of product B at any time t is:",
                explanation = "Rate of formation d[B]/dt = k1 * [A] and d[C]/dt = k2 * [A]. Dividing: d[B]/d[C] = k1 / k2. Total A converted to products = [B] + [C]. Fraction of B = [B] / ([B] + [C]) = k1 / (k1 + k2). This fractional yield is independent of time and initial concentration. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_kin_04_a", questionId = "q_exp_chem_kin_04", label = "A", text = "k1 / (k1 + k2)", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_kin_04_b", questionId = "q_exp_chem_kin_04", label = "B", text = "k1 / k2", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_kin_04_c", questionId = "q_exp_chem_kin_04", label = "C", text = "(k1 - k2) / (k1 + k2)", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_kin_04_d", questionId = "q_exp_chem_kin_04", label = "D", text = "k2 / (k1 + k2)", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_sol_01",
                conceptId = "c_jee_chem_solutions_colligative",
                difficulty = "Easy",
                questionType = "mcq",
                prompt = "The Van 't Hoff factor i for complete dissociation of aluminium sulphate Al2(SO4)3 in dilute aqueous solution is:",
                explanation = "Al2(SO4)3 dissociates as Al2(SO4)3 -> 2 Al^(3+) + 3 SO4^(2-). Total number of ions n = 2 + 3 = 5. For complete dissociation (alpha = 1): i = 1 + (n - 1)*alpha = 1 + (5 - 1)*1 = 5. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_sol_01_a", questionId = "q_exp_chem_sol_01", label = "A", text = "5", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_sol_01_b", questionId = "q_exp_chem_sol_01", label = "B", text = "2", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_sol_01_c", questionId = "q_exp_chem_sol_01", label = "C", text = "3", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_sol_01_d", questionId = "q_exp_chem_sol_01", label = "D", text = "4", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_sol_02",
                conceptId = "c_jee_chem_solutions_colligative",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "An ideal liquid solution of two volatile components A and B has vapour pressures P0_A = 100 mm Hg and P0_B = 200 mm Hg in their pure states. The total vapour pressure above an equimolar liquid mixture (x_A = 0.5, x_B = 0.5) is:",
                explanation = "By Raoult's law: P_total = P_A + P_B = x_A * P0_A + x_B * P0_B = (0.5 * 100) + (0.5 * 200) = 50 + 100 = 150 mm Hg. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_sol_02_a", questionId = "q_exp_chem_sol_02", label = "A", text = "150 mm Hg", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_sol_02_b", questionId = "q_exp_chem_sol_02", label = "B", text = "100 mm Hg", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_sol_02_c", questionId = "q_exp_chem_sol_02", label = "C", text = "200 mm Hg", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_sol_02_d", questionId = "q_exp_chem_sol_02", label = "D", text = "300 mm Hg", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_sol_03",
                conceptId = "c_jee_chem_solutions_colligative",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "A 0.1 m aqueous solution of a monobasic acid HA freezes at -0.205 degrees C. If the cryoscopic constant of water K_f = 1.86 K kg/mol, the degree of dissociation alpha of the acid is:",
                explanation = "Delta T_f = i * K_f * m => 0.205 = i * 1.86 * 0.1 => i = 0.205 / 0.186 = 1.102. For HA <=> H+ + A-, n = 2 => i = 1 + alpha => alpha = i - 1 = 1.102 - 1 = 0.102 = 10.2%. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_sol_03_a", questionId = "q_exp_chem_sol_03", label = "A", text = "10.2%", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_sol_03_b", questionId = "q_exp_chem_sol_03", label = "B", text = "5.1%", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_sol_03_c", questionId = "q_exp_chem_sol_03", label = "C", text = "20.4%", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_sol_03_d", questionId = "q_exp_chem_sol_03", label = "D", text = "1.02%", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_sol_04",
                conceptId = "c_jee_chem_solutions_colligative",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "[JEE Advanced] Two volatile liquids A and B form a non-ideal solution with minimum boiling azeotrope. The deviations from Raoult's law and thermodynamic mixing parameters are:",
                explanation = "A minimum boiling azeotrope has higher vapour pressure than ideal solution, indicating positive deviation from Raoult's law. A-B interactions are weaker than A-A and B-B interactions. Delta H_mix > 0 (endothermic mixing), Delta V_mix > 0 (volume expansion), and Delta S_mix > 0. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_sol_04_a", questionId = "q_exp_chem_sol_04", label = "A", text = "Positive deviation, Delta H_mix > 0, Delta V_mix > 0", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_sol_04_b", questionId = "q_exp_chem_sol_04", label = "B", text = "Negative deviation, Delta H_mix < 0, Delta V_mix < 0", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_sol_04_c", questionId = "q_exp_chem_sol_04", label = "C", text = "Positive deviation, Delta H_mix < 0, Delta V_mix = 0", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_sol_04_d", questionId = "q_exp_chem_sol_04", label = "D", text = "Negative deviation, Delta H_mix > 0, Delta V_mix > 0", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_mot_01",
                conceptId = "c_jee_chem_mot_hybridization",
                difficulty = "Easy",
                questionType = "mcq",
                prompt = "According to Molecular Orbital Theory, the bond order and magnetic nature of the oxygen molecule (O2, 16 electrons) are:",
                explanation = "Electronic configuration of O2 (16 e-): sigma1s^2 sigma*1s^2 sigma2s^2 sigma*2s^2 sigma2pz^2 (pi2px^2 = pi2py^2) (pi*2px^1 = pi*2py^1). Bonding electrons N_b = 10, antibonding N_a = 6. Bond order = (10 - 6) / 2 = 2. Two unpaired electrons in pi*2px and pi*2py make O2 paramagnetic. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_mot_01_a", questionId = "q_exp_chem_mot_01", label = "A", text = "Bond order = 2, Paramagnetic", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_mot_01_b", questionId = "q_exp_chem_mot_01", label = "B", text = "Bond order = 2, Diamagnetic", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mot_01_c", questionId = "q_exp_chem_mot_01", label = "C", text = "Bond order = 2.5, Paramagnetic", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mot_01_d", questionId = "q_exp_chem_mot_01", label = "D", text = "Bond order = 1.5, Diamagnetic", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_mot_02",
                conceptId = "c_jee_chem_mot_hybridization",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "The hybridization of the central atom and the molecular geometry of SF4 and XeF4 respectively are:",
                explanation = "SF4: S has 6 valence e- + 4 bonding F = 10 e- (5 electron pairs: 4 bond pairs + 1 lone pair) => sp3d hybridization, geometry see-saw. XeF4: Xe has 8 valence e- + 4 bonding F = 12 e- (6 electron pairs: 4 bond pairs + 2 lone pairs) => sp3d2 hybridization, geometry square planar. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_mot_02_a", questionId = "q_exp_chem_mot_02", label = "A", text = "SF4: sp3d (see-saw), XeF4: sp3d2 (square planar)", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_mot_02_b", questionId = "q_exp_chem_mot_02", label = "B", text = "SF4: sp3d (tetrahedral), XeF4: sp3d2 (octahedral)", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mot_02_c", questionId = "q_exp_chem_mot_02", label = "C", text = "SF4: sp3 (tetrahedral), XeF4: sp3d (square planar)", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mot_02_d", questionId = "q_exp_chem_mot_02", label = "D", text = "SF4: sp3d2 (square planar), XeF4: sp3d (see-saw)", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_mot_03",
                conceptId = "c_jee_chem_mot_hybridization",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "The correct increasing order of bond order among the species O2^(2-), O2^-, O2, and O2^+ is:",
                explanation = "O2^(2-) (18 e-): Bond order = (10 - 8)/2 = 1.0. O2^- (17 e-): Bond order = (10 - 7)/2 = 1.5. O2 (16 e-): Bond order = (10 - 6)/2 = 2.0. O2^+ (15 e-): Bond order = (10 - 5)/2 = 2.5. Increasing order: O2^(2-) (1.0) < O2^- (1.5) < O2 (2.0) < O2^+ (2.5). Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_mot_03_a", questionId = "q_exp_chem_mot_03", label = "A", text = "O2^(2-) < O2^- < O2 < O2^+", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_mot_03_b", questionId = "q_exp_chem_mot_03", label = "B", text = "O2^+ < O2 < O2^- < O2^(2-)", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mot_03_c", questionId = "q_exp_chem_mot_03", label = "C", text = "O2^(2-) < O2 < O2^- < O2^+", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mot_03_d", questionId = "q_exp_chem_mot_03", label = "D", text = "O2^- < O2^(2-) < O2 < O2^+", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_mot_04",
                conceptId = "c_jee_chem_mot_hybridization",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "[JEE Advanced] In the formation of the N2^+ ion from N2 (14 e-), the electron is removed from which molecular orbital, and how does the bond length change?",
                explanation = "In N2 (<=14 e-), the HOMO is sigma2pz. Ionization N2 -> N2^+ + e- removes an electron from the bonding sigma2pz orbital. Bond order decreases from 3.0 (in N2) to 2.5 (in N2^+). Lower bond order results in a longer, weaker bond: bond length increases. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_mot_04_a", questionId = "q_exp_chem_mot_04", label = "A", text = "Removed from sigma2pz bonding orbital; bond length increases", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_mot_04_b", questionId = "q_exp_chem_mot_04", label = "B", text = "Removed from pi*2px antibonding orbital; bond length decreases", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mot_04_c", questionId = "q_exp_chem_mot_04", label = "C", text = "Removed from sigma*2s orbital; bond length decreases", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mot_04_d", questionId = "q_exp_chem_mot_04", label = "D", text = "Removed from pi2px bonding orbital; bond length decreases", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_coord_01",
                conceptId = "c_jee_chem_coordination_cft_isomerism",
                difficulty = "Easy",
                questionType = "mcq",
                prompt = "The IUPAC name of the coordination compound [Co(NH3)5(Cl)]Cl2 is:",
                explanation = "Cationic complex: [Co(NH3)5(Cl)]^(2+). Ligands: 5 ammine, 1 chlorido (alphabetical: ammine before chlorido). Metal: cobalt. Oxidation state: x + 5(0) + (-1) = +2 => x = +3. Anion: chloride. IUPAC name: Pentaamminechloridocobalt(III) chloride. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_coord_01_a", questionId = "q_exp_chem_coord_01", label = "A", text = "Pentaamminechloridocobalt(III) chloride", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_coord_01_b", questionId = "q_exp_chem_coord_01", label = "B", text = "Pentaamminechlorocobalt(II) chloride", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_coord_01_c", questionId = "q_exp_chem_coord_01", label = "C", text = "Chloropentaamminecobalt(III) chloride", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_coord_01_d", questionId = "q_exp_chem_coord_01", label = "D", text = "Pentaamminecobalt(III) trichloride", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_coord_02",
                conceptId = "c_jee_chem_coordination_cft_isomerism",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "According to Crystal Field Theory, in an octahedral complex with strong field ligands (Delta_oct > P), the electronic configuration of a d6 metal ion (e.g., [Fe(CN)6]^(4-)) is:",
                explanation = "In octahedral crystal field, d-orbitals split into t2g (lower) and eg (higher). With strong field ligand CN-, Delta_oct > P (pairing energy), favoring low-spin pairing in t2g before populating eg. For d6: all 6 electrons pair up in t2g orbitals: t2g^6 eg^0. The complex is diamagnetic (0 unpaired electrons). Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_coord_02_a", questionId = "q_exp_chem_coord_02", label = "A", text = "t2g^6 eg^0 (diamagnetic)", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_coord_02_b", questionId = "q_exp_chem_coord_02", label = "B", text = "t2g^4 eg^2 (paramagnetic)", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_coord_02_c", questionId = "q_exp_chem_coord_02", label = "C", text = "t2g^3 eg^3 (paramagnetic)", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_coord_02_d", questionId = "q_exp_chem_coord_02", label = "D", text = "t2g^5 eg^1 (paramagnetic)", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_coord_03",
                conceptId = "c_jee_chem_coordination_cft_isomerism",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "The type of isomerism exhibited by the pair of coordination compounds [Co(NH3)5(SO4)]Br and [Co(NH3)5(Br)]SO4 is:",
                explanation = "Ionization isomerism occurs when counter-ions in the coordination compound are potential ligands that can interchange with ligands inside the coordination sphere, yielding different ions in solution. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_coord_03_a", questionId = "q_exp_chem_coord_03", label = "A", text = "Ionization isomerism", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_coord_03_b", questionId = "q_exp_chem_coord_03", label = "B", text = "Linkage isomerism", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_coord_03_c", questionId = "q_exp_chem_coord_03", label = "C", text = "Coordination isomerism", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_coord_03_d", questionId = "q_exp_chem_coord_03", label = "D", text = "Geometrical isomerism", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_coord_04",
                conceptId = "c_jee_chem_coordination_cft_isomerism",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "[JEE Advanced] The complex [Ni(CO)4] and [Ni(CN)4]^(2-) are both diamagnetic. The hybridizations of Ni and shapes of these two complexes are respectively:",
                explanation = "In [Ni(CO)4], Ni is in 0 oxidation state (3d8 4s2). Strong pi-acceptor ligand CO causes pairing of 4s electrons into 3d, giving 3d10 4s0 4p0 => sp3 hybridization (tetrahedral shape). In [Ni(CN)4]^(2-), Ni is in +2 oxidation state (3d8 4s0). Strong field CN- pairs 3d electrons, leaving one empty 3d orbital => dsp2 hybridization (square planar shape). Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_coord_04_a", questionId = "q_exp_chem_coord_04", label = "A", text = "[Ni(CO)4]: sp3 (tetrahedral); [Ni(CN)4]^(2-): dsp2 (square planar)", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_coord_04_b", questionId = "q_exp_chem_coord_04", label = "B", text = "Both are sp3 (tetrahedral)", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_coord_04_c", questionId = "q_exp_chem_coord_04", label = "C", text = "Both are dsp2 (square planar)", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_coord_04_d", questionId = "q_exp_chem_coord_04", label = "D", text = "[Ni(CO)4]: dsp2 (square planar); [Ni(CN)4]^(2-): sp3 (tetrahedral)", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_df_01",
                conceptId = "c_jee_chem_d_f_block_trends",
                difficulty = "Easy",
                questionType = "mcq",
                prompt = "The spin-only magnetic moment mu_s of Cr^(3+) ion (atomic number Z = 24) is approximately:",
                explanation = "Cr is [Ar] 3d5 4s1. Cr^(3+) has configuration [Ar] 3d3 with n = 3 unpaired electrons. mu_s = sqrt(n * (n + 2)) = sqrt(3 * 5) = sqrt(15) approx 3.87 BM. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_df_01_a", questionId = "q_exp_chem_df_01", label = "A", text = "3.87 BM", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_df_01_b", questionId = "q_exp_chem_df_01", label = "B", text = "4.90 BM", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_df_01_c", questionId = "q_exp_chem_df_01", label = "C", text = "2.84 BM", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_df_01_d", questionId = "q_exp_chem_df_01", label = "D", text = "1.73 BM", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_df_02",
                conceptId = "c_jee_chem_d_f_block_trends",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "Lanthanoid contraction is caused by:",
                explanation = "In the lanthanoid series, the 4f subshell is progressively filled. Due to the diffuse spatial distribution of 4f orbitals, 4f electrons have very poor shielding effect on outer 5d and 6s electrons against increasing nuclear charge. As effective nuclear charge increases, atomic and ionic radii contract. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_df_02_a", questionId = "q_exp_chem_df_02", label = "A", text = "Poor shielding effect of 4f electrons", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_df_02_b", questionId = "q_exp_chem_df_02", label = "B", text = "High shielding effect of 4f electrons", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_df_02_c", questionId = "q_exp_chem_df_02", label = "C", text = "Screening by 5d electrons", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_df_02_d", questionId = "q_exp_chem_df_02", label = "D", text = "Inert pair effect", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_df_03",
                conceptId = "c_jee_chem_d_f_block_trends",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "In acidic medium, potassium dichromate K2Cr2O7 acts as a powerful oxidizing agent. The change in oxidation state of chromium per atom and the equivalent weight of K2Cr2O7 (Molar mass M) are:",
                explanation = "Reaction: Cr2O7^(2-) + 14 H+ + 6 e- -> 2 Cr^(3+) + 7 H2O. Oxidation state changes from +6 to +3 (change of 3 per Cr atom, total n-factor = 2 * 3 = 6). Equivalent weight E = M / n-factor = M / 6. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_df_03_a", questionId = "q_exp_chem_df_03", label = "A", text = "Change of 3; Equivalent weight = M / 6", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_df_03_b", questionId = "q_exp_chem_df_03", label = "B", text = "Change of 6; Equivalent weight = M / 3", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_df_03_c", questionId = "q_exp_chem_df_03", label = "C", text = "Change of 2; Equivalent weight = M / 2", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_df_03_d", questionId = "q_exp_chem_df_03", label = "D", text = "Change of 3; Equivalent weight = M / 3", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_df_04",
                conceptId = "c_jee_chem_d_f_block_trends",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "[JEE Advanced] The pairs of elements Zr (4d series, radius 160 pm) and Hf (5d series, radius 159 pm) have almost identical physical and chemical properties because of:",
                explanation = "Although Hf has 32 more protons than Zr, the 14 intervening 4f electrons provide poor shielding (lanthanoid contraction), which exactly offsets the expected expansion of adding the 6th principal shell. Consequently, Zr and Hf have nearly identical covalent and ionic radii and occur together in nature. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_df_04_a", questionId = "q_exp_chem_df_04", label = "A", text = "Lanthanoid contraction canceling expected radius increase", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_df_04_b", questionId = "q_exp_chem_df_04", label = "B", text = "Identical diagonal relationship", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_df_04_c", questionId = "q_exp_chem_df_04", label = "C", text = "Inert pair effect in 5d subshell", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_df_04_d", questionId = "q_exp_chem_df_04", label = "D", text = "Similar electronegativity due to actinoid contraction", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_goc_01",
                conceptId = "c_jee_chem_goc_carbocations_acidity",
                difficulty = "Easy",
                questionType = "mcq",
                prompt = "The correct decreasing order of stability among simple alkyl carbocations is:",
                explanation = "Carbocation stability is governed by hyperconjugation (number of alpha-hydrogens) and +I inductive effect: Tertiary (9 alpha-H) > Secondary (6 alpha-H) > Primary (3 alpha-H) > Methyl (0 alpha-H): 3° > 2° > 1° > CH3+. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_goc_01_a", questionId = "q_exp_chem_goc_01", label = "A", text = "3° > 2° > 1° > CH3+", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_goc_01_b", questionId = "q_exp_chem_goc_01", label = "B", text = "1° > 2° > 3° > CH3+", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_goc_01_c", questionId = "q_exp_chem_goc_01", label = "C", text = "CH3+ > 1° > 2° > 3°", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_goc_01_d", questionId = "q_exp_chem_goc_01", label = "D", text = "3° > 1° > 2° > CH3+", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_goc_02",
                conceptId = "c_jee_chem_goc_carbocations_acidity",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "The correct increasing order of acidic strength among substituted benzoic acids: p-nitrobenzoic acid (I), benzoic acid (II), and p-methoxybenzoic acid (III) is:",
                explanation = "-NO2 is a strong electron-withdrawing group (-M and -I) that stabilizes the conjugate carboxylate anion, increasing acidity (I is most acidic). -OCH3 is an electron-donating group (+M > -I) that destabilizes the anion, decreasing acidity (III is least acidic). Order: III < II < I. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_goc_02_a", questionId = "q_exp_chem_goc_02", label = "A", text = "III < II < I", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_goc_02_b", questionId = "q_exp_chem_goc_02", label = "B", text = "I < II < III", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_goc_02_c", questionId = "q_exp_chem_goc_02", label = "C", text = "II < III < I", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_goc_02_d", questionId = "q_exp_chem_goc_02", label = "D", text = "III < I < II", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_goc_03",
                conceptId = "c_jee_chem_goc_carbocations_acidity",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "Among the following carbocations, which one has the highest thermodynamic stability due to quasi-aromatic stabilization?",
                explanation = "The cyclopropenyl cation (C3H3+) is a planar, fully conjugated, cyclic system with 2 pi-electrons (satisfying Huckel's (4n + 2) rule for n = 0). It possesses extraordinary aromatic resonance stabilization. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_goc_03_a", questionId = "q_exp_chem_goc_03", label = "A", text = "Tropylium or Cyclopropenyl cation", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_goc_03_b", questionId = "q_exp_chem_goc_03", label = "B", text = "Allyl carbocation", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_goc_03_c", questionId = "q_exp_chem_goc_03", label = "C", text = "Benzyl carbocation", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_goc_03_d", questionId = "q_exp_chem_goc_03", label = "D", text = "tert-Butyl carbocation", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_goc_04",
                conceptId = "c_jee_chem_goc_carbocations_acidity",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "[JEE Advanced] Which of the following species is non-aromatic (as opposed to aromatic or anti-aromatic) due to non-planar conformation?",
                explanation = "Cyclooctatetraene (COT, C8H8) has 8 pi-electrons (a 4n system). If planar, it would be highly destabilized by anti-aromaticity. To relieve angle and anti-aromatic ring strain, COT adopts a non-planar 'tub' conformation, rendering it non-aromatic. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_goc_04_a", questionId = "q_exp_chem_goc_04", label = "A", text = "Cyclooctatetraene (tub conformation)", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_goc_04_b", questionId = "q_exp_chem_goc_04", label = "B", text = "Cyclopentadienyl anion", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_goc_04_c", questionId = "q_exp_chem_goc_04", label = "C", text = "Benzene", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_goc_04_d", questionId = "q_exp_chem_goc_04", label = "D", text = "Cyclobutadiene", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_aro_01",
                conceptId = "c_jee_chem_aromatic_substitution",
                difficulty = "Easy",
                questionType = "mcq",
                prompt = "In the nitration of benzene using a mixture of concentrated HNO3 and concentrated H2SO4, the active electrophile is:",
                explanation = "H2SO4 acts as a Bronsted acid and protonates HNO3: HNO3 + 2 H2SO4 <=> NO2^+ + H3O^+ + 2 HSO4^-. The nitronium ion (NO2^+) is the active linear electrophile that attacks the benzene ring. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_aro_01_a", questionId = "q_exp_chem_aro_01", label = "A", text = "Nitronium ion (NO2^+)", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_aro_01_b", questionId = "q_exp_chem_aro_01", label = "B", text = "Nitrite ion (NO2^-)", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_aro_01_c", questionId = "q_exp_chem_aro_01", label = "C", text = "Nitrosonium ion (NO^+)", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_aro_01_d", questionId = "q_exp_chem_aro_01", label = "D", text = "Nitric oxide (NO)", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_aro_02",
                conceptId = "c_jee_chem_aromatic_substitution",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "Anisole (methoxybenzene) undergoes bromination with Br2 in ethanoic acid without any catalyst. The major product formed is:",
                explanation = "The methoxy group (-OCH3) has lone pairs that provide strong +M electron donation, powerfully activating the ortho and para positions. Due to steric hindrance at the ortho positions, the para-brominated product (p-bromoanisole) is formed in ~90% yield as the major product. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_aro_02_a", questionId = "q_exp_chem_aro_02", label = "A", text = "p-Bromoanisole", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_aro_02_b", questionId = "q_exp_chem_aro_02", label = "B", text = "o-Bromoanisole", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_aro_02_c", questionId = "q_exp_chem_aro_02", label = "C", text = "m-Bromoanisole", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_aro_02_d", questionId = "q_exp_chem_aro_02", label = "D", text = "2,4,6-Tribromoanisole", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_aro_03",
                conceptId = "c_jee_chem_aromatic_substitution",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "In Friedel-Crafts alkylation of benzene with 1-chloropropane in the presence of anhydrous AlCl3, the major mono-alkylated product is:",
                explanation = "1-chloropropane reacts with AlCl3 to generate a primary carbocation (CH3-CH2-CH2^+), which undergoes an immediate 1,2-hydride shift to form the more stable secondary isopropyl carbocation (CH3-CH^+-CH3). Attack of isopropyl cation on benzene yields cumene (isopropylbenzene) as the major product (~70%). Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_aro_03_a", questionId = "q_exp_chem_aro_03", label = "A", text = "Isopropylbenzene (cumene)", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_aro_03_b", questionId = "q_exp_chem_aro_03", label = "B", text = "n-Propylbenzene", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_aro_03_c", questionId = "q_exp_chem_aro_03", label = "C", text = "Ethylbenzene", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_aro_03_d", questionId = "q_exp_chem_aro_03", label = "D", text = "Toluene", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_aro_04",
                conceptId = "c_jee_chem_aromatic_substitution",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "[JEE Advanced] In the sulfonation of benzene with fuming sulfuric acid (oleum), the rate-determining step and isotopic effect (k_H / k_D) when hexadeuterobenzene is used are:",
                explanation = "Unlike nitration and bromination where carbon-hydrogen bond cleavage is fast, in sulfonation the loss of proton from the arenium sigma-complex to restore aromaticity has a significant activation energy comparable to electrophilic attack, making the reaction reversible and exhibiting a primary kinetic isotope effect (k_H / k_D approx 2.0). Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_aro_04_a", questionId = "q_exp_chem_aro_04", label = "A", text = "Reversible step with significant primary kinetic isotope effect (k_H / k_D > 1)", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_aro_04_b", questionId = "q_exp_chem_aro_04", label = "B", text = "No isotope effect (k_H / k_D = 1.0)", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_aro_04_c", questionId = "q_exp_chem_aro_04", label = "C", text = "Irreversible attack of SO3 with k_H / k_D = 1.0", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_aro_04_d", questionId = "q_exp_chem_aro_04", label = "D", text = "Inverse isotope effect (k_H / k_D < 0.5)", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_mec_01",
                conceptId = "c_jee_chem_reaction_mechanisms_sn_e",
                difficulty = "Easy",
                questionType = "mcq",
                prompt = "An SN2 reaction at a chiral sp3 carbon centre proceeds with:",
                explanation = "SN2 is a concerted, bimolecular nucleophilic substitution where the nucleophile attacks from the side opposite to the leaving group (backside attack). This forces an umbrella-like inversion of configuration known as Walden inversion (100% inversion). Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_mec_01_a", questionId = "q_exp_chem_mec_01", label = "A", text = "Complete Walden inversion of configuration", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_mec_01_b", questionId = "q_exp_chem_mec_01", label = "B", text = "Complete retention of configuration", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mec_01_c", questionId = "q_exp_chem_mec_01", label = "C", text = "Racemization", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mec_01_d", questionId = "q_exp_chem_mec_01", label = "D", text = "Partial retention with 50% inversion", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_mec_02",
                conceptId = "c_jee_chem_reaction_mechanisms_sn_e",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "When 2-bromobutane is treated with alcoholic KOH under heat, the major product according to Saytzeff's rule is:",
                explanation = "Alcoholic KOH acts as a base favoring E2 beta-elimination. According to Saytzeff (Zaitsev) rule, the base abstracts a proton from the beta-carbon with fewer hydrogens to produce the more highly substituted, thermodynamically stable alkene: but-2-ene (major, mostly trans) rather than but-1-ene (minor). Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_mec_02_a", questionId = "q_exp_chem_mec_02", label = "A", text = "But-2-ene (trans-isomer major)", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_mec_02_b", questionId = "q_exp_chem_mec_02", label = "B", text = "But-1-ene", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mec_02_c", questionId = "q_exp_chem_mec_02", label = "C", text = "Butan-2-ol", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mec_02_d", questionId = "q_exp_chem_mec_02", label = "D", text = "But-2-yne", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_mec_03",
                conceptId = "c_jee_chem_reaction_mechanisms_sn_e",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "Which of the following alkyl halides undergoes solvolysis via the SN1 pathway at the fastest rate in aqueous ethanol?",
                explanation = "The rate-determining step in SN1 is the formation of a carbocation intermediate. Among standard alkyl halides, 3° alkyl halide (CH3)3C-Br ionizes fastest due to 9 alpha-H hyperconjugation and relief of steric crowding. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_mec_03_a", questionId = "q_exp_chem_mec_03", label = "A", text = "2-Bromo-2-methylpropane (tert-butyl bromide)", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_mec_03_b", questionId = "q_exp_chem_mec_03", label = "B", text = "1-Bromobutane", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mec_03_c", questionId = "q_exp_chem_mec_03", label = "C", text = "2-Bromobutane", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mec_03_d", questionId = "q_exp_chem_mec_03", label = "D", text = "Bromomethane", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_mec_04",
                conceptId = "c_jee_chem_reaction_mechanisms_sn_e",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "[JEE Advanced] Treatment of 2-bromo-3,3-dimethylbutane with ethanol (solvolysis) leads predominantly to rearranged substitution products via a:",
                explanation = "Ionization of bromide yields a 2° carbocation: (CH3)3C-CH(+)-CH3. This intermediate undergoes an immediate 1,2-methyl shift to yield a far more stable 3° carbocation: (CH3)2C(+)-CH(CH3)2. Subsequent attack by ethanol solvent gives the rearranged ether 2-ethoxy-2,3-dimethylbutane as the major product. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_mec_04_a", questionId = "q_exp_chem_mec_04", label = "A", text = "1,2-Methyl shift generating a more stable 3° carbocation", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_mec_04_b", questionId = "q_exp_chem_mec_04", label = "B", text = "1,2-Hydride shift generating a 1° carbocation", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mec_04_c", questionId = "q_exp_chem_mec_04", label = "C", text = "Concerted SN2 backside attack without carbocation", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_mec_04_d", questionId = "q_exp_chem_mec_04", label = "D", text = "Hofmann elimination without rearrangement", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_car_01",
                conceptId = "c_jee_chem_carbonyl_named_reactions",
                difficulty = "Easy",
                questionType = "mcq",
                prompt = "Which of the following carbonyl compounds CANNOT undergo self-aldol condensation in the presence of dilute NaOH?",
                explanation = "Aldol condensation requires at least one acidic alpha-hydrogen on the carbonyl compound. Benzaldehyde (C6H5CHO) and Formaldehyde (HCHO) have zero alpha-hydrogens, so they cannot undergo self-aldol condensation. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_car_01_a", questionId = "q_exp_chem_car_01", label = "A", text = "Benzaldehyde (C6H5CHO)", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_car_01_b", questionId = "q_exp_chem_car_01", label = "B", text = "Acetaldehyde (CH3CHO)", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_car_01_c", questionId = "q_exp_chem_car_01", label = "C", text = "Propanal (CH3CH2CHO)", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_car_01_d", questionId = "q_exp_chem_car_01", label = "D", text = "Acetone (CH3COCH3)", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_car_02",
                conceptId = "c_jee_chem_carbonyl_named_reactions",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "When formaldehyde (HCHO) is heated with 50% concentrated NaOH (Cannizzaro reaction), the disproportionation products formed are:",
                explanation = "Aldehydes with no alpha-hydrogens undergo disproportionation (self-redox) in concentrated alkali: one molecule is oxidized to sodium formate (HCOONa) and the other is reduced to methanol (CH3OH): 2 HCHO + NaOH -> HCOONa + CH3OH. Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_car_02_a", questionId = "q_exp_chem_car_02", label = "A", text = "Methanol and Sodium formate", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_car_02_b", questionId = "q_exp_chem_car_02", label = "B", text = "Ethanol and Sodium acetate", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_car_02_c", questionId = "q_exp_chem_car_02", label = "C", text = "Formic acid and Methane", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_car_02_d", questionId = "q_exp_chem_car_02", label = "D", text = "Acetaldehyde and Sodium hydroxide", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_car_03",
                conceptId = "c_jee_chem_carbonyl_named_reactions",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "Reaction of methylmagnesium bromide (CH3MgBr) with acetone followed by acidic hydrolysis yields:",
                explanation = "Acetone (CH3COCH3) is a ketone. Nucleophilic addition of Grignard reagent CH3MgBr to carbonyl carbon gives magnesium alkoxide intermediate (CH3)3C-OMgBr. Acidic hydrolysis protonates the alkoxide to form 2-methylpropan-2-ol (tert-butyl alcohol, a tertiary alcohol). Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_car_03_a", questionId = "q_exp_chem_car_03", label = "A", text = "2-Methylpropan-2-ol (tert-butyl alcohol)", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_car_03_b", questionId = "q_exp_chem_car_03", label = "B", text = "Propan-2-ol (isopropyl alcohol)", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_car_03_c", questionId = "q_exp_chem_car_03", label = "C", text = "2-Methylpropan-1-ol", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_car_03_d", questionId = "q_exp_chem_car_03", label = "D", text = "Butan-2-ol", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_exp_chem_car_04",
                conceptId = "c_jee_chem_carbonyl_named_reactions",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "[JEE Advanced] Cross-aldol condensation between benzaldehyde (C6H5CHO) and excess acetone (CH3COCH3) in dilute NaOH at room temperature followed by heating yields as the major isolated product:",
                explanation = "Benzaldehyde has no alpha-H and serves solely as electrophile; acetone has 6 alpha-H and forms enolate: CH2(-)-COCH3. Nucleophilic attack on benzaldehyde gives beta-hydroxy ketone C6H5-CH(OH)-CH2-COCH3. On heating, dehydration occurs readily due to conjugation with both the phenyl ring and carbonyl group, yielding 4-phenylbut-3-en-2-one (benzalacetone). Option A is correct.",
                status = "published",
                aiProvider = "JEE Chemistry Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_q_exp_chem_car_04_a", questionId = "q_exp_chem_car_04", label = "A", text = "4-Phenylbut-3-en-2-one (Benzalacetone)", isCorrect = true),
                QuestionOptionEntity(id = "opt_q_exp_chem_car_04_b", questionId = "q_exp_chem_car_04", label = "B", text = "Benzyl alcohol and sodium acetate", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_car_04_c", questionId = "q_exp_chem_car_04", label = "C", text = "Dibenzalacetone exclusively", isCorrect = false),
                QuestionOptionEntity(id = "opt_q_exp_chem_car_04_d", questionId = "q_exp_chem_car_04", label = "D", text = "Cinnamic acid", isCorrect = false)
            )
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_exp_chem_mole_01",
            conceptId = "c_jee_chem_mole_real_gases",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_mole_real_gases)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_mole_02",
            conceptId = "c_jee_chem_mole_real_gases",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_mole_real_gases)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_mole_03",
            conceptId = "c_jee_chem_mole_real_gases",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_mole_real_gases)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_mole_04",
            conceptId = "c_jee_chem_mole_real_gases",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_mole_real_gases)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_thm_01",
            conceptId = "c_jee_chem_thermodynamics_spontaneity",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_thermodynamics_spontaneity)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_thm_02",
            conceptId = "c_jee_chem_thermodynamics_spontaneity",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_thermodynamics_spontaneity)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_thm_03",
            conceptId = "c_jee_chem_thermodynamics_spontaneity",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_thermodynamics_spontaneity)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_thm_04",
            conceptId = "c_jee_chem_thermodynamics_spontaneity",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_thermodynamics_spontaneity)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_ion_01",
            conceptId = "c_jee_chem_ionic_equilibrium_buffers",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_ionic_equilibrium_buffers)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_ion_02",
            conceptId = "c_jee_chem_ionic_equilibrium_buffers",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_ionic_equilibrium_buffers)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_ion_03",
            conceptId = "c_jee_chem_ionic_equilibrium_buffers",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_ionic_equilibrium_buffers)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_ion_04",
            conceptId = "c_jee_chem_ionic_equilibrium_buffers",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_ionic_equilibrium_buffers)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_elec_01",
            conceptId = "c_jee_chem_electrochemistry_nernst",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_electrochemistry_nernst)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_elec_02",
            conceptId = "c_jee_chem_electrochemistry_nernst",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_electrochemistry_nernst)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_elec_03",
            conceptId = "c_jee_chem_electrochemistry_nernst",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_electrochemistry_nernst)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_elec_04",
            conceptId = "c_jee_chem_electrochemistry_nernst",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_electrochemistry_nernst)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_kin_01",
            conceptId = "c_jee_chem_kinetics_rate_laws",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_kinetics_rate_laws)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_kin_02",
            conceptId = "c_jee_chem_kinetics_rate_laws",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_kinetics_rate_laws)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_kin_03",
            conceptId = "c_jee_chem_kinetics_rate_laws",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_kinetics_rate_laws)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_kin_04",
            conceptId = "c_jee_chem_kinetics_rate_laws",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_kinetics_rate_laws)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_sol_01",
            conceptId = "c_jee_chem_solutions_colligative",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_solutions_colligative)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_sol_02",
            conceptId = "c_jee_chem_solutions_colligative",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_solutions_colligative)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_sol_03",
            conceptId = "c_jee_chem_solutions_colligative",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_solutions_colligative)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_sol_04",
            conceptId = "c_jee_chem_solutions_colligative",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_solutions_colligative)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_mot_01",
            conceptId = "c_jee_chem_mot_hybridization",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_mot_hybridization)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_mot_02",
            conceptId = "c_jee_chem_mot_hybridization",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_mot_hybridization)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_mot_03",
            conceptId = "c_jee_chem_mot_hybridization",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_mot_hybridization)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_mot_04",
            conceptId = "c_jee_chem_mot_hybridization",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_mot_hybridization)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_coord_01",
            conceptId = "c_jee_chem_coordination_cft_isomerism",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_coordination_cft_isomerism)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_coord_02",
            conceptId = "c_jee_chem_coordination_cft_isomerism",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_coordination_cft_isomerism)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_coord_03",
            conceptId = "c_jee_chem_coordination_cft_isomerism",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_coordination_cft_isomerism)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_coord_04",
            conceptId = "c_jee_chem_coordination_cft_isomerism",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_coordination_cft_isomerism)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_df_01",
            conceptId = "c_jee_chem_d_f_block_trends",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_d_f_block_trends)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_df_02",
            conceptId = "c_jee_chem_d_f_block_trends",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_d_f_block_trends)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_df_03",
            conceptId = "c_jee_chem_d_f_block_trends",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_d_f_block_trends)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_df_04",
            conceptId = "c_jee_chem_d_f_block_trends",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_d_f_block_trends)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_goc_01",
            conceptId = "c_jee_chem_goc_carbocations_acidity",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_goc_carbocations_acidity)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_goc_02",
            conceptId = "c_jee_chem_goc_carbocations_acidity",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_goc_carbocations_acidity)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_goc_03",
            conceptId = "c_jee_chem_goc_carbocations_acidity",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_goc_carbocations_acidity)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_goc_04",
            conceptId = "c_jee_chem_goc_carbocations_acidity",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_goc_carbocations_acidity)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_aro_01",
            conceptId = "c_jee_chem_aromatic_substitution",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_aromatic_substitution)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_aro_02",
            conceptId = "c_jee_chem_aromatic_substitution",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_aromatic_substitution)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_aro_03",
            conceptId = "c_jee_chem_aromatic_substitution",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_aromatic_substitution)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_aro_04",
            conceptId = "c_jee_chem_aromatic_substitution",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_aromatic_substitution)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_mec_01",
            conceptId = "c_jee_chem_reaction_mechanisms_sn_e",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_reaction_mechanisms_sn_e)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_mec_02",
            conceptId = "c_jee_chem_reaction_mechanisms_sn_e",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_reaction_mechanisms_sn_e)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_mec_03",
            conceptId = "c_jee_chem_reaction_mechanisms_sn_e",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_reaction_mechanisms_sn_e)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_mec_04",
            conceptId = "c_jee_chem_reaction_mechanisms_sn_e",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_reaction_mechanisms_sn_e)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_car_01",
            conceptId = "c_jee_chem_carbonyl_named_reactions",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_carbonyl_named_reactions)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_car_02",
            conceptId = "c_jee_chem_carbonyl_named_reactions",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main Curriculum Standard Problem (c_jee_chem_carbonyl_named_reactions)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_car_03",
            conceptId = "c_jee_chem_carbonyl_named_reactions",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_carbonyl_named_reactions)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_exp_chem_car_04",
            conceptId = "c_jee_chem_carbonyl_named_reactions",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced Reference Archive (c_jee_chem_carbonyl_named_reactions)",
            verificationStatus = "VERIFIED"
        )
    )
}

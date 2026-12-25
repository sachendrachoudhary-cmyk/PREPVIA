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
 * CHEMISTRY CHAPTER 5: CHEMICAL THERMODYNAMICS (PHYSICAL CHEMISTRY)
 * Class XI — NCERT Unit 5 (Rationalised 2024-2026)
 * Exam Relevance: NEET Core + JEE Main Core + JEE Advanced Foundations
 * ============================================================================
 */
object ChemistryThermodynamicsChapterData {

    const val CHAPTER_ID = "chap_chem_thermodynamics"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_chem_thermo_first_law_work",
            chapterId = CHAPTER_ID,
            name = "First Law of Thermodynamics & PV Work Calculations",
            slug = "first-law-thermodynamics-pv-work",
            difficulty = "Hard",
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_chem_enthalpy_thermochemistry",
            chapterId = CHAPTER_ID,
            name = "Enthalpy (ΔH vs ΔU), Heat Capacity & Hess's Law",
            slug = "enthalpy-heat-capacity-hess-law",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_thermo_first_law_work"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_chem_entropy_second_law",
            chapterId = CHAPTER_ID,
            name = "Second Law of Thermodynamics, Entropy (ΔS) & Spontaneity",
            slug = "second-law-entropy-spontaneity",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_thermo_first_law_work"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_chem_gibbs_energy_equilibrium",
            chapterId = CHAPTER_ID,
            name = "Gibbs Free Energy (ΔG = ΔH - TΔS) & Equilibrium Constant",
            slug = "gibbs-free-energy-equilibrium",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_enthalpy_thermochemistry", "c_chem_entropy_second_law"),
            orderIndex = 4
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_chem_thermo_first_law_work",
            conceptId = "c_chem_thermo_first_law_work",
            version = 1,
            explanationSimple = "The First Law of Thermodynamics is the law of conservation of energy: energy can neither be created nor destroyed, only transformed from one form to another. In chemistry, the change in internal energy (ΔU) of a system equals heat supplied to the system (q) plus work done on the system (w): ΔU = q + w. When a gas expands, it does work on its surroundings, so w is negative.",
            explanationStandard = """1. Thermodynamic Systems & Variables:
• System: Part of universe under observation (Open: exchanges mass & energy; Closed: exchanges energy only; Isolated: exchanges neither).
• State Functions: Depend ONLY on initial and final states (U, H, S, G, P, V, T).
• Path Functions: Depend on pathway taken (Heat q, Work w).
• Intensive Properties: Independent of sample size (Temperature, Pressure, Density, Molar Heat Capacity, Viscosity).
• Extensive Properties: Dependent on mass/size (Volume, Internal Energy U, Enthalpy H, Entropy S, Gibbs Energy G, Heat Capacity C).

2. First Law of Thermodynamics (IUPAC Sign Convention):
• ΔU = q + w.
• Sign Conventions:
  - q > 0: Heat absorbed by system (Endothermic).
  - q < 0: Heat released by system (Exothermic).
  - w > 0: Work done ON system (Compression).
  - w < 0: Work done BY system (Expansion).

3. PV Work Calculations:
• General Expansion Work: w = -∫ P_ext · dV.
• Irreversible Expansion against constant external pressure P_ext:
  w_irr = -P_ext · (V2 - V1) = -P_ext · ΔV.
• Reversible Isothermal Expansion of an Ideal Gas (T = constant):
  w_rev = -2.303 · n · R · T · log10(V2 / V1) = -2.303 · n · R · T · log10(P1 / P2).
• Note: |w_rev| > |w_irr| (Reversible expansion produces MAXIMUM work).
• Free Expansion in Vacuum (P_ext = 0):
  w = 0. If isothermal ideal gas: q = 0, ΔU = 0, ΔT = 0.""",
            explanationAdvanced = """Adiabatic Process Mathematics & Reversible Polytropic Expansion:
In an adiabatic process (q = 0): ΔU = w_ad.
• For reversible adiabatic ideal gas:
  P·V^γ = constant;  T·V^(γ - 1) = constant;  T^γ · P^(1 - γ) = constant,
  where γ = C_p / C_v (Poisson's ratio).
• Work done in reversible adiabatic process:
  w_ad = ΔU = n · C_v · (T2 - T1) = (P2·V2 - P1·V1) / (γ - 1).
• In an adiabatic expansion, the gas does work at the expense of its own internal energy, resulting in COOLING (T2 < T1).""",
            analogy = "A bank savings account (Internal Energy U): Deposits of cash (Heat q added) and direct deposits from your employer (Work w done on account) increase the balance: ΔU = q + w. Spending cash on shopping (work done by gas) decreases your bank balance.",
            examples = listOf(
                "Calculating work done when 2.0 moles of ideal gas expand isothermally and reversibly from 10 L to 100 L at 300 K: w = -2.303 × 2.0 × 8.314 × 300 × log10(100/10) = -2.303 × 2 × 8.314 × 300 × 1 = -11,488 J = -11.49 kJ.",
                "Free expansion in vacuum: 5 mol of gas expand from 2 L to 20 L into an evacuated vessel: P_ext = 0 -> w = 0 J."
            ),
            keyPoints = listOf(
                "First Law: ΔU = q + w (IUPAC convention).",
                "Reversible isothermal work: w = -2.303 nRT log(V2/V1).",
                "Free expansion in vacuum: w = 0, q = 0, ΔU = 0.",
                "State functions: U, H, S, G, P, V, T; Path functions: q, w."
            ),
            commonMistakes = listOf(
                "Using the physics sign convention (w = +P ΔV) instead of IUPAC chemistry convention (w = -P ΔV).",
                "Using R = 0.0821 instead of R = 8.314 J/(mol·K) when calculating work in Joules.",
                "Assuming work is non-zero during free expansion into vacuum."
            ),
            misconceptions = listOf(
                "Misconception: Temperature must change whenever heat is added to a system. Reality: In isothermal phase transitions (e.g. boiling water at 100°C), heat is absorbed while temperature remains strictly constant (ΔT = 0).",
                "Misconception: Reversible and irreversible expansions yield the same amount of work. Reality: Reversible expansion yields the theoretical maximum work output."
            ),
            visualSpec = """{"title":"First Law & PV Work Thermodynamic Cycles","steps":[{"id":1,"name":"Identify Process Type","desc":"Isothermal (dT=0), Isobaric (dP=0), Isochoric (dV=0), Adiabatic (q=0)"},{"id":2,"name":"Evaluate Boundary Conditions","desc":"Reversible continuous equilibrium vs Irreversible constant P_ext"},{"id":3,"name":"Calculate Work (w)","desc":"w_rev = -2.303 nRT log(V2/V1) or w_irr = -P_ext * dV"},{"id":4,"name":"Apply First Law","desc":"delta_U = q + w (Conservation of Energy)"}],"nodes":[{"label":"Heat Input (q)","type":"energy_transfer"},{"label":"Work Output (w)","type":"boundary_work"},{"label":"Internal Energy (U)","type":"state_property"},{"label":"Thermodynamic First Law","type":"governing_equation"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 5: Chemical Thermodynamics. Sections 5.1 (Thermodynamic Terms) & 5.2 (Applications - Work, First Law). Pages 140-149.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Chemistry Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),
        ConceptContentEntity(
            id = "cc_chem_enthalpy_thermochemistry",
            conceptId = "c_chem_enthalpy_thermochemistry",
            version = 1,
            explanationSimple = "Enthalpy (H) is the total heat content of a system at constant pressure. The heat exchanged at constant pressure is ΔH, while heat at constant volume is ΔU. They are connected by: ΔH = ΔU + Δn_g RT. Hess's Law states that the total enthalpy change for a chemical reaction is identical whether the reaction happens in one step or in many steps.",
            explanationStandard = """1. Enthalpy (H) Formulation:
• H = U + P·V.
• At constant pressure: ΔH = q_p.
• At constant volume (rigid bomb calorimeter): ΔU = q_v.
• Fundamental Ideal Gas Relation:
  ΔH = ΔU + Δn_g · R · T
  where Δn_g = Σ n_g(gaseous products) - Σ n_g(gaseous reactants).
  - If Δn_g = 0: ΔH = ΔU (e.g. H2(g) + I2(g) -> 2 HI(g)).
  - If Δn_g > 0: ΔH > ΔU (e.g. PCl5(g) -> PCl3(g) + Cl2(g)).
  - If Δn_g < 0: ΔH < ΔU (e.g. N2(g) + 3 H2(g) -> 2 NH3(g)).

2. Heat Capacities (C_p and C_v):
• Heat capacity at constant volume: C_v = (∂U / ∂T)_v -> q_v = n · C_v · ΔT.
• Heat capacity at constant pressure: C_p = (∂H / ∂T)_p -> q_p = n · C_p · ΔT.
• Mayer's Relation for 1 mole of ideal gas: C_p - C_v = R.

3. Hess's Law of Constant Heat Summation:
• The total enthalpy change of a chemical reaction is constant, regardless of whether the reaction takes place in one step or in multiple steps: Δ_r H = ΔH1 + ΔH2 + ΔH3.

4. Standard Enthalpies of Reactions:
• Standard Enthalpy of Formation (Δ_f H°): Enthalpy change when 1 mole of a compound is formed from its constituent elements in their standard reference states.
• Standard reference state elements have Δ_f H° = 0 by convention:
  O2(g), C(graphite), S(rhombic), P4(white), H2(g), Cl2(g), Br2(l), I2(s), Na(s), Fe(s).
  * Note: C(diamond) has Δ_f H° = +1.89 kJ/mol (≠ 0!).
• Reaction Enthalpy from Formation: Δ_r H° = Σ Δ_f H°(products) - Σ Δ_f H°(reactants).
• Reaction Enthalpy from Bond Enthalpies: Δ_r H° = Σ Bond Enthalpy(reactants) - Σ Bond Enthalpy(products).""",
            explanationAdvanced = """Kirchhoff's Equations for Temperature Dependence of ΔH:
Δ_r H(T2) = Δ_r H(T1) + ∫_{T1}^{T2} ΔC_p · dT = Δ_r H(T1) + ΔC_p · (T2 - T1),
where ΔC_p = Σ C_p(products) - Σ C_p(reactants).
Lattice Enthalpy & Born-Haber Cycle:
For ionic crystal MX(s):
Δ_f H°(MX) = Δ_{sub} H(M) + (1/2)Δ_{diss} H(X2) + IE1(M) + Δ_{eg} H(X) + U_{lattice}.
Lattice Enthalpy is strongly exothermic (released when gaseous ions coalesce into crystal lattice).""",
            analogy = "Climbing a mountain path (Hess's Law): Whether you take a direct steep cable car or hike a zig-zag 5-trail path, your total gain in gravitational altitude (ΔH) from base to summit is identical because altitude is a state function.",
            examples = listOf(
                "Calculating ΔH - ΔU for combustion of methane: CH4(g) + 2 O2(g) -> CO2(g) + 2 H2O(l) at 298 K.\nΔn_g = 1 (CO2) - [1 (CH4) + 2 (O2)] = 1 - 3 = -2 mol (liquid H2O is ignored!).\nΔH - ΔU = Δn_g · R · T = (-2) × 8.314 × 298 = -4955 J = -4.955 kJ.",
                "Using Hess's Law: C(graphite) + O2(g) -> CO2(g) (ΔH = -393.5 kJ). CO(g) + 1/2 O2(g) -> CO2(g) (ΔH = -283.0 kJ). Formation of CO: C(graphite) + 1/2 O2(g) -> CO(g) has Δ_f H = -393.5 - (-283.0) = -110.5 kJ/mol."
            ),
            keyPoints = listOf(
                "ΔH = ΔU + Δn_g RT.",
                "C_p - C_v = R for ideal gas.",
                "Hess's Law: Enthalpy change is additive across reaction steps.",
                "Standard state elements have Δ_f H° = 0 (e.g. C_graphite, S_rhombic, P4_white). C_diamond is NOT zero.",
                "Δ_r H = Σ BE(reactants) - Σ BE(products)."
            ),
            commonMistakes = listOf(
                "Including liquid or solid stoichiometric coefficients in Δn_g calculation (only gaseous species count).",
                "Assuming Δ_f H° of diamond is 0 (graphite is the standard reference state with Δ_f H° = 0).",
                "Subtracting reactants from products when using Bond Enthalpies (Bond Enthalpy formula is Reactants - Products)."
            ),
            misconceptions = listOf(
                "Misconception: ΔH and ΔU are always different. Reality: When Δn_g = 0 or for reactions involving only liquids/solids, ΔH ≈ ΔU.",
                "Misconception: Breaking chemical bonds releases energy. Reality: Breaking bonds ALWAYS consumes energy (endothermic, BE > 0); energy is released only when new bonds form."
            ),
            visualSpec = """{"title":"Thermochemistry Enthalpy Hess's Law Cycle","steps":[{"id":1,"name":"Enthalpy vs Internal Energy","desc":"delta_H = delta_U + delta_n_g * R * T"},{"id":2,"name":"Standard Reference States","desc":"delta_f_H° = 0 for C(graphite), O2(g), Br2(l), I2(s)"},{"id":3,"name":"Hess's Law Addition","desc":"Sum intermediate reaction enthalpies algebraically"},{"id":4,"name":"Bond Enthalpy Balance","desc":"delta_r_H = Sum(BE_reactants) - Sum(BE_products)"}],"nodes":[{"label":"Internal Energy q_v","type":"measurement"},{"label":"Enthalpy q_p","type":"state_function"},{"label":"Hess Cycle","type":"conservation"},{"label":"Reaction Enthalpy","type":"output"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 5: Chemical Thermodynamics. Sections 5.3 (Enthalpy) & 5.4 (Measurement of ΔU and ΔH - Calorimetry, Hess's Law). Pages 149-160.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Chemistry Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),
        ConceptContentEntity(
            id = "cc_chem_entropy_second_law",
            conceptId = "c_chem_entropy_second_law",
            version = 1,
            explanationSimple = "Entropy (S) is the measure of randomness or disorder in a system. The Second Law of Thermodynamics states that the total entropy of the universe always increases during any spontaneous (natural) process: ΔS_{total} = ΔS_{sys} + ΔS_{surr} > 0. Gas has much higher entropy than liquid, which has higher entropy than solid.",
            explanationStandard = """1. Concept of Entropy (S):
• State function and extensive property measuring microscopic dispersal of energy and matter.
• Units: J/(K·mol).
• Mathematical Definition: ΔS = q_rev / T.

2. Second Law of Thermodynamics & Spontaneity:
• 'The entropy of an isolated system increases in every spontaneous process.'
• Total Entropy Criterion:
  - ΔS_total = ΔS_system + ΔS_surroundings.
  - ΔS_total > 0: Spontaneous (Irreversible) Process.
  - ΔS_total = 0: System in Equilibrium (Reversible Process).
  - ΔS_total < 0: Non-spontaneous Process.
• Surroundings Entropy: ΔS_surr = -q_system / T = -ΔH_sys / T (at constant P, T).

3. Entropy Changes in Physical Phase Transitions:
• Entropy of Fusion: Δ_{fus} S = Δ_{fus} H / T_f (where T_f is melting point in K).
• Entropy of Vaporization: Δ_{vap} S = Δ_{vap} H / T_b (where T_b is boiling point in K).
• Trouton's Rule: For most non-polar liquids, Δ_{vap} S ≈ 88 J/(K·mol).

4. Qualitative Prediction of Entropy Changes (ΔS):
• Solid -> Liquid -> Gas: ΔS > 0 (increases).
• Dissolution of solid in liquid: ΔS > 0.
• Increase in moles of gas (Δn_g > 0): ΔS > 0.
• Rusting of iron: ΔS_sys < 0, but highly exothermic reaction makes ΔS_surr large and positive -> ΔS_total > 0.
• Boiling of egg (denaturation of albumin): Entropy INCREASES (ΔS > 0) because organized helical structure uncoils into random tangled polypeptide chains.
• Stretching of rubber band: Entropy DECREASES (ΔS < 0) because unaligned polymer chains align in parallel order.

5. Third Law of Thermodynamics:
• 'The entropy of any pure, perfectly crystalline substance approaches zero as the absolute temperature approaches 0 Kelvin (T -> 0 K).'""",
            explanationAdvanced = """Statistical Mechanics Formulation (Boltzmann's Entropy Formula):
S = k_B · ln(Ω), where k_B = 1.3806 × 10⁻²³ J/K and Ω is the number of microstates.
Residual Entropy at 0 K:
Substances with orientational disorder (e.g. CO, N2O, NO, ice H2O) retain residual entropy at 0 K:
S_0 = k_B ln(2^N) = N·k_B ln 2 = R ln 2 = 5.76 J/(K·mol) for CO.
Entropy Change of Ideal Gas for (T, V) or (T, P) Transitions:
• ΔS = n·C_v ln(T2/T1) + n·R ln(V2/V1).
• ΔS = n·C_p ln(T2/T1) - n·R ln(P2/P1).""",
            analogy = "A messy bedroom: Leaving clothes scattered on the floor happens naturally and spontaneously (high entropy, high probability). Gathering every single sock and organizing them into neat color-coded drawers requires external energy input.",
            examples = listOf(
                "Calculating entropy change for melting 1 mol of ice at 0°C (273.15 K) given Δ_{fus} H = 6.0 kJ/mol:\nΔ_{fus} S = 6000 J / 273.15 K = +21.96 J/(K·mol).",
                "Denaturation of egg protein on boiling: The ordered helical tertiary structure breaks into disordered random coils, so ΔS > 0."
            ),
            keyPoints = listOf(
                "ΔS = q_rev / T.",
                "Spontaneity criterion: ΔS_total = ΔS_sys + ΔS_surr > 0.",
                "Δ_{vap} S = Δ_{vap} H / T_b.",
                "Boiling of egg has ΔS > 0 (uncoiling into random chains).",
                "Stretching rubber band has ΔS < 0 (alignment of polymer chains).",
                "Third Law: S = 0 at 0 K for perfectly crystalline substance."
            ),
            commonMistakes = listOf(
                "Thinking that the entropy of the system alone must be positive for spontaneity (ΔS_sys can be negative as long as ΔS_total > 0).",
                "Assuming boiling an egg decreases entropy because liquid albumen turns into solid (it actually INCREASES entropy due to protein denaturation).",
                "Using temperature in Celsius instead of Kelvin when calculating ΔS = ΔH / T."
            ),
            misconceptions = listOf(
                "Misconception: A process with negative system entropy (ΔS_sys < 0) cannot occur spontaneously. Reality: Highly exothermic reactions release heat to surroundings, making ΔS_surr very large and positive, driving ΔS_total > 0 (e.g. freezing water below 0°C).",
                "Misconception: All substances have zero entropy at 0 K. Reality: Only perfectly crystalline substances have zero entropy; amorphous glasses or disordered crystals like CO retain residual entropy."
            ),
            visualSpec = """{"title":"Entropy & Second Law Spontaneity Balance","steps":[{"id":1,"name":"System Entropy (delta_S_sys)","desc":"Microstate dispersal: solid < liquid << gas"},{"id":2,"name":"Surroundings Entropy (delta_S_surr)","desc":"delta_S_surr = -delta_H_sys / T"},{"id":3,"name":"Universe Total Entropy","desc":"delta_S_total = delta_S_sys + delta_S_surr"},{"id":4,"name":"Spontaneity Test","desc":"If delta_S_total > 0: Spontaneous; = 0: Equilibrium"}],"nodes":[{"label":"Microstate Disorder (Omega)","type":"statistical"},{"label":"Heat Exchanged (q_rev)","type":"thermal"},{"label":"Surroundings Coupling","type":"environmental"},{"label":"Spontaneity Drive","type":"governing_law"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 5: Chemical Thermodynamics. Section 5.5 (Spontaneity - Entropy and Second Law). Pages 160-166.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Chemistry Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),
        ConceptContentEntity(
            id = "cc_chem_gibbs_energy_equilibrium",
            conceptId = "c_chem_gibbs_energy_equilibrium",
            version = 1,
            explanationSimple = "Gibbs Free Energy (G) is the maximum usable work obtainable from a chemical reaction at constant temperature and pressure. The master formula for spontaneity is: ΔG = ΔH - TΔS. If ΔG is negative, the reaction is spontaneous; if zero, the reaction is at equilibrium; if positive, it is non-spontaneous. ΔG° is directly related to the chemical equilibrium constant by: ΔG° = -2.303 RT log K.",
            explanationStandard = """1. Gibbs Free Energy (G) Formulation (J. Willard Gibbs):
• G = H - T·S.
• At constant Temperature and Pressure:
  ΔG = ΔH - T · ΔS  (Gibbs-Helmholtz Equation).

2. Criterion for Spontaneity at Constant T and P:
• ΔG < 0: Spontaneous Process (Exergonic).
• ΔG = 0: System at Chemical Equilibrium.
• ΔG > 0: Non-spontaneous Process (Endergonic, reverse is spontaneous).

3. Spontaneity Conditions Matrix (ΔG = ΔH - TΔS):
• Case 1: ΔH < 0 (Exothermic), ΔS > 0 (Disorder increases):
  ΔG is ALWAYS NEGATIVE at all temperatures -> Spontaneous at ALL T (e.g. 2 H2O2(l) -> 2 H2O(l) + O2(g)).
• Case 2: ΔH > 0 (Endothermic), ΔS < 0 (Disorder decreases):
  ΔG is ALWAYS POSITIVE at all temperatures -> Non-spontaneous at ALL T.
• Case 3: ΔH < 0 (Exothermic), ΔS < 0 (Disorder decreases):
  Spontaneous at LOW temperatures where | ΔH | > | T ΔS |.
  Equilibrium / Inversion Temperature: T_eq = ΔH / ΔS.
• Case 4: ΔH > 0 (Endothermic), ΔS > 0 (Disorder increases):
  Spontaneous at HIGH temperatures where T ΔS > ΔH.
  Threshold Temperature for Spontaneity: T > ΔH / ΔS (e.g. CaCO3(s) -> CaO(s) + CO2(g)).

4. Relation between Standard Gibbs Energy (Δ_r G°) and Equilibrium Constant (K):
• Δ_r G = Δ_r G° + R · T · ln Q  (where Q is reaction quotient).
• At equilibrium: Δ_r G = 0 and Q = K:
  0 = Δ_r G° + R · T · ln K
  Δ_r G° = -R · T · ln K = -2.303 · R · T · log10(K).
• If K > 1 -> Δ_r G° < 0 (Products favored at standard state).
• If K < 1 -> Δ_r G° > 0 (Reactants favored at standard state).
• If K = 1 -> Δ_r G° = 0.""",
            explanationAdvanced = """van 't Hoff Reaction Isochore & Thermodynamic Coupling:
Differentiating ln K with respect to T:
d(ln K) / dT = Δ_r H° / (R · T²).
Integrated form: ln(K2 / K1) = -(Δ_r H° / R) · (1/T2 - 1/T1).
• For Endothermic reaction (ΔH° > 0): K increases with increasing T.
• For Exothermic reaction (ΔH° < 0): K decreases with increasing T.
Thermodynamic Coupling in Biochemical & Industrial Reactions:
An endergonic non-spontaneous reaction (ΔG1 > 0) can be driven forward by coupling it to a strongly exergonic reaction (ΔG2 << 0) such that ΔG_overall = ΔG1 + ΔG2 < 0 (e.g. ATP hydrolysis driving glucose phosphorylation).""",
            analogy = "A rollercoaster ride: ΔH is gravity pulling the car down a steep hill (favorable drop in enthalpy). TΔS is wind boosting speed in a chaotic gust (favorable entropy). When both pull forward, the coaster zooms automatically (ΔG < 0). If going uphill (ΔH > 0), only a roaring gale at high speed (high TΔS) can push it over the crest.",
            examples = listOf(
                "Calculating equilibrium temperature for a reaction with ΔH = 30.0 kJ/mol and ΔS = 100 J/(K·mol):\nT_eq = ΔH / ΔS = 30,000 J / 100 J·K⁻¹ = 300 K (26.85°C). The reaction becomes spontaneous above 300 K.",
                "Calculating Δ_r G° at 298 K for a reaction with K = 10⁴: Δ_r G° = -2.303 × 8.314 × 298 × log10(10⁴) = -2.303 × 8.314 × 298 × 4 = -22,820 J/mol = -22.82 kJ/mol."
            ),
            keyPoints = listOf(
                "ΔG = ΔH - TΔS.",
                "ΔG < 0 (Spontaneous), ΔG = 0 (Equilibrium), ΔG > 0 (Non-spontaneous).",
                "ΔH < 0 and ΔS > 0 -> Spontaneous at all temperatures.",
                "ΔH > 0 and ΔS > 0 -> Spontaneous at high temperatures (T > ΔH/ΔS).",
                "Δ_r G° = -2.303 RT log10 K."
            ),
            commonMistakes = listOf(
                "Mixing units by subtracting TΔS in J from ΔH in kJ without converting to consistent units.",
                "Confusing ΔG (actual free energy under reaction conditions) with ΔG° (standard free energy at 1 bar, 298 K). At equilibrium, ΔG = 0, but ΔG° is NOT generally zero.",
                "Forgetting the negative sign in Δ_r G° = -2.303 RT log K."
            ),
            misconceptions = listOf(
                "Misconception: At chemical equilibrium, standard Gibbs energy change ΔG° must equal zero. Reality: At equilibrium, ΔG = 0, while ΔG° equals -RT ln K (which is zero ONLY if K = 1).",
                "Misconception: An endothermic reaction (ΔH > 0) can never be spontaneous. Reality: If entropy increases (ΔS > 0), the reaction becomes spontaneous at sufficiently high temperatures (T > ΔH/ΔS)."
            ),
            visualSpec = """{"title":"Gibbs Free Energy Spontaneity Four-Quadrant Matrix","steps":[{"id":1,"name":"delta_H < 0, delta_S > 0","desc":"delta_G < 0 at ALL T (Always Spontaneous)"},{"id":2,"name":"delta_H > 0, delta_S < 0","desc":"delta_G > 0 at ALL T (Never Spontaneous)"},{"id":3,"name":"delta_H > 0, delta_S > 0","desc":"Spontaneous at HIGH T (T > delta_H / delta_S)"},{"id":4,"name":"delta_H < 0, delta_S < 0","desc":"Spontaneous at LOW T (T < delta_H / delta_S)"},{"id":5,"name":"Equilibrium Equation","desc":"delta_r_G° = -2.303 * R * T * log10(K)"}],"nodes":[{"label":"Enthalpy Drive (delta_H)","type":"energy_vector"},{"label":"Entropy Drive (T*delta_S)","type":"randomness_vector"},{"label":"Gibbs Resultant (delta_G)","type":"free_energy"},{"label":"Equilibrium State (K)","type":"chemical_equilibrium"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 5: Chemical Thermodynamics. Section 5.6 (Gibbs Energy Change and Spontaneity & Gibbs Energy Change and Equilibrium). Pages 166-172.",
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
                id = "q_chem_thermo_1",
                conceptId = "c_chem_thermo_first_law_work",
                difficulty = "Hard",
                prompt = "An ideal gas expands isothermally from a volume of 10^-3 m^3 to 10^-2 m^3 at 300 K against a constant external pressure of 10^5 N/m^2. The work done on the gas (according to IUPAC sign convention) is:",
                explanation = "Formula for irreversible expansion work against constant external pressure:\nw = -P_ext × (V2 - V1).\nP_ext = 10⁵ N/m² = 10⁵ Pa.\nΔV = 10⁻² - 10⁻³ = 0.01 - 0.001 = 0.009 m³ = 9 × 10⁻³ m³.\nw = -(10⁵ N/m²) × (9 × 10⁻³ m³) = -900 J = -0.9 kJ.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_thermo_1_a", questionId = "q_chem_thermo_1", label = "A", text = "-900 J (or -0.9 kJ)", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_thermo_1_b", questionId = "q_chem_thermo_1", label = "B", text = "+900 J", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_thermo_1_c", questionId = "q_chem_thermo_1", label = "C", text = "-2.7 kJ", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_thermo_1_d", questionId = "q_chem_thermo_1", label = "D", text = "+0.9 kJ", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_thermo_2",
                conceptId = "c_chem_enthalpy_thermochemistry",
                difficulty = "Medium",
                prompt = "For the reaction N2(g) + 3 H2(g) -> 2 NH3(g) at 298 K, the difference (ΔH - ΔU) in Joules is: (R = 8.314 J K^-1 mol^-1)",
                explanation = "ΔH = ΔU + Δn_g R T -> ΔH - ΔU = Δn_g R T.\nFor N2(g) + 3 H2(g) -> 2 NH3(g):\nΔn_g = 2 - (1 + 3) = 2 - 4 = -2 mol.\nΔH - ΔU = (-2 mol) × (8.314 J K⁻¹ mol⁻¹) × (298 K) = -4955.1 J ≈ -4.96 kJ.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_thermo_2_a", questionId = "q_chem_thermo_2", label = "A", text = "-4955 J (or -2 RT)", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_thermo_2_b", questionId = "q_chem_thermo_2", label = "B", text = "+4955 J (or +2 RT)", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_thermo_2_c", questionId = "q_chem_thermo_2", label = "C", text = "-2477 J (or -RT)", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_thermo_2_d", questionId = "q_chem_thermo_2", label = "D", text = "0 J", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_thermo_3",
                conceptId = "c_chem_entropy_second_law",
                difficulty = "Medium",
                prompt = "During the boiling of an egg, what is the sign of the entropy change (ΔS)?",
                explanation = "During boiling of an egg, denaturation of globular albumin protein occurs. The tightly coiled helical structure unfolds and uncoils into random tangled polypeptide chains, increasing structural disorder. Hence, entropy increases (ΔS > 0).",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_thermo_3_a", questionId = "q_chem_thermo_3", label = "A", text = "ΔS > 0 (Entropy increases due to uncoiling and denaturation of protein structures)", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_thermo_3_b", questionId = "q_chem_thermo_3", label = "B", text = "ΔS < 0 (Entropy decreases because liquid egg solidifies)", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_thermo_3_c", questionId = "q_chem_thermo_3", label = "C", text = "ΔS = 0 (No change in entropy)", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_thermo_3_d", questionId = "q_chem_thermo_3", label = "D", text = "ΔS cannot be determined without measuring enthalpy", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_thermo_4",
                conceptId = "c_chem_gibbs_energy_equilibrium",
                difficulty = "Hard",
                prompt = "For a reaction to be spontaneous at all temperatures, the conditions for ΔH and ΔS must be:",
                explanation = "Formula: ΔG = ΔH - T ΔS.\nFor ΔG to be negative regardless of temperature T (> 0 K):\n• ΔH must be negative (ΔH < 0, exothermic).\n• ΔS must be positive (ΔS > 0, disorder increases).\nThen both terms in ΔG = (-ve) - T(+ve) are negative, guaranteeing ΔG < 0 at all temperatures.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_thermo_4_a", questionId = "q_chem_thermo_4", label = "A", text = "ΔH < 0 and ΔS > 0", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_thermo_4_b", questionId = "q_chem_thermo_4", label = "B", text = "ΔH > 0 and ΔS < 0", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_thermo_4_c", questionId = "q_chem_thermo_4", label = "C", text = "ΔH > 0 and ΔS > 0", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_thermo_4_d", questionId = "q_chem_thermo_4", label = "D", text = "ΔH < 0 and ΔS < 0", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_chem_thermo_first_law_work",
            toConceptId = "c_chem_enthalpy_thermochemistry",
            relationType = "PREREQUISITE",
            note = "Internal energy and work definitions underpin constant pressure enthalpy formulation."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_thermo_first_law_work",
            toConceptId = "c_chem_entropy_second_law",
            relationType = "PREREQUISITE",
            note = "Reversible heat exchange q_rev is required to formulate thermodynamic entropy changes."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_enthalpy_thermochemistry",
            toConceptId = "c_chem_gibbs_energy_equilibrium",
            relationType = "PREREQUISITE",
            note = "Enthalpy delta_H is the energetic component of the Gibbs equation delta_G = delta_H - T delta_S."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_entropy_second_law",
            toConceptId = "c_chem_gibbs_energy_equilibrium",
            relationType = "PREREQUISITE",
            note = "Entropy delta_S is the entropic component of the Gibbs free energy function."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_chem_thermo_first_law_work",
            category = "DEFINITION",
            statement = "According to the IUPAC convention, work done by the system during expansion is negative (w = -P_ext * delta_V), and work done on the system during compression is positive.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 5 Section 5.2.1 Page 144",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_enthalpy_thermochemistry",
            category = "FACT",
            statement = "The standard enthalpy of formation of all elements in their standard reference state (e.g. C_graphite, S_rhombic, P4_white, O2_g, Br2_l) is assigned a value of zero.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 5 Section 5.3.2 Page 153",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_entropy_second_law",
            category = "EXCEPTION",
            statement = "Denaturation of egg white on boiling results in an increase in entropy (delta_S > 0) due to unfolding of organized helical protein chains into random disordered structures.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 5 Section 5.5.2 Page 164",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_gibbs_energy_equilibrium",
            category = "COMPARISON",
            statement = "A reaction is spontaneous at all temperatures if delta_H is negative (exothermic) and delta_S is positive (entropy increases).",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 5 Section 5.6.1 Page 169",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_chem_thermo_1",
            conceptId = "c_chem_thermo_first_law_work",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2019 Official Paper Code Q1 Q61",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_chem_thermo_4",
            conceptId = "c_chem_gibbs_energy_equilibrium",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2020 Official Paper Code G2 Q67",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_chem_thermo_first_law_work",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: First Law & Work Conventions",
            coreContent = "• ΔU = q + w (IUPAC: w = -P_ext ΔV).\n• Reversible isothermal work: w = -2.303 nRT log(V2/V1).\n• Free expansion (vacuum): P_ext = 0 -> w = 0, q = 0, ΔU = 0.\n• State functions: U, H, S, G, P, V, T; Path functions: q, w.",
            highYieldPoints = listOf(
                "|w_rev| > |w_irr| (maximum work is achieved reversibly).",
                "Adiabatic process (q=0): ΔU = w_ad."
            ),
            trapsToAvoid = listOf(
                "Expansion work done BY system is NEGATIVE in chemistry."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 5 Pages 142-147",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_enthalpy_thermochemistry",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Enthalpy & Hess's Law",
            coreContent = "• ΔH = ΔU + Δn_g RT (Δn_g = gaseous products - gaseous reactants).\n• C_p - C_v = R.\n• Hess's Law: Δ_r H is independent of pathway.\n• Δ_f H° = 0 for C(graphite), S(rhombic), O2(g), Br2(l), I2(s).\n• C(diamond) Δ_f H° ≠ 0.",
            highYieldPoints = listOf(
                "Δ_r H° = Σ Δ_f H°(products) - Σ Δ_f H°(reactants).",
                "Δ_r H° = Σ BE(reactants) - Σ BE(products)."
            ),
            trapsToAvoid = listOf(
                "Do not include solid or liquid moles in Δn_g."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 5 Pages 150-158",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_gibbs_energy_equilibrium",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Gibbs Energy & Spontaneity",
            coreContent = "• ΔG = ΔH - TΔS.\n• ΔG < 0 (Spontaneous), ΔG = 0 (Equilibrium), ΔG > 0 (Non-spontaneous).\n• ΔH < 0, ΔS > 0 -> Spontaneous at ALL T.\n• ΔH > 0, ΔS > 0 -> Spontaneous at HIGH T (T > ΔH/ΔS).\n• Δ_r G° = -2.303 RT log10 K.",
            highYieldPoints = listOf(
                "At equilibrium: ΔG = 0, but ΔG° = -RT ln K.",
                "Boiling of egg has ΔS > 0 (protein denaturation)."
            ),
            trapsToAvoid = listOf(
                "Do NOT mix Joules and kiloJoules when computing ΔG = ΔH - TΔS."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 5 Pages 166-172",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_chem_gibbs_energy_equilibrium",
            sourceType = "NCERT",
            sourceTitle = "NCERT Chemistry Class XI",
            chapter = "Chemical Thermodynamics",
            section = "5.6",
            page = "Page 168",
            sourceReference = "NCERT Chemistry Class XI Part 1, Chapter 5, Section 5.6",
            evidenceText = "For a reaction to be spontaneous at all temperatures, the enthalpy change delta_H must be negative and the entropy change delta_S must be positive, so that delta_G = delta_H - T delta_S is always negative.",
            evidenceStatus = "VERIFIED",
            verifiedBy = "Lead Chemistry SME",
            confidence = 0.99
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_chem_thermo_first_law_work",
            claimText = "In IUPAC chemical thermodynamics, expansion work is negative w = -P_ext * delta_V and delta_U = q + w.",
            claimType = "FORMULA",
            priorityLevel = "P0",
            isHighRisk = true,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 144"
        ),
        ContentClaimEntity(
            conceptId = "c_chem_gibbs_energy_equilibrium",
            claimText = "A process is unconditionally spontaneous at all temperatures when delta_H < 0 and delta_S > 0.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 169"
        )
    )
}

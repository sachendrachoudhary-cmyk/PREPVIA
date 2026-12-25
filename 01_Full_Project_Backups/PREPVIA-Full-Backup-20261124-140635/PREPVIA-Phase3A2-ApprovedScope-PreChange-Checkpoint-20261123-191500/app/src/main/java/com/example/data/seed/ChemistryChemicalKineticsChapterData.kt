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
 * CHEMISTRY CHAPTER 13 (CLASS XII UNIT 3 / 4): CHEMICAL KINETICS (PHYSICAL)
 * Class XII — NCERT Unit 3 (Rationalised 2024-2026)
 * Exam Relevance: NEET Core + JEE Main Core + JEE Advanced
 * ============================================================================
 */
object ChemistryChemicalKineticsChapterData {

    const val CHAPTER_ID = "chap_chem_chemical_kinetics"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_chem_reaction_rate_order",
            chapterId = CHAPTER_ID,
            name = "Reaction Rate, Rate Law & Order vs Molecularity",
            slug = "reaction-rate-rate-law-order-molecularity",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_solutions_concentration", "c_chem_equilibrium_law"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_chem_integrated_rate_laws",
            chapterId = CHAPTER_ID,
            name = "Integrated Rate Equations & Half-Life (0th & 1st Order)",
            slug = "integrated-rate-equations-half-life",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_reaction_rate_order"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_chem_pseudo_first_order",
            chapterId = CHAPTER_ID,
            name = "Pseudo First Order Reactions & Radioactive Decay",
            slug = "pseudo-first-order-reactions",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_integrated_rate_laws"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_chem_arrhenius_activation_energy",
            chapterId = CHAPTER_ID,
            name = "Arrhenius Equation, Activation Energy & Catalysis",
            slug = "arrhenius-equation-activation-energy-catalysis",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_integrated_rate_laws"),
            orderIndex = 4
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_chem_reaction_rate_order",
            conceptId = "c_chem_reaction_rate_order",
            version = 1,
            explanationSimple = "Chemical kinetics studies the speed of chemical reactions and the step-by-step pathways (mechanisms) by which they occur. The rate of a reaction is the change in concentration of a reactant or product per unit time. The Rate Law expresses this rate in terms of molar concentrations raised to powers called the 'order' of the reaction. Order is determined strictly by laboratory experiment and can be zero, fraction, or integer. Molecularity is the theoretical count of colliding molecules in an elementary step.",
            explanationStandard = """1. Rate of Reaction:
For a general reaction: a A + b B -> c C + d D
• Rate = -(1/a)(d[A]/dt) = -(1/b)(d[B]/dt) = +(1/c)(d[C]/dt) = +(1/d)(d[D]/dt)
• Units of Rate: mol·L⁻¹·s⁻¹ (or atm·s⁻¹ for gaseous reactions).

2. Differential Rate Law & Order of Reaction:
• Rate = k [A]^x [B]^y
  where k is the Rate Constant, and overall order n = x + y.
• Order (n) can be 0, 1, 2, 3, fractional (e.g., 1.5 for acetaldehyde decomposition), or negative.
• Units of Rate Constant (k): (mol·L⁻¹)^(1-n) · s⁻¹ = mol^(1-n) · L^(n-1) · s⁻¹.
  - Zero order (n=0): mol·L⁻¹·s⁻¹
  - First order (n=1): s⁻¹
  - Second order (n=2): L·mol⁻¹·s⁻¹

3. Order vs Molecularity Comparison:
• Order: Experimental property; applies to elementary and complex reactions; can be zero, fraction, or integer.
• Molecularity: Theoretical number of reacting species colliding simultaneously in an elementary step; strictly a positive integer (1, 2, or 3); never zero, negative, or fractional; meaningless for complex reactions.
• Rate-Determining Step (RDS): For a multi-step complex reaction, the overall rate is controlled by the slowest elementary step.""",
            explanationAdvanced = """Steady-State Approximation & Pre-Equilibrium Mechanisms:
For a multi-step mechanism involving transient reactive intermediates [I]:
d[I]/dt ≈ 0 (Steady-State Assumption).
Example: 2 NO + O2 -> 2 NO2
Step 1 (fast equilibrium): NO + NO ⇌ N2O2  (K_eq = [N2O2]/[NO]²)
Step 2 (slow RDS): N2O2 + O2 -> 2 NO2  (Rate = k2 [N2O2] [O2])
Substituting [N2O2] = K_eq [NO]²:
Rate = k2 K_eq [NO]² [O2] = k_obs [NO]² [O2] (Overall 3rd order, termolecular mechanism).""",
            analogy = "Consider an assembly line building cars: If the wheel installation takes 10 minutes while other steps take 1 minute, the speed of the entire factory is bottlenecked entirely by wheel installation. That slowest worker is the 'Rate Determining Step'.",
            examples = listOf(
                "Finding reaction rate: 2 N2O5(g) -> 4 NO2(g) + O2(g). If rate of formation of NO2 is 0.040 mol·L⁻¹·s⁻¹, overall reaction rate = (1/4)(d[NO2]/dt) = 0.010 mol·L⁻¹·s⁻¹, and rate of disappearance of N2O5 = 2 × 0.010 = 0.020 mol·L⁻¹·s⁻¹.",
                "Units of k for 3/2 order reaction: Units = (mol/L)^(1 - 1.5) · s⁻¹ = L^(0.5) · mol^(-0.5) · s⁻¹."
            ),
            keyPoints = listOf(
                "Rate = -(1/stoichiometry) d[Reactant]/dt = +(1/stoichiometry) d[Product]/dt.",
                "Order is experimental (can be 0, fractional, integer); molecularity is theoretical (integer <= 3).",
                "Units of k = (mol/L)^(1-n) · s⁻¹.",
                "The slowest elementary step is the rate-determining step (RDS)."
            ),
            commonMistakes = listOf(
                "Writing the rate law directly from the balanced stoichiometric equation for complex reactions without experimental data.",
                "Assuming molecularity can be zero or fractional (molecularity is strictly positive integers 1, 2, 3)."
            ),
            misconceptions = listOf(
                "Believing that order and molecularity are always identical (they only match for simple single-step elementary reactions)."
            ),
            visualSpec = """{"type":"order_vs_molecularity_table","title":"Order vs Molecularity Distinctions","columns":["Feature","Order","Molecularity"],"rows":[{"Feature":"Origin","Order":"Experimental","Molecularity":"Theoretical mechanism"},{"Feature":"Values","Order":"0, integer, fraction, negative","Molecularity":"Positive integers (1, 2, 3 only)"},{"Feature":"Scope","Order":"Elementary & Complex","Molecularity":"Elementary steps only"}]}""",
            sourceNotes = "NCERT Chemistry Class XII, Part I, Chapter 3 (Chemical Kinetics), Section 3.1-3.2, Pages 62-72."
        ),
        ConceptContentEntity(
            id = "cc_chem_integrated_rate_laws",
            conceptId = "c_chem_integrated_rate_laws",
            version = 1,
            explanationSimple = "Integrated rate equations give direct mathematical formulas connecting reactant concentration with elapsed time. In a Zero-Order reaction, the reaction proceeds at a constant speed regardless of concentration until reactants run out (like a toll booth operating at maximum throughput). In a First-Order reaction, the rate is proportional to concentration, so the time required for half the reactant to disappear (half-life, t_1/2) is completely constant and independent of how much reactant you started with.",
            explanationStandard = """1. Zero-Order Reactions:
• Differential: -d[R]/dt = k [R]⁰ = k
• Integrated Rate Equation: [R] = [R]₀ - k · t
• Plot of [R] vs t gives a straight line with slope = -k and intercept = [R]₀.
• Half-Life (t_1/2): When [R] = [R]₀/2:
  t_1/2 = [R]₀ / (2k)
  (Half-life is DIRECTLY proportional to initial concentration [R]₀).
• Examples: Decomposition of gaseous ammonia on hot platinum catalyst at high pressure; Photochemical H2 + Cl2 -> 2HCl over water.

2. First-Order Reactions:
• Differential: -d[R]/dt = k [R]¹
• Integrated Rate Equation: ln([R]₀ / [R]) = k · t  ===>  k = (2.303 / t) · log₁₀([R]₀ / [R])
• Exponential Form: [R] = [R]₀ · e^(-kt)
• Plot of log([R]₀/[R]) vs t gives a straight line with slope = k / 2.303.
• Plot of log[R] vs t gives slope = -k / 2.303 and intercept = log[R]₀.
• Half-Life (t_1/2): When [R] = [R]₀/2:
  t_1/2 = ln(2) / k = 0.693 / k
  (Half-life is completely INDEPENDENT of initial concentration [R]₀).
• General rule for nth order half-life: t_1/2 ∝ 1 / [R]₀^(n - 1).""",
            explanationAdvanced = """Gaseous First-Order Reactions & Pressure Kinetics:
For A(g) -> B(g) + C(g) (initial pressure P_i, total pressure at time t is P_t):
• At time t: P_A = P_i - x, P_B = x, P_C = x -> P_t = P_i + x ===> x = P_t - P_i.
• P_A = P_i - (P_t - P_i) = 2P_i - P_t.
• Integrated Rate: k = (2.303 / t) · log₁₀( P_i / (2P_i - P_t) ).
Key milestone ratios for first-order reactions:
• t_75% = 2 × t_50%
• t_87.5% = 3 × t_50%
• t_99.9% ≈ 10 × t_50% = (2.303 / k) · log(1000) = (2.303 × 3) / k ≈ 6.909 / k ≈ 10 × (0.693 / k).""",
            analogy = "A zero-order reaction is like sand draining through a fixed hourglass neck: sand drops at the exact same rate whether the top bowl is full or nearly empty. A first-order reaction is like water leaking from a punctured balloon: it squirts out furiously when full, but slows down to a gentle trickle as pressure drops.",
            examples = listOf(
                "Calculating first-order rate constant: If 50% of a reaction completes in 20 minutes, t_1/2 = 20 min. k = 0.693 / 20 = 0.03465 min⁻¹. Time for 75% completion = 2 × t_1/2 = 40 minutes.",
                "Zero-order half life: If a zero-order reaction with [R]₀ = 0.1 M has k = 0.005 mol·L⁻¹·s⁻¹, t_1/2 = 0.1 / (2 × 0.005) = 10 seconds."
            ),
            keyPoints = listOf(
                "Zero order: [R] = [R]₀ - kt; t_1/2 = [R]₀ / (2k).",
                "First order: k = (2.303/t) log([R]₀/[R]); t_1/2 = 0.693 / k.",
                "First order half-life is independent of initial concentration.",
                "For first order: t_75% = 2 · t_50% and t_99.9% = 10 · t_50%."
            ),
            commonMistakes = listOf(
                "Using [R] as the amount reacted instead of remaining reactant concentration in log([R]₀/[R]).",
                "Assuming t_1/2 is independent of [R]₀ for zero-order reactions (it is directly proportional to [R]₀)."
            ),
            misconceptions = listOf(
                "Believing a first-order reaction can reach 100% completion in finite time (mathematically, [R] -> 0 as t -> ∞)."
            ),
            visualSpec = """{"type":"integrated_kinetics_graphs","title":"Zero vs First Order Concentration Profiles","zero_order":{"plot":"[R] vs t","shape":"Linear downward slope -k","half_life":"t_1/2 ∝ [R]₀"},"first_order":{"plot":"log[R] vs t","shape":"Linear downward slope -k/2.303","half_life":"t_1/2 = 0.693/k (Constant)"}}""",
            sourceNotes = "NCERT Chemistry Class XII, Part I, Chapter 3 (Chemical Kinetics), Section 3.3, Pages 73-82."
        ),
        ConceptContentEntity(
            id = "cc_chem_pseudo_first_order",
            conceptId = "c_chem_pseudo_first_order",
            version = 1,
            explanationSimple = "A pseudo first-order reaction is a chemical reaction that is fundamentally second order (or higher), but behaves mathematically as first order because one of the reactants is present in such overwhelming excess that its concentration remains practically unchanged throughout the reaction. All natural and artificial radioactive decays also strictly follow first-order kinetics.",
            explanationStandard = """1. Concept of Pseudo First-Order Reaction:
Consider a bimolecular reaction: A + B -> Products
• True Rate Law: Rate = k' [A] [B]
• If reactant B is in large excess ([B] >> [A]), [B] remains essentially constant: [B] ≈ [B]₀.
• Modified Rate Law: Rate = k' [B]₀ [A] = k [A], where pseudo rate constant k = k' [B]₀.
• The reaction follows first-order kinetics with respect to A.

2. Classic NCERT Examples:
• Acid-catalyzed Hydrolysis of Ethyl Acetate:
  CH3COOC2H5 + H2O (excess) --[H⁺]--> CH3COOH + C2H5OH
  - True rate = k' [Ester] [H2O]
  - Because water concentration is ~55.5 M while ester is ~0.01 M, [H2O] is constant -> Rate = k [Ester].
• Inversion of Cane Sugar (Sucrose):
  C12H22O11 (dextro) + H2O (excess) --[H⁺]--> C6H12O6 (D-glucose, dextro) + C6H12O6 (D-fructose, levo)
  - The mixture changes from dextrorotatory to levorotatory (inversion) because levorotation of fructose (-92.4°) exceeds dextrorotation of glucose (+52.5°).

3. Radioactive Decay Kinetics:
• All radioactive nuclear decays (alpha, beta, gamma emissions) follow strict first-order kinetics.
• Rate of decay (Activity A) = -dN/dt = λ N, where λ is the decay constant.
• Half-life: t_1/2 = 0.693 / λ.
• Mean life (τ) = 1 / λ = 1.443 · t_1/2.""",
            explanationAdvanced = """Polarimetric & Titrimetric Kinetics Formulations:
For sucrose inversion measured via optical rotation angle θ:
• At t = 0: θ₀ (pure sucrose rotation)
• At t = t: θ_t
• At t = ∞: θ_∞ (complete inversion)
• [R]₀ ∝ (θ₀ - θ_∞) and [R] ∝ (θ_t - θ_∞)
• k = (2.303 / t) · log₁₀ [ (θ₀ - θ_∞) / (θ_t - θ_∞) ].
For ester hydrolysis monitored by alkali titration volume V:
• k = (2.303 / t) · log₁₀ [ (V_∞ - V₀) / (V_∞ - V_t) ].""",
            analogy = "If a billionaire drops 1 rupee into a charity bucket containing 10 rupees, the bucket's money changes significantly (by 10%), while the billionaire's bank balance stays virtually identical (excess reagent remains constant).",
            examples = listOf(
                "Hydrolysis of 0.01 mol ethyl acetate in 10 mol water: Water consumed is only 0.01 mol (9.99 mol remains, a 0.1% change), so [H2O] is considered constant.",
                "Carbon-14 dating: Half-life of 14C is 5730 years. Decay constant λ = 0.693 / 5730 = 1.21 × 10⁻⁴ yr⁻¹."
            ),
            keyPoints = listOf(
                "Pseudo first-order reactions occur when one reactant is in large excess (e.g. water).",
                "Acid hydrolysis of esters and inversion of cane sugar are classic pseudo first-order reactions.",
                "All radioactive disintegrations follow first-order kinetics.",
                "Inversion of sucrose changes optical rotation from (+) dextrorotatory to (-) levorotatory."
            ),
            commonMistakes = listOf(
                "Thinking pseudo first order reactions have a true molecularity of 1 (their molecularity is 2, but order is 1).",
                "Forgetting that the pseudo rate constant k incorporates the excess reactant concentration (k = k' [H2O])."
            ),
            misconceptions = listOf(
                "Assuming radioactive half-life changes with temperature or chemical bonding (nuclear decay constants λ are invariant under all chemical conditions)."
            ),
            visualSpec = """{"type":"pseudo_reaction_scheme","title":"Acid Hydrolysis of Ethyl Acetate","reaction":"CH3COOC2H5 + H2O (excess) -> CH3COOH + C2H5OH","rate_equation":"Rate = k'[Ester][H2O] = k[Ester]","pseudo_constant":"k = k'[H2O]"}""",
            sourceNotes = "NCERT Chemistry Class XII, Part I, Chapter 3 (Chemical Kinetics), Section 3.4, Pages 83-85."
        ),
        ConceptContentEntity(
            id = "cc_chem_arrhenius_activation_energy",
            conceptId = "c_chem_arrhenius_activation_energy",
            version = 1,
            explanationSimple = "For a chemical reaction to occur, reactant molecules must collide with enough energy to overcome an energy barrier called the Activation Energy (E_a). The Arrhenius Equation quantifies how the rate constant increases exponentially with rising temperature. A catalyst speeds up a reaction by providing an alternative reaction pathway with a lower activation energy, without altering the overall reaction enthalpy (ΔH) or shifting the chemical equilibrium constant.",
            explanationStandard = """1. Temperature Dependence & Temperature Coefficient:
• For most chemical reactions, a 10 °C rise in temperature nearly doubles or triples the reaction rate constant:
  Temperature Coefficient = k_(T + 10) / k_T ≈ 2 to 3.

2. The Arrhenius Equation:
• k = A · e^(-E_a / RT)
  where A is the Arrhenius pre-exponential factor (frequency factor), E_a is Activation Energy (J·mol⁻¹), R is gas constant (8.314 J·K⁻¹·mol⁻¹), and T is absolute temperature in Kelvin.
• Fraction of molecules with kinetic energy ≥ E_a is given by Boltzmann factor: f = e^(-E_a / RT).
• Logarithmic forms:
  ln k = ln A - (E_a / R) · (1 / T)
  log₁₀ k = log₁₀ A - [ E_a / (2.303 · R · T) ]
• Plot of log₁₀ k vs 1/T yields a straight line with slope = -E_a / (2.303 R) and y-intercept = log₁₀ A.
• Ratio at two temperatures T1 and T2:
  log₁₀(k2 / k1) = (E_a / 2.303 R) · [ (T2 - T1) / (T1 · T2) ].

3. Collision Theory & Steric Factor:
• Rate = P · Z_AB · e^(-E_a / RT)
  where Z_AB is collision frequency of A and B, and P is the steric or orientation factor (accounts for proper geometric alignment during collision).

4. Role of Catalyst:
• A catalyst lowers the activation energy from E_a to E'_a, accelerating both the forward and reverse reaction rates by the same factor.
• A catalyst DOES NOT alter:
  - Enthalpy change of reaction (Δ_r H)
  - Gibbs free energy change (Δ_r G)
  - Equilibrium constant (K_eq = k_f / k_b remains unchanged)
• It only decreases the time required to attain chemical equilibrium.""",
            explanationAdvanced = """Maxwell-Boltzmann Distribution & Transition State Theory:
According to the Maxwell-Boltzmann kinetic distribution, increasing temperature broadens the kinetic energy curve and shifts the peak to higher energies.
Although the total area under the curve is constant, the area under the curve beyond the threshold energy (E ≥ E_a) more than doubles for a 10 K rise at 300 K.
In Transition State Theory (Eyring equation), reactants form an activated complex (transition state) at the potential energy maximum:
k = (k_B T / h) · e^(ΔS^‡ / R) · e^(-ΔH^‡ / RT).
A catalyst stabilizes this transition state via intermediate complex formation (e.g., heterogeneous chemisorption).""",
            analogy = "Activation energy is like a mountain pass that hikers must climb to reach the next valley. Heating the hikers gives them energetic jetpacks so far more hikers can leap over the peak. Adding a catalyst is like digging a low tunnel straight through the mountain, letting everyone cross effortlessly without changing the elevations of the two valleys.",
            examples = listOf(
                "Calculating E_a: If rate constant doubles from 300 K to 310 K (k2/k1 = 2): log(2) = 0.3010. E_a = (0.3010 × 2.303 × 8.314 × 300 × 310) / 10 = 53,598 J/mol ≈ 53.6 kJ/mol.",
                "Catalyst effect on activation energy: If a catalyst reduces E_a by 20 kJ/mol at 300 K, the rate increases by factor e^(ΔE_a / RT) = e^(20000 / (8.314 × 300)) = e^(8.018) ≈ 3035 times."
            ),
            keyPoints = listOf(
                "Arrhenius Equation: k = A e^(-E_a / RT).",
                "Slope of log k vs 1/T is -E_a / (2.303 R).",
                "log(k2/k1) = [E_a / (2.303 R)] · [(T2 - T1) / (T1 · T2)].",
                "Catalyst lowers activation energy E_a; does NOT change ΔH, ΔG, or K_eq.",
                "Collision theory includes steric factor P: Rate = P Z_AB e^(-E_a/RT)."
            ),
            commonMistakes = listOf(
                "Thinking a catalyst changes the equilibrium constant K_eq (it speeds up forward and backward rates equally, leaving K_eq constant).",
                "Using temperature in °C instead of Kelvin in the Arrhenius equation."
            ),
            misconceptions = listOf(
                "Believing that all molecular collisions lead to chemical reaction (only collisions with kinetic energy ≥ E_a and proper steric orientation result in product formation)."
            ),
            visualSpec = """{"type":"arrhenius_energy_profile","title":"Reaction Coordinate & Catalyst Effect","uncatalyzed":{"barrier":"E_a (High)","peak":"Uncatalyzed Transition State"},"catalyzed":{"barrier":"E'_a (Lower)","peak":"Catalyzed Transition State"},"thermodynamic_invariants":["ΔH is unchanged","ΔG is unchanged","K_eq is unchanged"]}""",
            sourceNotes = "NCERT Chemistry Class XII, Part I, Chapter 3 (Chemical Kinetics), Section 3.5-3.6, Pages 86-93."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_chem_reaction_rate_order",
            statement = "Order of a reaction is an experimental quantity that can be zero, fractional, or integer, whereas molecularity is a theoretical count of colliding species that cannot be zero or fractional.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 3, Section 3.2, Page 69",
            category = "HIGH_YIELD_FACT"
        ),
        NcertFactEntity(
            conceptId = "c_chem_integrated_rate_laws",
            statement = "For a zero-order reaction, half-life is directly proportional to initial reactant concentration (t_1/2 = [R]₀ / 2k), while for a first-order reaction, half-life is independent of initial concentration (t_1/2 = 0.693 / k).",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 3, Section 3.3, Page 76",
            category = "LAW"
        ),
        NcertFactEntity(
            conceptId = "c_chem_pseudo_first_order",
            statement = "Acid-catalyzed hydrolysis of ethyl acetate is a pseudo first-order reaction because water is present in large excess, keeping its concentration practically constant.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 3, Section 3.4, Page 83",
            category = "FACT"
        ),
        NcertFactEntity(
            conceptId = "c_chem_arrhenius_activation_energy",
            statement = "A catalyst lowers the activation energy by providing an alternative pathway, speeding up the reaction without altering the enthalpy change ΔH, Gibbs energy ΔG, or equilibrium constant K_eq.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 3, Section 3.5, Page 89",
            category = "PROPERTY"
        ),
        NcertFactEntity(
            conceptId = "c_chem_arrhenius_activation_energy",
            statement = "The plot of log₁₀ k versus 1/T is a straight line whose slope is equal to -E_a / (2.303 R) and y-intercept is log₁₀ A.",
            ncertSourceRef = "NCERT Chemistry Class XII, Chapter 3, Section 3.5, Page 88",
            category = "STRUCTURE"
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        Pair(
            QuestionEntity(
                id = "q_chem_kin_01",
                conceptId = "c_chem_integrated_rate_laws",
                prompt = "A first-order reaction has a rate constant k = 1.15 × 10⁻³ s⁻¹. How long will it take for 5.0 g of this reactant to reduce to 3.0 g? (Given log 1.667 = 0.2219)",
                explanation = """Step-by-step calculation:
1. For first-order reaction:
   • t = (2.303 / k) · log₁₀([R]₀ / [R])
2. Given values:
   • [R]₀ = 5.0 g, [R] = 3.0 g ===> [R]₀ / [R] = 5.0 / 3.0 = 1.667
   • log₁₀(1.667) = 0.2219
   • k = 1.15 × 10⁻³ s⁻¹
3. Substitute into formula:
   • t = (2.303 / (1.15 × 10⁻³)) × 0.2219
   • t = (0.5110 / 1.15) × 10³ = 0.4443 × 10³ s = 444.3 s (≈ 444 s).""",
                difficulty = "Medium",
                status = "published"
            ),
            listOf(
                QuestionOptionEntity(questionId = "q_chem_kin_01", label = "A", text = "222 s", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_kin_01", label = "B", text = "444 s", isCorrect = true),
                QuestionOptionEntity(questionId = "q_chem_kin_01", label = "C", text = "667 s", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_kin_01", label = "D", text = "888 s", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_kin_02",
                conceptId = "c_chem_integrated_rate_laws",
                prompt = "For a first order reaction, the time required for 99.9% completion of the reaction is approximately how many times the half-life (t_1/2) of the reaction?",
                explanation = """Step-by-step proof:
1. For 99.9% completion:
   • [R]₀ = 100, [R] = 100 - 99.9 = 0.1
   • [R]₀ / [R] = 100 / 0.1 = 1000 = 10³
   • t_99.9% = (2.303 / k) · log₁₀(10³) = (2.303 × 3) / k = 6.909 / k
2. Half-life:
   • t_1/2 = 0.693 / k
3. Ratio:
   • t_99.9% / t_1/2 = (6.909 / k) / (0.693 / k) = 6.909 / 0.693 = 9.97 ≈ 10 times.""",
                difficulty = "Easy",
                status = "published"
            ),
            listOf(
                QuestionOptionEntity(questionId = "q_chem_kin_02", label = "A", text = "3 times", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_kin_02", label = "B", text = "5 times", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_kin_02", label = "C", text = "10 times", isCorrect = true),
                QuestionOptionEntity(questionId = "q_chem_kin_02", label = "D", text = "20 times", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_chem_kin_03",
                conceptId = "c_chem_arrhenius_activation_energy",
                prompt = "The rate of a reaction quadruples when the temperature changes from 293 K to 313 K. What is the activation energy (E_a) of the reaction? (Given R = 8.314 J·K⁻¹·mol⁻¹, log 4 = 0.6020)",
                explanation = """Step-by-step calculation:
1. Arrhenius formula:
   • log₁₀(k2 / k1) = [ E_a / (2.303 · R) ] · [ (T2 - T1) / (T1 · T2) ]
2. Substitute values:
   • k2 / k1 = 4  ===> log₁₀(4) = 0.6020
   • T1 = 293 K, T2 = 313 K ===> T2 - T1 = 20 K, T1 · T2 = 293 × 313 = 91709 K²
3. Solve for E_a:
   • 0.6020 = [ E_a / (2.303 × 8.314) ] · [ 20 / 91709 ]
   • 0.6020 = [ E_a / 19.147 ] · [ 2.1808 × 10⁻⁴ ]
   • E_a = (0.6020 × 19.147) / (2.1808 × 10⁻⁴) = 11.526 / (2.1808 × 10⁻⁴)
   • E_a = 52,852 J/mol ≈ 52.9 kJ/mol (52.8 kJ/mol).""",
                difficulty = "Hard",
                status = "published"
            ),
            listOf(
                QuestionOptionEntity(questionId = "q_chem_kin_03", label = "A", text = "26.4 kJ/mol", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_kin_03", label = "B", text = "52.8 kJ/mol", isCorrect = true),
                QuestionOptionEntity(questionId = "q_chem_kin_03", label = "C", text = "105.6 kJ/mol", isCorrect = false),
                QuestionOptionEntity(questionId = "q_chem_kin_03", label = "D", text = "12.2 kJ/mol", isCorrect = false)
            )
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            conceptId = "c_chem_integrated_rate_laws",
            questionId = "q_chem_kin_01",
            examName = "NEET-UG",
            examYear = "2022",
            sourceReference = "NEET-UG 2022 Paper Phase 1 Q75 (First Order Time Required Calculation)",
            isVerified = true
        ),
        PyqMappingEntity(
            conceptId = "c_chem_integrated_rate_laws",
            questionId = "q_chem_kin_02",
            examName = "NEET-UG",
            examYear = "2019",
            sourceReference = "NEET-UG 2019 Paper Code P1 Q69 (t_99.9% vs Half Life Relationship)",
            isVerified = true
        ),
        PyqMappingEntity(
            conceptId = "c_chem_arrhenius_activation_energy",
            questionId = "q_chem_kin_03",
            examName = "JEE-Main",
            examYear = "2021",
            sourceReference = "JEE-Main 2021 Feb 24 Shift 2 (Arrhenius Activation Energy Calculation)",
            isVerified = true
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_chem_reaction_rate_order",
            title = "30s Summary: Order vs Molecularity",
            cardType = "SUMMARY_30_SEC",
            readTimeSeconds = 30,
            coreContent = "• Rate = -(1/a) d[A]/dt = +(1/c) d[C]/dt\n• Order: Experimental, can be 0, fraction, negative\n• Molecularity: Theoretical integer (1, 2, 3 only) for elementary step\n• Units of k: (mol/L)^(1-n) · s⁻¹",
            highYieldPoints = listOf(
                "The slowest elementary step is the rate-determining step (RDS).",
                "Units of k identify reaction order: s⁻¹ is first order, L/(mol·s) is second order."
            ),
            trapsToAvoid = listOf(
                "Never write order from stoichiometric coefficients unless the reaction is explicitly stated to be elementary."
            ),
            ncertPageRef = "NCERT Class XII Part I Page 69"
        ),
        RevisionCardEntity(
            conceptId = "c_chem_integrated_rate_laws",
            title = "30s Summary: Integrated Rate Laws & Half-Life",
            cardType = "SUMMARY_30_SEC",
            readTimeSeconds = 30,
            coreContent = "• Zero Order: [R] = [R]₀ - kt; t_1/2 = [R]₀ / (2k)\n• First Order: k = (2.303/t) log([R]₀/[R]); t_1/2 = 0.693 / k\n• First order half-life is independent of [R]₀\n• Milestones: t_75% = 2·t_50%; t_99.9% = 10·t_50%",
            highYieldPoints = listOf(
                "All radioactive decays are first-order reactions.",
                "Inversion of cane sugar is a pseudo first-order reaction."
            ),
            trapsToAvoid = listOf(
                "Zero-order half-life is directly proportional to initial concentration [R]₀, not constant."
            ),
            ncertPageRef = "NCERT Class XII Part I Page 76"
        ),
        RevisionCardEntity(
            conceptId = "c_chem_arrhenius_activation_energy",
            title = "30s Summary: Arrhenius Equation & Catalysts",
            cardType = "SUMMARY_30_SEC",
            readTimeSeconds = 30,
            coreContent = "• k = A · e^(-E_a / RT)\n• log(k2/k1) = [E_a / (2.303 R)] · [(T2 - T1)/(T1·T2)]\n• Slope of log k vs 1/T is -E_a / (2.303 R)\n• Catalyst lowers E_a; leaves ΔH, ΔG, and K_eq UNCHANGED",
            highYieldPoints = listOf(
                "10 °C rise in temperature nearly doubles or triples the reaction rate.",
                "Steric factor P accounts for proper orientation in collision theory."
            ),
            trapsToAvoid = listOf(
                "Catalyst does not shift equilibrium or change yield; it only speeds up the time to reach equilibrium."
            ),
            ncertPageRef = "NCERT Class XII Part I Page 88"
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_chem_reaction_rate_order",
            sourceType = "NCERT",
            sourceTitle = "NCERT Chemistry Class XII",
            chapter = "Chemical Kinetics",
            section = "3.2",
            page = "Page 69",
            sourceReference = "NCERT Chemistry Class XII, Chapter 3, Section 3.2, Page 69",
            evidenceText = "Order of a reaction is an experimental quantity. It can be zero and even a fraction, but molecularity cannot be zero or a non-integer for elementary reactions.",
            confidence = 1.0,
            evidenceStatus = "VERIFIED"
        ),
        SourceEvidenceEntity(
            conceptId = "c_chem_arrhenius_activation_energy",
            sourceType = "NCERT",
            sourceTitle = "NCERT Chemistry Class XII",
            chapter = "Chemical Kinetics",
            section = "3.5",
            page = "Page 89",
            sourceReference = "NCERT Chemistry Class XII, Chapter 3, Section 3.5, Page 89",
            evidenceText = "A catalyst provides an alternate pathway or reaction mechanism by reducing the activation energy between reactants and products... It does not alter Gibbs energy, ΔG of a reaction, nor does it change the equilibrium constant.",
            confidence = 1.0,
            evidenceStatus = "VERIFIED"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_chem_reaction_rate_order",
            claimText = "Reaction order is strictly experimentally determined and can assume zero or fractional values, whereas molecularity represents integer collision stoichiometry.",
            verificationStatus = "SUPPORTED",
            priorityLevel = "P0",
            ncertPageRef = "NCERT Chemistry Class XII, Page 69"
        ),
        ContentClaimEntity(
            conceptId = "c_chem_arrhenius_activation_energy",
            claimText = "Catalysts accelerate reactions purely by lowering activation energy without altering thermodynamic state functions ΔH, ΔG, or equilibrium constant K_eq.",
            verificationStatus = "SUPPORTED",
            priorityLevel = "P0",
            ncertPageRef = "NCERT Chemistry Class XII, Page 89"
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_chem_solutions_concentration",
            toConceptId = "c_chem_reaction_rate_order",
            relationType = "PREREQUISITE",
            note = "Rate expressions are functions of reactant concentrations."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_reaction_rate_order",
            toConceptId = "c_chem_integrated_rate_laws",
            relationType = "PREREQUISITE",
            note = "Differential rate laws are integrated to yield time-dependent concentration equations."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_integrated_rate_laws",
            toConceptId = "c_chem_pseudo_first_order",
            relationType = "PREREQUISITE",
            note = "Pseudo order kinetics are derived from integrated rate formulations."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_integrated_rate_laws",
            toConceptId = "c_chem_arrhenius_activation_energy",
            relationType = "PREREQUISITE",
            note = "Rate constant k temperature dependence is quantified via Arrhenius theory."
        )
    )
}

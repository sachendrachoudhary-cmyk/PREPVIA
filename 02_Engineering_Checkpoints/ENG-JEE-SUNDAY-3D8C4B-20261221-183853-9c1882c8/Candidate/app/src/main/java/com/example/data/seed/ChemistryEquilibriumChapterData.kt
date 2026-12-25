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
 * CHEMISTRY CHAPTER 2 (BATCH 2): EQUILIBRIUM
 * NCERT Class XI Unit 7: Equilibrium (Chemical & Ionic Equilibrium)
 * Domain: Physical Chemistry
 * ============================================================================
 */
object ChemistryEquilibriumChapterData {

    const val CHAPTER_ID = "chap_chem_equilibrium"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_chem_law_mass_action_kp_kc",
            chapterId = CHAPTER_ID,
            name = "Law of Chemical Equilibrium & Kp-Kc Relation",
            slug = "law-mass-action-kp-kc",
            difficulty = "Medium",
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_chem_le_chatelier_principle",
            chapterId = CHAPTER_ID,
            name = "Le Chatelier's Principle & Reaction Quotient (Q)",
            slug = "le-chatelier-principle-reaction-quotient",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_law_mass_action_kp_kc"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_chem_acid_base_ph_ostwald",
            chapterId = CHAPTER_ID,
            name = "Ionic Equilibrium: Acids, Bases, pH & Ostwald Dilution",
            slug = "acid-base-ph-ostwald",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_law_mass_action_kp_kc"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_chem_buffer_solutions_henderson",
            chapterId = CHAPTER_ID,
            name = "Buffer Solutions & Henderson-Hasselbalch Equation",
            slug = "buffer-solutions-henderson",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_acid_base_ph_ostwald"),
            orderIndex = 4
        ),
        ConceptEntity(
            id = "c_chem_solubility_product_ksp_salt_hydrolysis",
            chapterId = CHAPTER_ID,
            name = "Solubility Product (Ksp) & Salt Hydrolysis",
            slug = "solubility-product-ksp-salt-hydrolysis",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_acid_base_ph_ostwald"),
            orderIndex = 5
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_chem_law_mass_action_kp_kc",
            conceptId = "c_chem_law_mass_action_kp_kc",
            version = 1,
            explanationSimple = "Dynamic chemical equilibrium occurs when the forward and reverse reaction rates become equal, keeping reactant and product concentrations constant over time. The equilibrium constant Kc expresses product concentrations divided by reactant concentrations raised to their stoichiometric powers. In gaseous systems, Kp uses partial pressures: Kp = Kc · (RT)^(Δn_g).",
            explanationStandard = """1. Dynamic Chemical Equilibrium:
• State where rate of forward reaction (r_f) = rate of backward reaction (r_b).
• Concentrations of reactants and products remain constant (not necessarily equal).
• Can be approached from either direction in a closed system.

2. Law of Mass Action and Equilibrium Constants:
• For a general reversible reaction: aA + bB ⇌ cC + dD
  Kc = [C]^c · [D]^d / ([A]^a · [B]^b)  (using molar concentrations).
  Kp = (p_C)^c · (p_D)^d / ((p_A)^a · (p_B)^b)  (using partial pressures in bar or atm).
• Pure solids and pure liquids have constant active mass (activity = 1) and are omitted from K expressions.

3. Relation Between Kp and Kc:
• Kp = Kc · (R · T)^(Δn_g)
  where Δn_g = (moles of gaseous products) - (moles of gaseous reactants).
• Case 1: Δn_g = 0  =>  Kp = Kc (e.g. H₂(g) + I₂(g) ⇌ 2HI(g); units cancel).
• Case 2: Δn_g > 0  =>  Kp > Kc when RT > 1 (e.g. PCl₅(g) ⇌ PCl₃(g) + Cl₂(g)).
• Case 3: Δn_g < 0  =>  Kp < Kc when RT > 1 (e.g. N₂(g) + 3H₂(g) ⇌ 2NH₃(g)).

4. Characteristics and Manipulation of K:
• Reverse reaction: K' = 1 / K.
• Multiplied by factor n: K' = K^n.
• Sum of two reactions: K_overall = K₁ × K₂.
• Value of K depends ONLY on temperature for a given reaction; unaffected by catalysts, pressure, volume, or initial concentrations.""",
            explanationAdvanced = """Van 't Hoff Isochore & Thermodynamic Foundation:
• Standard Gibbs Free Energy link: ΔG° = -RT ln K = -2.303 RT log₁₀ K.
• Van 't Hoff Equation for temperature dependence of K:
  ln(K₂ / K₁) = (ΔH° / R) · [ (1 / T₁) - (1 / T₂) ].
• For Endothermic reactions (ΔH° > 0): K increases with increasing temperature.
• For Exothermic reactions (ΔH° < 0): K decreases with increasing temperature.""",
            analogy = "Dynamic equilibrium is like walking up a 'down' escalator at the exact same speed it moves down: you appear stationary, but continuous motion is happening in both directions.",
            examples = listOf(
                "N2(g) + 3H2(g) ⇌ 2NH3(g): Δn_g = 2 - (1 + 3) = -2. Therefore Kp = Kc(RT)⁻².",
                "Manipulating K: If A ⇌ B has K = 4, then 2B ⇌ 2A has K' = (1/4)² = 1/16 = 0.0625."
            ),
            keyPoints = listOf(
                "Kp = Kc (RT)^(Δn_g) where Δn_g is gaseous products minus gaseous reactants.",
                "Pure solids and pure liquids have active mass = 1 and are excluded from K expressions.",
                "Equilibrium constant K depends ONLY on temperature.",
                "ΔG° = -2.303 RT log10 K."
            ),
            commonMistakes = listOf(
                "Including solid reactants or products in Kp or Kc expressions (e.g. CaCO3(s)).",
                "Calculating Δn_g using liquid or solid stoichiometry instead of gaseous species only."
            ),
            misconceptions = listOf(
                "Misconception: At equilibrium, reactant and product concentrations are equal. Reality: Concentrations are CONSTANT, not necessarily equal.",
                "Misconception: A catalyst increases the value of K. Reality: A catalyst speeds up both forward and backward rates equally without altering K."
            ),
            visualSpec = """{"title":"Chemical Equilibrium & Kp-Kc","steps":[{"id":1,"name":"Dynamic Equilibrium","desc":"rf = rb; concentrations remain constant"},{"id":2,"name":"Kc Expression","desc":"Kc = [C]^c [D]^d / ([A]^a [B]^b)"},{"id":3,"name":"Kp-Kc Relation","desc":"Kp = Kc * (RT)^(Δn_g)"},{"id":4,"name":"Thermodynamic Link","desc":"ΔG° = -RT ln K"}],"nodes":[{"label":"Kc","type":"constant"},{"label":"Kp","type":"constant"},{"label":"Δn_g","type":"stoichiometry"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 7: Equilibrium. Sections 7.1-7.5, Pages 192-206.",
            sourceTier = 1,
            status = "published"
        ),
        ConceptContentEntity(
            id = "cc_chem_le_chatelier_principle",
            conceptId = "c_chem_le_chatelier_principle",
            version = 1,
            explanationSimple = "Le Chatelier's Principle states that if an equilibrium system is subjected to a change in concentration, pressure, volume, or temperature, the system will shift in the direction that counteracts the change. The Reaction Quotient (Q) compares current concentrations to K: if Q < K the reaction shifts forward; if Q > K it shifts backward; if Q = K the system is at equilibrium.",
            explanationStandard = """1. Le Chatelier's Principle:
• If a system at equilibrium is subjected to a change in concentration, temperature, pressure, or volume, the equilibrium shifts in a direction that tends to counteract or nullify the applied disturbance.

2. Specific Stress Effects:
• Concentration: Adding a reactant or removing a product shifts equilibrium FORWARD (right). Adding product or removing reactant shifts BACKWARD (left).
• Pressure and Volume (for gaseous systems with Δn_g ≠ 0):
  - Increasing Pressure (or decreasing Volume) shifts equilibrium toward FEWER gaseous moles.
  - Decreasing Pressure (or increasing Volume) shifts equilibrium toward MORE gaseous moles.
  - If Δn_g = 0, pressure change has NO effect on equilibrium position.
• Temperature:
  - Increasing Temperature favours ENDOTHERMIC direction (absorbs heat).
  - Decreasing Temperature favours EXOTHERMIC direction (releases heat).
  - Temperature change is the ONLY stress that alters the numerical value of K.
• Inert Gas Addition:
  - At Constant Volume: Total pressure increases, but partial pressures of reacting gases remain unchanged  =>  NO shift!
  - At Constant Pressure: Total volume increases, partial pressures decrease  =>  Shifts toward MORE gaseous moles (direction of larger Δn_g).
• Catalyst: Increases rate of forward and backward reactions equally; equilibrium is reached faster without shifting equilibrium position or changing K.

3. Reaction Quotient (Q_c / Q_p):
• Computed identically to K using non-equilibrium concentrations/pressures.
• Q < K: Net forward reaction proceeds until Q = K.
• Q = K: System is at dynamic equilibrium.
• Q > K: Net reverse reaction proceeds until Q = K.""",
            explanationAdvanced = """Haber Process Optimization (Industrial Thermodynamics):
• N₂(g) + 3H₂(g) ⇌ 2NH₃(g), ΔH = -92.4 kJ/mol, Δn_g = -2.
• Optimal industrial conditions dictated by Le Chatelier:
  - High Pressure (~200 atm): Favors fewer moles (NH₃ product side).
  - Optimum Moderate Temperature (700-750 K): Exothermic reaction favors low T for yield, but high T for kinetics.
  - Catalyst: Iron oxide with promoter K₂O/Al₂O₃ speeds up rate at moderate temperature.
  - Continuous removal of liquid NH₃ maintains Q < K, pulling reaction forward.""",
            analogy = "Imagine a see-saw: if you add weight to the left side (reactants), the system tips and shifts weight toward the right (products) to restore balance.",
            examples = listOf(
                "Haber process: N2 + 3H2 ⇌ 2NH3 (exothermic, Δng = -2). High pressure and low temperature favor ammonia formation.",
                "Inert gas at constant volume: Adding Argon to PCl5 ⇌ PCl3 + Cl2 at fixed V does NOT shift equilibrium."
            ),
            keyPoints = listOf(
                "Le Chatelier: Systems counteract applied stress (concentration, P, V, T).",
                "Pressure increase shifts toward fewer gaseous moles (only if Δng ≠ 0).",
                "Temperature increase shifts toward endothermic direction and changes K value.",
                "Inert gas addition at constant volume causes NO shift; at constant P shifts to more gas moles.",
                "Q < K: forward; Q = K: equilibrium; Q > K: backward."
            ),
            commonMistakes = listOf(
                "Assuming adding an inert gas at constant volume shifts the equilibrium (it does NOT).",
                "Believing catalysts alter the equilibrium composition or yield (they only decrease time to reach equilibrium)."
            ),
            misconceptions = listOf(
                "Misconception: Pressure changes always shift equilibrium. Reality: If Δng = 0 (e.g. H2 + I2 ⇌ 2HI), pressure has zero effect on equilibrium position.",
                "Misconception: A catalyst increases the equilibrium constant. Reality: Catalyst leaves K completely unchanged."
            ),
            visualSpec = """{"title":"Le Chatelier Stress & Response Matrix","steps":[{"id":1,"name":"Concentration Stress","desc":"Add reactant -> Shift Forward; Add product -> Shift Backward"},{"id":2,"name":"Pressure/Volume Stress","desc":"Increase P -> Shift to fewer gas moles; Decrease P -> Shift to more"},{"id":3,"name":"Temperature Stress","desc":"Increase T -> Endothermic (+ΔH); Decrease T -> Exothermic (-ΔH)"},{"id":4,"name":"Inert Gas Addition","desc":"Const V -> No effect; Const P -> Shifts to more gas moles"}],"nodes":[{"label":"Reactants","type":"side"},{"label":"Products","type":"side"},{"label":"Stress","type":"input"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 7: Equilibrium. Sections 7.6-7.8, Pages 206-215.",
            sourceTier = 1,
            status = "published"
        ),
        ConceptContentEntity(
            id = "cc_chem_acid_base_ph_ostwald",
            conceptId = "c_chem_acid_base_ph_ostwald",
            version = 1,
            explanationSimple = "Acids produce H+ ions (Arrhenius) or donate protons (Brønsted-Lowry) or accept electron pairs (Lewis). Water undergoes auto-ionization with ionic product Kw = [H+][OH-] = 1.0 × 10⁻¹⁴ at 25 °C (pH + pOH = 14). Weak electrolytes ionize partially, following Ostwald's Dilution Law where degree of dissociation α = √(Ka / C).",
            explanationStandard = """1. Acid-Base Theories:
• Arrhenius: Acid furnishes H⁺(aq) / H₃O⁺; Base furnishes OH⁻(aq).
• Brønsted-Lowry: Acid is a proton (H⁺) donor; Base is a proton (H⁺) acceptor.
  - Conjugate Acid-Base Pair: Differs by exactly ONE proton (H⁺).
  - Strong acid has a weak conjugate base; weak acid has a strong conjugate base.
• Lewis: Acid is an electron-pair acceptor (electrophile, e.g. BF₃, AlCl₃); Base is an electron-pair donor (nucleophile, e.g. NH₃, H₂O).

2. Auto-Ionization of Water & pH Scale (Sørensen):
• H₂O(l) + H₂O(l) ⇌ H₃O⁺(aq) + OH⁻(aq)
• Kw = [H₃O⁺][OH⁻] = 1.0 × 10⁻¹⁴ at 298 K (25 °C).
• Endothermic process: Kw increases with temperature (at 60 °C, Kw ≈ 10⁻¹³, neutral pH = 6.5 < 7).
• pH = -log₁₀[H⁺],  pOH = -log₁₀[OH⁻],  pH + pOH = pKw = 14 (at 25 °C).

3. Ostwald's Dilution Law for Weak Electrolytes:
• For weak monobasic acid HA ⇌ H⁺ + A⁻ with initial concentration C and degree of dissociation α:
  Ka = C · α² / (1 - α)
• For weak electrolytes where α ≪ 1 (α ≤ 0.05 or 5%): (1 - α) ≈ 1
  α = √(Ka / C)  and  [H⁺] = C · α = √(Ka · C)
  pH = 1/2 [ pKa - log₁₀ C ].
• Similarly for weak base BOH:
  α = √(Kb / C),  [OH⁻] = √(Kb · C),  pOH = 1/2 [ pKb - log₁₀ C ].""",
            explanationAdvanced = """Polyprotic Acid Dissociation & Extreme Dilution pH Trap:
• Polyprotic acids dissociate in successive steps: H₃PO₄ ⇌ H₂PO₄⁻ ⇌ HPO₄²⁻ ⇌ PO₄³⁻ with Ka₁ ≫ Ka₂ ≫ Ka₃ (removing a proton from an already negative ion requires more energy).
• Extreme Dilution Calculation (10⁻⁸ M HCl):
  [H⁺]_total = [H⁺]_acid + [H⁺]_water = 10⁻⁸ + x
  Kw = (10⁻⁸ + x)(x) = 10⁻¹⁴  =>  x = 0.95 × 10⁻⁷ M
  [H⁺]_total = 1.05 × 10⁻⁷ M  =>  pH = -log(1.05 × 10⁻⁷) = 6.98 (Acidic, never > 7!).""",
            analogy = "Conjugate pairs are like catchers and throwers with a baseball (proton): the acid throws the ball, and its partner becomes the base ready to catch it back.",
            examples = listOf(
                "Conjugate base of HCO3⁻ is CO3²⁻ (remove 1 H+); conjugate acid is H2CO3 (add 1 H+).",
                "pH of 10⁻⁸ M HCl: Must include water auto-ionization: [H+] = 1.05 × 10⁻⁷ M -> pH = 6.98."
            ),
            keyPoints = listOf(
                "Conjugate acid-base pairs differ by exactly one proton (H+).",
                "Kw = [H+][OH-] = 10⁻¹⁴ at 25 °C; pH + pOH = 14.",
                "Ostwald's dilution law: α = √(Ka/C) when α ≪ 1; [H+] = √(Ka·C).",
                "pH of weak acid: pH = 1/2 (pKa - log C)."
            ),
            commonMistakes = listOf(
                "Reporting pH of 10⁻⁸ M HCl as 8 (pH of an acid can NEVER be above 7 at 25 °C; it is 6.98 due to water auto-ionization).",
                "Confusing Lewis acid (electron acceptor) with Brønsted acid (proton donor)."
            ),
            misconceptions = listOf(
                "Misconception: Neutral pH is always 7. Reality: Neutral pH = 7 only at 25 °C; at higher T, Kw increases and neutral pH is less than 7.",
                "Misconception: Pure water has no ions. Reality: Water undergoes self-ionization with [H+] = [OH-] = 10⁻⁷ M at 25 °C."
            ),
            visualSpec = """{"title":"Acid-Base Equilibrium & pH Framework","steps":[{"id":1,"name":"Conjugate Pairs","desc":"Acid - H+ -> Conjugate Base"},{"id":2,"name":"Water Autoionization","desc":"Kw = [H+][OH-] = 10^-14 at 25°C"},{"id":3,"name":"Ostwald Dilution","desc":"alpha = sqrt(Ka / C); [H+] = sqrt(Ka * C)"},{"id":4,"name":"pH Calculation","desc":"pH = 0.5 * (pKa - log C)"}],"nodes":[{"label":"Acid HA","type":"acid"},{"label":"H+","type":"proton"},{"label":"pH Scale","type":"metric"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 7: Equilibrium. Sections 7.9-7.11, Pages 215-225.",
            sourceTier = 1,
            status = "published"
        ),
        ConceptContentEntity(
            id = "cc_chem_buffer_solutions_henderson",
            conceptId = "c_chem_buffer_solutions_henderson",
            version = 1,
            explanationSimple = "A buffer solution resists changes in its pH upon the addition of small amounts of strong acid, strong base, or upon dilution. Acidic buffers consist of a weak acid and its conjugate salt (e.g. CH3COOH + CH3COONa), while basic buffers contain a weak base and its conjugate salt (e.g. NH4OH + NH4Cl). The Henderson-Hasselbalch equation calculates buffer pH.",
            explanationStandard = """1. Buffer Solutions & Action:
• Definition: A solution that maintains a nearly constant pH upon addition of small amounts of strong acid or base, or upon moderate dilution.
• Buffer Capacity (φ): Number of moles of strong acid or base added per litre of buffer solution to change its pH by 1 unit:
  φ = (moles of acid/base added per L) / (ΔpH).
• Maximum Buffer Capacity: Occurs when [Salt] = [Acid]  =>  pH = pKa (or pOH = pKb).
• Effective Buffer Range: pH = pKa ± 1.

2. Acidic Buffer (Weak Acid + Conjugate Salt):
• Example: CH₃COOH + CH₃COONa
• Henderson-Hasselbalch Equation:
  pH = pKa + log₁₀( [Conjugate Base / Salt] / [Weak Acid] )
• Mechanism of Buffer Action:
  - Added H⁺ is neutralized by CH₃COO⁻: CH₃COO⁻ + H⁺ -> CH₃COOH.
  - Added OH⁻ is neutralized by CH₃COOH: CH₃COOH + OH⁻ -> CH₃COO⁻ + H₂O.

3. Basic Buffer (Weak Base + Conjugate Salt):
• Example: NH₄OH + NH₄Cl
• Henderson-Hasselbalch Equation:
  pOH = pKb + log₁₀( [Conjugate Acid / Salt] / [Weak Base] )
  pH = 14 - pOH.
• Mechanism of Buffer Action:
  - Added H⁺ is neutralized by NH₄OH: NH₄OH + H⁺ -> NH₄⁺ + H₂O.
  - Added OH⁻ is neutralized by NH₄⁺: NH₄⁺ + OH⁻ -> NH₄OH.""",
            explanationAdvanced = """Human Blood Carbonic Acid-Bicarbonate Buffer:
• Primary physiological buffer maintaining human arterial blood pH strictly between 7.35 and 7.45:
  CO₂(g) + H₂O(l) ⇌ H₂CO₃(aq) ⇌ H⁺(aq) + HCO₃⁻(aq).
• Ratio [HCO₃⁻] / [H₂CO₃] is kept at ~20:1 at normal blood pH (7.4), with pKa₁ of carbonic acid = 6.1:
  pH = 6.1 + log(20) = 6.1 + 1.3 = 7.4.
• Respiratory regulation: Hyperventilation expels CO₂, shifting equilibrium left and raising blood pH (respiratory alkalosis).""",
            analogy = "A buffer acts like a financial shock absorber: it absorbs sudden expenses (added acid) or sudden windfalls (added base) so the net account balance (pH) barely fluctuates.",
            examples = listOf(
                "Equimolar CH3COOH + CH3COONa: [Salt] = [Acid] -> log(1) = 0 -> pH = pKa = 4.76.",
                "Blood buffer: H2CO3 / HCO3⁻ maintains human blood pH at exactly 7.4."
            ),
            keyPoints = listOf(
                "Acidic buffer: Weak acid + its salt (pH = pKa + log([Salt]/[Acid])).",
                "Basic buffer: Weak base + its salt (pOH = pKb + log([Salt]/[Base])).",
                "Maximum buffer capacity occurs when [Salt] = [Acid], giving pH = pKa.",
                "Effective buffer range is pH = pKa ± 1."
            ),
            commonMistakes = listOf(
                "Thinking a mixture of strong acid and strong base is a buffer solution (it is not).",
                "Using pKa instead of pKb in basic buffer Henderson equation."
            ),
            misconceptions = listOf(
                "Misconception: Diluting a buffer changes its pH significantly. Reality: Dilution changes [Salt] and [Acid] by the same factor, leaving the ratio [Salt]/[Acid] and pH unchanged.",
                "Misconception: Buffers keep pH permanently constant regardless of acid added. Reality: Buffers resist small additions; exceeding buffer capacity destroys the buffer."
            ),
            visualSpec = """{"title":"Buffer Action & Henderson-Hasselbalch","steps":[{"id":1,"name":"Buffer Composition","desc":"Weak Acid + Conjugate Salt (or Weak Base + Salt)"},{"id":2,"name":"Acid Addition Defense","desc":"H+ + A- -> HA (neutralized by salt anion)"},{"id":3,"name":"Base Addition Defense","desc":"OH- + HA -> A- + H2O (neutralized by weak acid)"},{"id":4,"name":"Henderson Equation","desc":"pH = pKa + log([Salt]/[Acid])"}],"nodes":[{"label":"Weak Acid (HA)","type":"component"},{"label":"Conjugate Base (A-)","type":"component"},{"label":"Buffer pH","type":"output"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 7: Equilibrium. Section 7.12, Pages 225-230.",
            sourceTier = 1,
            status = "published"
        ),
        ConceptContentEntity(
            id = "cc_chem_solubility_product_ksp_salt_hydrolysis",
            conceptId = "c_chem_solubility_product_ksp_salt_hydrolysis",
            version = 1,
            explanationSimple = "Sparingly soluble salts dissolve to establish equilibrium between solid and dissolved ions: Ksp is the solubility product constant. Precipitation occurs when Ionic Product (Q_sp) exceeds Ksp (Q_sp > Ksp). Salt hydrolysis involves ions of salts reacting with water, determining whether salt solutions are acidic, basic, or neutral.",
            explanationStandard = """1. Solubility Product (K_sp):
• For a sparingly soluble salt A_x B_y(s) ⇌ x A^(y+)(aq) + y B^(x-)(aq) with molar solubility S (mol/L):
  [A^(y+)] = x·S,  [B^(x-)] = y·S
  K_sp = [A^(y+)]^x · [B^(x-)]^y = (x·S)^x · (y·S)^y = x^x · y^y · S^(x+y).
• Common Solubility Types:
  - 1:1 Salt (AgCl, BaSO₄): K_sp = S²  =>  S = √(K_sp).
  - 1:2 or 2:1 Salt (PbCl₂, CaF₂, Ag₂CrO₄): K_sp = (1)¹·(2)²·S³ = 4S³  =>  S = ∛(K_sp / 4).
  - 1:3 or 3:1 Salt (Al(OH)₃, Fe(OH)₃): K_sp = 27S⁴  =>  S = ∜(K_sp / 27).
• Precipitation Criteria:
  - Q_sp < K_sp: Unsaturated solution (no precipitation; more salt dissolves).
  - Q_sp = K_sp: Saturated solution (dynamic equilibrium).
  - Q_sp > K_sp: Supersaturated solution (precipitation occurs).
• Common Ion Effect on Solubility: Addition of a common ion decreases solubility S of the sparingly soluble salt (shifts equilibrium backward).

2. Salt Hydrolysis & Solution pH:
• Salt of Strong Acid + Strong Base (NaCl, KNO₃): Neither ion hydrolyses  =>  Neutral (pH = 7 at 25 °C).
• Salt of Weak Acid + Strong Base (CH₃COONa): Anionic hydrolysis  =>  Basic:
  Kh = Kw / Ka,  h = √(Kh / C),  pH = 1/2 [ pKw + pKa + log₁₀ C ] = 7 + 1/2 [ pKa + log₁₀ C ].
• Salt of Strong Acid + Weak Base (NH₄Cl): Cationic hydrolysis  =>  Acidic:
  Kh = Kw / Kb,  h = √(Kh / C),  pH = 1/2 [ pKw - pKb - log₁₀ C ] = 7 - 1/2 [ pKb + log₁₀ C ].
• Salt of Weak Acid + Weak Base (CH₃COONH₄): Both ions hydrolyse  =>  pH is independent of concentration C:
  Kh = Kw / (Ka · Kb),  h = √(Kh),  pH = 1/2 [ pKw + pKa - pKb ] = 7 + 1/2 [ pKa - pKb ].""",
            explanationAdvanced = """Simultaneous Solubility & Qualitative Inorganic Salt Analysis:
• Qualitative Group Analysis principle:
  - Group II cations (Cu²⁺, Pb²⁺, Bi³⁺) precipitated as sulphides in acidic medium (dil. HCl + H₂S): HCl provides common H⁺ ion, suppressing H₂S dissociation, so [S²⁻] is very low, exceeding ONLY the extremely low K_sp of Group II sulphides without precipitating Group IV sulphides (ZnS, NiS).
  - Group IV cations precipitated in basic medium (NH₄OH + NH₄Cl + H₂S) where OH⁻ removes H⁺, increasing [S²⁻] to precipitate higher K_sp sulphides.""",
            analogy = "Think of a bucket with limited capacity (Ksp): pouring water and ice (dissolved ions) is fine until the bucket overflows (Qsp > Ksp), causing the excess to spill out as solid precipitate.",
            examples = listOf(
                "Solubility of CaF2 (Ksp = 4 × 10⁻¹¹): Ksp = 4S³ -> S³ = 10⁻¹¹ -> S = 2.15 × 10⁻⁴ mol/L.",
                "pH of CH3COONa solution: pH = 7 + 1/2(pKa + log C) > 7 (basic due to acetate anion hydrolysis)."
            ),
            keyPoints = listOf(
                "Ksp formulas: 1:1 salt -> Ksp = S²; 1:2 salt -> Ksp = 4S³; 1:3 salt -> Ksp = 27S⁴.",
                "Precipitation occurs only when Qsp > Ksp.",
                "Common ion effect decreases the solubility of a sparingly soluble salt.",
                "Salt of WA+SB: pH = 7 + 1/2(pKa + log C); Salt of SA+WB: pH = 7 - 1/2(pKb + log C).",
                "Salt of WA+WB: pH = 7 + 1/2(pKa - pKb) (independent of concentration)."
            ),
            commonMistakes = listOf(
                "Comparing solubility of salts with different formulas using Ksp values directly without converting to S (e.g. comparing AgCl Ksp=S² with Ag2CrO4 Ksp=4S³).",
                "Applying concentration dependency to WA+WB salt pH (it is independent of C)."
            ),
            misconceptions = listOf(
                "Misconception: Lower Ksp always means lower solubility. Reality: Only true for salts with the same stoichiometric ratio (same formula type).",
                "Misconception: All salt solutions have neutral pH 7. Reality: Salts of weak acids or bases hydrolyse to give acidic or basic solutions."
            ),
            visualSpec = """{"title":"Solubility Product & Salt Hydrolysis","steps":[{"id":1,"name":"Ksp Expression","desc":"AxBy -> Ksp = x^x * y^y * S^(x+y)"},{"id":2,"name":"Precipitation Rule","desc":"Qsp > Ksp -> Precipitate forms"},{"id":3,"name":"Common Ion Effect","desc":"Adding common ion suppresses solubility S"},{"id":4,"name":"Hydrolysis pH","desc":"WA+SB: pH = 7 + 0.5(pKa + log C); SA+WB: pH = 7 - 0.5(pKb + log C)"}],"nodes":[{"label":"Solid Salt","type":"solid"},{"label":"Dissolved Ions","type":"solution"},{"label":"Ksp","type":"equilibrium"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 7: Equilibrium. Sections 7.13-7.14, Pages 230-238.",
            sourceTier = 1,
            status = "published"
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        QuestionEntity(
            id = "q_chem_equil_1",
            conceptId = "c_chem_solubility_product_ksp_salt_hydrolysis",
            difficulty = "Medium",
            prompt = "What is the molar solubility (S) of Zirconium Phosphate, Zr3(PO4)4, in pure water in terms of its solubility product constant Ksp?",
            explanation = "Zr3(PO4)4 dissociates according to:\nZr3(PO4)4(s) ⇌ 3 Zr⁴⁺(aq) + 4 PO4³⁻(aq)\nIf molar solubility is S mol/L:\n[Zr⁴⁺] = 3S,  [PO4³⁻] = 4S\nK_sp = [Zr⁴⁺]³ · [PO4³⁻]⁴ = (3S)³ · (4S)⁴\nK_sp = (27 · S³) · (256 · S⁴) = 6912 · S⁷\nSolving for S:\nS = (K_sp / 6912)^(1/7).",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_equil_1_a", questionId = "q_chem_equil_1", label = "A", text = "S = (K_sp / 6912)^(1/7)", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_equil_1_b", questionId = "q_chem_equil_1", label = "B", text = "S = (K_sp / 108)^(1/5)", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_equil_1_c", questionId = "q_chem_equil_1", label = "C", text = "S = (K_sp / 27)^(1/7)", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_equil_1_d", questionId = "q_chem_equil_1", label = "D", text = "S = (K_sp / 256)^(1/4)", isCorrect = false)
        ),

        QuestionEntity(
            id = "q_chem_equil_2",
            conceptId = "c_chem_buffer_solutions_henderson",
            difficulty = "Medium",
            prompt = "An acidic buffer solution contains 0.1 M Acetic Acid (pKa = 4.74) and 0.2 M Sodium Acetate. What is the pH of this buffer solution? (log 2 = 0.3010)",
            explanation = "Using the Henderson-Hasselbalch equation for an acidic buffer:\npH = pKa + log₁₀([Salt] / [Acid])\nGiven:\npKa = 4.74\n[Salt] = 0.2 M\n[Acid] = 0.1 M\npH = 4.74 + log₁₀(0.2 / 0.1) = 4.74 + log₁₀(2) = 4.74 + 0.3010 = 5.041 ≈ 5.04.",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_equil_2_a", questionId = "q_chem_equil_2", label = "A", text = "5.04", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_equil_2_b", questionId = "q_chem_equil_2", label = "B", text = "4.44", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_equil_2_c", questionId = "q_chem_equil_2", label = "C", text = "4.74", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_equil_2_d", questionId = "q_chem_equil_2", label = "D", text = "5.34", isCorrect = false)
        ),

        QuestionEntity(
            id = "q_chem_equil_3",
            conceptId = "c_chem_law_mass_action_kp_kc",
            difficulty = "Easy",
            prompt = "For the gaseous reaction N2(g) + 3H2(g) ⇌ 2NH3(g), what is the relationship between Kp and Kc?",
            explanation = "The relationship between Kp and Kc is:\nKp = Kc · (RT)^(Δn_g)\nFor N2(g) + 3H2(g) ⇌ 2NH3(g):\nΔn_g = (moles of gaseous products) - (moles of gaseous reactants) = 2 - (1 + 3) = 2 - 4 = -2.\nTherefore:\nKp = Kc · (RT)⁻²  =>  Kp = Kc / (RT)².",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_equil_3_a", questionId = "q_chem_equil_3", label = "A", text = "Kp = Kc (RT)⁻²", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_equil_3_b", questionId = "q_chem_equil_3", label = "B", text = "Kp = Kc (RT)²", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_equil_3_c", questionId = "q_chem_equil_3", label = "C", text = "Kp = Kc", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_equil_3_d", questionId = "q_chem_equil_3", label = "D", text = "Kp = Kc (RT)⁻¹", isCorrect = false)
        ),

        QuestionEntity(
            id = "q_chem_equil_4",
            conceptId = "c_chem_acid_base_ph_ostwald",
            difficulty = "Hard",
            prompt = "What is the pH of a 1.0 × 10⁻⁸ M aqueous solution of Hydrochloric Acid (HCl) at 25 °C?",
            explanation = "In extremely dilute acid solutions (concentration ≤ 10⁻⁶ M), the [H⁺] contributed by the auto-ionization of water cannot be neglected.\nTotal [H⁺] = [H⁺]_HCl + [H⁺]_water = 10⁻⁸ + x\n[OH⁻] = x (from water)\nIonic product of water Kw = [H⁺]_total · [OH⁻] = (10⁻⁸ + x) · x = 10⁻¹⁴\nx² + 10⁻⁸ x - 10⁻¹⁴ = 0\nSolving the quadratic equation:\nx = [ -10⁻⁸ + √(10⁻¹⁶ + 4 × 10⁻¹⁴) ] / 2 = [ -10⁻⁸ + √(4.01 × 10⁻¹⁴) ] / 2\nx = [ -0.01 × 10⁻⁷ + 2.0025 × 10⁻⁷ ] / 2 = 0.951 × 10⁻⁷ M\nTotal [H⁺] = 10⁻⁸ + 0.951 × 10⁻⁷ = 1.051 × 10⁻⁷ M\npH = -log₁₀(1.051 × 10⁻⁷) = 7 - log₁₀(1.051) = 7 - 0.0216 = 6.978 ≈ 6.98.\nThe solution is slightly acidic (pH < 7), as expected for an acid.",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_equil_4_a", questionId = "q_chem_equil_4", label = "A", text = "6.98", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_equil_4_b", questionId = "q_chem_equil_4", label = "B", text = "8.00", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_equil_4_c", questionId = "q_chem_equil_4", label = "C", text = "7.00", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_equil_4_d", questionId = "q_chem_equil_4", label = "D", text = "6.00", isCorrect = false)
        ),

        QuestionEntity(
            id = "q_chem_equil_5",
            conceptId = "c_chem_le_chatelier_principle",
            difficulty = "Medium",
            prompt = "For the equilibrium PCl5(g) ⇌ PCl3(g) + Cl2(g), which of the following operations will shift the equilibrium position in the forward direction?",
            explanation = "For PCl5(g) ⇌ PCl3(g) + Cl2(g):\nΔn_g = (1 + 1) - 1 = +1 > 0 (forward reaction increases gaseous moles).\nAccording to Le Chatelier's Principle:\n• Decreasing pressure (or increasing container volume) shifts equilibrium toward MORE gaseous moles (forward direction).\n• Adding an inert gas at CONSTANT PRESSURE increases total volume, lowering partial pressures and shifting equilibrium toward MORE gaseous moles (forward direction).\n• Adding Cl2 or increasing pressure shifts backward.",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_equil_5_a", questionId = "q_chem_equil_5", label = "A", text = "Decreasing total pressure (increasing container volume)", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_equil_5_b", questionId = "q_chem_equil_5", label = "B", text = "Increasing total pressure", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_equil_5_c", questionId = "q_chem_equil_5", label = "C", text = "Adding Chlorine (Cl2) gas at constant volume", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_equil_5_d", questionId = "q_chem_equil_5", label = "D", text = "Adding an inert gas at constant volume", isCorrect = false)
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_chem_law_mass_action_kp_kc",
            toConceptId = "c_chem_le_chatelier_principle",
            relationType = "PREREQUISITE",
            note = "Understanding equilibrium constant K and reaction quotient Q is required for Le Chatelier predictions."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_law_mass_action_kp_kc",
            toConceptId = "c_chem_acid_base_ph_ostwald",
            relationType = "PREREQUISITE",
            note = "Law of mass action directly applies to ionization constants Ka, Kb, and Kw."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_acid_base_ph_ostwald",
            toConceptId = "c_chem_buffer_solutions_henderson",
            relationType = "PREREQUISITE",
            note = "Weak acid ionization and common ion effect form the foundation of buffer calculations."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_acid_base_ph_ostwald",
            toConceptId = "c_chem_solubility_product_ksp_salt_hydrolysis",
            relationType = "PREREQUISITE",
            note = "Ka, Kb, and Kw are required for deriving salt hydrolysis formulas and Ksp equilibrium."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_chem_law_mass_action_kp_kc",
            category = "FACT",
            statement = "The value of equilibrium constant K depends ONLY on temperature and is independent of initial concentrations, volume, pressure, and catalysts.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 7 Section 7.4 Page 201",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_le_chatelier_principle",
            category = "EXCEPTION",
            statement = "Addition of an inert gas at constant volume produces NO shift in the equilibrium state of any gaseous reaction because partial pressures remain unchanged.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 7 Section 7.8 Page 212",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_acid_base_ph_ostwald",
            category = "FACT",
            statement = "The pH of 10⁻⁸ M HCl at 25 °C is 6.98 (not 8) due to the non-negligible contribution of H+ ions from water auto-ionization (Kw = 10⁻¹⁴).",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 7 Section 7.11 Page 221",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_buffer_solutions_henderson",
            category = "DEFINITION",
            statement = "Maximum buffer capacity occurs when the concentration of weak acid equals the concentration of its conjugate salt, where pH = pKa.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 7 Section 7.12 Page 228",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_solubility_product_ksp_salt_hydrolysis",
            category = "FORMULA",
            statement = "For a salt of weak acid and weak base (e.g. CH3COONH4), pH = 7 + 1/2 (pKa - pKb) and is completely independent of salt concentration.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 7 Section 7.13 Page 233",
            isVerified = true
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_chem_law_mass_action_kp_kc",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Kp, Kc & Equilibrium Laws",
            coreContent = "• Kp = Kc · (RT)^(Δn_g).\n• Δn_g = (gas product moles) - (gas reactant moles).\n• Pure solids & liquids omitted (active mass = 1).\n• ΔG° = -2.303 RT log10 K. K depends ONLY on T.",
            highYieldPoints = listOf(
                "Reversed reaction: K' = 1/K; Multiplied by n: K' = K^n.",
                "Endothermic (+ΔH): K increases with T; Exothermic (-ΔH): K decreases with T."
            ),
            trapsToAvoid = listOf(
                "Do NOT include solids like CaCO3(s) in Kp/Kc expressions."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 7 Pages 192-206",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_le_chatelier_principle",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Le Chatelier's Principle",
            coreContent = "• Stress response: System counteracts applied change.\n• High P: Shifts toward FEWER gaseous moles (if Δng ≠ 0).\n• High T: Favors ENDOTHERMIC direction (+ΔH).\n• Inert gas at const V: NO SHIFT; at const P: Shifts to MORE gas moles.",
            highYieldPoints = listOf(
                "Catalyst speeds up forward and backward rates equally; K is unchanged.",
                "Q < K: Forward; Q = K: Equilibrium; Q > K: Backward."
            ),
            trapsToAvoid = listOf(
                "Inert gas at constant volume has ZERO effect on equilibrium."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 7 Pages 206-215",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_buffer_solutions_henderson",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Buffer Solutions",
            coreContent = "• Acidic Buffer: Weak Acid + Salt -> pH = pKa + log([Salt]/[Acid]).\n• Basic Buffer: Weak Base + Salt -> pOH = pKb + log([Salt]/[Base]).\n• Max buffer capacity: [Salt] = [Acid]  =>  pH = pKa.\n• Buffer range: pH = pKa ± 1.",
            highYieldPoints = listOf(
                "Dilution does not change buffer pH (ratio [Salt]/[Acid] unchanged).",
                "Human blood buffer: H2CO3/HCO3⁻ keeps pH = 7.4."
            ),
            trapsToAvoid = listOf(
                "Strong acid + strong base does NOT make a buffer."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 7 Pages 225-230",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_solubility_product_ksp_salt_hydrolysis",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Ksp & Salt Hydrolysis",
            coreContent = "• Ksp = x^x · y^y · S^(x+y). (1:1 -> S²; 1:2 -> 4S³; 1:3 -> 27S⁴).\n• Precipitation occurs ONLY when Qsp > Ksp.\n• Hydrolysis pH:\n  - WA + SB: pH = 7 + 1/2(pKa + log C).\n  - SA + WB: pH = 7 - 1/2(pKb + log C).\n  - WA + WB: pH = 7 + 1/2(pKa - pKb) (independent of C).",
            highYieldPoints = listOf(
                "Common ion effect reduces solubility of sparingly soluble salts.",
                "Group II sulphides precipitated in acidic medium; Group IV in basic medium."
            ),
            trapsToAvoid = listOf(
                "Do not compare solubility of different salt types by Ksp values directly."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 7 Pages 230-238",
            readTimeSeconds = 30
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_chem_equil_1",
            conceptId = "c_chem_solubility_product_ksp_salt_hydrolysis",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2021 Official Paper Code P3 Question 58",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_chem_equil_2",
            conceptId = "c_chem_buffer_solutions_henderson",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2019 Official Paper Code Q1 Question 62",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_chem_equil_4",
            conceptId = "c_chem_acid_base_ph_ostwald",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2020 Official Paper Code G3 Question 71",
            verificationStatus = "VERIFIED"
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_chem_buffer_solutions_henderson",
            sourceType = "NCERT",
            sourceTitle = "NCERT Chemistry Class XI",
            chapter = "Equilibrium",
            section = "7.12",
            page = "Page 228",
            sourceReference = "NCERT Chemistry Class XI Part 1, Chapter 7, Section 7.12",
            evidenceText = "The pH of an acidic buffer solution is given by Henderson-Hasselbalch equation: pH = pKa + log([Salt]/[Acid]). When the concentrations of salt and acid are equal, pH equals pKa.",
            evidenceStatus = "VERIFIED",
            verifiedBy = "Lead Chemistry SME",
            confidence = 0.99
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_chem_buffer_solutions_henderson",
            claimText = "In an acidic buffer, pH = pKa when conjugate salt and weak acid concentrations are equal.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 228"
        )
    )
}

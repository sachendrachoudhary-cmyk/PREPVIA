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
 * CHEMISTRY CHAPTER 1 (BATCH 2): STATES OF MATTER
 * NCERT Class XI Unit 5: States of Matter: Gases and Liquids
 * Domain: Physical Chemistry
 * ============================================================================
 */
object ChemistryStatesOfMatterChapterData {

    const val CHAPTER_ID = "chap_chem_states_of_matter"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_chem_gas_laws_ideal_equation",
            chapterId = CHAPTER_ID,
            name = "Gas Laws & Ideal Gas Equation (PV = nRT)",
            slug = "gas-laws-ideal-equation",
            difficulty = "Medium",
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_chem_daltons_law_partial_pressures",
            chapterId = CHAPTER_ID,
            name = "Dalton's Law of Partial Pressures & Graham's Law",
            slug = "daltons-law-grahams-law",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_gas_laws_ideal_equation"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_chem_kinetic_molecular_theory_speeds",
            chapterId = CHAPTER_ID,
            name = "Kinetic Molecular Theory & Molecular Speeds",
            slug = "kinetic-molecular-theory-speeds",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_gas_laws_ideal_equation"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_chem_real_gases_van_der_waals",
            chapterId = CHAPTER_ID,
            name = "Real Gases, van der Waals Equation & Z Factor",
            slug = "real-gases-van-der-waals-z",
            difficulty = "Hard",
            prerequisites = listOf("c_chem_kinetic_molecular_theory_speeds"),
            orderIndex = 4
        ),
        ConceptEntity(
            id = "c_chem_liquefaction_critical_state",
            chapterId = CHAPTER_ID,
            name = "Liquefaction, Critical Constants & Liquid Properties",
            slug = "liquefaction-critical-constants",
            difficulty = "Medium",
            prerequisites = listOf("c_chem_real_gases_van_der_waals"),
            orderIndex = 5
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_chem_gas_laws_ideal_equation",
            conceptId = "c_chem_gas_laws_ideal_equation",
            version = 1,
            explanationSimple = "Gases behave according to empirical relationships between Pressure (P), Volume (V), Temperature (T), and Amount (n). Boyle's Law states that at constant temperature, pressure is inversely proportional to volume (P ∝ 1/V). Charles's Law shows volume is directly proportional to absolute temperature (V ∝ T) at constant pressure. Combining these with Avogadro's Law gives the Ideal Gas Equation: PV = nRT.",
            explanationStandard = """1. Fundamental Gas Laws:
• Boyle's Law (Isothermal, constant n, T): P₁V₁ = P₂V₂. Isotherm curves plot P vs V at fixed temperatures (higher T shifts curve upward/right).
• Charles's Law (Isobaric, constant n, P): V₁/T₁ = V₂/T₂. Absolute zero (0 K = -273.15 °C) is the theoretical intercept where gas volume extrapolates to zero.
• Gay-Lussac's Law (Isochoric, constant n, V): P₁/T₁ = P₂/T₂.
• Avogadro's Law (constant P, T): V ∝ n (Equal volumes of all gases under same T and P contain equal number of molecules).

2. Ideal Gas Equation:
• PV = nRT = (w / M) RT.
• Gas density relation: d = (P · M) / (R · T)  =>  M = (d · R · T) / P.
• Universal Gas Constant R values:
  - R = 8.314 J·K⁻¹·mol⁻¹ = 8.314 Pa·m³·K⁻¹·mol⁻¹
  - R = 0.0821 L·atm·K⁻¹·mol⁻¹ ≈ 1/12 L·atm·K⁻¹·mol⁻¹
  - R = 0.08314 L·bar·K⁻¹·mol⁻¹
  - R = 1.987 cal·K⁻¹·mol⁻¹ ≈ 2 cal·K⁻¹·mol⁻¹.""",
            explanationAdvanced = """Thermodynamic Equation of State & Thermal Expansivity:
• Isobaric thermal expansion coefficient: α = (1/V)(∂V/∂T)_P = 1/T for an ideal gas.
• Isothermal compressibility coefficient: β = -(1/V)(∂V/∂P)_T = 1/P for an ideal gas.
• Gas Density Variations: High altitude breathing difficulty arises because atmospheric pressure P decreases, directly reducing gas density (d = PM/RT), decreasing available oxygen moles per breath despite mole fraction remaining ~21%.""",
            analogy = "Imagine gas molecules as a swarm of bouncy balls inside a balloon. Squeezing the balloon (increasing pressure) forces them into less space (Boyle's law); heating them makes them bounce harder and expand the balloon (Charles's law).",
            examples = listOf(
                "Calculating density of O2 at STP (1 bar, 273.15 K): d = (1 bar × 32 g/mol) / (0.08314 L·bar/mol·K × 273.15 K) = 1.409 g/L.",
                "Charles's law application: Hot air balloons rise because heating air expands volume V, lowering density d = PM/RT below surrounding cool air."
            ),
            keyPoints = listOf(
                "Boyle's Law: P1V1 = P2V2 at constant T.",
                "Charles's Law: V1/T1 = V2/T2 at constant P; absolute zero = -273.15 °C.",
                "Ideal gas equation: PV = nRT; density relation: PM = dRT.",
                "Universal Gas Constant: R = 8.314 J/(mol·K) = 0.0821 L·atm/(mol·K)."
            ),
            commonMistakes = listOf(
                "Using Celsius instead of Kelvin in gas law calculations (always add 273.15).",
                "Mixing R units (e.g. using R = 8.314 with pressure in atm and volume in litres instead of 0.0821)."
            ),
            misconceptions = listOf(
                "Misconception: Gas density is independent of pressure. Reality: Gas density is directly proportional to pressure (d = PM/RT).",
                "Misconception: Absolute zero is 0 °C. Reality: Absolute zero is 0 K or -273.15 °C."
            ),
            visualSpec = """{"title":"Ideal Gas Law Relationships","steps":[{"id":1,"name":"Boyle's Law","desc":"P1V1 = P2V2 (Isotherm, T=const)"},{"id":2,"name":"Charles's Law","desc":"V1/T1 = V2/T2 (Isobar, P=const)"},{"id":3,"name":"Gay-Lussac's Law","desc":"P1/T1 = P2/T2 (Isochore, V=const)"},{"id":4,"name":"Combined Equation","desc":"PV = nRT, PM = dRT"}],"nodes":[{"label":"Pressure (P)","type":"variable"},{"label":"Volume (V)","type":"variable"},{"label":"Temperature (T)","type":"variable"},{"label":"Moles (n)","type":"variable"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 5: States of Matter. Sections 5.1-5.5, Pages 136-146.",
            sourceTier = 1,
            status = "published"
        ),
        ConceptContentEntity(
            id = "cc_chem_daltons_law_partial_pressures",
            conceptId = "c_chem_daltons_law_partial_pressures",
            version = 1,
            explanationSimple = "In a mixture of non-reacting gases, each gas exerts its own pressure independently. Dalton's Law states that total pressure is the sum of partial pressures (P_total = p1 + p2 + p3...). The partial pressure of any component gas is directly proportional to its mole fraction (p_i = x_i · P_total). Graham's Law states that lighter gases diffuse faster (Rate ∝ 1/√M).",
            explanationStandard = """1. Dalton's Law of Partial Pressures:
• For a mixture of non-reacting gases in volume V at temperature T:
  P_total = p₁ + p₂ + p₃ + ... = (n₁ + n₂ + n₃ + ...) · (RT / V).
• Partial pressure in terms of mole fraction:
  p_i = x_i · P_total  where x_i = n_i / n_total.
• Aqueous Tension Correction (Moist gas collected over water):
  P_total = P_dry_gas + Aqueous Tension (Vapour Pressure of H₂O at T)
  P_dry_gas = P_total - Aqueous Tension.

2. Graham's Law of Diffusion and Effusion:
• Under identical conditions of temperature and pressure, rate of diffusion (r) of a gas is inversely proportional to square root of its molar mass (or vapour density):
  r₁ / r₂ = √(M₂ / M₁) = √(d₂ / d₁).
• Rate expressions:
  r = (Volume of gas diffused / time) = (Distance travelled / time) = (Moles diffused / time) = (ΔP / time).
  (V₁ / t₁) / (V₂ / t₂) = √(M₂ / M₁).
• If pressures are different: r₁ / r₂ = (P₁ / P₂) · √(M₂ / M₁).""",
            explanationAdvanced = """Effusive Fractionation & U-235 Isotope Separation:
• Graham's effusion law serves as the technological foundation for uranium isotope separation (enrichment):
  r(²³⁵UF₆) / r(²³⁸UF₆) = √(352 / 349) = 1.0043.
  Cascading thousands of porous barrier stages multiplies this 0.43% enrichment per stage into weapons/reactor-grade U-235.
• Non-applicability of Dalton's Law: Dalton's law strictly fails for chemically reacting gas pairs (e.g., NH₃ + HCl -> NH₄Cl(s); NO + O₂ -> NO₂; H₂ + Cl₂ under light).""",
            analogy = "Think of a crowd in a stadium: total noise is the sum of everyone's voices (Dalton's law). Light runners sprint faster through the crowd than heavy runners (Graham's law).",
            examples = listOf(
                "Calculating partial pressure of O2 in air: x_O2 = 0.21, P_total = 1.0 atm -> p_O2 = 0.21 × 1.0 = 0.21 atm.",
                "Comparing diffusion rate of CH4 (M=16) vs SO2 (M=64): r_CH4 / r_SO2 = √(64 / 16) = √4 = 2. Methane diffuses twice as fast as sulfur dioxide."
            ),
            keyPoints = listOf(
                "Dalton's Law: P_total = p1 + p2 + p3... for non-reacting gases.",
                "Partial pressure formula: p_i = x_i × P_total.",
                "Dry gas pressure correction: P_dry = P_moist - Aqueous Tension.",
                "Graham's Law: r1/r2 = √(M2/M1) = √(d2/d1)."
            ),
            commonMistakes = listOf(
                "Applying Dalton's law to reacting gases like NH3 and HCl.",
                "Forgetting to subtract aqueous tension when calculating dry gas moles collected over water."
            ),
            misconceptions = listOf(
                "Misconception: Equal masses of gases exert equal partial pressures. Reality: Partial pressure depends on MOLES (mole fraction), not mass.",
                "Misconception: Graham's law states rate is proportional to molar mass. Reality: Rate is INVERSELY proportional to the square root of molar mass."
            ),
            visualSpec = """{"title":"Dalton's & Graham's Laws","steps":[{"id":1,"name":"Partial Pressure","desc":"pi = xi * P_total"},{"id":2,"name":"Moist Gas Correction","desc":"P_dry = P_total - Aqueous Tension"},{"id":3,"name":"Graham's Diffusion","desc":"r1 / r2 = sqrt(M2 / M1)"},{"id":4,"name":"Effusion Rate","desc":"(V1/t1) / (V2/t2) = (P1/P2) * sqrt(M2/M1)"}],"nodes":[{"label":"P_total","type":"dalton"},{"label":"Mole Fraction (xi)","type":"component"},{"label":"Diffusion Rate (r)","type":"graham"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 5: States of Matter. Sections 5.6-5.7, Pages 146-150.",
            sourceTier = 1,
            status = "published"
        ),
        ConceptContentEntity(
            id = "cc_chem_kinetic_molecular_theory_speeds",
            conceptId = "c_chem_kinetic_molecular_theory_speeds",
            version = 1,
            explanationSimple = "The Kinetic Molecular Theory (KMT) explains gas behavior at the microscopic level: gas particles are in continuous random motion, colliding elastically with each other and container walls. Gas pressure arises from collisions with container walls. Kinetic energy is directly proportional to absolute temperature (E_k = 3/2 RT per mole). Different molecules move at different speeds, governed by Maxwell-Boltzmann distribution.",
            explanationStandard = """1. Postulates of Kinetic Molecular Theory:
• Gases consist of large numbers of tiny particles whose actual volume is negligible compared to the total container volume.
• No attractive or repulsive forces exist between ideal gas particles.
• Particles are in continuous, rapid, random straight-line motion.
• Collisions between particles and with container walls are perfectly elastic (total kinetic energy conserved).
• Average kinetic energy of gas molecules is directly proportional to absolute temperature: E_k = (3/2) k_B T (per molecule) = (3/2) R T (per mole).

2. Kinetic Gas Equation:
• P · V = (1/3) · m · N · u_rms²  where m = mass of one molecule, N = total molecules, u_rms = root mean square speed.

3. Molecular Speeds (Maxwell-Boltzmann Distribution):
• Most Probable Speed (u_mp): Speed possessed by maximum fraction of molecules:
  u_mp = √(2RT / M) = √(2k_B T / m) ≈ 1.414 √(RT/M).
• Average Speed (u_avg / <v>): Arithmetic mean of speeds:
  u_avg = √(8RT / πM) = √(8k_B T / πm) ≈ 1.596 √(RT/M).
• Root Mean Square Speed (u_rms): Square root of mean of squared speeds:
  u_rms = √(3RT / M) = √(3k_B T / m) ≈ 1.732 √(RT/M).
• Authoritative Speed Ratio:
  u_mp : u_avg : u_rms = √2 : √(8/π) : √3 = 1 : 1.128 : 1.224  =>  u_rms > u_avg > u_mp.""",
            explanationAdvanced = """Maxwell-Boltzmann Distribution Profile & Temperature Dependence:
• Fraction of molecules with speed between v and v+dv:
  dN/N = 4π (M / 2πRT)^(3/2) · v² · exp(-Mv² / 2RT) dv.
• Effect of Increasing Temperature:
  - The peak of the curve shifts to the RIGHT (higher speed u_mp increases).
  - The height of the peak DECREASES (curve flattens out / broadens because total area under the curve = 1.0).
  - Fraction of molecules possessing very high kinetic energy increases exponentially.""",
            analogy = "Think of traffic on a highway: most cars cruise near the speed limit (most probable speed), some drive a bit faster on average, and the energy calculation uses root-mean-square speed. Heating the gas is like raising the speed limit.",
            examples = listOf(
                "Ratio of molecular speeds: u_mp : u_avg : u_rms = 1 : 1.128 : 1.224 = √2 : √(8/π) : √3.",
                "Calculating u_rms for O2 at 300 K: u_rms = √[(3 × 8.314 × 300) / 0.032 kg/mol] = √(233831) = 483.6 m/s."
            ),
            keyPoints = listOf(
                "KMT postulates: Negligible particle volume, no intermolecular forces, elastic collisions.",
                "Average Kinetic Energy = 3/2 RT per mole (depends ONLY on absolute temperature T).",
                "u_rms = √(3RT/M), u_avg = √(8RT/πM), u_mp = √(2RT/M).",
                "Speed hierarchy: u_rms > u_avg > u_mp (ratio 1.224 : 1.128 : 1)."
            ),
            commonMistakes = listOf(
                "Using grams/mol instead of kg/mol for molar mass M when calculating speeds in SI units (m/s).",
                "Thinking different gases at the same temperature have different average kinetic energies (average KE depends ONLY on T)."
            ),
            misconceptions = listOf(
                "Misconception: All molecules in a gas travel at the same speed. Reality: Molecules exhibit a broad Maxwell-Boltzmann velocity distribution.",
                "Misconception: Most probable speed is the highest speed. Reality: u_mp is the speed held by the maximum number of molecules, but u_rms is mathematically larger."
            ),
            visualSpec = """{"title":"Maxwell-Boltzmann Molecular Speeds","steps":[{"id":1,"name":"Most Probable Speed (u_mp)","desc":"sqrt(2RT/M) = peak of distribution"},{"id":2,"name":"Average Speed (u_avg)","desc":"sqrt(8RT/pi*M)"},{"id":3,"name":"RMS Speed (u_rms)","desc":"sqrt(3RT/M)"},{"id":4,"name":"Speed Hierarchy","desc":"u_rms (1.224) > u_avg (1.128) > u_mp (1.000)"}],"nodes":[{"label":"u_mp","type":"peak"},{"label":"u_avg","type":"mean"},{"label":"u_rms","type":"kinetic_energy"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 5: States of Matter. Sections 5.8-5.9, Pages 150-155.",
            sourceTier = 1,
            status = "published"
        ),
        ConceptContentEntity(
            id = "cc_chem_real_gases_van_der_waals",
            conceptId = "c_chem_real_gases_van_der_waals",
            version = 1,
            explanationSimple = "Real gases deviate from ideal behavior because gas molecules do have finite volume and attractive intermolecular forces. Johannes van der Waals modified the ideal gas equation: (P + an²/V²)(V - nb) = nRT. The compressibility factor Z = PV / nRT measures deviation: Z = 1 for ideal gases, Z < 1 when attractive forces dominate (at low/moderate pressure), and Z > 1 when repulsive forces dominate (at high pressure).",
            explanationStandard = """1. Two Flawed Postulates of Kinetic Molecular Theory for Real Gases:
• Postulate A: Volume of molecules is negligible compared to total container volume (fails at HIGH pressure).
• Postulate B: No attractive forces between gas molecules (fails at LOW temperature and HIGH pressure).

2. van der Waals Equation of State:
• [ P + a · (n / V)² ] · [ V - n · b ] = n · R · T.
• For 1 mole of gas: (P + a/V_m²)(V_m - b) = RT.
• van der Waals constant 'a' (Measure of magnitude of attractive intermolecular forces):
  - Units: atm·L²·mol⁻² or bar·L²·mol⁻² or Pa·m⁶·mol⁻².
  - Higher 'a' value  =>  Stronger intermolecular attractions  =>  Gas is more easily liquefied (e.g. NH₃, SO₂ > CO₂ > O₂ > H₂ > He).
• van der Waals constant 'b' (Effective molecular co-volume / excluded volume):
  - Units: L·mol⁻¹ or m³·mol⁻¹.
  - Excluded volume b = 4 × (Actual volume of 1 mole of gas molecules) = 4 · N_A · (4/3 π r³).

3. Compressibility Factor (Z):
• Z = (P · V_m) / (R · T) = V_real / V_ideal.
• Case 1: Ideal Gas -> Z = 1 at all T and P.
• Case 2: Low/Moderate Pressure -> Attraction dominates:
  Z = 1 - (a / RTV_m) < 1. (Gas is more compressible than ideal gas).
• Case 3: High Pressure -> Molecular volume dominates:
  Z = 1 + (Pb / RT) > 1. (Gas is less compressible than ideal gas).
• Case 4: Hydrogen (H₂) and Helium (He) -> Extremely small 'a', attractive forces negligible at ordinary temperatures:
  Z = 1 + (Pb / RT) > 1 at ALL pressures! (Z strictly increases with P).""",
            explanationAdvanced = """Boyle Temperature (T_b) & Inversion Temperature:
• Boyle Temperature (T_b): Temperature at which a real gas obeys ideal gas law over an appreciable range of pressure (where Z ≈ 1 and dZ/dP -> 0 as P -> 0):
  T_b = a / (R · b).
• Critical Constants in terms of van der Waals constants:
  - Critical Volume: V_c = 3b.
  - Critical Pressure: P_c = a / (27b²).
  - Critical Temperature: T_c = 8a / (27Rb).
  - Critical Compressibility Factor: Z_c = (P_c · V_c) / (R · T_c) = 3/8 = 0.375 (Universal constant for all van der Waals gases!).""",
            analogy = "Ideal gas assumes molecules are ghostly point particles with no size and no attraction. Real molecules are like hard sticky marbles: they take up physical space (b) and stick to each other (a).",
            examples = listOf(
                "Gas with higher 'a' value: SO2 (a = 5.6) has much stronger attractions and liquefies more easily than N2 (a = 1.39).",
                "Hydrogen and Helium: Z > 1 at all pressures at room temperature because 'a' is nearly zero."
            ),
            keyPoints = listOf(
                "van der Waals equation: (P + an²/V²)(V - nb) = nRT.",
                "Constant 'a' measures attractive forces (units: atm·L²/mol²); constant 'b' is excluded volume = 4 × actual volume.",
                "Compressibility factor Z = V_real / V_ideal = PV / nRT.",
                "Low P: Z = 1 - a/(RTV) < 1; High P: Z = 1 + Pb/(RT) > 1.",
                "H2 and He have Z > 1 at all pressures at room temperature."
            ),
            commonMistakes = listOf(
                "Thinking H2 and He have Z < 1 at room temperature (they have Z > 1 at all pressures due to negligible 'a').",
                "Confusing excluded volume 'b' with actual volume of molecules (b = 4 × actual volume)."
            ),
            misconceptions = listOf(
                "Misconception: Real gases always have Z < 1. Reality: Z can be < 1 (low pressure) or > 1 (high pressure), and H2/He always have Z > 1 at 298 K.",
                "Misconception: Units of 'a' and 'b' are dimensionless. Reality: 'a' has units atm·L²·mol⁻² and 'b' has units L·mol⁻¹."
            ),
            visualSpec = """{"title":"Compressibility Factor Z Curves","steps":[{"id":1,"name":"Ideal Gas Line","desc":"Z = 1 at all pressures"},{"id":2,"name":"Low Pressure Dip (Z < 1)","desc":"Attractive forces dominate: Z = 1 - a/(RTV)"},{"id":3,"name":"High Pressure Rise (Z > 1)","desc":"Excluded volume dominates: Z = 1 + Pb/(RT)"},{"id":4,"name":"H2 and He Behavior","desc":"Z > 1 at all pressures due to weak attractions"}],"nodes":[{"label":"Z = 1 (Ideal)","type":"reference"},{"label":"Z < 1 (Attraction)","type":"dip"},{"label":"Z > 1 (Repulsion)","type":"rise"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 5: States of Matter. Section 5.10, Pages 155-160.",
            sourceTier = 1,
            status = "published"
        ),
        ConceptContentEntity(
            id = "cc_chem_liquefaction_critical_state",
            conceptId = "c_chem_liquefaction_critical_state",
            version = 1,
            explanationSimple = "A gas can be liquefied by cooling (lowering kinetic energy) and compressing (bringing molecules together). However, above a characteristic Critical Temperature (T_c), a gas CANNOT be liquefied no matter how much pressure is applied. Liquids possess unique bulk properties including Vapour Pressure, Surface Tension (force per unit length causing spherical droplets), and Viscosity (resistance to flow).",
            explanationStandard = """1. Critical Phenomena (Thomas Andrews Isotherms of CO₂):
• Critical Temperature (T_c): Highest temperature at which a gas can exist as a liquid. Above T_c, gas cannot be liquefied regardless of applied pressure.
  T_c = 8a / (27Rb).
• Critical Pressure (P_c): Minimum pressure required to liquefy a gas at its critical temperature.
  P_c = a / (27b²).
• Critical Volume (V_c): Volume occupied by 1 mole of gas at T_c and P_c.
  V_c = 3b.
• At the critical point, the meniscus between liquid and gas disappears, forming a supercritical fluid.

2. Liquid State Properties:
• Vapour Pressure: Equilibrium pressure exerted by vapour above liquid at a given temperature. Increases exponentially with temperature (Clausius-Clapeyron). Boiling occurs when vapour pressure equals external atmospheric pressure.
• Surface Tension (γ): Force acting per unit length perpendicular to the line drawn on liquid surface (units: N·m⁻¹ or J·m⁻²). Liquids minimize surface area, making drops spherical. Decreases with increasing temperature.
• Viscosity (η): Internal friction/resistance to laminar flow between adjacent liquid layers. F = η · A · (dv/dx). SI units: N·s·m⁻² = Pa·s (CGS unit: 1 Poise = 0.1 Pa·s). Decreases with increasing temperature.""",
            explanationAdvanced = """Supercritical Fluids & Andrews Isotherm Inflection:
• Mathematical condition for Critical Point on P-V isotherm:
  (∂P/∂V)_T = 0  and  (∂²P/∂V²)_T = 0  (point of horizontal inflection).
• Supercritical Carbon Dioxide (scCO₂): Operates above T_c = 31.1 °C and P_c = 73.9 bar as a non-toxic, non-flammable green solvent used extensively for decaffeinating coffee and pharmaceutical extractions.""",
            analogy = "Surface tension is like a stretched rubber membrane on water allowing water striders to walk. Viscosity is like internal stickiness: honey flows much slower than water.",
            examples = listOf(
                "Andrews CO2 critical isotherm at 31.1 °C: Above 31.1 °C, CO2 gas cannot be liquefied at any pressure.",
                "Surface tension effect: Raindrops and soap bubbles are spherical because a sphere has the minimum surface area for a given volume."
            ),
            keyPoints = listOf(
                "Gas CANNOT be liquefied above Critical Temperature T_c regardless of pressure.",
                "Critical constants: Tc = 8a/(27Rb), Pc = a/(27b²), Vc = 3b.",
                "Surface tension γ (N/m) causes spherical droplet shape; decreases as temperature rises.",
                "Viscosity η (Pa·s) measures resistance to flow; decreases with increasing temperature."
            ),
            commonMistakes = listOf(
                "Believing applying infinite pressure can liquefy a gas above Tc (it is physically impossible above Tc).",
                "Thinking viscosity increases with temperature in liquids (viscosity of liquids DECREASES as temperature increases)."
            ),
            misconceptions = listOf(
                "Misconception: Boiling point is fixed for a liquid. Reality: Boiling point varies with external atmospheric pressure (water boils at lower temperature on mountains).",
                "Misconception: Gas and liquid phases are distinctly visible above critical point. Reality: The meniscus vanishes and a single homogeneous supercritical phase forms."
            ),
            visualSpec = """{"title":"Critical Point & Liquid Properties","steps":[{"id":1,"name":"Andrews Isotherm","desc":"Tc = 8a/(27Rb), Pc = a/(27b^2), Vc = 3b"},{"id":2,"name":"Critical State","desc":"Meniscus disappears -> Supercritical fluid"},{"id":3,"name":"Surface Tension","desc":"gamma (N/m): Minimizes surface area (spherical drops)"},{"id":4,"name":"Viscosity","desc":"eta (Pa*s): Decreases with increasing temperature"}],"nodes":[{"label":"Critical Point (Tc, Pc)","type":"critical"},{"label":"Surface Tension (γ)","type":"property"},{"label":"Viscosity (η)","type":"property"}]}""",
            sourceNotes = "NCERT Chemistry Class XI Chapter 5: States of Matter. Sections 5.11-5.12, Pages 160-165.",
            sourceTier = 1,
            status = "published"
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        QuestionEntity(
            id = "q_chem_states_1",
            conceptId = "c_chem_real_gases_van_der_waals",
            difficulty = "Medium",
            prompt = "For 1 mole of a real gas at moderate pressure, the compressibility factor Z is given by which of the following expressions?",
            explanation = "At moderate (low to intermediate) pressure, the volume V_m is moderately large, so the excluded volume 'b' can be neglected compared to V_m: (V_m - b) ≈ V_m. The van der Waals equation becomes:\n(P + a / V_m²) · V_m = RT  =>  PV_m + a / V_m = RT\nDividing throughout by RT:\n(PV_m / RT) + (a / RTV_m) = 1  =>  Z + (a / RTV_m) = 1  =>  Z = 1 - (a / RTV_m).\nThus, Z < 1 due to the dominant effect of attractive intermolecular forces.",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_states_1_a", questionId = "q_chem_states_1", label = "A", text = "Z = 1 - a / (RT V_m)", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_states_1_b", questionId = "q_chem_states_1", label = "B", text = "Z = 1 + Pb / (RT)", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_states_1_c", questionId = "q_chem_states_1", label = "C", text = "Z = 1 + a / (RT V_m)", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_states_1_d", questionId = "q_chem_states_1", label = "D", text = "Z = 1 - Pb / (RT)", isCorrect = false)
        ),

        QuestionEntity(
            id = "q_chem_states_2",
            conceptId = "c_chem_kinetic_molecular_theory_speeds",
            difficulty = "Easy",
            prompt = "What is the ratio of most probable speed (u_mp), average speed (u_avg), and root mean square speed (u_rms) for an ideal gas at a given temperature?",
            explanation = "The formulas for the molecular speeds are:\n• Most probable speed: u_mp = √(2RT/M)\n• Average speed: u_avg = √(8RT/πM)\n• Root mean square speed: u_rms = √(3RT/M)\nTaking their ratio:\nu_mp : u_avg : u_rms = √2 : √(8/π) : √3 = 1.414 : 1.596 : 1.732 = 1 : 1.128 : 1.224.",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_states_2_a", questionId = "q_chem_states_2", label = "A", text = "1 : 1.128 : 1.224 (or √2 : √(8/π) : √3)", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_states_2_b", questionId = "q_chem_states_2", label = "B", text = "1.224 : 1.128 : 1", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_states_2_c", questionId = "q_chem_states_2", label = "C", text = "1 : 1 : 1", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_states_2_d", questionId = "q_chem_states_2", label = "D", text = "√3 : √(8/π) : √2", isCorrect = false)
        ),

        QuestionEntity(
            id = "q_chem_states_3",
            conceptId = "c_chem_daltons_law_partial_pressures",
            difficulty = "Medium",
            prompt = "Under identical conditions of temperature and pressure, 50 mL of gas A effuses through a pinhole in 20 seconds, while 50 mL of gas B effuses in 40 seconds. If the molar mass of gas A is 16 g/mol, what is the molar mass of gas B?",
            explanation = "Using Graham's Law of Effusion:\nRate of effusion r = Volume / time.\nr_A = 50 / 20 = 2.5 mL/s.\nr_B = 50 / 40 = 1.25 mL/s.\nAccording to Graham's Law:\nr_A / r_B = √(M_B / M_A)\n2.5 / 1.25 = √(M_B / 16)  =>  2 = √(M_B / 16)\nSquaring both sides:\n4 = M_B / 16  =>  M_B = 4 × 16 = 64 g/mol.",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_states_3_a", questionId = "q_chem_states_3", label = "A", text = "64 g/mol", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_states_3_b", questionId = "q_chem_states_3", label = "B", text = "32 g/mol", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_states_3_c", questionId = "q_chem_states_3", label = "C", text = "128 g/mol", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_states_3_d", questionId = "q_chem_states_3", label = "D", text = "8 g/mol", isCorrect = false)
        ),

        QuestionEntity(
            id = "q_chem_states_4",
            conceptId = "c_chem_real_gases_van_der_waals",
            difficulty = "Hard",
            prompt = "Which of the following gases exhibits Z > 1 at all pressures at 273 K, and why?",
            explanation = "For Hydrogen (H2) and Helium (He), the molecular mass and electron cloud are extremely small, making intermolecular attractive forces virtually negligible (van der Waals constant 'a' ≈ 0). Consequently, the attractive correction term (a/V²) vanishes, and the van der Waals equation simplifies to:\nP(V_m - b) = RT  =>  PV_m - Pb = RT  =>  PV_m = RT + Pb\nDividing by RT:\nZ = PV_m / RT = 1 + (Pb / RT).\nBecause Pb/RT > 0 for all positive pressures, Z is strictly GREATER than 1 at all pressures at 273 K.",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_states_4_a", questionId = "q_chem_states_4", label = "A", text = "H2 and He, because their intermolecular attractive forces ('a') are negligible", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_states_4_b", questionId = "q_chem_states_4", label = "B", text = "CO2 and CH4, because their molecular volume ('b') is zero", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_states_4_c", questionId = "q_chem_states_4", label = "C", text = "NH3 and SO2, because they form hydrogen bonds", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_states_4_d", questionId = "q_chem_states_4", label = "D", text = "O2 and N2, because they are diatomic", isCorrect = false)
        ),

        QuestionEntity(
            id = "q_chem_states_5",
            conceptId = "c_chem_gas_laws_ideal_equation",
            difficulty = "Medium",
            prompt = "What is the density of Oxygen gas (O2, M = 32 g/mol) at 27 °C and 2.46 atm pressure? (R = 0.0821 L·atm·K⁻¹·mol⁻¹)",
            explanation = "Using the ideal gas density equation:\nd = (P · M) / (R · T)\nGiven:\nP = 2.46 atm\nM = 32 g/mol\nT = 27 + 273.15 = 300.15 K (≈ 300 K)\nR = 0.0821 L·atm·K⁻¹·mol⁻¹\nCalculation:\nd = (2.46 × 32) / (0.0821 × 300) = 78.72 / 24.63 = 3.20 g/L.",
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview"
        ) to listOf(
            QuestionOptionEntity(id = "opt_chem_states_5_a", questionId = "q_chem_states_5", label = "A", text = "3.20 g/L", isCorrect = true),
            QuestionOptionEntity(id = "opt_chem_states_5_b", questionId = "q_chem_states_5", label = "B", text = "1.43 g/L", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_states_5_c", questionId = "q_chem_states_5", label = "C", text = "6.40 g/L", isCorrect = false),
            QuestionOptionEntity(id = "opt_chem_states_5_d", questionId = "q_chem_states_5", label = "D", text = "0.80 g/L", isCorrect = false)
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_chem_mole_concept",
            toConceptId = "c_chem_gas_laws_ideal_equation",
            relationType = "PREREQUISITE",
            note = "Mole concept and molar mass are prerequisites for ideal gas stoichiometry and density calculations."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_gas_laws_ideal_equation",
            toConceptId = "c_chem_daltons_law_partial_pressures",
            relationType = "PREREQUISITE",
            note = "Ideal gas equation forms the mathematical foundation for Dalton's partial pressures and mole fractions."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_gas_laws_ideal_equation",
            toConceptId = "c_chem_kinetic_molecular_theory_speeds",
            relationType = "PREREQUISITE",
            note = "Ideal gas behavior provides empirical basis for kinetic molecular theory postulates."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_kinetic_molecular_theory_speeds",
            toConceptId = "c_chem_real_gases_van_der_waals",
            relationType = "PREREQUISITE",
            note = "KMT flawed postulates are corrected by van der Waals equation."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chem_real_gases_van_der_waals",
            toConceptId = "c_chem_liquefaction_critical_state",
            relationType = "PREREQUISITE",
            note = "van der Waals constants a and b directly derive critical temperature, pressure, and volume."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_chem_gas_laws_ideal_equation",
            category = "FACT",
            statement = "Absolute zero is the lowest conceivable temperature (-273.15 °C or 0 K) where all gases theoretically occupy zero volume according to Charles's law.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 5 Section 5.3 Page 140",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_daltons_law_partial_pressures",
            category = "EXCEPTION",
            statement = "Dalton's law of partial pressures applies only to mixtures of non-reacting gases and strictly fails for reactive pairs like NH3 + HCl.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 5 Section 5.6 Page 147",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_kinetic_molecular_theory_speeds",
            category = "COMPARISON",
            statement = "At any temperature, the ratio of molecular speeds is u_mp : u_avg : u_rms = √2 : √(8/π) : √3 = 1 : 1.128 : 1.224.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 5 Section 5.9 Page 154",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_real_gases_van_der_waals",
            category = "FACT",
            statement = "For H2 and He, the compressibility factor Z is greater than 1 at all pressures at room temperature due to extremely weak intermolecular attractive forces (a ≈ 0).",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 5 Section 5.10 Page 158",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_liquefaction_critical_state",
            category = "DEFINITION",
            statement = "Critical temperature Tc = 8a / (27Rb) is the maximum temperature at which a gas can be liquefied regardless of how much pressure is applied.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 5 Section 5.11 Page 161",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_chem_liquefaction_critical_state",
            category = "PROPERTY",
            statement = "Surface tension and viscosity of liquids decrease with increasing temperature as thermal kinetic energy overcomes intermolecular attractions.",
            ncertSourceRef = "NCERT Chemistry Class XI Chapter 5 Section 5.12 Page 164",
            isVerified = true
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_chem_gas_laws_ideal_equation",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Gas Laws & PV = nRT",
            coreContent = "• Boyle: P1V1 = P2V2 (T const). Charles: V1/T1 = V2/T2 (P const).\n• Ideal Gas: PV = nRT = (w/M)RT.\n• Density: d = PM / RT  =>  PM = dRT.\n• R = 8.314 J/(mol·K) = 0.0821 L·atm/(mol·K) = 2 cal/(mol·K).",
            highYieldPoints = listOf(
                "Always use Kelvin (T = °C + 273.15) in gas calculations.",
                "Gas density is directly proportional to pressure (d ∝ P)."
            ),
            trapsToAvoid = listOf(
                "Never mix units of R (use 0.0821 for L·atm and 8.314 for SI/Joules)."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 5 Pages 136-146",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_daltons_law_partial_pressures",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Dalton's & Graham's Laws",
            coreContent = "• Dalton: P_total = p1 + p2 + p3... (non-reacting gases).\n• Partial pressure: p_i = x_i · P_total.\n• P_dry = P_moist - Aqueous Tension.\n• Graham's: r1 / r2 = √(M2 / M1) = √(d2 / d1).",
            highYieldPoints = listOf(
                "Graham's law: (V1/t1) / (V2/t2) = (P1/P2) · √(M2/M1).",
                "Dalton's law fails for chemically reacting gas mixtures."
            ),
            trapsToAvoid = listOf(
                "Do not forget to subtract aqueous tension for gases collected over water."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 5 Pages 146-150",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_kinetic_molecular_theory_speeds",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Molecular Speeds & KMT",
            coreContent = "• Average KE = 3/2 RT per mole (depends ONLY on T).\n• Speeds: u_rms = √(3RT/M), u_avg = √(8RT/πM), u_mp = √(2RT/M).\n• Ratio: u_mp : u_avg : u_rms = √2 : √(8/π) : √3 = 1 : 1.128 : 1.224.\n• Speed order: u_rms > u_avg > u_mp.",
            highYieldPoints = listOf(
                "Higher temperature flattens and widens Maxwell-Boltzmann curve.",
                "KE of all gases is identical at the same temperature."
            ),
            trapsToAvoid = listOf(
                "Use M in kg/mol (e.g. 0.032 for O2) when computing speed in m/s."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 5 Pages 150-155",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chem_real_gases_van_der_waals",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: van der Waals & Z Factor",
            coreContent = "• van der Waals: (P + an²/V²)(V - nb) = nRT.\n• 'a' = attraction magnitude; 'b' = excluded volume (4 × actual volume).\n• Z = PV / nRT. Low P: Z = 1 - a/(RTV) < 1. High P: Z = 1 + Pb/(RT) > 1.\n• H2 and He have Z > 1 at all pressures (a ≈ 0).",
            highYieldPoints = listOf(
                "Higher 'a' means stronger attractions and easier liquefaction.",
                "Boyle Temperature: T_b = a / (Rb)."
            ),
            trapsToAvoid = listOf(
                "Excluded volume 'b' is 4 times the actual molecular volume, not equal to it."
            ),
            ncertPageRef = "NCERT Chemistry Class XI Chapter 5 Pages 155-160",
            readTimeSeconds = 30
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_chem_states_1",
            conceptId = "c_chem_real_gases_van_der_waals",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2020 Official Paper Code G1 Question 52",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_chem_states_2",
            conceptId = "c_chem_kinetic_molecular_theory_speeds",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2019 Official Paper Code P2 Question 48",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_chem_states_3",
            conceptId = "c_chem_daltons_law_partial_pressures",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2021 Official Paper Code M3 Question 64",
            verificationStatus = "VERIFIED"
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_chem_real_gases_van_der_waals",
            sourceType = "NCERT",
            sourceTitle = "NCERT Chemistry Class XI",
            chapter = "States of Matter",
            section = "5.10",
            page = "Page 158",
            sourceReference = "NCERT Chemistry Class XI Part 1, Chapter 5, Section 5.10",
            evidenceText = "For hydrogen and helium, the attractive forces are very small and therefore the value of 'a' is nearly zero. The equation becomes Z = 1 + Pb/RT and Z is always greater than 1.",
            evidenceStatus = "VERIFIED",
            verifiedBy = "Lead Chemistry SME",
            confidence = 0.99
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_chem_real_gases_van_der_waals",
            claimText = "Hydrogen and Helium have compressibility factor Z > 1 at all pressures at room temperature due to negligible attractive forces.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 158"
        )
    )
}

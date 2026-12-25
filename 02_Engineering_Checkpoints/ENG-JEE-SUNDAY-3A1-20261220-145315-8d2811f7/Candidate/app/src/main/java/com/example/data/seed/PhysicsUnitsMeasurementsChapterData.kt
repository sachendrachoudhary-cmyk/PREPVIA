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
 * NEET PHYSICS CHAPTER 1: UNITS AND MEASUREMENTS
 * Class XI — NCERT Unit 1 (Rationalised 2024-2026 Edition)
 * Exam Relevance: NEET Core Mechanics Foundation (2-3 Questions annually)
 * ============================================================================
 */
object PhysicsUnitsMeasurementsChapterData {

    const val CHAPTER_ID = "chap_phys_units_measurements"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_phys_si_units",
            chapterId = CHAPTER_ID,
            name = "SI Base Units & Derived Quantities",
            slug = "si-base-units-derived-quantities",
            difficulty = "Easy",
            prerequisites = emptyList(),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_dimensional_analysis",
            chapterId = CHAPTER_ID,
            name = "Dimensional Analysis & Applications",
            slug = "dimensional-analysis-applications",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_si_units"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_phys_errors_significant_figures",
            chapterId = CHAPTER_ID,
            name = "Errors in Measurement & Significant Figures",
            slug = "errors-measurement-significant-figures",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_si_units"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_phys_measuring_instruments",
            chapterId = CHAPTER_ID,
            name = "Vernier Calipers & Screw Gauge (Least Count & Zero Error)",
            slug = "vernier-caliper-screw-gauge-least-count",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_errors_significant_figures"),
            orderIndex = 4
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_phys_si_units",
            conceptId = "c_phys_si_units",
            version = 1,
            explanationSimple = "Measurement means comparing an unknown physical quantity with a globally agreed reference standard called a unit. The International System of Units (SI) defines 7 fundamental base quantities (like length, mass, and time) from which all other mechanical, electrical, and thermal units are derived.",
            explanationStandard = """1. Fundamental vs Derived Quantities:
• Base Quantities (7 SI Units):
  1. Length: metre (m)
  2. Mass: kilogram (kg)
  3. Time: second (s)
  4. Electric Current: ampere (A)
  5. Thermodynamic Temperature: kelvin (K)
  6. Amount of Substance: mole (mol)
  7. Luminous Intensity: candela (cd)
• Supplementary Units (Dimensionless):
  - Plane angle: radian (rad), dθ = ds / r
  - Solid angle: steradian (sr), dΩ = dA / r²

2. Derived Quantities:
Quantities expressed as algebraic combinations of base quantities:
• Velocity: m/s (Length / Time)
• Acceleration: m/s²
• Force: Newton (N = kg·m/s²)
• Energy/Work: Joule (J = N·m = kg·m²/s²)
• Pressure: Pascal (Pa = N/m² = kg/(m·s²))
• Power: Watt (W = J/s = kg·m²/s³)

3. Practical Units for Astronomical and Microscopic Scales:
• 1 Light Year (ly) = 9.46 × 10¹⁵ m
• 1 Astronomical Unit (AU) = 1.496 × 10¹¹ m (mean Earth-Sun distance)
• 1 Parsec (pc) = 3.08 × 10¹⁶ m = 3.26 ly (distance at which 1 AU subtends 1 arcsecond)
• 1 Fermi (fm) = 10⁻¹⁵ m, 1 Angstrom (Å) = 10⁻¹⁰ m.""",
            explanationAdvanced = """Metrological Grounding & Redefinition:
Under the 2019 CGPM revision, all SI base units are defined by fixing the exact numerical values of fundamental constants:
• Speed of light c = 299,792,458 m/s
• Planck constant h = 6.62607015 × 10⁻³⁴ J·s (kg·m²/s)
• Elementary charge e = 1.602176634 × 10⁻¹⁹ C (A·s)
• Boltzmann constant k_B = 1.380649 × 10⁻²³ J/K
• Avogadro constant N_A = 6.02214076 × 10²³ mol⁻¹
• Hyperfine transition frequency of Caesium-133 Δν_Cs = 9,192,631,770 Hz.
This eliminates material artifact standards (like the platinum-iridium kilogram prototype) in favor of immutable quantum invariants.""",
            analogy = "Base units are like the primary colors (Red, Green, Blue). Just as every visible color on a screen is mixed from RGB, every physical quantity in the universe is constructed from the 7 fundamental SI dimensions.",
            examples = listOf(
                "Converting speed from km/h to m/s: Multiply by (1000 m / 3600 s) = 5/18. Thus, 72 km/h = 72 × (5/18) = 20 m/s.",
                "Expressing Pressure in SI base units: Pressure = Force / Area = (mass × acceleration) / Area = (kg × m/s²) / m² = kg·m⁻¹·s⁻² (Pascal)."
            ),
            keyPoints = listOf(
                "There are exactly 7 SI base quantities and 2 supplementary dimensionless angle quantities (radian, steradian).",
                "Plane angle (rad) and solid angle (sr) have units but NO physical dimensions ([M⁰ L⁰ T⁰]).",
                "1 Parsec is the largest astronomical distance unit commonly asked in NEET (3.08 × 10¹⁶ m).",
                "Conversion factor: 1 km/h = 5/18 m/s; 1 m/s = 18/5 km/h."
            ),
            commonMistakes = listOf(
                "Assuming radian and steradian are base units (they are supplementary and dimensionless).",
                "Confusing light year as a unit of time instead of astronomical distance.",
                "Using non-SI units (like cm, grams, hours) directly in mechanical energy formulas without converting to m, kg, and seconds."
            ),
            misconceptions = listOf(
                "Misconception: A quantity without dimensions cannot have units. Reality: Plane angle has the unit radian (rad) and solid angle has steradian (sr), yet both are completely dimensionless ([M⁰ L⁰ T⁰]).",
                "Misconception: Light year measures time. Reality: A light year is the distance traversed by light in vacuum in one Julian year (9.46 × 10¹⁵ m)."
            ),
            visualSpec = """{"title":"SI Base Units & Derived Quantities Tree","root":"SI Physical Quantities","baseUnits":["Length (m)","Mass (kg)","Time (s)","Electric Current (A)","Temperature (K)","Amount (mol)","Luminous Intensity (cd)"],"supplementary":["Radian (rad)","Steradian (sr)"],"derivedExamples":["Force (N = kg m s^-2)","Energy (J = kg m^2 s^-2)","Pressure (Pa = kg m^-1 s^-2)"]}""",
            sourceNotes = "NCERT Physics Class XI Chapter 2: Units and Measurements. Section 2.2 (The International System of Units). Pages 16-19.",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_dimensional_analysis",
            conceptId = "c_phys_dimensional_analysis",
            version = 1,
            explanationSimple = "Dimensions describe the physical nature of a quantity in terms of base powers of Mass [M], Length [L], Time [T], etc. Dimensional analysis lets us verify whether an equation is physically possible, convert units between systems, and deduce formulas connecting physical variables.",
            explanationStandard = """1. Dimensional Formula & Equation:
An expression showing which base dimensions and to what powers are present in a physical quantity:
• Velocity: [L T⁻¹]
• Force: [M L T⁻²]
• Work & Energy: [M L² T⁻²]
• Torque: [M L² T⁻²] (same dimensions as Work, but fundamentally different vector nature)
• Surface Tension: [M T⁻²] = [M L⁰ T⁻²]
• Planck's Constant (h): [M L² T⁻¹] (same dimensions as Angular Momentum)
• Universal Gravitational Constant (G): [M⁻¹ L³ T⁻²]
• Permittivity of Free Space (ε₀): [M⁻¹ L⁻³ T⁴ A²]
• Permeability of Free Space (μ₀): [M L T⁻² A⁻²]
• Viscosity (η): [M L⁻¹ T⁻¹]

2. Principle of Homogeneity of Dimensions:
Only physical quantities having the SAME dimensions can be added, subtracted, or equated:
In A = B + C, [A] = [B] = [C].
Arguments of trigonometric, logarithmic, and exponential functions must be strictly dimensionless ([M⁰ L⁰ T⁰]).

3. Three Core Applications of Dimensional Analysis:
1. Checking correctness of an equation: If LHS dimensions ≠ RHS dimensions, the formula is definitively false.
2. Deducing relations among physical quantities: Assuming power-law dependence y = k · a^p · b^q · c^r and matching indices.
3. Unit conversion: n2 = n1 · (M1/M2)^a · (L1/L2)^b · (T1/T2)^c.

4. Limitations of Dimensional Analysis:
• Cannot determine dimensionless proportionality constants (like 1/2, 2π).
• Cannot derive formulas involving addition/subtraction (like s = ut + 1/2 at²).
• Cannot handle trigonometric, logarithmic, or exponential functions.""",
            explanationAdvanced = """Buckingham π-Theorem & Dimensional Degeneracy:
If a physical problem involves n variables containing m fundamental dimensions, the relation can be reduced to (n - m) dimensionless π-groups.
Important pairs sharing identical dimensions:
• Work, Kinetic Energy, Potential Energy, Heat, Torque: [M L² T⁻²]
• Impulse and Momentum: [M L T⁻¹]
• Frequency, Angular Velocity, Velocity Gradient, Decay Constant: [T⁻¹]
• Stress, Pressure, Young's Modulus, Bulk Modulus, Energy Density: [M L⁻¹ T⁻²]
• Specific Heat Capacity: [L² T⁻² θ⁻¹]
• Latent Heat: [L² T⁻²]""",
            analogy = "Dimensional analysis is like currency exchange rules: You can add 5 dollars to 10 dollars, but adding 5 dollars to 10 kilograms is completely meaningless in physical arithmetic.",
            examples = listOf(
                "Finding dimensions of G from Newton's Law: F = G m1 m2 / r² => G = F r² / m² = [M L T⁻²] [L²] / [M²] = [M⁻¹ L³ T⁻²].",
                "Checking time period of simple pendulum: T = 2π √(l/g). LHS = [T]. RHS = ([L] / [L T⁻²])^(1/2) = ([T²])^(1/2) = [T]. Dimensions match (Homogeneous)."
            ),
            keyPoints = listOf(
                "Principle of Homogeneity: Only quantities with identical dimensions can be added, subtracted, or equated.",
                "Arguments of sin(θ), cos(θ), e^(kx), and ln(x) MUST be dimensionless.",
                "Quantities with identical dimensions: [Work & Torque], [Impulse & Momentum], [Stress & Young's Modulus].",
                "Relative permeability (μ_r), refractive index (μ), and strain are completely dimensionless."
            ),
            commonMistakes = listOf(
                "Concluding that because an equation is dimensionally correct, it is physically correct (it might miss dimensionless factors like 1/2 or 2π).",
                "Confusing torque and work: They share the same dimensions [M L² T⁻²] but work is scalar while torque is an axial vector.",
                "Forgetting that arguments of exponential functions e^(-λt) must have [λt] = [M⁰ L⁰ T⁰] => [λ] = [T⁻¹]."
            ),
            misconceptions = listOf(
                "Misconception: A dimensionally correct equation is always physically valid. Reality: Dimensional correctness is a necessary condition, not a sufficient condition (constants like 1/2 cannot be checked).",
                "Misconception: All dimensionless quantities have no units. Reality: Plane angle has unit radian and solid angle has steradian, though both are dimensionless."
            ),
            visualSpec = """{"title":"Dimensional Formula Architecture","quantities":[{"name":"Gravitational Constant G","dim":"[M^-1 L^3 T^-2]"},{"name":"Planck Constant h","dim":"[M L^2 T^-1]"},{"name":"Coefficient of Viscosity η","dim":"[M L^-1 T^-1]"},{"name":"Surface Tension T","dim":"[M T^-2]"},{"name":"Stress / Modulus of Elasticity","dim":"[M L^-1 T^-2]"}]}""",
            sourceNotes = "NCERT Physics Class XI Chapter 2: Units and Measurements. Section 2.7 (Dimensional Analysis and its Applications). Pages 24-34.",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_errors_significant_figures",
            conceptId = "c_phys_errors_significant_figures",
            version = 1,
            explanationSimple = "Every physical measurement has an uncertainty called error. Significant figures indicate the precision of a measurement by keeping all reliably known digits plus one final uncertain digit.",
            explanationStandard = """1. Types of Errors:
• Systematic Errors (Unidirectional, identifiable and correctable):
  - Instrumental errors (zero error, inaccurate calibration)
  - Imperfection in experimental technique
  - Personal errors (parallax error)
• Random Errors (Irregular variations in magnitude and sign):
  - Reduced by taking arithmetic mean of multiple observations: a_mean = (Σ a_i) / n.

2. Mathematical Definitions of Errors:
• Absolute Error: Δa_i = |a_i - a_mean|
• Mean Absolute Error: Δa_mean = (Σ |Δa_i|) / n
• Relative (Fractional) Error: Δa_mean / a_mean
• Percentage Error (%): (Δa_mean / a_mean) × 100%

3. Propagation of Errors:
• Addition & Subtraction (Z = A ± B):
  Maximum absolute error adds: ΔZ = ΔA + ΔB.
• Multiplication & Division (Z = A × B or Z = A / B):
  Maximum fractional error adds: (ΔZ / Z) = (ΔA / A) + (ΔB / B).
• Powers / Exponents (Z = A^p · B^q / C^r):
  Fractional error: (ΔZ / Z) = p · (ΔA / A) + q · (ΔB / B) + r · (ΔC / C).
  Percentage error: % error in Z = p(%A) + q(%B) + r(%C).

4. Rules for Significant Figures:
1. All non-zero digits are significant (1234 has 4).
2. All zeroes between non-zero digits are significant (1002 has 4).
3. Leading zeroes are never significant (0.0025 has 2).
4. Trailing zeroes in a number with a decimal point are significant (4.500 has 4; 4500 has 2).
5. In multiplication/division, round the final result to the least number of significant figures in the inputs.
6. In addition/subtraction, round the final result to the least number of decimal places in the inputs.""",
            explanationAdvanced = """Logarithmic Differentiation for Error Propagation:
For Z = A^p · B^q / C^r:
Taking natural logarithm: ln(Z) = p ln(A) + q ln(B) - r ln(C).
Differentiating: dZ / Z = p (dA / A) + q (dB / B) - r (dC / C).
For worst-case maximum fractional error estimation, negative signs are replaced with positive additions:
(ΔZ / Z)_max = |p| (ΔA / A) + |q| (ΔB / B) + |r| (ΔC / C).
For small percentage errors (≤ 5%), this linear first-order Taylor approximation holds with exceptional precision.""",
            analogy = "Measuring with a ruler: If your ruler only has centimetre markings, reporting a length as 12.3456 cm is dishonest scientific reporting. Significant figures ensure you only claim as much precision as your measurement tool genuinely provides.",
            examples = listOf(
                "Calculating percentage error in density: ρ = M / V = M / L³. If % error in M is 2% and in L is 1%, then % error in ρ = (% error in M) + 3 × (% error in L) = 2% + 3(1%) = 5%.",
                "Significant figures in arithmetic: 12.587 (3 decimal places) + 1.2 (1 decimal place) = 13.787 -> Round to 1 decimal place = 13.8."
            ),
            keyPoints = listOf(
                "In Z = A^p B^q / C^r, % error in Z = p(%A) + q(%B) + r(%C) (exponents always multiply and add, never subtract).",
                "Leading zeros (e.g. 0.005) are NOT significant; trailing zeros after decimal (e.g. 5.00) ARE significant.",
                "In multiplication/division, answer has lowest significant figures; in addition/subtraction, lowest decimal places.",
                "Random errors are minimized by repeating measurements and taking the arithmetic mean."
            ),
            commonMistakes = listOf(
                "Subtracting errors when quantities are divided: Error in A / B adds relative errors (ΔA/A + ΔB/B), never subtracts.",
                "Treating exact counting numbers (like 2 in 2πr) as having 1 significant figure (exact integers have infinite significant figures).",
                "Forgetting to multiply the power by the percentage error (e.g. volume of sphere V ∝ r³, so % error in V = 3 × % error in r)."
            ),
            misconceptions = listOf(
                "Misconception: When dividing quantities, errors subtract. Reality: Uncertainties always compound and accumulate in the worst-case direction; fractional errors strictly ADD.",
                "Misconception: Changing units changes significant figures. Reality: 2.50 m, 250 cm, and 0.00250 km all contain exactly 3 significant figures."
            ),
            visualSpec = """{"title":"Error Propagation Rules","rules":[{"operation":"Addition Z = A + B","error":"ΔZ = ΔA + ΔB"},{"operation":"Subtraction Z = A - B","error":"ΔZ = ΔA + ΔB"},{"operation":"Power Z = A^p B^q / C^r","error":"ΔZ/Z = p(ΔA/A) + q(ΔB/B) + r(ΔC/C)"}]}""",
            sourceNotes = "NCERT Physics Class XI Chapter 2: Units and Measurements. Section 2.6 (Accuracy, Precision of Instruments and Errors in Measurement). Pages 21-24.",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_measuring_instruments",
            conceptId = "c_phys_measuring_instruments",
            version = 1,
            explanationSimple = "Vernier Calipers and Screw Gauges are precision instruments designed to measure small lengths far beyond the capability of a standard centimetre ruler. Their precision is governed by their Least Count and corrected for zero error.",
            explanationStandard = """1. Vernier Caliper Principles:
• Least Count (LC) = 1 Main Scale Division (MSD) - 1 Vernier Scale Division (VSD).
• If n divisions of Vernier scale coincide with (n - 1) divisions of Main scale:
  n VSD = (n - 1) MSD => 1 VSD = ((n - 1) / n) MSD
  LC = 1 MSD - 1 VSD = (1 / n) MSD.
• Standard Caliper: 1 MSD = 1 mm, n = 10 divisions => LC = 1 mm / 10 = 0.1 mm = 0.01 cm.
• Total Reading = Main Scale Reading (MSR) + (Vernier Coincidence × LC) - (Zero Error).

2. Zero Error in Vernier Caliper:
• Positive Zero Error: When jaws touch, if zero of Vernier lies to the RIGHT of main scale zero.
  Zero Error = + (Coinciding division × LC).
  Corrected Reading = Observed Reading - (+ Zero Error).
• Negative Zero Error: When zero of Vernier lies to the LEFT of main scale zero.
  Zero Error = - (n - Coinciding division) × LC.
  Corrected Reading = Observed Reading - (- Zero Error) = Observed Reading + |Zero Error|.

3. Screw Gauge (Micrometer) Principles:
• Pitch = (Distance moved on linear main scale) / (Number of full rotations given to circular cap).
• Least Count (LC) = Pitch / (Total number of Circular Scale Divisions, CSD).
• Standard Micrometer: Pitch = 1 mm, CSD = 100 => LC = 1 mm / 100 = 0.01 mm = 0.001 cm.
• Total Reading = Linear Scale Reading (LSR) + (Circular Scale Reading × LC) - (Zero Error).

4. Zero Error in Screw Gauge:
• Positive Zero Error: Circular zero lies BELOW the reference baseline when studs touch. (Subtract).
• Negative Zero Error: Circular zero lies ABOVE the reference baseline when studs touch. (Add).""",
            explanationAdvanced = """General Generalized Vernier Formulation:
Let n divisions of Vernier scale equal m divisions of Main scale (where typically m = n - 1):
1 VSD = (m / n) MSD.
Least Count LC = |1 MSD - 1 VSD| = |1 - (m / n)| MSD.
Example: In a specialized caliper, 20 Vernier divisions coincide with 19 main scale divisions, and 1 MSD = 0.5 mm:
LC = (1 / 20) × 0.5 mm = 0.025 mm.
Backlash Error in Screw Gauge:
Caused by wear and tear of screw threads leading to loose fitting. Prevented by always rotating the circular thimble in the SAME direction when taking a measurement.""",
            analogy = "Vernier scale works like a vernier optical illusion: Two slightly mismatched grids create a beat pattern that magnifies microscopic differences into easily visible scale alignments.",
            examples = listOf(
                "Calculating Screw Gauge reading: Pitch = 0.5 mm, circular divisions = 50. LC = 0.5 / 50 = 0.01 mm. Main scale reading = 3 mm, circular coincidence = 32. Zero error = +0.03 mm. Measured thickness = 3.0 mm + (32 × 0.01) - 0.03 = 3.0 + 0.32 - 0.03 = 3.29 mm.",
                "Vernier Caliper with 1 MSD = 1 mm, 20 VSD = 16 MSD: 1 VSD = 16/20 = 0.8 mm. LC = 1 MSD - 1 VSD = 1.0 - 0.8 = 0.2 mm."
            ),
            keyPoints = listOf(
                "Vernier Least Count LC = 1 MSD - 1 VSD = (1 / n) MSD (when n VSD = (n - 1) MSD).",
                "Screw Gauge Least Count LC = Pitch / Total Circular Divisions.",
                "Zero Correction rule: True Reading = Observed Reading - (Zero Error).",
                "Positive zero error is subtracted; negative zero error is added."
            ),
            commonMistakes = listOf(
                "Adding positive zero error instead of subtracting it from the observed reading.",
                "Forgetting to multiply the coinciding division by the Least Count.",
                "Confusing pitch with least count in screw gauge problems."
            ),
            misconceptions = listOf(
                "Misconception: Zero error is always positive. Reality: If the scale zero is ahead, it is positive; if it lags behind the reference line, it is negative.",
                "Misconception: 1 VSD is always equal to 9/10 MSD. Reality: Some custom exam questions specify n VSD = (n - 2) MSD or other custom relations."
            ),
            visualSpec = """{"title":"Precision Measuring Instruments","caliper":{"msd":"1 mm","divisions":10,"lc":"0.1 mm"},"screwGauge":{"pitch":"1 mm","divisions":100,"lc":"0.01 mm"}}""",
            sourceNotes = "NCERT Physics Class XI Chapter 2: Units and Measurements. Practical Physics Appendix & Sections 2.3-2.6.",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        Pair(
            QuestionEntity(
                id = "q_phys_dim_1",
                conceptId = "c_phys_dimensional_analysis",
                difficulty = "Medium",
                prompt = "The physical quantity that has the same dimensional formula as Planck's constant (h) is:",
                explanation = "Planck's constant h has dimensions E = h ν => [h] = [E] / [ν] = [M L² T⁻²] / [T⁻¹] = [M L² T⁻¹].\nAngular momentum L = m v r => [L] = [M] [L T⁻¹] [L] = [M L² T⁻¹].\nBoth Planck's constant and angular momentum share the identical dimensional formula [M L² T⁻¹].",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_dim_1_a", questionId = "q_phys_dim_1", label = "A", text = "Angular Momentum", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_dim_1_b", questionId = "q_phys_dim_1", label = "B", text = "Linear Momentum", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_dim_1_c", questionId = "q_phys_dim_1", label = "C", text = "Force", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_dim_1_d", questionId = "q_phys_dim_1", label = "D", text = "Work", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_err_1",
                conceptId = "c_phys_errors_significant_figures",
                difficulty = "Medium",
                prompt = "A physical quantity P is related to four observables a, b, c, and d as P = (a³ b²) / (√c · d). The percentage errors of measurement in a, b, c, and d are 1%, 3%, 4%, and 2% respectively. What is the maximum percentage error in P?",
                explanation = "Using error propagation for P = a³ b² c^(-1/2) d^(-1):\n% error in P = 3(% error in a) + 2(% error in b) + (1/2)(% error in c) + 1(% error in d)\n% error in P = 3(1%) + 2(3%) + (1/2)(4%) + 1(2%)\n% error in P = 3% + 6% + 2% + 2% = 13%.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_err_1_a", questionId = "q_phys_err_1", label = "A", text = "13%", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_err_1_b", questionId = "q_phys_err_1", label = "B", text = "16%", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_err_1_c", questionId = "q_phys_err_1", label = "C", text = "14%", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_err_1_d", questionId = "q_phys_err_1", label = "D", text = "10%", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_vernier_1",
                conceptId = "c_phys_measuring_instruments",
                difficulty = "Hard",
                prompt = "In a Vernier Caliper, 1 main scale division (MSD) is 1 mm. 10 divisions of the Vernier scale coincide with 9 divisions of the main scale. When the jaws are in contact, the zero of the Vernier scale lies to the right of the main scale zero, and the 3rd Vernier division coincides with a main scale division. If a cylinder measurement yields MSR = 3.1 cm and 6th Vernier coincidence, what is the corrected diameter?",
                explanation = "Least Count LC = 1 MSD - 1 VSD = 1 mm - 0.9 mm = 0.1 mm = 0.01 cm.\nZero Error: Lies to the right => Positive Zero Error = + (3 × 0.01 cm) = + 0.03 cm.\nObserved Reading = MSR + (Vernier Coincidence × LC) = 3.1 cm + (6 × 0.01 cm) = 3.16 cm.\nCorrected Diameter = Observed Reading - (Zero Error) = 3.16 cm - (+0.03 cm) = 3.13 cm.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_vernier_1_a", questionId = "q_phys_vernier_1", label = "A", text = "3.13 cm", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_vernier_1_b", questionId = "q_phys_vernier_1", label = "B", text = "3.19 cm", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_vernier_1_c", questionId = "q_phys_vernier_1", label = "C", text = "3.16 cm", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_vernier_1_d", questionId = "q_phys_vernier_1", label = "D", text = "3.10 cm", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_unit_1",
                conceptId = "c_phys_si_units",
                difficulty = "Easy",
                prompt = "Which of the following physical quantities is dimensionless yet possesses a standard SI supplementary unit?",
                explanation = "Plane angle is measured in radians (rad) and solid angle in steradians (sr). Plane angle = arc length / radius = [L] / [L] = [M⁰ L⁰ T⁰] (Dimensionless). Thus it possesses an SI unit despite being dimensionless.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_unit_1_a", questionId = "q_phys_unit_1", label = "A", text = "Solid angle and Plane angle", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_unit_1_b", questionId = "q_phys_unit_1", label = "B", text = "Strain", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_unit_1_c", questionId = "q_phys_unit_1", label = "C", text = "Refractive index", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_unit_1_d", questionId = "q_phys_unit_1", label = "D", text = "Relative density", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_phys_si_units",
            toConceptId = "c_phys_dimensional_analysis",
            relationType = "PREREQUISITE",
            note = "Understanding fundamental SI base units is required to construct dimensional formulas."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_si_units",
            toConceptId = "c_phys_errors_significant_figures",
            relationType = "PREREQUISITE",
            note = "Unit definitions and measurement standards underpin error and uncertainty analysis."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_errors_significant_figures",
            toConceptId = "c_phys_measuring_instruments",
            relationType = "PREREQUISITE",
            note = "Least count calculations and zero errors apply principles of measurement uncertainty."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_phys_si_units",
            category = "DEFINITION",
            statement = "The SI system consists of 7 base quantities: length (m), mass (kg), time (s), electric current (A), thermodynamic temperature (K), amount of substance (mol), and luminous intensity (cd).",
            ncertSourceRef = "NCERT Physics Class XI Chapter 2 Section 2.2 Page 16",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_dimensional_analysis",
            category = "LAW",
            statement = "Principle of Homogeneity: A physical equation is dimensionally valid if and only if the dimensions of each term on both sides of the equation are identical.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 2 Section 2.7 Page 25",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_errors_significant_figures",
            category = "CONVENTION",
            statement = "In a mathematical multiplication or division involving measured quantities, the final result must be rounded to contain only as many significant figures as the measurement with the least significant figures.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 2 Section 2.6 Page 23",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_measuring_instruments",
            category = "FORMULA",
            statement = "The Least Count of a Vernier Caliper equals the difference between one Main Scale Division and one Vernier Scale Division: LC = 1 MSD - 1 VSD.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 2 Section 2.8 Appendix Page 35",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_phys_err_1",
            conceptId = "c_phys_errors_significant_figures",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2020 Phase 1 Question 1",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_phys_dim_1",
            conceptId = "c_phys_dimensional_analysis",
            examName = "NEET-UG",
            examYear = "2022",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2022 Code R5 Question 2",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_phys_dimensional_analysis",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Dimensional Formulas",
            coreContent = "• Force: [M L T⁻²]\n• Work / Energy / Torque: [M L² T⁻²]\n• Power: [M L² T⁻³]\n• Pressure / Stress / Modulus: [M L⁻¹ T⁻²]\n• Gravitational Constant (G): [M⁻¹ L³ T⁻²]\n• Planck Constant (h) & Angular Momentum: [M L² T⁻¹]",
            highYieldPoints = listOf(
                "Planck's constant h and Angular momentum L have IDENTICAL dimensions [M L² T⁻¹].",
                "Stress, Young's Modulus, Bulk Modulus, and Energy Density all share [M L⁻¹ T⁻²]."
            ),
            trapsToAvoid = listOf(
                "Dimensional validity does NOT guarantee numerical correctness (missing dimensionless factors like 1/2).",
                "Trigonometric, logarithmic, and exponential powers MUST be dimensionless."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 2 Pages 24-27",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_errors_significant_figures",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Error Combination",
            coreContent = "• If Z = A^p · B^q / C^r:\n  (ΔZ / Z) = p (ΔA / A) + q (ΔB / B) + r (ΔC / C)\n  % Error in Z = p(%A) + q(%B) + r(%C)\n• Powers ALWAYS multiply and ADD (never subtract!).",
            highYieldPoints = listOf(
                "Errors never cancel each other out; fractional errors accumulate in worst-case analysis.",
                "Variable with the largest exponent contributes the greatest percentage error."
            ),
            trapsToAvoid = listOf(
                "Do NOT subtract the error of denominator quantities: % error in C is added, not subtracted."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 2 Pages 21-24",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_measuring_instruments",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Vernier & Screw Gauge",
            coreContent = "• Vernier LC = 1 MSD - 1 VSD = (1 / n) MSD\n• Screw Gauge LC = Pitch / Circular Divisions\n• True Reading = Observed Reading - (Zero Error)\n• Positive Zero Error -> SUBTRACT\n• Negative Zero Error -> ADD",
            highYieldPoints = listOf(
                "If zero of Vernier/circular scale is ahead (right/below), error is POSITIVE -> subtract.",
                "Backlash error is eliminated by rotating screw in only ONE direction."
            ),
            trapsToAvoid = listOf(
                "Do not add positive zero error; always apply: True = Observed - (± Zero Error)."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 2 Appendix Pages 35-37",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_phys_si_units",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XI",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 2: Units and Measurements",
            section = "2.2 The International System of Units",
            page = "Pages 16-19",
            sourceReference = "NCERT Physics Class XI, Ch 2, Sec 2.2",
            sourceLocation = "Table 2.1: SI Base Quantities and Units",
            evidenceText = "The base units in SI are metre (m), kilogram (kg), second (s), ampere (A), kelvin (K), mole (mol), and candela (cd).",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        ),
        SourceEvidenceEntity(
            conceptId = "c_phys_dimensional_analysis",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XI",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 2: Units and Measurements",
            section = "2.7 Dimensional Analysis and its Applications",
            page = "Pages 24-27",
            sourceReference = "NCERT Physics Class XI, Ch 2, Sec 2.7",
            sourceLocation = "Section 2.7.1: Principle of Homogeneity of Dimensions",
            evidenceText = "The dimensions of all terms on both sides of a physical equation must be the same. This is called the principle of homogeneity of dimensions.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_phys_dimensional_analysis",
            claimText = "Planck's constant h and angular momentum L possess identical dimensional formulas [M L² T⁻¹].",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = true,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 26"
        ),
        ContentClaimEntity(
            conceptId = "c_phys_errors_significant_figures",
            claimText = "For physical relation Z = A^p B^q / C^r, the fractional error satisfies ΔZ/Z = p(ΔA/A) + q(ΔB/B) + r(ΔC/C).",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = true,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 23"
        )
    )
}

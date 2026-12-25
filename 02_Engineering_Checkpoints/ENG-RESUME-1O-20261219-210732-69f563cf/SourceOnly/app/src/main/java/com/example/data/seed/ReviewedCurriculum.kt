package com.example.data.seed

import com.example.data.model.ConceptContentEntity

/** Corrections to identified shipped lessons. Learner progress and assessment IDs are unaffected. */
internal object ReviewedCurriculum {
    const val LINEAR_SYSTEMS = "c_math_system_linear_equations"
    const val TANGENTS_NORMALS = "c_math_tangents_normals"
    const val IONIC_EQUILIBRIUM = "c_jee_chem_ionic_equilibrium_buffers"
    const val DETERMINANTS_SOURCE =
        "OpenStax Precalculus 2e §9.8; NCERT Class XII Mathematics, Determinants §4.6"
    const val CRAMER_SUMMARY =
        "Cramer’s rule solves a square linear system A x = b when Δ = det(A) ≠ 0. " +
            "For each variable, replace its column of A with b to get determinant Δᵢ, then xᵢ = Δᵢ/Δ."
    const val SINGULAR_SYSTEM =
        "When Δ = 0, Cramer’s ratios are undefined. Use row reduction on the augmented matrix: " +
            "a contradictory row gives no solution; otherwise a singular square system has infinitely many solutions. " +
            "Even if every replacement determinant is zero, consistency still needs to be checked."
    const val CRAMER_EXAMPLE =
        "Example: 2x + y = 5 and x − y = 1. The coefficient determinant is −3. " +
            "Replacing the first column gives −6; replacing the second gives −3. " +
            "Therefore x = 2 and y = 1. Both satisfy the original equations."

    private const val PROJECTILE_MOTION = "c_phys_projectile_motion"
    private const val BANKED_ROADS = "c_phys_circular_dynamics"
    private const val CIRCUIT_RULES = "c_phys_kirchhoff_wheatstone"

    private const val JEE_PROJECTILE = "c_jee_phys_projectile_motion"
    private const val JEE_BANKED_ROADS = "c_jee_phys_friction_circular_banking"
    private const val JEE_CIRCUITS = "c_jee_phys_kirchhoff_circuits"

    val conceptIds = listOf(
        LINEAR_SYSTEMS, TANGENTS_NORMALS, IONIC_EQUILIBRIUM,
        PROJECTILE_MOTION, BANKED_ROADS, CIRCUIT_RULES, JEE_PROJECTILE, JEE_BANKED_ROADS, JEE_CIRCUITS
    )

    fun correct(content: ConceptContentEntity): ConceptContentEntity {
        if (content.version != 1 || !content.status.equals("published", ignoreCase = true)) return content
        return when {
            content.conceptId == LINEAR_SYSTEMS && content.id == "cc_math_system_linear_equations" ->
                content.copy(
                    explanationSimple = CRAMER_SUMMARY,
                    explanationStandard = "$CRAMER_SUMMARY\n\n$CRAMER_EXAMPLE\n\n$SINGULAR_SYSTEM",
                    explanationAdvanced = "$SINGULAR_SYSTEM\n\nA system is consistent exactly when the coefficient and augmented matrices have equal rank. A homogeneous square system is always consistent; it has nonzero solutions exactly when its coefficient matrix is singular. For the special matrix with rows (a − 1, 1, 1), (1, b − 1, 1), (1, 1, c − 1), use its determinant directly. Reciprocal simplifications require checking their denominators and must preserve the correct coefficients.",
                    examples = listOf(
                        CRAMER_EXAMPLE,
                        "For x + y + z = 6, x + 2y + 3z = 10 and x + 2y + λz = μ, the determinant is λ − 3. Infinitely many solutions require λ = 3 and μ = 10.",
                        "The equations x + y + z = 1, x + y + z = 2 and x + y + z = 3 give zero for all four determinants but are inconsistent."
                    ),
                    keyPoints = listOf(CRAMER_SUMMARY, SINGULAR_SYSTEM),
                    commonMistakes = listOf("Replace a column, not a row.", "Never divide by a zero determinant."),
                    visualSpec = """{"title":"Solving a square linear system","steps":[{"name":"Compute the coefficient determinant","desc":"If it is nonzero, the solution is unique."},{"name":"Replace one column at a time","desc":"Use the constants column to compute each replacement determinant."},{"name":"Handle a zero determinant separately","desc":"Use row reduction to check consistency."}]}""",
                    sourceNotes = DETERMINANTS_SOURCE
                )
            content.conceptId == TANGENTS_NORMALS && content.id == "cc_math_tangents_normals" ->
                content.copy(
                    explanationSimple = "At P(x₀, y₀), a finite derivative m = f′(x₀) gives the tangent y − y₀ = m(x − x₀). If m is nonzero, the normal is y − y₀ = −(x − x₀)/m. A horizontal tangent has a vertical normal. A vertical tangent has a horizontal normal.",
                    explanationStandard = content.explanationStandard
                        .replace("Vertical Tangent: dx/dy = 0 (tangent parallel to y-axis).",
                            "Vertical tangent: if a differentiable local parametrization has x′ = 0 and y′ ≠ 0, the tangent is x = x₀ and the normal is y = y₀.")
                        .replace("tan θ = |(m1 - m2) / (1 + m1 m2)|.",
                            "For finite slopes with 1 + m₁m₂ ≠ 0, tan θ = |(m₁ − m₂)/(1 + m₁m₂)| for the acute angle between the tangent lines. If 1 + m₁m₂ = 0, they are perpendicular. For a vertical tangent, compare directions directly.")
                        .replace("Orthogonal Curves: m1 · m2 = -1 at all points of intersection.",
                            "Orthogonality at an intersection means the tangent directions at that point are perpendicular.")
                        .replace("Tangent Curves: m1 = m2 (curves touch each other).",
                            "Equal finite slopes at an intersection give a common tangent; the curves can still cross."),
                    keyPoints = content.keyPoints.map {
                        if (it.startsWith("Orthogonal curves:")) "At an intersection, orthogonal tangents are perpendicular. For two finite slopes, m₁m₂ = −1." else it
                    },
                    visualSpec = """{"title":"Tangent and normal at a point","steps":[{"name":"Locate the point","desc":"On y = f(x), mark P(x₀, f(x₀))."},{"name":"Find the tangent direction","desc":"For a finite derivative, the tangent slope is f′(x₀)."},{"name":"Turn through a right angle","desc":"The normal is perpendicular to the tangent. A horizontal tangent gives a vertical normal."}]}"""
                )
            content.conceptId == IONIC_EQUILIBRIUM && content.id == "content_c_jee_chem_ionic_equilibrium_buffers" ->
                content.copy(
                    explanationStandard = """1. Weak monoprotic acid:
HA ⇌ H⁺ + A⁻. For initial concentration C and degree of dissociation α, Kₐ = Cα²/(1 − α) in the dilute concentration model with no added common ion and negligible ionization of water.
When α ≪ 1, [H⁺] ≈ √(Kₐ C) and pH ≈ (pKₐ − log₁₀ C)/2. Here C is the numerical concentration in mol/L relative to 1 mol/L.

2. Buffer solutions:
Acetic acid and sodium acetate (CH₃COOH and CH₃COONa): pH ≈ pKₐ + log₁₀([acetate]/[acetic acid]).
Aqueous ammonia and ammonium chloride (NH₃ and NH₄Cl): pOH ≈ pKᵦ + log₁₀([ammonium]/[ammonia]).
Use equilibrium concentrations in dilute buffers. pH + pOH = pK_w, approximately 14.00 at 25 °C.

3. Solubility product:
A_x B_y(s) ⇌ x A^(y+) + y B^(x−).
In the dilute concentration approximation K_sp ≈ [A^(y+)]^x[B^(x−)]^y. If dissolution into pure water is the only significant source of the ions and side reactions are negligible, [A^(y+)] = xs and [B^(x−)] = ys. Then K_sp ≈ x^x y^y s^(x+y).
Precipitation is favored when the ionic reaction quotient exceeds K_sp.""",
                    explanationAdvanced = "For a diprotic acid, calculate both dissociation equilibria and apply charge balance. A second-dissociation approximation requires checking the relative contributions of the first dissociation and water. For two sparingly soluble salts such as AgCl and AgBr with both solids present, apply both solubility equilibria with the same equilibrium silver-ion concentration. When neither salt has other significant ion sources or side reactions, [Ag⁺] ≈ s₁ + s₂.",
                    keyPoints = listOf(
                        "Equal conjugate acid and base activities give pH = pKₐ for an acidic buffer.",
                        "An added common ion suppresses weak-electrolyte dissociation under the usual dilute-solution assumptions.",
                        "At 25 °C, a dilute salt of a weak acid and a weak base can be estimated by pH ≈ 7 + (pKₐ − pKᵦ)/2 when the usual hydrolysis assumptions apply."
                    ),
                    commonMistakes = listOf(
                        "In pure water, CaF₂ gives [Ca²⁺] ≈ s and [F⁻] ≈ 2s, so K_sp ≈ 4s³ under the dilute approximation.",
                        "Include water autoionization when the added acid concentration is comparable to 10^(−7) mol/L at 25 °C."
                    ),
                    misconceptions = listOf("Neutral water has pH = pK_w/2. Neutral pH is approximately 7 at 25 °C; it depends on temperature."),
                    sourceNotes = "NCERT Class XI Chemistry, Equilibrium; OpenStax Chemistry 2e §§14.6 and 15.1"
                )
            content.conceptId == PROJECTILE_MOTION && content.id == "cc_phys_projectile_motion" ->
                content.copy(
                    explanationStandard = content.explanationStandard
                        .replace("A body projected with initial speed u at angle θ with the horizontal:",
                            "Assume uniform downward gravity and negligible air resistance. Take y = 0 at launch. Let u be the launch speed and θ the angle above the horizontal.")
                        .replace("  In terms of Horizontal Range R:",
                            "  If the landing point is at launch height, write the path in terms of range R:")
                        .replace("4. Key Projectile Parameters:",
                            "4. Projectile measurements:\nThe flight time and range formulas below assume landing at launch height. The maximum height is measured above the launch point."),
                    explanationAdvanced = content.explanationAdvanced
                        .replace("At launch point: r_c = u² / (g cos θ).",
                            "At launch with 0° ≤ θ < 90°: r_c = u² / (g cos θ). A vertical launch follows a straight line."),
                    keyPoints = content.keyPoints.map {
                        when {
                            it.startsWith("Range is maximum") -> "For fixed launch speed and equal launch and landing heights, range is greatest at θ = 45°."
                            it.startsWith("Complementary") -> "At fixed launch speed and equal launch and landing heights, complementary angles give equal ranges."
                            it.startsWith("R tan") -> "For equal launch and landing heights, R tan θ = 4 H."
                            else -> it
                        }
                    },
                    misconceptions = content.misconceptions.map {
                        if (it.contains("complementary angles")) "At fixed launch speed and equal launch and landing heights, complementary angles give equal ranges. Of two distinct complementary launch angles, the larger angle gives a longer flight time." else it
                    },
                    sourceNotes = "OpenStax University Physics Volume 1, §4.3 Projectile Motion"
                )
            content.conceptId == BANKED_ROADS && content.id == "cc_phys_circular_dynamics" ->
                content.copy(
                    explanationStandard = content.explanationStandard
                        .replace("No Friction Required, zero tire wear", "No sideways friction required")
                        .replace("v_max = √[ r g · ((μ_s + tan θ) / (1 - μ_s tan θ)) ].",
                            "If μ_s tan θ < 1, v_max = √[ r g · ((μ_s + tan θ) / (1 − μ_s tan θ)) ]. Otherwise this ideal model gives no finite upper bound from lateral slip alone.")
                        .replace("v_min = √[ r g · ((tan θ - μ_s) / (1 + μ_s tan θ)) ].",
                            "If tan θ > μ_s, v_min = √[ r g · ((tan θ − μ_s) / (1 + μ_s tan θ)) ]. If tan θ ≤ μ_s, the minimum is zero because static friction can hold a stationary vehicle.")
                        .replace("• Speed at horizontal position:", "• Speed at the side of the circle for the minimum-energy complete loop:"),
                    keyPoints = content.keyPoints.map {
                        if (it.startsWith("Max speed on rough banked road")) "For μ_s tan θ < 1, the banking model gives v_max = √[r g (μ_s + tan θ) / (1 − μ_s tan θ)]." else it
                    },
                    sourceNotes = "OpenStax University Physics Volume 1, §6.3 for banking; Newton’s second law and mechanical energy conservation for the ideal vertical-circle model."
                )
            content.conceptId == CIRCUIT_RULES && content.id == "cc_phys_kirchhoff_wheatstone" ->
                content.copy(
                    explanationStandard = content.explanationStandard
                        .replace("At any circuit junction, the algebraic sum of currents entering the junction equals the sum of currents leaving:", "At any circuit junction with no charge accumulating, the total current entering equals the total current leaving:")
                        .replace("  Σ I_in = Σ I_out  or  Σ I = 0.", "  Σ I_in = Σ I_out. Equivalently, the signed sum is zero when incoming and outgoing currents carry opposite signs.")
                        .replace("    * Traversing cell from negative to positive terminal: gain (+ E).", "    * Traversing an ideal cell from negative to positive terminal: +E. For a real cell, account for its internal resistance separately.")
                        .replace("    * Traversing cell from positive to negative terminal: drop (- E).", "    * Traversing an ideal cell from positive to negative terminal: −E."),
                    sourceNotes = "NCERT Class XII Physics, Current Electricity, §§3.10, 3.12 and 3.13 (2025–26 reprint)."
                )
            content.conceptId == JEE_PROJECTILE && content.id == "content_c_jee_phys_projectile_motion" ->
                content.copy(
                    explanationSimple = "For a projectile with nonzero horizontal launch velocity, the trajectory is a parabola when air resistance is negligible and gravity is uniform. The horizontal velocity stays constant while the vertical velocity decreases at rate g.",
                    explanationStandard = """Take the origin at the launch point. Neglect air resistance and take gravity as uniform and downward.

1. Horizontal motion: v_x = u cos θ and x = (u cos θ)t.
2. Vertical motion: v_y = u sin θ − gt and y = (u sin θ)t − gt²/2.
3. With nonzero horizontal velocity, eliminating t gives y = x tan θ − gx²/(2u² cos² θ).
4. For an upward launch, the maximum height above launch is H = u² sin² θ/(2g).
5. If the projectile returns to launch height, T = 2u sin θ/g and R = u² sin(2θ)/g. At a different landing height, solve the vertical displacement equation for the time of impact, then use x = (u cos θ)t.""",
                    explanationAdvanced = content.explanationAdvanced.replace(
                        "Radius of curvature: rho = v^3 / (g * cos(phi)) where phi is the angle of velocity with horizontal.",
                        "For nonvertical velocity at angle φ to the horizontal, the normal component of acceleration has magnitude g |cos φ|. The local radius of curvature is ρ = v²/(g |cos φ|). Vertical motion is along a straight line."
                    ),
                    examples = listOf(
                        "A projectile launched at 20 m/s and 30° lands at launch height. Using g = 9.8 m/s², its range is (400 × sin 60°)/9.8 ≈ 35.35 m.",
                        "For equal launch and landing heights and fixed launch speed, 30° and 60° give equal ranges but different times of flight."
                    ),
                    keyPoints = listOf(
                        "Horizontal velocity stays constant if gravity is uniform and air resistance is negligible.",
                        "At the highest point, v_y = 0. For a nonvertical launch, speed there is |u cos θ|.",
                        "At fixed launch speed and equal launch and landing heights, the maximum range occurs at θ = 45°."
                    ),
                    sourceNotes = "OpenStax University Physics Volume 1, §§4.3 and 4.4 (projectile motion and normal acceleration)."
                )
            content.conceptId == JEE_BANKED_ROADS && content.id == "content_c_jee_phys_friction_circular_banking" ->
                content.copy(
                    explanationSimple = "Static friction opposes impending relative slipping, while kinetic friction opposes actual sliding. On a banked bend, the normal force has an inward component. The direction of static friction depends on the vehicle’s speed.",
                    explanationStandard = content.explanationStandard
                        .replace("Maximum safe speed: v_max", "For μ_s tan θ < 1, maximum speed without slipping: v_max")
                        .replace("Minimum safe speed: v_min", "For tan θ > μ_s, minimum speed without slipping: v_min")
                        .replace("banking angle theta, friction mu", "banking angle θ, static friction coefficient μ_s")
                        .replace("tan(theta) + mu)", "tan(theta) + mu_s)")
                        .replace("mu * tan(theta)", "mu_s * tan(theta)")
                        .replace("tan(theta) - mu)", "tan(theta) - mu_s)")
                        .replace("Optimum speed (zero lateral friction): v_opt = sqrt(R * g * tan(theta))",
                            "At the ideal speed v₀ = √(R g tan θ), no sideways friction is needed. If tan θ ≤ μ_s, static friction can hold the vehicle at rest. If μ_s tan θ ≥ 1, the ideal model gives no finite upper bound from lateral slipping alone."),
                    explanationAdvanced = content.explanationAdvanced
                        .replace("with friction coefficient mu between blocks", "with static coefficient μ_s and kinetic coefficient μ_k between blocks")
                        .replace("a_max = mu * g", "a_max = mu_s * g")
                        .replace("F_common = (m1 + m2) * mu * g", "F_common = (m1 + m2) * mu_s * g")
                        .replace("a1 = mu * g", "a1 = mu_k * g")
                        .replace("F - mu * m1 * g", "F - mu_k * m1 * g"),
                    keyPoints = content.keyPoints.map {
                        if (it.contains("eliminates tire wear")) "At the ideal banking speed, no sideways friction is needed." else it
                    },
                    sourceNotes = "OpenStax University Physics Volume 1, §§6.2 and 6.3 (friction and centripetal force)."
                )
            content.conceptId == JEE_CIRCUITS && content.id == "content_c_jee_phys_kirchhoff_circuits" ->
                content.copy(
                    keyPoints = content.keyPoints.map {
                        if (it.startsWith("In RC circuits")) "An initially uncharged capacitor has zero voltage at the instant charging begins. In DC steady state, an ideal capacitor carries no current." else it
                    }
                )
            else -> content
        }
    }
}

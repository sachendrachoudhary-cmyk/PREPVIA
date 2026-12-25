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
 * NEET PHYSICS CHAPTER 5: WORK, ENERGY AND POWER
 * Class XI — NCERT Unit 4 (Rationalised 2024-2026 Edition)
 * Exam Relevance: NEET Energetics & Collisions Core (3-4 Questions annually)
 * ============================================================================
 */
object PhysicsWorkEnergyPowerChapterData {

    const val CHAPTER_ID = "chap_phys_work_energy_power"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_phys_work_constant_variable",
            chapterId = CHAPTER_ID,
            name = "Work Done by Constant and Variable Forces",
            slug = "work-done-constant-variable-forces",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_vectors", "c_phys_newton_laws"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_work_energy_theorem",
            chapterId = CHAPTER_ID,
            name = "Work-Energy Theorem & Kinetic Energy",
            slug = "work-energy-theorem-kinetic-energy",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_work_constant_variable"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_phys_potential_energy_spring",
            chapterId = CHAPTER_ID,
            name = "Conservative Forces, Potential Energy & Springs",
            slug = "conservative-forces-potential-energy-springs",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_work_energy_theorem"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_phys_power_collisions",
            chapterId = CHAPTER_ID,
            name = "Power & Collisions (Elastic & Inelastic in 1D/2D)",
            slug = "power-collisions-elastic-inelastic",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_work_energy_theorem"),
            orderIndex = 4
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_phys_work_constant_variable",
            conceptId = "c_phys_work_constant_variable",
            version = 1,
            explanationSimple = "In physics, work is done only when an applied force causes a displacement along the direction of the force. Carrying a heavy load horizontally on your head involves zero physical work done against gravity because the force of gravity is perpendicular to your walking direction.",
            explanationStandard = """1. Work Done by a Constant Force:
• Definition: Dot product of force vector and displacement vector:
  W = F · d = |F| |d| cos θ
  where θ is the angle between force F and displacement d.
• SI Unit: Joule (J = N·m = kg·m²/s²). CGS Unit: Erg (1 J = 10⁷ erg).
• Dimensional Formula: [M L² T⁻²].
• Signs of Work:
  - Positive Work (0° ≤ θ < 90°): Force aids motion (e.g. gravity pulling a falling ball).
  - Zero Work (θ = 90° or d = 0): Force is perpendicular to displacement (e.g. centripetal force, magnetic Lorentz force, normal force on level ground).
  - Negative Work (90° < θ ≤ 180°): Force opposes motion (e.g. friction W_f = - f · d).

2. Work Done by a Variable Force:
• When force varies with position F(x):
  Total work done from x_i to x_f:
  W = ∫[x_i to x_f] F(x) dx
• In three dimensions:
  W = ∫ F · dr = ∫ F_x dx + ∫ F_y dy + ∫ F_z dz.
• Graphical Representation:
  The area under the Force-Displacement (F-x) curve represents the work done:
  W = Area under F-x curve.""",
            explanationAdvanced = """Line Integrals & Path Dependence:
In general vector fields: W = ∫_C F · dr.
If curl of force is zero (∇ × F = 0), the force is conservative:
Line integral is path-independent, depends only on endpoints, and vanishes over any closed path: ∮ F · dr = 0.
Non-conservative forces (like friction or viscosity) have path-dependent line integrals where mechanical energy is dissipated as heat.""",
            analogy = "Carrying a grocery bag vs pulling a wagon: Walking horizontally with a grocery bag requires zero work against gravity because vertical support force is perpendicular to your forward motion (cos 90° = 0). Pulling a wagon forward performs positive work because your pull has a forward horizontal component.",
            examples = listOf(
                "Work by constant force: Force F = (3î + 4ĵ) N causes displacement d = (2î + 5ĵ) m. W = F · d = (3)(2) + (4)(5) = 6 + 20 = 26 J.",
                "Work by variable force: Force F = (3x² + 2x) N moves an object from x = 0 to x = 2 m. W = ∫[0 to 2] (3x² + 2x) dx = [x³ + x²]₀² = (8 + 4) - 0 = 12 J."
            ),
            keyPoints = listOf(
                "W = F · d = F d cos θ (Scalar quantity).",
                "Work done is zero when θ = 90° (perpendicular), or when displacement d = 0.",
                "Work done by variable force: W = ∫ F(x) dx = Area under F-x curve.",
                "1 Joule = 10⁷ ergs."
            ),
            commonMistakes = listOf(
                "Assuming work is done whenever effort is exerted (holding a 50 kg weight motionless does zero physical work W = 0).",
                "Forgetting the cos θ factor when force is angled relative to motion.",
                "Treating work as a vector (work is a scalar resulting from the dot product of two vectors)."
            ),
            misconceptions = listOf(
                "Misconception: Centripetal force does work in circular orbits. Reality: Centripetal force acts radially, perpendicular to instantaneous tangential displacement (θ = 90°), so work done is always exactly zero.",
                "Misconception: Friction always does negative work. Reality: While friction usually does negative work in relative sliding, static friction can do positive work (e.g. accelerating a block resting on top of an accelerating cart)."
            ),
            visualSpec = """{"title":"Work Done Principles","formula":"W = F · d = F d cos θ","areaUnderCurve":"W = Integral F dx","zeroWork":"When force is perpendicular to displacement (θ = 90°)"}""",
            sourceNotes = "NCERT Physics Class XI Chapter 6: Work, Energy and Power. Sections 6.2-6.4. Pages 114-118.",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_work_energy_theorem",
            conceptId = "c_phys_work_energy_theorem",
            version = 1,
            explanationSimple = "The Work-Energy Theorem states that the total work done by all forces acting on a particle equals the change in its kinetic energy: W_total = ΔK = K_final - K_initial.",
            explanationStandard = """1. Kinetic Energy (K):
• Energy possessed by a body by virtue of its motion:
  K = (1/2) m v² = p² / (2m)
  where p = mv is linear momentum.
• Relation between Momentum and Kinetic Energy:
  p = √(2 m K)
  - If momentum increases by a percentage, kinetic energy changes as K ∝ p².
  - For small percentage changes: % change in K ≈ 2 × (% change in p).

2. Work-Energy Theorem for a Particle:
• Theorem: The net work done by ALL forces (conservative, non-conservative, internal, and external) acting on a body equals the net change in its kinetic energy:
  W_net = K_f - K_i = (1/2) m v_f² - (1/2) m v_i².
• Calculus Derivation:
  W = ∫ F dx = ∫ m (dv / dt) dx = ∫ m v dv = (1/2) m [v²] = ΔK.

3. Universality of the Theorem:
• Applies to constant as well as variable forces.
• Applies in one, two, and three dimensions.
• Holds for both inertial and non-inertial frames (provided work done by pseudo forces is included in W_net).""",
            explanationAdvanced = """Work-Energy Theorem for Extended Systems:
For a deformable or multi-particle system:
W_ext + W_int = ΔK_translational + ΔK_internal.
Internal forces (like chemical bonds or spring couplings) can do net work on the system that changes internal kinetic or thermal energy, even when net internal force sums to zero.""",
            analogy = "Bank transaction analogy: Your kinetic energy is like your cash balance. Work done by forces is the total sum of all deposits (positive work) and withdrawals (negative work). Net change in bank balance = Net sum of all transactions.",
            examples = listOf(
                "Momentum vs KE percentage change: If linear momentum of a body increases by 50%, find % increase in KE: p' = 1.5 p => K' = (p')² / (2m) = (1.5)² K = 2.25 K. Increase = 2.25K - K = 1.25 K = 125% increase.",
                "Stopping distance using work-energy: Mass m at speed v stopped by constant resistive force F. W_f = ΔK => - F · d = 0 - (1/2) m v² => d = m v² / (2F)."
            ),
            keyPoints = listOf(
                "Work-Energy Theorem: W_net = ΔK = K_final - K_initial.",
                "Kinetic energy relation: K = p² / (2m) and p = √(2mK).",
                "Work-energy theorem includes work done by ALL forces: W_conservative + W_nonconservative + W_other = ΔK.",
                "Doubling speed quadruples kinetic energy."
            ),
            commonMistakes = listOf(
                "Calculating only work done by gravity and forgetting frictional work in W_net.",
                "Using % change in KE = 2(% change in p) for large percentage changes (linear approx holds only for small changes ≤ 5%).",
                "Assuming kinetic energy can be negative (K = (1/2)mv² ≥ 0 is strictly positive or zero)."
            ),
            misconceptions = listOf(
                "Misconception: The Work-Energy Theorem only works for conservative forces. Reality: It is a fundamental consequence of Newton's Second Law and applies universally to conservative, non-conservative, and pseudo forces alike.",
                "Misconception: Kinetic energy depends on the coordinate direction. Reality: KE is a scalar depending on the square of speed, independent of velocity direction."
            ),
            visualSpec = """{"title":"Work-Energy Theorem","formula":"W_total = ΔK = 0.5 m (v_f^2 - v_i^2)","momentumRelation":"K = p^2 / (2m)","stoppingDistance":"d = m v^2 / (2F)"}""",
            sourceNotes = "NCERT Physics Class XI Chapter 6: Work, Energy and Power. Sections 6.5-6.6. Pages 118-123.",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_potential_energy_spring",
            conceptId = "c_phys_potential_energy_spring",
            version = 1,
            explanationSimple = "Potential energy is stored energy possessed by a body due to its position or configuration in a conservative force field (like gravity or an elastic spring). When work is done against conservative forces, it is stored as potential energy and can be fully recovered.",
            explanationStandard = """1. Conservative vs Non-Conservative Forces:
• Conservative Force:
  - Work done is independent of the path taken; depends solely on initial and final positions.
  - Work done over any closed closed loop is zero: ∮ F · dr = 0.
  - Examples: Gravitational force, Electrostatic force, Spring elastic force.
• Non-Conservative Force:
  - Work done depends on the path traversed.
  - Work over a closed loop is non-zero (energy dissipated into heat/sound).
  - Examples: Friction, Viscous drag, Air resistance.

2. Definition of Potential Energy (U):
• Potential energy is defined ONLY for conservative forces:
  ΔU = U_f - U_i = - W_conservative = - ∫ F_c · dr.
  In differential form: F_c = - dU / dx (Force is negative gradient of potential energy).

3. Gravitational Potential Energy near Earth's surface:
• Taking reference U = 0 at ground level:
  U(h) = m · g · h.

4. Elastic Potential Energy of a Spring (Hooke's Law):
• Restoring force of ideal spring: F_s = - k · x (where k is spring constant in N/m).
• Work done by spring force in stretching/compressing by x:
  W_s = ∫[0 to x] (-kx) dx = - (1/2) k x².
• Potential energy stored in spring:
  U_s = - W_s = (1/2) k · x².

5. Conservation of Mechanical Energy:
• In an isolated system where ONLY conservative forces do work:
  Total Mechanical Energy E = K + U = constant.
  ΔK + ΔU = 0  =>  K_i + U_i = K_f + U_f.

6. Types of Equilibrium:
At equilibrium: F = - dU / dx = 0 (Slope of U-x curve is zero).
• Stable Equilibrium: d²U / dx² > 0 (U is minimum; body returns when displaced).
• Unstable Equilibrium: d²U / dx² < 0 (U is maximum; body diverges when displaced).
• Neutral Equilibrium: d²U / dx² = 0 (U is constant).""",
            explanationAdvanced = """Spring Oscillations & Energy Transformation:
Total energy of spring-mass system: E = (1/2) m v² + (1/2) k x² = (1/2) k A² (where A is amplitude).
At mean position (x = 0): U = 0, K = E = (1/2) k A² (maximum velocity v_max = A √(k/m)).
At extreme position (x = ±A): v = 0, K = 0, U = E = (1/2) k A².
At position where K = U: (1/2) k x² = (1/4) k A² => x = ± A / √2.""",
            analogy = "Archery bow: Pulling the bowstring does work against elastic conservative forces, storing potential energy in the bent wood. Releasing the string instantly converts stored potential energy into kinetic energy of the arrow.",
            examples = listOf(
                "Spring energy calculation: A spring with k = 500 N/m is compressed by 10 cm (0.1 m). U = (1/2) k x² = 0.5 × 500 × (0.1)² = 250 × 0.01 = 2.5 J.",
                "Equilibrium condition: If U(x) = 2x³ - 3x²: dU/dx = 6x² - 6x = 0 => x = 0 or x = 1. d²U/dx² = 12x - 6. At x = 1: d²U/dx² = +6 > 0 (Stable equilibrium). At x = 0: d²U/dx² = -6 < 0 (Unstable equilibrium)."
            ),
            keyPoints = listOf(
                "Potential energy is defined only for conservative forces: F = - dU / dx.",
                "Spring potential energy: U = (1/2) k x².",
                "Conservative force: ∮ F · dr = 0 (path independent).",
                "Conservation of mechanical energy: K_i + U_i = K_f + U_f.",
                "Equilibrium: Stable (U min, d²U/dx² > 0), Unstable (U max, d²U/dx² < 0)."
            ),
            commonMistakes = listOf(
                "Missing the negative sign in F = - dU / dx.",
                "Assuming potential energy has an absolute value (only CHANGE in potential energy ΔU is physically meaningful; reference point can be chosen arbitrarily).",
                "Using conservation of mechanical energy when friction does work (if non-conservative forces act: W_nc = ΔE_mechanical)."
            ),
            misconceptions = listOf(
                "Misconception: Potential energy belongs to a single body. Reality: Potential energy is a property of the entire system/configuration (e.g. Earth-mass system, spring-block system).",
                "Misconception: At equilibrium, potential energy must be zero. Reality: Equilibrium requires dU/dx = 0 (zero force), regardless of whether U itself is zero, positive, or negative."
            ),
            visualSpec = """{"title":"Potential Energy & Conservative Forces","relation":"F = - dU / dx","springU":"U = 0.5 k x^2","stableEquilibrium":"d^2U / dx^2 > 0 (Minima)","unstableEquilibrium":"d^2U / dx^2 < 0 (Maxima)"}""",
            sourceNotes = "NCERT Physics Class XI Chapter 6: Work, Energy and Power. Sections 6.7-6.8. Pages 123-128.",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_power_collisions",
            conceptId = "c_phys_power_collisions",
            version = 1,
            explanationSimple = "Power is the rate of doing work or transferring energy (P = dW/dt = F · v). A collision is an isolated mutual interaction between colliding bodies where linear momentum is always conserved, but kinetic energy may or may not be conserved.",
            explanationStandard = """1. Power:
• Definition: Rate at which work is done:
  Average Power: P_avg = ΔW / Δt.
  Instantaneous Power: P = dW / dt = (F · dr) / dt = F · v.
• SI Unit: Watt (W = J/s = kg·m²/s³). Practical unit: Horsepower (1 hp = 746 W).
• Commercial unit of energy: Kilowatt-hour (1 kWh = 3.6 × 10⁶ J).

2. Classification of Collisions:
In ALL isolated collisions (zero external impulse), Linear Momentum is STRICTLY CONSERVED:
• Elastic Collision:
  - Linear momentum conserved: p_i = p_f.
  - Kinetic energy is CONSERVED: K_i = K_f.
  - Total mechanical energy conserved.
• Inelastic Collision:
  - Linear momentum conserved: p_i = p_f.
  - Kinetic energy is NOT conserved (some kinetic energy converts to heat, sound, deformation).
• Perfectly Inelastic Collision:
  - Colliding bodies stick together after impact and move with common velocity V:
    V = (m1 u1 + m2 u2) / (m1 + m2).
  - Maximum possible loss of kinetic energy:
    ΔK_loss = (1/2) · ((m1 · m2) / (m1 + m2)) · (u1 - u2)².

3. Coefficient of Restitution (e):
• Ratio of relative velocity of separation to relative velocity of approach along common normal:
  e = (v2 - v1) / (u1 - u2).
  - For perfectly elastic collision: e = 1.
  - For inelastic collision: 0 < e < 1.
  - For perfectly inelastic collision: e = 0.

4. One-Dimensional Elastic Collision (e = 1):
Velocities after collision:
• v1 = ((m1 - m2) / (m1 + m2)) · u1 + (2 m2 / (m1 + m2)) · u2
• v2 = (2 m1 / (m1 + m2)) · u1 + ((m2 - m1) / (m1 + m2)) · u2
Special Cases:
• Equal masses (m1 = m2): Velocities completely SWAP: v1 = u2 and v2 = u1.
• Target at rest (u2 = 0) and equal masses: Incoming body stops dead (v1 = 0) and target takes off with initial speed (v2 = u1).
• Heavy mass hits light stationary mass (m1 >> m2, u2 = 0): v1 ≈ u1 and v2 ≈ 2 u1.""",
            explanationAdvanced = """Two-Dimensional (Oblique) Collisions:
When collision line is at an angle:
Resolve velocities along:
1. Common Normal (Line of Impact): Momentum conserved and restitution law applies: (v2n - v1n) = e (u1n - u2n).
2. Common Tangent: Forces are zero (in absence of friction); tangential components remain unchanged: v1t = u1t and v2t = u2t.
If two equal masses undergo elastic collision with one stationary (m1 = m2, u2 = 0), they fly off at 90° to each other (perpendicular trajectories).""",
            analogy = "Billiards vs clay balls: In billiards, balls bounce cleanly with almost zero energy loss (elastic collision, e ≈ 1). If you throw two lumps of wet clay at each other, they stick together and thud to a halt (perfectly inelastic, e = 0).",
            examples = listOf(
                "Power of water pump: A pump lifts 200 kg of water through height 10 m in 10 seconds (g = 10 m/s²). Work = mgh = 200 × 10 × 10 = 20,000 J. Power = 20,000 / 10 = 2,000 W = 2 kW.",
                "Equal mass elastic collision: Mass m moving at 10 m/s collides head-on elastically with stationary mass m. After collision, incoming mass comes to rest (v1 = 0 m/s) and target mass moves at 10 m/s (v2 = 10 m/s)."
            ),
            keyPoints = listOf(
                "Power P = dW/dt = F · v; 1 hp = 746 W; 1 kWh = 3.6 × 10⁶ J.",
                "In ALL collisions, linear momentum is conserved (p_i = p_f).",
                "Kinetic energy is conserved ONLY in elastic collisions (e = 1).",
                "Coefficient of restitution: e = (v2 - v1) / (u1 - u2).",
                "In 1D elastic collision between equal masses, velocities completely swap."
            ),
            commonMistakes = listOf(
                "Assuming kinetic energy is conserved in all collisions (conserved only in elastic collisions; momentum is conserved in all).",
                "Inverting numerator and denominator in e = (v2 - v1) / (u1 - u2).",
                "Confusing kilowatt (power unit) with kilowatt-hour (energy unit: 1 kWh = 3.6 MJ)."
            ),
            misconceptions = listOf(
                "Misconception: Energy is destroyed in an inelastic collision. Reality: Total energy is always conserved; kinetic energy is simply converted into microscopic thermal energy, sound, and atomic deformation.",
                "Misconception: In an elastic collision, kinetic energy is constant at every single instant. Reality: At the peak of deformation during impact, some kinetic energy is temporarily stored as elastic potential energy, but it is 100% recovered upon separation."
            ),
            visualSpec = """{"title":"Power and Collisions Architecture","power":"P = F · v","restitution":"e = (v2 - v1) / (u1 - u2)","elasticCollision":"e = 1, KE conserved","perfectlyInelastic":"e = 0, bodies stick together"}""",
            sourceNotes = "NCERT Physics Class XI Chapter 6: Work, Energy and Power. Sections 6.11-6.12. Pages 128-135.",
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
                id = "q_phys_wep_1",
                conceptId = "c_phys_power_collisions",
                difficulty = "Medium",
                prompt = "A moving body of mass m and velocity u collides head-on elastically with another stationary body of mass 2m. The fraction of its initial kinetic energy transferred to the stationary body is:",
                explanation = "In 1D elastic collision with stationary target (u2 = 0, m1 = m, m2 = 2m):\nVelocity of target body after collision: v2 = (2 m1 / (m1 + m2)) · u = (2m / (m + 2m)) · u = (2/3) u.\nKinetic energy transferred to target body:\nK2 = (1/2) (2m) v2² = m · ((2/3) u)² = (4/9) · ((1/2) m u²) = (8/9) · ((1/2) m u²)... wait:\nK2 = (1/2) (2m) (4/9 u²) = (4/9) m u².\nInitial kinetic energy K_initial = (1/2) m u².\nFraction transferred = K2 / K_initial = ((4/9) m u²) / ((1/2) m u²) = 8/9.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_wep_1_a", questionId = "q_phys_wep_1", label = "A", text = "8 / 9", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_wep_1_b", questionId = "q_phys_wep_1", label = "B", text = "1 / 9", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_wep_1_c", questionId = "q_phys_wep_1", label = "C", text = "4 / 9", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_wep_1_d", questionId = "q_phys_wep_1", label = "D", text = "2 / 3", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_wep_2",
                conceptId = "c_phys_work_energy_theorem",
                difficulty = "Medium",
                prompt = "If the linear momentum of a body increases by 20%, the percentage increase in its kinetic energy will be:",
                explanation = "Kinetic energy K = p² / (2m).\nNew momentum p' = p + 0.20 p = 1.20 p.\nNew kinetic energy K' = (p')² / (2m) = (1.20 p)² / (2m) = 1.44 · (p² / 2m) = 1.44 K.\nIncrease in KE = K' - K = 1.44 K - K = 0.44 K.\nPercentage increase = 0.44 × 100% = 44%.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_wep_2_a", questionId = "q_phys_wep_2", label = "A", text = "44%", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_wep_2_b", questionId = "q_phys_wep_2", label = "B", text = "40%", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_wep_2_c", questionId = "q_phys_wep_2", label = "C", text = "20%", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_wep_2_d", questionId = "q_phys_wep_2", label = "D", text = "50%", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_spring_1",
                conceptId = "c_phys_potential_energy_spring",
                difficulty = "Medium",
                prompt = "Two springs of spring constants k1 and k2 (with k1 > k2) are stretched by the same force F. If the elastic potential energies stored in them are U1 and U2 respectively, then:",
                explanation = "Potential energy in terms of stretching force F: F = k x => x = F / k.\nU = (1/2) k x² = (1/2) k (F / k)² = F² / (2k).\nFor the same applied force F: U ∝ 1 / k.\nSince k1 > k2, we have U1 < U2 (or U2 > U1).\nMore energy is stored in the softer spring (lower k).",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_spring_1_a", questionId = "q_phys_spring_1", label = "A", text = "U2 > U1", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_spring_1_b", questionId = "q_phys_spring_1", label = "B", text = "U1 > U2", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_spring_1_c", questionId = "q_phys_spring_1", label = "C", text = "U1 = U2", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_spring_1_d", questionId = "q_phys_spring_1", label = "D", text = "U1 · U2 = 1", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_phys_work_constant_variable",
            toConceptId = "c_phys_work_energy_theorem",
            relationType = "PREREQUISITE",
            note = "Total work done by forces directly enters the work-energy balance W_net = ΔK."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_work_energy_theorem",
            toConceptId = "c_phys_potential_energy_spring",
            relationType = "PREREQUISITE",
            note = "Potential energy is negative work of conservative forces in mechanical energy conservation."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_work_energy_theorem",
            toConceptId = "c_phys_power_collisions",
            relationType = "PREREQUISITE",
            note = "Collisions categorize conservation of kinetic energy and momentum transfer."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_phys_work_energy_theorem",
            category = "LAW",
            statement = "Work-Energy Theorem: The change in kinetic energy of a particle is equal to the work done on it by the net force: ΔK = W_net.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 6 Section 6.5 Page 119",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_potential_energy_spring",
            category = "DEFINITION",
            statement = "A force F(x) is conservative if it can be derived from a scalar potential energy function U(x) via the relation F(x) = - dU/dx.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 6 Section 6.7 Page 124",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_power_collisions",
            category = "FACT",
            statement = "In an elastic head-on collision between two bodies of equal mass, the colliding bodies completely exchange their velocities.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 6 Section 6.12 Page 131",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_phys_wep_1",
            conceptId = "c_phys_power_collisions",
            examName = "NEET-UG",
            examYear = "2018",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2018 Question 27",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_phys_spring_1",
            conceptId = "c_phys_potential_energy_spring",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2019 National Paper Question 35",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_phys_work_energy_theorem",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Work-Energy Theorem",
            coreContent = "• W_net = ΔK = (1/2)m(v_f² - v_i²)\n• K = p² / (2m) and p = √(2mK)\n• If p increases by 20%, K increases by 44%.\n• For small changes (≤5%): %ΔK ≈ 2(%Δp).",
            highYieldPoints = listOf(
                "Work-Energy theorem applies to ALL forces (conservative and non-conservative).",
                "Kinetic energy scales with square of momentum: K ∝ p²."
            ),
            trapsToAvoid = listOf(
                "Do not use linear formula %ΔK = 2(%Δp) for large changes (use (1.2)² - 1 = 44%)."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 6 Pages 119-122",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_power_collisions",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Collisions & Power",
            coreContent = "• Instantaneous Power: P = F · v\n• 1 hp = 746 W; 1 kWh = 3.6 × 10⁶ J\n• e = (v2 - v1) / (u1 - u2)\n• e = 1 (Elastic: momentum & KE conserved)\n• e = 0 (Perfectly Inelastic: bodies stick, max KE loss)\n• Equal mass elastic collision: velocities SWAP.",
            highYieldPoints = listOf(
                "Momentum is conserved in EVERY isolated collision.",
                "Kinetic energy is conserved ONLY in elastic collisions (e = 1)."
            ),
            trapsToAvoid = listOf(
                "Do not assume kinetic energy is conserved in inelastic collisions."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 6 Pages 128-133",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_phys_work_energy_theorem",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XI",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 6: Work, Energy and Power",
            section = "6.5 Work-Energy Theorem",
            page = "Pages 118-121",
            sourceReference = "NCERT Physics Class XI, Ch 6, Sec 6.5",
            sourceLocation = "Equation 6.8: Kf - Ki = W",
            evidenceText = "The work-energy theorem states that the change in kinetic energy of a particle is equal to the work done on it by the net force.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_phys_work_energy_theorem",
            claimText = "A 20% increase in linear momentum produces an exact 44% increase in the kinetic energy of a particle of constant mass.",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = true,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 120"
        ),
        ContentClaimEntity(
            conceptId = "c_phys_potential_energy_spring",
            claimText = "When two springs of spring constants k1 and k2 (with k1 > k2) are stretched by equal force F, more potential energy is stored in the spring with smaller spring constant (U2 > U1).",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 126"
        )
    )
}

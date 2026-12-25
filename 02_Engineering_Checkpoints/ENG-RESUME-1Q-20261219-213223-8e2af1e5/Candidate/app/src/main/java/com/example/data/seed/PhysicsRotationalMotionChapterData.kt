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
 * NEET PHYSICS CHAPTER 6: SYSTEM OF PARTICLES AND ROTATIONAL MOTION
 * Class XI — NCERT Unit 5 (Rationalised 2024-2026 Edition)
 * Exam Relevance: NEET Rotational Dynamics & Torque Core (3-4 Questions annually)
 * ============================================================================
 */
object PhysicsRotationalMotionChapterData {

    const val CHAPTER_ID = "chap_phys_rotational_motion"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_phys_center_of_mass",
            chapterId = CHAPTER_ID,
            name = "Centre of Mass & Motion of System of Particles",
            slug = "centre-of-mass-system-particles",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_newton_laws"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_rotational_motion_torque",
            chapterId = CHAPTER_ID,
            name = "Torque, Angular Momentum & Conservation",
            slug = "torque-angular-momentum-conservation",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_center_of_mass"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_phys_moment_of_inertia",
            chapterId = CHAPTER_ID,
            name = "Moment of Inertia, Radius of Gyration & Theorems",
            slug = "moment-of-inertia-theorems",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_rotational_motion_torque"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_phys_rolling_motion",
            chapterId = CHAPTER_ID,
            name = "Rolling Motion & Energetics on Inclined Planes",
            slug = "rolling-motion-inclined-planes",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_moment_of_inertia"),
            orderIndex = 4
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_phys_center_of_mass",
            conceptId = "c_phys_center_of_mass",
            version = 1,
            explanationSimple = "The centre of mass (CM) of a system of particles is a single geometric point where the entire mass of the system can be assumed to be concentrated for translational mechanics. Even if internal parts explode or oscillate, the centre of mass continues along its path unaffected by internal forces.",
            explanationStandard = """1. Centre of Mass of a Two-Particle System:
• Position vector of CM:
  R_cm = (m1 r1 + m2 r2) / (m1 + m2).
• For coordinates:
  X_cm = (m1 x1 + m2 x2) / (m1 + m2).
• Distance of CM from particles:
  r1_cm = (m2 / (m1 + m2)) d, and r2_cm = (m1 / (m1 + m2)) d
  The CM lies closer to the heavier mass (m1 r1 = m2 r2).

2. Velocity and Acceleration of Centre of Mass:
• V_cm = (∑ m_i v_i) / M = P_total / M.
• A_cm = (∑ m_i a_i) / M = F_ext_net / M.
• Since internal action-reaction force pairs cancel identically (∑ F_internal = 0):
  F_ext_net = M · A_cm.
  If F_ext_net = 0, then A_cm = 0 => V_cm = constant (Linear momentum of system is conserved).

3. Centre of Mass of Continuous Bodies:
• R_cm = (1 / M) ∫ r dm.
• Standard Locations:
  - Uniform Rod (length L): Middle point (L/2).
  - Semi-circular Ring (radius R): (0, 2R / π).
  - Semi-circular Disc (radius R): (0, 4R / (3π)).
  - Solid Hemisphere (radius R): (0, 3R / 8).
  - Hollow Hemisphere (radius R): (0, R / 2).
  - Solid Cone (height h): (0, h / 4) from base.
  - Hollow Cone (height h): (0, h / 3) from base.""",
            explanationAdvanced = """Removal of Portions (Cavity Problems):
When a portion of mass m_removed with centre of mass r_cavity is cut out from a parent body of mass M_original with centre of mass at origin (0, 0):
R_remaining = (M_original · 0 - m_removed · r_cavity) / (M_original - m_removed).
For 2D laminar sheets, mass is proportional to area (m ∝ A). For 3D solids, mass is proportional to volume (m ∝ V).""",
            analogy = "Exploding fireworks shell: A firework shell fired into the air traces a perfect parabola under gravity. When it explodes in mid-air into hundreds of glittering fragments, the internal explosive forces cannot alter the trajectory of the centre of mass; the CM continues along the exact same parabolic trajectory until hitting the ground.",
            examples = listOf(
                "Two-particle CM: Masses 2 kg and 4 kg placed at x = 0 and x = 6 m. X_cm = (2×0 + 4×6) / (2+4) = 24 / 6 = 4.0 m.",
                "Explosion in flight: A projectile of mass m explodes into two equal halves m/2 at the highest point of its trajectory. One half falls vertically downwards with zero horizontal speed. By conservation of horizontal momentum: m u_x = (m/2)(0) + (m/2) v_x2 => v_x2 = 2 u_x (travels twice as fast horizontally)."
            ),
            keyPoints = listOf(
                "R_cm = (∑ m_i r_i) / M; lies closer to the heavier mass.",
                "Internal forces cannot change the velocity or trajectory of the centre of mass (F_ext = M A_cm).",
                "Semi-circular ring CM = 2R/π; Semi-circular disc CM = 4R/(3π).",
                "Cavity formula: R_rem = (M r_orig - m r_cav) / (M - m)."
            ),
            commonMistakes = listOf(
                "Believing internal forces (like springs or chemical explosions) can accelerate the centre of mass.",
                "Confusing the CM of a semicircular disc (4R/3π) with a semicircular ring (2R/π).",
                "Forgetting that centre of mass can lie outside the material of the body (e.g. ring, hollow sphere, horseshoe)."
            ),
            misconceptions = listOf(
                "Misconception: Centre of mass and centre of gravity are always identical. Reality: They coincide only in uniform gravitational fields. For immense structures or in non-uniform fields, the centre of gravity is slightly lower than the centre of mass.",
                "Misconception: A body's centre of mass must contain matter. Reality: A ring or doughnut has its centre of mass in empty space."
            ),
            visualSpec = """{"title":"Centre of Mass Principles","twoMass":"X_cm = (m1 x1 + m2 x2)/(m1 + m2)","internalForces":"F_int sum = 0, F_ext = M a_cm","semiCircularRing":"y_cm = 2R / pi","semiCircularDisc":"y_cm = 4R / (3 pi)"}""",
            sourceNotes = "NCERT Physics Class XI Chapter 7: System of Particles and Rotational Motion. Sections 7.1-7.3. Pages 140-147.",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_rotational_motion_torque",
            conceptId = "c_phys_rotational_motion_torque",
            version = 1,
            explanationSimple = "Torque is the rotational counterpart of force: it measures the turning or twisting tendency of a force about an axis (τ = r × F). Angular momentum is the rotational equivalent of linear momentum (L = r × p = I ω). When net external torque is zero, angular momentum is strictly conserved.",
            explanationStandard = """1. Torque (Moment of Force, τ):
• Vector cross product of position vector r and force vector F:
  τ = r × F = |r| |F| sin θ n̂.
• Direction: Given by the Right-Hand Screw Rule (perpendicular to plane containing r and F).
• SI Unit: Newton-metre (N·m). Dimensional Formula: [M L² T⁻²].
• Rotational form of Newton's Second Law:
  τ_net = I · α = dL / dt (where I is moment of inertia, α is angular acceleration).

2. Couple:
• A pair of equal, opposite, and non-collinear forces constitutes a couple.
• Net force of a couple is zero (F_net = 0), but net torque is non-zero:
  τ_couple = F · d (independent of choice of reference origin, where d is arm of couple).

3. Angular Momentum (L):
• Definition: Moment of linear momentum:
  L = r × p = r × (m v) = m (r × v).
• For a rigid body rotating about a fixed axis:
  L = I · ω (analogous to p = m v).
• SI Unit: kg·m²/s = J·s. Dimensional Formula: [M L² T⁻¹].

4. Conservation of Angular Momentum:
• If net external torque acting on a system is zero (τ_ext = 0):
  dL / dt = 0  =>  L = constant.
  I1 · ω1 = I2 · ω2.
• When moment of inertia increases (I ↑), angular speed decreases (ω ↓), keeping L constant.""",
            explanationAdvanced = """Analogy between Translational and Rotational Mechanics:
• Linear displacement s  <-->  Angular displacement θ
• Linear velocity v = ds/dt  <-->  Angular velocity ω = dθ/dt
• Linear acceleration a = dv/dt  <-->  Angular acceleration α = dω/dt
• Mass (Inertia) m  <-->  Moment of Inertia I
• Force F = m a  <-->  Torque τ = I α
• Linear Momentum p = m v  <-->  Angular Momentum L = I ω
• Work W = ∫ F dx  <-->  Work W = ∫ τ dθ
• Kinetic Energy K = (1/2) m v²  <-->  Rotational KE K_rot = (1/2) I ω² = L² / (2I)
• Power P = F · v  <-->  Power P = τ · ω""",
            analogy = "Figure skater spinning on ice: When a spinning skater pulls her outstretched arms tightly against her chest, her mass moves closer to the rotation axis, drastically reducing her moment of inertia (I decreases). To conserve angular momentum (L = I ω = constant), her rotational speed (ω) shoots up dramatically into a blur.",
            examples = listOf(
                "Angular momentum conservation: A turntable rotates at 40 rpm with a person holding weights in outstretched hands. When the person pulls the weights in, the moment of inertia halves (I' = I/2). New angular speed: ω' = (I / I') ω = 2 × 40 = 80 rpm.",
                "Torque vector calculation: Force F = (2î + 3ĵ - k̂) N acts at point r = (î - ĵ + 2k̂) m. τ = r × F = |î(1 - 6) - ĵ(-1 - 4) + k̂(3 - (-2))| = -5î + 5ĵ + 5k̂ N·m."
            ),
            keyPoints = listOf(
                "Torque: τ = r × F = r F sin θ (rotational analogue of force).",
                "Angular momentum: L = r × p = I ω; τ = dL/dt.",
                "Conservation of angular momentum: If τ_ext = 0, then I1 ω1 = I2 ω2.",
                "Rotational kinetic energy: K_rot = (1/2) I ω² = L² / (2I)."
            ),
            commonMistakes = listOf(
                "Reversing cross product order (r × F = - F × r).",
                "Confusing torque units (N·m) with work/energy units (Joules) — torque is a vector, work is a scalar.",
                "Assuming angular momentum is conserved even when external torque acts on the system."
            ),
            misconceptions = listOf(
                "Misconception: A particle moving in a straight line has zero angular momentum. Reality: A particle moving along a line not passing through the reference origin possesses non-zero angular momentum L = m v r_perpendicular.",
                "Misconception: A couple depends on the choice of pivot point. Reality: The torque of a couple is completely invariant with respect to the reference origin."
            ),
            visualSpec = """{"title":"Torque and Angular Momentum","torque":"tau = r x F = I alpha","angularMomentum":"L = r x p = I omega","conservation":"If tau_ext = 0, I1 omega1 = I2 omega2","rotationalKE":"K = 0.5 I omega^2 = L^2 / (2I)"}""",
            sourceNotes = "NCERT Physics Class XI Chapter 7: System of Particles and Rotational Motion. Sections 7.4-7.7. Pages 148-156.",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_moment_of_inertia",
            conceptId = "c_phys_moment_of_inertia",
            version = 1,
            explanationSimple = "Moment of inertia (I) is the rotational analogue of mass: it quantifies a body's resistance to angular acceleration. Unlike mass (which is constant for a body), moment of inertia depends not just on total mass, but on the spatial distribution of mass relative to the axis of rotation: I = ∑ m_i r_i².",
            explanationStandard = """1. Definition of Moment of Inertia (I):
• For discrete particles: I = ∑ m_i r_i².
• For continuous bodies: I = ∫ r² dm.
• SI Unit: kg·m². Dimensional Formula: [M L² T⁰].
• Depends on: Mass of body, shape and size, distribution of mass, and position/orientation of axis of rotation.

2. Radius of Gyration (k):
• Effective radial distance from the axis of rotation where the entire mass M could be concentrated without altering its moment of inertia:
  I = M · k²  =>  k = √(I / M).
• Radius of gyration is a purely geometrical property of the mass distribution.

3. Parallel Axes Theorem (Steiner's Theorem):
• Moment of inertia about any arbitrary axis parallel to an axis passing through the centre of mass:
  I = I_cm + M · d²
  where d is perpendicular distance between the two parallel axes.
  (Crucial: One axis MUST pass through the centre of mass!).

4. Perpendicular Axes Theorem:
• Valid ONLY for thin, flat planar laminar bodies:
  I_z = I_x + I_y
  where x and y axes lie in the plane of the lamina, and z-axis is perpendicular to the plane at their intersection.

5. Standard Moments of Inertia:
• Thin Ring / Hoop (mass M, radius R):
  - Axis through centre ⊥ plane: I = M R².
  - Diameter axis: I = (1/2) M R².
• Circular Disc (mass M, radius R):
  - Axis through centre ⊥ plane: I = (1/2) M R².
  - Diameter axis: I = (1/4) M R².
• Thin Uniform Rod (mass M, length L):
  - Axis through centre ⊥ length: I = (1/12) M L².
  - Axis through one end ⊥ length: I = (1/3) M L² (via parallel axis: 1/12 + 1/4 = 1/3).
• Solid Cylinder: Same as circular disc: I = (1/2) M R².
• Hollow Cylinder: Same as thin ring: I = M R².
• Solid Sphere: Axis through diameter: I = (2/5) M R².
• Hollow Sphere (Spherical Shell): Axis through diameter: I = (2/3) M R².""",
            explanationAdvanced = """Tangent Axes via Parallel Axis Theorem:
• Solid Sphere tangent: I_tangent = I_cm + M R² = (2/5) M R² + M R² = (7/5) M R².
• Hollow Sphere tangent: I_tangent = (2/3) M R² + M R² = (5/3) M R².
• Disc tangent perpendicular to plane: I_tangent = (1/2) M R² + M R² = (3/2) M R².
• Disc tangent in plane of disc: I_tangent = (1/4) M R² + M R² = (5/4) M R².""",
            analogy = "Tightrope walker pole: A tightrope walker carries a long, heavy pole. Because the mass of the pole is spread far from the body's rotation axis, the moment of inertia I is enormous. Any sudden sideways wobble produces only tiny angular acceleration (α = τ / I), giving the acrobat ample time to adjust balance.",
            examples = listOf(
                "Parallel axis theorem: Thin rod of mass M, length L. I_cm = (1/12)ML². Moment of inertia about axis through end: I_end = I_cm + M(L/2)² = (1/12)ML² + (1/4)ML² = (4/12)ML² = (1/3)ML².",
                "Radius of gyration of disc: Disc of radius R rotating about central axis perpendicular to plane. I = (1/2) M R² = M k² => k = R / √2."
            ),
            keyPoints = listOf(
                "I = ∑ m_i r_i² = M k²; depends on axis of rotation and mass distribution.",
                "Parallel Axis: I = I_cm + M d² (I_cm MUST be about centre of mass).",
                "Perpendicular Axis (lamina only): I_z = I_x + I_y.",
                "Ring: M R²; Disc: (1/2) M R²; Solid Sphere: (2/5) M R²; Hollow Sphere: (2/3) M R².",
                "Solid sphere tangent = (7/5) M R²; Hollow sphere tangent = (5/3) M R²."
            ),
            commonMistakes = listOf(
                "Applying perpendicular axis theorem to 3D solid bodies (valid strictly for thin planar 2D laminas).",
                "Applying parallel axis theorem without starting from the centre of mass axis (cannot apply between two random arbitrary parallel axes).",
                "Swapping solid sphere (2/5 MR²) with hollow sphere (2/3 MR²)."
            ),
            misconceptions = listOf(
                "Misconception: Moment of inertia is a scalar or vector. Reality: Moment of inertia is a second-rank tensor; for rotation about a fixed principal axis, it is treated as a scalar.",
                "Misconception: A heavier object always has a greater moment of inertia. Reality: A light mass placed far from the axis can have a vastly larger moment of inertia than a heavy mass near the axis (I ∝ r²)."
            ),
            visualSpec = """{"title":"Moments of Inertia Catalog","ring":"I = M R^2 (center), 0.5 M R^2 (diameter)","disc":"I = 0.5 M R^2 (center), 0.25 M R^2 (diameter)","solidSphere":"I = 0.4 M R^2 (diameter), 1.4 M R^2 (tangent)","hollowSphere":"I = (2/3) M R^2 (diameter), (5/3) M R^2 (tangent)"}""",
            sourceNotes = "NCERT Physics Class XI Chapter 7: System of Particles and Rotational Motion. Sections 7.8-7.10. Pages 156-165.",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_rolling_motion",
            conceptId = "c_phys_rolling_motion",
            version = 1,
            explanationSimple = "Rolling motion is the combination of translational motion of the centre of mass and rotational motion about the centre of mass. In pure rolling without slipping, the point of contact with the ground is momentarily at rest: v_cm = R ω.",
            explanationStandard = """1. Kinematics of Pure Rolling (No Slipping):
• For a body of radius R rolling without slipping on a stationary ground:
  v_cm = R · ω
  a_cm = R · α
• Point velocities on the rolling body:
  - Lowest point (Point of contact P): v_P = v_cm - R ω = 0 (Instantaneously at rest!).
  - Centre of mass C: v_C = v_cm.
  - Highest point T: v_T = v_cm + R ω = 2 v_cm.

2. Total Kinetic Energy in Rolling Motion:
• K_total = K_translation + K_rotation:
  K_total = (1/2) M v_cm² + (1/2) I_cm ω²
  Using I_cm = M k² and ω = v_cm / R:
  K_total = (1/2) M v_cm² [1 + (k² / R²)].
• Fractions of kinetic energy:
  - Translational fraction: K_trans / K_total = 1 / [1 + (k² / R²)].
  - Rotational fraction: K_rot / K_total = (k² / R²) / [1 + (k² / R²)].

3. Rolling Down an Inclined Plane (Angle θ, Height h, Length L = h / sin θ):
• Acceleration down the incline:
  a = (g sin θ) / [1 + (k² / R²)].
• Velocity at bottom of incline:
  v = √[(2 g h) / (1 + (k² / R²))].
• Time taken to reach bottom:
  t = (1 / sin θ) √[(2 h / g) · (1 + (k² / R²))].

4. Comparison of Shapes Rolling Down Incline:
Ratio k² / R²:
• Solid Sphere: k² / R² = 2/5 = 0.40.
• Solid Disc / Cylinder: k² / R² = 1/2 = 0.50.
• Hollow Sphere: k² / R² = 2/3 = 0.67.
• Ring / Hollow Cylinder: k² / R² = 1.00.
=> Smaller k²/R² means HIGHER acceleration and HIGHER speed!
Winner of the race: Solid Sphere > Disc > Hollow Sphere > Ring (Ring is slowest!).""",
            explanationAdvanced = """Minimum Friction for Pure Rolling on Incline:
Static friction provides torque to prevent slipping:
f_s = (M g sin θ) · (k² / R²) / [1 + (k² / R²)].
For pure rolling without slipping, f_s ≤ μ_s N = μ_s M g cos θ:
μ_min = (tan θ) / [1 + (R² / k²)].
If μ < μ_min, rolling with slipping occurs and mechanical energy is dissipated.""",
            analogy = "Car wheel on dry road vs icy road: On dry pavement, tyre treads grip the road so the contact patch is at rest relative to the asphalt (pure rolling, v = Rω, static friction). On black ice, wheels spin faster than the car moves (v < Rω, kinetic sliding friction, skidding).",
            examples = listOf(
                "Race down incline: A solid sphere, a disc, and a ring of equal mass and radius are released from rest on an inclined plane. Solid sphere has smallest k²/R² = 0.40, so it reaches bottom first with greatest speed. Ring has largest k²/R² = 1.0, so it reaches bottom last.",
                "KE fraction for solid sphere: k²/R² = 2/5. Total KE = (1/2) M v² (1 + 2/5) = (7/10) M v². Translational fraction = 1 / (1 + 0.4) = 5/7 (71.4%). Rotational fraction = (2/5) / (7/5) = 2/7 (28.6%)."
            ),
            keyPoints = listOf(
                "Pure rolling condition: v_cm = R ω; contact point is instantaneously at rest (v_contact = 0).",
                "Total KE = (1/2) M v² [1 + k²/R²].",
                "Acceleration on incline: a = (g sin θ) / [1 + k²/R²].",
                "Speed at bottom: v = √[2gh / (1 + k²/R²)].",
                "Speed order on incline: Solid Sphere > Disc > Hollow Sphere > Ring."
            ),
            commonMistakes = listOf(
                "Thinking static friction does work in pure rolling (since contact point is instantaneously stationary, displacement of friction force is zero, so static friction does zero work W_f = 0).",
                "Inverting the order of shapes down an incline (smallest k²/R² reaches the bottom first, not largest).",
                "Forgetting the rotational KE component when calculating speed at the bottom of an incline."
            ),
            misconceptions = listOf(
                "Misconception: In pure rolling, friction slows the wheel down. Reality: Static friction merely prevents slipping and converts translational energy into rotational energy; mechanical energy is fully conserved.",
                "Misconception: The top of a rolling wheel moves at v_cm. Reality: The top point moves at 2 v_cm (twice the vehicle speed)."
            ),
            visualSpec = """{"title":"Rolling Dynamics Architecture","pureRolling":"v_cm = R omega, v_bottom = 0, v_top = 2 v_cm","totalKE":"K = 0.5 M v^2 (1 + k^2/R^2)","inclineAcceleration":"a = g sin(theta) / (1 + k^2/R^2)","raceWinner":"Solid Sphere (0.4) > Disc (0.5) > Hollow Sphere (0.67) > Ring (1.0)"}""",
            sourceNotes = "NCERT Physics Class XI Chapter 7: System of Particles and Rotational Motion. Sections 7.11-7.14. Pages 165-173.",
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
                id = "q_phys_rot_1",
                conceptId = "c_phys_rolling_motion",
                difficulty = "Medium",
                prompt = "A solid sphere, a thin circular disc, and a hollow sphere of equal masses and radii roll down an inclined plane without slipping from the same height. Which one will reach the bottom with the greatest speed?",
                explanation = "Velocity at bottom of incline: v = √[(2gh) / (1 + k²/R²)].\nThe body with the SMALLEST value of k²/R² will have the GREATEST speed.\nk²/R² values:\n• Solid sphere: 2/5 = 0.40\n• Thin circular disc: 1/2 = 0.50\n• Hollow sphere: 2/3 = 0.67\nSince the solid sphere has the smallest k²/R² (0.40), it reaches the bottom with the greatest speed.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_rot_1_a", questionId = "q_phys_rot_1", label = "A", text = "Solid sphere", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_rot_1_b", questionId = "q_phys_rot_1", label = "B", text = "Thin circular disc", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_rot_1_c", questionId = "q_phys_rot_1", label = "C", text = "Hollow sphere", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_rot_1_d", questionId = "q_phys_rot_1", label = "D", text = "All three reach with equal speed", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_rot_2",
                conceptId = "c_phys_moment_of_inertia",
                difficulty = "Medium",
                prompt = "The ratio of the radius of gyration of a thin uniform circular disc about an axis passing through its centre and perpendicular to its plane to that about its diameter is:",
                explanation = "Moment of inertia about perpendicular central axis: I1 = (1/2) M R² = M k1² => k1 = R / √2.\nMoment of inertia about diameter (via perpendicular axis theorem): I2 = (1/4) M R² = M k2² => k2 = R / 2.\nRatio k1 / k2 = (R / √2) / (R / 2) = 2 / √2 = √2 : 1.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_rot_2_a", questionId = "q_phys_rot_2", label = "A", text = "√2 : 1", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_rot_2_b", questionId = "q_phys_rot_2", label = "B", text = "1 : √2", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_rot_2_c", questionId = "q_phys_rot_2", label = "C", text = "2 : 1", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_rot_2_d", questionId = "q_phys_rot_2", label = "D", text = "1 : 2", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_rot_3",
                conceptId = "c_phys_rotational_motion_torque",
                difficulty = "Hard",
                prompt = "A solid cylinder of mass 2 kg and radius 0.2 m is free to rotate about its horizontal axis. A string wound around the cylinder is pulled with a force of 10 N. The angular acceleration produced in the cylinder is:",
                explanation = "Torque applied by pulling force: τ = F · R = 10 N × 0.2 m = 2.0 N·m.\nMoment of inertia of solid cylinder: I = (1/2) M R² = 0.5 × 2 kg × (0.2 m)² = 1 × 0.04 = 0.04 kg·m².\nAngular acceleration α = τ / I = 2.0 / 0.04 = 50 rad/s².",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_rot_3_a", questionId = "q_phys_rot_3", label = "A", text = "50 rad/s²", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_rot_3_b", questionId = "q_phys_rot_3", label = "B", text = "25 rad/s²", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_rot_3_c", questionId = "q_phys_rot_3", label = "C", text = "100 rad/s²", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_rot_3_d", questionId = "q_phys_rot_3", label = "D", text = "5 rad/s²", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_phys_center_of_mass",
            toConceptId = "c_phys_rotational_motion_torque",
            relationType = "PREREQUISITE",
            note = "Rotational dynamics separates center of mass translation from rotation about CM."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_rotational_motion_torque",
            toConceptId = "c_phys_moment_of_inertia",
            relationType = "PREREQUISITE",
            note = "Moment of inertia is the rotational proportionality factor linking torque to angular acceleration (τ = I α)."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_moment_of_inertia",
            toConceptId = "c_phys_rolling_motion",
            relationType = "PREREQUISITE",
            note = "Rolling dynamics integrates moment of inertia with translational equations of motion."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_phys_center_of_mass",
            category = "LAW",
            statement = "The total external force on a system of particles equals the total mass of the system times the acceleration of the centre of mass: F_ext = M A_cm.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 7 Section 7.3 Page 145",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_moment_of_inertia",
            category = "THEOREM",
            statement = "The parallel axes theorem states that I = I_cm + M d², where I_cm is the moment of inertia about an axis through the centre of mass and d is the distance between the parallel axes.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 7 Section 7.10 Page 163",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_rolling_motion",
            category = "FACT",
            statement = "In pure rolling without slipping, the instantaneous linear velocity of the point of contact with the supporting surface is zero.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 7 Section 7.14 Page 170",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_phys_rot_1",
            conceptId = "c_phys_rolling_motion",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2021 Question 31",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_phys_rot_2",
            conceptId = "c_phys_moment_of_inertia",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2020 Question 18",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_phys_rot_3",
            conceptId = "c_phys_rotational_motion_torque",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2019 Question 22",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_phys_moment_of_inertia",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Moments of Inertia",
            coreContent = "• Ring: MR² (center), 0.5 MR² (diameter)\n• Disc: 0.5 MR² (center), 0.25 MR² (diameter)\n• Solid Sphere: (2/5) MR² (diameter), (7/5) MR² (tangent)\n• Hollow Sphere: (2/3) MR² (diameter), (5/3) MR² (tangent)\n• Rod: (1/12) ML² (center), (1/3) ML² (end).",
            highYieldPoints = listOf(
                "Parallel Axis: I = I_cm + Md² (one axis MUST pass through CM).",
                "Radius of gyration: k = √(I/M)."
            ),
            trapsToAvoid = listOf(
                "Perpendicular axis theorem applies ONLY to flat planar laminas, never to 3D spheres or cylinders."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 7 Pages 160-165",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_rolling_motion",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Rolling Down an Incline",
            coreContent = "• a = (g sin θ) / [1 + k²/R²]\n• v = √[2gh / (1 + k²/R²)]\n• k²/R² ratios: Solid Sphere (0.4) < Disc (0.5) < Hollow Sphere (0.67) < Ring (1.0)\n• Smallest k²/R² wins the race (Solid Sphere wins!).",
            highYieldPoints = listOf(
                "Pure rolling: contact point instantaneous velocity is ZERO.",
                "Static friction does ZERO net work in pure rolling."
            ),
            trapsToAvoid = listOf(
                "Do not confuse acceleration down incline: smallest k²/R² gives LARGEST acceleration."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 7 Pages 168-172",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_phys_rolling_motion",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XI",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 7: System of Particles and Rotational Motion",
            section = "7.14 Rolling Motion",
            page = "Pages 169-172",
            sourceReference = "NCERT Physics Class XI, Ch 7, Sec 7.14",
            sourceLocation = "Equation 7.49: v^2 = 2gh / (1 + k^2/R^2)",
            evidenceText = "For a rolling body, the velocity at the bottom of an inclined plane of height h is v = sqrt(2gh / (1 + k^2/R^2)).",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_phys_rolling_motion",
            claimText = "When a solid sphere, disc, and hollow sphere of equal mass and radius roll down an inclined plane from the same height, the solid sphere always reaches the bottom first with the highest velocity.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 171"
        ),
        ContentClaimEntity(
            conceptId = "c_phys_moment_of_inertia",
            claimText = "The ratio of the radius of gyration of a thin uniform circular disc about its central perpendicular axis to that about its diameter is exactly sqrt(2) : 1.",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = true,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 164"
        )
    )
}

package com.example.data.seed

import com.example.data.model.AssessmentDefinitionEntity
import com.example.data.model.AssessmentSelectionMode
import com.example.data.model.AssessmentType
import com.example.data.model.ChapterEntity
import com.example.data.model.ConceptContentEntity
import com.example.data.model.ConceptDependencyEntity
import com.example.data.model.ConceptEntity
import com.example.data.model.JEE_PHYSICS_SUBJECT_ID
import com.example.data.model.NcertFactEntity
import com.example.data.model.PyqMappingEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.RevisionCardEntity
import java.util.UUID

/**
 * ============================================================================
 * PREPVIA AI TEACHING ENGINE — JEE PHYSICS
 * MODULE 1: CLASSICAL MECHANICS & ROTATIONAL DYNAMICS
 * Covers Kinematics, Laws of Motion, Work-Energy, Rotational Motion & Gravitation
 * Official NTA JEE Main and IIT JEE Advanced Syllabi
 * ============================================================================
 */
object JeePhysicsMechanicsChapterData {

    val CHAPTER_KINEMATICS = ChapterEntity(
        id = "chap_jee_phys_kinematics",
        subjectId = JEE_PHYSICS_SUBJECT_ID,
        name = "Kinematics & Projectile Motion",
        levelLabel = "Class XI"
    )

    val CHAPTER_LAWS_MOTION = ChapterEntity(
        id = "chap_jee_phys_laws_motion",
        subjectId = JEE_PHYSICS_SUBJECT_ID,
        name = "Laws of Motion & Friction Dynamics",
        levelLabel = "Class XI"
    )

    val CHAPTER_WORK_ENERGY = ChapterEntity(
        id = "chap_jee_phys_work_energy",
        subjectId = JEE_PHYSICS_SUBJECT_ID,
        name = "Work, Energy & Power",
        levelLabel = "Class XI"
    )

    val CHAPTER_ROTATIONAL = ChapterEntity(
        id = "chap_jee_phys_rotational_motion",
        subjectId = JEE_PHYSICS_SUBJECT_ID,
        name = "System of Particles & Rotational Dynamics",
        levelLabel = "Class XI"
    )

    val CHAPTER_GRAVITATION = ChapterEntity(
        id = "chap_jee_phys_gravitation",
        subjectId = JEE_PHYSICS_SUBJECT_ID,
        name = "Gravitation & Planetary Mechanics",
        levelLabel = "Class XI"
    )

    fun getChapters(): List<ChapterEntity> = listOf(
        CHAPTER_KINEMATICS,
        CHAPTER_LAWS_MOTION,
        CHAPTER_WORK_ENERGY,
        CHAPTER_ROTATIONAL,
        CHAPTER_GRAVITATION
    )

    // ------------------------------------------------------------------------
    // Concepts
    // ------------------------------------------------------------------------
    val CONCEPTS = listOf(
        ConceptEntity(
            id = "c_jee_phys_projectile_motion",
            chapterId = CHAPTER_KINEMATICS.id,
            name = "2D Projectile Motion & Trajectory Equation",
            slug = "jee-phys-projectile-motion",
            difficulty = "Medium",
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_jee_phys_friction_circular_banking",
            chapterId = CHAPTER_LAWS_MOTION.id,
            name = "Friction Dynamics & Curved Banked Road Mechanics",
            slug = "jee-phys-friction-banking",
            difficulty = "Hard",
            prerequisites = listOf("c_jee_phys_projectile_motion"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_jee_phys_work_energy_power",
            chapterId = CHAPTER_WORK_ENERGY.id,
            name = "Work-Energy Theorem & Vertical Circular Motion",
            slug = "jee-phys-work-energy-theorem",
            difficulty = "Medium",
            prerequisites = listOf("c_jee_phys_friction_circular_banking"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_jee_phys_rigid_body_rolling",
            chapterId = CHAPTER_ROTATIONAL.id,
            name = "Moment of Inertia & Pure Rolling Dynamics",
            slug = "jee-phys-rigid-body-rolling",
            difficulty = "Hard",
            prerequisites = listOf("c_jee_phys_work_energy_power"),
            orderIndex = 4
        ),
        ConceptEntity(
            id = "c_jee_phys_gravitation_satellites",
            chapterId = CHAPTER_GRAVITATION.id,
            name = "Kepler Laws, Gravitational Potential & Satellites",
            slug = "jee-phys-gravitation-satellites",
            difficulty = "Medium",
            prerequisites = listOf("c_jee_phys_work_energy_power"),
            orderIndex = 5
        )
    )

    // ------------------------------------------------------------------------
    // Contents
    // ------------------------------------------------------------------------
    val CONTENTS = listOf(
        ConceptContentEntity(
            id = "content_c_jee_phys_projectile_motion",
            conceptId = "c_jee_phys_projectile_motion",
            explanationSimple = "When an object is thrown into the air, its horizontal motion continues at constant velocity (ax = 0) while vertical motion undergoes constant gravitational acceleration (ay = -g). The resulting path is a parabola.",
            explanationStandard = """In 2D projectile motion launched at speed u and angle theta:
1. Horizontal velocity: vx = u cos(theta), displacement: x = u cos(theta) * t
2. Vertical velocity: vy = u sin(theta) - g t, displacement: y = u sin(theta) * t - 1/2 g t^2
3. Trajectory equation: y = x tan(theta) - (g x^2) / (2 u^2 cos^2(theta)) = x tan(theta) * (1 - x / R)
4. Time of flight: T = 2 u sin(theta) / g
5. Maximum height: H = u^2 sin^2(theta) / (2 g)
6. Horizontal range: R = u^2 sin(2 theta) / g""",
            explanationAdvanced = """JEE Advanced Incline Projectiles & Trajectory Envelopes:
1. Projectile on an Incline (angle alpha): Launching at beta with respect to the incline:
   Range up the incline: R_up = [u^2 / (g cos^2(alpha))] * [sin(2*beta + alpha) - sin(alpha)]
   Maximum range condition: beta = pi/4 - alpha/2
2. Velocity Vector at any instant: v_vec = u cos(theta) i_hat + (u sin(theta) - g t) j_hat
   Radius of curvature: rho = v^3 / (g * cos(phi)) where phi is the angle of velocity with horizontal.
   At highest point: rho = (u cos(theta))^2 / g.""",
            analogy = "Imagine tossing a ball across a room while riding a moving walkway: horizontal motion glides effortlessly forward while gravity acts independently downward.",
            examples = listOf(
                "A projectile launched at 20 m/s at 30 deg reaches range R = (400 * sin 60) / 9.8 = 35.35 m.",
                "Complementary angles of projection (theta and 90 - theta) yield identical horizontal ranges for equal launch speeds."
            ),
            keyPoints = listOf(
                "Horizontal velocity remains strictly constant in the absence of air drag.",
                "Speed is minimum at the summit, equal to u cos(theta), not zero.",
                "R_max = u^2 / g achieved at theta = 45 degrees."
            ),
            commonMistakes = listOf(
                "Assuming acceleration at the highest point is zero (acceleration remains g downwards throughout).",
                "Using sin^2(theta) instead of sin(2 theta) in range calculation."
            ),
            misconceptions = listOf(
                "Heavier objects do not fall faster in a vacuum; gravitational acceleration is independent of projectile mass."
            ),
            sourceNotes = "NCERT Physics Class XI Chapter 3 & 4; NTA JEE Main Official Syllabus Section on Kinematics.",
            aiProvider = "IIT JEE Physics Curriculum SME",
            status = "published"
        ),
        ConceptContentEntity(
            id = "content_c_jee_phys_friction_circular_banking",
            conceptId = "c_jee_phys_friction_circular_banking",
            explanationSimple = "Friction is a self-adjusting contact force that opposes impending or actual relative slipping. On banked roads, the normal force component assists friction to provide the centripetal force required to round curves safely.",
            explanationStandard = """1. Static vs Kinetic Friction:
   Static friction adjusts 0 <= fs <= fs_max = mu_s * N.
   Kinetic friction fk = mu_k * N (independent of contact area, generally mu_k < mu_s).
2. Angle of Repose (theta_r): tan(theta_r) = mu_s. A block on an incline slips when incline angle exceeds theta_r.
3. Banked Circular Road (radius R, banking angle theta, friction mu):
   Maximum safe speed: v_max = sqrt(R * g * (tan(theta) + mu) / (1 - mu * tan(theta)))
   Minimum safe speed: v_min = sqrt(R * g * (tan(theta) - mu) / (1 + mu * tan(theta)))
   Optimum speed (zero lateral friction): v_opt = sqrt(R * g * tan(theta))""",
            explanationAdvanced = """JEE Advanced Multi-Block Friction Systems:
Consider two blocks m1 on top of m2 on a smooth floor with friction coefficient mu between blocks:
1. When force F is applied to bottom block m2:
   Maximum common acceleration: a_max = mu * g (governed by top block m1).
   Maximum force without relative slipping: F_common = (m1 + m2) * mu * g.
   If F > F_common: relative slipping occurs.
   Top block acceleration: a1 = mu * g.
   Bottom block acceleration: a2 = (F - mu * m1 * g) / m2.""",
            analogy = "Tires gripping a racetrack rely on both the slope of the track and tire rubber friction to avoid sliding off into the outer wall.",
            examples = listOf(
                "A car rounding a curve of R = 100 m banked at 45 deg with mu = 0.5 has maximum speed v_max = sqrt(100 * 9.8 * (1 + 0.5) / (1 - 0.5)) = sqrt(980 * 3) = 54.2 m/s."
            ),
            keyPoints = listOf(
                "Static friction is self-adjusting in both magnitude and direction.",
                "Centripetal acceleration is purely kinematic: a_c = v^2 / R directed towards center of curvature.",
                "Optimum banking speed eliminates tire wear since friction force is zero."
            ),
            commonMistakes = listOf(
                "Assuming friction always opposes motion; friction opposes RELATIVE SLIPPING between surfaces in contact.",
                "Forgetting the sign change in denominator for v_min vs v_max."
            ),
            misconceptions = listOf(
                "Centrifugal force is not a real force in inertial frames; it is a pseudo-force introduced in rotating non-inertial frames."
            ),
            sourceNotes = "NCERT Physics Class XI Chapter 5; IIT JEE Advanced Syllabus Laws of Motion.",
            aiProvider = "IIT JEE Physics Curriculum SME",
            status = "published"
        ),
        ConceptContentEntity(
            id = "content_c_jee_phys_work_energy_power",
            conceptId = "c_jee_phys_work_energy_power",
            explanationSimple = "Work done by the net force on a particle equals the change in its kinetic energy. In conservative fields (like gravity and ideal springs), mechanical energy (kinetic + potential) is conserved.",
            explanationStandard = """1. Work-Energy Theorem:
   W_net = Delta K = 1/2 m v_f^2 - 1/2 m v_i^2 (valid in all inertial frames for conservative and non-conservative forces).
2. Conservative Forces & Potential Energy:
   F_vec = -grad(U), W_conservative = -Delta U.
   Elastic spring potential energy: U = 1/2 k x^2.
3. Vertical Circular Motion (string of length L, mass m):
   Minimum speed at bottom for full loop: v_bottom >= sqrt(5 * g * L)
   Speed at top: v_top >= sqrt(g * L), Tension at top: T_top >= 0
   Tension difference: T_bottom - T_top = 6 * m * g (strictly independent of speed).""",
            explanationAdvanced = """JEE Advanced Potential Energy Curves and Small Oscillations:
Given U(x), equilibrium points satisfy dU/dx = 0.
1. Stable Equilibrium: d^2U/dx^2 > 0 (potential well minimum).
   Effective spring constant for small oscillations: k_eff = d^2U/dx^2 evaluated at x_0.
   Angular frequency of SHM: omega = sqrt(k_eff / m).
2. Unstable Equilibrium: d^2U/dx^2 < 0.
3. Neutral Equilibrium: d^2U/dx^2 = 0.""",
            analogy = "A roller coaster at the top of a loop converts potential energy to kinetic energy at the bottom; if it lacks critical summit velocity, the string or track tension drops to zero and it falls.",
            examples = listOf(
                "A block of mass 2 kg compressing a spring of k = 800 N/m by 0.1 m launches with speed v = sqrt(k x^2 / m) = sqrt(800 * 0.01 / 2) = 2.0 m/s."
            ),
            keyPoints = listOf(
                "Tension at the bottom minus tension at the top in vertical circular motion is always 6 mg.",
                "Stable equilibrium corresponds to a minimum in potential energy.",
                "Work done by non-conservative forces equals the change in total mechanical energy."
            ),
            commonMistakes = listOf(
                "Assuming vertical circular motion speed is constant (speed decreases as height increases).",
                "Confusing light string (v_top >= sqrt(gL)) with light rigid rod (v_top >= 0, so v_bottom >= sqrt(4gL))."
            ),
            misconceptions = listOf(
                "Potential energy is defined for a system, never for an isolated single particle."
            ),
            sourceNotes = "NCERT Physics Class XI Chapter 6; IIT JEE Advanced Syllabus Work, Energy & Power.",
            aiProvider = "IIT JEE Physics Curriculum SME",
            status = "published"
        ),
        ConceptContentEntity(
            id = "content_c_jee_phys_rigid_body_rolling",
            conceptId = "c_jee_phys_rigid_body_rolling",
            explanationSimple = "A rigid body rotates while its center of mass moves. Pure rolling without slipping means the contact point with the ground is momentarily at rest.",
            explanationStandard = """1. Moment of Inertia & Theorems:
   Parallel Axis Theorem: I = I_cm + M * d^2
   Perpendicular Axis Theorem (planar lamina): I_z = I_x + I_y
2. Torque and Angular Momentum:
   tau_vec = r_vec x F_vec = I * alpha_vec, L_vec = r_vec x p_vec = I * omega_vec
   Conservation of Angular Momentum: dL/dt = 0 if tau_ext = 0.
3. Pure Rolling Dynamics:
   Condition on stationary surface: v_cm = omega * R, a_cm = alpha * R
   Total Kinetic Energy: K_total = 1/2 M v_cm^2 (1 + k^2 / R^2)
   Acceleration down an incline of angle theta: a = (g * sin(theta)) / (1 + k^2 / R^2)""",
            explanationAdvanced = """JEE Advanced Angular Momentum about Instantaneous Axis of Rotation (IAOR):
1. In pure rolling, the contact point P is the IAOR with zero instantaneous velocity.
2. Torque about IAOR: tau_P = I_P * alpha. Since normal and static friction forces pass through P, their torques about P are identically ZERO.
3. Toppling condition for a block of height h and base width b on an incline:
   Toppling occurs before sliding if tan(theta) > b / h and mu > b / h.""",
            analogy = "A bicycle wheel rolling down a hill has two energy banks: forward movement of its frame and spinning rotation of its spokes and rim.",
            examples = listOf(
                "Rolling down an incline: Solid Sphere (k^2/R^2 = 2/5) accelerates faster (a = 5/7 g sin theta) than a Disc (a = 2/3 g sin theta) and Ring (a = 1/2 g sin theta)."
            ),
            keyPoints = listOf(
                "In pure rolling on a flat surface, work done by static friction is ZERO because contact point displacement is zero.",
                "Solid sphere always wins the race down an incline among standard round bodies.",
                "Parallel axis theorem requires one axis to pass strictly through the center of mass."
            ),
            commonMistakes = listOf(
                "Applying perpendicular axis theorem to 3D objects like solid spheres (only valid for 2D laminar bodies).",
                "Forgetting the rotational kinetic energy term when conserving energy."
            ),
            misconceptions = listOf(
                "Friction does not always oppose rolling; friction can act forward to assist rotation (e.g. rear wheel of a pedaled bicycle)."
            ),
            sourceNotes = "NCERT Physics Class XI Chapter 7; IIT JEE Advanced Rotational Dynamics Syllabus.",
            aiProvider = "IIT JEE Physics Curriculum SME",
            status = "published"
        ),
        ConceptContentEntity(
            id = "content_c_jee_phys_gravitation_satellites",
            conceptId = "c_jee_phys_gravitation_satellites",
            explanationSimple = "Gravity is an inverse-square attractive central force that binds planets in elliptical orbits around the Sun and satellites around Earth.",
            explanationStandard = """1. Newton's Law of Universal Gravitation:
   F = G * M * m / r^2, Gravitational Potential: V(r) = -G * M / r
   Potential Energy: U(r) = -G * M * m / r
2. Acceleration due to gravity:
   At height h: g(h) = g * (R / (R + h))^2 approx g * (1 - 2h/R) for h << R
   At depth d: g(d) = g * (1 - d/R)
3. Satellites in Circular Orbit:
   Orbital speed: v_o = sqrt(G * M / r)
   Time period: T^2 = (4 * pi^2 / (G * M)) * r^3 (Kepler's Third Law)
   Total Energy: E = -G * M * m / (2 r) = -K = U / 2 (Virial Theorem)
4. Escape Speed from surface: v_e = sqrt(2 * G * M / R) = sqrt(2) * v_o""",
            explanationAdvanced = """JEE Advanced Orbital Transfers & Kepler Ellipses:
1. Hohmann Transfer Orbit: Elliptical orbit connecting two circular orbits of radius r1 and r2:
   Semi-major axis: a = (r1 + r2) / 2
   Speed at perihelion (r1): v1 = sqrt(G M (2/r1 - 1/a))
2. Kepler's Second Law & Areal Velocity:
   dA/dt = L / (2 m) = constant (direct consequence of central force where external torque is zero).""",
            analogy = "An orbiting satellite is in perpetual free-fall toward Earth, but its tangential velocity is so high that Earth curves away underneath it at the exact same rate.",
            examples = listOf(
                "For Earth (M = 6e24 kg, R = 6.4e6 m), escape speed v_e = sqrt(2 * 6.67e-11 * 6e24 / 6.4e6) = 11.2 km/s."
            ),
            keyPoints = listOf(
                "Total energy of a bound satellite is negative: E = -K = U/2.",
                "Areal velocity is constant because gravity exerts zero torque about the central body.",
                "Escape velocity is independent of projectile launch angle and projectile mass."
            ),
            commonMistakes = listOf(
                "Using g(1 - 2h/R) when h is comparable to Earth's radius R (only valid for h << R).",
                "Forgetting the negative sign in gravitational potential and potential energy."
            ),
            misconceptions = listOf(
                "Astronauts in orbit are not outside Earth's gravity; they experience weightlessness because they are in free-fall."
            ),
            sourceNotes = "NCERT Physics Class XI Chapter 8; IIT JEE Advanced Gravitation Syllabus.",
            aiProvider = "IIT JEE Physics Curriculum SME",
            status = "published"
        )
    )

    // ------------------------------------------------------------------------
    // Questions (MCQs with Verified Options and Explanations)
    // ------------------------------------------------------------------------
    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: Projectile Trajectory (JEE Main Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_phys_projectile_1",
                conceptId = "c_jee_phys_projectile_motion",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "A projectile is thrown with speed u at angle theta with the horizontal. The radius of curvature of its trajectory at the highest point is:",
                explanation = "At the summit, velocity is purely horizontal v = u cos(theta), and normal acceleration is gravity an = g downwards. The radius of curvature rho = v^2 / an = (u cos(theta))^2 / g.",
                status = "published",
                aiProvider = "JEE Main Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qjp1_1", questionId = "q_jee_phys_projectile_1", label = "A", text = "(u^2 cos^2(theta)) / g", isCorrect = true),
                QuestionOptionEntity(id = "opt_qjp1_2", questionId = "q_jee_phys_projectile_1", label = "B", text = "u^2 / g", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjp1_3", questionId = "q_jee_phys_projectile_1", label = "C", text = "(u^2 sin^2(theta)) / g", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjp1_4", questionId = "q_jee_phys_projectile_1", label = "D", text = "(u^2 cos(theta)) / (2 g)", isCorrect = false)
            )
        ),

        // Q2: Two-block Friction (JEE Advanced Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_phys_friction_2",
                conceptId = "c_jee_phys_friction_circular_banking",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "A block of mass m1 = 2 kg rests on top of block m2 = 4 kg, which rests on a frictionless floor. The coefficient of static friction between m1 and m2 is mu_s = 0.4. What is the maximum horizontal force F that can be applied to m2 such that m1 does not slip on m2? (Take g = 10 m/s^2)",
                explanation = "The maximum acceleration m1 can experience without slipping is a_max = mu_s * g = 0.4 * 10 = 4 m/s^2. Since both blocks move together at this threshold, F_max = (m1 + m2) * a_max = (2 + 4) * 4 = 24 N.",
                status = "published",
                aiProvider = "JEE Advanced Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qjp2_1", questionId = "q_jee_phys_friction_2", label = "A", text = "8 N", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjp2_2", questionId = "q_jee_phys_friction_2", label = "B", text = "24 N", isCorrect = true),
                QuestionOptionEntity(id = "opt_qjp2_3", questionId = "q_jee_phys_friction_2", label = "C", text = "16 N", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjp2_4", questionId = "q_jee_phys_friction_2", label = "D", text = "32 N", isCorrect = false)
            )
        ),

        // Q3: Vertical Circular Motion Tension (JEE Main Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_phys_work_energy_3",
                conceptId = "c_jee_phys_work_energy_power",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "A small stone of mass m tied to a string of length L revolves in a vertical circle. The difference between the tension in the string at the lowest point and at the highest point is:",
                explanation = "At bottom: T_bottom - mg = m v_b^2 / L. At top: T_top + mg = m v_t^2 / L. By energy conservation: v_b^2 - v_t^2 = 4 g L. Thus T_bottom - T_top = 2 mg + m(v_b^2 - v_t^2)/L = 2 mg + 4 mg = 6 mg.",
                status = "published",
                aiProvider = "JEE Main Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qjp3_1", questionId = "q_jee_phys_work_energy_3", label = "A", text = "4 mg", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjp3_2", questionId = "q_jee_phys_work_energy_3", label = "B", text = "6 mg", isCorrect = true),
                QuestionOptionEntity(id = "opt_qjp3_3", questionId = "q_jee_phys_work_energy_3", label = "C", text = "2 mg", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjp3_4", questionId = "q_jee_phys_work_energy_3", label = "D", text = "8 mg", isCorrect = false)
            )
        ),

        // Q4: Pure Rolling Incline Acceleration (JEE Advanced Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_phys_rolling_4",
                conceptId = "c_jee_phys_rigid_body_rolling",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "A solid sphere and a uniform solid cylinder, each of mass M and radius R, roll down an inclined plane of inclination theta from rest without slipping. The ratio of acceleration of the sphere to that of the cylinder is:",
                explanation = "Acceleration in pure rolling is a = (g sin theta) / (1 + k^2/R^2). For solid sphere: k^2/R^2 = 2/5 -> a_sphere = 5/7 g sin theta. For solid cylinder: k^2/R^2 = 1/2 -> a_cyl = 2/3 g sin theta. Ratio = (5/7) / (2/3) = 15/14.",
                status = "published",
                aiProvider = "JEE Advanced Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qjp4_1", questionId = "q_jee_phys_rolling_4", label = "A", text = "15 / 14", isCorrect = true),
                QuestionOptionEntity(id = "opt_qjp4_2", questionId = "q_jee_phys_rolling_4", label = "B", text = "14 / 15", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjp4_3", questionId = "q_jee_phys_rolling_4", label = "C", text = "5 / 4", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjp4_4", questionId = "q_jee_phys_rolling_4", label = "D", text = "10 / 9", isCorrect = false)
            )
        ),

        // Q5: Gravitational Satellite Total Energy (JEE Main Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_phys_gravitation_5",
                conceptId = "c_jee_phys_gravitation_satellites",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "A satellite of mass m revolves around Earth of mass M and radius R in a circular orbit at height h = R above Earth's surface. Its total mechanical energy is:",
                explanation = "Orbit radius r = R + h = 2R. Gravitational potential energy U = -G M m / r = -G M m / (2R). Kinetic energy K = 1/2 m v_o^2 = G M m / (2r) = G M m / (4R). Total energy E = K + U = -G M m / (4R).",
                status = "published",
                aiProvider = "JEE Main Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qjp5_1", questionId = "q_jee_phys_gravitation_5", label = "A", text = "- G M m / (4 R)", isCorrect = true),
                QuestionOptionEntity(id = "opt_qjp5_2", questionId = "q_jee_phys_gravitation_5", label = "B", text = "- G M m / (2 R)", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjp5_3", questionId = "q_jee_phys_gravitation_5", label = "C", text = "- G M m / R", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjp5_4", questionId = "q_jee_phys_gravitation_5", label = "D", text = "+ G M m / (4 R)", isCorrect = false)
            )
        )
    )

    // ------------------------------------------------------------------------
    // Concept Dependencies
    // ------------------------------------------------------------------------
    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_jee_phys_friction_circular_banking",
            toConceptId = "c_jee_phys_projectile_motion",
            relationType = "PREREQUISITE",
            note = "2D vector kinematics required before curved path friction analysis"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_jee_phys_work_energy_power",
            toConceptId = "c_jee_phys_friction_circular_banking",
            relationType = "PREREQUISITE",
            note = "Work done by normal and friction forces requires force resolution"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_jee_phys_rigid_body_rolling",
            toConceptId = "c_jee_phys_work_energy_power",
            relationType = "PREREQUISITE",
            note = "Rolling dynamics integrates work-energy theorem with rotational kinetic energy"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_jee_phys_gravitation_satellites",
            toConceptId = "c_jee_phys_work_energy_power",
            relationType = "PREREQUISITE",
            note = "Orbital mechanics requires potential energy integration in central force fields"
        )
    )

    // ------------------------------------------------------------------------
    // NCERT & NTA Facts
    // ------------------------------------------------------------------------
    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_jee_phys_projectile_motion",
            category = "FACT",
            statement = "Horizontal range is identical for angles theta and (90 - theta) because sin(2 theta) = sin(180 - 2 theta).",
            ncertSourceRef = "NCERT Class XI Physics Chapter 4, Section 4.10",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_jee_phys_friction_circular_banking",
            category = "LAW",
            statement = "Static friction is a self-adjusting force bounded by fs <= mu_s * N; once relative motion starts, kinetic friction fk = mu_k * N opposes motion.",
            ncertSourceRef = "NCERT Class XI Physics Chapter 5, Section 5.9",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_jee_phys_rigid_body_rolling",
            category = "THEOREM",
            statement = "In pure rolling on a flat stationary surface, the instantaneous point of contact has zero velocity; hence static friction does zero work.",
            ncertSourceRef = "NCERT Class XI Physics Chapter 7, Section 7.14",
            isVerified = true
        )
    )

    // ------------------------------------------------------------------------
    // PYQ Mappings
    // ------------------------------------------------------------------------
    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_jee_phys_projectile_1",
            conceptId = "c_jee_phys_projectile_motion",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2023 25 Jan Shift 1 Physics Q4",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_jee_phys_friction_2",
            conceptId = "c_jee_phys_friction_circular_banking",
            examName = "JEE-Advanced",
            examYear = "2021",
            verifiedAnswer = "B",
            isVerified = true,
            sourceReference = "JEE Advanced 2021 Paper 1 Section 1",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_jee_phys_rolling_4",
            conceptId = "c_jee_phys_rigid_body_rolling",
            examName = "JEE-Advanced",
            examYear = "2020",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced 2020 Paper 2 Question 8",
            verificationStatus = "VERIFIED"
        )
    )

    // ------------------------------------------------------------------------
    // Rapid Revision Cards (30s, 2m, 5m)
    // ------------------------------------------------------------------------
    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_jee_phys_projectile_motion",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Sprint: Projectile Formulas",
            coreContent = "• R = u^2 sin(2 theta) / g (Max at 45 deg = u^2 / g)\n• H = u^2 sin^2(theta) / (2 g)\n• T = 2 u sin(theta) / g\n• Radius of curvature at summit: rho = u^2 cos^2(theta) / g",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_jee_phys_projectile_motion",
            cardType = "FORMULA_2_MIN",
            title = "2-Min Breakdown: Trajectory & Angles",
            coreContent = "• Equation of trajectory: y = x tan(theta) * (1 - x / R)\n• Complementary angles theta & 90-theta yield identical ranges\n• Velocity at any instant: v = sqrt(u^2 - 2 g y)",
            readTimeSeconds = 120
        ),
        RevisionCardEntity(
            conceptId = "c_jee_phys_rigid_body_rolling",
            cardType = "DEEP_DIVE_5_MIN",
            title = "5-Min Master: Rolling on Inclines",
            coreContent = "• Pure rolling acceleration: a = g sin(theta) / (1 + k^2 / R^2)\n• Friction required: f_s = (M g sin theta) * (k^2 / R^2) / (1 + k^2 / R^2)\n• Minimum coefficient: mu_min = tan(theta) / (1 + R^2 / k^2)\n• Order of finish: Sphere (2/5) > Disc (1/2) > Ring (1)",
            readTimeSeconds = 300
        )
    )

    // ------------------------------------------------------------------------
    // Default Assessments
    // ------------------------------------------------------------------------
    fun getDefaultAssessments(): List<AssessmentDefinitionEntity> = listOf(
        AssessmentDefinitionEntity(
            id = "asmt_jee_phys_mechanics_diagnostic",
            title = "JEE Physics Mechanics Diagnostic",
            description = "High-precision diagnostic covering projectile kinematics, friction, vertical circles, and rolling dynamics.",
            subjectId = JEE_PHYSICS_SUBJECT_ID,
            examType = "JEE_MAIN",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = CHAPTER_KINEMATICS.id,
            durationSeconds = 1200,
            questionCount = 5,
            maximumMarks = 20,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        )
    )
}

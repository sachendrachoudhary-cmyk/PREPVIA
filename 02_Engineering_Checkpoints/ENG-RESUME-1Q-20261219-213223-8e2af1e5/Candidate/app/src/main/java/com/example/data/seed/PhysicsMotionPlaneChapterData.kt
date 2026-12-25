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
 * NEET PHYSICS CHAPTER 3: MOTION IN A PLANE
 * Class XI — NCERT Unit 2 (Rationalised 2024-2026 Edition)
 * Exam Relevance: NEET 2D Kinematics & Vectors (2-3 Questions annually)
 * ============================================================================
 */
object PhysicsMotionPlaneChapterData {

    const val CHAPTER_ID = "chap_phys_kinematics"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_phys_vectors",
            chapterId = CHAPTER_ID,
            name = "Vectors: Operations, Resolution & Products",
            slug = "vectors-resolution-products",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_dimensional_analysis"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_projectile_motion",
            chapterId = CHAPTER_ID,
            name = "Projectile Motion: Trajectory, Range & Height",
            slug = "projectile-motion-trajectory-range-height",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_vectors", "c_phys_motion_1d"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_phys_circular_motion",
            chapterId = CHAPTER_ID,
            name = "Uniform Circular Motion & Centripetal Acceleration",
            slug = "uniform-circular-motion-centripetal",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_vectors"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_phys_relative_velocity_2d",
            chapterId = CHAPTER_ID,
            name = "Relative Velocity in 2D (River-Boat & Rain Problems)",
            slug = "relative-velocity-2d-river-rain",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_vectors"),
            orderIndex = 4
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_phys_vectors",
            conceptId = "c_phys_vectors",
            version = 1,
            explanationSimple = "A scalar is completely described by magnitude alone (like mass or temperature). A vector requires both magnitude and direction, and must follow vector addition laws (like displacement or force).",
            explanationStandard = """1. Vectors and Triangle Law of Addition:
• Vector notation: A = A_x î + A_y ĵ + A_z k̂.
• Magnitude: |A| = √(A_x² + A_y² + A_z²).
• Unit vector: Â = A / |A| (dimensionless vector of unit length).
• Triangle Law: If two vectors are represented by two sides of a triangle taken in the same order, their resultant is the third side taken in opposite order: R = A + B.
• Parallelogram Law:
  |R| = √(A² + B² + 2 A B cos θ)
  Angle α with vector A: tan α = (B sin θ) / (A + B cos θ).
  - When θ = 0°: R_max = A + B.
  - When θ = 180°: R_min = |A - B|.
  - When θ = 90°: |R| = √(A² + B²).

2. Resolution of a Vector in a Plane:
• A = A_x î + A_y ĵ
  A_x = A cos θ (horizontal component along x-axis)
  A_y = A sin θ (vertical component along y-axis)
  tan θ = A_y / A_x.

3. Scalar (Dot) Product:
• A · B = |A| |B| cos θ = A_x B_x + A_y B_y + A_z B_z.
• Commutative: A · B = B · A.
• Orthogonal condition: If A ⊥ B, then A · B = 0.
• Projection of A on B: A_|| = (A · B) / |B|.

4. Vector (Cross) Product:
• A × B = (|A| |B| sin θ) n̂, where n̂ is perpendicular to the plane of A and B (Right-hand thumb rule).
• Anti-commutative: A × B = - (B × A).
• Parallel condition: If A || B, then A × B = 0.
• Determinant form:
  A × B = | î   ĵ   k̂  |
          | A_x A_y A_z |
          | B_x B_y B_z |
• Area of Parallelogram with adjacent sides A and B: Area = |A × B|.
• Area of Triangle: Area = (1/2) |A × B|.""",
            explanationAdvanced = """Direction Cosines & Orthogonal Bases:
Let vector A make angles α, β, γ with x, y, z axes:
cos α = A_x / |A|, cos β = A_y / |A|, cos γ = A_z / |A|.
Fundamental Identity: cos² α + cos² β + cos² γ = 1.
Vector Triple Product & BAC-CAB Identity:
A × (B × C) = B (A · C) - C (A · B).
Scalar Triple Product:
A · (B × C) = Volume of parallelepiped formed by vectors A, B, and C.""",
            analogy = "Vectors are like treasure map directions: 'Walk 10 steps' (scalar) leaves you lost. 'Walk 10 steps North-East' (vector) guarantees you arrive at the exact location.",
            examples = listOf(
                "Resultant calculation: Two forces of 3 N and 4 N act at right angles (θ = 90°). |R| = √(3² + 4² + 0) = √(9 + 16) = √25 = 5 N.",
                "Dot product orthogonality: A = 2î + 3ĵ - k̂ and B = 3î - 2ĵ + 0k̂. A · B = (2)(3) + (3)(-2) + (-1)(0) = 6 - 6 = 0. Therefore A is perpendicular to B."
            ),
            keyPoints = listOf(
                "|R| = √(A² + B² + 2AB cos θ); tan α = (B sin θ) / (A + B cos θ).",
                "Two non-zero vectors are perpendicular if and only if their Dot Product is zero (A · B = 0).",
                "Two non-zero vectors are parallel if their Cross Product is zero (A × B = 0).",
                "Direction cosines satisfy cos² α + cos² β + cos² γ = 1."
            ),
            commonMistakes = listOf(
                "Assuming |A + B| is always equal to |A| + |B| (only true when θ = 0°).",
                "Treating vector cross product as commutative: A × B = - (B × A).",
                "Confusing dot product (results in a scalar) with cross product (results in a vector)."
            ),
            misconceptions = listOf(
                "Misconception: Any quantity with magnitude and direction is a vector. Reality: Current has magnitude and direction, but is a scalar because it adds algebraically and does not obey the parallelogram law of vector addition.",
                "Misconception: The magnitude of a vector can be negative. Reality: Magnitude is the Euclidean length of the vector and is strictly non-negative (|A| ≥ 0)."
            ),
            visualSpec = """{"title":"Vector Operations & Resolution","parallelogramLaw":"|R| = sqrt(A^2 + B^2 + 2AB cos θ)","components":"A_x = A cos θ, A_y = A sin θ","dotProduct":"A · B = AB cos θ","crossProduct":"|A x B| = AB sin θ"}""",
            sourceNotes = "NCERT Physics Class XI Chapter 4: Motion in a Plane. Sections 4.2-4.4. Pages 65-74.",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_projectile_motion",
            conceptId = "c_phys_projectile_motion",
            version = 1,
            explanationSimple = "A projectile is an object launched into the air that moves under the sole influence of gravity. Its horizontal motion has zero acceleration (constant velocity), while its vertical motion experiences constant downward gravitational acceleration (g).",
            explanationStandard = """1. Superposition of Independent Perpendicular Motions:
A body projected with initial speed u at angle θ with the horizontal:
• Initial horizontal velocity: u_x = u cos θ (constant throughout, a_x = 0).
• Initial vertical velocity: u_y = u sin θ (subject to constant a_y = -g).

2. Velocity at Any Time t:
• v_x = u cos θ
• v_y = u sin θ - g · t
• Instantaneous speed: v = √(v_x² + v_y²)
• Direction with horizontal: tan β = v_y / v_x.

3. Path of Projectile (Trajectory):
• Horizontal displacement: x = (u cos θ) · t => t = x / (u cos θ).
• Vertical displacement: y = (u sin θ) · t - (1/2) g t².
• Equation of Trajectory (Parabola):
  y = x tan θ - [g / (2 u² cos² θ)] · x²
  In terms of Horizontal Range R:
  y = x tan θ · [1 - (x / R)].

4. Key Projectile Parameters:
1. Time of Flight (T):
   T = (2 u sin θ) / g
2. Maximum Height (H_max):
   H_max = (u² sin² θ) / (2g)
3. Horizontal Range (R):
   R = (u² sin 2θ) / g
4. Range Equality for Complementary Angles:
   Range for angle θ equals range for angle (90° - θ):
   R(θ) = R(90° - θ).
5. Maximum Horizontal Range (at θ = 45°):
   R_max = u² / g (at this angle, H = R_max / 4).
6. Relation between H and R:
   R tan θ = 4 H  =>  tan θ = 4H / R.""",
            explanationAdvanced = """Kinetic and Potential Energy at Apex:
• At launch: Total Mechanical Energy E = (1/2) m u².
• At apex (highest point):
  Velocity is purely horizontal: v = u cos θ.
  Kinetic Energy: K_top = (1/2) m (u cos θ)² = E · cos² θ.
  Potential Energy: U_top = m g H_max = (1/2) m u² sin² θ = E · sin² θ.
  For θ = 45°: K_top = E / 2 and U_top = E / 2.
Radius of Curvature:
At highest point: r_c = v_x² / a_normal = (u cos θ)² / g.
At launch point: r_c = u² / (g cos θ).""",
            analogy = "A projectile is like two actors performing simultaneously on the same stage: Actor X glides smoothly across the stage at constant speed, while Actor Y tosses a ball vertically up and down in synchronization.",
            examples = listOf(
                "Calculating Range and Height: A shell is fired at 98 m/s at θ = 30° (g = 9.8 m/s²). u sin 30° = 49 m/s, u cos 30° = 49√3 m/s. T = 2(49)/9.8 = 10 s. H = (49)² / (2 × 9.8) = 122.5 m. R = (98² × sin 60°) / 9.8 = 1000 × (√3/2) = 500√3 ≈ 866 m.",
                "Energy at highest point: A particle of mass m is projected at θ = 60° with kinetic energy K. At the highest point, speed is u cos 60° = u / 2. Kinetic energy K' = (1/2) m (u/2)² = K / 4."
            ),
            keyPoints = listOf(
                "Horizontal velocity u_x = u cos θ remains CONSTANT throughout flight (in absence of air drag).",
                "At the highest point, velocity is NOT zero; it is purely horizontal (v = u cos θ).",
                "Range is maximum at θ = 45°: R_max = u² / g; and at this angle H = R_max / 4.",
                "R tan θ = 4 H.",
                "Complementary angles θ and (90° - θ) yield identical horizontal ranges."
            ),
            commonMistakes = listOf(
                "Assuming velocity is zero at the highest point (velocity is u cos θ, not zero).",
                "Forgetting that acceleration is ALWAYS g downwards, including at the apex where velocity is horizontal.",
                "Using total speed u instead of vertical component u sin θ in the time of flight formula."
            ),
            misconceptions = listOf(
                "Misconception: At the peak, acceleration is zero. Reality: Gravity acts constantly downwards with acceleration g at every instant of flight.",
                "Misconception: Projectiles launched at complementary angles take the same time to land. Reality: While their ranges are equal, the higher trajectory (larger angle) has a significantly longer time of flight (T ∝ sin θ)."
            ),
            visualSpec = """{"title":"Projectile Motion Trajectory","components":{"u_x":"u cos θ (constant)","u_y":"u sin θ - gt"},"apex":{"v_x":"u cos θ","v_y":"0","acceleration":"g downwards"},"formulas":{"H_max":"u^2 sin^2 θ / 2g","T_flight":"2u sin θ / g","Range":"u^2 sin 2θ / g"}}""",
            sourceNotes = "NCERT Physics Class XI Chapter 4: Motion in a Plane. Section 4.10 (Projectile Motion). Pages 77-83.",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_circular_motion",
            conceptId = "c_phys_circular_motion",
            version = 1,
            explanationSimple = "When an object moves in a circular path at constant speed, its direction is continuously turning. Because velocity changes direction, there is a continuous inward acceleration toward the center called centripetal acceleration.",
            explanationStandard = """1. Kinematics of Circular Motion:
• Angular displacement: θ = s / r (in radians).
• Angular velocity: ω = dθ / dt = 2π / T = 2π f (rad/s).
• Linear velocity relation: v = r · ω.
• Direction of linear velocity is always tangential to the circle.

2. Uniform Circular Motion (UCM):
• Speed v is constant, but velocity vector v continuously changes direction.
• Centripetal Acceleration (a_c):
  a_c = v² / r = ω² · r = v · ω.
• Direction of a_c is always directed radially INWARDS toward the center of the circular path.
• Magnitude of acceleration is constant, but its direction is continuously rotating (thus acceleration vector is NOT constant).

3. Non-Uniform Circular Motion:
When speed also changes along the circular path:
• Tangential acceleration: a_t = dv / dt = r · α (where α = dω/dt is angular acceleration).
• Centripetal (radial) acceleration: a_r = v² / r.
• Total acceleration vector: a_total = a_r + a_t (since a_r ⊥ a_t).
• Magnitude: |a_total| = √(a_r² + a_t²).
• Direction with radius: tan φ = a_t / a_r.""",
            explanationAdvanced = """Vector Derivation of Centripetal Acceleration:
Position vector: r(t) = r cos(ωt) î + r sin(ωt) ĵ.
Velocity vector: v(t) = dr/dt = -rω sin(ωt) î + rω cos(ωt) ĵ.
Acceleration vector: a(t) = dv/dt = -rω² cos(ωt) î - rω² sin(ωt) ĵ = -ω² r(t).
The negative sign rigorously proves that acceleration is directed strictly opposite to the outward radius vector (radially inwards toward the center).""",
            analogy = "Whirling a stone tied to a string: Your hand must continuously pull the string inward. If the string breaks, the inward pull disappears, and the stone flies off in a straight tangential line.",
            examples = listOf(
                "Centripetal acceleration of a vehicle: A car moves at 72 km/h (20 m/s) on a circular bend of radius 80 m. a_c = v² / r = (20)² / 80 = 400 / 80 = 5 m/s².",
                "Non-uniform circular acceleration: If speed increases at 3 m/s² (a_t = 3) when instantaneous speed is 4 m/s in radius 4 m (a_r = 4² / 4 = 4 m/s²). Total acceleration a = √(3² + 4²) = 5 m/s²."
            ),
            keyPoints = listOf(
                "In UCM, speed and kinetic energy are constant, but velocity and acceleration vectors are NOT constant.",
                "Centripetal acceleration a_c = v² / r = ω² r, directed towards the center.",
                "In non-uniform circular motion: a_total = √(a_r² + a_t²).",
                "Work done by centripetal force in UCM is strictly ZERO because force is perpendicular to instantaneous displacement."
            ),
            commonMistakes = listOf(
                "Saying acceleration is zero in uniform circular motion (speed is constant, but direction turns, giving a_c = v²/r).",
                "Thinking the stone flies outwards radially when released (it flies off along the tangent).",
                "Confusing centripetal acceleration (real kinematic acceleration) with centrifugal force (inertial pseudo force in rotating frame)."
            ),
            misconceptions = listOf(
                "Misconception: An object in uniform circular motion has constant acceleration. Reality: The magnitude of acceleration is constant (v²/r), but its vector direction rotates continuously, so acceleration is not constant.",
                "Misconception: Centripetal force does work to keep a satellite in orbit. Reality: Displacement is always tangential and force is radial (θ = 90°), so W = F · d = 0."
            ),
            visualSpec = """{"title":"Circular Motion Vectors","linearVelocity":"Tangential v = r ω","centripetalAcceleration":"Radial Inward a_c = v^2 / r","totalAcceleration":"a = sqrt(a_r^2 + a_t^2)"}""",
            sourceNotes = "NCERT Physics Class XI Chapter 4: Motion in a Plane. Section 4.11 (Uniform Circular Motion). Pages 83-86.",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_relative_velocity_2d",
            conceptId = "c_phys_relative_velocity_2d",
            version = 1,
            explanationSimple = "When observing motion in two dimensions (like falling rain observed while running, or a boat crossing a flowing river), vector subtraction determines the apparent velocity and direction.",
            explanationStandard = """1. 2D Relative Velocity Vector Equation:
• v_AB = v_A - v_B.

2. Rain-Man Problems:
• Rain falls vertically downwards: v_r = -v_r ĵ.
• Man moves horizontally: v_m = v_m î.
• Velocity of rain relative to man:
  v_rm = v_r - v_m = -v_m î - v_r ĵ.
• Magnitude of apparent rain speed: |v_rm| = √(v_r² + v_m²).
• Umbrella tilt angle θ with vertical:
  tan θ = v_m / v_r (tilted FORWARD in direction of motion).

3. River-Boat (Swimmer) Problems:
Let river flow velocity be v_R along +x, and boat velocity relative to water be v_BR at angle θ.
• Case 1: Shortest Time to Cross River (width d):
  Boat must head straight across perpendicular to bank (θ = 90°).
  t_min = d / v_BR.
  Drift downstream during crossing: x = v_R · t_min = d · (v_R / v_BR).
• Case 2: Shortest Path (Zero Drift):
  Boat must head upstream at angle θ such that horizontal component cancels river flow:
  v_BR sin θ = v_R  =>  sin θ = v_R / v_BR (requires v_BR > v_R).
  Resultant crossing velocity: v_net = √(v_BR² - v_R²).
  Time to cross: t = d / √(v_BR² - v_R²).""",
            explanationAdvanced = """Wind-Airplane Vector Navigation:
Let airplane airspeed be v_P and wind velocity be v_W.
Ground velocity: v_G = v_P + v_W.
To reach a target destination due North in presence of a cross-wind blowing East:
v_P must head North-West such that v_P sin θ = v_W.
Resultant ground speed = √(v_P² - v_W²).""",
            analogy = "Walking in rain: When you stand still, rain falls straight down on your head. When you sprint forward, the rain appears to slant right into your face, requiring you to angle your umbrella forward.",
            examples = listOf(
                "Rain angle: Rain falls vertically at 4 m/s. A person walks at 3 m/s. Apparent rain velocity v_rm = √(4² + 3²) = 5 m/s. Umbrella angle with vertical: tan θ = 3/4 => θ = 37° forward.",
                "River crossing min time: River width 400 m, river speed 3 m/s, swimmer speed in still water 4 m/s. Min time = 400 / 4 = 100 s. Drift downstream = 3 × 100 = 300 m."
            ),
            keyPoints = listOf(
                "Relative velocity in 2D: v_AB = v_A - v_B.",
                "For rain-man: tan θ = (speed of man) / (speed of rain) with the vertical, tilted forward.",
                "Minimum time to cross a river: t_min = d / v_boat (heading perpendicular to river flow).",
                "Zero drift condition requires heading upstream with sin θ = v_river / v_boat."
            ),
            commonMistakes = listOf(
                "Adding man's velocity to rain velocity instead of subtracting it: v_rm = v_r - v_m.",
                "Tilting the umbrella backward instead of forward into the apparent wind.",
                "Assuming minimum time to cross means zero drift (heading straight gives min time, but causes downstream drift)."
            ),
            misconceptions = listOf(
                "Misconception: Heading perpendicular to the river bank lands the boat directly opposite. Reality: The river current carries the boat downstream, creating a drift x = v_river × t.",
                "Misconception: It is always possible to cross with zero drift. Reality: Zero drift is only possible if the swimmer's speed exceeds the river current (v_boat > v_river)."
            ),
            visualSpec = """{"title":"2D Relative Velocity Analysis","rainMan":{"v_rel":"sqrt(v_r^2 + v_m^2)","angle":"tan θ = v_m / v_r forward"},"riverBoat":{"minTime":"t = d / v_b (perpendicular)","zeroDrift":"sin θ = v_r / v_b upstream"}}""",
            sourceNotes = "NCERT Physics Class XI Chapter 4: Motion in a Plane. Section 4.6 (Relative Velocity in Two Dimensions). Pages 74-76.",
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
                id = "q_phys_proj_1",
                conceptId = "c_phys_projectile_motion",
                difficulty = "Medium",
                prompt = "A projectile is fired from the surface of the earth with a velocity of 5 m/s and angle θ with the horizontal. Another projectile fired from another planet with a velocity of 3 m/s at the same angle follows a trajectory which is identical with the trajectory of the projectile fired from the earth. The value of the acceleration due to gravity on the planet is: (Given g_earth = 9.8 m/s²)",
                explanation = "Equation of trajectory: y = x tan θ - [g / (2 u² cos² θ)] x².\nFor identical trajectories at the same angle θ, the coefficient of x² must be identical:\ng_earth / u_earth² = g_planet / u_planet²\ng_planet = g_earth · (u_planet / u_earth)²\ng_planet = 9.8 · (3 / 5)² = 9.8 · (9 / 25) = 9.8 · 0.36 = 3.53 m/s² ≈ 3.5 m/s².",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_proj_1_a", questionId = "q_phys_proj_1", label = "A", text = "3.5 m/s²", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_proj_1_b", questionId = "q_phys_proj_1", label = "B", text = "5.9 m/s²", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_proj_1_c", questionId = "q_phys_proj_1", label = "C", text = "16.3 m/s²", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_proj_1_d", questionId = "q_phys_proj_1", label = "D", text = "2.8 m/s²", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_proj_2",
                conceptId = "c_phys_projectile_motion",
                difficulty = "Medium",
                prompt = "A particle is projected with kinetic energy K at an angle of 60° with the horizontal. What is its kinetic energy at the highest point of its trajectory?",
                explanation = "Initial kinetic energy: K = (1/2) m u².\nAt highest point, vertical velocity is 0 and horizontal velocity is constant: v = u cos 60° = u / 2.\nKinetic energy at highest point:\nK' = (1/2) m v² = (1/2) m (u / 2)² = (1/4) · ((1/2) m u²) = K / 4.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_proj_2_a", questionId = "q_phys_proj_2", label = "A", text = "K / 4", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_proj_2_b", questionId = "q_phys_proj_2", label = "B", text = "K / 2", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_proj_2_c", questionId = "q_phys_proj_2", label = "C", text = "Zero", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_proj_2_d", questionId = "q_phys_proj_2", label = "D", text = "3K / 4", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_vec_1",
                conceptId = "c_phys_vectors",
                difficulty = "Medium",
                prompt = "If vectors A = cos(ωt) î + sin(ωt) ĵ and B = cos(ωt/2) î + sin(ωt/2) ĵ are orthogonal to each other at time t, then the value of t is:",
                explanation = "For orthogonal vectors, their dot product must equal zero:\nA · B = cos(ωt) cos(ωt/2) + sin(ωt) sin(ωt/2) = 0.\nUsing identity cos(A - B) = cos A cos B + sin A sin B:\ncos(ωt - ωt/2) = 0 => cos(ωt/2) = 0.\nFor smallest positive time, ωt/2 = π/2 => t = π / ω.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_vec_1_a", questionId = "q_phys_vec_1", label = "A", text = "π / ω", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_vec_1_b", questionId = "q_phys_vec_1", label = "B", text = "π / (2ω)", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_vec_1_c", questionId = "q_phys_vec_1", label = "C", text = "2π / ω", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_vec_1_d", questionId = "q_phys_vec_1", label = "D", text = "Zero", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_phys_vectors",
            toConceptId = "c_phys_projectile_motion",
            relationType = "PREREQUISITE",
            note = "Resolving velocity into orthogonal x and y components is fundamental to analyzing projectile trajectories."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_vectors",
            toConceptId = "c_phys_circular_motion",
            relationType = "PREREQUISITE",
            note = "Centripetal acceleration is derived from differentiating rotating 2D position vectors."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_vectors",
            toConceptId = "c_phys_relative_velocity_2d",
            relationType = "PREREQUISITE",
            note = "2D relative velocity requires vector subtraction v_AB = v_A - v_B in component form."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_phys_projectile_motion",
            category = "LAW",
            statement = "The horizontal range of a projectile is the same for two angles of projection that are complementary: θ and (90° - θ).",
            ncertSourceRef = "NCERT Physics Class XI Chapter 4 Section 4.10 Page 80",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_circular_motion",
            category = "DEFINITION",
            statement = "In uniform circular motion, the acceleration is directed toward the center of the circle and has magnitude a_c = v² / r = ω² r.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 4 Section 4.11 Page 85",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_vectors",
            category = "CONVENTION",
            statement = "The cross product of two parallel or antiparallel vectors is a null vector because sin(0°) = sin(180°) = 0.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 4 Section 4.4 Page 72",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_phys_proj_1",
            conceptId = "c_phys_projectile_motion",
            examName = "AIPMT",
            examYear = "2014",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "AIPMT 2014 Question 11",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_phys_vec_1",
            conceptId = "c_phys_vectors",
            examName = "NEET-UG",
            examYear = "2015",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2015 Phase 2 Question 21",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_phys_projectile_motion",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Projectile Motion",
            coreContent = "• T = (2u sin θ) / g\n• H = (u² sin² θ) / (2g)\n• R = (u² sin 2θ) / g\n• R_max = u² / g (at 45°)\n• R tan θ = 4 H\n• Range is equal for θ and (90° - θ).\n• Top point: v = u cos θ, a = g downwards.",
            highYieldPoints = listOf(
                "At maximum height, velocity is u cos θ (not zero!).",
                "Kinetic energy at top: K_top = K_initial · cos² θ."
            ),
            trapsToAvoid = listOf(
                "Do not forget that vertical velocity is 0 at apex, but horizontal velocity remains u cos θ."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 4 Pages 79-82",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_circular_motion",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Circular Motion",
            coreContent = "• v = r · ω\n• a_c = v² / r = ω² r (radially inward)\n• a_t = r · α (tangential)\n• a_total = √(a_r² + a_t²)\n• In UCM: speed is constant, velocity changes, work done by a_c is ZERO.",
            highYieldPoints = listOf(
                "Work done by centripetal force is always ZERO (F ⊥ v).",
                "Acceleration vector is NOT constant in UCM because its direction rotates."
            ),
            trapsToAvoid = listOf(
                "Do not call UCM an unaccelerated motion; it has centripetal acceleration v²/r."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 4 Pages 83-86",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_phys_projectile_motion",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XI",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 4: Motion in a Plane",
            section = "4.10 Projectile Motion",
            page = "Pages 77-83",
            sourceReference = "NCERT Physics Class XI, Ch 4, Sec 4.10",
            sourceLocation = "Equations 4.38 - 4.41",
            evidenceText = "The path of a projectile is a parabola. The maximum height is hm = (v0 sin θ0)^2 / 2g and horizontal range is R = v0^2 sin(2θ0) / g.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_phys_projectile_motion",
            claimText = "Horizontal range of a projectile fired at angle θ is identical to that fired at complementary angle (90° - θ) with the same launch speed.",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = true,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 80"
        ),
        ContentClaimEntity(
            conceptId = "c_phys_circular_motion",
            claimText = "In uniform circular motion, work done by the centripetal force over any path length is strictly zero as force and displacement are perpendicular.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 85"
        )
    )
}

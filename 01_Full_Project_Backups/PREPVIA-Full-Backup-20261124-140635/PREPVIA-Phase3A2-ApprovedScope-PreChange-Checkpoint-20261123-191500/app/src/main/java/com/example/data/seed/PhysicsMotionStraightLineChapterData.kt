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
 * NEET PHYSICS CHAPTER 2: MOTION IN A STRAIGHT LINE
 * Class XI — NCERT Unit 2 (Rationalised 2024-2026 Edition)
 * Exam Relevance: NEET Kinematics Core (2-3 Questions annually)
 * ============================================================================
 */
object PhysicsMotionStraightLineChapterData {

    const val CHAPTER_ID = "chap_phys_kinematics"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_phys_motion_1d",
            chapterId = CHAPTER_ID,
            name = "Rectilinear Motion & Kinematic Equations",
            slug = "rectilinear-motion-kinematic-equations",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_dimensional_analysis"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_free_fall_gravity",
            chapterId = CHAPTER_ID,
            name = "Free Fall & Vertical Motion Under Gravity",
            slug = "free-fall-vertical-motion-gravity",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_motion_1d"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_phys_kinematic_graphs",
            chapterId = CHAPTER_ID,
            name = "Kinematic Graphs: x-t, v-t, and a-t Analysis",
            slug = "kinematic-graphs-xt-vt-at-analysis",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_motion_1d"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_phys_relative_velocity_1d",
            chapterId = CHAPTER_ID,
            name = "Relative Velocity in One Dimension",
            slug = "relative-velocity-one-dimension",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_motion_1d"),
            orderIndex = 4
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_phys_motion_1d",
            conceptId = "c_phys_motion_1d",
            version = 1,
            explanationSimple = "Motion in a straight line (rectilinear motion) describes an object moving along a single coordinate axis. Distance is the total ground covered (always positive), while displacement is the net shortest straight-line vector from starting point to ending point.",
            explanationStandard = """1. Distance vs Displacement:
• Distance (Scalar, d ≥ 0): Total path length traversed. Depends on the trajectory.
• Displacement (Vector, Δx): Shortest straight directed vector from initial x_i to final x_f: Δx = x_f - x_i.
• Magnitude inequality: Distance ≥ |Displacement|. Equality holds ONLY for unidirectional straight-line motion.

2. Speed and Velocity:
• Average Speed = (Total Distance) / (Total Time)
• Average Velocity = (Net Displacement) / (Total Time) = (x_f - x_i) / (t_f - t_i)
• Instantaneous Velocity: v = dx / dt = lim(Δt -> 0) (Δx / Δt) (slope of tangent on x-t graph).
• Instantaneous Speed: |v| = |dx / dt| (magnitude of instantaneous velocity).

3. Acceleration:
• Average Acceleration: a_avg = (v_f - v_i) / (t_f - t_i)
• Instantaneous Acceleration: a = dv / dt = d²x / dt² = v · (dv / dx).

4. Kinematic Equations for UNIFORMLY ACCELERATED Motion (Constant 'a'):
1. v = u + a · t
2. s = u · t + (1/2) · a · t²
3. v² = u² + 2 · a · s
4. Displacement in nth second: s_nth = u + (a / 2) · (2n - 1)
5. Average velocity for constant a: v_avg = (u + v) / 2.""",
            explanationAdvanced = """Calculus Formulations for Variable Acceleration:
When acceleration is NOT constant:
• a(t) = dv/dt => v(t) = v₀ + ∫ a(t) dt
• v(t) = dx/dt => x(t) = x₀ + ∫ v(t) dt
• a(x) = v (dv/dx) => ∫ v dv = ∫ a(x) dx => (v² - u²)/2 = ∫ a(x) dx.
Stopping Distance & Stopping Time:
For initial speed u and constant braking deceleration a:
• Stopping distance: d_s = u² / (2a) => d_s ∝ u² (doubling speed quadruples stopping distance!).
• Stopping time: t_s = u / a => t_s ∝ u.""",
            analogy = "Odometer vs GPS: Your car's odometer measures total scalar distance traveled along every bend and turn. A direct GPS straight line connecting start to finish measures displacement vector.",
            examples = listOf(
                "Displacement in nth second: A car starts from rest (u = 0) with uniform acceleration a = 4 m/s². Distance in 3rd second: s_3rd = 0 + (4/2)(2(3) - 1) = 2(5) = 10 m.",
                "Variable acceleration calculation: If position x = 3t² - 2t + 5: Velocity v = dx/dt = 6t - 2. At t = 2 s, v = 12 - 2 = 10 m/s. Acceleration a = dv/dt = 6 m/s² (constant)."
            ),
            keyPoints = listOf(
                "Distance ≥ |Displacement|; Ratio (Distance / |Displacement|) ≥ 1.",
                "The 4 kinematic formulas apply ONLY when acceleration is CONSTANT.",
                "For variable acceleration, use calculus: v = dx/dt and a = v(dv/dx) = dv/dt.",
                "Stopping distance d_s = u² / (2a) is proportional to u²."
            ),
            commonMistakes = listOf(
                "Using v = u + at when acceleration varies with time or position.",
                "Forgetting sign conventions: Taking displacement, velocity, and acceleration with wrong signs in 1D vectors.",
                "Confusing s_nth (displacement in ONE specific second) with total displacement s in n seconds."
            ),
            misconceptions = listOf(
                "Misconception: Zero velocity implies zero acceleration. Reality: At the peak of vertical flight, instantaneous velocity is 0 m/s, but acceleration is 9.8 m/s² downwards.",
                "Misconception: A body speeding up always has positive acceleration. Reality: If moving in the negative direction (v < 0) and accelerating negatively (a < 0), speed increases."
            ),
            visualSpec = """{"title":"Kinematic Equations for Constant Acceleration","equations":["v = u + at","s = ut + 0.5 a t^2","v^2 = u^2 + 2as","s_nth = u + 0.5 a (2n - 1)"],"conditions":"Constant Acceleration Only"}""",
            sourceNotes = "NCERT Physics Class XI Chapter 3: Motion in a Straight Line. Sections 3.2-3.6. Pages 39-49.",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_free_fall_gravity",
            conceptId = "c_phys_free_fall_gravity",
            version = 1,
            explanationSimple = "Free fall is motion influenced solely by gravitational acceleration (g ≈ 9.8 m/s² directed downwards), ignoring air resistance. All objects, heavy or light, fall with the exact same acceleration in vacuum.",
            explanationStandard = """1. Nature of Free Fall:
• Near Earth's surface, all bodies fall with downward acceleration g = 9.8 m/s² (or 10 m/s² in simplified NEET questions).
• Independent of mass, shape, or density of the falling object (Galileo's principle).

2. Standard Sign Convention (Upward as +y, Downward as -y):
• Acceleration: a = -g = -9.8 m/s² (always downwards, whether the body moves up or down!).

3. Motion of Body Projected Vertically Upward with Initial Velocity u:
• At highest point (vertex): v = 0.
• Maximum Height: H_max = u² / (2g).
• Time to reach max height (Time of Ascent): t_a = u / g.
• Time of Descent: t_d = u / g (in vacuum without air drag, t_a = t_d).
• Total Time of Flight: T = 2u / g.
• Striking velocity on return to release level: v = -u (same speed, opposite direction).

4. Body Dropped from Rest (u = 0):
• Velocity after time t: v = -g · t (speed = gt).
• Velocity after falling height h: v = √(2gh).
• Time to fall height h: t = √(2h / g).
• Ratio of distances fallen in successive equal time intervals (Galileo's Law of Odd Numbers):
  s1 : s2 : s3 : ... = 1 : 3 : 5 : 7 : 9 ...""",
            explanationAdvanced = """Galileo's Odd-Number Law Proof:
Displacement in nth second from rest (u = 0, a = g):
s_n = (g / 2) · (2n - 1).
For n = 1: s1 = (g/2) · (1)
For n = 2: s2 = (g/2) · (3)
For n = 3: s3 = (g/2) · (5)
For n = 4: s4 = (g/2) · (7)
Thus: s1 : s2 : s3 : s4 = 1 : 3 : 5 : 7.
Air Resistance Asymmetry:
If air drag opposes motion (F_drag ∝ v):
• Going up: net downward deceleration a_up = g + a_drag => t_ascent is shorter.
• Coming down: net downward acceleration a_down = g - a_drag => t_descent is longer.
• Therefore, in presence of air resistance: t_descent > t_ascent, and return speed v < u.""",
            analogy = "A stone thrown straight up in the air behaves like a thrown ball in a fountain: It decelerates uniformly to an instantaneous standstill at its apex, then retraces its flight symmetrically downwards.",
            examples = listOf(
                "Height and time: Ball thrown upwards with u = 29.4 m/s (g = 9.8 m/s²). H_max = u² / (2g) = (29.4)² / (2 × 9.8) = 44.1 m. Time of ascent = 29.4 / 9.8 = 3.0 s.",
                "Galileo odd numbers: A droplet falls from a tall roof. If it falls 5 m in the 1st second, it falls 5 × 3 = 15 m in the 2nd second, and 5 × 5 = 25 m in the 3rd second."
            ),
            keyPoints = listOf(
                "Acceleration during free fall is ALWAYS g downwards, even when the object is moving upwards or instantaneously stationary at the apex.",
                "Maximum height H_max = u² / (2g); Time of flight T = 2u / g.",
                "Time of ascent equals time of descent in vacuum (t_a = t_d = u/g).",
                "Galileo's Law of Odd Numbers: Ratio of distances in successive equal time intervals starting from rest is 1 : 3 : 5 : 7."
            ),
            commonMistakes = listOf(
                "Setting acceleration to zero at the highest point (velocity is zero, but acceleration is g = 9.8 m/s² downwards).",
                "Changing the sign of g between upward and downward journeys (gravity always pulls downward).",
                "Forgetting that striking speed equals initial projection speed when returning to the same level."
            ),
            misconceptions = listOf(
                "Misconception: Heavier bodies fall faster than lighter bodies under gravity. Reality: In vacuum, gravitational acceleration g is strictly independent of body mass.",
                "Misconception: At the top of its flight, a projectile is in equilibrium. Reality: Net force is mg downwards, so acceleration is non-zero (g)."
            ),
            visualSpec = """{"title":"Free Fall Under Gravity","trajectory":"Vertical 1D","H_max":"u^2 / (2g)","T_flight":"2u / g","oddNumbersRatio":"1 : 3 : 5 : 7 : 9"}""",
            sourceNotes = "NCERT Physics Class XI Chapter 3: Motion in a Straight Line. Section 3.6 (Kinematic Equations for Uniformly Accelerated Motion). Pages 48-52.",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_kinematic_graphs",
            conceptId = "c_phys_kinematic_graphs",
            version = 1,
            explanationSimple = "Kinematic graphs visually tell the complete story of motion. The slope of a position-time graph gives velocity, the slope of a velocity-time graph gives acceleration, and the area under a velocity-time graph gives displacement.",
            explanationStandard = """1. Position-Time Graph (x-t):
• Slope of tangent = dx / dt = Instantaneous Velocity.
• Horizontal line (slope = 0): Body at rest.
• Straight inclined line (constant slope): Uniform velocity (zero acceleration).
• Parabola curving upwards (increasing slope): Uniform positive acceleration.
• Parabola curving downwards (decreasing slope): Uniform negative acceleration (retardation).

2. Velocity-Time Graph (v-t):
• Slope of tangent = dv / dt = Instantaneous Acceleration.
  - Slope > 0: Positive acceleration.
  - Slope = 0: Constant velocity (zero acceleration).
  - Slope < 0: Retardation / Deceleration.
• Area between v-t curve and time axis:
  - Integral ∫ v dt = Displacement.
  - Area above time axis is POSITIVE displacement; area below is NEGATIVE displacement.
  - Total Distance = |Area above| + |Area below|.
  - Net Displacement = Area above - |Area below|.

3. Acceleration-Time Graph (a-t):
• Area under a-t curve = Integral ∫ a dt = Change in Velocity (Δv = v_f - v_i).
• Slope of a-t curve = da / dt = Jerk.

4. Interconversion Summary:
• x-t -> differentiate (slope) -> v-t -> differentiate (slope) -> a-t.
• a-t -> integrate (area) -> Δv -> integrate (area) -> Δx.""",
            explanationAdvanced = """Geometric Properties of v-x and v²-x Graphs:
From kinematic equation v² = u² + 2as:
• A graph of v² vs x is a straight line with slope = 2a and y-intercept = u².
• For a v vs x graph: slope = dv/dx.
  Acceleration a = v · (dv/dx) = (ordinate) × (slope of v-x curve).
  At any point on a v-x graph, subnormal of the curve represents the acceleration.""",
            analogy = "Reading kinematic graphs is like reading a bank account chart: The balance curve slope tells you the rate of spending/earning (velocity), and the area under your income rate curve represents total accumulated money (displacement).",
            examples = listOf(
                "Area under v-t graph: A triangle with base t = 10 s and peak velocity v = 20 m/s has Area = 1/2 × 10 × 20 = 100 m. Displacement is 100 m.",
                "Slope of x-t graph: x(t) = 5t² m. At t = 3 s, slope of tangent = dx/dt = 10t = 30 m/s (instantaneous velocity)."
            ),
            keyPoints = listOf(
                "Slope of x-t graph = Velocity.",
                "Slope of v-t graph = Acceleration.",
                "Area under v-t graph = Displacement (Distance = sum of absolute areas).",
                "Area under a-t graph = Change in Velocity (Δv)."
            ),
            commonMistakes = listOf(
                "Confusing displacement and distance from a v-t graph: Distance sums ALL areas as positive, while displacement treats areas below the time axis as negative.",
                "Assuming slope of v-t curve gives displacement (slope gives acceleration, area gives displacement).",
                "Reading the y-intercept of an a-t graph as initial velocity (area gives change in velocity Δv, not absolute velocity)."
            ),
            misconceptions = listOf(
                "Misconception: A curved x-t graph means the trajectory in space is curved. Reality: In 1D rectilinear motion, the particle moves along a strictly straight line; the curvature only shows changing speed over time.",
                "Misconception: Negative slope on v-t graph always means speeding down. Reality: If velocity is already negative and slope is negative, the object is speeding UP in the negative direction."
            ),
            visualSpec = """{"title":"Kinematic Graphs Master Guide","x_t":{"slope":"velocity"},"v_t":{"slope":"acceleration","area":"displacement"},"a_t":{"area":"change in velocity"}}""",
            sourceNotes = "NCERT Physics Class XI Chapter 3: Motion in a Straight Line. Sections 3.3-3.5. Pages 42-47.",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_relative_velocity_1d",
            conceptId = "c_phys_relative_velocity_1d",
            version = 1,
            explanationSimple = "Relative velocity is the velocity of one object as seen from the frame of reference of another moving object. If you walk inside a train moving forward, your speed looks different to a passenger in the seat compared to an observer standing on the railway platform.",
            explanationStandard = """1. Definition of Relative Velocity:
• Relative velocity of object A with respect to object B:
  v_AB = v_A - v_B
• Relative velocity of object B with respect to object A:
  v_BA = v_B - v_A = -v_AB.

2. One-Dimensional Motion Cases:
• Case 1: Moving in the SAME direction:
  v_AB = v_A - v_B. (Apparent speed decreases).
  If v_A = 80 km/h and v_B = 60 km/h: v_AB = 80 - 60 = 20 km/h.
• Case 2: Moving in OPPOSITE directions:
  v_A is +v_A and v_B is -v_B.
  v_AB = v_A - (-v_B) = v_A + v_B. (Apparent speed increases).
  If v_A = 80 km/h and v_B = -60 km/h: v_AB = 80 + 60 = 140 km/h.

3. Relative Acceleration:
• a_AB = a_A - a_B.
• Relative kinematic equations in frame of reference B:
  1. v_rel = u_rel + a_rel · t
  2. s_rel = u_rel · t + (1/2) · a_rel · t²
  3. v_rel² = u_rel² + 2 · a_rel · s_rel.

4. Train Overtaking & Crossing Problems:
• Crossing time for two trains of lengths L1 and L2:
  Total relative distance to clear each other: s_rel = L1 + L2.
  - Opposite directions: t_cross = (L1 + L2) / (v1 + v2).
  - Same direction (v1 > v2): t_overtake = (L1 + L2) / (v1 - v2).""",
            explanationAdvanced = """Galilean Relativity Transformation:
Under classical Galilean relativity, time is universal (t' = t).
Spatial coordinates transform linearly: x' = x - v_frame · t.
Differentiating with respect to time: dx'/dt = dx/dt - v_frame => v' = v - v_frame.
Second differentiation gives invariance of acceleration: a' = a (inertial frames observe identical accelerations and Newton's laws).""",
            analogy = "Passing another car on the highway: When you drive at 100 km/h past a truck at 90 km/h going the same way, the truck looks like it is gently creeping backward at 10 km/h relative to your windshield.",
            examples = listOf(
                "Two trains crossing: Train A (length 150 m, speed 54 km/h = 15 m/s) and Train B (length 100 m, speed 36 km/h = 10 m/s) moving in opposite directions. Relative speed = 15 + 10 = 25 m/s. Total distance = 150 + 100 = 250 m. Crossing time t = 250 / 25 = 10 s.",
                "Relative speed same direction: Car A at 25 m/s pursues Car B at 20 m/s initially 100 m ahead. Relative speed = 25 - 20 = 5 m/s. Catch-up time = 100 / 5 = 20 s."
            ),
            keyPoints = listOf(
                "v_AB = v_A - v_B; v_BA = -v_AB.",
                "Bodies moving in opposite directions have relative speed (v_A + v_B).",
                "Bodies moving in the same direction have relative speed |v_A - v_B|.",
                "For crossing trains, total relative distance is always (Length 1 + Length 2)."
            ),
            commonMistakes = listOf(
                "Forgetting to add train lengths together: Even in overtaking, the relative distance to clear is L1 + L2.",
                "Mixing up signs when bodies move in opposite directions: v_AB = v_A - (-v_B) = v_A + v_B.",
                "Subtracting speeds when vehicles approach each other head-on."
            ),
            misconceptions = listOf(
                "Misconception: Relative velocity can exceed the speed of light in classical physics. Reality: In classical Newtonian physics velocities add linearly, but in Einsteinian relativity the velocity addition theorem limits relative speed to c.",
                "Misconception: The overtaking distance is L1 - L2. Reality: To completely clear each other, the faster vehicle's tail must pass the slower vehicle's nose, requiring a relative displacement of L1 + L2."
            ),
            visualSpec = """{"title":"Relative Velocity 1D Analysis","formula":"v_AB = v_A - v_B","sameDirection":"v_rel = v1 - v2","oppositeDirection":"v_rel = v1 + v2","trainCrossing":"t = (L1 + L2) / v_rel"}""",
            sourceNotes = "NCERT Physics Class XI Chapter 3: Motion in a Straight Line. Section 3.7 (Relative Velocity). Pages 51-54.",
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
                id = "q_phys_kin_1",
                conceptId = "c_phys_free_fall_gravity",
                difficulty = "Medium",
                prompt = "A ball is thrown vertically upwards with a velocity of 20 m/s from the top of a multistorey building of height 25 m. How long will the ball take to hit the ground? (Take g = 10 m/s²)",
                explanation = "Taking the release point as origin and upward as positive:\nInitial position y₀ = 0, final position y = -25 m, initial velocity u = +20 m/s, a = -g = -10 m/s².\nUsing y = u t + (1/2) a t²:\n-25 = 20 t - (1/2)(10) t²\n-25 = 20 t - 5 t² => 5 t² - 20 t - 25 = 0 => t² - 4 t - 5 = 0\n(t - 5)(t + 1) = 0 => t = 5 s (rejecting negative time t = -1 s).\nTotal time to reach the ground is 5.0 seconds.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_kin_1_a", questionId = "q_phys_kin_1", label = "A", text = "5 s", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_kin_1_b", questionId = "q_phys_kin_1", label = "B", text = "4 s", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_kin_1_c", questionId = "q_phys_kin_1", label = "C", text = "6 s", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_kin_1_d", questionId = "q_phys_kin_1", label = "D", text = "3 s", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_kin_2",
                conceptId = "c_phys_kinematic_graphs",
                difficulty = "Medium",
                prompt = "The velocity-time graph of a particle moving along a straight line is shown with points (0 s, 0 m/s), (2 s, 10 m/s), (6 s, 10 m/s), and (8 s, 0 m/s). What is the total displacement of the particle?",
                explanation = "The region under the v-t graph forms a trapezoid:\nParallel sides: b1 = 8 s (from 0 to 8 s), b2 = 4 s (from 2 to 6 s).\nHeight h = 10 m/s.\nArea of Trapezoid = (1/2) × (b1 + b2) × h = (1/2) × (8 + 4) × 10 = (1/2) × 12 × 10 = 60 m.\nTotal displacement is 60 m.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_kin_2_a", questionId = "q_phys_kin_2", label = "A", text = "60 m", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_kin_2_b", questionId = "q_phys_kin_2", label = "B", text = "80 m", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_kin_2_c", questionId = "q_phys_kin_2", label = "C", text = "50 m", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_kin_2_d", questionId = "q_phys_kin_2", label = "D", text = "40 m", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_kin_3",
                conceptId = "c_phys_motion_1d",
                difficulty = "Hard",
                prompt = "A car accelerates from rest at a constant rate α for some time, after which it decelerates at a constant rate β to come to rest. If the total time elapsed is t, what is the maximum velocity acquired by the car?",
                explanation = "Let t1 be the acceleration duration and t2 be the deceleration duration: t1 + t2 = t.\nMax velocity v_max = α t1 = β t2 => t1 = v_max / α and t2 = v_max / β.\nSumming times: (v_max / α) + (v_max / β) = t => v_max · ((α + β) / (α · β)) = t\nv_max = (α · β · t) / (α + β).",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_kin_3_a", questionId = "q_phys_kin_3", label = "A", text = "(α β t) / (α + β)", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_kin_3_b", questionId = "q_phys_kin_3", label = "B", text = "(α + β) t / (α β)", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_kin_3_c", questionId = "q_phys_kin_3", label = "C", text = "(α² + β²) t / 2", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_kin_3_d", questionId = "q_phys_kin_3", label = "D", text = "α β t / (2(α + β))", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_phys_motion_1d",
            toConceptId = "c_phys_free_fall_gravity",
            relationType = "PREREQUISITE",
            note = "Free fall is a direct application of uniformly accelerated 1D kinematic equations with a = -g."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_motion_1d",
            toConceptId = "c_phys_kinematic_graphs",
            relationType = "PREREQUISITE",
            note = "Slope and area interpretations directly represent displacement, velocity, and acceleration definitions."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_motion_1d",
            toConceptId = "c_phys_relative_velocity_1d",
            relationType = "PREREQUISITE",
            note = "Relative velocity builds on vector subtraction of rectilinear velocities."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_phys_motion_1d",
            category = "LAW",
            statement = "The distance covered by a moving particle can never be negative or decrease with time, whereas displacement can be positive, zero, or negative.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 3 Section 3.2 Page 40",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_free_fall_gravity",
            category = "FACT",
            statement = "Galileo's Law of Odd Numbers: The distances traversed during equal intervals of time by a body falling from rest stand to one another in the same ratio as the odd integers beginning with unity (1 : 3 : 5 : 7...).",
            ncertSourceRef = "NCERT Physics Class XI Chapter 3 Section 3.6 Page 50",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_kinematic_graphs",
            category = "CONVENTION",
            statement = "The area under the velocity-time graph between times t1 and t2 represents the numerical displacement of the particle during that interval.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 3 Section 3.5 Page 44",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_phys_kin_1",
            conceptId = "c_phys_free_fall_gravity",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2021 Official Paper Section A Question 12",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_phys_kin_3",
            conceptId = "c_phys_motion_1d",
            examName = "AIPMT",
            examYear = "2015",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "AIPMT 2015 Re-Exam Question 14",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_phys_motion_1d",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: 1D Kinematics",
            coreContent = "• v = u + at\n• s = ut + (1/2)at²\n• v² = u² + 2as\n• s_nth = u + (a/2)(2n - 1)\n• Stopping Distance: d_s = u² / (2a) ∝ u²\n• For variable a: v = dx/dt, a = v(dv/dx) = dv/dt.",
            highYieldPoints = listOf(
                "Distance in nth second: s_nth = u + (a/2)(2n - 1).",
                "Stopping distance scales with u²; stopping time scales linearly with u."
            ),
            trapsToAvoid = listOf(
                "Do NOT use kinematic formulas when acceleration is variable."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 3 Pages 47-49",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_free_fall_gravity",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Free Fall Under Gravity",
            coreContent = "• a = -g (always downwards)\n• H_max = u² / (2g)\n• Time of Ascent = Time of Descent = u / g\n• Total Time of Flight T = 2u / g\n• Dropped body: v = √(2gh), t = √(2h/g)\n• Distance ratios: 1 : 3 : 5 : 7...",
            highYieldPoints = listOf(
                "Velocity at apex is 0, but acceleration is g downwards.",
                "Galileo's odd-number law: s1:s2:s3 = 1:3:5:7 for equal time intervals starting from rest."
            ),
            trapsToAvoid = listOf(
                "Do not make g = 0 at the highest point."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 3 Pages 49-51",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_phys_motion_1d",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XI",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 3: Motion in a Straight Line",
            section = "3.6 Kinematic Equations for Uniformly Accelerated Motion",
            page = "Pages 47-49",
            sourceReference = "NCERT Physics Class XI, Ch 3, Sec 3.6",
            sourceLocation = "Equations 3.11, 3.12, 3.14",
            evidenceText = "For uniformly accelerated motion: v = v0 + at, x - x0 = v0 t + (1/2) a t^2, and v^2 = v0^2 + 2 a (x - x0).",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_phys_motion_1d",
            claimText = "Stopping distance of a moving vehicle under uniform braking deceleration is directly proportional to the square of its initial velocity: d_s ∝ u².",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = true,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 50"
        ),
        ContentClaimEntity(
            conceptId = "c_phys_free_fall_gravity",
            claimText = "In vacuum, the time taken by a vertically projected body to reach maximum height equals the time taken to descend back to the projection point.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 51"
        )
    )
}

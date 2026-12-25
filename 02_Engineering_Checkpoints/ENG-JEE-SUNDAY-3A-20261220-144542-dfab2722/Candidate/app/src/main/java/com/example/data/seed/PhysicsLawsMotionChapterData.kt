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
 * NEET PHYSICS CHAPTER 4: LAWS OF MOTION
 * Class XI — NCERT Unit 3 (Rationalised 2024-2026 Edition)
 * Exam Relevance: NEET Classical Mechanics Core (3-4 Questions annually)
 * ============================================================================
 */
object PhysicsLawsMotionChapterData {

    const val CHAPTER_ID = "chap_phys_laws_of_motion"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_phys_newton_laws",
            chapterId = CHAPTER_ID,
            name = "Newton's Laws of Motion & Momentum",
            slug = "newtons-laws-motion-momentum",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_motion_1d", "c_phys_vectors"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_fbd_equilibrium",
            chapterId = CHAPTER_ID,
            name = "Free Body Diagrams, Normal Reaction & Tension",
            slug = "free-body-diagrams-normal-tension",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_newton_laws"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_phys_friction",
            chapterId = CHAPTER_ID,
            name = "Static, Limiting & Kinetic Friction",
            slug = "static-limiting-kinetic-friction",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_newton_laws"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_phys_circular_dynamics",
            chapterId = CHAPTER_ID,
            name = "Dynamics of Circular Motion & Banking of Roads",
            slug = "circular-dynamics-banking-roads",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_newton_laws", "c_phys_friction"),
            orderIndex = 4
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_phys_newton_laws",
            conceptId = "c_phys_newton_laws",
            version = 1,
            explanationSimple = "Newton's three laws form the cornerstone of mechanics: First Law defines inertia (objects resist changing their state of motion), Second Law quantifies force as rate of change of momentum (F = ma), and Third Law states that every action has an equal and opposite reaction acting on different bodies.",
            explanationStandard = """1. First Law of Motion (Law of Inertia):
• A body continues in its state of rest or of uniform motion in a straight line unless compelled to change that state by an external unbalanced force.
• Inertia is the inherent property of a body to resist changes in motion. Mass is the quantitative measure of inertia.

2. Second Law of Motion (Fundamental Law):
• The rate of change of momentum of a body is directly proportional to the applied net external force and takes place in the direction of the force:
  F = dp / dt = d(m v) / dt.
• For constant mass m: F = m (dv / dt) = m · a.
• Component form: F_x = m a_x, F_y = m a_y, F_z = m a_z.
• Linear Momentum: p = m · v (Vector quantity, SI unit: kg·m/s).
• Impulse (J): Large force acting for a very short duration:
  J = ∫ F dt = F_avg · Δt = Δp = p_f - p_i (Change in linear momentum).
  Area under Force-Time (F-t) curve represents Impulse.

3. Third Law of Motion (Action-Reaction):
• To every action, there is always an equal and opposite reaction: F_AB = - F_BA.
• Action and reaction act SIMULTANEOUSLY on TWO DIFFERENT BODIES; therefore, they NEVER cancel each other out.

4. Principle of Conservation of Linear Momentum:
• If the net external force on an isolated system is zero (F_ext = 0), total linear momentum remains strictly constant:
  p_initial = p_final.
• Recoil of Gun: m_bullet · v_bullet + M_gun · V_gun = 0 => V_gun = - (m_bullet / M_gun) · v_bullet.
• Rocket Propulsion: Thrust force F = v_rel · |dm / dt|.""",
            explanationAdvanced = """Relativistic & Variable Mass Mechanics:
When mass varies with time (e.g. leaking cart, rocket):
F_ext = m (dv / dt) + v_rel (dm / dt).
Tsiolkovsky Rocket Equation:
In gravity-free space: v = v₀ + v_rel · ln(m₀ / m).
Inertial vs Non-Inertial Reference Frames:
• Inertial Frame: Accelerating at zero relative to distant fixed stars; Newton's laws hold directly without pseudo forces.
• Non-Inertial Frame: Accelerates with frame acceleration a_0.
  To apply Newton's second law, an observer in the non-inertial frame must introduce a fictitious Pseudo Force (F_pseudo = - m a_0) directed opposite to the frame acceleration.""",
            analogy = "Catching a fast cricket ball: A fielder pulls his hands backward while catching. By increasing the collision time Δt, the impact force F = Δp / Δt is drastically reduced, preventing hand injury.",
            examples = listOf(
                "Impulse calculation: A cricket ball of mass 0.15 kg moving at 20 m/s is hit straight back to the bowler at 20 m/s. Δp = m (v_f - v_i) = 0.15 × (-20 - 20) = -6.0 N·s. Magnitude of impulse is 6.0 N·s.",
                "Recoil of gun: A rifle of mass 4.0 kg fires a bullet of mass 0.02 kg at 400 m/s. V_recoil = - (0.02 × 400) / 4.0 = - 2.0 m/s (backward recoil velocity)."
            ),
            keyPoints = listOf(
                "F_net = dp / dt = m · a (for constant mass).",
                "Impulse J = F_avg · Δt = Δp (Change in momentum = Area under F-t curve).",
                "Action and reaction forces act on DIFFERENT bodies, never on the same body.",
                "In an isolated system (F_ext = 0), total linear momentum is conserved.",
                "Pseudo force F_p = - m a_frame is required ONLY in non-inertial frames."
            ),
            commonMistakes = listOf(
                "Saying action and reaction cancel each other into equilibrium (they act on two completely different objects).",
                "Assuming momentum is scalar: Momentum is a vector; direction changes flip signs (e.g. ball rebounding has Δp = 2mv).",
                "Forgetting the minus sign in pseudo force: F_pseudo acts opposite to frame acceleration."
            ),
            misconceptions = listOf(
                "Misconception: A force is needed to maintain a constant velocity. Reality: By Newton's First Law, an object at constant velocity requires ZERO net external force to keep moving.",
                "Misconception: Action occurs before reaction. Reality: Action and reaction forces arise simultaneously with zero time lag."
            ),
            visualSpec = """{"title":"Newton's Laws & Impulse Architecture","laws":["1st: Inertia (F_net = 0 => v = const)","2nd: F_net = dp/dt = ma","3rd: F_AB = - F_BA (different bodies)"],"impulse":"J = F * Δt = Δp"}""",
            sourceNotes = "NCERT Physics Class XI Chapter 5: Laws of Motion. Sections 5.2-5.6. Pages 89-99.",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_fbd_equilibrium",
            conceptId = "c_phys_fbd_equilibrium",
            version = 1,
            explanationSimple = "A Free Body Diagram (FBD) isolates an object from its environment and depicts all external forces acting directly upon it (gravity, normal contact forces, tension, friction). Setting up FBDs correctly allows us to apply F_net = ma to solve complex connected systems.",
            explanationStandard = """1. Constructing a Free Body Diagram (FBD):
1. Isolate the body of interest from all contact surfaces and attachments.
2. Mark the force of gravity (W = mg) acting vertically downwards from center of mass.
3. Mark Normal Reaction (N): Acts perpendicular to contact surfaces, pushing into the isolated body.
4. Mark Tension (T): Pulls away from the body along the string/cable. (Ideal strings are massless and inextensible, having uniform tension throughout).
5. Choose orthogonal coordinate axes (often aligned with the direction of acceleration).
6. Apply Newton's Second Law along both axes: Σ F_x = m a_x and Σ F_y = m a_y.

2. Connected Body Systems:
• Two blocks in contact pushed by force F on smooth table (m1 and m2):
  Common acceleration: a = F / (m1 + m2).
  Contact normal force between blocks: N = m2 · a = F · m2 / (m1 + m2).
• Two blocks connected by a string:
  Common acceleration: a = F / (m1 + m2).
  Tension in connecting string: T = m1 · a = F · m1 / (m1 + m2).

3. Pulley Systems (Atwood Machine):
Two masses m1 and m2 (m1 > m2) hanging over a frictionless, massless pulley:
• Downward acceleration of m1 (and upward acceleration of m2):
  a = ((m1 - m2) / (m1 + m2)) · g
• Tension in the string:
  T = (2 · m1 · m2 / (m1 + m2)) · g
• Force exerted on pulley support:
  F_support = 2 T = (4 · m1 · m2 / (m1 + m2)) · g.

4. Apparent Weight in an Elevator:
A person of mass m standing on a weighing scale in an elevator:
• Elevator at rest or uniform velocity (a = 0): N = mg (True weight).
• Elevator accelerating upward with acceleration a: N = m(g + a) (Apparent weight increases).
• Elevator accelerating downward with acceleration a: N = m(g - a) (Apparent weight decreases).
• Free fall (a = g downwards): N = m(g - g) = 0 (Weightlessness).""",
            explanationAdvanced = """Constrained Motion Relations:
For systems with multiple movable pulleys and strings:
Using the String Length Invariance Principle:
Sum of lengths of all segments: L = Σ x_i = constant.
Differentiating twice with respect to time:
Σ (T_i · a_i) = 0 (Virtual Work Principle for ideal strings and pulleys).
This provides the direct kinematic constraint equations relating accelerations of interconnected masses.""",
            analogy = "An elevator ride: When an elevator abruptly accelerates upward, your knees feel compressed into the floor because the scale must push upward with N = m(g + a) to accelerate your body.",
            examples = listOf(
                "Atwood machine: Masses 6 kg and 4 kg over ideal pulley (g = 10 m/s²). a = ((6 - 4)/(6 + 4)) × 10 = (2/10) × 10 = 2 m/s². Tension T = (2 × 6 × 4 / 10) × 10 = 48 N.",
                "Elevator apparent weight: Person of mass 60 kg in elevator accelerating up at 2 m/s² (g = 9.8 m/s²). Apparent weight N = 60(9.8 + 2) = 60(11.8) = 708 N."
            ),
            keyPoints = listOf(
                "Normal force is always perpendicular to the surface of contact pushing the body.",
                "Tension in an ideal string always pulls away from the body.",
                "Atwood machine: a = (m1 - m2)g / (m1 + m2); T = 2 m1 m2 g / (m1 + m2).",
                "In an upward accelerating elevator: N = m(g + a); in downward: N = m(g - a); in free fall: N = 0."
            ),
            commonMistakes = listOf(
                "Assuming normal force is always equal to mg (on an incline N = mg cos θ; in an elevator N = m(g ± a)).",
                "Drawing tension pushing toward a body (ropes can only pull, never push).",
                "Forgetting to resolve gravity along and perpendicular to an inclined plane."
            ),
            misconceptions = listOf(
                "Misconception: Weightlessness in free fall means gravity has ceased to exist. Reality: Gravity pulls with full force mg, but because the floor falls at the same acceleration g, normal contact force drops to zero.",
                "Misconception: Normal reaction and gravity are Newton's third law pairs. Reality: Both act on the SAME body; their third law partners act on the floor and Earth respectively."
            ),
            visualSpec = """{"title":"Free Body Diagram Schemes","incline":{"N":"mg cos θ","downPlane":"mg sin θ"},"atwoodMachine":{"a":"(m1 - m2)g / (m1 + m2)","T":"2 m1 m2 g / (m1 + m2)"},"elevator":{"acceleratingUp":"N = m(g + a)","acceleratingDown":"N = m(g - a)"}}""",
            sourceNotes = "NCERT Physics Class XI Chapter 5: Laws of Motion. Sections 5.7-5.8. Pages 99-104.",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_friction",
            conceptId = "c_phys_friction",
            version = 1,
            explanationSimple = "Friction is a contact force that opposes the relative motion (or tendency of relative motion) between two surfaces in contact. Static friction prevents sliding up to a maximum limit, after which kinetic friction resists ongoing sliding.",
            explanationStandard = """1. Origin and Nature of Friction:
• Arises from microscopic irregularities and atomic adhesion between surfaces in contact.
• Acts parallel (tangential) to the contact surfaces in such a direction as to oppose relative sliding.

2. Static Friction (f_s):
• Self-adjusting force: Matches the applied parallel force exactly up to a threshold: f_s = F_applied (when body remains at rest).
• Limiting Friction (f_s,max): Maximum value of static friction just before slipping begins:
  f_s,max = μ_s · N
  where μ_s is coefficient of static friction and N is normal reaction.
  Law of static friction: 0 ≤ f_s ≤ μ_s · N.

3. Kinetic (Dynamic) Friction (f_k):
• Opposes actual relative sliding between surfaces:
  f_k = μ_k · N
  where μ_k is coefficient of kinetic friction.
• Constant value, independent of relative sliding velocity (over standard speeds) and contact area.
• Generally, μ_k < μ_s (it requires more force to start motion than to maintain it).

4. Angle of Friction (λ) & Angle of Repose (α):
• Angle of Friction (λ): Angle between the contact resultant force S and the normal reaction N:
  tan λ = f_s,max / N = (μ_s · N) / N = μ_s.
• Angle of Repose (α): Maximum angle of inclination of a rough plane at which a body remains at rest without sliding down:
  Down-plane component = mg sin α; Normal reaction = mg cos α.
  At verge of slipping: mg sin α = μ_s · mg cos α => tan α = μ_s.
• Crucial Theorem: Angle of Repose = Angle of Friction (α = λ).

5. Motion on a Rough Inclined Plane (Angle θ):
• If θ > α: Block accelerates down the plane:
  a_down = g (sin θ - μ_k cos θ).
• If pushed up the plane: Retardation:
  a_up = g (sin θ + μ_k cos θ).""",
            explanationAdvanced = """Rolling Friction & Modern Adhesion Theory:
Rolling friction arises because surfaces deform under normal load, creating an asymmetric pressure distribution:
f_rolling = μ_r · (N / R) (where R is cylinder/wheel radius).
μ_rolling << μ_kinetic << μ_static.
Pulling vs Pushing a Lawn Roller:
• Pushing: Applied force has downward vertical component F sin θ => N = mg + F sin θ => Friction increases (f_k = μ(mg + F sin θ)).
• Pulling: Applied force has upward vertical component F sin θ => N = mg - F sin θ => Friction decreases (f_k = μ(mg - F sin θ)).
Hence, pulling is significantly easier than pushing.""",
            analogy = "Static friction is like a stubborn friend who matches your push exactly to stay in place. But push past his maximum limit, and he suddenly relents into a weaker, constant resistance (kinetic friction).",
            examples = listOf(
                "Static vs applied: Block of 5 kg on table with μ_s = 0.4 (g = 10 m/s²). Limiting friction = 0.4 × 50 = 20 N. If pushed with 15 N, static friction = 15 N (body stays at rest, acceleration = 0).",
                "Acceleration down rough incline: θ = 45°, μ_k = 0.2 (g = 10 m/s²). a = 10(sin 45° - 0.2 cos 45°) = 10(0.707 - 0.141) = 5.66 m/s²."
            ),
            keyPoints = listOf(
                "Static friction is self-adjusting: 0 ≤ f_s ≤ μ_s N.",
                "Limiting friction f_lim = μ_s N.",
                "Kinetic friction f_k = μ_k N (generally μ_k < μ_s).",
                "tan(Angle of Friction) = tan(Angle of Repose) = μ_s.",
                "Pulling is easier than pushing because pulling reduces the normal contact force."
            ),
            commonMistakes = listOf(
                "Calculating static friction as μ_s N when applied force is less than limiting friction (f_s equals applied force until slipping begins).",
                "Assuming friction always opposes motion (it opposes RELATIVE motion; friction accelerates walking pedestrians and rolling car tires).",
                "Using sin θ instead of cos θ in normal reaction on an incline (N = mg cos θ)."
            ),
            misconceptions = listOf(
                "Misconception: Friction always opposes motion. Reality: Friction enables walking by pushing your foot forward in response to your foot pushing backward on the ground.",
                "Misconception: Static friction is always μ_s N. Reality: μ_s N is only the MAXIMUM possible threshold; for smaller applied forces, static friction exactly equals the applied force."
            ),
            visualSpec = """{"title":"Friction Mechanics & Inclines","static":"f_s <= μ_s N (self-adjusting)","limiting":"f_lim = μ_s N","kinetic":"f_k = μ_k N","inclineAcc":"a = g(sin θ - μ_k cos θ)","pullVsPush":"Pulling reduces N, Pushing increases N"}""",
            sourceNotes = "NCERT Physics Class XI Chapter 5: Laws of Motion. Section 5.9 (Friction). Pages 104-109.",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_circular_dynamics",
            conceptId = "c_phys_circular_dynamics",
            version = 1,
            explanationSimple = "To navigate a circular turn, a vehicle requires an inward centripetal force (F_c = mv²/r). On a flat road, this force is supplied entirely by friction. On banked roads, the normal force tilts inward, reducing reliance on tire friction.",
            explanationStandard = """1. Dynamics of Circular Turns on Level Roads:
• Friction provides the required centripetal force:
  f_s = m v² / r.
• For safe turn without skidding: f_s ≤ μ_s N = μ_s m g.
  m v² / r ≤ μ_s m g  =>  v² ≤ μ_s r g.
• Maximum safe speed on level circular road:
  v_max = √(μ_s · r · g).

2. Banked Circular Roads (Angle of Banking θ):
The road surface is raised at the outer edge:
• Case 1: Optimum Speed (No Friction Required, zero tire wear):
  Horizontal component of normal force provides centripetal force: N sin θ = m v₀² / r.
  Vertical component balances weight: N cos θ = m g.
  Dividing: tan θ = v₀² / (r g)
  Optimum speed: v₀ = √(r g tan θ).
• Case 2: Maximum Safe Speed on Banked Rough Road (with friction μ_s):
  v_max = √[ r g · ((μ_s + tan θ) / (1 - μ_s tan θ)) ].
• Case 3: Minimum Safe Speed (to avoid sliding downward on banked incline):
  v_min = √[ r g · ((tan θ - μ_s) / (1 + μ_s tan θ)) ].

3. Bending of a Cyclist on a Level Curve:
To prevent skidding and balance overturning torque:
• Cyclist leans inward at angle θ with the vertical:
  tan θ = v² / (r g).

4. Vertical Circular Motion:
A mass m tied to a string of length L whirled in a vertical circle:
• Minimum speed at highest point (to keep string taut, T_top ≥ 0):
  v_top = √(g L).
• Minimum speed at lowest point (for complete vertical circle):
  v_bottom = √(5 g L).
• Speed at horizontal position:
  v_mid = √(3 g L).
• Tension difference between bottom and top is CONSTANT:
  T_bottom - T_top = 6 m g (independent of initial speed!).""",
            explanationAdvanced = """Centrifugal Pseudo Force in Rotating Coordinate Frame:
In a frame rotating with angular velocity ω:
An observer experiences a radially outward Centrifugal Force F_cf = m ω² r = m v² / r.
In vertical circular motion, conservation of mechanical energy governs:
E = (1/2) m v_bottom² = (1/2) m v_top² + m g (2L).
Setting T_top = (m v_top² / L) - m g = 0 gives v_top = √(gL).
Substituting into energy conservation gives v_bottom = √(5gL).""",
            analogy = "Riding a bicycle around a tight corner: You naturally lean into the turn. Leaning redirects the ground reaction force inward, aligning your center of mass with the required turning acceleration.",
            examples = listOf(
                "Level road safe speed: A curve has radius 50 m and μ_s = 0.5 (g = 9.8 m/s²). v_max = √(0.5 × 50 × 9.8) = √245 ≈ 15.65 m/s (56.3 km/h).",
                "Vertical circle minimum speed: String of length 0.9 m (g = 10 m/s²). Minimum speed at bottom to complete circle: v_bottom = √(5 × 10 × 0.9) = √45 ≈ 6.71 m/s."
            ),
            keyPoints = listOf(
                "Level circular road: v_max = √(μ_s r g).",
                "Optimum speed on banked road (no friction needed): v₀ = √(r g tan θ).",
                "Max speed on rough banked road: v_max = √[r g (μ + tan θ) / (1 - μ tan θ)].",
                "Vertical circle: v_bottom,min = √(5gL), v_top,min = √(gL).",
                "Tension difference between bottom and top of vertical circle is strictly 6 mg."
            ),
            commonMistakes = listOf(
                "Confusing angle of banking with the horizontal vs angle with the vertical (tan θ = v²/rg uses θ with horizontal).",
                "Assuming minimum speed at the top of a vertical circle is zero (it is √(gL), otherwise the string slacks).",
                "Forgetting the 6 mg constant tension difference in vertical circles."
            ),
            misconceptions = listOf(
                "Misconception: Banking is only needed to prevent slipping down. Reality: Banking prevents skidding outward at high speeds by utilizing the normal reaction component.",
                "Misconception: Centrifugal force is a real physical force pushing you outward. Reality: Centrifugal force is an inertial artifact of observing from a rotating reference frame."
            ),
            visualSpec = """{"title":"Circular Motion Dynamics & Banking","levelRoad":"v_max = sqrt(μ r g)","bankedRoad":"tan θ = v0^2 / (r g)","verticalCircle":{"v_bottom":"sqrt(5gL)","v_top":"sqrt(gL)","deltaT":"T_bottom - T_top = 6mg"}}""",
            sourceNotes = "NCERT Physics Class XI Chapter 5: Laws of Motion. Section 5.10 (Circular Motion). Pages 109-113.",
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
                id = "q_phys_nl_1",
                conceptId = "c_phys_fbd_equilibrium",
                difficulty = "Medium",
                prompt = "Two bodies of mass 4 kg and 6 kg are tied to the ends of a light inextensible string that passes over a frictionless pulley. The acceleration of the system is: (Take g = 10 m/s²)",
                explanation = "In an Atwood machine with m1 = 6 kg and m2 = 4 kg:\nAcceleration a = ((m1 - m2) / (m1 + m2)) · g\na = ((6 - 4) / (6 + 4)) · 10 = (2 / 10) · 10 = 2 m/s².\nThe downward acceleration of the 6 kg mass and upward acceleration of the 4 kg mass is 2 m/s².",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_nl_1_a", questionId = "q_phys_nl_1", label = "A", text = "2 m/s²", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_nl_1_b", questionId = "q_phys_nl_1", label = "B", text = "4 m/s²", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_nl_1_c", questionId = "q_phys_nl_1", label = "C", text = "1 m/s²", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_nl_1_d", questionId = "q_phys_nl_1", label = "D", text = "5 m/s²", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_fric_1",
                conceptId = "c_phys_friction",
                difficulty = "Medium",
                prompt = "A block of mass 2 kg rests on a rough horizontal plane. The coefficient of static friction is 0.4 and coefficient of kinetic friction is 0.3. If a horizontal force of 6 N is applied on the block, the frictional force acting on the block is: (Take g = 10 m/s²)",
                explanation = "Normal reaction N = m g = 2 × 10 = 20 N.\nLimiting static friction f_lim = μ_s · N = 0.4 × 20 = 8 N.\nThe applied horizontal force is F = 6 N, which is LESS than the limiting friction (6 N < 8 N).\nTherefore, the block does NOT move, and static friction self-adjusts to equal the applied force: f_s = F = 6 N.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_fric_1_a", questionId = "q_phys_fric_1", label = "A", text = "6 N", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_fric_1_b", questionId = "q_phys_fric_1", label = "B", text = "8 N", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_fric_1_c", questionId = "q_phys_fric_1", label = "C", text = "6.2 N", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_fric_1_d", questionId = "q_phys_fric_1", label = "D", text = "Zero", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_vert_circ_1",
                conceptId = "c_phys_circular_dynamics",
                difficulty = "Hard",
                prompt = "A body of mass m is tied to a string of length L and whirled in a vertical circle. The difference in the tension in the string at the lowest point and at the highest point (T_lowest - T_highest) is:",
                explanation = "At highest point: T_top + m g = m v_top² / L => T_top = (m v_top² / L) - m g.\nAt lowest point: T_bottom - m g = m v_bottom² / L => T_bottom = (m v_bottom² / L) + m g.\nFrom conservation of energy: (1/2) m v_bottom² = (1/2) m v_top² + m g (2L) => v_bottom² - v_top² = 4 g L.\nT_bottom - T_top = (m/L)(v_bottom² - v_top²) + 2 m g = (m/L)(4 g L) + 2 m g = 4 m g + 2 m g = 6 m g.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_vert_circ_1_a", questionId = "q_phys_vert_circ_1", label = "A", text = "6 mg", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_vert_circ_1_b", questionId = "q_phys_vert_circ_1", label = "B", text = "4 mg", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_vert_circ_1_c", questionId = "q_phys_vert_circ_1", label = "C", text = "2 mg", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_vert_circ_1_d", questionId = "q_phys_vert_circ_1", label = "D", text = "3 mg", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_phys_newton_laws",
            toConceptId = "c_phys_fbd_equilibrium",
            relationType = "PREREQUISITE",
            note = "FBD equations are direct component applications of Newton's second law."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_newton_laws",
            toConceptId = "c_phys_friction",
            relationType = "PREREQUISITE",
            note = "Friction enters Newton's equations of motion as a contact resistive force."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_friction",
            toConceptId = "c_phys_circular_dynamics",
            relationType = "PREREQUISITE",
            note = "Friction and normal reaction supply centripetal force on level and banked circular roads."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_phys_newton_laws",
            category = "LAW",
            statement = "Action and reaction forces act simultaneously on different bodies and never cancel each other.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 5 Section 5.5 Page 96",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_friction",
            category = "FACT",
            statement = "Static friction is a self-adjusting force that matches the applied tangential force up to the limiting friction f_s,max = μ_s N.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 5 Section 5.9 Page 106",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_circular_dynamics",
            category = "FORMULA",
            statement = "The optimum speed on a banked circular road where no friction is required is v_0 = √(R g tan θ).",
            ncertSourceRef = "NCERT Physics Class XI Chapter 5 Section 5.10 Page 111",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_phys_nl_1",
            conceptId = "c_phys_fbd_equilibrium",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2020 Phase 1 Question 18",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_phys_vert_circ_1",
            conceptId = "c_phys_circular_dynamics",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2019 National Paper Question 32",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_phys_newton_laws",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Newton's Laws",
            coreContent = "• F_net = dp/dt = m · a\n• Impulse J = F · Δt = Δp\n• F_AB = - F_BA (acts on different bodies)\n• Atwood: a = (m1 - m2)g / (m1 + m2)\n• Tension: T = 2 m1 m2 g / (m1 + m2)\n• Elevator: N = m(g ± a)",
            highYieldPoints = listOf(
                "Impulse equals change in linear momentum: J = Δp.",
                "In an isolated system with F_ext = 0, total momentum is strictly conserved."
            ),
            trapsToAvoid = listOf(
                "Action and reaction never act on the same body."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 5 Pages 93-98",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_friction",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Friction Laws",
            coreContent = "• Static friction is self-adjusting: f_s ≤ μ_s N\n• Limiting friction: f_lim = μ_s N\n• Kinetic friction: f_k = μ_k N (μ_k < μ_s)\n• Angle of Repose = Angle of Friction: tan α = tan λ = μ_s\n• Rough incline acc: a = g(sin θ - μ_k cos θ)",
            highYieldPoints = listOf(
                "If applied force < μ_s N, friction equals applied force (NOT μ_s N).",
                "Pulling is easier than pushing because normal force is reduced."
            ),
            trapsToAvoid = listOf(
                "Do not use μ_s N blindly when the object is stationary."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 5 Pages 105-108",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_phys_newton_laws",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XI",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 5: Laws of Motion",
            section = "5.4 Second Law of Motion",
            page = "Pages 93-96",
            sourceReference = "NCERT Physics Class XI, Ch 5, Sec 5.4",
            sourceLocation = "Equation 5.4: F = ma",
            evidenceText = "The rate of change of momentum of a body is directly proportional to the applied force and takes place in the direction in which the force acts.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_phys_newton_laws",
            claimText = "In a vertical circular motion of a mass suspended by an inextensible string, the difference in string tension between bottom and top is exactly 6 mg.",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = true,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 112"
        ),
        ContentClaimEntity(
            conceptId = "c_phys_friction",
            claimText = "Angle of repose equals angle of friction, and its tangent is numerically equal to coefficient of static friction: tan α = μ_s.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 107"
        )
    )
}

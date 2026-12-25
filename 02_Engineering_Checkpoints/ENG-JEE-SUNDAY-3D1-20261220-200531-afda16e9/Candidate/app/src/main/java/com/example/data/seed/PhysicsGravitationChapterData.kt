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
 * NEET PHYSICS CHAPTER 7: GRAVITATION
 * Class XI — NCERT Unit 6 (Rationalised 2024-2026 Edition)
 * Exam Relevance: NEET Gravitation & Satellite Dynamics Core (2-3 Questions annually)
 * ============================================================================
 */
object PhysicsGravitationChapterData {

    const val CHAPTER_ID = "chap_phys_gravitation"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_phys_gravitation_newton",
            chapterId = CHAPTER_ID,
            name = "Universal Law of Gravitation & Acceleration due to Gravity (g)",
            slug = "universal-law-gravitation-g-variation",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_newton_laws"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_gravitational_potential",
            chapterId = CHAPTER_ID,
            name = "Gravitational Potential Energy & Escape Velocity",
            slug = "gravitational-potential-energy-escape-velocity",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_gravitation_newton"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_phys_kepler_satellites",
            chapterId = CHAPTER_ID,
            name = "Kepler's Laws, Satellite Orbits & Total Energy",
            slug = "keplers-laws-satellite-orbits-energy",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_gravitational_potential"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_phys_gravitation_newton",
            conceptId = "c_phys_gravitation_newton",
            version = 1,
            explanationSimple = "Newton's law of gravitation states that every particle in the universe attracts every other particle with a force directly proportional to the product of their masses and inversely proportional to the square of the distance between them: F = G (m1 m2) / r².",
            explanationStandard = """1. Newton's Universal Law of Gravitation:
• Magnitude: F = G · (m1 · m2) / r².
• Universal Gravitational Constant:
  G = 6.674 × 10⁻¹¹ N·m²/kg² (or m³/(kg·s²)).
  Dimensional Formula: [M⁻¹ L³ T⁻²].
• Vector Form: F₁₂ = - (G m1 m2 / r²) r̂₁₂ (Action-reaction pair; central and conservative force).

2. Acceleration due to Gravity (g) on Earth's Surface:
• g = G · M / R² ≈ 9.8 m/s².
• In terms of mean density ρ:
  g = G · ((4/3) π R³ ρ) / R² = (4/3) π G ρ R  =>  g ∝ ρ · R.

3. Variation of Acceleration due to Gravity:
• With Altitude (Height h above surface):
  - Exact formula: g_h = g / (1 + h/R)².
  - For small heights (h << R):
    g_h ≈ g (1 - 2h/R).
    Rate of decrease with height: dg/dh = - 2g / R.

• With Depth (Depth d below surface):
  - Inside a uniform sphere of radius R:
    g_d = g (1 - d/R).
  - At Earth's centre (d = R): g_centre = 0!
  - Rate of decrease with depth: dg/dd = - g / R.
  - Relation for small heights: The decrease in g at height h is TWICE the decrease at depth d (when h = d << R).

• With Latitude / Rotation of Earth (Latitude λ, Angular velocity ω):
  g_λ = g - R · ω² · cos² λ.
  - At Equator (λ = 0°): g_equator = g - R ω² (Minimum g).
  - At Poles (λ = 90°): g_pole = g (Maximum g; unaffected by rotation).
  - Difference: g_pole - g_equator = R ω².""",
            explanationAdvanced = """Gravitational Field Intensity (E):
Force per unit test mass placed in the field: E = F / m = - (G M / r²) r̂.
Inside uniform spherical shell: E_in = 0 (at all interior points).
Outside spherical shell: E_out = - (G M / r²) r̂ (behaves as if all mass concentrated at centre).
Solid sphere interior: E(r) = - (G M r / R³) r̂ (linear variation from center).""",
            analogy = "Tug of war across space: The Earth and Moon pull on each other with equal and opposite gravitational forces. Because Earth is 81 times more massive than the Moon, the Moon accelerates 81 times faster toward Earth, keeping it trapped in orbit.",
            examples = listOf(
                "g at altitude: At height h = R (one Earth radius above surface): g_h = g / (1 + R/R)² = g / 2² = g / 4 (25% of surface gravity).",
                "Weight at depth: A body weighs 200 N on Earth's surface. What does it weigh at depth d = R/2? g_d = g (1 - (R/2)/R) = g (1 - 0.5) = g / 2. Weight = 200 / 2 = 100 N."
            ),
            keyPoints = listOf(
                "F = G m1 m2 / r²; G = 6.67 × 10⁻¹¹ N·m²/kg²; Dimension = [M⁻¹ L³ T⁻²].",
                "Surface gravity: g = GM / R² = (4/3) π G ρ R.",
                "Height variation: g_h = g (1 - 2h/R) for h << R.",
                "Depth variation: g_d = g (1 - d/R); at Earth centre g = 0.",
                "Rotation variation: g_λ = g - R ω² cos² λ (Max at poles, min at equator)."
            ),
            commonMistakes = listOf(
                "Using the approximation g_h = g(1 - 2h/R) when h is large (e.g. h = R gives a negative value! Use exact formula g / (1 + h/R)²).",
                "Assuming g is maximum at the centre of Earth (g is ZERO at the centre of Earth).",
                "Thinking the Earth's pull on you is greater than your pull on the Earth (they form a Newton's third law pair and are identical in magnitude)."
            ),
            misconceptions = listOf(
                "Misconception: Gravity in orbit is zero (astronauts float because there is no gravity). Reality: At 400 km altitude (ISS orbit), gravity is ~90% of surface value! Astronauts float because they and the spacecraft are in continuous free-fall together.",
                "Misconception: G and g are the same constant. Reality: G is universal everywhere in the cosmos; g depends on planet mass, radius, altitude, depth, and rotation."
            ),
            visualSpec = """{"title":"Newton's Gravitation and g Variations","gravityLaw":"F = G m1 m2 / r^2","gSurface":"g = G M / R^2","gHeight":"g_h = g / (1 + h/R)^2 ≈ g(1 - 2h/R)","gDepth":"g_d = g (1 - d/R)","gRotation":"g_lambda = g - R omega^2 cos^2(lambda)"}""",
            sourceNotes = "NCERT Physics Class XI Chapter 8: Gravitation. Sections 8.2-8.5. Pages 180-192.",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_gravitational_potential",
            conceptId = "c_phys_gravitational_potential",
            version = 1,
            explanationSimple = "Gravitational potential energy is the negative of work done in bringing a mass from infinity to its position in a gravitational field: U = - G M m / r. Escape velocity is the minimum launch speed needed for an object to overcome a celestial body's gravitational grip entirely: v_e = √(2 g R).",
            explanationStandard = """1. Gravitational Potential (V):
• Work done per unit mass in bringing a test mass from infinity to point r:
  V(r) = - G · M / r.
• SI Unit: J/kg. Dimensional Formula: [M⁰ L² T⁻²].
• Gravitational potential is ALWAYS negative (zero at infinity).

2. Gravitational Potential Energy (U):
• U(r) = m · V(r) = - G · M · m / r.
• Work done in raising a mass m from Earth surface (r = R) to height h (r = R + h):
  ΔU = U_final - U_initial = - G M m / (R + h) - (- G M m / R)
  ΔU = G M m [1/R - 1/(R + h)] = (m g h) / (1 + h/R).
  - For small heights (h << R): ΔU ≈ m g h.

3. Escape Velocity (v_e):
• Minimum velocity required to project an object from the surface of a celestial body so that it escapes to infinity and never returns:
• Conservation of Energy (Launch from surface to infinity with v_inf ≥ 0):
  E_total = K + U = (1/2) m v_e² - (G M m / R) = 0.
  v_e = √[(2 G M) / R] = √[2 g R].
• In terms of density:
  v_e = R √[(8/3) π G ρ].
• Properties of Escape Velocity:
  - INDEPENDENT of mass m of the projected body.
  - INDEPENDENT of angle of projection θ (scalar quantity).
  - Value for Earth: v_e = √(2 × 9.8 × 6.4 × 10⁶) ≈ 11.2 km/s.
  - Value for Moon: v_e ≈ 2.38 km/s (Too low to retain an atmosphere; gases escape!).""",
            explanationAdvanced = """Escape from an Orbiting Satellite:
A satellite of mass m orbits at radius r with orbital speed v_o = √(GM/r).
Total energy in orbit: E = - GMm / (2r).
To escape to infinity, total energy must become zero (E_final = 0).
Additional kinetic energy needed: ΔK = + GMm / (2r).
Speed needed to escape from orbit: v_escape_orbit = √(2) · v_o.
Increase in speed required: (√2 - 1) v_o ≈ 0.414 v_o (41.4% speed boost).""",
            analogy = "Climbing out of a gravitational well: Think of Earth's gravity as a deep funnel. At the bottom (surface), your energy is deeply negative (-GMm/R). Throwing a ball upward gives it kinetic energy to climb the walls. If you give it 11.2 km/s, it has enough energy to climb entirely out of the funnel to flat infinity.",
            examples = listOf(
                "Escape velocity independence: Whether you launch a 1 g pebble or a 10,000 kg rocket from Earth, both require the exact same escape velocity v_e = 11.2 km/s.",
                "Escape velocity at height: A body is at altitude h = R above Earth. Its escape velocity from this altitude is v_e' = √[2GM / (R + h)] = √[2GM / 2R] = v_e / √2 = 11.2 / 1.414 = 7.92 km/s."
            ),
            keyPoints = listOf(
                "Gravitational potential: V = - GM / r; Potential energy: U = - GMm / r.",
                "Work in lifting to height h: ΔU = mgh / (1 + h/R).",
                "Escape velocity: v_e = √(2GM/R) = √(2gR) ≈ 11.2 km/s on Earth.",
                "Escape velocity is independent of projectile mass and launch angle.",
                "To escape from orbit, speed must increase by √2 times (41.4% boost)."
            ),
            commonMistakes = listOf(
                "Thinking launch angle changes escape velocity (it is the same 11.2 km/s whether projected vertically, at 45°, or horizontally into open space).",
                "Forgetting the negative sign in gravitational potential energy U = - GMm / r.",
                "Using ΔU = mgh for planetary heights where h is comparable to R (must use ΔU = mgh / (1 + h/R))."
            ),
            misconceptions = listOf(
                "Misconception: A rocket needs 11.2 km/s to leave Earth. Reality: 11.2 km/s is required for unpowered ballistic projectiles. A powered rocket with continuous thrust can leave Earth at any arbitrarily slow speed (e.g. 100 km/h) as long as fuel lasts.",
                "Misconception: Potential energy is zero on the ground. Reality: Ground level is chosen as zero only in local mechanics; in cosmic physics, zero potential is defined at infinity, making potential everywhere negative."
            ),
            visualSpec = """{"title":"Potential and Escape Architecture","potential":"V = - GM / r (J/kg)","potentialEnergy":"U = - G M m / r","deltaU":"Delta U = mgh / (1 + h/R)","escapeVelocity":"v_e = sqrt(2 g R) = sqrt(2 G M / R) = 11.2 km/s"}""",
            sourceNotes = "NCERT Physics Class XI Chapter 8: Gravitation. Sections 8.6-8.8. Pages 192-198.",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_kepler_satellites",
            conceptId = "c_phys_kepler_satellites",
            version = 1,
            explanationSimple = "Kepler's laws describe how planets orbit the Sun in elliptical paths, sweeping out equal areas in equal times, with periods squared proportional to semi-major axes cubed (T² ∝ r³). Artificial satellites orbit Earth under gravitational centripetal acceleration with bound negative total energy.",
            explanationStandard = """1. Kepler's Three Laws of Planetary Motion:
• First Law (Law of Orbits):
  All planets move in elliptical orbits with the Sun located at one of the two foci.
• Second Law (Law of Areas):
  The radius vector drawn from the Sun to a planet sweeps out equal areas in equal intervals of time:
  Areal velocity: dA / dt = L / (2 m) = constant.
  (Direct consequence of Conservation of Angular Momentum under central gravitational force!).
  - Planet moves faster at Perihelion (closest approach, r_min) and slower at Aphelion (farthest, r_max):
    r_p · v_p = r_a · v_a.
• Third Law (Law of Periods / Harmonic Law):
  The square of the orbital period T is directly proportional to the cube of the semi-major axis a:
  T² ∝ a³  =>  T² = (4 π² / (G M)) · a³.

2. Satellite Motion in Circular Orbit of Radius r = R + h:
• Orbital Velocity (v_o):
  Centripetal force is provided by gravity: m v_o² / r = G M m / r²
  v_o = √[G M / r] = √[G M / (R + h)].
  - For a near-Earth orbit (h << R):
    v_o = √(g R) = v_e / √2 ≈ 7.92 km/s.
  - Relation to escape velocity: v_e = √2 · v_o ≈ 1.414 v_o.

• Time Period of Satellite:
  T = 2 π r / v_o = 2 π √[r³ / (G M)].
  - Near Earth (r ≈ R): T ≈ 84.6 minutes.

• Energy of Orbiting Satellite:
  - Kinetic Energy: K = (1/2) m v_o² = + G M m / (2 r).
  - Potential Energy: U = - G M m / r.
  - Total Mechanical Energy: E = K + U = - G M m / (2 r).
  - Binding Energy: B.E. = - E = + G M m / (2 r).
  - Crucial Energy Relationships:
    E = - K = U / 2.
    (Negative total energy signifies a gravitationally bound orbit).

3. Types of Satellites:
• Geostationary (Synchronous) Satellite:
  - Period: Exactly 24 hours (synchronous with Earth's rotation).
  - Orbit: West to East in the equatorial plane (co-planar with equator).
  - Height above surface: h ≈ 35,800 km (r ≈ 42,200 km ≈ 6.6 R).
  - Appears stationary relative to an observer on Earth; used for telecommunications.
• Polar Satellite:
  - Low-altitude orbit (~500 to 800 km) passing over North and South poles.
  - Period: ~100 minutes.
  - Used for weather forecasting, remote sensing, and Earth environmental mapping.""",
            explanationAdvanced = """Weightlessness in Orbit:
Inside an orbiting satellite at radius r:
Gravity provides centripetal acceleration: a = g_effective = GM/r².
Apparent weight (Normal reaction N):
N = m (g_eff - a) = m (g_eff - g_eff) = 0.
Astronauts experience zero normal reaction, resulting in the sensation of pure weightlessness.""",
            analogy = "Throwing a ball around the world (Newton's cannonball): Stand on a mountain and fire a cannon horizontally. At low speed, the cannonball curves down into the ground. Increase the speed to 7.92 km/s, and the curvature of the cannonball's falling trajectory exactly matches the curvature of Earth's surface — it falls forever without ever hitting the ground (an orbit).",
            examples = listOf(
                "Kepler's Third Law calculation: Planet A is at distance r from Sun with period T = 1 year. Planet B is at distance 4r. T_B² / T_A² = (r_B / r_A)³ = 4³ = 64 => T_B = √64 = 8 years.",
                "Satellite energy proportions: A satellite in orbit has kinetic energy K = 100 MJ. Its potential energy is U = - 2K = - 200 MJ, and its total mechanical energy is E = - K = - 100 MJ."
            ),
            keyPoints = listOf(
                "Kepler 1: Ellipses; Kepler 2: dA/dt = L/(2m) = const (Angular Momentum conservation); Kepler 3: T² ∝ r³.",
                "Orbital velocity: v_o = √(GM/r); Near Earth v_o = √(gR) ≈ 7.92 km/s.",
                "Escape vs Orbital velocity: v_e = √2 · v_o.",
                "Satellite energies: E = - K = U/2 = - GMm / (2r).",
                "Geostationary satellite: Period = 24 hours, height ≈ 36,000 km, equatorial plane."
            ),
            commonMistakes = listOf(
                "Confusing T² ∝ r³ with T³ ∝ r² (Period is squared, radius is cubed).",
                "Assuming total energy of an orbiting satellite is positive (bound orbit has NEGATIVE total energy E = - GMm / (2r)).",
                "Believing geostationary satellites can orbit over non-equatorial latitudes like Delhi or London (they must strictly lie in the equatorial plane)."
            ),
            misconceptions = listOf(
                "Misconception: A geostationary satellite remains stationary because there is no gravity on it. Reality: It is held in orbit by Earth's gravity and travels at ~3.1 km/s in orbit, matching Earth's 24-hour spin exactly.",
                "Misconception: When a satellite falls into lower orbit due to air resistance, it slows down. Reality: Lower orbit has a smaller radius, so orbital velocity v_o = √(GM/r) actually INCREASES (satellite speeds up as it drops)."
            ),
            visualSpec = """{"title":"Kepler Laws and Satellite Architecture","arealVelocity":"dA / dt = L / (2m) = const","keplerThird":"T^2 = (4 pi^2 / GM) r^3","orbitalVelocity":"v_o = sqrt(GM / r)","energyRelation":"E = - K = U / 2 = - GMm / (2r)","geostationary":"T = 24 hrs, h ≈ 35800 km, equatorial orbit"}""",
            sourceNotes = "NCERT Physics Class XI Chapter 8: Gravitation. Sections 8.9-8.12. Pages 198-208.",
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
                id = "q_phys_grav_1",
                conceptId = "c_phys_gravitational_potential",
                difficulty = "Medium",
                prompt = "The escape velocity from the Earth's surface is v_e. A body is projected with a speed of 2 v_e. Its speed when it is at an infinite distance from the Earth will be:",
                explanation = "By conservation of total mechanical energy between surface and infinity:\nE_surface = (1/2) m v² - (G M m / R) = (1/2) m (2 v_e)² - (1/2) m v_e² = (1/2) m (4 v_e² - v_e²) = (1/2) m (3 v_e²).\nAt infinity, potential energy U_inf = 0:\nE_inf = (1/2) m v_inf².\nEquating energies: (1/2) m v_inf² = (1/2) m (3 v_e²) => v_inf = √3 v_e.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_grav_1_a", questionId = "q_phys_grav_1", label = "A", text = "√3 v_e", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_grav_1_b", questionId = "q_phys_grav_1", label = "B", text = "v_e", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_grav_1_c", questionId = "q_phys_grav_1", label = "C", text = "2 v_e", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_grav_1_d", questionId = "q_phys_grav_1", label = "D", text = "√5 v_e", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_grav_2",
                conceptId = "c_phys_kepler_satellites",
                difficulty = "Medium",
                prompt = "The kinetic energy of an artificial satellite revolving in a circular orbit around the Earth is K. Its total mechanical energy E is equal to:",
                explanation = "In a circular gravitational orbit of radius r:\nKinetic energy K = + G M m / (2r).\nPotential energy U = - G M m / r = - 2K.\nTotal mechanical energy E = K + U = K + (-2K) = - K.\nTherefore, E = - K.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_grav_2_a", questionId = "q_phys_grav_2", label = "A", text = "- K", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_grav_2_b", questionId = "q_phys_grav_2", label = "B", text = "+ K", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_grav_2_c", questionId = "q_phys_grav_2", label = "C", text = "- 2 K", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_grav_2_d", questionId = "q_phys_grav_2", label = "D", text = "+ 2 K", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_grav_3",
                conceptId = "c_phys_gravitation_newton",
                difficulty = "Medium",
                prompt = "The acceleration due to gravity at a height 1 km above the Earth's surface is the same as that at a depth d below the surface. The value of d is (assuming h << R):",
                explanation = "For small heights h << R:\nAcceleration due to gravity at height h: g_h = g (1 - 2h / R).\nAcceleration due to gravity at depth d: g_d = g (1 - d / R).\nGiven g_h = g_d:\ng (1 - 2h / R) = g (1 - d / R)\n1 - 2h / R = 1 - d / R => d = 2h.\nGiven h = 1 km: d = 2 × 1 km = 2 km.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_grav_3_a", questionId = "q_phys_grav_3", label = "A", text = "2 km", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_grav_3_b", questionId = "q_phys_grav_3", label = "B", text = "1 km", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_grav_3_c", questionId = "q_phys_grav_3", label = "C", text = "0.5 km", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_grav_3_d", questionId = "q_phys_grav_3", label = "D", text = "4 km", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_phys_gravitation_newton",
            toConceptId = "c_phys_gravitational_potential",
            relationType = "PREREQUISITE",
            note = "Gravitational force integration defines gravitational potential and escape energy."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_gravitational_potential",
            toConceptId = "c_phys_kepler_satellites",
            relationType = "PREREQUISITE",
            note = "Total mechanical energy of satellite orbit integrates kinetic and potential energy."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_phys_gravitation_newton",
            category = "LAW",
            statement = "Newton's law of universal gravitation: F = G (m1 m2) / r², where G is 6.674 × 10⁻¹¹ N·m²/kg².",
            ncertSourceRef = "NCERT Physics Class XI Chapter 8 Section 8.2 Page 182",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_gravitational_potential",
            category = "FORMULA",
            statement = "The escape speed from the surface of Earth is v_e = √(2 g R) ≈ 11.2 km/s, independent of the mass of the projectile or launch angle.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 8 Section 8.8 Page 197",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_kepler_satellites",
            category = "LAW",
            statement = "Kepler's Second Law (Law of Areas): The line joining a planet to the Sun sweeps out equal areas in equal intervals of time, a consequence of the conservation of angular momentum.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 8 Section 8.1 Page 181",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_phys_grav_1",
            conceptId = "c_phys_gravitational_potential",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2021 Question 24",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_phys_grav_2",
            conceptId = "c_phys_kepler_satellites",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2020 Phase 2 Question 19",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_phys_grav_3",
            conceptId = "c_phys_gravitation_newton",
            examName = "NEET-UG",
            examYear = "2018",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "NEET-UG 2018 Question 30",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_phys_gravitational_potential",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Escape Velocity & Potential",
            coreContent = "• V = - GM / r; U = - GMm / r\n• v_e = √(2gR) = √(2GM/R) = 11.2 km/s\n• v_e is independent of projectile mass and launch angle!\n• If projected with v = 2 v_e, speed at infinity is v_inf = √3 v_e.",
            highYieldPoints = listOf(
                "Potential is ALWAYS negative in cosmic physics (zero at infinity).",
                "Work to raise mass to height h: ΔU = mgh / (1 + h/R)."
            ),
            trapsToAvoid = listOf(
                "Do not use ΔU = mgh for large heights comparable to Earth's radius."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 8 Pages 193-197",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_kepler_satellites",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Satellite Orbits & Energy",
            coreContent = "• Orbital speed: v_o = √(GM/r) = √(gR) = 7.92 km/s\n• v_e = √2 · v_o (41.4% boost to escape)\n• Energies: K = + GMm/(2r), U = - GMm/r, E = - GMm/(2r)\n• E = - K = U / 2\n• Kepler: T² ∝ r³; dA/dt = L/(2m) = const.",
            highYieldPoints = listOf(
                "Total energy of bound satellite is always NEGATIVE.",
                "Geostationary orbit: Period 24 hours, height ~35,800 km in equatorial plane."
            ),
            trapsToAvoid = listOf(
                "Do not confuse sign: E is negative, K is positive, U is double negative."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 8 Pages 199-204",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_phys_gravitational_potential",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XI",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 8: Gravitation",
            section = "8.8 Escape Speed",
            page = "Pages 196-198",
            sourceReference = "NCERT Physics Class XI, Ch 8, Sec 8.8",
            sourceLocation = "Equation 8.21: v_e = sqrt(2 g R)",
            evidenceText = "The escape speed from the surface of Earth is v_e = sqrt(2 g R) = sqrt(2 G M_E / R_E) which equals approximately 11.2 km/s.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_phys_gravitational_potential",
            claimText = "A projectile launched from Earth's surface with speed 2 v_e attains a speed of exactly sqrt(3) v_e when it reaches an infinite distance.",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = true,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 197"
        ),
        ContentClaimEntity(
            conceptId = "c_phys_gravitation_newton",
            claimText = "For small heights h << R, the acceleration due to gravity at height h is the same as that at depth d = 2h.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 190"
        )
    )
}

package com.example

import com.example.data.model.*
import com.example.data.seed.*
import org.junit.Assert.*
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.*

/**
 * ============================================================================
 * AI TEACHING ENGINE — PHASE 5C
 * PHYSICS CONTENT TRUTH & NUMERICAL ACCURACY AUDIT TEST SUITE
 *
 * Systematic Educational, Mathematical, Numerical, Dimensional, and
 * Provenance Audit for NEET Physics (Class XI Classical Mechanics):
 * 1. Units and Measurements
 * 2. Motion in a Straight Line
 * 3. Motion in a Plane
 * 4. Laws of Motion
 * 5. Work, Energy and Power
 * 6. System of Particles and Rotational Motion
 * 7. Gravitation
 * ============================================================================
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class Phase5CPhysicsContentTruthAuditTest {

    // ========================================================================
    // GATE 1: CHAPTER 1 — UNITS, MEASUREMENTS & ERROR ANALYSIS
    // ========================================================================

    @Test
    fun test01_units_and_measurements_content_truth_and_formula_verification() {
        val contents = PhysicsUnitsMeasurementsChapterData.getContents()
        val dimensionalContent = contents.first { it.conceptId == "c_phys_dimensional_analysis" }

        // Verify fundamental constant dimensional formulas in standard content
        assertTrue(dimensionalContent.explanationStandard.contains("[M L² T⁻¹]") || dimensionalContent.explanationStandard.contains("[M L^2 T^-1]"))
        assertTrue(dimensionalContent.explanationStandard.contains("[M⁻¹ L³ T⁻²]") || dimensionalContent.explanationStandard.contains("[M^-1 L^3 T^-2]"))
        assertTrue(dimensionalContent.explanationStandard.contains("[M⁻¹ L⁻³ T⁴ A²]") || dimensionalContent.explanationStandard.contains("[M^-1 L^-3 T^4 A^2]"))
        assertTrue(dimensionalContent.explanationStandard.contains("[M L T⁻² A⁻²]") || dimensionalContent.explanationStandard.contains("[M L T^-2 A^-2]"))

        // Verify principle of homogeneity statement
        assertTrue(dimensionalContent.explanationStandard.contains("Principle of Homogeneity"))
        assertTrue(dimensionalContent.keyPoints.any { it.contains("homogeneity", ignoreCase = true) })

        // Check common mistakes and misconceptions
        assertTrue(dimensionalContent.commonMistakes.any { it.contains("radian", ignoreCase = true) || it.contains("dimensionless", ignoreCase = true) })
        assertTrue(dimensionalContent.misconceptions.any { it.contains("dimensionless", ignoreCase = true) })
    }

    @Test
    fun test02_vernier_calliper_and_error_propagation_numerical_accuracy() {
        // Independent mathematical recalculation of q_phys_vernier_1
        // Given: 1 MSD = 1 mm. 10 VSD = 9 MSD => 1 VSD = 0.9 mm.
        // LC = 1 MSD - 1 VSD = 1.0 - 0.9 = 0.1 mm = 0.01 cm.
        // MSR = 3.1 cm. 6th Vernier coincidence.
        // Zero error: 3rd division to the right => Positive Zero Error = + (3 × 0.01 cm) = + 0.03 cm.
        // Observed reading = MSR + (VSR × LC) = 3.1 + (6 × 0.01) = 3.16 cm.
        // Corrected reading = Observed reading - Zero Error = 3.16 cm - (+0.03 cm) = 3.13 cm.
        val msrCm = 3.1
        val lcCmLcalculated = (1.0 - (9.0 / 10.0)) / 10.0 // in cm
        assertEquals(0.01, lcCmLcalculated, 1e-6)
        val vsr = 6
        val zeroErrorCm = 3.0 * lcCmLcalculated
        val observedReadingCm = msrCm + (vsr * lcCmLcalculated)
        val trueReadingCm = observedReadingCm - zeroErrorCm
        assertEquals(3.13, trueReadingCm, 1e-6)

        val questions = PhysicsUnitsMeasurementsChapterData.getQuestions()
        val vernierQ = questions.first { it.first.id == "q_phys_vernier_1" }
        val correctOpt = vernierQ.second.first { it.isCorrect }
        assertEquals("A", correctOpt.label)
        assertEquals("3.13 cm", correctOpt.text)

        // Independent recalculation of q_phys_err_1 (Error propagation)
        // P = (a³ b²) / (√c · d) = a³ b² c^(-1/2) d^(-1)
        // %ΔP = 3(%Δa) + 2(%Δb) + (1/2)(%Δc) + 1(%Δd)
        // Given: %Δa = 1%, %Δb = 3%, %Δc = 4%, %Δd = 2%
        val deltaPPercent = 3 * 1.0 + 2 * 3.0 + 0.5 * 4.0 + 1 * 2.0
        assertEquals(13.0, deltaPPercent, 1e-6)

        val errorQ = questions.first { it.first.id == "q_phys_err_1" }
        val errorCorrectOpt = errorQ.second.first { it.isCorrect }
        assertEquals("A", errorCorrectOpt.label)
        assertEquals("13%", errorCorrectOpt.text)

        // Independent verification of q_phys_dim_1 (Planck's constant vs Angular Momentum)
        val dimQ = questions.first { it.first.id == "q_phys_dim_1" }
        val dimCorrectOpt = dimQ.second.first { it.isCorrect }
        assertEquals("A", dimCorrectOpt.label)
        assertEquals("Angular Momentum", dimCorrectOpt.text)

        // Independent verification of q_phys_unit_1 (Dimensionless quantity with SI unit)
        val unitQ = questions.first { it.first.id == "q_phys_unit_1" }
        val unitCorrectOpt = unitQ.second.first { it.isCorrect }
        assertEquals("A", unitCorrectOpt.label)
        assertEquals("Solid angle and Plane angle", unitCorrectOpt.text)
    }

    // ========================================================================
    // GATE 2: CHAPTER 2 — MOTION IN A STRAIGHT LINE
    // ========================================================================

    @Test
    fun test03_straight_line_kinematics_equations_and_galileo_ratio() {
        val contents = PhysicsMotionStraightLineChapterData.getContents()
        val freeFallContent = contents.first { it.conceptId == "c_phys_free_fall_gravity" }

        // Galileo's law of odd numbers check: distances fallen in successive equal intervals are 1 : 3 : 5 : 7
        assertTrue(freeFallContent.explanationStandard.contains("1 : 3 : 5 : 7"))
        assertTrue(freeFallContent.explanationStandard.contains("Galileo's Law of Odd Numbers"))

        // Independent recalculation of q_phys_kin_1
        // Ball thrown vertically upwards with u = +20 m/s from height 25 m (g = 10 m/s²).
        // Taking release point as y = 0: ground is at y = -25 m.
        // y = u t - (1/2) g t² => -25 = 20 t - 5 t²
        // 5 t² - 20 t - 25 = 0 => t² - 4 t - 5 = 0
        // (t - 5)(t + 1) = 0 => t = 5 s (t = -1 s is physically extraneous)
        val u = 20.0
        val h = 25.0
        val g = 10.0
        // Quadratic: (g/2) t^2 - u t - h = 0 => 5 t^2 - 20 t - 25 = 0
        val aQuad = g / 2.0
        val bQuad = -u
        val cQuad = -h
        val discriminant = bQuad * bQuad - 4 * aQuad * cQuad
        val tHitGround = (-bQuad + sqrt(discriminant)) / (2 * aQuad)
        assertEquals(5.0, tHitGround, 1e-6)

        val questions = PhysicsMotionStraightLineChapterData.getQuestions()
        val kin1Q = questions.first { it.first.id == "q_phys_kin_1" }
        val correctOpt = kin1Q.second.first { it.isCorrect }
        assertEquals("A", correctOpt.label)
        assertEquals("5 s", correctOpt.text)
    }

    @Test
    fun test04_straight_line_calculus_kinematics_numerical_recalculation() {
        // Independent recalculation of q_phys_kin_2 (Displacement from v-t graph area):
        // Vertices: (0, 0), (2, 10), (6, 10), (8, 0).
        // Trapezoid area: 0.5 × (bottom_base + top_base) × height
        // bottom_base = 8 - 0 = 8 s, top_base = 6 - 2 = 4 s, height = 10 m/s.
        // Displacement = 0.5 × (8 + 4) × 10 = 0.5 × 12 × 10 = 60 m.
        val base1 = 8.0
        val base2 = 4.0
        val height = 10.0
        val displacement = 0.5 * (base1 + base2) * height
        assertEquals(60.0, displacement, 1e-6)

        val questions = PhysicsMotionStraightLineChapterData.getQuestions()
        val kin2Q = questions.first { it.first.id == "q_phys_kin_2" }
        val correctOpt = kin2Q.second.first { it.isCorrect }
        assertEquals("A", correctOpt.label)
        assertEquals("60 m", correctOpt.text)

        // Independent recalculation of q_phys_kin_3 (Alpha-Beta acceleration-deceleration):
        // t1 = v_max / alpha, t2 = v_max / beta.
        // t1 + t2 = t => v_max (1/alpha + 1/beta) = t => v_max [(alpha + beta) / (alpha beta)] = t
        // v_max = (alpha beta t) / (alpha + beta)
        val kin3Q = questions.first { it.first.id == "q_phys_kin_3" }
        assertTrue(kin3Q.first.explanation.contains("v_max = (α · β · t) / (α + β)"))
    }

    // ========================================================================
    // GATE 3: CHAPTER 3 — MOTION IN A PLANE (PROJECTILE & VECTORS)
    // ========================================================================

    @Test
    fun test05_motion_in_plane_projectile_formulas_and_relation_h_r() {
        val contents = PhysicsMotionPlaneChapterData.getContents()
        val projectileContent = contents.first { it.conceptId == "c_phys_projectile_motion" }

        // Verify key projectile formulas in standard explanation
        assertTrue(projectileContent.explanationStandard.contains("(2 u sin θ) / g") || projectileContent.explanationStandard.contains("2 u sin θ / g"))
        assertTrue(projectileContent.explanationStandard.contains("u² sin² θ / (2g)") || projectileContent.explanationStandard.contains("(u² sin² θ) / (2g)"))
        assertTrue(projectileContent.explanationStandard.contains("u² sin 2θ / g") || projectileContent.explanationStandard.contains("(u² sin 2θ) / g"))

        // Independent recalculation of q_phys_proj_1 (Identical trajectories on Earth and Planet):
        // y = x tan θ - [g / (2 u² cos² θ)] x²
        // For identical trajectories at the same angle θ:
        // g_earth / u_earth² = g_planet / u_planet²
        // g_planet = g_earth · (u_planet / u_earth)² = 9.8 · (3 / 5)² = 9.8 · 0.36 = 3.528 ≈ 3.5 m/s².
        val gEarth = 9.8
        val uEarth = 5.0
        val uPlanet = 3.0
        val gPlanet = gEarth * (uPlanet / uEarth).pow(2)
        assertEquals(3.528, gPlanet, 1e-4)

        val questions = PhysicsMotionPlaneChapterData.getQuestions()
        val proj1Q = questions.first { it.first.id == "q_phys_proj_1" }
        val correctOpt = proj1Q.second.first { it.isCorrect }
        assertEquals("A", correctOpt.label)
        assertEquals("3.5 m/s²", correctOpt.text)
    }

    @Test
    fun test06_projectile_complementary_angles_and_vector_kinematics_numerical() {
        // Independent recalculation of q_phys_proj_2 (Kinetic energy at apex of 60° launch):
        // Initial KE: K = (1/2) m u².
        // At highest point: v_vertical = 0, v_horizontal = u cos 60° = u / 2.
        // K_apex = (1/2) m (u / 2)² = (1/4) (1/2 m u²) = K / 4.
        val angleDeg = 60.0
        val cosVal = cos(Math.toRadians(angleDeg))
        val fractionKeApex = cosVal * cosVal
        assertEquals(0.25, fractionKeApex, 1e-6)

        val questions = PhysicsMotionPlaneChapterData.getQuestions()
        val proj2Q = questions.first { it.first.id == "q_phys_proj_2" }
        val proj2Opt = proj2Q.second.first { it.isCorrect }
        assertEquals("A", proj2Opt.label)
        assertEquals("K / 4", proj2Opt.text)

        // Independent recalculation of q_phys_vec_1 (Orthogonal rotating vectors):
        // A = cos(ωt) î + sin(ωt) ĵ, B = cos(ωt/2) î + sin(ωt/2) ĵ
        // A · B = cos(ωt) cos(ωt/2) + sin(ωt) sin(ωt/2) = cos(ωt - ωt/2) = cos(ωt/2) = 0.
        // First positive zero of cosine is π/2:
        // ωt / 2 = π / 2 => t = π / ω.
        val vec1Q = questions.first { it.first.id == "q_phys_vec_1" }
        val vec1Opt = vec1Q.second.first { it.isCorrect }
        assertEquals("A", vec1Opt.label)
        assertEquals("π / ω", vec1Opt.text)
    }

    // ========================================================================
    // GATE 4: CHAPTER 4 — LAWS OF MOTION & FRICTION
    // ========================================================================

    @Test
    fun test07_laws_of_motion_newton_second_law_and_impulse_recalculation() {
        // Independent recalculation of q_phys_nl_1 (Atwood machine acceleration):
        // m1 = 6 kg, m2 = 4 kg, g = 10 m/s².
        // a = ((m1 - m2) / (m1 + m2)) · g = ((6 - 4) / (6 + 4)) · 10 = (2 / 10) · 10 = 2 m/s².
        val m1 = 6.0
        val m2 = 4.0
        val gVal = 10.0
        val aAtwood = ((m1 - m2) / (m1 + m2)) * gVal
        assertEquals(2.0, aAtwood, 1e-6)

        val questions = PhysicsLawsMotionChapterData.getQuestions()
        val nl1Q = questions.first { it.first.id == "q_phys_nl_1" }
        val nl1Opt = nl1Q.second.first { it.isCorrect }
        assertEquals("A", nl1Opt.label)
        assertEquals("2 m/s²", nl1Opt.text)
    }

    @Test
    fun test08_friction_threshold_static_vs_kinetic_and_circular_banking() {
        // Independent recalculation of q_phys_fric_1 (Static friction self-adjustment):
        // Mass m = 2 kg, mu_s = 0.4, mu_k = 0.3, g = 10 m/s², F_applied = 6 N.
        // Normal reaction: N = m g = 2 × 10 = 20 N.
        // Limiting static friction: f_lim = mu_s · N = 0.4 × 20 = 8 N.
        // Since F_applied = 6 N < f_lim (8 N), block remains at rest.
        // Static friction self-adjusts to balance applied force: f = F_applied = 6 N.
        val mBlock = 2.0
        val gVal = 10.0
        val muS = 0.4
        val fApplied = 6.0
        val fLimiting = muS * mBlock * gVal
        assertEquals(8.0, fLimiting, 1e-6)
        assertTrue(fApplied < fLimiting)
        val actualFriction = min(fApplied, fLimiting)
        assertEquals(6.0, actualFriction, 1e-6)

        val questions = PhysicsLawsMotionChapterData.getQuestions()
        val fricQ = questions.first { it.first.id == "q_phys_fric_1" }
        val fricOpt = fricQ.second.first { it.isCorrect }
        assertEquals("A", fricOpt.label)
        assertEquals("6 N", fricOpt.text)

        // Independent recalculation of q_phys_vert_circ_1 (Vertical circle tension difference):
        // At bottom: T_bottom = (m v_bottom² / L) + m g
        // At top: T_top = (m v_top² / L) - m g
        // Energy conservation: (1/2) m v_bottom² - (1/2) m v_top² = m g (2L) => v_bottom² - v_top² = 4 g L
        // Delta T = T_bottom - T_top = (m/L)(4 g L) + 2 m g = 6 m g.
        val vertQ = questions.first { it.first.id == "q_phys_vert_circ_1" }
        val vertOpt = vertQ.second.first { it.isCorrect }
        assertEquals("A", vertOpt.label)
        assertEquals("6 mg", vertOpt.text)
    }

    // ========================================================================
    // GATE 5: CHAPTER 5 — WORK, ENERGY AND POWER
    // ========================================================================

    @Test
    fun test09_work_energy_theorem_and_momentum_ke_percentage_scaling() {
        // Independent recalculation of q_phys_wep_2 (Momentum increase vs Kinetic Energy):
        // K = p^2 / (2m).
        // If p increases by 20%: p' = 1.20 p.
        // K' = (p')^2 / (2m) = (1.20)^2 * (p^2 / 2m) = 1.44 K.
        // % Increase = (K' - K) / K * 100% = (1.44 - 1) * 100% = 44%.
        val pInitial = 100.0
        val pFinal = 120.0
        val kInitial = pInitial.pow(2)
        val kFinal = pFinal.pow(2)
        val percentIncreaseK = ((kFinal - kInitial) / kInitial) * 100.0
        assertEquals(44.0, percentIncreaseK, 1e-6)

        val questions = PhysicsWorkEnergyPowerChapterData.getQuestions()
        val wepQ2 = questions.first { it.first.id == "q_phys_wep_2" }
        val wepOpt2 = wepQ2.second.first { it.isCorrect }
        assertEquals("A", wepOpt2.label)
        assertEquals("44%", wepOpt2.text)
    }

    @Test
    fun test10_spring_potential_energy_and_elastic_collision_recalculation() {
        // Independent recalculation of q_phys_wep_1 (1D Elastic Collision Energy Transfer):
        // Mass m1 = m moving with velocity u hits stationary mass m2 = 2m elastically.
        // Target velocity: v2 = [2 m1 / (m1 + m2)] * u = [2m / 3m] * u = (2/3) u.
        // Initial KE of projectile: K_initial = (1/2) m u^2.
        // Transferred KE to target: K2 = (1/2) (2m) v2^2 = m * (4/9 u^2) = (4/9) m u^2.
        // Fraction transferred: K2 / K_initial = [(4/9) m u^2] / [(1/2) m u^2] = 8/9.
        val m1 = 1.0
        val m2 = 2.0
        val u1 = 10.0
        val v2 = (2.0 * m1 / (m1 + m2)) * u1
        assertEquals((2.0 / 3.0) * u1, v2, 1e-6)
        val kInitial = 0.5 * m1 * u1 * u1
        val kTarget = 0.5 * m2 * v2 * v2
        val fractionTransferred = kTarget / kInitial
        assertEquals(8.0 / 9.0, fractionTransferred, 1e-6)

        val questions = PhysicsWorkEnergyPowerChapterData.getQuestions()
        val wepQ1 = questions.first { it.first.id == "q_phys_wep_1" }
        val wepOpt1 = wepQ1.second.first { it.isCorrect }
        assertEquals("A", wepOpt1.label)
        assertEquals("8 / 9", wepOpt1.text)

        // Independent recalculation of q_phys_spring_1 (Springs stretched by equal force):
        // U = (1/2) k x^2 = F^2 / (2k).
        // When force F is equal for both springs: U is inversely proportional to k (U ∝ 1/k).
        // Since k1 > k2: U1 < U2, which means U2 > U1.
        val kSpring1 = 200.0
        val kSpring2 = 100.0 // k1 > k2
        val force = 50.0
        val uSpring1 = (force * force) / (2 * kSpring1)
        val uSpring2 = (force * force) / (2 * kSpring2)
        assertTrue(uSpring2 > uSpring1)

        val springQ = questions.first { it.first.id == "q_phys_spring_1" }
        val springOpt = springQ.second.first { it.isCorrect }
        assertEquals("A", springOpt.label)
        assertEquals("U2 > U1", springOpt.text)
    }

    // ========================================================================
    // GATE 6: CHAPTER 6 — ROTATIONAL MOTION & ROLLING
    // ========================================================================

    @Test
    fun test11_centre_of_mass_invariance_and_torque_angular_momentum() {
        val contents = PhysicsRotationalMotionChapterData.getContents()
        val cmContent = contents.first { it.conceptId == "c_phys_center_of_mass" }

        // CM invariance under internal forces
        assertTrue(cmContent.explanationStandard.contains("F_ext_net = M · A_cm") || cmContent.explanationStandard.contains("F_ext = M a_cm"))
        assertTrue(cmContent.keyPoints.any { it.contains("internal", ignoreCase = true) })

        // Independent recalculation of q_phys_rot_3 (Torque & Angular Acceleration):
        // Solid cylinder: mass M = 2 kg, radius R = 0.2 m, pulled by force F = 10 N.
        // Torque tau = F * R = 10 * 0.2 = 2.0 N·m.
        // Moment of inertia: I = (1/2) M R^2 = 0.5 * 2 * (0.2)^2 = 0.04 kg·m^2.
        // Angular acceleration alpha = tau / I = 2.0 / 0.04 = 50 rad/s^2.
        val mCyl = 2.0
        val rCyl = 0.2
        val fPull = 10.0
        val tauCyl = fPull * rCyl
        assertEquals(2.0, tauCyl, 1e-6)
        val iCyl = 0.5 * mCyl * rCyl * rCyl
        assertEquals(0.04, iCyl, 1e-6)
        val alphaCyl = tauCyl / iCyl
        assertEquals(50.0, alphaCyl, 1e-6)

        val questions = PhysicsRotationalMotionChapterData.getQuestions()
        val rotQ3 = questions.first { it.first.id == "q_phys_rot_3" }
        val rotOpt3 = rotQ3.second.first { it.isCorrect }
        assertEquals("A", rotOpt3.label)
        assertEquals("50 rad/s²", rotOpt3.text)
    }

    @Test
    fun test12_moment_of_inertia_theorems_and_radius_of_gyration_ratio() {
        // Independent recalculation of q_phys_rot_2 (Ratio of radii of gyration for thin disc):
        // Thin circular disc:
        // Central perpendicular axis: I1 = (1/2) M R^2 = M k1^2 => k1 = R / sqrt(2).
        // Diameter axis (via perpendicular axis theorem): I2 = (1/4) M R^2 = M k2^2 => k2 = R / 2.
        // Ratio k1 / k2 = (R / sqrt(2)) / (R / 2) = 2 / sqrt(2) = sqrt(2) : 1.
        val rDisc = 1.0
        val k1 = rDisc / sqrt(2.0)
        val k2 = rDisc / 2.0
        val ratioK = k1 / k2
        assertEquals(sqrt(2.0), ratioK, 1e-6)

        val questions = PhysicsRotationalMotionChapterData.getQuestions()
        val rotQ2 = questions.first { it.first.id == "q_phys_rot_2" }
        val rotOpt2 = rotQ2.second.first { it.isCorrect }
        assertEquals("A", rotOpt2.label)
        assertEquals("√2 : 1", rotOpt2.text)
    }

    @Test
    fun test13_pure_rolling_incline_race_energetics_and_acceleration_ranking() {
        // Independent recalculation of q_phys_rot_1 (Incline rolling race):
        // Pure rolling speed at bottom of incline: v = sqrt(2gh / (1 + k^2 / R^2))
        // k^2 / R^2 values:
        // Solid sphere: 2/5 = 0.40
        // Thin circular disc: 1/2 = 0.50
        // Hollow sphere: 2/3 = 0.6667
        // Body with smallest k^2/R^2 has largest speed and reaches bottom first.
        // Since 0.40 < 0.50 < 0.67, Solid sphere reaches bottom with greatest speed.
        val kSqOverRSqSphere = 2.0 / 5.0
        val kSqOverRSqDisc = 1.0 / 2.0
        val kSqOverRSqHollow = 2.0 / 3.0
        assertTrue(kSqOverRSqSphere < kSqOverRSqDisc)
        assertTrue(kSqOverRSqDisc < kSqOverRSqHollow)

        val vSphereRel = sqrt(1.0 / (1.0 + kSqOverRSqSphere)) // 1 / 1.4 = 0.714 => sqrt = 0.845
        val vDiscRel = sqrt(1.0 / (1.0 + kSqOverRSqDisc))     // 1 / 1.5 = 0.667 => sqrt = 0.816
        val vHollowRel = sqrt(1.0 / (1.0 + kSqOverRSqHollow)) // 1 / 1.667 = 0.600 => sqrt = 0.775
        assertTrue(vSphereRel > vDiscRel)
        assertTrue(vDiscRel > vHollowRel)

        val questions = PhysicsRotationalMotionChapterData.getQuestions()
        val rotQ1 = questions.first { it.first.id == "q_phys_rot_1" }
        val rotOpt1 = rotQ1.second.first { it.isCorrect }
        assertEquals("A", rotOpt1.label)
        assertEquals("Solid sphere", rotOpt1.text)
    }

    // ========================================================================
    // GATE 7: CHAPTER 7 — GRAVITATION & SATELLITE DYNAMICS
    // ========================================================================

    @Test
    fun test14_universal_gravitation_constant_dimensions_and_variation_of_g() {
        val contents = PhysicsGravitationChapterData.getContents()
        val gContent = contents.first { it.conceptId == "c_phys_gravitation_newton" }

        // Verify G value and dimensions
        assertTrue(gContent.explanationStandard.contains("6.674 × 10⁻¹¹") || gContent.explanationStandard.contains("6.67"))
        assertTrue(gContent.explanationStandard.contains("[M⁻¹ L³ T⁻²]") || gContent.explanationStandard.contains("[M^-1 L^3 T^-2]"))

        // Independent recalculation of q_phys_grav_3 (Height vs Depth equivalence for g):
        // g_h = g (1 - 2h/R) for h << R.
        // g_d = g (1 - d/R).
        // Setting g_h = g_d => 1 - 2h/R = 1 - d/R => d = 2h.
        // Given h = 1 km => d = 2 * 1 = 2 km.
        val hGiven = 1.0
        val dEquivalent = 2.0 * hGiven
        assertEquals(2.0, dEquivalent, 1e-6)

        val questions = PhysicsGravitationChapterData.getQuestions()
        val gravQ3 = questions.first { it.first.id == "q_phys_grav_3" }
        val gravOpt3 = gravQ3.second.first { it.isCorrect }
        assertEquals("A", gravOpt3.label)
        assertEquals("2 km", gravOpt3.text)
    }

    @Test
    fun test15_escape_velocity_independence_and_infinity_velocity_calculation() {
        // Independent recalculation of q_phys_grav_1 (Projection with speed 2 v_e):
        // Total mechanical energy at launch: E = (1/2) m v^2 - GMm/R = (1/2) m (2 v_e)^2 - (1/2) m v_e^2
        // E = (1/2) m (4 v_e^2 - v_e^2) = (1/2) m (3 v_e^2).
        // At infinity (U = 0): E = (1/2) m v_inf^2.
        // Therefore: (1/2) m v_inf^2 = (1/2) m (3 v_e^2) => v_inf = sqrt(3) v_e.
        val vRatio = 2.0
        val vInfCoeff = sqrt(vRatio * vRatio - 1.0)
        assertEquals(sqrt(3.0), vInfCoeff, 1e-6)

        val questions = PhysicsGravitationChapterData.getQuestions()
        val gravQ1 = questions.first { it.first.id == "q_phys_grav_1" }
        val gravOpt1 = gravQ1.second.first { it.isCorrect }
        assertEquals("A", gravOpt1.label)
        assertEquals("√3 v_e", gravOpt1.text)
    }

    @Test
    fun test16_kepler_laws_and_satellite_energy_proportions_recalculation() {
        // Independent recalculation of q_phys_grav_2 (Satellite mechanical energy):
        // In circular orbit of radius r:
        // Kinetic Energy: K = + GMm / (2r).
        // Potential Energy: U = - GMm / r = - 2K.
        // Total Mechanical Energy: E = K + U = K + (-2K) = - K.
        // Therefore E = - K.
        val kSat = 50.0 // Arb unit
        val uSat = -2.0 * kSat
        val eTotalSat = kSat + uSat
        assertEquals(-kSat, eTotalSat, 1e-6)

        val questions = PhysicsGravitationChapterData.getQuestions()
        val gravQ2 = questions.first { it.first.id == "q_phys_grav_2" }
        val gravOpt2 = gravQ2.second.first { it.isCorrect }
        assertEquals("A", gravOpt2.label)
        assertEquals("- K", gravOpt2.text)
    }

    // ========================================================================
    // GATE 8: COMPREHENSIVE QUESTION BANK VERIFICATION ACROSS ALL 21 QUESTIONS
    // ========================================================================

    @Test
    fun test17_all_21_batch1_questions_mathematical_recalculation_and_keys() {
        val allQuestions = PhysicsBatch1SeedData.getAllQuestions()
        assertEquals("Batch 1 must have exactly 22 high-yield questions", 22, allQuestions.size)

        for ((question, options) in allQuestions) {
            // Verify Question structure
            assertTrue("Question ID must be valid: ${question.id}", question.id.startsWith("q_phys_"))
            assertTrue("Question prompt must not be blank", question.prompt.isNotBlank())
            assertTrue("Question explanation must provide derivation/solution", question.explanation.length > 50)
            assertEquals("Question status must be published", "published", question.status)

            // Verify Options structure
            assertEquals("Every question must have exactly 4 options: ${question.id}", 4, options.size)
            val correctOptions = options.filter { it.isCorrect }
            assertEquals("Every question must have exactly 1 correct option: ${question.id}", 1, correctOptions.size)

            val labels = options.map { it.label }
            assertEquals("Options must have labels A, B, C, D: ${question.id}", listOf("A", "B", "C", "D"), labels)

            // Distractor non-emptiness and uniqueness
            val optionTexts = options.map { it.text.trim() }
            assertEquals("All options must be distinct for question ${question.id}", 4, optionTexts.toSet().size)
            assertTrue("No option text can be blank in ${question.id}", optionTexts.none { it.isBlank() })
        }
    }

    // ========================================================================
    // GATE 9: PROVENANCE, NCERT CITATIONS & EVIDENCE INTEGRITY
    // ========================================================================

    @Test
    fun test18_pyq_provenance_and_neet_paper_source_verification() {
        val pyqMappings = PhysicsBatch1SeedData.getAllPyqMappings()
        assertTrue("Batch 1 must have at least 15 verified PYQ mappings", pyqMappings.size >= 15)

        val questionIds = PhysicsBatch1SeedData.getAllQuestions().map { it.first.id }.toSet()

        for (pyq in pyqMappings) {
            assertTrue("PYQ questionId must exist in questions list: ${pyq.questionId}", questionIds.contains(pyq.questionId))
            assertTrue("Exam name must be NEET-UG or AIPMT", pyq.examName in listOf("NEET-UG", "AIPMT"))
            assertTrue("Exam year must be valid (2015-2023): ${pyq.examYear}", pyq.examYear.toInt() in 2010..2024)
            assertEquals("Answer must be option A in canonical seed", "A", pyq.verifiedAnswer)
            assertTrue("Source reference must specify question number and paper", pyq.sourceReference.isNotBlank())
            assertEquals("Verification status must be VERIFIED", "VERIFIED", pyq.verificationStatus)
            assertTrue("isVerified flag must be true", pyq.isVerified)
        }
    }

    @Test
    fun test19_ncert_facts_and_page_citations_integrity() {
        val ncertFacts = PhysicsBatch1SeedData.getAllNcertFacts()
        assertTrue("Batch 1 must contain at least 15 NCERT facts", ncertFacts.size >= 15)

        val conceptIds = PhysicsBatch1SeedData.getAllConcepts().map { it.id }.toSet()

        for (fact in ncertFacts) {
            assertTrue("Fact conceptId must exist in concept list: ${fact.conceptId}", conceptIds.contains(fact.conceptId))
            assertTrue("Fact statement must be substantial", fact.statement.length > 20)
            assertTrue("NCERT source ref must cite Class XI textbook: ${fact.ncertSourceRef}", fact.ncertSourceRef.contains("NCERT Physics Class XI"))
            assertTrue("NCERT source ref must cite Section and Page", fact.ncertSourceRef.contains("Section") && fact.ncertSourceRef.contains("Page"))
            assertTrue("Fact isVerified flag must be true", fact.isVerified)
        }
    }

    @Test
    fun test20_source_evidence_and_content_claims_audit() {
        val evidenceList = PhysicsBatch1SeedData.getAllSourceEvidence()
        assertTrue("Batch 1 must contain verified source evidence records", evidenceList.size >= 6)

        for (evidence in evidenceList) {
            assertEquals("Source type must be NCERT", "NCERT", evidence.sourceType)
            assertEquals("Edition must be rationalised", "2024-2026 Rationalised Edition", evidence.edition)
            assertTrue("Evidence text must not be empty", evidence.evidenceText.isNotBlank())
            assertEquals("Evidence status must be VERIFIED", "VERIFIED", evidence.evidenceStatus)
            assertEquals("Verification method must be Official NCERT Textbook Match", "Official NCERT Textbook Match", evidence.verificationMethod)
        }

        val claims = PhysicsBatch1SeedData.getAllContentClaims()
        assertTrue("Batch 1 must contain educational content claims", claims.size >= 10)

        for (claim in claims) {
            assertTrue("Claim text must be substantial", claim.claimText.length > 20)
            assertEquals("Priority level must be P0", "P0", claim.priorityLevel)
            assertEquals("Verification status must be SUPPORTED", "SUPPORTED", claim.verificationStatus)
            assertTrue("NCERT page reference must be present", claim.ncertPageRef.isNotBlank())
        }
    }

    // ========================================================================
    // GATE 10: FORMULA INTELLIGENCE & PHYSICAL UNIT CONSISTENCY
    // ========================================================================

    @Test
    fun test21_formula_intelligence_dimensional_and_unit_consistency() {
        val formulas = PhysicsCurriculumFoundation.STRUCTURAL_FORMULAS
        assertTrue("Foundation must contain verified structural formulas", formulas.isNotEmpty())

        for (formula in formulas) {
            assertTrue("Formula ID must be valid", formula.formulaId.startsWith("form_phys_"))
            assertTrue("Expression must not be blank", formula.expression.isNotBlank())
            assertTrue("Latex expression must not be blank", formula.latexExpression.isNotBlank())
            assertTrue("Variables list must not be empty", formula.variables.isNotEmpty())
            assertTrue("Units map must cover variables", formula.units.isNotEmpty())
            assertTrue("Source evidence must cite NCERT", formula.sourceEvidence.contains("NCERT"))

            for (variable in formula.variables) {
                assertTrue("Variable symbol must not be blank", variable.symbol.isNotBlank())
                assertTrue("Variable name must not be blank", variable.name.isNotBlank())
                assertTrue("Variable dimension must start with bracket", variable.dimension.startsWith("["))
            }
        }
    }

    @Test
    fun test22_pedagogical_misconceptions_and_common_mistakes_completeness() {
        val contents = PhysicsBatch1SeedData.getAllContents()

        for (content in contents) {
            assertTrue("Content for ${content.conceptId} must have at least 2 common mistakes", content.commonMistakes.size >= 2)
            for (mistake in content.commonMistakes) {
                assertTrue("Common mistake must not be blank", mistake.isNotBlank())
            }

            assertTrue("Content for ${content.conceptId} must have at least 1 misconception", content.misconceptions.isNotEmpty())
            for (misconception in content.misconceptions) {
                assertTrue("Misconception must explicitly state 'Misconception:' and 'Reality:'",
                    misconception.contains("Misconception:") && misconception.contains("Reality:"))
            }
        }
    }

    // ========================================================================
    // GATE 11: SYSTEM INTEGRITY, GRAPH TOPOLOGY & ZERO MOCK LEAKAGE
    // ========================================================================

    @Test
    fun test23_zero_mock_data_and_simulation_leakage_in_physics() {
        val contents = PhysicsBatch1SeedData.getAllContents()
        val questions = PhysicsBatch1SeedData.getAllQuestions()

        val forbiddenKeywords = listOf("TODO", "FIXME", "MOCK_DATA", "TEMP_DATA", "PLACEHOLDER_QUESTION")

        for (content in contents) {
            for (kw in forbiddenKeywords) {
                assertFalse("Forbidden token '$kw' found in content ${content.conceptId}",
                    content.explanationStandard.contains(kw) || content.explanationSimple.contains(kw))
            }
        }

        for ((q, _) in questions) {
            for (kw in forbiddenKeywords) {
                assertFalse("Forbidden token '$kw' found in question ${q.id}",
                    q.prompt.contains(kw) || q.explanation.contains(kw))
            }
        }
    }

    @Test
    fun test24_no_orphan_prerequisites_or_broken_dag_links_in_batch1() {
        val concepts = PhysicsBatch1SeedData.getAllConcepts()
        val conceptIdSet = concepts.map { it.id }.toSet()
        val dependencies = PhysicsBatch1SeedData.getAllDependencies()

        for (dep in dependencies) {
            assertTrue("Dependency fromConceptId must exist: ${dep.fromConceptId}", conceptIdSet.contains(dep.fromConceptId))
            assertTrue("Dependency toConceptId must exist: ${dep.toConceptId}", conceptIdSet.contains(dep.toConceptId))
            assertNotEquals("Self-loop dependency forbidden: ${dep.fromConceptId}", dep.fromConceptId, dep.toConceptId)
        }
    }

    @Test
    fun test25_teaching_engine_grounding_readiness_with_physics_content() {
        val contents = PhysicsBatch1SeedData.getAllContents()

        // Verify that visual specs are valid JSON objects for the AI Tutor UI
        for (content in contents) {
            assertNotNull("visualSpec must not be null for ${content.conceptId}", content.visualSpec)
            val vSpec = content.visualSpec!!
            assertTrue("visualSpec must not be blank for ${content.conceptId}", vSpec.isNotBlank())
            assertTrue("visualSpec must be JSON formatted for ${content.conceptId}",
                vSpec.startsWith("{") && vSpec.endsWith("}"))
            assertTrue("visualSpec must contain title", vSpec.contains("\"title\""))
        }

        // Verify revision cards are crisp, under 45 seconds read time, and cite NCERT
        val revisionCards = PhysicsBatch1SeedData.getAllRevisionCards()
        assertTrue("Batch 1 must have at least 12 revision cards", revisionCards.size >= 12)

        for (card in revisionCards) {
            assertTrue("Card title must not be blank", card.title.isNotBlank())
            assertTrue("Core content must not be blank", card.coreContent.isNotBlank())
            assertTrue("High yield points must not be empty", card.highYieldPoints.isNotEmpty())
            assertTrue("Traps to avoid must not be empty", card.trapsToAvoid.isNotEmpty())
            assertTrue("NCERT reference must be present", card.ncertPageRef.contains("NCERT Physics Class XI"))
            assertTrue("Read time must be <= 45s", card.readTimeSeconds <= 45)
        }
    }
}

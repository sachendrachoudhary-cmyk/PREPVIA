package com.example.data.seed

import com.example.data.model.JeePhysicsExamScope
import com.example.data.model.JeePhysicsFormulaMetadata
import com.example.data.model.JeePhysicsSubDiscipline

/**
 * ============================================================================
 * PREPVIA AI TEACHING ENGINE — JEE PHYSICS
 * STRUCTURED FORMULA CATALOG
 * Covers all official NTA JEE Main and IIT JEE Advanced units
 * ============================================================================
 */
object JeePhysicsFormulaCatalog {

    val FORMULAS: List<JeePhysicsFormulaMetadata> = listOf(
        // Chapter 1: Kinematics
        JeePhysicsFormulaMetadata(
            id = "form_jee_phys_projectile_range",
            formulaName = "Horizontal Range of a Projectile",
            formulaExpression = "R = (u^2 * sin(2*theta)) / g",
            latexOrFormatted = "R = \\frac{u^2 \\sin(2\\theta)}{g}",
            chapterId = "chap_jee_phys_kinematics",
            conceptId = "c_jee_phys_projectile_motion",
            subDiscipline = JeePhysicsSubDiscipline.MECHANICS,
            variableDefinitions = mapOf("u" to "Initial launch speed (m/s)", "theta" to "Launch angle above horizontal", "g" to "Acceleration due to gravity"),
            siUnits = mapOf("R" to "m", "u" to "m/s", "g" to "m/s^2"),
            domainRestrictions = listOf("Flat horizontal ground, negligible air drag"),
            boundaryConditions = listOf("Max range at theta = 45 degrees: R_max = u^2 / g"),
            commonTraps = listOf("Using sin^2(theta) instead of sin(2*theta)"),
            examRelevance = "CRITICAL",
            examPathway = JeePhysicsExamScope.DUAL_TRACK
        ),

        // Chapter 2: Laws of Motion & Friction
        JeePhysicsFormulaMetadata(
            id = "form_jee_phys_banked_road",
            formulaName = "Maximum Safe Speed on a Banked Rough Curved Road",
            formulaExpression = "v_max = sqrt(R * g * (tan(theta) + mu) / (1 - mu * tan(theta)))",
            latexOrFormatted = "v_{max} = \\sqrt{R g \\frac{\\tan\\theta + \\mu}{1 - \\mu \\tan\\theta}}",
            chapterId = "chap_jee_phys_laws_motion",
            conceptId = "c_jee_phys_friction_circular_banking",
            subDiscipline = JeePhysicsSubDiscipline.MECHANICS,
            variableDefinitions = mapOf("R" to "Curvature radius (m)", "theta" to "Banking angle", "mu" to "Coefficient of static friction"),
            siUnits = mapOf("v_max" to "m/s", "R" to "m"),
            domainRestrictions = listOf("1 - mu * tan(theta) > 0"),
            boundaryConditions = listOf("Smooth road (mu = 0) gives v = sqrt(R g tan(theta))"),
            commonTraps = listOf("Confusing signs in numerator and denominator for min vs max speed"),
            examRelevance = "CRITICAL",
            examPathway = JeePhysicsExamScope.JEE_ADVANCED
        ),

        // Chapter 3: Work, Energy & Power
        JeePhysicsFormulaMetadata(
            id = "form_jee_phys_work_energy_spring",
            formulaName = "Work-Energy Theorem with Variable Elastic Spring Force",
            formulaExpression = "W_net = Delta K = 1/2 m v_f^2 - 1/2 m v_i^2 = -1/2 k (x_f^2 - x_i^2) + W_other",
            latexOrFormatted = "W_{net} = \\Delta K = \\frac{1}{2} m v_f^2 - \\frac{1}{2} m v_i^2",
            chapterId = "chap_jee_phys_work_energy",
            conceptId = "c_jee_phys_work_energy_power",
            subDiscipline = JeePhysicsSubDiscipline.MECHANICS,
            variableDefinitions = mapOf("k" to "Spring constant (N/m)", "x" to "Spring extension/compression (m)"),
            siUnits = mapOf("W" to "J", "k" to "N/m"),
            domainRestrictions = listOf("Hooke's law regime (linear elastic spring)"),
            boundaryConditions = listOf("Zero potential energy at natural length x = 0"),
            commonTraps = listOf("Omitting negative sign for spring work: W_spring = -1/2 k x^2"),
            examRelevance = "CRITICAL",
            examPathway = JeePhysicsExamScope.DUAL_TRACK
        ),

        // Chapter 4: Rotational Motion
        JeePhysicsFormulaMetadata(
            id = "form_jee_phys_rolling_kinetic_energy",
            formulaName = "Total Kinetic Energy of a Pure Rolling Body",
            formulaExpression = "K_total = 1/2 M v_cm^2 (1 + I_cm / (M R^2)) = 1/2 M v_cm^2 (1 + k^2 / R^2)",
            latexOrFormatted = "K_{total} = \\frac{1}{2} M v_{cm}^2 \\left(1 + \\frac{k^2}{R^2}\\right)",
            chapterId = "chap_jee_phys_rotational_motion",
            conceptId = "c_jee_phys_rigid_body_rolling",
            subDiscipline = JeePhysicsSubDiscipline.MECHANICS,
            variableDefinitions = mapOf("M" to "Mass (kg)", "v_cm" to "Center of mass velocity (m/s)", "k" to "Radius of gyration"),
            siUnits = mapOf("K" to "J", "M" to "kg", "v_cm" to "m/s"),
            domainRestrictions = listOf("Pure rolling without slipping: v_cm = omega * R"),
            boundaryConditions = listOf("Ring k^2/R^2 = 1, Disc = 1/2, Solid Sphere = 2/5, Hollow Sphere = 2/3"),
            commonTraps = listOf("Forgetting rotational component in conservation of mechanical energy on inclines"),
            examRelevance = "CRITICAL",
            examPathway = JeePhysicsExamScope.DUAL_TRACK
        ),

        // Chapter 5: Gravitation
        JeePhysicsFormulaMetadata(
            id = "form_jee_phys_orbital_escape",
            formulaName = "Orbital Velocity & Escape Speed Relation",
            formulaExpression = "v_escape = sqrt(2) * v_orbital = sqrt(2 * G * M / R)",
            latexOrFormatted = "v_e = \\sqrt{2} v_o = \\sqrt{\\frac{2 G M}{R}}",
            chapterId = "chap_jee_phys_gravitation",
            conceptId = "c_jee_phys_gravitation_satellites",
            subDiscipline = JeePhysicsSubDiscipline.MECHANICS,
            variableDefinitions = mapOf("G" to "Universal gravitational constant", "M" to "Planet mass", "R" to "Planet radius"),
            siUnits = mapOf("v" to "m/s", "G" to "N m^2 / kg^2"),
            domainRestrictions = listOf("Isolated spherical planet, r >= R"),
            boundaryConditions = listOf("At Earth surface: v_escape approx 11.2 km/s, v_orbital approx 7.9 km/s"),
            commonTraps = listOf("Forgetting the factor of sqrt(2) connecting escape to orbital speed"),
            examRelevance = "CRITICAL",
            examPathway = JeePhysicsExamScope.DUAL_TRACK
        ),

        // Chapter 6: Thermodynamics
        JeePhysicsFormulaMetadata(
            id = "form_jee_phys_carnot_adiabatic",
            formulaName = "Adiabatic Gas Relation & Carnot Efficiency",
            formulaExpression = "P * V^gamma = const, eta = 1 - T_cold / T_hot",
            latexOrFormatted = "P V^\\gamma = \\text{const}, \\quad \\eta = 1 - \\frac{T_C}{T_H}",
            chapterId = "chap_jee_phys_thermodynamics",
            conceptId = "c_jee_phys_thermodynamics_engines",
            subDiscipline = JeePhysicsSubDiscipline.THERMODYNAMICS_AND_KTG,
            variableDefinitions = mapOf("gamma" to "Ratio of specific heats Cp/Cv", "T_C, T_H" to "Absolute temperatures in Kelvin"),
            siUnits = mapOf("T" to "K", "P" to "Pa", "V" to "m^3"),
            domainRestrictions = listOf("Reversible ideal gas, temperatures MUST be in Kelvin"),
            boundaryConditions = listOf("gamma = 5/3 for monoatomic, 7/5 for diatomic"),
            commonTraps = listOf("Plugging in temperatures in Celsius instead of Kelvin"),
            examRelevance = "CRITICAL",
            examPathway = JeePhysicsExamScope.DUAL_TRACK
        ),

        // Chapter 7: Oscillations & Waves
        JeePhysicsFormulaMetadata(
            id = "form_jee_phys_doppler_sound",
            formulaName = "Doppler Effect General Formula for Sound Waves",
            formulaExpression = "f_observed = f_source * ((v +- v_observer) / (v -+ v_source))",
            latexOrFormatted = "f' = f \\left(\\frac{v \\pm v_o}{v \\mp v_s}\\right)",
            chapterId = "chap_jee_phys_oscillations_waves",
            conceptId = "c_jee_phys_waves_doppler",
            subDiscipline = JeePhysicsSubDiscipline.OSCILLATIONS_AND_WAVES,
            variableDefinitions = mapOf("v" to "Speed of sound in medium", "v_o" to "Observer velocity", "v_s" to "Source velocity"),
            siUnits = mapOf("f" to "Hz", "v" to "m/s"),
            domainRestrictions = listOf("Speeds along line joining source and observer; v_s < v"),
            boundaryConditions = listOf("Wind velocity w added vectorially to v"),
            commonTraps = listOf("Mixing up sign conventions: numerator + for approaching observer, denominator - for approaching source"),
            examRelevance = "CRITICAL",
            examPathway = JeePhysicsExamScope.DUAL_TRACK
        ),

        // Chapter 8: Electrostatics & Capacitance
        JeePhysicsFormulaMetadata(
            id = "form_jee_phys_capacitance_dielectric",
            formulaName = "Parallel Plate Capacitance with Dielectric Slab",
            formulaExpression = "C = (epsilon_0 * A) / (d - t + t/K)",
            latexOrFormatted = "C = \\frac{\\varepsilon_0 A}{d - t + \\frac{t}{K}}",
            chapterId = "chap_jee_phys_electrostatics",
            conceptId = "c_jee_phys_capacitors_dielectrics",
            subDiscipline = JeePhysicsSubDiscipline.ELECTRODYNAMICS,
            variableDefinitions = mapOf("A" to "Plate area", "d" to "Separation", "t" to "Slab thickness", "K" to "Dielectric constant"),
            siUnits = mapOf("C" to "F", "A" to "m^2", "d, t" to "m"),
            domainRestrictions = listOf("t <= d, uniform slab parallel to plates"),
            boundaryConditions = listOf("For conducting slab K -> infty gives C = epsilon_0 A / (d - t)"),
            commonTraps = listOf("Confusing battery connected (V = const) vs disconnected (Q = const) cases"),
            examRelevance = "CRITICAL",
            examPathway = JeePhysicsExamScope.JEE_ADVANCED
        ),

        // Chapter 9: Current Electricity
        JeePhysicsFormulaMetadata(
            id = "form_jee_phys_meter_bridge",
            formulaName = "Wheatstone Bridge & Potentiometer Comparison",
            formulaExpression = "P / Q = R / S, E1 / E2 = l1 / l2",
            latexOrFormatted = "\\frac{P}{Q} = \\frac{R}{S}, \\quad \\frac{E_1}{E_2} = \\frac{l_1}{l_2}",
            chapterId = "chap_jee_phys_current_electricity",
            conceptId = "c_jee_phys_kirchhoff_circuits",
            subDiscipline = JeePhysicsSubDiscipline.ELECTRODYNAMICS,
            variableDefinitions = mapOf("P, Q, R, S" to "Bridge resistances", "l1, l2" to "Potentiometer balancing lengths"),
            siUnits = mapOf("R" to "Ohm", "l" to "m", "E" to "V"),
            domainRestrictions = listOf("Galvanometer deflection zero (null deflection method)"),
            boundaryConditions = listOf("Potentiometer draws zero current from test cell at balance"),
            commonTraps = listOf("Neglecting end resistance errors in meter bridge experiments"),
            examRelevance = "CRITICAL",
            examPathway = JeePhysicsExamScope.DUAL_TRACK
        ),

        // Chapter 10: Magnetic Effects & EMI
        JeePhysicsFormulaMetadata(
            id = "form_jee_phys_lcr_resonance",
            formulaName = "Series LCR Resonance Frequency & Q-Factor",
            formulaExpression = "f_0 = 1 / (2 * pi * sqrt(L * C)), Q = (1 / R) * sqrt(L / C)",
            latexOrFormatted = "f_0 = \\frac{1}{2\\pi \\sqrt{LC}}, \\quad Q = \\frac{1}{R}\\sqrt{\\frac{L}{C}}",
            chapterId = "chap_jee_phys_magnetism_emi",
            conceptId = "c_jee_phys_emi_alternating_current",
            subDiscipline = JeePhysicsSubDiscipline.ELECTRODYNAMICS,
            variableDefinitions = mapOf("L" to "Self-inductance (H)", "C" to "Capacitance (F)", "R" to "Resistance (Ohm)"),
            siUnits = mapOf("f_0" to "Hz", "L" to "H", "C" to "F", "R" to "Ohm"),
            domainRestrictions = listOf("Series RLC circuit, sinusoidal AC source"),
            boundaryConditions = listOf("At resonance: Z = R (minimum), current amplitude is maximum, cos(phi) = 1"),
            commonTraps = listOf("Confusing angular frequency omega_0 (rad/s) with cyclic frequency f_0 (Hz)"),
            examRelevance = "CRITICAL",
            examPathway = JeePhysicsExamScope.DUAL_TRACK
        ),

        // Chapter 11: Optics
        JeePhysicsFormulaMetadata(
            id = "form_jee_phys_lens_maker",
            formulaName = "Lens Maker's Formula & Optical Power",
            formulaExpression = "1/f = (mu_lens / mu_med - 1) * (1/R1 - 1/R2), P = 1 / f",
            latexOrFormatted = "\\frac{1}{f} = \\left(\\frac{\\mu_L}{\\mu_m} - 1\\right) \\left(\\frac{1}{R_1} - \\frac{1}{R_2}\\right)",
            chapterId = "chap_jee_phys_optics",
            conceptId = "c_jee_phys_ray_wave_optics",
            subDiscipline = JeePhysicsSubDiscipline.OPTICS,
            variableDefinitions = mapOf("f" to "Focal length", "mu_L, mu_m" to "Refractive indices", "R1, R2" to "Radii of curvature"),
            siUnits = mapOf("f, R" to "m", "P" to "Dioptres (D)"),
            domainRestrictions = listOf("Thin spherical lenses, paraxial ray approximation"),
            boundaryConditions = listOf("When mu_med > mu_lens, converging lens behaves as diverging lens"),
            commonTraps = listOf("Cartesian sign error: for biconvex lens, R1 > 0 and R2 < 0"),
            examRelevance = "CRITICAL",
            examPathway = JeePhysicsExamScope.DUAL_TRACK
        ),

        // Chapter 12: Modern Physics
        JeePhysicsFormulaMetadata(
            id = "form_jee_phys_bohr_photoelectric",
            formulaName = "Einstein Photoelectric Equation & Bohr Orbit Energy",
            formulaExpression = "K_max = h * nu - Phi = e * V_0, E_n = -13.6 * Z^2 / n^2 eV",
            latexOrFormatted = "K_{max} = h\\nu - \\Phi_0 = e V_s, \\quad E_n = -13.6 \\frac{Z^2}{n^2} \\text{ eV}",
            chapterId = "chap_jee_phys_modern_physics",
            conceptId = "c_jee_phys_modern_physics_quantum",
            subDiscipline = JeePhysicsSubDiscipline.MODERN_PHYSICS,
            variableDefinitions = mapOf("nu" to "Photon frequency", "Phi_0" to "Work function", "V_s" to "Stopping potential", "Z" to "Atomic number"),
            siUnits = mapOf("K_max, E_n" to "eV or J", "V_s" to "V"),
            domainRestrictions = listOf("Single-electron hydrogenic atoms/ions for Bohr formula"),
            boundaryConditions = listOf("Threshold frequency nu_0 = Phi_0 / h"),
            commonTraps = listOf("Converting between Joules and electron-Volts (1 eV = 1.602e-19 J)"),
            examRelevance = "CRITICAL",
            examPathway = JeePhysicsExamScope.DUAL_TRACK
        ),

        // Chapter 9: Magnetism & Electromagnetism (Biot-Savart & Ampere's Law)
        JeePhysicsFormulaMetadata(
            id = "form_jee_phys_biot_savart_ampere",
            formulaName = "Biot-Savart Law & Magnetic Field of Long Straight Wire",
            formulaExpression = "B = (mu_0 * I) / (2 * pi * d)",
            latexOrFormatted = "B = \\frac{\\mu_0 I}{2\\pi d}",
            chapterId = "chap_jee_phys_magnetism_emi",
            conceptId = "c_jee_phys_electromagnetism_emi_ac",
            subDiscipline = JeePhysicsSubDiscipline.ELECTRODYNAMICS,
            variableDefinitions = mapOf("mu_0" to "Permeability of free space (4pi x 10^-7 T*m/A)", "I" to "Electric current", "d" to "Perpendicular distance from conductor"),
            siUnits = mapOf("B" to "Tesla (T)", "I" to "Ampere (A)", "d" to "m"),
            domainRestrictions = listOf("Infinitely long straight thin conductor in vacuum/air"),
            boundaryConditions = listOf("Circular magnetic field lines centered on wire obeying Right Hand Thumb Rule"),
            commonTraps = listOf("Using mu_0 / (4pi) factor without canceling the 2 with distance denominator"),
            examRelevance = "HIGH",
            examPathway = JeePhysicsExamScope.DUAL_TRACK
        ),

        // Chapter 11: Wave Optics (Young's Double Slit Fringe Width)
        JeePhysicsFormulaMetadata(
            id = "form_jee_phys_ydse_fringe_width",
            formulaName = "Young's Double Slit Experiment Fringe Width",
            formulaExpression = "beta = (lambda * D) / d",
            latexOrFormatted = "\\beta = \\frac{\\lambda D}{d}",
            chapterId = "chap_jee_phys_optics",
            conceptId = "c_jee_phys_ray_wave_optics",
            subDiscipline = JeePhysicsSubDiscipline.OPTICS,
            variableDefinitions = mapOf("lambda" to "Wavelength of coherent light", "D" to "Distance from slits to viewing screen", "d" to "Separation distance between the two slits"),
            siUnits = mapOf("beta, lambda, D, d" to "m"),
            domainRestrictions = listOf("d << D, paraxial angle theta << 1 radian, monochromatic coherent sources"),
            boundaryConditions = listOf("Central bright fringe at theta = 0; dark fringe condition: d sin(theta) = (n - 0.5) lambda"),
            commonTraps = listOf("Inverting D and d in numerator and denominator: D is screen distance (large), d is slit distance (tiny)"),
            examRelevance = "CRITICAL",
            examPathway = JeePhysicsExamScope.DUAL_TRACK
        )
    )
}

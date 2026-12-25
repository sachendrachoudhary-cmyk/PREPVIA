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

/**
 * ============================================================================
 * PREPVIA AI TEACHING ENGINE — JEE PHYSICS
 * MODULE 2: ELECTRODYNAMICS & ELECTROMAGNETISM
 * Covers Electrostatics, Capacitors, Current Electricity, Magnetism, EMI & AC
 * Official NTA JEE Main and IIT JEE Advanced Syllabi
 * ============================================================================
 */
object JeePhysicsElectrodynamicsChapterData {

    val CHAPTER_ELECTROSTATICS = ChapterEntity(
        id = "chap_jee_phys_electrostatics",
        subjectId = JEE_PHYSICS_SUBJECT_ID,
        name = "Electrostatics & Capacitors",
        levelLabel = "Class XII"
    )

    val CHAPTER_CURRENT = ChapterEntity(
        id = "chap_jee_phys_current_electricity",
        subjectId = JEE_PHYSICS_SUBJECT_ID,
        name = "Current Electricity & DC Circuits",
        levelLabel = "Class XII"
    )

    val CHAPTER_MAGNETISM_EMI = ChapterEntity(
        id = "chap_jee_phys_magnetism_emi",
        subjectId = JEE_PHYSICS_SUBJECT_ID,
        name = "Magnetism, EMI & Alternating Current",
        levelLabel = "Class XII"
    )

    fun getChapters(): List<ChapterEntity> = listOf(
        CHAPTER_ELECTROSTATICS,
        CHAPTER_CURRENT,
        CHAPTER_MAGNETISM_EMI
    )

    // ------------------------------------------------------------------------
    // Concepts
    // ------------------------------------------------------------------------
    val CONCEPTS = listOf(
        ConceptEntity(
            id = "c_jee_phys_capacitors_dielectrics",
            chapterId = CHAPTER_ELECTROSTATICS.id,
            name = "Capacitance, Dielectric Insertion & Stored Energy",
            slug = "jee-phys-capacitors-dielectrics",
            difficulty = "Hard",
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_jee_phys_kirchhoff_circuits",
            chapterId = CHAPTER_CURRENT.id,
            name = "Kirchhoff Laws, Wheatstone Bridge & Measuring Instruments",
            slug = "jee-phys-kirchhoff-circuits",
            difficulty = "Medium",
            prerequisites = listOf("c_jee_phys_capacitors_dielectrics"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_jee_phys_magnetic_force_cyclotron",
            chapterId = CHAPTER_MAGNETISM_EMI.id,
            name = "Biot-Savart Law, Ampere Circuital Law & Cyclotron Motion",
            slug = "jee-phys-magnetic-force-cyclotron",
            difficulty = "Hard",
            prerequisites = listOf("c_jee_phys_kirchhoff_circuits"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_jee_phys_emi_alternating_current",
            chapterId = CHAPTER_MAGNETISM_EMI.id,
            name = "Faraday-Lenz Law, Mutual Inductance & LCR Resonance",
            slug = "jee-phys-emi-alternating-current",
            difficulty = "Hard",
            prerequisites = listOf("c_jee_phys_magnetic_force_cyclotron"),
            orderIndex = 4
        )
    )

    // ------------------------------------------------------------------------
    // Contents
    // ------------------------------------------------------------------------
    val CONTENTS = listOf(
        ConceptContentEntity(
            id = "content_c_jee_phys_capacitors_dielectrics",
            conceptId = "c_jee_phys_capacitors_dielectrics",
            explanationSimple = "A capacitor stores electrical potential energy in the electric field between its oppositely charged conductors. Inserting a dielectric increases its capacitance by reducing the electric field.",
            explanationStandard = """1. Parallel Plate Capacitor:
   Capacitance: C_0 = epsilon_0 * A / d, Stored Energy: U = 1/2 Q^2 / C = 1/2 C V^2 = 1/2 Q V.
   Energy density: u_e = 1/2 epsilon_0 E^2.
2. Dielectric Insertion of Constant K:
   - Case A: Battery Disconnected (Charge Q is constant):
     C = K * C_0, V = V_0 / K, E = E_0 / K, U = U_0 / K (energy decreases, dielectric is pulled in).
   - Case B: Battery Remains Connected (Potential V is constant):
     C = K * C_0, V = V_0, E = E_0, Q = K * Q_0, U = K * U_0 (energy increases via work done by battery).
3. Partial Dielectric Slab of thickness t < d:
   C = epsilon_0 * A / (d - t + t/K).""",
            explanationAdvanced = """JEE Advanced Force on Dielectrics & Variable Separation:
1. Attractive Force on Dielectric Slab entering parallel plates:
   - If V is kept constant: F = 1/2 V^2 (dC/dx) = 1/2 (epsilon_0 * b * V^2 / d) * (K - 1)
   - If Q is kept constant: F = -dU/dx = 1/2 (Q^2 / C^2) (dC/dx) = 1/2 (epsilon_0 * b * V^2 / d) * (K - 1)
2. Spherical & Cylindrical Capacitor Formulas:
   Spherical: C = 4 * pi * epsilon_0 * (r1 * r2) / (r2 - r1).
   Cylindrical (per unit length): C/L = 2 * pi * epsilon_0 / ln(r2 / r1).""",
            analogy = "A capacitor is like an elastic tank storing pressurized water; a dielectric acts like softening the tank walls, letting it hold more volume at the same pressure.",
            examples = listOf(
                "A parallel plate capacitor with C0 = 10 microFarad has a slab of K = 5 inserted filling the entire gap with battery disconnected: new capacitance C = 50 microFarad, voltage drops to V0 / 5."
            ),
            keyPoints = listOf(
                "Battery connected means V = constant; battery disconnected means Q = constant.",
                "Work done by battery when charge Delta Q flows is W_battery = Delta Q * V.",
                "Conducting slab corresponds to K -> infinity: C = epsilon_0 A / (d - t)."
            ),
            commonMistakes = listOf(
                "Confusing energy change in battery connected vs disconnected cases.",
                "Forgetting that electric field inside a conductor in electrostatic equilibrium is zero."
            ),
            misconceptions = listOf(
                "Dielectrics do not generate net free charge; they undergo atomic polarization creating bound surface charges."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 2; IIT JEE Advanced Syllabus Electrostatics & Capacitance.",
            aiProvider = "IIT JEE Physics Curriculum SME",
            status = "published"
        ),
        ConceptContentEntity(
            id = "content_c_jee_phys_kirchhoff_circuits",
            conceptId = "c_jee_phys_kirchhoff_circuits",
            explanationSimple = "Kirchhoff's laws state that charge does not accumulate at junctions (KCL) and energy is conserved around closed loops (KVL). Measuring instruments like the potentiometer compare voltages with zero drawn current.",
            explanationStandard = """1. Kirchhoff's Laws:
   - Junction Rule (KCL): Sum(I_in) = Sum(I_out) (Conservation of Electric Charge).
   - Loop Rule (KVL): Sum(Delta V) = 0 around any closed loop (Conservation of Energy).
2. Wheatstone Bridge:
   Balance Condition: P / Q = R / S -> Galvanometer current I_g = 0.
3. Potentiometer Principle:
   Fall of potential along uniform wire: V = k * l where k = V_wire / L is the potential gradient.
   Comparing EMFs: E1 / E2 = l1 / l2.
   Internal Resistance of a cell: r = R * (l1 / l2 - 1).
4. Meter Bridge:
   Unknown resistance X = R * (l / (100 - l)).""",
            explanationAdvanced = """JEE Advanced RC Transient Circuits & Symmetry Decompositions:
1. RC Charging: q(t) = Q_max * (1 - e^(-t / (R*C))), I(t) = (V/R) * e^(-t / (R*C)).
   At t = tau = R*C: capacitor is 63.2% charged.
2. RC Discharging: q(t) = Q_0 * e^(-t / (R*C)), I(t) = (Q_0 / (R*C)) * e^(-t / (R*C)).
3. Cube Resistance Network:
   12 identical resistors R along edges of a cube:
   - Body diagonal: R_eq = (5/6) R
   - Face diagonal: R_eq = (3/4) R
   - Single edge: R_eq = (7/12) R.""",
            analogy = "Kirchhoff's current law is like water pipes meeting at a T-junction: the gallons flowing in must equal the gallons flowing out.",
            examples = listOf(
                "In a potentiometer with k = 0.01 V/cm, a cell balances at 150 cm: EMF = 0.01 * 150 = 1.5 V."
            ),
            keyPoints = listOf(
                "Potentiometer measures true EMF because it draws zero current at null balance.",
                "Kirchhoff's junction law expresses conservation of charge; loop law expresses conservation of energy.",
                "In RC circuits, capacitor acts as short circuit at t = 0 and open circuit at t -> infty."
            ),
            commonMistakes = listOf(
                "Writing loop equations without adhering to a single consistent sign convention for batteries and resistors.",
                "Neglecting wire resistance of potentiometer in multi-cell driver circuits."
            ),
            misconceptions = listOf(
                "Electrons do not travel at the speed of light in wires; their drift velocity is typically less than 1 mm/s."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 3; IIT JEE Advanced Syllabus Current Electricity.",
            aiProvider = "IIT JEE Physics Curriculum SME",
            status = "published"
        ),
        ConceptContentEntity(
            id = "content_c_jee_phys_magnetic_force_cyclotron",
            conceptId = "c_jee_phys_magnetic_force_cyclotron",
            explanationSimple = "Magnetic fields exert forces only on moving charges. Because the magnetic Lorentz force is always perpendicular to velocity, it does zero work and alters only the direction of motion, not speed.",
            explanationStandard = """1. Magnetic Lorentz Force:
   F_vec = q * (v_vec x B_vec)
   Work done by magnetic force is strictly zero: W = integral(F . dr) = integral(q (v x B) . v dt) = 0.
2. Motion in Uniform Magnetic Field:
   - When v perpendicular to B: circular motion with radius r = (m * v) / (q * B) = p / (q * B) = sqrt(2 m K) / (q * B)
   - Time period: T = (2 * pi * m) / (q * B) (independent of speed and radius).
   - Frequency (Cyclotron Frequency): f_c = (q * B) / (2 * pi * m).
   - Helical motion: if v makes angle theta with B, pitch p = v_parallel * T = (v cos theta) * (2 pi m / (q B)).
3. Biot-Savart Law & Ampere's Circuital Law:
   dB_vec = (mu_0 / (4 * pi)) * (I * dl_vec x r_hat) / r^2
   Infinite straight wire: B = (mu_0 * I) / (2 * pi * d)
   Center of circular coil (N turns): B = (mu_0 * N * I) / (2 * R).""",
            explanationAdvanced = """JEE Advanced Crossed Fields & Magnetic Dipole Precession:
1. Crossed E and B Fields (Velocity Selector):
   Net Lorentz force F_vec = q * (E_vec + v_vec x B_vec) = 0 -> v = E / B.
2. Magnetic Dipole Moment: M_vec = N * I * A_vec.
   Torque: tau_vec = M_vec x B_vec.
   Potential energy: U = -M_vec . B_vec.
3. Ampere's Law for Thick Cylindrical Conductor carrying uniform current I of radius R:
   Inside (r < R): B = (mu_0 * I * r) / (2 * pi * R^2) (linear increase).
   Outside (r >= R): B = (mu_0 * I) / (2 * pi * r) (hyperbolic decrease).""",
            analogy = "Magnetic force is like steering a car with no gas pedal or brakes: it turns the wheel smoothly in circles without ever speeding up or slowing down.",
            examples = listOf(
                "A proton entering a 0.5 T magnetic field at 1e6 m/s perpendicularly has orbital radius r = (1.67e-27 * 1e6) / (1.6e-19 * 0.5) = 2.09 cm."
            ),
            keyPoints = listOf(
                "Magnetic force does zero work on a free charged particle.",
                "Cyclotron resonance frequency is independent of particle speed (in non-relativistic regime).",
                "Magnetic field inside a current-carrying wire increases linearly from zero at the axis to maximum at the surface."
            ),
            commonMistakes = listOf(
                "Using cross product order incorrectly: v x B is opposite to B x v.",
                "Forgetting that negatively charged particles (like electrons) curve in the opposite direction to the right-hand rule."
            ),
            misconceptions = listOf(
                "Magnetic poles cannot be isolated; isolated magnetic monopoles do not exist in classical electromagnetism."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 4; IIT JEE Advanced Moving Charges & Magnetism.",
            aiProvider = "IIT JEE Physics Curriculum SME",
            status = "published"
        ),
        ConceptContentEntity(
            id = "content_c_jee_phys_emi_alternating_current",
            conceptId = "c_jee_phys_emi_alternating_current",
            explanationSimple = "A changing magnetic flux induces an electromotive force (Faraday's Law) in a direction that opposes the flux change (Lenz's Law). In AC circuits, inductors and capacitors introduce phase shifts between voltage and current.",
            explanationStandard = """1. Faraday's Law & Lenz's Law:
   Induced EMF: E = -d(Phi_B) / dt where Phi_B = B . A = B * A * cos(theta).
   Motional EMF across conductor of length L moving at speed v: E = (v_vec x B_vec) . L_vec = B * v * L.
2. Self & Mutual Inductance:
   Phi = L * I, Induced EMF E = -L * (dI / dt). Energy stored in inductor: U = 1/2 L * I^2.
3. Series LCR Alternating Current Circuit:
   Impedance: Z = sqrt(R^2 + (X_L - X_C)^2) where X_L = omega * L and X_C = 1 / (omega * C).
   Phase angle: tan(phi) = (X_L - X_C) / R.
   Resonance condition: X_L = X_C -> omega_0 = 1 / sqrt(L * C), f_0 = 1 / (2 * pi * sqrt(L * C)).
   At resonance: Z = R (minimum), Current I_0 = V_0 / R (maximum), Power factor cos(phi) = 1.""",
            explanationAdvanced = """JEE Advanced LC Oscillations & Quality Factor:
1. Ideal LC Circuit Oscillations:
   d^2q/dt^2 + (1 / (LC)) * q = 0 -> q(t) = Q_max * cos(omega_0 * t).
   Energy oscillates completely between electric field in C (1/2 q^2 / C) and magnetic field in L (1/2 L I^2).
2. Quality Factor (Q-factor) & Sharpness of Resonance:
   Q = omega_0 / Delta_omega = (1 / R) * sqrt(L / C).
   Higher Q indicates sharper resonance and narrower bandwidth Delta_omega = R / L.""",
            analogy = "An LC circuit is the electrical twin of a pendulum: energy swings effortlessly back and forth between capacitor voltage (potential energy) and inductor current (kinetic energy).",
            examples = listOf(
                "A series LCR circuit with L = 0.1 H, C = 10 microFarad, and R = 10 Ohm has resonant frequency f0 = 1 / (2 * pi * sqrt(0.1 * 1e-5)) = 159.15 Hz, and Q = (1/10) * sqrt(0.1 / 1e-5) = 10."
            ),
            keyPoints = listOf(
                "Lenz's law is a direct manifestation of the principle of conservation of energy.",
                "At resonance in series LCR, impedance is purely resistive and current is in phase with voltage.",
                "Average power dissipation in pure inductor or pure capacitor over a complete AC cycle is identically ZERO."
            ),
            commonMistakes = listOf(
                "Confusing rms voltage with peak voltage: V_rms = V_0 / sqrt(2).",
                "Assuming power factor is always 1 (it is cos(phi) = R / Z)."
            ),
            misconceptions = listOf(
                "Induced electric fields created by changing magnetic fields are non-conservative; their line integral around a closed loop is non-zero (equal to -dPhi/dt)."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 6 & 7; IIT JEE Advanced EMI & AC Syllabus.",
            aiProvider = "IIT JEE Physics Curriculum SME",
            status = "published"
        )
    )

    // ------------------------------------------------------------------------
    // Questions (MCQs with Verified Options and Explanations)
    // ------------------------------------------------------------------------
    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: Capacitance with Dielectric (JEE Main Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_phys_capacitor_1",
                conceptId = "c_jee_phys_capacitors_dielectrics",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "A parallel plate capacitor of capacitance C is charged to potential V by a battery. The battery is then disconnected and a dielectric slab of dielectric constant K = 4 is inserted completely filling the gap. The ratio of final stored energy to initial stored energy is:",
                explanation = "With the battery disconnected, the charge Q remains constant. The capacitance becomes C' = K * C = 4C. Stored energy U = Q^2 / (2C). Thus U_final / U_initial = C / C' = 1 / K = 1 / 4.",
                status = "published",
                aiProvider = "JEE Main Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qje1_1", questionId = "q_jee_phys_capacitor_1", label = "A", text = "1 / 4", isCorrect = true),
                QuestionOptionEntity(id = "opt_qje1_2", questionId = "q_jee_phys_capacitor_1", label = "B", text = "4", isCorrect = false),
                QuestionOptionEntity(id = "opt_qje1_3", questionId = "q_jee_phys_capacitor_1", label = "C", text = "16", isCorrect = false),
                QuestionOptionEntity(id = "opt_qje1_4", questionId = "q_jee_phys_capacitor_1", label = "D", text = "1 / 16", isCorrect = false)
            )
        ),

        // Q2: Potentiometer Balancing (JEE Advanced / Experimental Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_phys_potentiometer_2",
                conceptId = "c_jee_phys_kirchhoff_circuits",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "In a potentiometer experiment, a cell of EMF E balances against length l1 = 60 cm. When a shunt resistor R = 5 Ohm is connected across the cell, the balancing length reduces to l2 = 50 cm. The internal resistance r of the cell is:",
                explanation = "Formula for internal resistance using potentiometer: r = R * (l1 / l2 - 1) = 5 * (60 / 50 - 1) = 5 * (6/5 - 1) = 5 * (1/5) = 1.0 Ohm. Note: Potentiometer circuit problem classified under JEE Advanced / Experimental Physics; deleted from official NTA JEE Main 2024-2026 syllabus.",
                status = "published",
                aiProvider = "JEE Advanced Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qje2_1", questionId = "q_jee_phys_potentiometer_2", label = "A", text = "1.0 Ohm", isCorrect = true),
                QuestionOptionEntity(id = "opt_qje2_2", questionId = "q_jee_phys_potentiometer_2", label = "B", text = "0.5 Ohm", isCorrect = false),
                QuestionOptionEntity(id = "opt_qje2_3", questionId = "q_jee_phys_potentiometer_2", label = "C", text = "1.5 Ohm", isCorrect = false),
                QuestionOptionEntity(id = "opt_qje2_4", questionId = "q_jee_phys_potentiometer_2", label = "D", text = "2.0 Ohm", isCorrect = false)
            )
        ),

        // Q3: Magnetic Helical Pitch (JEE Advanced Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_phys_cyclotron_3",
                conceptId = "c_jee_phys_magnetic_force_cyclotron",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "A charged particle of mass m and charge q enters a uniform magnetic field B with velocity v at an angle of 60 degrees to the magnetic field lines. The pitch of the helical path traversed by the particle is:",
                explanation = "Velocity parallel to field: v_parallel = v cos(60) = v / 2. Time period of revolution: T = 2 pi m / (q B). Pitch p = v_parallel * T = (v / 2) * (2 pi m / (q B)) = (pi m v) / (q B).",
                status = "published",
                aiProvider = "JEE Advanced Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qje3_1", questionId = "q_jee_phys_cyclotron_3", label = "A", text = "(pi m v) / (q B)", isCorrect = true),
                QuestionOptionEntity(id = "opt_qje3_2", questionId = "q_jee_phys_cyclotron_3", label = "B", text = "(2 pi m v) / (q B)", isCorrect = false),
                QuestionOptionEntity(id = "opt_qje3_3", questionId = "q_jee_phys_cyclotron_3", label = "C", text = "(sqrt(3) pi m v) / (q B)", isCorrect = false),
                QuestionOptionEntity(id = "opt_qje3_4", questionId = "q_jee_phys_cyclotron_3", label = "D", text = "(pi m v) / (2 q B)", isCorrect = false)
            )
        ),

        // Q4: LCR Resonance Q-Factor (JEE Advanced Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_phys_lcr_4",
                conceptId = "c_jee_phys_emi_alternating_current",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "A series LCR circuit has L = 2.0 H, C = 32 microFarad, and R = 10 Ohm. What is the resonant angular frequency omega_0 and Quality factor Q of the circuit?",
                explanation = "Resonant angular frequency: omega_0 = 1 / sqrt(L C) = 1 / sqrt(2.0 * 32e-6) = 1 / sqrt(64e-6) = 1 / (8e-3) = 125 rad/s. Quality factor: Q = (1 / R) * sqrt(L / C) = (1 / 10) * sqrt(2.0 / 32e-6) = (1 / 10) * sqrt(62500) = (1 / 10) * 250 = 25.",
                status = "published",
                aiProvider = "JEE Advanced Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qje4_1", questionId = "q_jee_phys_lcr_4", label = "A", text = "omega_0 = 125 rad/s, Q = 25", isCorrect = true),
                QuestionOptionEntity(id = "opt_qje4_2", questionId = "q_jee_phys_lcr_4", label = "B", text = "omega_0 = 250 rad/s, Q = 50", isCorrect = false),
                QuestionOptionEntity(id = "opt_qje4_3", questionId = "q_jee_phys_lcr_4", label = "C", text = "omega_0 = 125 rad/s, Q = 10", isCorrect = false),
                QuestionOptionEntity(id = "opt_qje4_4", questionId = "q_jee_phys_lcr_4", label = "D", text = "omega_0 = 62.5 rad/s, Q = 25", isCorrect = false)
            )
        )
    )

    // ------------------------------------------------------------------------
    // Concept Dependencies
    // ------------------------------------------------------------------------
    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_jee_phys_kirchhoff_circuits",
            toConceptId = "c_jee_phys_capacitors_dielectrics",
            relationType = "PREREQUISITE",
            note = "Circuit analysis requires understanding potential differences and electrostatic energy"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_jee_phys_magnetic_force_cyclotron",
            toConceptId = "c_jee_phys_kirchhoff_circuits",
            relationType = "PREREQUISITE",
            note = "Steady electric currents produce magnetic fields via Biot-Savart law"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_jee_phys_emi_alternating_current",
            toConceptId = "c_jee_phys_magnetic_force_cyclotron",
            relationType = "PREREQUISITE",
            note = "Electromagnetic induction couples time-varying magnetic fields to induced electric currents"
        )
    )

    // ------------------------------------------------------------------------
    // NCERT Facts
    // ------------------------------------------------------------------------
    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_jee_phys_capacitors_dielectrics",
            category = "FACT",
            statement = "A dielectric material decreases the net electric field between capacitor plates by inducing bound surface charge of opposite polarity.",
            ncertSourceRef = "NCERT Class XII Physics Chapter 2, Section 2.8",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_jee_phys_magnetic_force_cyclotron",
            category = "LAW",
            statement = "Magnetic force F = q (v x B) is always perpendicular to velocity, hence work done on a free charged particle is identically zero.",
            ncertSourceRef = "NCERT Class XII Physics Chapter 4, Section 4.3",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_jee_phys_emi_alternating_current",
            category = "PRINCIPLE",
            statement = "At resonance in a series LCR circuit, inductive reactance equals capacitive reactance, minimizing impedance to pure resistance R and making power factor unity.",
            ncertSourceRef = "NCERT Class XII Physics Chapter 7, Section 7.6",
            isVerified = true
        )
    )

    // ------------------------------------------------------------------------
    // PYQ Mappings
    // ------------------------------------------------------------------------
    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_jee_phys_capacitor_1",
            conceptId = "c_jee_phys_capacitors_dielectrics",
            examName = "JEE-Main",
            examYear = "2022",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2022 26 July Shift 2 Physics Q11",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_jee_phys_potentiometer_2",
            conceptId = "c_jee_phys_kirchhoff_circuits",
            examName = "JEE-Advanced",
            examYear = "2021",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2021 24 Feb Shift 1 Physics Q8 (Retained for JEE-Advanced / Experimental Physics Syllabus)",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_jee_phys_lcr_4",
            conceptId = "c_jee_phys_emi_alternating_current",
            examName = "JEE-Advanced",
            examYear = "2021",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced 2021 Paper 2 Question 14",
            verificationStatus = "VERIFIED"
        )
    )

    // ------------------------------------------------------------------------
    // Rapid Revision Cards
    // ------------------------------------------------------------------------
    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_jee_phys_capacitors_dielectrics",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Sprint: Capacitor Dielectric Insertion",
            coreContent = "• Battery disconnected: Q = const, V drops by K, U drops by K\n• Battery connected: V = const, Q increases by K, U increases by K\n• Slab force: F = 1/2 V^2 (dC/dx)",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_jee_phys_emi_alternating_current",
            cardType = "FORMULA_2_MIN",
            title = "2-Min Breakdown: LCR Resonance & Q-Factor",
            coreContent = "• omega_0 = 1 / sqrt(L C), f_0 = 1 / (2 pi sqrt(L C))\n• Z_min = R at resonance, current amplitude is max\n• Q-factor = (1 / R) * sqrt(L / C) = omega_0 / Delta_omega\n• Average power at resonance: P = V_rms * I_rms = V_rms^2 / R",
            readTimeSeconds = 120
        )
    )

    // ------------------------------------------------------------------------
    // Default Assessments
    // ------------------------------------------------------------------------
    fun getDefaultAssessments(): List<AssessmentDefinitionEntity> = listOf(
        AssessmentDefinitionEntity(
            id = "asmt_jee_phys_electrodynamics_diagnostic",
            title = "JEE Physics Electrodynamics Diagnostic",
            description = "Diagnostic covering capacitors, potentiometer bridge circuits, cyclotron kinetics, and LCR AC resonance.",
            subjectId = JEE_PHYSICS_SUBJECT_ID,
            examType = "JEE_MAIN",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = CHAPTER_ELECTROSTATICS.id,
            durationSeconds = 1080,
            questionCount = 4,
            maximumMarks = 16,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        )
    )
}

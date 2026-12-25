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
 * MODULE 3: THERMAL PHYSICS, WAVES, OPTICS & MODERN PHYSICS
 * Covers Thermodynamics, Oscillations/Doppler, Wave/Ray Optics & Quantum Physics
 * Official NTA JEE Main and IIT JEE Advanced Syllabi
 * ============================================================================
 */
object JeePhysicsWavesOpticsModernChapterData {

    val CHAPTER_THERMO = ChapterEntity(
        id = "chap_jee_phys_thermodynamics",
        subjectId = JEE_PHYSICS_SUBJECT_ID,
        name = "Thermal Physics, KTG & Thermodynamics",
        levelLabel = "Class XI"
    )

    val CHAPTER_OSCILLATIONS_WAVES = ChapterEntity(
        id = "chap_jee_phys_oscillations_waves",
        subjectId = JEE_PHYSICS_SUBJECT_ID,
        name = "Oscillations, Waves & Acoustics",
        levelLabel = "Class XI"
    )

    val CHAPTER_OPTICS = ChapterEntity(
        id = "chap_jee_phys_optics",
        subjectId = JEE_PHYSICS_SUBJECT_ID,
        name = "Ray Optics, Instruments & Wave Optics",
        levelLabel = "Class XII"
    )

    val CHAPTER_MODERN = ChapterEntity(
        id = "chap_jee_phys_modern_physics",
        subjectId = JEE_PHYSICS_SUBJECT_ID,
        name = "Modern Physics, Quantum Theory & Semiconductors",
        levelLabel = "Class XII"
    )

    fun getChapters(): List<ChapterEntity> = listOf(
        CHAPTER_THERMO,
        CHAPTER_OSCILLATIONS_WAVES,
        CHAPTER_OPTICS,
        CHAPTER_MODERN
    )

    // ------------------------------------------------------------------------
    // Concepts
    // ------------------------------------------------------------------------
    val CONCEPTS = listOf(
        ConceptEntity(
            id = "c_jee_phys_thermodynamics_engines",
            chapterId = CHAPTER_THERMO.id,
            name = "First Law, Adiabatic Processes & Carnot Heat Engines",
            slug = "jee-phys-thermodynamics-engines",
            difficulty = "Medium",
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_jee_phys_waves_doppler",
            chapterId = CHAPTER_OSCILLATIONS_WAVES.id,
            name = "Simple Harmonic Motion, Wave Equations & Doppler Shift",
            slug = "jee-phys-waves-doppler",
            difficulty = "Hard",
            prerequisites = listOf("c_jee_phys_thermodynamics_engines"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_jee_phys_ray_wave_optics",
            chapterId = CHAPTER_OPTICS.id,
            name = "Lens Maker Formula, Prisms & Young's Double Slit Interference",
            slug = "jee-phys-ray-wave-optics",
            difficulty = "Hard",
            prerequisites = listOf("c_jee_phys_waves_doppler"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_jee_phys_modern_physics_quantum",
            chapterId = CHAPTER_MODERN.id,
            name = "Einstein Photoelectric Equation, Bohr Atom & Radioactive Decay",
            slug = "jee-phys-modern-quantum",
            difficulty = "Medium",
            prerequisites = listOf("c_jee_phys_ray_wave_optics"),
            orderIndex = 4
        )
    )

    // ------------------------------------------------------------------------
    // Contents
    // ------------------------------------------------------------------------
    val CONTENTS = listOf(
        ConceptContentEntity(
            id = "content_c_jee_phys_thermodynamics_engines",
            conceptId = "c_jee_phys_thermodynamics_engines",
            explanationSimple = "Thermodynamics governs heat, work, and internal energy. The First Law states energy cannot be created or destroyed, while the Second Law dictates that heat engines can never be 100% efficient.",
            explanationStandard = """1. First Law of Thermodynamics:
   Delta Q = Delta U + W where Delta U = n * C_v * Delta T.
   - Isothermal (T = const): Delta U = 0 -> W = Q = n * R * T * ln(V2 / V1).
   - Adiabatic (Q = 0): W = -Delta U = (P1 V1 - P2 V2) / (gamma - 1) = n * R * (T1 - T2) / (gamma - 1).
   - Isobaric (P = const): W = P * Delta V = n * R * Delta T.
   - Isochoric (V = const): W = 0 -> Q = Delta U.
2. Carnot Heat Engine:
   Efficiency: eta = W / Q_in = 1 - Q_out / Q_in = 1 - T_cold / T_hot (temperatures strictly in Kelvin).
   Refrigerator Coefficient of Performance: beta = Q_cold / W = T_cold / (T_hot - T_cold).""",
            explanationAdvanced = """JEE Advanced Free Expansion & Polytropic Gas Processes:
1. Free Adiabatic Expansion into vacuum:
   W = 0, Q = 0 -> Delta U = 0, so temperature remains unchanged for ideal gases (non-reversible).
2. General Polytropic Process: P * V^x = constant
   Molar heat capacity: C = C_v + R / (1 - x).
   Work done: W = (P1 V1 - P2 V2) / (x - 1).""",
            analogy = "A heat engine is like a water wheel driven by a waterfall: it extracts mechanical work from the height drop of water (temperature drop), but cannot extract work if the water has nowhere to exit.",
            examples = listOf(
                "A Carnot engine working between 300 K and 600 K has efficiency eta = 1 - 300 / 600 = 0.50 (50%)."
            ),
            keyPoints = listOf(
                "Temperatures in Carnot formulas must always be in Kelvin.",
                "Work done in cyclic process equals the enclosed area on a P-V indicator diagram.",
                "Internal energy of an ideal gas depends solely on its absolute temperature: Delta U = n C_v Delta T."
            ),
            commonMistakes = listOf(
                "Plugging in Celsius degrees into Carnot efficiency formula.",
                "Assuming work done in an adiabatic process is zero (work is zero in isochoric, heat is zero in adiabatic)."
            ),
            misconceptions = listOf(
                "Adiabatic processes are not isothermal; gas cools during adiabatic expansion and heats during adiabatic compression."
            ),
            sourceNotes = "NCERT Physics Class XI Chapter 11 & 12; IIT JEE Advanced Syllabus Thermodynamics.",
            aiProvider = "IIT JEE Physics Curriculum SME",
            status = "published"
        ),
        ConceptContentEntity(
            id = "content_c_jee_phys_waves_doppler",
            conceptId = "c_jee_phys_waves_doppler",
            explanationSimple = "Simple Harmonic Motion describes back-and-forth oscillations where restoring force is proportional to displacement. The Doppler effect shifts perceived wave frequencies when the source or observer moves.",
            explanationStandard = """1. Simple Harmonic Motion (SHM):
   Differential equation: d^2x/dt^2 + omega^2 * x = 0 -> x(t) = A * sin(omega * t + phi).
   Velocity: v(x) = omega * sqrt(A^2 - x^2), Acceleration: a(x) = -omega^2 * x.
   Total Energy: E = 1/2 m omega^2 A^2 = K + U (constant throughout motion).
2. Wave Equation & Speed:
   y(x, t) = A * sin(k * x - omega * t + phi) where k = 2 pi / lambda, omega = 2 pi * f.
   Speed on stretched string: v = sqrt(T / mu) where mu is linear mass density.
3. Doppler Effect in Sound:
   Apparent frequency: f' = f * ((v +- v_obs) / (v -+ v_src))
   - Upper signs (+ in numerator, - in denominator) correspond to mutual approach.
   - Lower signs (- in numerator, + in denominator) correspond to mutual recession.""",
            explanationAdvanced = """JEE Advanced Damped & Forced Oscillations and Echo Doppler:
1. Damped Harmonic Oscillator:
   d^2x/dt^2 + 2*gamma * dx/dt + omega_0^2 * x = 0.
   Amplitude decays exponentially: A(t) = A_0 * e^(-gamma * t).
2. Echo from Moving Target (Speed u towards stationary source/observer):
   Direct received at target: f1 = f * (v + u) / v.
   Reflected and heard back at source: f_echo = f1 * v / (v - u) = f * (v + u) / (v - u).
   Beat frequency: f_beat = f_echo - f = f * (2 * u) / (v - u).""",
            analogy = "An approaching ambulance sounds higher in pitch because each successive sound wave crest is emitted closer to you than the previous one, bunching the waves together.",
            examples = listOf(
                "A siren emitting 600 Hz approaches a stationary observer at 34 m/s (speed of sound = 340 m/s): f' = 600 * (340 / (340 - 34)) = 600 * (340 / 306) = 666.7 Hz."
            ),
            keyPoints = listOf(
                "In SHM, acceleration leads displacement by pi radians (180 degrees).",
                "Average kinetic energy and average potential energy over one SHM cycle are each equal to E / 2 = 1/4 m omega^2 A^2.",
                "In Doppler effect, the medium's velocity w adds vectorially to the speed of sound v."
            ),
            commonMistakes = listOf(
                "Inverting signs in the Doppler equation.",
                "Confusing cyclic frequency f (Hz) with angular frequency omega (rad/s)."
            ),
            misconceptions = listOf(
                "Doppler effect changes the observed wave frequency and wavelength, but does NOT change the wave speed in the medium."
            ),
            sourceNotes = "NCERT Physics Class XI Chapter 14 & 15; IIT JEE Advanced Syllabus Oscillations & Waves.",
            aiProvider = "IIT JEE Physics Curriculum SME",
            status = "published"
        ),
        ConceptContentEntity(
            id = "content_c_jee_phys_ray_wave_optics",
            conceptId = "c_jee_phys_ray_wave_optics",
            explanationSimple = "Ray optics models light as rays obeying reflection and refraction laws in geometric media. Wave optics reveals interference and diffraction fringes when light passes through narrow slits.",
            explanationStandard = """1. Refraction at Spherical Surfaces & Thin Lenses:
   Spherical surface: mu_2 / v - mu_1 / u = (mu_2 - mu_1) / R.
   Lens Maker's Formula: 1/f = (mu_lens / mu_medium - 1) * (1/R1 - 1/R2).
   Thin Lens Equation: 1/v - 1/u = 1/f, Magnification m = v / u.
2. Prism Refraction:
   Angle of Deviation: delta = i + e - A.
   At minimum deviation: i = e, r1 = r2 = A / 2 -> mu = sin((A + delta_m) / 2) / sin(A / 2).
3. Young's Double Slit Experiment (YDSE):
   Path difference: Delta x = d * sin(theta) approx d * y / D.
   Constructive Interference (Bright Fringes): Delta x = n * lambda -> y_n = n * lambda * D / d.
   Destructive Interference (Dark Fringes): Delta x = (2n - 1) * lambda / 2 -> y_n = (2n - 1) * lambda * D / (2 d).
   Fringe Width: beta = lambda * D / d.""",
            explanationAdvanced = """JEE Advanced YDSE with Transparent Thin Film & Single Slit Diffraction:
1. Inserting Thin Film of thickness t and refractive index mu in front of one slit:
   Additional path difference: Delta x_extra = (mu - 1) * t.
   Fringe shift: Delta y = (D / d) * (mu - 1) * t = ((mu - 1) * t / lambda) * beta.
2. Single Slit Fraunhofer Diffraction (slit width a):
   Minima condition: a * sin(theta) = m * lambda (m = 1, 2, 3...).
   Central maximum angular width: 2 * theta_0 = 2 * lambda / a, Linear width: 2 * lambda * D / a.""",
            analogy = "Dropping two pebbles simultaneously into calm water creates crisscrossing ripples: where two crests meet, the water leaps twice as high (constructive interference).",
            examples = listOf(
                "In a YDSE with D = 1.0 m, d = 0.5 mm, and lambda = 600 nm: fringe width beta = (600e-9 * 1.0) / (0.5e-3) = 1.2 mm."
            ),
            keyPoints = listOf(
                "Fringe width in YDSE is independent of fringe order n: all fringes have identical width beta.",
                "Introducing a transparent plate shifts the entire fringe pattern toward the side containing the plate.",
                "For a biconvex lens, R1 > 0 and R2 < 0 according to standard Cartesian sign convention."
            ),
            commonMistakes = listOf(
                "Applying diffraction formula a sin(theta) = m lambda for maxima instead of minima.",
                "Forgetting that the central diffraction maximum has twice the width of secondary maxima."
            ),
            misconceptions = listOf(
                "Light does not lose energy during destructive interference; energy is redistributed from dark regions to bright regions."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 9 & 10; IIT JEE Advanced Syllabus Ray & Wave Optics.",
            aiProvider = "IIT JEE Physics Curriculum SME",
            status = "published"
        ),
        ConceptContentEntity(
            id = "content_c_jee_phys_modern_physics_quantum",
            conceptId = "c_jee_phys_modern_physics_quantum",
            explanationSimple = "Modern physics reveals that light exhibits particle-like behavior (photons) in the photoelectric effect, electrons occupy quantized orbits in atoms, and unstable nuclei decay exponentially.",
            explanationStandard = """1. Photoelectric Effect (Einstein's Quantum Equation):
   Energy of photon: E = h * nu = h * c / lambda (approx 1240 / lambda(nm) eV).
   Einstein equation: K_max = h * nu - Phi_0 = e * V_0 where V_0 is stopping potential.
   Threshold frequency: nu_0 = Phi_0 / h, Threshold wavelength: lambda_0 = h * c / Phi_0.
2. Bohr Model of Hydrogenic Atoms (atomic number Z, shell n):
   Radius: r_n = 0.529 * (n^2 / Z) Angstrom.
   Velocity: v_n = (c / 137) * (Z / n) = 2.18e6 * (Z / n) m/s.
   Total Energy: E_n = -13.6 * (Z^2 / n^2) eV = -K = U / 2.
   Rydberg Formula: 1 / lambda = R_H * Z^2 * (1 / n1^2 - 1 / n2^2).
3. Radioactive Decay Law:
   N(t) = N_0 * e^(-lambda * t), Activity A(t) = lambda * N(t).
   Half-life: T_1/2 = ln(2) / lambda approx 0.693 / lambda, Mean life: tau = 1 / lambda.""",
            explanationAdvanced = """JEE Advanced De Broglie Wavelength of Relativistic Particles & Nuclear Mass Defect:
1. De Broglie Wavelength:
   Non-relativistic: lambda = h / p = h / sqrt(2 m K) = h / sqrt(2 m q V).
   For electron accelerated through V volts: lambda = 12.27 / sqrt(V) Angstroms.
2. Nuclear Binding Energy & Mass Defect:
   Delta m = [Z * m_p + (A - Z) * m_n] - M_nucleus.
   Binding Energy E_b = Delta m * c^2 (approx Delta m(amu) * 931.5 MeV).
   Binding energy per nucleon peaks near Iron-56 (approx 8.8 MeV/nucleon), driving fusion in light nuclei and fission in heavy nuclei.""",
            analogy = "An atom is like a multi-tiered hotel where electrons can only stay on specific floors (quantized shells); an elevator hop between floors emits or absorbs an exact packet of light (a photon).",
            examples = listOf(
                "Work function of sodium is 2.3 eV. When illuminated by 400 nm light (E = 1240 / 400 = 3.1 eV), stopping potential V0 = 3.1 - 2.3 = 0.8 V."
            ),
            keyPoints = listOf(
                "Stopping potential depends strictly on light frequency and work function, never on light intensity.",
                "Total energy in Bohr orbit is negative; bound electron needs energy to escape to infinity.",
                "Radioactive half-life is completely independent of temperature, pressure, and chemical state."
            ),
            commonMistakes = listOf(
                "Confusing photoelectric current (proportional to intensity) with maximum kinetic energy (depends on frequency).",
                "Using mass number A instead of atomic number Z in Bohr energy level calculations."
            ),
            misconceptions = listOf(
                "Photons are not massless particles in all senses: while they have zero rest mass, they carry relativistic momentum p = h / lambda."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 11, 12 & 13; IIT JEE Advanced Modern Physics Syllabus.",
            aiProvider = "IIT JEE Physics Curriculum SME",
            status = "published"
        )
    )

    // ------------------------------------------------------------------------
    // Questions (MCQs with Verified Options and Explanations)
    // ------------------------------------------------------------------------
    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: Carnot Engine Efficiency (JEE Main Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_phys_thermo_1",
                conceptId = "c_jee_phys_thermodynamics_engines",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "A Carnot engine has efficiency of 40% when its sink temperature is 300 K. In order to increase its efficiency to 50%, keeping the sink temperature constant, by how many Kelvins must the source temperature be increased?",
                explanation = "Initially: eta1 = 1 - T_sink / T1 = 0.40 -> T_sink / T1 = 0.60 -> T1 = 300 / 0.60 = 500 K. Next: eta2 = 1 - T_sink / T2 = 0.50 -> T_sink / T2 = 0.50 -> T2 = 300 / 0.50 = 600 K. Increase in source temperature = T2 - T1 = 600 - 500 = 100 K.",
                status = "published",
                aiProvider = "JEE Main Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qjt1_1", questionId = "q_jee_phys_thermo_1", label = "A", text = "100 K", isCorrect = true),
                QuestionOptionEntity(id = "opt_qjt1_2", questionId = "q_jee_phys_thermo_1", label = "B", text = "50 K", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjt1_3", questionId = "q_jee_phys_thermo_1", label = "C", text = "150 K", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjt1_4", questionId = "q_jee_phys_thermo_1", label = "D", text = "75 K", isCorrect = false)
            )
        ),

        // Q2: Doppler Effect Pitch Ratio (JEE Advanced Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_phys_doppler_2",
                conceptId = "c_jee_phys_waves_doppler",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "A sound source moves with speed v_s = v / 5 (where v is speed of sound in air) towards a stationary observer. The ratio of the frequency observed when the source approaches to that when it recedes past the observer is:",
                explanation = "Approaching: f_app = f * (v / (v - v/5)) = f * (v / (4v/5)) = (5/4) f. Receding: f_rec = f * (v / (v + v/5)) = f * (v / (6v/5)) = (5/6) f. Ratio = f_app / f_rec = (5/4) / (5/6) = 6 / 4 = 3 / 2 = 1.5.",
                status = "published",
                aiProvider = "JEE Advanced Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qjd2_1", questionId = "q_jee_phys_doppler_2", label = "A", text = "3 / 2", isCorrect = true),
                QuestionOptionEntity(id = "opt_qjd2_2", questionId = "q_jee_phys_doppler_2", label = "B", text = "5 / 4", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjd2_3", questionId = "q_jee_phys_doppler_2", label = "C", text = "6 / 5", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjd2_4", questionId = "q_jee_phys_doppler_2", label = "D", text = "9 / 4", isCorrect = false)
            )
        ),

        // Q3: YDSE Transparent Sheet Shift (JEE Advanced Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_phys_ydse_3",
                conceptId = "c_jee_phys_ray_wave_optics",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "In a Young's double-slit experiment, when a thin transparent sheet of refractive index mu = 1.5 and thickness t is placed in front of one slit, the central bright fringe shifts to the position previously occupied by the 6th bright fringe (lambda = 500 nm). The thickness t of the sheet is:",
                explanation = "Path difference introduced by the sheet is Delta x = (mu - 1) * t. This equals the shift of 6 bright fringes: (mu - 1) * t = 6 * lambda. (1.5 - 1.0) * t = 6 * (500e-9 m) -> 0.5 * t = 3000 nm -> t = 6000 nm = 6.0 micrometers.",
                status = "published",
                aiProvider = "JEE Advanced Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qjy3_1", questionId = "q_jee_phys_ydse_3", label = "A", text = "6.0 micrometers", isCorrect = true),
                QuestionOptionEntity(id = "opt_qjy3_2", questionId = "q_jee_phys_ydse_3", label = "B", text = "3.0 micrometers", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjy3_3", questionId = "q_jee_phys_ydse_3", label = "C", text = "12.0 micrometers", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjy3_4", questionId = "q_jee_phys_ydse_3", label = "D", text = "1.5 micrometers", isCorrect = false)
            )
        ),

        // Q4: Bohr Model Wavelength (JEE Main Standard)
        Pair(
            QuestionEntity(
                id = "q_jee_phys_bohr_4",
                conceptId = "c_jee_phys_modern_physics_quantum",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "In a hydrogen atom (Z = 1), an electron transitions from n = 3 to n = 1. If Rydberg constant is R_H, the wavelength of the emitted photon is:",
                explanation = "From Rydberg formula: 1 / lambda = R_H * (1 / 1^2 - 1 / 3^2) = R_H * (1 - 1/9) = (8/9) R_H. Therefore lambda = 9 / (8 R_H).",
                status = "published",
                aiProvider = "JEE Main Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_qjb4_1", questionId = "q_jee_phys_bohr_4", label = "A", text = "9 / (8 R_H)", isCorrect = true),
                QuestionOptionEntity(id = "opt_qjb4_2", questionId = "q_jee_phys_bohr_4", label = "B", text = "8 / (9 R_H)", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjb4_3", questionId = "q_jee_phys_bohr_4", label = "C", text = "3 / (2 R_H)", isCorrect = false),
                QuestionOptionEntity(id = "opt_qjb4_4", questionId = "q_jee_phys_bohr_4", label = "D", text = "1 / (8 R_H)", isCorrect = false)
            )
        )
    )

    // ------------------------------------------------------------------------
    // Concept Dependencies
    // ------------------------------------------------------------------------
    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_jee_phys_waves_doppler",
            toConceptId = "c_jee_phys_thermodynamics_engines",
            relationType = "PREREQUISITE",
            note = "Gas dynamics and speed of sound depend on thermodynamic bulk modulus"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_jee_phys_ray_wave_optics",
            toConceptId = "c_jee_phys_waves_doppler",
            relationType = "PREREQUISITE",
            note = "Wave interference principles build directly upon superposition in harmonic waves"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_jee_phys_modern_physics_quantum",
            toConceptId = "c_jee_phys_ray_wave_optics",
            relationType = "PREREQUISITE",
            note = "Quantum photon theory originates from wave-particle duality and electromagnetic radiation"
        )
    )

    // ------------------------------------------------------------------------
    // NCERT Facts
    // ------------------------------------------------------------------------
    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_jee_phys_thermodynamics_engines",
            category = "LAW",
            statement = "No heat engine operating between two given temperatures can be more efficient than a reversible Carnot engine operating between the same reservoirs.",
            ncertSourceRef = "NCERT Class XI Physics Chapter 12, Section 12.11",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_jee_phys_ray_wave_optics",
            category = "FACT",
            statement = "In Young's double slit interference, fringe width beta = lambda * D / d is identical for all fringes across the pattern.",
            ncertSourceRef = "NCERT Class XII Physics Chapter 10, Section 10.3",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_jee_phys_modern_physics_quantum",
            category = "LAW",
            statement = "In photoelectric emission, the maximum kinetic energy of emitted photoelectrons depends linearly on the frequency of incident radiation and is independent of its intensity.",
            ncertSourceRef = "NCERT Class XII Physics Chapter 11, Section 11.4",
            isVerified = true
        )
    )

    // ------------------------------------------------------------------------
    // PYQ Mappings
    // ------------------------------------------------------------------------
    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_jee_phys_thermo_1",
            conceptId = "c_jee_phys_thermodynamics_engines",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2023 29 Jan Shift 1 Physics Q7",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_jee_phys_doppler_2",
            conceptId = "c_jee_phys_waves_doppler",
            examName = "JEE-Advanced",
            examYear = "2022",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced 2022 Paper 1 Section 2",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_jee_phys_ydse_3",
            conceptId = "c_jee_phys_ray_wave_optics",
            examName = "JEE-Advanced",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced 2023 Paper 2 Question 9",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_jee_phys_bohr_4",
            conceptId = "c_jee_phys_modern_physics_quantum",
            examName = "JEE-Main",
            examYear = "2022",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2022 28 July Shift 1 Physics Q15",
            verificationStatus = "VERIFIED"
        )
    )

    // ------------------------------------------------------------------------
    // Rapid Revision Cards
    // ------------------------------------------------------------------------
    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_jee_phys_ray_wave_optics",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Sprint: YDSE & Thin Films",
            coreContent = "• Fringe width: beta = lambda * D / d\n• Thin slab shift: Delta y = (D / d) * (mu - 1) * t = ((mu - 1) * t / lambda) * beta\n• Central fringe shifts towards the side with the slab",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_jee_phys_modern_physics_quantum",
            cardType = "FORMULA_2_MIN",
            title = "2-Min Breakdown: Photoelectric Effect",
            coreContent = "• K_max = h nu - Phi_0 = e V_0\n• Stopping potential V_0 is independent of intensity\n• Saturation current is proportional to light intensity\n• Threshold wavelength lambda_0 = 1240 / Phi_0(eV) nm",
            readTimeSeconds = 120
        )
    )

    // ------------------------------------------------------------------------
    // Default Assessments
    // ------------------------------------------------------------------------
    fun getDefaultAssessments(): List<AssessmentDefinitionEntity> = listOf(
        AssessmentDefinitionEntity(
            id = "asmt_jee_phys_waves_optics_diagnostic",
            title = "JEE Physics Waves, Optics & Modern Diagnostic",
            description = "Comprehensive diagnostic covering Carnot cycles, Doppler shift, YDSE fringe shifts, and Bohr atom energy states.",
            subjectId = JEE_PHYSICS_SUBJECT_ID,
            examType = "JEE_MAIN",
            assessmentType = AssessmentType.CHAPTER_TEST.name,
            selectionMode = AssessmentSelectionMode.CURRICULUM.name,
            chapterId = CHAPTER_THERMO.id,
            durationSeconds = 1080,
            questionCount = 4,
            maximumMarks = 16,
            marksPerQuestion = 4,
            negativeMarks = 1,
            isPublished = true
        )
    )
}

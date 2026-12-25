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
 * NEET PHYSICS CHAPTER 17: ELECTROMAGNETIC WAVES
 * Class XII — NCERT Unit XV (Electromagnetic Waves)
 * Core NEET Relevance: High-Yield Theory & Spectrum (1-2 Questions annually)
 * ============================================================================
 */
object PhysicsEmWavesChapterData {

    const val CHAPTER_ID = "chap_phys_electromagnetic_waves"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_phys_displacement_current_em_properties",
            chapterId = CHAPTER_ID,
            name = "Displacement Current & Electromagnetic Wave Propagation",
            slug = "displacement-current-em-wave-propagation",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_ac_lcr_circuits"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_em_spectrum",
            chapterId = CHAPTER_ID,
            name = "Electromagnetic Spectrum: Frequencies, Wavelengths & Applications",
            slug = "electromagnetic-spectrum-wavelengths-applications",
            difficulty = "Easy",
            prerequisites = listOf("c_phys_displacement_current_em_properties"),
            orderIndex = 2
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_phys_displacement_current_em_properties",
            conceptId = "c_phys_displacement_current_em_properties",
            version = 1,
            explanationSimple = "Maxwell resolved the inconsistency in Ampere's Law by introducing displacement current arising from time-varying electric fields. Electromagnetic waves are coupled transverse oscillations of electric and magnetic fields traveling through vacuum at the speed of light.",
            explanationStandard = """1. Inconsistency of Ampere's Circuital Law & Displacement Current:
• In charging a capacitor, conduction current I_c flows in connecting wires, but no actual charge moves across the insulating gap between plates.
• Maxwell postulated that a changing electric flux produces a magnetic field just like a conduction current.
• Displacement Current:
  I_d = ε₀ (dΦ_E / dt), where Φ_E = E A is electric flux.
• Continuity Principle:
  - Outside capacitor plates: Current is purely conduction current (I = I_c, I_d = 0).
  - Between capacitor plates: Current is purely displacement current (I = I_d, I_c = 0).
  - Crucial Rule: At every instant, I_d = I_c! Current is continuous throughout the circuit.
• Ampere-Maxwell Law:
  ∮ B · dl = μ₀ (I_c + I_d) = μ₀ I_c + μ₀ ε₀ (dΦ_E / dt).

2. Properties of Electromagnetic Waves:
• Transverse Waves: Electric field E, magnetic field B, and propagation vector k are mutually perpendicular:
  k̂ = Ê × B̂.
• Speed of EM Waves:
  - In vacuum: c = 1 / √(μ₀ ε₀) ≈ 3.0 × 10⁸ m/s.
  - In a material medium: v = 1 / √(μ ε) = c / √(μ_r ε_r) = c / n, where n is refractive index.
• Amplitude Ratio:
  E₀ / B₀ = c  and  E_rms / B_rms = c.
  - Because c is large (~3×10⁸), the numerical value of E is much larger than B in SI units, though both carry equal energy!

3. Energy Density and Intensity:
• Total instantaneous energy density:
  u = u_E + u_B = (1/2) ε₀ E² + B² / (2 μ₀).
• Average Energy Density:
  u_avg = (1/4) ε₀ E₀² + B₀² / (4 μ₀) = (1/2) ε₀ E₀² = (1/2) ε₀ E_rms² ...
  - Energy is equally partitioned between electric and magnetic fields: <u_E> = <u_B>.
• Intensity (Poynting Vector S = (1/μ₀) E × B):
  I_avg = u_avg × c = (1/2) ε₀ E₀² c.
• Radiation Pressure:
  - Completely absorbing surface: P = I / c, Momentum p = U / c.
  - Completely reflecting surface: P = 2I / c, Momentum p = 2U / c.""",
            explanationAdvanced = """Maxwell's Four Master Equations:
1. Gauss's Law for Electricity: ∮ E · dA = q / ε₀
2. Gauss's Law for Magnetism: ∮ B · dA = 0 (No magnetic monopoles)
3. Faraday's Law: ∮ E · dl = - dΦ_B / dt
4. Ampere-Maxwell Law: ∮ B · dl = μ₀ I_c + μ₀ ε₀ (dΦ_E / dt)""",
            analogy = "An electromagnetic wave is like two acrobats propelling each other: changing electric field creates magnetic field, which in turn changes to regenerate electric field, allowing the wave to propagate across millions of light-years of empty vacuum without needing any physical medium.",
            examples = listOf(
                "E₀ = 300 V/m in vacuum => B₀ = 300 / (3×10⁸) = 10⁻⁶ T = 1 μT.",
                "Displacement current: C = 10 μF, dV/dt = 10⁶ V/s => I_d = C dV/dt = 10 A."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 8 Sections 8.1-8.2 Pages 269-279",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_em_spectrum",
            conceptId = "c_phys_em_spectrum",
            version = 1,
            explanationSimple = "The electromagnetic spectrum encompasses the continuous range of all electromagnetic waves classified by frequency and wavelength, from low-frequency radio waves to high-energy gamma rays.",
            explanationStandard = """1. Classification of the EM Spectrum (Decreasing Wavelength / Increasing Frequency):
• Radio Waves:
  - Wavelength: > 0.1 m (> 10 cm, up to kilometers).
  - Frequency: 500 kHz to 1000 MHz.
  - Source: Accelerated motion of charges in conducting antennas.
  - Uses: AM/FM radio, television broadcast, cellular telecommunications.
• Microwaves:
  - Wavelength: 0.1 m to 1 mm.
  - Frequency: 1 GHz to 300 GHz.
  - Source: Special vacuum tubes like klystrons, magnetrons, Gunn diodes.
  - Uses: RADAR navigation, microwave ovens (heats water molecules at resonance ~2.45 GHz).
• Infrared (Heat Waves):
  - Wavelength: 1 mm to 700 nm.
  - Frequency: 300 GHz to 4 × 10¹⁴ Hz.
  - Source: Thermal vibrations of molecules in hot bodies.
  - Uses: Thermal imaging, greenhouse effect, TV remote controls, physical therapy.
• Visible Light:
  - Wavelength: 700 nm (Red) to 400 nm (Violet).
  - Frequency: 4 × 10¹⁴ Hz to 7.5 × 10¹⁴ Hz.
  - Detected by human retina (rods and cones).
• Ultraviolet (UV) Rays:
  - Wavelength: 400 nm to 1 nm.
  - Frequency: 7.5 × 10¹⁴ Hz to 3 × 10¹⁶ Hz.
  - Source: Very hot bodies, sun, electric arcs, mercury vapor lamps.
  - Uses: Sterilization and water purification (germicidal), LASIK eye surgery, forensic detection. Absorbed by atmospheric ozone layer.
• X-Rays:
  - Wavelength: 1 nm to 10⁻³ nm (10⁻¹² m).
  - Frequency: 3 × 10¹⁶ Hz to 3 × 10¹⁹ Hz.
  - Source: Bombarding heavy metal targets (tungsten) with high-energy electrons (Coolidge tube).
  - Uses: Medical diagnostic radiography, crystal structure analysis (Bragg's diffraction).
• Gamma (γ) Rays:
  - Wavelength: < 10⁻³ nm (< 10⁻¹² m).
  - Frequency: > 3 × 10¹⁹ Hz.
  - Source: Radioactive decay of atomic nuclei, nuclear reactions.
  - Uses: Cancer radiotherapy, destroying malignant tumors.""",
            explanationAdvanced = """Ozone Depletion Vulnerability:
• Atmospheric ozone (O₃) in the stratosphere absorbs harmful solar UV-B (280-315 nm) and UV-C (100-280 nm) radiation, protecting biological DNA from photochemical mutations.""",
            analogy = "The electromagnetic spectrum is like a giant musical keyboard: while sound frequencies range from low bass notes to high-pitched treble, all EM waves are light notes playing on the cosmic keyboard, where our human eyes can only see one single octave (visible light).",
            examples = listOf(
                "Visible light: λ = 500 nm => f = 3×10⁸ / (500×10⁻⁹) = 6 × 10¹⁴ Hz.",
                "Microwave oven: f = 2.45 GHz => λ = 3×10⁸ / (2.45×10⁹) = 12.2 cm."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 8 Section 8.3 Pages 280-286",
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
                id = "q_phys_emw_1",
                conceptId = "c_phys_displacement_current_em_properties",
                difficulty = "Medium",
                prompt = "A plane electromagnetic wave is propagating along the +x direction in vacuum. At a certain point in space and time, the electric field vector has an amplitude E₀ = 600 V/m oriented along the +y direction. What is the amplitude and direction of the corresponding magnetic field vector B₀? (Take c = 3.0 × 10⁸ m/s)",
                explanation = "In an electromagnetic wave traveling in vacuum:\nAmplitude relation: B₀ = E₀ / c\nB₀ = 600 V/m / (3.0 × 10⁸ m/s) = 2.0 × 10⁻⁶ T = 2.0 μT.\nDirection relation: The wave propagates along the direction of the Poynting vector S = (1/μ₀) E × B.\nGiven propagation is along +x (î) and E is along +y (ĵ):\nĵ × B̂ = î => B̂ must be along the +z direction (k̂), since ĵ × k̂ = î.\nTherefore, B₀ = 2.0 × 10⁻⁶ T along +z.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_emw_1_a", questionId = "q_phys_emw_1", label = "A", text = "2.0 × 10⁻⁶ T along +z axis", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_emw_1_b", questionId = "q_phys_emw_1", label = "B", text = "2.0 × 10⁻⁶ T along -z axis", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_emw_1_c", questionId = "q_phys_emw_1", label = "C", text = "1.8 × 10¹¹ T along +z axis", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_emw_1_d", questionId = "q_phys_emw_1", label = "D", text = "2.0 × 10⁻⁶ T along +y axis", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_emw_2",
                conceptId = "c_phys_displacement_current_em_properties",
                difficulty = "Hard",
                prompt = "A parallel plate capacitor having circular plates of radius R is being charged by a steady external conduction current I_c. What is the magnitude of the displacement current passing through a coaxial circular area of radius r (where r < R) parallel to and situated between the capacitor plates?",
                explanation = "Between the circular capacitor plates of area A = π R², the total displacement current equals the conduction current: I_d_total = I_c.\nAssuming uniform electric field distribution across the plate area, the electric flux through a concentric circular loop of radius r is:\nΦ_E = E × (π r²).\nDisplacement current through this sub-area is:\nI_d(r) = ε₀ (dΦ_E / dt) = ε₀ (π r²) (dE / dt) = (π r² / π R²) × [ ε₀ (π R²) (dE / dt) ] = I_c × (r² / R²).",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_emw_2_a", questionId = "q_phys_emw_2", label = "A", text = "I_c (r² / R²)", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_emw_2_b", questionId = "q_phys_emw_2", label = "B", text = "I_c (r / R)", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_emw_2_c", questionId = "q_phys_emw_2", label = "C", text = "I_c", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_emw_2_d", questionId = "q_phys_emw_2", label = "D", text = "I_c (R² / r²)", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_emw_3",
                conceptId = "c_phys_displacement_current_em_properties",
                difficulty = "Easy",
                prompt = "In a freely propagating plane electromagnetic wave traveling through empty vacuum, how is the total energy density partitioned between the oscillating electric field and magnetic field components?",
                explanation = "In an electromagnetic wave in vacuum, the average electric energy density is <u_E> = (1/4) ε₀ E₀², and the average magnetic energy density is <u_B> = B₀² / (4 μ₀).\nSince E₀ = c B₀ and c = 1 / √(μ₀ ε₀):\n<u_E> = (1/4) ε₀ (c² B₀²) = (1/4) ε₀ [ 1 / (μ₀ ε₀) ] B₀² = B₀² / (4 μ₀) = <u_B>.\nThus, energy is shared equally (1 : 1 ratio) between electric and magnetic fields.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_emw_3_a", questionId = "q_phys_emw_3", label = "A", text = "Equally partitioned in a 1 : 1 ratio", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_emw_3_b", questionId = "q_phys_emw_3", label = "B", text = "Entirely carried by the electric field (1 : 0)", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_emw_3_c", questionId = "q_phys_emw_3", label = "C", text = "Entirely carried by the magnetic field (0 : 1)", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_emw_3_d", questionId = "q_phys_emw_3", label = "D", text = "Partitioned in a ratio of c : 1", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_emw_4",
                conceptId = "c_phys_em_spectrum",
                difficulty = "Easy",
                prompt = "Which of the following correctly displays the electromagnetic radiations arranged in strictly increasing order of frequency?",
                explanation = "The electromagnetic spectrum ordered by increasing frequency (decreasing wavelength) is:\nRadio waves < Microwaves < Infrared rays < Visible light < Ultraviolet rays < X-rays < Gamma rays.\nAmong the options, Radio waves < Infrared < Visible light < X-rays is strictly increasing in frequency.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_emw_4_a", questionId = "q_phys_emw_4", label = "A", text = "Radio waves < Infrared < Visible light < X-rays", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_emw_4_b", questionId = "q_phys_emw_4", label = "B", text = "Gamma rays < X-rays < Ultraviolet < Visible light", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_emw_4_c", questionId = "q_phys_emw_4", label = "C", text = "Microwaves < Radio waves < Infrared < Ultraviolet", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_emw_4_d", questionId = "q_phys_emw_4", label = "D", text = "X-rays < Ultraviolet < Visible light < Microwaves", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_emw_5",
                conceptId = "c_phys_em_spectrum",
                difficulty = "Easy",
                prompt = "Which segment of the electromagnetic spectrum is widely utilized in water purifiers for sterilizing and killing bacteria, and in ophthalmic LASIK eye surgery?",
                explanation = "Ultraviolet (UV) radiation (wavelength range ~100 nm to 400 nm) has sufficient photon energy to disrupt biological DNA, making it an effective germicidal agent in modern water purification systems.\nBecause UV lasers can be focused into extremely narrow beams for precise corneal reshaping without thermal damage, they are used in precision LASIK eye surgery.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_emw_5_a", questionId = "q_phys_emw_5", label = "A", text = "Ultraviolet (UV) rays", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_emw_5_b", questionId = "q_phys_emw_5", label = "B", text = "Infrared rays", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_emw_5_c", questionId = "q_phys_emw_5", label = "C", text = "Microwaves", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_emw_5_d", questionId = "q_phys_emw_5", label = "D", text = "Radio waves", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_phys_displacement_current_em_properties",
            toConceptId = "c_phys_em_spectrum",
            relationType = "PREREQUISITE",
            note = "EM wave speed and propagation physics are prerequisite for classification of spectrum."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_phys_displacement_current_em_properties",
            category = "LAW",
            statement = "Speed of electromagnetic waves in vacuum: c = 1 / √(μ₀ ε₀) = E₀ / B₀.",
            ncertSourceRef = "NCERT Physics Class XII Chapter 8 Section 8.2 Page 276",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_em_spectrum",
            category = "FACT",
            statement = "Ultraviolet radiation is used in water purifiers to kill bacteria and in LASIK eye surgery.",
            ncertSourceRef = "NCERT Physics Class XII Chapter 8 Section 8.3 Page 282",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = emptyList()

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_phys_displacement_current_em_properties",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Displacement Current & EM Waves",
            coreContent = "• Displacement current: I_d = ε₀ (dΦ_E / dt); between capacitor plates I_d = I_c\n• Speed in vacuum: c = 1/√(μ₀ ε₀) = E₀ / B₀ = 3 × 10⁸ m/s\n• Wave direction: k̂ = Ê × B̂ (transverse wave)\n• Energy partition: Electric and magnetic energy densities are strictly EQUAL: <u_E> = <u_B> = (1/4) ε₀ E₀²\n• Radiation pressure: P = I/c (absorbed), P = 2I/c (reflected).",
            highYieldPoints = listOf(
                "Energy is equally divided between electric and magnetic fields in an EM wave.",
                "E and B vectors are in phase, but mutually perpendicular to each other and to the direction of propagation."
            ),
            trapsToAvoid = listOf(
                "Do not forget: although E is much larger than B in magnitude (E₀ = c B₀), their energy contributions are exactly equal!"
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 8 Pages 269-279",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_em_spectrum",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Electromagnetic Spectrum",
            coreContent = "• Frequency order: Radio < Micro < Infrared < Visible < UV < X-ray < Gamma\n• Wavelength order: Gamma < X-ray < UV < Visible < Infrared < Micro < Radio\n• Uses: Radio (broadcasting), Micro (RADAR, oven), IR (heat, remotes, greenhouse), UV (sterilization, water purifiers, LASIK), X-rays (bones, radiography), Gamma (tumor therapy).",
            highYieldPoints = listOf(
                "Microwave ovens operate by resonant absorption in polar water molecules.",
                "Ozone in stratosphere absorbs hazardous solar UV rays."
            ),
            trapsToAvoid = listOf(
                "Pay strict attention to whether the question asks for increasing FREQUENCY or increasing WAVELENGTH!"
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 8 Pages 280-285",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_phys_displacement_current_em_properties",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 8: Electromagnetic Waves",
            section = "8.2 Electromagnetic Waves",
            page = "Pages 273-278",
            sourceReference = "NCERT Physics Class XII, Ch 8, Sec 8.2",
            sourceLocation = "Equations 8.7 and 8.9",
            evidenceText = "The speed of electromagnetic waves in vacuum is c = 1/√(μ₀ ε₀). Also c = E₀ / B₀.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        ),
        SourceEvidenceEntity(
            conceptId = "c_phys_em_spectrum",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 8: Electromagnetic Waves",
            section = "8.3 Electromagnetic Spectrum",
            page = "Pages 280-284",
            sourceReference = "NCERT Physics Class XII, Ch 8, Sec 8.3",
            sourceLocation = "Subsections 8.3.1 to 8.3.7",
            evidenceText = "Ultraviolet light has germicidal properties and is used to kill bacteria in water purifiers.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_phys_displacement_current_em_properties",
            claimText = "In an electromagnetic wave in vacuum, average electric energy density equals average magnetic energy density.",
            claimType = "THEOREM",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 277"
        ),
        ContentClaimEntity(
            conceptId = "c_phys_em_spectrum",
            claimText = "Ultraviolet light is utilized in water purifiers for bactericidal action and in ophthalmic eye surgery.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 282"
        )
    )
}

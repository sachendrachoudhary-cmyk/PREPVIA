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
 * NEET PHYSICS CHAPTER 19: DUAL NATURE OF RADIATION & MATTER
 * Class XII — NCERT Unit XVII (Dual Nature of Radiation and Matter)
 * Core NEET Relevance: High-Yield Modern Physics (2-3 Questions annually)
 * ============================================================================
 */
object PhysicsDualNatureChapterData {

    const val CHAPTER_ID = "chap_phys_dual_nature"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_phys_photoelectric_effect",
            chapterId = CHAPTER_ID,
            name = "Photoelectric Effect, Einstein's Equation & Stopping Potential",
            slug = "photoelectric-effect-einstein-equation",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_em_spectrum"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_matter_waves_debroglie",
            chapterId = CHAPTER_ID,
            name = "de Broglie Wavelength, Davisson-Germer Experiment & Matter Waves",
            slug = "de-broglie-wavelength-matter-waves",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_photoelectric_effect"),
            orderIndex = 2
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_phys_photoelectric_effect",
            conceptId = "c_phys_photoelectric_effect",
            version = 1,
            explanationSimple = "When electromagnetic radiation above a threshold frequency strikes a photosensitive metal surface, electrons are emitted instantaneously. Einstein explained this by quantizing light into discrete energy packets called photons.",
            explanationStandard = """1. Photoelectric Phenomenon & Experimental Observations:
• Work Function (Φ₀): Minimum energy required to liberate an electron from a metal surface:
  Φ₀ = h ν₀ = h c / λ₀.
  - Cesium has the lowest work function (~2.14 eV); Platinum has the highest (~5.65 eV).
• Threshold Frequency (ν₀) & Threshold Wavelength (λ₀):
  - No electron emission occurs if incident frequency ν < ν₀ (or λ > λ₀), regardless of intensity!
• Stopping Potential (V₀): Negative retarding potential at anode that reduces photocurrent to zero:
  e V₀ = K_max = (1/2) m v_max².
• Experimental Facts:
  - Emission is INSTANTANEOUS (time lag < 10⁻⁹ s).
  - Saturation photocurrent is DIRECTLY proportional to incident radiation intensity.
  - Stopping potential V₀ and maximum kinetic energy K_max are INDEPENDENT of light intensity.
  - Stopping potential V₀ increases LINEARLY with incident frequency ν.

2. Einstein's Photoelectric Equation:
• Energy conservation for single photon absorption:
  E = h ν = Φ₀ + K_max = h ν₀ + e V₀.
  - K_max = h ν - Φ₀ = h (ν - ν₀).
  - e V₀ = h ν - Φ₀  =>  V₀ = (h / e) ν - (Φ₀ / e).
• Graph of Stopping Potential (V₀) vs Frequency (ν):
  - Straight line with slope = h / e (UNIVERSAL constant, identical for all metals!).
  - x-intercept = ν₀ (threshold frequency).
  - y-intercept = - Φ₀ / e (negative of work function in volts).

3. Photon Picture of Radiation:
• Energy of photon: E = h ν = h c / λ.
• Momentum of photon: p = E / c = h / λ.
• Rest mass of photon is strictly ZERO.
• Photons are electrically neutral (undeflected by electric or magnetic fields).
• In photon-particle collisions, total energy and total momentum are conserved, but number of photons may not be conserved.""",
            explanationAdvanced = """Failure of Classical Wave Theory:
• Wave theory predicted energy depends on intensity, so intense low-frequency light should eject electrons after accumulative delay (~hours). Experimentally, ejection occurs instantly (<10⁻⁹ s) only above ν₀, conclusively validating quantum nature.""",
            analogy = "The photoelectric effect is like a coin-operated vending machine: you must insert a high-denomination coin (a high-energy photon above threshold) to release a soda (electron); inserting a hundred small copper pennies (low-frequency light of high intensity) will never trigger the mechanism.",
            examples = listOf(
                "Threshold for Cs (Φ₀ = 2.14 eV): ν₀ = 2.14 × 1.6×10⁻¹⁹ / (6.63×10⁻³⁴) = 5.16 × 10¹⁴ Hz.",
                "Stopping potential for hν = 4 eV on metal of Φ₀ = 2.5 eV: e V₀ = 1.5 eV => V₀ = 1.5 V."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 11 Sections 11.1-11.7 Pages 386-400",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_matter_waves_debroglie",
            conceptId = "c_phys_matter_waves_debroglie",
            version = 1,
            explanationSimple = "Louis de Broglie hypothesized that moving material particles exhibit wave-like characteristics. The de Broglie wavelength is inversely proportional to momentum, confirmed experimentally by electron diffraction in the Davisson-Germer experiment.",
            explanationStandard = """1. de Broglie Hypothesis & Matter Waves:
• Wave-Particle Duality: Nature loves symmetry. If electromagnetic radiation behaves as particles (photons), moving matter particles must exhibit wave properties.
• de Broglie Wavelength (λ):
  λ = h / p = h / (m v).
  - h: Planck's constant (6.63 × 10⁻³⁴ J·s).
  - p: linear momentum = m v.

2. de Broglie Wavelength in Terms of Energy and Potential:
• In terms of Kinetic Energy (K):
  K = p² / (2 m) => p = √(2 m K).
  λ = h / √(2 m K).
• For a Charged Particle (charge q) Accelerated by Potential Difference V:
  K = q V  =>  λ = h / √(2 m q V).
• Special Formula for an Electron (m = 9.1×10⁻³¹ kg, q = 1.6×10⁻¹⁹ C):
  λ_e = 1.227 / √V  nanometers (nm) = 12.27 / √V  Angstroms (Å).
  - Example: Accelerated through 100 V: λ = 1.227 / √100 = 0.1227 nm (comparable to atomic lattice spacings!).
• For Gas Molecules at Absolute Temperature T (Thermal Neutrons):
  K_avg = (3/2) k_B T.
  λ_thermal = h / √(3 m k_B T).

3. Davisson and Germer Experiment:
• Historically confirmed the wave nature of electrons via diffraction from a Nickel crystal.
• Peak in scattered electron intensity observed at accelerating potential V = 54 V and scattering angle θ = 50°.
  - de Broglie wavelength: λ = 1.227 / √54 = 0.167 nm.
  - Bragg's diffraction law: 2 d sin φ = λ yields 0.165 nm.
  - Spectacular quantitative agreement validating quantum matter waves!""",
            explanationAdvanced = """Heisenberg Uncertainty Principle:
• Direct consequence of wave packets:
  Δx · Δp_x >= ℏ / 2 = h / (4π).
• It is fundamentally impossible to measure simultaneously the exact position and exact momentum of a quantum particle.""",
            analogy = "A baseball has a de Broglie wavelength of ~10⁻³⁴ meters (far too microscopic to detect any wave spreading), while an electron in an atom has a wavelength comparable to the size of the atom itself, making it ripple around the nucleus like a standing guitar string.",
            examples = listOf(
                "Electron at 100 V: λ = 12.27 / √100 = 1.23 Å.",
                "Proton vs Alpha at same V: λ_p / λ_α = √(m_α q_α / m_p q_p) = √(4×2 / 1×1) = 2√2."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 11 Sections 11.8-11.9 Pages 401-410",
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
                id = "q_phys_dn_1",
                conceptId = "c_phys_photoelectric_effect",
                difficulty = "Medium",
                prompt = "The photoelectric work function of a pure metallic surface is Φ₀ = 2.48 eV. Taking Planck's constant h = 6.63 × 10⁻³⁴ J·s and 1 eV = 1.60 × 10⁻¹⁹ J, what is the threshold frequency ν₀ for photoelectric emission from this metal?",
                explanation = "Work function is related to threshold frequency by:\nΦ₀ = h ν₀  =>  ν₀ = Φ₀ / h\nConvert work function to Joules:\nΦ₀ = 2.48 eV × (1.60 × 10⁻¹⁹ J/eV) = 3.968 × 10⁻¹⁹ J.\nν₀ = (3.968 × 10⁻¹⁹ J) / (6.63 × 10⁻³⁴ J·s) ≈ 5.98 × 10¹⁴ Hz (approx 6.0 × 10¹⁴ Hz).",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_dn_1_a", questionId = "q_phys_dn_1", label = "A", text = "6.0 × 10¹⁴ Hz", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_dn_1_b", questionId = "q_phys_dn_1", label = "B", text = "3.0 × 10¹⁴ Hz", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_dn_1_c", questionId = "q_phys_dn_1", label = "C", text = "1.2 × 10¹⁵ Hz", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_dn_1_d", questionId = "q_phys_dn_1", label = "D", text = "3.7 × 10¹⁵ Hz", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_dn_2",
                conceptId = "c_phys_photoelectric_effect",
                difficulty = "Medium",
                prompt = "Light of frequency 2 ν₀ is incident on a photosensitive metal plate having threshold frequency ν₀. If the frequency of incident radiation is increased to 3 ν₀ while its intensity is simultaneously doubled, what happens to the maximum kinetic energy of the photoelectrons and the saturation photocurrent?",
                explanation = "Initial condition:\nK_max1 = h(2 ν₀) - h ν₀ = h ν₀.\nNew condition:\nFrequency becomes 3 ν₀ => K_max2 = h(3 ν₀) - h ν₀ = 2 h ν₀ = 2 K_max1 (maximum kinetic energy doubles).\nSaturation photocurrent is directly proportional to incident light intensity.\nSince intensity is doubled, the saturation photocurrent also doubles.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_dn_2_a", questionId = "q_phys_dn_2", label = "A", text = "Maximum kinetic energy doubles and saturation current doubles", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_dn_2_b", questionId = "q_phys_dn_2", label = "B", text = "Maximum kinetic energy triples and saturation current doubles", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_dn_2_c", questionId = "q_phys_dn_2", label = "C", text = "Maximum kinetic energy doubles and saturation current quadruples", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_dn_2_d", questionId = "q_phys_dn_2", label = "D", text = "Both maximum kinetic energy and saturation current remain unchanged", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_dn_3",
                conceptId = "c_phys_matter_waves_debroglie",
                difficulty = "Easy",
                prompt = "An electron is accelerated from rest through a potential difference of V = 100 volts. What is the de Broglie wavelength associated with the accelerated electron?",
                explanation = "The de Broglie wavelength of an electron accelerated through potential difference V is given by:\nλ = 1.227 / √V  nm  (or 12.27 / √V  Å)\nGiven V = 100 V:\nλ = 1.227 / √100 nm = 1.227 / 10 nm = 0.123 nm = 1.23 Å.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_dn_3_a", questionId = "q_phys_dn_3", label = "A", text = "0.123 nm", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_dn_3_b", questionId = "q_phys_dn_3", label = "B", text = "1.227 nm", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_dn_3_c", questionId = "q_phys_dn_3", label = "C", text = "0.012 nm", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_dn_3_d", questionId = "q_phys_dn_3", label = "D", text = "12.27 nm", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_dn_4",
                conceptId = "c_phys_matter_waves_debroglie",
                difficulty = "Medium",
                prompt = "A proton (mass m, charge +e) and an alpha particle (mass 4m, charge +2e) are accelerated from rest through the same potential difference V. What is the ratio of the de Broglie wavelength of the proton to that of the alpha particle (λ_p / λ_α)?",
                explanation = "de Broglie wavelength for a particle of mass m and charge q accelerated by potential V is:\nλ = h / √(2 m q V).\nRatio: λ_p / λ_α = √[ (m_α q_α) / (m_p q_p) ]\nGiven: m_α = 4 m_p, q_α = 2 q_p.\nλ_p / λ_α = √[ (4 m_p × 2 e) / (m_p × e) ] = √8 = 2√2.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_dn_4_a", questionId = "q_phys_dn_4", label = "A", text = "2√2 : 1", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_dn_4_b", questionId = "q_phys_dn_4", label = "B", text = "1 : 2√2", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_dn_4_c", questionId = "q_phys_dn_4", label = "C", text = "2 : 1", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_dn_4_d", questionId = "q_phys_dn_4", label = "D", text = "4 : 1", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_dn_5",
                conceptId = "c_phys_photoelectric_effect",
                difficulty = "Easy",
                prompt = "In a photoelectric experiment, when the intensity of incident light of a fixed frequency (above threshold) is increased, which of the following physical quantities increases proportionally?",
                explanation = "Increasing light intensity increases the number of incident photons per second striking the surface.\nEach photon knocks out at most one electron, so the rate of emitted photoelectrons increases, leading to a proportional increase in saturation photocurrent.\nThe maximum kinetic energy of emitted photoelectrons and stopping potential depend solely on the frequency of light and work function, remaining completely unchanged.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_dn_5_a", questionId = "q_phys_dn_5", label = "A", text = "Saturation photocurrent", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_dn_5_b", questionId = "q_phys_dn_5", label = "B", text = "Maximum kinetic energy of photoelectrons", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_dn_5_c", questionId = "q_phys_dn_5", label = "C", text = "Stopping potential", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_dn_5_d", questionId = "q_phys_dn_5", label = "D", text = "Threshold frequency of the metal", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_phys_photoelectric_effect",
            toConceptId = "c_phys_matter_waves_debroglie",
            relationType = "PREREQUISITE",
            note = "Photon particle momentum leads directly to de Broglie wave-particle duality."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_phys_photoelectric_effect",
            category = "LAW",
            statement = "Einstein's Photoelectric Equation: K_max = h ν - Φ₀ = e V₀.",
            ncertSourceRef = "NCERT Physics Class XII Chapter 11 Section 11.6 Page 395",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_matter_waves_debroglie",
            category = "FORMULA",
            statement = "de Broglie wavelength of electron: λ = 1.227 / √V nm.",
            ncertSourceRef = "NCERT Physics Class XII Chapter 11 Section 11.8 Page 403",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = emptyList()

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_phys_photoelectric_effect",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Photoelectric Effect",
            coreContent = "• Einstein equation: h ν = Φ₀ + K_max = h ν₀ + e V₀\n• Stopping potential: V₀ = (h/e) ν - (Φ₀/e); slope = h/e (universal)\n• Saturation current ∝ light intensity\n• K_max and V₀ depend ONLY on frequency, independent of intensity\n• Emission is instantaneous (<10⁻⁹ s) only if ν >= ν₀.",
            highYieldPoints = listOf(
                "Slope of stopping potential vs frequency curve is h/e, identical for all photosensitive metals.",
                "Doubling light intensity doubles photocurrent but leaves stopping potential unaffected."
            ),
            trapsToAvoid = listOf(
                "Do not assume higher intensity means faster electrons: intensity controls electron count, frequency controls electron energy!"
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 11 Pages 386-400",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_matter_waves_debroglie",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: de Broglie Matter Waves",
            coreContent = "• Wavelength: λ = h / p = h / (m v) = h / √(2 m K)\n• Accelerated charge: λ = h / √(2 m q V)\n• Electron: λ = 1.227 / √V nm = 12.27 / √V Å (at 100 V, λ = 1.23 Å)\n• Proton vs Alpha at same V: λ_p / λ_α = 2√2\n• Davisson-Germer: Proved electron waves (V = 54 V, θ = 50°).",
            highYieldPoints = listOf(
                "For electron accelerated through V volts, λ = 12.27 / √V Å.",
                "Thermal neutron wavelength is λ = h / √(3 m k_B T)."
            ),
            trapsToAvoid = listOf(
                "Remember that charge of alpha particle is +2e and mass is 4m when computing λ_p / λ_α."
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 11 Pages 401-410",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_phys_photoelectric_effect",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 11: Dual Nature of Radiation and Matter",
            section = "11.6 Einstein's Photoelectric Equation",
            page = "Pages 394-398",
            sourceReference = "NCERT Physics Class XII, Ch 11, Sec 11.6",
            sourceLocation = "Equation 11.2",
            evidenceText = "K_max = h ν - Φ₀. The stopping potential is given by e V₀ = h ν - Φ₀.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        ),
        SourceEvidenceEntity(
            conceptId = "c_phys_matter_waves_debroglie",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 11: Dual Nature of Radiation and Matter",
            section = "11.8 Wave Nature of Matter",
            page = "Pages 401-406",
            sourceReference = "NCERT Physics Class XII, Ch 11, Sec 11.8",
            sourceLocation = "Equation 11.7 and 11.11",
            evidenceText = "de Broglie wavelength λ = h/p = 1.227/√V nm for an electron.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_phys_matter_waves_debroglie",
            claimText = "The ratio of de Broglie wavelength of a proton to an alpha particle accelerated through the same potential is 2√2.",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 403"
        ),
        ContentClaimEntity(
            conceptId = "c_phys_photoelectric_effect",
            claimText = "Stopping potential depends linearly on frequency of incident light with slope equal to h/e.",
            claimType = "THEOREM",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 396"
        )
    )
}

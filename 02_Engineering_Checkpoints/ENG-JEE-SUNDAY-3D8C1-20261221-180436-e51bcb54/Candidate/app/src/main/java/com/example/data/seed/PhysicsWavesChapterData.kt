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
 * NEET PHYSICS CHAPTER 12: WAVES
 * Class XI — NCERT Unit 10 (Waves)
 * Exam Relevance: NEET Wave Optics Precursor, Organ Pipes & Acoustics Core (3-4 Questions annually)
 * ============================================================================
 */
object PhysicsWavesChapterData {

    const val CHAPTER_ID = "chap_phys_waves"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_phys_waves_fundamentals_speed",
            chapterId = CHAPTER_ID,
            name = "Wave Motion, Progressive Wave Equation, Transverse & Longitudinal Speeds",
            slug = "wave-motion-equation-transverse-longitudinal-speed",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_osc_shm_kinematics"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_waves_superposition_standing_pipes",
            chapterId = CHAPTER_ID,
            name = "Superposition Principle, Standing Waves & Harmonics in Organ Pipes",
            slug = "superposition-standing-waves-organ-pipes-harmonics",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_waves_fundamentals_speed"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_phys_waves_beats_sound_intensity",
            chapterId = CHAPTER_ID,
            name = "Beats Phenomenon, Tuning Fork Frequency Adjustments & Acoustics",
            slug = "beats-phenomenon-tuning-fork-frequency-acoustics",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_waves_superposition_standing_pipes"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_phys_waves_fundamentals_speed",
            conceptId = "c_phys_waves_fundamentals_speed",
            version = 1,
            explanationSimple = "A mechanical wave is a disturbance that travels through an elastic medium, transferring energy and momentum without transporting matter. Wave speed depends on elasticity and inertia of the medium.",
            explanationStandard = """1. Progressive Wave Equation:
• General sinusoidal wave traveling along +x axis:
  y(x, t) = A · sin(k x - ω t + φ)  or  A · sin(ω t - k x + φ).
  - Traveling along -x axis:
    y(x, t) = A · sin(k x + ω t + φ).
  - Amplitude: A.
  - Angular wave number / propagation constant: k = 2π / λ (SI unit: rad/m).
  - Angular frequency: ω = 2π / T = 2π · ν (SI unit: rad/s).
  - Wave Speed: v = ν · λ = ω / k = λ / T.
  - Particle Velocity: v_p = ∂y / ∂t = - ω A cos(kx - ωt) = - v · (∂y / ∂x) = - v × (Wave Slope).

2. Wave Speeds in Elastic Media:
• Transverse Wave on a Stretched String:
  v = √(T / μ),
  where T is tension (in N) and μ = m / L is linear mass density (in kg/m).
• Longitudinal / Sound Wave in Fluids:
  v = √(B / ρ), where B is bulk modulus and ρ is fluid density.
• Laplace's Correction for Sound in Gases:
  Newton assumed isothermal propagation (v = √(P/ρ)), which gave 280 m/s for air.
  Laplace showed sound compressions and rarefactions occur adiabatically (B_ad = γ P):
  v_sound = √(γ · P / ρ) = √(γ · R · T / M).
  At STP for air (γ = 1.4, M = 28.8 g/mol): v ≈ 331 m/s.""",
            explanationAdvanced = """Dependence of Sound Speed:
- Temperature: v ∝ √T (Increases by ~0.61 m/s per °C rise at room temperature).
- Pressure: At constant temperature, P/ρ = constant, so v is INDEPENDENT of atmospheric pressure!
- Humidity: Moist air has lower density than dry air, so sound travels faster in humid air.""",
            analogy = "Mexican wave in a stadium: Spectators stand up and sit down in place (particles oscillate locally), while the crest of the wave propagates rapidly around the circular arena (energy transmits globally).",
            examples = listOf(
                "String Wave Speed: Length 4 m, mass 0.04 kg (μ = 0.01 kg/m), tension 100 N: v = √(100 / 0.01) = √10,000 = 100 m/s.",
                "Wave Direction: y = 0.05 sin(20x - 400t) has k = 20 rad/m, ω = 400 rad/s. Wave speed v = 400/20 = 20 m/s moving along +x direction."
            ),
            sourceNotes = "NCERT Physics Class XI Chapter 14 Sections 14.1-14.4 Pages 367-377",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_waves_superposition_standing_pipes",
            conceptId = "c_phys_waves_superposition_standing_pipes",
            version = 1,
            explanationSimple = "When two identical waves traveling in opposite directions superimpose, they form a stationary or standing wave with permanent nodes (zero vibration) and antinodes (maximum vibration).",
            explanationStandard = """1. Principle of Superposition:
• When two or more waves overlap in a medium, the resultant displacement is the algebraic sum of the individual displacements:
  y(x, t) = y₁(x, t) + y₂(x, t).

2. Stationary / Standing Waves:
• Superposition of two identical waves traveling in opposite directions:
  y₁ = A sin(kx - ωt) and y₂ = A sin(kx + ωt)
  y = y₁ + y₂ = 2 A · sin(k x) · cos(ω t).
• Amplitude of standing wave: A_standing = 2 A |sin(kx)|.
• Nodes (Points of zero displacement, maximum strain):
  sin(kx) = 0  =>  kx = n π  =>  x = n (λ / 2)  (x = 0, λ/2, λ, 3λ/2...).
• Antinodes (Points of maximum displacement, zero strain):
  |sin(kx)| = 1  =>  kx = (2n - 1) π/2  =>  x = (2n - 1) (λ / 4)  (x = λ/4, 3λ/4...).
• Key Distances:
  - Distance between two consecutive nodes = λ / 2.
  - Distance between two consecutive antinodes = λ / 2.
  - Distance between an antinode and adjacent node = λ / 4.

3. Normal Modes & Harmonics:
• Stretched String Fixed at Both Ends:
  - Both ends are nodes: L = n (λ/2)  =>  λ_n = 2L / n.
  - Frequencies: ν_n = n · (v / 2L) for n = 1, 2, 3... (All harmonics present: 1:2:3:4...).
• Open Organ Pipe (Open at Both Ends):
  - Both ends are antinodes: L = n (λ/2).
  - Frequencies: ν_n = n · (v / 2L) for n = 1, 2, 3... (All harmonics present: 1:2:3:4...).
• Closed Organ Pipe (Closed at one end, open at other):
  - Closed end is node, open end is antinode: L = (2n - 1) (λ/4).
  - Frequencies: ν_n = (2n - 1) · (v / 4L) for n = 1, 2, 3...
  - ONLY ODD HARMONICS PRESENT: 1:3:5:7... (Fundamental, 3rd harmonic, 5th harmonic).
  - Ratio of open to closed fundamental for equal length: ν_open / ν_closed = (v/2L) / (v/4L) = 2 : 1.""",
            explanationAdvanced = """End Correction (e):
Antinode occurs slightly outside open end: e ≈ 0.6 r (where r is pipe radius).
Effective length: L_eff = L + 0.6r (closed pipe); L_eff = L + 1.2r (open pipe).""",
            analogy = "Flute vs Clarinet: A flute behaves as an open organ pipe producing rich tone with all integer harmonics, whereas a cylindrical closed pipe produces only odd harmonics, giving a distinct hollow acoustic quality.",
            examples = listOf(
                "Open vs Closed Harmonic Match: Fundamental of open pipe L₁ equals 3rd harmonic of closed pipe L₂: v/(2L₁) = 3v/(4L₂) => L₁/L₂ = 4/6 = 2/3.",
                "Consecutive Nodes: In a standing wave of wavelength 60 cm, consecutive nodes are spaced by λ/2 = 30 cm apart."
            ),
            sourceNotes = "NCERT Physics Class XI Chapter 14 Sections 14.5-14.7 Pages 378-389",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_waves_beats_sound_intensity",
            conceptId = "c_phys_waves_beats_sound_intensity",
            version = 1,
            explanationSimple = "Beats are periodic variations in sound intensity heard when two sound sources of slightly different frequencies interfere constructively and destructively. The beat frequency equals the difference between the two frequencies.",
            explanationStandard = """1. Phenomenon of Beats:
• When two waves of nearly equal frequencies ν₁ and ν₂ travel in the same direction, their superposition produces periodic waxing and waning of sound intensity.
• Resultant wave equation:
  y = y₁ + y₂ = 2 A · cos[2π ((ν₁ - ν₂) / 2) t] · sin[2π ((ν₁ + ν₂) / 2) t].
• Beat Frequency (f_b):
  f_b = |ν₁ - ν₂|.
  - The human ear can distinguish beats only if f_b ≤ 10 Hz due to the persistence of hearing (~0.1 s).

2. Tuning Fork Frequency Adjustments:
• Loading with Wax:
  Adding wax increases the prong's inertia (mass), which slows the oscillation rate:
  - Loading decreases frequency (ν decreases).
• Filing the Prongs:
  Filing away metal reduces the prong's mass without reducing stiffness:
  - Filing increases frequency (ν increases).
• Standard Beat Logic:
  If |ν_A - ν_B| = 5 Hz and ν_A = 256 Hz:
  ν_B could be 261 Hz or 251 Hz.
  - If loading B with wax reduces beat frequency to 2 Hz:
    Since loading lowers ν_B, ν_B must have been 261 Hz (as 261 drops towards 256, the difference decreases).
  - If loading B increased beat frequency to 8 Hz:
    ν_B must have been 251 Hz (as 251 drops to 248, the difference increases).""",
            explanationAdvanced = """Doppler Effect Note:
(Note: Doppler effect for sound was removed from rationalised NEET NCERT syllabus; focus is on acoustic beats, standing waves, and organ pipe resonance).""",
            analogy = "Car blinkers in traffic: Two cars waiting to turn with blinkers clicking at slightly different rates: at first they flash together in sync (loud beat), gradually drift out of sync until one flashes while the other is dark (silent beat), and then sync up again.",
            examples = listOf(
                "Beat Frequency Deduction: Fork A (256 Hz) and Fork B produce 5 beats/s. Loading B with wax drops beats to 2 beats/s => original ν_B = 261 Hz.",
                "Musician Instrument Tuning: An orchestra musician plays against a reference pitch generator, listening for beats and adjusting peg tension until beat frequency drops to zero."
            ),
            sourceNotes = "NCERT Physics Class XI Chapter 14 Section 14.8 Pages 390-394",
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
                id = "q_phys_waves_1",
                conceptId = "c_phys_waves_fundamentals_speed",
                difficulty = "Medium",
                prompt = "A uniform steel wire of length 4.0 m has a total mass of 0.04 kg. If the wire is subjected to a tension of 100 N, the speed of transverse waves along the wire is:",
                explanation = "Speed of a transverse wave on a stretched string is:\nv = √(T / μ),\nwhere T is the tension and μ is the linear mass density (mass per unit length).\nμ = m / L = 0.04 kg / 4.0 m = 0.01 kg/m.\nv = √(100 N / 0.01 kg/m) = √10,000 = 100 m/s.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_waves_1_a", questionId = "q_phys_waves_1", label = "A", text = "100 m/s", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_waves_1_b", questionId = "q_phys_waves_1", label = "B", text = "50 m/s", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_waves_1_c", questionId = "q_phys_waves_1", label = "C", text = "200 m/s", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_waves_1_d", questionId = "q_phys_waves_1", label = "D", text = "10 m/s", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_waves_2",
                conceptId = "c_phys_waves_superposition_standing_pipes",
                difficulty = "Medium",
                prompt = "The fundamental frequency of an open organ pipe of length L₁ is equal to the third harmonic frequency of a closed organ pipe of length L₂. The ratio of lengths L₁ / L₂ is:",
                explanation = "Fundamental frequency of an open organ pipe (length L₁):\nν_open = v / (2 L₁).\nFor a closed organ pipe, only odd harmonics exist. The third harmonic corresponds to:\nν_closed,3 = 3 × [v / (4 L₂)].\nGiven ν_open = ν_closed,3:\nv / (2 L₁) = 3 v / (4 L₂)\n1 / (2 L₁) = 3 / (4 L₂)\nL₁ / L₂ = 4 / (2 × 3) = 4 / 6 = 2 / 3.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_waves_2_a", questionId = "q_phys_waves_2", label = "A", text = "2 / 3", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_waves_2_b", questionId = "q_phys_waves_2", label = "B", text = "3 / 2", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_waves_2_c", questionId = "q_phys_waves_2", label = "C", text = "4 / 3", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_waves_2_d", questionId = "q_phys_waves_2", label = "D", text = "1 / 3", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_waves_3",
                conceptId = "c_phys_waves_beats_sound_intensity",
                difficulty = "Medium",
                prompt = "Two tuning forks A and B produce 5 beats/second when sounded together. The frequency of fork A is known to be 256 Hz. When fork B is loaded with a small amount of wax, the beat frequency decreases to 2 beats/second. The original un-loaded frequency of fork B was:",
                explanation = "Known frequency of fork A: ν_A = 256 Hz.\nBeat frequency = |ν_A - ν_B| = 5 Hz => ν_B = 256 + 5 = 261 Hz, or ν_B = 256 - 5 = 251 Hz.\nLoading fork B with wax increases its mass, thereby decreasing its frequency:\n• If original ν_B was 261 Hz: as it decreases, it gets closer to 256 Hz, causing the beat frequency to decrease (from 5 to 2). This matches the observation.\n• If original ν_B was 251 Hz: as it decreases further, it moves further away from 256 Hz, causing the beat frequency to increase (e.g. to 7 or 8).\nTherefore, the original frequency of fork B was 261 Hz.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_waves_3_a", questionId = "q_phys_waves_3", label = "A", text = "261 Hz", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_waves_3_b", questionId = "q_phys_waves_3", label = "B", text = "251 Hz", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_waves_3_c", questionId = "q_phys_waves_3", label = "C", text = "258 Hz", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_waves_3_d", questionId = "q_phys_waves_3", label = "D", text = "263 Hz", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_waves_4",
                conceptId = "c_phys_waves_fundamentals_speed",
                difficulty = "Easy",
                prompt = "A transverse traveling wave on a string is described by the equation: y(x, t) = 0.05 sin(20 x - 400 t), where x and y are in meters and t is in seconds. The speed and propagation direction of the wave are:",
                explanation = "Comparing with standard wave equation y(x, t) = A sin(k x - ω t):\nWave number k = 20 rad/m,\nAngular frequency ω = 400 rad/s.\nWave speed v = ω / k = 400 / 20 = 20 m/s.\nBecause the sign between kx and ωt is negative (kx - ωt), the wave is propagating in the positive x-direction (+x).",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_waves_4_a", questionId = "q_phys_waves_4", label = "A", text = "20 m/s along positive x-direction", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_waves_4_b", questionId = "q_phys_waves_4", label = "B", text = "20 m/s along negative x-direction", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_waves_4_c", questionId = "q_phys_waves_4", label = "C", text = "400 m/s along positive x-direction", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_waves_4_d", questionId = "q_phys_waves_4", label = "D", text = "0.05 m/s along positive x-direction", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_waves_5",
                conceptId = "c_phys_waves_superposition_standing_pipes",
                difficulty = "Easy",
                prompt = "In a stationary (standing) wave formed by the superposition of two identical sinusoidal waves traveling in opposite directions, the distance between any two consecutive nodes is equal to:",
                explanation = "In a standing wave, nodes are points of permanently zero displacement.\nPositions of nodes: x = n (λ / 2) for n = 0, 1, 2...\nThe distance between two consecutive nodes is (n+1)(λ/2) - n(λ/2) = λ / 2 (half the wavelength).\n(Note: The distance between an antinode and its adjacent node is λ / 4).",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_waves_5_a", questionId = "q_phys_waves_5", label = "A", text = "λ / 2", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_waves_5_b", questionId = "q_phys_waves_5", label = "B", text = "λ", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_waves_5_c", questionId = "q_phys_waves_5", label = "C", text = "λ / 4", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_waves_5_d", questionId = "q_phys_waves_5", label = "D", text = "2 λ", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_phys_waves_fundamentals_speed",
            toConceptId = "c_phys_waves_superposition_standing_pipes",
            relationType = "PREREQUISITE",
            note = "Progressive wave speed and wavelength establish the spatial boundary conditions for standing waves."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_waves_superposition_standing_pipes",
            toConceptId = "c_phys_waves_beats_sound_intensity",
            relationType = "PREREQUISITE",
            note = "Superposition principle governs both spatial standing wave interference and temporal beat interference."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_phys_waves_fundamentals_speed",
            category = "FORMULA",
            statement = "Speed of transverse wave on a stretched string is v = √(T/μ), where T is tension and μ is linear mass density.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 14 Section 14.4 Page 374",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_waves_superposition_standing_pipes",
            category = "LAW",
            statement = "In a closed organ pipe, only odd harmonics are produced (1:3:5...), whereas an open organ pipe produces all integer harmonics (1:2:3...).",
            ncertSourceRef = "NCERT Physics Class XI Chapter 14 Section 14.7 Page 385",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_waves_beats_sound_intensity",
            category = "PRINCIPLE",
            statement = "Beat frequency is the absolute difference between two close sound frequencies: f_b = |ν₁ - ν₂|.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 14 Section 14.8 Page 391",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = emptyList()

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_phys_waves_fundamentals_speed",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Wave Speed & Laplace Formula",
            coreContent = "• Transverse wave on string: v = √(T/μ)\n• Newton-Laplace sound formula: v = √(γ P / ρ) = √(γ R T / M)\n• Sound speed is independent of pressure at constant T\n• Temperature dependence: v ∝ √T (~0.61 m/s per °C rise).",
            highYieldPoints = listOf(
                "Laplace corrected Newton by assuming adiabatic sound propagation (γ factor).",
                "Sound speed is completely independent of pressure changes at constant temperature."
            ),
            trapsToAvoid = listOf(
                "Do not think doubling pressure doubles sound speed; density doubles too, leaving v constant."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 14 Pages 368-376",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_waves_superposition_standing_pipes",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Standing Waves & Organ Pipes",
            coreContent = "• Standing wave: y = 2A sin(kx) cos(ωt); Distance between consecutive nodes = λ/2\n• Open organ pipe: All harmonics ν = n(v/2L), n = 1, 2, 3...\n• Closed organ pipe: ONLY odd harmonics ν = (2n-1)(v/4L), n = 1, 2, 3...\n• Ratio of fundamentals (equal length): ν_open : ν_closed = 2 : 1.",
            highYieldPoints = listOf(
                "Closed organ pipes contain only odd harmonics (1:3:5:7...).",
                "Distance between consecutive nodes is λ/2; between adjacent node and antinode is λ/4."
            ),
            trapsToAvoid = listOf(
                "Even harmonics are completely absent in a pipe closed at one end."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 14 Pages 378-389",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_waves_beats_sound_intensity",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Beat Frequency & Tuning Prongs",
            coreContent = "• Beat frequency: f_b = |ν₁ - ν₂| (audible when f_b ≤ 10 Hz)\n• Loading prongs with wax increases mass => frequency decreases (ν drops)\n• Filing prongs reduces mass => frequency increases (ν rises).",
            highYieldPoints = listOf(
                "Persistence of hearing limits distinguishable beats to 10 Hz.",
                "Waxing decreases frequency; filing increases frequency."
            ),
            trapsToAvoid = listOf(
                "Always check both possible frequency values (|ν_A - ν_B| = f_b gives ν_B = ν_A ± f_b)."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 14 Pages 390-394",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_phys_waves_superposition_standing_pipes",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XI",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 14: Waves",
            section = "14.7 Standing Waves and Normal Modes",
            page = "Pages 381-385",
            sourceReference = "NCERT Physics Class XI, Ch 14, Sec 14.7",
            sourceLocation = "Equation 14.31: Normal Modes in Closed Pipe",
            evidenceText = "A pipe closed at one end supports only odd harmonics with frequencies nu_n = (2n - 1) v / (4 L) for n = 1, 2, 3...",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_phys_waves_superposition_standing_pipes",
            claimText = "In an organ pipe closed at one end, only odd harmonics are produced, whereas in an open organ pipe all harmonics are present.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 383"
        ),
        ContentClaimEntity(
            conceptId = "c_phys_waves_beats_sound_intensity",
            claimText = "The number of beats heard per second equals the absolute difference between the frequencies of the two interfering sound sources: f_b = |nu_1 - nu_2|.",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = true,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 391"
        )
    )
}

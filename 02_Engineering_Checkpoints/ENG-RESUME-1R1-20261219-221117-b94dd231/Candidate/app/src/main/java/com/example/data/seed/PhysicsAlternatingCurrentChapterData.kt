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
 * NEET PHYSICS CHAPTER 16: ALTERNATING CURRENT (AC)
 * Class XII — NCERT Unit XIV (Alternating Current)
 * Core NEET Relevance: High-Yield Reactance & Resonance (2-3 Questions annually)
 * ============================================================================
 */
object PhysicsAlternatingCurrentChapterData {

    const val CHAPTER_ID = "chap_phys_alternating_current"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_phys_ac_rms_phasors",
            chapterId = CHAPTER_ID,
            name = "AC Voltage, RMS Current & Phasor Representations",
            slug = "ac-voltage-rms-current-phasors",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_faraday_lenz_emi"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_ac_lcr_circuits",
            chapterId = CHAPTER_ID,
            name = "LCR Series Circuits, Reactance & Total Impedance",
            slug = "lcr-series-circuits-impedance",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_ac_rms_phasors"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_phys_ac_resonance_transformer",
            chapterId = CHAPTER_ID,
            name = "Electrical Resonance, Power Factor & Ideal Transformers",
            slug = "ac-resonance-power-factor-transformers",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_ac_lcr_circuits"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_phys_ac_rms_phasors",
            conceptId = "c_phys_ac_rms_phasors",
            version = 1,
            explanationSimple = "Alternating current reverses direction periodically with time. Because the average current over a complete cycle is zero, AC meters measure the root-mean-square (RMS) or virtual value based on Joule heating equivalence.",
            explanationStandard = """1. Alternating EMF and Current:
• Instantaneous values:
  V(t) = V₀ sin(ω t),  I(t) = I₀ sin(ω t + φ).
  - V₀, I₀: Peak (maximum) amplitude.
  - ω = 2π f: Angular frequency (rad/s), where f is linear frequency (Hz). In India, f = 50 Hz.
• Average Value over a Complete Cycle:
  - V_avg = (1 / T) ∫₀ᵀ V₀ sin(ω t) dt = 0.
  - I_avg = 0.
• Average Value over Half Cycle (0 to T/2):
  - I_half = (2 / π) I₀ ≈ 0.637 I₀.
  - V_half = (2 / π) V₀ ≈ 0.637 V₀.

2. Root Mean Square (RMS) / Virtual / Effective Value:
• Defined by Joule Heating: Heat produced by AC through resistor R in time T equals heat produced by steady DC of value I_rms:
  I_rms² R T = ∫₀ᵀ I²(t) R dt.
• Values for Sinusoidal AC:
  I_rms = I₀ / √2 ≈ 0.707 I₀.
  V_rms = V₀ / √2 ≈ 0.707 V₀.
  - Standard domestic mains 220 V is an RMS value! Peak voltage is V₀ = 220 × √2 ≈ 311 V!
  - AC ammeters and voltmeters operate on magnetic heating effects and measure RMS values.

3. Pure Resistive Circuit:
• V = V₀ sin(ω t) => I = (V₀ / R) sin(ω t) = I₀ sin(ω t).
• Voltage and current are IN PHASE (phase angle φ = 0).""",
            explanationAdvanced = """Phasor Diagram Representation:
• A phasor is a rotating vector whose length represents peak value (V₀, I₀) rotating counter-clockwise at angular speed ω.
• Projection of the phasor on the vertical axis gives the instantaneous value.""",
            analogy = "RMS voltage is like comparing an alternating saw with a circular saw: even though the alternating saw switches back and forth, its effective cutting rate (heat generated) matches a steady blade running at 0.707 times maximum push speed.",
            examples = listOf(
                "Peak from 220 V mains: V₀ = 220 × 1.414 = 311 V.",
                "Peak current for I_rms = 5 A: I₀ = 5 × √2 = 7.07 A."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 7 Sections 7.1-7.3 Pages 233-241",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_ac_lcr_circuits",
            conceptId = "c_phys_ac_lcr_circuits",
            version = 1,
            explanationSimple = "In AC circuits, inductors and capacitors offer frequency-dependent opposition called inductive reactance and capacitive reactance. In a series LCR circuit, total opposition to current is the vector combination called impedance.",
            explanationStandard = """1. Pure Inductive and Capacitive Circuits:
• Pure Inductor (L):
  - Current lags voltage by π/2 (90°): I(t) = I₀ sin(ω t - π/2).
  - Inductive Reactance: X_L = ω L = 2π f L.
    * SI Unit: Ohm (Ω). Dimensions: [M L² T⁻³ I⁻²].
    * For DC (f = 0): X_L = 0 (inductor acts as zero-resistance short circuit).
    * For high frequency AC: X_L -> ∞ (blocks high frequency).
• Pure Capacitor (C):
  - Current leads voltage by π/2 (90°): I(t) = I₀ sin(ω t + π/2).
  - Capacitive Reactance: X_C = 1 / (ω C) = 1 / (2π f C).
    * SI Unit: Ohm (Ω). Dimensions: [M L² T⁻³ I⁻²].
    * For DC (f = 0): X_C -> ∞ (capacitor completely blocks steady DC).
    * For high frequency AC: X_C -> 0 (easily conducts high frequency).

2. Series LCR Circuit:
• Driven by V = V₀ sin(ω t):
• Phasor relation: V_net = √[ V_R² + (V_L - V_C)² ].
• Total Impedance (Z):
  Z = √[ R² + (X_L - X_C)² ] = √[ R² + (ω L - 1/(ω C))² ].
  - SI Unit of Impedance: Ohm (Ω).
• Peak and RMS current:
  I₀ = V₀ / Z,  I_rms = V_rms / Z.
• Phase Angle (φ):
  tan φ = (X_L - X_C) / R = (V_L - V_C) / V_R.
  - If X_L > X_C: φ > 0 (inductive circuit; voltage leads current).
  - If X_L < X_C: φ < 0 (capacitive circuit; current leads voltage).
  - If X_L = X_C: φ = 0 (purely resistive condition; voltage and current in phase).""",
            explanationAdvanced = """Phasor Voltage Addition:
• Note that arithmetic sum of voltages V_R + V_L + V_C generally exceeds supply voltage V!
• Voltages must be added vectorially (phasorially): V = √[ V_R² + (V_L - V_C)² ].""",
            analogy = "Reactance is like driving on sand (capacitance) vs driving into wind (inductance): resistance is friction from the road itself, and total impedance combines all three oppositions.",
            examples = listOf(
                "Inductive reactance: L = 0.2 H, f = 50 Hz => X_L = 2π × 50 × 0.2 = 62.8 Ω.",
                "Capacitive reactance: C = 10 μF, f = 50 Hz => X_C = 1 / (2π × 50 × 10⁻⁵) = 318.3 Ω."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 7 Sections 7.4-7.6 Pages 242-252",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_ac_resonance_transformer",
            conceptId = "c_phys_ac_resonance_transformer",
            version = 1,
            explanationSimple = "Resonance in a series LCR circuit occurs when inductive and capacitive reactances cancel out, minimizing impedance to pure resistance R and maximizing current. Transformers transfer AC power between circuits via mutual induction.",
            explanationStandard = """1. Electrical Resonance in Series LCR:
• Condition for Resonance:
  X_L = X_C  =>  ω₀ L = 1 / (ω₀ C).
• Resonant Angular Frequency (ω₀):
  ω₀ = 1 / √(L C).
• Resonant Linear Frequency (f₀):
  f₀ = ω₀ / (2π) = 1 / [ 2π √(L C) ].
• Key Characteristics at Resonance:
  - Net reactance is zero: X_net = X_L - X_C = 0.
  - Impedance is minimum: Z_min = R.
  - Current amplitude is maximum: I₀_max = V₀ / R.
  - Voltage and current are strictly IN PHASE: φ = 0, power factor cos φ = 1.
• Quality Factor (Q-Factor / Sharpness of Resonance):
  Q = (ω₀ L) / R = (1 / ω₀ C R) = (1 / R) √(L / C).
  - Higher Q means sharper resonance curve, enabling precise radio/TV tuning.

2. Power in AC Circuits & Power Factor:
• Instantaneous Power: P(t) = V(t) I(t).
• Average Power Dissipated:
  P_avg = V_rms I_rms cos φ.
  - cos φ = R / Z is the POWER FACTOR (0 <= cos φ <= 1).
  - Pure R: φ = 0 => cos φ = 1 => P_avg = V_rms I_rms (Maximum power dissipation).
  - Pure L or Pure C: φ = 90° => cos φ = 0 => P_avg = 0!
    * Current in pure L or C is called WATTLESS CURRENT (dissipates zero average energy).

3. Transformer:
• Device based on Mutual Induction for stepping voltage up or down with constant frequency:
• Transformation Ratio:
  V_s / V_p = N_s / N_p = I_p / I_s = k.
  - Step-up Transformer: N_s > N_p => V_s > V_p, but I_s < I_p.
  - Step-down Transformer: N_s < N_p => V_s < V_p, but I_s > I_p.
• Efficiency: η = (Output Power / Input Power) × 100% = (V_s I_s / V_p I_p) × 100%.
• Energy Losses in Real Transformers:
  - Copper loss (Joule heating in windings: I² R).
  - Iron / Eddy current loss (minimized by laminated core).
  - Hysteresis loss (minimized using soft iron core having narrow hysteresis loop).
  - Flux leakage loss (minimized by winding primary and secondary coils coaxially).""",
            explanationAdvanced = """Why High Voltage Transmission is Used:
• Transmitting power P at high voltage V reduces transmission current (I = P / V).
• Power lost as Joule heat in transmission cables is P_loss = I² R_cable = (P² R_cable) / V².
• Stepping up voltage by factor N reduces transmission heat loss by factor N²!""",
            analogy = "Electrical resonance is like pushing a child on a swing: when your push frequency matches the swing's natural frequency, even small pushes create massive oscillations because drag (reactance) cancels out.",
            examples = listOf(
                "Resonance frequency: L = 100 mH, C = 100 nF: f₀ = 1 / [2π √(0.1 × 10⁻⁷)] = 1591 Hz.",
                "Ideal transformer: V_p = 2200 V, V_s = 220 V, N_p = 1000 => N_s = 100."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 7 Sections 7.7-7.9 Pages 253-264",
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
                id = "q_phys_ac_1",
                conceptId = "c_phys_ac_rms_phasors",
                difficulty = "Easy",
                prompt = "The instantaneous voltage supplied by an alternating current source is described by the equation V(t) = 282 sin(100π t) volts. What are the peak voltage V₀ and the root-mean-square (RMS) voltage V_rms of this AC source?",
                explanation = "Comparing with standard AC voltage equation V(t) = V₀ sin(ω t):\nPeak voltage V₀ = 282 V.\nThe RMS voltage is related to peak voltage by V_rms = V₀ / √2.\nV_rms = 282 / 1.414 = 200 V (approx).",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_ac_1_a", questionId = "q_phys_ac_1", label = "A", text = "V₀ = 282 V, V_rms = 200 V", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_ac_1_b", questionId = "q_phys_ac_1", label = "B", text = "V₀ = 200 V, V_rms = 282 V", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_ac_1_c", questionId = "q_phys_ac_1", label = "C", text = "V₀ = 282 V, V_rms = 141 V", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_ac_1_d", questionId = "q_phys_ac_1", label = "D", text = "V₀ = 400 V, V_rms = 200 V", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_ac_2",
                conceptId = "c_phys_ac_lcr_circuits",
                difficulty = "Easy",
                prompt = "An ideal inductor having inductance L = (0.10 / π) H is connected across an alternating current supply operating at a frequency f = 50 Hz. The inductive reactance X_L offered by the inductor is:",
                explanation = "Inductive reactance is given by X_L = ω L = 2π f L.\nGiven: f = 50 Hz, L = 0.10 / π H.\nX_L = 2π × 50 × (0.10 / π) = 100 × 0.10 = 10.0 Ω.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_ac_2_a", questionId = "q_phys_ac_2", label = "A", text = "10.0 Ω", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_ac_2_b", questionId = "q_phys_ac_2", label = "B", text = "31.4 Ω", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_ac_2_c", questionId = "q_phys_ac_2", label = "C", text = "5.0 Ω", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_ac_2_d", questionId = "q_phys_ac_2", label = "D", text = "100.0 Ω", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_ac_3",
                conceptId = "c_phys_ac_lcr_circuits",
                difficulty = "Medium",
                prompt = "A series LCR circuit has a resistance R = 30 Ω, an inductive reactance X_L = 80 Ω, and a capacitive reactance X_C = 40 Ω connected across an AC mains supply of 200 V (RMS). The total impedance Z of the circuit and the RMS current I_rms are:",
                explanation = "Impedance of series LCR circuit is Z = √[ R² + (X_L - X_C)² ].\nZ = √[ (30)² + (80 - 40)² ] = √[ 900 + (40)² ] = √[ 900 + 1600 ] = √2500 = 50 Ω.\nRMS current: I_rms = V_rms / Z = 200 V / 50 Ω = 4.0 A.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_ac_3_a", questionId = "q_phys_ac_3", label = "A", text = "Z = 50 Ω, I_rms = 4.0 A", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_ac_3_b", questionId = "q_phys_ac_3", label = "B", text = "Z = 70 Ω, I_rms = 2.86 A", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_ac_3_c", questionId = "q_phys_ac_3", label = "C", text = "Z = 50 Ω, I_rms = 5.66 A", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_ac_3_d", questionId = "q_phys_ac_3", label = "D", text = "Z = 150 Ω, I_rms = 1.33 A", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_ac_4",
                conceptId = "c_phys_ac_resonance_transformer",
                difficulty = "Easy",
                prompt = "In a series LCR electrical circuit, which of the following conditions correctly characterizes the state of electrical resonance?",
                explanation = "Resonance in a series LCR circuit occurs when inductive reactance equals capacitive reactance: X_L = X_C.\nUnder this condition:\n- Net reactance X_net = X_L - X_C = 0.\n- Total impedance is at its absolute minimum and equals pure resistance: Z = R.\n- Current amplitude reaches its maximum value: I_max = V / R.\n- Phase angle φ = 0, giving maximum power factor cos φ = 1.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_ac_4_a", questionId = "q_phys_ac_4", label = "A", text = "X_L = X_C, impedance is minimum (Z = R), and power factor is 1", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_ac_4_b", questionId = "q_phys_ac_4", label = "B", text = "X_L = 0, impedance is zero, and power factor is 0", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_ac_4_c", questionId = "q_phys_ac_4", label = "C", text = "X_L > X_C, impedance is maximum, and voltage leads current by 90°", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_ac_4_d", questionId = "q_phys_ac_4", label = "D", text = "X_C = 0, impedance is infinite, and current drops to zero", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_ac_5",
                conceptId = "c_phys_ac_resonance_transformer",
                difficulty = "Medium",
                prompt = "An ideal step-down transformer transforms an input primary voltage of 2200 V down to a secondary output voltage of 220 V. If the primary winding contains 2000 turns, how many turns are in the secondary winding?",
                explanation = "For an ideal transformer, the turns ratio is given by:\nV_s / V_p = N_s / N_p\nGiven: V_p = 2200 V, V_s = 220 V, N_p = 2000.\n220 / 2200 = N_s / 2000\n1 / 10 = N_s / 2000\nN_s = 2000 / 10 = 200 turns.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_ac_5_a", questionId = "q_phys_ac_5", label = "A", text = "200 turns", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_ac_5_b", questionId = "q_phys_ac_5", label = "B", text = "20,000 turns", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_ac_5_c", questionId = "q_phys_ac_5", label = "C", text = "400 turns", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_ac_5_d", questionId = "q_phys_ac_5", label = "D", text = "100 turns", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_phys_ac_rms_phasors",
            toConceptId = "c_phys_ac_lcr_circuits",
            relationType = "PREREQUISITE",
            note = "Phasor foundations are required to sum out-of-phase reactive voltages."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_ac_lcr_circuits",
            toConceptId = "c_phys_ac_resonance_transformer",
            relationType = "PREREQUISITE",
            note = "Impedance equations lead directly to condition for series resonance."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_phys_ac_rms_phasors",
            category = "RELATION",
            statement = "Sinusoidal AC RMS relationship: V_rms = V₀ / √2 ≈ 0.707 V₀.",
            ncertSourceRef = "NCERT Physics Class XII Chapter 7 Section 7.2 Page 237",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_ac_resonance_transformer",
            category = "LAW",
            statement = "Resonant frequency in series LCR circuit: f₀ = 1 / [2π √(LC)]. At resonance, Z = R and current is maximum.",
            ncertSourceRef = "NCERT Physics Class XII Chapter 7 Section 7.6 Page 251",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = emptyList()

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_phys_ac_rms_phasors",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: AC Voltages & RMS Values",
            coreContent = "• RMS: V_rms = V₀ / √2 ≈ 0.707 V₀; I_rms = I₀ / √2\n• Indian mains: 220 V RMS => Peak V₀ = 220 × √2 ≈ 311 V\n• Average value over full cycle is ZERO\n• Pure R: Voltage and current are IN PHASE (φ = 0)\n• AC meters read RMS values based on heating effects.",
            highYieldPoints = listOf(
                "Peak voltage of 220 V household mains is approximately 311 V.",
                "Average AC voltage or current over a full cycle is always zero."
            ),
            trapsToAvoid = listOf(
                "Do not confuse RMS with average over half-cycle (I_half = 2I₀/π = 0.637 I₀)."
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 7 Pages 233-241",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_ac_lcr_circuits",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Reactance & LCR Impedance",
            coreContent = "• Inductor: Current lags by 90°; X_L = ω L = 2π f L (blocks high f, passes DC)\n• Capacitor: Current leads by 90°; X_C = 1/(ω C) (blocks DC, passes high f)\n• LCR Series: Z = √[ R² + (X_L - X_C)² ]\n• Phase angle: tan φ = (X_L - X_C) / R\n• Total supply voltage: V = √[ V_R² + (V_L - V_C)² ].",
            highYieldPoints = listOf(
                "Capacitor acts as infinite resistance (open circuit) to steady DC (f = 0).",
                "Voltages across components add phasorially (vectorially), not algebraically."
            ),
            trapsToAvoid = listOf(
                "Never add V_R, V_L, and V_C algebraically: V is √[V_R² + (V_L - V_C)²]!"
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 7 Pages 242-252",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_ac_resonance_transformer",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Resonance & Transformers",
            coreContent = "• Resonance: X_L = X_C => ω₀ = 1/√(LC); f₀ = 1/[2π√(LC)]\n• At resonance: Z = R (minimum), I = V/R (maximum), cos φ = 1\n• Quality factor: Q = (1/R) √(L/C)\n• Power: P_avg = V_rms I_rms cos φ (Wattless current when φ = 90°, P = 0)\n• Transformer: V_s / V_p = N_s / N_p = I_p / I_s.",
            highYieldPoints = listOf(
                "At resonance, impedance is purely resistive (Z = R) and current is maximal.",
                "Ideal transformer conserves power: V_p I_p = V_s I_s."
            ),
            trapsToAvoid = listOf(
                "Transformers work ONLY on AC; connecting a transformer to steady DC will burn the primary winding due to lack of back EMF!"
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 7 Pages 253-263",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_phys_ac_rms_phasors",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 7: Alternating Current",
            section = "7.2 AC Voltage Applied to a Resistor",
            page = "Pages 234-239",
            sourceReference = "NCERT Physics Class XII, Ch 7, Sec 7.2",
            sourceLocation = "Equation 7.6",
            evidenceText = "The rms current I_rms is related to the peak current I_m by I = I_m / √2.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        ),
        SourceEvidenceEntity(
            conceptId = "c_phys_ac_resonance_transformer",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 7: Alternating Current",
            section = "7.6 Resonance & 7.9 Transformers",
            page = "Pages 251-262",
            sourceReference = "NCERT Physics Class XII, Ch 7, Sec 7.6 & 7.9",
            sourceLocation = "Equations 7.28 and 7.37",
            evidenceText = "Resonant frequency ω₀ = 1/√(LC). For ideal transformer, V_s/V_p = N_s/N_p.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_phys_ac_resonance_transformer",
            claimText = "In series LCR resonance, circuit impedance attains its minimum possible value equal to R, and current is in phase with applied voltage.",
            claimType = "THEOREM",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 251"
        ),
        ContentClaimEntity(
            conceptId = "c_phys_ac_rms_phasors",
            claimText = "The peak voltage corresponding to a 220 V RMS alternating voltage supply is approximately 311 V.",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 237"
        )
    )
}

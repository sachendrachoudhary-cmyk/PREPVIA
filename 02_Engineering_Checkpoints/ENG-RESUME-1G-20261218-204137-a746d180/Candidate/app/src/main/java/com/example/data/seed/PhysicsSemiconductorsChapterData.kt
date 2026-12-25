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
 * NEET PHYSICS CHAPTER 22: SEMICONDUCTOR ELECTRONICS
 * Class XII — NCERT Unit XIX (Semiconductor Electronics: Materials, Devices & Simple Circuits)
 * Core NEET Relevance: High-Yield Modern Electronics (3 Questions annually)
 * ============================================================================
 */
object PhysicsSemiconductorsChapterData {

    const val CHAPTER_ID = "chap_phys_semiconductors"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_phys_energy_bands_semiconductors",
            chapterId = CHAPTER_ID,
            name = "Energy Bands, Intrinsic & Extrinsic Semiconductors",
            slug = "energy-bands-intrinsic-extrinsic-semiconductors",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_bohr_model_hydrogen"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_pn_junction_diode_rectifiers",
            chapterId = CHAPTER_ID,
            name = "p-n Junction Diode, Biasing Characteristics & Rectifiers",
            slug = "pn-junction-diode-rectifiers",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_energy_bands_semiconductors"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_phys_special_diodes_logic",
            chapterId = CHAPTER_ID,
            name = "Zener Diode, Optoelectronic Devices & Digital Logic Gates",
            slug = "zener-diode-optoelectronics-logic-gates",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_pn_junction_diode_rectifiers"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_phys_energy_bands_semiconductors",
            conceptId = "c_phys_energy_bands_semiconductors",
            version = 1,
            explanationSimple = "Solids possess continuous energy bands separated by forbidden energy gaps. In semiconductors, the band gap is moderate (~1 eV), allowing thermal generation of electron-hole pairs, which can be dramatically enhanced by adding dopant impurities.",
            explanationStandard = """1. Energy Bands in Solids:
• Valence Band (VB): Highest occupied energy band containing valence electrons.
• Conduction Band (CB): Lowest empty or partially filled band containing mobile conduction electrons.
• Energy Band Gap (E_g): Energy separation between VB maximum and CB minimum:
  - Metals / Conductors: VB and CB overlap, or CB partially filled (E_g ≈ 0). Resistivity ρ ~ 10⁻⁸ to 10⁻⁶ Ω·m.
  - Insulators: Very large band gap (E_g > 3 eV, e.g. Diamond E_g ≈ 5.4 eV). Conduction band empty at room temp.
  - Semiconductors: Small finite band gap (E_g < 3 eV, e.g. Silicon E_g = 1.1 eV, Germanium E_g = 0.7 eV).

2. Intrinsic Semiconductors (Pure Si or Ge):
• Tetravalent atoms (Valency 4) forming covalent crystal lattices.
• At T = 0 K: VB completely filled, CB completely empty; behaves as a PERFECT INSULATOR (conductivity σ = 0).
• At Room Temperature (T > 0 K): Thermal agitation breaks covalent bonds, generating equal numbers of free electrons (n_e) in CB and holes (n_h) in VB:
  n_e = n_h = n_i (intrinsic carrier concentration).
• Total Current: I = I_e + I_h = e A (n_e v_e + n_h v_h).
• Conductivity: σ = e (n_e μ_e + n_h μ_h), where μ is mobility (μ_e > μ_h).

3. Extrinsic Semiconductors (Doped Semiconductors):
• Doping: Controlled addition of trace impurity (~1 ppm) to dramatically boost conductivity.
• Mass Action Law: Under thermal equilibrium:
  n_e × n_h = n_i².
• n-type Semiconductor:
  - Doped with PENTAVALENT donor atoms (Group 15: P, As, Sb).
  - Four valence electrons form covalent bonds; fifth electron loosely bound (~0.05 eV in Si).
  - Majority carriers: Electrons (n_e >> n_h).
  - Minority carriers: Holes.
  - Donor energy level E_D lies just below conduction band (~0.05 eV).
  - Electrically NEUTRAL (total positive charge equals total negative charge!).
• p-type Semiconductor:
  - Doped with TRIVALENT acceptor atoms (Group 13: B, Al, In, Ga).
  - Creates vacant covalent bonds (holes).
  - Majority carriers: Holes (n_h >> n_e).
  - Minority carriers: Electrons.
  - Acceptor energy level E_A lies just above valence band (~0.01 - 0.05 eV).
  - Electrically NEUTRAL.""",
            explanationAdvanced = """Temperature Dependence of Conductivity:
• As temperature increases in semiconductors, covalent bonds break exponentially, releasing carriers:
  R_T = R₀ e^(E_g / (2 k_B T)).
• Temperature coefficient of resistance α is NEGATIVE (resistance decreases as T rises).""",
            analogy = "An intrinsic semiconductor is like a dance floor where dancers only leave their seats if the room gets hot; an n-type semiconductor is like inviting a busload of extra dancers who have no seats and must wander freely.",
            examples = listOf(
                "Silicon (E_g = 1.1 eV): Doped with 10²² As/m³ => n_e ≈ 10²² m⁻³, holes drop via mass action law.",
                "Conductivity at 0 K: Zero for intrinsic semiconductor."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 14 Sections 14.1-14.4 Pages 468-478",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_pn_junction_diode_rectifiers",
            conceptId = "c_phys_pn_junction_diode_rectifiers",
            version = 1,
            explanationSimple = "A p-n junction diode conducts current easily in forward bias but blocks current in reverse bias. This unilateral conduction property allows diodes to rectify alternating current into unidirectional direct current.",
            explanationStandard = """1. Formation of p-n Junction & Depletion Region:
• Diffusion and Drift Currents:
  - Diffusion: Holes diffuse from p-side to n-side; electrons diffuse from n-side to p-side due to concentration gradients.
  - Recombination creates uncompensated donor ions (+ on n-side) and acceptor ions (- on p-side) near junction.
  - Depletion Layer: Region depleted of mobile charge carriers containing only immobile ions (thickness ~ 0.5 to 1 μm).
  - Barrier Potential (V_b): Internal electric field from n to p stops further majority carrier diffusion (~0.7 V for Si, ~0.3 V for Ge).

2. Biasing of p-n Junction Diode:
• Forward Biasing:
  - p-terminal connected to positive terminal, n-terminal to negative terminal of battery.
  - Applied voltage opposes barrier potential: Depletion layer width DECREASES.
  - Majority carriers overcome barrier easily; current increases exponentially above knee voltage (~0.7 V for Si).
  - Forward resistance is very low (~10 to 100 Ω).
• Reverse Biasing:
  - p-terminal connected to negative terminal, n-terminal to positive terminal.
  - Applied voltage aids barrier potential: Depletion layer width INCREASES.
  - Majority carrier current drops to zero; small reverse saturation current (~μA for Ge, ~nA for Si) flows due to minority carriers.
  - Reverse resistance is extremely high (~10⁵ to 10⁶ Ω).

3. Rectification:
• Converting AC (bidirectional) to DC (unidirectional):
• Half-Wave Rectifier:
  - Uses 1 diode. Conducts only during positive half-cycle of AC input.
  - Maximum efficiency: η_max = 40.6%.
  - Output ripple frequency: f_ripple = f_in (e.g. 50 Hz for 50 Hz mains).
• Full-Wave Center-Tapped / Bridge Rectifier:
  - Uses 2 or 4 diodes. Both positive and negative half-cycles conducted in same load direction.
  - Maximum efficiency: η_max = 81.2%.
  - Output ripple frequency: f_ripple = 2 f_in (e.g. 100 Hz for 50 Hz mains).
• Filter Circuits:
  - Shunt capacitor (C) or series inductor (L) filter smoothens pulsating DC by filtering out AC ripple.""",
            explanationAdvanced = """Dynamic / AC Resistance of Diode:
• r_d = ΔV / ΔI.
• In forward bias, r_d is small and current-dependent; in reverse bias, r_d approaches megaohms.""",
            analogy = "A p-n junction diode is like a turnstile gate at a train station: pushing forward easily opens the gate, but trying to push from the reverse direction slams the barrier shut.",
            examples = listOf(
                "Full-wave rectifier ripple: 50 Hz input => 100 Hz output ripple.",
                "Forward knee voltage: Silicon diode requires ~0.7 V forward bias to conduct appreciably."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 14 Sections 14.5-14.7 Pages 479-490",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_special_diodes_logic",
            conceptId = "c_phys_special_diodes_logic",
            version = 1,
            explanationSimple = "Zener diodes operate in reverse breakdown to provide constant regulated voltage. Optoelectronic devices convert photons to electricity or vice versa. Digital logic gates execute fundamental binary boolean operations.",
            explanationStandard = """1. Zener Diode as a Voltage Regulator:
• Heavily doped p-n junction with very thin depletion layer (< 10⁻⁶ m) and high internal electric field (~10⁶ V/m).
• Operated exclusively in REVERSE BIAS beyond Zener breakdown voltage (V_z).
• Key Characteristic: In breakdown, the voltage across Zener diode V_z remains strictly CONSTANT even for huge variations in reverse current (I_z).
• Circuit as Voltage Regulator:
  - Unregulated input voltage V_in connected in series with current-limiting resistor R_s and parallel Zener diode:
  - V_out = V_z (fixed regulated voltage across load R_L).
  - If V_in increases: Zener current I_z increases while V_out remains constant; excess voltage drops across R_s: ΔV_in = ΔI_s R_s.

2. Optoelectronic Junction Devices:
• Photodiode:
  - Operated in REVERSE BIAS. When light (h ν > E_g) illuminates depletion layer, electron-hole pairs generate, increasing reverse saturation current proportionally with light intensity. Used as optical detector.
• Light Emitting Diode (LED):
  - Heavily doped junction operated in FORWARD BIAS. Electrons and holes recombine, releasing energy as photons (h ν ≈ E_g).
  - Must have direct band gap (e.g. GaAs, GaP); silicon is not used (indirect band gap releases heat).
• Solar Cell:
  - p-n junction operating without external bias (self-generating EMF). Generates photo-voltage via photogeneration, charge separation by junction field, and collection at electrodes.

3. Digital Logic Gates:
• Fundamental Gates:
  - NOT Gate (Inverter): Y = Ā (Output is opposite of input).
  - AND Gate: Y = A · B (Output 1 only when BOTH inputs are 1).
  - OR Gate: Y = A + B (Output 1 when EITHER or BOTH inputs are 1).
• Universal Gates:
  - NAND Gate: Y = (A · B)̄ (NOT-AND).
  - NOR Gate: Y = (A + B)̄ (NOT-OR).
  - Both NAND and NOR can implement ANY basic boolean gate (NOT, AND, OR) solely by themselves.""",
            explanationAdvanced = """De Morgan's Laws:
• (A + B)̄ = Ā · B̄
• (A · B)̄ = Ā + B̄
• These laws allow algebraic conversion between NAND and NOR logic configurations.""",
            analogy = "A Zener diode is like a pressure relief valve on an industrial boiler: whenever pressure exceeds safe limits, the valve opens wide to bleed off extra steam, keeping the internal pressure perfectly constant.",
            examples = listOf(
                "Zener regulator: V_in = 15 V, V_z = 10 V, R_s = 100 Ω => Drop across R_s = 5 V, I_s = 50 mA.",
                "NAND gate with both inputs joined together functions as a NOT gate: Y = (A · A)̄ = Ā."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 14 Sections 14.8-14.10 Pages 491-506",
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
                id = "q_phys_semi_1",
                conceptId = "c_phys_energy_bands_semiconductors",
                difficulty = "Easy",
                prompt = "When pure crystalline Silicon (group 14) is doped with trace quantities of a pentavalent impurity element such as Arsenic or Phosphorus, which type of extrinsic semiconductor is produced, and what are its majority charge carriers?",
                explanation = "Pentavalent impurity atoms (Arsenic, Phosphorus, Antimony) have 5 valence electrons. Four electrons form covalent bonds with adjacent silicon atoms, leaving the fifth electron loosely bound and free to conduct.\nThis creates an n-type semiconductor where conduction electrons are the majority carriers and holes are the minority carriers.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_semi_1_a", questionId = "q_phys_semi_1", label = "A", text = "n-type semiconductor with electrons as majority carriers", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_semi_1_b", questionId = "q_phys_semi_1", label = "B", text = "p-type semiconductor with holes as majority carriers", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_semi_1_c", questionId = "q_phys_semi_1", label = "C", text = "n-type semiconductor with holes as majority carriers", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_semi_1_d", questionId = "q_phys_semi_1", label = "D", text = "Intrinsic semiconductor with equal electrons and holes", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_semi_2",
                conceptId = "c_phys_pn_junction_diode_rectifiers",
                difficulty = "Easy",
                prompt = "A full-wave bridge rectifier is powered from an alternating current (AC) power line operating at a frequency of 50 Hz. What is the fundamental ripple frequency of the output direct voltage across the load?",
                explanation = "In a full-wave rectifier circuit, both the positive and negative half-cycles of the alternating input waveform are converted into unidirectional output pulses.\nConsequently, two output pulses appear for each complete cycle of the AC input.\nOutput ripple frequency = 2 × Input frequency = 2 × 50 Hz = 100 Hz.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_semi_2_a", questionId = "q_phys_semi_2", label = "A", text = "100 Hz", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_semi_2_b", questionId = "q_phys_semi_2", label = "B", text = "50 Hz", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_semi_2_c", questionId = "q_phys_semi_2", label = "C", text = "25 Hz", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_semi_2_d", questionId = "q_phys_semi_2", label = "D", text = "200 Hz", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_semi_3",
                conceptId = "c_phys_special_diodes_logic",
                difficulty = "Easy",
                prompt = "In electronic power supply circuits, a Zener diode is connected across the load primarily in which operational mode to act as an effective DC voltage regulator?",
                explanation = "A Zener diode is operated specifically in the REVERSE BIAS breakdown region.\nOnce the reverse breakdown voltage (V_z) is reached, the potential difference across the diode remains practically constant regardless of significant changes in the reverse current, thereby providing robust voltage stabilization.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_semi_3_a", questionId = "q_phys_semi_3", label = "A", text = "Reverse bias condition in the breakdown region", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_semi_3_b", questionId = "q_phys_semi_3", label = "B", text = "Forward bias condition below the knee voltage", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_semi_3_c", questionId = "q_phys_semi_3", label = "C", text = "Forward bias condition above the knee voltage", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_semi_3_d", questionId = "q_phys_semi_3", label = "D", text = "Unbiased zero-voltage condition", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_semi_4",
                conceptId = "c_phys_special_diodes_logic",
                difficulty = "Easy",
                prompt = "Which of the following pairs of digital logic gates are classified as 'Universal Gates' because repeated combinations of either gate alone can synthesize any basic Boolean logic operation (AND, OR, NOT)?",
                explanation = "NAND and NOR gates are termed Universal Gates.\nBy connecting NAND gates or NOR gates in appropriate combinations, all three fundamental Boolean gates (AND, OR, NOT) as well as complex logic systems can be realized without using any other gate types.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_semi_4_a", questionId = "q_phys_semi_4", label = "A", text = "NAND and NOR gates", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_semi_4_b", questionId = "q_phys_semi_4", label = "B", text = "AND and OR gates", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_semi_4_c", questionId = "q_phys_semi_4", label = "C", text = "NOT and XOR gates", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_semi_4_d", questionId = "q_phys_semi_4", label = "D", text = "AND and NOT gates", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_semi_5",
                conceptId = "c_phys_energy_bands_semiconductors",
                difficulty = "Easy",
                prompt = "At the absolute zero of temperature (T = 0 K), how does an ideal intrinsic semiconductor behave electrically?",
                explanation = "At absolute zero (T = 0 K), thermal energy is zero (k_B T = 0), so no electrons have sufficient energy to overcome the forbidden band gap E_g.\nThe valence band is completely full and the conduction band is completely empty.\nWith zero free charge carriers available, the semiconductor behaves as a perfect electrical insulator.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_semi_5_a", questionId = "q_phys_semi_5", label = "A", text = "As a perfect electrical insulator", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_semi_5_b", questionId = "q_phys_semi_5", label = "B", text = "As a superconductor with zero resistance", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_semi_5_c", questionId = "q_phys_semi_5", label = "C", text = "As a good metallic conductor", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_semi_5_d", questionId = "q_phys_semi_5", label = "D", text = "As a degenerate semiconductor", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_phys_energy_bands_semiconductors",
            toConceptId = "c_phys_pn_junction_diode_rectifiers",
            relationType = "PREREQUISITE",
            note = "Doping and carrier concentrations are prerequisite for p-n junction formation."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_pn_junction_diode_rectifiers",
            toConceptId = "c_phys_special_diodes_logic",
            relationType = "PREREQUISITE",
            note = "Diode characteristics lead directly to Zener breakdown and optoelectronics."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_phys_energy_bands_semiconductors",
            category = "PROPERTY",
            statement = "At absolute zero (0 K), an intrinsic semiconductor behaves as a perfect insulator. Extrinsic semiconductors follow n_e × n_h = n_i².",
            ncertSourceRef = "NCERT Physics Class XII Chapter 14 Section 14.3 Page 474",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_pn_junction_diode_rectifiers",
            category = "FACT",
            statement = "A full-wave rectifier operating at input frequency f has an output ripple frequency equal to 2f.",
            ncertSourceRef = "NCERT Physics Class XII Chapter 14 Section 14.6 Page 484",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = emptyList()

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_phys_energy_bands_semiconductors",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Energy Bands & Doping",
            coreContent = "• Band gap E_g: Metals overlap (0 eV), Insulators > 3 eV, Semiconductors < 3 eV (Si: 1.1 eV, Ge: 0.7 eV)\n• Intrinsic: n_e = n_h = n_i; at 0 K acts as insulator\n• n-type: Pentavalent (P, As, Sb), electrons majority, donor level below CB\n• p-type: Trivalent (B, Al, Ga, In), holes majority, acceptor level above VB\n• Mass action: n_e × n_h = n_i² (both n-type and p-type are electrically neutral!).",
            highYieldPoints = listOf(
                "Both n-type and p-type semiconductors are electrically neutral overall.",
                "At 0 K, intrinsic semiconductors are perfect insulators."
            ),
            trapsToAvoid = listOf(
                "Never say n-type semiconductors are negatively charged! They are electrically neutral because donor ions are positive."
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 14 Pages 468-478",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_pn_junction_diode_rectifiers",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: p-n Diode & Rectifiers",
            coreContent = "• Forward bias: Depletion width decreases, low resistance (~10-100 Ω), barrier overcome at ~0.7 V (Si)\n• Reverse bias: Depletion width increases, high resistance (~MΩ), small leakage current\n• Half-wave rectifier: 1 diode, max efficiency 40.6%, ripple frequency = f_in\n• Full-wave rectifier: 2 or 4 diodes, max efficiency 81.2%, ripple frequency = 2 f_in.",
            highYieldPoints = listOf(
                "Full-wave rectifier output ripple frequency is 2f (twice the AC input frequency).",
                "Forward bias narrows the depletion region; reverse bias widens it."
            ),
            trapsToAvoid = listOf(
                "Do not confuse half-wave ripple frequency (f) with full-wave ripple frequency (2f)."
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 14 Pages 479-490",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_special_diodes_logic",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Zener & Logic Gates",
            coreContent = "• Zener diode: Heavily doped, operates in REVERSE breakdown, constant V_z (voltage regulator)\n• Photodiode: Reverse biased optical detector\n• LED: Forward biased direct band gap emitter (hν ≈ E_g)\n• Universal gates: NAND and NOR (can build ANY gate)\n• De Morgan: (A+B)̄ = Ā·B̄ and (A·B)̄ = Ā+B̄.",
            highYieldPoints = listOf(
                "Zener diode acts as voltage regulator only in reverse breakdown mode.",
                "NAND and NOR are the universal logic gates."
            ),
            trapsToAvoid = listOf(
                "Photodiodes are operated in reverse bias (not forward bias) to maximize fractional change in current under illumination."
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 14 Pages 491-506",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_phys_energy_bands_semiconductors",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 14: Semiconductor Electronics",
            section = "14.4 Extrinsic Semiconductor",
            page = "Pages 474-478",
            sourceReference = "NCERT Physics Class XII, Ch 14, Sec 14.4",
            sourceLocation = "Equation 14.3",
            evidenceText = "The electron and hole concentrations in a semiconductor in thermal equilibrium are given by n_e n_h = n_i².",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        ),
        SourceEvidenceEntity(
            conceptId = "c_phys_special_diodes_logic",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 14: Semiconductor Electronics",
            section = "14.8 Special Purpose p-n Junction Diodes",
            page = "Pages 491-496",
            sourceReference = "NCERT Physics Class XII, Ch 14, Sec 14.8",
            sourceLocation = "Section 14.8.1: Zener diode",
            evidenceText = "Zener diode is designed to operate under reverse bias in the breakdown region and used as a voltage regulator.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_phys_pn_junction_diode_rectifiers",
            claimText = "The ripple frequency of a full-wave rectifier is exactly twice the frequency of the input AC supply.",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 484"
        ),
        ContentClaimEntity(
            conceptId = "c_phys_special_diodes_logic",
            claimText = "NAND and NOR gates are universal gates capable of synthesizing any Boolean logic function.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 502"
        )
    )
}

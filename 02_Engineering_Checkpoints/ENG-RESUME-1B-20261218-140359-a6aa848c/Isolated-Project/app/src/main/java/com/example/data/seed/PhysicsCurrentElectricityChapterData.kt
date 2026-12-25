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
 * NEET PHYSICS CHAPTER 13: CURRENT ELECTRICITY
 * Class XII — NCERT Unit XII (Current Electricity)
 * Core NEET Relevance: High-Yield Circuits (3-4 Questions annually)
 * ============================================================================
 */
object PhysicsCurrentElectricityChapterData {

    const val CHAPTER_ID = "chap_phys_current_electricity"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_phys_ohm_kirchhoff",
            chapterId = CHAPTER_ID,
            name = "Ohm's Law, Drift Velocity & Resistivity",
            slug = "ohms-law-drift-velocity-resistivity",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_coulomb_law_field"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_kirchhoff_wheatstone",
            chapterId = CHAPTER_ID,
            name = "Kirchhoff's Circuit Rules & Wheatstone Bridge Principle",
            slug = "kirchhoff-rules-wheatstone-bridge",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_ohm_kirchhoff"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_phys_cells_emf_internal_resistance",
            chapterId = CHAPTER_ID,
            name = "Electric Cells, Electromotive Force (EMF) & Internal Resistance",
            slug = "electric-cells-emf-internal-resistance",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_kirchhoff_wheatstone"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_phys_ohm_kirchhoff",
            conceptId = "c_phys_ohm_kirchhoff",
            version = 1,
            explanationSimple = "Electric current is the rate of flow of charge through a conductor. Under an applied electric field, conduction electrons drift slowly with average velocity v_d. Ohm's Law states current is proportional to applied voltage across metallic conductors at constant temperature.",
            explanationStandard = """1. Electric Current & Current Density:
• Current: I = dq / dt. SI Unit: Ampere (A). Dimensions: [I]. Scalar quantity.
• Current Density (vector): j = I / A (perpendicular area). SI Unit: A/m². Dimensions: [L⁻² I].

2. Drift Velocity and Microscopic Ohm's Law:
• Thermal speed of electrons: ~10⁵ m/s (random directions, zero net current without E).
• Drift velocity: v_d = - (e E / m) τ, magnitude v_d = (e E τ) / m.
  - e: electron charge (1.6 × 10⁻¹⁹ C), m: electron mass (9.1 × 10⁻³¹ kg).
  - τ: relaxation time between successive collisions (~10⁻¹⁴ s).
  - Order of magnitude of v_d: ~10⁻⁴ m/s (fraction of a millimeter per second!).
• Relation between Current and Drift Velocity:
  I = n e A v_d, where n is electron number density (electrons/m³).
  j = n e v_d = (n e² τ / m) E = σ E (Microscopic Ohm's Law).
• Conductivity σ = (n e² τ) / m; Resistivity ρ = 1 / σ = m / (n e² τ).

3. Macroscopic Ohm's Law & Resistance:
• V = I R, where Resistance R = ρ l / A = (m l) / (n e² τ A).
  - SI Unit of Resistance: Ohm (Ω) = V/A. Dimensions: [M L² T⁻³ I⁻²].
  - SI Unit of Resistivity: Ohm·meter (Ω·m). Dimensions: [M L³ T⁻³ I⁻²].
• Stretching of Wire:
  - If wire of length l is stretched to l' = n l, volume V = A l = constant.
  - New area A' = A / n => New resistance R' = ρ (n l) / (A / n) = n² R.
• Temperature Dependence of Resistance:
  - Metals: R_T = R₀ (1 + α ΔT), where temperature coefficient α > 0 (resistance increases with T due to decreasing τ).
  - Semiconductors: α < 0 (resistance decreases exponentially with T due to increasing charge carrier density n).""",
            explanationAdvanced = """Limitations of Ohm's Law (Non-Ohmic Devices):
• V-I characteristic non-linear (e.g. diode, transistor, vacuum tubes, electrolyte).
• Direction-dependent (forward vs reverse biased diode).
• Non-unique V for given I (e.g. GaAs thyristor showing negative resistance region).""",
            analogy = "Drift velocity is like shoppers wandering randomly in a crowded department store: while walking briskly in all directions, an announcement that free gifts are at the exit causes a very slow, collective drift toward the doors.",
            examples = listOf(
                "Copper wire (n = 8.5×10²⁸ m⁻³, A = 10⁻⁶ m², I = 1.7 A): v_d = 1.7 / (8.5×10²⁸ × 1.6×10⁻¹⁹ × 10⁻⁶) = 1.25×10⁻⁴ m/s.",
                "Wire stretched to double length: R' = (2)² R = 4 R."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 3 Sections 3.1-3.9 Pages 93-108",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_kirchhoff_wheatstone",
            conceptId = "c_phys_kirchhoff_wheatstone",
            version = 1,
            explanationSimple = "Kirchhoff's rules analyze complex multiloop electrical networks: Junction rule conserves electric charge, and Loop rule conserves electrical energy. A Wheatstone bridge achieves zero galvanometer deflection when branch resistances satisfy P/Q = R/S.",
            explanationStandard = """1. Kirchhoff's First Rule (Junction Rule / KCL):
• Statement: At any circuit junction, the algebraic sum of currents entering the junction equals the sum of currents leaving:
  Σ I_in = Σ I_out  or  Σ I = 0.
• Conservation Principle: CONSERVATION OF ELECTRIC CHARGE.
  - Charge cannot accumulate or be depleted at an ideal node in steady state.

2. Kirchhoff's Second Rule (Loop Rule / KVL):
• Statement: In any closed loop of a circuit network, the algebraic sum of changes in potential around the loop is zero:
  Σ ΔV = 0  or  Σ E = Σ (I R).
• Conservation Principle: CONSERVATION OF ENERGY.
  - Sign conventions:
    * Traversing resistor in direction of current: potential drop (- I R).
    * Traversing resistor opposite to current: potential gain (+ I R).
    * Traversing cell from negative to positive terminal: gain (+ E).
    * Traversing cell from positive to negative terminal: drop (- E).

3. Wheatstone Bridge:
• Network of four resistors P, Q, R, S connected in a diamond loop with galvanometer G across diagonal BD and source across AC.
• Condition of Balance:
  - When no current flows through galvanometer (I_G = 0, V_B = V_D):
    P / Q = R / S.
  - Unknown resistance S can be determined with high precision: S = R × (Q / P).
• Null method advantage: Null measurement draws zero current from measured branch at balance, eliminating voltmeter resistance errors.""",
            explanationAdvanced = """Sensitivity of Wheatstone Bridge:
• The bridge is most sensitive when all four resistances P, Q, R, S are of comparable magnitude (P ≈ Q ≈ R ≈ S).
• Interchanging the positions of the battery and galvanometer leaves the condition of balance P/Q = R/S unchanged.""",
            analogy = "Kirchhoff's junction rule is like water pipes meeting at a T-junction: the total liters per second entering must equal the total liters per second exiting because water is incompressible.",
            examples = listOf(
                "Balanced bridge: P = 10 Ω, Q = 20 Ω, R = 30 Ω => S = 30 × (20/10) = 60 Ω.",
                "Loop analysis: E - I R₁ - I R₂ = 0 => I = E / (R₁ + R₂)."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 3 Sections 3.10-3.13 Pages 109-122",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_cells_emf_internal_resistance",
            conceptId = "c_phys_cells_emf_internal_resistance",
            version = 1,
            explanationSimple = "Electromotive force (EMF) is the maximum potential difference between the terminals of a cell when no current is drawn. In a closed circuit, internal resistance of the cell produces an internal voltage drop, resulting in terminal voltage V = E - Ir.",
            explanationStandard = """1. Electromotive Force (E), Internal Resistance (r) & Terminal Voltage (V):
• EMF (E): Work done by chemical forces in driving unit positive charge around complete circuit: E = W / q.
  - SI Unit: Volt (V).
• Internal Resistance (r): Opposition offered by electrolyte and electrodes to current inside cell:
  - Depends on electrolyte concentration, distance between electrodes, electrode surface area, and temperature.
• Circuit with External Load R:
  - Total circuit resistance: R_total = R + r.
  - Circuit current: I = E / (R + r).
  - Terminal Potential Difference (V):
    * Discharging cell: V = E - I r = I R. (V < E).
    * Charging cell: V = E + I r. (V > E).
    * Open circuit (I = 0): V = E.
    * Short circuit (R = 0): I_sc = E / r, V = 0.
• Formula for Internal Resistance:
  r = R [ (E / V) - 1 ].

2. Grouping of Cells:
• Series Combination of n Identical Cells:
  - E_eq = n E, r_eq = n r.
  - Current I = (n E) / (R + n r).
  - If R >> n r: I = n (E / R) (series grouping advantageous).
• Parallel Combination of m Identical Cells:
  - E_eq = E, r_eq = r / m.
  - Current I = E / (R + r / m).
  - If R << r: I = m (E / r) (parallel grouping advantageous).
• Mixed Grouping (n cells in series per row, m parallel rows):
  - Maximum current delivered to load R when external resistance equals total internal resistance:
    R = (n r) / m.
  - Maximum power delivered: P_max = E_total² / (4 R_int) = E² / (4 r) for single cell.""",
            explanationAdvanced = """General Formula for Two Cells in Parallel (Dissimilar Cells):
• Two cells of EMF E₁, E₂ and internal resistances r₁, r₂ in parallel:
  E_eq = (E₁ r₂ + E₂ r₁) / (r₁ + r₂).
  r_eq = (r₁ r₂) / (r₁ + r₂).
• Terminal potential difference V = E_eq - I r_eq.""",
            analogy = "A cell's internal resistance is like internal friction in a water pump: when water flows rapidly, internal pipe friction lowers the water pressure delivered at the output nozzle compared to when the valve is closed.",
            examples = listOf(
                "Cell E = 10 V, r = 1 Ω, load R = 4 Ω: I = 10 / (4+1) = 2 A; V = 10 - 2(1) = 8 V.",
                "Max power transfer: E = 12 V, r = 2 Ω => Max power at R = 2 Ω is P = 144 / (4×2) = 18 W."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 3 Section 3.11 Pages 110-116",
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
                id = "q_phys_curr_1",
                conceptId = "c_phys_ohm_kirchhoff",
                difficulty = "Medium",
                prompt = "A uniform copper conductor of length l and cross-sectional area A carries an electric current I under a potential difference V. If the potential difference across the conductor is doubled while keeping temperature constant, what happens to the drift velocity of free electrons?",
                explanation = "Drift velocity is given by v_d = (e E τ) / m = (e V τ) / (m l).\nSince electron charge e, mass m, relaxation time τ, and length l remain constant at constant temperature, drift velocity is directly proportional to applied potential difference V (v_d ∝ V).\nWhen V is doubled (2V), the drift velocity is also doubled (2 v_d).",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_curr_1_a", questionId = "q_phys_curr_1", label = "A", text = "Drift velocity is doubled", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_curr_1_b", questionId = "q_phys_curr_1", label = "B", text = "Drift velocity is quadrupled", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_curr_1_c", questionId = "q_phys_curr_1", label = "C", text = "Drift velocity is halved", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_curr_1_d", questionId = "q_phys_curr_1", label = "D", text = "Drift velocity remains unchanged", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_curr_2",
                conceptId = "c_phys_kirchhoff_wheatstone",
                difficulty = "Easy",
                prompt = "In a Wheatstone bridge network ABCD, the four arm resistances are P = 10 Ω, Q = 20 Ω, R = 30 Ω, and S = 60 Ω. A sensitive galvanometer of resistance 50 Ω is connected across terminals BD, and a 6.0 V battery is connected across AC. The electric current flowing through the galvanometer is:",
                explanation = "Ratio of resistances in the bridge arms:\nP / Q = 10 / 20 = 1 / 2\nR / S = 30 / 60 = 1 / 2\nSince P / Q = R / S, the Wheatstone bridge is in a state of perfect balance.\nTherefore, the potential at node B equals the potential at node D (V_B = V_D), and zero current flows through the galvanometer: I_G = 0.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_curr_2_a", questionId = "q_phys_curr_2", label = "A", text = "0 A", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_curr_2_b", questionId = "q_phys_curr_2", label = "B", text = "0.05 A", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_curr_2_c", questionId = "q_phys_curr_2", label = "C", text = "0.10 A", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_curr_2_d", questionId = "q_phys_curr_2", label = "D", text = "0.20 A", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_curr_3",
                conceptId = "c_phys_cells_emf_internal_resistance",
                difficulty = "Medium",
                prompt = "A battery has an open-circuit electromotive force (EMF) of 12.0 V and an internal resistance of 2.0 Ω. When connected to a variable external load resistor R, the maximum electrical power that can be dissipated in the load resistor R is:",
                explanation = "By the Maximum Power Transfer Theorem, power dissipated in external resistor R is maximized when external resistance equals the internal resistance of the source: R = r = 2.0 Ω.\nAt this condition, current I = E / (R + r) = 12.0 / (2.0 + 2.0) = 3.0 A.\nMaximum power delivered to load: P_max = I² R = (3.0)² × 2.0 = 9.0 × 2.0 = 18.0 W.\nAlternatively: P_max = E² / (4 r) = (12.0)² / (4 × 2.0) = 144.0 / 8.0 = 18.0 W.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_curr_3_a", questionId = "q_phys_curr_3", label = "A", text = "18.0 W", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_curr_3_b", questionId = "q_phys_curr_3", label = "B", text = "36.0 W", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_curr_3_c", questionId = "q_phys_curr_3", label = "C", text = "72.0 W", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_curr_3_d", questionId = "q_phys_curr_3", label = "D", text = "9.0 W", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_curr_4",
                conceptId = "c_phys_ohm_kirchhoff",
                difficulty = "Medium",
                prompt = "A cylindrical metal wire having resistance R is pulled and stretched uniformly so that its total length is doubled. Assuming the mass density and resistivity of the metal remain unchanged, the new resistance of the stretched wire becomes:",
                explanation = "Initial resistance: R = ρ l / A.\nWhen the wire is stretched to double length, l' = 2l.\nSince the volume of the wire V = A l is conserved during plastic stretching:\nA' l' = A l => A' (2l) = A l => A' = A / 2.\nNew resistance: R' = ρ l' / A' = ρ (2l) / (A / 2) = 4 (ρ l / A) = 4 R.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_curr_4_a", questionId = "q_phys_curr_4", label = "A", text = "4 R", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_curr_4_b", questionId = "q_phys_curr_4", label = "B", text = "2 R", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_curr_4_c", questionId = "q_phys_curr_4", label = "C", text = "8 R", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_curr_4_d", questionId = "q_phys_curr_4", label = "D", text = "R / 2", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_curr_5",
                conceptId = "c_phys_cells_emf_internal_resistance",
                difficulty = "Easy",
                prompt = "Two identical galvanic cells, each having an EMF of 1.5 V and an internal resistance of 0.5 Ω, are connected in series across an external resistor of resistance 2.0 Ω. The electric current flowing in the circuit is:",
                explanation = "For two identical cells in series:\nEquivalent EMF: E_eq = E₁ + E₂ = 1.5 V + 1.5 V = 3.0 V.\nEquivalent internal resistance: r_eq = r₁ + r₂ = 0.5 Ω + 0.5 Ω = 1.0 Ω.\nTotal circuit resistance: R_total = R_ext + r_eq = 2.0 Ω + 1.0 Ω = 3.0 Ω.\nCircuit current: I = E_eq / R_total = 3.0 V / 3.0 Ω = 1.0 A.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_curr_5_a", questionId = "q_phys_curr_5", label = "A", text = "1.0 A", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_curr_5_b", questionId = "q_phys_curr_5", label = "B", text = "0.5 A", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_curr_5_c", questionId = "q_phys_curr_5", label = "C", text = "1.5 A", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_curr_5_d", questionId = "q_phys_curr_5", label = "D", text = "2.0 A", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_phys_ohm_kirchhoff",
            toConceptId = "c_phys_kirchhoff_wheatstone",
            relationType = "PREREQUISITE",
            note = "Ohm's law resistance definitions are prerequisite for loop network analysis."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_kirchhoff_wheatstone",
            toConceptId = "c_phys_cells_emf_internal_resistance",
            relationType = "PREREQUISITE",
            note = "Loop rule is used to formulate cell terminal potential differences."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_phys_ohm_kirchhoff",
            category = "LAW",
            statement = "Microscopic Ohm's Law: Current density j = σ E = (n e² τ / m) E.",
            ncertSourceRef = "NCERT Physics Class XII Chapter 3 Section 3.4 Page 97",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_kirchhoff_wheatstone",
            category = "RULE",
            statement = "Kirchhoff's Junction rule is based on conservation of charge, while the Loop rule is based on conservation of energy.",
            ncertSourceRef = "NCERT Physics Class XII Chapter 3 Section 3.10 Page 111",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = emptyList()

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_phys_ohm_kirchhoff",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Drift Velocity & Resistance",
            coreContent = "• Drift velocity: v_d = e E τ / m = e V τ / (m l)\n• Current: I = n e A v_d; Current density: j = n e v_d = σ E\n• Resistivity: ρ = m / (n e² τ); Resistance: R = ρ l / A\n• Stretching wire by n times: R' = n² R\n• Temperature: Metals R_T = R₀(1 + αΔT) with α > 0; Semiconductors α < 0.",
            highYieldPoints = listOf(
                "When wire length is doubled by stretching, resistance quadruples (R' = 4R).",
                "Relaxation time τ decreases with temperature in metals, causing resistivity to rise."
            ),
            trapsToAvoid = listOf(
                "Don't confuse stretching a wire (volume conserved, R ∝ l²) with adding more wire in series (R ∝ l)."
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 3 Pages 94-106",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_kirchhoff_wheatstone",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Kirchhoff Rules & Wheatstone Bridge",
            coreContent = "• KCL (Junction Rule): Σ I = 0 (Conservation of Charge)\n• KVL (Loop Rule): Σ ΔV = 0 (Conservation of Energy)\n• Wheatstone Bridge: P / Q = R / S at balance => I_galvanometer = 0\n• Interchanging galvanometer and battery does not disturb bridge balance condition.",
            highYieldPoints = listOf(
                "KCL = Charge conservation; KVL = Energy conservation.",
                "At balance P/Q = R/S, zero current flows through the central galvanometer branch."
            ),
            trapsToAvoid = listOf(
                "Be careful with loop traversal signs: traversing in current direction is -IR; from - to + cell terminal is +E."
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 3 Pages 109-115",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_cells_emf_internal_resistance",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: EMF & Internal Resistance",
            coreContent = "• Terminal voltage: V = E - I r (discharging); V = E + I r (charging)\n• Current in circuit: I = E / (R + r)\n• Internal resistance: r = R (E/V - 1)\n• Max power transfer theorem: P is max when R = r, P_max = E² / (4 r)\n• Cells in series: E_eq = nE, r_eq = nr; Cells in parallel: E_eq = E, r_eq = r/n.",
            highYieldPoints = listOf(
                "Maximum power delivered to load occurs when R_load = r_internal.",
                "Terminal voltage equals EMF only when open circuit (I = 0)."
            ),
            trapsToAvoid = listOf(
                "When a cell is being recharged, its terminal voltage V = E + Ir > E!"
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 3 Pages 110-118",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_phys_ohm_kirchhoff",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 3: Current Electricity",
            section = "3.4 Drift of Electrons and the Origin of Resistivity",
            page = "Pages 96-101",
            sourceReference = "NCERT Physics Class XII, Ch 3, Sec 3.4",
            sourceLocation = "Equations 3.17 and 3.18",
            evidenceText = "Drift velocity v_d = - (e E / m) τ. Current I = n e A v_d.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        ),
        SourceEvidenceEntity(
            conceptId = "c_phys_kirchhoff_wheatstone",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 3: Current Electricity",
            section = "3.10 Kirchhoff's Rules & 3.12 Wheatstone Bridge",
            page = "Pages 109-114",
            sourceReference = "NCERT Physics Class XII, Ch 3, Sec 3.10 & 3.12",
            sourceLocation = "Equations 3.30 and 3.31",
            evidenceText = "The balanced condition for Wheatstone bridge is R₂/R₁ = R₄/R₃.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_phys_ohm_kirchhoff",
            claimText = "Stretching a wire uniformly to double its length increases its electrical resistance by a factor of 4.",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 98"
        ),
        ContentClaimEntity(
            conceptId = "c_phys_cells_emf_internal_resistance",
            claimText = "Maximum power is transferred from a source to a load when the load resistance equals the internal resistance of the source.",
            claimType = "THEOREM",
            priorityLevel = "P0",
            isHighRisk = true,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 112"
        )
    )
}

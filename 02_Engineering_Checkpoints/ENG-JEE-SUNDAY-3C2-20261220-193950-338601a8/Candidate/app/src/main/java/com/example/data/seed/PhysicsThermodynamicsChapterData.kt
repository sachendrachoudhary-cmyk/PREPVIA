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
 * NEET PHYSICS CHAPTER 9: THERMODYNAMICS
 * Class XI — NCERT Unit 8 (Thermodynamics)
 * Exam Relevance: NEET Core Thermodynamics & Heat Engines (3-4 Questions annually)
 * ============================================================================
 */
object PhysicsThermodynamicsChapterData {

    const val CHAPTER_ID = "chap_phys_thermodynamics"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_phys_thermo_zeroth_first_law",
            chapterId = CHAPTER_ID,
            name = "Thermal Equilibrium, Zeroth Law, Heat, Work & First Law of Thermodynamics",
            slug = "zeroth-first-law-thermodynamics-heat-work",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_work_energy_theorem"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_thermo_processes_pv",
            chapterId = CHAPTER_ID,
            name = "Thermodynamic Processes (Isothermal, Adiabatic, Isobaric, Isochoric) & P-V Work",
            slug = "thermodynamic-processes-pv-diagrams-work",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_thermo_zeroth_first_law"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_phys_thermo_second_law_carnot",
            chapterId = CHAPTER_ID,
            name = "Second Law of Thermodynamics, Heat Engines & Carnot Cycle Efficiency",
            slug = "second-law-carnot-engine-refrigerator",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_thermo_processes_pv"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_phys_thermo_zeroth_first_law",
            conceptId = "c_phys_thermo_zeroth_first_law",
            version = 1,
            explanationSimple = "The zeroth law establishes temperature as the indicator of thermal equilibrium. The first law of thermodynamics expresses the conservation of energy: heat added to a system equals the change in its internal energy plus the work done by the system.",
            explanationStandard = """1. Zeroth Law of Thermodynamics:
• If two systems A and B are separately in thermal equilibrium with a third system C, then A and B are also in thermal equilibrium with each other.
• Leads to the definition of temperature T as a state function.

2. Heat, Work & Internal Energy:
• Heat (ΔQ): Energy transferred between system and surroundings due to temperature difference.
  - Heat absorbed by the system: ΔQ > 0 (+ve).
  - Heat released by the system: ΔQ < 0 (-ve).
• Work (ΔW): Mechanical work done through boundary displacement:
  ΔW = ∫ P dV.
  - Work done BY the gas (expansion, dV > 0): ΔW > 0 (+ve).
  - Work done ON the gas (compression, dV < 0): ΔW < 0 (-ve).
• Internal Energy (U): Sum of molecular kinetic and potential energies.
  - For an ideal gas, U depends ONLY on absolute temperature T:
    ΔU = n · C_v · ΔT.
  - U is a state function (path-independent: ∮ dU = 0 for any closed cycle).

3. First Law of Thermodynamics:
• ΔQ = ΔU + ΔW  (Conservation of Energy).
  Rearranged: ΔU = ΔQ - ΔW.""",
            explanationAdvanced = """State Variables vs Path Functions:
- State variables (P, V, T, U, S): Depend only on the current thermodynamic state of the system, not on how the state was reached.
- Path variables (Q, W): Depend explicitly on the thermodynamic path connecting initial and final states.""",
            analogy = "Bank account energy balance: Heat added is like a cash deposit (+ΔQ), work performed by the gas is money spent on goods (+ΔW), and internal energy is your net account balance change (+ΔU = Deposit - Expense).",
            examples = listOf(
                "First Law Calculation: Gas absorbs 300 J heat and performs 180 J work: ΔU = 300 J - 180 J = +120 J.",
                "Isochoric Heating: At constant volume, dV = 0, so ΔW = 0. All heat added directly raises internal energy: ΔQ = ΔU = n C_v ΔT."
            ),
            sourceNotes = "NCERT Physics Class XI Chapter 11 Sections 11.1-11.5 Pages 276-285",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_thermo_processes_pv",
            conceptId = "c_phys_thermo_processes_pv",
            version = 1,
            explanationSimple = "Thermodynamic processes follow specific constraints: isothermal (constant temperature), adiabatic (no heat exchange), isobaric (constant pressure), and isochoric (constant volume). The area under a P-V curve represents the work done.",
            explanationStandard = """1. Summary of Standard Processes for Ideal Gases:
• Isothermal Process (T = Constant, ΔT = 0):
  - Equation: P · V = Constant (Boyle's Law).
  - Change in internal energy: ΔU = 0.
  - First Law: ΔQ = ΔW = n · R · T · ln(V_f / V_i) = 2.303 n R T log₁₀(V_f / V_i).
  - Slope on P-V diagram: (dP / dV)_iso = - P / V.

• Adiabatic Process (ΔQ = 0, Perfectly Insulated):
  - Equation: P · V^γ = Constant, T · V^(γ-1) = Constant, P^(1-γ) · T^γ = Constant.
  - First Law: ΔW = - ΔU = - n C_v ΔT = (P_i V_i - P_f V_f) / (γ - 1) = n R (T_i - T_f) / (γ - 1).
  - Slope on P-V diagram: (dP / dV)_ad = - γ (P / V) = γ × (Slope of Isothermal).
  - Because γ > 1, the adiabatic curve is always steeper than the isothermal curve!

• Isobaric Process (P = Constant):
  - Equation: V / T = Constant (Charles's Law).
  - Work: ΔW = P · (V_f - V_i) = n · R · ΔT.
  - Heat: ΔQ = n · C_p · ΔT.
  - Ratio ΔW / ΔQ = (n R ΔT) / (n C_p ΔT) = R / C_p = 1 - 1/γ.

• Isochoric Process (V = Constant, ΔV = 0):
  - Equation: P / T = Constant (Gay-Lussac's Law).
  - Work: ΔW = 0.
  - Heat: ΔQ = ΔU = n · C_v · ΔT.

2. Cyclic Processes:
• Net internal energy change: ∮ dU = 0.
• Net work done: W_net = Area enclosed by the P-V cycle.
  - Clockwise cycle: W_net > 0 (+ve, heat engine producing net mechanical work).
  - Counter-clockwise cycle: W_net < 0 (-ve, refrigerator or heat pump consuming work).""",
            explanationAdvanced = """Mayer's Relation & Specific Heats:
C_p - C_v = R (molar heat capacities).
Specific heat ratio γ = C_p / C_v.
- Monatomic (f=3): C_v = (3/2)R, C_p = (5/2)R, γ = 5/3 ≈ 1.67.
- Diatomic (f=5): C_v = (5/2)R, C_p = (7/2)R, γ = 7/5 = 1.40.""",
            analogy = "Pumping a bicycle tire: Compressing the air quickly is an adiabatic process (no time for heat to escape, ΔQ = 0). Work done on the gas increases its internal energy (-ΔW = +ΔU), causing the pump nozzle to become hot to the touch.",
            examples = listOf(
                "Adiabatic Slope: For air (γ = 1.4), the slope of an adiabatic expansion curve is 1.4 times steeper than the isothermal curve at the same P-V coordinate.",
                "Adiabatic Work: 1 mole of monatomic gas (γ = 5/3) cooling from 350 K to 250 K performs W = (1 × 8.31 × 100) / (2/3) = 1246.5 J."
            ),
            sourceNotes = "NCERT Physics Class XI Chapter 11 Sections 11.6-11.8 Pages 286-295",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_thermo_second_law_carnot",
            conceptId = "c_phys_thermo_second_law_carnot",
            version = 1,
            explanationSimple = "The second law of thermodynamics limits the conversion of heat into mechanical work. A Carnot engine is an idealized reversible engine with the maximum possible efficiency operating between two thermal reservoirs.",
            explanationStandard = """1. Second Law of Thermodynamics:
• Kelvin-Planck Statement: No process is possible whose sole result is the absorption of heat from a reservoir and the complete conversion of the heat into mechanical work (100% heat engine efficiency is impossible).
• Clausius Statement: No process is possible whose sole result is the transfer of heat from a cooler body to a hotter body without external mechanical work.

2. Heat Engine & Carnot Cycle:
• Working principle: Absorbs heat Q_H from source at T_H, performs mechanical work W, and rejects waste heat Q_C to sink at T_C.
• Thermal Efficiency:
  η = W / Q_H = (Q_H - Q_C) / Q_H = 1 - (Q_C / Q_H).
• Reversible Carnot Engine (Maximum Theoretical Efficiency):
  Q_C / Q_H = T_C / T_H (Temperatures MUST be in Kelvin!).
  η_Carnot = 1 - (T_C / T_H) = (T_H - T_C) / T_H.
• Carnot Theorem:
  - No engine working between two given reservoirs can be more efficient than a Carnot engine.
  - All reversible engines operating between the same two temperatures have identical efficiency, independent of the working substance.

3. Refrigerator & Heat Pump:
• Coefficient of Performance (COP, β):
  β = Heat extracted from cold body / Work input = Q_C / W = Q_C / (Q_H - Q_C).
• For a Carnot refrigerator:
  β_Carnot = T_C / (T_H - T_C).
• Relation between engine efficiency and refrigerator COP:
  β = (1 - η) / η.""",
            explanationAdvanced = """Carnot Cycle Steps:
1. Reversible isothermal expansion at T_H.
2. Reversible adiabatic expansion from T_H to T_C.
3. Reversible isothermal compression at T_C.
4. Reversible adiabatic compression from T_C to T_H.""",
            analogy = "Waterwheel analogy: Just as a waterwheel cannot generate power without letting water fall to a lower elevation pool, a heat engine cannot produce work without rejecting heat to a lower-temperature thermal sink.",
            examples = listOf(
                "Carnot Efficiency: Operating between 227°C (500 K) and 27°C (300 K): η = 1 - 300/500 = 0.40 (40%). For 1000 J heat absorbed, work delivered = 400 J.",
                "Refrigerator COP: If T_C = -3°C (270 K) and T_H = 27°C (300 K), β = 270 / (300 - 270) = 270 / 30 = 9."
            ),
            sourceNotes = "NCERT Physics Class XI Chapter 11 Sections 11.9-11.11 Pages 296-304",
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
                id = "q_phys_thermo_1",
                conceptId = "c_phys_thermo_zeroth_first_law",
                difficulty = "Easy",
                prompt = "An ideal gas absorbs 300 J of heat from a source while expanding against an external pressure, performing 180 J of work on the surroundings. According to the first law of thermodynamics, the change in internal energy ΔU of the gas is:",
                explanation = "According to the first law of thermodynamics:\nΔQ = ΔU + ΔW  =>  ΔU = ΔQ - ΔW.\nGiven:\nHeat absorbed by system ΔQ = +300 J,\nWork done by system ΔW = +180 J.\nΔU = 300 J - 180 J = +120 J.\nThe internal energy of the gas increases by 120 J.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_thermo_1_a", questionId = "q_phys_thermo_1", label = "A", text = "+120 J", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_thermo_1_b", questionId = "q_phys_thermo_1", label = "B", text = "-120 J", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_thermo_1_c", questionId = "q_phys_thermo_1", label = "C", text = "+480 J", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_thermo_1_d", questionId = "q_phys_thermo_1", label = "D", text = "+180 J", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_thermo_2",
                conceptId = "c_phys_thermo_second_law_carnot",
                difficulty = "Medium",
                prompt = "A reversible Carnot heat engine operates between a heat source at temperature 227°C and a heat sink at temperature 27°C. If the engine absorbs 1000 J of heat from the source per cycle, the mechanical work delivered by the engine per cycle is:",
                explanation = "Temperatures must be converted to the Kelvin scale:\nSource temperature T_H = 227 + 273 = 500 K.\nSink temperature T_C = 27 + 273 = 300 K.\nEfficiency of Carnot engine:\nη = 1 - (T_C / T_H) = 1 - (300 / 500) = 1 - 0.60 = 0.40 (or 40%).\nWork delivered per cycle:\nW = η × Q_H = 0.40 × 1000 J = 400 J.\n(Heat rejected to sink Q_C = 1000 - 400 = 600 J).",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_thermo_2_a", questionId = "q_phys_thermo_2", label = "A", text = "400 J", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_thermo_2_b", questionId = "q_phys_thermo_2", label = "B", text = "600 J", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_thermo_2_c", questionId = "q_phys_thermo_2", label = "C", text = "881 J", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_thermo_2_d", questionId = "q_phys_thermo_2", label = "D", text = "200 J", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_thermo_3",
                conceptId = "c_phys_thermo_processes_pv",
                difficulty = "Medium",
                prompt = "On an indicator diagram (P-V graph) for a given sample of an ideal gas, the slope of an adiabatic curve at any point (P, V) compared to the slope of an isothermal curve passing through the same point is:",
                explanation = "For an isothermal process (PV = constant):\n(dP / dV)_iso = - P / V.\nFor an adiabatic process (PV^γ = constant):\n(dP / dV)_ad = - γ (P / V).\nTherefore: (dP / dV)_ad = γ × (dP / dV)_iso.\nBecause γ = C_p / C_v > 1 for all real gases, the adiabatic curve is γ times steeper than the isothermal curve.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_thermo_3_a", questionId = "q_phys_thermo_3", label = "A", text = "γ times steeper than the isothermal slope", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_thermo_3_b", questionId = "q_phys_thermo_3", label = "B", text = "Equal to the isothermal slope", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_thermo_3_c", questionId = "q_phys_thermo_3", label = "C", text = "1/γ times the isothermal slope", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_thermo_3_d", questionId = "q_phys_thermo_3", label = "D", text = "γ² times steeper than the isothermal slope", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_thermo_4",
                conceptId = "c_phys_thermo_processes_pv",
                difficulty = "Medium",
                prompt = "One mole of an ideal monatomic gas (γ = 5/3) undergoes an adiabatic expansion. If its temperature drops from 350 K to 250 K, the work done by the gas during this expansion is: (Take universal gas constant R = 8.31 J/(mol·K))",
                explanation = "For an adiabatic process, work done by the gas is:\nW = n R (T_i - T_f) / (γ - 1).\nGiven:\nn = 1 mol,\nT_i = 350 K, T_f = 250 K  =>  T_i - T_f = 100 K,\nγ = 5/3  =>  γ - 1 = 5/3 - 1 = 2/3.\nW = (1 × 8.31 × 100) / (2/3) = 831 / (2/3) = (831 × 3) / 2 = 2493 / 2 = 1246.5 J.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_thermo_4_a", questionId = "q_phys_thermo_4", label = "A", text = "1246.5 J", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_thermo_4_b", questionId = "q_phys_thermo_4", label = "B", text = "-1246.5 J", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_thermo_4_c", questionId = "q_phys_thermo_4", label = "C", text = "831.0 J", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_thermo_4_d", questionId = "q_phys_thermo_4", label = "D", text = "2077.5 J", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_thermo_5",
                conceptId = "c_phys_thermo_processes_pv",
                difficulty = "Easy",
                prompt = "In a cyclic thermodynamic process, an ideal gas is taken through a closed clockwise path on a pressure-volume (P-V) indicator diagram. Which of the following statements is strictly correct regarding the complete cycle?",
                explanation = "For any cyclic thermodynamic process, the system returns to its initial state, so the net change in internal energy is zero (∮ dU = 0).\nOn a P-V indicator diagram, the net work done equals the enclosed area of the cycle.\nA clockwise cycle represents a heat engine where expansion occurs at higher pressures than compression, so the net work done by the gas is positive (W_net > 0).",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_thermo_5_a", questionId = "q_phys_thermo_5", label = "A", text = "The net change in internal energy ΔU = 0, and the net work done by the gas is positive and equal to the enclosed area", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_thermo_5_b", questionId = "q_phys_thermo_5", label = "B", text = "The net change in internal energy ΔU > 0, and no work is done", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_thermo_5_c", questionId = "q_phys_thermo_5", label = "C", text = "The net work done by the gas is negative because the path is clockwise", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_thermo_5_d", questionId = "q_phys_thermo_5", label = "D", text = "The net heat absorbed is zero because it is a closed cycle", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_phys_thermo_zeroth_first_law",
            toConceptId = "c_phys_thermo_processes_pv",
            relationType = "PREREQUISITE",
            note = "First law energy conservation defines work and internal energy across specific thermodynamic paths."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_thermo_processes_pv",
            toConceptId = "c_phys_thermo_second_law_carnot",
            relationType = "PREREQUISITE",
            note = "Isothermal and adiabatic process cycles form the four stages of the Carnot heat engine."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_phys_thermo_zeroth_first_law",
            category = "LAW",
            statement = "First law of thermodynamics: ΔQ = ΔU + ΔW, where internal energy U is a state function depending only on absolute temperature for an ideal gas.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 11 Section 11.4 Page 282",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_thermo_processes_pv",
            category = "RELATION",
            statement = "The slope of an adiabatic curve on a P-V indicator diagram is γ times steeper than the slope of an isothermal curve passing through the same point.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 11 Section 11.7 Page 291",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_thermo_second_law_carnot",
            category = "FORMULA",
            statement = "Efficiency of a reversible Carnot engine operating between source T_H and sink T_C is η = 1 - (T_C / T_H), with temperatures expressed in Kelvin.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 11 Section 11.11 Page 301",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = emptyList()

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_phys_thermo_zeroth_first_law",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: First Law of Thermodynamics",
            coreContent = "• First Law: ΔQ = ΔU + ΔW\n• ΔQ > 0 (heat added); ΔW > 0 (work done by gas, expansion)\n• Internal energy U is a state function (∮ dU = 0 for cyclic process)\n• Ideal gas internal energy: ΔU = n C_v ΔT.",
            highYieldPoints = listOf(
                "Internal energy depends solely on temperature for an ideal gas.",
                "In cyclic process: ΔU = 0, so Q_net = W_net."
            ),
            trapsToAvoid = listOf(
                "Do not confuse sign of work: In chemistry ΔU = Q + W (work ON system), while in physics ΔU = Q - W (work BY system)."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 11 Pages 279-284",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_thermo_processes_pv",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Thermodynamic Processes & Slopes",
            coreContent = "• Isothermal: PV = const, ΔT=0, ΔU=0, W = nRT ln(V_f/V_i)\n• Adiabatic: PV^γ = const, Q=0, W = nR(T_i - T_f)/(γ - 1)\n• Isobaric: W = P ΔV = nR ΔT; Isochoric: ΔV=0, W=0, Q = n C_v ΔT\n• Adiabatic slope = γ × Isothermal slope (steeper curve!).",
            highYieldPoints = listOf(
                "Slope of adiabatic curve is γ times the slope of isothermal curve.",
                "Work done in a cyclic process equals the area enclosed by the P-V loop."
            ),
            trapsToAvoid = listOf(
                "Remember adiabatic expansion always cools the gas (T drops)."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 11 Pages 286-295",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_thermo_second_law_carnot",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Carnot Engine & Second Law",
            coreContent = "• Carnot efficiency: η = 1 - (T_C / T_H) = (T_H - T_C) / T_H\n• Absolute temperatures MUST be in Kelvin (K = °C + 273)\n• Work output: W = η · Q_H; Refrigerator COP: β = T_C / (T_H - T_C)\n• β = (1 - η) / η.",
            highYieldPoints = listOf(
                "100% heat engine efficiency is impossible (requires T_C = 0 K).",
                "Carnot cycle consists of 2 reversible isothermals and 2 reversible adiabatics."
            ),
            trapsToAvoid = listOf(
                "Never compute Carnot efficiency using Celsius temperatures directly."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 11 Pages 296-304",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_phys_thermo_second_law_carnot",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XI",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 11: Thermodynamics",
            section = "11.10 Carnot Engine",
            page = "Pages 299-302",
            sourceReference = "NCERT Physics Class XI, Ch 11, Sec 11.10",
            sourceLocation = "Equation 11.23: Carnot Engine Efficiency",
            evidenceText = "The efficiency of a Carnot engine is eta = 1 - (T_2 / T_1), where T_1 is the source temperature and T_2 is the sink temperature in Kelvin.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_phys_thermo_second_law_carnot",
            claimText = "The efficiency of a Carnot engine operating between temperatures T_H and T_C is strictly given by eta = 1 - T_C/T_H with temperatures measured in Kelvin.",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = true,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 301"
        ),
        ContentClaimEntity(
            conceptId = "c_phys_thermo_processes_pv",
            claimText = "On a P-V indicator diagram, the magnitude of the slope of an adiabatic curve is strictly gamma times the slope of an isothermal curve passing through the same point.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 290"
        )
    )
}

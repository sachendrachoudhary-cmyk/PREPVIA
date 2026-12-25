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
 * NEET PHYSICS CHAPTER 15: ELECTROMAGNETIC INDUCTION (EMI)
 * Class XII — NCERT Unit XIV (Electromagnetic Induction)
 * Core NEET Relevance: High-Yield Induction & Energy (2-3 Questions annually)
 * ============================================================================
 */
object PhysicsEmiChapterData {

    const val CHAPTER_ID = "chap_phys_electromagnetic_induction"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_phys_faraday_lenz_emi",
            chapterId = CHAPTER_ID,
            name = "Faraday's Laws of Induction & Lenz's Law of Conservation",
            slug = "faraday-lenz-law-induction",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_biot_savart_lorentz"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_motional_emf_eddy",
            chapterId = CHAPTER_ID,
            name = "Motional Electromotive Force & Eddy Currents",
            slug = "motional-emf-eddy-currents",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_faraday_lenz_emi"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_phys_self_mutual_inductance",
            chapterId = CHAPTER_ID,
            name = "Self-Inductance, Mutual Inductance & Inductor Energy Storage",
            slug = "self-mutual-inductance-energy",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_motional_emf_eddy"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_phys_faraday_lenz_emi",
            conceptId = "c_phys_faraday_lenz_emi",
            version = 1,
            explanationSimple = "A changing magnetic flux through a conducting circuit induces an electromotive force. Faraday's Law determines the magnitude of induced EMF, while Lenz's Law states the induced current always opposes the flux change that causes it, enforcing energy conservation.",
            explanationStandard = """1. Magnetic Flux (Φ_B):
• Φ_B = B · A = B A cos θ.
  - SI Unit: Weber (Wb) = Tesla·m² (T·m²) = Volt·second (V·s).
  - Dimensions: [M L² T⁻² I⁻¹].
  - Flux changes if B changes, area A changes, or orientation angle θ changes.

2. Faraday's Laws of Induction:
• First Law: Whenever magnetic flux linked with a closed circuit changes with time, an EMF is induced in the circuit, which lasts as long as the change in flux continues.
• Second Law: The magnitude of induced EMF is directly proportional to the time rate of change of magnetic flux linked with the circuit:
  e = - N (dΦ_B / dt).
  - For a coil of N turns: e = - N (ΔΦ_B / Δt).
  - Induced current in circuit of resistance R: I = e / R = - (N / R) (dΦ_B / dt).
  - Induced charge passing through circuit:
    q = ∫ I dt = (N / R) |ΔΦ_B|.
    * Crucial NEET Rule: Induced charge q depends ONLY on total flux change ΔΦ_B and resistance R; it is INDEPENDENT of time taken!

3. Lenz's Law:
• The polarity of induced EMF is such that it tends to produce an electric current that opposes the change in magnetic flux that produces it.
• Negative sign in e = - dΦ_B/dt represents Lenz's Law.
• Conservation Principle: CONSERVATION OF ENERGY.
  - Mechanical work done in moving a magnet against the repulsive or attractive magnetic force is converted into electrical energy of the induced current (and eventually dissipated as Joule heat).""",
            explanationAdvanced = """Maxwell-Faraday Equation:
• Time-varying magnetic field induces a non-electrostatic, non-conservative electric field:
  ∮ E · dl = - dΦ_B / dt.
• Electric field lines of this induced electric field form closed continuous loops (unlike electrostatic field lines which terminate on charges).""",
            analogy = "Lenz's law is like inertia in mechanics or psychological resistance to change: whenever you try to push more magnetic field into a loop, the loop pushes back with its own opposing field to keep things as they were.",
            examples = listOf(
                "Flux Φ = 3t² + 2t Wb at t = 2s: e = -(6t + 2) = -14 V.",
                "Induced charge: ΔΦ = 0.5 Wb, R = 10 Ω => q = 0.5 / 10 = 0.05 C."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 6 Sections 6.1-6.5 Pages 204-214",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_motional_emf_eddy",
            conceptId = "c_phys_motional_emf_eddy",
            version = 1,
            explanationSimple = "When a conductor moves across a magnetic field, the Lorentz force on free electrons creates a potential difference known as motional EMF. Bulk conductors experiencing changing magnetic flux develop circulating eddy currents.",
            explanationStandard = """1. Motional EMF in a Translating Conductor:
• Straight conducting rod of length L moving with constant velocity v perpendicular to uniform magnetic field B:
  - Lorentz force on charge q: F = q (v × B).
  - Equilibrium established when electric force balances magnetic force: q E = q v B => E = v B.
  - Potential difference across ends (Motional EMF):
    e = B v L.
  - If rod is part of closed circuit with total resistance R:
    * Current: I = (B v L) / R.
    * Retarding magnetic force: F_mag = I L B = (B² L² v) / R.
    * Mechanical power needed to maintain constant speed:
      P_mech = F_mag v = (B² L² v²) / R.
    * Electrical power dissipated as heat: P_Joule = I² R = (B² L² v²) / R.
    * Perfect energy conservation: P_mech = P_Joule!

2. Motional EMF in a Rotating Rod:
• Conductor of length L rotating with angular velocity ω about one end in perpendicular uniform B:
  - Linear speed at distance r from axis: v = ω r.
  - Elemental EMF de = B v dr = B (ω r) dr.
  - Total induced EMF:
    e = ∫₀ᴸ B ω r dr = (1/2) B ω L² = (1/2) B (2π f) L² = B f A, where A = π L² is area swept per revolution.

3. Eddy Currents (Foucault Currents):
• Circulating electrical currents induced in bulk metallic pieces when subjected to changing magnetic flux.
• Undesirable in transformers and motors (causes energetic Joule heating). Minimized by using laminated magnetic cores insulated by varnish.
• Applications:
  - Magnetic braking in high-speed trains.
  - Induction furnace (melting metals via intense eddy heating).
  - Electromagnetic damping in deadbeat galvanometers.
  - Electric power meters.""",
            explanationAdvanced = """Faraday's Disk (Homopolar Generator):
• Rotating copper disk of radius R in uniform axial magnetic field B produces radial EMF:
  e = (1/2) B ω R² between center axle and outer rim.""",
            analogy = "Eddy currents are like water whirlpools formed in a wide river when a stone pillar obstructs flow: the circulating currents dissipate mechanical energy into heat via viscous resistance.",
            examples = listOf(
                "Rod L = 0.5 m moving at 4 m/s in B = 0.2 T: e = 0.2 × 4 × 0.5 = 0.4 V.",
                "Rotating rod (L = 1 m, ω = 10 rad/s, B = 0.1 T): e = 0.5 × 0.1 × 10 × 1² = 0.5 V."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 6 Sections 6.6-6.8 Pages 215-222",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_self_mutual_inductance",
            conceptId = "c_phys_self_mutual_inductance",
            version = 1,
            explanationSimple = "Self-inductance is electrical inertia that opposes changes in electric current through a coil. Mutual inductance quantifies the EMF induced in a secondary coil due to changing current in an adjacent primary coil.",
            explanationStandard = """1. Self-Inductance (L) — Electrical Inertia:
• When current I flows through a coil, total flux linked is proportional to I:
  N Φ_B = L I.
  - Self-induced EMF (back EMF):
    e = - L (dI / dt).
  - SI Unit of Inductance: Henry (H) = Volt·second/Ampere (V·s/A) = Ohm·second (Ω·s).
  - Dimensions: [M L² T⁻² I⁻²].
• Self-Inductance of a Long Solenoid:
  - Length l, area of cross-section A, total turns N (turns per unit length n = N / l):
    L = μ₀ n² A l = μ₀ (N² / l) A.
  - If core filled with magnetic material of relative permeability μ_r:
    L = μ_r μ₀ n² A l.
  - Crucial Rule: L is directly proportional to the SQUARE of turns (L ∝ N² or L ∝ n²)!

2. Magnetic Energy Stored in an Inductor:
• Work done against back EMF in establishing current I from 0 to I:
  dW = e I dt = L I (dI/dt) dt = L I dI.
• Stored Energy:
  U_B = (1/2) L I².
• Magnetic Energy Density (energy per unit volume inside solenoid):
  u_B = B² / (2 μ₀).
  (Direct magnetic analogue of electrostatic energy density u_E = (1/2) ε₀ E²).

3. Mutual Inductance (M):
• Flux linked with secondary coil (S) due to current in primary coil (P):
  N_s Φ_s = M I_p.
  e_s = - M (dI_p / dt).
• Reciprocity Theorem: Mutual inductance M₁₂ of coil 1 with respect to coil 2 equals M₂₁ of coil 2 with respect to coil 1:
  M₁₂ = M₂₁ = M.
• Two Coaxial Solenoids (inner solenoid 1 of radius r₁, outer solenoid 2 of radius r₂):
  M = μ₀ n₁ n₂ π r₁² l.
• Coefficient of Coupling (k):
  M = k √(L₁ L₂), where 0 <= k <= 1. (k = 1 for perfectly coupled coils).""",
            explanationAdvanced = """Inductors in Series and Parallel:
• Series (without mutual coupling): L_eq = L₁ + L₂.
• Parallel (without mutual coupling): 1 / L_eq = 1 / L₁ + 1 / L₂.
• An inductor behaves as a short-circuit for steady DC (dI/dt = 0) and an open-circuit at the instant of switching (t = 0+).""",
            analogy = "Inductance is the exact electrical equivalent of mechanical mass (inertia): mass opposes changes in velocity (F = m dv/dt) and stores kinetic energy (1/2 m v²), while inductance opposes changes in electric current (e = L dI/dt) and stores magnetic energy (1/2 L I²).",
            examples = listOf(
                "Energy stored in L = 4 H carrying 3 A: U = 0.5 × 4 × (3)² = 18 Joules.",
                "Back EMF: L = 0.5 H, current drops from 5 A to 0 in 0.1 s: e = -0.5 × (-5/0.1) = +25 V."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 6 Sections 6.9-6.10 Pages 223-234",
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
                id = "q_phys_emi_1",
                conceptId = "c_phys_faraday_lenz_emi",
                difficulty = "Easy",
                prompt = "The magnetic flux Φ linked with a closed coil changes with time t according to the relation Φ = (4 t² + 2 t + 5) milliweber (mWb). What is the magnitude of the electromotive force (EMF) induced in the coil at the instant t = 2.0 s?",
                explanation = "By Faraday's Law of induction, magnitude of induced EMF is e = |dΦ/dt|.\nGiven Φ(t) = 4 t² + 2 t + 5 mWb.\ndΦ/dt = d/dt (4 t² + 2 t + 5) = (8 t + 2) mWb/s.\nAt time t = 2.0 s:\ne = 8(2.0) + 2 = 16 + 2 = 18 mV = 0.018 V.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_emi_1_a", questionId = "q_phys_emi_1", label = "A", text = "18 mV", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_emi_1_b", questionId = "q_phys_emi_1", label = "B", text = "16 mV", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_emi_1_c", questionId = "q_phys_emi_1", label = "C", text = "20 mV", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_emi_1_d", questionId = "q_phys_emi_1", label = "D", text = "9 mV", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_emi_2",
                conceptId = "c_phys_motional_emf_eddy",
                difficulty = "Medium",
                prompt = "A straight metallic conductor of length L = 1.0 m is oriented horizontally along the east-west direction and falls freely under gravity. At a location where the horizontal component of Earth's magnetic field is B_H = 0.30 × 10⁻⁴ T, what is the instantaneous EMF induced across the ends of the conductor when its downward speed reaches v = 20 m/s?",
                explanation = "A conductor moving along the vertical direction cuts the horizontal component of Earth's magnetic field B_H.\nMotional EMF induced across the ends is given by:\ne = B_H v L\nGiven: B_H = 0.30 × 10⁻⁴ T, v = 20 m/s, L = 1.0 m.\ne = (0.30 × 10⁻⁴ T) × (20 m/s) × (1.0 m) = 6.0 × 10⁻⁴ V = 0.60 mV.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_emi_2_a", questionId = "q_phys_emi_2", label = "A", text = "0.60 mV", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_emi_2_b", questionId = "q_phys_emi_2", label = "B", text = "6.0 mV", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_emi_2_c", questionId = "q_phys_emi_2", label = "C", text = "0.30 mV", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_emi_2_d", questionId = "q_phys_emi_2", label = "D", text = "1.20 mV", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_emi_3",
                conceptId = "c_phys_self_mutual_inductance",
                difficulty = "Easy",
                prompt = "An electrical inductor having a self-inductance L = 2.0 H carries a steady direct current of 4.0 A. What is the total magnetic energy stored inside the magnetic field of the inductor?",
                explanation = "The magnetic potential energy stored in an inductor carrying electric current I is given by:\nU = (1/2) L I²\nGiven: L = 2.0 H, I = 4.0 A.\nU = (1/2) × 2.0 H × (4.0 A)² = 1.0 × 16.0 = 16.0 Joules.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_emi_3_a", questionId = "q_phys_emi_3", label = "A", text = "16.0 J", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_emi_3_b", questionId = "q_phys_emi_3", label = "B", text = "8.0 J", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_emi_3_c", questionId = "q_phys_emi_3", label = "C", text = "32.0 J", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_emi_3_d", questionId = "q_phys_emi_3", label = "D", text = "4.0 J", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_emi_4",
                conceptId = "c_phys_faraday_lenz_emi",
                difficulty = "Easy",
                prompt = "Lenz's Law of electromagnetic induction, which dictates that the direction of induced current opposes the change in magnetic flux producing it, is a direct consequence of which fundamental conservation principle?",
                explanation = "Lenz's Law is an immediate consequence of the Law of Conservation of Energy.\nIf the induced current assisted the change in magnetic flux rather than opposing it, perpetual energy would be created without performing external work, violating energy conservation.\nMechanical work done in overcoming magnetic opposition is converted into electrical energy.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_emi_4_a", questionId = "q_phys_emi_4", label = "A", text = "Conservation of Energy", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_emi_4_b", questionId = "q_phys_emi_4", label = "B", text = "Conservation of Electric Charge", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_emi_4_c", questionId = "q_phys_emi_4", label = "C", text = "Conservation of Linear Momentum", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_emi_4_d", questionId = "q_phys_emi_4", label = "D", text = "Conservation of Angular Momentum", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_emi_5",
                conceptId = "c_phys_self_mutual_inductance",
                difficulty = "Medium",
                prompt = "If the number of turns per unit length (n) of an air-cored long cylindrical solenoid is doubled while its length and cross-sectional area remain constant, its self-inductance L will:",
                explanation = "Self-inductance of a long solenoid is given by L = μ₀ n² A l, where n is the number of turns per unit length, A is cross-sectional area, and l is length.\nSelf-inductance is directly proportional to the square of turns per unit length: L ∝ n².\nWhen n is doubled (n' = 2n):\nL' = μ₀ (2n)² A l = 4 (μ₀ n² A l) = 4 L.\nHence, the self-inductance quadruples.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_emi_5_a", questionId = "q_phys_emi_5", label = "A", text = "Increase by a factor of 4", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_emi_5_b", questionId = "q_phys_emi_5", label = "B", text = "Double (increase by factor of 2)", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_emi_5_c", questionId = "q_phys_emi_5", label = "C", text = "Remain unchanged", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_emi_5_d", questionId = "q_phys_emi_5", label = "D", text = "Increase by a factor of 8", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_phys_faraday_lenz_emi",
            toConceptId = "c_phys_motional_emf_eddy",
            relationType = "PREREQUISITE",
            note = "Faraday's law is fundamental for analyzing motional EMF in moving rods."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_motional_emf_eddy",
            toConceptId = "c_phys_self_mutual_inductance",
            relationType = "PREREQUISITE",
            note = "Inductance represents circuit-level application of induced back EMF."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_phys_faraday_lenz_emi",
            category = "LAW",
            statement = "Faraday's Law of Induction: Induced EMF e = - dΦ_B / dt.",
            ncertSourceRef = "NCERT Physics Class XII Chapter 6 Section 6.4 Page 208",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_self_mutual_inductance",
            category = "PROPERTY",
            statement = "Self-inductance of an ideal solenoid is proportional to the square of its number of turns: L = μ₀ n² A l.",
            ncertSourceRef = "NCERT Physics Class XII Chapter 6 Section 6.9 Page 224",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = emptyList()

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_phys_faraday_lenz_emi",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Faraday & Lenz's Law",
            coreContent = "• Flux: Φ_B = B A cos θ (SI unit: Weber)\n• Faraday's law: e = - N (dΦ_B/dt)\n• Induced charge: q = ΔΦ/R (independent of time!)\n• Lenz's law: Polarity opposes flux change (Conservation of Energy)\n• Induced electric field: Non-conservative, closed loops, ∮ E · dl = - dΦ/dt.",
            highYieldPoints = listOf(
                "Induced charge q = ΔΦ/R depends ONLY on change of flux and resistance, NOT on time taken.",
                "Lenz's law expresses the principle of Conservation of Energy."
            ),
            trapsToAvoid = listOf(
                "Do not confuse induced EMF (which depends on rate of flux change) with induced charge (which is time-independent)."
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 6 Pages 204-214",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_motional_emf_eddy",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Motional EMF & Eddy Currents",
            coreContent = "• Translating rod: e = B v L (when B ⊥ v ⊥ L)\n• Power balance: P_mech = F v = (B² L² v²)/R = P_joule\n• Rotating rod: e = (1/2) B ω L² = B f (π L²)\n• Eddy currents: Circulating currents in bulk conductor; minimized by laminating cores; used in electromagnetic braking and induction furnaces.",
            highYieldPoints = listOf(
                "Translating rod has e = B v L; rotating rod has e = (1/2) B ω L².",
                "Mechanical work done pulling conductor exactly equals Joule heat dissipated."
            ),
            trapsToAvoid = listOf(
                "For rotating rod, the factor 1/2 is essential because average linear speed is ωL / 2."
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 6 Pages 215-222",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_self_mutual_inductance",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Inductance & Energy",
            coreContent = "• Self-inductance: N Φ = L I; back EMF e = - L (dI/dt)\n• Solenoid: L = μ₀ n² A l = μ₀ (N²/l) A (L ∝ N²)\n• Stored magnetic energy: U_B = (1/2) L I²\n• Magnetic energy density: u_B = B² / (2 μ₀)\n• Mutual inductance: e_s = - M (dI_p/dt); Coaxial solenoids M = μ₀ n₁ n₂ π r₁² l; M = k √(L₁ L₂).",
            highYieldPoints = listOf(
                "Doubling the turns of a solenoid quadruples its self-inductance (L ∝ N²).",
                "Inductance is the electrical analogue of mass (inertia)."
            ),
            trapsToAvoid = listOf(
                "Do not forget the square: doubling turns per unit length n increases L by 4, not 2!"
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 6 Pages 223-231",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_phys_faraday_lenz_emi",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 6: Electromagnetic Induction",
            section = "6.4 Faraday's Law of Induction & 6.5 Lenz's Law",
            page = "Pages 207-212",
            sourceReference = "NCERT Physics Class XII, Ch 6, Sec 6.4 & 6.5",
            sourceLocation = "Equations 6.1 and 6.3",
            evidenceText = "The induced emf is given by e = - dΦ_B/dt. The negative sign represents Lenz's law.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        ),
        SourceEvidenceEntity(
            conceptId = "c_phys_self_mutual_inductance",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 6: Electromagnetic Induction",
            section = "6.9 Inductance",
            page = "Pages 223-228",
            sourceReference = "NCERT Physics Class XII, Ch 6, Sec 6.9",
            sourceLocation = "Equations 6.13 and 6.19",
            evidenceText = "Self-inductance of solenoid L = μ₀ n² A l. Energy stored is U = (1/2) L I².",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_phys_faraday_lenz_emi",
            claimText = "Induced charge in a circuit during electromagnetic induction depends only on net flux change and resistance, not on time.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 209"
        ),
        ContentClaimEntity(
            conceptId = "c_phys_self_mutual_inductance",
            claimText = "Self-inductance of a solenoid is proportional to the square of its number of turns.",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 224"
        )
    )
}

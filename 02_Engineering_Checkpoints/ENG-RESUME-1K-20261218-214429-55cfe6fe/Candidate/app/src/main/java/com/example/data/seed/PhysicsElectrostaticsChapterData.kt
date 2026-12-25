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
 * NEET PHYSICS CHAPTER 12: ELECTROSTATICS
 * Class XII — NCERT Unit XI (Electric Charges & Fields + Potential & Capacitance)
 * Core NEET Relevance: High-Yield Electrostatics (4-5 Questions annually)
 * ============================================================================
 */
object PhysicsElectrostaticsChapterData {

    const val CHAPTER_ID = "chap_phys_electrostatics"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_phys_coulomb_law_field",
            chapterId = CHAPTER_ID,
            name = "Coulomb's Law, Electric Field & Gauss's Law",
            slug = "coulomb-law-electric-field-gauss",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_vectors"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_electric_potential_equipotential",
            chapterId = CHAPTER_ID,
            name = "Electrostatic Potential, Potential Energy & Equipotential Surfaces",
            slug = "electrostatic-potential-energy-equipotential",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_coulomb_law_field"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_phys_capacitance_dielectrics",
            chapterId = CHAPTER_ID,
            name = "Capacitance, Dielectric Polarization & Electrostatic Energy Storage",
            slug = "capacitance-dielectrics-energy-storage",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_electric_potential_equipotential"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_phys_coulomb_law_field",
            conceptId = "c_phys_coulomb_law_field",
            version = 1,
            explanationSimple = "Coulomb's Law quantifies the electrostatic force between two stationary point charges, inversely proportional to the square of separation. Electric field is the force per unit test charge, and Gauss's Law relates electric flux through a closed Gaussian surface to enclosed charge.",
            explanationStandard = """1. Coulomb's Law:
• Magnitude: F = (1 / (4πε₀)) × (|q₁ · q₂| / r²)
  - In SI units: 1 / (4πε₀) = 8.98755 × 10⁹ N·m²/C² ≈ 9 × 10⁹ N·m²/C².
  - Permittivity of free space ε₀ = 8.854 × 10⁻¹² C²/(N·m²), dimensions: [M⁻¹ L⁻³ T⁴ I²].
  - Medium of dielectric constant K (relative permittivity ε_r): F_med = F_vac / K.
• Vector Form: F₁₂ = (1 / (4πε₀)) × (q₁ q₂ / r²) r̂₂₁ (directed along the line connecting charges).
  - Obey's Newton's third law: F₁₂ = - F₂₁.

2. Electric Field (E):
• E = lim (q₀ -> 0) [F / q₀]. SI Unit: N/C or V/m. Dimensions: [M L T⁻³ I⁻¹].
• Point charge: E = (1 / (4πε₀)) × (q / r²) r̂. Radially outward for q > 0, inward for q < 0.
• Electric Dipole (p = q · 2a, direction: from -q to +q):
  - Axial field (r >> a): E_axial = (1 / (4πε₀)) × (2p / r³) (along p).
  - Equatorial field (r >> a): E_equatorial = (1 / (4πε₀)) × (p / r³) (opposite to p).
  - Relation: E_axial = 2 × E_equatorial.

3. Electric Flux and Gauss's Law:
• Flux Φ_E = ∮ E · dA = E A cos θ. SI Unit: N·m²/C or V·m.
• Gauss's Law: ∮ E · dA = q_enclosed / ε₀.
  - Infinite straight wire (linear charge density λ): E = λ / (2πε₀ r).
  - Infinite plane sheet (surface charge density σ): E = σ / (2ε₀) (independent of distance).
  - Thin spherical shell of radius R (total charge Q):
    * Outside (r > R): E = Q / (4πε₀ r²).
    * Surface (r = R): E = Q / (4πε₀ R²).
    * Inside (r < R): E = 0 (enclosed charge is zero).""",
            explanationAdvanced = """Electrostatic Boundary Conditions & Dipole Torque:
• Torque on dipole in uniform field: τ = p × E, magnitude τ = p E sin θ.
• Potential energy of dipole in uniform field: U = - p · E = - p E cos θ.
  - Stable equilibrium at θ = 0° (U = - pE).
  - Unstable equilibrium at θ = 180° (U = + pE).
• Gauss's Law is valid only because of the inverse-square dependence of Coulomb's Law. Any deviation from 1/r² would invalidate Gauss's Law.""",
            analogy = "Gauss's law is like counting light escaping a hollow translucent sphere: if the light bulb inside shines with total luminous power, the total light flux crossing the sphere depends solely on the bulb inside, independent of whether the sphere is small, large, or distorted in shape.",
            examples = listOf(
                "Two charges +2 μC and -2 μC at 0.1 m: Dipole moment p = 2×10⁻⁶ × 0.1 = 2×10⁻⁷ C·m.",
                "Flux through cube enclosing +5 μC: Φ = 5×10⁻⁶ / (8.854×10⁻¹²) = 5.65×10⁵ N·m²/C."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 1 Sections 1.1-1.15 Pages 1-48",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_electric_potential_equipotential",
            conceptId = "c_phys_electric_potential_equipotential",
            version = 1,
            explanationSimple = "Electric potential at a point is the external work done per unit positive charge in bringing it from infinity to that point without acceleration. Equipotential surfaces have uniform potential, requiring zero work to move a charge across them.",
            explanationStandard = """1. Electrostatic Potential (V) & Potential Difference (ΔV):
• V(r) = - ∫ (E · dr) from ∞ to r.
  - SI Unit: Volt (V) = Joule per Coulomb (J/C).
  - Dimensions: [M L² T⁻³ I⁻¹].
• Point charge potential: V = (1 / (4πε₀)) × (q / r). Scalar quantity.
• Electric Dipole Potential:
  - At distance r and angle θ with dipole moment p: V = (1 / (4πε₀)) × (p cos θ / r²).
  - Axial line (θ = 0°, 180°): V = ± (1 / (4πε₀)) × (p / r²).
  - Equatorial plane (θ = 90°): V = 0 everywhere on the equatorial line.

2. Potential Energy of System of Charges:
• Two point charges: U = (1 / (4πε₀)) × (q₁ q₂ / r₁₂).
• Three point charges: U = (1 / (4πε₀)) × [ (q₁q₂/r₁₂) + (q₂q₃/r₂₃) + (q₁q₃/r₁₃) ].
• Work done by external force in moving charge q from A to B: W_ext = q (V_B - V_A) = ΔU.

3. Relation between Electric Field and Potential:
• E = - dV / dr (Electric field is the negative spatial gradient of electric potential).
• Direction of E points along the direction of steepest decrease of potential.
• In cartesian coordinates: E = - (∂V/∂x î + ∂V/∂y ĵ + ∂V/∂z k̂).

4. Equipotential Surfaces:
• Surface over which electric potential has a constant value everywhere.
• Key Properties:
  - Work done in moving any charge between two points on an equipotential surface is ZERO: W = q ΔV = 0.
  - Electric field lines are always PERPENDICULAR to the equipotential surface at every point.
  - Two equipotential surfaces can NEVER intersect each other (would imply two different potentials at the same point).
  - Equipotential surfaces are crowded closer in regions of strong electric field (since dr = - dV / E).""",
            explanationAdvanced = """Electrostatics of Conductors:
• Inside a conductor in electrostatic equilibrium, E = 0.
• Throughout the entire volume of a conductor, electric potential is uniform and equal to that at its surface.
• Excess charge on a conductor resides entirely on its outer surface.
• Just outside the surface of a conductor, E = (σ / ε₀) n̂.""",
            analogy = "Electric potential is analogous to topographical elevation on a map. Equipotential lines are contour lines of constant height; water (positive charge) flows downhill in the direction of steepest decline (electric field), and walking along a contour line takes zero work against gravity.",
            examples = listOf(
                "Work in moving charge on equipotential: W = q(V - V) = 0.",
                "Potential of spherical shell (radius R, charge Q): V = Q/(4πε₀R) for r <= R; V = Q/(4πε₀r) for r > R."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 2 Sections 2.1-2.8 Pages 51-72",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_capacitance_dielectrics",
            conceptId = "c_phys_capacitance_dielectrics",
            version = 1,
            explanationSimple = "A capacitor stores electric charge and electrostatic energy in the electric field between two conductors. Inserting a dielectric of dielectric constant K multiplies capacitance by K by reducing the internal electric field through dielectric polarization.",
            explanationStandard = """1. Capacitance Definition & Parallel Plate Capacitor:
• Definition: C = Q / V. SI Unit: Farad (F) = C/V. Dimensions: [M⁻¹ L⁻² T⁴ I²].
• Parallel Plate Capacitor with vacuum:
  - C₀ = ε₀ A / d, where A is plate area and d is plate separation.
• With Dielectric Slab (dielectric constant K = ε_r) filling gap:
  - Electric field reduced by polarization: E = E₀ / K.
  - Potential difference: V = V₀ / K.
  - Capacitance: C = K C₀ = K ε₀ A / d.

2. Combination of Capacitors:
• Series Combination:
  - Charge Q is identical on all capacitors: Q₁ = Q₂ = Q₃ = Q.
  - 1 / C_eq = 1 / C₁ + 1 / C₂ + 1 / C₃ + ...
  - Equivalent capacitance is smaller than the smallest individual capacitance.
• Parallel Combination:
  - Potential difference V is identical across all capacitors: V₁ = V₂ = V₃ = V.
  - C_eq = C₁ + C₂ + C₃ + ...
  - Equivalent capacitance is larger than the largest individual capacitance.

3. Energy Stored in a Charged Capacitor:
• Stored Electrostatic Energy:
  U = (1/2) Q V = (1/2) C V² = Q² / (2 C).
• Energy Density (Energy per unit volume):
  u_E = (1/2) ε₀ E² (in vacuum) or (1/2) K ε₀ E² (in medium).
• Battery Connected vs Disconnected on Inserting Dielectric:
  - Case 1 (Battery Disconnected): Charge Q remains constant.
    C' = K C₀; V' = V₀ / K; E' = E₀ / K; U' = U₀ / K.
  - Case 2 (Battery Remains Connected): Voltage V remains constant.
    C' = K C₀; V' = V₀; Q' = K Q₀; E' = E₀; U' = K U₀.

4. Redistribution of Charge & Energy Loss:
• Common potential when connecting charged capacitors C₁ (at V₁) and C₂ (at V₂):
  V_common = (C₁ V₁ + C₂ V₂) / (C₁ + C₂).
• Loss in electrostatic energy (dissipated as heat/electromagnetic radiation):
  ΔU = (1/2) [ (C₁ C₂) / (C₁ + C₂) ] (V₁ - V₂)². Always ΔU >= 0.""",
            explanationAdvanced = """Dielectric Polarization Mechanics:
• Polar molecules (permanent dipole, e.g. H₂O, HCl) align with E.
• Non-polar molecules (symmetrical, e.g. O₂, N₂, CO₂) develop induced dipoles.
• Polarization P = χ_e ε₀ E, where χ_e is electric susceptibility.
• Relation: K = 1 + χ_e.""",
            analogy = "A capacitor is like an elastic water tank: the height of the water level corresponds to voltage (V), the volume of water stored is charge (Q), and the width/cross-sectional area of the tank is capacitance (C). A wider tank holds more water for the same water height.",
            examples = listOf(
                "Parallel plate: A = 1 m², d = 1 mm: C = 8.854×10⁻¹² × 1 / 10⁻³ = 8.854 nF.",
                "Energy in 100 μF at 200 V: U = (1/2) × 10⁻⁴ × (200)² = 2.0 Joules."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 2 Sections 2.9-2.16 Pages 73-90",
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
                id = "q_phys_elec_1",
                conceptId = "c_phys_coulomb_law_field",
                difficulty = "Easy",
                prompt = "A closed Gaussian surface of arbitrary shape completely encloses an electric dipole comprising two equal and opposite charges +q and -q separated by distance 2a. The net electric flux emerging through the Gaussian surface is:",
                explanation = "By Gauss's Law, the total electric flux through any closed surface is given by Φ_E = q_enclosed / ε₀.\nHere, the Gaussian surface encloses an electric dipole, so the net enclosed charge is q_enclosed = (+q) + (-q) = 0.\nTherefore, the net electric flux Φ_E = 0 / ε₀ = 0.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_elec_1_a", questionId = "q_phys_elec_1", label = "A", text = "0", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_elec_1_b", questionId = "q_phys_elec_1", label = "B", text = "q / ε₀", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_elec_1_c", questionId = "q_phys_elec_1", label = "C", text = "2q / ε₀", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_elec_1_d", questionId = "q_phys_elec_1", label = "D", text = "q / (2ε₀)", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_elec_2",
                conceptId = "c_phys_electric_potential_equipotential",
                difficulty = "Medium",
                prompt = "Two point charges +4 μC and -2 μC are held fixed at a distance of 1.0 m apart in free space. The electric potential is zero at a point located on the line joining them between the two charges at a distance x from the +4 μC charge. The value of x is:",
                explanation = "Let point P be at distance x from +4 μC, so its distance from -2 μC is (1.0 - x) m.\nNet potential V_P = V₁ + V₂ = (1 / 4πε₀) [ q₁ / x + q₂ / (1.0 - x) ] = 0.\nTherefore: (4 × 10⁻⁶) / x + (-2 × 10⁻⁶) / (1.0 - x) = 0\n4 / x = 2 / (1.0 - x) => 4(1.0 - x) = 2x => 4 - 4x = 2x => 6x = 4 => x = 4/6 = 0.67 m (or 2/3 m from +4 μC).",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_elec_2_a", questionId = "q_phys_elec_2", label = "A", text = "0.67 m", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_elec_2_b", questionId = "q_phys_elec_2", label = "B", text = "0.33 m", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_elec_2_c", questionId = "q_phys_elec_2", label = "C", text = "0.50 m", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_elec_2_d", questionId = "q_phys_elec_2", label = "D", text = "0.75 m", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_elec_3",
                conceptId = "c_phys_capacitance_dielectrics",
                difficulty = "Medium",
                prompt = "A parallel plate air capacitor has a capacitance of 10 μF connected across a DC voltage source of V volts. While the battery remains connected, a dielectric slab of dielectric constant K = 5 is introduced so as to completely fill the space between the plates. Which of the following correctly describes the resulting state?",
                explanation = "Since the battery remains continuously connected across the capacitor plates, the potential difference across the plates remains constant at V volts.\nThe capacitance increases by a factor of K: C' = K × C₀ = 5 × 10 μF = 50 μF.\nCharge also increases: Q' = C' V = 5 Q₀, drawing additional charge from the battery.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_elec_3_a", questionId = "q_phys_elec_3", label = "A", text = "Capacitance becomes 50 μF and potential difference remains V", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_elec_3_b", questionId = "q_phys_elec_3", label = "B", text = "Capacitance becomes 50 μF and potential difference drops to V / 5", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_elec_3_c", questionId = "q_phys_elec_3", label = "C", text = "Capacitance drops to 2 μF and potential difference remains V", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_elec_3_d", questionId = "q_phys_elec_3", label = "D", text = "Capacitance remains 10 μF and potential difference increases to 5 V", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_elec_4",
                conceptId = "c_phys_coulomb_law_field",
                difficulty = "Easy",
                prompt = "Two point charges situated at a distance r in air exert an electrostatic force F on each other. When the entire system is placed in distilled water having dielectric constant K = 80 at the same separation distance, the electrostatic force between them becomes:",
                explanation = "By Coulomb's Law in a material dielectric medium:\nF_med = (1 / (4πε₀ K)) × (q₁ q₂ / r²) = F_air / K.\nGiven K = 80, the electrostatic force in water is F / 80.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_elec_4_a", questionId = "q_phys_elec_4", label = "A", text = "F / 80", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_elec_4_b", questionId = "q_phys_elec_4", label = "B", text = "80 F", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_elec_4_c", questionId = "q_phys_elec_4", label = "C", text = "F / 40", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_elec_4_d", questionId = "q_phys_elec_4", label = "D", text = "F / 1600", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_elec_5",
                conceptId = "c_phys_capacitance_dielectrics",
                difficulty = "Medium",
                prompt = "A 20 μF capacitor is charged to a potential difference of 100 V and then disconnected from the charging battery. It is then connected in parallel across an uncharged 30 μF capacitor. The common potential across the parallel combination is:",
                explanation = "Initial charge on 20 μF capacitor: Q = C₁ V₁ = 20 μF × 100 V = 2000 μC.\nWhen connected in parallel with uncharged 30 μF capacitor, total charge is conserved:\nQ_total = 2000 μC.\nTotal equivalent parallel capacitance: C_eq = C₁ + C₂ = 20 μF + 30 μF = 50 μF.\nCommon potential: V_common = Q_total / C_eq = 2000 μC / 50 μF = 40 V.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_elec_5_a", questionId = "q_phys_elec_5", label = "A", text = "40 V", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_elec_5_b", questionId = "q_phys_elec_5", label = "B", text = "50 V", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_elec_5_c", questionId = "q_phys_elec_5", label = "C", text = "60 V", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_elec_5_d", questionId = "q_phys_elec_5", label = "D", text = "20 V", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_phys_coulomb_law_field",
            toConceptId = "c_phys_electric_potential_equipotential",
            relationType = "PREREQUISITE",
            note = "Electric field is foundational for line integral definition of electric potential."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_electric_potential_equipotential",
            toConceptId = "c_phys_capacitance_dielectrics",
            relationType = "PREREQUISITE",
            note = "Capacitance definition requires understanding of potential difference between conductors."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_phys_coulomb_law_field",
            category = "LAW",
            statement = "Coulomb's Law: Electrostatic force between two stationary point charges is F = (1 / 4πε₀) (q₁q₂ / r²).",
            ncertSourceRef = "NCERT Physics Class XII Chapter 1 Section 1.6 Page 10",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_coulomb_law_field",
            category = "THEOREM",
            statement = "Gauss's Law: Total electric flux through a closed Gaussian surface equals 1/ε₀ times net enclosed charge: ∮ E · dA = q_enc / ε₀.",
            ncertSourceRef = "NCERT Physics Class XII Chapter 1 Section 1.14 Page 33",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_capacitance_dielectrics",
            category = "PROPERTY",
            statement = "Inserting a dielectric slab of dielectric constant K increases capacitance from C₀ to K C₀.",
            ncertSourceRef = "NCERT Physics Class XII Chapter 2 Section 2.11 Page 76",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = emptyList()

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_phys_coulomb_law_field",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Coulomb & Gauss's Law",
            coreContent = "• Coulomb: F = k |q₁q₂|/r², where k = 1/(4πε₀) = 9×10⁹ N·m²/C²\n• In medium of dielectric K: F_med = F_vac / K\n• Dipole field: E_axial = 2kp/r³, E_equatorial = kp/r³ (E_axial = 2 E_eq)\n• Gauss's Law: Φ = ∮ E · dA = q_enc / ε₀\n• Field of infinite wire: E = λ/(2πε₀r); infinite plane: E = σ/(2ε₀).",
            highYieldPoints = listOf(
                "Flux through any closed surface enclosing a dipole is always ZERO.",
                "Field inside a charged spherical shell is zero (E = 0 for r < R)."
            ),
            trapsToAvoid = listOf(
                "Do not forget to divide by K when charges are placed in a material medium."
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 1 Pages 10-38",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_electric_potential_equipotential",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Electric Potential & Gradient",
            coreContent = "• Potential: V = k q / r (scalar quantity)\n• Relation: E = - dV/dr (E points in direction of decreasing V)\n• Dipole potential: V = k p cos θ / r² (V = 0 on equatorial plane)\n• Potential energy of 2 charges: U = k q₁ q₂ / r\n• Equipotential surface: V is constant; W = q ΔV = 0; E is perpendicular everywhere.",
            highYieldPoints = listOf(
                "Electric potential at any point on equatorial plane of dipole is ZERO.",
                "Work done in moving charge along an equipotential surface is always ZERO."
            ),
            trapsToAvoid = listOf(
                "Do not confuse electric field being zero with potential being zero: inside a charged shell E = 0 but V = constant = Q/(4πε₀R)."
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 2 Pages 53-72",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_capacitance_dielectrics",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Capacitors & Dielectrics",
            coreContent = "• Capacitance: C = Q/V; Parallel plate: C₀ = ε₀ A / d\n• Dielectric inserted: C = K C₀\n• Series: 1/C_eq = 1/C₁ + 1/C₂; Parallel: C_eq = C₁ + C₂\n• Stored energy: U = (1/2) C V² = Q² / (2C) = (1/2) Q V\n• Energy density: u_E = (1/2) ε₀ E²\n• Battery connected: V constant, Q & U multiply by K; Disconnected: Q constant, V & U divide by K.",
            highYieldPoints = listOf(
                "When battery remains connected, voltage V is invariant on inserting dielectric.",
                "Energy loss on connecting two charged capacitors: ΔU = (1/2) [C₁C₂/(C₁+C₂)] (V₁ - V₂)²."
            ),
            trapsToAvoid = listOf(
                "Always check whether the battery is disconnected or remains connected before answering!"
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 2 Pages 73-89",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_phys_coulomb_law_field",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 1: Electric Charges and Fields",
            section = "1.6 Coulomb's Law & 1.14 Gauss's Law",
            page = "Pages 10-35",
            sourceReference = "NCERT Physics Class XII, Ch 1, Sec 1.6 & 1.14",
            sourceLocation = "Equations 1.1 and 1.31",
            evidenceText = "Coulomb force F = (1/4πε₀) (q₁q₂/r²). Gauss's law states that total flux through a closed surface is q/ε₀.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        ),
        SourceEvidenceEntity(
            conceptId = "c_phys_capacitance_dielectrics",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 2: Electrostatic Potential and Capacitance",
            section = "2.11 Capacitors and Dielectrics",
            page = "Pages 75-82",
            sourceReference = "NCERT Physics Class XII, Ch 2, Sec 2.11",
            sourceLocation = "Equation 2.45: Capacitance with dielectric slab",
            evidenceText = "The capacitance C with a dielectric medium of dielectric constant K is given by C = K C₀.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_phys_coulomb_law_field",
            claimText = "The total electric flux through any closed Gaussian surface enclosing an electric dipole is zero.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 34"
        ),
        ContentClaimEntity(
            conceptId = "c_phys_capacitance_dielectrics",
            claimText = "When a dielectric slab of dielectric constant K is introduced into an isolated charged capacitor, the stored electrostatic energy decreases by a factor of K.",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = true,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 81"
        )
    )
}

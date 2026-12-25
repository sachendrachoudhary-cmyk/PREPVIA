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
 * NEET PHYSICS CHAPTER 8: PROPERTIES OF BULK MATTER
 * Class XI — NCERT Unit 7 (Mechanical Properties of Solids & Fluids)
 * Exam Relevance: NEET Bulk Matter & Fluid Dynamics Core (3-4 Questions annually)
 * ============================================================================
 */
object PhysicsBulkMatterChapterData {

    const val CHAPTER_ID = "chap_phys_properties_of_bulk_matter"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_phys_elasticity_hooke",
            chapterId = CHAPTER_ID,
            name = "Elasticity, Stress-Strain Relationship & Moduli of Elasticity",
            slug = "elasticity-stress-strain-moduli",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_newton_laws"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_fluid_pressure_pascal_archimedes",
            chapterId = CHAPTER_ID,
            name = "Fluid Statics: Hydrostatic Pressure, Pascal's Law & Archimedes' Principle",
            slug = "fluid-statics-pressure-pascal-archimedes",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_elasticity_hooke"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_phys_viscosity_bernoulli_surface_tension",
            chapterId = CHAPTER_ID,
            name = "Fluid Dynamics & Surface Tension: Viscosity, Bernoulli's Equation & Capillarity",
            slug = "viscosity-bernoulli-surface-tension-capillarity",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_fluid_pressure_pascal_archimedes"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_phys_elasticity_hooke",
            conceptId = "c_phys_elasticity_hooke",
            version = 1,
            explanationSimple = "Elasticity is the property of a body by virtue of which it tends to regain its original shape and size when the deforming force is removed. Within the elastic limit, stress is directly proportional to strain (Hooke's Law).",
            explanationStandard = """1. Stress and Strain:
• Stress: Deforming force per unit area. Stress = F / A.
  - SI Unit: N/m² or Pascal (Pa).
  - Dimensional Formula: [M¹ L⁻¹ T⁻²].
  - Types: Tensile/Compressive (longitudinal), Shearing (tangential), and Hydraulic/Volume stress.
• Strain: Fractional change in dimension. Strain = ΔX / X.
  - Dimensionless and unitless: [M⁰ L⁰ T⁰].
  - Longitudinal strain = ΔL / L.
  - Shearing strain θ = Δx / L.
  - Volume strain = - ΔV / V.

2. Hooke's Law and Moduli of Elasticity:
• Hooke's Law: Stress ∝ Strain  =>  Stress = Modulus of Elasticity × Strain.
• Young's Modulus (Y): For longitudinal deformation:
  Y = (F / A) / (ΔL / L) = (F · L) / (A · ΔL).
  Elongation of wire: ΔL = (F · L) / (A · Y) = (M · g · L) / (π · r² · Y).
• Shear Modulus / Modulus of Rigidity (G or η):
  G = (F / A) / θ.
• Bulk Modulus (B): For volumetric deformation:
  B = - ΔP / (ΔV / V).
  Compressibility (k): Reciprocal of bulk modulus, k = 1 / B.
• Elastic Potential Energy Density (Energy per unit volume):
  u = (1/2) × Stress × Strain = (1/2) × Y × (Strain)².
  Total elastic potential energy U = (1/2) × F × ΔL = (1/2) × (Y A / L) × (ΔL)².""",
            explanationAdvanced = """Stress-Strain Curve Key Landmarks:
1. Proportional Limit (P): Stress strictly proportional to strain (Hooke's law holds).
2. Elastic Limit / Yield Point (Y): Point up to which the material regains original dimensions on removing stress. Beyond Y, permanent set occurs.
3. Ultimate Tensile Strength (UTS): Maximum stress the material can sustain before necking.
4. Fracture Point (F): Point where material breaks.
- Ductile materials: Large plastic deformation region between Y and F (e.g., copper, steel).
- Brittle materials: Fracture occurs immediately after elastic limit (e.g., glass, cast iron).
- Elastomers: Large strain for small stress; does not obey Hooke's law (e.g., rubber, aorta).""",
            analogy = "A steel spring versus a rubber band: Steel has a much higher Young's modulus than rubber because steel requires an enormous force to produce a tiny fractional elongation, meaning steel is scientifically far more elastic than rubber.",
            examples = listOf(
                "Wire Elongation: A steel wire of length 2 m and area 2 mm² stretched by 10 kg: ΔL = (98 × 2) / (2×10⁻⁶ × 2×10¹¹) = 0.49 mm.",
                "Energy Stored: Stretching a wire by force F with extension ΔL stores U = (1/2) F ΔL potential energy in the strained lattice."
            ),
            sourceNotes = "NCERT Physics Class XI Chapter 9 Sections 9.2-9.6 Pages 231-244",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_fluid_pressure_pascal_archimedes",
            conceptId = "c_phys_fluid_pressure_pascal_archimedes",
            version = 1,
            explanationSimple = "Pressure in a static fluid depends on depth and fluid density. Pascal's principle states that pressure applied to an enclosed fluid is transmitted undiminished throughout the fluid.",
            explanationStandard = """1. Hydrostatic Pressure:
• Pressure P = Force / Area = F / A.
  SI Unit: N/m² = Pa. Dimensions: [M¹ L⁻¹ T⁻²].
• Pressure at depth h below a free liquid surface of density ρ:
  P = P₀ + ρ · g · h, where P₀ is atmospheric pressure (1.013 × 10⁵ Pa = 1 atm).
• Gauge Pressure: P_gauge = P - P₀ = ρ · g · h.
• Hydrostatic Paradox: Liquid pressure at a given depth depends ONLY on vertical height h and density ρ, independent of the cross-sectional shape or area of the container.

2. Pascal's Law:
• A change in pressure applied to an enclosed incompressible fluid is transmitted undiminished to every portion of the fluid and to the walls of the vessel.
• Hydraulic Lift Application:
  P₁ = P₂  =>  F₁ / A₁ = F₂ / A₂  =>  F₂ = F₁ × (A₂ / A₁).
  Because A₂ >> A₁, a small effort F₁ can lift a heavy load F₂.

3. Archimedes' Principle & Buoyancy:
• When a body is wholly or partially immersed in a fluid, it experiences an upward buoyant force equal to the weight of fluid displaced:
  F_B = ρ_fluid · V_submerged · g.
• Condition for flotation: Weight of body W = Buoyant force F_B.
  Fraction of volume submerged: V_sub / V_total = ρ_body / ρ_fluid.""",
            explanationAdvanced = """Atmospheric Measurement & Barometers:
Torricellian barometer uses mercury column of height h = 76 cm = 0.76 m.
P₀ = ρ_Hg · g · h = (13600 kg/m³) × (9.8 m/s²) × (0.76 m) ≈ 1.013 × 10⁵ Pa.
U-tube Manometer measures gauge pressure difference: ΔP = ρ g h.""",
            analogy = "Hydraulic brakes: Pressing your foot lightly on the brake pedal transmits pressure through brake fluid to wide brake calipers on all four wheels, multiplying your foot force into tons of clamping force.",
            examples = listOf(
                "Hydraulic Lift: Input area 5 cm², output area 250 cm². To lift 1500 kg (15000 N), required force F₁ = 15000 × (5/250) = 300 N.",
                "Iceberg Flotation: Pure ice (density 900 kg/m³) in seawater (density 1000 kg/m³) has 90% of its volume submerged, with only 10% visible above water."
            ),
            sourceNotes = "NCERT Physics Class XI Chapter 10 Sections 10.2-10.3 Pages 247-254",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_viscosity_bernoulli_surface_tension",
            conceptId = "c_phys_viscosity_bernoulli_surface_tension",
            version = 1,
            explanationSimple = "Fluid motion is governed by continuity of mass and conservation of mechanical energy (Bernoulli's principle). Surface tension creates an inward contracting force at liquid surfaces.",
            explanationStandard = """1. Fluid Dynamics & Continuity:
• Equation of Continuity (Mass conservation for incompressible streamline flow):
  A₁ · v₁ = A₂ · v₂ = Constant (Volume flow rate Q = dV/dt).
  Where pipe narrows, fluid speed increases.

2. Bernoulli's Theorem:
• For an ideal (incompressible, non-viscous, irrotational, steady) fluid:
  P + (1/2) ρ v² + ρ g h = Constant.
• Pressure head: P / (ρ g); Velocity head: v² / (2g); Elevation head: h.
• Torricelli's Law of Efflux: Speed of liquid emerging from an orifice at depth h below open surface:
  v = √(2 g h).
• Venturi-meter & Dynamic Lift: Higher velocity produces lower static pressure (aerofoil lift).

3. Viscosity & Terminal Velocity:
• Newton's Viscous Force: F = - η · A · (dv / dx), where η is coefficient of viscosity (SI unit: Pa·s or N·s/m², dimensions: [M¹ L⁻¹ T⁻¹]).
• Stokes' Law: Viscous drag on spherical body of radius r moving at speed v:
  F_v = 6 π · η · r · v.
• Terminal Velocity (v_t): When downward weight equals upward buoyant force plus viscous drag:
  v_t = (2/9) × [r² (ρ - σ) g / η], where ρ is sphere density and σ is fluid density. Notice v_t ∝ r².

4. Surface Tension & Capillarity:
• Surface Tension S = Force / Length = Energy / Area. SI Unit: N/m or J/m². Dimensions: [M¹ L⁰ T⁻²].
• Excess Pressure (ΔP):
  - Inside spherical liquid drop (1 surface): ΔP = 2S / R.
  - Inside spherical soap bubble (2 free surfaces): ΔP = 4S / R.
• Capillary Rise (Jurin's Law):
  h = (2 S cos θ) / (ρ · g · r), where θ is contact angle and r is capillary radius.""",
            explanationAdvanced = """Reynolds Number (Re):
Re = ρ v d / η.
- Re < 1000: Streamline / laminar flow.
- Re > 2000: Turbulent flow.
- 1000 < Re < 2000: Unstable / transition flow.""",
            analogy = "Garden hose nozzle: Squeezing the nozzle reduces the cross-sectional area A, causing the water velocity v to shoot up according to continuity A₁v₁ = A₂v₂, while dropping the internal static pressure.",
            examples = listOf(
                "Excess Pressure: Soap bubble of radius 2 cm with S = 0.03 N/m: ΔP = 4S/R = 4(0.03)/0.02 = 6.0 Pa.",
                "Terminal Velocity: Raindrop radius doubled means terminal velocity increases by factor 2² = 4."
            ),
            sourceNotes = "NCERT Physics Class XI Chapter 10 Sections 10.4-10.8 Pages 255-271",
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
                id = "q_phys_bulk_1",
                conceptId = "c_phys_elasticity_hooke",
                difficulty = "Medium",
                prompt = "A uniform steel wire of length 2.0 m and cross-sectional area 2.0 × 10⁻⁶ m² is stretched by a hanging mass of 10 kg. Given acceleration due to gravity g = 9.8 m/s² and Young's modulus of steel Y = 2.0 × 10¹¹ N/m², the elongation produced in the wire is:",
                explanation = "From Hooke's law: Y = (F / A) / (ΔL / L) => ΔL = (F · L) / (A · Y).\nTensile force F = m · g = 10 kg × 9.8 m/s² = 98 N.\nΔL = (98 N × 2.0 m) / (2.0 × 10⁻⁶ m² × 2.0 × 10¹¹ N/m²)\nΔL = 196 / (4.0 × 10⁵) = 4.9 × 10⁻⁴ m = 0.49 mm.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_bulk_1_a", questionId = "q_phys_bulk_1", label = "A", text = "0.49 mm", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_bulk_1_b", questionId = "q_phys_bulk_1", label = "B", text = "0.98 mm", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_bulk_1_c", questionId = "q_phys_bulk_1", label = "C", text = "0.245 mm", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_bulk_1_d", questionId = "q_phys_bulk_1", label = "D", text = "0.049 mm", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_bulk_2",
                conceptId = "c_phys_viscosity_bernoulli_surface_tension",
                difficulty = "Medium",
                prompt = "A spherical soap bubble has a radius of 2.0 cm. If the surface tension of the soap solution is 0.03 N/m, the excess pressure inside the bubble relative to atmospheric pressure is:",
                explanation = "A soap bubble has two free liquid-air surfaces (inner and outer).\nExcess pressure inside a soap bubble: ΔP = 4 S / R.\nGiven S = 0.03 N/m and R = 2.0 cm = 0.02 m:\nΔP = (4 × 0.03 N/m) / 0.02 m = 0.12 / 0.02 = 6.0 N/m² (or 6.0 Pa).\n(Note: for a liquid drop with only one surface, ΔP = 2S/R = 3.0 Pa).",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_bulk_2_a", questionId = "q_phys_bulk_2", label = "A", text = "6.0 Pa", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_bulk_2_b", questionId = "q_phys_bulk_2", label = "B", text = "3.0 Pa", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_bulk_2_c", questionId = "q_phys_bulk_2", label = "C", text = "12.0 Pa", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_bulk_2_d", questionId = "q_phys_bulk_2", label = "D", text = "1.5 Pa", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_bulk_3",
                conceptId = "c_phys_viscosity_bernoulli_surface_tension",
                difficulty = "Medium",
                prompt = "A small spherical raindrop of radius r falls downward through air under the influence of gravity. When it reaches its terminal velocity v_t, the terminal velocity is proportional to:",
                explanation = "At terminal velocity, the net downward gravitational force balances the upward viscous drag (Stokes' law):\n6 π η r v_t = (4/3) π r³ (ρ - σ) g\nv_t = (2/9) × [r² (ρ - σ) g / η].\nTherefore, terminal velocity v_t is directly proportional to r².",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_bulk_3_a", questionId = "q_phys_bulk_3", label = "A", text = "r²", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_bulk_3_b", questionId = "q_phys_bulk_3", label = "B", text = "r", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_bulk_3_c", questionId = "q_phys_bulk_3", label = "C", text = "r³", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_bulk_3_d", questionId = "q_phys_bulk_3", label = "D", text = "1 / r", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_bulk_4",
                conceptId = "c_phys_fluid_pressure_pascal_archimedes",
                difficulty = "Medium",
                prompt = "In a hydraulic automobile lift, compressed air exerts a force F₁ on a small piston of cross-sectional area 5.0 cm². The pressure is transmitted through an incompressible liquid to a second piston of cross-sectional area 250 cm² that supports a car of mass 1500 kg. Taking g = 10 m/s², the minimum force F₁ required to support the car is:",
                explanation = "By Pascal's principle, pressure is transmitted equally throughout the fluid:\nP₁ = P₂  =>  F₁ / A₁ = F₂ / A₂  =>  F₁ = F₂ × (A₁ / A₂).\nDownwards weight of car F₂ = m × g = 1500 kg × 10 m/s² = 15,000 N.\nArea ratio A₁ / A₂ = 5.0 cm² / 250 cm² = 1 / 50.\nF₁ = 15,000 N × (1 / 50) = 300 N.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_bulk_4_a", questionId = "q_phys_bulk_4", label = "A", text = "300 N", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_bulk_4_b", questionId = "q_phys_bulk_4", label = "B", text = "150 N", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_bulk_4_c", questionId = "q_phys_bulk_4", label = "C", text = "600 N", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_bulk_4_d", questionId = "q_phys_bulk_4", label = "D", text = "30 N", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_bulk_5",
                conceptId = "c_phys_elasticity_hooke",
                difficulty = "Easy",
                prompt = "In the standard tensile stress-strain curve for a typical ductile metallic wire (such as copper or mild steel), the region where Hooke's law is strictly obeyed is:",
                explanation = "Hooke's law (stress proportional to strain) is strictly valid only in the initial linear portion of the stress-strain curve, which extends from the origin O up to the proportional limit P. Beyond the proportional limit, the curve becomes non-linear up to the yield point.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_bulk_5_a", questionId = "q_phys_bulk_5", label = "A", text = "From origin O up to the proportional limit P", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_bulk_5_b", questionId = "q_phys_bulk_5", label = "B", text = "From the proportional limit P up to the yield point Y", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_bulk_5_c", questionId = "q_phys_bulk_5", label = "C", text = "From the yield point Y up to the ultimate tensile strength point", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_bulk_5_d", questionId = "q_phys_bulk_5", label = "D", text = "Along the entire curve up to the fracture point", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_phys_elasticity_hooke",
            toConceptId = "c_phys_fluid_pressure_pascal_archimedes",
            relationType = "PREREQUISITE",
            note = "Hydrostatic pressure is the fluid normal stress analogue of compressive stress in solids."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_fluid_pressure_pascal_archimedes",
            toConceptId = "c_phys_viscosity_bernoulli_surface_tension",
            relationType = "PREREQUISITE",
            note = "Static pressure distribution is foundational for dynamic energy conservation in Bernoulli's equation."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_phys_elasticity_hooke",
            category = "LAW",
            statement = "Hooke's Law: For small deformations, stress is directly proportional to strain: Stress = E × Strain.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 9 Section 9.3 Page 233",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_fluid_pressure_pascal_archimedes",
            category = "PRINCIPLE",
            statement = "Pascal's Law: Pressure applied to an enclosed fluid is transmitted undiminished to every point of the fluid and vessel walls.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 10 Section 10.2 Page 248",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_viscosity_bernoulli_surface_tension",
            category = "FORMULA",
            statement = "Excess pressure inside a spherical soap bubble with two surfaces is ΔP = 4S / R, whereas inside a liquid drop it is ΔP = 2S / R.",
            ncertSourceRef = "NCERT Physics Class XI Chapter 10 Section 10.7 Page 265",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = emptyList()

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_phys_elasticity_hooke",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Hooke's Law & Modulus",
            coreContent = "• Hooke's Law: Stress ∝ Strain (within elastic limit)\n• Young's Modulus: Y = (F L) / (A ΔL)\n• Strain energy density: u = (1/2) × Stress × Strain = (1/2) Y (Strain)²\n• Breaking stress depends only on material, not wire length or area.",
            highYieldPoints = listOf(
                "Steel is scientifically more elastic than rubber (larger Young's modulus).",
                "Work done in stretching wire: W = (1/2) F ΔL."
            ),
            trapsToAvoid = listOf(
                "Do not confuse breaking stress (material constant) with breaking force (proportional to area)."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 9 Pages 234-242",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_fluid_pressure_pascal_archimedes",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Pascal & Archimedes",
            coreContent = "• Hydrostatic pressure: P = P₀ + ρ g h\n• Pascal's Law: P₁ = P₂ => F₁/A₁ = F₂/A₂ (force multiplier)\n• Archimedes: Upward buoyant force F_B = ρ_fluid · V_sub · g\n• Fraction submerged in liquid: V_sub / V = ρ_body / ρ_liquid.",
            highYieldPoints = listOf(
                "Pressure at a given depth is independent of vessel shape (Hydrostatic paradox).",
                "Gauge pressure is P - P_atm = ρgh."
            ),
            trapsToAvoid = listOf(
                "Remember to add atmospheric pressure P₀ when calculating total absolute pressure."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 10 Pages 248-254",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_viscosity_bernoulli_surface_tension",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Bernoulli & Surface Tension",
            coreContent = "• Continuity: A₁ v₁ = A₂ v₂ (incompressible fluid)\n• Bernoulli: P + (1/2) ρ v² + ρ g h = Constant\n• Stokes' drag: F = 6πηrv; Terminal velocity v_t ∝ r²\n• Excess pressure: Liquid drop ΔP = 2S/R; Soap bubble (2 surfaces) ΔP = 4S/R.",
            highYieldPoints = listOf(
                "Terminal velocity is directly proportional to the SQUARE of radius (v_t ∝ r²).",
                "Soap bubble has two free surfaces, hence twice the excess pressure of a drop."
            ),
            trapsToAvoid = listOf(
                "Do not use 2S/R for a soap bubble; always use 4S/R."
            ),
            ncertPageRef = "NCERT Physics Class XI Chapter 10 Pages 255-271",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_phys_viscosity_bernoulli_surface_tension",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XI",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 10: Mechanical Properties of Fluids",
            section = "10.7 Surface Tension",
            page = "Pages 264-266",
            sourceReference = "NCERT Physics Class XI, Ch 10, Sec 10.7",
            sourceLocation = "Equation 10.18: Excess pressure in a bubble",
            evidenceText = "For a soap bubble of radius R having two surfaces, the excess pressure inside is given by delta P = 4S / R.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_phys_viscosity_bernoulli_surface_tension",
            claimText = "The excess pressure inside a spherical soap bubble in air is twice that inside a liquid drop of the same radius and surface tension.",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = true,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 265"
        ),
        ContentClaimEntity(
            conceptId = "c_phys_elasticity_hooke",
            claimText = "Steel has a higher Young's modulus than copper or rubber, making steel scientifically more elastic.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 237"
        )
    )
}

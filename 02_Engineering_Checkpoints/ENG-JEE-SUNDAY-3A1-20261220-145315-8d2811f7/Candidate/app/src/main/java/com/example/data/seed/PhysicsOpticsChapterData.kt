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
 * NEET PHYSICS CHAPTER 18: OPTICS (RAY & WAVE OPTICS)
 * Class XII — NCERT Unit XVI (Ray Optics & Optical Instruments + Wave Optics)
 * Core NEET Relevance: Highest-Yield Class XII Physics Area (4-5 Questions annually)
 * ============================================================================
 */
object PhysicsOpticsChapterData {

    const val CHAPTER_ID = "chap_phys_optics"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_phys_geometric_wave_optics",
            chapterId = CHAPTER_ID,
            name = "Refraction, Total Internal Reflection & Spherical Mirrors",
            slug = "refraction-tir-spherical-mirrors",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_em_spectrum"),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_phys_lenses_optical_instruments",
            chapterId = CHAPTER_ID,
            name = "Thin Lenses, Lens Maker's Formula & Optical Instruments",
            slug = "thin-lenses-lens-maker-optical-instruments",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_geometric_wave_optics"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_phys_wave_optics_huygens_ydse",
            chapterId = CHAPTER_ID,
            name = "Wavefronts, Huygens' Principle & Young's Double Slit Interference",
            slug = "wavefronts-huygens-ydse-interference",
            difficulty = "Hard",
            prerequisites = listOf("c_phys_geometric_wave_optics"),
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_phys_diffraction_polarization",
            chapterId = CHAPTER_ID,
            name = "Single Slit Diffraction, Resolving Power & Light Polarization",
            slug = "diffraction-resolving-power-polarization",
            difficulty = "Medium",
            prerequisites = listOf("c_phys_wave_optics_huygens_ydse"),
            orderIndex = 4
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_phys_geometric_wave_optics",
            conceptId = "c_phys_geometric_wave_optics",
            version = 1,
            explanationSimple = "Light travels in straight lines in homogeneous media. At optical boundaries, it reflects and refracts obeying Snell's Law. When light attempts to pass from a denser to a rarer medium at an angle exceeding the critical angle, total internal reflection occurs.",
            explanationStandard = """1. Reflection at Spherical Mirrors:
• Mirror Equation:
  1 / v + 1 / u = 1 / f.
  - Concave mirror: f < 0.
  - Convex mirror: f > 0 (always forms virtual, erect, diminished image).
• Linear Magnification:
  m = h_i / h_o = - v / u = f / (f - u).
• Sign Convention (Cartesian):
  - Incident light travels from left to right (+x direction).
  - All distances measured from mirror pole P.
  - Distances in direction of incident ray are positive, opposite are negative.

2. Refraction & Snell's Law:
• Snell's Law:
  μ₁ sin i = μ₂ sin r  =>  sin i / sin r = μ₂ / μ₁ = μ₂₁.
  - Refractive index μ = c / v = λ_vac / λ_med.
  - When light enters a medium, frequency f remains CONSTANT; speed v and wavelength λ change!
• Lateral Shift through glass slab: Δx = t sin(i - r) / cos r.
• Normal Shift / Apparent Depth:
  d_apparent = d_real / μ  =>  Normal shift Δy = d_real (1 - 1/μ).

3. Total Internal Reflection (TIR):
• Conditions for TIR:
  1. Light must travel from an optically DENSER medium to an optically RARER medium.
  2. Angle of incidence must exceed the critical angle: i > θ_c.
• Critical Angle Equation:
  sin θ_c = μ_rarer / μ_denser = 1 / μ (when rarer medium is air).
• Practical Applications:
  - Optical fibers (core μ₁ > cladding μ₂; transmits signals by multiple TIR without loss).
  - Sparkling of diamond (very small critical angle θ_c ≈ 24.4° due to high μ ≈ 2.42).
  - Mirage phenomenon in deserts (temperature-dependent refractive index gradient).
  - Totally reflecting prisms (45°-90°-45° prisms for turning rays by 90° or 180°).""",
            explanationAdvanced = """Refraction through a Triangular Prism:
• Angle of deviation: δ = i + e - A, where A is angle of prism.
• Minimum Deviation (δ_m):
  - At minimum deviation: i = e, r₁ = r₂ = A / 2.
  - Prism Formula:
    μ = sin [ (A + δ_m) / 2 ] / sin (A / 2).
  - For thin prism (small A): δ = (μ - 1) A.""",
            analogy = "Total internal reflection is like skipping a flat stone across water: if you throw it steep into the water it penetrates, but at a very shallow grazing angle it bounces completely off the surface back into the air.",
            examples = listOf(
                "Critical angle for glass (μ = 1.5): sin θ_c = 1/1.5 = 2/3 => θ_c = 41.8°.",
                "Real depth 12 cm in water (μ = 4/3): Apparent depth = 12 / (4/3) = 9 cm (shifted up by 3 cm)."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 9 Sections 9.1-9.5 Pages 309-325",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_lenses_optical_instruments",
            conceptId = "c_phys_lenses_optical_instruments",
            version = 1,
            explanationSimple = "Thin lenses form images by double refraction. The Lens Maker's Formula relates focal length to radii of curvature and refractive index. Microscopes and telescopes use combinations of objective and eyepiece lenses to achieve high magnification.",
            explanationStandard = """1. Lens Maker's Formula & Thin Lens Equation:
• Lens Maker's Formula:
  1 / f = (μ_lens / μ_med - 1) [ 1 / R₁ - 1 / R₂ ].
  - For lens in air (μ_med = 1): 1 / f = (μ - 1) [ 1 / R₁ - 1 / R₂ ].
  - Equi-convex lens (R₁ = +R, R₂ = -R): 1 / f = (μ - 1) (2 / R).
    * If μ = 1.5: 1 / f = 0.5 (2/R) = 1/R => f = R!
• Immersing Lens in Liquid:
  f_liq / f_air = [ (μ_g - 1) ] / [ (μ_g / μ_liq - 1) ].
  - For glass lens (μ_g = 1.5) in water (μ_w = 4/3): f_water = 4 × f_air.
  - If μ_liq > μ_g: The focal length changes sign (convex lens behaves as concave!).
• Thin Lens Equation:
  1 / v - 1 / u = 1 / f.
• Power of Lens: P = 1 / f (in meters). SI Unit: Dioptre (D) = m⁻¹.
• Combination of Thin Lenses in Contact:
  1 / f_eq = 1 / f₁ + 1 / f₂  =>  P_eq = P₁ + P₂.

2. Compound Microscope:
• Objective (f_o, small aperture) and Eyepiece (f_e, larger aperture, f_o < f_e).
• Magnifying Power (m):
  - Final image at near point D (25 cm):
    m = (v_o / |u_o|) [ 1 + D / f_e ] ≈ (L / f_o) [ 1 + D / f_e ].
  - Final image at infinity (normal adjustment):
    m = (v_o / |u_o|) (D / f_e) ≈ (L / f_o) (D / f_e).
  - Tube length: L = v_o + u_e.

3. Astronomical Telescope (Refracting Type):
• Objective (f_o large, large aperture to collect light) and Eyepiece (f_e small, f_o >> f_e).
• Magnifying Power in Normal Adjustment (image at infinity):
  m = f_o / f_e.
  - Tube length: L = f_o + f_e.
• Image at Least Distance of Distinct Vision (D):
  m = (f_o / f_e) [ 1 + f_e / D ],  Tube length: L = f_o + u_e.""",
            explanationAdvanced = """Reflecting Telescope (Cassegrain Telescope):
• Advantages over refracting telescopes:
  1. No chromatic aberration (reflection is independent of wavelength).
  2. Spherical aberration minimized by parabolic primary mirror.
  3. Mechanical stability: Heavy parabolic mirror supported across its entire back surface.""",
            analogy = "An optical telescope is like an eye expander: the giant objective collects bucket-loads of starlight and focuses it to a tiny pin-point, which the eyepiece then magnifies like a jeweler's loupe for your pupil.",
            examples = listOf(
                "Glass lens (f = 20 cm in air) immersed in water: f_w = 4 × 20 = 80 cm.",
                "Telescope f_o = 100 cm, f_e = 5 cm: m = 100/5 = 20, tube length = 105 cm."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 9 Sections 9.6-9.9 Pages 326-348",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_wave_optics_huygens_ydse",
            conceptId = "c_phys_wave_optics_huygens_ydse",
            version = 1,
            explanationSimple = "Wave optics treats light as an electromagnetic wave. Huygens' principle constructs advancing wavefronts from secondary wavelets. Young's Double Slit Experiment conclusively demonstrated wave interference, producing alternating bright and dark fringes.",
            explanationStandard = """1. Wavefronts and Huygens' Principle:
• Wavefront: Locus of all points in a medium oscillating in the same phase.
  - Point source: Spherical wavefront.
  - Linear source: Cylindrical wavefront.
  - Source at infinity: Plane wavefront.
• Huygens' Principle:
  1. Every point on a wavefront acts as a secondary source emitting spherical secondary wavelets that travel in all directions at the speed of the wave.
  2. Forward envelope (tangent surface) to these secondary wavelets at a later time gives the new position of the wavefront.

2. Coherent Sources & Interference of Light:
• Coherent Sources: Two sources emitting light waves of identical wavelength and frequency with a CONSTANT or ZERO phase difference.
• Resultant Intensity of Superposed Waves (I₁, I₂, phase difference φ):
  I = I₁ + I₂ + 2 √(I₁ I₂) cos φ.
  - If I₁ = I₂ = I₀:
    I = 4 I₀ cos²(φ / 2).
  - Maximum Intensity (Constructive, φ = 2nπ, path diff Δx = nλ):
    I_max = (√I₁ + √I₂)² = 4 I₀.
  - Minimum Intensity (Destructive, φ = (2n+1)π, path diff Δx = (n + 1/2)λ):
    I_min = (√I₁ - √I₂)² = 0.

3. Young's Double Slit Experiment (YDSE):
• Slits separated by distance d, screen at distance D (D >> d):
• Path Difference: Δx = (y d) / D.
• Bright Fringe (Maxima): y_n = n (λ D / d), where n = 0, ±1, ±2...
• Dark Fringe (Minima): y_n' = (n - 1/2) (λ D / d), where n = 1, 2, 3...
• Fringe Width (β):
  Distance between two consecutive bright or dark fringes:
  β = (λ D) / d.
  - Fringe width β is uniform across the interference pattern.
  - If apparatus is immersed in liquid of refractive index μ:
    λ' = λ / μ  =>  β' = β / μ (fringes become narrower).
• Introduction of Thin Transparent Sheet (thickness t, refractive index μ) in one path:
  - Optical path increases by (μ - 1) t.
  - Central bright fringe shifts by distance: Δy = [ (μ - 1) t D ] / d. Fringe width β remains unchanged!""",
            explanationAdvanced = """Conservation of Energy in Interference:
• Interference does NOT create or destroy energy; it merely redistributes light energy from regions of destructive interference (dark fringes) to constructive interference (bright fringes). Average intensity across screen = 2 I₀.""",
            analogy = "Interference fringes are like ripples from two pebbles dropped simultaneously in a calm pond: where wave crests collide the water heaves high, and where a crest meets a trough the water stays flat.",
            examples = listOf(
                "YDSE (λ = 600 nm, D = 1 m, d = 1 mm): β = 600×10⁻⁹ × 1 / 10⁻³ = 0.6 mm.",
                "Immersed in water (μ = 4/3): β_water = 0.6 / (4/3) = 0.45 mm."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 10 Sections 10.1-10.4 Pages 353-366",
            sourceTier = 1,
            status = "published",
            aiProvider = "NCERT Curriculum Engine",
            approvedBy = "Lead Physics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 7200000L
        ),
        ConceptContentEntity(
            id = "cc_phys_diffraction_polarization",
            conceptId = "c_phys_diffraction_polarization",
            version = 1,
            explanationSimple = "Diffraction is the bending of light around obstacles and sharp edges. A single slit produces a broad central maximum flanked by secondary maxima. Polarization confirms that light is a transverse wave by restricting vibrations to a single plane.",
            explanationStandard = """1. Single Slit Fraunhofer Diffraction:
• Slit of width a illuminated by parallel monochromatic beam of wavelength λ:
• Condition for Minima:
  a sin θ = n λ  =>  θ_n ≈ n λ / a  (n = ±1, ±2, ±3...).
• Condition for Secondary Maxima:
  a sin θ = (n + 1/2) λ  =>  θ_n' ≈ (n + 1/2) λ / a  (n = 1, 2, 3...).
• Central Maximum:
  - Extends between first minima on either side (θ = - λ/a to + λ/a).
  - Angular Width of Central Maximum:
    2θ₀ = 2 λ / a.
  - Linear Width on screen at distance D:
    β₀ = 2θ₀ D = (2 λ D) / a = 2 β_secondary.
  - The central maximum is TWICE as wide as secondary fringes and contains over 85% of total light energy.

2. Comparison: Interference vs Diffraction:
• Interference: Superposition of waves originating from two distinct coherent wavefronts (slits). Fringes are of equal width and equal brightness.
• Diffraction: Superposition of continuous wavelets originating from different parts of the SAME wavefront. Central band is twice as wide and intensity rapidly decays for higher orders.

3. Polarization of Light Waves:
• Conclusive proof that light is a TRANSVERSE wave (longitudinal waves like sound CANNOT be polarized!).
• Unpolarized Light: Electric field vector vibrates randomly in all planes perpendicular to propagation.
• Malus's Law:
  When completely plane-polarized light of intensity I₀ passes through an analyzer whose transmission axis is inclined at angle θ to the polarizer:
  I = I₀ cos² θ.
  - If unpolarized light passes through ideal polarizer: I = (1/2) I_unpolarized.
• Brewster's Law:
  When light is incident at Brewster's angle i_p, reflected light is completely plane-polarized perpendicular to plane of incidence:
  μ = tan i_p.
  - Reflected and refracted rays are MUTUALLY PERPENDICULAR: i_p + r = 90°.""",
            explanationAdvanced = """Fresnel Distance (Validity of Ray Optics):
• Ray optics is a valid approximation over distances Z_F where diffraction spreading is smaller than slit width a:
  Z_F = a² / λ.
• For macroscopic apertures (a ~ few cm), Z_F is hundreds of meters, making ray optics fully accurate.""",
            analogy = "Polarizing light is like sliding a fluttering sheet of paper through a narrow picket fence slot: only vibrations parallel to the slit pass through; all perpendicular vibrations are blocked.",
            examples = listOf(
                "Central max width: a = 0.1 mm, λ = 500 nm, D = 1 m => β₀ = 2 × 500×10⁻⁹ × 1 / 10⁻⁴ = 10 mm = 1 cm.",
                "Brewster's angle for glass (μ = √3 ≈ 1.732): tan i_p = √3 => i_p = 60°."
            ),
            sourceNotes = "NCERT Physics Class XII Chapter 10 Sections 10.5-10.7 Pages 367-380",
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
                id = "q_phys_opt_1",
                conceptId = "c_phys_geometric_wave_optics",
                difficulty = "Easy",
                prompt = "An optical light ray is traveling inside a dense glass medium of refractive index μ₁ = 1.50 toward an interface with air (refractive index μ₂ = 1.00). What is the critical angle θ_c for total internal reflection to occur at this interface?",
                explanation = "The critical angle θ_c for light traveling from a denser medium (μ₁) to a rarer medium (μ₂) is given by:\nsin θ_c = μ₂ / μ₁.\nHere, μ₁ = 1.50 = 3/2 and μ₂ = 1.00.\nsin θ_c = 1.00 / 1.50 = 2 / 3 ≈ 0.667.\nTherefore, θ_c = sin⁻¹(2/3) ≈ 41.8° (approx 42°).",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_opt_1_a", questionId = "q_phys_opt_1", label = "A", text = "sin⁻¹(2/3) ≈ 41.8°", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_opt_1_b", questionId = "q_phys_opt_1", label = "B", text = "sin⁻¹(3/2)", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_opt_1_c", questionId = "q_phys_opt_1", label = "C", text = "30.0°", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_opt_1_d", questionId = "q_phys_opt_1", label = "D", text = "60.0°", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_opt_2",
                conceptId = "c_phys_lenses_optical_instruments",
                difficulty = "Medium",
                prompt = "A biconvex lens manufactured from optical crown glass (refractive index μ_g = 1.50) has a focal length of 20.0 cm in air. If the lens is completely immersed in water having a refractive index μ_w = 4/3, what will be its new focal length in water?",
                explanation = "By Lens Maker's Formula:\nIn air: 1 / f_air = (μ_g - 1) [1/R₁ - 1/R₂] = (1.5 - 1) K = 0.5 K = 1 / 20 => K = 1 / 10.\nIn water: 1 / f_water = (μ_g / μ_w - 1) K = [ (3/2) / (4/3) - 1 ] K = [ 9/8 - 1 ] K = (1/8) K.\nSubstituting K = 1/10:\n1 / f_water = (1/8) × (1/10) = 1 / 80.\nf_water = 80.0 cm = 4 × f_air.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_opt_2_a", questionId = "q_phys_opt_2", label = "A", text = "80.0 cm", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_opt_2_b", questionId = "q_phys_opt_2", label = "B", text = "40.0 cm", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_opt_2_c", questionId = "q_phys_opt_2", label = "C", text = "20.0 cm", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_opt_2_d", questionId = "q_phys_opt_2", label = "D", text = "10.0 cm", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_opt_3",
                conceptId = "c_phys_wave_optics_huygens_ydse",
                difficulty = "Easy",
                prompt = "In Young's double slit interference experiment, monochromatic light of wavelength λ = 600 nm illuminates two slits separated by distance d = 1.0 mm. Fringes are recorded on a viewing screen placed at distance D = 1.0 m. The fringe width β is:",
                explanation = "Fringe width in Young's Double Slit Experiment is given by:\nβ = (λ D) / d.\nGiven: λ = 600 nm = 600 × 10⁻⁹ m, D = 1.0 m, d = 1.0 mm = 1.0 × 10⁻³ m.\nβ = (600 × 10⁻⁹ m × 1.0 m) / (1.0 × 10⁻³ m) = 6.0 × 10⁻⁴ m = 0.60 mm.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_opt_3_a", questionId = "q_phys_opt_3", label = "A", text = "0.60 mm", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_opt_3_b", questionId = "q_phys_opt_3", label = "B", text = "1.20 mm", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_opt_3_c", questionId = "q_phys_opt_3", label = "C", text = "0.30 mm", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_opt_3_d", questionId = "q_phys_opt_3", label = "D", text = "0.06 mm", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_opt_4",
                conceptId = "c_phys_lenses_optical_instruments",
                difficulty = "Easy",
                prompt = "An astronomical refracting telescope has an objective lens of focal length f_o = 100 cm and an eyepiece of focal length f_e = 5.0 cm. When adjusted for normal vision (final image formed at infinity), what are its angular magnifying power m and the separation distance L between the lenses?",
                explanation = "In normal adjustment of an astronomical telescope:\nMagnifying power: m = f_o / f_e = 100 cm / 5.0 cm = 20.\nTube length (distance between lenses): L = f_o + f_e = 100 cm + 5.0 cm = 105 cm.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_opt_4_a", questionId = "q_phys_opt_4", label = "A", text = "m = 20, L = 105 cm", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_opt_4_b", questionId = "q_phys_opt_4", label = "B", text = "m = 25, L = 105 cm", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_opt_4_c", questionId = "q_phys_opt_4", label = "C", text = "m = 20, L = 95 cm", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_opt_4_d", questionId = "q_phys_opt_4", label = "D", text = "m = 500, L = 105 cm", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_phys_opt_5",
                conceptId = "c_phys_diffraction_polarization",
                difficulty = "Medium",
                prompt = "A narrow single slit of width a = 0.20 mm is illuminated perpendicularly by parallel monochromatic light of wavelength λ = 500 nm. What is the total angular width of the central diffraction maximum?",
                explanation = "In single-slit Fraunhofer diffraction, the first minimum on either side of the central maximum occurs at an angle:\nsin θ ≈ θ = λ / a.\nThe central maximum spans between the first minima on both sides (from -θ to +θ).\nTherefore, the total angular width of the central maximum is:\n2θ = 2 λ / a\n2θ = (2 × 500 × 10⁻⁹ m) / (0.20 × 10⁻³ m) = (1.0 × 10⁻⁶ m) / (2.0 × 10⁻⁴ m) = 5.0 × 10⁻³ radians.",
                status = "published",
                aiProvider = "NCERT Physics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_phys_opt_5_a", questionId = "q_phys_opt_5", label = "A", text = "5.0 × 10⁻³ rad", isCorrect = true),
                QuestionOptionEntity(id = "opt_phys_opt_5_b", questionId = "q_phys_opt_5", label = "B", text = "2.5 × 10⁻³ rad", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_opt_5_c", questionId = "q_phys_opt_5", label = "C", text = "1.0 × 10⁻² rad", isCorrect = false),
                QuestionOptionEntity(id = "opt_phys_opt_5_d", questionId = "q_phys_opt_5", label = "D", text = "5.0 × 10⁻² rad", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_phys_geometric_wave_optics",
            toConceptId = "c_phys_lenses_optical_instruments",
            relationType = "PREREQUISITE",
            note = "Refraction at curved interfaces leads directly to Lens Maker's formula."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_geometric_wave_optics",
            toConceptId = "c_phys_wave_optics_huygens_ydse",
            relationType = "PREREQUISITE",
            note = "Wavefront construction provides foundation for physical interference."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_phys_wave_optics_huygens_ydse",
            toConceptId = "c_phys_diffraction_polarization",
            relationType = "PREREQUISITE",
            note = "Interference principles explain single-slit diffraction and wave nature."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_phys_lenses_optical_instruments",
            category = "FORMULA",
            statement = "Lens Maker's Formula: 1/f = (μ_lens/μ_med - 1) [1/R₁ - 1/R₂]. Immersing a glass lens (μ=1.5) in water (μ=4/3) quadruples its focal length.",
            ncertSourceRef = "NCERT Physics Class XII Chapter 9 Section 9.6 Page 326",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_phys_wave_optics_huygens_ydse",
            category = "FORMULA",
            statement = "Fringe width in Young's Double Slit Experiment is β = λ D / d.",
            ncertSourceRef = "NCERT Physics Class XII Chapter 10 Section 10.4 Page 364",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = emptyList()

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_phys_geometric_wave_optics",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Refraction & Total Internal Reflection",
            coreContent = "• Snell's Law: μ₁ sin i = μ₂ sin r; frequency f invariant\n• Apparent depth: d_app = d_real / μ; Normal shift = d (1 - 1/μ)\n• Critical angle: sin θ_c = μ_rarer / μ_denser = 1/μ (glass to air θ_c ≈ 42°)\n• TIR conditions: Denser to rarer medium AND i > θ_c\n• Prism minimum deviation: μ = sin[(A + δ_m)/2] / sin(A/2).",
            highYieldPoints = listOf(
                "When light refracts, frequency remains strictly invariant while speed and wavelength change.",
                "TIR requires light to travel from denser to rarer medium with i > θ_c."
            ),
            trapsToAvoid = listOf(
                "Do not apply TIR if light travels from rarer to denser medium—TIR is physically impossible in that direction!"
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 9 Pages 310-325",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_lenses_optical_instruments",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Lenses & Instruments",
            coreContent = "• Lens maker: 1/f = (μ - 1) (1/R₁ - 1/R₂); in water f_w = 4 f_air (for μ_g = 1.5, μ_w = 4/3)\n• Lens equation: 1/v - 1/u = 1/f; Power P = 1/f (in meters, Dioptres)\n• Combination: P_eq = P₁ + P₂; 1/f_eq = 1/f₁ + 1/f₂\n• Microscope: m ≈ (L/f_o) (D/f_e)\n• Telescope: m = f_o / f_e; Tube length L = f_o + f_e (normal adjustment).",
            highYieldPoints = listOf(
                "Submerging a glass lens in water increases its focal length fourfold (f_w = 4 f_a).",
                "Telescope magnification is m = f_o / f_e with tube length L = f_o + f_e."
            ),
            trapsToAvoid = listOf(
                "In lens equation, note the minus sign: 1/v - 1/u = 1/f (unlike mirror equation 1/v + 1/u = 1/f)."
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 9 Pages 326-348",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_wave_optics_huygens_ydse",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Wavefronts & YDSE",
            coreContent = "• Interference intensity: I = 4 I₀ cos²(φ/2); I_max = 4 I₀, I_min = 0\n• Path difference: Maxima Δx = nλ; Minima Δx = (n + 1/2)λ\n• Fringe width: β = λ D / d (uniform width for all fringes)\n• In medium: β' = β / μ (fringes compress)\n• Inserting mica sheet: Shifts central fringe by Δy = (μ - 1) t D / d.",
            highYieldPoints = listOf(
                "Fringe width β = λ D / d is identical for bright and dark fringes.",
                "Energy is conserved in interference; energy is merely redistributed from minima to maxima."
            ),
            trapsToAvoid = listOf(
                "Immersing YDSE apparatus in water decreases fringe width (β ∝ λ, λ decreases)."
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 10 Pages 353-366",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_phys_diffraction_polarization",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Diffraction & Polarization",
            coreContent = "• Single slit minima: a sin θ = n λ (n = 1, 2, ...)\n• Central max angular width: 2θ = 2 λ / a; Linear width = 2 λ D / a (twice secondary width)\n• Polarization proves TRANSVERSE nature of light\n• Malus's Law: I = I₀ cos² θ\n• Brewster's Law: μ = tan i_p; at Brewster angle reflected and refracted rays are perpendicular (i_p + r = 90°).",
            highYieldPoints = listOf(
                "Central diffraction maximum is twice as wide as secondary maxima.",
                "Polarization is unique to transverse waves; sound waves cannot be polarized."
            ),
            trapsToAvoid = listOf(
                "In diffraction, minima condition is a sin θ = n λ (do not confuse with interference maxima!)."
            ),
            ncertPageRef = "NCERT Physics Class XII Chapter 10 Pages 367-380",
            readTimeSeconds = 30
        )
    )

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            conceptId = "c_phys_geometric_wave_optics",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 9: Ray Optics and Optical Instruments",
            section = "9.4 Total Internal Reflection",
            page = "Pages 319-323",
            sourceReference = "NCERT Physics Class XII, Ch 9, Sec 9.4",
            sourceLocation = "Equation 9.6: Critical angle",
            evidenceText = "The critical angle is given by sin i_c = 1/n₂₁ where light travels from denser to rarer medium.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        ),
        SourceEvidenceEntity(
            conceptId = "c_phys_wave_optics_huygens_ydse",
            sourceType = "NCERT",
            sourceTitle = "NCERT Physics Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 10: Wave Optics",
            section = "10.4 Interference of Light Waves",
            page = "Pages 360-366",
            sourceReference = "NCERT Physics Class XII, Ch 10, Sec 10.4",
            sourceLocation = "Equation 10.15: Fringe width",
            evidenceText = "The fringe width β is given by β = λ D / d.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Official NCERT Textbook Match",
            verifiedBy = "Lead Physics SME"
        )
    )

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            conceptId = "c_phys_lenses_optical_instruments",
            claimText = "A biconvex glass lens of refractive index 1.5 has its focal length quadrupled when submerged in water of refractive index 4/3.",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 328"
        ),
        ContentClaimEntity(
            conceptId = "c_phys_diffraction_polarization",
            claimText = "The central diffraction maximum in single-slit Fraunhofer diffraction has an angular width equal to 2λ/a, exactly twice the width of secondary maxima.",
            claimType = "THEOREM",
            priorityLevel = "P0",
            isHighRisk = false,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Page 370"
        )
    )
}

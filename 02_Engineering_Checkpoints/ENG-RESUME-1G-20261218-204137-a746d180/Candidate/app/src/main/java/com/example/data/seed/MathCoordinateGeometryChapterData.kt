package com.example.data.seed

import com.example.data.model.ConceptContentEntity
import com.example.data.model.ConceptDependencyEntity
import com.example.data.model.ConceptEntity
import com.example.data.model.NcertFactEntity
import com.example.data.model.PyqMappingEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.RevisionCardEntity

/**
 * ============================================================================
 * JEE MATHEMATICS CHAPTER 10: COORDINATE GEOMETRY (LINES, CIRCLES & CONICS)
 * Class XI & XII — Official NTA JEE Main & JEE Advanced Syllabus
 * Sub-discipline: COORDINATE_GEOMETRY
 * ============================================================================
 */
object MathCoordinateGeometryChapterData {

    const val CHAPTER_ID = "chap_math_coordinate_geometry"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_math_straight_lines_pair",
            chapterId = CHAPTER_ID,
            name = "Straight Lines: Slopes, Perpendicular Distance & Family of Lines",
            slug = "straight-lines-slopes-distance-family",
            difficulty = "Medium",
            prerequisites = emptyList(),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_math_circles_tangents",
            chapterId = CHAPTER_ID,
            name = "Circles: General Form, Tangents, Chord of Contact & Director Circle",
            slug = "circles-general-tangents-director-circle",
            difficulty = "Hard",
            prerequisites = listOf("c_math_straight_lines_pair"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_math_conic_sections_parabola_ellipse_hyperbola",
            chapterId = CHAPTER_ID,
            name = "Conic Sections: Parabola, Ellipse, Hyperbola & Tangents/Normals",
            slug = "conic-sections-parabola-ellipse-hyperbola",
            difficulty = "Hard",
            prerequisites = listOf("c_math_circles_tangents"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_math_straight_lines_pair",
            conceptId = "c_math_straight_lines_pair",
            version = 1,
            explanationSimple = "A straight line represents a first-degree linear relation ax + by + c = 0. Its slope is m = -a/b = tan θ. Two lines are parallel if m1 = m2, and perpendicular if m1 · m2 = -1. The perpendicular distance from a point (x1, y1) to the line is d = |a x1 + b y1 + c| / √(a² + b²). The distance between parallel lines ax + by + c1 = 0 and ax + by + c2 = 0 is |c1 - c2| / √(a² + b²).",
            explanationStandard = """1. Forms of Straight Line:
• Slope-Intercept: y = m x + c.
• Point-Slope: y - y1 = m (x - x1).
• Two-Point: y - y1 = ((y2 - y1)/(x2 - x1)) (x - x1).
• Intercept Form: x/a + y/b = 1. (Area of triangle with axes = (1/2)|ab|).
• Normal (Pedal) Form: x cos α + y sin α = p (p ≥ 0, α ∈ [0, 2π)).
• Parametric (Distance) Form: (x - x1)/cos θ = (y - y1)/sin θ = r.

2. Distances and Angles:
• Distance from (x1, y1) to ax + by + c = 0: d = |a x1 + b y1 + c| / √(a² + b²).
• Distance between parallel lines: d = |c1 - c2| / √(a² + b²).
• Angle between lines: tan θ = |(m1 - m2) / (1 + m1 m2)|.
• Family of Lines through intersection of L1 and L2: L1 + λ L2 = 0.

3. Position of Points Relative to a Line:
• Points (x1, y1) and (x2, y2) lie on the same side of ax + by + c = 0 if (ax1 + by1 + c) and (ax2 + by2 + c) have the SAME sign; opposite sides if opposite signs.""",
            explanationAdvanced = """Homogeneous Second Degree Equation (Pair of Straight Lines through Origin):
a x² + 2h xy + b y² = 0.
• Angle between lines: tan θ = 2 √(h² - ab) / |a + b|.
• Perpendicular lines: a + b = 0 (coefficient of x² + coefficient of y² = 0).
• Coincident lines: h² - ab = 0.
• Angle bisectors: (x² - y²) / (a - b) = xy / h.""",
            analogy = "The distance formula d = |ax1 + by1 + c|/√(a²+b²) is like dropping a plumb line: it finds the shortest straight orthogonal drop from your position directly onto the line.",
            examples = listOf(
                "Distance between parallel lines: Find distance between 3x + 4y - 9 = 0 and 6x + 8y + 15 = 0: Rewrite second line as 3x + 4y + 7.5 = 0. d = | -9 - 7.5 | / √(3² + 4²) = 16.5 / 5 = 3.3.",
                "Perpendicular pair: The lines 2x² + 5xy - 2y² = 0 have a = 2, b = -2. Since a + b = 2 + (-2) = 0, the lines are mutually perpendicular."
            ),
            keyPoints = listOf(
                "d = |ax1 + by1 + c| / √(a² + b²).",
                "Distance between parallel lines: |c1 - c2| / √(a² + b²).",
                "Pair of lines a x² + 2h xy + b y² = 0 are perpendicular iff a + b = 0.",
                "Family of lines: L1 + λ L2 = 0."
            ),
            commonMistakes = listOf(
                "Applying distance between parallel lines when the coefficients of x and y are not scaled to match exactly.",
                "Omitting the absolute value in distance calculations."
            ),
            misconceptions = listOf(
                "Misconception: Two lines with slopes m1 and m2 are perpendicular only if m1 = -1/m2. Reality: Also true if one line is vertical (slope undefined) and the other horizontal (slope 0)."
            ),
            visualSpec = """{"type":"perpendicular_distance","point":"(x1, y1)","line":"ax + by + c = 0","projection":"Plumb line of length d"}""",
            sourceNotes = "NCERT Mathematics Class XI Chapter 9; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        ),
        ConceptContentEntity(
            id = "cc_math_circles_tangents",
            conceptId = "c_math_circles_tangents",
            version = 1,
            explanationSimple = "A circle is the locus of a point at a constant distance R from center (h, k): (x - h)² + (y - k)² = R². In general form: x² + y² + 2gx + 2fy + c = 0, the center is (-g, -f) and radius is √(g² + f² - c). A line y = mx + c is tangent to circle x² + y² = R² iff c² = R²(1 + m²). The Director Circle is the locus of intersection of perpendicular tangents: x² + y² = 2R².",
            explanationStandard = """1. Standard and General Circle Equations:
• Standard: x² + y² = R².
• General: x² + y² + 2gx + 2fy + c = 0.
  Center = (-g, -f). Radius R = √(g² + f² - c).
  Condition for real circle: g² + f² - c > 0 (point circle if = 0, imaginary if < 0).
• Diametric Form: (x - x1)(x - x2) + (y - y1)(y - y2) = 0.

2. Line and Circle Interaction:
• Distance of center to line: p = |d|.
  p < R => Line intersects circle at two real points (Secant).
  p = R => Line touches circle at one point (Tangent).
  p > R => Line does not intersect circle.
• Condition of Tangency for y = mx + c to x² + y² = R²:
  c² = R² (1 + m²) => c = ± R √(1 + m²).

3. Equations of Tangent:
• Point Form (at point (x1, y1) on circle):
  T = 0: x x1 + y y1 + g(x + x1) + f(y + y1) + c = 0.
• Slope Form: y = m x ± R √(1 + m²).

4. Chord of Contact & Director Circle:
• Chord of Contact from external point P(x1, y1): T = 0 (x x1 + y y1 = R²).
• Director Circle (Locus of intersection of perpendicular tangents):
  Concentrical circle with radius R √2:
  x² + y² = 2 R².""",
            explanationAdvanced = """Common Tangents to Two Circles (Centers C1, C2 and radii r1, r2, with d = |C1 C2|):
• d > r1 + r2: Circles are completely external => 4 common tangents (2 direct, 2 transverse).
• d = r1 + r2: Touch externally => 3 common tangents.
• |r1 - r2| < d < r1 + r2: Intersect at two points => 2 common tangents (direct only).
• d = |r1 - r2|: Touch internally => 1 common tangent.
• d < |r1 - r2|: One circle inside the other => 0 common tangents.
Direct common tangents divide C1 C2 externally in ratio r1:r2; Transverse divide internally.""",
            analogy = "The director circle is like the boundary for a security guard: standing on the director circle, you can hold two spotlights pointing at right angles (90°) that both just graze the inner circular compound.",
            examples = listOf(
                "Director circle: Find equation of director circle of x² + y² = 18: Center is (0, 0), R² = 18. Director circle is x² + y² = 2 R² = 2(18) = 36.",
                "Common tangents count: Circles (x - 1)² + y² = 4 (C1=(1,0), r1=2) and (x - 7)² + y² = 9 (C2=(7,0), r2=3): Distance d = |7 - 1| = 6. r1 + r2 = 2 + 3 = 5. Since d = 6 > 5 (r1 + r2), the circles are completely external, so they have 4 common tangents."
            ),
            keyPoints = listOf(
                "Center (-g, -f), Radius √(g² + f² - c).",
                "Tangent condition: c² = R² (1 + m²).",
                "Tangent at (x1, y1) on circle: T = 0.",
                "Director circle: x² + y² = 2 R² (perpendicular tangents).",
                "External circles (d > r1 + r2) have 4 common tangents."
            ),
            commonMistakes = listOf(
                "Writing director circle radius as 2R instead of R √2.",
                "Applying T = 0 as a tangent equation when (x1, y1) lies outside the circle (in that case, T = 0 is the Chord of Contact)."
            ),
            misconceptions = listOf(
                "Misconception: Tangents from an external point to a circle can be perpendicular at any distance. Reality: They are perpendicular IF AND ONLY IF the point lies on the director circle."
            ),
            visualSpec = """{"type":"director_circle","inner_circle":"Radius R","director_circle":"Radius R sqrt(2)","tangents":"Meet at 90 degrees"}""",
            sourceNotes = "NCERT Mathematics Class XI Chapter 10 Section 10.1; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        ),
        ConceptContentEntity(
            id = "cc_math_conic_sections_parabola_ellipse_hyperbola",
            conceptId = "c_math_conic_sections_parabola_ellipse_hyperbola",
            version = 1,
            explanationSimple = "A conic section is the locus of a point P moving such that its distance to a fixed point (focus S) divided by its distance to a fixed line (directrix) is a constant eccentricity e: SP = e · PM. If e = 1, it is a Parabola (y² = 4ax). If 0 < e < 1, it is an Ellipse (x²/a² + y²/b² = 1). If e > 1, it is a Hyperbola (x²/a² - y²/b² = 1). If e = √2, it is a Rectangular Hyperbola.",
            explanationStandard = """1. Parabola (y² = 4ax):
• Focus: (a, 0); Directrix: x = -a; Vertex: (0, 0); Axis: y = 0.
• Latus Rectum: Length = 4a; Endpoints = (a, ±2a).
• Parametric Form: x = a t², y = 2a t.
• Tangent in Slope Form: y = m x + a/m (m ≠ 0). Point of contact: (a/m², 2a/m).
• Normal in Slope Form: y = m x - 2a m - a m³. (From any point, at most 3 normals can be drawn).
• Focal Chord Property: If t1, t2 are endpoints of a focal chord, t1 · t2 = -1. Length of focal chord = a (t - 1/t)².

2. Ellipse (x²/a² + y²/b² = 1, a > b):
• Eccentricity: e = √(1 - b²/a²) => b² = a²(1 - e²).
• Foci: (±ae, 0); Directrices: x = ±a/e.
• Latus Rectum: Length = 2b²/a.
• Focal Distance Property: SP + S'P = 2a (constant sum of focal distances).
• Tangent in Slope Form: y = m x ± √(a² m² + b²).
• Director Circle: x² + y² = a² + b².

3. Hyperbola (x²/a² - y²/b² = 1):
• Eccentricity: e = √(1 + b²/a²) => b² = a²(e² - 1) (e > 1).
• Foci: (±ae, 0); Directrices: x = ±a/e.
• Latus Rectum: Length = 2b²/a.
• Focal Distance Property: |SP - S'P| = 2a (constant difference of focal distances).
• Tangent in Slope Form: y = m x ± √(a² m² - b²) (requires m² > b²/a²).
• Asymptotes: y = ± (b/a) x.
• Rectangular Hyperbola: a = b => e = √2; x² - y² = a² or rotated as xy = c².""",
            explanationAdvanced = """Reflection Properties of Conics (JEE Physics & Math Synthesis):
• Parabola: Rays parallel to the axis reflect through the focus S (principle of parabolic reflectors/telescopes).
• Ellipse: Rays emitted from one focus S reflect off the elliptical wall directly into the other focus S' (whispering gallery).
• Hyperbola: Rays directed toward one focus S reflect as if emerging from the other focus S'.""",
            analogy = "Conic sections are slices of a double cone: slicing parallel to the slope gives an open parabolic bowl (e = 1), tilting shallower closes it into an ellipse (e < 1), and tilting steeper cuts both cones into twin hyperbolic wings (e > 1).",
            examples = listOf(
                "Tangent to parabola: Find tangent to y² = 12x parallel to y = 2x + 1: Here 4a = 12 => a = 3, and m = 2. Tangent in slope form: y = m x + a/m = 2x + 3/2 => 4x - 2y + 3 = 0.",
                "Eccentricity of ellipse: If latus rectum equals half of major axis: 2b²/a = (1/2)(2a) = a => 2b² = a² => 2 a²(1 - e²) = a² => 2 - 2e² = 1 => 2e² = 1 => e = 1/√2."
            ),
            keyPoints = listOf(
                "Parabola tangent: y = mx + a/m.",
                "Focal chord of parabola: t1 · t2 = -1.",
                "Ellipse: b² = a²(1 - e²); Tangent: y = mx ± √(a² m² + b²).",
                "Director circle of ellipse: x² + y² = a² + b².",
                "Hyperbola: b² = a²(e² - 1); Rectangular hyperbola e = √2."
            ),
            commonMistakes = listOf(
                "Using y = mx + a/m for ellipse (this formula is strictly for parabola y² = 4ax).",
                "Mixing up the signs in eccentricity: Ellipse has 1 - b²/a², Hyperbola has 1 + b²/a²."
            ),
            misconceptions = listOf(
                "Misconception: A parabola has asymptotes like a hyperbola. Reality: A parabola has no asymptotes; its arms widen without limit and without approaching any straight line."
            ),
            visualSpec = """{"type":"conics_comparison","parabola":"e = 1","ellipse":"0 < e < 1","hyperbola":"e > 1","rectangular_hyperbola":"e = sqrt(2)"}""",
            sourceNotes = "NCERT Mathematics Class XI Chapter 10 Sections 10.2-10.4; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: Tangent to parabola and circle (JEE Main common tangent)
        Pair(
            QuestionEntity(
                id = "q_math_cg_1",
                conceptId = "c_math_conic_sections_parabola_ellipse_hyperbola",
                difficulty = "Medium",
                prompt = "The equation of a common tangent to the parabola y² = 16x and the circle x² + y² = 8 is:",
                explanation = "For the parabola y² = 16x, 4a = 16 => a = 4.\nThe equation of any tangent to the parabola in slope form is:\ny = m x + a/m = m x + 4/m => m² x - m y + 4 = 0.\nThis line is also tangent to the circle x² + y² = 8 (center (0, 0), radius R = √8 = 2√2).\nThe perpendicular distance from the center (0, 0) to the line must equal the radius R:\n| m²(0) - m(0) + 4 | / √(m⁴ + (-m)²) = 2√2\n4 / √(m⁴ + m²) = 2√2 => 2 / √(m⁴ + m²) = √2.\nSquaring both sides:\n4 / (m⁴ + m²) = 2 => m⁴ + m² = 2 => m⁴ + m² - 2 = 0.\n(m² + 2)(m² - 1) = 0.\nSince m is real, m² = 1 => m = ±1.\nFor m = 1: y = x + 4 => x - y + 4 = 0.\nFor m = -1: y = -x - 4 => x + y + 4 = 0.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_cg_1_a", questionId = "q_math_cg_1", label = "A", text = "x - y + 4 = 0", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_cg_1_b", questionId = "q_math_cg_1", label = "B", text = "x - y - 4 = 0", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_cg_1_c", questionId = "q_math_cg_1", label = "C", text = "2x - y + 8 = 0", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_cg_1_d", questionId = "q_math_cg_1", label = "D", text = "x + 2y + 4 = 0", isCorrect = false)
            )
        ),
        // Q2: JEE Advanced Director Circle & Ellipse Locus
        Pair(
            QuestionEntity(
                id = "q_math_cg_2",
                conceptId = "c_math_circles_tangents",
                difficulty = "Hard",
                prompt = "The locus of the point of intersection of two perpendicular tangents to the ellipse x² / 9 + y² / 4 = 1 is:",
                explanation = "By definition, the locus of the point of intersection of perpendicular tangents to any ellipse x²/a² + y²/b² = 1 is its Director Circle.\nThe equation of the director circle of an ellipse is:\nx² + y² = a² + b².\nHere a² = 9 and b² = 4.\nTherefore, the equation of the director circle is:\nx² + y² = 9 + 4 = 13.",
                status = "published",
                aiProvider = "JEE Advanced Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_cg_2_a", questionId = "q_math_cg_2", label = "A", text = "x² + y² = 13", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_cg_2_b", questionId = "q_math_cg_2", label = "B", text = "x² + y² = 5", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_cg_2_c", questionId = "q_math_cg_2", label = "C", text = "x² + y² = 36", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_cg_2_d", questionId = "q_math_cg_2", label = "D", text = "x² + y² = 9", isCorrect = false)
            )
        ),
        // Q3: Distance between parallel lines
        Pair(
            QuestionEntity(
                id = "q_math_cg_3",
                conceptId = "c_math_straight_lines_pair",
                difficulty = "Medium",
                prompt = "The distance between the parallel lines 5x + 12y - 7 = 0 and 5x + 12y + 19 = 0 is:",
                explanation = "The lines 5x + 12y - 7 = 0 and 5x + 12y + 19 = 0 are parallel with a = 5, b = 12, c1 = -7, c2 = 19.\nDistance d = | c1 - c2 | / √(a² + b²)\n= | -7 - 19 | / √(5² + 12²)\n= | -26 | / √(25 + 144) = 26 / √169 = 26 / 13 = 2 units.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_cg_3_a", questionId = "q_math_cg_3", label = "A", text = "2", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_cg_3_b", questionId = "q_math_cg_3", label = "B", text = "1", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_cg_3_c", questionId = "q_math_cg_3", label = "C", text = "26/5", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_cg_3_d", questionId = "q_math_cg_3", label = "D", text = "13/2", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_math_straight_lines_pair",
            toConceptId = "c_math_circles_tangents",
            relationType = "PREREQUISITE",
            note = "Linear distance and slope equations directly determine circle tangency conditions."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_math_circles_tangents",
            toConceptId = "c_math_conic_sections_parabola_ellipse_hyperbola",
            relationType = "PREREQUISITE",
            note = "Circle tangency, director circles, and chord of contact generalize across all conics."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_math_straight_lines_pair",
            category = "FORMULA",
            statement = "The perpendicular distance of a point (x1, y1) from line ax + by + c = 0 is |ax1 + by1 + c| / √(a² + b²).",
            ncertSourceRef = "NCERT Mathematics Class XI Chapter 9 Section 9.3 Page 218",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_math_conic_sections_parabola_ellipse_hyperbola",
            category = "THEOREM",
            statement = "The equation of the tangent to parabola y² = 4ax in slope form is y = mx + a/m (m ≠ 0).",
            ncertSourceRef = "NCERT Mathematics Class XI Chapter 10 Section 10.2 Page 240",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_math_cg_1",
            conceptId = "c_math_conic_sections_parabola_ellipse_hyperbola",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2023 24 Jan Shift 1",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_math_cg_2",
            conceptId = "c_math_circles_tangents",
            examName = "JEE-Advanced",
            examYear = "2021",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced 2021 Paper 2 Question 6",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_math_straight_lines_pair",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Straight Lines",
            coreContent = "• Dist to line: |ax1 + by1 + c| / √(a²+b²)\n• Dist between || lines: |c1 - c2| / √(a²+b²)\n• Pair of lines ax² + 2hxy + by² = 0: perp <=> a + b = 0\n• tan θ = 2 √(h² - ab) / |a + b|",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_math_conic_sections_parabola_ellipse_hyperbola",
            cardType = "FORMULA_2_MIN",
            title = "2-Min Deep Revision: Conic Tangents",
            coreContent = "• Parabola: y = mx + a/m; focal chord t1 t2 = -1\n• Ellipse: y = mx ± √(a²m² + b²); Director: x² + y² = a² + b²\n• Hyperbola: y = mx ± √(a²m² - b²); Director: x² + y² = a² - b²\n• Rectangular Hyperbola: e = √2",
            readTimeSeconds = 120
        )
    )
}

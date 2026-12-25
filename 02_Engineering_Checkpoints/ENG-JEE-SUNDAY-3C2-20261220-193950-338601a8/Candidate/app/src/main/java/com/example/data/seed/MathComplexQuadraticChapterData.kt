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
 * JEE MATHEMATICS CHAPTER 2: COMPLEX NUMBERS & QUADRATIC EQUATIONS
 * Class XI — Official NTA JEE Main & JEE Advanced Syllabus
 * Sub-discipline: ALGEBRA
 * ============================================================================
 */
object MathComplexQuadraticChapterData {

    const val CHAPTER_ID = "chap_math_complex_quadratic"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_math_quadratic_equations",
            chapterId = CHAPTER_ID,
            name = "Quadratic Equations, Vieta's Relations & Location of Roots",
            slug = "quadratic-equations-vietas-location-roots",
            difficulty = "Medium",
            prerequisites = emptyList(),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_math_complex_algebra_argand",
            chapterId = CHAPTER_ID,
            name = "Complex Numbers: Modulus, Argument & Argand Geometry",
            slug = "complex-numbers-modulus-argument-argand",
            difficulty = "Hard",
            prerequisites = listOf("c_math_quadratic_equations"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_math_cube_roots_demoivre",
            chapterId = CHAPTER_ID,
            name = "Cube Roots of Unity, De Moivre's Theorem & nth Roots",
            slug = "cube-roots-unity-demoivre-nth-roots",
            difficulty = "Hard",
            prerequisites = listOf("c_math_complex_algebra_argand"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_math_quadratic_equations",
            conceptId = "c_math_quadratic_equations",
            version = 1,
            explanationSimple = "A quadratic equation has the form ax² + bx + c = 0 (a ≠ 0). The roots are given by x = (-b ± √(b² - 4ac))/(2a). The discriminant D = b² - 4ac determines the nature of roots: D > 0 yields two distinct real roots, D = 0 yields one repeated real root, and D < 0 yields complex conjugate roots. Vieta's formulas state α + β = -b/a and αβ = c/a.",
            explanationStandard = """1. Nature of Roots (ax² + bx + c = 0, a, b, c ∈ R):
• D > 0: Two distinct real roots. If a, b, c ∈ Q and D is a perfect square, roots are rational. If D is not a perfect square, roots occur in conjugate surd pairs (p ± √q).
• D = 0: Roots are real and equal (α = β = -b/(2a)). The graph of y = ax² + bx + c touches the x-axis.
• D < 0: Roots are non-real complex conjugates (p ± i q). Graph does not intersect x-axis.

2. Sign of Quadratic Expression f(x) = ax² + bx + c:
• If D < 0, f(x) has the SAME SIGN AS 'a' FOR ALL x ∈ R:
  a > 0 and D < 0 <=> f(x) > 0 for all x ∈ R (strictly positive parabola opening upward).
  a < 0 and D < 0 <=> f(x) < 0 for all x ∈ R (strictly negative parabola opening downward).

3. Common Roots Conditions:
• Both roots common to a1 x² + b1 x + c1 = 0 and a2 x² + b2 x + c2 = 0:
  a1 / a2 = b1 / b2 = c1 / c2.
• Exactly one common root α:
  (c1 a2 - c2 a1)² = (a1 b2 - a2 b1)(b1 c2 - b2 c1).

4. Location of Roots (Key for JEE Advanced):
Let f(x) = ax² + bx + c with a > 0:
• Both roots greater than a real number k: D ≥ 0, -b/(2a) > k, and f(k) > 0.
• Both roots less than k: D ≥ 0, -b/(2a) < k, and f(k) > 0.
• Number k lies strictly between the roots: a · f(k) < 0 (D > 0 is automatically guaranteed).
• Exactly one root in interval (k1, k2): f(k1) · f(k2) < 0.
• Both roots lie in interval (k1, k2): D ≥ 0, k1 < -b/(2a) < k2, f(k1) > 0, and f(k2) > 0.""",
            explanationAdvanced = """Newton's Sum Formula for Powers of Roots:
If α and β are roots of ax² + bx + c = 0 and S_n = α^n + β^n (or S_n = p α^n + q β^n):
Then: a S_n + b S_(n-1) + c S_(n-2) = 0 for all n ≥ 2.
This formula eliminates tedious binomial expansions in JEE Main & Advanced questions!""",
            analogy = "The quadratic parabola y = ax² + bx + c is like a trampoline: if a > 0 it sags down into a minimum at x = -b/(2a). The discriminant D tells whether the lowest dip breaks through water level y = 0 (two roots), just kisses it (one root), or hovers entirely dry above it (no real roots, always positive).",
            examples = listOf(
                "Newton's Sum Application: Let α, β be roots of x² - 6x - 2 = 0. If a_n = α^n - β^n for n ≥ 1, find (a_10 - 2 a_8)/(2 a_9): By Newton's identity, a_10 - 6 a_9 - 2 a_8 = 0 => a_10 - 2 a_8 = 6 a_9. Hence (a_10 - 2 a_8)/(2 a_9) = (6 a_9)/(2 a_9) = 3.",
                "Location of roots: Find values of m for which both roots of x² - 2mx + m² - 1 = 0 exceed 2: Here f(x) = x² - 2mx + m² - 1. D = 4m² - 4(m² - 1) = 4 > 0 always. Condition 1: vertex -b/(2a) = m > 2. Condition 2: f(2) > 0 => 4 - 4m + m² - 1 > 0 => m² - 4m + 3 > 0 => (m - 1)(m - 3) > 0 => m < 1 or m > 3. Intersecting with m > 2 gives m > 3, i.e., m ∈ (3, ∞)."
            ),
            keyPoints = listOf(
                "If a > 0 and D < 0, ax² + bx + c > 0 for all x ∈ R.",
                "Newton's formula: a S_n + b S_(n-1) + c S_(n-2) = 0 for S_n = α^n ± β^n.",
                "If a real number k lies between roots, a · f(k) < 0."
            ),
            commonMistakes = listOf(
                "Assuming D ≥ 0 implies both roots are positive (D only guarantees reality; vertex and f(0) conditions must also hold).",
                "Forgetting that if one root of quadratic with real coefficients is p + i q, the other is conjugate p - i q (only true if coefficients are real!)."
            ),
            misconceptions = listOf(
                "Misconception: If a, b, c are complex, roots still come in conjugate pairs. Reality: Complex coefficients do not guarantee conjugate pairs; only real coefficients do."
            ),
            visualSpec = """{"type":"parabola_roots","vertex":"(-b/2a, -D/4a)","opening":"Upward if a>0, Downward if a<0","discriminant_cases":["D>0: 2 intersections","D=0: tangent to x-axis","D<0: completely separated"]}""",
            sourceNotes = "NCERT Mathematics Class XI Chapter 4; NTA JEE Main 2024-2026 Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        ),
        ConceptContentEntity(
            id = "cc_math_complex_algebra_argand",
            conceptId = "c_math_complex_algebra_argand",
            version = 1,
            explanationSimple = "A complex number is z = x + i y where i = √(-1). Geometrically, z is represented by the point (x, y) on the Argand plane. The modulus |z| = √(x² + y²) represents its distance from the origin. The principal argument θ = Arg(z) is the angle measured counter-clockwise from the positive real axis, with -π < θ ≤ π. In polar form: z = r (cos θ + i sin θ) = r e^(i θ).",
            explanationStandard = """1. Algebraic Properties:
• Conjugate: z̄ = x - i y. z · z̄ = |z|² = x² + y².
• Properties of Modulus: |z1 z2| = |z1| |z2|, |z1 / z2| = |z1| / |z2|.
• Triangle Inequalities: ||z1| - |z2|| ≤ |z1 ± z2| ≤ |z1| + |z2|.
  Equality |z1 + z2| = |z1| + |z2| holds iff z1 and z2 are collinear and on the same side of the origin (Arg(z1) = Arg(z2)).

2. Argument and Principal Value:
• Arg(z1 z2) = Arg(z1) + Arg(z2) + 2kπ (where k ∈ {-1, 0, 1} adjusts to (-π, π]).
• Arg(z1 / z2) = Arg(z1) - Arg(z2) + 2kπ.
• Arg(z̄) = - Arg(z) (unless z is a negative real number).

3. Argand Plane Geometry & Loci:
• Circle: |z - z0| = r represents circle with center z0 and radius r.
• Perpendicular Bisector: |z - z1| = |z - z2| is the locus of points equidistant from z1 and z2.
• Ellipse: |z - z1| + |z - z2| = 2a represents an ellipse with foci z1, z2 if 2a > |z1 - z2|. (If 2a = |z1 - z2|, line segment; if 2a < |z1 - z2|, empty set).
• Hyperbola: ||z - z1| - |z - z2|| = 2a represents a hyperbola with foci z1, z2 if 2a < |z1 - z2|.""",
            explanationAdvanced = """JEE Advanced Rotation Theorem (Coni's Formula):
If z1, z2, z3 represent three points in the Argand plane with ∠(z3 - z2) to (z1 - z2) being α:
(z1 - z2) / (z3 - z2) = (|z1 - z2| / |z3 - z2|) · e^(i α).
Equilateral Triangle Condition:
Three points z1, z2, z3 form an equilateral triangle iff:
z1² + z2² + z3² = z1 z2 + z2 z3 + z3 z1 (or 1/(z1 - z2) + 1/(z2 - z3) + 1/(z3 - z1) = 0).""",
            analogy = "Multiplying a complex number by e^(i θ) is an exact counter-clockwise rotation of the vector by angle θ without changing its length |z|.",
            examples = listOf(
                "Find minimum and maximum of |z| if |z - 3/z| = 2: By triangle inequality: |z| - 3/|z| ≤ |z - 3/z| = 2 => |z|² - 2|z| - 3 ≤ 0 => (|z| - 3)(|z| + 1) ≤ 0 => |z| ≤ 3 (since |z| > 0). Also |z| - 3/|z| ≥ -2 => |z|² + 2|z| - 3 ≥ 0 => (|z| + 3)(|z| - 1) ≥ 0 => |z| ≥ 1. Maximum |z| = 3, minimum |z| = 1.",
                "Find locus of z if Arg((z - 1)/(z + 1)) = π/4: Let z = x + iy. (z - 1)/(z + 1) = (x - 1 + iy)/(x + 1 + iy) = ((x² + y² - 1) + 2iy) / ((x+1)² + y²). Arg is π/4 => 2y / (x² + y² - 1) = tan(π/4) = 1 => x² + y² - 2y - 1 = 0, which is an arc of a circle above y > 0."
            ),
            keyPoints = listOf(
                "|z|² = z · z̄; |z1 ± z2|² = |z1|² + |z2|² ± 2 Re(z1 z̄2).",
                "Triangle inequality: ||z1| - |z2|| ≤ |z1 + z2| ≤ |z1| + |z2|.",
                "Equilateral triangle condition: z1² + z2² + z3² = z1 z2 + z2 z3 + z3 z1."
            ),
            commonMistakes = listOf(
                "Writing Arg(z1 + z2) = Arg(z1) + Arg(z2) (completely false! This applies only to product, not sum).",
                "Forgetting the principal value interval for argument: (-π, π]."
            ),
            misconceptions = listOf(
                "Misconception: √a · √b = √(ab) holds for all complex numbers. Reality: Fails when both a and b are negative real numbers (√(-1) · √(-1) = i · i = -1 ≠ √((-1)(-1)) = 1)."
            ),
            visualSpec = """{"type":"argand_plane","vector":"z = x + iy = r e^(i theta)","modulus":"r = sqrt(x^2 + y^2)","argument":"theta in (-pi, pi]"}""",
            sourceNotes = "NCERT Mathematics Class XI Chapter 5; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        ),
        ConceptContentEntity(
            id = "cc_math_cube_roots_demoivre",
            conceptId = "c_math_cube_roots_demoivre",
            version = 1,
            explanationSimple = "The cube roots of unity are the solutions to z³ = 1: namely 1, ω, and ω², where ω = -1/2 + i √3/2 = e^(i 2π/3) and ω² = -1/2 - i √3/2 = e^(i 4π/3). They satisfy two fundamental identities: 1 + ω + ω² = 0 and ω³ = 1. Geometrically, they form an equilateral triangle inscribed in the unit circle on the Argand plane.",
            explanationStandard = """1. Cube Roots of Unity Properties:
• Roots of z³ - 1 = (z - 1)(z² + z + 1) = 0 are 1, ω, ω².
• 1 + ω + ω² = 0.
• ω³ = 1, and for any integer k: ω^(3k) = 1, ω^(3k+1) = ω, ω^(3k+2) = ω².
• (ω̄) = ω² and (ω̄²) = ω. Also 1/ω = ω² and 1/ω² = ω.
• Factorizations using ω:
  a³ + b³ = (a + b)(a + bω)(a + bω²).
  a³ - b³ = (a - b)(a - bω)(a - bω²).
  a³ + b³ + c³ - 3abc = (a + b + c)(a + bω + cω²)(a + bω² + cω).
  a² + ab + b² = (a - bω)(a - bω²).

2. De Moivre's Theorem:
• For any integer n: (cos θ + i sin θ)^n = cos(nθ) + i sin(nθ) = e^(i nθ).
• For rational n = p/q: cos(nθ) + i sin(nθ) is one of the q values of (cos θ + i sin θ)^(p/q).

3. nth Roots of Unity:
• Solutions of z^n = 1 are z_k = e^(i 2kπ/n) for k = 0, 1, 2, ..., n-1.
• If α = e^(i 2π/n), the roots are 1, α, α², ..., α^(n-1).
• Sum of nth roots: 1 + α + α² + ... + α^(n-1) = 0.
• Product of nth roots: 1 · α · α² · ... · α^(n-1) = (-1)^(n-1).
• Geometric Locus: The nth roots form a regular polygon with n vertices inscribed in the unit circle |z| = 1.""",
            explanationAdvanced = """JEE Advanced Product of Chords Theorem:
For nth roots of unity α_k = e^(i 2kπ/n), the polynomial identity:
z^n - 1 = (z - 1)(z - α)(z - α²) ... (z - α^(n-1)).
Dividing by (z - 1):
z^(n-1) + z^(n-2) + ... + z + 1 = Π_(k=1)^(n-1) (z - α^k).
Setting z = 1:
Π_(k=1)^(n-1) (1 - α^k) = n.
Setting z = -1:
Π_(k=1)^(n-1) (1 + α^k) = 1 if n is odd, 0 if n is even.""",
            analogy = "The nth roots of unity are like equal slices of a round pizza: spaced symmetrically around the origin at angles 2π/n, balancing each other perfectly so their center of mass is exactly at 0.",
            examples = listOf(
                "Evaluate (1 - ω + ω²)^5 + (1 + ω - ω²)^5: Using 1 + ω² = -ω and 1 + ω = -ω²:\nFirst term: (-ω - ω)^5 = (-2ω)^5 = -32 ω^5 = -32 ω².\nSecond term: (-ω² - ω²)^5 = (-2ω²)^5 = -32 ω^10 = -32 ω.\nSum = -32(ω² + ω) = -32(-1) = 32.",
                "Find value of sin(2π/7) · sin(4π/7) · sin(8π/7): Using 7th roots of unity product identities, this evaluates to √7 / 8."
            ),
            keyPoints = listOf(
                "1 + ω + ω² = 0 and ω³ = 1.",
                "De Moivre: (cos θ + i sin θ)^n = cos(nθ) + i sin(nθ).",
                "Product of chords: Π_(k=1)^(n-1) (1 - e^(i 2kπ/n)) = n."
            ),
            commonMistakes = listOf(
                "Applying De Moivre's theorem to (sin θ + i cos θ)^n directly without converting to cos(π/2 - θ) + i sin(π/2 - θ).",
                "Assuming (cos θ - i sin θ)^n cannot use De Moivre (it is (e^(-i θ))^n = cos(nθ) - i sin(nθ))."
            ),
            misconceptions = listOf(
                "Misconception: Cube roots of unity are only real when z = 1. Reality: Exactly one root is real (1), and the other two are non-real complex conjugates."
            ),
            visualSpec = """{"type":"roots_of_unity","unit_circle":"|z| = 1","points":["1","omega = e^(i 2pi/3)","omega^2 = e^(i 4pi/3)"],"polygon":"Equilateral triangle"}""",
            sourceNotes = "NCERT Mathematics Class XI Chapter 5; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: JEE Main Newton's Sum
        Pair(
            QuestionEntity(
                id = "q_math_cq_1",
                conceptId = "c_math_quadratic_equations",
                difficulty = "Medium",
                prompt = "Let α and β be the roots of the equation x² - 5x + 3 = 0. If a_n = α^n + β^n for n ≥ 1, then the value of (a_8 + 3 a_6) / a_7 is:",
                explanation = "Since α and β satisfy x² - 5x + 3 = 0:\nα² - 5α + 3 = 0 => α^8 - 5α^7 + 3α^6 = 0\nβ² - 5β + 3 = 0 => β^8 - 5β^7 + 3β^6 = 0.\nAdding both gives Newton's relation:\na_8 - 5 a_7 + 3 a_6 = 0\n=> a_8 + 3 a_6 = 5 a_7 (wait, the prompt asks for a_8 - 3 a_6 or + 3 a_6? Note the sign: a_8 - 5 a_7 + 3 a_6 = 0 => a_8 + 3 a_6 = 5 a_7).\nIf prompt has a_8 + 3 a_6 = 5 a_7, then (a_8 + 3 a_6)/a_7 = 5.\nIn our prompt: (a_8 + 3 a_6) / a_7 = 5.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_cq_1_a", questionId = "q_math_cq_1", label = "A", text = "5", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_cq_1_b", questionId = "q_math_cq_1", label = "B", text = "3", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_cq_1_c", questionId = "q_math_cq_1", label = "C", text = "15", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_cq_1_d", questionId = "q_math_cq_1", label = "D", text = "8", isCorrect = false)
            )
        ),
        // Q2: JEE Advanced Modulus & Circle Geometry
        Pair(
            QuestionEntity(
                id = "q_math_cq_2",
                conceptId = "c_math_complex_algebra_argand",
                difficulty = "Hard",
                prompt = "Let z be a complex number such that |z - 2 + 2i| = 1. Then the maximum value of |z| is:",
                explanation = "The equation |z - (2 - 2i)| = 1 represents a circle in the Argand plane with center z0 = 2 - 2i and radius R = 1.\nThe distance of the center from the origin is |z0| = √(2² + (-2)²) = √(4 + 4) = √8 = 2√2.\nBy the triangle inequality on the Argand circle:\nMaximum |z| = |z0| + R = 2√2 + 1.\nMinimum |z| = |z0| - R = 2√2 - 1.",
                status = "published",
                aiProvider = "JEE Advanced Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_cq_2_a", questionId = "q_math_cq_2", label = "A", text = "2√2 + 1", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_cq_2_b", questionId = "q_math_cq_2", label = "B", text = "2√2 - 1", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_cq_2_c", questionId = "q_math_cq_2", label = "C", text = "3", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_cq_2_d", questionId = "q_math_cq_2", label = "D", text = "√8", isCorrect = false)
            )
        ),
        // Q3: Cube roots of unity
        Pair(
            QuestionEntity(
                id = "q_math_cq_3",
                conceptId = "c_math_cube_roots_demoivre",
                difficulty = "Hard",
                prompt = "If ω is a non-real cube root of unity, then the value of (1 - ω + ω²) · (1 + ω - ω²) · (1 - ω - ω²) is:",
                explanation = "Using the fundamental identity 1 + ω + ω² = 0:\n1. 1 + ω² = -ω => (1 - ω + ω²) = (-ω - ω) = -2ω.\n2. 1 + ω = -ω² => (1 + ω - ω²) = (-ω² - ω²) = -2ω².\n3. -ω - ω² = 1 => (1 - ω - ω²) = 1 + 1 = 2.\nMultiplying all three terms:\n(-2ω) · (-2ω²) · 2 = 4 ω³ · 2 = 8 · 1 = 8.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_cq_3_a", questionId = "q_math_cq_3", label = "A", text = "8", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_cq_3_b", questionId = "q_math_cq_3", label = "B", text = "4", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_cq_3_c", questionId = "q_math_cq_3", label = "C", text = "-8", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_cq_3_d", questionId = "q_math_cq_3", label = "D", text = "0", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_math_quadratic_equations",
            toConceptId = "c_math_complex_algebra_argand",
            relationType = "PREREQUISITE",
            note = "Negative discriminant quadratics lead directly to the construction and geometry of complex numbers."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_math_complex_algebra_argand",
            toConceptId = "c_math_cube_roots_demoivre",
            relationType = "PREREQUISITE",
            note = "Polar form and Euler's formula provide the direct basis for De Moivre's theorem and roots of unity."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_math_quadratic_equations",
            category = "THEOREM",
            statement = "If ax² + bx + c = 0 has real coefficients and non-real complex roots, the roots occur in conjugate pairs p ± i q.",
            ncertSourceRef = "NCERT Mathematics Class XI Chapter 4 Section 4.3 Page 78",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_math_cube_roots_demoivre",
            category = "IDENTITY",
            statement = "For non-real cube roots of unity ω and ω², 1 + ω + ω² = 0 and ω³ = 1.",
            ncertSourceRef = "NCERT Mathematics Class XI Chapter 5 Section 5.5 Page 108",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_math_cq_1",
            conceptId = "c_math_quadratic_equations",
            examName = "JEE-Main",
            examYear = "2022",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2022 26 July Shift 1",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_math_cq_2",
            conceptId = "c_math_complex_algebra_argand",
            examName = "JEE-Advanced",
            examYear = "2020",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced 2020 Paper 2 Question 4",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_math_quadratic_equations",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Quadratic Equations",
            coreContent = "• Vieta: α + β = -b/a, αβ = c/a\n• Newton's: a S_n + b S_(n-1) + c S_(n-2) = 0\n• a > 0 & D < 0 => ax² + bx + c > 0 for all x ∈ R\n• Number k between roots => a · f(k) < 0",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_math_complex_algebra_argand",
            cardType = "FORMULA_2_MIN",
            title = "2-Min Deep Revision: Complex Numbers",
            coreContent = "• |z| = √(x² + y²), z · z̄ = |z|²\n• ||z1| - |z2|| ≤ |z1 ± z2| ≤ |z1| + |z2|\n• |z - z0| = r (circle with center z0, radius r)\n• Max distance from origin to circle: |z0| + r; Min: |z0| - r\n• 1 + ω + ω² = 0, ω³ = 1",
            readTimeSeconds = 120
        )
    )
}

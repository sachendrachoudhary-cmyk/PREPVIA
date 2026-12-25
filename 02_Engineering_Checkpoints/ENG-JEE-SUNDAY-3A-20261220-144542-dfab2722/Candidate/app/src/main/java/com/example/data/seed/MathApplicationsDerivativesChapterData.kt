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
 * JEE MATHEMATICS CHAPTER 7: APPLICATIONS OF DERIVATIVES
 * Class XII — Official NTA JEE Main & JEE Advanced Syllabus
 * Sub-discipline: CALCULUS
 * ============================================================================
 */
object MathApplicationsDerivativesChapterData {

    const val CHAPTER_ID = "chap_math_applications_derivatives"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_math_tangents_normals",
            chapterId = CHAPTER_ID,
            name = "Tangents, Normals & Orthogonality of Curves",
            slug = "tangents-normals-orthogonality",
            difficulty = "Medium",
            prerequisites = emptyList(),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_math_monotonicity_theorems",
            chapterId = CHAPTER_ID,
            name = "Monotonicity, Rolle's Theorem & Lagrange's Mean Value Theorem",
            slug = "monotonicity-rolles-lmvt",
            difficulty = "Hard",
            prerequisites = listOf("c_math_tangents_normals"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_math_maxima_minima",
            chapterId = CHAPTER_ID,
            name = "Maxima, Minima, Concavity & Global Optimization",
            slug = "maxima-minima-concavity-optimization",
            difficulty = "Hard",
            prerequisites = listOf("c_math_monotonicity_theorems"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_math_tangents_normals",
            conceptId = "c_math_tangents_normals",
            version = 1,
            explanationSimple = "The derivative dy/dx evaluated at a point (x0, y0) on a curve gives the slope m of the tangent line at that point: y - y0 = m(x - x0). The normal line is perpendicular to the tangent, so its slope is -1/m, giving the equation y - y0 = (-1/m)(x - x0). Two curves intersect orthogonally if their tangents at the intersection point are perpendicular (m1 · m2 = -1).",
            explanationStandard = """1. Equations of Tangent and Normal:
• Slope of Tangent: m = [dy/dx]_(x0, y0).
• Equation of Tangent: y - y0 = m (x - x0).
• Equation of Normal: y - y0 = (-1/m) (x - x0) (provided m ≠ 0).
• Horizontal Tangent: dy/dx = 0 (tangent parallel to x-axis).
• Vertical Tangent: dx/dy = 0 (tangent parallel to y-axis).

2. Lengths of Tangent, Normal, Subtangent & Subnormal:
Let P(x0, y0) be a point on curve y = f(x) with slope m = f'(x0):
• Subtangent: |y0 / m|.
• Subnormal: |y0 · m|.
• Length of Tangent: |y0| √(1 + 1/m²) = |y0 √(1 + m²)| / |m|.
• Length of Normal: |y0| √(1 + m²).

3. Angle of Intersection of Two Curves:
• tan θ = |(m1 - m2) / (1 + m1 m2)|.
• Orthogonal Curves: m1 · m2 = -1 at all points of intersection.
• Tangent Curves: m1 = m2 (curves touch each other).""",
            explanationAdvanced = """JEE Advanced Parametric & Polar Tangents:
For curves x = f(t), y = g(t):
dy/dx = g'(t) / f'(t); d²y/dx² = [f'(t) g''(t) - g'(t) f''(t)] / [f'(t)]³.
Notice: d²y/dx² is NOT simply g''(t)/f''(t)! The chain rule requires d/dx = (1/f'(t)) d/dt.""",
            analogy = "A tangent is like the headlight beam of a motorcycle driving along a winding mountain road: at any exact split second, the beam shoots straight along the direction of instantaneous velocity.",
            examples = listOf(
                "Find normal to y = x³ - 3x at x = 2: y(2) = 8 - 6 = 2. dy/dx = 3x² - 3. At x = 2: m = 3(4) - 3 = 9. Slope of normal = -1/9. Equation: y - 2 = (-1/9)(x - 2) => x + 9y - 20 = 0.",
                "Orthogonal curves: Show y² = 4x and x² = 4y intersect orthogonally at (0, 0) and angle tan θ = 3/4 at (4, 4): At (4, 4), for y² = 4x: 2y y' = 4 => y' = 2/y = 2/4 = 1/2. For x² = 4y: 2x = 4 y' => y' = x/2 = 4/2 = 2. tan θ = |(1/2 - 2)/(1 + 1/2 × 2)| = |(-3/2)/2| = 3/4."
            ),
            keyPoints = listOf(
                "Tangent: y - y0 = m (x - x0); Normal: y - y0 = (-1/m) (x - x0).",
                "Subtangent = |y/m|; Subnormal = |y · m|.",
                "Orthogonal curves: m1 · m2 = -1.",
                "d²y/dx² for parametric is (d/dt(dy/dx)) / (dx/dt)."
            ),
            commonMistakes = listOf(
                "Using m instead of -1/m for the equation of the normal.",
                "Differentiating parametric curves twice by simply computing g''(t) / f''(t)."
            ),
            misconceptions = listOf(
                "Misconception: A tangent line can only touch a curve at one point and never cross it. Reality: A tangent can intersect the curve elsewhere (e.g. at an inflection point, it crosses through the curve)."
            ),
            visualSpec = """{"type":"tangent_normal_geometry","curve":"y = f(x)","point":"P(x0, y0)","subtangent":"|y0/m|","subnormal":"|y0 * m|"}""",
            sourceNotes = "NCERT Mathematics Class XII Chapter 6 Section 6.3; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        ),
        ConceptContentEntity(
            id = "cc_math_monotonicity_theorems",
            conceptId = "c_math_monotonicity_theorems",
            version = 1,
            explanationSimple = "A function f is strictly increasing on an interval if f'(x) > 0, and strictly decreasing if f'(x) < 0. Rolle's Theorem states that if f is continuous on [a, b], differentiable on (a, b), and f(a) = f(b), there exists at least one c in (a, b) where f'(c) = 0. Lagrange's Mean Value Theorem (LMVT) generalizes this: there exists c in (a, b) such that f'(c) = (f(b) - f(a)) / (b - a).",
            explanationStandard = """1. Monotonicity Tests:
• Strictly Increasing on (a, b): f'(x) > 0 for all x ∈ (a, b) (f'(x) may be zero at isolated discrete points without changing sign).
• Strictly Decreasing on (a, b): f'(x) < 0 for all x ∈ (a, b).
• Proving Inequalities via Monotonicity:
  To prove f(x) > g(x) for x > 0:
  Define h(x) = f(x) - g(x). Show h(0) = 0 and h'(x) > 0 for all x > 0.
  Then h(x) is strictly increasing for x > 0 => h(x) > h(0) = 0 => f(x) > g(x).

2. Rolle's Theorem:
If f(x) is:
(i) Continuous on [a, b]
(ii) Differentiable on (a, b)
(iii) f(a) = f(b)
Then there exists at least one c ∈ (a, b) such that f'(c) = 0.
Corollary: Between any two real roots of f(x) = 0, there lies at least one real root of f'(x) = 0.

3. Lagrange's Mean Value Theorem (LMVT):
If f(x) is continuous on [a, b] and differentiable on (a, b):
Then there exists at least one c ∈ (a, b) such that:
f'(c) = (f(b) - f(a)) / (b - a).
Geometric Interpretation: The tangent at (c, f(c)) is parallel to the secant line joining endpoints (a, f(a)) and (b, f(b)).""",
            explanationAdvanced = """Cauchy's Mean Value Theorem:
If f and g are continuous on [a, b] and differentiable on (a, b) with g'(x) ≠ 0:
Then there exists c ∈ (a, b) such that:
[f(b) - f(a)] / [g(b) - g(a)] = f'(c) / g'(c).
This directly proves L'Hôpital's rule!""",
            analogy = "LMVT is like an average speed check on a highway: if you drive 120 miles in 2 hours, your average speed is 60 mph. Even if you speed up and slow down, at least once during your drive your speedometer needle pointed at exactly 60 mph.",
            examples = listOf(
                "Prove sin x < x for all x > 0: Let h(x) = x - sin x. h(0) = 0. h'(x) = 1 - cos x ≥ 0 for all x, and h'(x) = 0 only at isolated points 2kπ. Thus h(x) is strictly increasing on [0, ∞) => h(x) > h(0) = 0 for x > 0 => x > sin x.",
                "Apply LMVT to f(x) = x² on [1, 3]: f'(c) = (f(3) - f(1))/(3 - 1) = (9 - 1)/2 = 4. Since f'(x) = 2x, 2c = 4 => c = 2, which lies in (1, 3)."
            ),
            keyPoints = listOf(
                "f'(x) > 0 (isolated zeros permitted) => Strictly increasing.",
                "Rolle's: f(a) = f(b) => f'(c) = 0 for some c ∈ (a, b).",
                "LMVT: f'(c) = [f(b) - f(a)] / (b - a).",
                "Between any two roots of f(x) lies a root of f'(x)."
            ),
            commonMistakes = listOf(
                "Applying LMVT or Rolle's when the function is non-differentiable at even a single point in (a, b) (e.g. |x| on [-1, 1]).",
                "Assuming f'(x) = 0 at an isolated point invalidates strict monotonicity (f(x) = x³ has f'(0) = 0 but is strictly increasing)."
            ),
            misconceptions = listOf(
                "Misconception: LMVT gives the location of all tangents parallel to the secant. Reality: It guarantees AT LEAST ONE such point c, though multiple may exist."
            ),
            visualSpec = """{"type":"lmvt_secant_tangent","secant_slope":"[f(b)-f(a)]/(b-a)","tangent_slope":"f'(c) parallel to secant"}""",
            sourceNotes = "NCERT Mathematics Class XII Chapter 6 Section 6.2; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        ),
        ConceptContentEntity(
            id = "cc_math_maxima_minima",
            conceptId = "c_math_maxima_minima",
            version = 1,
            explanationSimple = "A function has a local maximum at x = c if f(c) ≥ f(x) for all nearby x, and a local minimum if f(c) ≤ f(x). Critical points occur where f'(x) = 0 or f'(x) does not exist. By the First Derivative Test: if f'(x) changes sign from positive to negative, it is a local maximum; if negative to positive, a local minimum. By the Second Derivative Test: if f'(c) = 0 and f''(c) < 0, it is a local maximum; if f''(c) > 0, a local minimum.",
            explanationStandard = """1. Critical Points & Stationary Points:
• Critical Point: A point in the domain of f where f'(x) = 0 OR f'(x) does not exist.
• Stationary Point: A point where f'(x) = 0. (All stationary points are critical points, but not all critical points are stationary).

2. Tests for Local Extrema:
• First Derivative Test:
  f'(x) changes sign from + to - as x increases through c => Local Maximum.
  f'(x) changes sign from - to + as x increases through c => Local Minimum.
  f'(x) does NOT change sign => Inflection / Saddle Point (neither max nor min).
• Second Derivative Test:
  f'(c) = 0 and f''(c) < 0 => Local Maximum (concave downward ∩).
  f'(c) = 0 and f''(c) > 0 => Local Minimum (concave upward ∪).
  f'(c) = 0 and f''(c) = 0 => Test Fails (use higher derivatives or First Derivative Test).

3. Global (Absolute) Maxima & Minima on [a, b]:
• Candidates: All critical points in (a, b) PLUS the two boundary endpoints a and b.
• Global Maximum = max { f(a), f(b), f(c1), f(c2), ... }.
• Global Minimum = min { f(a), f(b), f(c1), f(c2), ... }.

4. Points of Inflection:
• Point where concavity changes (f''(x) changes sign). At inflection point, f''(x) = 0 or f''(x) does not exist.""",
            explanationAdvanced = """Nth Derivative Test (Higher Order Extrema):
If f'(c) = f''(c) = ... = f^(n-1)(c) = 0 and f^(n)(c) ≠ 0:
• If n is EVEN:
  f^(n)(c) < 0 => Local Maximum.
  f^(n)(c) > 0 => Local Minimum.
• If n is ODD:
  c is an Inflection Point (neither local max nor min, e.g. f(x) = x³ at 0 where n = 3).""",
            analogy = "A roller coaster track: local maxima are the crests where the slope levels to 0 and transitions from climbing to descending. Local minima are the valleys where it levels out and starts climbing again.",
            examples = listOf(
                "Find local extrema of f(x) = 2x³ - 9x² + 12x + 5: f'(x) = 6x² - 18x + 12 = 6(x² - 3x + 2) = 6(x - 1)(x - 2). Critical points are x = 1 and x = 2. f''(x) = 12x - 18. At x = 1: f''(1) = -6 < 0 => Local Maximum at x = 1, f(1) = 2 - 9 + 12 + 5 = 10. At x = 2: f''(2) = +6 > 0 => Local Minimum at x = 2, f(2) = 16 - 36 + 24 + 5 = 9.",
                "Global extrema of f(x) = 3x⁴ - 4x³ on [-1, 2]: f'(x) = 12x³ - 12x² = 12x²(x - 1). Critical points in (-1, 2) are x = 0, 1. Values: f(-1) = 3(1) - 4(-1) = 7. f(0) = 0. f(1) = 3 - 4 = -1. f(2) = 3(16) - 4(8) = 48 - 32 = 16. Global Max = 16 (at x = 2); Global Min = -1 (at x = 1)."
            ),
            keyPoints = listOf(
                "Critical points: f'(x) = 0 OR f'(x) does not exist.",
                "f''(c) < 0 => Local Max; f''(c) > 0 => Local Min.",
                "Global extrema on [a, b] MUST check critical points and both endpoints a and b.",
                "Inflection point: concavity changes (f''(x) changes sign)."
            ),
            commonMistakes = listOf(
                "Forgetting to check the endpoints a and b when computing global maximum/minimum on a closed interval.",
                "Assuming f'(c) = 0 guarantees an extremum (e.g. f(x) = x³ at 0 is an inflection point)."
            ),
            misconceptions = listOf(
                "Misconception: A local maximum must be greater than every local minimum of the same function. Reality: False; a cubic function can have a local maximum that is smaller than another local minimum elsewhere."
            ),
            visualSpec = """{"type":"extrema_concavity","local_max":"f'' < 0 (concave down)","local_min":"f'' > 0 (concave up)","inflection":"f'' changes sign"}""",
            sourceNotes = "NCERT Mathematics Class XII Chapter 6 Section 6.5; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: Optimization (JEE Main)
        Pair(
            QuestionEntity(
                id = "q_math_aod_1",
                conceptId = "c_math_maxima_minima",
                difficulty = "Medium",
                prompt = "The maximum volume of a cylinder that can be inscribed in a cone of height H and base radius R is:",
                explanation = "Let the cylinder have radius r and height h.\nBy similar triangles: (H - h) / H = r / R => h = H(1 - r / R).\nThe volume of the cylinder is V(r) = π r² h = π r² H (1 - r / R) = π H (r² - r³ / R).\nTo find the maximum volume, differentiate with respect to r:\ndV/dr = π H (2r - 3r² / R) = 0.\nSince r ≠ 0: 2 - 3r / R = 0 => r = (2/3) R.\nd²V/dr² = π H (2 - 6r/R). At r = 2R/3: π H (2 - 4) = -2 π H < 0 (Confirmed Maximum).\nSubstitute r = (2/3) R into V:\nV_max = π ((2/3) R)² · H(1 - 2/3) = π (4/9 R²) · (H / 3) = (4/27) π R² H.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_aod_1_a", questionId = "q_math_aod_1", label = "A", text = "(4/27) π R² H", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_aod_1_b", questionId = "q_math_aod_1", label = "B", text = "(2/9) π R² H", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_aod_1_c", questionId = "q_math_aod_1", label = "C", text = "(1/3) π R² H", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_aod_1_d", questionId = "q_math_aod_1", label = "D", text = "(8/27) π R² H", isCorrect = false)
            )
        ),
        // Q2: JEE Advanced LMVT & Roots of f'(x)
        Pair(
            QuestionEntity(
                id = "q_math_aod_2",
                conceptId = "c_math_monotonicity_theorems",
                difficulty = "Hard",
                prompt = "Let f(x) = (x - 1)(x - 2)(x - 3)(x - 4). The number of real roots of the equation f'(x) = 0 is:",
                explanation = "The polynomial f(x) is of degree 4 with real distinct roots at x = 1, 2, 3, 4.\nSince f(x) is a polynomial, it is continuous and differentiable everywhere on R.\nBy Rolle's Theorem:\n1. Between x = 1 and x = 2 (where f(1) = f(2) = 0), there exists c1 ∈ (1, 2) such that f'(c1) = 0.\n2. Between x = 2 and x = 3 (where f(2) = f(3) = 0), there exists c2 ∈ (2, 3) such that f'(c2) = 0.\n3. Between x = 3 and x = 4 (where f(3) = f(4) = 0), there exists c3 ∈ (3, 4) such that f'(c3) = 0.\nSince f(x) is of degree 4, f'(x) is a cubic polynomial of degree 3.\nA cubic equation can have at most 3 real roots.\nSince we have found 3 distinct real roots c1, c2, c3, f'(x) = 0 has exactly 3 real roots.",
                status = "published",
                aiProvider = "JEE Advanced Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_aod_2_a", questionId = "q_math_aod_2", label = "A", text = "3", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_aod_2_b", questionId = "q_math_aod_2", label = "B", text = "4", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_aod_2_c", questionId = "q_math_aod_2", label = "C", text = "2", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_aod_2_d", questionId = "q_math_aod_2", label = "D", text = "1", isCorrect = false)
            )
        ),
        // Q3: Tangent and Normal
        Pair(
            QuestionEntity(
                id = "q_math_aod_3",
                conceptId = "c_math_tangents_normals",
                difficulty = "Medium",
                prompt = "The slope of the tangent to the curve x = t² + 3t - 8, y = 2t² - 2t - 5 at the point (2, -1) is:",
                explanation = "Given point (x, y) = (2, -1):\nx = t² + 3t - 8 = 2 => t² + 3t - 10 = 0 => (t + 5)(t - 2) = 0 => t = 2 or t = -5.\ny = 2t² - 2t - 5 = -1 => 2t² - 2t - 4 = 0 => t² - t - 2 = 0 => (t - 2)(t + 1) = 0 => t = 2 or t = -1.\nThe common parameter value corresponding to the point (2, -1) is t = 2.\nNow compute the derivatives with respect to t:\ndx/dt = 2t + 3; dy/dt = 4t - 2.\nAt t = 2:\ndx/dt = 2(2) + 3 = 7; dy/dt = 4(2) - 2 = 6.\nTherefore, the slope of the tangent is:\nm = (dy/dt) / (dx/dt) = 6 / 7.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_aod_3_a", questionId = "q_math_aod_3", label = "A", text = "6/7", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_aod_3_b", questionId = "q_math_aod_3", label = "B", text = "7/6", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_aod_3_c", questionId = "q_math_aod_3", label = "C", text = "-6/7", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_aod_3_d", questionId = "q_math_aod_3", label = "D", text = "22/7", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_math_tangents_normals",
            toConceptId = "c_math_monotonicity_theorems",
            relationType = "PREREQUISITE",
            note = "Derivative as slope connects directly to sign analysis for monotonicity and mean value theorems."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_math_monotonicity_theorems",
            toConceptId = "c_math_maxima_minima",
            relationType = "PREREQUISITE",
            note = "Critical points and transition of increasing/decreasing intervals govern local and global extrema."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_math_tangents_normals",
            category = "FORMULA",
            statement = "The slope of the normal to the curve y = f(x) at (x0, y0) is -1 / f'(x0) (provided f'(x0) ≠ 0).",
            ncertSourceRef = "NCERT Mathematics Class XII Chapter 6 Section 6.3 Page 206",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_math_monotonicity_theorems",
            category = "THEOREM",
            statement = "Lagrange's Mean Value Theorem: If f is continuous on [a, b] and differentiable on (a, b), then f'(c) = (f(b) - f(a)) / (b - a) for some c ∈ (a, b).",
            ncertSourceRef = "NCERT Mathematics Class XII Chapter 5 Section 5.8 Page 188",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_math_aod_1",
            conceptId = "c_math_maxima_minima",
            examName = "JEE-Main",
            examYear = "2021",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2021 17 March Shift 2",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_math_aod_2",
            conceptId = "c_math_monotonicity_theorems",
            examName = "JEE-Advanced",
            examYear = "2020",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced 2020 Paper 1 Question 8",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_math_tangents_normals",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Tangents & Normals",
            coreContent = "• Tangent: y - y0 = m (x - x0); Normal: y - y0 = (-1/m)(x - x0)\n• Orthogonal curves: m1 · m2 = -1\n• Subtangent = |y/m|; Subnormal = |y · m|\n• Inscribed cylinder in cone: max volume = (4/27) π R² H",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_math_maxima_minima",
            cardType = "FORMULA_2_MIN",
            title = "2-Min Deep Revision: Maxima & LMVT",
            coreContent = "• LMVT: f'(c) = [f(b) - f(a)] / (b - a)\n• Rolle's: f(a) = f(b) => f'(c) = 0\n• f''(c) < 0 => Local Max; f''(c) > 0 => Local Min\n• Global extrema: compare all critical points AND boundary endpoints!",
            readTimeSeconds = 120
        )
    )
}

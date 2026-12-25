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
 * JEE MATHEMATICS CHAPTER 8: INTEGRAL CALCULUS
 * Class XII — Official NTA JEE Main & JEE Advanced Syllabus
 * Sub-discipline: CALCULUS
 * ============================================================================
 */
object MathIntegralCalculusChapterData {

    const val CHAPTER_ID = "chap_math_integral_calculus"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_math_indefinite_integration",
            chapterId = CHAPTER_ID,
            name = "Indefinite Integration: Standard Forms, Substitution & By Parts",
            slug = "indefinite-integration-standard-forms-by-parts",
            difficulty = "Medium",
            prerequisites = emptyList(),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_math_definite_integrals_properties",
            chapterId = CHAPTER_ID,
            name = "Definite Integrals: Properties, King's Rule & Leibniz Differentiation",
            slug = "definite-integrals-properties-kings-rule-leibniz",
            difficulty = "Hard",
            prerequisites = listOf("c_math_indefinite_integration"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_math_area_bounded_curves",
            chapterId = CHAPTER_ID,
            name = "Area Bounded by Curves (Quadrature) & Definite Limit of Sum",
            slug = "area-bounded-curves-quadrature",
            difficulty = "Hard",
            prerequisites = listOf("c_math_definite_integrals_properties"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_math_indefinite_integration",
            conceptId = "c_math_indefinite_integration",
            version = 1,
            explanationSimple = "Indefinite integration is the anti-derivative operation: if d/dx [F(x)] = f(x), then ∫ f(x) dx = F(x) + C. Key methods include substitution (letting u = g(x) so du = g'(x) dx), integration by parts (∫ u v dx = u ∫ v dx - ∫ [u' (∫ v dx)] dx using the ILATE priority rule: Inverse, Logarithmic, Algebraic, Trigonometric, Exponential), and partial fractions.",
            explanationStandard = """1. Standard Integrals:
• ∫ x^n dx = x^(n+1)/(n+1) + C (n ≠ -1).
• ∫ (1/x) dx = ln|x| + C.
• ∫ e^(kx) dx = (1/k) e^(kx) + C; ∫ a^x dx = a^x / ln(a) + C.
• ∫ sin(kx) dx = (-1/k) cos(kx) + C; ∫ cos(kx) dx = (1/k) sin(kx) + C.
• ∫ sec²(x) dx = tan x + C; ∫ cosec²(x) dx = -cot x + C.
• ∫ sec x dx = ln|sec x + tan x| + C = ln|tan(π/4 + x/2)| + C.
• ∫ cosec x dx = ln|cosec x - cot x| + C = ln|tan(x/2)| + C.

2. Special Quadratic Forms:
• ∫ dx / (x² + a²) = (1/a) tan⁻¹(x/a) + C.
• ∫ dx / (x² - a²) = (1/(2a)) ln|(x - a)/(x + a)| + C.
• ∫ dx / (a² - x²) = (1/(2a)) ln|(a + x)/(a - x)| + C.
• ∫ dx / √(a² - x²) = sin⁻¹(x/a) + C.
• ∫ dx / √(x² + a²) = ln|x + √(x² + a²)| + C.
• ∫ dx / √(x² - a²) = ln|x + √(x² - a²)| + C.
• ∫ √(a² - x²) dx = (x/2) √(a² - x²) + (a²/2) sin⁻¹(x/a) + C.

3. Integration by Parts & Classic Exponential Form:
• ∫ e^x [f(x) + f'(x)] dx = e^x f(x) + C.
• ∫ [x f'(x) + f(x)] dx = x f(x) + C.""",
            explanationAdvanced = """Euler's Substitutions for Radicals:
For integrals of the form ∫ R(x, √(ax² + bx + c)) dx:
• If a > 0: Substitute √(ax² + bx + c) = ± √a x + t.
• If c > 0: Substitute √(ax² + bx + c) = x t ± √c.
• If roots are real (ax² + bx + c = a(x - α)(x - β)): Substitute √(ax² + bx + c) = t (x - α).
This rationalizes the integrand completely!""",
            analogy = "Integration by parts is like the product rule played in reverse: it trades a difficult integral for an easier one by transferring the differentiation burden from u onto v.",
            examples = listOf(
                "Evaluate ∫ e^x [(1 + sin x) / (1 + cos x)] dx: (1 + sin x) / (2 cos²(x/2)) = (1/2) sec²(x/2) + tan(x/2). Notice that if f(x) = tan(x/2), then f'(x) = (1/2) sec²(x/2). The integral is ∫ e^x [tan(x/2) + f'(x)] dx = e^x tan(x/2) + C.",
                "Evaluate ∫ dx / (x² - 9): Here a = 3. Using formula: (1 / (2 × 3)) ln|(x - 3)/(x + 3)| + C = (1/6) ln|(x - 3)/(x + 3)| + C."
            ),
            keyPoints = listOf(
                "∫ e^x [f(x) + f'(x)] dx = e^x f(x) + C.",
                "ILATE determines the choice of first function u in integration by parts.",
                "∫ dx / (x² + a²) = (1/a) tan⁻¹(x/a) + C.",
                "Always add the arbitrary constant of integration + C."
            ),
            commonMistakes = listOf(
                "Omitting the factor of 1/a when using ∫ dx / (x² + a²) = (1/a) tan⁻¹(x/a).",
                "Forgetting the absolute value signs inside logarithms (ln|x|)."
            ),
            misconceptions = listOf(
                "Misconception: Two different anti-derivatives must have identical algebraic expressions. Reality: They can differ by an arbitrary constant C (e.g. -cos² x and sin² x differ by constant 1)."
            ),
            visualSpec = """{"type":"indefinite_integral","family_of_curves":"Parallel curves shifted vertically by constant C"}""",
            sourceNotes = "NCERT Mathematics Class XII Chapter 7 Sections 7.1-7.6; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        ),
        ConceptContentEntity(
            id = "cc_math_definite_integrals_properties",
            conceptId = "c_math_definite_integrals_properties",
            version = 1,
            explanationSimple = "A definite integral ∫_a^b f(x) dx represents the net signed area under y = f(x) between x = a and x = b. By the Fundamental Theorem of Calculus: ∫_a^b f(x) dx = F(b) - F(a). The most celebrated property in JEE is King's Rule: ∫_a^b f(x) dx = ∫_a^b f(a + b - x) dx. Adding the original integral to the transformed integral often eliminates complicated integrands entirely.",
            explanationStandard = """1. Master Properties of Definite Integrals:
• P0: ∫_a^b f(x) dx = ∫_a^b f(t) dt (Dummy variable invariance).
• P1: ∫_a^b f(x) dx = - ∫_b^a f(x) dx.
• P2: ∫_a^b f(x) dx = ∫_a^c f(x) dx + ∫_c^b f(x) dx.
• P3: ∫_0^a f(x) dx = ∫_0^a f(a - x) dx.
• P4 (King's Rule): ∫_a^b f(x) dx = ∫_a^b f(a + b - x) dx.
• P5 (Even / Odd Symmetry):
  ∫_(-a)^a f(x) dx = 2 ∫_0^a f(x) dx (if f(-x) = f(x), even).
  ∫_(-a)^a f(x) dx = 0 (if f(-x) = -f(x), odd).
• P6: ∫_0^(2a) f(x) dx = 2 ∫_0^a f(x) dx (if f(2a - x) = f(x)), and 0 (if f(2a - x) = -f(x)).
• P7 (Periodic Functions with period T):
  ∫_0^(nT) f(x) dx = n ∫_0^T f(x) dx.
  ∫_a^(a + nT) f(x) dx = n ∫_0^T f(x) dx (independent of lower limit a).

2. Leibniz Integral Rule (Differentiation under Integral Sign):
• d/dx [ ∫_(u(x))^(v(x)) f(t) dt ] = f(v(x)) · v'(x) - f(u(x)) · u'(x).
• If integrand depends on x:
  d/dx [ ∫_(u(x))^(v(x)) f(x, t) dt ] = f(x, v(x)) · v'(x) - f(x, u(x)) · u'(x) + ∫_(u(x))^(v(x)) (∂f/∂x) dt.""",
            explanationAdvanced = """Wallis' Integrals:
For I_n = ∫_0^(π/2) sin^n x dx = ∫_0^(π/2) cos^n x dx:
• If n is even: I_n = ((n - 1)/n) · ((n - 3)/(n - 2)) · ... · (1/2) · (π/2).
• If n is odd: I_n = ((n - 1)/n) · ((n - 3)/(n - 2)) · ... · (2/3) · 1.
For ∫_0^(π/2) sin^m x cos^n x dx: Use Gamma functions: Γ((m+1)/2) Γ((n+1)/2) / (2 Γ((m+n+2)/2)).""",
            analogy = "King's property is like viewing a symmetrical stained glass window from left to right vs right to left: the total light passing through (integral area) is identical, but adding both views cancels out asymmetric glare.",
            examples = listOf(
                "King's Rule classic: Evaluate I = ∫_0^(π/2) (√sin x) / (√sin x + √cos x) dx: By P4: I = ∫_0^(π/2) (√cos x) / (√cos x + √sin x) dx. Adding both: 2I = ∫_0^(π/2) 1 dx = π/2 => I = π/4.",
                "Leibniz differentiation: If ∫_0^x f(t) dt = x² + x, find f(2): Differentiating both sides with respect to x by Leibniz rule: f(x) · (1) - 0 = 2x + 1 => f(x) = 2x + 1. At x = 2: f(2) = 2(2) + 1 = 5."
            ),
            keyPoints = listOf(
                "King's Property: ∫_a^b f(x) dx = ∫_a^b f(a + b - x) dx.",
                "Odd function on [-a, a] integrates to strictly 0.",
                "Leibniz: d/dx ∫_u^v f(t) dt = f(v) v' - f(u) u'.",
                "Periodic function: ∫_0^(nT) f(x) dx = n ∫_0^T f(x) dx."
            ),
            commonMistakes = listOf(
                "Forgetting to multiply by the derivative of the limit functions (v'(x) and u'(x)) when applying Leibniz rule.",
                "Applying odd/even property on interval [0, a] instead of symmetric interval [-a, a]."
            ),
            misconceptions = listOf(
                "Misconception: King's rule only works when lower limit is 0. Reality: It works for ANY limits: replace x with (a + b - x)."
            ),
            visualSpec = """{"type":"definite_integral_area","a":"lower_bound","b":"upper_bound","area":"Signed area between curve and x-axis"}""",
            sourceNotes = "NCERT Mathematics Class XII Chapter 7 Section 7.8; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        ),
        ConceptContentEntity(
            id = "cc_math_area_bounded_curves",
            conceptId = "c_math_area_bounded_curves",
            version = 1,
            explanationSimple = "The area bounded by curve y = f(x), the x-axis, and vertical lines x = a and x = b is A = ∫_a^b |f(x)| dx. When computing the area enclosed between two intersecting curves y = f(x) and y = g(x), find their intersection points x = a and x = b, then integrate the difference: Area = ∫_a^b |f(x) - g(x)| dx. Choosing horizontal strips (integrating with respect to y: ∫ |x1 - x2| dy) often simplifies the calculation significantly.",
            explanationStandard = """1. Quadrature (Area Under & Between Curves):
• Area between y = f(x) and x-axis: A = ∫_a^b |f(x)| dx (must integrate positive and negative lobes separately).
• Area between two curves y = y_upper(x) and y = y_lower(x) from x = a to x = b:
  A = ∫_a^b [y_upper(x) - y_lower(x)] dx.
• Horizontal Strips (dy Integration):
  A = ∫_c^d [x_right(y) - x_left(y)] dy.
  Essential when curves are parabolas opening horizontally (e.g. y² = 4ax) or when expressing x as a function of y avoids piecewise splits.

2. Standard Enclosed Area Shortcuts (JEE Direct Application):
• Area enclosed between parabola y² = 4ax and x² = 4by:
  Area = (16 / 3) a b.
• Area enclosed between parabola y² = 4ax and line y = mx:
  Area = (8 / 3) (a² / m³).
• Area enclosed by ellipse x²/a² + y²/b² = 1:
  Area = π a b.

3. Definite Integral as Limit of a Sum:
• lim_(n->∞) Σ_(r=1)^n (1/n) f(r/n) = ∫_0^1 f(x) dx.
• Recipe: Replace r/n with x, replace 1/n with dx, and replace lim Σ with ∫_0^1.""",
            explanationAdvanced = """Area Enclosed by Loop of a Curve:
For loop curves like a y² = x²(a - x):
The curve intersects the x-axis at x = 0 (node) and x = a.
The loop exists on [0, a].
By symmetry: Area = 2 ∫_0^a y dx = 2 ∫_0^a (x/√(a)) √(a - x) dx = (8/15) a².""",
            analogy = "Computing area with vertical strips (dx) vs horizontal strips (dy) is like slicing a loaf of bread vertically into slices vs horizontally into layers: the total volume is identical, but one orientation might give far cleaner cuts.",
            examples = listOf(
                "Area between parabolas y² = 4x and x² = 4y: Here 4a = 4 => a = 1, and 4b = 4 => b = 1. Using shortcut: Area = (16/3) a b = (16/3)(1)(1) = 16/3.",
                "Limit of a sum: Evaluate lim_(n->∞) Σ_(r=1)^n 1 / (n + r): Rewrite as lim_(n->∞) (1/n) Σ_(r=1)^n 1 / (1 + r/n). This is the Riemann sum for ∫_0^1 1/(1 + x) dx = [ln(1 + x)]_0^1 = ln(2) - ln(1) = ln(2)."
            ),
            keyPoints = listOf(
                "Area between y_upper and y_lower: ∫ (y_upper - y_lower) dx.",
                "Parabola-parabola area (y² = 4ax, x² = 4by): 16ab / 3.",
                "Parabola-line area (y² = 4ax, y = mx): 8a² / (3m³).",
                "Limit of sum: lim (1/n) Σ f(r/n) = ∫_0^1 f(x) dx."
            ),
            commonMistakes = listOf(
                "Integrating ∫ f(x) dx directly when part of the curve is below the x-axis (negative area cancels positive area; must take absolute value |f(x)|).",
                "Using wrong integration bounds by failing to solve for points of intersection."
            ),
            misconceptions = listOf(
                "Misconception: The definite integral is identical to area. Reality: Definite integral is NET SIGNED area (can be negative or zero); geometric area is ALWAYS strictly non-negative."
            ),
            visualSpec = """{"type":"enclosed_area","curve1":"y_upper","curve2":"y_lower","intersection_points":["a","b"],"shaded_area":"Integral of difference"}""",
            sourceNotes = "NCERT Mathematics Class XII Chapter 8; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: Area between curves (JEE Main)
        Pair(
            QuestionEntity(
                id = "q_math_ic_1",
                conceptId = "c_math_area_bounded_curves",
                difficulty = "Medium",
                prompt = "The area (in square units) bounded by the parabola y² = 8x and the line y = 2x is:",
                explanation = "Find the points of intersection by setting y² = 8x and y = 2x:\n(2x)² = 8x => 4x² - 8x = 0 => 4x(x - 2) = 0 => x = 0 and x = 2.\nCorresponding y values: y = 0 and y = 4.\nFor x ∈ [0, 2], the parabola y = √(8x) lies above the line y = 2x.\nArea = ∫_0^2 [√(8x) - 2x] dx\n= 2√2 [ (x^(3/2)) / (3/2) ]_0^2 - [ x² ]_0^2\n= 2√2 · (2/3) · (2√2) - 4\n= (8/3) · 2 - 4 = 16/3 - 12/3 = 4/3.\n(Shortcut check: For y² = 4ax and y = mx: 4a = 8 => a = 2; m = 2. Area = (8/3)(a²/m³) = (8/3)(4 / 8) = 4/3 sq units).",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_ic_1_a", questionId = "q_math_ic_1", label = "A", text = "4/3", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_ic_1_b", questionId = "q_math_ic_1", label = "B", text = "8/3", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_ic_1_c", questionId = "q_math_ic_1", label = "C", text = "2/3", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_ic_1_d", questionId = "q_math_ic_1", label = "D", text = "16/3", isCorrect = false)
            )
        ),
        // Q2: JEE Advanced King's Rule & Leibniz
        Pair(
            QuestionEntity(
                id = "q_math_ic_2",
                conceptId = "c_math_definite_integrals_properties",
                difficulty = "Hard",
                prompt = "The value of the definite integral I = ∫_0^π (x · sin x) / (1 + cos² x) dx is:",
                explanation = "Apply King's property: ∫_0^π f(x) dx = ∫_0^π f(π - x) dx:\nI = ∫_0^π ((π - x) · sin(π - x)) / (1 + cos²(π - x)) dx\nSince sin(π - x) = sin x and cos(π - x) = -cos x => cos²(π - x) = cos² x:\nI = ∫_0^π (π sin x - x sin x) / (1 + cos² x) dx\n= π ∫_0^π (sin x / (1 + cos² x)) dx - I.\nAdding I to both sides:\n2I = π ∫_0^π (sin x / (1 + cos² x)) dx.\nSubstitute u = cos x => du = -sin x dx.\nWhen x = 0, u = 1; when x = π, u = -1.\n2I = π ∫_1^(-1) (-du / (1 + u²)) = π ∫_(-1)^1 (du / (1 + u²))\n= π [tan⁻¹(u)]_(-1)^1 = π [tan⁻¹(1) - tan⁻¹(-1)] = π [π/4 - (-π/4)] = π (π/2) = π² / 2.\nTherefore, I = π² / 4.",
                status = "published",
                aiProvider = "JEE Advanced Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_ic_2_a", questionId = "q_math_ic_2", label = "A", text = "π² / 4", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_ic_2_b", questionId = "q_math_ic_2", label = "B", text = "π² / 2", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_ic_2_c", questionId = "q_math_ic_2", label = "C", text = "π / 4", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_ic_2_d", questionId = "q_math_ic_2", label = "D", text = "π²", isCorrect = false)
            )
        ),
        // Q3: Indefinite Integration e^x form
        Pair(
            QuestionEntity(
                id = "q_math_ic_3",
                conceptId = "c_math_indefinite_integration",
                difficulty = "Medium",
                prompt = "The integral ∫ e^(2x) · [ (1 + sin 2x) / (1 + cos 2x) ] dx is equal to:",
                explanation = "Let 2x = t => 2 dx = dt => dx = dt / 2.\nThe integral becomes: (1/2) ∫ e^t [ (1 + sin t) / (1 + cos t) ] dt.\nUsing half-angle formulas: 1 + cos t = 2 cos²(t/2) and sin t = 2 sin(t/2) cos(t/2):\n(1 + sin t) / (1 + cos t) = (1 / (2 cos²(t/2))) + (2 sin(t/2) cos(t/2) / (2 cos²(t/2)))\n= (1/2) sec²(t/2) + tan(t/2).\nNotice that if f(t) = tan(t/2), then f'(t) = (1/2) sec²(t/2).\nThus the integrand is e^t [f(t) + f'(t)].\n(1/2) ∫ e^t [tan(t/2) + (1/2) sec²(t/2)] dt = (1/2) e^t tan(t/2) + C.\nSubstitute back t = 2x:\n= (1/2) e^(2x) tan(x) + C.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_ic_3_a", questionId = "q_math_ic_3", label = "A", text = "(1/2) e^(2x) tan x + C", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_ic_3_b", questionId = "q_math_ic_3", label = "B", text = "e^(2x) tan x + C", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_ic_3_c", questionId = "q_math_ic_3", label = "C", text = "(1/2) e^(2x) sec x + C", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_ic_3_d", questionId = "q_math_ic_3", label = "D", text = "e^(2x) cot x + C", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_math_indefinite_integration",
            toConceptId = "c_math_definite_integrals_properties",
            relationType = "PREREQUISITE",
            note = "Definite integrals apply anti-derivatives through the Fundamental Theorem of Calculus."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_math_definite_integrals_properties",
            toConceptId = "c_math_area_bounded_curves",
            relationType = "PREREQUISITE",
            note = "Quadrature calculates geometric areas using definite integrals of upper minus lower curves."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_math_definite_integrals_properties",
            category = "THEOREM",
            statement = "King's Property: ∫_a^b f(x) dx = ∫_a^b f(a + b - x) dx.",
            ncertSourceRef = "NCERT Mathematics Class XII Chapter 7 Section 7.8 Page 242",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_math_area_bounded_curves",
            category = "FORMULA",
            statement = "The area bounded by curves y = f(x) and y = g(x) between x = a and x = b is ∫_a^b |f(x) - g(x)| dx.",
            ncertSourceRef = "NCERT Mathematics Class XII Chapter 8 Section 8.2 Page 270",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_math_ic_1",
            conceptId = "c_math_area_bounded_curves",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2023 31 Jan Shift 1",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_math_ic_2",
            conceptId = "c_math_definite_integrals_properties",
            examName = "JEE-Advanced",
            examYear = "2019",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced 2019 Paper 1 Question 14",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_math_definite_integrals_properties",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Definite Integrals",
            coreContent = "• King's Rule: ∫_a^b f(x) dx = ∫_a^b f(a+b-x) dx\n• Leibniz: d/dx ∫_u^v f(t)dt = f(v)v' - f(u)u'\n• Odd function on [-a, a] integrates to 0\n• ∫ e^x [f(x) + f'(x)] dx = e^x f(x)",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_math_area_bounded_curves",
            cardType = "FORMULA_2_MIN",
            title = "2-Min Deep Revision: Enclosed Area Shortcuts",
            coreContent = "• Parabola-Parabola (y² = 4ax, x² = 4by): 16ab / 3\n• Parabola-Line (y² = 4ax, y = mx): 8a² / (3m³)\n• Ellipse x²/a² + y²/b² = 1: π a b\n• Riemann sum: lim (1/n) Σ f(r/n) = ∫_0^1 f(x) dx",
            readTimeSeconds = 120
        )
    )
}

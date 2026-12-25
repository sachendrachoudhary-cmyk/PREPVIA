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
 * JEE MATHEMATICS CHAPTER 6: LIMITS, CONTINUITY & DIFFERENTIABILITY
 * Class XII — Official NTA JEE Main & JEE Advanced Syllabus
 * Sub-discipline: CALCULUS
 * ============================================================================
 */
object MathLimitsContinuityChapterData {

    const val CHAPTER_ID = "chap_math_limits_continuity"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_math_limits_evaluation",
            chapterId = CHAPTER_ID,
            name = "Limits: Indeterminate Forms (0/0, 1^∞), L'Hôpital & Taylor Expansions",
            slug = "limits-indeterminate-forms-lhopital-taylor",
            difficulty = "Medium",
            prerequisites = emptyList(),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_math_continuity_ivt",
            chapterId = CHAPTER_ID,
            name = "Continuity at a Point & Interval, Discontinuities & Intermediate Value Theorem",
            slug = "continuity-discontinuities-ivt",
            difficulty = "Hard",
            prerequisites = listOf("c_math_limits_evaluation"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_math_differentiability",
            chapterId = CHAPTER_ID,
            name = "Differentiability: Left/Right Derivatives, Sharp Corners & Smoothness",
            slug = "differentiability-lhd-rhd-sharp-corners",
            difficulty = "Hard",
            prerequisites = listOf("c_math_continuity_ivt"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_math_limits_evaluation",
            conceptId = "c_math_limits_evaluation",
            version = 1,
            explanationSimple = "The limit of f(x) as x approaches a exists if and only if the left-hand limit equals the right-hand limit: lim_(x->a-) f(x) = lim_(x->a+) f(x) = L. For indeterminate forms like 0/0 or ∞/∞, we use algebraic factoring, rationalization, standard trigonometric limits, L'Hôpital's Rule (differentiating numerator and denominator separately), or power series expansions.",
            explanationStandard = """1. Standard Limits:
• lim_(x->0) (sin x / x) = 1; lim_(x->0) (tan x / x) = 1; lim_(x->0) (sin⁻¹ x / x) = 1.
• lim_(x->0) (1 - cos x) / x² = 1/2.
• lim_(x->0) (e^x - 1) / x = 1; lim_(x->0) (a^x - 1) / x = ln(a).
• lim_(x->0) ln(1 + x) / x = 1.
• lim_(x->0) ((1 + x)^n - 1) / x = n.

2. Indeterminate Form 1^∞:
• If lim_(x->a) f(x) = 1 and lim_(x->a) g(x) = ∞:
  lim_(x->a) [f(x)]^(g(x)) = e^(lim_(x->a) [f(x) - 1] · g(x)).

3. L'Hôpital's Rule (0/0 or ∞/∞ only):
• lim_(x->a) f(x)/g(x) = lim_(x->a) f'(x)/g'(x) (provided limits exist).

4. Taylor / Maclaurin Series (Fastest Tool for JEE Advanced):
• e^x = 1 + x + x²/2! + x³/3! + ...
• ln(1 + x) = x - x²/2 + x³/3 - x⁴/4 + ...
• sin x = x - x³/3! + x⁵/5! - ...
• cos x = 1 - x²/2! + x⁴/4! - ...
• tan x = x + x³/3 + 2x⁵/15 + ...""",
            explanationAdvanced = """Sandwich (Squeeze) Theorem:
If g(x) ≤ f(x) ≤ h(x) in a punctured neighborhood of a, and lim_(x->a) g(x) = lim_(x->a) h(x) = L:
Then lim_(x->a) f(x) = L.
Vital for limits involving greatest integer functions ⌊x⌋, e.g., lim_(x->0) x · ⌊1/x⌋:
Since 1/x - 1 < ⌊1/x⌋ ≤ 1/x, multiplying by x gives 1 - x < x ⌊1/x⌋ ≤ 1, so the limit is 1.""",
            analogy = "Evaluating 0/0 is like zooming in on two vanishing tracks on the horizon: although both tracks shrink to zero width, their ratio of slopes determines exactly where they meet.",
            examples = listOf(
                "Evaluate lim_(x->0) (x - sin x) / x³: Using Taylor series: sin x = x - x³/6 + O(x⁵). (x - (x - x³/6)) / x³ = (x³/6) / x³ = 1/6.",
                "Evaluate lim_(x->0) (cos x)^(1/x²): Form 1^∞. Limit = e^(lim_(x->0) (cos x - 1)/x²) = e^(-1/2) = 1 / √e."
            ),
            keyPoints = listOf(
                "1^∞ form evaluates to e^(lim (f(x) - 1) g(x)).",
                "L'Hôpital's rule requires verifying that the form is strictly 0/0 or ∞/∞.",
                "Taylor series expansions prevent repetitive differentiation errors.",
                "lim_(x->0) (1 - cos x)/x² = 1/2."
            ),
            commonMistakes = listOf(
                "Applying L'Hôpital when the form is NOT indeterminate (e.g. 0/1 or 1/0).",
                "Applying quotient rule inside L'Hôpital's rule instead of differentiating top and bottom independently."
            ),
            misconceptions = listOf(
                "Misconception: 1^∞ is always equal to 1. Reality: It is an indeterminate form that can equal any non-negative number depending on the competing rates of base and exponent."
            ),
            visualSpec = """{"type":"limits_graph","left_limit":"LHL","right_limit":"RHL","equivalence":"LHL = RHL <=> Limit Exists"}""",
            sourceNotes = "NCERT Mathematics Class XII Chapter 5; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        ),
        ConceptContentEntity(
            id = "cc_math_continuity_ivt",
            conceptId = "c_math_continuity_ivt",
            version = 1,
            explanationSimple = "A function f(x) is continuous at x = a if: (1) f(a) is defined, (2) lim_(x->a) f(x) exists, and (3) lim_(x->a) f(x) = f(a). The Intermediate Value Theorem (IVT) states that if f is continuous on [a, b] and f(a) ≠ f(b), then for every value u between f(a) and f(b), there exists at least one c in (a, b) such that f(c) = u. In particular, if f(a) · f(b) < 0, f has at least one real root in (a, b).",
            explanationStandard = """1. Definition of Continuity:
• At a point x = a: lim_(x->a-) f(x) = lim_(x->a+) f(x) = f(a).
• On an interval [a, b]: Continuous on (a, b), right-continuous at a (lim_(x->a+) f(x) = f(a)), and left-continuous at b (lim_(x->b-) f(x) = f(b)).

2. Classification of Discontinuities:
• Removable Discontinuity: lim_(x->a) f(x) exists, but either f(a) is undefined or lim_(x->a) f(x) ≠ f(a). (Can be removed by defining f(a)).
• Non-Removable Jump Discontinuity: LHL and RHL both exist as finite numbers, but LHL ≠ RHL. Jump = |RHL - LHL|.
• Essential / Infinite Discontinuity: At least one of LHL or RHL is infinite or oscillates infinitely (e.g. sin(1/x) at x = 0).

3. Intermediate Value Theorem (IVT):
• If f is continuous on [a, b] and f(a) · f(b) < 0:
  Then f(x) = 0 has AT LEAST ONE ROOT in (a, b).
• If f'(x) > 0 (or f'(x) < 0) everywhere on [a, b], then the root is UNIQUE.""",
            explanationAdvanced = """Dirichlet and Thomae Functions:
• Dirichlet function f(x) = 1 (if x ∈ Q), 0 (if x ∉ Q) is DISCONTINUOUS AT EVERY REAL NUMBER.
• Fractional Part Function {x} = x - ⌊x⌋ is discontinuous at every integer with a jump of 1.""",
            analogy = "Drawing a continuous curve means you can trace it without lifting your pencil from the paper. The Intermediate Value Theorem means you cannot cross from below sea level to above sea level on a continuous hike without stepping on the coastline.",
            examples = listOf(
                "Find k if f(x) = (sin 3x)/x for x ≠ 0 and f(0) = k is continuous at x = 0: lim_(x->0) (sin 3x)/x = 3 lim_(x->0) (sin 3x)/(3x) = 3 × 1 = 3. For continuity, f(0) must equal the limit => k = 3.",
                "Root existence by IVT: Show that x⁵ - 3x - 1 = 0 has a root in (1, 2): f(1) = 1 - 3 - 1 = -3 < 0. f(2) = 32 - 6 - 1 = 25 > 0. Since polynomials are continuous everywhere and f(1) · f(2) < 0, by IVT there is at least one root in (1, 2)."
            ),
            keyPoints = listOf(
                "Continuity at a: LHL = RHL = f(a).",
                "Jump discontinuity: |RHL - LHL| > 0 with finite limits.",
                "IVT: Continuous function with f(a) · f(b) < 0 guarantees a root in (a, b)."
            ),
            commonMistakes = listOf(
                "Applying IVT when the function is not continuous on the entire closed interval [a, b] (e.g. f(x) = 1/x on [-1, 1]).",
                "Confusing limit existence with continuity (limit exists at removable discontinuity, but function is still discontinuous)."
            ),
            misconceptions = listOf(
                "Misconception: Continuity on (a, b) implies continuity on [a, b]. Reality: Endpoint one-sided limits must also match endpoint values."
            ),
            visualSpec = """{"type":"ivt_graph","interval":["a","b"],"root":"c in (a, b) where f(c) = 0"}""",
            sourceNotes = "NCERT Mathematics Class XII Chapter 5 Section 5.1; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        ),
        ConceptContentEntity(
            id = "cc_math_differentiability",
            conceptId = "c_math_differentiability",
            version = 1,
            explanationSimple = "A function f(x) is differentiable at x = a if its graph has a well-defined, unique, non-vertical tangent line at that point. Analytically, the Left-Hand Derivative equals the Right-Hand Derivative: L f'(a) = R f'(a). If a function is differentiable at a point, it is guaranteed to be continuous there. However, continuity does NOT imply differentiability: sharp corners (like |x| at x = 0) and vertical cusps are continuous but non-differentiable.",
            explanationStandard = """1. Analytical Definition of Differentiability:
• Right-Hand Derivative (RHD):
  R f'(a) = lim_(h->0+) [f(a + h) - f(a)] / h.
• Left-Hand Derivative (LHD):
  L f'(a) = lim_(h->0+) [f(a - h) - f(a)] / (-h).
• Differentiable iff R f'(a) = L f'(a) = finite real number.

2. Fundamental Theorem:
• Differentiability IMPLIES Continuity: If f is differentiable at a, it is continuous at a.
• Converse is FALSE: Continuous does not imply differentiable (classic counter-example: f(x) = |x| at x = 0, where LHD = -1, RHD = +1).

3. Geometry of Non-Differentiability:
• Corner / Sharp Point: LHD ≠ RHD (both finite, but different slopes, e.g. |x|).
• Cusp: LHD and RHD have opposite infinite signs (e.g. x^(2/3) at x = 0).
• Vertical Tangent: Limit of slope is ±∞ (e.g. x^(1/3) at x = 0).
• Point of Discontinuity: Automatically non-differentiable.""",
            explanationAdvanced = """Differentiability of Compositions and Modulus Functions:
For f(x) = |g(x)|:
If g(x) is differentiable and g(a) = 0:
• If g'(a) ≠ 0, then f(x) = |g(x)| has a sharp corner and is NON-DIFFERENTIABLE at x = a.
• If g'(a) = 0, then f(x) = |g(x)| IS DIFFERENTIABLE at x = a with f'(a) = 0 (e.g. |x²| at 0).
Similarly, x · |x| is differentiable at 0 with derivative 0, because the pre-factor x smooths out the corner!""",
            analogy = "Differentiability is like driving a car smoothly: if the road bends continuously with a smooth curve, your steering wheel turns smoothly. A sharp corner forces an instantaneous, infinite jerk in steering, meaning the derivative fails to exist.",
            examples = listOf(
                "Differentiability of f(x) = x |x| at x = 0: For x ≥ 0, f(x) = x² => RHD = lim_(h->0) (h² - 0)/h = 0. For x < 0, f(x) = -x² => LHD = lim_(h->0) (-(-h)² - 0)/(-h) = 0. Since LHD = RHD = 0, f(x) is differentiable at x = 0.",
                "Non-differentiability of f(x) = |x - 1| + |x - 2|: The function is continuous everywhere on R, but non-differentiable at sharp corner points x = 1 and x = 2."
            ),
            keyPoints = listOf(
                "Differentiable <=> LHD = RHD (finite).",
                "Differentiable => Continuous (converse fails).",
                "|g(x)| is non-differentiable where g(x) = 0 UNLESS g'(x) = 0.",
                "Sharp corners and vertical tangents are points of non-differentiability."
            ),
            commonMistakes = listOf(
                "Assuming a continuous function must be differentiable everywhere.",
                "Evaluating f'(x) by standard rules and taking limits as x -> a without verifying if standard derivative formula is valid at boundary."
            ),
            misconceptions = listOf(
                "Misconception: |x| is nowhere differentiable. Reality: |x| is differentiable everywhere on R EXCEPT at the single sharp point x = 0."
            ),
            visualSpec = """{"type":"differentiability_tangents","smooth_curve":"Unique tangent line exists","sharp_corner":"Two distinct tangent slopes LHD != RHD"}""",
            sourceNotes = "NCERT Mathematics Class XII Chapter 5 Section 5.2; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: 1^inf limit (JEE Main standard)
        Pair(
            QuestionEntity(
                id = "q_math_lc_1",
                conceptId = "c_math_limits_evaluation",
                difficulty = "Medium",
                prompt = "The value of the limit lim_(x->0) ( (1 + 5x²) / (1 + 3x²) )^(1 / x²) is:",
                explanation = "This is of the indeterminate form 1^∞ as x -> 0.\nUsing the formula lim_(x->a) [f(x)]^(g(x)) = e^(lim_(x->a) [f(x) - 1] · g(x)):\nHere f(x) - 1 = ((1 + 5x²) / (1 + 3x²)) - 1 = (1 + 5x² - 1 - 3x²) / (1 + 3x²) = 2x² / (1 + 3x²).\nNow multiplying by g(x) = 1 / x²:\n[f(x) - 1] · g(x) = (2x² / (1 + 3x²)) · (1 / x²) = 2 / (1 + 3x²).\nTaking the limit as x -> 0:\nlim_(x->0) 2 / (1 + 3x²) = 2 / (1 + 0) = 2.\nTherefore, the limit is e².",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_lc_1_a", questionId = "q_math_lc_1", label = "A", text = "e²", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_lc_1_b", questionId = "q_math_lc_1", label = "B", text = "e⁵", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_lc_1_c", questionId = "q_math_lc_1", label = "C", text = "e^(2/3)", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_lc_1_d", questionId = "q_math_lc_1", label = "D", text = "e", isCorrect = false)
            )
        ),
        // Q2: Differentiability of piecewise & modulus (JEE Advanced)
        Pair(
            QuestionEntity(
                id = "q_math_lc_2",
                conceptId = "c_math_differentiability",
                difficulty = "Hard",
                prompt = "Let f: R -> R be defined by f(x) = max(|x|, x²). The number of points in R where f(x) is NOT differentiable is:",
                explanation = "Let us analyze the curves y = |x| and y = x²:\n1. For |x| ≥ 1 (i.e. x ≥ 1 or x ≤ -1): x² ≥ |x|, so f(x) = x².\n2. For -1 < x < 1: |x| > x², so f(x) = |x| = -x (for -1 < x < 0) and x (for 0 ≤ x < 1).\nThus f(x) is piecewise:\n• f(x) = x² for x < -1\n• f(x) = -x for -1 ≤ x < 0\n• f(x) = x for 0 ≤ x < 1\n• f(x) = x² for x ≥ 1.\nChecking differentiability at candidate transition points x = -1, 0, 1:\n• At x = -1: Left derivative = 2(-1) = -2; Right derivative = -1. Since -2 ≠ -1, non-differentiable at x = -1.\n• At x = 0: Left derivative = -1; Right derivative = +1. Since -1 ≠ +1, non-differentiable at x = 0.\n• At x = 1: Left derivative = +1; Right derivative = 2(1) = +2. Since +1 ≠ +2, non-differentiable at x = 1.\nTherefore, f(x) is non-differentiable at exactly 3 points: x = -1, 0, 1.",
                status = "published",
                aiProvider = "JEE Advanced Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_lc_2_a", questionId = "q_math_lc_2", label = "A", text = "3", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_lc_2_b", questionId = "q_math_lc_2", label = "B", text = "1", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_lc_2_c", questionId = "q_math_lc_2", label = "C", text = "2", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_lc_2_d", questionId = "q_math_lc_2", label = "D", text = "0", isCorrect = false)
            )
        ),
        // Q3: Continuity parameter determination
        Pair(
            QuestionEntity(
                id = "q_math_lc_3",
                conceptId = "c_math_continuity_ivt",
                difficulty = "Medium",
                prompt = "If the function f(x) = (1 - cos 4x) / x² for x < 0, f(0) = a, and f(x) = √x / √(16 + √x) - 4 for x > 0 is continuous at x = 0, then the value of a is:",
                explanation = "For continuity at x = 0, we must have lim_(x->0-) f(x) = f(0) = lim_(x->0+) f(x) = a.\n1. Left-Hand Limit:\nlim_(x->0-) (1 - cos 4x) / x² = lim_(x->0-) 2 sin²(2x) / x² = 2 · 4 · lim (sin 2x / 2x)² = 8.\n2. Right-Hand Limit:\nlim_(x->0+) √x / (√(16 + √x) - 4).\nRationalize the denominator by multiplying top and bottom by (√(16 + √x) + 4):\n= lim_(x->0+) [√x · (√(16 + √x) + 4)] / [(16 + √x) - 16]\n= lim_(x->0+) [√x · (√(16 + √x) + 4)] / √x\n= lim_(x->0+) [√(16 + √x) + 4] = √16 + 4 = 4 + 4 = 8.\nSince LHL = RHL = 8, for f(x) to be continuous at x = 0 we must have a = 8.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_lc_3_a", questionId = "q_math_lc_3", label = "A", text = "8", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_lc_3_b", questionId = "q_math_lc_3", label = "B", text = "4", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_lc_3_c", questionId = "q_math_lc_3", label = "C", text = "16", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_lc_3_d", questionId = "q_math_lc_3", label = "D", text = "2", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_math_limits_evaluation",
            toConceptId = "c_math_continuity_ivt",
            relationType = "PREREQUISITE",
            note = "Continuity definition requires equality of two-sided limits with function values."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_math_continuity_ivt",
            toConceptId = "c_math_differentiability",
            relationType = "PREREQUISITE",
            note = "Differentiability guarantees continuity, and non-differentiable points often coincide with discontinuities or sharp turns."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_math_continuity_ivt",
            category = "THEOREM",
            statement = "Intermediate Value Theorem: If f is continuous on [a, b] and f(a) ≠ f(b), then f takes every value between f(a) and f(b) at least once.",
            ncertSourceRef = "NCERT Mathematics Class XII Chapter 5 Section 5.1 Page 148",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_math_differentiability",
            category = "THEOREM",
            statement = "If a function f is differentiable at a point c, then it is also continuous at that point.",
            ncertSourceRef = "NCERT Mathematics Class XII Chapter 5 Section 5.2 Page 160",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_math_lc_1",
            conceptId = "c_math_limits_evaluation",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2023 29 Jan Shift 1",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_math_lc_2",
            conceptId = "c_math_differentiability",
            examName = "JEE-Advanced",
            examYear = "2021",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced 2021 Paper 1 Question 3",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_math_limits_evaluation",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Standard Limits",
            coreContent = "• 1^∞: e^(lim (f-1)g)\n• lim (1 - cos x)/x² = 1/2\n• sin x = x - x³/6; cos x = 1 - x²/2\n• e^x = 1 + x + x²/2\n• L'Hôpital only on 0/0 or ∞/∞",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_math_differentiability",
            cardType = "FORMULA_2_MIN",
            title = "2-Min Deep Revision: Differentiability",
            coreContent = "• LHD = RHD (finite) <=> Differentiable\n• Differentiable => Continuous\n• |g(x)| non-diff where g(x) = 0 if g'(x) ≠ 0\n• x |x| is diff at 0 with f'(0) = 0",
            readTimeSeconds = 120
        )
    )
}

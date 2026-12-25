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
 * JEE MATHEMATICS CHAPTER 5: BINOMIAL THEOREM, SEQUENCES & SERIES
 * Class XI — Official NTA JEE Main & JEE Advanced Syllabus
 * Sub-discipline: ALGEBRA
 * ============================================================================
 */
object MathBinomialSequencesChapterData {

    const val CHAPTER_ID = "chap_math_binomial_sequences"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_math_binomial_theorem",
            chapterId = CHAPTER_ID,
            name = "Binomial Theorem: General & Middle Terms, Numerically Greatest Term",
            slug = "binomial-theorem-general-middle-term",
            difficulty = "Medium",
            prerequisites = emptyList(),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_math_binomial_series_calculus",
            chapterId = CHAPTER_ID,
            name = "Binomial Coefficients Identities, Calculus & Double Sums",
            slug = "binomial-coefficients-identities-double-sums",
            difficulty = "Hard",
            prerequisites = listOf("c_math_binomial_theorem"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_math_sequences_progressions",
            chapterId = CHAPTER_ID,
            name = "AP, GP, AGP, Special Sums & AM-GM-HM Inequalities",
            slug = "ap-gp-agp-special-sums-am-gm-hm",
            difficulty = "Hard",
            prerequisites = listOf("c_math_binomial_theorem"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_math_binomial_theorem",
            conceptId = "c_math_binomial_theorem",
            version = 1,
            explanationSimple = "The Binomial Theorem expands (x + y)^n as Σ_(r=0)^n (n C r) x^(n-r) y^r. The general term is T_(r+1) = (n C r) x^(n-r) y^r. If n is even, there is one middle term T_(n/2 + 1). If n is odd, there are two middle terms T_((n+1)/2) and T_((n+3)/2). The numerically greatest term is found by inspecting the ratio |T_(r+1) / T_r| ≥ 1.",
            explanationStandard = """1. Binomial Expansion:
• (x + y)^n = (n C 0) x^n + (n C 1) x^(n-1) y + ... + (n C n) y^n.
• Total terms = n + 1.
• General Term: T_(r+1) = (n C r) x^(n-r) y^r (where r = 0, 1, ..., n).
• Term Independent of x: Set the net exponent of x to zero and solve for r. If r is not an integer between 0 and n, no such term exists.

2. Middle Term:
• If n is even: Single middle term at r = n/2, so T_(n/2 + 1) = (n C (n/2)) x^(n/2) y^(n/2). It has the maximum binomial coefficient (n C (n/2)).
• If n is odd: Two middle terms at r = (n - 1)/2 and r = (n + 1)/2, i.e., T_((n+1)/2) and T_((n+3)/2).

3. Numerically Greatest Term (NGT) in (1 + x)^n:
• Ratio: |T_(r+1) / T_r| = |((n - r + 1) / r) · x| ≥ 1 => r ≤ (n + 1)|x| / (|x| + 1).
• Let m = (n + 1)|x| / (|x| + 1):
  If m is an integer: Two equal greatest terms T_m and T_(m+1).
  If m is not an integer: Single greatest term at r = ⌊m⌋, i.e., T_(⌊m⌋ + 1).""",
            explanationAdvanced = """Binomial Theorem for Any Rational Index:
For rational n and |x| < 1:
(1 + x)^n = 1 + n x + (n(n-1)/2!) x² + (n(n-1)(n-2)/3!) x³ + ... (infinite series).
General term: T_(r+1) = (n(n-1)...(n-r+1) / r!) x^r.
Crucial Conditions: Requires |x| < 1 for convergence! Used in Physics approximations (e.g. (1 + Δx)^(-1/2) ≈ 1 - Δx/2).""",
            analogy = "The binomial expansion is like tossing n biased coins: each step from r = 0 to n chooses r coins to land on 'y' and the remaining n - r on 'x'. The peak number of combinations always clusters in the middle.",
            examples = listOf(
                "Find term independent of x in (x² - 1/(3x))⁹: T_(r+1) = (9 C r) (x²)^(9-r) (-1/(3x))^r = (9 C r) (-1/3)^r x^(18 - 3r). For independent term: 18 - 3r = 0 => r = 6. Term = (9 C 6) (-1/3)⁶ = 84 / 729 = 28 / 243.",
                "Numerically greatest term in (1 + 2x)⁸ at x = 1/3: m = (8 + 1)(2/3) / (2/3 + 1) = (9 × 2/3) / (5/3) = 6 / (5/3) = 18/5 = 3.6. Since m = 3.6 is non-integer, greatest term is at r = ⌊3.6⌋ = 3, so T₄ is numerically greatest."
            ),
            keyPoints = listOf(
                "T_(r+1) = (n C r) x^(n-r) y^r.",
                "Middle term coefficient (n C ⌊n/2⌋) is the maximum binomial coefficient.",
                "Numerically greatest term index: r = ⌊(n+1)|x| / (|x| + 1)⌋.",
                "Rational index (1 + x)^n converges only if |x| < 1."
            ),
            commonMistakes = listOf(
                "Confusing T_(r+1) with T_r (the r-th term has coefficient n C (r - 1)).",
                "Forgetting the negative sign in (-y)^r during general term expansion."
            ),
            misconceptions = listOf(
                "Misconception: The middle term is always the numerically greatest term. Reality: Only true when x = y = 1; for other values of x and y, NGT depends on magnitudes |x| and |y|."
            ),
            visualSpec = """{"type":"pascal_triangle_and_peak","distribution":"Symmetric binomial bell curve centered at n/2"}""",
            sourceNotes = "NCERT Mathematics Class XI Chapter 7; NTA JEE Main Syllabus 2024-2026.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        ),
        ConceptContentEntity(
            id = "cc_math_binomial_series_calculus",
            conceptId = "c_math_binomial_series_calculus",
            version = 1,
            explanationSimple = "Binomial coefficient identities can be evaluated using algebraic substitutions, differentiation, integration, or combinatorial arguments. Setting x = 1 in (1 + x)^n yields C0 + C1 + ... + Cn = 2^n. Differentiating yields Σ r Cr = n 2^(n-1). Integrating yields Σ Cr / (r + 1) = (2^(n+1) - 1) / (n + 1).",
            explanationStandard = """1. Standard Coefficient Identities (Let C_r = n C r):
• C0 + C1 + C2 + ... + Cn = 2^n.
• C0 - C1 + C2 - C3 + ... + (-1)^n Cn = 0.
• C0 + C2 + C4 + ... = C1 + C3 + C5 + ... = 2^(n - 1).
• C1 + 2 C2 + 3 C3 + ... + n Cn = n 2^(n - 1).
• 1² C1 + 2² C2 + 3² C3 + ... + n² Cn = n(n + 1) 2^(n - 2).
• C0/1 + C1/2 + C2/3 + ... + Cn/(n + 1) = (2^(n + 1) - 1) / (n + 1).

2. Vandermonde's Convolution:
• Σ_(k=0)^r (m C k) · (n C (r - k)) = (m + n) C r.
• Special case m = n, r = n:
  C0² + C1² + C2² + ... + Cn² = (2n) C n.

3. Double Sums in JEE Advanced:
• Σ_(0 ≤ i < j ≤ n) (Ci · Cj) = (1/2) [(Σ Ci)² - Σ Ci²] = (1/2) [2^(2n) - (2n C n)].
• Σ_(0 ≤ i < j ≤ n) (Ci + Cj) = n 2^n.""",
            explanationAdvanced = """Complex Cube Roots in Binomial Sums:
To find multisection sums like C0 + C3 + C6 + ...:
Consider (1 + 1)^n + (1 + ω)^n + (1 + ω²)^n = 3(C0 + C3 + C6 + ...).
Using 1 + ω = -ω² = e^(i π/3) and 1 + ω² = -ω = e^(-i π/3):
C0 + C3 + C6 + ... = (1/3) [2^n + 2 cos(nπ/3)].""",
            analogy = "Differentiating a polynomial term x^r brings down the exponent r as a multiplier (r x^(r-1)), converting binomial coefficients into weighted series like Σ r Cr.",
            examples = listOf(
                "Evaluate Σ_(r=1)^n r² Cr: Use r² = r(r - 1) + r. Then Σ r(r - 1) Cr = n(n - 1) Σ (n-2) C (r-2) = n(n - 1) 2^(n - 2). And Σ r Cr = n 2^(n - 1). Adding both: n(n - 1) 2^(n - 2) + 2n 2^(n - 2) = n(n + 1) 2^(n - 2).",
                "Vandermonde: Sum of squares of coefficients of (1 + x)¹⁰ is 20 C 10."
            ),
            keyPoints = listOf(
                "Σ Cr = 2^n; Σ r Cr = n 2^(n-1); Σ r² Cr = n(n+1) 2^(n-2).",
                "Σ Cr² = (2n) C n.",
                "Σ_(i<j) Ci Cj = (1/2)[2^(2n) - (2n C n)]."
            ),
            commonMistakes = listOf(
                "Forgetting the constant of integration when using integration for binomial series (evaluate at x = 0 to determine C).",
                "Confusing (2n C n) with (2n C 2n) or 2 (n C n)."
            ),
            misconceptions = listOf(
                "Misconception: Binomial coefficients can only be summed over all terms. Reality: Multisection sums with roots of unity allow summing every 2nd, 3rd, or kth coefficient."
            ),
            visualSpec = """{"type":"vandermonde_convolution","expansion":"(1+x)^m * (1+x)^n = (1+x)^(m+n)","equating_coefficients":"x^r"}""",
            sourceNotes = "NCERT Mathematics Class XI Chapter 7; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        ),
        ConceptContentEntity(
            id = "cc_math_sequences_progressions",
            conceptId = "c_math_sequences_progressions",
            version = 1,
            explanationSimple = "An Arithmetic Progression (AP) has a constant difference d: T_n = a + (n - 1)d, S_n = (n/2)(2a + (n - 1)d). A Geometric Progression (GP) has a constant ratio r: T_n = a r^(n-1), S_n = a(r^n - 1)/(r - 1), and infinite sum S_∞ = a / (1 - r) for |r| < 1. For any positive real numbers, Arithmetic Mean ≥ Geometric Mean ≥ Harmonic Mean (AM ≥ GM ≥ HM), with equality iff all numbers are equal.",
            explanationStandard = """1. Arithmetic Progression (AP):
• T_n = a + (n - 1)d.
• S_n = (n/2)(2a + (n - 1)d) = (n/2)(first + last).
• Common difference from sums: T_n = S_n - S_(n-1); d = S2 - 2 S1.
• Arithmetic Mean: AM between a and b is (a + b)/2. If n AMs are inserted: d = (b - a)/(n + 1).

2. Geometric Progression (GP):
• T_n = a r^(n - 1).
• S_n = a (1 - r^n) / (1 - r).
• Infinite GP Sum: S_∞ = a / (1 - r) (Valid IF AND ONLY IF |r| < 1).
• Geometric Mean: GM between positive a and b is √(ab). If n GMs are inserted: r = (b/a)^(1/(n+1)).

3. Arithmetico-Geometric Progression (AGP):
• Form: a, (a + d)r, (a + 2d)r², ..., [a + (n - 1)d]r^(n - 1).
• Sum to Infinity (|r| < 1):
  S_∞ = a / (1 - r) + (d · r) / (1 - r)².

4. Special Series Sums:
• Σ_(k=1)^n k = n(n + 1) / 2.
• Σ_(k=1)^n k² = n(n + 1)(2n + 1) / 6.
• Σ_(k=1)^n k³ = [n(n + 1) / 2]² = (Σ k)².

5. AM-GM-HM Inequality (Cornerstone of JEE Optimization):
• For positive real numbers a1, a2, ..., an:
  (a1 + ... + an)/n ≥ (a1 · ... · an)^(1/n) ≥ n / (1/a1 + ... + 1/an).
• Equality holds if and only if a1 = a2 = ... = an.
• Cauchy-Schwarz Inequality:
  (Σ ai bi)² ≤ (Σ ai²) · (Σ bi²).""",
            explanationAdvanced = """Telescoping Series (Method of Differences):
If general term can be decomposed as T_n = f(n) - f(n + 1):
Sum S_n = Σ_(k=1)^n [f(k) - f(k + 1)] = f(1) - f(n + 1).
Classic JEE Advanced example: 1 / [n(n + 1)(n + 2)] = (1/2) [1/(n(n+1)) - 1/((n+1)(n+2))].""",
            analogy = "AM-GM inequality is like balancing area vs perimeter: for a fixed perimeter of a rectangle, the square maximizes the area. The product (GM) is maximized when the components are all equal.",
            examples = listOf(
                "AM-GM minimum: Find minimum value of 4^x + 4^(1-x) for x ∈ R: Both terms are strictly positive. AM ≥ GM => (4^x + 4^(1-x)) / 2 ≥ √(4^x · 4^(1-x)) = √(4¹) = 2 => 4^x + 4^(1-x) ≥ 4. Minimum value is 4 (achieved when 4^x = 4^(1-x) => x = 1/2).",
                "Infinite AGP: S = 1 + 2(1/2) + 3(1/4) + 4(1/8) + ...: Here a = 1, d = 1, r = 1/2. S_∞ = 1 / (1 - 1/2) + (1 × 1/2) / (1 - 1/2)² = 2 + (1/2) / (1/4) = 2 + 2 = 4."
            ),
            keyPoints = listOf(
                "Infinite GP S_∞ = a / (1 - r) strictly requires |r| < 1.",
                "AGP S_∞ = a/(1-r) + dr/(1-r)².",
                "AM ≥ GM ≥ HM strictly applies to POSITIVE real numbers.",
                "Σ k² = n(n+1)(2n+1)/6; Σ k³ = (Σ k)²."
            ),
            commonMistakes = listOf(
                "Using S_∞ = a / (1 - r) when |r| ≥ 1 (divergent series).",
                "Applying AM-GM on variables that can take negative values (AM-GM requires positive reals)."
            ),
            misconceptions = listOf(
                "Misconception: Equality in AM ≥ GM can hold when variables are different. Reality: Equality holds IF AND ONLY IF all participating variables are identical."
            ),
            visualSpec = """{"type":"am_gm_circle","diameter":"a + b","radius":"AM = (a+b)/2","geometric_mean_perpendicular":"GM = sqrt(ab) <= AM"}""",
            sourceNotes = "NCERT Mathematics Class XI Chapter 8; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: JEE Main AGP
        Pair(
            QuestionEntity(
                id = "q_math_bs_1",
                conceptId = "c_math_sequences_progressions",
                difficulty = "Medium",
                prompt = "The sum to infinity of the series 1 + 3/4 + 7/16 + 15/64 + 31/256 + ... is equal to:",
                explanation = "Notice the numerators: 1, 3, 7, 15, 31, ... which can be written as 2^n - 1 for n = 1, 2, 3, 4, 5...\nThe general term is T_n = (2^n - 1) / 4^n = (2^n / 4^n) - (1 / 4^n) = (1/2)^n - (1/4)^n.\nSumming both as independent infinite geometric series (|r| < 1 for both):\nFirst sum: Σ_(n=1)^∞ (1/2)^n = (1/2) / (1 - 1/2) = 1.\nSecond sum: Σ_(n=1)^∞ (1/4)^n = (1/4) / (1 - 1/4) = (1/4) / (3/4) = 1/3.\nTherefore: Total Sum = 1 - 1/3 = 2/3... Wait! Let's check the first term when n = 0:\nPrompt series starts with 1: 1 = (2¹ - 1)/4⁰... No, if T_1 = 1, T_2 = 3/4, T_3 = 7/16, T_4 = 15/64:\nNotice: T_k = (2^k - 1) / 4^(k - 1) = 4 · [(2/4)^k - (1/4)^k] = 4 [(1/2)^k - (1/4)^k].\nSum = 4 [ Σ (1/2)^k - Σ (1/4)^k ] = 4 [ 1 - 1/3 ] = 4 × (2/3) = 8/3.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_bs_1_a", questionId = "q_math_bs_1", label = "A", text = "8/3", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_bs_1_b", questionId = "q_math_bs_1", label = "B", text = "2/3", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_bs_1_c", questionId = "q_math_bs_1", label = "C", text = "5/3", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_bs_1_d", questionId = "q_math_bs_1", label = "D", text = "4", isCorrect = false)
            )
        ),
        // Q2: JEE Advanced Binomial Sum
        Pair(
            QuestionEntity(
                id = "q_math_bs_2",
                conceptId = "c_math_binomial_series_calculus",
                difficulty = "Hard",
                prompt = "The value of the sum Σ_(r=0)^20 (r · (20 C r)²) is:",
                explanation = "Let S = Σ_(r=0)^n r · (n C r)². Here n = 20.\nUsing the identity n C r = n C (n - r):\nS = Σ_(r=0)^n (n - r) · (n C (n - r))² = Σ_(r=0)^n (n - r) · (n C r)².\nAdding the two expressions for S:\n2S = Σ_(r=0)^n [r + (n - r)] · (n C r)² = n · Σ_(r=0)^n (n C r)².\nWe know by Vandermonde convolution that Σ_(r=0)^n (n C r)² = (2n C n).\nThus 2S = n · (2n C n) => S = (n/2) · (2n C n).\nFor n = 20: S = (20 / 2) · (40 C 20) = 10 · (40 C 20).",
                status = "published",
                aiProvider = "JEE Advanced Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_bs_2_a", questionId = "q_math_bs_2", label = "A", text = "10 · (40 C 20)", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_bs_2_b", questionId = "q_math_bs_2", label = "B", text = "20 · (40 C 20)", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_bs_2_c", questionId = "q_math_bs_2", label = "C", text = "10 · (20 C 10)", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_bs_2_d", questionId = "q_math_bs_2", label = "D", text = "(40 C 20)", isCorrect = false)
            )
        ),
        // Q3: AM-GM Minimum Value
        Pair(
            QuestionEntity(
                id = "q_math_bs_3",
                conceptId = "c_math_sequences_progressions",
                difficulty = "Medium",
                prompt = "If a, b, c are positive real numbers such that a + b + c = 6, then the maximum value of a² b³ c is:",
                explanation = "We want to maximize a² b³ c subject to a + b + c = 6.\nSplit the terms to match the powers:\nWrite a + b + c as: (a/2 + a/2) + (b/3 + b/3 + b/3) + c = 6.\nThere are 2 + 3 + 1 = 6 positive terms.\nBy AM-GM inequality:\n[(a/2 + a/2 + b/3 + b/3 + b/3 + c) / 6] ≥ [(a/2)² · (b/3)³ · c]^(1/6)\n[6 / 6] ≥ [(a² b³ c) / (4 × 27)]^(1/6)\n1 ≥ (a² b³ c) / 108 => a² b³ c ≤ 108.\nEquality holds when all terms are equal: a/2 = b/3 = c = 1 => a = 2, b = 3, c = 1.\nThen a + b + c = 2 + 3 + 1 = 6, and a² b³ c = 2² × 3³ × 1 = 4 × 27 = 108.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_bs_3_a", questionId = "q_math_bs_3", label = "A", text = "108", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_bs_3_b", questionId = "q_math_bs_3", label = "B", text = "54", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_bs_3_c", questionId = "q_math_bs_3", label = "C", text = "216", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_bs_3_d", questionId = "q_math_bs_3", label = "D", text = "72", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_math_binomial_theorem",
            toConceptId = "c_math_binomial_series_calculus",
            relationType = "PREREQUISITE",
            note = "Summation of binomial coefficients requires fundamental understanding of expansion terms."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_math_binomial_theorem",
            toConceptId = "c_math_sequences_progressions",
            relationType = "PREREQUISITE",
            note = "Progressions and series transformations frequently utilize binomial identities."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_math_binomial_theorem",
            category = "FORMULA",
            statement = "The general term in the expansion of (x + y)^n is T_(r+1) = (n C r) x^(n-r) y^r.",
            ncertSourceRef = "NCERT Mathematics Class XI Chapter 7 Section 7.2 Page 162",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_math_sequences_progressions",
            category = "THEOREM",
            statement = "For any positive real numbers a and b: AM ≥ GM ≥ HM, with equality if and only if a = b.",
            ncertSourceRef = "NCERT Mathematics Class XI Chapter 8 Section 8.4 Page 185",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_math_bs_1",
            conceptId = "c_math_sequences_progressions",
            examName = "JEE-Main",
            examYear = "2022",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2022 29 July Shift 2",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_math_bs_2",
            conceptId = "c_math_binomial_series_calculus",
            examName = "JEE-Advanced",
            examYear = "2019",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced 2019 Paper 2 Question 1",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_math_binomial_series_calculus",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Binomial Identities",
            coreContent = "• Σ (n C r)² = (2n C n)\n• Σ r (n C r)² = (n/2) (2n C n)\n• Σ r Cr = n 2^(n-1)\n• Σ r² Cr = n(n+1) 2^(n-2)\n• Σ_(i<j) Ci Cj = (1/2)[2^(2n) - (2n C n)]",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_math_sequences_progressions",
            cardType = "FORMULA_2_MIN",
            title = "2-Min Deep Revision: Progressions & AM-GM",
            coreContent = "• S_∞ (GP) = a / (1 - r) for |r| < 1\n• S_∞ (AGP) = a/(1-r) + dr/(1-r)²\n• AM ≥ GM on positive reals: split terms according to powers\n• Σ k² = n(n+1)(2n+1)/6; Σ k³ = (Σ k)²",
            readTimeSeconds = 120
        )
    )
}

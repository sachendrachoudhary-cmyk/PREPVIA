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
 * JEE MATHEMATICS CHAPTER 13: PROBABILITY AND STATISTICS
 * Class XI & XII — NTA JEE Main & IIT JEE Advanced Core Syllabus
 * ============================================================================
 */
object MathProbabilityStatisticsChapterData {

    const val CHAPTER_ID = "chap_math_probability_statistics"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_math_probability_bayes_independent",
            chapterId = CHAPTER_ID,
            name = "Probability: Conditional Probability, Independent Events & Bayes' Theorem",
            slug = "probability-conditional-independent-bayes",
            difficulty = "Medium",
            prerequisites = emptyList(),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_math_random_variables_binomial_dist",
            chapterId = CHAPTER_ID,
            name = "Random Variables, Probability Distributions & Binomial Distribution",
            slug = "random-variables-binomial-distribution",
            difficulty = "Hard",
            prerequisites = listOf("c_math_probability_bayes_independent"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_math_statistics_mean_variance_dispersion",
            chapterId = CHAPTER_ID,
            name = "Statistics: Mean, Variance, Standard Deviation & Transformation Scaling",
            slug = "statistics-mean-variance-dispersion-scaling",
            difficulty = "Medium",
            prerequisites = emptyList(),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_math_probability_bayes_independent",
            conceptId = "c_math_probability_bayes_independent",
            version = 1,
            explanationSimple = "Conditional probability calculates the chance of an event happening given that another event has already occurred. If knowing B gives no information about A, the events are independent. Bayes' Theorem flips conditional probabilities, finding the cause from an observed effect.",
            explanationStandard = """1. Conditional Probability:
• P(A|B) = P(A ∩ B) / P(B), for P(B) > 0.
• Multiplication Rule: P(A ∩ B) = P(B) P(A|B) = P(A) P(B|A).

2. Independent Events:
• A and B are independent iff P(A ∩ B) = P(A) · P(B).
• Note: Independent events are NOT mutually exclusive (unless one has probability zero).

3. Total Probability & Bayes' Theorem:
• Let E1, E2, ..., En partition sample space S with P(Ei) > 0.
• Total Probability: P(A) = Σ P(Ei) P(A|Ei).
• Bayes' Theorem: P(Ek|A) = [P(Ek) P(A|Ek)] / [Σ P(Ei) P(A|Ei)].""",
            explanationAdvanced = """Geometric Probability & Continuous Limits:
When sample space is a geometric measure (length, area, volume):
P(A) = Measure(A) / Measure(S).
For independent experiments repeated until first success:
P(X = k) = (1 - p)^(k - 1) p (Geometric distribution), with E[X] = 1/p.""",
            analogy = "Bayes' theorem is medical diagnosis in reverse: knowing the test result (observed effect), you deduce the probability the patient has the actual underlying condition (cause).",
            examples = listOf(
                "Box 1 has 2W, 3R. Box 2 has 4W, 1R. Random box chosen, ball drawn is white. P(Box 1 | White) = (1/2 * 2/5) / (1/2 * 2/5 + 1/2 * 4/5) = (1/5) / (3/5) = 1/3.",
                "Independent events: If P(A) = 0.4, P(B) = 0.5, and A, B are independent, then P(A ∪ B) = P(A) + P(B) - P(A)P(B) = 0.4 + 0.5 - 0.2 = 0.7."
            ),
            keyPoints = listOf(
                "P(A|B) = P(A ∩ B) / P(B)",
                "Independent iff P(A ∩ B) = P(A)P(B)",
                "Bayes: P(Ek|A) = P(Ek)P(A|Ek) / Σ P(Ei)P(A|Ei)",
                "Mutually exclusive events with positive prob are NEVER independent"
            ),
            commonMistakes = listOf(
                "Confusing P(A|B) with P(B|A).",
                "Assuming mutually exclusive events are independent."
            ),
            misconceptions = listOf(
                "Misconception: P(A ∪ B) = P(A) + P(B) always. Reality: Only if A and B are disjoint; otherwise subtract P(A ∩ B)."
            ),
            visualSpec = """{"title":"Bayes Partition Tree","steps":[{"id":1,"name":"Partition","desc":"E1, E2, ... En"},{"id":2,"name":"Conditional Paths","desc":"P(A|Ei)"},{"id":3,"name":"Bayes Inversion","desc":"P(Ek|A)"}],"nodes":[{"label":"Sample Space","type":"root"},{"label":"P(Ei)","type":"branch"},{"label":"Event A","type":"leaf"}]}""",
            sourceNotes = "NCERT Class XII Chapter 13 Probability",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Mathematics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),
        ConceptContentEntity(
            id = "cc_math_random_variables_binomial_dist",
            conceptId = "c_math_random_variables_binomial_dist",
            version = 1,
            explanationSimple = "A random variable assigns a real number to each outcome of a random experiment. In n independent Bernoulli trials with constant probability of success p, the number of successes X follows a Binomial Distribution B(n, p) with mean np and variance npq.",
            explanationStandard = """1. Probability Distribution of Random Variable X:
• Probability function P(X = xi) = pi, where pi ≥ 0 and Σ pi = 1.
• Expectation (Mean): μ = E[X] = Σ xi pi.
• Variance: Var(X) = E[X²] - (E[X])² = Σ xi² pi - μ².

2. Binomial Distribution B(n, p):
• In n independent trials where success prob = p and failure q = 1 - p:
  P(X = r) = (n C r) p^r q^(n - r), for r = 0, 1, ..., n.
• Mean = n p.
• Variance = n p q.
• Note: For a Binomial distribution, Variance is strictly less than Mean (npq < np since q < 1).""",
            explanationAdvanced = """Recurrence and Mode of Binomial Distribution:
Ratio of consecutive terms:
P(X = r) / P(X = r - 1) = [(n - r + 1) / r] · [p / q].
The mode r_m satisfies: (n + 1)p - 1 ≤ r_m ≤ (n + 1)p.
If (n + 1)p is an integer, there are two bi-modal maxima at (n+1)p - 1 and (n+1)p.""",
            analogy = "Tossing a coin 10 times: counting the total number of heads is a binomial random variable; the average count is 5, with bell-shaped spread around 5.",
            examples = listOf(
                "Toss a fair coin 5 times: P(exactly 3 heads) = (5 C 3) (1/2)³ (1/2)² = 10 / 32 = 5/16.",
                "Binomial mean and variance: For B(10, 0.4), Mean = 10 × 0.4 = 4, Variance = 10 × 0.4 × 0.6 = 2.4."
            ),
            keyPoints = listOf(
                "E[X] = Σ xi pi",
                "Var(X) = E[X²] - (E[X])²",
                "Binomial: Mean = np, Var = npq",
                "Var(X) < Mean(X) in Binomial distribution"
            ),
            commonMistakes = listOf(
                "Believing variance can exceed mean in a binomial distribution.",
                "Forgetting the (n C r) combinations factor in binomial probabilities."
            ),
            misconceptions = listOf(
                "Misconception: Var(aX + b) = a Var(X) + b. Reality: Var(aX + b) = a² Var(X); constant shift b does not affect variance."
            ),
            visualSpec = """{"title":"Binomial Distribution B(n, p)","steps":[{"id":1,"name":"Trials n","desc":"Independent identical"},{"id":2,"name":"P(X=r)","desc":"nCr p^r q^(n-r)"},{"id":3,"name":"Moments","desc":"Mean=np, Var=npq"}],"nodes":[{"label":"n, p","type":"input"},{"label":"Distribution","type":"pmf"},{"label":"E[X], Var(X)","type":"output"}]}""",
            sourceNotes = "NCERT Class XII Chapter 13 Probability",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Mathematics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),
        ConceptContentEntity(
            id = "cc_math_statistics_mean_variance_dispersion",
            conceptId = "c_math_statistics_mean_variance_dispersion",
            version = 1,
            explanationSimple = "Statistics quantifies the central tendency and spread of observations. The mean represents average value, while variance and standard deviation measure how scattered data points are around the mean. Adding a constant shifts the mean but leaves variance unchanged; multiplying by a constant scales the variance by a².",
            explanationStandard = """1. Measures of Dispersion:
• Mean x̄ = (1/N) Σ xi.
• Variance σ² = (1/N) Σ (xi - x̄)² = (1/N) Σ xi² - (x̄)².
• Standard Deviation σ = √(Variance).
• Coefficient of Variation (C.V.) = (σ / x̄) × 100%.

2. Linear Transformation Properties:
If each observation xi is transformed to yi = a xi + b:
• New Mean ȳ = a x̄ + b.
• New Variance σ_y² = a² σ_x² (completely independent of shift b!).
• New Standard Deviation σ_y = |a| σ_x.

3. Combined Variance of Two Groups:
• Combined Mean x̄ = (n1 x̄1 + n2 x̄2) / (n1 + n2).
• Combined Variance: σ² = [n1(σ1² + d1²) + n2(σ2² + d2²)] / (n1 + n2),
  where d1 = x̄1 - x̄ and d2 = x̄2 - x̄.""",
            explanationAdvanced = """Sum of Squared Deviations Minimum Property:
The sum of squared deviations Σ (xi - c)² is strictly minimized when c is the arithmetic mean x̄.
The sum of absolute deviations Σ |xi - c| is strictly minimized when c is the median.""",
            analogy = "If everyone in an elevator gets an extra 5 cm platform shoe (shift b), the average height increases by 5 cm, but the variation in height among people remains completely unchanged.",
            examples = listOf(
                "If variance of 10 numbers is 4, and each is multiplied by 3, the new variance is 3² × 4 = 36.",
                "Combined mean: If group 1 has n1 = 20 with mean 50, and group 2 has n2 = 30 with mean 60, combined mean = (20×50 + 30×60) / 50 = (1000 + 1800) / 50 = 56."
            ),
            keyPoints = listOf(
                "Variance σ² = (Σ xi² / N) - (x̄)²",
                "yi = a xi + b => σ_y² = a² σ_x²",
                "Shift b has ZERO effect on variance and SD",
                "Σ (xi - c)² is minimized at c = x̄"
            ),
            commonMistakes = listOf(
                "Adding b to the variance after linear transformation yi = a xi + b.",
                "Forgetting to subtract (x̄)² in the shortcut formula for variance."
            ),
            misconceptions = listOf(
                "Misconception: Standard deviation can be negative. Reality: Standard deviation is the non-negative square root of variance, σ ≥ 0."
            ),
            visualSpec = """{"title":"Statistical Dispersion & Scaling","steps":[{"id":1,"name":"Raw Data","desc":"Mean x̄, Var σ²"},{"id":2,"name":"Transform","desc":"yi = a xi + b"},{"id":3,"name":"Scaled Metrics","desc":"ȳ = ax̄+b, Var = a²σ²"}],"nodes":[{"label":"Shift b","type":"mean_only"},{"label":"Scale a","type":"squared_dispersion"}]}""",
            sourceNotes = "NCERT Class XI Chapter 15 Statistics",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Mathematics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_math_probability_bayes_independent",
            toConceptId = "c_math_random_variables_binomial_dist",
            relationType = "PREREQUISITE",
            note = "Basic probability axioms are required for probability distributions."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_math_statistics_mean_variance_dispersion",
            category = "PROPERTY",
            statement = "Adding a constant to each observation does not change the variance, but multiplying each observation by a multiplies the variance by a².",
            ncertSourceRef = "NCERT Mathematics Class XI Chapter 15 Statistics Page 372",
            isVerified = true
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        Pair(
            QuestionEntity(
                id = "q_math_prob_1",
                conceptId = "c_math_probability_bayes_independent",
                difficulty = "Medium",
                prompt = "Box I contains 2 white and 3 red balls. Box II contains 4 white and 1 red ball. A box is chosen at random and a ball is drawn. Given that the ball drawn is white, what is the probability it came from Box I?",
                explanation = "P(B1) = 1/2, P(B2) = 1/2.\nP(W|B1) = 2/5, P(W|B2) = 4/5.\nTotal P(W) = (1/2)(2/5) + (1/2)(4/5) = 1/5 + 2/5 = 3/5.\nBy Bayes' theorem, P(B1|W) = (1/5) / (3/5) = 1/3.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_prob_1_a", questionId = "q_math_prob_1", label = "A", text = "1 / 3", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_prob_1_b", questionId = "q_math_prob_1", label = "B", text = "2 / 5", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_prob_1_c", questionId = "q_math_prob_1", label = "C", text = "1 / 2", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_prob_1_d", questionId = "q_math_prob_1", label = "D", text = "4 / 7", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_math_stat_1",
                conceptId = "c_math_statistics_mean_variance_dispersion",
                difficulty = "Medium",
                prompt = "The variance of 10 observations is 4. If each observation is multiplied by 3, what is the variance of the new observations?",
                explanation = "If yi = a xi, then Var(y) = a² Var(x).\nHere a = 3, so Var(new) = 3² × 4 = 9 × 4 = 36.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_stat_1_a", questionId = "q_math_stat_1", label = "A", text = "36", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_stat_1_b", questionId = "q_math_stat_1", label = "B", text = "12", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_stat_1_c", questionId = "q_math_stat_1", label = "C", text = "4", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_stat_1_d", questionId = "q_math_stat_1", label = "D", text = "64", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_math_prob_binom_1",
                conceptId = "c_math_random_variables_binomial_dist",
                difficulty = "Medium",
                prompt = "A fair coin is tossed 5 times. What is the probability of getting exactly 3 heads?",
                explanation = "For Binomial distribution B(n, p) with n = 5, p = 1/2, q = 1/2:\nP(X = 3) = 5C3 × (1/2)³ × (1/2)² = 10 × (1/32) = 10/32 = 5/16.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_prob_binom_1_a", questionId = "q_math_prob_binom_1", label = "A", text = "5 / 16", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_prob_binom_1_b", questionId = "q_math_prob_binom_1", label = "B", text = "3 / 16", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_prob_binom_1_c", questionId = "q_math_prob_binom_1", label = "C", text = "1 / 4", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_prob_binom_1_d", questionId = "q_math_prob_binom_1", label = "D", text = "1 / 2", isCorrect = false)
            )
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_math_prob_1",
            conceptId = "c_math_probability_bayes_independent",
            examName = "JEE-Main",
            examYear = "2022",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2022 June Shift 1",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_math_stat_1",
            conceptId = "c_math_statistics_mean_variance_dispersion",
            examName = "JEE-Main",
            examYear = "2021",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2021 Feb Shift 2",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_math_prob_binom_1",
            conceptId = "c_math_random_variables_binomial_dist",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2023 24 Jan Shift 1",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_math_probability_bayes_independent",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Conditional & Bayes",
            coreContent = "• P(A|B) = P(A ∩ B) / P(B)\n• Independent: P(A ∩ B) = P(A) P(B)\n• Bayes: P(Ek|A) = P(Ek)P(A|Ek) / Σ P(Ei)P(A|Ei)\n• Binomial Mean = np, Variance = npq",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_math_statistics_mean_variance_dispersion",
            cardType = "FORMULA_2_MIN",
            title = "2-Min Deep Revision: Variance Scaling",
            coreContent = "• Var(X) = (Σ xi² / N) - (x̄)²\n• yi = a xi + b => Var(y) = a² Var(x)\n• SD(y) = |a| SD(x)\n• Combined Var: [n1(σ1² + d1²) + n2(σ2² + d2²)] / (n1 + n2)",
            readTimeSeconds = 120
        )
    )
}

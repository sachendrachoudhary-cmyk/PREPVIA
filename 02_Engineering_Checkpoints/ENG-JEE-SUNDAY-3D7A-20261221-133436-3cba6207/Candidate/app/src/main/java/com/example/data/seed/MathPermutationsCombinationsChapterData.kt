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
 * JEE MATHEMATICS CHAPTER 4: PERMUTATIONS AND COMBINATIONS
 * Class XI — Official NTA JEE Main & JEE Advanced Syllabus
 * Sub-discipline: ALGEBRA
 * ============================================================================
 */
object MathPermutationsCombinationsChapterData {

    const val CHAPTER_ID = "chap_math_permutations_combinations"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_math_counting_permutations",
            chapterId = CHAPTER_ID,
            name = "Fundamental Counting Principles, nPr, Circular & Restricted Permutations",
            slug = "counting-principles-permutations-circular",
            difficulty = "Medium",
            prerequisites = emptyList(),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_math_combinations_grouping",
            chapterId = CHAPTER_ID,
            name = "Combinations (nCr), Group Division & Distribution (Stars & Bars)",
            slug = "combinations-group-division-distribution",
            difficulty = "Hard",
            prerequisites = listOf("c_math_counting_permutations"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_math_derangements_inclusion_exclusion",
            chapterId = CHAPTER_ID,
            name = "Derangements, Multinomial Theorem & Inclusion-Exclusion",
            slug = "derangements-multinomial-inclusion-exclusion",
            difficulty = "Hard",
            prerequisites = listOf("c_math_combinations_grouping"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_math_counting_permutations",
            conceptId = "c_math_counting_permutations",
            version = 1,
            explanationSimple = "The Fundamental Principle of Counting states that if task A can be done in m ways and task B in n ways, doing both in sequence can be done in m × n ways (multiplication rule), while doing either task (mutually exclusive) can be done in m + n ways (addition rule). A permutation is an arrangement of items where order matters: n P r = n! / (n - r)!.",
            explanationStandard = """1. Fundamental Principles:
• Multiplication Rule (AND): Sequential independent choices m1 × m2 × ... × mk.
• Addition Rule (OR): Mutually exclusive disjoint choices m1 + m2 + ... + mk.

2. Linear & Restricted Permutations:
• Arrangement of n distinct objects: n!.
• Arrangement of n objects where p are of one kind, q of another: n! / (p! · q!).
• String (Tie Together) Method: When specific items must always stay together, treat them as a single block.
• Gap Method: When specific items must NEVER be adjacent, arrange the remaining items first, then place the restricted items in the gaps created between them. Total gaps for k items = k + 1.

3. Circular Permutations:
• Arrangement of n distinct objects in a circle: (n - 1)!.
• When clockwise and counter-clockwise arrangements are indistinguishable (e.g. bead necklace, flower garland): (n - 1)! / 2.""",
            explanationAdvanced = """JEE Advanced Palindromic & Rank Formats:
• Dictionary Rank of Words: Fix initial letters alphabetically, compute factorial counts of remaining letters, and sum preceding branches.
• Rank with Repetition: Divide counts by factorials of identical letters in unchosen positions.
• Exponent of Prime p in n! (Legendre's Formula):
  E_p(n!) = ⌊n / p⌋ + ⌊n / p²⌋ + ⌊n / p³⌋ + ...""",
            analogy = "Permutations are like phone numbers: dialing 1-2-3 is completely different from dialing 3-2-1. Order is paramount. In circular permutations, rotating everyone one seat clockwise produces the exact same seating neighbor relationship.",
            examples = listOf(
                "Gap method: Number of ways to seat 5 boys and 4 girls in a row so that no two girls sit together: Arrange 5 boys in 5! = 120 ways. They create 6 gaps (including ends). Choose 4 gaps for girls in 6 C 4 = 15 ways, and arrange girls in 4! = 24 ways. Total = 120 × 15 × 24 = 43,200 ways.",
                "Legendre's formula: Find number of trailing zeros in 100!: Number of zeros equals exponent of 5 in 100! = ⌊100/5⌋ + ⌊100/25⌋ = 20 + 4 = 24 zeros."
            ),
            keyPoints = listOf(
                "n P r = n! / (n - r)!.",
                "Circular permutation: (n - 1)! for distinct orientation, (n - 1)! / 2 for necklaces.",
                "Gap method is strictly used when items must not be adjacent.",
                "Legendre's: E_p(n!) = Σ ⌊n / p^k⌋."
            ),
            commonMistakes = listOf(
                "Using (n - 1)! for circular permutations when seats are numbered (numbered seats break circular symmetry, making it n!).",
                "Applying string method when items are forbidden to be adjacent (string method forces together, gap method keeps apart)."
            ),
            misconceptions = listOf(
                "Misconception: 'No two girls sit together' is the complement of 'all girls sit together'. Reality: The complement of 'all together' includes cases where some are together."
            ),
            visualSpec = """{"type":"gap_method","items":["B1","B2","B3","B4","B5"],"gaps":["_","_","_","_","_","_"],"total_gaps":6}""",
            sourceNotes = "NCERT Mathematics Class XI Chapter 6; NTA JEE Main Syllabus 2024-2026.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        ),
        ConceptContentEntity(
            id = "cc_math_combinations_grouping",
            conceptId = "c_math_combinations_grouping",
            version = 1,
            explanationSimple = "A combination is a selection of objects where order does not matter: n C r = n! / (r! (n - r)!). It satisfies n C r = n C (n - r) and Pascal's Rule: n C r + n C (r - 1) = (n + 1) C r. Division into groups partitions distinct objects into groups of specified sizes. Distribution of identical objects into distinct boxes uses the Stars and Bars theorem.",
            explanationStandard = """1. Combinations Properties:
• n C r = n C (n - r).
• n C x = n C y => either x = y or x + y = n.
• Pascal's Identity: (n C r) + (n C (r - 1)) = (n + 1) C r.
• Total subsets of n elements: Σ_(r=0)^n (n C r) = 2^n.
• Sum of odd/even coefficients: (n C 0) + (n C 2) + ... = (n C 1) + (n C 3) + ... = 2^(n - 1).

2. Division into Groups (Distinct Objects):
• Division of (m + n + p) distinct items into 3 unequal groups of sizes m, n, p:
  (m + n + p)! / (m! · n! · p!).
• If groups are of EQUAL SIZE (m = n = p) and UNLABELLED:
  (3m)! / ((m!)³ · 3!).
• If groups are of EQUAL SIZE and DISTRIBUTED to 3 distinct persons (LABELLED):
  ((3m)! / ((m!)³ · 3!)) · 3! = (3m)! / (m!)³.

3. Stars and Bars (Identical Objects into Distinct Boxes):
• Number of non-negative integer solutions to x1 + x2 + ... + xr = n (xi ≥ 0):
  (n + r - 1) C (r - 1).
• Number of positive integer solutions (xi ≥ 1):
  (n - 1) C (r - 1).""",
            explanationAdvanced = """JEE Advanced Generating Functions & Bounded Stars and Bars:
When upper bounds are imposed on variables (e.g. 0 ≤ xi ≤ k):
Use generating functions: (1 + x + x² + ... + x^k)^r, and extract the coefficient of x^n.
Equivalently, use the Principle of Inclusion-Exclusion on the violating conditions (xi ≥ k + 1).""",
            analogy = "Combinations are like selecting a fruit salad: putting apple, banana, and strawberry into a bowl gives the exact same salad regardless of the order they were tossed in.",
            examples = listOf(
                "Non-negative solutions: Find number of non-negative integer solutions to x + y + z + w = 15: Here n = 15, r = 4. Total = (15 + 4 - 1) C (4 - 1) = 18 C 3 = (18 × 17 × 16) / (3 × 2 × 1) = 816.",
                "Pack of cards division: Divide 52 cards equally among 4 players: Total ways = 52! / ((13!)⁴)."
            ),
            keyPoints = listOf(
                "n C r + n C (r - 1) = (n + 1) C r (Pascal's Identity).",
                "Non-negative integer solutions to x1 + ... + xr = n is (n + r - 1) C (r - 1).",
                "Positive integer solutions is (n - 1) C (r - 1).",
                "Equal group division requires dividing by k! for unlabelled groups."
            ),
            commonMistakes = listOf(
                "Forgetting to divide by k! when dividing into k groups of equal size.",
                "Using (n + r - 1) C (r - 1) when solutions are required to be positive (must use (n - 1) C (r - 1))."
            ),
            misconceptions = listOf(
                "Misconception: Group division and group distribution are identical. Reality: Distribution multiplies group division by k! (permuting groups to recipients)."
            ),
            visualSpec = """{"type":"stars_and_bars","equation":"x1 + x2 + ... + xr = n","formula":"(n + r - 1) C (r - 1)"}""",
            sourceNotes = "NCERT Mathematics Class XI Chapter 6; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        ),
        ConceptContentEntity(
            id = "cc_math_derangements_inclusion_exclusion",
            conceptId = "c_math_derangements_inclusion_exclusion",
            version = 1,
            explanationSimple = "A derangement is a permutation of objects such that no object appears in its original position. The number of derangements of n objects is D_n = n! [1 - 1/1! + 1/2! - 1/3! + ... + (-1)^n/n!]. For example, D_1 = 0, D_2 = 1, D_3 = 2, D_4 = 9, D_5 = 44. It is derived using the Principle of Inclusion-Exclusion.",
            explanationStandard = """1. Derangements Formula & Recurrence:
• Formula: D_n = n! · Σ_(k=0)^n ((-1)^k / k!).
• Recurrence Relations:
  D_n = (n - 1) · (D_(n-1) + D_(n-2)) for n ≥ 3.
  D_n = n · D_(n-1) + (-1)^n for n ≥ 2.
• Partial Derangements: Number of permutations where exactly r items are in their original positions and (n - r) are deranged:
  (n C r) · D_(n - r).

2. Principle of Inclusion-Exclusion (PIE):
• |A1 ∪ A2 ∪ ... ∪ An| = Σ |Ai| - Σ |Ai ∩ Aj| + Σ |Ai ∩ Aj ∩ Ak| - ... + (-1)^(n-1) |A1 ∩ ... ∩ An|.
• Complement (None of the properties hold):
  |A1' ∩ A2' ∩ ... ∩ An'| = Total - (Union of violating sets).

3. Multinomial Theorem:
• Expansion of (x1 + x2 + ... + xk)^n:
  Σ (n! / (n1! · n2! · ... · nk!)) · x1^(n1) · x2^(n2) · ... · xk^(nk)
  where n1 + n2 + ... + nk = n (ni ≥ 0).
• Total number of terms in expansion = (n + k - 1) C (k - 1).""",
            explanationAdvanced = """JEE Advanced Applications:
• Number of Onto Functions: For f: A -> B with |A| = m, |B| = n (m ≥ n):
  Onto functions = n^m - (n C 1)(n - 1)^m + (n C 2)(n - 2)^m - ... = Σ_(r=0)^n (-1)^r (n C r) (n - r)^m.
• Stirling Numbers of the Second Kind: S(m, n) = (1/n!) · Onto(m, n), representing partitions of m distinct objects into n non-empty unlabelled sets.""",
            analogy = "Secret Santa envelope mix-up: Every person puts their name in a hat. A derangement happens when nobody draws their own name back.",
            examples = listOf(
                "Letters in wrong envelopes: There are 5 letters and 5 addressed envelopes. In how many ways can exactly 2 letters go into the correct envelopes and 3 into wrong envelopes? Ways = (5 C 2) × D_3 = 10 × 2 = 20 ways.",
                "Onto functions: Number of onto functions from {1, 2, 3, 4} to {a, b, c}: Here m = 4, n = 3. Onto = 3⁴ - (3 C 1) 2⁴ + (3 C 2) 1⁴ = 81 - 3(16) + 3(1) = 81 - 48 + 3 = 36."
            ),
            keyPoints = listOf(
                "D_n = n! Σ (-1)^k / k!; D_1 = 0, D_2 = 1, D_3 = 2, D_4 = 9, D_5 = 44.",
                "D_n = (n - 1)(D_(n-1) + D_(n-2)).",
                "Exactly r in correct positions: (n C r) D_(n-r).",
                "Total terms in (x1 + ... + xk)^n is (n + k - 1) C (k - 1)."
            ),
            commonMistakes = listOf(
                "Confusing D_4 = 9 with 4! - 1 (it is NOT just total minus all correct).",
                "Forgetting that (n C r) selects which specific r elements stay in place."
            ),
            misconceptions = listOf(
                "Misconception: As n grows, the probability of a derangement drops to zero. Reality: As n -> ∞, D_n / n! -> 1/e ≈ 0.368 (approaches a constant positive probability!)."
            ),
            visualSpec = """{"type":"derangement_table","values":{"D1":0,"D2":1,"D3":2,"D4":9,"D5":44},"limit_as_n_inf":"1/e approx 0.368"}""",
            sourceNotes = "NCERT Mathematics Class XI Chapter 6; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: Stars and bars
        Pair(
            QuestionEntity(
                id = "q_math_pc_1",
                conceptId = "c_math_combinations_grouping",
                difficulty = "Medium",
                prompt = "The total number of non-negative integer solutions of the equation x + y + z + 2w = 20 is:",
                explanation = "Let w = k. Since w is a non-negative integer and 2w ≤ 20, k can take values from 0 to 10.\nFor a fixed k, x + y + z = 20 - 2k.\nNumber of non-negative integer solutions for 3 variables: ((20 - 2k) + 3 - 1) C (3 - 1) = (22 - 2k) C 2 = ((22 - 2k)(21 - 2k)) / 2.\nSumming over k from 0 to 10:\nFor k = 0: (22 × 21) / 2 = 231.\nFor k = 1: (20 × 19) / 2 = 190.\nFor k = 2: (18 × 17) / 2 = 153.\nFor k = 3: (16 × 15) / 2 = 120.\nFor k = 4: (14 × 13) / 2 = 91.\nFor k = 5: (12 × 11) / 2 = 66.\nFor k = 6: (10 × 9) / 2 = 45.\nFor k = 7: (8 × 7) / 2 = 28.\nFor k = 8: (6 × 5) / 2 = 15.\nFor k = 9: (4 × 3) / 2 = 6.\nFor k = 10: (2 × 1) / 2 = 1.\nTotal = 231 + 190 + 153 + 120 + 91 + 66 + 45 + 28 + 15 + 6 + 1 = 946.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_pc_1_a", questionId = "q_math_pc_1", label = "A", text = "946", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_pc_1_b", questionId = "q_math_pc_1", label = "B", text = "896", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_pc_1_c", questionId = "q_math_pc_1", label = "C", text = "1024", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_pc_1_d", questionId = "q_math_pc_1", label = "D", text = "916", isCorrect = false)
            )
        ),
        // Q2: Derangements & Selection
        Pair(
            QuestionEntity(
                id = "q_math_pc_2",
                conceptId = "c_math_derangements_inclusion_exclusion",
                difficulty = "Hard",
                prompt = "A box contains 6 letters and 6 corresponding addressed envelopes. The number of ways in which exactly 2 letters are put in the correct envelopes and the remaining 4 letters in wrong envelopes is:",
                explanation = "1. Choose the 2 letters that will go into their correct envelopes: 6 C 2 = (6 × 5) / 2 = 15 ways.\n2. The remaining 4 letters must all go into wrong envelopes (derangement of 4 items): D_4.\nD_4 = 4! (1 - 1/1! + 1/2! - 1/3! + 1/4!) = 24 (1/2 - 1/6 + 1/24) = 24 (12 - 4 + 1) / 24 = 9.\n3. By the multiplication principle: Total ways = (6 C 2) × D_4 = 15 × 9 = 135.",
                status = "published",
                aiProvider = "JEE Advanced Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_pc_2_a", questionId = "q_math_pc_2", label = "A", text = "135", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_pc_2_b", questionId = "q_math_pc_2", label = "B", text = "120", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_pc_2_c", questionId = "q_math_pc_2", label = "C", text = "180", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_pc_2_d", questionId = "q_math_pc_2", label = "D", text = "90", isCorrect = false)
            )
        ),
        // Q3: Circular Permutations with restriction
        Pair(
            QuestionEntity(
                id = "q_math_pc_3",
                conceptId = "c_math_counting_permutations",
                difficulty = "Medium",
                prompt = "The number of ways in which 7 persons can be seated around a round table such that two particular persons A and B never sit together is:",
                explanation = "Total ways to seat 7 persons around a round table without restriction = (7 - 1)! = 6! = 720.\nNumber of ways where A and B sit together:\nTreat (A, B) as a single block. Now there are 6 units to seat around the table: (6 - 1)! = 5! = 120 ways.\nA and B can swap places within their block in 2! = 2 ways.\nTotal ways where A and B sit together = 120 × 2 = 240 ways.\nTherefore, ways where A and B NEVER sit together = Total - Together = 720 - 240 = 480.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_pc_3_a", questionId = "q_math_pc_3", label = "A", text = "480", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_pc_3_b", questionId = "q_math_pc_3", label = "B", text = "240", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_pc_3_c", questionId = "q_math_pc_3", label = "C", text = "360", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_pc_3_d", questionId = "q_math_pc_3", label = "D", text = "5040", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_math_counting_permutations",
            toConceptId = "c_math_combinations_grouping",
            relationType = "PREREQUISITE",
            note = "Selection logic (nCr) builds directly upon ordered arrangements (nPr) and elimination of order redundancy."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_math_combinations_grouping",
            toConceptId = "c_math_derangements_inclusion_exclusion",
            relationType = "PREREQUISITE",
            note = "Inclusion-exclusion and derangements rely on subset counting and combinations."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_math_counting_permutations",
            category = "FORMULA",
            statement = "The number of circular permutations of n distinct objects is (n - 1)!.",
            ncertSourceRef = "NCERT Mathematics Class XI Chapter 6 Section 6.3 Page 142",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_math_combinations_grouping",
            category = "THEOREM",
            statement = "Pascal's Rule: (n C r) + (n C (r - 1)) = ((n + 1) C r).",
            ncertSourceRef = "NCERT Mathematics Class XI Chapter 6 Section 6.4 Page 150",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_math_pc_1",
            conceptId = "c_math_combinations_grouping",
            examName = "JEE-Main",
            examYear = "2021",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2021 24 Feb Shift 2",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_math_pc_2",
            conceptId = "c_math_derangements_inclusion_exclusion",
            examName = "JEE-Advanced",
            examYear = "2018",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced 2018 Paper 2 Question 9",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_math_combinations_grouping",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Stars & Bars",
            coreContent = "• Non-negative integer solutions: (n + r - 1) C (r - 1)\n• Positive integer solutions: (n - 1) C (r - 1)\n• Pascal: n C r + n C (r-1) = (n+1) C r\n• Group division: (3m)! / ((m!)³ 3!) unlabelled",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_math_derangements_inclusion_exclusion",
            cardType = "FORMULA_2_MIN",
            title = "2-Min Deep Revision: Derangements",
            coreContent = "• D_n = n! [1 - 1/1! + 1/2! - ... + (-1)^n/n!]\n• D_1 = 0, D_2 = 1, D_3 = 2, D_4 = 9, D_5 = 44\n• Exactly r correct: (n C r) D_(n-r)\n• As n -> ∞, D_n / n! -> 1/e ≈ 0.368",
            readTimeSeconds = 120
        )
    )
}

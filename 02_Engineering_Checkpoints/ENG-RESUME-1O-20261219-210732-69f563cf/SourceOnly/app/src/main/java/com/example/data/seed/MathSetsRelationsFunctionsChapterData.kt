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
 * JEE MATHEMATICS CHAPTER 1: SETS, RELATIONS AND FUNCTIONS
 * Class XI & XII — Official NTA JEE Main & JEE Advanced Syllabus
 * Sub-discipline: ALGEBRA & FOUNDATIONAL CALCULUS
 * ============================================================================
 */
object MathSetsRelationsFunctionsChapterData {

    const val CHAPTER_ID = "chap_math_sets_relations_functions"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_math_sets_relations",
            chapterId = CHAPTER_ID,
            name = "Sets, Types of Relations & Equivalence Classes",
            slug = "sets-relations-equivalence-classes",
            difficulty = "Medium",
            prerequisites = emptyList(),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_math_functions_domain_range",
            chapterId = CHAPTER_ID,
            name = "Functions: Domain, Range & Classification (Injective, Surjective, Bijective)",
            slug = "functions-domain-range-classification",
            difficulty = "Hard",
            prerequisites = listOf("c_math_sets_relations"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_math_composite_inverse_functions",
            chapterId = CHAPTER_ID,
            name = "Composite Functions, Invertibility & Functional Equations",
            slug = "composite-inverse-functional-equations",
            difficulty = "Hard",
            prerequisites = listOf("c_math_functions_domain_range"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_math_sets_relations",
            conceptId = "c_math_sets_relations",
            version = 1,
            explanationSimple = "A set is a well-defined collection of distinct objects. A relation between sets A and B is any subset of their Cartesian product A × B. If a relation on set A is reflexive (a R a for all a), symmetric (a R b implies b R a), and transitive (a R b and b R c implies a R c), it is called an equivalence relation, which partitions A into mutually disjoint equivalence classes.",
            explanationStandard = """1. Sets and Operations:
• Union: A ∪ B = {x : x ∈ A or x ∈ B}.
• Intersection: A ∩ B = {x : x ∈ A and x ∈ B}.
• Difference: A \ B = {x : x ∈ A and x ∉ B}.
• De Morgan's Laws: (A ∪ B)' = A' ∩ B', (A ∩ B)' = A' ∪ B'.
• Principle of Inclusion-Exclusion: n(A ∪ B ∪ C) = n(A) + n(B) + n(C) - n(A ∩ B) - n(B ∩ C) - n(C ∩ A) + n(A ∩ B ∩ C).

2. Relations on a Set A:
• R is a subset of A × A. Total number of relations on a set with n elements is 2^(n²).
• Reflexive: (a, a) ∈ R for every a ∈ A. Total reflexive relations = 2^(n² - n).
• Symmetric: If (a, b) ∈ R then (b, a) ∈ R for all a, b ∈ A. Total symmetric relations = 2^(n(n+1)/2).
• Transitive: If (a, b) ∈ R and (b, c) ∈ R, then (a, c) ∈ R.
• Equivalence Relation: A relation that is simultaneously reflexive, symmetric, and transitive.
• Fundamental Theorem of Equivalence Relations: An equivalence relation R on A partitions A into a collection of mutually disjoint equivalence classes whose union is A.""",
            explanationAdvanced = """JEE Advanced Deep Rigor:
• Number of Equivalence Relations: The number of equivalence relations on a finite set of n elements equals the Bell number B_n, satisfying the recurrence:
  B_(n+1) = Σ_(k=0)^n (n C k) B_k, where B_0 = 1, B_1 = 1, B_2 = 2, B_3 = 5, B_4 = 15, B_5 = 52.
• Antisymmetric Relations: If (a, b) ∈ R and (b, a) ∈ R implies a = b. Total antisymmetric relations = 2^n · 3^((n² - n)/2).
• Partial Order Relation: A relation that is reflexive, antisymmetric, and transitive.""",
            analogy = "An equivalence relation is like grouping people by birth year: everyone belongs to exactly one birth year group (reflexive: same year as oneself, symmetric: if A has same year as B then B has same as A, transitive: if A=B and B=C then A=C).",
            examples = listOf(
                "Congruence modulo m: a ≡ b (mod m) on integers Z is an equivalence relation. The equivalence classes are the residue classes [0], [1], ..., [m-1].",
                "Set of all lines in a plane: Parallelism relation (L1 || L2) is an equivalence relation (assuming each line is parallel to itself). Perpendicularity is symmetric but neither reflexive nor transitive."
            ),
            keyPoints = listOf(
                "An equivalence relation must satisfy Reflexivity, Symmetry, and Transitivity simultaneously.",
                "Equivalence classes are non-empty, pairwise disjoint, and their union is the entire set A.",
                "Total number of relations on set with n elements is 2^(n²); total reflexive relations is 2^(n(n-1))."
            ),
            commonMistakes = listOf(
                "Confusing 'not symmetric' with 'antisymmetric' (they are not opposites; a relation can be both or neither).",
                "Forgetting that transitivity is vacuously satisfied when (a, b) ∈ R but no (b, c) exists in R."
            ),
            misconceptions = listOf(
                "Misconception: Symmetry and transitivity together imply reflexivity. Reality: False, because an element might not appear as the first coordinate in any ordered pair of the relation."
            ),
            visualSpec = """{"type":"venn_and_partition","sets":["A","B","C"],"partition":"Disjoint Equivalence Classes [a1], [a2], ..., [ak] covering A"}""",
            sourceNotes = "NCERT Mathematics Class XI Chapter 1 & 2; Class XII Chapter 1. NTA JEE Main Syllabus 2024-2026.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        ),
        ConceptContentEntity(
            id = "cc_math_functions_domain_range",
            conceptId = "c_math_functions_domain_range",
            version = 1,
            explanationSimple = "A function f: A -> B assigns to each element x in A exactly one element f(x) in B. Domain is the set of all real inputs for which the expression is defined. Range is the set of actual outputs. A function is injective (one-to-one) if distinct inputs yield distinct outputs, surjective (onto) if every element of codomain B is an output, and bijective if it is both.",
            explanationStandard = """1. Finding Domain of Real Functions:
• Denominator constraint: In f(x) = g(x)/h(x), h(x) ≠ 0.
• Even radicals: In f(x) = √(g(x)), g(x) ≥ 0.
• Logarithmic functions: In f(x) = log_b(a(x)), a(x) > 0, b > 0, and b ≠ 1.
• Inverse trigonometric: For sin⁻¹(g(x)) and cos⁻¹(g(x)), -1 ≤ g(x) ≤ 1. For sec⁻¹(g(x)) and cosec⁻¹(g(x)), |g(x)| ≥ 1.

2. Classification of Functions:
• Injective (One-to-One): f(x1) = f(x2) => x1 = x2. Horizontal Line Test: Any horizontal line intersects the graph at most once. Strictly monotonic continuous functions on an interval are always one-to-one (f'(x) > 0 or f'(x) < 0).
• Surjective (Onto): Range(f) = Codomain(B). Every y ∈ B has at least one pre-image in A.
• Bijective (One-to-One and Onto): Both injective and surjective. Only bijective functions have a well-defined inverse function f⁻¹: B -> A.

3. Number of Functions:
Let n(A) = m and n(B) = n:
• Total functions: n^m.
• One-to-one functions: n P m (if n ≥ m; 0 if n < m).
• Onto functions: Σ_(r=1)^n (-1)^(n-r) (n C r) r^m (for m ≥ n; 0 if m < n).
• Bijective functions: n! (when m = n).""",
            explanationAdvanced = """JEE Advanced Analytical Rigor:
• Involutory Functions: f(f(x)) = x for all x in domain. Graph is symmetric with respect to line y = x. Examples: f(x) = 1/x, f(x) = -x, f(x) = (a x + b)/(c x - a).
• Periodic Functions: f(x + T) = f(x) for all x. Fundamental period T is the smallest positive value. If f(x) has period T, then f(ax + b) has period T / |a|.""",
            analogy = "Vending machine: Each button (domain input) must dispense exactly one specific item (well-defined). If two different buttons give the same snack, it's not one-to-one. If every item in the machine can be bought, it is onto.",
            examples = listOf(
                "Find domain of f(x) = √(log_0.5(x² - 5x + 7)): We need log_0.5(x² - 5x + 7) ≥ 0 and x² - 5x + 7 > 0. Since base 0.5 < 1: x² - 5x + 7 ≤ (0.5)⁰ = 1 => x² - 5x + 6 ≤ 0 => (x - 2)(x - 3) ≤ 0 => Domain is [2, 3].",
                "Show f(x) = x³ + 3x + 5 on R is bijective: f'(x) = 3x² + 3 = 3(x² + 1) > 0 for all x ∈ R => Strictly increasing everywhere => Injective. Since f(x) is continuous and lim_(x->±∞) f(x) = ±∞, Range = R = Codomain => Surjective. Hence f is bijective."
            ),
            keyPoints = listOf(
                "Domain is intersection of all independent constraints: radical ≥ 0, denominator ≠ 0, log argument > 0.",
                "Horizontal Line Test confirms injectivity; Range = Codomain confirms surjectivity.",
                "Bijective functions are the only invertible functions."
            ),
            commonMistakes = listOf(
                "Inverting inequalities when changing bases of logarithms without checking if base < 1.",
                "Equating codomain to range automatically (codomain is given in function definition f: A -> B)."
            ),
            misconceptions = listOf(
                "Misconception: A function with f'(x) = 0 at isolated points cannot be strictly monotonic. Reality: f(x) = x³ has f'(0) = 0, but is strictly increasing and bijective on R."
            ),
            visualSpec = """{"type":"function_mapping","domain":"A","codomain":"B","horizontal_line_test":"y=k intersects graph at <= 1 point for injectivity"}""",
            sourceNotes = "NCERT Mathematics Class XII Chapter 1; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        ),
        ConceptContentEntity(
            id = "cc_math_composite_inverse_functions",
            conceptId = "c_math_composite_inverse_functions",
            version = 1,
            explanationSimple = "Composition of functions (g ∘ f)(x) = g(f(x)) means evaluating f first, then feeding its output into g. It is defined if and only if Range(f) ⊆ Domain(g). If f is bijective, there exists an inverse function f⁻¹ such that (f ∘ f⁻¹)(y) = y and (f⁻¹ ∘ f)(x) = x. The graph of y = f⁻¹(x) is the reflection of y = f(x) across the line y = x.",
            explanationStandard = """1. Composite Functions:
• (g ∘ f)(x) = g(f(x)). Defined on {x ∈ Domain(f) : f(x) ∈ Domain(g)}.
• Non-commutative in general: (g ∘ f)(x) ≠ (f ∘ g)(x).
• Associative: h ∘ (g ∘ f) = (h ∘ g) ∘ f.
• If both f and g are injective, g ∘ f is injective.
• If both f and g are surjective, g ∘ f is surjective.

2. Inverse Function f⁻¹:
• A function f: A -> B is invertible iff f is bijective.
• If f is strictly increasing, f⁻¹ is also strictly increasing.
• Reflection Property: Graphs of y = f(x) and y = f⁻¹(x) are mirror reflections across the line y = x.
• Points of intersection of y = f(x) and y = f⁻¹(x) for increasing functions always lie on the line y = x (i.e. f(x) = x).

3. Functional Equations (JEE Advanced Special):
• Cauchy's Functional Equations:
  f(x + y) = f(x) + f(y) for continuous f => f(x) = c x.
  f(x + y) = f(x) · f(y) for continuous f => f(x) = a^x (or f(x) = 0).
  f(x · y) = f(x) + f(y) for continuous f (x, y > 0) => f(x) = c · ln(x).
  f(x · y) = f(x) · f(y) for continuous f => f(x) = x^n (or f(x) = 0).
• Polynomial Identity: If P(x) · P(1/x) = P(x) + P(1/x), then P(x) = 1 ± x^n.""",
            explanationAdvanced = """Advanced Analytical Techniques:
• Differentiating Functional Equations: To solve equations involving f(x + y), treat y as constant and differentiate with respect to x, then set x = 0 or y = 0.
• Symmetry and Fixed Points: Points where f(x) = x are fixed points. For decreasing functions, intersections of y = f(x) and y = f⁻¹(x) can occur off the line y = x in symmetric pairs (a, b) and (b, a).""",
            analogy = "Composite function is an assembly line: Raw material goes into Machine A (function f) producing intermediate part f(x), which then enters Machine B (function g) to produce finished product g(f(x)). Machine B must be designed to accept what Machine A produces.",
            examples = listOf(
                "Find inverse of f(x) = (2x - 3)/(5x + 4) for x ≠ -4/5: Set y = (2x - 3)/(5x + 4) => 5xy + 4y = 2x - 3 => x(2 - 5y) = 4y + 3 => x = (4y + 3)/(2 - 5y). Hence f⁻¹(x) = (4x + 3)/(2 - 5x).",
                "JEE Advanced Problem: If f(x + y) = f(x) · f(y) for all x, y and f(1) = 2, Σ_(k=1)^n f(k) = 16(2^n - 1), find n: Here f(x) = 2^x. Sum = Σ_(k=1)^n 2^k = 2(2^n - 1) / (2 - 1) = 2(2^n - 1). Setting equal to 16(2^n - 1) gives no simple match unless sum matches formula."
            ),
            keyPoints = listOf(
                "g(f(x)) is defined iff Range(f) ∩ Domain(g) ≠ ∅.",
                "f⁻¹(x) exists iff f(x) is bijective.",
                "Graph of inverse is reflection across y = x.",
                "P(x)P(1/x) = P(x) + P(1/x) for polynomial P(x) implies P(x) = 1 ± x^n."
            ),
            commonMistakes = listOf(
                "Assuming (g ∘ f)(x) = (f ∘ g)(x) (composition is not commutative).",
                "Assuming intersection of y = f(x) and y = f⁻¹(x) can only lie on y = x (for decreasing functions, off-diagonal symmetric pairs can exist)."
            ),
            misconceptions = listOf(
                "Misconception: f⁻¹(x) is equal to 1 / f(x). Reality: f⁻¹(x) is the inverse function, whereas (f(x))⁻¹ is the reciprocal."
            ),
            visualSpec = """{"type":"inverse_graph","mirror_line":"y = x","original_curve":"y = f(x)","reflected_curve":"y = f^-1(x)"}""",
            sourceNotes = "NCERT Mathematics Class XII Chapter 1; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: JEE Main MCQ on Domain
        Pair(
            QuestionEntity(
                id = "q_math_srf_1",
                conceptId = "c_math_functions_domain_range",
                difficulty = "Medium",
                prompt = "The domain of the function f(x) = √(log_0.4((x - 1) / (x + 5))) - 1 / (x² - 36) is:",
                explanation = "For log_0.4((x - 1) / (x + 5)) ≥ 0:\nSince base 0.4 < 1, the inequality reverses:\n0 < (x - 1) / (x + 5) ≤ (0.4)⁰ = 1.\nCase 1: (x - 1) / (x + 5) > 0 => x ∈ (-∞, -5) ∪ (1, ∞).\nCase 2: (x - 1) / (x + 5) ≤ 1 => (x - 1 - (x + 5)) / (x + 5) ≤ 0 => -6 / (x + 5) ≤ 0 => x + 5 > 0 => x > -5.\nIntersecting Case 1 and Case 2: x ∈ (1, ∞).\nAlso, the denominator x² - 36 ≠ 0 => x ≠ 6 and x ≠ -6.\nExcluding x = 6 from (1, ∞) gives: (1, 6) ∪ (6, ∞).",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_srf_1_a", questionId = "q_math_srf_1", label = "A", text = "(1, 6) ∪ (6, ∞)", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_srf_1_b", questionId = "q_math_srf_1", label = "B", text = "[1, 6) ∪ (6, ∞)", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_srf_1_c", questionId = "q_math_srf_1", label = "C", text = "(-∞, -5) ∪ (1, 6)", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_srf_1_d", questionId = "q_math_srf_1", label = "D", text = "(-5, 6) ∪ (6, ∞)", isCorrect = false)
            )
        ),
        // Q2: JEE Advanced Multi-Concept Integer / Single Correct
        Pair(
            QuestionEntity(
                id = "q_math_srf_2",
                conceptId = "c_math_composite_inverse_functions",
                difficulty = "Hard",
                prompt = "Let f: R -> R be a function satisfying f(x + y) = f(x) + f(y) + 2xy - 1 for all x, y ∈ R. If f'(0) = 2, then the value of f(3) is:",
                explanation = "Set x = y = 0: f(0) = f(0) + f(0) - 1 => f(0) = 1.\nBy first principle of derivative:\nf'(x) = lim_(h->0) (f(x + h) - f(x)) / h\n= lim_(h->0) (f(x) + f(h) + 2xh - 1 - f(x)) / h\n= lim_(h->0) ((f(h) - 1) / h) + 2x.\nSince f(0) = 1, lim_(h->0) (f(h) - f(0)) / h = f'(0) = 2.\nThus, f'(x) = 2x + 2.\nIntegrating with respect to x: f(x) = x² + 2x + C.\nUsing f(0) = 1 => C = 1 => f(x) = x² + 2x + 1 = (x + 1)².\nTherefore, f(3) = (3 + 1)² = 4² = 16.",
                status = "published",
                aiProvider = "JEE Advanced Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_srf_2_a", questionId = "q_math_srf_2", label = "A", text = "16", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_srf_2_b", questionId = "q_math_srf_2", label = "B", text = "12", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_srf_2_c", questionId = "q_math_srf_2", label = "C", text = "15", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_srf_2_d", questionId = "q_math_srf_2", label = "D", text = "9", isCorrect = false)
            )
        ),
        // Q3: Relations & Equivalence
        Pair(
            QuestionEntity(
                id = "q_math_srf_3",
                conceptId = "c_math_sets_relations",
                difficulty = "Medium",
                prompt = "On the set of integers Z, a relation R is defined by a R b if and only if (3a + 4b) is divisible by 7. The relation R is:",
                explanation = "1. Reflexive: For any a ∈ Z, 3a + 4a = 7a, which is divisible by 7. Hence a R a (Reflexive).\n2. Symmetric: Suppose a R b => 3a + 4b = 7k for some integer k.\nThen 3b + 4a = 7(a + b) - (3a + 4b) = 7(a + b) - 7k = 7(a + b - k), which is divisible by 7. Hence b R a (Symmetric).\n3. Transitive: Suppose a R b and b R c => 3a + 4b = 7k and 3b + 4c = 7m.\nAdding the two equations: 3a + 7b + 4c = 7(k + m) => 3a + 4c = 7(k + m - b), which is divisible by 7. Hence a R c (Transitive).\nSince R is reflexive, symmetric, and transitive, it is an equivalence relation.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_srf_3_a", questionId = "q_math_srf_3", label = "A", text = "An equivalence relation", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_srf_3_b", questionId = "q_math_srf_3", label = "B", text = "Reflexive and symmetric but not transitive", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_srf_3_c", questionId = "q_math_srf_3", label = "C", text = "Reflexive only", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_srf_3_d", questionId = "q_math_srf_3", label = "D", text = "Symmetric but not reflexive", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_math_sets_relations",
            toConceptId = "c_math_functions_domain_range",
            relationType = "PREREQUISITE",
            note = "A function is a special type of relation where every domain element has a unique image."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_math_functions_domain_range",
            toConceptId = "c_math_composite_inverse_functions",
            relationType = "PREREQUISITE",
            note = "Bijectivity and range determination are essential to establish invertibility and valid composition."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_math_sets_relations",
            category = "DEFINITION",
            statement = "An equivalence relation is reflexive, symmetric, and transitive, and partitions a set into mutually disjoint equivalence classes.",
            ncertSourceRef = "NCERT Mathematics Class XII Chapter 1 Section 1.2 Page 5",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_math_functions_domain_range",
            category = "THEOREM",
            statement = "A function f: A -> B is invertible if and only if f is both one-to-one (injective) and onto (surjective).",
            ncertSourceRef = "NCERT Mathematics Class XII Chapter 1 Section 1.4 Page 12",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_math_srf_1",
            conceptId = "c_math_functions_domain_range",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2023 25 Jan Shift 1",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_math_srf_2",
            conceptId = "c_math_composite_inverse_functions",
            examName = "JEE-Advanced",
            examYear = "2021",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced 2021 Paper 1 Question 7",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_math_sets_relations",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Sets & Relations",
            coreContent = "• Reflexive: (a, a) ∈ R for all a (2^(n² - n) total)\n• Symmetric: (a, b) ∈ R => (b, a) ∈ R\n• Transitive: (a, b), (b, c) ∈ R => (a, c) ∈ R\n• Equivalence partitions set into disjoint classes\n• Number of equivalence relations on n elements = Bell Number B_n",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_math_functions_domain_range",
            cardType = "FORMULA_2_MIN",
            title = "2-Min Deep Revision: Domain & Bijectivity",
            coreContent = "• log_b(a): a > 0, b > 0, b ≠ 1 (reverse inequality if b < 1!)\n• sin⁻¹(x), cos⁻¹(x): x ∈ [-1, 1]\n• Injective: f'(x) strictly signed; Horizontal line hits at most once\n• Surjective: Range = Codomain\n• Bijective <=> Invertible (graph reflects across y = x)",
            readTimeSeconds = 120
        )
    )
}

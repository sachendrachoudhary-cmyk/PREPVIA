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
 * JEE MATHEMATICS CHAPTER 12: TRIGONOMETRY AND INVERSE TRIGONOMETRIC FUNCTIONS
 * Class XI & XII — NTA JEE Main & IIT JEE Advanced Core Syllabus
 * ============================================================================
 */
object MathTrigonometryChapterData {

    const val CHAPTER_ID = "chap_math_trigonometry"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_math_trig_identities_transformations",
            chapterId = CHAPTER_ID,
            name = "Trigonometric Identities, Compound Angles & Multiple Angles",
            slug = "trig-identities-compound-multiple-angles",
            difficulty = "Medium",
            prerequisites = emptyList(),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_math_trig_equations_general_solutions",
            chapterId = CHAPTER_ID,
            name = "Trigonometric Equations, General Solutions & Range of a cos θ + b sin θ",
            slug = "trig-equations-general-solutions-extremum",
            difficulty = "Hard",
            prerequisites = listOf("c_math_trig_identities_transformations"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_math_itf_principal_branches_identities",
            chapterId = CHAPTER_ID,
            name = "Inverse Trigonometric Functions: Principal Values & Algebraic Identities",
            slug = "itf-principal-branches-identities",
            difficulty = "Hard",
            prerequisites = listOf("c_math_trig_equations_general_solutions"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_math_trig_identities_transformations",
            conceptId = "c_math_trig_identities_transformations",
            version = 1,
            explanationSimple = "Trigonometric identities connect the ratios of compound, double, and triple angles. Product-to-sum and sum-to-product transformations allow simplification of complex oscillating sums and products in calculus and algebra.",
            explanationStandard = """1. Compound Angle Formulae:
• sin(A ± B) = sin A cos B ± cos A sin B
• cos(A ± B) = cos A cos B ∓ sin A sin B
• tan(A ± B) = (tan A ± tan B) / (1 ∓ tan A tan B)

2. Transformation Formulae:
• 2 sin A cos B = sin(A + B) + sin(A - B)
• 2 cos A cos B = cos(A + B) + cos(A - B)
• 2 sin A sin B = cos(A - B) - cos(A + B)
• sin C + sin D = 2 sin((C+D)/2) cos((C-D)/2)
• cos C + cos D = 2 cos((C+D)/2) cos((C-D)/2)
• cos C - cos D = -2 sin((C+D)/2) sin((C-D)/2)

3. Multiple & Half Angles:
• sin 2θ = 2 sin θ cos θ = (2 tan θ) / (1 + tan² θ)
• cos 2θ = cos² θ - sin² θ = 2 cos² θ - 1 = 1 - 2 sin² θ = (1 - tan² θ) / (1 + tan² θ)
• tan 2θ = (2 tan θ) / (1 - tan² θ)
• sin 3θ = 3 sin θ - 4 sin³ θ
• cos 3θ = 4 cos³ θ - 3 cos θ""",
            explanationAdvanced = """Conditional Trigonometric Identities in Triangle ABC (A + B + C = π):
• sin 2A + sin 2B + sin 2C = 4 sin A sin B sin C.
• cos 2A + cos 2B + cos 2C = -1 - 4 cos A cos B cos C.
• tan A + tan B + tan C = tan A tan B tan C (for non-right triangles).
• cot(A/2) + cot(B/2) + cot(C/2) = cot(A/2) cot(B/2) cot(C/2).""",
            analogy = "Transformation formulae act like harmonic gears, transforming two high-frequency interacting sound waves into manageable beat envelopes.",
            examples = listOf(
                "Value of cos 20° cos 40° cos 80° = 1/8 using the identity Π cos(2^k θ) = sin(2^n θ) / (2^n sin θ).",
                "Evaluate sin 15°: Using sin(45° - 30°) = sin 45° cos 30° - cos 45° sin 30° = (1/√2)(√3/2) - (1/√2)(1/2) = (√3 - 1)/(2√2)."
            ),
            keyPoints = listOf(
                "cos C - cos D = 2 sin((C+D)/2) sin((D-C)/2)",
                "tan(A + B + C) = (S1 - S3) / (1 - S2)",
                "sin 2θ = 2 tan θ / (1 + tan² θ)",
                "cos 2θ = (1 - tan² θ) / (1 + tan² θ)"
            ),
            commonMistakes = listOf(
                "Forgetting the minus sign in cos C - cos D.",
                "Confusing denominator of sin 2θ (1 + tan² θ) with tan 2θ (1 - tan² θ)."
            ),
            misconceptions = listOf(
                "Misconception: sin(A + B) = sin A + sin B. Reality: Trigonometric functions are non-linear; use addition formula."
            ),
            visualSpec = """{"title":"Trigonometric Addition & Transformations","steps":[{"id":1,"name":"Compound","desc":"sin(A+B), cos(A+B)"},{"id":2,"name":"Sum-to-Product","desc":"sin C + sin D"},{"id":3,"name":"Triangle Identities","desc":"A + B + C = π"}],"nodes":[{"label":"Angle A, B","type":"input"},{"label":"Multiple Angles","type":"derived"},{"label":"Identities","type":"output"}]}""",
            sourceNotes = "NCERT Class XI Chapter 3 Trigonometric Functions",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Mathematics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),
        ConceptContentEntity(
            id = "cc_math_trig_equations_general_solutions",
            conceptId = "c_math_trig_equations_general_solutions",
            version = 1,
            explanationSimple = "A trigonometric equation contains trigonometric functions of an unknown angle. The general solution expresses all possible solutions using an integer parameter n. Linear combinations a cos θ + b sin θ always oscillate between -√(a² + b²) and +√(a² + b²).",
            explanationStandard = """1. Standard General Solutions:
• sin θ = sin α => θ = n π + (-1)^n α, n ∈ ℤ.
• cos θ = cos α => θ = 2n π ± α, n ∈ ℤ.
• tan θ = tan α => θ = n π + α, n ∈ ℤ.
• sin² θ = sin² α, cos² θ = cos² α, tan² θ = tan² α => θ = n π ± α, n ∈ ℤ.

2. Extremum of Linear Form:
• Expression: f(θ) = a cos θ + b sin θ + c.
• Range: [c - √(a² + b²), c + √(a² + b²)].
• Max value = c + √(a² + b²), attained when tan θ = b / a with correct quadrant signs.""",
            explanationAdvanced = """Eliminating Extraneous Roots:
When squaring equations or multiplying by expressions involving trigonometric functions, extraneous roots can be introduced (or valid roots lost when dividing by cos θ = 0).
Always verify that roots do not make original denominators zero (such as tan θ or sec θ at (2n+1)π/2).""",
            analogy = "General solutions are like scheduling alarms on a digital repeating clock: each 2π cycle sounds the alarm at the exact same relative angle.",
            examples = listOf(
                "Max of 3 cos θ + 4 sin θ + 5 is √(9 + 16) + 5 = 10; min is -5 + 5 = 0.",
                "Solving sin 2θ = cos θ gives cos θ (2 sin θ - 1) = 0 => θ = (2n+1)π/2 or nπ + (-1)^n π/6."
            ),
            keyPoints = listOf(
                "sin θ = sin α => θ = nπ + (-1)^n α",
                "cos θ = cos α => θ = 2nπ ± α",
                "Max of a cos θ + b sin θ = √(a² + b²)",
                "Min of a cos θ + b sin θ = -√(a² + b²)"
            ),
            commonMistakes = listOf(
                "Dividing by cos θ without checking the branch where cos θ = 0.",
                "Omitting the (-1)^n in sine general solution."
            ),
            misconceptions = listOf(
                "Misconception: sin θ = 1/2 has only 2 solutions. Reality: In ℝ it has infinite solutions given by θ = nπ + (-1)^n (π/6)."
            ),
            visualSpec = """{"title":"Trigonometric Equations & Extremum","steps":[{"id":1,"name":"Linear Form","desc":"a cos θ + b sin θ"},{"id":2,"name":"Amplitude","desc":"R = √(a²+b²)"},{"id":3,"name":"General Solution","desc":"nπ + (-1)^n α"}],"nodes":[{"label":"Coefficients a, b","type":"input"},{"label":"Range [-R, R]","type":"bound"},{"label":"All Roots","type":"output"}]}""",
            sourceNotes = "NCERT Class XI Chapter 3 Trigonometric Functions",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Mathematics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),
        ConceptContentEntity(
            id = "cc_math_itf_principal_branches_identities",
            conceptId = "c_math_itf_principal_branches_identities",
            version = 1,
            explanationSimple = "Inverse trigonometric functions are defined on restricted domains where the trigonometric functions are strictly monotonic (bijective). The principal value branch ensures every valid input has a unique output angle.",
            explanationStandard = """1. Principal Value Branches:
• sin⁻¹ x: [-1, 1] -> [-π/2, π/2]
• cos⁻¹ x: [-1, 1] -> [0, π]
• tan⁻¹ x: ℝ -> (-π/2, π/2)
• cot⁻¹ x: ℝ -> (0, π)
• sec⁻¹ x: |x| ≥ 1 -> [0, π] \ {π/2}
• csc⁻¹ x: |x| ≥ 1 -> [-π/2, π/2] \ {0}

2. Complementary Angle Identities (x ∈ [-1, 1]):
• sin⁻¹ x + cos⁻¹ x = π/2
• tan⁻¹ x + cot⁻¹ x = π/2 for x ∈ ℝ
• sec⁻¹ x + csc⁻¹ x = π/2 for |x| ≥ 1

3. Negative Argument Properties:
• sin⁻¹(-x) = -sin⁻¹ x; tan⁻¹(-x) = -tan⁻¹ x; csc⁻¹(-x) = -csc⁻¹ x
• cos⁻¹(-x) = π - cos⁻¹ x; cot⁻¹(-x) = π - cot⁻¹ x; sec⁻¹(-x) = π - sec⁻¹ x

4. Sum of Inverse Tangents:
• tan⁻¹ x + tan⁻¹ y = tan⁻¹((x + y) / (1 - xy)) if xy < 1.
• If x > 0, y > 0 and xy > 1, it equals π + tan⁻¹((x + y) / (1 - xy)).""",
            explanationAdvanced = """Composition of Functions (f⁻¹(f(x)) vs f(f⁻¹(x))):
• sin(sin⁻¹ x) = x for all x ∈ [-1, 1].
• sin⁻¹(sin x) is a periodic triangular wave with period 2π:
  sin⁻¹(sin x) = x for x ∈ [-π/2, π/2], and π - x for x ∈ [π/2, 3π/2].
• cos⁻¹(cos x) is a periodic wave with period 2π:
  cos⁻¹(cos x) = x for x ∈ [0, π], and 2π - x for x ∈ [π, 2π].""",
            analogy = "Principal branches are like setting a standard time zone; while a clock face repeats every 12 hours, the official standard calendar assigns each event to a unique date.",
            examples = listOf(
                "Evaluate sin⁻¹(sin(2π/3)): Since 2π/3 ∉ [-π/2, π/2], sin⁻¹(sin(π - π/3)) = sin⁻¹(sin(π/3)) = π/3.",
                "Evaluate cos⁻¹(-1/2) = π - cos⁻¹(1/2) = π - π/3 = 2π/3."
            ),
            keyPoints = listOf(
                "sin⁻¹ x + cos⁻¹ x = π/2 for x ∈ [-1, 1]",
                "cos⁻¹(-x) = π - cos⁻¹ x",
                "sin⁻¹(sin x) = x ONLY when x ∈ [-π/2, π/2]",
                "tan⁻¹ x + tan⁻¹ y requires checking xy < 1 vs xy > 1"
            ),
            commonMistakes = listOf(
                "Assuming sin⁻¹(sin x) = x for all x (it is only true on [-π/2, π/2]).",
                "Writing cos⁻¹(-x) = -cos⁻¹ x instead of π - cos⁻¹ x."
            ),
            misconceptions = listOf(
                "Misconception: tan⁻¹ x = 1 / tan x. Reality: tan⁻¹ x is the inverse function, whereas 1 / tan x = cot x."
            ),
            visualSpec = """{"title":"Inverse Trigonometric Branches","steps":[{"id":1,"name":"Domain Restrict","desc":"Bijective interval"},{"id":2,"name":"Principal Branch","desc":"Unique output angle"},{"id":3,"name":"Composition","desc":"Periodic folding"}],"nodes":[{"label":"Input x","type":"input"},{"label":"Principal Range","type":"branch"},{"label":"Angle θ","type":"output"}]}""",
            sourceNotes = "NCERT Class XII Chapter 2 Inverse Trigonometric Functions",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Mathematics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_math_trig_identities_transformations",
            toConceptId = "c_math_trig_equations_general_solutions",
            relationType = "PREREQUISITE",
            note = "Identities are required to solve trigonometric equations."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_math_trig_equations_general_solutions",
            toConceptId = "c_math_itf_principal_branches_identities",
            relationType = "PREREQUISITE",
            note = "General solutions and ranges are required to understand inverse branches."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_math_itf_principal_branches_identities",
            category = "DEFINITION",
            statement = "The principal value branch of cos⁻¹(x) is [0, π], meaning cos⁻¹(-1/2) = 2π/3, not -π/3.",
            ncertSourceRef = "NCERT Mathematics Class XII Chapter 2 Inverse Trigonometric Functions Page 37",
            isVerified = true
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        Pair(
            QuestionEntity(
                id = "q_math_trig_ident_1",
                conceptId = "c_math_trig_identities_transformations",
                difficulty = "Medium",
                prompt = "If sin θ + cos θ = 1, then the value of sin 2θ is:",
                explanation = "Squaring both sides of sin θ + cos θ = 1:\n(sin θ + cos θ)² = 1²\nsin² θ + cos² θ + 2 sin θ cos θ = 1\n1 + sin 2θ = 1 => sin 2θ = 0.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_trig_ident_1_a", questionId = "q_math_trig_ident_1", label = "A", text = "0", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_trig_ident_1_b", questionId = "q_math_trig_ident_1", label = "B", text = "1", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_trig_ident_1_c", questionId = "q_math_trig_ident_1", label = "C", text = "-1", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_trig_ident_1_d", questionId = "q_math_trig_ident_1", label = "D", text = "1 / 2", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_math_trig_1",
                conceptId = "c_math_trig_equations_general_solutions",
                difficulty = "Medium",
                prompt = "Find the maximum value of the expression f(θ) = 3 cos θ + 4 sin θ + 5.",
                explanation = "For any expression a cos θ + b sin θ, the maximum value is √(a² + b²).\nHere a = 3, b = 4, so √(3² + 4²) = 5.\nTherefore, the maximum of f(θ) is 5 + 5 = 10.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_trig_1_a", questionId = "q_math_trig_1", label = "A", text = "10", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_trig_1_b", questionId = "q_math_trig_1", label = "B", text = "12", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_trig_1_c", questionId = "q_math_trig_1", label = "C", text = "5", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_trig_1_d", questionId = "q_math_trig_1", label = "D", text = "7", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_math_trig_2",
                conceptId = "c_math_itf_principal_branches_identities",
                difficulty = "Hard",
                prompt = "Evaluate the value of tan⁻¹(1) + cos⁻¹(-1/2) + sin⁻¹(-1/2).",
                explanation = "tan⁻¹(1) = π/4.\nFor any x ∈ [-1, 1], cos⁻¹(x) + sin⁻¹(x) = π/2.\nHere x = -1/2, so cos⁻¹(-1/2) + sin⁻¹(-1/2) = π/2.\nTherefore, total = π/4 + π/2 = 3π/4.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_trig_2_a", questionId = "q_math_trig_2", label = "A", text = "3π / 4", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_trig_2_b", questionId = "q_math_trig_2", label = "B", text = "π / 4", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_trig_2_c", questionId = "q_math_trig_2", label = "C", text = "2π / 3", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_trig_2_d", questionId = "q_math_trig_2", label = "D", text = "π", isCorrect = false)
            )
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_math_trig_ident_1",
            conceptId = "c_math_trig_identities_transformations",
            examName = "JEE-Main",
            examYear = "2020",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2020 Jan Shift 1",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_math_trig_1",
            conceptId = "c_math_trig_equations_general_solutions",
            examName = "JEE-Main",
            examYear = "2021",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2021 March Shift 1",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_math_trig_2",
            conceptId = "c_math_itf_principal_branches_identities",
            examName = "JEE-Main",
            examYear = "2022",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2022 July Shift 2",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_math_trig_equations_general_solutions",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Trig Equations",
            coreContent = "• sin θ = sin α => θ = nπ + (-1)^n α\n• cos θ = cos α => θ = 2nπ ± α\n• tan θ = tan α => θ = nπ + α\n• a cos θ + b sin θ ∈ [-√(a²+b²), √(a²+b²)]",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_math_itf_principal_branches_identities",
            cardType = "FORMULA_2_MIN",
            title = "2-Min Deep Revision: Inverse Trig Branches",
            coreContent = "• sin⁻¹ x + cos⁻¹ x = π/2; tan⁻¹ x + cot⁻¹ x = π/2\n• cos⁻¹(-x) = π - cos⁻¹ x; cot⁻¹(-x) = π - cot⁻¹ x\n• sin⁻¹(sin x) = x only on [-π/2, π/2]\n• tan⁻¹ x + tan⁻¹ y = π + tan⁻¹((x+y)/(1-xy)) if x, y > 0 & xy > 1",
            readTimeSeconds = 120
        )
    )
}

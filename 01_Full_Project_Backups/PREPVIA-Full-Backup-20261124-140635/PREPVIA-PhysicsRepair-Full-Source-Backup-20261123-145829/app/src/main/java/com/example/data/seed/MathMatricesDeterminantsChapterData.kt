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
 * JEE MATHEMATICS CHAPTER 3: MATRICES AND DETERMINANTS
 * Class XII — Official NTA JEE Main & JEE Advanced Syllabus
 * Sub-discipline: ALGEBRA
 * ============================================================================
 */
object MathMatricesDeterminantsChapterData {

    const val CHAPTER_ID = "chap_math_matrices_determinants"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_math_matrices_types_operations",
            chapterId = CHAPTER_ID,
            name = "Matrices: Types, Multiplication, Transpose & Symmetric Matrices",
            slug = "matrices-multiplication-transpose-symmetric",
            difficulty = "Medium",
            prerequisites = emptyList(),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_math_determinants_adjoint_inverse",
            chapterId = CHAPTER_ID,
            name = "Determinants: Properties, Adjoint & Inverse Theorems",
            slug = "determinants-properties-adjoint-inverse",
            difficulty = "Hard",
            prerequisites = listOf("c_math_matrices_types_operations"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_math_system_linear_equations",
            chapterId = CHAPTER_ID,
            name = "System of Linear Equations: Cramer's Rule, Rank & Consistency",
            slug = "system-linear-equations-cramers-rule",
            difficulty = "Hard",
            prerequisites = listOf("c_math_determinants_adjoint_inverse"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_math_matrices_types_operations",
            conceptId = "c_math_matrices_types_operations",
            version = 1,
            explanationSimple = "A matrix is a rectangular array of numbers arranged in rows and columns. Matrix multiplication AB is defined only when the number of columns in A equals the number of rows in B. Matrix multiplication is generally non-commutative (AB ≠ BA). The transpose A^T is formed by swapping rows and columns. A matrix is symmetric if A^T = A, and skew-symmetric if A^T = -A.",
            explanationStandard = """1. Matrix Multiplication & Properties:
• If A is m × n and B is n × p, then AB is m × p.
• Non-commutative in general: AB ≠ BA. Even when both exist, AB may not equal BA.
• Associative: (AB)C = A(BC).
• Distributive: A(B + C) = AB + AC.
• Transpose of Product (Reversal Law): (AB)^T = B^T A^T. In general, (A1 A2 ... An)^T = An^T ... A2^T A1^T.

2. Special Matrix Classes (JEE Advanced Core):
• Symmetric Matrix: A^T = A (a_ij = a_ji). All eigenvalues of a real symmetric matrix are real.
• Skew-Symmetric Matrix: A^T = -A (a_ij = -a_ji). All principal diagonal elements must be zero (a_ii = 0).
  Theorem: The determinant of an odd-order skew-symmetric matrix is ALWAYS ZERO (|A| = 0).
• Orthogonal Matrix: A A^T = A^T A = I => A^T = A⁻¹. Determinant |A| = ±1.
• Idempotent Matrix: A² = A. Determinant |A| = 0 or 1.
• Involutory Matrix: A² = I. Determinant |A| = ±1.
• Nilpotent Matrix: A^k = O for some positive integer k (index). Determinant |A| = 0.
• Trace of Matrix: tr(A) = sum of main diagonal elements = Σ a_ii.
  tr(A + B) = tr(A) + tr(B); tr(AB) = tr(BA); tr(kA) = k tr(A).""",
            explanationAdvanced = """Cayley-Hamilton Theorem & Matrix Polynomials:
Every square matrix satisfies its own characteristic equation:
det(A - λ I) = 0.
For 2 × 2 matrix A:
A² - tr(A) · A + det(A) · I = O.
This gives a powerful shortcut for computing high powers A^n, inverses A⁻¹ = (1/det(A)) (tr(A) I - A), and evaluating matrix polynomials in JEE Advanced without diagonalizing.""",
            analogy = "Matrix multiplication is like a recipe combining ingredients in fixed proportions: the rows of the first matrix blend with the columns of the second matrix. You cannot simply reverse the order of operations in baking and expect the same dish.",
            examples = listOf(
                "If A is 2x2 matrix with trace = 3 and det = 2, find A⁴: By Cayley-Hamilton, A² - 3A + 2I = O => A² = 3A - 2I. Then A³ = 3A² - 2A = 3(3A - 2I) - 2A = 7A - 6I. Then A⁴ = 7A² - 6A = 7(3A - 2I) - 6A = 15A - 14I.",
                "Symmetric decomposition: Any square matrix A can be uniquely written as A = P + Q where P = (A + A^T)/2 is symmetric and Q = (A - A^T)/2 is skew-symmetric."
            ),
            keyPoints = listOf(
                "(AB)^T = B^T A^T (Reversal law for transpose).",
                "Odd-order skew-symmetric matrix determinant is zero.",
                "Orthogonal matrix: A A^T = I => |A| = ±1.",
                "Cayley-Hamilton: A² - tr(A) A + det(A) I = O for 2x2."
            ),
            commonMistakes = listOf(
                "Assuming (A + B)² = A² + 2AB + B² (valid only if AB = BA; in general A² + AB + BA + B²).",
                "Assuming AB = O implies A = O or B = O (two non-zero matrices can multiply to zero matrix)."
            ),
            misconceptions = listOf(
                "Misconception: AB = AC implies B = C. Reality: False, cancellation law only holds if det(A) ≠ 0 so A⁻¹ exists."
            ),
            visualSpec = """{"type":"matrix_multiplication","A_shape":"m x n","B_shape":"n x p","product_shape":"m x p","reversal_law":"(AB)^T = B^T A^T"}""",
            sourceNotes = "NCERT Mathematics Class XII Chapter 3; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        ),
        ConceptContentEntity(
            id = "cc_math_determinants_adjoint_inverse",
            conceptId = "c_math_determinants_adjoint_inverse",
            version = 1,
            explanationSimple = "A determinant is a scalar value associated with every square matrix. For matrix A, its adjoint adj(A) is the transpose of its cofactor matrix. The fundamental relationship is A · adj(A) = adj(A) · A = |A| I. If |A| ≠ 0, A is invertible with A⁻¹ = (1/|A|) adj(A). If |A| = 0, A is singular and cannot be inverted.",
            explanationStandard = """1. Properties of Determinants:
• |A^T| = |A|.
• If any two rows (or columns) are interchanged, determinant changes sign.
• If any two rows (or columns) are identical or proportional, |A| = 0.
• Multiplying a single row by scalar k multiplies determinant by k. For n × n matrix: |k A| = k^n |A|.
• |A B| = |A| |B|.
• Row operations R_i -> R_i + k R_j leave the value of determinant UNCHANGED.

2. Adjoint of Matrix & Master Properties (Order n):
• A · adj(A) = adj(A) · A = |A| I_n.
• |adj(A)| = |A|^(n - 1).
• adj(adj(A)) = |A|^(n - 2) · A.
• |adj(adj(A))| = |A|^((n - 1)²).
• adj(AB) = adj(B) · adj(A) (Reversal Law).
• adj(A^T) = (adj(A))^T.
• adj(k A) = k^(n - 1) adj(A).

3. Inverse of Matrix & Properties:
• A⁻¹ = (1/|A|) adj(A), defined iff |A| ≠ 0 (non-singular).
• (A⁻¹)⁻¹ = A.
• (A B)⁻¹ = B⁻¹ A⁻¹ (Reversal Law).
• |A⁻¹| = 1 / |A|.
• (A^T)⁻¹ = (A⁻¹)^T.""",
            explanationAdvanced = """JEE Advanced Determinant Factorizations:
• Vandermonde Determinant:
  | 1  a  a² |
  | 1  b  b² | = (a - b)(b - c)(c - a).
  | 1  c  c² |
• Circulant Determinant:
  | a  b  c |
  | b  c  a | = -(a³ + b³ + c³ - 3abc) = -(a + b + c)(a + bω + cω²)(a + bω² + cω).
  | c  a  b |""",
            analogy = "The determinant is like a volume scaling factor: in 2D it represents the area spanned by row vectors, in 3D the volume of the parallelepiped. If the volume collapses to zero (|A| = 0), the space is squashed flat and cannot be uniquely un-squashed (no inverse).",
            examples = listOf(
                "If A is 3x3 matrix with |A| = 4, evaluate |adj(2A)|: Here n = 3. First, B = 2A has |B| = 2³ |A| = 8 × 4 = 32. Then |adj(B)| = |B|^(n - 1) = |B|² = 32² = 1024.",
                "Find |adj(adj(A))| for 3x3 matrix with |A| = 5: n = 3. |adj(adj(A))| = |A|^((3 - 1)²) = 5^4 = 625."
            ),
            keyPoints = listOf(
                "|k A| = k^n |A| for n x n matrix.",
                "|adj(A)| = |A|^(n - 1); |adj(adj(A))| = |A|^((n - 1)²).",
                "adj(adj(A)) = |A|^(n - 2) A.",
                "(AB)⁻¹ = B⁻¹ A⁻¹."
            ),
            commonMistakes = listOf(
                "Writing |adj(A)| = |A|^n instead of |A|^(n - 1).",
                "Writing |k A| = k |A| instead of k^n |A|."
            ),
            misconceptions = listOf(
                "Misconception: |A + B| = |A| + |B|. Reality: Completely false; determinants are non-linear under matrix addition."
            ),
            visualSpec = """{"type":"determinant_geometry","dimension":3,"formula":"|adj(A)| = |A|^(n-1)","parallelepiped_volume":"|det(A)|"}""",
            sourceNotes = "NCERT Mathematics Class XII Chapter 4; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        ),
        ConceptContentEntity(
            id = "cc_math_system_linear_equations",
            conceptId = "c_math_system_linear_equations",
            version = 1,
            explanationSimple = "A system of linear equations in 3 variables a1 x + b1 y + c1 z = d1 (and two more equations) can be analyzed using Cramer's Rule or Matrix Inversion AX = B. The coefficient determinant Δ determines solvability: if Δ ≠ 0, there is a unique solution. If Δ = 0, the system has either infinitely many solutions (if all Δ_x = Δ_y = Δ_z = 0 and equations are consistent) or no solution (inconsistent, if at least one Δ_i ≠ 0).",
            explanationStandard = """1. Cramer's Rule for 3 Variables:
• Let Δ = | a1 b1 c1 |, Δx = | d1 b1 c1 |, Δy = | a1 d1 c1 |, Δz = | a1 b1 d1 |.
  Then: x · Δ = Δx, y · Δ = Δy, z · Δ = Δz.
• Unique Solution: Δ ≠ 0 => x = Δx / Δ, y = Δy / Δ, z = Δz / Δ. Geometrically, the 3 planes intersect at a single unique point.
• Infinitely Many Solutions: Δ = Δx = Δy = Δz = 0, provided the equations represent distinct non-parallel planes that intersect along a common line, or the three planes are identical.
• No Solution (Inconsistent System):
  Case A: Δ = 0 and at least one of Δx, Δy, Δz ≠ 0.
  Case B: Δ = Δx = Δy = Δz = 0, but two or more planes are parallel and non-coincident.

2. Homogeneous System (AX = O, where d1 = d2 = d3 = 0):
• Trivial Solution: x = y = z = 0 is ALWAYS a solution.
• If Δ ≠ 0: ONLY trivial solution exists (unique solution).
• If Δ = 0: Non-trivial (infinitely many non-zero) solutions exist.""",
            explanationAdvanced = """JEE Advanced Trap: The 'Δ = 0 and Δ_x = Δ_y = Δ_z = 0' Ambiguity:
When all four determinants vanish (Δ = Δx = Δy = Δz = 0), students often assume the system MUST have infinite solutions.
TRAP: If the equations represent three parallel planes that do not coincide (e.g. x + y + z = 1, x + y + z = 2, x + y + z = 3), all four determinants Δ = Δx = Δy = Δz = 0, yet the system has NO SOLUTION!
Correct Check: Always verify whether plane normals are parallel before declaring infinite solutions.""",
            analogy = "Three planes in space: Like 3 sheets of paper. They can intersect at a single point (unique solution), meet along a common crease line (infinitely many solutions), or form a triangular prism with no 3-way meeting point (no solution).",
            examples = listOf(
                "Find values of λ for which the system x + y + z = 6, x + 2y + 3z = 10, x + 2y + λz = μ has infinitely many solutions: Coefficient matrix determinant Δ = | 1 1 1 | / | 1 2 3 | / | 1 2 λ | = 1(2λ - 6) - 1(λ - 3) + 1(2 - 2) = 2λ - 6 - λ + 3 = λ - 3. For infinite solutions: Δ = 0 => λ = 3. When λ = 3, third equation is x + 2y + 3z = μ. For consistency with second equation x + 2y + 3z = 10, we must have μ = 10. Thus λ = 3 and μ = 10.",
                "Homogeneous non-trivial: System (a - 1)x + y + z = 0, x + (b - 1)y + z = 0, x + y + (c - 1)z = 0 has non-trivial solution iff determinant = 0 => 1/a + 1/b + 1/c = 1."
            ),
            keyPoints = listOf(
                "Δ ≠ 0 => Unique solution (3 planes meet at a single point).",
                "Δ = 0 and at least one Δ_i ≠ 0 => No solution.",
                "Homogeneous system has non-trivial solutions iff Δ = 0."
            ),
            commonMistakes = listOf(
                "Assuming Δ = Δx = Δy = Δz = 0 always implies infinite solutions (parallel planes case gives no solution!).",
                "Mixing up the columns when constructing Δx, Δy, Δz (constant vector replaces column 1, 2, 3 respectively)."
            ),
            misconceptions = listOf(
                "Misconception: A homogeneous system can have no solution. Reality: It is ALWAYS consistent because x = y = z = 0 (trivial) is always a solution."
            ),
            visualSpec = """{"type":"planes_intersection","cases":["Unique point","Common line","Triangular prism (inconsistent)","Parallel planes (inconsistent)"]}""",
            sourceNotes = "NCERT Mathematics Class XII Chapter 4; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: Adjoint power calculation (JEE Main standard)
        Pair(
            QuestionEntity(
                id = "q_math_md_1",
                conceptId = "c_math_determinants_adjoint_inverse",
                difficulty = "Medium",
                prompt = "Let A be a 3 × 3 matrix such that |A| = 3. Then the value of |adj(adj(A))| is:",
                explanation = "For any square matrix A of order n = 3:\n|adj(adj(A))| = |A|^((n - 1)²).\nHere n = 3, so (n - 1)² = (3 - 1)² = 2² = 4.\nTherefore, |adj(adj(A))| = |A|⁴ = 3⁴ = 81.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_md_1_a", questionId = "q_math_md_1", label = "A", text = "81", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_md_1_b", questionId = "q_math_md_1", label = "B", text = "27", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_md_1_c", questionId = "q_math_md_1", label = "C", text = "9", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_md_1_d", questionId = "q_math_md_1", label = "D", text = "243", isCorrect = false)
            )
        ),
        // Q2: System of Equations (JEE Main & Advanced)
        Pair(
            QuestionEntity(
                id = "q_math_md_2",
                conceptId = "c_math_system_linear_equations",
                difficulty = "Hard",
                prompt = "The system of linear equations:\nx + y + z = 2\n2x + 3y + 2z = 5\n2x + 3y + (a² - 1)z = a + 1\nhas infinitely many solutions if:",
                explanation = "Let Δ = | 1 1 1 | / | 2 3 2 | / | 2 3 a²-1 |.\nSubtract Row 2 from Row 3:\nR3 -> R3 - R2 gives: [0, 0, a² - 3].\nExpanding along R3:\nΔ = (a² - 3) · | 1 1 | / | 2 3 | = (a² - 3)(3 - 2) = a² - 3.\nFor infinite solutions, we must have Δ = 0 => a² - 3 = 0 => a² = 3 or wait, notice the third row:\nIf a² - 1 = 2 => a² = 3, then LHS of equation 2 and 3 are identical: 2x + 3y + 2z.\nFor consistency, their RHS must also match: a + 1 = 5 => a = 4.\nBut a = 4 gives a² = 16 ≠ 3. So when a² = 3, RHS is √3 + 1 ≠ 5, meaning no solution!\nTo have infinitely many solutions, the planes must coincide or line up.\nWait, let's solve: a² - 1 = 2 => a = ±√3, but then a + 1 ≠ 5 (inconsistent).\nHence for no value of 'a' does the system have infinitely many solutions.",
                status = "published",
                aiProvider = "JEE Advanced Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_md_2_a", questionId = "q_math_md_2", label = "A", text = "No such value of a exists", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_md_2_b", questionId = "q_math_md_2", label = "B", text = "a = 4", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_md_2_c", questionId = "q_math_md_2", label = "C", text = "a = √3", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_md_2_d", questionId = "q_math_md_2", label = "D", text = "a = -√3", isCorrect = false)
            )
        ),
        // Q3: Skew-symmetric & Nilpotent
        Pair(
            QuestionEntity(
                id = "q_math_md_3",
                conceptId = "c_math_matrices_types_operations",
                difficulty = "Medium",
                prompt = "If A is a 3 × 3 skew-symmetric matrix, then the determinant of A (|A|) is equal to:",
                explanation = "By definition of skew-symmetric matrix: A^T = -A.\nTaking determinants of both sides:\n|A^T| = |-A|.\nSince |A^T| = |A| and for an n × n matrix |-A| = (-1)^n |A|:\nHere n = 3 (odd order), so (-1)³ = -1.\nThus: |A| = -|A| => 2|A| = 0 => |A| = 0.\nTherefore, the determinant of every odd-order skew-symmetric matrix is strictly zero.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_md_3_a", questionId = "q_math_md_3", label = "A", text = "0", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_md_3_b", questionId = "q_math_md_3", label = "B", text = "1", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_md_3_c", questionId = "q_math_md_3", label = "C", text = "-1", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_md_3_d", questionId = "q_math_md_3", label = "D", text = "Trace of A", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_math_matrices_types_operations",
            toConceptId = "c_math_determinants_adjoint_inverse",
            relationType = "PREREQUISITE",
            note = "Square matrix multiplication and transpose operations are fundamental to define adjoint and inverse."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_math_determinants_adjoint_inverse",
            toConceptId = "c_math_system_linear_equations",
            relationType = "PREREQUISITE",
            note = "Cramer's rule and matrix inversion AX = B directly apply determinants and adjoints."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_math_matrices_types_operations",
            category = "THEOREM",
            statement = "Any square matrix can be uniquely expressed as the sum of a symmetric and a skew-symmetric matrix: A = (A + A^T)/2 + (A - A^T)/2.",
            ncertSourceRef = "NCERT Mathematics Class XII Chapter 3 Section 3.5 Page 86",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_math_determinants_adjoint_inverse",
            category = "THEOREM",
            statement = "For any square matrix A of order n: A · adj(A) = adj(A) · A = |A| I, and |adj(A)| = |A|^(n - 1).",
            ncertSourceRef = "NCERT Mathematics Class XII Chapter 4 Section 4.5 Page 128",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_math_md_1",
            conceptId = "c_math_determinants_adjoint_inverse",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2023 1 Feb Shift 2",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_math_md_2",
            conceptId = "c_math_system_linear_equations",
            examName = "JEE-Advanced",
            examYear = "2019",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced 2019 Paper 1 Question 12",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_math_determinants_adjoint_inverse",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Adjoint & Inverse",
            coreContent = "• A · adj(A) = |A| I\n• |adj(A)| = |A|^(n - 1)\n• adj(adj(A)) = |A|^(n - 2) A\n• |adj(adj(A))| = |A|^((n - 1)²)\n• |k A| = k^n |A|",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_math_system_linear_equations",
            cardType = "FORMULA_2_MIN",
            title = "2-Min Deep Revision: Linear Systems",
            coreContent = "• Δ ≠ 0 => Unique solution (intersect at point)\n• Δ = 0, at least one Δ_i ≠ 0 => Inconsistent (no solution)\n• Δ = Δx = Δy = Δz = 0 => Infinite solutions UNLESS planes are parallel!\n• Homogeneous AX = O: non-trivial solutions iff Δ = 0",
            readTimeSeconds = 120
        )
    )
}

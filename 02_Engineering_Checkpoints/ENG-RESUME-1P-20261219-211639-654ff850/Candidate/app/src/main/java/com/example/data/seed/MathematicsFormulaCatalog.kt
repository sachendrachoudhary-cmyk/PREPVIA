package com.example.data.seed

import com.example.data.model.MathematicsExamScope
import com.example.data.model.MathematicsFormulaMetadata
import com.example.data.model.MathematicsSubDiscipline

/**
 * ============================================================================
 * PREPVIA AI TEACHING ENGINE — JEE MATHEMATICS
 * PRODUCTION-GRADE STRUCTURED MATHEMATICAL FORMULA CATALOG
 * 80+ Verified, Rigorous Formulas Covering All 13 Official JEE Chapters & 39 Concepts
 * ============================================================================
 */
object MathematicsFormulaCatalog {

    val FORMULAS: List<MathematicsFormulaMetadata> = listOf(
        // ====================================================================
        // CHAPTER 1: SETS, RELATIONS & FUNCTIONS
        // ====================================================================
        // Concept 1: Sets, Relations & Equivalence
        MathematicsFormulaMetadata(
            id = "form_math_bell_numbers",
            formulaName = "Bell Number Recurrence (Equivalence Relations)",
            formulaExpression = "B_(n+1) = Sum_(k=0)^n (n C k) B_k",
            latexOrFormatted = "B_{n+1} = \\sum_{k=0}^n \\binom{n}{k} B_k",
            chapterId = MathSetsRelationsFunctionsChapterData.CHAPTER_ID,
            conceptId = "c_math_sets_relations",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("n" to "Number of elements in set", "B_n" to "Number of distinct equivalence relations"),
            domainRestrictions = listOf("n in Non-negative integers"),
            boundaryConditions = listOf("B_0 = 1, B_1 = 1, B_2 = 2, B_3 = 5, B_4 = 15"),
            commonTraps = listOf("Confusing Bell numbers with total number of relations 2^(n^2)"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.JEE_ADVANCED
        ),
        MathematicsFormulaMetadata(
            id = "form_math_relations_counts",
            formulaName = "Total, Reflexive and Symmetric Relations Counts",
            formulaExpression = "Total = 2^(n^2), Reflexive = 2^(n(n-1)), Symmetric = 2^(n(n+1)/2)",
            latexOrFormatted = "\\text{Reflexive} = 2^{n(n-1)}, \\quad \\text{Symmetric} = 2^{\\frac{n(n+1)}{2}}",
            chapterId = MathSetsRelationsFunctionsChapterData.CHAPTER_ID,
            conceptId = "c_math_sets_relations",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("n" to "Cardinality of set A"),
            domainRestrictions = listOf("n >= 1, integer"),
            boundaryConditions = listOf("Reflexive & Symmetric simultaneously = 2^(n(n-1)/2)"),
            commonTraps = listOf("Using n! instead of exponential powers of 2"),
            examRelevance = "HIGH",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // Concept 2: Functions: Domain, Range & Classification
        MathematicsFormulaMetadata(
            id = "form_math_onto_functions",
            formulaName = "Number of Onto (Surjective) Functions",
            formulaExpression = "Sum_(r=1)^n (-1)^(n-r) (n C r) r^m",
            latexOrFormatted = "\\sum_{r=1}^n (-1)^{n-r} \\binom{n}{r} r^m",
            chapterId = MathSetsRelationsFunctionsChapterData.CHAPTER_ID,
            conceptId = "c_math_functions_domain_range",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("m" to "Cardinality of domain", "n" to "Cardinality of codomain"),
            domainRestrictions = listOf("m >= n >= 1"),
            boundaryConditions = listOf("Returns 0 if m < n"),
            commonTraps = listOf("Using n^m directly (n^m includes non-surjective functions)"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_one_to_one_count",
            formulaName = "Number of One-to-One (Injective) Functions",
            formulaExpression = "n P m = n! / (n - m)!",
            latexOrFormatted = "{}^n P_m = \\frac{n!}{(n - m)!}",
            chapterId = MathSetsRelationsFunctionsChapterData.CHAPTER_ID,
            conceptId = "c_math_functions_domain_range",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("m" to "Cardinality of domain A", "n" to "Cardinality of codomain B"),
            domainRestrictions = listOf("n >= m >= 1"),
            boundaryConditions = listOf("If m > n, number of injective functions is 0 (Pigeonhole principle)"),
            commonTraps = listOf("Attempting to define an injection from a larger set into a smaller set"),
            examRelevance = "HIGH",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // Concept 3: Composite & Inverse Functions
        MathematicsFormulaMetadata(
            id = "form_math_inverse_composition",
            formulaName = "Inverse Function Composition Identity",
            formulaExpression = "(f o g)^(-1) = g^(-1) o f^(-1)",
            latexOrFormatted = "(f \\circ g)^{-1} = g^{-1} \\circ f^{-1}",
            chapterId = MathSetsRelationsFunctionsChapterData.CHAPTER_ID,
            conceptId = "c_math_composite_inverse_functions",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("f, g" to "Bijective invertible functions"),
            domainRestrictions = listOf("Codomain(g) subset Domain(f)"),
            boundaryConditions = listOf("f(f^(-1)(x)) = x for all x in codomain"),
            commonTraps = listOf("Writing f^(-1) o g^(-1) without reversing order"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_cauchy_functional",
            formulaName = "Cauchy Functional Equation Standard Forms",
            formulaExpression = "f(x+y)=f(x)+f(y) => f(x)=cx; f(x+y)=f(x)f(y) => f(x)=a^x",
            latexOrFormatted = "f(x+y) = f(x) + f(y) \\implies f(x) = cx, \\quad f(x+y) = f(x)f(y) \\implies f(x) = a^x",
            chapterId = MathSetsRelationsFunctionsChapterData.CHAPTER_ID,
            conceptId = "c_math_composite_inverse_functions",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("f(x)" to "Continuous or differentiable function"),
            domainRestrictions = listOf("x, y in R"),
            boundaryConditions = listOf("f(xy) = f(x) + f(y) => f(x) = c ln(x) for x > 0"),
            commonTraps = listOf("Assuming linearity without continuity or differentiability at a point"),
            examRelevance = "HIGH",
            examPathway = MathematicsExamScope.JEE_ADVANCED
        ),

        // ====================================================================
        // CHAPTER 2: COMPLEX NUMBERS & QUADRATIC EQUATIONS
        // ====================================================================
        // Concept 4: Quadratic Equations & Location of Roots
        MathematicsFormulaMetadata(
            id = "form_math_newtons_sum",
            formulaName = "Newton's Sum Formula for Power Sums of Roots",
            formulaExpression = "a S_n + b S_(n-1) + c S_(n-2) = 0",
            latexOrFormatted = "a S_n + b S_{n-1} + c S_{n-2} = 0",
            chapterId = MathComplexQuadraticChapterData.CHAPTER_ID,
            conceptId = "c_math_quadratic_equations",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("a, b, c" to "Coefficients of ax^2 + bx + c = 0", "S_n" to "alpha^n + beta^n or alpha^n - beta^n"),
            domainRestrictions = listOf("n >= 2, a != 0"),
            boundaryConditions = listOf("Valid for linear combinations p alpha^n + q beta^n"),
            commonTraps = listOf("Sign confusion: remember standard form has +b and +c"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_location_of_roots",
            formulaName = "Location of Roots (Number k Between Roots)",
            formulaExpression = "a * f(k) < 0",
            latexOrFormatted = "a \\cdot f(k) < 0",
            chapterId = MathComplexQuadraticChapterData.CHAPTER_ID,
            conceptId = "c_math_quadratic_equations",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("f(x)" to "ax^2 + bx + c", "k" to "Real number lying between roots"),
            domainRestrictions = listOf("a != 0, k in R"),
            boundaryConditions = listOf("Guarantees D > 0 automatically without separate discriminant check"),
            commonTraps = listOf("Adding redundant condition D >= 0 when a f(k) < 0 already implies D > 0"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // Concept 5: Complex Numbers Modulus, Argument & Argand Geometry
        MathematicsFormulaMetadata(
            id = "form_math_triangle_inequality_complex",
            formulaName = "Complex Triangle Inequality",
            formulaExpression = "||z1| - |z2|| <= |z1 +- z2| <= |z1| + |z2|",
            latexOrFormatted = "||z_1| - |z_2|| \\le |z_1 \\pm z_2| \\le |z_1| + |z_2|",
            chapterId = MathComplexQuadraticChapterData.CHAPTER_ID,
            conceptId = "c_math_complex_algebra_argand",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("z1, z2" to "Complex numbers", "|z|" to "Modulus"),
            domainRestrictions = listOf("z1, z2 in C"),
            boundaryConditions = listOf("Equality holds iff Arg(z1) = Arg(z2)"),
            commonTraps = listOf("Applying equality without checking if origin, z1, z2 are collinear"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_complex_rotation",
            formulaName = "Rotation Theorem in Complex Plane",
            formulaExpression = "(z3 - z0) / (z1 - z0) = (|z3 - z0| / |z1 - z0|) e^(i theta)",
            latexOrFormatted = "\\frac{z_3 - z_0}{z_1 - z_0} = \\left|\\frac{z_3 - z_0}{z_1 - z_0}\\right| e^{i \\theta}",
            chapterId = MathComplexQuadraticChapterData.CHAPTER_ID,
            conceptId = "c_math_complex_algebra_argand",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("z0" to "Pivot point", "theta" to "Angle of rotation counter-clockwise"),
            domainRestrictions = listOf("z1 != z0"),
            boundaryConditions = listOf("For equilateral triangle: z1^2 + z2^2 + z3^2 = z1 z2 + z2 z3 + z3 z1"),
            commonTraps = listOf("Clockwise rotation requires negative angle -theta"),
            examRelevance = "HIGH",
            examPathway = MathematicsExamScope.JEE_ADVANCED
        ),

        // Concept 6: Cube Roots of Unity & De Moivre's Theorem
        MathematicsFormulaMetadata(
            id = "form_math_cube_roots_unity",
            formulaName = "Cube Roots of Unity Sum and Product",
            formulaExpression = "1 + omega + omega^2 = 0 and omega^3 = 1",
            latexOrFormatted = "1 + \\omega + \\omega^2 = 0, \\quad \\omega^3 = 1",
            chapterId = MathComplexQuadraticChapterData.CHAPTER_ID,
            conceptId = "c_math_cube_roots_demoivre",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("omega" to "-1/2 + i sqrt(3)/2 = e^(i 2pi/3)"),
            domainRestrictions = listOf("omega is non-real root of z^3 = 1"),
            boundaryConditions = listOf("omega^(3k) = 1, omega^(3k+1) = omega, omega^(3k+2) = omega^2"),
            commonTraps = listOf("Writing 1 + omega = omega^2 (it is -omega^2)"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_demoivre_theorem",
            formulaName = "De Moivre's Theorem",
            formulaExpression = "(cos theta + i sin theta)^n = cos(n theta) + i sin(n theta)",
            latexOrFormatted = "(\\cos \\theta + i \\sin \\theta)^n = \\cos(n \\theta) + i \\sin(n \\theta)",
            chapterId = MathComplexQuadraticChapterData.CHAPTER_ID,
            conceptId = "c_math_cube_roots_demoivre",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("theta" to "Real argument", "n" to "Integer or rational index"),
            domainRestrictions = listOf("theta in R"),
            boundaryConditions = listOf("If n is rational p/q, gives q distinct values"),
            commonTraps = listOf("Applying theorem to (sin theta + i cos theta) without converting to cis form"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // ====================================================================
        // CHAPTER 3: MATRICES & DETERMINANTS
        // ====================================================================
        // Concept 7: Matrix Operations & Properties
        MathematicsFormulaMetadata(
            id = "form_math_matrix_trace",
            formulaName = "Properties of Matrix Trace",
            formulaExpression = "Tr(AB) = Tr(BA) and Tr(A + B) = Tr(A) + Tr(B)",
            latexOrFormatted = "\\text{Tr}(AB) = \\text{Tr}(BA), \\quad \\text{Tr}(A + B) = \\text{Tr}(A) + \\text{Tr}(B)",
            chapterId = MathMatricesDeterminantsChapterData.CHAPTER_ID,
            conceptId = "c_math_matrices_types_operations",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("A, B" to "Square matrices of same order"),
            domainRestrictions = listOf("A and B must be square matrices"),
            boundaryConditions = listOf("Tr(kA) = k Tr(A)"),
            commonTraps = listOf("Assuming Tr(AB) = Tr(A)Tr(B) (trace is NOT multiplicative)"),
            examRelevance = "HIGH",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_matrix_transpose",
            formulaName = "Reversal Law of Matrix Transpose and Inverse",
            formulaExpression = "(AB)^T = B^T A^T and (AB)^(-1) = B^(-1) A^(-1)",
            latexOrFormatted = "(AB)^T = B^T A^T, \\quad (AB)^{-1} = B^{-1} A^{-1}",
            chapterId = MathMatricesDeterminantsChapterData.CHAPTER_ID,
            conceptId = "c_math_matrices_types_operations",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("A, B" to "Conformable matrices"),
            domainRestrictions = listOf("AB must be defined and invertible for inverse"),
            boundaryConditions = listOf("Generalizes to (A1 A2 ... An)^T = An^T ... A1^T"),
            commonTraps = listOf("Forgetting to reverse product order"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // Concept 8: Determinants, Adjoint & Inverse
        MathematicsFormulaMetadata(
            id = "form_math_adjoint_properties",
            formulaName = "Adjoint Determinant Power Property",
            formulaExpression = "|adj(A)| = |A|^(n - 1) and |adj(adj(A))| = |A|^((n - 1)^2)",
            latexOrFormatted = "|\\text{adj}(A)| = |A|^{n-1}, \\quad |\\text{adj}(\\text{adj}(A))| = |A|^{(n-1)^2}",
            chapterId = MathMatricesDeterminantsChapterData.CHAPTER_ID,
            conceptId = "c_math_determinants_adjoint_inverse",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("A" to "Square matrix of order n", "|A|" to "Determinant of A"),
            domainRestrictions = listOf("n >= 2, A is square"),
            boundaryConditions = listOf("If |A| = 0, |adj(A)| = 0"),
            commonTraps = listOf("Using |A|^n instead of |A|^(n-1)"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_scalar_determinant",
            formulaName = "Determinant Scalar Factor Property",
            formulaExpression = "|k A| = k^n |A|",
            latexOrFormatted = "|k A| = k^n |A|",
            chapterId = MathMatricesDeterminantsChapterData.CHAPTER_ID,
            conceptId = "c_math_determinants_adjoint_inverse",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("k" to "Scalar", "n" to "Order of square matrix A"),
            domainRestrictions = listOf("n in Natural numbers"),
            boundaryConditions = listOf("k can be negative; (-1)^n sign flip for odd n"),
            commonTraps = listOf("Pulling k out without raising to power n"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // Concept 9: Systems of Linear Equations & Cramer's Rule
        MathematicsFormulaMetadata(
            id = "form_math_cramers_rule",
            formulaName = "Cramer's Rule for 3x3 Linear Systems",
            formulaExpression = "x = Delta_x / Delta, y = Delta_y / Delta, z = Delta_z / Delta",
            latexOrFormatted = "x = \\frac{\\Delta_x}{\\Delta}, \\quad y = \\frac{\\Delta_y}{\\Delta}, \\quad z = \\frac{\\Delta_z}{\\Delta}",
            chapterId = MathMatricesDeterminantsChapterData.CHAPTER_ID,
            conceptId = "c_math_system_linear_equations",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("Delta" to "Coefficient determinant", "Delta_i" to "Substituted determinant"),
            domainRestrictions = listOf("Delta != 0 for unique solution"),
            boundaryConditions = listOf("When Δ = 0, use row reduction or compare the coefficient and augmented ranks. All replacement determinants being zero does not prove consistency."),
            commonTraps = listOf("Assuming Delta = 0 and Delta_i = 0 always gives infinite solutions"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_homogeneous_system",
            formulaName = "Non-Trivial Solution for Homogeneous System AX = 0",
            formulaExpression = "|A| = 0",
            latexOrFormatted = "|A| = 0",
            chapterId = MathMatricesDeterminantsChapterData.CHAPTER_ID,
            conceptId = "c_math_system_linear_equations",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("A" to "Coefficient matrix of order n"),
            domainRestrictions = listOf("Homogeneous system with constant vector zero"),
            boundaryConditions = listOf("If |A| != 0, only trivial solution X = 0 exists"),
            commonTraps = listOf("Searching for constants when right-hand side is identically 0"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // ====================================================================
        // CHAPTER 4: PERMUTATIONS & COMBINATIONS
        // ====================================================================
        // Concept 10: Fundamental Counting & Permutations
        MathematicsFormulaMetadata(
            id = "form_math_circular_permutations",
            formulaName = "Circular Permutations Formula",
            formulaExpression = "(n - 1)! for directed; (n - 1)! / 2 for necklace/garland",
            latexOrFormatted = "P_{\\text{circle}} = (n - 1)!, \\quad P_{\\text{necklace}} = \\frac{(n - 1)!}{2}",
            chapterId = MathPermutationsCombinationsChapterData.CHAPTER_ID,
            conceptId = "c_math_counting_permutations",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("n" to "Number of distinct objects arranged around circle"),
            domainRestrictions = listOf("n >= 2"),
            boundaryConditions = listOf("Divide by 2 when clockwise and anticlockwise are indistinguishable"),
            commonTraps = listOf("Using n! instead of (n - 1)!"),
            examRelevance = "HIGH",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_repeated_permutations",
            formulaName = "Permutations with Identical Objects",
            formulaExpression = "n! / (p! * q! * r!)",
            latexOrFormatted = "\\frac{n!}{p! \\, q! \\, r!}",
            chapterId = MathPermutationsCombinationsChapterData.CHAPTER_ID,
            conceptId = "c_math_counting_permutations",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("n" to "Total items", "p, q, r" to "Multiplicities of identical items"),
            domainRestrictions = listOf("p + q + r <= n"),
            boundaryConditions = listOf("Standard multinomial coefficient"),
            commonTraps = listOf("Forgetting to divide by factorials of identical objects"),
            examRelevance = "HIGH",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // Concept 11: Combinations & Group Formation
        MathematicsFormulaMetadata(
            id = "form_math_stars_and_bars",
            formulaName = "Stars and Bars (Non-Negative Integer Solutions)",
            formulaExpression = "(n + r - 1) C (r - 1)",
            latexOrFormatted = "\\binom{n + r - 1}{r - 1}",
            chapterId = MathPermutationsCombinationsChapterData.CHAPTER_ID,
            conceptId = "c_math_combinations_grouping",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("n" to "Identical items", "r" to "Distinct boxes / variables"),
            domainRestrictions = listOf("x_i >= 0, n >= 0, r >= 1"),
            boundaryConditions = listOf("For positive solutions x_i >= 1: use (n - 1) C (r - 1)"),
            commonTraps = listOf("Using non-negative formula when variables must be strictly positive"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_group_distribution",
            formulaName = "Division of Items into Equal Groups",
            formulaExpression = "(m n)! / [ (m!)^n * n! ]",
            latexOrFormatted = "\\frac{(mn)!}{(m!)^n \\, n!}",
            chapterId = MathPermutationsCombinationsChapterData.CHAPTER_ID,
            conceptId = "c_math_combinations_grouping",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("mn" to "Total distinct items", "m" to "Size of each group", "n" to "Number of groups"),
            domainRestrictions = listOf("m, n >= 1"),
            boundaryConditions = listOf("If groups are distributed to n distinct persons, multiply by n!"),
            commonTraps = listOf("Dividing by n! when groups are explicitly named or assigned to persons"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.JEE_ADVANCED
        ),

        // Concept 12: Derangements & Inclusion-Exclusion
        MathematicsFormulaMetadata(
            id = "form_math_derangements",
            formulaName = "Derangements Formula D_n",
            formulaExpression = "D_n = n! Sum_(k=0)^n ((-1)^k / k!)",
            latexOrFormatted = "D_n = n! \\sum_{k=0}^n \\frac{(-1)^k}{k!}",
            chapterId = MathPermutationsCombinationsChapterData.CHAPTER_ID,
            conceptId = "c_math_derangements_inclusion_exclusion",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("n" to "Number of items deranged"),
            domainRestrictions = listOf("n >= 1, integer"),
            boundaryConditions = listOf("D_1 = 0, D_2 = 1, D_3 = 2, D_4 = 9, D_5 = 44"),
            commonTraps = listOf("Thinking D_4 is 4! - 1"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.JEE_ADVANCED
        ),
        MathematicsFormulaMetadata(
            id = "form_math_pie_formula",
            formulaName = "Principle of Inclusion-Exclusion (PIE 3 Sets)",
            formulaExpression = "n(A u B u C) = Sum n(A) - Sum n(A n B) + n(A n B n C)",
            latexOrFormatted = "n(A \\cup B \\cup C) = \\sum n(A) - \\sum n(A \\cap B) + n(A \\cap B \\cap C)",
            chapterId = MathPermutationsCombinationsChapterData.CHAPTER_ID,
            conceptId = "c_math_derangements_inclusion_exclusion",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("A, B, C" to "Finite sets"),
            domainRestrictions = listOf("All sets finite"),
            boundaryConditions = listOf("Alternating sum generalizes to n sets"),
            commonTraps = listOf("Adding pairwise intersections instead of subtracting"),
            examRelevance = "HIGH",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // ====================================================================
        // CHAPTER 5: BINOMIAL THEOREM & SEQUENCES
        // ====================================================================
        // Concept 13: Binomial Expansion & General Term
        MathematicsFormulaMetadata(
            id = "form_math_binomial_general_term",
            formulaName = "General Term in Binomial Expansion (x + y)^n",
            formulaExpression = "T_(r+1) = (n C r) x^(n - r) y^r",
            latexOrFormatted = "T_{r+1} = \\binom{n}{r} x^{n-r} y^r",
            chapterId = MathBinomialSequencesChapterData.CHAPTER_ID,
            conceptId = "c_math_binomial_theorem",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("n" to "Positive integer power", "r" to "Term index (0 <= r <= n)"),
            domainRestrictions = listOf("n in N, 0 <= r <= n"),
            boundaryConditions = listOf("Total number of terms is n + 1"),
            commonTraps = listOf("Confusing rth term with T_(r+1) where exponent of second term is r"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_binomial_numerically_greatest",
            formulaName = "Numerically Greatest Term (NGT) in (1 + x)^n",
            formulaExpression = "r = floor( (n + 1)|x| / (|x| + 1) )",
            latexOrFormatted = "r = \\left\\lfloor \\frac{(n + 1)|x|}{|x| + 1} \\right\\rfloor",
            chapterId = MathBinomialSequencesChapterData.CHAPTER_ID,
            conceptId = "c_math_binomial_theorem",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("n" to "Power", "x" to "Real number"),
            domainRestrictions = listOf("n in N"),
            boundaryConditions = listOf("If (n+1)|x|/(|x|+1) = integer p, both T_p and T_(p+1) are equal and greatest"),
            commonTraps = listOf("Ignoring absolute value |x| when x is negative"),
            examRelevance = "HIGH",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // Concept 14: Binomial Coefficients & Calculus of Series
        MathematicsFormulaMetadata(
            id = "form_math_vandermonde_convolution",
            formulaName = "Vandermonde's Convolution Identity",
            formulaExpression = "Sum_(k=0)^n (n C k)^2 = (2n C n)",
            latexOrFormatted = "\\sum_{k=0}^n \\binom{n}{k}^2 = \\binom{2n}{n}",
            chapterId = MathBinomialSequencesChapterData.CHAPTER_ID,
            conceptId = "c_math_binomial_series_calculus",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("n" to "Positive integer index"),
            domainRestrictions = listOf("n in N"),
            boundaryConditions = listOf("Weighted sum: Sum r (n C r)^2 = (n/2) (2n C n)"),
            commonTraps = listOf("Confusing (2n C n) with 2(n C n)"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_binomial_derivative_sum",
            formulaName = "Sum of r * (n C r) Series",
            formulaExpression = "Sum_(r=1)^n r * (n C r) = n * 2^(n - 1)",
            latexOrFormatted = "\\sum_{r=1}^n r \\binom{n}{r} = n 2^{n-1}",
            chapterId = MathBinomialSequencesChapterData.CHAPTER_ID,
            conceptId = "c_math_binomial_series_calculus",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("n" to "Binomial index"),
            domainRestrictions = listOf("n in N"),
            boundaryConditions = listOf("Derived by differentiating (1 + x)^n and setting x = 1"),
            commonTraps = listOf("Using n * 2^n instead of n * 2^(n-1)"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // Concept 15: Sequences, Progressions & Means
        MathematicsFormulaMetadata(
            id = "form_math_infinite_agp",
            formulaName = "Sum to Infinity of an AGP",
            formulaExpression = "S_inf = a / (1 - r) + (d * r) / (1 - r)^2",
            latexOrFormatted = "S_\\infty = \\frac{a}{1 - r} + \\frac{d \\cdot r}{(1 - r)^2}",
            chapterId = MathBinomialSequencesChapterData.CHAPTER_ID,
            conceptId = "c_math_sequences_progressions",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("a" to "First term", "d" to "Common difference", "r" to "Common ratio"),
            domainRestrictions = listOf("|r| < 1"),
            boundaryConditions = listOf("Diverges if |r| >= 1"),
            commonTraps = listOf("Applying formula when common ratio |r| >= 1"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_am_gm_hm",
            formulaName = "AM-GM-HM Inequality for Positive Real Numbers",
            formulaExpression = "AM >= GM >= HM, with equality iff all numbers are equal",
            latexOrFormatted = "\\frac{a_1 + \\dots + a_n}{n} \\ge \\sqrt[n]{a_1 \\dots a_n} \\ge \\frac{n}{\\frac{1}{a_1} + \\dots + \\frac{1}{a_n}}",
            chapterId = MathBinomialSequencesChapterData.CHAPTER_ID,
            conceptId = "c_math_sequences_progressions",
            subDiscipline = MathematicsSubDiscipline.ALGEBRA,
            variableDefinitions = mapOf("a_i" to "Positive real numbers"),
            domainRestrictions = listOf("a_i > 0 for all i"),
            boundaryConditions = listOf("Equality holds iff a_1 = a_2 = ... = a_n"),
            commonTraps = listOf("Applying AM-GM when terms can take negative values"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // ====================================================================
        // CHAPTER 6: LIMITS, CONTINUITY & DIFFERENTIABILITY
        // ====================================================================
        // Concept 16: Limits Evaluation & Indeterminate Forms
        MathematicsFormulaMetadata(
            id = "form_math_one_to_infinity_limit",
            formulaName = "1^Infinity Indeterminate Form Formula",
            formulaExpression = "lim [f(x)]^(g(x)) = e^(lim [f(x) - 1] * g(x))",
            latexOrFormatted = "\\lim [f(x)]^{g(x)} = e^{\\lim [f(x) - 1] \\cdot g(x)}",
            chapterId = MathLimitsContinuityChapterData.CHAPTER_ID,
            conceptId = "c_math_limits_evaluation",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("f(x)" to "Base approaching 1", "g(x)" to "Exponent approaching infinity"),
            domainRestrictions = listOf("lim f(x) = 1, lim g(x) = +-inf"),
            boundaryConditions = listOf("Must be in 1^inf form; not valid for 0^0 or inf^0"),
            commonTraps = listOf("Forgetting the exponential base e in the final result"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_standard_trig_limit",
            formulaName = "Standard Trigonometric and Exponential Limits",
            formulaExpression = "lim_(x->0) sin(x)/x = 1 and lim_(x->0) (e^x - 1)/x = 1",
            latexOrFormatted = "\\lim_{x \\to 0} \\frac{\\sin x}{x} = 1, \\quad \\lim_{x \\to 0} \\frac{e^x - 1}{x} = 1",
            chapterId = MathLimitsContinuityChapterData.CHAPTER_ID,
            conceptId = "c_math_limits_evaluation",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("x" to "Argument measured in radians"),
            domainRestrictions = listOf("x in radians, x != 0"),
            boundaryConditions = listOf("lim (1 - cos x)/x^2 = 1/2"),
            commonTraps = listOf("Using formula when angle is in degrees without converting to radians"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // Concept 17: Continuity & Intermediate Value Theorem
        MathematicsFormulaMetadata(
            id = "form_math_ivt",
            formulaName = "Intermediate Value Theorem (IVT)",
            formulaExpression = "f(a) * f(b) < 0 => exists c in (a, b) such that f(c) = 0",
            latexOrFormatted = "f(a) \\cdot f(b) < 0 \\implies \\exists c \\in (a, b) : f(c) = 0",
            chapterId = MathLimitsContinuityChapterData.CHAPTER_ID,
            conceptId = "c_math_continuity_ivt",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("f(x)" to "Continuous function on [a, b]", "c" to "Root in open interval"),
            domainRestrictions = listOf("f must be strictly continuous on closed interval [a, b]"),
            boundaryConditions = listOf("Guarantees at least one root; odd number of roots if roots are simple"),
            commonTraps = listOf("Applying IVT without confirming continuity throughout [a, b]"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_continuity_condition",
            formulaName = "Continuity Condition at a Point x = a",
            formulaExpression = "lim_(x->a-) f(x) = lim_(x->a+) f(x) = f(a)",
            latexOrFormatted = "\\lim_{x \\to a^-} f(x) = \\lim_{x \\to a^+} f(x) = f(a)",
            chapterId = MathLimitsContinuityChapterData.CHAPTER_ID,
            conceptId = "c_math_continuity_ivt",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("a" to "Point in domain"),
            domainRestrictions = listOf("a in Domain(f)"),
            boundaryConditions = listOf("Both one-sided limits must exist, be finite, and equal f(a)"),
            commonTraps = listOf("Assuming existence of limit implies continuity (f(a) might be undefined)"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // Concept 18: Differentiability & Tangent Slopes
        MathematicsFormulaMetadata(
            id = "form_math_differentiability_definition",
            formulaName = "Differentiability Condition (LHD = RHD)",
            formulaExpression = "lim_(h->0) (f(a-h) - f(a))/(-h) = lim_(h->0) (f(a+h) - f(a))/h",
            latexOrFormatted = "f'(a^-) = f'(a^+) = \\lim_{h \\to 0} \\frac{f(a+h) - f(a)}{h}",
            chapterId = MathLimitsContinuityChapterData.CHAPTER_ID,
            conceptId = "c_math_differentiability",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("a" to "Point in open interval of domain"),
            domainRestrictions = listOf("f must be continuous at a as a prerequisite"),
            boundaryConditions = listOf("Sharp corner or vertical tangent => non-differentiable"),
            commonTraps = listOf("Assuming continuity implies differentiability (e.g. |x| at x = 0)"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_differentiable_product_rule",
            formulaName = "Product and Quotient Derivative Rules",
            formulaExpression = "(uv)' = u'v + uv' and (u/v)' = (u'v - uv') / v^2",
            latexOrFormatted = "(uv)' = u'v + uv', \\quad \\left(\\frac{u}{v}\\right)' = \\frac{u'v - uv'}{v^2}",
            chapterId = MathLimitsContinuityChapterData.CHAPTER_ID,
            conceptId = "c_math_differentiability",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("u, v" to "Differentiable functions of x"),
            domainRestrictions = listOf("v(x) != 0 for quotient rule"),
            boundaryConditions = listOf("Leibniz formula for nth derivative of product"),
            commonTraps = listOf("Sign flip in numerator of quotient rule"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // ====================================================================
        // CHAPTER 7: APPLICATIONS OF DERIVATIVES
        // ====================================================================
        // Concept 19: Tangents & Normals
        MathematicsFormulaMetadata(
            id = "form_math_tangent_normal_equations",
            formulaName = "Equations of Tangent and Normal to Curve y = f(x)",
            formulaExpression = "Tangent: y - y1 = m (x - x1); Normal: y - y1 = (-1/m) (x - x1)",
            latexOrFormatted = "y - y_1 = m(x - x_1), \\quad y - y_1 = -\\frac{1}{m}(x - x_1)",
            chapterId = MathApplicationsDerivativesChapterData.CHAPTER_ID,
            conceptId = "c_math_tangents_normals",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("m" to "f'(x1) evaluated at point of contact (x1, y1)"),
            domainRestrictions = listOf("f is differentiable at x1"),
            boundaryConditions = listOf("If m = 0: tangent is horizontal y = y1, normal is vertical x = x1"),
            commonTraps = listOf("Using slope of normal as m instead of -1/m"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_subtangent_subnormal",
            formulaName = "Length of Subtangent and Subnormal",
            formulaExpression = "Subtangent = |y / m|, Subnormal = |y * m|",
            latexOrFormatted = "\\text{Subtangent} = \\left|\\frac{y}{m}\\right|, \\quad \\text{Subnormal} = |y \\cdot m|",
            chapterId = MathApplicationsDerivativesChapterData.CHAPTER_ID,
            conceptId = "c_math_tangents_normals",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("y" to "Ordinate of point", "m" to "dy/dx"),
            domainRestrictions = listOf("m != 0 for subtangent"),
            boundaryConditions = listOf("Length of tangent = |y sqrt(1 + m^2) / m|"),
            commonTraps = listOf("Confusing subtangent with subnormal"),
            examRelevance = "HIGH",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // Concept 20: Monotonicity & Mean Value Theorems
        MathematicsFormulaMetadata(
            id = "form_math_lmvt",
            formulaName = "Lagrange's Mean Value Theorem (LMVT)",
            formulaExpression = "f'(c) = (f(b) - f(a)) / (b - a)",
            latexOrFormatted = "f'(c) = \\frac{f(b) - f(a)}{b - a}",
            chapterId = MathApplicationsDerivativesChapterData.CHAPTER_ID,
            conceptId = "c_math_monotonicity_theorems",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("f(x)" to "Continuous on [a, b], diff on (a, b)", "c" to "Interior point in (a, b)"),
            domainRestrictions = listOf("f must be continuous on [a, b] and differentiable on (a, b)"),
            boundaryConditions = listOf("c in open interval (a, b)"),
            commonTraps = listOf("Applying LMVT when function has a sharp corner or discontinuity in [a, b]"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_monotonicity_condition",
            formulaName = "Strict Monotonicity Criteria",
            formulaExpression = "f'(x) > 0 for strictly increasing; f'(x) < 0 for strictly decreasing",
            latexOrFormatted = "f'(x) > 0 \\implies \\text{Strictly Increasing}, \\quad f'(x) < 0 \\implies \\text{Strictly Decreasing}",
            chapterId = MathApplicationsDerivativesChapterData.CHAPTER_ID,
            conceptId = "c_math_monotonicity_theorems",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("f'(x)" to "First derivative on interval"),
            domainRestrictions = listOf("Valid on interval I"),
            boundaryConditions = listOf("f'(x) can equal 0 at isolated discrete points without violating strict monotonicity"),
            commonTraps = listOf("Thinking f'(x) = 0 at a single point (like x = 0 for x^3) destroys strict increase"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // Concept 21: Maxima & Minima Optimization
        MathematicsFormulaMetadata(
            id = "form_math_second_derivative_test",
            formulaName = "Second Derivative Test for Local Extrema",
            formulaExpression = "f'(c) = 0 and f''(c) < 0 => Local Max; f'(c) = 0 and f''(c) > 0 => Local Min",
            latexOrFormatted = "f'(c) = 0, \\; f''(c) < 0 \\implies \\text{Local Max}; \\quad f'(c) = 0, \\; f''(c) > 0 \\implies \\text{Local Min}",
            chapterId = MathApplicationsDerivativesChapterData.CHAPTER_ID,
            conceptId = "c_math_maxima_minima",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("c" to "Critical point where f'(c) = 0"),
            domainRestrictions = listOf("f must be twice differentiable at c"),
            boundaryConditions = listOf("If f''(c) = 0, test is inconclusive (use higher derivatives or sign chart)"),
            commonTraps = listOf("Conflating f''(c) < 0 with minimum (negative curvature means concave down = maximum)"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_point_of_inflection",
            formulaName = "Point of Inflection Criteria",
            formulaExpression = "f''(c) = 0 or undefined, and f''(x) changes sign across c",
            latexOrFormatted = "f''(c) = 0 \\quad \\text{and} \\quad f''(x) \\text{ changes sign across } c",
            chapterId = MathApplicationsDerivativesChapterData.CHAPTER_ID,
            conceptId = "c_math_maxima_minima",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("c" to "Inflection point coordinates (c, f(c))"),
            domainRestrictions = listOf("f must be continuous at c"),
            boundaryConditions = listOf("f''(c) = 0 alone is not sufficient; sign change is mandatory (e.g. x^4 has f''(0)=0 but no inflection)"),
            commonTraps = listOf("Declaring x=0 as inflection point for f(x)=x^4"),
            examRelevance = "HIGH",
            examPathway = MathematicsExamScope.JEE_ADVANCED
        ),

        // ====================================================================
        // CHAPTER 8: INTEGRAL CALCULUS
        // ====================================================================
        // Concept 22: Indefinite Integration Techniques
        MathematicsFormulaMetadata(
            id = "form_math_integration_by_parts",
            formulaName = "Integration by Parts (ILATE Rule)",
            formulaExpression = "Integral u v dx = u Integral v dx - Integral [ u' Integral v dx ] dx",
            latexOrFormatted = "\\int u v \\, dx = u \\int v \\, dx - \\int \\left( u' \\int v \\, dx \\right) dx",
            chapterId = MathIntegralCalculusChapterData.CHAPTER_ID,
            conceptId = "c_math_indefinite_integration",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("u" to "First function chosen via ILATE", "v" to "Second readily integrable function"),
            domainRestrictions = listOf("u differentiable, v integrable"),
            boundaryConditions = listOf("ILATE: Inverse, Logarithmic, Algebraic, Trigonometric, Exponential"),
            commonTraps = listOf("Choosing difficult-to-integrate function as v"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_exp_fx_plus_fprimex",
            formulaName = "Exponential Classic Integral Identity",
            formulaExpression = "Integral e^x [ f(x) + f'(x) ] dx = e^x f(x) + C",
            latexOrFormatted = "\\int e^x [f(x) + f'(x)] \\, dx = e^x f(x) + C",
            chapterId = MathIntegralCalculusChapterData.CHAPTER_ID,
            conceptId = "c_math_indefinite_integration",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("f(x)" to "Differentiable function"),
            domainRestrictions = listOf("Standard indefinite integral"),
            boundaryConditions = listOf("Extended form: Integral e^(kx) [ k f(x) + f'(x) ] dx = e^(kx) f(x) + C"),
            commonTraps = listOf("Missing the factor k when exponent is e^(kx)"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // Concept 23: Definite Integrals & King's Rule
        MathematicsFormulaMetadata(
            id = "form_math_kings_rule",
            formulaName = "King's Rule of Definite Integrals",
            formulaExpression = "Integral_a^b f(x) dx = Integral_a^b f(a + b - x) dx",
            latexOrFormatted = "\\int_a^b f(x) \\, dx = \\int_a^b f(a + b - x) \\, dx",
            chapterId = MathIntegralCalculusChapterData.CHAPTER_ID,
            conceptId = "c_math_definite_integrals_properties",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("f(x)" to "Integrable function on [a, b]"),
            domainRestrictions = listOf("f must be integrable on [a, b]"),
            boundaryConditions = listOf("Special case a=0: Integral_0^a f(x) dx = Integral_0^a f(a - x) dx"),
            commonTraps = listOf("Replacing x with a - x instead of a + b - x when lower limit is non-zero"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_leibniz_differentiation",
            formulaName = "Leibniz Rule for Differentiation of Definite Integral",
            formulaExpression = "d/dx [ Integral_(u(x))^(v(x)) f(t) dt ] = f(v(x)) v'(x) - f(u(x)) u'(x)",
            latexOrFormatted = "\\frac{d}{dx} \\left[ \\int_{u(x)}^{v(x)} f(t) \\, dt \\right] = f(v(x)) v'(x) - f(u(x)) u'(x)",
            chapterId = MathIntegralCalculusChapterData.CHAPTER_ID,
            conceptId = "c_math_definite_integrals_properties",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("u(x), v(x)" to "Differentiable limits", "f(t)" to "Continuous integrand"),
            domainRestrictions = listOf("u(x), v(x) differentiable"),
            boundaryConditions = listOf("If integrand contains x, add Integral (partial f / partial x) dt"),
            commonTraps = listOf("Forgetting to multiply by chain rule derivatives v'(x) and u'(x)"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.JEE_ADVANCED
        ),

        // Concept 24: Area Under Bounded Curves
        MathematicsFormulaMetadata(
            id = "form_math_area_between_curves",
            formulaName = "Area Enclosed Between Two Curves",
            formulaExpression = "A = Integral_a^b |f(x) - g(x)| dx",
            latexOrFormatted = "A = \\int_a^b |f(x) - g(x)| \\, dx",
            chapterId = MathIntegralCalculusChapterData.CHAPTER_ID,
            conceptId = "c_math_area_bounded_curves",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("f(x), g(x)" to "Intersecting curves", "a, b" to "x-coordinates of intersection"),
            domainRestrictions = listOf("f and g continuous on [a, b]"),
            boundaryConditions = listOf("Split integral wherever f(x) - g(x) changes sign"),
            commonTraps = listOf("Omitting absolute value leading to canceling positive and negative areas"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_parabola_line_area_shortcut",
            formulaName = "Area Between Parabola y^2 = 4ax and Line y = mx",
            formulaExpression = "A = (8 * a^2) / (3 * m^3)",
            latexOrFormatted = "A = \\frac{8 a^2}{3 m^3}",
            chapterId = MathIntegralCalculusChapterData.CHAPTER_ID,
            conceptId = "c_math_area_bounded_curves",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("a" to "Focal length of parabola", "m" to "Slope of line passing through origin"),
            domainRestrictions = listOf("m > 0, a > 0"),
            boundaryConditions = listOf("Area between y^2 = 4ax and x^2 = 4by is (16 ab)/3"),
            commonTraps = listOf("Using formula when line does not pass through vertex"),
            examRelevance = "HIGH",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // ====================================================================
        // CHAPTER 9: DIFFERENTIAL EQUATIONS
        // ====================================================================
        // Concept 25: Order, Degree & Formation of DE
        MathematicsFormulaMetadata(
            id = "form_math_order_degree_rules",
            formulaName = "Order and Degree Determination Rules",
            formulaExpression = "Order = highest derivative; Degree = power of highest derivative when polynomial in derivatives",
            latexOrFormatted = "\\text{Order} = \\max(k) \\text{ for } \\frac{d^k y}{dx^k}, \\quad \\text{Degree} = \\text{Power after rationalizing}",
            chapterId = MathDifferentialEquationsChapterData.CHAPTER_ID,
            conceptId = "c_math_order_degree_formation",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("k" to "Derivative order"),
            domainRestrictions = listOf("DE must be expressible as polynomial in derivatives for degree to exist"),
            boundaryConditions = listOf("Degree is undefined if derivatives appear inside sin, ln, exp"),
            commonTraps = listOf("Declaring degree of sin(dy/dx) = y as 1 (degree is undefined!)"),
            examRelevance = "HIGH",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_de_formation_constants",
            formulaName = "Formation of DE: Order Equals Number of Essential Constants",
            formulaExpression = "Order of DE = Number of independent arbitrary constants in family of curves",
            latexOrFormatted = "\\text{Order} = \\text{Number of independent essential arbitrary constants}",
            chapterId = MathDifferentialEquationsChapterData.CHAPTER_ID,
            conceptId = "c_math_order_degree_formation",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("Constants" to "Arbitrary parameters in curve equation"),
            domainRestrictions = listOf("Constants must be algebraically independent"),
            boundaryConditions = listOf("e.g. y = A e^(x + B) = (A e^B) e^x has only 1 essential constant"),
            commonTraps = listOf("Counting dependent constants separately (e.g. A + B can be replaced by C)"),
            examRelevance = "HIGH",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // Concept 26: Variable Separable & Homogeneous DEs
        MathematicsFormulaMetadata(
            id = "form_math_separable_de",
            formulaName = "Variable Separable Form",
            formulaExpression = "f(y) dy = g(x) dx => Integral f(y) dy = Integral g(x) dx + C",
            latexOrFormatted = "f(y) \\, dy = g(x) \\, dx \\implies \\int f(y) \\, dy = \\int g(x) \\, dx + C",
            chapterId = MathDifferentialEquationsChapterData.CHAPTER_ID,
            conceptId = "c_math_separable_homogeneous_de",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("f(y)" to "Function of y alone", "g(x)" to "Function of x alone"),
            domainRestrictions = listOf("Separable into single variable differentials"),
            boundaryConditions = listOf("Singular solutions occur where dividing expression vanishes"),
            commonTraps = listOf("Losing solutions when dividing by expressions that can be zero"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_homogeneous_substitution",
            formulaName = "Homogeneous DE Substitution Form",
            formulaExpression = "dy/dx = F(y/x) => Put y = v x => v + x (dv/dx) = F(v)",
            latexOrFormatted = "\\frac{dy}{dx} = F\\left(\\frac{y}{x}\\right) \\implies y = vx, \\quad v + x \\frac{dv}{dx} = F(v)",
            chapterId = MathDifferentialEquationsChapterData.CHAPTER_ID,
            conceptId = "c_math_separable_homogeneous_de",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("v" to "Auxiliary variable v = y/x"),
            domainRestrictions = listOf("x != 0"),
            boundaryConditions = listOf("Transforms homogeneous DE into variable separable form in v and x"),
            commonTraps = listOf("Forgetting to replace dy/dx with v + x (dv/dx)"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // Concept 27: Linear, Bernoulli & Exact DEs
        MathematicsFormulaMetadata(
            id = "form_math_linear_de_if",
            formulaName = "Integrating Factor for Linear Differential Equation",
            formulaExpression = "IF = e^(Integral P(x) dx), and y * IF = Integral [Q(x) * IF] dx + C",
            latexOrFormatted = "\\text{IF} = e^{\\int P(x) \\, dx}, \\quad y \\cdot \\text{IF} = \\int [Q(x) \\cdot \\text{IF}] \\, dx + C",
            chapterId = MathDifferentialEquationsChapterData.CHAPTER_ID,
            conceptId = "c_math_linear_bernoulli_exact_de",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("P(x)" to "Coefficient of y in standard form dy/dx + P y = Q", "IF" to "Integrating factor"),
            domainRestrictions = listOf("Coefficient of dy/dx must be strictly 1"),
            boundaryConditions = listOf("Valid on intervals where P(x) and Q(x) are continuous"),
            commonTraps = listOf("Applying formula when coefficient of dy/dx is not 1"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_bernoulli_substitution",
            formulaName = "Bernoulli Differential Equation Reduction",
            formulaExpression = "dy/dx + P y = Q y^n => Divide by y^n and put z = y^(1-n)",
            latexOrFormatted = "\\frac{dy}{dx} + P y = Q y^n \\implies \\frac{1}{1-n} \\frac{dz}{dx} + P z = Q",
            chapterId = MathDifferentialEquationsChapterData.CHAPTER_ID,
            conceptId = "c_math_linear_bernoulli_exact_de",
            subDiscipline = MathematicsSubDiscipline.CALCULUS,
            variableDefinitions = mapOf("n" to "Power of non-linear y term (n != 0, 1)", "z" to "Transformed variable y^(1-n)"),
            domainRestrictions = listOf("n != 0, n != 1"),
            boundaryConditions = listOf("Transforms into linear first order DE in z"),
            commonTraps = listOf("Forgetting the factor 1/(1-n) multiplying dz/dx"),
            examRelevance = "HIGH",
            examPathway = MathematicsExamScope.JEE_ADVANCED
        ),

        // ====================================================================
        // CHAPTER 10: COORDINATE GEOMETRY & CONICS
        // ====================================================================
        // Concept 28: Straight Lines & Family of Lines
        MathematicsFormulaMetadata(
            id = "form_math_perpendicular_distance",
            formulaName = "Perpendicular Distance of Point from Straight Line",
            formulaExpression = "d = |a x1 + b y1 + c| / sqrt(a^2 + b^2)",
            latexOrFormatted = "d = \\frac{|a x_1 + b y_1 + c|}{\\sqrt{a^2 + b^2}}",
            chapterId = MathCoordinateGeometryChapterData.CHAPTER_ID,
            conceptId = "c_math_straight_lines_pair",
            subDiscipline = MathematicsSubDiscipline.COORDINATE_GEOMETRY,
            variableDefinitions = mapOf("(x1, y1)" to "Point coordinates", "ax + by + c = 0" to "Line equation"),
            domainRestrictions = listOf("a^2 + b^2 > 0"),
            boundaryConditions = listOf("d = 0 iff (x1, y1) lies on line"),
            commonTraps = listOf("Omitting the absolute value sign in numerator"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_pair_of_lines_angle",
            formulaName = "Angle Between Pair of Straight Lines ax^2 + 2hxy + by^2 = 0",
            formulaExpression = "tan theta = | 2 sqrt(h^2 - ab) / (a + b) |",
            latexOrFormatted = "\\tan \\theta = \\left| \\frac{2 \\sqrt{h^2 - ab}}{a + b} \\right|",
            chapterId = MathCoordinateGeometryChapterData.CHAPTER_ID,
            conceptId = "c_math_straight_lines_pair",
            subDiscipline = MathematicsSubDiscipline.COORDINATE_GEOMETRY,
            variableDefinitions = mapOf("a, h, b" to "Coefficients of homogeneous quadratic form"),
            domainRestrictions = listOf("h^2 >= ab for real lines"),
            boundaryConditions = listOf("Lines perpendicular iff a + b = 0; coincident iff h^2 = ab"),
            commonTraps = listOf("Forgetting that a + b = 0 means theta = pi/2 (perpendicular lines)"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // Concept 29: Circles, Tangents & Radical Axis
        MathematicsFormulaMetadata(
            id = "form_math_circle_tangency_condition",
            formulaName = "Condition of Tangency to Circle x^2 + y^2 = r^2",
            formulaExpression = "c^2 = r^2 (1 + m^2) => y = m x +- r sqrt(1 + m^2)",
            latexOrFormatted = "c^2 = r^2(1 + m^2) \\implies y = mx \\pm r \\sqrt{1 + m^2}",
            chapterId = MathCoordinateGeometryChapterData.CHAPTER_ID,
            conceptId = "c_math_circles_tangents",
            subDiscipline = MathematicsSubDiscipline.COORDINATE_GEOMETRY,
            variableDefinitions = mapOf("r" to "Radius of circle centered at origin", "m" to "Slope of line"),
            domainRestrictions = listOf("r > 0"),
            boundaryConditions = listOf("Point of contact: (-m r^2/c, r^2/c)"),
            commonTraps = listOf("Applying slope form to non-origin circle without shifting coordinates"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_radical_axis",
            formulaName = "Radical Axis of Two Circles S1 - S2 = 0",
            formulaExpression = "S1 - S2 = 0 => 2(g1 - g2)x + 2(f1 - f2)y + (c1 - c2) = 0",
            latexOrFormatted = "S_1 - S_2 = 0 \\implies 2(g_1 - g_2)x + 2(f_1 - f_2)y + (c_1 - c_2) = 0",
            chapterId = MathCoordinateGeometryChapterData.CHAPTER_ID,
            conceptId = "c_math_circles_tangents",
            subDiscipline = MathematicsSubDiscipline.COORDINATE_GEOMETRY,
            variableDefinitions = mapOf("S1, S2" to "Equations of circles with leading coefficients 1"),
            domainRestrictions = listOf("Coefficients of x^2 and y^2 must be 1 in both circles"),
            boundaryConditions = listOf("Radical axis is perpendicular to line joining centers"),
            commonTraps = listOf("Subtracting S1 - S2 without normalizing x^2 and y^2 coefficients to 1"),
            examRelevance = "HIGH",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // Concept 30: Conic Sections: Parabola, Ellipse & Hyperbola
        MathematicsFormulaMetadata(
            id = "form_math_parabola_tangent_slope",
            formulaName = "Tangent to Parabola y^2 = 4ax in Slope Form",
            formulaExpression = "y = m x + a / m",
            latexOrFormatted = "y = m x + \\frac{a}{m}",
            chapterId = MathCoordinateGeometryChapterData.CHAPTER_ID,
            conceptId = "c_math_conic_sections_parabola_ellipse_hyperbola",
            subDiscipline = MathematicsSubDiscipline.COORDINATE_GEOMETRY,
            variableDefinitions = mapOf("a" to "Focal length (y^2 = 4ax)", "m" to "Slope of tangent (m != 0)"),
            domainRestrictions = listOf("m != 0, for vertical tangent x = 0"),
            boundaryConditions = listOf("Point of contact: (a/m^2, 2a/m)"),
            commonTraps = listOf("Applying y = mx + a/m to ellipse or hyperbola"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_ellipse_hyperbola_eccentricity",
            formulaName = "Eccentricity and Tangency of Ellipse and Hyperbola",
            formulaExpression = "Ellipse: e^2 = 1 - b^2/a^2, c^2 = a^2 m^2 + b^2; Hyperbola: e^2 = 1 + b^2/a^2, c^2 = a^2 m^2 - b^2",
            latexOrFormatted = "e_{\\text{ellipse}} = \\sqrt{1 - \\frac{b^2}{a^2}}, \\quad c^2 = a^2 m^2 \\pm b^2",
            chapterId = MathCoordinateGeometryChapterData.CHAPTER_ID,
            conceptId = "c_math_conic_sections_parabola_ellipse_hyperbola",
            subDiscipline = MathematicsSubDiscipline.COORDINATE_GEOMETRY,
            variableDefinitions = mapOf("a, b" to "Semi-major and semi-minor axes", "m" to "Slope of tangent"),
            domainRestrictions = listOf("a > b > 0 for standard ellipse; a^2 m^2 > b^2 for real hyperbola tangents"),
            boundaryConditions = listOf("Director circle: x^2 + y^2 = a^2 + b^2 (ellipse); x^2 + y^2 = a^2 - b^2 (hyperbola)"),
            commonTraps = listOf("Using +b^2 in condition of tangency for hyperbola (must be -b^2)"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // ====================================================================
        // CHAPTER 11: VECTOR ALGEBRA & 3D GEOMETRY
        // ====================================================================
        // Concept 31: Vector Products (Dot, Cross, STP, VTP)
        MathematicsFormulaMetadata(
            id = "form_math_vector_triple_product",
            formulaName = "Vector Triple Product (BAC - CAB Rule)",
            formulaExpression = "a x (b x c) = (a . c) b - (a . b) c",
            latexOrFormatted = "\\vec{a} \\times (\\vec{b} \\times \\vec{c}) = (\\vec{a} \\cdot \\vec{c})\\vec{b} - (\\vec{a} \\cdot \\vec{b})\\vec{c}",
            chapterId = MathVectors3DChapterData.CHAPTER_ID,
            conceptId = "c_math_vector_products_stp_vtp",
            subDiscipline = MathematicsSubDiscipline.VECTORS_AND_3D,
            variableDefinitions = mapOf("a, b, c" to "3D Vectors"),
            domainRestrictions = listOf("Vectors in R^3"),
            boundaryConditions = listOf("Non-associative: a x (b x c) != (a x b) x c"),
            commonTraps = listOf("Writing (a . b) c - (a . c) b (sign flipped)"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_scalar_triple_product",
            formulaName = "Scalar Triple Product Volume and Coplanarity",
            formulaExpression = "[a b c] = a . (b x c) = det([a; b; c])",
            latexOrFormatted = "[\\vec{a} \\, \\vec{b} \\, \\vec{c}] = \\vec{a} \\cdot (\\vec{b} \\times \\vec{c}) = \\det \\begin{pmatrix} a_1 & a_2 & a_3 \\\\ b_1 & b_2 & b_3 \\\\ c_1 & c_2 & c_3 \\end{pmatrix}",
            chapterId = MathVectors3DChapterData.CHAPTER_ID,
            conceptId = "c_math_vector_products_stp_vtp",
            subDiscipline = MathematicsSubDiscipline.VECTORS_AND_3D,
            variableDefinitions = mapOf("a, b, c" to "3D Vectors"),
            domainRestrictions = listOf("Vectors in R^3"),
            boundaryConditions = listOf("[a b c] = 0 iff vectors are coplanar; volume of parallelepiped = |[a b c]|"),
            commonTraps = listOf("Changing cyclic order: [b a c] = -[a b c]"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // Concept 32: Lines in 3D & Skew Lines Distance
        MathematicsFormulaMetadata(
            id = "form_math_skew_lines_distance",
            formulaName = "Shortest Distance Between Skew Lines",
            formulaExpression = "d = |(a2 - a1) . (b1 x b2)| / |b1 x b2|",
            latexOrFormatted = "d = \\frac{|(\\vec{a}_2 - \\vec{a}_1) \\cdot (\\vec{b}_1 \\times \\vec{b}_2)|}{|\\vec{b}_1 \\times \\vec{b}_2|}",
            chapterId = MathVectors3DChapterData.CHAPTER_ID,
            conceptId = "c_math_3d_lines_skew_distance",
            subDiscipline = MathematicsSubDiscipline.VECTORS_AND_3D,
            variableDefinitions = mapOf("a1, a2" to "Points on L1 and L2", "b1, b2" to "Direction vectors"),
            domainRestrictions = listOf("b1 and b2 are non-parallel (|b1 x b2| != 0)"),
            boundaryConditions = listOf("Lines intersect iff numerator = 0"),
            commonTraps = listOf("Using this formula for parallel lines (denominator becomes 0)"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_parallel_lines_distance_3d",
            formulaName = "Shortest Distance Between Parallel Lines in 3D",
            formulaExpression = "d = |(a2 - a1) x b| / |b|",
            latexOrFormatted = "d = \\frac{|(\\vec{a}_2 - \\vec{a}_1) \\times \\vec{b}|}{|\\vec{b}|}",
            chapterId = MathVectors3DChapterData.CHAPTER_ID,
            conceptId = "c_math_3d_lines_skew_distance",
            subDiscipline = MathematicsSubDiscipline.VECTORS_AND_3D,
            variableDefinitions = mapOf("a1, a2" to "Points on parallel lines", "b" to "Common direction vector"),
            domainRestrictions = listOf("|b| != 0"),
            boundaryConditions = listOf("d = 0 iff lines are coincident"),
            commonTraps = listOf("Using dot product instead of cross product"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // Concept 33: Planes & Intersections
        MathematicsFormulaMetadata(
            id = "form_math_plane_distance_point",
            formulaName = "Perpendicular Distance of Point from Plane",
            formulaExpression = "d = |A x1 + B y1 + C z1 + D| / sqrt(A^2 + B^2 + C^2)",
            latexOrFormatted = "d = \\frac{|A x_1 + B y_1 + C z_1 + D|}{\\sqrt{A^2 + B^2 + C^2}}",
            chapterId = MathVectors3DChapterData.CHAPTER_ID,
            conceptId = "c_math_3d_planes_intersections",
            subDiscipline = MathematicsSubDiscipline.VECTORS_AND_3D,
            variableDefinitions = mapOf("(x1, y1, z1)" to "Point coordinates", "Ax + By + Cz + D = 0" to "Plane equation"),
            domainRestrictions = listOf("A^2 + B^2 + C^2 > 0"),
            boundaryConditions = listOf("Distance between parallel planes Ax+By+Cz+D1=0 and Ax+By+Cz+D2=0 is |D1 - D2|/sqrt(A^2+B^2+C^2)"),
            commonTraps = listOf("Forgetting to normalize coefficients before finding distance between parallel planes"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_line_plane_angle",
            formulaName = "Angle Between Line and Plane",
            formulaExpression = "sin theta = |(b . n)| / (|b| * |n|)",
            latexOrFormatted = "\\sin \\theta = \\frac{|\\vec{b} \\cdot \\vec{n}|}{|\\vec{b}| \\, |\\vec{n}|}",
            chapterId = MathVectors3DChapterData.CHAPTER_ID,
            conceptId = "c_math_3d_planes_intersections",
            subDiscipline = MathematicsSubDiscipline.VECTORS_AND_3D,
            variableDefinitions = mapOf("b" to "Line direction vector", "n" to "Plane normal vector"),
            domainRestrictions = listOf("|b| > 0, |n| > 0"),
            boundaryConditions = listOf("Line parallel to plane iff b . n = 0; line perpendicular to plane iff b x n = 0"),
            commonTraps = listOf("Using cos theta instead of sin theta (since normal is perpendicular to plane)"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // ====================================================================
        // CHAPTER 12: TRIGONOMETRY & INVERSE FUNCTIONS
        // ====================================================================
        // Concept 34: Trigonometric Identities & Transformations
        MathematicsFormulaMetadata(
            id = "form_math_cosine_product_telescoping",
            formulaName = "Cosine Doubling Product Telescoping Formula",
            formulaExpression = "cos theta cos 2theta ... cos(2^(n-1) theta) = sin(2^n theta) / (2^n sin theta)",
            latexOrFormatted = "\\prod_{k=0}^{n-1} \\cos(2^k \\theta) = \\frac{\\sin(2^n \\theta)}{2^n \\sin \\theta}",
            chapterId = MathTrigonometryChapterData.CHAPTER_ID,
            conceptId = "c_math_trig_identities_transformations",
            subDiscipline = MathematicsSubDiscipline.TRIGONOMETRY,
            variableDefinitions = mapOf("theta" to "Base angle", "n" to "Number of factors"),
            domainRestrictions = listOf("sin theta != 0 (theta != k pi)"),
            boundaryConditions = listOf("If theta = k pi, evaluate directly as (+-1)^n"),
            commonTraps = listOf("Applying formula when sin theta = 0"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.JEE_ADVANCED
        ),
        MathematicsFormulaMetadata(
            id = "form_math_compound_angle_identities",
            formulaName = "Sum and Difference Tangent Identity",
            formulaExpression = "tan(A +- B) = (tan A +- tan B) / (1 -+ tan A tan B)",
            latexOrFormatted = "\\tan(A \\pm B) = \\frac{\\tan A \\pm \\tan B}{1 \\mp \\tan A \\tan B}",
            chapterId = MathTrigonometryChapterData.CHAPTER_ID,
            conceptId = "c_math_trig_identities_transformations",
            subDiscipline = MathematicsSubDiscipline.TRIGONOMETRY,
            variableDefinitions = mapOf("A, B" to "Angles in radians"),
            domainRestrictions = listOf("A, B, A +- B != (2k + 1) pi/2"),
            boundaryConditions = listOf("If A + B + C = pi, tan A + tan B + tan C = tan A tan B tan C"),
            commonTraps = listOf("Sign confusion in denominator: tan(A+B) has 1 - tan A tan B in denominator"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // Concept 35: Trigonometric Equations & General Solutions
        MathematicsFormulaMetadata(
            id = "form_math_trig_linear_combination_bounds",
            formulaName = "Extreme Values of a cos theta + b sin theta",
            formulaExpression = "-sqrt(a^2 + b^2) <= a cos theta + b sin theta <= sqrt(a^2 + b^2)",
            latexOrFormatted = "-\\sqrt{a^2 + b^2} \\le a \\cos \\theta + b \\sin \\theta \\le \\sqrt{a^2 + b^2}",
            chapterId = MathTrigonometryChapterData.CHAPTER_ID,
            conceptId = "c_math_trig_equations_general_solutions",
            subDiscipline = MathematicsSubDiscipline.TRIGONOMETRY,
            variableDefinitions = mapOf("a, b" to "Real coefficients", "theta" to "Variable angle"),
            domainRestrictions = listOf("theta in R"),
            boundaryConditions = listOf("Equation a cos theta + b sin theta = c has real solutions iff c^2 <= a^2 + b^2"),
            commonTraps = listOf("Attempting to solve when |c| > sqrt(a^2 + b^2) (no real roots)"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_trig_general_solutions",
            formulaName = "General Solution of Trigonometric Equations",
            formulaExpression = "sin theta = sin alpha => theta = n pi + (-1)^n alpha; cos theta = cos alpha => theta = 2n pi +- alpha",
            latexOrFormatted = "\\sin \\theta = \\sin \\alpha \\implies \\theta = n\\pi + (-1)^n \\alpha, \\quad \\cos \\theta = \\cos \\alpha \\implies \\theta = 2n\\pi \\pm \\alpha",
            chapterId = MathTrigonometryChapterData.CHAPTER_ID,
            conceptId = "c_math_trig_equations_general_solutions",
            subDiscipline = MathematicsSubDiscipline.TRIGONOMETRY,
            variableDefinitions = mapOf("n" to "Integer (n in Z)", "alpha" to "Principal value"),
            domainRestrictions = listOf("n in Z"),
            boundaryConditions = listOf("tan theta = tan alpha => theta = n pi + alpha"),
            commonTraps = listOf("Forgetting (-1)^n alternating factor in sine general solution"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // Concept 36: Inverse Trigonometric Functions & Branches
        MathematicsFormulaMetadata(
            id = "form_math_itf_complementary_sum",
            formulaName = "Complementary Sum Identities for Inverse Trig",
            formulaExpression = "sin^(-1) x + cos^(-1) x = pi/2, tan^(-1) x + cot^(-1) x = pi/2",
            latexOrFormatted = "\\sin^{-1} x + \\cos^{-1} x = \\frac{\\pi}{2}, \\quad \\tan^{-1} x + \\cot^{-1} x = \\frac{\\pi}{2}",
            chapterId = MathTrigonometryChapterData.CHAPTER_ID,
            conceptId = "c_math_itf_principal_branches_identities",
            subDiscipline = MathematicsSubDiscipline.TRIGONOMETRY,
            variableDefinitions = mapOf("x" to "Argument in domain"),
            domainRestrictions = listOf("x in [-1, 1] for sin^-1 and cos^-1; x in R for tan^-1 and cot^-1"),
            boundaryConditions = listOf("sec^-1 x + cosec^-1 x = pi/2 for |x| >= 1"),
            commonTraps = listOf("Applying sin^-1 x + cos^-1 x = pi/2 when |x| > 1"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_arctan_addition",
            formulaName = "Arctangent Addition Formula with Domain Branches",
            formulaExpression = "tan^(-1) x + tan^(-1) y = tan^(-1)((x+y)/(1-xy)) if xy < 1; pi + tan^(-1)((x+y)/(1-xy)) if x>0, y>0, xy>1",
            latexOrFormatted = "\\tan^{-1} x + \\tan^{-1} y = \\begin{cases} \\tan^{-1}\\left(\\frac{x+y}{1-xy}\\right), & xy < 1 \\\\ \\pi + \\tan^{-1}\\left(\\frac{x+y}{1-xy}\\right), & x>0, y>0, xy > 1 \\\\ -\\pi + \\tan^{-1}\\left(\\frac{x+y}{1-xy}\\right), & x<0, y<0, xy > 1 \\end{cases}",
            chapterId = MathTrigonometryChapterData.CHAPTER_ID,
            conceptId = "c_math_itf_principal_branches_identities",
            subDiscipline = MathematicsSubDiscipline.TRIGONOMETRY,
            variableDefinitions = mapOf("x, y" to "Real numbers"),
            domainRestrictions = listOf("xy != 1"),
            boundaryConditions = listOf("If xy = 1: equals pi/2 if x > 0; -pi/2 if x < 0"),
            commonTraps = listOf("Neglecting the pi branch shift when x > 0, y > 0 and xy > 1"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.JEE_ADVANCED
        ),

        // ====================================================================
        // CHAPTER 13: PROBABILITY & STATISTICS
        // ====================================================================
        // Concept 37: Conditional Probability & Bayes' Theorem
        MathematicsFormulaMetadata(
            id = "form_math_bayes_theorem",
            formulaName = "Bayes' Theorem for Posterior Probability",
            formulaExpression = "P(Ak | E) = [ P(Ak) P(E | Ak) ] / [ Sum P(Ai) P(E | Ai) ]",
            latexOrFormatted = "P(A_k \\mid E) = \\frac{P(A_k) P(E \\mid A_k)}{\\sum_{i=1}^n P(A_i) P(E \\mid A_i)}",
            chapterId = MathProbabilityStatisticsChapterData.CHAPTER_ID,
            conceptId = "c_math_probability_bayes_independent",
            subDiscipline = MathematicsSubDiscipline.PROBABILITY_AND_STATISTICS,
            variableDefinitions = mapOf("A_k" to "Specific cause / hypothesis", "E" to "Observed event / evidence"),
            domainRestrictions = listOf("A_i partition sample space (Sum P(A_i) = 1, pairwise disjoint)"),
            boundaryConditions = listOf("P(E) > 0"),
            commonTraps = listOf("Confusing P(Ak | E) with P(E | Ak)"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_independent_events",
            formulaName = "Multiplication Theorem for Independent Events",
            formulaExpression = "P(A n B) = P(A) * P(B) and P(A | B) = P(A)",
            latexOrFormatted = "P(A \\cap B) = P(A) \\cdot P(B), \\quad P(A \\mid B) = P(A)",
            chapterId = MathProbabilityStatisticsChapterData.CHAPTER_ID,
            conceptId = "c_math_probability_bayes_independent",
            subDiscipline = MathematicsSubDiscipline.PROBABILITY_AND_STATISTICS,
            variableDefinitions = mapOf("A, B" to "Events"),
            domainRestrictions = listOf("P(A) > 0, P(B) > 0"),
            boundaryConditions = listOf("If A and B are independent, so are A and B', A' and B, A' and B'"),
            commonTraps = listOf("Confusing mutually exclusive events P(A n B) = 0 with independent events"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // Concept 38: Random Variables & Binomial Distribution
        MathematicsFormulaMetadata(
            id = "form_math_binomial_distribution_mean_var",
            formulaName = "Binomial Distribution Probability and Moments",
            formulaExpression = "P(X=r) = (n C r) p^r q^(n-r), Mean = n p, Variance = n p q",
            latexOrFormatted = "P(X=r) = \\binom{n}{r} p^r q^{n-r}, \\quad \\mu = np, \\quad \\sigma^2 = npq",
            chapterId = MathProbabilityStatisticsChapterData.CHAPTER_ID,
            conceptId = "c_math_random_variables_binomial_dist",
            subDiscipline = MathematicsSubDiscipline.PROBABILITY_AND_STATISTICS,
            variableDefinitions = mapOf("n" to "Number of Bernoulli trials", "p" to "Probability of success", "q" to "1 - p"),
            domainRestrictions = listOf("0 <= p <= 1, q = 1 - p, r in {0, 1, ..., n}"),
            boundaryConditions = listOf("Variance < Mean always in Binomial Distribution"),
            commonTraps = listOf("Forgetting that variance is strictly less than mean"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_expected_value_variance",
            formulaName = "Expected Value and Variance of Discrete Random Variable",
            formulaExpression = "E(X) = Sum xi pi, Var(X) = E(X^2) - [E(X)]^2",
            latexOrFormatted = "E(X) = \\sum x_i p_i, \\quad \\text{Var}(X) = \\sum x_i^2 p_i - [E(X)]^2",
            chapterId = MathProbabilityStatisticsChapterData.CHAPTER_ID,
            conceptId = "c_math_random_variables_binomial_dist",
            subDiscipline = MathematicsSubDiscipline.PROBABILITY_AND_STATISTICS,
            variableDefinitions = mapOf("xi" to "Values of random variable", "pi" to "P(X = xi)"),
            domainRestrictions = listOf("Sum pi = 1, pi >= 0"),
            boundaryConditions = listOf("Var(aX + b) = a^2 Var(X)"),
            commonTraps = listOf("Subtracting E(X) instead of [E(X)]^2"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),

        // Concept 39: Measures of Dispersion (Variance & Standard Deviation)
        MathematicsFormulaMetadata(
            id = "form_math_variance_dispersion",
            formulaName = "Variance and Transformation of Data",
            formulaExpression = "sigma^2 = (1/N) Sum xi^2 - (x_bar)^2",
            latexOrFormatted = "\\sigma^2 = \\frac{1}{N} \\sum x_i^2 - \\bar{x}^2",
            chapterId = MathProbabilityStatisticsChapterData.CHAPTER_ID,
            conceptId = "c_math_statistics_mean_variance_dispersion",
            subDiscipline = MathematicsSubDiscipline.PROBABILITY_AND_STATISTICS,
            variableDefinitions = mapOf("xi" to "Data values", "x_bar" to "Mean", "N" to "Total count"),
            domainRestrictions = listOf("N >= 1"),
            boundaryConditions = listOf("If yi = a xi + b, Var(y) = a^2 Var(x) and sigma_y = |a| sigma_x"),
            commonTraps = listOf("Multiplying variance by a instead of a^2, or adding b to variance"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        ),
        MathematicsFormulaMetadata(
            id = "form_math_combined_variance",
            formulaName = "Combined Variance of Two Groups",
            formulaExpression = "sigma^2 = [ n1(sigma1^2 + d1^2) + n2(sigma2^2 + d2^2) ] / (n1 + n2)",
            latexOrFormatted = "\\sigma^2 = \\frac{n_1(\\sigma_1^2 + d_1^2) + n_2(\\sigma_2^2 + d_2^2)}{n_1 + n_2}",
            chapterId = MathProbabilityStatisticsChapterData.CHAPTER_ID,
            conceptId = "c_math_statistics_mean_variance_dispersion",
            subDiscipline = MathematicsSubDiscipline.PROBABILITY_AND_STATISTICS,
            variableDefinitions = mapOf("n1, n2" to "Group sizes", "sigma1, sigma2" to "Group standard deviations", "d1, d2" to "x_bar1 - combined_mean, x_bar2 - combined_mean"),
            domainRestrictions = listOf("n1, n2 >= 1"),
            boundaryConditions = listOf("Combined mean = (n1 x_bar1 + n2 x_bar2) / (n1 + n2)"),
            commonTraps = listOf("Omitting the shift squared terms d1^2 and d2^2"),
            examRelevance = "CRITICAL",
            examPathway = MathematicsExamScope.DUAL_TRACK
        )
    )
}

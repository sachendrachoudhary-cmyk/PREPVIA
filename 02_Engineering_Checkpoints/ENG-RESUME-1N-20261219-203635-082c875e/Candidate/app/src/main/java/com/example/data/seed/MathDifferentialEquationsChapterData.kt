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
 * JEE MATHEMATICS CHAPTER 9: DIFFERENTIAL EQUATIONS
 * Class XII — Official NTA JEE Main & JEE Advanced Syllabus
 * Sub-discipline: CALCULUS
 * ============================================================================
 */
object MathDifferentialEquationsChapterData {

    const val CHAPTER_ID = "chap_math_differential_equations"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_math_order_degree_formation",
            chapterId = CHAPTER_ID,
            name = "Differential Equations: Order, Degree & Formation of DE",
            slug = "differential-equations-order-degree-formation",
            difficulty = "Medium",
            prerequisites = emptyList(),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_math_separable_homogeneous_de",
            chapterId = CHAPTER_ID,
            name = "First Order DE: Variable Separable & Homogeneous Equations",
            slug = "separable-homogeneous-differential-equations",
            difficulty = "Hard",
            prerequisites = listOf("c_math_order_degree_formation"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_math_linear_bernoulli_exact_de",
            chapterId = CHAPTER_ID,
            name = "Linear Differential Equations (IF), Bernoulli's & Exact Differentials",
            slug = "linear-bernoulli-exact-differential-equations",
            difficulty = "Hard",
            prerequisites = listOf("c_math_separable_homogeneous_de"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_math_order_degree_formation",
            conceptId = "c_math_order_degree_formation",
            version = 1,
            explanationSimple = "A differential equation is an equation involving an unknown function and its derivatives. The order of a differential equation is the order of the highest derivative present. The degree is the power of the highest-order derivative, after the equation has been expressed as a polynomial in derivatives. If derivatives appear inside non-polynomial functions (like sin(dy/dx) or e^(dy/dx)), the degree is undefined.",
            explanationStandard = """1. Order and Degree:
• Order: The highest order derivative occurring in the differential equation. (Always defined and is a positive integer).
• Degree: The power of the highest order derivative when the equation is cleared of radicals and fractions on derivatives.
  Example 1: (d²y/dx²)³ + (dy/dx)⁴ + y = 0 => Order = 2, Degree = 3.
  Example 2: d²y/dx² + sin(dy/dx) = 0 => Order = 2, Degree is NOT DEFINED (non-polynomial in dy/dx).

2. General and Particular Solutions:
• General Solution: Contains as many arbitrary constants as the order of the differential equation.
• Particular Solution: Obtained from the general solution by assigning specific values to the arbitrary constants using initial conditions (boundary value problem).

3. Formation of a Differential Equation:
• To form a DE for a family of curves with n essential arbitrary constants:
  Differentiate the relation n times, and eliminate the n constants between the original equation and its n derivatives.""",
            explanationAdvanced = """Singular Solutions & Envelopes:
A singular solution is a solution that cannot be obtained from the general solution by specifying arbitrary constants. Geometrically, it represents the envelope of the family of curves represented by the general solution.""",
            analogy = "The order of a differential equation is like the generational depth of an ancestry tree: first derivative is parent, second is grandparent. The degree is how many times the senior-most ancestor is multiplied by themselves.",
            examples = listOf(
                "Find order and degree of [1 + (dy/dx)²]^(3/2) = 5 d²y/dx²: Square both sides to eliminate the fractional power 3/2: [1 + (dy/dx)²]³ = 25 (d²y/dx²)². The highest derivative is d²y/dx² (Order = 2), and its power is 2 (Degree = 2).",
                "Form DE for all circles passing through origin with center on x-axis: Equation is (x - a)² + y² = a² => x² - 2ax + y² = 0 => 2a = (x² + y²)/x. Differentiating: 2x - 2a + 2y y' = 0 => 2x - (x² + y²)/x + 2y y' = 0 => x² - y² + 2xy (dy/dx) = 0."
            ),
            keyPoints = listOf(
                "Order is highest derivative order; always defined.",
                "Degree is power of highest derivative when polynomial in derivatives.",
                "Degree is undefined if derivatives are inside transcendental functions (sin, cos, exp, log).",
                "Order of DE = number of essential arbitrary constants in general solution."
            ),
            commonMistakes = listOf(
                "Declaring degree without first clearing fractional exponents or radicals on derivatives.",
                "Assuming degree is 1 when degree is actually undefined due to transcendental functions."
            ),
            misconceptions = listOf(
                "Misconception: sin(x) + dy/dx = 0 has undefined degree. Reality: Degree is 1! Only transcendental functions of DERIVATIVES (e.g. sin(dy/dx)) make degree undefined."
            ),
            visualSpec = """{"type":"order_degree_flowchart","check":"Is equation polynomial in derivatives?","yes":"Degree = power of highest derivative","no":"Degree is undefined"}""",
            sourceNotes = "NCERT Mathematics Class XII Chapter 9 Sections 9.1-9.2; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        ),
        ConceptContentEntity(
            id = "cc_math_separable_homogeneous_de",
            conceptId = "c_math_separable_homogeneous_de",
            version = 1,
            explanationSimple = "In variable separable differential equations, all terms with x are gathered with dx on one side, and all terms with y with dy on the other side: f(x) dx = g(y) dy, then integrated directly. In homogeneous differential equations, dy/dx can be written as a function of the ratio (y/x). Substituting y = v x (so dy/dx = v + x dv/dx) transforms the equation into variable separable form.",
            explanationStandard = """1. Variable Separable Form:
• Form: f(x) dx + g(y) dy = 0 => ∫ f(x) dx + ∫ g(y) dy = C.
• Equations Reducible to Variable Separable:
  dy/dx = f(ax + by + c).
  Substitute u = ax + by + c => du/dx = a + b (dy/dx) => dy/dx = (1/b) (du/dx - a).
  This separates u and x directly: du / [a + b f(u)] = dx.

2. Homogeneous Differential Equations:
• A function f(x, y) is homogeneous of degree n if f(tx, ty) = t^n f(x, y).
• Standard Homogeneous DE: dy/dx = f(x, y) / g(x, y) where f and g are homogeneous of the same degree.
• Method of Solution:
  Substitute y = v · x => dy/dx = v + x (dv/dx).
  Then: v + x (dv/dx) = F(v) => x (dv/dx) = F(v) - v => dv / [F(v) - v] = dx / x.
  Integrate both sides and replace v with y/x.
• Alternative Form: dx/dy = H(x/y) => substitute x = v · y.""",
            explanationAdvanced = """Equations Reducible to Homogeneous Form:
dy/dx = (a1 x + b1 y + c1) / (a2 x + b2 y + c2).
• Case 1: a1/a2 ≠ b1/b2: Shift origin to intersection point (h, k) of the two lines: x = X + h, y = Y + k.
• Case 2: a1/a2 = b1/b2 = m: Let a1 x + b1 y = u; reduces to variable separable directly without shifting origin!""",
            analogy = "Homogeneous equations are scale-invariant: magnifying the coordinate plane by factor t doesn't change the slope dy/dx. Substituting y = vx captures the slope as a function of the angle v = y/x.",
            examples = listOf(
                "Solve dy/dx = (x² + y²) / (2xy): Homogeneous of degree 2. Substitute y = vx, dy/dx = v + x dv/dx. v + x dv/dx = (x² + v²x²) / (2vx²) = (1 + v²) / (2v). x dv/dx = (1 + v² - 2v²) / (2v) = (1 - v²) / (2v). (2v / (1 - v²)) dv = dx / x. Integrating: -ln|1 - v²| = ln|x| + ln C => ln|x(1 - v²)| = -ln C => x(1 - y²/x²) = k => x² - y² = kx.",
                "Reducible to separable: dy/dx = (x + y + 1)²: Let u = x + y + 1 => du/dx = 1 + dy/dx => dy/dx = du/dx - 1. du/dx - 1 = u² => du / (1 + u²) = dx. Integrating: tan⁻¹(u) = x + C => tan⁻¹(x + y + 1) = x + C."
            ),
            keyPoints = listOf(
                "Variable separable: integrate ∫ f(x) dx + ∫ g(y) dy = C.",
                "dy/dx = f(ax + by + c) reduces via u = ax + by + c.",
                "Homogeneous DE reduces via y = v x, dy/dx = v + x dv/dx.",
                "Always substitute v = y/x back into the final answer."
            ),
            commonMistakes = listOf(
                "Forgetting the product rule term v when differentiating y = vx (dy/dx is v + x dv/dx, NOT simply x dv/dx).",
                "Failing to divide by x to check homogeneity of numerator and denominator."
            ),
            misconceptions = listOf(
                "Misconception: All equations with x and y can be separated directly. Reality: Only equations that factor into f(x) · g(y) are directly separable."
            ),
            visualSpec = """{"type":"homogeneous_substitution","original":"dy/dx = F(y/x)","substitution":"y = vx => dy/dx = v + x dv/dx","separated":"dv / [F(v) - v] = dx / x"}""",
            sourceNotes = "NCERT Mathematics Class XII Chapter 9 Section 9.3; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        ),
        ConceptContentEntity(
            id = "cc_math_linear_bernoulli_exact_de",
            conceptId = "c_math_linear_bernoulli_exact_de",
            version = 1,
            explanationSimple = "A first-order Linear Differential Equation (LDE) has the standard form dy/dx + P(x) y = Q(x). It is solved by multiplying the entire equation by the Integrating Factor (IF) = e^(∫ P(x) dx). The solution is then y · (IF) = ∫ [Q(x) · (IF)] dx + C. If the equation has dx/dy + P(y) x = Q(y), the IF is e^(∫ P(y) dy) and the solution is x · (IF) = ∫ [Q(y) · (IF)] dy + C.",
            explanationStandard = """1. Linear Differential Equations (First Order):
• Type 1 (in y): dy/dx + P(x) · y = Q(x).
  Integrating Factor: IF = e^(∫ P(x) dx).
  General Solution: y · (IF) = ∫ [Q(x) · (IF)] dx + C.
• Type 2 (in x): dx/dy + P(y) · x = Q(y).
  Integrating Factor: IF = e^(∫ P(y) dy).
  General Solution: x · (IF) = ∫ [Q(y) · (IF)] dy + C.

2. Bernoulli's Equation (Reducible to Linear):
• Form: dy/dx + P(x) · y = Q(x) · y^n (n ≠ 0, 1).
• Divide by y^n: y^(-n) (dy/dx) + P(x) y^(1-n) = Q(x).
• Substitute z = y^(1-n) => dz/dx = (1 - n) y^(-n) (dy/dx).
• Becomes linear in z: (1/(1-n)) dz/dx + P(x) z = Q(x).

3. Exact Differentials (JEE Advanced High-Speed Method):
• x dy + y dx = d(xy).
• (x dy - y dx) / x² = d(y/x).
• (y dx - x dy) / y² = d(x/y).
• (x dy - y dx) / (x² + y²) = d(tan⁻¹(y/x)).
• (x dx + y dy) / (x² + y²) = d(ln(√(x² + y²))) = (1/2) d(ln(x² + y²)).
• (x dx + y dy) / √(x² + y²) = d(√(x² + y²)).""",
            explanationAdvanced = """Orthogonal Trajectories:
To find the family of curves orthogonal to f(x, y, c) = 0:
1. Form the differential equation by eliminating c to get F(x, y, dy/dx) = 0.
2. Replace dy/dx by -dx/dy.
3. Solve the resulting differential equation to get the orthogonal family.""",
            analogy = "An integrating factor is like an adapter plug: without it, the left side of the differential equation doesn't fit standard differentiation. Multiplying by IF transforms the left side into the exact derivative of a single product d/dx [y · IF].",
            examples = listOf(
                "Solve dy/dx + 2y = e^(-x): Here P(x) = 2, Q(x) = e^(-x). IF = e^(∫ 2 dx) = e^(2x). Solution: y · e^(2x) = ∫ e^(-x) · e^(2x) dx + C = ∫ e^x dx + C = e^x + C => y = e^(-x) + C e^(-2x).",
                "Exact differential: Solve x dy - y dx = √(x² + y²) dx: Divide by x² + y² or rearrange: (x dy - y dx)/(x² + y²) = dx / √(x² + y²)... Wait, divide by x²: (x dy - y dx)/x² = √(1 + (y/x)²) (dx/x) => d(y/x) / √(1 + (y/x)²) = dx/x. Integrating: ln|(y/x) + √(1 + y²/x²)| = ln|x| + ln C => y + √(x² + y²) = C x²."
            ),
            keyPoints = listOf(
                "LDE Type 1: IF = e^(∫ P dx); y · IF = ∫ Q · IF dx + C.",
                "LDE Type 2: IF = e^(∫ P dy); x · IF = ∫ Q · IF dy + C.",
                "d(xy) = x dy + y dx; d(y/x) = (x dy - y dx)/x².",
                "d(tan⁻¹(y/x)) = (x dy - y dx)/(x² + y²)."
            ),
            commonMistakes = listOf(
                "Failing to ensure the coefficient of dy/dx is exactly 1 before identifying P(x) and Q(x).",
                "Confusing Type 1 (in y) with Type 2 (in x) when the equation is linear in x but non-linear in y."
            ),
            misconceptions = listOf(
                "Misconception: The integrating factor must include + C in the exponent. Reality: Any non-zero integrating factor works; adding + C simply scales both sides by an arbitrary constant e^C."
            ),
            visualSpec = """{"type":"integrating_factor_diagram","formula":"d/dx [y * IF] = Q(x) * IF","integral":"y * IF = Integral [Q * IF dx] + C"}""",
            sourceNotes = "NCERT Mathematics Class XII Chapter 9 Section 9.4; IIT JEE Advanced Syllabus.",
            sourceTier = 1,
            status = "published",
            aiProvider = "IIT JEE Mathematics Curriculum SME"
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: Linear DE (JEE Main)
        Pair(
            QuestionEntity(
                id = "q_math_de_1",
                conceptId = "c_math_linear_bernoulli_exact_de",
                difficulty = "Medium",
                prompt = "The solution of the differential equation (x + 2y³) (dy/dx) = y (with y > 0) is:",
                explanation = "Notice that the equation is non-linear in y, but linear in x!\nInvert dy/dx to write dx/dy:\ndx/dy = (x + 2y³) / y = (x / y) + 2y².\nRearranging into standard linear form Type 2 in x:\ndx/dy - (1/y) x = 2y².\nHere P(y) = -1/y and Q(y) = 2y².\nIntegrating Factor: IF = e^(∫ -1/y dy) = e^(-ln y) = e^(ln(1/y)) = 1/y.\nGeneral solution:\nx · (IF) = ∫ Q(y) · (IF) dy + C\nx · (1/y) = ∫ 2y² · (1/y) dy + C\nx / y = ∫ 2y dy + C = y² + C\nx = y³ + C y.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_de_1_a", questionId = "q_math_de_1", label = "A", text = "x = y³ + C y", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_de_1_b", questionId = "q_math_de_1", label = "B", text = "y = x³ + C x", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_de_1_c", questionId = "q_math_de_1", label = "C", text = "x = 2y³ + C", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_de_1_d", questionId = "q_math_de_1", label = "D", text = "x y = y² + C", isCorrect = false)
            )
        ),
        // Q2: JEE Advanced Homogeneous / Exact
        Pair(
            QuestionEntity(
                id = "q_math_de_2",
                conceptId = "c_math_separable_homogeneous_de",
                difficulty = "Hard",
                prompt = "Let y(x) be the solution of the differential equation (x² + y²) dx - 2xy dy = 0 such that y(1) = 0. Then the value of y(2) is:",
                explanation = "Notice: (x² + y²) dx - 2xy dy = 0 => 2xy dy = (x² + y²) dx => dy/dx = (x² + y²) / (2xy).\nThis is a homogeneous differential equation of degree 2.\nSubstitute y = v x => dy/dx = v + x (dv/dx).\nv + x (dv/dx) = (x² + v²x²) / (2v x²) = (1 + v²) / (2v).\nx (dv/dx) = (1 + v²) / (2v) - v = (1 - v²) / (2v).\nSeparating variables:\n(2v / (1 - v²)) dv = dx / x.\nIntegrating both sides:\n-ln|1 - v²| = ln|x| + ln C => ln|x (1 - v²)| = -ln C => x (1 - v²) = k.\nSubstitute back v = y/x:\nx (1 - y²/x²) = k => x - y²/x = k => x² - y² = k x.\nUsing initial condition y(1) = 0:\n1² - 0 = k(1) => k = 1.\nThus the curve is x² - y² = x => y² = x² - x.\nNow find y(2):\ny(2)² = 2² - 2 = 4 - 2 = 2 => y(2) = ±√2.\nFor the standard positive branch from x² > x, y(2) = √2.",
                status = "published",
                aiProvider = "JEE Advanced Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_de_2_a", questionId = "q_math_de_2", label = "A", text = "√2", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_de_2_b", questionId = "q_math_de_2", label = "B", text = "2", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_de_2_c", questionId = "q_math_de_2", label = "C", text = "1", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_de_2_d", questionId = "q_math_de_2", label = "D", text = "√3", isCorrect = false)
            )
        ),
        // Q3: Order and Degree
        Pair(
            QuestionEntity(
                id = "q_math_de_3",
                conceptId = "c_math_order_degree_formation",
                difficulty = "Medium",
                prompt = "The order and degree of the differential equation [ 1 + (dy/dx)² ]^(5/3) = 7 d²y/dx² are respectively:",
                explanation = "To find the degree, the differential equation must be cleared of fractional exponents on derivatives.\nRaise both sides to the power of 3:\n[ 1 + (dy/dx)² ]⁵ = 7³ (d²y/dx²)³ = 343 (d²y/dx²)³.\nThe highest derivative appearing in this equation is d²y/dx², so Order = 2.\nThe exponent of this highest derivative in the polynomial form is 3, so Degree = 3.\nTherefore, Order = 2, Degree = 3.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_de_3_a", questionId = "q_math_de_3", label = "A", text = "Order = 2, Degree = 3", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_de_3_b", questionId = "q_math_de_3", label = "B", text = "Order = 2, Degree = 5", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_de_3_c", questionId = "q_math_de_3", label = "C", text = "Order = 1, Degree = 2", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_de_3_d", questionId = "q_math_de_3", label = "D", text = "Order = 2, Degree is undefined", isCorrect = false)
            )
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_math_order_degree_formation",
            toConceptId = "c_math_separable_homogeneous_de",
            relationType = "PREREQUISITE",
            note = "Order and classification determine which solution technique (separable vs homogeneous) applies."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_math_separable_homogeneous_de",
            toConceptId = "c_math_linear_bernoulli_exact_de",
            relationType = "PREREQUISITE",
            note = "Linear DE and integrating factors build on anti-derivative calculus and separation methods."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_math_order_degree_formation",
            category = "DEFINITION",
            statement = "The order of a differential equation is the order of the highest derivative present in the equation.",
            ncertSourceRef = "NCERT Mathematics Class XII Chapter 9 Section 9.1 Page 285",
            isVerified = true
        ),
        NcertFactEntity(
            conceptId = "c_math_linear_bernoulli_exact_de",
            category = "FORMULA",
            statement = "The integrating factor of dy/dx + P(x) y = Q(x) is e^(∫ P(x) dx).",
            ncertSourceRef = "NCERT Mathematics Class XII Chapter 9 Section 9.4 Page 310",
            isVerified = true
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_math_de_1",
            conceptId = "c_math_linear_bernoulli_exact_de",
            examName = "JEE-Main",
            examYear = "2022",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2022 25 July Shift 2",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_math_de_2",
            conceptId = "c_math_separable_homogeneous_de",
            examName = "JEE-Advanced",
            examYear = "2020",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced 2020 Paper 2 Question 11",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_math_linear_bernoulli_exact_de",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Linear DE",
            coreContent = "• Type 1: dy/dx + P y = Q => IF = e^(∫ P dx); y · IF = ∫ Q · IF dx + C\n• Type 2: dx/dy + P x = Q => IF = e^(∫ P dy); x · IF = ∫ Q · IF dy + C\n• Exact: x dy + y dx = d(xy); (x dy - y dx)/x² = d(y/x)",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_math_separable_homogeneous_de",
            cardType = "FORMULA_2_MIN",
            title = "2-Min Deep Revision: Homogeneous DE",
            coreContent = "• dy/dx = F(y/x) => substitute y = vx => dy/dx = v + x dv/dx\n• Separates to: dv / [F(v) - v] = dx / x\n• Reducible to separable: dy/dx = f(ax + by + c) => u = ax + by + c",
            readTimeSeconds = 120
        )
    )
}

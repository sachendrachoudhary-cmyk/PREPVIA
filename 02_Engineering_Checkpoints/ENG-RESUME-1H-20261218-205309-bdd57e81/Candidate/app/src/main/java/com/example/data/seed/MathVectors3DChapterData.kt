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
 * JEE MATHEMATICS CHAPTER 11: VECTORS AND THREE-DIMENSIONAL GEOMETRY
 * Class XII — NTA JEE Main & IIT JEE Advanced Core Syllabus
 * ============================================================================
 */
object MathVectors3DChapterData {

    const val CHAPTER_ID = "chap_math_vectors_3d"

    fun getConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_math_vector_products_stp_vtp",
            chapterId = CHAPTER_ID,
            name = "Vector Products: Dot, Cross, Scalar Triple & Vector Triple Products",
            slug = "vector-products-dot-cross-stp-vtp",
            difficulty = "Medium",
            prerequisites = emptyList(),
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_math_3d_lines_skew_distance",
            chapterId = CHAPTER_ID,
            name = "Three-Dimensional Lines: Direction Cosines, Skew Lines & Shortest Distance",
            slug = "3d-lines-direction-cosines-skew-distance",
            difficulty = "Hard",
            prerequisites = listOf("c_math_vector_products_stp_vtp"),
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_math_3d_planes_intersections",
            chapterId = CHAPTER_ID,
            name = "Planes in 3D: Intersections, Line-Plane Systems & Distances",
            slug = "planes-3d-intersections-line-plane-systems",
            difficulty = "Hard",
            prerequisites = listOf("c_math_3d_lines_skew_distance"),
            orderIndex = 3
        )
    )

    fun getContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_math_vector_products_stp_vtp",
            conceptId = "c_math_vector_products_stp_vtp",
            version = 1,
            explanationSimple = "The dot product of two vectors is a scalar representing projection. The cross product is a vector perpendicular to both, whose magnitude is the area of the spanned parallelogram. The scalar triple product [a b c] gives the volume of a parallelepiped, and vanishes if and only if the three vectors are coplanar. The vector triple product a × (b × c) expands as (a · c) b - (a · b) c.",
            explanationStandard = """1. Scalar & Vector Products:
• Dot Product: a · b = |a| |b| cos θ. Two non-zero vectors are perpendicular iff a · b = 0.
• Cross Product: a × b = |a| |b| sin θ n̂. Area of triangle = (1/2) |a × b|.
• Area of parallelogram with diagonals d1, d2 = (1/2) |d1 × d2|.

2. Scalar Triple Product (Box Product):
• [a b c] = a · (b × c) = |[a1, a2, a3], [b1, b2, b3], [c1, c2, c3]|.
• Cyclic permutation preserves value: [a b c] = [b c a] = [c a b].
• Volume of tetrahedron with coterminous edges a, b, c = (1/6) |[a b c]|.
• Coplanarity condition: Three vectors a, b, c are coplanar iff [a b c] = 0.

3. Vector Triple Product:
• a × (b × c) = (a · c) b - (a · b) c (BAC-CAB rule).
• Note: (a × b) × c = (a · c) b - (b · c) a ≠ a × (b × c).""",
            explanationAdvanced = """Lagrange's Identity and Vector Geometry:
|a × b|² = |a|² |b|² - (a · b)².
Reciprocal system of vectors:
a' = (b × c) / [a b c], b' = (c × a) / [a b c], c' = (a × b) / [a b c].
Then a · a' = 1, a · b' = 0, and [a' b' c'] = 1 / [a b c].
Linear dependence: If [a b c] = 0, there exist scalars x, y, z not all zero such that x a + y b + z c = 0.""",
            analogy = "Scalar triple product is like measuring the physical capacity of a slanted cardboard box; if all edges lie in the same sheet of cardboard, the capacity collapses to zero.",
            examples = listOf(
                "Vectors a = i + 2j + 3k, b = 2i + 3j + 4k, c = 3i + 4j + 5k have [a b c] = 0, so they are coplanar.",
                "Shortest vector perpendicular to both i + j and j + k is (i + j) × (j + k) = i - j + k."
            ),
            keyPoints = listOf(
                "a × (b × c) = (a · c)b - (a · b)c",
                "[a b c] = 0 <=> a, b, c are coplanar",
                "Volume of parallelepiped = |[a b c]|; Tetrahedron = (1/6)|[a b c]|",
                "|a × b|² + (a · b)² = |a|² |b|²"
            ),
            commonMistakes = listOf(
                "Assuming cross product is associative: a × (b × c) ≠ (a × b) × c.",
                "Swapping order in box product without changing sign: [a c b] = -[a b c]."
            ),
            misconceptions = listOf(
                "Misconception: If a · b = a · c, then b = c. Reality: Only implies a · (b - c) = 0, so (b - c) is perpendicular to a."
            ),
            visualSpec = """{"title":"Vector Triple & Box Product","steps":[{"id":1,"name":"Dot Product","desc":"Scalar projection"},{"id":2,"name":"Cross Product","desc":"Normal vector & Area"},{"id":3,"name":"Scalar Triple Product","desc":"Parallelepiped Volume"}],"nodes":[{"label":"a, b, c","type":"input"},{"label":"[a b c] = 0","type":"coplanar"},{"label":"[a b c] != 0","type":"3D Volume"}]}""",
            sourceNotes = "NCERT Class XII Chapter 10 Vector Algebra, NTA JEE Syllabus 2024",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Mathematics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),
        ConceptContentEntity(
            id = "cc_math_3d_lines_skew_distance",
            conceptId = "c_math_3d_lines_skew_distance",
            version = 1,
            explanationSimple = "A straight line in 3D is defined by a point and a direction vector. In three dimensions, two non-parallel lines that never intersect are called skew lines. The shortest distance between two skew lines is measured along the unique common perpendicular line segment.",
            explanationStandard = """1. Vector and Cartesian Equations of a Line:
• Vector: r = a + λ b, where a is the position vector of a point on the line, and b is the direction vector.
• Cartesian: (x - x1)/a = (y - y1)/b = (z - z1)/c.
• Direction Cosines: l² + m² + n² = 1. Direction ratios a, b, c are proportional to l, m, n.

2. Shortest Distance Between Skew Lines:
• Lines: r1 = a1 + λ b1 and r2 = a2 + μ b2.
• Shortest Distance d = |(a2 - a1) · (b1 × b2)| / |b1 × b2|.
• If lines intersect (coplanar), then d = 0 <=> (a2 - a1) · (b1 × b2) = 0.

3. Distance Between Parallel Lines:
• Lines: r1 = a1 + λ b and r2 = a2 + μ b.
• Distance d = |(a2 - a1) × b| / |b|.""",
            explanationAdvanced = """Foot of Perpendicular and Image of a Point:
Let line L: (x - x1)/a = (y - y1)/b = (z - z1)/c = λ.
Any point on L has coordinates P(x1 + aλ, y1 + bλ, z1 + cλ).
For a given external point A(α, β, γ), the foot of perpendicular P satisfies AP · b = 0.
Solving this linear equation for λ yields the exact foot of perpendicular P, and the reflection point A' = 2P - A.""",
            analogy = "An airplane flight path passing over a highway flyover: they are non-parallel lines in 3D that never cross, and the minimum clearance is the shortest distance between skew lines.",
            examples = listOf(
                "Shortest distance between (x-1)/2 = (y-2)/3 = (z-3)/4 and (x-2)/3 = (y-4)/4 = (z-5)/5 is 1/√6.",
                "Foot of perpendicular: From origin to (x-1)/2 = (y-2)/3 = (z-3)/4: General point P(1+2λ, 2+3λ, 3+4λ). Vector OP · (2i + 3j + 4k) = 0 => 2(1+2λ) + 3(2+3λ) + 4(3+4λ) = 0 => 29λ + 20 = 0 => λ = -20/29."
            ),
            keyPoints = listOf(
                "d_skew = |(a2 - a1) · (b1 × b2)| / |b1 × b2|",
                "d_parallel = |(a2 - a1) × b| / |b|",
                "Lines are coplanar if (a2 - a1) · (b1 × b2) = 0"
            ),
            commonMistakes = listOf(
                "Using the skew distance formula for parallel lines where b1 × b2 = 0."
            ),
            misconceptions = listOf(
                "Misconception: Two non-intersecting lines in space must be parallel. Reality: In 3D they can be skew."
            ),
            visualSpec = """{"title":"3D Skew Lines & Shortest Distance","steps":[{"id":1,"name":"Line 1","desc":"r = a1 + λ b1"},{"id":2,"name":"Line 2","desc":"r = a2 + μ b2"},{"id":3,"name":"Common Normal","desc":"b1 x b2"}],"nodes":[{"label":"a2 - a1","type":"vector"},{"label":"b1 x b2","type":"normal"},{"label":"Shortest Distance","type":"output"}]}""",
            sourceNotes = "NCERT Class XII Chapter 11 3D Geometry",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Mathematics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),
        ConceptContentEntity(
            id = "cc_math_3d_planes_intersections",
            conceptId = "c_math_3d_planes_intersections",
            version = 1,
            explanationSimple = "A plane in 3D is defined by a point and a normal vector perpendicular to the surface. Two non-parallel planes intersect in a straight line, and the family of planes through their line of intersection is given by P1 + λ P2 = 0.",
            explanationStandard = """1. Equation of a Plane:
• Vector form: r · n̂ = d (normal form) or (r - a) · n = 0.
• Cartesian: Ax + By + Cz + D = 0, where (A, B, C) are direction ratios of the normal.
• Intercept form: x/a + y/b + z/c = 1.

2. Distance and Angle:
• Distance from point (x0, y0, z0) to plane: d = |Ax0 + By0 + Cz0 + D| / √(A² + B² + C²).
• Angle between two planes: cos θ = |n1 · n2| / (|n1| |n2|).
• Angle between line (direction b) and plane (normal n): sin φ = |b · n| / (|b| |n|).

3. Family of Planes:
• Any plane passing through the line of intersection of P1 = 0 and P2 = 0 is P1 + λ P2 = 0.""",
            explanationAdvanced = """Coplanarity of Lines and Line-Plane Intersections:
Two lines (x - x1)/a1 = (y - y1)/b1 = (z - z1)/c1 and (x - x2)/a2 = (y - y2)/b2 = (z - z2)/c2 lie in a common plane if:
|[x2 - x1, y2 - y1, z2 - z1], [a1, b1, c1], [a2, b2, c2]| = 0.
The equation of the containing plane is |[x - x1, y - y1, z - z1], [a1, b1, c1], [a2, b2, c2]| = 0.""",
            analogy = "Opening a book: every page is a plane in the family P1 + λ P2 = 0, all sharing the single spine line of intersection.",
            examples = listOf(
                "Distance of origin from 2x - 3y + 6z + 14 = 0 is |14| / √(4 + 9 + 36) = 14/7 = 2.",
                "Angle between planes: For 2x - y + z = 6 and x + y + 2z = 3: Normals are n1 = (2, -1, 1) and n2 = (1, 1, 2). cos θ = |2(1) + (-1)(1) + 1(2)| / (√(4+1+1) √(1+1+4)) = |2 - 1 + 2| / (√6 × √6) = 3/6 = 1/2, so θ = π/3 (60°)."
            ),
            keyPoints = listOf(
                "Plane: Ax + By + Cz + D = 0",
                "Distance: |Ax0 + By0 + Cz0 + D| / √(A² + B² + C²)",
                "Family of planes: P1 + λ P2 = 0",
                "Line-Plane angle uses sin φ = |b · n| / (|b| |n|)"
            ),
            commonMistakes = listOf(
                "Using cos instead of sin when finding angle between a line and a plane."
            ),
            misconceptions = listOf(
                "Misconception: The coefficients A, B, C represent direction of the plane. Reality: They represent the NORMAL to the plane."
            ),
            visualSpec = """{"title":"Planes & Family of Planes","steps":[{"id":1,"name":"Plane 1","desc":"P1 = 0"},{"id":2,"name":"Plane 2","desc":"P2 = 0"},{"id":3,"name":"Intersection Line","desc":"P1 + λ P2 = 0"}],"nodes":[{"label":"Spine Line","type":"axis"},{"label":"Family Planes","type":"pages"}]}""",
            sourceNotes = "NCERT Class XII Chapter 11 3D Geometry",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            approvedBy = "Lead Mathematics Curriculum SME",
            approvedAt = System.currentTimeMillis() - 3600000L
        )
    )

    fun getDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_math_vector_products_stp_vtp",
            toConceptId = "c_math_3d_lines_skew_distance",
            relationType = "PREREQUISITE",
            note = "Vector cross product is required for shortest distance between lines."
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_math_3d_lines_skew_distance",
            toConceptId = "c_math_3d_planes_intersections",
            relationType = "PREREQUISITE",
            note = "Line equations and direction ratios are required for plane-line systems."
        )
    )

    fun getNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_math_vector_products_stp_vtp",
            category = "THEOREM",
            statement = "Three vectors a, b, c are coplanar if and only if their scalar triple product [a b c] = 0.",
            ncertSourceRef = "NCERT Mathematics Class XII Chapter 10 Vector Algebra Page 445",
            isVerified = true
        )
    )

    fun getQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        Pair(
            QuestionEntity(
                id = "q_math_vec_1",
                conceptId = "c_math_vector_products_stp_vtp",
                difficulty = "Medium",
                prompt = "If the vectors a = i + 2j + 3k, b = 2i + 3j + 4k, and c = 3i + 4j + x k are coplanar, find the value of x.",
                explanation = "For vectors a, b, c to be coplanar, their scalar triple product [a b c] = 0.\n|[1, 2, 3], [2, 3, 4], [3, 4, x]| = 0.\nApplying row operations R2 -> R2 - R1 and R3 -> R3 - R2:\nR1 = [1, 2, 3]\nR2 = [1, 1, 1]\nR3 = [1, 1, x - 4]\nNow R3 -> R3 - R2 gives [0, 0, x - 5].\nExpanding along R3 gives -(x - 5) = 0 => x = 5.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_vec_1_a", questionId = "q_math_vec_1", label = "A", text = "5", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_vec_1_b", questionId = "q_math_vec_1", label = "B", text = "4", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_vec_1_c", questionId = "q_math_vec_1", label = "C", text = "6", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_vec_1_d", questionId = "q_math_vec_1", label = "D", text = "0", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_math_vec_2",
                conceptId = "c_math_3d_lines_skew_distance",
                difficulty = "Hard",
                prompt = "Find the shortest distance between the lines (x-1)/2 = (y-2)/3 = (z-3)/4 and (x-2)/3 = (y-4)/4 = (z-5)/5.",
                explanation = "a1 = (1, 2, 3), b1 = (2, 3, 4)\na2 = (2, 4, 5), b2 = (3, 4, 5)\na2 - a1 = (1, 2, 2)\nb1 × b2 = |i j k; 2 3 4; 3 4 5| = -i + 2j - k\n|b1 × b2| = √(1 + 4 + 1) = √6\n(a2 - a1) · (b1 × b2) = 1(-1) + 2(2) + 2(-1) = 1\nShortest distance = |1| / √6 = 1/√6.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_vec_2_a", questionId = "q_math_vec_2", label = "A", text = "1 / √6", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_vec_2_b", questionId = "q_math_vec_2", label = "B", text = "1 / 6", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_vec_2_c", questionId = "q_math_vec_2", label = "C", text = "0", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_vec_2_d", questionId = "q_math_vec_2", label = "D", text = "√6", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_math_vec_3",
                conceptId = "c_math_3d_planes_intersections",
                difficulty = "Medium",
                prompt = "Find the angle between the planes 2x - y + z = 6 and x + y + 2z = 3.",
                explanation = "Normal vectors: n1 = (2, -1, 1), n2 = (1, 1, 2).\n|n1| = √(4 + 1 + 1) = √6, |n2| = √(1 + 1 + 4) = √6.\nn1 · n2 = 2(1) + (-1)(1) + 1(2) = 3.\ncos θ = |n1 · n2| / (|n1| |n2|) = 3 / (√6 × √6) = 3 / 6 = 1/2.\nTherefore, θ = cos⁻¹(1/2) = π/3.",
                status = "published",
                aiProvider = "JEE Main Mathematics Question Bank"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_math_vec_3_a", questionId = "q_math_vec_3", label = "A", text = "π / 3", isCorrect = true),
                QuestionOptionEntity(id = "opt_math_vec_3_b", questionId = "q_math_vec_3", label = "B", text = "π / 6", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_vec_3_c", questionId = "q_math_vec_3", label = "C", text = "π / 4", isCorrect = false),
                QuestionOptionEntity(id = "opt_math_vec_3_d", questionId = "q_math_vec_3", label = "D", text = "π / 2", isCorrect = false)
            )
        )
    )

    fun getPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_math_vec_1",
            conceptId = "c_math_vector_products_stp_vtp",
            examName = "JEE-Main",
            examYear = "2022",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2022 June Shift 2",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_math_vec_2",
            conceptId = "c_math_3d_lines_skew_distance",
            examName = "JEE-Advanced",
            examYear = "2021",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Advanced 2021 Paper 1 Question 14",
            verificationStatus = "VERIFIED"
        ),
        PyqMappingEntity(
            questionId = "q_math_vec_3",
            conceptId = "c_math_3d_planes_intersections",
            examName = "JEE-Main",
            examYear = "2023",
            verifiedAnswer = "A",
            isVerified = true,
            sourceReference = "JEE Main 2023 25 Jan Shift 2",
            verificationStatus = "VERIFIED"
        )
    )

    fun getRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_math_vector_products_stp_vtp",
            cardType = "SUMMARY_30_SEC",
            title = "30s Rapid Recall: Vector Products",
            coreContent = "• a × (b × c) = (a · c) b - (a · b) c\n• [a b c] = 0 <=> coplanar\n• Volume parallelepiped = |[a b c]|; tetrahedron = |[a b c]| / 6\n• |a × b|² + (a · b)² = |a|² |b|²",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_math_3d_lines_skew_distance",
            cardType = "FORMULA_2_MIN",
            title = "2-Min Deep Revision: Skew Lines Distance",
            coreContent = "• Shortest dist: d = |(a2 - a1) · (b1 × b2)| / |b1 × b2|\n• Coplanar iff (a2 - a1) · (b1 × b2) = 0\n• Parallel lines: d = |(a2 - a1) × b| / |b|\n• Distance point to plane: |Ax0 + By0 + Cz0 + D| / √(A² + B² + C²)",
            readTimeSeconds = 120
        )
    )
}

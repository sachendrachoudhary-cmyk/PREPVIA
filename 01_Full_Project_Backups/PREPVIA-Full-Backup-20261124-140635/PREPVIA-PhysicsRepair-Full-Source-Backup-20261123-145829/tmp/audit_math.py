import re, glob, json

chapters = [
    ("chap_math_sets_relations_functions", "Sets, Relations and Functions", "Class XI", "MathSetsRelationsFunctionsChapterData.kt"),
    ("chap_math_complex_quadratic", "Complex Numbers and Quadratic Equations", "Class XI", "MathComplexQuadraticChapterData.kt"),
    ("chap_math_matrices_determinants", "Matrices and Determinants", "Class XII", "MathMatricesDeterminantsChapterData.kt"),
    ("chap_math_permutations_combinations", "Permutations and Combinations", "Class XI", "MathPermutationsCombinationsChapterData.kt"),
    ("chap_math_binomial_sequences", "Binomial Theorem, Sequences and Series", "Class XI", "MathBinomialSequencesChapterData.kt"),
    ("chap_math_limits_continuity", "Limits, Continuity and Differentiability", "Class XII", "MathLimitsContinuityChapterData.kt"),
    ("chap_math_applications_derivatives", "Applications of Derivatives", "Class XII", "MathApplicationsDerivativesChapterData.kt"),
    ("chap_math_integral_calculus", "Integral Calculus", "Class XII", "MathIntegralCalculusChapterData.kt"),
    ("chap_math_differential_equations", "Differential Equations", "Class XII", "MathDifferentialEquationsChapterData.kt"),
    ("chap_math_coordinate_geometry", "Coordinate Geometry", "Class XI", "MathCoordinateGeometryChapterData.kt"),
    ("chap_math_vectors_3d", "Vectors and 3D Geometry", "Class XII", "MathVectors3DChapterData.kt"),
    ("chap_math_trigonometry", "Trigonometry and Inverse Trigonometric Functions", "Class XI", "MathTrigonometryChapterData.kt"),
    ("chap_math_probability_statistics", "Probability and Statistics", "Class XII", "MathProbabilityStatisticsChapterData.kt"),
]

# Map conceptId -> (conceptName, chapterId, chapterName, classLevel)
concept_map = {}
for ch_id, ch_name, cls, fn in chapters:
    path = f"app/src/main/java/com/example/data/seed/{fn}"
    content = open(path).read()
    # Find ConceptEntity
    c_matches = re.findall(r'ConceptEntity\(\s*id\s*=\s*\"([^\"]+)\".*?name\s*=\s*\"([^\"]+)\"', content, re.DOTALL)
    for cid, cname in c_matches:
        concept_map[cid] = (cname, ch_id, ch_name, cls)

# Parse PYQ mappings
pyq_map = {} # questionId -> PyqMappingEntity dict
for ch_id, ch_name, cls, fn in chapters:
    path = f"app/src/main/java/com/example/data/seed/{fn}"
    content = open(path).read()
    pyqs = re.findall(r'PyqMappingEntity\(\s*id\s*=\s*\"([^\"]+)\".*?questionId\s*=\s*\"([^\"]+)\".*?conceptId\s*=\s*\"([^\"]+)\".*?examName\s*=\s*\"([^\"]+)\".*?year\s*=\s*([0-9]+).*?source\s*=\s*\"([^\"]+)\"', content, re.DOTALL)
    for pid, qid, cid, exam, yr, src in pyqs:
        pyq_map[qid] = {"id": pid, "exam": exam, "year": yr, "source": src, "conceptId": cid}

# Also from MathematicsExpandedQuestionLibrary.kt
exp_content = open("app/src/main/java/com/example/data/seed/MathematicsExpandedQuestionLibrary.kt").read()
exp_pyqs = re.findall(r'PyqMappingEntity\(\s*id\s*=\s*\"([^\"]+)\".*?questionId\s*=\s*\"([^\"]+)\".*?conceptId\s*=\s*\"([^\"]+)\".*?examName\s*=\s*\"([^\"]+)\".*?year\s*=\s*([0-9]+).*?source\s*=\s*\"([^\"]+)\"', exp_content, re.DOTALL)
for pid, qid, cid, exam, yr, src in exp_pyqs:
    pyq_map[qid] = {"id": pid, "exam": exam, "year": yr, "source": src, "conceptId": cid}

# Now parse all questions
all_questions = []

def parse_questions_from_file(filepath, origin_type):
    c = open(filepath).read()
    # Find Pair( QuestionEntity(...), listOf( QuestionOptionEntity(...) ) )
    # Let's find each QuestionEntity block
    # Using regex to extract individual pairs
    pattern = re.compile(r'Pair\(\s*QuestionEntity\((.*?)\)\s*,\s*listOf\((.*?)\)\s*\)', re.DOTALL)
    for m in pattern.finditer(c):
        q_block = m.group(1)
        opt_block = m.group(2)
        
        qid = re.search(r'id\s*=\s*\"([^\"]+)\"', q_block).group(1)
        cid = re.search(r'conceptId\s*=\s*\"([^\"]+)\"', q_block).group(1)
        diff = re.search(r'difficulty\s*=\s*\"([^\"]+)\"', q_block).group(1)
        qtype = re.search(r'questionType\s*=\s*\"([^\"]+)\"', q_block)
        qtype = qtype.group(1) if qtype else "mcq"
        prompt_m = re.search(r'prompt\s*=\s*\"(.*?)\"\s*,\s*\n', q_block, re.DOTALL)
        prompt = prompt_m.group(1) if prompt_m else ""
        expl_m = re.search(r'explanation\s*=\s*\"(.*?)\"\s*,\s*\n', q_block, re.DOTALL)
        expl = expl_m.group(1) if expl_m else ""
        status = re.search(r'status\s*=\s*\"([^\"]+)\"', q_block).group(1)
        aip = re.search(r'aiProvider\s*=\s*\"([^\"]+)\"', q_block).group(1)
        
        # Options
        opts = []
        for opt_m in re.finditer(r'QuestionOptionEntity\(\s*id\s*=\s*\"([^\"]+)\".*?label\s*=\s*\"([^\"]+)\".*?text\s*=\s*\"([^\"]+)\".*?isCorrect\s*=\s*(true|false)', opt_block, re.DOTALL):
            opts.append({
                "id": opt_m.group(1),
                "label": opt_m.group(2),
                "text": opt_m.group(3),
                "isCorrect": opt_m.group(4) == "true"
            })
        
        correct_opts = [o for o in opts if o["isCorrect"]]
        ans_label = correct_opts[0]["label"] if correct_opts else "NONE"
        ans_text = correct_opts[0]["text"] if correct_opts else "NONE"
        
        cname, ch_id, ch_name, cls = concept_map.get(cid, ("Unknown", "Unknown", "Unknown", "Unknown"))
        
        all_questions.append({
            "id": qid,
            "conceptId": cid,
            "conceptName": cname,
            "chapterId": ch_id,
            "chapterName": ch_name,
            "classLevel": cls,
            "difficulty": diff,
            "questionType": qtype,
            "prompt": prompt,
            "explanation": expl,
            "status": status,
            "aiProvider": aip,
            "options": opts,
            "answerLabel": ans_label,
            "answerText": ans_text,
            "origin": origin_type,
            "pyq": pyq_map.get(qid, None)
        })

for ch_id, ch_name, cls, fn in chapters:
    parse_questions_from_file(f"app/src/main/java/com/example/data/seed/{fn}", "seed")

parse_questions_from_file("app/src/main/java/com/example/data/seed/MathematicsExpandedQuestionLibrary.kt", "expanded")

print(f"TOTAL QUESTIONS PARSED: {len(all_questions)}")
with open("/tmp/parsed_questions.json", "w") as out:
    json.dump(all_questions, out, indent=2)

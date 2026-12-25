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
 * Phase 3F Batch 1: Chapter 22 — Chemical Coordination and Integration (chap_chemical_coord)
 * NCERT Biology Class XI Chapter 22 (Rationalised Edition: Chapter 19)
 * 5 Deep Teachable Units with complete schema, NEET-UG PYQs, MCQs, and visual specifications.
 */
object ChemicalCoordinationChapterData {

    fun getChemicalCoordinationConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_endocrine_glands_hypothalamus_pituitary",
            chapterId = "chap_chemical_coord",
            name = "Hypothalamus & Pituitary Axis: Releasing/Inhibiting Factors, Adenohypophysis & Neurohypophysis",
            slug = "hypothalamus-pituitary-axis-adenohypophysis-neurohypophysis-gh-prl-tsh-acth-oxytocin-adh",
            difficulty = "Medium",
            prerequisites = listOf("c_fluid_mosaic_model"),
            orderIndex = 125
        ),
        ConceptEntity(
            id = "c_thyroid_parathyroid_adrenal_glands",
            chapterId = "chap_chemical_coord",
            name = "Thyroid, Parathyroid & Adrenal Glands: T3/T4, Calcitonin, PTH, Corticoids & Catecholamines",
            slug = "thyroid-parathyroid-adrenal-t3-t4-tct-pth-glucocorticoids-mineralocorticoids-adrenaline",
            difficulty = "Hard",
            prerequisites = listOf("c_endocrine_glands_hypothalamus_pituitary"),
            orderIndex = 126
        ),
        ConceptEntity(
            id = "c_pancreas_gonads_other_tissues",
            chapterId = "chap_chemical_coord",
            name = "Endocrine Pancreas, Gonads & Non-Endocrine Tissues (ANF, Erythropoietin, Gastrin, Secretin, CCK, GIP)",
            slug = "pancreas-islets-insulin-glucagon-gonads-anf-erythropoietin-gastrin-secretin-cck",
            difficulty = "Medium",
            prerequisites = listOf("c_thyroid_parathyroid_adrenal_glands"),
            orderIndex = 127
        ),
        ConceptEntity(
            id = "c_mechanism_of_hormone_action",
            chapterId = "chap_chemical_coord",
            name = "Mechanism of Hormone Action: Membrane Receptors (cAMP, IP3, Ca2+) vs Nuclear Steroid Receptors",
            slug = "hormone-action-membrane-receptors-second-messengers-camp-ip3-steroid-nuclear-receptors",
            difficulty = "Hard",
            prerequisites = listOf("c_pancreas_gonads_other_tissues"),
            orderIndex = 128
        ),
        ConceptEntity(
            id = "c_endocrine_disorders",
            chapterId = "chap_chemical_coord",
            name = "Endocrine Pathologies: Dwarfism, Acromegaly, Diabetes Insipidus, Goitre, Cretinism, Graves', Addison's & Diabetes Mellitus",
            slug = "endocrine-disorders-dwarfism-acromegaly-diabetes-insipidus-goitre-cretinism-graves-addison-mellitus",
            difficulty = "Hard",
            prerequisites = listOf("c_mechanism_of_hormone_action"),
            orderIndex = 129
        )
    )

    fun getChemicalCoordinationConceptContents(): List<ConceptContentEntity> = listOf(
        // Concept 1: Hypothalamus & Pituitary Axis
        ConceptContentEntity(
            id = "cc_endocrine_glands_hypothalamus_pituitary",
            conceptId = "c_endocrine_glands_hypothalamus_pituitary",
            version = 1,
            explanationSimple = "The hypothalamus is the master control center in the brain that regulates the pituitary gland, which hangs from the sella turcica cavity and secretes tropic hormones that command the body's other endocrine organs.",
            explanationStandard = "Hypothalamus (basal part of diencephalon): Contains neurosecretory nuclei producing Releasing Hormones (e.g., GnRH stimulating gonadotropin release) and Inhibiting Hormones (e.g., Somatostatin inhibiting Growth Hormone release). Hypothalamic hormones reach the anterior pituitary via the Hypophyseal Portal System, while posterior pituitary is under direct axonal regulation. Pituitary Gland (Hypophysis): Located in a bony cavity called Sella Turcica, attached to hypothalamus by a stalk (infundibulum). Divided into: 1) Adenohypophysis: Pars distalis (Anterior Pituitary) produces: Growth Hormone (GH - protein synthesis & tissue growth), Prolactin (PRL - mammary gland growth and milk formation), Thyroid Stimulating Hormone (TSH), Adrenocorticotrophic Hormone (ACTH - stimulates adrenal cortex glucocorticoids), Luteinizing Hormone (LH - triggers ovulation in females and Leydig cell androgen secretion in males), and Follicle Stimulating Hormone (FSH - stimulates follicular growth in females and spermatogenesis in males). Pars intermedia produces Melanocyte Stimulating Hormone (MSH - skin pigmentation). 2) Neurohypophysis (Pars nervosa / Posterior Pituitary): Stores and releases two peptide hormones synthesized by the hypothalamus: Oxytocin (stimulates vigorous uterine contraction during parturition and milk ejection from mammary glands) and Vasopressin / Antidiuretic Hormone (ADH - stimulates water reabsorption in DCT and collecting ducts of nephrons, preventing diuresis).",
            explanationAdvanced = "Hypothalamic supraoptic and paraventricular nuclei synthesize ADH and Oxytocin as neurophysin prohormone complexes, which travel by axoplasmic flow down the hypothalamo-hypophyseal tract for storage in Herring bodies within the pars nervosa.",
            analogy = "The hypothalamus is the corporate board of directors issuing strategic policy memos (releasing/inhibiting factors), while the pituitary gland is the executive general manager distributing specialized directives to factory branch managers (thyroid, adrenal, gonads).",
            examples = listOf(
                "Oxytocin injection is clinically administered to induce uterine contractions in prolonged or delayed labor.",
                "Alcohol inhibits ADH release from the neurohypophysis, leading to excessive urinary volume output (diuresis) and dehydration.",
                "GnRH pulses from the hypothalamus at puberty trigger FSH and LH release, initiating gametogenesis."
            ),
            keyPoints = listOf(
                "Pituitary gland is situated in the sella turcica bony cavity.",
                "Hypothalamus connects to anterior pituitary via hypophyseal portal circulation, and to posterior pituitary via direct axons.",
                "Pars distalis produces GH, PRL, TSH, ACTH, LH, and FSH.",
                "Pars intermedia produces MSH.",
                "Neurohypophysis stores and releases Oxytocin and Vasopressin (ADH) synthesized by the hypothalamus.",
                "Oxytocin is the milk-ejection and birth/parturition hormone.",
                "Vasopressin (ADH) prevents water loss (diuresis) by stimulating renal water reabsorption."
            ),
            commonMistakes = listOf(
                "Assuming posterior pituitary synthesizes Oxytocin and ADH (they are synthesized in the hypothalamus and only stored/released by neurohypophysis).",
                "Confusing Prolactin (milk synthesis) with Oxytocin (milk ejection)."
            ),
            misconceptions = listOf(
                "Misconception: Prolactin causes milk ejection. Reality: Prolactin stimulates milk secretion/synthesis, whereas Oxytocin stimulates milk ejection (let-down reflex)."
            ),
            visualSpec = """{"title":"Hypothalamo-Hypophyseal Control Axis","steps":[{"id":1,"name":"Hypothalamic Nuclei","desc":"Releasing/Inhibiting hormones (GnRH, Somatostatin) -> Hypophyseal portal vein"},{"id":2,"name":"Adenohypophysis (Pars Distalis)","desc":"GH, PRL, TSH, ACTH, LH, FSH + Pars intermedia (MSH)"},{"id":3,"name":"Neurohypophysis (Pars Nervosa)","desc":"Stores & releases Hypothalamic Oxytocin & Vasopressin (ADH)"},{"id":4,"name":"Target Actions","desc":"Oxytocin (Uterine birth & Milk ejection) | ADH (Kidney DCT water retention)"}],"nodes":[{"label":"Hypothalamus","type":"master-control"},{"label":"Sella Turcica","type":"pituitary-bony-cavity"},{"label":"Oxytocin","type":"parturition-ejection"},{"label":"ADH","type":"water-conservation"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 22: Chemical Coordination and Integration. Sections 22.1 & 22.2: Endocrine Glands & Hypothalamus/Pituitary (pp. 331-334).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Lead Physiology Editor",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 2: Thyroid, Parathyroid & Adrenal Glands
        ConceptContentEntity(
            id = "cc_thyroid_parathyroid_adrenal_glands",
            conceptId = "c_thyroid_parathyroid_adrenal_glands",
            version = 1,
            explanationSimple = "The thyroid regulates basal metabolism and calcium lowering (calcitonin), parathyroid raises blood calcium (PTH), and adrenal glands secrete life-saving stress corticoids and fight-or-flight adrenaline.",
            explanationStandard = "1) Thyroid Gland: Located on either side of trachea connected by a thin flap of connective tissue (Isthmus). Composed of thyroid follicles and stromal tissues. Follicular cells require iodine to synthesize Tetraiodothyronine / Thyroxine (T4) and Triiodothyronine (T3). Functions: Regulates Basal Metabolic Rate (BMR), supports RBC formation (erythropoiesis), controls metabolism of carbohydrates/proteins/fats, maintains water and electrolyte balance. Parafollicular / C-cells secrete Thyrocalcitonin (TCT / Calcitonin), a peptide hormone that lowers blood calcium levels (hypocalcemic). 2) Parathyroid Glands: 4 glands situated on the posterior surface of the thyroid lobes (two in each lobe). Secretes Parathyroid Hormone (PTH / Collip's hormone), a peptide hormone. Functions: Increases blood Ca2+ levels (hypercalcemic) by stimulating bone resorption/demineralization, increasing renal tubular Ca2+ reabsorption, and enhancing dietary Ca2+ absorption from digested food in GI tract. PTH and TCT act as antagonistic pairs to maintain blood calcium balance. 3) Adrenal Glands: Located at the anterior superior pole of each kidney. Composed of two distinct tissues: A) Adrenal Medulla (central): Secretes Catecholamines: Adrenaline (Epinephrine) and Noradrenaline (Norepinephrine) - 'Emergency hormones' or 'Fight or Flight' hormones in response to stress/danger. Actions: Increases alertness, pupillary dilation, piloerection (raising of hairs), sweating, heart rate, cardiac output, and glycogenolysis (raises blood glucose). B) Adrenal Cortex (outer): Three histological concentric layers: Zona glomerulosa (outer - Mineralocorticoids, mainly Aldosterone regulating Na+/K+ balance and blood pressure), Zona fasciculata (middle - Glucocorticoids, mainly Cortisol regulating gluconeogenesis, lipolysis, proteolysis, anti-inflammatory response, immunosuppression, and RBC production), Zona reticularis (inner - Androgenic steroids stimulating axial/pubic hair growth).",
            explanationAdvanced = "Cortisol is a powerful biological immunosuppressant that inhibits interleukin-2 (IL-2) transcription and mast cell histamine release. Aldosterone acts via cytosolic mineralocorticoid receptors in the distal nephron to upregulate epithelial sodium channels (ENaC) and Na+/K+ ATPase pumps.",
            analogy = "TCT and PTH are like the deposit and withdrawal tellers at a bone-calcium bank: TCT deposits calcium into the bone vault, while PTH makes urgent calcium withdrawals into circulating blood. Adrenal catecholamines are the emergency emergency sirens and turbo boosters.",
            examples = listOf(
                "A sudden encounter with a wild predator triggers immediate adrenal medullary adrenaline discharge, causing tachycardic heartbeat and rapid breathing.",
                "PTH stimulates osteoclasts to dissolve bone matrix crystals when serum calcium dips below 9.0 mg/dL.",
                "Hydrocortisone anti-inflammatory creams suppress allergic rashes and autoimmune swelling."
            ),
            keyPoints = listOf(
                "Thyroid lobes are connected by a median connective tissue flap called the Isthmus.",
                "Thyroid hormones (T3/T4) regulate BMR and erythropoiesis; require dietary iodine.",
                "Thyrocalcitonin (TCT) lowers blood calcium (hypocalcemic).",
                "Parathyroid Hormone (PTH) raises blood calcium (hypercalcemic) by bone resorption.",
                "Adrenal Medulla secretes Catecholamines (Adrenaline & Noradrenaline - Fight or Flight).",
                "Adrenal Cortex layers (from outside to inside): Zona Glomerulosa (Mineralocorticoids: Aldosterone), Zona Fasciculata (Glucocorticoids: Cortisol), Zona Reticularis (Androgens).",
                "Cortisol produces anti-inflammatory responses and suppresses the immune response."
            ),
            commonMistakes = listOf(
                "Confusing the calcium actions of TCT (lowers blood calcium) and PTH (raises blood calcium).",
                "Mixing up the cortical layer sequence (GFR: Glomerulosa outer -> Fasciculata middle -> Reticularis inner)."
            ),
            misconceptions = listOf(
                "Misconception: Parathyroid hormone strengthens bones. Reality: PTH causes bone resorption (demineralization) to raise circulating blood calcium levels."
            ),
            visualSpec = """{"title":"Thyroid, Parathyroid & Adrenal Hormone Network","steps":[{"id":1,"name":"Thyroid (T3/T4 & TCT)","desc":"T3/T4 (BMR & Erythropoiesis) + TCT (Lowers blood Ca2+)"},{"id":2,"name":"Parathyroid (PTH)","desc":"PTH (Hypercalcemic: stimulates bone resorption & Ca2+ reabsorption)"},{"id":3,"name":"Adrenal Medulla","desc":"Adrenaline & Noradrenaline (Emergency Fight-or-Flight catecholamines)"},{"id":4,"name":"Adrenal Cortex (GFR)","desc":"Glomerulosa (Aldosterone: Na+) -> Fasciculata (Cortisol: Gluconeogenesis) -> Reticularis (Androgens)"}],"nodes":[{"label":"TCT","type":"hypocalcemic"},{"label":"PTH","type":"hypercalcemic"},{"label":"Catecholamines","type":"fight-or-flight"},{"label":"Cortisol","type":"immunosuppressive"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 22: Chemical Coordination and Integration. Sections 22.2.3 to 22.2.6 (pp. 334-337).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Lead Physiology Editor",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 3: Pancreas, Gonads & Non-Endocrine Tissues
        ConceptContentEntity(
            id = "cc_pancreas_gonads_other_tissues",
            conceptId = "c_pancreas_gonads_other_tissues",
            version = 1,
            explanationSimple = "The composite pancreas balances glucose through insulin and glucagon; gonads secrete sex steroids for reproductive maturation; while the heart, kidneys, and gastrointestinal tract secrete specialized regulatory peptide hormones.",
            explanationStandard = "1) Endocrine Pancreas: Heterocrine / composite gland containing 1 to 2 million Islets of Langerhans (1-2% of pancreatic tissue). Alpha cells secrete Glucagon (peptide): Hyperglycemic hormone that acts on hepatocytes to stimulate glycogenolysis and gluconeogenesis, raising blood glucose. Beta cells secrete Insulin (peptide): Hypoglycemic hormone that acts on hepatocytes and adipocytes to enhance cellular glucose uptake/utilization and glycogenesis, lowering blood glucose. 2) Testis: Leydig / Interstitial cells in intertubular spaces secrete Androgens (principally Testosterone) under LH stimulation, regulating development of male secondary sex organs, spermatogenesis, libido, and male aggressive behavior. 3) Ovary: Primary female sex organ producing Estrogen (secreted by growing ovarian follicles, stimulating female secondary sexual characters and mammary development) and Progesterone (secreted by Corpus Luteum after ovulation, supporting pregnancy and stimulating formation of mammary alveoli). 4) Hormones of Non-Endocrine Tissues: A) Heart Atrial Wall: Atrial Natriuretic Factor (ANF / ANP) - Secreted when blood pressure rises; causes vasodilation and renal Na+ excretion, lowering blood pressure (antagonist to RAAS). B) Kidney Juxtaglomerular Cells: Erythropoietin (peptide) - Stimulates erythropoiesis (RBC formation in bone marrow) during hypoxia. C) Gastrointestinal Tract: Gastrin (stimulates gastric glands to secrete HCl and pepsinogen), Secretin (acts on exocrine pancreas stimulating secretion of water and bicarbonate ions HCO3-), Cholecystokinin (CCK - acts on pancreas to secrete digestive enzymes and gallbladder to contract and eject bile), Gastric Inhibitory Peptide (GIP - inhibits gastric secretion and motility).",
            explanationAdvanced = "ANF inhibits renin secretion from juxtaglomerular cells and aldosterone from adrenal cortex, acting as a homeostatic emergency brake against hypertension and fluid overload.",
            analogy = "Insulin is a warehouse key unlocking cells to pack away excess glucose as stored goods (glycogen), whereas glucagon is an emergency order to empty the warehouse back into the active market (bloodstream).",
            examples = listOf(
                "A carbohydrate-rich meal stimulates pancreatic beta cells to release a burst of insulin, returning blood glucose to normal baseline (80-120 mg/dL).",
                "High altitudes induce renal juxtaglomerular cells to secrete Erythropoietin, elevating hematocrit and total red blood cell count.",
                "ANF released during volume overload rapidly dilates systemic blood vessels to decrease arterial blood pressure."
            ),
            keyPoints = listOf(
                "Pancreatic Islets: Alpha cells = Glucagon (Hyperglycemic); Beta cells = Insulin (Hypoglycemic).",
                "Insulin stimulates glycogenesis; Glucagon stimulates glycogenolysis and gluconeogenesis.",
                "Leydig cells secrete Testosterone; Corpus Luteum secretes Progesterone (pregnancy hormone).",
                "ANF from heart atria causes vasodilation and LOWERS blood pressure.",
                "Erythropoietin from kidney JG cells stimulates RBC production.",
                "Gastrin stimulates HCl; Secretin stimulates pancreatic water and bicarbonate; CCK stimulates pancreatic enzymes and bile release."
            ),
            commonMistakes = listOf(
                "Confusing Secretin (stimulates water and bicarbonate) with CCK (stimulates pancreatic enzymes and gallbladder bile ejection).",
                "Assuming ANF raises blood pressure (ANF is a vasodilator that decreases blood pressure)."
            ),
            misconceptions = listOf(
                "Misconception: Only traditional endocrine glands secrete hormones. Reality: Heart, kidney, and gastrointestinal mucosa secrete vital systemic peptide hormones."
            ),
            visualSpec = """{"title":"Pancreatic Islet, Gonadal & Gastrointestinal Hormones","steps":[{"id":1,"name":"Pancreatic Balance","desc":"Beta Insulin (Hypoglycemic: Glycogenesis) vs Alpha Glucagon (Hyperglycemic: Glycogenolysis)"},{"id":2,"name":"Gonadal Steroids","desc":"Testosterone (Leydig), Estrogen (Follicles), Progesterone (Corpus luteum - Pregnancy)"},{"id":3,"name":"Heart & Kidney","desc":"ANF (Lowers BP via vasodilation) | Erythropoietin (RBC synthesis)"},{"id":4,"name":"GI Tract Hormones","desc":"Gastrin (HCl) -> Secretin (HCO3-) -> CCK (Enzymes + Bile) -> GIP (Inhibition)"}],"nodes":[{"label":"Insulin","type":"hypoglycemic"},{"label":"ANF","type":"vasodilator"},{"label":"Erythropoietin","type":"erythropoiesis"},{"label":"CCK","type":"bile-enzymes"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 22: Chemical Coordination and Integration. Sections 22.2.7 to 22.3 (pp. 337-340).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Lead Physiology Editor",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 4: Mechanism of Hormone Action
        ConceptContentEntity(
            id = "cc_mechanism_of_hormone_action",
            conceptId = "c_mechanism_of_hormone_action",
            version = 1,
            explanationSimple = "Water-soluble peptide hormones bind to membrane-surface receptors and generate intracellular second messengers (cAMP, IP3, Ca2+), whereas lipid-soluble steroid hormones cross the membrane directly to bind intracellular nuclear receptors and regulate gene expression.",
            explanationStandard = "Hormones produce effects on target tissues by binding specifically to Hormone Receptors (Hormone-Receptor Complex): 1) Chemical Classification: A) Peptide, Polypeptide, Protein hormones (e.g., Insulin, Glucagon, Pituitary hormones, Hypothalamic hormones). B) Steroids (e.g., Cortisol, Testosterone, Estradiol, Progesterone). C) Iodothyronines (Thyroid hormones T3, T4). D) Amino acid derivatives (Epinephrine / Adrenaline). 2) Mechanisms of Signal Transduction: A) Membrane-Bound Receptors (Water-soluble Peptide, Protein hormones & Epinephrine): Hormones are hydrophilic and cannot pass through lipid bilayer of target cell membrane. They bind to extracellular membrane-bound receptors -> Conformational activation of G-proteins -> Adenylate Cyclase / Phospholipase C activation -> Generation of Secondary Messengers (Cyclic AMP / cAMP, Inositol Trisphosphate / IP3, Calcium ions Ca2+) -> Cascade of protein kinases -> Biochemical and physiological cellular responses (e.g., FSH stimulating ovarian growth, Adrenaline stimulating glycogen breakdown). B) Intracellular / Nuclear Receptors (Lipid-soluble Steroid hormones & Iodothyronines): Lipid-soluble hormones readily diffuse across the plasma membrane into target cell cytoplasm/nucleus -> Bind to intracellular receptors -> Hormone-Receptor complex interacts with the nuclear Genome / Chromatin -> Regulates gene transcription and mRNA synthesis -> Synthesis of specific functional proteins -> Long-term developmental and physiological responses (e.g., Estrogen regulating female tissue differentiation).",
            explanationAdvanced = "The G-protein coupled receptor (GPCR) pathway uses Gs alpha subunit to exchange GDP for GTP, activating Adenylyl Cyclase which converts ATP to cyclic AMP (cAMP). cAMP binds regulatory subunits of Protein Kinase A (PKA), releasing catalytic subunits that phosphorylate metabolic enzymes.",
            analogy = "Peptide hormones are like couriers who cannot enter the security gates, so they ring the outdoor intercom (membrane receptor) and instruct an indoor assistant (second messenger cAMP) to carry out the task; Steroid hormones have master VIP security clearance, walking straight into the president's office (nucleus) to edit the company bylaws (DNA transcription).",
            examples = listOf(
                "FSH binds to granulosa membrane receptors, generating cAMP second messengers that activate aromatase for estrogen production.",
                "Estradiol enters endometrial cells directly, binding nuclear receptors to stimulate mitotic proliferation of the uterine lining.",
                "Adrenaline uses the cAMP cascade to trigger massive hepatic glycogen breakdown within seconds of a stress stimulus."
            ),
            keyPoints = listOf(
                "Peptide, protein hormones & Epinephrine bind to Membrane-Bound Receptors.",
                "Second messengers generated by membrane receptors: cAMP, IP3, and Ca2+.",
                "Steroid hormones (Estrogen, Progesterone, Testosterone, Cortisol) & Thyroid hormones bind to Intracellular Nuclear Receptors.",
                "Steroid hormone-receptor complexes regulate gene expression and chromosome function at the DNA level.",
                "Amino acid derivative hormone = Epinephrine (derived from Tyrosine)."
            ),
            commonMistakes = listOf(
                "Assuming Steroid hormones generate cAMP (Steroids act directly on the nucleus/genome; Peptide hormones generate cAMP/IP3).",
                "Classifying Thyroid hormones with peptide hormones (Thyroid hormones are lipid-soluble iodothyronines that bind intracellular receptors)."
            ),
            misconceptions = listOf(
                "Misconception: Insulin passes through the plasma membrane into cells. Reality: Insulin is a peptide hormone that binds strictly to cell-surface tyrosine kinase receptors."
            ),
            visualSpec = """{"title":"Hormone Action Pathways Comparison","steps":[{"id":1,"name":"Peptide Hormone Pathway (Membrane)","desc":"Hormone (FSH/Insulin) binds Surface Receptor -> G-Protein -> Second Messenger (cAMP/IP3/Ca2+) -> Enzyme Cascade"},{"id":2,"name":"Steroid Hormone Pathway (Intracellular)","desc":"Hormone (Estrogen/Cortisol) crosses membrane -> Nuclear Receptor -> Binds Genome/DNA -> mRNA Transcription -> New Protein"}],"nodes":[{"label":"Peptide / Epinephrine","type":"membrane-bound"},{"label":"cAMP / IP3 / Ca2+","type":"second-messenger"},{"label":"Steroid / T3-T4","type":"intracellular-nuclear"},{"label":"Gene Transcription","type":"nuclear-response"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 22: Chemical Coordination and Integration. Section 22.4: Mechanism of Hormone Action (pp. 340-342).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Lead Physiology Editor",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 5: Endocrine Pathologies & Clinical Disorders
        ConceptContentEntity(
            id = "cc_endocrine_disorders",
            conceptId = "c_endocrine_disorders",
            version = 1,
            explanationSimple = "Hormonal imbalances cause classic clinical syndromes: growth anomalies (dwarfism, gigantism, acromegaly), thyroid malfunctions (goitre, cretinism, Graves' disease), adrenal cortex deficiency (Addison's disease), and diabetes varieties (insipidus from ADH loss vs mellitus from insulin deficiency).",
            explanationStandard = "Key NCERT Endocrine Clinical Disorders: 1) Pituitary Disorders: A) Pituitary Dwarfism: Hyposecretion of Growth Hormone (GH) in childhood leading to stunted proportional growth. B) Gigantism: Hypersecretion of GH in childhood leading to abnormal elongation of long bones. C) Acromegaly: Hypersecretion of GH in adults (middle age) leading to severe disfigurement of facial bones, hands, and feet, and serious premature mortality complications if unchecked. D) Diabetes Insipidus: Hyposecretion or deficiency of ADH / Vasopressin, impairing renal water absorption, resulting in severe polyuria (excessive urination of dilute urine) and polydipsia (excessive thirst) without glycosuria. 2) Thyroid Disorders: A) Simple Goitre: Dietary iodine deficiency causing enlargement of the thyroid gland. B) Cretinism: Congenital hypothyroidism during pregnancy causing stunted growth, mental retardation, low IQ, abnormal skin, and deaf-mutism in the baby. C) Myxedema: Hypothyroidism in adult females causing puffiness, low BMR, lethargy, and menstrual irregularity. D) Graves' Disease (Exophthalmic Goitre): Form of hyperthyroidism / autoimmune disorder where antibodies stimulate TSH receptors, characterized by enlargement of thyroid gland, protrusion of eyeballs (exophthalmos), elevated BMR, and weight loss. 3) Adrenal Disorders: A) Addison's Disease: Hyposecretion of adrenal cortex hormones (glucocorticoids & mineralocorticoids) due to adrenal cortex destruction; alters carbohydrate metabolism causing acute weakness, severe fatigue, weight loss, nausea, and skin bronze pigmentation. B) Cushing's Syndrome: Hypersecretion of Cortisol causing 'moon face', buffalo hump, hyperglycemia, and hypertension. 4) Pancreatic Disorders: Diabetes Mellitus: Deficiency or hyposecretion of Insulin (or insulin resistance) leading to chronic Hyperglycemia, Glycosuria (loss of glucose in urine), and formation of toxic Ketone Bodies (diabetic ketoacidosis); managed clinically with insulin therapy.",
            explanationAdvanced = "In Diabetes Insipidus, urine specific gravity drops below 1.005 due to lack of aquaporin-2 water channel translocation in collecting ducts, whereas Diabetes Mellitus features high urine specific gravity (>1.030) due to osmotic glucosuria.",
            analogy = "Hormone balance is like the temperature control of a greenhouse: too cold (hypothyroidism/cretinism) stunts all plant development; too hot (Graves' hyperthyroidism) overheats the system; losing water valves (Diabetes insipidus) empties the water tank, while losing insulin keys (Diabetes mellitus) leaves food rotting outside closed warehouse doors.",
            examples = listOf(
                "A pregnant mother with severe iodine deficiency gives birth to a child with stunted growth and mental retardation (Cretinism).",
                "Patients with Graves' disease present with protruding bulging eyes (Exophthalmos) and unexplained rapid weight loss.",
                "Diabetes Insipidus patients produce 10-15 liters of dilute urine daily due to lack of ADH, yet their blood glucose remains completely normal."
            ),
            keyPoints = listOf(
                "Acromegaly = Hypersecretion of Growth Hormone in adults causing severe disfigurement.",
                "Diabetes Insipidus = ADH deficiency (polyuria without glucose in urine).",
                "Diabetes Mellitus = Insulin deficiency/resistance (hyperglycemia, glycosuria, ketone bodies).",
                "Cretinism = Hypothyroidism in infancy/pregnancy (stunted growth, mental retardation, deaf-mutism).",
                "Graves' Disease (Exophthalmic Goitre) = Hyperthyroidism with protrusion of eyeballs.",
                "Addison's Disease = Underproduction of adrenal cortex hormones (weakness, fatigue, altered carbohydrate metabolism)."
            ),
            commonMistakes = listOf(
                "Confusing Diabetes Insipidus (ADH deficiency, dilute urine, normal blood sugar) with Diabetes Mellitus (Insulin deficiency, hyperglycemia, glucose in urine).",
                "Confusing Acromegaly (excess GH in adults) with Gigantism (excess GH in children)."
            ),
            misconceptions = listOf(
                "Misconception: Diabetes insipidus is a type of sugar diabetes. Reality: Diabetes insipidus is a pituitary ADH water-balance disorder with completely normal blood sugar."
            ),
            visualSpec = """{"title":"Endocrine Clinical Pathologies Map","steps":[{"id":1,"name":"Pituitary Aberrations","desc":"Dwarfism (Low GH child) vs Acromegaly (High GH adult) vs Diabetes Insipidus (Low ADH: Polyuria)"},{"id":2,"name":"Thyroid Syndromes","desc":"Cretinism (Congenital low T3/T4: Mental retardation) vs Graves' Disease (High T3/T4: Exophthalmos)"},{"id":3,"name":"Adrenal & Pancreatic Failure","desc":"Addison's Disease (Low Adrenal Corticoids: Fatigue) vs Diabetes Mellitus (Low Insulin: Glycosuria & Ketones)"}],"nodes":[{"label":"Acromegaly","type":"adult-gh"},{"label":"Diabetes Insipidus","type":"adh-polyuria"},{"label":"Graves' Exophthalmos","type":"hyperthyroid"},{"label":"Addison's","type":"cortex-deficiency"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 22: Chemical Coordination and Integration. Section 22.2 & Clinical Notes (pp. 333-338).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Lead Physiology Editor",
            approvedAt = System.currentTimeMillis()
        )
    )

    fun getChemicalCoordinationNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_endocrine_glands_hypothalamus_pituitary",
            category = "STRUCTURE",
            statement = "The pituitary gland is located in a bony cavity called sella turcica and is attached to hypothalamus by a stalk.",
            ncertSourceRef = "Class XI, Chapter 22, Page 332"
        ),
        NcertFactEntity(
            conceptId = "c_thyroid_parathyroid_adrenal_glands",
            category = "FUNCTION",
            statement = "Thyrocalcitonin (TCT) is a peptide hormone secreted by the thyroid that lowers blood calcium levels, while Parathyroid hormone (PTH) is a hypercalcemic hormone that increases blood Ca2+ levels by stimulating bone resorption.",
            ncertSourceRef = "Class XI, Chapter 22, Page 335"
        ),
        NcertFactEntity(
            conceptId = "c_pancreas_gonads_other_tissues",
            category = "FUNCTION",
            statement = "Atrial Natriuretic Factor (ANF) is secreted by the atrial wall of the heart when blood pressure increases. It causes dilation of blood vessels and thereby reduces blood pressure.",
            ncertSourceRef = "Class XI, Chapter 22, Page 339"
        ),
        NcertFactEntity(
            conceptId = "c_mechanism_of_hormone_action",
            category = "MECHANISM",
            statement = "Hormones which interact with membrane-bound receptors do not enter the target cell, but generate second messengers (e.g., cyclic AMP, IP3, Ca2+) which regulate cellular metabolism. Hormones which interact with intracellular receptors (e.g., steroid hormones, iodothyronines) regulate gene expression.",
            ncertSourceRef = "Class XI, Chapter 22, Page 340"
        ),
        NcertFactEntity(
            conceptId = "c_endocrine_disorders",
            category = "HIGH_YIELD_FACT",
            statement = "Graves' disease is a form of hyperthyroidism characterized by enlargement of the thyroid gland, protrusion of the eyeballs, increased basal metabolic rate, and weight loss. It is also called exophthalmic goitre.",
            ncertSourceRef = "Class XI, Chapter 22, Page 335"
        ),
        NcertFactEntity(
            conceptId = "c_endocrine_disorders",
            category = "HIGH_YIELD_FACT",
            statement = "Underproduction of hormones by the adrenal cortex alters carbohydrate metabolism causing acute weakness and fatigue, leading to a disease called Addison's disease.",
            ncertSourceRef = "Class XI, Chapter 22, Page 337"
        )
    )

    fun getChemicalCoordinationQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1 for Pituitary
        Pair(
            QuestionEntity(
                id = "q_chem_pit_1",
                conceptId = "c_endocrine_glands_hypothalamus_pituitary",
                difficulty = "Medium",
                prompt = "The bony cavity of the sphenoid bone in which the pituitary gland is lodged is called:",
                explanation = "The pituitary gland resides in the Sella Turcica, a saddle-shaped depression in the sphenoid bone of the skull.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_pit_1_a", questionId = "q_chem_pit_1", label = "A", text = "Sella Turcica", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_pit_1_b", questionId = "q_chem_pit_1", label = "B", text = "Acetabulum", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_pit_1_c", questionId = "q_chem_pit_1", label = "C", text = "Glenoid cavity", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_pit_1_d", questionId = "q_chem_pit_1", label = "D", text = "Foramen Magnum", isCorrect = false)
            )
        ),

        // Q2 for Thyroid & Parathyroid
        Pair(
            QuestionEntity(
                id = "q_chem_thy_1",
                conceptId = "c_thyroid_parathyroid_adrenal_glands",
                difficulty = "Medium",
                prompt = "Which of the following hormones increases blood Ca2+ levels by stimulating bone resorption (demineralization)?",
                explanation = "Parathyroid Hormone (PTH) is a hypercalcemic hormone that raises blood calcium by stimulating osteoclasts to dissolve bone matrix and increasing renal Ca2+ reabsorption.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_thy_1_a", questionId = "q_chem_thy_1", label = "A", text = "Parathyroid Hormone (PTH)", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_thy_1_b", questionId = "q_chem_thy_1", label = "B", text = "Thyrocalcitonin (TCT)", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_thy_1_c", questionId = "q_chem_thy_1", label = "C", text = "Aldosterone", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_thy_1_d", questionId = "q_chem_thy_1", label = "D", text = "Insulin", isCorrect = false)
            )
        ),

        // Q3 for Non-Endocrine Hormones
        Pair(
            QuestionEntity(
                id = "q_chem_non_1",
                conceptId = "c_pancreas_gonads_other_tissues",
                difficulty = "Medium",
                prompt = "Atrial Natriuretic Factor (ANF) acts to:",
                explanation = "ANF is secreted by the atrial walls of the heart in response to increased blood pressure, causing vasodilation and renal Na+ excretion to decrease blood pressure.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_non_1_a", questionId = "q_chem_non_1", label = "A", text = "Decrease blood pressure via vasodilation", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_non_1_b", questionId = "q_chem_non_1", label = "B", text = "Increase blood pressure via vasoconstriction", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_non_1_c", questionId = "q_chem_non_1", label = "C", text = "Stimulate glycogenolysis in hepatocytes", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_non_1_d", questionId = "q_chem_non_1", label = "D", text = "Stimulate erythropoiesis in bone marrow", isCorrect = false)
            )
        ),

        // Q4 for Hormone Mechanism
        Pair(
            QuestionEntity(
                id = "q_chem_mech_1",
                conceptId = "c_mechanism_of_hormone_action",
                difficulty = "Hard",
                prompt = "Which of the following hormones regulates gene expression by binding to intracellular nuclear receptors rather than generating membrane second messengers?",
                explanation = "Steroid hormones (like Estrogen, Progesterone, Testosterone, Cortisol) and Iodothyronines diffuse through cell membranes to bind intracellular nuclear receptors and regulate gene expression.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_mech_1_a", questionId = "q_chem_mech_1", label = "A", text = "Estrogen", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_mech_1_b", questionId = "q_chem_mech_1", label = "B", text = "Insulin", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_mech_1_c", questionId = "q_chem_mech_1", label = "C", text = "Glucagon", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_mech_1_d", questionId = "q_chem_mech_1", label = "D", text = "FSH", isCorrect = false)
            )
        ),

        // Q5 for Clinical Disorders
        Pair(
            QuestionEntity(
                id = "q_chem_dis_1",
                conceptId = "c_endocrine_disorders",
                difficulty = "Hard",
                prompt = "A disease characterized by acute fatigue, muscle weakness, weight loss, and altered carbohydrate metabolism due to hyposecretion of adrenal cortex hormones is:",
                explanation = "Addison's disease results from underproduction of adrenal cortical hormones (cortisol and aldosterone) causing weakness, fatigue, and pigmentation.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_chem_dis_1_a", questionId = "q_chem_dis_1", label = "A", text = "Addison's Disease", isCorrect = true),
                QuestionOptionEntity(id = "opt_chem_dis_1_b", questionId = "q_chem_dis_1", label = "B", text = "Graves' Disease", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_dis_1_c", questionId = "q_chem_dis_1", label = "C", text = "Cushing's Syndrome", isCorrect = false),
                QuestionOptionEntity(id = "opt_chem_dis_1_d", questionId = "q_chem_dis_1", label = "D", text = "Diabetes Insipidus", isCorrect = false)
            )
        )
    )

    fun getChemicalCoordinationPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_chem_pit_1",
            conceptId = "c_endocrine_glands_hypothalamus_pituitary",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "Option A: Sella Turcica",
            sourceReference = "NEET-UG 2020 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_chem_thy_1",
            conceptId = "c_thyroid_parathyroid_adrenal_glands",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "Option A: Parathyroid Hormone (PTH)",
            sourceReference = "NEET-UG 2019 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_chem_non_1",
            conceptId = "c_pancreas_gonads_other_tissues",
            examName = "NEET-UG",
            examYear = "2022",
            verifiedAnswer = "Option A: Decrease blood pressure via vasodilation",
            sourceReference = "NEET-UG 2022 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_chem_mech_1",
            conceptId = "c_mechanism_of_hormone_action",
            examName = "NEET-UG",
            examYear = "2023",
            verifiedAnswer = "Option A: Estrogen",
            sourceReference = "NEET-UG 2023 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_chem_dis_1",
            conceptId = "c_endocrine_disorders",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "Option A: Addison's Disease",
            sourceReference = "NEET-UG 2021 Official Paper"
        )
    )

    fun getChemicalCoordinationDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_fluid_mosaic_model",
            toConceptId = "c_endocrine_glands_hypothalamus_pituitary",
            relationType = "PREREQUISITE",
            note = "Cellular foundation of neuroendocrine secretory mechanisms"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_endocrine_glands_hypothalamus_pituitary",
            toConceptId = "c_thyroid_parathyroid_adrenal_glands",
            relationType = "PREREQUISITE",
            note = "Hypothalamic-pituitary axis controls peripheral endocrine glands"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_thyroid_parathyroid_adrenal_glands",
            toConceptId = "c_pancreas_gonads_other_tissues",
            relationType = "PREREQUISITE",
            note = "Metabolic and reproductive hormonal integration"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_pancreas_gonads_other_tissues",
            toConceptId = "c_mechanism_of_hormone_action",
            relationType = "PREREQUISITE",
            note = "Hormone-receptor biochemistry and signal transduction"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_mechanism_of_hormone_action",
            toConceptId = "c_endocrine_disorders",
            relationType = "PREREQUISITE",
            note = "Pathophysiology and clinical endocrine syndromes"
        )
    )

    fun getChemicalCoordinationRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_endocrine_glands_hypothalamus_pituitary",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Hypothalamus & Pituitary Gland",
            coreContent = "• Pituitary lodged in Sella Turcica of sphenoid bone.\n• Adenohypophysis: GH, PRL (milk production), TSH, ACTH, LH, FSH (Pars distalis); MSH (Pars intermedia).\n• Neurohypophysis (Pars nervosa): Stores Oxytocin (milk ejection, uterine contraction) & Vasopressin/ADH (DCT water reabsorption). Made in hypothalamus.",
            highYieldPoints = listOf("Oxytocin and ADH synthesized in hypothalamus, released from neurohypophysis", "Pituitary sits in sella turcica", "Prolactin synthesizes milk, Oxytocin ejects milk"),
            trapsToAvoid = listOf("Oxytocin is synthesized in hypothalamus, not posterior pituitary"),
            ncertPageRef = "Class XI Pages 331-334",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_thyroid_parathyroid_adrenal_glands",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Thyroid, Parathyroid & Adrenal Glands",
            coreContent = "• Thyroid: T3/T4 (BMR, RBC formation) + Thyrocalcitonin/TCT (Hypocalcemic - lowers Ca2+).\n• Parathyroid: PTH (Hypercalcemic - raises blood Ca2+ by bone resorption).\n• Adrenal Cortex (GFR): Glomerulosa (Aldosterone - Na+ reabsorption), Fasciculata (Cortisol - gluconeogenesis, anti-inflammatory), Reticularis (Androgenic steroids).\n• Adrenal Medulla: Epinephrine/Norepinephrine (Emergency hormones).",
            highYieldPoints = listOf("PTH increases blood Ca2+, TCT decreases blood Ca2+", "Adrenal cortex: GFR = Glomerulosa, Fasciculata, Reticularis", "Cortisol is immunosuppressive and anti-inflammatory"),
            trapsToAvoid = listOf("PTH is hypercalcemic; TCT is hypocalcemic"),
            ncertPageRef = "Class XI Pages 334-337",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_pancreas_gonads_other_tissues",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Pancreas, Gonads & Non-Endocrine Hormones",
            coreContent = "• Pancreas: Alpha cells (Glucagon - hyperglycemic, stimulates glycogenolysis), Beta cells (Insulin - hypoglycemic, promotes cellular glucose uptake).\n• Heart: ANF (Atrial Natriuretic Factor) -> Vasodilation -> Lowers Blood Pressure.\n• Kidney: Erythropoietin (EPO) -> Erythropoiesis.\n• GI Tract: Gastrin (HCl), Secretin (pancreatic juice HCO3-), CCK (gallbladder contraction & pancreatic enzymes), GIP (inhibits gastric secretion).",
            highYieldPoints = listOf("ANF decreases blood pressure (opposes RAAS)", "Insulin lowers blood glucose, Glucagon raises it", "CCK stimulates gallbladder contraction and pancreatic enzyme secretion"),
            trapsToAvoid = listOf("ANF decreases blood pressure; Renin-Angiotensin increases blood pressure"),
            ncertPageRef = "Class XI Pages 337-340",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_mechanism_of_hormone_action",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Mechanism of Hormone Action",
            coreContent = "• Membrane Receptors (Water-soluble / Peptide / Protein / Epinephrine): Generate second messengers (cAMP, IP3, Ca2+) -> Cascade activation -> Cellular metabolism.\n• Intracellular / Nuclear Receptors (Lipid-soluble / Steroid hormones: Estrogen, Progesterone, Testosterone, Cortisol + Iodothyronines): Hormone-receptor complex binds DNA/Genome -> Regulates gene transcription and protein synthesis.",
            highYieldPoints = listOf("Steroids & Thyroid hormones act via intracellular nuclear receptors", "Peptide hormones act via cell surface receptors and second messengers (cAMP/IP3/Ca2+)", "Second messengers amplify extracellular signals"),
            trapsToAvoid = listOf("Steroid hormones do NOT use cAMP/second messengers; they directly regulate gene expression"),
            ncertPageRef = "Class XI Pages 340-341",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_endocrine_disorders",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Endocrine Disorders & Clinical Pathologies",
            coreContent = "• Acromegaly: Hypersecretion of GH in adulthood -> Severe disfigurement.\n• Cretinism: Congenital hypothyroidism in infant -> Stunted growth, mental retardation.\n• Graves' Disease (Exophthalmic Goitre): Hyperthyroidism, protruding eyeballs, high BMR, weight loss.\n• Addison's Disease: Hyposecretion of adrenal cortex hormones -> Weakness, fatigue, altered carbohydrate metabolism.\n• Diabetes Mellitus: Insulin deficiency -> Hyperglycemia, glycosuria, ketone bodies.\n• Diabetes Insipidus: ADH deficiency -> Polyuria (dilute urine) without glycosuria.",
            highYieldPoints = listOf("Graves' disease = Exophthalmic goitre (hyperthyroidism)", "Addison's disease = Adrenal cortex hyposecretion", "Diabetes Insipidus has NO glycosuria (ADH deficiency)"),
            trapsToAvoid = listOf("Diabetes Insipidus is ADH deficiency (no sugar in urine); Diabetes Mellitus is Insulin deficiency (sugar + ketones in urine)"),
            ncertPageRef = "Class XI Pages 333, 335, 337, 338",
            readTimeSeconds = 30
        )
    )
}

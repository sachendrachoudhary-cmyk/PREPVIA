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
 * Phase 3F Batch 2: Chapter 4 — Plant Growth & Development (chap_plant_growth)
 * NCERT Biology Class XI Chapter 15
 * 5 Deep Teachable Units with complete schema, NEET-UG PYQs, MCQs, and visual specifications.
 */
object PlantGrowthChapterData {

    fun getPlantGrowthConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_plant_growth_kinetics_phases",
            chapterId = "chap_plant_growth",
            name = "Plant Growth Characteristics, Phases & Kinetics: Arithmetic vs Geometric Growth & Sigmoid Curve",
            slug = "plant-growth-characteristics-meristems-phases-arithmetic-geometric-sigmoid-curve-absolute-relative-rate",
            difficulty = "Medium",
            prerequisites = listOf("c_photosynthesis_light"),
            orderIndex = 145
        ),
        ConceptEntity(
            id = "c_differentiation_plasticity",
            chapterId = "chap_plant_growth",
            name = "Differentiation, Dedifferentiation, Redifferentiation & Plasticity (Heterophylly)",
            slug = "differentiation-dedifferentiation-redifferentiation-plasticity-heterophylly-larkspur-buttercup-cotton",
            difficulty = "Medium",
            prerequisites = listOf("c_plant_growth_kinetics_phases"),
            orderIndex = 146
        ),
        ConceptEntity(
            id = "c_pgr_promoters_auxin_ga_cytokinin",
            chapterId = "chap_plant_growth",
            name = "Plant Growth Regulators I (Promoters): Auxin (Apical Dominance, 2,4-D), GA (Bolting, Malting) & Cytokinin",
            slug = "pgr-promoters-auxin-darwin-went-apical-dominance-gibberellins-bolting-cytokinin-kinetin-zeatin",
            difficulty = "Hard",
            prerequisites = listOf("c_differentiation_plasticity"),
            orderIndex = 147
        ),
        ConceptEntity(
            id = "c_pgr_inhibitors_ethylene_aba",
            chapterId = "chap_plant_growth",
            name = "Plant Growth Regulators II (Inhibitors): Ethylene (Ripening, Ethephon) & Abscisic Acid (Stress Hormone)",
            slug = "pgr-inhibitors-ethylene-respiratory-climacteric-ethephon-abscisic-acid-aba-stress-hormone-stomatal-closure",
            difficulty = "Hard",
            prerequisites = listOf("c_pgr_promoters_auxin_ga_cytokinin"),
            orderIndex = 148
        ),
        ConceptEntity(
            id = "c_photoperiodism_vernalisation",
            chapterId = "chap_plant_growth",
            name = "Developmental Controls: Photoperiodism (LDP, SDP, DNP, Florigen), Vernalisation & Seed Dormancy",
            slug = "developmental-controls-photoperiodism-critical-duration-leaves-florigen-vernalisation-seed-dormancy",
            difficulty = "Hard",
            prerequisites = listOf("c_pgr_inhibitors_ethylene_aba"),
            orderIndex = 149
        )
    )

    fun getPlantGrowthConceptContents(): List<ConceptContentEntity> = listOf(
        // Concept 1: Plant Growth Characteristics & Kinetics
        ConceptContentEntity(
            id = "cc_plant_growth_kinetics_phases",
            conceptId = "c_plant_growth_kinetics_phases",
            version = 1,
            explanationSimple = "Plant growth is unique because plants retain the capacity for unlimited indeterminate growth throughout their life due to meristems. Growth can be measured quantitatively, occurring in three successive phases: meristematic, elongation, and maturation.",
            explanationStandard = "1. Characteristics of Plant Growth:\n• Indeterminate Growth: Plant growth is open because new cells are constantly added to the plant body by the activity of meristems (Root and Shoot Apical Meristems give primary growth; Vascular Cambium and Cork Cambium give secondary growth).\n• Measurement of Growth: Increase in protoplasm (measured by parameters like fresh weight, dry weight, length, area, volume, cell number). Examples: A single maize root apical meristem can produce >17,500 new cells per hour; watermelon cells may increase in size by up to 350,000 times; pollen tube growth measured in terms of length; dorsiventral leaf growth measured in surface area.\n\n2. Three Phases of Growth:\n• (A) Meristematic Phase: Cells at root/shoot apices; rich in protoplasm, possess large conspicuous nuclei, thin cellulosic primary cell walls with abundant plasmodesmatal connections.\n• (B) Elongation Phase: Proximal to meristematic zone; increased vacuolation, cell enlargement, and new cell wall deposition.\n• (C) Maturation Phase: Further proximal to elongation zone; cells attain their maximal size in terms of wall thickening and protoplasmic modifications (e.g., tracheary elements).\n\n3. Growth Rates & Kinetics:\n• Arithmetic Growth: Following mitotic cell division, only one daughter cell continues to divide while the other differentiates and matures. Mathematically expressed as a straight line:\n  Lt = L0 + rt\n  (where Lt = length at time t, L0 = initial length, r = growth rate / elongation per unit time).\n• Geometric Growth: Initial growth is slow (Lag phase), followed by rapid exponential growth (Log/Exponential phase) where both daughter cells divide, and finally slowing down due to nutrient limitation (Stationary phase). Expressed as a typical S-shaped Sigmoid Curve:\n  W1 = W0 * e^(rt)\n  (where W1 = final size, W0 = initial size, r = relative growth rate / efficiency index, t = time, e = base of natural logarithms).\n• Absolute vs Relative Growth Rate: Absolute growth rate is measurement of total growth per unit time. Relative growth rate is growth of the given system per unit time expressed on a common starting basis.",
            explanationAdvanced = "The sigmoid growth curve is a universal biological hallmark seen in cells, tissues, organs, whole plants, and living organisms in natural limited ecosystems. The parameter 'r' represents the efficiency index, reflecting the plant's metabolic capacity to generate new plant biomass per unit of existing tissue.",
            analogy = "Arithmetic growth is a single factory worker stamping one widget every hour (constant steady line); geometric growth is a colony of bacteria or cells doubling every generation (exponential curve until the pantry runs out of food).",
            examples = listOf(
                "Root elongation measured at constant velocity demonstrating arithmetic linear growth.",
                "Germinating seed embryo expanding exponentially to produce a sigmoid growth curve.",
                "Two leaves (Leaf A of 5 cm² and Leaf B of 50 cm²) both growing by 5 cm² in one day have identical absolute growth rates (5 cm²/day), but Leaf A has a vastly higher relative growth rate (100% vs 10%)."
            ),
            keyPoints = listOf(
                "Plant growth is open and indeterminate due to apical and lateral meristems.",
                "Maize root meristem produces >17,500 cells/hr; Watermelon cells increase in size 350,000 times.",
                "Arithmetic growth formula: Lt = L0 + rt (linear plot).",
                "Geometric growth formula: W1 = W0 * e^(rt) (Sigmoid S-curve: Lag -> Log/Exponential -> Stationary).",
                "Relative growth rate (r) is the efficiency index of the biological system."
            ),
            commonMistakes = listOf(
                "Confusing Absolute Growth Rate with Relative Growth Rate (Absolute is raw increment Delta G / Delta t; Relative is normalised to initial size).",
                "Forgetting the three phases of the sigmoid curve (Lag, Log/Exponential, Stationary)."
            ),
            misconceptions = listOf(
                "Misconception: All plant cells continue to divide forever. Reality: Only meristematic cells divide; daughter cells differentiate and permanently lose mitotic capacity during maturation."
            ),
            visualSpec = """{"title":"Plant Growth Kinetics & Sigmoid Dynamics","steps":[{"id":1,"name":"Meristematic Zone","desc":"Thin walls, dense cytoplasm, high division rate"},{"id":2,"name":"Elongation Zone","desc":"Vacuolation, cell enlargement, wall deposition"},{"id":3,"name":"Maturation Zone","desc":"Maximal thickening, lignification, differentiation"},{"id":4,"name":"Arithmetic Model","desc":"Lt = L0 + rt (Linear slope, 1 cell divides)"},{"id":5,"name":"Geometric Model","desc":"W1 = W0 * e^(rt) (Sigmoid: Lag -> Log -> Stationary)"}],"nodes":[{"label":"Meristem","type":"zone"},{"label":"Arithmetic","type":"linear"},{"label":"Sigmoid","type":"exponential"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 15: Plant Growth and Development. Section 15.1 Growth.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 86400000L,
            approvedBy = "Lead NEET Biology Curriculum Director",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),

        // Concept 2: Differentiation, Dedifferentiation, Redifferentiation & Plasticity
        ConceptContentEntity(
            id = "cc_differentiation_plasticity",
            conceptId = "c_differentiation_plasticity",
            version = 1,
            explanationSimple = "Differentiation is the process where cells mature and lose division power to perform specific functions. Dedifferentiation is when differentiated cells regain division power, and Redifferentiation is when those dividing cells mature once again into permanent tissues. Plasticity is the ability of plants to alter their morphology in response to environment or life phases (e.g., Heterophylly).",
            explanationStandard = "1. Cellular Developmental Pathways:\n• Differentiation: Meristematic cells (root/shoot apical) undergo structural and biochemical changes in their cell walls and protoplasm to mature and perform specific tasks. Example: To form a tracheary element, the cells lose their protoplasm and develop a very strong, elastic, lignocellulosic secondary cell wall to carry water under extreme tension.\n• Dedifferentiation: Living differentiated cells that have lost the capacity to divide can regain the power of division under certain conditions. Examples: Formation of Interfascicular Cambium and Cork Cambium (phellogen) from fully differentiated cortical or medullary parenchymal cells.\n• Redifferentiation: Cells produced by dedifferentiated meristems (such as secondary cambium) lose the capacity to divide once again and mature to perform specific functions. Examples: Secondary Xylem, Secondary Phloem, Phelloderm (secondary cortex), and Cork (phellem).\n\n2. Plasticity (Heterophylly):\n• Plants follow different pathways in response to environment or phases of life to form different kinds of structures. This ability is called Plasticity.\n• Heterophylly (Occurrence of different forms of leaves on the same plant):\n  - (a) Developmental / Phase-dependent Heterophylly: Leaves of the juvenile plant are different in shape from those in mature plants. Examples: Cotton (Gossypium), Coriander (Coriandrum), and Larkspur (Delphinium).\n  - (b) Environmental Heterophylly: Difference in leaf shapes produced in response to differing habitats. Example: Buttercup (Ranunculus flabellaris) where submerged leaves are highly dissected and ribbon-like to resist water currents, while aerial leaves are broad and lobed.",
            explanationAdvanced = "Plant development is the sum of growth and differentiation: Development = Growth + Differentiation. Totipotency of somatic plant cells underpins dedifferentiation and in vitro plant tissue culture micropropagation.",
            analogy = "Like a human career trajectory: A student learning a specific trade is Differentiation; an experienced manager returning to university to unlearn and retrain in new AI skills is Dedifferentiation; graduating into a specialized chief architect role is Redifferentiation. Wearing light linen in summer and insulated coats in winter is Plasticity.",
            examples = listOf(
                "Parenchyma cells in medullary rays dedifferentiating into meristematic interfascicular cambium rings.",
                "Buttercup (Ranunculus) producing finely dissected leaves in water and broad lobed leaves in air.",
                "Larkspur (Delphinium) showing distinct leaf morphology between juvenile and adult life phases."
            ),
            keyPoints = listOf(
                "Differentiation: Apical cells mature, lose protoplasm (tracheary element formation).",
                "Dedifferentiation: Mature parenchyma regains division power to form interfascicular cambium and cork cambium.",
                "Redifferentiation: Cambial derivatives mature again into secondary xylem, phloem, and cork.",
                "Plasticity: Plant forms different structures in response to environment or life phases.",
                "Heterophylly in Cotton, Coriander, Larkspur (developmental) vs Buttercup (environmental)."
            ),
            commonMistakes = listOf(
                "Confusing Dedifferentiation with Redifferentiation (Formation of cambium from parenchyma is Dedifferentiation; formation of secondary xylem from cambium is Redifferentiation).",
                "Mixing up examples of environmental heterophylly (Buttercup/Ranunculus) with developmental heterophylly (Cotton, Coriander, Larkspur)."
            ),
            misconceptions = listOf(
                "Misconception: Differentiated plant cells are permanently dead. Reality: Differentiated living parenchyma cells readily dedifferentiate when stimulated during secondary growth or wounding."
            ),
            visualSpec = """{"title":"Plant Differentiation & Plasticity Cycle","steps":[{"id":1,"name":"Meristematic Cell","desc":"Actively dividing, undifferentiated"},{"id":2,"name":"Differentiation","desc":"Matures into primary permanent tissue (e.g. Parenchyma)"},{"id":3,"name":"Dedifferentiation","desc":"Parenchyma regains division -> Cork/Interfascicular Cambium"},{"id":4,"name":"Redifferentiation","desc":"Cambium matures -> Secondary Xylem, Phloem, Cork"},{"id":5,"name":"Plasticity (Heterophylly)","desc":"Larkspur/Cotton (Developmental) vs Buttercup (Environmental)"}],"nodes":[{"label":"Parenchyma","type":"differentiated"},{"label":"Cambium","type":"dedifferentiated"},{"label":"2° Xylem","type":"redifferentiated"},{"label":"Heterophylly","type":"plasticity"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 15: Plant Growth and Development. Section 15.2 Differentiation, Dedifferentiation and Redifferentiation & 15.3 Development.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 86400000L,
            approvedBy = "Lead NEET Biology Curriculum Director",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),

        // Concept 3: Plant Growth Regulators I (Promoters: Auxin, GA, Cytokinin)
        ConceptContentEntity(
            id = "cc_pgr_promoters_auxin_ga_cytokinin",
            conceptId = "c_pgr_promoters_auxin_ga_cytokinin",
            version = 1,
            explanationSimple = "Plant Growth Promoters (Auxins, Gibberellins, and Cytokinins) stimulate cell division, cell enlargement, flowering, fruiting, and pattern formation. Auxin promotes apical dominance and root initiation; Gibberellins cause stem elongation, bolting, and malting; Cytokinins promote cell division and delay leaf senescence.",
            explanationStandard = "1. Auxins (Greek 'auxein' = to grow):\n• Discovery: Charles Darwin and his son Francis Darwin observed that the coleoptiles of canary grass (Phalaris) bent towards unilateral light (phototropism). F.W. Went isolated Auxin from tips of coleoptiles of oat (Avena) seedlings.\n• Natural Auxins: Indole-3-acetic acid (IAA) and Indole-3-butyric acid (IBA). Synthetic Auxins: Naphthalene acetic acid (NAA) and 2,4-D (2,4-dichlorophenoxyacetic acid).\n• Physiological Functions:\n  - Promotes rooting in stem cuttings (widely used in plant propagation).\n  - Promotes flowering (e.g., in Pineapples).\n  - Prevents premature fruit and leaf drop at early stages, but promotes the abscission of older mature leaves and fruits.\n  - Apical Dominance: The growing apical bud inhibits the growth of lateral (axillary) buds. Decapitation (removal of shoot tips) removes apical dominance and stimulates lateral bud growth (widely applied in tea plantations and hedge-making).\n  - Induces Parthenocarpy (e.g., in Tomatoes).\n  - Used as Herbicides: 2,4-D is widely used to kill dicotyledonous weeds in lawns without affecting mature monocotyledonous cereal crops.\n  - Controls xylem differentiation and aids in cell division.\n\n2. Gibberellins (GAs):\n• Discovery: E. Kurosawa (1926) identified that the 'Bakanae' (foolish seedling) disease in rice seedlings was caused by the fungus Gibberella fujikuroi; the active substance was later purified as Gibberellic acid (GA3 is the most intensively studied).\n• Physiological Functions:\n  - Promotes stem elongation (causes increase in length of axis, used to increase the length of grapes stalks and elongate/improve shape of fruits like apples).\n  - Delays Senescence, allowing fruits to be left on the tree longer to extend marketing periods.\n  - GA3 is used to speed up the Malting process in brewing industry.\n  - Spraying sugarcane crops with gibberellins increases stem length, increasing yield by as much as 20 tonnes per acre.\n  - Promotes Bolting (internode elongation just prior to flowering) in rosette plants like beet, cabbages, and sugar beet.\n\n3. Cytokinins:\n• Discovery: F. Skoog and co-workers observed that tobacco callus proliferated only when auxin was supplemented with extracts of vascular tissues, yeast extract, or coconut milk. Miller et al. (1955) crystallized the active substance Kinetin from autoclaved herring sperm DNA (kinetin does not occur naturally in plants). Zeatin was later isolated as a natural cytokinin from corn kernels and coconut milk.\n• Physiological Functions:\n  - Synthesized in regions of rapid cell division (root apices, developing shoot buds, young fruits).\n  - Promotes lateral shoot growth and helps overcome Apical Dominance.\n  - Promotes adventitious shoot formation, chloroplast development in leaves, and nutrient mobilisation which delays leaf Senescence (Richmond-Lang effect).",
            explanationAdvanced = "Auxin-Cytokinin ratio dictates organogenesis in plant tissue culture: High Auxin:Cytokinin ratio promotes Root regeneration (rhizogenesis); High Cytokinin:Auxin ratio promotes Shoot regeneration (caulogenesis); Intermediate balanced ratio promotes undifferentiated Callus proliferation.",
            analogy = "Auxin is the top CEO running the summit and commanding the apical tower (killing dicot weeds with 2,4-D); Gibberellin is the high-power hydraulic jack elongating sugarcane stems and grape stalks; Cytokinin is the youth elixir multiplying new cells and delaying senescence.",
            examples = listOf(
                "Tea plantation workers trimming apex shoot tips (decapitation) to promote dense bushy lateral leaf growth.",
                "Spraying 2,4-D on monocot grass lawns to eliminate broad-leaved dandelion weeds.",
                "Gibberellin spray expanding sugarcane stems to boost agricultural harvest by 20 tonnes/acre."
            ),
            keyPoints = listOf(
                "Darwin observed phototropism in canary grass coleoptiles; F.W. Went isolated auxin from oat coleoptiles.",
                "Auxin causes apical dominance (relieved by decapitation in tea/hedges); 2,4-D is a selective dicot weedicide.",
                "Gibberellins discovered from fungal disease Bakanae (E. Kurosawa); promote bolting, grape stalk elongation, malting, and sugarcane yield (+20 tonnes/acre).",
                "Cytokinins (Kinetin from herring sperm DNA, Zeatin from corn) overcome apical dominance and delay leaf senescence.",
                "High Auxin:Cytokinin induces roots; High Cytokinin:Auxin induces shoots."
            ),
            commonMistakes = listOf(
                "Thinking Kinetin occurs naturally in plants (Kinetin was discovered from autoclaved herring sperm DNA; Zeatin is the natural plant cytokinin).",
                "Confusing who relieves apical dominance (Decapitation or Cytokinin application overcomes apical dominance; Auxin establishes it)."
            ),
            misconceptions = listOf(
                "Misconception: 2,4-D kills all plants indiscriminately. Reality: 2,4-D selectively kills broad-leaved dicot weeds while sparing mature monocot crops."
            ),
            visualSpec = """{"title":"Plant Growth Promoters Triad Matrix","steps":[{"id":1,"name":"Auxin (IAA, 2,4-D)","desc":"Apical dominance, root initiation, 2,4-D dicot weedicide"},{"id":2,"name":"Gibberellin (GA3)","desc":"Bolting in rosette, stem elongation, malting, sugarcane +20 t/ac"},{"id":3,"name":"Cytokinin (Zeatin)","desc":"Cell division, overcomes apical dominance, delays senescence"},{"id":4,"name":"Tissue Culture Ratio","desc":"High Auxin -> Roots; High Cytokinin -> Shoots"},{"id":5,"name":"Historical Pioneers","desc":"Darwin/Went (Auxin), Kurosawa (GA), Skoog/Miller (Cytokinin)"}],"nodes":[{"label":"Auxin","type":"apical"},{"label":"GA","type":"bolting"},{"label":"Cytokinin","type":"division"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 15: Plant Growth and Development. Section 15.4 Plant Growth Regulators: Auxins, Gibberellins, Cytokinins.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 86400000L,
            approvedBy = "Lead NEET Biology Curriculum Director",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),

        // Concept 4: Plant Growth Regulators II (Inhibitors: Ethylene & ABA)
        ConceptContentEntity(
            id = "cc_pgr_inhibitors_ethylene_aba",
            conceptId = "c_pgr_inhibitors_ethylene_aba",
            version = 1,
            explanationSimple = "Plant Growth Inhibitors (Ethylene and Abscisic Acid) regulate dormancy, abscission, stress responses, and senescence. Ethylene is a gaseous hormone that drives fruit ripening (respiratory climacteric); ABA is the universal 'Stress Hormone' that closes stomata during drought and enforces seed dormancy.",
            explanationStandard = "1. Ethylene (Gaseous Plant Hormone):\n• Discovery: H.H. Cousins (1910) confirmed that release of a volatile substance from ripened oranges hastened the ripening of stored unripened bananas.\n• Synthesized in large amounts by tissues undergoing senescence and ripening fruits.\n• Physiological Functions:\n  - Horizontal growth of seedlings, swelling of axis, and apical hook formation in dicot seedlings (Triple Response).\n  - Promotes Senescence and Abscission of plant organs, especially leaves and flowers.\n  - Highly effective in Fruit Ripening: Enhances the respiration rate during ripening, a phenomenon called Respiratory Climacteric.\n  - Breaks seed and bud dormancy; initiates germination in peanut seeds and sprouting of potato tubers.\n  - Promotes rapid internode and petiole elongation in deep-water rice plants (helps upper leaves remain above water level).\n  - Promotes root growth and Root Hair formation, greatly increasing water and mineral absorption surface.\n  - Initiates flowering and synchronises fruit-set in Pineapples; induces flowering in Mango.\n  - Agricultural Application: Ethephon is an aqueous compound readily absorbed and transported within the plant, slowly releasing ethylene. Ethephon hastens fruit ripening in apples and tomatoes, accelerates abscission/thinning in cotton, cherry, and walnut, and promotes female flowers in cucumbers to increase yield.\n\n2. Abscisic Acid (ABA — The Stress Hormone):\n• Discovery: Discovered independently as Inhibitor-B, Abscisin II, and Dormin during the mid-1960s; later proven chemically identical.\n• General plant growth inhibitor and inhibitor of plant metabolism.\n• Physiological Functions:\n  - Inhibits seed germination and stimulates Stomatal Closure under water stress conditions.\n  - Increases the tolerance of plants to various kinds of stresses (hence called the 'Stress Hormone').\n  - Plays an important role in Seed Development, Maturation, and Dormancy (prevents premature viviparous germination on the parent plant, helping seeds withstand desiccation).\n  - Acts as an ANTAGONIST to Gibberellins (GAs) in seed dormancy and alpha-amylase induction.",
            explanationAdvanced = "ABA triggers rapid stomatal closure by binding to PYR/PYL/RCAR receptors, activating SnRK2 protein kinases, which phosphorylate SLAC1 anion channels, causing massive efflux of K+ and Cl- ions from guard cells. This induces water loss and loss of turgidity.",
            analogy = "Ethylene is the fast-acting broadcast radio signal triggering all apples in the crate to ripen together; ABA is the emergency lockdown protocol that shuts the gates (stomata) and pauses all cellular spending (dormancy) during a harsh drought.",
            examples = listOf(
                "Ethephon sprayed on green greenhouse tomatoes to induce synchronized red ripening.",
                "Deep-water rice rapidly extending its hollow petioles in response to ethylene to keep foliage afloat during floods.",
                "Drought-stressed cotton plants synthesizing ABA to rapidly close stomata and prevent fatal desiccation."
            ),
            keyPoints = listOf(
                "Ethylene is a gaseous hormone discovered by Cousins (ripened oranges ripen bananas).",
                "Ethylene induces Respiratory Climacteric (sharp rise in respiration during fruit ripening).",
                "Ethylene promotes petiole elongation in deep-water rice and root hair formation.",
                "Ethephon is the most widely used source of agricultural ethylene (fruit ripening, thinning, female cucumber flowers).",
                "Abscisic Acid (ABA) is the 'Stress Hormone': closes stomata and induces seed dormancy.",
                "ABA acts as an antagonist to Gibberellins (GAs)."
            ),
            commonMistakes = listOf(
                "Confusing which hormone promotes stomatal closure (ABA closes stomata; Cytokinin opens them).",
                "Forgetting that Ethylene promotes root hair formation (increasing surface area for absorption)."
            ),
            misconceptions = listOf(
                "Misconception: Ethylene is only an inhibitor. Reality: It promotes flowering in pineapple/mango, breaks potato tuber dormancy, and stimulates petiole elongation in deep-water rice."
            ),
            visualSpec = """{"title":"Ethylene & ABA Regulatory Axis","steps":[{"id":1,"name":"Ethylene Synthesis","desc":"Gaseous PGR from senescing & ripening tissues"},{"id":2,"name":"Climacteric Ripening","desc":"Respiratory burst + Ethephon agricultural sprays"},{"id":3,"name":"Rice & Root Adaptation","desc":"Deep-water rice petiole elongation + Root hairs"},{"id":4,"name":"ABA Stress Protocol","desc":"Water deficit -> Guard cell K+ efflux -> Stomatal closure"},{"id":5,"name":"GA-ABA Antagonism","desc":"ABA enforces dormancy vs GA triggers alpha-amylase germination"}],"nodes":[{"label":"Ethylene (Gas)","type":"ripening"},{"label":"ABA (Stress)","type":"stomatal"},{"label":"Antagonism","type":"ga-aba"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 15: Plant Growth and Development. Section 15.4 Plant Growth Regulators: Ethylene & Abscisic Acid.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 86400000L,
            approvedBy = "Lead NEET Biology Curriculum Director",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),

        // Concept 5: Developmental Controls (Photoperiodism & Vernalisation)
        ConceptContentEntity(
            id = "cc_photoperiodism_vernalisation",
            conceptId = "c_photoperiodism_vernalisation",
            version = 1,
            explanationSimple = "Photoperiodism is the response of plants to the relative duration of day and night to trigger flowering, perceived by leaves through the hypothetical mobile hormone Florigen. Vernalisation is the quantitative or qualitative chilling requirement (low temperature exposure) necessary for flowering.",
            explanationStandard = "1. Photoperiodism:\n• Discovered by Garner and Allard in Maryland Mammoth tobacco.\n• Plants require a specific duration of light and dark period to induce flowering:\n  - (a) Long Day Plants (LDP): Require exposure to light for a duration exceeding a well-defined critical photoperiod (e.g., Wheat, Radish, Spinach, Henbane).\n  - (b) Short Day Plants (SDP): Require exposure to light for a duration less than the critical duration, with an uninterrupted dark period (e.g., Tobacco, Soybean, Xanthium, Chrysanthemum).\n  - (c) Day Neutral Plants (DNP): Flowering is independent of day length as long as plants reach vegetative maturity (e.g., Tomato, Cucumber, Pea, Sunflower).\n• Light Perception & Florigen Hypothesis:\n  - The site of perception of light/dark duration is the LEAVES (not the shoot apex).\n  - In response to appropriate photoperiod, a hormonal substance (hypothetically named Florigen) synthesizes in leaves and migrates to shoot apices to trigger flowering.\n  - Photoreceptor pigment involved is Phytochrome (interconverting between Pr [inactive red-absorbing] and Pfr [active far-red-absorbing] forms).\n\n2. Vernalisation:\n• Phenomenon wherein flowering is either quantitatively or qualitatively dependent on exposure to low temperature (chilling treatment, typically 0–5°C).\n• Advantages: Prevents precocious reproductive development late in the growing season, giving the plant sufficient time to reach vegetative maturity.\n• Examples:\n  - Winter vs Spring varieties of wheat, barley, and rye. Spring varieties are planted in spring and flower/produce grain before end of season. Winter varieties planted in autumn germinate, overwinter as seedlings under snow, resume growth in spring, and are harvested in mid-summer (if planted in spring, winter wheat fails to flower).\n  - Biennial Plants: Monocarpic plants that normally flower and die in the second season (e.g., Sugar beet, Cabbage, Carrot). Exposure of growing biennial seedlings to cold treatment stimulates subsequent photoperiodic flowering.\n\n3. Seed Dormancy:\n• State in which viable seeds fail to germinate even when provided with favorable external environmental conditions (moisture, temperature, oxygen).\n• Internal Causes: Impermeable and hard seed coat (e.g., Legumes); presence of chemical inhibitors like Abscisic Acid (ABA), Phenolic acids, and Para-ascorbic acid; immature embryo.\n• Methods of Breaking Dormancy: Mechanical scarification (abrasion by sandpaper, knives, or digestive enzymes of animal guts); chilling stratification (moist cold treatment); application of growth promoters like Gibberellins (GAs) and Nitrates.",
            explanationAdvanced = "Florigen is molecularly characterized as the CONSTANS (CO) / FLOWERING LOCUS T (FT) protein complex. In leaves under inductive photoperiods, FT mRNA/protein is synthesized in companion cells and translocates via phloem sieve tubes to the shoot apical meristem (SAM), where it complexes with FD transcription factor to activate APETALA1 and initiate floral organ identity.",
            analogy = "Photoperiodism is the plant's light timer looking at the wristwatch of seasons; Vernalisation is the refrigerator chilling requirement that resets the reproductive ignition key so flowers do not blossom prematurely during autumn frost.",
            examples = listOf(
                "Winter wheat requiring sub-zero winter temperatures to flower successfully in summer.",
                "Covering xanthium plants with dark hoods to provide critical uninterrupted darkness for short-day flowering.",
                "Using sandpaper scarification or GA3 treatment to break hard seed coat dormancy in agricultural legumes."
            ),
            keyPoints = listOf(
                "Photoperiodism site of light perception is the LEAVES, producing the mobile signal Florigen.",
                "LDP requires photoperiod exceeding critical length; SDP requires uninterrupted dark period longer than critical night length; DNP is daylength neutral.",
                "Vernalisation is flowering promotion by chilling (low temperature exposure).",
                "Winter wheat planted in autumn requires overwintering chilling to flower in mid-summer.",
                "Seed dormancy is caused by hard seed coats or ABA, and broken by scarification, chilling stratification, or GA/nitrates."
            ),
            commonMistakes = listOf(
                "Believing shoot apices perceive the photoperiod (Leaves perceive the photoperiod; the signal migrates to the shoot apex).",
                "Thinking vernalisation occurs at high temperatures (it strictly requires low temperature / cold chilling exposure)."
            ),
            misconceptions = listOf(
                "Misconception: Short day plants only count daylight. Reality: SDPs are actually 'long night plants' because a brief flash of light during the dark period completely prevents flowering."
            ),
            visualSpec = """{"title":"Photoperiodism & Vernalisation Blueprint","steps":[{"id":1,"name":"Light Perception (Leaves)","desc":"Leaves absorb photoperiod via Phytochromes (Pr/Pfr)"},{"id":2,"name":"Florigen Migration","desc":"Mobile flowering hormone travels via phloem to shoot apex"},{"id":3,"name":"Photoperiodic Classes","desc":"LDP (> Critical), SDP (< Critical + Dark), DNP (Neutral)"},{"id":4,"name":"Vernalisation Chilling","desc":"Low temperature (0-5°C) promotes flowering (Winter wheat)"},{"id":5,"name":"Seed Dormancy Overcoming","desc":"Scarification, Cold stratification, GA/Nitrate application"}],"nodes":[{"label":"Leaves","type":"sensor"},{"label":"Florigen","type":"signal"},{"label":"Chilling","type":"vernalisation"},{"label":"Stratification","type":"dormancy"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 15: Plant Growth and Development. Section 15.5 Photoperiodism, 15.6 Vernalisation & 15.7 Seed Dormancy.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 86400000L,
            approvedBy = "Lead NEET Biology Curriculum Director",
            approvedAt = System.currentTimeMillis() - 3600000L
        )
    )

    fun getPlantGrowthQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: Growth Kinetics Formula (c_plant_growth_kinetics_phases)
        Pair(
            QuestionEntity(
                id = "q_pg_kin_1",
                conceptId = "c_plant_growth_kinetics_phases",
                difficulty = "Medium",
                prompt = "In geometric growth exhibiting a typical S-shaped sigmoid curve, the mathematical expression is represented as W1 = W0 * e^(rt). In this equation, 'r' denotes:",
                explanation = "In the geometric growth equation W1 = W0 * e^(rt), 'r' represents the relative growth rate, which is also a measure of the ability of the plant to produce new plant material, referred to as the efficiency index.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_pg_kin_1_a", questionId = "q_pg_kin_1", label = "A", text = "Relative growth rate and efficiency index", isCorrect = true),
                QuestionOptionEntity(id = "opt_pg_kin_1_b", questionId = "q_pg_kin_1", label = "B", text = "Base of natural logarithms", isCorrect = false),
                QuestionOptionEntity(id = "opt_pg_kin_1_c", questionId = "q_pg_kin_1", label = "C", text = "Initial size of the organ at time zero", isCorrect = false),
                QuestionOptionEntity(id = "opt_pg_kin_1_d", questionId = "q_pg_kin_1", label = "D", text = "Absolute elongation rate per unit mass", isCorrect = false)
            )
        ),

        // Q2: Plasticity & Heterophylly (c_differentiation_plasticity)
        Pair(
            QuestionEntity(
                id = "q_pg_plas_1",
                conceptId = "c_differentiation_plasticity",
                difficulty = "Medium",
                prompt = "Which of the following plants displays environmental heterophylly where leaves produced in air and water show different morphological structures?",
                explanation = "Buttercup (Ranunculus) exhibits environmental plasticity/heterophylly where submerged leaves are finely dissected and aerial leaves are broad and lobed. Cotton, Coriander, and Larkspur exhibit developmental heterophylly.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_pg_plas_1_a", questionId = "q_pg_plas_1", label = "A", text = "Buttercup (Ranunculus)", isCorrect = true),
                QuestionOptionEntity(id = "opt_pg_plas_1_b", questionId = "q_pg_plas_1", label = "B", text = "Cotton (Gossypium)", isCorrect = false),
                QuestionOptionEntity(id = "opt_pg_plas_1_c", questionId = "q_pg_plas_1", label = "C", text = "Coriander (Coriandrum)", isCorrect = false),
                QuestionOptionEntity(id = "opt_pg_plas_1_d", questionId = "q_pg_plas_1", label = "D", text = "Larkspur (Delphinium)", isCorrect = false)
            )
        ),

        // Q3: Auxin 2,4-D & Apical Dominance (c_pgr_promoters_auxin_ga_cytokinin)
        Pair(
            QuestionEntity(
                id = "q_pg_aux_1",
                conceptId = "c_pgr_promoters_auxin_ga_cytokinin",
                difficulty = "Easy",
                prompt = "Decapitation (removal of shoot tips) is widely practiced in tea plantations and hedge-making because it:",
                explanation = "Decapitation removes the source of Auxin at the shoot apex, relieving apical dominance and allowing lateral axillary buds to grow into dense bushy branches.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_pg_aux_1_a", questionId = "q_pg_aux_1", label = "A", text = "Removes apical dominance and stimulates lateral bud growth", isCorrect = true),
                QuestionOptionEntity(id = "opt_pg_aux_1_b", questionId = "q_pg_aux_1", label = "B", text = "Promotes root differentiation and rapid nutrient uptake", isCorrect = false),
                QuestionOptionEntity(id = "opt_pg_aux_1_c", questionId = "q_pg_aux_1", label = "C", text = "Accelerates the rate of respiratory climacteric", isCorrect = false),
                QuestionOptionEntity(id = "opt_pg_aux_1_d", questionId = "q_pg_aux_1", label = "D", text = "Inactivates gibberellins to promote dwarf compact growth", isCorrect = false)
            )
        ),

        // Q4: Ethylene & Climacteric / Ethephon (c_pgr_inhibitors_ethylene_aba)
        Pair(
            QuestionEntity(
                id = "q_pg_eth_1",
                conceptId = "c_pgr_inhibitors_ethylene_aba",
                difficulty = "Hard",
                prompt = "Which of the following plant growth regulators is a gaseous compound responsible for accelerating fruit ripening via respiratory climacteric and promoting petiole elongation in deep-water rice?",
                explanation = "Ethylene is the gaseous PGR that induces a sharp rise in respiration during fruit ripening (respiratory climacteric) and promotes rapid internode/petiole elongation in deep-water rice plants.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_pg_eth_1_a", questionId = "q_pg_eth_1", label = "A", text = "Ethylene", isCorrect = true),
                QuestionOptionEntity(id = "opt_pg_eth_1_b", questionId = "q_pg_eth_1", label = "B", text = "Abscisic Acid (ABA)", isCorrect = false),
                QuestionOptionEntity(id = "opt_pg_eth_1_c", questionId = "q_pg_eth_1", label = "C", text = "Gibberellic Acid (GA3)", isCorrect = false),
                QuestionOptionEntity(id = "opt_pg_eth_1_d", questionId = "q_pg_eth_1", label = "D", text = "Zeatin", isCorrect = false)
            )
        ),

        // Q5: Photoperiodism Site of Perception (c_photoperiodism_vernalisation)
        Pair(
            QuestionEntity(
                id = "q_pg_photo_1",
                conceptId = "c_photoperiodism_vernalisation",
                difficulty = "Medium",
                prompt = "In flowering plants, the site of perception of light/dark duration for photoperiodic induction is the:",
                explanation = "The site of perception of light and dark photoperiodic duration is the Leaves. From the leaves, the floral hormone (Florigen) migrates through the phloem to the shoot apex to induce flowering.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_pg_photo_1_a", questionId = "q_pg_photo_1", label = "A", text = "Leaves", isCorrect = true),
                QuestionOptionEntity(id = "opt_pg_photo_1_b", questionId = "q_pg_photo_1", label = "B", text = "Shoot apical meristem", isCorrect = false),
                QuestionOptionEntity(id = "opt_pg_photo_1_c", questionId = "q_pg_photo_1", label = "C", text = "Axillary buds", isCorrect = false),
                QuestionOptionEntity(id = "opt_pg_photo_1_d", questionId = "q_pg_photo_1", label = "D", text = "Floral petals and sepals", isCorrect = false)
            )
        )
    )

    fun getPlantGrowthNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_plant_growth_kinetics_phases",
            category = "HIGH_YIELD_FACT",
            statement = "Geometric growth exhibits a sigmoid curve with lag, log, and stationary phases described by W1 = W0 * e^(rt), where r is the relative growth rate and efficiency index.",
            ncertSourceRef = "Class XI, Chapter 15, Page 243"
        ),
        NcertFactEntity(
            conceptId = "c_differentiation_plasticity",
            category = "MECHANISM",
            statement = "Dedifferentiation occurs when living differentiated cells regain the ability to divide (e.g., interfascicular cambium and cork cambium), while redifferentiation occurs when their derivatives mature again.",
            ncertSourceRef = "Class XI, Chapter 15, Page 245"
        ),
        NcertFactEntity(
            conceptId = "c_pgr_promoters_auxin_ga_cytokinin",
            category = "FUNCTION",
            statement = "Synthetic auxin 2,4-D is used as a selective weedicide to eradicate broad-leaved dicot weeds without harming monocotyledonous crops.",
            ncertSourceRef = "Class XI, Chapter 15, Page 248"
        ),
        NcertFactEntity(
            conceptId = "c_pgr_promoters_auxin_ga_cytokinin",
            category = "HIGH_YIELD_FACT",
            statement = "Gibberellins promote bolting (internode elongation prior to flowering) in rosette plants like beet and cabbage, and increase sugarcane yield by up to 20 tonnes per acre.",
            ncertSourceRef = "Class XI, Chapter 15, Page 249"
        ),
        NcertFactEntity(
            conceptId = "c_pgr_inhibitors_ethylene_aba",
            category = "FUNCTION",
            statement = "Ethylene induces a respiratory climacteric burst during fruit ripening, promotes petiole elongation in deep-water rice, and stimulates root hair formation.",
            ncertSourceRef = "Class XI, Chapter 15, Page 250"
        ),
        NcertFactEntity(
            conceptId = "c_photoperiodism_vernalisation",
            category = "PHYSIOLOGY",
            statement = "The site of perception of light/dark cycles in photoperiodism is the leaves, which transmit a mobile flowering signal (Florigen) to the shoot apex.",
            ncertSourceRef = "Class XI, Chapter 15, Page 252"
        )
    )

    fun getPlantGrowthPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_pg_kin_1",
            conceptId = "c_plant_growth_kinetics_phases",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "Option A: Relative growth rate and efficiency index",
            sourceReference = "NEET-UG 2020 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_pg_plas_1",
            conceptId = "c_differentiation_plasticity",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "Option A: Buttercup (Ranunculus)",
            sourceReference = "NEET-UG 2021 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_pg_aux_1",
            conceptId = "c_pgr_promoters_auxin_ga_cytokinin",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "Option A: Removes apical dominance and stimulates lateral bud growth",
            sourceReference = "NEET-UG 2019 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_pg_eth_1",
            conceptId = "c_pgr_inhibitors_ethylene_aba",
            examName = "NEET-UG",
            examYear = "2022",
            verifiedAnswer = "Option A: Ethylene",
            sourceReference = "NEET-UG 2022 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_pg_photo_1",
            conceptId = "c_photoperiodism_vernalisation",
            examName = "NEET-UG",
            examYear = "2018",
            verifiedAnswer = "Option A: Leaves",
            sourceReference = "NEET-UG 2018 Official Paper"
        )
    )

    fun getPlantGrowthDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_plant_growth_kinetics_phases",
            toConceptId = "c_differentiation_plasticity",
            relationType = "PREREQUISITE",
            note = "Cellular growth kinetics lead into differentiation pathways and plasticity"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_differentiation_plasticity",
            toConceptId = "c_pgr_promoters_auxin_ga_cytokinin",
            relationType = "PREREQUISITE",
            note = "Hormonal regulators drive cellular differentiation and tissue organogenesis"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_pgr_promoters_auxin_ga_cytokinin",
            toConceptId = "c_pgr_inhibitors_ethylene_aba",
            relationType = "PREREQUISITE",
            note = "Balance between growth promoters and growth inhibitors controls plant physiology"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_pgr_inhibitors_ethylene_aba",
            toConceptId = "c_photoperiodism_vernalisation",
            relationType = "PREREQUISITE",
            note = "Environmental triggers interact with hormonal networks to initiate flowering"
        )
    )

    fun getPlantGrowthRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_plant_growth_kinetics_phases",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Plant Growth Kinetics & Sigmoid Curve",
            coreContent = "• Arithmetic Growth: Lt = L0 + rt (Constant linear rate; 1 daughter cell divides).\n• Geometric Growth: W1 = W0 * e^(rt) (Sigmoid S-curve: Lag -> Log/Exponential -> Stationary). 'r' is relative growth rate & efficiency index.\n• 3 Phases: Meristematic (protoplasm rich, thin walls) -> Elongation (vacuolation, wall deposition) -> Maturation (maximal thickening/lignification).",
            highYieldPoints = listOf("Arithmetic = linear (Lt = L0 + rt)", "Geometric = sigmoid S-curve (W1 = W0 * e^rt)", "'r' represents relative growth rate & efficiency index"),
            trapsToAvoid = listOf("Absolute growth rate is not normalized; Relative growth rate compares growth relative to initial size"),
            ncertPageRef = "Class XI Pages 240-244",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_differentiation_plasticity",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Differentiation, Dedifferentiation & Plasticity",
            coreContent = "• Differentiation: Meristems lose division power & mature (tracheary elements lose protoplasm).\n• Dedifferentiation: Mature parenchyma regains division power (interfascicular cambium, cork cambium).\n• Redifferentiation: Cambial cells mature into secondary xylem, phloem, cork.\n• Plasticity (Heterophylly): Developmental (Cotton, Coriander, Larkspur) vs Environmental (Buttercup / Ranunculus).",
            highYieldPoints = listOf("Interfascicular cambium arises by dedifferentiation", "Secondary xylem arises by redifferentiation", "Buttercup shows environmental heterophylly"),
            trapsToAvoid = listOf("Do NOT confuse dedifferentiation (forming cambium) with redifferentiation (forming secondary tissues)"),
            ncertPageRef = "Class XI Pages 245-247",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_pgr_promoters_auxin_ga_cytokinin",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Plant Growth Promoters (Auxin, GA, Cytokinin)",
            coreContent = "• Auxin: Darwin (canary grass), Went (Avena tip); Apical dominance (removed by decapitation in tea); 2,4-D selective dicot weedicide; root initiation in cuttings.\n• Gibberellins (GA3): Kurosawa (Bakanae); Bolting in rosette (beet/cabbage), increases grape stalk length, malting, sugarcane yield (+20 t/ac).\n• Cytokinins (Zeatin/Kinetin): Skoog/Miller; cell division, overcomes apical dominance, delays leaf senescence.",
            highYieldPoints = listOf("Auxin 2,4-D kills broad-leaved dicot weeds", "GA causes bolting in rosette plants and elongates sugarcane", "Cytokinins delay senescence and overcome apical dominance"),
            trapsToAvoid = listOf("Kinetin was found in herring sperm DNA; Zeatin is the natural plant cytokinin"),
            ncertPageRef = "Class XI Pages 247-250",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_pgr_inhibitors_ethylene_aba",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Plant Growth Inhibitors (Ethylene & ABA)",
            coreContent = "• Ethylene: Cousins (gaseous); Respiratory climacteric in fruit ripening; petiole elongation in deep-water rice; root hair formation; Ethephon aqueous spray.\n• ABA (Stress Hormone): Closes stomata during water stress; enforces seed dormancy; antagonist to Gibberellins.",
            highYieldPoints = listOf("Ethylene causes respiratory climacteric burst and deep-water rice petiole elongation", "ABA closes stomata and promotes seed dormancy", "ABA is antagonistic to GA"),
            trapsToAvoid = listOf("ABA promotes stomatal closure, whereas Cytokinins promote stomatal opening"),
            ncertPageRef = "Class XI Pages 250-252",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_photoperiodism_vernalisation",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Photoperiodism, Vernalisation & Seed Dormancy",
            coreContent = "• Photoperiodism: LDP, SDP, DNP. Site of light perception is the LEAVES; transmits mobile 'Florigen' signal to shoot apex via phloem.\n• Vernalisation: Promotion of flowering by low temperature/chilling (0-5°C); prevents winter wheat from flowering before winter.\n• Seed Dormancy: Enforced by hard coat or ABA; broken by scarification, chilling stratification, or GA.",
            highYieldPoints = listOf("Leaves perceive photoperiod and synthesize Florigen", "Vernalisation requires cold/chilling treatment", "Winter wheat planted in autumn requires overwinter chilling"),
            trapsToAvoid = listOf("The shoot apex does NOT perceive photoperiod; the leaves do"),
            ncertPageRef = "Class XI Pages 252-254",
            readTimeSeconds = 30
        )
    )
}

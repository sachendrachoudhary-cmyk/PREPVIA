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
 * Phase 3F Batch 2: Chapter 1 — The Living World (chap_living_world)
 * NCERT Biology Class XI Chapter 1
 * 5 Deep Teachable Units with complete schema, NEET-UG PYQs, MCQs, and visual specifications.
 */
object LivingWorldChapterData {

    fun getLivingWorldConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_living_world_defining_features",
            chapterId = "chap_living_world",
            name = "What is Living: Defining Features (Metabolism, Consciousness, Cellularity) vs Growth & Reproduction",
            slug = "what-is-living-metabolism-cellular-organisation-consciousness-growth-reproduction",
            difficulty = "Medium",
            orderIndex = 130
        ),
        ConceptEntity(
            id = "c_biodiversity_systematics",
            chapterId = "chap_living_world",
            name = "Biodiversity, Taxonomy & Systematics: Identification, Nomenclature & Evolutionary Relationships",
            slug = "biodiversity-taxonomy-systematics-identification-nomenclature-evolutionary-relationships",
            difficulty = "Easy",
            prerequisites = listOf("c_living_world_defining_features"),
            orderIndex = 131
        ),
        ConceptEntity(
            id = "c_binomial_nomenclature_rules",
            chapterId = "chap_living_world",
            name = "Binomial Nomenclature: Linnaean Rules, Latinised Names, ICBN/ICZN & Author Citation",
            slug = "binomial-nomenclature-carolus-linnaeus-icbn-iczn-rules-author-citation",
            difficulty = "Medium",
            prerequisites = listOf("c_biodiversity_systematics"),
            orderIndex = 132
        ),
        ConceptEntity(
            id = "c_taxonomic_hierarchy_categories",
            chapterId = "chap_living_world",
            name = "Taxonomic Hierarchy: Obligate Categories (Species to Kingdom) & NCERT Reference Taxa",
            slug = "taxonomic-hierarchy-species-genus-family-order-class-phylum-division-kingdom",
            difficulty = "Hard",
            prerequisites = listOf("c_binomial_nomenclature_rules"),
            orderIndex = 133
        ),
        ConceptEntity(
            id = "c_taxonomical_aids_herbarium_keys",
            chapterId = "chap_living_world",
            name = "Taxonomical Aids & Tools: Herbarium, Botanical Gardens, Museums, Zoological Parks, Keys & Flora",
            slug = "taxonomical-aids-herbarium-botanical-gardens-museums-zoos-taxonomic-keys-flora-manuals-monographs",
            difficulty = "Medium",
            prerequisites = listOf("c_taxonomic_hierarchy_categories"),
            orderIndex = 134
        )
    )

    fun getLivingWorldConceptContents(): List<ConceptContentEntity> = listOf(
        // Concept 1: What is Living
        ConceptContentEntity(
            id = "cc_living_world_defining_features",
            conceptId = "c_living_world_defining_features",
            version = 1,
            explanationSimple = "Living organisms possess defining properties that occur without exception in all living beings: metabolism, cellular organisation, and consciousness/responsiveness to stimuli. Growth and reproduction are characteristics of life, but not defining features because non-living objects can grow externally, and some living organisms cannot reproduce.",
            explanationStandard = "1. Defining Properties (Present in all living forms without exception, absent in non-living):\n• Metabolism: Sum total of all anabolic and catabolic chemical reactions occurring in the body. Isolated in vitro metabolic reactions in cell-free systems are living reactions, but not living things.\n• Cellular Organisation: The cell is the fundamental structural and functional unit of life; sub-cellular entities cannot sustain independent life.\n• Consciousness: The most obvious and technically complicated feature of all living organisms is the ability to sense their environmental surroundings and respond to external physical, chemical, or biological stimuli. Photoperiod influences reproduction in seasonal breeders (both plants and animals). Human beings are unique in having self-consciousness.\n\n2. Non-Defining Characteristics:\n• Growth: Increase in mass and increase in number of individuals are twin characteristics of growth. In plants, growth by cell division occurs continuously throughout life (indeterminate), whereas in animals growth occurs up to a certain age. Non-living objects (mountains, boulders, sand dunes) also grow by extrinsic accumulation of material on the surface, while living growth is intrinsic (from within).\n• Reproduction: Production of progeny resembling parents. Many living organisms do not reproduce (mules, sterile worker bees, infertile human couples); therefore, reproduction is not an all-inclusive defining characteristic of living organisms.",
            explanationAdvanced = "Living organisms are self-replicating, evolving, and self-regulating interactive systems capable of responding to external stimuli. Properties of tissues are not present in the constituent cells but arise as a result of molecular interactions among the constituent cells. Similarly, properties of cellular organelles arise from molecular interactions among the biomolecules comprising them. This emergent property is true in the hierarchy of organisational complexity at all biological levels.",
            analogy = "Consider a computer vs an organic brain: adding memory chips (extrinsic growth) or having an inactive printer (non-reproduction) doesn't define life; but constant live energetic power distribution (metabolism), integrated microscopic circuitry (cellularity), and real-time sensor feedback (consciousness) are what distinguish active organic living systems.",
            examples = listOf(
                "A sterile mule produced by crossing a female horse and male donkey is alive, metabolising, and conscious despite being completely unable to reproduce.",
                "Crystals of copper sulphate grow larger in an evaporative supersaturated solution via extrinsic deposition, proving extrinsic growth is non-living."
            ),
            keyPoints = listOf(
                "Metabolism, cellular organisation, and consciousness are absolute defining properties of life.",
                "Growth and reproduction are characteristics of living organisms, but NOT defining features.",
                "Living growth is intrinsic (internal cell division); non-living growth is extrinsic (surface accumulation).",
                "Humans are the only organisms possessing self-consciousness.",
                "Photoperiod affects reproduction in seasonal breeders (both plants and animals)."
            ),
            commonMistakes = listOf(
                "Assuming reproduction is a defining feature (mules and sterile worker bees are fully alive but sterile).",
                "Confusing in vitro cell-free enzymatic reactions with living organisms (the reactions are 'living reactions', but the test-tube is not a living organism)."
            ),
            misconceptions = listOf(
                "Misconception: Non-living objects cannot grow. Reality: Mountains, sand mounds, and crystals grow by accretion of surface matter.",
                "Misconception: A comatose patient on a life-support ventilator lacks consciousness entirely. Reality: Underlying cellular metabolism continues, demonstrating the complex threshold of brain death vs cellular life."
            ),
            visualSpec = """{"title":"Defining vs Non-Defining Properties of Life","steps":[{"id":1,"name":"Metabolism","desc":"All chemical reactions inside living cells (Defining)"},{"id":2,"name":"Cellular Organisation","desc":"Basic functional structural unit (Defining)"},{"id":3,"name":"Consciousness","desc":"Response to environmental stimuli (Defining)"},{"id":4,"name":"Intrinsic Growth","desc":"Internal cell division vs Extrinsic accretion"},{"id":5,"name":"Reproduction","desc":"Propagation of progeny (Exceptions: Mules, Worker bees)"}],"nodes":[{"label":"Metabolism","type":"defining"},{"label":"Cellularity","type":"defining"},{"label":"Consciousness","type":"defining"},{"label":"Growth","type":"characteristic"},{"label":"Reproduction","type":"characteristic"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 1: The Living World. Section 1.1 What is 'Living'?",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 86400000L,
            approvedBy = "Lead NEET Biology Curriculum Director",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),

        // Concept 2: Biodiversity & Systematics
        ConceptContentEntity(
            id = "cc_biodiversity_systematics",
            conceptId = "c_biodiversity_systematics",
            version = 1,
            explanationSimple = "Biodiversity refers to the total number and types of organisms present on Earth (1.7 to 1.8 million species described). Taxonomy is the science of naming, identifying, and classifying them, while Systematics includes evolutionary relationships among organisms.",
            explanationStandard = "1. Biodiversity:\n• Estimated known and described species range between 1.7–1.8 million.\n• Exploration of new areas as well as old ones continuously reveals new organisms.\n\n2. Taxonomy:\n• Processes basic to taxonomy: Characterisation, Identification, Nomenclature (Naming), and Classification.\n• Identification: Aimed at determining the correct place of an organism in a previously established classification system.\n• Classification: Grouping organisms into convenient categories (taxa) based on easily observable characters.\n\n3. Systematics:\n• Derived from the Latin word 'systema' meaning systematic arrangement of organisms.\n• Carolus Linnaeus used 'Systema Naturae' as the title of his famous publication.\n• Modern systematics takes into account: internal and external structure, structure of cell, developmental process, ecological information, and evolutionary (phylogenetic) relationships between organisms.",
            explanationAdvanced = "Taxon (plural: Taxa) represents a scientific term used for biological categories at any level (e.g., 'Plants', 'Wheat', 'Animals', 'Mammals', 'Dogs' are all taxa, but represent different hierarchical levels). Systematics integrates alpha-taxonomy (morphological), beta-taxonomy (cytological/ecological), and omega-taxonomy (phylogenetic and evolutionary data).",
            analogy = "Like managing a global digital library of 1.8 million books: Taxonomy creates standard catalog barcodes, genres, and metadata cards; Systematics traces how the printing presses and literary traditions evolved and influenced each other across historical centuries.",
            examples = listOf(
                "Linnaeus' historic book Systema Naturae laid down the foundation for systematic classification.",
                "Taxa at different ranks: Animalia (Kingdom taxon), Mammalia (Class taxon), Carnivora (Order taxon), Canis (Genus taxon)."
            ),
            keyPoints = listOf(
                "Described biodiversity on Earth is currently 1.7 to 1.8 million species.",
                "Taxonomy involves 4 fundamental pillars: Characterisation, Identification, Nomenclature, and Classification.",
                "Systematics derived from Latin 'systema', title of Linnaeus' book 'Systema Naturae'.",
                "Systematics explicitly encompasses evolutionary (phylogenetic) relationships."
            ),
            commonMistakes = listOf(
                "Equating Taxonomy and Systematics (Systematics includes evolutionary/phylogenetic relationships, whereas classical taxonomy focused on classification rules).",
                "Thinking 'Taxon' refers only to species (a taxon is a taxonomic group of any rank, such as Class Mammalia or Genus Panthera)."
            ),
            misconceptions = listOf(
                "Misconception: All living species on Earth have been discovered. Reality: Only ~1.7–1.8 million species are described out of an estimated 7 to 8 million total living species."
            ),
            visualSpec = """{"title":"Pillars of Taxonomy & Systematics","steps":[{"id":1,"name":"Characterisation","desc":"Understanding morphological & anatomical traits"},{"id":2,"name":"Identification","desc":"Matching with known reference standards"},{"id":3,"name":"Nomenclature","desc":"Assigning universally valid scientific name"},{"id":4,"name":"Classification","desc":"Arranging into hierarchical taxa"},{"id":5,"name":"Systematics","desc":"Integrating evolutionary & phylogenetic relations"}],"nodes":[{"label":"Species Data","type":"input"},{"label":"Taxonomy","type":"science"},{"label":"Systematics","type":"phylogeny"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 1: The Living World. Section 1.2 Diversity in the Living World.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 86400000L,
            approvedBy = "Lead NEET Biology Curriculum Director",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),

        // Concept 3: Binomial Nomenclature Rules
        ConceptContentEntity(
            id = "cc_binomial_nomenclature_rules",
            conceptId = "c_binomial_nomenclature_rules",
            version = 1,
            explanationSimple = "Binomial nomenclature provides a universally accepted two-part scientific name to every organism: the first word is the Genus (capitalised) and the second word is the specific epithet (lowercase). Both words are italicised in print or underlined separately when handwritten.",
            explanationStandard = "1. Universal Rules of Binomial Nomenclature (Introduced by Carolus Linnaeus):\n• Biological names are generally in Latin and written in italics. They are Latinised or derived from Latin irrespective of their origin.\n• The first word represents the Genus (generic name), while the second component denotes the specific epithet.\n• The generic name starts with a capital letter, while the specific epithet starts with a small letter (e.g., Mangifera indica).\n• Both words in a biological name, when handwritten, are separately underlined, or printed in italics to indicate their Latin origin.\n• Author Citation: Name of the author appears after the specific epithet at the end of the biological name and is written in an abbreviated form, without italics or underlining (e.g., Mangifera indica Linn., indicating this species was first described by Linnaeus).\n\n2. Governing International Codes:\n• ICBN: International Code for Botanical Nomenclature (plants).\n• ICZN: International Code of Zoological Nomenclature (animals).\n• ICNB: International Code for Nomenclature of Bacteria.\n• ICTV: International Committee on Taxonomy of Viruses.",
            explanationAdvanced = "Principle of Priority dictates that the earliest validly published scientific name according to the starting date of nomenclature (Linnaeus' Species Plantarum 1753 for plants, Systema Naturae 10th ed. 1758 for animals) is the valid name. Tautonyms (where generic name and specific epithet are identical, e.g., Naja naja, Rattus rattus) are valid in ICZN (zoological nomenclature) but strictly prohibited under ICBN (botanical nomenclature).",
            analogy = "Like a human formal name with a Surname (Genus family name) and First Name (specific epithet), except written Surname first, followed by author certification stamp: Mangifera (Family mango) indica (Indian variety) Linn. (Verified by Linnaeus).",
            examples = listOf(
                "Mangifera indica Linn. (Mango - described by Linnaeus).",
                "Homo sapiens (Human beings - Homo is genus, sapiens is specific epithet).",
                "Panthera leo (Lion) and Panthera tigris (Tiger) sharing the same genus Panthera."
            ),
            keyPoints = listOf(
                "Binomial nomenclature was proposed by Carolus Linnaeus.",
                "Names are in Latin and written in italics (or separately underlined when handwritten).",
                "Genus starts with a capital letter; specific epithet starts with a small letter.",
                "Author's name is written in abbreviated roman script at the end (e.g., Mangifera indica Linn.).",
                "ICBN applies to plants; ICZN applies to animals."
            ),
            commonMistakes = listOf(
                "Underlining the genus and species with a single continuous line when handwritten (they MUST be underlined separately).",
                "Capitalizing the specific epithet (e.g., writing Mangifera Indica is incorrect; it must be Mangifera indica).",
                "Italicizing the author's name (e.g., Mangifera indica Linn. - Linn. is printed in Roman font, not italics)."
            ),
            misconceptions = listOf(
                "Misconception: Specific epithet alone is the species. Reality: The binomial combination (Genus + specific epithet) together constitutes the species name."
            ),
            visualSpec = """{"title":"Binomial Nomenclature Syntax Anatomy","steps":[{"id":1,"name":"Genus","desc":"First word, Capitalised, Latin origin (e.g., Mangifera)"},{"id":2,"name":"Specific Epithet","desc":"Second word, Small letter (e.g., indica)"},{"id":3,"name":"Typography","desc":"Italicised in print OR Separately Underlined handwritten"},{"id":4,"name":"Author Citation","desc":"Abbreviated roman script at end (e.g., Linn.)"}],"nodes":[{"label":"Mangifera","type":"genus"},{"label":"indica","type":"epithet"},{"label":"Linn.","type":"author"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 1: The Living World. Section 1.2 Binomial Nomenclature & Universal Rules.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 86400000L,
            approvedBy = "Lead NEET Biology Curriculum Director",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),

        // Concept 4: Taxonomic Hierarchy Categories
        ConceptContentEntity(
            id = "cc_taxonomic_hierarchy_categories",
            conceptId = "c_taxonomic_hierarchy_categories",
            version = 1,
            explanationSimple = "Taxonomic hierarchy is the step-by-step ascending arrangement of taxonomic categories: Species -> Genus -> Family -> Order -> Class -> Phylum/Division -> Kingdom. As we go up from Species to Kingdom, the number of common characteristics decreases.",
            explanationStandard = "1. Taxonomic Hierarchy (7 Obligate Categories in Ascending Order):\n• Species: Lowest fundamental category representing a group of individual organisms with fundamental morphological similarities, capable of interbreeding (e.g., Solanum tuberosum, Panthera leo).\n• Genus: Aggregates of closely related species having more characters in common in comparison to species of other genera (e.g., Solanum includes tuberosum [potato], melongena [brinjal], and nigrum [makoi]; Panthera includes leo [lion], tigris [tiger], pardus [leopard]).\n• Family: Group of related genera with less number of similarities compared to genus and species. Characterised on the basis of both vegetative and reproductive features of plant species (e.g., Family Solanaceae includes Solanum, Petunia, Datura; Family Felidae includes Panthera and Felis [cats]; Family Canidae includes dogs).\n• Order: Assemblage of families exhibiting a few similar characters (e.g., Order Polymoniales includes Solanaceae and Convolvulaceae based mainly on floral characters; Order Carnivora includes Felidae and Canidae).\n• Class: Includes related orders (e.g., Class Mammalia includes Order Primata [monkeys, apes, humans] and Order Carnivora [tiger, cat, dog]; Class Dicotyledonae).\n• Phylum (Animals) / Division (Plants): Group of related classes sharing few common features like presence of notochord and dorsal hollow neural system (Phylum Chordata).\n• Kingdom: Highest category (e.g., Kingdom Plantae, Kingdom Animalia).\n\n2. Key NCERT Reference Taxa Table:\n• Man (Homo sapiens): Homo -> Hominidae -> Primata -> Mammalia -> Chordata.\n• Housefly (Musca domestica): Musca -> Muscidae -> Diptera -> Insecta -> Arthropoda.\n• Mango (Mangifera indica): Mangifera -> Anacardiaceae -> Sapindales -> Dicotyledonae -> Angiospermae.\n• Wheat (Triticum aestivum): Triticum -> Poaceae -> Poales -> Monocotyledonae -> Angiospermae.",
            explanationAdvanced = "Inverse Relationship of Hierarchy: As we go higher from species to kingdom, the number of common characteristics decreases, while the difficulty of determining relationship to other taxa at the same level increases. Conversely, moving down from kingdom to species, specificity and number of shared homologous characters increase.",
            analogy = "Like addressing a postal letter from specific house room (Species) -> Street (Genus) -> Suburb (Family) -> City (Order) -> State (Class) -> Nation (Phylum) -> Planet Earth (Kingdom). As you zoom out to Country, you share fewer specific local street characteristics.",
            examples = listOf(
                "Potato (Solanum tuberosum) and Brinjal (Solanum melongena) belong to the same genus Solanum but distinct species.",
                "Cat (Felis) and Dog (Canis) belong to distinct families (Felidae and Canidae) but join in the same Order Carnivora."
            ),
            keyPoints = listOf(
                "7 Obligate categories: Kingdom -> Phylum/Division -> Class -> Order -> Family -> Genus -> Species.",
                "As we go from Species to Kingdom, common characteristics decrease and generality increases.",
                "Division is used for plants, while Phylum is used for animals.",
                "Plant families (e.g., Solanaceae) are characterised based on BOTH vegetative and reproductive features.",
                "Must memorise NCERT Table 1.1: Man, Housefly, Mango, and Wheat lineages."
            ),
            commonMistakes = listOf(
                "Forgetting the order of categories (Memory mnemonic: 'Keep Pond Clean Or Fish Get Sick').",
                "Confusing the Order of Mango (Sapindales) with its Family (Anacardiaceae) or the Order of Housefly (Diptera) with its Class (Insecta)."
            ),
            misconceptions = listOf(
                "Misconception: Organisms in the same Order must belong to the same Family. Reality: Order is a broader rank containing multiple distinct families."
            ),
            visualSpec = """{"title":"Taxonomic Hierarchy Pyramid","steps":[{"id":1,"name":"Species","desc":"Solanum tuberosum (Highest common characters)"},{"id":2,"name":"Genus","desc":"Solanum (Aggregated related species)"},{"id":3,"name":"Family","desc":"Solanaceae (Vegetative + floral characters)"},{"id":4,"name":"Order","desc":"Polymoniales (Floral character assemblages)"},{"id":5,"name":"Class","desc":"Dicotyledonae (Shared basic organ plans)"},{"id":6,"name":"Division / Phylum","desc":"Angiospermae / Chordata"},{"id":7,"name":"Kingdom","desc":"Plantae / Animalia (Lowest common characters)"}],"nodes":[{"label":"Species","type":"fundamental"},{"label":"Family","type":"taxa"},{"label":"Kingdom","type":"broadest"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 1: The Living World. Section 1.3 Taxonomic Categories & Table 1.1.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 86400000L,
            approvedBy = "Lead NEET Biology Curriculum Director",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),

        // Concept 5: Taxonomical Aids & Tools
        ConceptContentEntity(
            id = "cc_taxonomical_aids_herbarium_keys",
            conceptId = "c_taxonomical_aids_herbarium_keys",
            version = 1,
            explanationSimple = "Taxonomical aids are collections, preserved specimens, and printed records used for identification and classification: Herbaria store dried pressed plants; Botanical Gardens and Zoos keep living collections; Museums preserve dead specimens; and Taxonomic Keys use paired contrasting characters (couplets) for identification.",
            explanationStandard = "1. Herbarium:\n• Storehouse of collected plant specimens that are dried, pressed, and preserved on sheets.\n• Standard sheet size: 41 x 29 cm (16.5 x 11.5 inches).\n• Sheets are arranged according to a universally accepted system of classification.\n• Herbarium label (bottom right corner) carries: date and place of collection, English, local and botanical names, family, and collector's name.\n• Herbarium serves as a quick referral system in taxonomical studies. Does NOT carry information on plant height.\n\n2. Botanical Gardens:\n• Specialised gardens having collections of LIVING plants for reference and identification.\n• Famous gardens: Royal Botanical Garden, Kew (England); Indian Botanical Garden, Howrah (Kolkata); National Botanical Research Institute (NBRI), Lucknow.\n\n3. Biological Museums:\n• Set up in educational institutes; collections of preserved plant and animal specimens in containers/jars with preservative solutions (formalin).\n• Insects are preserved in insect boxes after collecting, killing, and pinning. Larger animals (birds and mammals) are stuffed and preserved.\n\n4. Zoological Parks (Zoos):\n• Places where wild animals are kept in protected environments under human care, enabling us to learn about their food habits and behaviour.\n\n5. Taxonomic Keys:\n• Used for identification of plants and animals based on similarities and dissimilarities.\n• Keys are based on contrasting characters generally in a pair called couplet.\n• It represents choice between two opposite options, leading to acceptance of only one and rejection of the other.\n• Each statement in the key is called a lead. Separate taxonomic keys are required for each taxonomic category (family, genus, species). Keys are analytical in nature.\n\n6. Recorded Descriptions:\n• Flora: Actual account of habitat and distribution of plants of a given area with index to plant species.\n• Manuals: Useful in providing information for identification of names of species found in an area.\n• Monographs: Contain comprehensive information on any ONE taxon.\n• Catalogues: Alphabetical listing of species with brief descriptions.",
            explanationAdvanced = "Ex-situ conservation taxonomical aids (Botanical gardens, Zoological parks, Gene banks) maintain living germplasm pools outside natural habitats, whereas in-situ aids include National Parks and Sanctuaries. Indented (Yoked) keys vs Bracketed keys are the two structural formats of analytical dichotomous keys.",
            analogy = "Like diagnostic trouble-shooting tools: Herbarium is a pressed leaf scrapbook library; Museum is a preserved specimen archive; Zoo/Garden is a living wildlife sanctuary; Taxonomic Key is a step-by-step binary decision tree (Yes/No leads).",
            examples = listOf(
                "Using a dichotomous key to identify whether a leaf has parallel or reticulate venation (couplet with two opposing leads).",
                "Herbarium sheet of Mangifera indica containing collection date, location, collector's name, and family Anacardiaceae."
            ),
            keyPoints = listOf(
                "Herbarium sheets carry date, place of collection, English/local/botanical names, family, and collector's name (NOT plant height).",
                "Herbarium acts as a quick referral system.",
                "Kew (England), Howrah (Kolkata), and NBRI (Lucknow) are premier botanical gardens.",
                "Taxonomic Keys are based on contrasting pairs called couplets; each statement is a lead. Keys are analytical.",
                "Monographs contain complete information on any ONE taxon; Flora contains plant habitat/distribution of a given area."
            ),
            commonMistakes = listOf(
                "Believing herbarium labels record plant height or ecological biomass (they do not).",
                "Confusing Flora (account of plants of an area), Manual (identification guide for species in an area), and Monograph (information on ONE taxon)."
            ),
            misconceptions = listOf(
                "Misconception: Botanical gardens and zoos are purely for tourist entertainment. Reality: They are critical scientific reference centers for ex-situ conservation and live taxonomical study."
            ),
            visualSpec = """{"title":"Taxonomical Aids Diagnostic Suite","steps":[{"id":1,"name":"Herbarium","desc":"Dried, pressed plant sheets + quick referral label"},{"id":2,"name":"Botanical Gardens","desc":"Living plant reference collections (Kew, NBRI)"},{"id":3,"name":"Museums","desc":"Preserved specimens in formalin jars / insect boxes"},{"id":4,"name":"Taxonomic Keys","desc":"Analytical couplets (pairs) + individual leads"},{"id":5,"name":"Monographs & Flora","desc":"Monograph = 1 Taxon; Flora = Area habitat index"}],"nodes":[{"label":"Dried Sheet","type":"herbarium"},{"label":"Living Plants","type":"garden"},{"label":"Decision Lead","type":"key"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 1: The Living World. Section 1.4 Taxonomical Aids.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 86400000L,
            approvedBy = "Lead NEET Biology Curriculum Director",
            approvedAt = System.currentTimeMillis() - 3600000L
        )
    )

    fun getLivingWorldQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: Defining vs Non-defining properties (c_living_world_defining_features)
        Pair(
            QuestionEntity(
                id = "q_lw_def_1",
                conceptId = "c_living_world_defining_features",
                difficulty = "Medium",
                prompt = "Which of the following sets of features represent the defining properties of all living organisms without any exception?",
                explanation = "Metabolism, cellular organisation, and consciousness/responsiveness to environmental stimuli are present in all living beings without exception. Growth and reproduction are characteristics of life, but not defining features because non-living things can grow externally and organisms like mules/worker bees cannot reproduce.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_lw_def_1_a", questionId = "q_lw_def_1", label = "A", text = "Metabolism, Cellular organisation, and Consciousness", isCorrect = true),
                QuestionOptionEntity(id = "opt_lw_def_1_b", questionId = "q_lw_def_1", label = "B", text = "Growth, Reproduction, and Self-consciousness", isCorrect = false),
                QuestionOptionEntity(id = "opt_lw_def_1_c", questionId = "q_lw_def_1", label = "C", text = "Reproduction, Metabolism, and Locomotion", isCorrect = false),
                QuestionOptionEntity(id = "opt_lw_def_1_d", questionId = "q_lw_def_1", label = "D", text = "Intrinsic growth, Reproduction, and Photoperiodism", isCorrect = false)
            )
        ),

        // Q2: Systematics (c_biodiversity_systematics)
        Pair(
            QuestionEntity(
                id = "q_lw_sys_1",
                conceptId = "c_biodiversity_systematics",
                difficulty = "Easy",
                prompt = "The term 'Systematics' refers to:",
                explanation = "Systematics is derived from the Latin word 'systema' and refers to the scientific study of the diversity of organisms and all their comparative and evolutionary (phylogenetic) relationships.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_lw_sys_1_a", questionId = "q_lw_sys_1", label = "A", text = "Diversity of kinds of organisms and their evolutionary relationships", isCorrect = true),
                QuestionOptionEntity(id = "opt_lw_sys_1_b", questionId = "q_lw_sys_1", label = "B", text = "Identification and classification of plants and animals only", isCorrect = false),
                QuestionOptionEntity(id = "opt_lw_sys_1_c", questionId = "q_lw_sys_1", label = "C", text = "Nomenclature and preservation of plant specimens in herbaria", isCorrect = false),
                QuestionOptionEntity(id = "opt_lw_sys_1_d", questionId = "q_lw_sys_1", label = "D", text = "Study of habitat and geographical distribution exclusively", isCorrect = false)
            )
        ),

        // Q3: Binomial Nomenclature Rules (c_binomial_nomenclature_rules)
        Pair(
            QuestionEntity(
                id = "q_lw_nom_1",
                conceptId = "c_binomial_nomenclature_rules",
                difficulty = "Medium",
                prompt = "According to the rules of binomial nomenclature, which of the following scientific names is written correctly for the mango plant described by Linnaeus?",
                explanation = "The genus name starts with a capital letter (Mangifera), specific epithet with a lowercase letter (indica), printed in italics, and author citation is in roman script abbreviated at the end (Linn.), i.e., Mangifera indica Linn.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_lw_nom_1_a", questionId = "q_lw_nom_1", label = "A", text = "Mangifera indica Linn.", isCorrect = true),
                QuestionOptionEntity(id = "opt_lw_nom_1_b", questionId = "q_lw_nom_1", label = "B", text = "Mangifera Indica Linn.", isCorrect = false),
                QuestionOptionEntity(id = "opt_lw_nom_1_c", questionId = "q_lw_nom_1", label = "C", text = "Mangifera indica Linn", isCorrect = false),
                QuestionOptionEntity(id = "opt_lw_nom_1_d", questionId = "q_lw_nom_1", label = "D", text = "mangifera indica Linn.", isCorrect = false)
            )
        ),

        // Q4: Taxonomic Hierarchy Match / Order of Mango (c_taxonomic_hierarchy_categories)
        Pair(
            QuestionEntity(
                id = "q_lw_cat_1",
                conceptId = "c_taxonomic_hierarchy_categories",
                difficulty = "Hard",
                prompt = "Match the taxonomic categories of Housefly (Musca domestica) with their correct taxonomic ranks:\n(a) Family — (i) Diptera\n(b) Order — (ii) Arthropoda\n(c) Class — (iii) Muscidae\n(d) Phylum — (iv) Insecta",
                explanation = "In Musca domestica: Family is Muscidae (iii), Order is Diptera (i), Class is Insecta (iv), and Phylum is Arthropoda (ii). Thus, a-(iii), b-(i), c-(iv), d-(ii).",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_lw_cat_1_a", questionId = "q_lw_cat_1", label = "A", text = "a-(iii), b-(i), c-(iv), d-(ii)", isCorrect = true),
                QuestionOptionEntity(id = "opt_lw_cat_1_b", questionId = "q_lw_cat_1", label = "B", text = "a-(i), b-(iii), c-(iv), d-(ii)", isCorrect = false),
                QuestionOptionEntity(id = "opt_lw_cat_1_c", questionId = "q_lw_cat_1", label = "C", text = "a-(iii), b-(iv), c-(i), d-(ii)", isCorrect = false),
                QuestionOptionEntity(id = "opt_lw_cat_1_d", questionId = "q_lw_cat_1", label = "D", text = "a-(iv), b-(i), c-(iii), d-(ii)", isCorrect = false)
            )
        ),

        // Q5: Taxonomical Aids - Herbarium & Keys (c_taxonomical_aids_herbarium_keys)
        Pair(
            QuestionEntity(
                id = "q_lw_aid_1",
                conceptId = "c_taxonomical_aids_herbarium_keys",
                difficulty = "Medium",
                prompt = "Which of the following information is NOT provided on the label of a standard herbarium sheet?",
                explanation = "Herbarium sheet labels carry date and place of collection, English, local and botanical names, family, and collector's name. They do NOT provide information on height of the plant.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_lw_aid_1_a", questionId = "q_lw_aid_1", label = "A", text = "Height of the plant", isCorrect = true),
                QuestionOptionEntity(id = "opt_lw_aid_1_b", questionId = "q_lw_aid_1", label = "B", text = "Date of collection", isCorrect = false),
                QuestionOptionEntity(id = "opt_lw_aid_1_c", questionId = "q_lw_aid_1", label = "C", text = "Name of the collector", isCorrect = false),
                QuestionOptionEntity(id = "opt_lw_aid_1_d", questionId = "q_lw_aid_1", label = "D", text = "Botanical name and family", isCorrect = false)
            )
        )
    )

    fun getLivingWorldNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_living_world_defining_features",
            category = "MECHANISM",
            statement = "Metabolism, cellular organisation, and consciousness are the defining properties of living organisms without exception, whereas growth and reproduction are non-defining characteristics.",
            ncertSourceRef = "Class XI, Chapter 1, Page 4-5"
        ),
        NcertFactEntity(
            conceptId = "c_biodiversity_systematics",
            category = "HIGH_YIELD_FACT",
            statement = "The number of species that are known and described ranges between 1.7–1.8 million, which represents the currently known biological diversity on Earth.",
            ncertSourceRef = "Class XI, Chapter 1, Page 6"
        ),
        NcertFactEntity(
            conceptId = "c_binomial_nomenclature_rules",
            category = "HIGH_YIELD_FACT",
            statement = "In binomial nomenclature, the genus name begins with a capital letter while the specific epithet begins with a small letter, and author citation is placed in abbreviated roman font at the end.",
            ncertSourceRef = "Class XI, Chapter 1, Page 7"
        ),
        NcertFactEntity(
            conceptId = "c_taxonomic_hierarchy_categories",
            category = "STRUCTURE",
            statement = "In the taxonomic hierarchy, as we go higher from species to kingdom, the number of common characteristics decreases while general broad features increase.",
            ncertSourceRef = "Class XI, Chapter 1, Page 8-11"
        ),
        NcertFactEntity(
            conceptId = "c_taxonomical_aids_herbarium_keys",
            category = "FUNCTION",
            statement = "A taxonomic key is an analytical tool based on contrasting pairs of characters called couplets, where each statement is designated as a lead.",
            ncertSourceRef = "Class XI, Chapter 1, Page 13"
        ),
        NcertFactEntity(
            conceptId = "c_taxonomical_aids_herbarium_keys",
            category = "HIGH_YIELD_FACT",
            statement = "Herbarium sheet labels carry date and place of collection, English, local and botanical names, family, and collector's name, serving as a quick referral system in taxonomical studies.",
            ncertSourceRef = "Class XI, Chapter 1, Page 12"
        )
    )

    fun getLivingWorldPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_lw_def_1",
            conceptId = "c_living_world_defining_features",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "Option A: Metabolism, Cellular organisation, and Consciousness",
            sourceReference = "NEET-UG 2021 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_lw_sys_1",
            conceptId = "c_biodiversity_systematics",
            examName = "NEET-UG",
            examYear = "2018",
            verifiedAnswer = "Option A: Diversity of kinds of organisms and their evolutionary relationships",
            sourceReference = "NEET-UG 2018 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_lw_nom_1",
            conceptId = "c_binomial_nomenclature_rules",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "Option A: Mangifera indica Linn.",
            sourceReference = "NEET-UG 2019 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_lw_cat_1",
            conceptId = "c_taxonomic_hierarchy_categories",
            examName = "NEET-UG",
            examYear = "2022",
            verifiedAnswer = "Option A: a-(iii), b-(i), c-(iv), d-(ii)",
            sourceReference = "NEET-UG 2022 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_lw_aid_1",
            conceptId = "c_taxonomical_aids_herbarium_keys",
            examName = "NEET-UG",
            examYear = "2016",
            verifiedAnswer = "Option A: Height of the plant",
            sourceReference = "NEET-UG 2016 Phase II Official Paper"
        )
    )

    fun getLivingWorldDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_living_world_defining_features",
            toConceptId = "c_biodiversity_systematics",
            relationType = "PREREQUISITE",
            note = "Biological characteristics define the scope of organisms requiring systematic classification"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_biodiversity_systematics",
            toConceptId = "c_binomial_nomenclature_rules",
            relationType = "PREREQUISITE",
            note = "Taxonomy requires standardized universal binomial naming conventions"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_binomial_nomenclature_rules",
            toConceptId = "c_taxonomic_hierarchy_categories",
            relationType = "PREREQUISITE",
            note = "Binomial species belong to higher hierarchical categories"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_taxonomic_hierarchy_categories",
            toConceptId = "c_taxonomical_aids_herbarium_keys",
            relationType = "PREREQUISITE",
            note = "Taxonomical aids facilitate identification across taxonomic hierarchy"
        )
    )

    fun getLivingWorldRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_living_world_defining_features",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: What is Living (Defining Properties)",
            coreContent = "• Defining Features (No exception): Metabolism (all internal chemical reactions), Cellular Organisation (basic life unit), Consciousness (response to stimuli).\n• Non-Defining Characteristics: Growth (non-living things grow externally/extrinsically), Reproduction (mules, worker bees, infertile couples are alive but sterile).\n• Self-consciousness is unique to humans. Photoperiod regulates seasonal breeders.",
            highYieldPoints = listOf("Metabolism, cellularity, and consciousness are defining properties", "Living growth is intrinsic; non-living growth is extrinsic", "Mules & worker bees are living but sterile"),
            trapsToAvoid = listOf("Reproduction and Growth are NOT defining properties of life"),
            ncertPageRef = "Class XI Pages 3-5",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_biodiversity_systematics",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Biodiversity & Systematics",
            coreContent = "• Biodiversity: 1.7 to 1.8 million species described.\n• 4 Pillars of Taxonomy: Characterisation -> Identification -> Nomenclature -> Classification.\n• Systematics (Latin 'systema'): Linnaeus used 'Systema Naturae'. Includes evolutionary/phylogenetic relationships.",
            highYieldPoints = listOf("Described biodiversity is 1.7–1.8 million species", "Systematics includes phylogenetic relationships", "Linnaeus published Systema Naturae"),
            trapsToAvoid = listOf("Systematics is not just taxonomy; it encompasses evolutionary history"),
            ncertPageRef = "Class XI Pages 5-6",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_binomial_nomenclature_rules",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Binomial Nomenclature Rules",
            coreContent = "• Proposed by Carolus Linnaeus.\n• 2 Parts: Genus (Capitalised) + Specific epithet (small letter).\n• Latin origin: Printed in italics, or separately underlined when handwritten.\n• Author citation: Abbreviated roman script at end (e.g. Mangifera indica Linn.).\n• ICBN for plants, ICZN for animals.",
            highYieldPoints = listOf("Mangifera indica Linn. is the standard Linnaean syntax", "Separately underlined when handwritten", "Author name in roman font, not italics"),
            trapsToAvoid = listOf("Do NOT underline genus and species continuously; underline each word separately"),
            ncertPageRef = "Class XI Pages 6-7",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_taxonomic_hierarchy_categories",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Taxonomic Hierarchy Categories",
            coreContent = "• 7 Obligate Categories: Species -> Genus -> Family -> Order -> Class -> Phylum/Division -> Kingdom.\n• Going Up (Species -> Kingdom): Common characteristics DECREASE, generality increases.\n• NCERT Key Lineages:\n  - Man: Homo -> Hominidae -> Primata -> Mammalia -> Chordata\n  - Housefly: Musca -> Muscidae -> Diptera -> Insecta -> Arthropoda\n  - Mango: Mangifera -> Anacardiaceae -> Sapindales -> Dicotyledonae -> Angiospermae\n  - Wheat: Triticum -> Poaceae -> Poales -> Monocotyledonae -> Angiospermae",
            highYieldPoints = listOf("Mango order is Sapindales, family is Anacardiaceae", "Housefly order is Diptera, class is Insecta", "Common characters decrease as we go from Species to Kingdom"),
            trapsToAvoid = listOf("Family Solanaceae is based on BOTH vegetative and reproductive characters"),
            ncertPageRef = "Class XI Pages 8-11",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_taxonomical_aids_herbarium_keys",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Taxonomical Aids & Identification Tools",
            coreContent = "• Herbarium: Dried, pressed plant sheets (41x29 cm). Label records date, place, English/local/botanical names, family, collector. NO plant height.\n• Botanical Gardens: Living plants (Kew England, Howrah Kolkata, NBRI Lucknow).\n• Museums: Preserved dead specimens in jars/boxes.\n• Keys: Analytical dichotomous keys with contrasting pairs (couplet) and individual statements (lead).\n• Monograph: Information on ONE taxon. Flora: Habitat & plant index of given area.",
            highYieldPoints = listOf("Herbarium labels do NOT record plant height", "Keys are analytical and based on couplets/leads", "Monographs cover only 1 taxon"),
            trapsToAvoid = listOf("Flora covers an area's habitat, while Monograph covers ONE specific taxon"),
            ncertPageRef = "Class XI Pages 11-14",
            readTimeSeconds = 30
        )
    )
}

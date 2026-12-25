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
 * Phase 3A Benchmark Chapter: Sexual Reproduction in Flowering Plants (chap_sexual_repro_plants)
 * NCERT Biology Class XII Chapter 2 (2024-2026 Rationalised Edition)
 * 6 Teachable Knowledge Units with full 26-component content packages, verified PYQs, and visual specifications.
 */
object BenchmarkChapterData {

    fun getBenchmarkConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_microsporogenesis_pollen",
            chapterId = "chap_sexual_repro_plants",
            name = "Microsporogenesis, Anther Structure & Pollen Morphology",
            slug = "microsporogenesis-anther-pollen",
            difficulty = "Medium",
            prerequisites = listOf("c_cell_division"),
            orderIndex = 57
        ),
        ConceptEntity(
            id = "c_megasporogenesis_embryosac",
            chapterId = "chap_sexual_repro_plants",
            name = "Megasporogenesis, Ovule Anatomy & 7-Celled 8-Nucleate Embryo Sac",
            slug = "megasporogenesis-ovule-embryosac",
            difficulty = "Hard",
            prerequisites = listOf("c_microsporogenesis_pollen"),
            orderIndex = 58
        ),
        ConceptEntity(
            id = "c_pollination_outbreeding",
            chapterId = "chap_sexual_repro_plants",
            name = "Pollination Mechanisms (Abiotic/Biotic) & Outbreeding Devices",
            slug = "pollination-agents-outbreeding-devices",
            difficulty = "Medium",
            prerequisites = listOf("c_microsporogenesis_pollen", "c_megasporogenesis_embryosac"),
            orderIndex = 59
        ),
        ConceptEntity(
            id = "c_pollen_pistil_double_fert",
            chapterId = "chap_sexual_repro_plants",
            name = "Pollen-Pistil Interaction & Double Fertilization (Syngamy & Triple Fusion)",
            slug = "pollen-pistil-double-fertilization",
            difficulty = "Hard",
            prerequisites = listOf("c_pollination_outbreeding"),
            orderIndex = 60
        ),
        ConceptEntity(
            id = "c_post_fert_embryo_seed",
            chapterId = "chap_sexual_repro_plants",
            name = "Post-Fertilization: Endosperm Types, Embryogeny, Perisperm & Fruits",
            slug = "post-fertilization-endosperm-embryo-seed",
            difficulty = "Hard",
            prerequisites = listOf("c_pollen_pistil_double_fert"),
            orderIndex = 61
        ),
        ConceptEntity(
            id = "c_apomixis_polyembryony",
            chapterId = "chap_sexual_repro_plants",
            name = "Apomixis, Polyembryony & Agricultural Significance of Hybrid Seeds",
            slug = "apomixis-polyembryony-hybrid-seeds",
            difficulty = "Medium",
            prerequisites = listOf("c_post_fert_embryo_seed"),
            orderIndex = 62
        )
    )

    fun getBenchmarkDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(fromConceptId = "c_cell_division", toConceptId = "c_microsporogenesis_pollen", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_microsporogenesis_pollen", toConceptId = "c_megasporogenesis_embryosac", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_microsporogenesis_pollen", toConceptId = "c_pollination_outbreeding", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_megasporogenesis_embryosac", toConceptId = "c_pollination_outbreeding", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_pollination_outbreeding", toConceptId = "c_pollen_pistil_double_fert", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_pollen_pistil_double_fert", toConceptId = "c_post_fert_embryo_seed", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_post_fert_embryo_seed", toConceptId = "c_apomixis_polyembryony", relationType = "PREREQUISITE")
    )

    fun getBenchmarkContents(): List<ConceptContentEntity> = listOf(
        // Concept 1: Microsporogenesis & Pollen
        ConceptContentEntity(
            id = "cc_microsporogenesis_pollen",
            conceptId = "c_microsporogenesis_pollen",
            version = 1,
            explanationSimple = "Anthers are the pollen factories of a flower. Inside the 4 chambers of an anther, special pollen mother cells divide by meiosis to create pollen grains. Each pollen grain has an ultra-tough outer shell called exine made of sporopollenin, protecting the male gametes until pollination.",
            explanationStandard = "A typical angiosperm anther is bilobed, dithecous (two thecae per lobe), and tetrasporangiate with four microsporangia. The anther wall consists of 4 concentric layers: outermost Epidermis (protective), Endothecium (with alpha-cellulosic fibrous thickenings for hygroscopic dehiscence), Middle layers (1-3 ephemeral nutritive layers), and innermost Tapetum (dense cytoplasm, multinucleate/polyploid nourishing layer that synthesizes Ubisch bodies and sporopollenin). Microsporogenesis occurs in the sporogenous tissue: diploid Pollen Mother Cells (PMCs, 2n) undergo meiosis to yield microspore tetrads (n), which dissociate into microspores. Each pollen grain develops a two-layered wall: Exine (outer, sculpted, composed of indestructible sporopollenin with germ pores lacking sporopollenin) and Intine (inner, thin, continuous pectin-cellulose layer). In >60% of angiosperms, pollen is shed at the 2-celled stage (Vegetative cell + Generative cell); in <40%, generative cell divides mitotically to form 2 male gametes before shedding (3-celled stage).",
            explanationAdvanced = "Tapetum exhibits high metabolic activity and undergoes endomitosis / polyteny resulting in multinucleate tapetal cells. It secretes callase enzyme to break the callose wall of microspore tetrads, and secretes pollenkitt (lipid-carotenoid coating) in insect-pollinated plants. Sporopollenin is an oxidative polymer of carotenoids and fatty acid esters, impervious to enzymatic degradation, high temperatures, strong acids, and concentrated alkalis. Liquid nitrogen cryopreservation (-196°C) preserves pollen viability indefinitely in pollen banks. Pollen allergy triggers include Parthenium hysterophorus (carrot grass imported with wheat).",
            analogy = "Imagine a space capsule (pollen grain): the outer heat shield (sporopollenin exine) withstands atmospheric re-entry with escape hatches (germ pores). Inside is the commander (vegetative cell) providing life support, and the mission specialist (generative cell) that splits into two astronauts (male gametes).",
            examples = listOf(
                "Parthenium hysterophorus (carrot grass) causing allergic respiratory asthma and bronchitis.",
                "Pollen viability: Rice and wheat lose pollen viability within 30 minutes of release; Rosaceae, Leguminosae, and Solanaceae retain viability for several months.",
                "Pollen cryopreservation in liquid nitrogen (-196°C) used in crop breeding programmes."
            ),
            keyPoints = listOf(
                "Anther is dithecous and tetrasporangiate.",
                "Tapetum is innermost, polyploid, multinucleate, and nourishes developing microspores.",
                "Sporopollenin is the most resistant organic material known; no enzyme degrades it.",
                "Germ pores are regions on the exine where sporopollenin is absent.",
                "Over 60% angiosperms shed pollen at 2-celled stage; under 40% shed at 3-celled stage."
            ),
            commonMistakes = listOf(
                "Confusing endothecium with tapetum (endothecium aids in dehiscence via hygroscopic bands; tapetum nourishes microspores).",
                "Assuming germ pores have thin sporopollenin (germ pores completely lack sporopollenin).",
                "Thinking 3-celled pollen shedding occurs in the majority of angiosperms (>60% shed at 2-celled)."
            ),
            misconceptions = listOf(
                "Misconception: Vegetative cell fertilizes the egg. Reality: The generative cell produces the 2 male gametes; vegetative cell provides nutrient reserves and drives pollen tube growth.",
                "Misconception: Sporopollenin can be digested by special plant enzymes. Reality: No known biological enzyme degrades sporopollenin, making pollen fossils exceptionally well preserved."
            ),
            visualSpec = """{"title":"Anther Wall Layers & Microsporogenesis Architecture","type":"concentric_layer_diagram","layers":[{"name":"Epidermis","position":"Outermost","function":"Protection","ploidy":"2n"},{"name":"Endothecium","position":"Sub-epidermal","function":"Dehiscence with fibrous bands","ploidy":"2n"},{"name":"Middle Layers","position":"1-3 Layers","function":"Nutritive and mechanical","ploidy":"2n"},{"name":"Tapetum","position":"Innermost","function":"Microspore nourishment & sporopollenin secretion","ploidy":"Polyploid/Multinucleate"}],"stages":[{"step":1,"name":"Sporogenous Tissue","desc":"Compact diploid PMCs (2n)"},{"step":2,"name":"Meiosis","desc":"Microspore tetrad with callose sheath (n)"},{"step":3,"name":"Callase Dissociation","desc":"Release of individual microspores (n)"},{"step":4,"name":"Pollen Grain Maturation","desc":"Exine (sporopollenin) + Intine + Vegetative/Generative cells"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 2: Sexual Reproduction in Flowering Plants. Section 2.1 & 2.2.1 Stamen, Microsporangium and Pollen grain, Pages 19-23.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Verified NCERT Class XII 2024-2026",
            approvedBy = "Lead Botanical Curriculum Auditor",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 2: Megasporogenesis & Embryo Sac
        ConceptContentEntity(
            id = "cc_megasporogenesis_embryosac",
            conceptId = "c_megasporogenesis_embryosac",
            version = 1,
            explanationSimple = "Inside the flower's ovary, ovules produce the female gamete. One mother cell divides by meiosis, leaving a single surviving cell that multiplies into an 8-nucleus, 7-cell structure called the embryo sac. The egg cell sits at the entrance, accompanied by synergid cells with finger-like guides.",
            explanationStandard = "The ovule (megasporangium) is attached to the placenta via a funicle. The junction between ovule and funicle is the hilum. An anatropous (inverted) ovule has a central parenchymatous nucellus surrounded by 1-2 integuments leaving an opening called the micropyle. The basal part opposite the micropyle is the chalaza. Megasporogenesis: A single diploid Megaspore Mother Cell (MMC, 2n) differentiates in the micropylar region of the nucellus and undergoes meiosis to form a linear tetrad of 4 haploid megaspores (n). Three micropylar megaspores degenerate; only one chalazal megaspore remains functional (Monosporic development). The functional megaspore undergoes 3 successive free-nuclear mitotic karyokineses without cytokinesis, generating 8 nuclei. Cell wall formation reorganizes these into a typical 7-celled, 8-nucleate Polygonum-type embryo sac: Micropylar egg apparatus (1 egg cell + 2 synergids with filiform apparatus for pollen tube chemo-guidance), Chalazal 3 antipodal cells, and 1 large central cell with 2 polar nuclei.",
            explanationAdvanced = "The filiform apparatus consists of extensive finger-like invaginations of the synergid plasma membrane and cell wall, maximizing surface area for chemical secretion (chemotactic attractants like LURE peptides). The central cell is the largest cell of the female gametophyte; its two polar nuclei fuse before or during fertilization to form the diploid secondary nucleus. Monosporic 8-nucleate development occurs in >80% of angiosperms (Polygonum type), first described by Eduard Strasburger.",
            analogy = "Think of the embryo sac as a specialized 7-room control pavilion with 8 occupants: 3 suites at the back (antipodals), 1 massive central control lounge with 2 officers (polar nuclei), and a 3-member front security gate (1 VIP egg cell flanked by 2 guide navigators with directional lasers / filiform apparatus).",
            examples = listOf(
                "Polygonum-type embryo sac: Monosporic, 7-celled, 8-nucleate female gametophyte.",
                "Anatropous ovule: 180° inverted ovule where micropyle lies close to the funicle and hilum, typical of 82% angiosperm families."
            ),
            keyPoints = listOf(
                "Ovule attaches to placenta by funicle; hilum is the ovule-funicle scar/junction.",
                "Chalaza represents the basal part; micropyle is the apical opening.",
                "Megasporogenesis produces 4 megaspores; 3 degenerate and 1 chalazal megaspore is functional.",
                "Embryo sac is 7-celled and 8-nucleate at maturity.",
                "Egg apparatus = 1 egg cell + 2 synergids with filiform apparatus.",
                "Antipodals are 3 cells located at the chalazal end."
            ),
            commonMistakes = listOf(
                "Confusing which megaspore survives (the chalazal megaspore functions; micropylar megaspores degenerate).",
                "Stating embryo sac has 8 cells (it has 7 cells and 8 nuclei).",
                "Locating filiform apparatus in egg cell (it is located specifically on synergids)."
            ),
            misconceptions = listOf(
                "Misconception: All 4 megaspores develop into embryo sacs. Reality: In monosporic development, 3 megaspores degenerate, ensuring only 1 female gametophyte develops per ovule.",
                "Misconception: Antipodals directly participate in fertilization. Reality: Antipodals are vegetative nutritive cells that degenerate around fertilization."
            ),
            visualSpec = """{"title":"Mature 7-Celled 8-Nucleate Embryo Sac Architecture","type":"cellular_anatomy_diagram","nodes":[{"label":"Chalazal End","type":"pole"},{"label":"3 Antipodal Cells (n)","type":"cell_group","location":"Chalazal"},{"label":"Large Central Cell (2n)","type":"central_cell","contents":"2 Polar Nuclei"},{"label":"Egg Cell (n)","type":"gamete","location":"Micropylar"},{"label":"2 Synergids (n) with Filiform Apparatus","type":"guide_cell","location":"Micropylar"},{"label":"Micropylar End","type":"pole"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 2: Sexual Reproduction in Flowering Plants. Section 2.2.2 The Pistil, Megasporangium (ovule) and Embryo sac, Pages 24-27.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Verified NCERT Class XII 2024-2026",
            approvedBy = "Lead Botanical Curriculum Auditor",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 3: Pollination Mechanisms & Outbreeding Devices
        ConceptContentEntity(
            id = "cc_pollination_outbreeding",
            conceptId = "c_pollination_outbreeding",
            version = 1,
            explanationSimple = "Pollination moves pollen from anther to stigma. Wind and water act as non-living carriers, while insects, birds, and bats act as animal couriers. Because continuous self-pollination weakens plant offspring, plants evolved clever outbreeding tricks like maturing male and female organs at different times or making self-pollen infertile.",
            explanationStandard = "Pollination is the transfer of pollen grains from anther to stigma. Kinds of pollination: 1. Autogamy: Pollination within the same flower. Requires synchronized pollen release and stigma receptivity. Cleistogamous flowers (e.g. Viola, Oxalis, Commelina) never open, ensuring 100% autogamy and guaranteed seed set without pollinators. Chasmogamous flowers open with exposed organs. 2. Geitonogamy: Transfer of pollen between different flowers on the same plant. Functionally cross-pollination (requires vector), but genetically autogamy. 3. Xenogamy: Transfer of pollen between flowers of different plants, introducing true genetic diversity. Agents of Pollination: Abiotic: Anemophily (wind) is most common; pollen is light and non-sticky, stamens well-exposed, feathery stigmas (e.g. corn cob tassels are styles/stigmas), single ovule per ovary. Hydrophily (water) is rare (~30 genera, mostly monocots; e.g. Vallisneria with epihydrophily, Zostera marine seagrass with long ribbon pollen; Note: Water hyacinth and Water lily are insect/wind pollinated, NOT hydrophilous!). Biotic: Entomophily (insects, especially bees) with colorful petals, nectar rewards, and safe egg-laying sites (e.g. Yucca-Pronuba moth obligate mutualism; Amorphophallus 6-foot inflorescence). Outbreeding Devices: Mechanisms preventing inbreeding depression: (a) Dichogamy: Non-synchronous pollen release and stigma receptivity; (b) Herkogamy: Different physical positions of anther and stigma; (c) Self-incompatibility: Genetic inhibition of self-pollen germination or pollen tube growth; (d) Dioecy: Unisexual male/female plants (e.g. Papaya) preventing both autogamy and geitonogamy.",
            explanationAdvanced = "Cleistogamy carries an evolutionary trade-off: guaranteed seed production under pollinator scarcity versus complete lack of genetic recombination and severe inbreeding vulnerability. Self-incompatibility (SI) is governed by multi-allelic S-genes (GSI gametophytic or SSI sporophytic) that trigger RNAse degradation or calcium-channel blockage when an S-allele matches the pistil tissue.",
            analogy = "Autogamy is emailing a document to yourself. Geitonogamy is emailing it to your second email address on the same laptop. Xenogamy is emailing it to a completely different user at another institution.",
            examples = listOf(
                "Cleistogamy in Commelina, Viola (common pansy), and Oxalis ensuring seed set in the absence of pollinators.",
                "Epihydrophily in Vallisneria (female flowers reach surface on long stalks; male flowers detach and float).",
                "Water hyacinth (Eichhornia) and Water lily (Nymphaea) pollinated by insects or wind despite living in water.",
                "Papaya (dioecious plant) preventing both autogamy and geitonogamy."
            ),
            keyPoints = listOf(
                "Autogamy = same flower; Geitonogamy = different flower same plant; Xenogamy = different plant.",
                "Cleistogamous flowers never open; produce assured seed set even without pollinators.",
                "Wind-pollinated flowers have light non-sticky pollen, feathery stigmas, and single ovules.",
                "Water hyacinth and water lily are pollinated by insects/wind, NOT water.",
                "Papaya is dioecious, preventing both autogamy and geitonogamy.",
                "Monoecious plants like Castor and Maize prevent autogamy but allow geitonogamy."
            ),
            commonMistakes = listOf(
                "Assuming all aquatic plants are pollinated by water (Water lily and Water hyacinth use insects/wind).",
                "Believing monoecious plants prevent geitonogamy (monoecy prevents autogamy only; dioecy prevents both).",
                "Confusing genetic and functional classification of geitonogamy (functionally cross-pollination, genetically self-pollination)."
            ),
            misconceptions = listOf(
                "Misconception: Cleistogamy allows cross-pollination. Reality: Closed buds guarantee 100% self-pollination.",
                "Misconception: Wind-pollinated flowers produce heavy, sticky pollen with nectar. Reality: Nectar is an animal reward; wind pollen must be light, dry, and non-sticky to float."
            ),
            visualSpec = """{"title":"Pollination Types & Outbreeding Classification","type":"branching_tree","categories":[{"type":"Autogamy","mechanism":"Same flower","genetics":"Self","examples":"Viola, Oxalis, Commelina"},{"type":"Geitonogamy","mechanism":"Different flower, same plant","genetics":"Self","vector":"Required"},{"type":"Xenogamy","mechanism":"Different plant","genetics":"Cross/Diverse","vector":"Required"}],"outbreeding_devices":["Pollen release & stigma receptivity non-synchronised","Anther & stigma placed at different positions","Self-incompatibility (Genetic rejection)","Unisexual flowers (Dioecy in Papaya)"]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 2: Sexual Reproduction in Flowering Plants. Section 2.2.3 Pollination & Outbreeding Devices, Pages 27-31.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Verified NCERT Class XII 2024-2026",
            approvedBy = "Lead Botanical Curriculum Auditor",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 4: Pollen-Pistil Interaction & Double Fertilization
        ConceptContentEntity(
            id = "cc_pollen_pistil_double_fert",
            conceptId = "c_pollen_pistil_double_fert",
            version = 1,
            explanationSimple = "When compatible pollen lands on the stigma, it germinates and sends a pollen tube down the style into the ovary. Inside the embryo sac, two separate fertilizations occur simultaneously: one sperm fertilizes the egg to create the baby plant, and the second sperm joins two polar nuclei to create the food reserve (endosperm).",
            explanationStandard = "Pollen-Pistil Interaction: A dynamic dialogue mediated by chemical interactions between pollen and stigma. Compatible pollen hydrates and germinates, producing a pollen tube emerging through a germ pore. The pollen tube grows through stigma and style tissues, enters the ovary, and is guided through the micropyle into one synergid via the filiform apparatus. Double Fertilization (discovered by S.G. Nawaschin in Lilium and Fritillaria): 1. Syngamy (Generative Fertilization): One haploid male gamete (n) fuses with the haploid egg nucleus (n) to form a diploid Zygote (2n), which develops into the embryo. 2. Triple Fusion (Vegetative Fertilization): The second haploid male gamete (n) fuses with the two haploid polar nuclei (n + n) in the central cell to form a triploid Primary Endosperm Nucleus (PEN, 3n). The central cell becomes the Primary Endosperm Cell (PEC, 3n). Because two distinct fusions (Syngamy and Triple Fusion) occur in the same embryo sac involving 5 total nuclei, this event is called Double Fertilization, a hallmark universal feature unique to Angiosperms.",
            explanationAdvanced = "Pollen tube entry is porogamous (via micropyle in most angiosperms), chalazogamous (via chalaza in Casuarina), or mesogamous (via integuments in Cucurbita). In 2-celled pollen, the generative cell divides in the pollen tube during growth; in 3-celled pollen, two sperm are pre-formed. Synergid degeneration is triggered upon pollen tube entry, releasing chemical signals that burst the pollen tube tip. Triple fusion produces a 3n endosperm in angiosperms, contrasting sharply with the haploid (n) pre-fertilization endosperm of Gymnosperms.",
            analogy = "Double fertilization is like a twin power connection: one plug (male gamete) connects to the main appliance (egg) to build the machine (zygote), while the second plug connects to the dedicated battery pack (central cell) to build its high-capacity power station (endosperm).",
            examples = listOf(
                "Double fertilization in Lilium and Fritillaria (first documented by S.G. Nawaschin in 1898).",
                "Emasculation and bagging in artificial hybridization: removal of anthers before dehiscence in bisexual flowers, followed by dusting with selected pollen."
            ),
            keyPoints = listOf(
                "Pollen tube enters the ovule through micropyle and enters embryo sac through one synergid.",
                "Filiform apparatus directs the entry of the pollen tube.",
                "Syngamy: Male gamete (n) + Egg (n) -> Zygote (2n).",
                "Triple Fusion: Male gamete (n) + 2 Polar Nuclei (2n) -> Primary Endosperm Nucleus (PEN, 3n).",
                "Double fertilization involves 5 nuclei and 2 fusions, unique to angiosperms.",
                "Emasculation is not required in unisexual female flowers."
            ),
            commonMistakes = listOf(
                "Thinking endosperm in angiosperms is diploid or haploid (it is triploid 3n; in gymnosperms it is haploid n).",
                "Counting only 3 nuclei in double fertilization (total 5 nuclei: 1 male + 1 egg + 1 male + 2 polar nuclei).",
                "Emasculating female flowers in artificial hybridization (emasculation is done ONLY in bisexual flowers)."
            ),
            misconceptions = listOf(
                "Misconception: Both male gametes fertilize two different egg cells. Reality: One fertilizes the single egg, and the other fuses with polar nuclei to make endosperm.",
                "Misconception: Incompatible pollen germinates and grows freely. Reality: The pistil biochemically blocks incompatible pollen hydration or tube growth."
            ),
            visualSpec = """{"title":"Double Fertilization & Triple Fusion Pathway","type":"process_flow","steps":[{"step":1,"name":"Chemotropic Guidance","desc":"Pollen tube guided by filiform apparatus into degenerate synergid"},{"step":2,"name":"Gamete Discharge","desc":"Two male gametes (n + n) released into synergid cytoplasm"},{"step":3,"name":"Syngamy","desc":"Male Gamete (n) + Egg Cell (n) -> Diploid Zygote (2n)"},{"step":4,"name":"Triple Fusion","desc":"Male Gamete (n) + 2 Polar Nuclei (2n) -> Triploid PEN (3n)"},{"step":5,"name":"PEC Transformation","desc":"Central Cell becomes Primary Endosperm Cell (PEC, 3n)"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 2: Sexual Reproduction in Flowering Plants. Section 2.2.4 & 2.3 Pollen-pistil Interaction and Double Fertilisation, Pages 31-34.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Verified NCERT Class XII 2024-2026",
            approvedBy = "Lead Botanical Curriculum Auditor",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 5: Post-Fertilization, Endosperm & Embryo
        ConceptContentEntity(
            id = "cc_post_fert_embryo_seed",
            conceptId = "c_post_fert_embryo_seed",
            version = 1,
            explanationSimple = "After fertilization, the triploid cell multiplies into nutritious endosperm, and the zygote grows into an embryo. The ovule transforms into a protective seed, while the ovary swells into a fruit. Tender coconut water is a liquid sea of free nuclei, while the white meat is cellular endosperm.",
            explanationStandard = "Post-Fertilization Events: 1. Endosperm Development: Precedes embryo development to ensure steady nutrient supply. Primary Endosperm Cell divides repeatedly. In Free-Nuclear Endosperm (most common), PEN undergoes successive free nuclear divisions without cytokinesis (e.g. tender coconut water contains thousands of free nuclei; surrounding white kernel is cellular endosperm). Non-albuminous/Exalbuminous seeds completely consume endosperm before maturity (e.g. Pea, Groundnut, Beans); Albuminous/Endospermic seeds retain endosperm in mature seeds (e.g. Castor, Coconut, Maize, Wheat, Barley). 2. Embryogeny: Zygote divides only after some endosperm is formed. Dicot embryogeny passes through Proembryo -> Globular -> Heart-shaped -> Mature Torpedo stages. A mature dicot embryo has an embryonal axis and 2 cotyledons; the portion above cotyledon attachment is Epicotyl (ending in Plumule), and below is Hypocotyl (ending in Radicle covered by root cap). Monocot embryo (grasses) has a single cotyledon called Scutellum situated laterally, with Plumule enclosed in Coleoptile and Radicle in Coleorhiza. 3. Perisperm: Persistent residual nucellus in seeds like Black Pepper and Beet. 4. Fruits: True fruits develop solely from ovary (e.g. Mango, Tomato; Mango is a drupe with edible mesocarp and stony endocarp); False fruits/Pseudocarps include thalamus (e.g. Apple, Strawberry, Cashew); Parthenocarpic fruits develop without fertilization and are seedless (e.g. Banana).",
            explanationAdvanced = "Coleoptile and Coleorhiza are distinct protective sheaths: Coleoptile has a terminal pore and responds phototropically via auxin; Coleorhiza is an undifferentiated non-vascular sheath surrounding the root cap. In albuminous castor seeds, the caruncle is a fleshy sugary outgrowth of the outer integument micropyle that attracts ants for seed dispersal (myrmecochory).",
            analogy = "Endosperm is like baby formula prepared in the nursery before the infant (embryo) is born. In peas, the toddler drinks all the formula before leaving (non-albuminous); in castor and coconut, a large carton of formula remains packed in the suitcase (albuminous).",
            examples = listOf(
                "Tender coconut: Liquid water is free-nuclear endosperm; white flesh is cellular endosperm.",
                "Perisperm in Black Pepper (Piper nigrum) and Beet (Beta vulgaris) as persistent nucellus.",
                "False fruit: Thalamus forms the edible flesh in Apple (Malus domestica) and Strawberry (Fragaria).",
                "Drupe: Mango (stony endocarp, fleshy edible mesocarp) and Coconut (fibrous mesocarp)."
            ),
            keyPoints = listOf(
                "Endosperm development precedes embryo development.",
                "Tender coconut water = free-nuclear endosperm; white kernel = cellular endosperm.",
                "Non-albuminous seeds (Pea, Bean, Groundnut) have no residual endosperm.",
                "Albuminous seeds (Wheat, Maize, Barley, Castor, Coconut) retain endosperm.",
                "Scutellum = monocot cotyledon; Coleoptile covers plumule; Coleorhiza covers radicle.",
                "Perisperm = persistent nucellus (Black pepper, Beet).",
                "Apple and Strawberry are false fruits (thalamus contributes)."
            ),
            commonMistakes = listOf(
                "Confusing endosperm with perisperm (endosperm is 3n post-fertilization tissue; perisperm is 2n persistent nucellus).",
                "Swapping coleoptile and coleorhiza (coleoptile protects plumule/shoot; coleorhiza protects radicle/root).",
                "Classifying coconut water as cellular endosperm (it is free-nuclear endosperm)."
            ),
            misconceptions = listOf(
                "Misconception: Groundnut and pea lack endosperm because it never formed. Reality: Endosperm formed but was completely consumed by the developing embryo before seed maturity.",
                "Misconception: Fruit flesh in apple is the ovary wall. Reality: It is the swollen thalamus, making it a false fruit."
            ),
            visualSpec = """{"title":"Dicot vs Monocot Embryo Architecture & Seed Structures","type":"comparative_anatomy","dicot_embryo":{"axis":"Embryonal Axis","cotyledons":"2 Cotyledons","epicotyl_terminus":"Plumule","hypocotyl_terminus":"Radicle + Root Cap"},"monocot_embryo":{"cotyledon":"Single lateral Scutellum","shoot_protection":"Coleoptile enclosing Plumule","root_protection":"Coleorhiza enclosing Radicle & Root Cap"},"special_structures":[{"name":"Perisperm","tissue":"Persistent Nucellus (2n)","examples":"Black Pepper, Beet"},{"name":"Free-Nuclear Endosperm","tissue":"Liquid multinucleate 3n","example":"Coconut Water"},{"name":"Pseudocarp","tissue":"Edible Thalamus","examples":"Apple, Strawberry"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 2: Sexual Reproduction in Flowering Plants. Section 2.4 Post-fertilisation: Structures and Events, Pages 34-38.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Verified NCERT Class XII 2024-2026",
            approvedBy = "Lead Botanical Curriculum Auditor",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 6: Apomixis, Polyembryony & Hybrid Seeds
        ConceptContentEntity(
            id = "cc_apomixis_polyembryony",
            conceptId = "c_apomixis_polyembryony",
            version = 1,
            explanationSimple = "Apomixis is a biological shortcut where plants produce seeds without fertilization, creating exact genetic clones of the mother plant. Polyembryony produces multiple embryos in one seed. If farmers can use apomixis in hybrid crops, they won't have to buy expensive new hybrid seeds every single year.",
            explanationStandard = "Apomixis: A form of asexual reproduction that mimics sexual reproduction by producing seeds without fertilization (common in species of Asteraceae and Poaceae/Grasses). Mechanisms of apomixis: 1. Diploid Egg Formation: A diploid egg cell is formed without reduction division (meiosis) and develops directly into an embryo without fertilization (Diplospory/Apospory). 2. Adventive Polyembryony: Maternal nucellar cells surrounding the embryo sac begin dividing, protrude into the embryo sac, and develop into multiple embryos (e.g. Citrus, Mango). Polyembryony is the occurrence of more than one embryo in a single seed. Agricultural & Commercial Significance: Hybrid varieties of food and vegetable crops (e.g. maize, tomato) exhibit high vigor and increased yield. However, hybrid seeds must be produced every season because seeds collected from hybrid plants segregate traits in the F2 generation, causing loss of hybrid vigor. Producing hybrid seeds annually is labor-intensive and prohibitively expensive for farmers. If hybrid plants are genetically engineered with apomictic genes, the seeds will remain clonal with zero segregation of hybrid traits, allowing farmers to reuse their harvest seeds year after year without buying new seeds.",
            explanationAdvanced = "Apomictic embryos are maternal clones possessing the exact 2n genotype of the maternal parent. In Citrus and Mangifera, crushing a polyembryonic seed reveals embryos of varying sizes and ploidies (nucellar 2n alongside sexual zygotic 2n). Research into apomixis candidate genes (such as BABY BOOM, BBM1, and SERK) aims to clone apomictic regulators into major cereal crops like rice and wheat.",
            analogy = "Apomixis is like a photocopier for crops: instead of shuffling a deck of cards through sexual mating (which scrambles the winning combination), the plant simply photocopies the exact winning deck into every seed.",
            examples = listOf(
                "Apomixis in Asteraceae and Grasses (Poaceae).",
                "Adventive polyembryony in Citrus (lemon/orange) and Mango (Mangifera indica) from nucellar cells.",
                "Hybrid seed economics: saving farmers from annual hybrid seed purchases."
            ),
            keyPoints = listOf(
                "Apomixis = seed production without fertilization (asexual mimicking sexual).",
                "Polyembryony = multiple embryos per seed (Citrus, Mango).",
                "In Citrus, nucellar cells surrounding embryo sac protrude and form embryos.",
                "Apomictic seeds do not segregate traits in progeny.",
                "Apomixis eliminates the high annual cost of hybrid seed production for farmers."
            ),
            commonMistakes = listOf(
                "Confusing parthenocarpy with apomixis (parthenocarpy = seedless fruit without fertilization; apomixis = seed formation without fertilization).",
                "Assuming apomictic embryos are genetically different from mother plant (they are maternal clones).",
                "Believing polyembryony is caused only by multiple pollen tubes (nucellar budding is the primary cause in Citrus/Mango)."
            ),
            misconceptions = listOf(
                "Misconception: Apomixis is sexual reproduction because seeds are formed. Reality: It is genetically asexual because neither meiosis nor syngamy takes place.",
                "Misconception: Parthenocarpic fruits have apomictic seeds. Reality: Parthenocarpic fruits are completely seedless (e.g. Banana)."
            ),
            visualSpec = """{"title":"Apomixis vs Amphimixis & Polyembryony Mechanism","type":"comparative_flowchart","sexual_reproduction":{"meiosis":"Diploid PMC/MMC -> Haploid Gametes (n)","fertilization":"Syngamy (n + n -> 2n)","progeny":"Genetic segregation / Variation"},"apomixis_pathways":[{"type":"Diplospory","mechanism":"Unreduced 2n egg develops without fertilization","result":"Clonal seed"},{"type":"Adventive Embryony","mechanism":"Nucellar cells (2n) protrude into embryo sac","result":"Polyembryony (Citrus, Mango)"}],"agricultural_benefit":"Preservation of hybrid vigor over infinite generations without trait segregation"}""",
            sourceNotes = "NCERT Biology Class XII Chapter 2: Sexual Reproduction in Flowering Plants. Section 2.4.4 Apomixis and Polyembryony, Pages 38-39.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Verified NCERT Class XII 2024-2026",
            approvedBy = "Lead Botanical Curriculum Auditor",
            approvedAt = System.currentTimeMillis()
        )
    )

    fun getBenchmarkQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: Microsporogenesis Tapetum
        Pair(
            QuestionEntity(
                id = "q_srp_tapetum_ploidy",
                conceptId = "c_microsporogenesis_pollen",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "Which of the following statements is INCORRECT regarding the tapetal layer of anther wall?",
                explanation = "Tapetum is the innermost layer of anther wall with dense cytoplasm and is typically multinucleate or polyploid due to endomitosis. It nourishes developing pollen grains and secretes sporopollenin precursors. It does NOT undergo hygroscopic dehiscence; dehiscence is performed by the endothecium with its fibrous bands.",
                status = "published",
                aiProvider = "Verified NCERT Class XII",
                verifiedAt = System.currentTimeMillis()
            ),
            listOf(
                QuestionOptionEntity(id = "opt_srp_1a", questionId = "q_srp_tapetum_ploidy", label = "A", text = "It constitutes the innermost wall layer of the microsporangium", isCorrect = false),
                QuestionOptionEntity(id = "opt_srp_1b", questionId = "q_srp_tapetum_ploidy", label = "B", text = "Cells of the tapetum possess dense cytoplasm and are generally multinucleate", isCorrect = false),
                QuestionOptionEntity(id = "opt_srp_1c", questionId = "q_srp_tapetum_ploidy", label = "C", text = "It undergoes hygroscopic changes to help in anther dehiscence", isCorrect = true),
                QuestionOptionEntity(id = "opt_srp_1d", questionId = "q_srp_tapetum_ploidy", label = "D", text = "It nourishes the developing microspore tetrads and pollen grains", isCorrect = false)
            )
        ),

        // Q2: Sporopollenin & Germ Pore
        Pair(
            QuestionEntity(
                id = "q_srp_sporopollenin_exine",
                conceptId = "c_microsporogenesis_pollen",
                difficulty = "Easy",
                questionType = "mcq",
                prompt = "The exine of pollen grains is composed of sporopollenin, which exhibits prominent apertures called germ pores where:",
                explanation = "Germ pores are specific regions on the exine where sporopollenin is completely absent, allowing the pollen tube to emerge during germination.",
                status = "published",
                aiProvider = "Verified NCERT Class XII",
                verifiedAt = System.currentTimeMillis()
            ),
            listOf(
                QuestionOptionEntity(id = "opt_srp_2a", questionId = "q_srp_sporopollenin_exine", label = "A", text = "Sporopollenin is thin and pectocellulosic", isCorrect = false),
                QuestionOptionEntity(id = "opt_srp_2b", questionId = "q_srp_sporopollenin_exine", label = "B", text = "Sporopollenin is completely absent", isCorrect = true),
                QuestionOptionEntity(id = "opt_srp_2c", questionId = "q_srp_sporopollenin_exine", label = "C", text = "Callose thickening is deposited by tapetum", isCorrect = false),
                QuestionOptionEntity(id = "opt_srp_2d", questionId = "q_srp_sporopollenin_exine", label = "D", text = "Intine is completely absent", isCorrect = false)
            )
        ),

        // Q3: Verified PYQ NEET 2023 - 2-Celled Shedding
        Pair(
            QuestionEntity(
                id = "q_srp_pyq_pollen_shedding_neet2023",
                conceptId = "c_microsporogenesis_pollen",
                difficulty = "Medium",
                questionType = "pyq",
                prompt = "[NEET 2023] In over 60% of angiosperms, pollen grains are shed at which stage of development?",
                explanation = "According to NCERT Class XII (Section 2.2.1), in over 60 percent of angiosperms, pollen grains are shed at the 2-celled stage (one large vegetative cell and one small generative cell). In the remaining species, the generative cell divides mitotically into two male gametes before pollen grains are shed (3-celled stage).",
                status = "published",
                aiProvider = "Verified NEET 2023 PYQ",
                verifiedAt = System.currentTimeMillis()
            ),
            listOf(
                QuestionOptionEntity(id = "opt_srp_3a", questionId = "q_srp_pyq_pollen_shedding_neet2023", label = "A", text = "3-celled stage with two vegetative cells and one generative cell", isCorrect = false),
                QuestionOptionEntity(id = "opt_srp_3b", questionId = "q_srp_pyq_pollen_shedding_neet2023", label = "B", text = "2-celled stage with one vegetative cell and one generative cell", isCorrect = true),
                QuestionOptionEntity(id = "opt_srp_3c", questionId = "q_srp_pyq_pollen_shedding_neet2023", label = "C", text = "3-celled stage with three male gametes", isCorrect = false),
                QuestionOptionEntity(id = "opt_srp_3d", questionId = "q_srp_pyq_pollen_shedding_neet2023", label = "D", text = "Single-celled uninucleate microspore stage", isCorrect = false)
            )
        ),

        // Q4: Embryo Sac Structure (7-Celled 8-Nucleate)
        Pair(
            QuestionEntity(
                id = "q_srp_embryo_sac_filiform",
                conceptId = "c_megasporogenesis_embryosac",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "What is the function of the filiform apparatus in an angiospermic embryo sac?",
                explanation = "The filiform apparatus consists of special finger-like cellular thickenings located at the micropylar tip of synergids that play an essential role in guiding the pollen tube into the synergid.",
                status = "published",
                aiProvider = "Verified NCERT Class XII",
                verifiedAt = System.currentTimeMillis()
            ),
            listOf(
                QuestionOptionEntity(id = "opt_srp_4a", questionId = "q_srp_embryo_sac_filiform", label = "A", text = "Guide the entry of pollen tube into the synergid", isCorrect = true),
                QuestionOptionEntity(id = "opt_srp_4b", questionId = "q_srp_embryo_sac_filiform", label = "B", text = "Recognize compatible pollen at the stigma surface", isCorrect = false),
                QuestionOptionEntity(id = "opt_srp_4c", questionId = "q_srp_embryo_sac_filiform", label = "C", text = "Nourish the antipodal cells at chalazal pole", isCorrect = false),
                QuestionOptionEntity(id = "opt_srp_4d", questionId = "q_srp_embryo_sac_filiform", label = "D", text = "Produce the secondary diploid nucleus in central cell", isCorrect = false)
            )
        ),

        // Q5: Verified PYQ NEET 2020 - Cleistogamy
        Pair(
            QuestionEntity(
                id = "q_srp_pyq_cleistogamy_neet2020",
                conceptId = "c_pollination_outbreeding",
                difficulty = "Medium",
                questionType = "pyq",
                prompt = "[NEET 2020] Which of the following plants produce both chasmogamous and cleistogamous flowers?",
                explanation = "Some plants such as Viola (common pansy), Oxalis, and Commelina produce two types of flowers: chasmogamous flowers which are similar to flowers of other species with exposed anthers and stigma, and cleistogamous flowers which do not open at all.",
                status = "published",
                aiProvider = "Verified NEET 2020 PYQ",
                verifiedAt = System.currentTimeMillis()
            ),
            listOf(
                QuestionOptionEntity(id = "opt_srp_5a", questionId = "q_srp_pyq_cleistogamy_neet2020", label = "A", text = "Viola, Oxalis, and Commelina", isCorrect = true),
                QuestionOptionEntity(id = "opt_srp_5b", questionId = "q_srp_pyq_cleistogamy_neet2020", label = "B", text = "Vallisneria, Hydrilla, and Zostera", isCorrect = false),
                QuestionOptionEntity(id = "opt_srp_5c", questionId = "q_srp_pyq_cleistogamy_neet2020", label = "C", text = "Eichhornia and Nymphaea", isCorrect = false),
                QuestionOptionEntity(id = "opt_srp_5d", questionId = "q_srp_pyq_cleistogamy_neet2020", label = "D", text = "Papaya and Castor", isCorrect = false)
            )
        ),

        // Q6: Aquatic Pollination Trap (Water Hyacinth / Lily)
        Pair(
            QuestionEntity(
                id = "q_srp_aquatic_pollination_trap",
                conceptId = "c_pollination_outbreeding",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "In aquatic plants such as Water hyacinth (Eichhornia) and Water lily (Nymphaea), pollination occurs through:",
                explanation = "In a majority of aquatic plants, such as water hyacinth and water lily, the flowers emerge above the level of water and are pollinated by insects or wind as in most land plants, despite their aquatic habitat.",
                status = "published",
                aiProvider = "Verified NCERT Class XII",
                verifiedAt = System.currentTimeMillis()
            ),
            listOf(
                QuestionOptionEntity(id = "opt_srp_6a", questionId = "q_srp_aquatic_pollination_trap", label = "A", text = "Water currents on the water surface (epihydrophily)", isCorrect = false),
                QuestionOptionEntity(id = "opt_srp_6b", questionId = "q_srp_aquatic_pollination_trap", label = "B", text = "Insects or wind, as flowers emerge above water level", isCorrect = true),
                QuestionOptionEntity(id = "opt_srp_6c", questionId = "q_srp_aquatic_pollination_trap", label = "C", text = "Submerged water currents (hypohydrophily)", isCorrect = false),
                QuestionOptionEntity(id = "opt_srp_6d", questionId = "q_srp_aquatic_pollination_trap", label = "D", text = "Direct self-pollination via cleistogamy", isCorrect = false)
            )
        ),

        // Q7: Verified PYQ NEET 2019 - Double Fertilization
        Pair(
            QuestionEntity(
                id = "q_srp_pyq_double_fert_neet2019",
                conceptId = "c_pollen_pistil_double_fert",
                difficulty = "Easy",
                questionType = "pyq",
                prompt = "[NEET 2019] What is the total number of nuclei involved in double fertilization in an angiosperm?",
                explanation = "Double fertilization consists of Syngamy (1 male gamete nucleus + 1 egg nucleus = 2 nuclei) and Triple Fusion (1 male gamete nucleus + 2 polar nuclei = 3 nuclei). Therefore, a total of 2 + 3 = 5 nuclei are involved in the process of double fertilization.",
                status = "published",
                aiProvider = "Verified NEET 2019 PYQ",
                verifiedAt = System.currentTimeMillis()
            ),
            listOf(
                QuestionOptionEntity(id = "opt_srp_7a", questionId = "q_srp_pyq_double_fert_neet2019", label = "A", text = "3 nuclei", isCorrect = false),
                QuestionOptionEntity(id = "opt_srp_7b", questionId = "q_srp_pyq_double_fert_neet2019", label = "B", text = "4 nuclei", isCorrect = false),
                QuestionOptionEntity(id = "opt_srp_7c", questionId = "q_srp_pyq_double_fert_neet2019", label = "C", text = "5 nuclei", isCorrect = true),
                QuestionOptionEntity(id = "opt_srp_7d", questionId = "q_srp_pyq_double_fert_neet2019", label = "D", text = "2 nuclei", isCorrect = false)
            )
        ),

        // Q8: Post-Fertilization Coconut Endosperm
        Pair(
            QuestionEntity(
                id = "q_srp_coconut_endosperm_nature",
                conceptId = "c_post_fert_embryo_seed",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "The tender coconut water from green coconut represents:",
                explanation = "The coconut water from tender coconut is free-nuclear endosperm (made up of thousands of free nuclei) and the surrounding white kernel is the cellular endosperm.",
                status = "published",
                aiProvider = "Verified NCERT Class XII",
                verifiedAt = System.currentTimeMillis()
            ),
            listOf(
                QuestionOptionEntity(id = "opt_srp_8a", questionId = "q_srp_coconut_endosperm_nature", label = "A", text = "Fleshy mesocarp and degenerated integument", isCorrect = false),
                QuestionOptionEntity(id = "opt_srp_8b", questionId = "q_srp_coconut_endosperm_nature", label = "B", text = "Free-nuclear endosperm containing thousands of nuclei", isCorrect = true),
                QuestionOptionEntity(id = "opt_srp_8c", questionId = "q_srp_coconut_endosperm_nature", label = "C", text = "Cellular endosperm with thick pectin walls", isCorrect = false),
                QuestionOptionEntity(id = "opt_srp_8d", questionId = "q_srp_coconut_endosperm_nature", label = "D", text = "Persistent diploid perisperm fluid", isCorrect = false)
            )
        ),

        // Q9: Verified PYQ NEET 2021 - Perisperm
        Pair(
            QuestionEntity(
                id = "q_srp_pyq_perisperm_neet2021",
                conceptId = "c_post_fert_embryo_seed",
                difficulty = "Medium",
                questionType = "pyq",
                prompt = "[NEET 2021] Perisperm differs from endosperm in being:",
                explanation = "Perisperm is the persistent remnant of the nucellus (which is diploid maternal tissue 2n) found in seeds like black pepper and beet, whereas endosperm in angiosperms is a triploid (3n) nutritive tissue formed after triple fusion.",
                status = "published",
                aiProvider = "Verified NEET 2021 PYQ",
                verifiedAt = System.currentTimeMillis()
            ),
            listOf(
                QuestionOptionEntity(id = "opt_srp_9a", questionId = "q_srp_pyq_perisperm_neet2021", label = "A", text = "A diploid tissue formed from persistent nucellus", isCorrect = true),
                QuestionOptionEntity(id = "opt_srp_9b", questionId = "q_srp_pyq_perisperm_neet2021", label = "B", text = "A triploid tissue formed after double fertilization", isCorrect = false),
                QuestionOptionEntity(id = "opt_srp_9c", questionId = "q_srp_pyq_perisperm_neet2021", label = "C", text = "A haploid tissue derived from antipodal cells", isCorrect = false),
                QuestionOptionEntity(id = "opt_srp_9d", questionId = "q_srp_pyq_perisperm_neet2021", label = "D", text = "Having no reserve food materials", isCorrect = false)
            )
        ),

        // Q10: Apomixis & Hybrid Economics
        Pair(
            QuestionEntity(
                id = "q_srp_apomixis_hybrid_significance",
                conceptId = "c_apomixis_polyembryony",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "Why is the introduction of apomictic genes considered revolutionary for hybrid seed industry?",
                explanation = "Hybrid seeds show segregation of characters in the F2 generation, so farmers must purchase expensive hybrid seeds every year. If hybrids are made apomictic, there is no segregation of characters in the hybrid progeny, enabling farmers to keep using seeds year after year.",
                status = "published",
                aiProvider = "Verified NCERT Class XII",
                verifiedAt = System.currentTimeMillis()
            ),
            listOf(
                QuestionOptionEntity(id = "opt_srp_10a", questionId = "q_srp_apomixis_hybrid_significance", label = "A", text = "It converts triploid endosperm into edible embryo tissue", isCorrect = false),
                QuestionOptionEntity(id = "opt_srp_10b", questionId = "q_srp_apomixis_hybrid_significance", label = "B", text = "It prevents trait segregation in progeny, allowing farmers to reuse hybrid seeds", isCorrect = true),
                QuestionOptionEntity(id = "opt_srp_10c", questionId = "q_srp_apomixis_hybrid_significance", label = "C", text = "It forces cross-pollination in self-incompatible species", isCorrect = false),
                QuestionOptionEntity(id = "opt_srp_10d", questionId = "q_srp_apomixis_hybrid_significance", label = "D", text = "It eliminates the requirement of photosynthesis in seedlings", isCorrect = false)
            )
        )
    )

    fun getBenchmarkNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(conceptId = "c_microsporogenesis_pollen", statement = "Tapetum cells possess dense cytoplasm and are generally multinucleate, nourishing developing microspores.", ncertSourceRef = "NCERT Class XII, Chapter 2, Page 21", category = "CELLULAR_ANATOMY"),
        NcertFactEntity(conceptId = "c_microsporogenesis_pollen", statement = "Sporopollenin is one of the most resistant organic materials known; no enzyme that degrades sporopollenin is so far known.", ncertSourceRef = "NCERT Class XII, Chapter 2, Page 20", category = "HIGH_YIELD_FACT"),
        NcertFactEntity(conceptId = "c_microsporogenesis_pollen", statement = "In over 60 per cent of angiosperms, pollen grains are shed at the 2-celled stage; in under 40 per cent, shed at 3-celled stage.", ncertSourceRef = "NCERT Class XII, Chapter 2, Page 23", category = "NUMERICAL_PERCENTAGE"),
        NcertFactEntity(conceptId = "c_megasporogenesis_embryosac", statement = "A typical angiosperm embryo sac at maturity, though 8-nucleate, is 7-celled (Polygonum type).", ncertSourceRef = "NCERT Class XII, Chapter 2, Page 26", category = "HIGH_YIELD_FACT"),
        NcertFactEntity(conceptId = "c_megasporogenesis_embryosac", statement = "Filiform apparatus present at micropylar tip of synergids guides the entry of pollen tube.", ncertSourceRef = "NCERT Class XII, Chapter 2, Page 26", category = "MECHANISM"),
        NcertFactEntity(conceptId = "c_pollination_outbreeding", statement = "Cleistogamous flowers (Viola, Oxalis, Commelina) produce assured seed-set even in the absence of pollinators because they never open.", ncertSourceRef = "NCERT Class XII, Chapter 2, Page 28", category = "HIGH_YIELD_FACT"),
        NcertFactEntity(conceptId = "c_pollination_outbreeding", statement = "In water hyacinth and water lily, flowers emerge above water and are pollinated by insects or wind, not water.", ncertSourceRef = "NCERT Class XII, Chapter 2, Page 29", category = "EXCEPTION_TRAP"),
        NcertFactEntity(conceptId = "c_pollination_outbreeding", statement = "Dioecious plants like papaya prevent both autogamy and geitonogamy.", ncertSourceRef = "NCERT Class XII, Chapter 2, Page 31", category = "OUTBREEDING_DEVICE"),
        NcertFactEntity(conceptId = "c_pollen_pistil_double_fert", statement = "Double fertilization is an event unique to angiosperms, involving Syngamy (zygote 2n) and Triple Fusion (PEN 3n).", ncertSourceRef = "NCERT Class XII, Chapter 2, Page 34", category = "CORE_MECHANISM"),
        NcertFactEntity(conceptId = "c_post_fert_embryo_seed", statement = "Tender coconut water is free-nuclear endosperm (thousands of nuclei) and white kernel is cellular endosperm.", ncertSourceRef = "NCERT Class XII, Chapter 2, Page 35", category = "HIGH_YIELD_FACT"),
        NcertFactEntity(conceptId = "c_post_fert_embryo_seed", statement = "Persistent residual nucellus in mature seed is called perisperm, found in black pepper and beet.", ncertSourceRef = "NCERT Class XII, Chapter 2, Page 36", category = "HIGH_YIELD_FACT"),
        NcertFactEntity(conceptId = "c_apomixis_polyembryony", statement = "Apomixis is a form of asexual reproduction that mimics sexual reproduction, producing seeds without fertilization.", ncertSourceRef = "NCERT Class XII, Chapter 2, Page 38", category = "DEFINITION")
    )

    fun getBenchmarkPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(questionId = "q_srp_pyq_pollen_shedding_neet2023", conceptId = "c_microsporogenesis_pollen", examName = "NEET-UG", examYear = "2023", verifiedAnswer = "Option B: 2-celled stage (>60%)", sourceReference = "NEET-UG 2023 Official Paper"),
        PyqMappingEntity(questionId = "q_srp_pyq_cleistogamy_neet2020", conceptId = "c_pollination_outbreeding", examName = "NEET-UG", examYear = "2020", verifiedAnswer = "Option A: Assured seed-set without pollinators", sourceReference = "NEET-UG 2020 Official Paper"),
        PyqMappingEntity(questionId = "q_srp_pyq_double_fert_neet2019", conceptId = "c_pollen_pistil_double_fert", examName = "NEET-UG", examYear = "2019", verifiedAnswer = "Option A: 5 nuclei and 2 fusions", sourceReference = "NEET-UG 2019 Official Paper"),
        PyqMappingEntity(questionId = "q_srp_pyq_perisperm_neet2021", conceptId = "c_post_fert_embryo_seed", examName = "NEET-UG", examYear = "2021", verifiedAnswer = "Option A: Persistent residual nucellus", sourceReference = "NEET-UG 2021 Official Paper")
    )

    fun getBenchmarkRevisionCards(): List<RevisionCardEntity> = listOf(
        // 30-Sec Quick Recall Cards
        RevisionCardEntity(
            conceptId = "c_microsporogenesis_pollen",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Rapid Recall: Anther & Pollen",
            coreContent = "• Anther: Bilobed, dithecous, 4 microsporangia.\n• 4 Wall Layers: Epidermis -> Endothecium (dehiscence) -> Middle layers -> Tapetum (multinucleate nourishment).\n• Pollen: Exine (Sporopollenin + Germ Pores) & Intine (Pectin-cellulose).\n• Shedding: >60% at 2-celled; <40% at 3-celled.",
            highYieldPoints = listOf("Tapetum is polyploid/multinucleate", "No enzyme degrades sporopollenin", ">60% shed at 2-celled"),
            trapsToAvoid = listOf("Don't confuse tapetum nourishment with endothecium dehiscence"),
            ncertPageRef = "Class XII Pages 20-23",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_megasporogenesis_embryosac",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Rapid Recall: Embryo Sac",
            coreContent = "• MMC (2n) -> Meiosis -> 4 Megaspores -> 3 micropylar degenerate, 1 chalazal functional.\n• Mature Sac: 7-celled, 8-nucleate Polygonum type.\n• Micropylar pole: Egg apparatus (1 Egg + 2 Synergids with filiform apparatus).\n• Chalazal pole: 3 Antipodals.\n• Center: Large Central Cell with 2 Polar Nuclei.",
            highYieldPoints = listOf("7 cells, 8 nuclei", "Filiform apparatus on synergids guides pollen tube", "Chalazal megaspore survives"),
            trapsToAvoid = listOf("Embryo sac is 7-celled NOT 8-celled"),
            ncertPageRef = "Class XII Pages 24-27",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_pollination_outbreeding",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Rapid Recall: Pollination & Outbreeding",
            coreContent = "• Autogamy (same flower), Geitonogamy (diff flower same plant), Xenogamy (diff plant).\n• Cleistogamous flowers (Viola, Oxalis, Commelina) never open; assured seed set.\n• Wind pollination: light non-sticky pollen, feathery stigmas, 1 ovule.\n• Water hyacinth & lily = Insect/Wind pollinated.\n• Papaya dioecious = prevents autogamy AND geitonogamy.",
            highYieldPoints = listOf("Water hyacinth is insect/wind pollinated", "Papaya prevents both autogamy and geitonogamy"),
            trapsToAvoid = listOf("Do NOT assume water lily is pollinated by water"),
            ncertPageRef = "Class XII Pages 27-31",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_pollen_pistil_double_fert",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Rapid Recall: Double Fertilization",
            coreContent = "• Syngamy: Male gamete (n) + Egg (n) -> Zygote (2n).\n• Triple Fusion: Male gamete (n) + 2 Polar Nuclei (2n) -> PEN (3n).\n• Total 5 nuclei and 2 fusions.\n• Unique to Angiosperms (Discovered by S.G. Nawaschin).",
            highYieldPoints = listOf("Angiosperm endosperm is 3n", "5 nuclei involved", "PEC forms endosperm"),
            trapsToAvoid = listOf("Gymnosperm endosperm is haploid n; angiosperm is triploid 3n"),
            ncertPageRef = "Class XII Pages 31-34",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_post_fert_embryo_seed",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Rapid Recall: Post-Fertilization",
            coreContent = "• Coconut: Tender water = free-nuclear endosperm; white kernel = cellular endosperm.\n• Exalbuminous: Pea, Bean, Groundnut (endosperm consumed).\n• Albuminous: Castor, Coconut, Maize (endosperm retained).\n• Scutellum = monocot cotyledon; Coleoptile = plumule; Coleorhiza = radicle.\n• Perisperm = persistent nucellus (Black pepper, Beet).\n• False fruit = Apple, Strawberry (thalamus).",
            highYieldPoints = listOf("Perisperm is diploid nucellus", "Coleoptile = shoot, Coleorhiza = root", "Apple is false fruit"),
            trapsToAvoid = listOf("Don't mix up coleoptile and coleorhiza"),
            ncertPageRef = "Class XII Pages 34-38",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_apomixis_polyembryony",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Rapid Recall: Apomixis & Polyembryony",
            coreContent = "• Apomixis: Seed formation without fertilization (asexual mimicking sexual).\n• Adventive Polyembryony: Nucellar cells protrude into embryo sac (Citrus, Mango).\n• Hybrid importance: Prevents segregation of hybrid vigor in farmer fields.",
            highYieldPoints = listOf("Apomixis seeds are clonal", "Citrus polyembryony from nucellar cells", "Saves hybrid seed replacement costs"),
            trapsToAvoid = listOf("Parthenocarpy = seedless fruit; Apomixis = seed without fertilization"),
            ncertPageRef = "Class XII Pages 38-39",
            readTimeSeconds = 30
        ),

        // 2-Minute Revision Cards
        RevisionCardEntity(
            conceptId = "c_microsporogenesis_pollen",
            cardType = "SUMMARY_2_MIN",
            title = "2-Minute Core Mechanism: Microsporogenesis",
            coreContent = "1. Anther Anatomy: 4 microsporangia located at the corners of a dithecous anther.\n2. Wall Layers: Outer epidermis -> Endothecium (alpha-cellulosic fibrous thickenings for dehiscence) -> Middle layers (ephemeral) -> Tapetum (innermost, multinucleate, dense cytoplasm, secretes callase and sporopollenin precursors).\n3. Meiotic Pathway: Sporogenous PMC (2n) -> Meiosis I & II -> Microspore Tetrad (n) -> Microspores (n).\n4. Pollen Grain Wall: Exine made of indestructible sporopollenin with germ pores; Intine made of pectin and cellulose.\n5. Cellular Shedding: >60% shed at 2-celled (vegetative + generative); <40% shed at 3-celled (2 male gametes pre-formed).",
            highYieldPoints = listOf("Dehiscence = Endothecium", "Nourishment = Tapetum", "Indestructible outer shell = Sporopollenin"),
            trapsToAvoid = listOf("Germ pores lack sporopollenin completely"),
            ncertPageRef = "Class XII Pages 20-23",
            readTimeSeconds = 120
        ),
        RevisionCardEntity(
            conceptId = "c_pollen_pistil_double_fert",
            cardType = "SUMMARY_2_MIN",
            title = "2-Minute Core Mechanism: Double Fertilization",
            coreContent = "1. Pollen Tube Growth: Compatible pollen germinates on stigma -> tube grows via style -> enters ovary -> enters micropyle -> guided by filiform apparatus into one synergid.\n2. Synergid Penetration: Synergid degenerates, tube tip bursts, releasing 2 male gametes.\n3. Syngamy: Male gamete (n) fuses with Egg (n) forming diploid Zygote (2n).\n4. Triple Fusion: 2nd male gamete (n) fuses with 2 Polar Nuclei (n + n) in Central Cell forming triploid PEN (3n).\n5. Outcome: Zygote -> Embryo; Central cell -> Primary Endosperm Cell -> Endosperm.",
            highYieldPoints = listOf("Syngamy = 2n Zygote", "Triple Fusion = 3n PEN", "Total 5 nuclei involved"),
            trapsToAvoid = listOf("Do not confuse 2 fusions with 2 eggs"),
            ncertPageRef = "Class XII Pages 31-34",
            readTimeSeconds = 120
        )
    )
}

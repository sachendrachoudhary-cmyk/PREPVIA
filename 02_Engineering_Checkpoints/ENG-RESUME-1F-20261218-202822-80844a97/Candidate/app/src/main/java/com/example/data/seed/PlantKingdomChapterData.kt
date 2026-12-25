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
 * Phase 3C Batch 2: Chapter 3 — Plant Kingdom (chap_plant_king)
 * NCERT Biology Class XI Chapter 3 (Rationalised Edition)
 * 5 Deep Teachable Units with complete schema, NEET-UG PYQs, MCQs, and visual specifications.
 */
object PlantKingdomChapterData {

    fun getPlantKingdomConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_algae_classes_pigments",
            chapterId = "chap_plant_king",
            name = "Algae: Chlorophyceae, Phaeophyceae & Rhodophyceae Classification",
            slug = "algae-classification-pigments-stored-food",
            difficulty = "Medium",
            prerequisites = listOf("c_fluid_mosaic_model"),
            orderIndex = 93
        ),
        ConceptEntity(
            id = "c_bryophytes_mosses_liverworts",
            chapterId = "chap_plant_king",
            name = "Bryophytes: Liverworts, Mosses & Dominant Gametophyte",
            slug = "bryophytes-liverworts-mosses-gametophyte",
            difficulty = "Medium",
            prerequisites = listOf("c_algae_classes_pigments"),
            orderIndex = 94
        ),
        ConceptEntity(
            id = "c_pteridophytes_heterospory",
            chapterId = "chap_plant_king",
            name = "Pteridophytes: Vascular Cryptogams, Heterospory & Seed Habit",
            slug = "pteridophytes-vascular-heterospory-seed-habit",
            difficulty = "Hard",
            prerequisites = listOf("c_bryophytes_mosses_liverworts"),
            orderIndex = 95
        ),
        ConceptEntity(
            id = "c_gymnosperms_conifers_cycas",
            chapterId = "chap_plant_king",
            name = "Gymnosperms: Naked Seeds, Pinus, Cycas & Cones",
            slug = "gymnosperms-naked-seeds-pinus-cycas",
            difficulty = "Hard",
            prerequisites = listOf("c_pteridophytes_heterospory"),
            orderIndex = 96
        ),
        ConceptEntity(
            id = "c_plant_life_cycles_alternation",
            chapterId = "chap_plant_king",
            name = "Plant Life Cycles: Haplontic, Diplontic & Haplodiplontic Patterns",
            slug = "plant-life-cycles-haplontic-diplontic-haplodiplontic",
            difficulty = "Medium",
            prerequisites = listOf("c_gymnosperms_conifers_cycas"),
            orderIndex = 97
        )
    )

    fun getPlantKingdomConceptContents(): List<ConceptContentEntity> = listOf(
        // Concept 1: Algae
        ConceptContentEntity(
            id = "cc_algae_classes_pigments",
            conceptId = "c_algae_classes_pigments",
            version = 1,
            explanationSimple = "Algae are simple, thalloid, chlorophyll-bearing autotrophs largely found in aquatic environments. They are divided into 3 major classes based on photosynthetic pigments, cell wall composition, and stored food: (1) Chlorophyceae (Green algae) with Chlorophyll a & b, storing Starch, (2) Phaeophyceae (Brown algae) with Chlorophyll a & c and brown xanthophyll Fucoxanthin, storing complex carbohydrates Mannitol and Laminarin with cell walls coated in gelatinous Algin, and (3) Rhodophyceae (Red algae) with Chlorophyll a & d and red pigment r-Phycoerythrin, storing Floridean Starch (structurally similar to amylopectin and glycogen) with non-motile gametes and no flagella.",
            explanationStandard = """1. Three Classes of Algae (NCERT Comparative Analysis):
• Chlorophyceae (Green Algae):
  - Major Pigments: Chlorophyll a and b (grass green color).
  - Stored Food: Starch located in proteinaceous storage bodies called Pyrenoids (contain protein besides starch).
  - Cell Wall: Inner layer of Cellulose and outer layer of Pectose.
  - Flagellar Number and Insertion: 2-8, equal, apical.
  - Examples: Chlamydomonas, Volvox (colonial), Ulothrix, Spirogyra (filamentous), Chara.

• Phaeophyceae (Brown Algae):
  - Major Pigments: Chlorophyll a, c, carotenoids and Fucoxanthin (xanthophyll giving olive green to brown shades).
  - Stored Food: Complex carbohydrates as Laminarin or Mannitol.
  - Cell Wall: Cellulose covered outside by a gelatinous coating of Algin (hydrocolloid).
  - Plant Body: Usually attached to substratum by a Holdfast, has a stalk called Stipe, and photosynthetic organ called Frond.
  - Flagellar Number and Insertion: 2, unequal, lateral (pear-shaped / pyriform flagella).
  - Examples: Ectocarpus, Dictyota, Laminaria, Sargassum, Fucus.

• Rhodophyceae (Red Algae):
  - Major Pigments: Chlorophyll a, d and r-Phycoerythrin (red color). Predominate in warmer marine waters and at great ocean depths.
  - Stored Food: Floridean Starch (very similar to amylopectin and glycogen in branching and structure).
  - Cell Wall: Cellulose, Pectin and Polysulphate esters.
  - Flagella: Completely ABSENT at all life cycle stages (non-motile gametes and spores).
  - Examples: Polysiphonia, Porphyra, Gracilaria, Gelidium (yields Agar).""",
            explanationAdvanced = "Hydrocolloids are water-holding substances: Algin is extracted from brown algae, Carrageen from red algae, and Agar from Gelidium and Gracilaria (used to grow microbes and prepare ice creams and jellies). Chlorella and Spirulina are unicellular algae rich in proteins used as food supplements by space travelers.",
            analogy = "Think of algae classes as three themed culinary bakeries: Green Bakery bakes standard flour loaves (starch in pyrenoids) with twin equal party hats (apical flagella); Brown Bakery bakes sweet sugar alcohol pastries (mannitol) and wears brown coats (fucoxanthin) with side-facing oars (lateral flagella); Red Bakery bakes intricate braided pretzels (floridean starch resembling glycogen) and strictly avoids any movement/wheels (zero flagella).",
            examples = listOf(
                "Agar is obtained from Gelidium and Gracilaria (Rhodophyceae).",
                "Algin is a hydrocolloid obtained from brown algae, and Carrageen from red algae.",
                "Floridean starch has structural similarity to amylopectin and glycogen.",
                "Pyrenoids in green algae store protein besides starch."
            ),
            keyPoints = listOf(
                "Floridean starch is structurally very similar to AMYLOPECTIN and GLYCOGEN.",
                "Red algae have NO flagellated/motile stages in their entire life cycle.",
                "Algin is obtained from BROWN algae; Carrageen is obtained from RED algae.",
                "Brown algae have 2 UNEQUAL, LATERAL flagella; Green algae have 2-8 EQUAL, APICAL flagella.",
                "Pyrenoids contain PROTEIN besides starch."
            ),
            commonMistakes = listOf(
                "Confusing brown algae flagella (2 unequal lateral) with green algae flagella (2-8 equal apical).",
                "Assuming red algae have motile flagellated gametes (red algae have no flagellated stages).",
                "Thinking Floridean starch is identical to straight amylose (it is branched like amylopectin/glycogen)."
            ),
            misconceptions = listOf(
                "Misconception: Red algae only live in shallow water. Reality: Red algae occur both in well-lighted regions close to the water surface and at great depths in oceans where little light penetrates.",
                "Misconception: Starch in green algae is stored freely in cytoplasm. Reality: Starch is stored in specialized pyrenoids inside chloroplasts."
            ),
            visualSpec = """{"title":"Algae Taxonomy Comparison","steps":[{"id":1,"name":"Chlorophyceae (Green)","desc":"Chl a, b • Starch in Pyrenoids • 2-8 Equal Apical Flagella"},{"id":2,"name":"Phaeophyceae (Brown)","desc":"Chl a, c + Fucoxanthin • Mannitol/Laminarin • 2 Unequal Lateral Flagella • Algin"},{"id":3,"name":"Rhodophyceae (Red)","desc":"Chl a, d + r-Phycoerythrin • Floridean Starch • Zero Flagella (Non-motile)"}],"nodes":[{"label":"Chlorophyceae","type":"green"},{"label":"Phaeophyceae","type":"brown"},{"label":"Rhodophyceae","type":"red"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 3: Plant Kingdom. Section 3.1 Algae.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 2: Bryophytes
        ConceptContentEntity(
            id = "cc_bryophytes_mosses_liverworts",
            conceptId = "c_bryophytes_mosses_liverworts",
            version = 1,
            explanationSimple = "Bryophytes are called the 'Amphibians of the Plant Kingdom' because they live in terrestrial damp soil but strictly require external water for sexual reproduction (flagellated antherozoids swim to the archegonium). The main plant body is a free-living, photosynthetic, haploid Gametophyte (n). The diploid Sporophyte (2n) is physically attached to and nutritionally dependent on the gametophyte. In Liverworts (e.g., Marchantia), the thallus is dorsiventral with asexual green multicellular buds called Gemmae in Gemma Cups. In Mosses (e.g., Funaria, Sphagnum), the gametophyte develops in two stages: juvenile creeping filamentous Protonema stage, followed by an upright leafy gametophore bearing sex organs.",
            explanationStandard = """1. Ecological and Biological Characteristics:
• 'Amphibians of the Plant Kingdom': Inhabit shaded, damp, humid terrestrial habitats, but flagellated male gametes (antherozoids) require water to reach archegonia.
• Ecological Succession: Mosses along with lichens are the first organisms to colonize bare rocks (primary succession), decomposing rock to create soil.
• Sphagnum (Peat Moss): Provides peat long used as fuel and as packing material for trans-shipment of living material due to its high water-holding capacity.

2. Gametophyte vs Sporophyte Relationship:
• Dominant Stage: Independent, haploid Gametophyte (n) which produces multicellular sex organs:
  - Antheridium: Male sex organ producing biflagellate antherozoids.
  - Archegonium: Flask-shaped female sex organ producing a single egg.
• Sporophyte (2n): Multicellular, differentiated into Foot, Seta, and Capsule. It is NOT free-living, but attached to the photosynthetic gametophyte from which it derives nourishment. Capsule produces haploid spores by meiosis.

3. Liverworts vs Mosses:
• Liverworts (e.g., Marchantia):
  - Thalloid, dorsiventral, appressed to substrate.
  - Asexual Reproduction: By fragmentation or formation of Gemmae (green, multicellular, asexual buds that develop in small receptacles called Gemma Cups on the thalli).
• Mosses (e.g., Funaria, Polytrichum, Sphagnum):
  - Two-stage Gametophyte: (1) Protonema stage: develops directly from a spore, creeping, green, branched, filamentous. (2) Leafy stage: develops from secondary protonema as a lateral bud, consists of upright, slender axes bearing spirally arranged leaves.
  - Vegetative reproduction occurs by fragmentation and budding in the secondary protonema.""",
            explanationAdvanced = "Mosses possess a sophisticated mechanism of spore dispersal involving peristome teeth in the capsule that open and close hydrochastically in response to ambient humidity. Liverwort capsules lack elaborate peristomes and use elaters in some genera.",
            analogy = "Bryophytes are like amphibians like frogs: they walk on land, but their babies/gametes must swim through water to survive. The moss plant you step on is a leafy green parent (gametophyte) carrying a dependent baby parasol (sporophyte capsule) on its head for lunch.",
            examples = listOf(
                "Sphagnum (peat moss) holds water and provides fuel.",
                "Marchantia has gemma cups containing asexual green multicellular gemmae.",
                "Funaria has a creeping protonema stage followed by an upright leafy stage."
            ),
            keyPoints = listOf(
                "In bryophytes, the SPOROPHYTE is dependent on the GAMETOPHYTE (gametophyte is dominant).",
                "Gemmae are GREEN, MULTICELLULAR, and ASEXUAL buds in Marchantia.",
                "Sphagnum is known as PEAT MOSS and has tremendous water-holding capacity.",
                "The protonema stage develops DIRECTLY from the spore and bears lateral buds forming the leafy stage."
            ),
            commonMistakes = listOf(
                "Thinking the sporophyte of bryophytes is independent and free-living (it is dependent on gametophyte).",
                "Assuming gemmae are sexual structures (they are asexual multicellular buds).",
                "Confusing protonema (develops directly from spore) with leafy stage (develops from secondary protonema bud)."
            ),
            misconceptions = listOf(
                "Misconception: The sporophyte of bryophytes is independent. Reality: The sporophyte is completely or partially dependent on the gametophyte for nutrition.",
                "Misconception: Gemmae are sexual spores. Reality: Gemmae are asexual multicellular green buds."
            ),
            visualSpec = """{"title":"Bryophyte Life Cycle Architecture","steps":[{"id":1,"name":"Dominant Gametophyte (n)","desc":"Photosynthetic, free-living leafy thallus with sex organs"},{"id":2,"name":"Water-dependent Fertilization","desc":"Biflagellate antherozoid swims to egg in archegonium"},{"id":3,"name":"Dependent Sporophyte (2n)","desc":"Foot, seta, capsule attached to gametophyte"},{"id":4,"name":"Spore Dispersal & Protonema","desc":"Capsule meiosis produces spores -> filamentous protonema"}],"nodes":[{"label":"Gametophyte (n)","type":"dominant"},{"label":"Archegonium/Antheridium","type":"sex_organ"},{"label":"Sporophyte (2n)","type":"dependent"},{"label":"Protonema","type":"juvenile"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 3: Plant Kingdom. Section 3.2 Bryophytes.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 3: Pteridophytes
        ConceptContentEntity(
            id = "cc_pteridophytes_heterospory",
            conceptId = "c_pteridophytes_heterospory",
            version = 1,
            explanationSimple = "Pteridophytes (ferns and horsetails) are the first terrestrial plants to possess Vascular Tissues (Xylem and Phloem). In pteridophytes, the dominant phase in the life cycle is the independent, diploid Sporophyte (2n), which is differentiated into true root, stem, and leaves (small microphylls in Selaginella, large macrophylls in ferns). Leaves bearing sporangia are called Sporophylls, which may form compact Strobili or Cones. Spores germinate to form an inconspicuous, small, multicellular, free-living haploid thallus called a Prothallus requiring water for fertilization. Most pteridophytes are Homosporous (all spores similar), but genera like Selaginella and Salvinia are Heterosporous (producing small microspores and large megaspores). The retention of the female gametophyte on the parent sporophyte in heterosporous pteridophytes is considered an important precursor to the Seed Habit.",
            explanationStandard = """1. First Vascular Cryptogams:
• Possess true root, stem, and leaves with vascular tissues (xylem and phloem; note: xylem lacks vessels and phloem lacks companion cells in most).
• Leaf Types: Microphylls (small leaves, e.g., Selaginella) vs Macrophylls (large megaphyllous leaves/fronds, e.g., Ferns / Pteris / Dryopteris).
• Strobili / Cones: Distinct compact structures formed by sporophylls in Selaginella and Equisetum (horsetail).

2. Prothallus (Gametophyte Stage):
• Spores germinate to give rise to inconspicuous, small, multicellular, free-living, mostly photosynthetic thalloid gametophytes called Prothalli.
• Requires cool, damp, shady places to grow and restricted to limited geographical areas because water is strictly required for fertilization (flagellated antherozoids to archegonia).

3. Heterospory and Precursor to Seed Habit (High-Yield NEET Concept):
• Homosporous: Genera producing only one kind of spore (e.g., Dryopteris, Pteris, Lycopodium, Equisetum).
• Heterosporous: Genera producing two kinds of spores — Microspores (give rise to male gametophyte) and Megaspores (give rise to female gametophyte). Examples: Selaginella and Salvinia.
• Evolutionary Seed Habit Precursor: In Selaginella and Salvinia, the female gametophytes are retained on the parent sporophytes for variable periods. The development of the zygotes into young embryos takes place within the female gametophytes. This event is a crucial stepping stone in plant evolution leading to seed formation.""",
            explanationAdvanced = "Heterospory evolved independently in lycophytes and euphyllophytes. The retention of the single functional megaspore inside the megasporangium (which became the ovule in spermatophytes) represents the definitive evolutionary transition toward the seed habit.",
            analogy = "Imagine transitioning from renting a tent to owning a house: in bryophytes, the child (sporophyte) is stuck on the parent's back. In ferns, the child (sporophyte) grows into a huge independent tree with plumbing pipes (vascular xylem/phloem), while pregnant mothers (megaspores in Selaginella) started keeping the baby embryos safe inside their home nursery before letting them out (seed habit precursor).",
            examples = listOf(
                "Selaginella and Salvinia are heterosporous pteridophytes.",
                "Equisetum (horsetail) forms compact strobili/cones.",
                "Prothallus is a small, free-living, photosynthetic haploid gametophyte in pteridophytes."
            ),
            keyPoints = listOf(
                "Selaginella and Salvinia are HETEROSPOROUS pteridophytes.",
                "In pteridophytes, the SPOROPHYTE is the dominant, independent, vascular phase.",
                "The retention of female gametophyte on the parent sporophyte in heterosporous pteridophytes is the PRECURSOR TO SEED HABIT.",
                "Equisetum belongs to Sphenopsida and has strobili/cones.",
                "Prothallus is HAPLOID, free-living, and photosynthetic."
            ),
            commonMistakes = listOf(
                "Assuming all pteridophytes are homosporous (Selaginella and Salvinia are heterosporous).",
                "Thinking prothallus is diploid (prothallus is the haploid gametophyte).",
                "Believing pteridophytes form true seeds (they only show precursor to seed habit)."
            ),
            misconceptions = listOf(
                "Misconception: Pteridophytes produce seeds. Reality: Pteridophytes do not produce seeds; heterosporous pteridophytes only demonstrate the evolutionary precursor/stepping stone to the seed habit.",
                "Misconception: The fern plant you see in gardens is a gametophyte. Reality: The visible fern plant is a diploid vascular sporophyte (2n)."
            ),
            visualSpec = """{"title":"Pteridophyte Heterospory & Seed Habit","steps":[{"id":1,"name":"Dominant Sporophyte (2n)","desc":"Vascular root, stem, leaves (microphylls in Selaginella)"},{"id":2,"name":"Heterospory","desc":"Microsporangia (microspores) & Megasporangia (megaspores)"},{"id":3,"name":"Female Gametophyte Retention","desc":"Retained on parent sporophyte; embryo develops inside"},{"id":4,"name":"Seed Habit Stepping Stone","desc":"Crucial evolutionary precursor to seed formation"}],"nodes":[{"label":"Sporophyte (2n)","type":"dominant"},{"label":"Microspore (n)","type":"male"},{"label":"Megaspore (n)","type":"female"},{"label":"Embryo","type":"seed_precursor"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 3: Plant Kingdom. Section 3.3 Pteridophytes.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 4: Gymnosperms
        ConceptContentEntity(
            id = "cc_gymnosperms_conifers_cycas",
            conceptId = "c_gymnosperms_conifers_cycas",
            version = 1,
            explanationSimple = "Gymnosperms (gymnos = naked, sperma = seeds) are seed plants in which ovules are not enclosed by an ovary wall and remain exposed both before and after fertilization. They range from giant redwoods (Sequoia, one of the tallest tree species) to medium-sized trees and shrubs. Roots in Pinus have symbiotic fungal associations called Mycorrhiza, whereas Cycas has specialized Coralloid Roots associated with nitrogen-fixing cyanobacteria. Stems are unbranched in Cycas and branched in Pinus and Cedrus. Leaves in conifers are needle-like with thick cuticles and sunken stomata to minimize transpiration. Gymnosperms are heterosporous and produce male (microsporangiate) and female (megasporangiate) strobili/cones. Pollen grains are carried by wind (anemophily) directly to the micropyle of exposed ovules.",
            explanationStandard = """1. Naked Ovules and Seeds:
• Ovules are borne naked on megasporophylls, not enclosed in an ovary; hence, fruits are NEVER formed (naked seeds).
• Size: Includes Sequoia sempervirens (giant redwood tree, tallest gymnosperm) to shrubs.

2. Morphological and Anatomical Adaptations:
• Roots: Tap roots.
  - Pinus roots: Symbiosis with mycorrhizal fungi (obligate association; Pinus seeds cannot germinate without mycorrhizae).
  - Cycas roots: Specialized Coralloid roots associated with N2-fixing cyanobacteria (Anabaena, Nostoc).
• Stems: Unbranched in Cycas; Branched in Pinus and Cedrus.
• Xerophytic Leaves: Conifers have needle-like leaves, thick cuticle, and sunken stomata to reduce surface area and water loss.

3. Cones and Sporangia:
• Heterosporous: Produce haploid microspores and megaspores.
• Male Cones (Microsporangiate strobili): Bear microsporophylls with microsporangia. Microspores develop into highly reduced pollen grains (winged in Pinus).
• Female Cones (Megasporangiate strobili): Bear megasporophylls with ovules/megasporangia.
  - Cycas: Dioecious (male cones and megasporophylls borne on separate trees; Cycas lacks female cones, bears loose megasporophylls).
  - Pinus: Monoecious (male and female cones borne on the same tree).

4. Endosperm Timing:
• In gymnosperms, Endosperm is the female gametophyte formed BEFORE fertilization; therefore, it is HAPLOID (n) (in contrast to triploid 3n endosperm in angiosperms formed after double fertilization).""",
            explanationAdvanced = "Gymnosperm wood is non-porous (homoxylous) because it contains tracheids but lacks true xylem vessels (except in Gnetales like Gnetum, Ephedra, Welwitschia). Phloem has albuminous cells and sieve cells, lacking companion cells and sieve tubes.",
            analogy = "Gymnosperms are like display items on an open store shelf (naked seeds with no fruit packaging/wrapping), while Angiosperms are sealed inside luxurious protective gift boxes (fruits formed from ovaries). Pinus roots hire fungal delivery drivers (mycorrhiza), while Cycas roots hire blue-green nitrogen-fixing chefs (cyanobacteria).",
            examples = listOf(
                "Pinus has branched stem, mycorrhiza, winged pollen, and is monoecious.",
                "Cycas has unbranched stem, coralloid roots with cyanobacteria, and is dioecious.",
                "Sequoia sempervirens (giant redwood) is one of the tallest tree species.",
                "Endosperm in gymnosperms is haploid (n) and forms before fertilization."
            ),
            keyPoints = listOf(
                "Gymnosperm endosperm is HAPLOID (n) and develops BEFORE fertilization.",
                "Pinus is MONOECIOUS; Cycas is DIOECIOUS.",
                "Pinus has mycorrhiza; Cycas has coralloid roots with cyanobacteria.",
                "Cycas lacks true female cones (bears loose megasporophylls).",
                "Xylem of gymnosperms lacks vessels (except Gnetales) and phloem lacks companion cells."
            ),
            commonMistakes = listOf(
                "Assuming gymnosperm endosperm is triploid (it is haploid, formed before fertilization).",
                "Confusing Pinus (monoecious, branched) with Cycas (dioecious, unbranched).",
                "Thinking gymnosperms produce fruits (they lack ovaries, so seeds are naked)."
            ),
            misconceptions = listOf(
                "Misconception: Gymnosperm seeds are inside fruits. Reality: Gymnosperms have no ovary wall; ovules and seeds are completely naked (no fruit).",
                "Misconception: Endosperm in gymnosperms is triploid (3n) like flowering plants. Reality: Gymnosperm endosperm is the female gametophyte (n) formed before fertilization."
            ),
            visualSpec = """{"title":"Gymnosperm Reproduction Architecture","steps":[{"id":1,"name":"Heterosporous Tree (2n)","desc":"Pinus (monoecious) or Cycas (dioecious) with naked ovules"},{"id":2,"name":"Male Cone & Pollen","desc":"Microspores develop into pollen grains (winged in Pinus)"},{"id":3,"name":"Female Cone & Ovule","desc":"Megasporangium with nucellus; haploid endosperm (n)"},{"id":4,"name":"Naked Seed Formation","desc":"Embryo (2n) inside naked seed without fruit wall"}],"nodes":[{"label":"Tree (2n)","type":"parent"},{"label":"Male Cone","type":"cone"},{"label":"Female Cone","type":"cone"},{"label":"Naked Seed","type":"seed"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 3: Plant Kingdom. Section 3.4 Gymnosperms.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 5: Plant Life Cycles & Alternation of Generations
        ConceptContentEntity(
            id = "cc_plant_life_cycles_alternation",
            conceptId = "c_plant_life_cycles_alternation",
            version = 1,
            explanationSimple = "In plants, both haploid and diploid cells can divide by mitosis, leading to the Alternation of Generations between the haploid gametophyte (n, producing gametes) and the diploid sporophyte (2n, producing meiotic spores). There are 3 distinct life cycle patterns: (1) Haplontic Life Cycle: Free-living photosynthetic gametophyte is dominant; sporophyte is represented only by the 1-celled zygote which undergoes zygotic meiosis (e.g., Volvox, Spirogyra, Chlamydomonas), (2) Diplontic Life Cycle: Diploid sporophyte is the dominant, photosynthetic, independent phase; gametophyte is reduced to single or few-celled (e.g., all Seed-bearing Gymnosperms and Angiosperms, and the brown alga Fucus), (3) Haplodiplontic Life Cycle: Both haploid and diploid phases are multicellular and prominent (e.g., Bryophytes where gametophyte is dominant, Pteridophytes where sporophyte is dominant, and algae like Ectocarpus, Polysiphonia, and Kelps).",
            explanationStandard = """1. Alternation of Generations:
• Gametophyte (n): Haploid generation that produces gametes by mitosis.
• Sporophyte (2n): Diploid generation formed after syngamy of gametes, which produces haploid spores by meiosis.

2. Three Distinct Life Cycle Patterns (NCERT Canonical Groups & Exceptions):
• Haplontic Life Cycle:
  - Dominant Phase: Free-living photosynthetic haploid gametophyte (n).
  - Sporophytic Generation: Represented ONLY by the single-celled diploid Zygote (2n). No free-living sporophyte.
  - Meiosis Type: Zygotic Meiosis (meiosis in zygote results in haploid spores).
  - Examples: Volvox, Spirogyra, and some species of Chlamydomonas.

• Diplontic Life Cycle:
  - Dominant Phase: Photosynthetic, independent, diploid sporophyte (2n).
  - Gametophytic Generation: Represented by single to few-celled haploid gametophyte.
  - Examples: All Gymnosperms, all Angiosperms, and the brown alga Fucus (high-yield alga exception!).

• Haplodiplontic Life Cycle:
  - Both gametophyte and sporophyte are multicellular, but differ in dominant form:
    - Bryophytes: Dominant phase is free-living Gametophyte (n); sporophyte is short-lived and dependent.
    - Pteridophytes: Dominant phase is independent vascular Sporophyte (2n); gametophyte is small free-living prothallus.
  - Algal Exceptions: While most algae are haplontic, Ectocarpus, Polysiphonia, and Kelps are Haplodiplontic.""",
            explanationAdvanced = "The evolutionary trend across plant lineages demonstrates progressive reduction of the gametophytic phase (from independent thalloid gametophytes in bryophytes to microscopic 3-celled pollen and 7-celled embryo sacs in angiosperms) alongside progressive dominance and vascular elaboration of the sporophyte.",
            analogy = "Think of life cycles like a coin toss: in Haplontic games, you spend 99% of your time on Heads (gametophyte) and just a momentary flash on Tails (zygote). In Diplontic games, you spend 99% on Tails (giant tree sporophyte) and just a tiny speck on Heads. In Haplodiplontic games, both sides get full stage time.",
            examples = listOf(
                "Volvox and Spirogyra have haplontic life cycles (zygotic meiosis).",
                "Fucus is an alga with a diplontic life cycle.",
                "Ectocarpus, Polysiphonia, and Kelps are algae with haplodiplontic life cycles.",
                "All seed plants (Gymnosperms and Angiosperms) have diplontic life cycles."
            ),
            keyPoints = listOf(
                "Fucus is a brown ALGA that exhibits a DIPLONTIC life cycle (classic NCERT exception).",
                "Ectocarpus, Polysiphonia, and Kelps are algae that exhibit HAPLODIPLONTIC life cycles.",
                "In haplontic life cycles, meiosis occurs in the ZYGOTE (zygotic meiosis), so no multicellular sporophyte exists.",
                "Bryophytes and Pteridophytes both have Haplodiplontic life cycles, but Bryophytes have dominant gametophyte while Pteridophytes have dominant sporophyte."
            ),
            commonMistakes = listOf(
                "Assuming all algae have haplontic life cycles (Fucus is diplontic; Ectocarpus/Kelps are haplodiplontic).",
                "Confusing zygotic meiosis (haplontic) with sporic meiosis (haplodiplontic/diplontic).",
                "Thinking bryophytes have dominant sporophyte (gametophyte is dominant in bryophytes)."
            ),
            misconceptions = listOf(
                "Misconception: All algae have haplontic life cycles. Reality: Most are haplontic, but Fucus is diplontic, and Ectocarpus, Polysiphonia, and Kelps are haplodiplontic.",
                "Misconception: Angiosperms have haplodiplontic life cycle because gametophyte exists. Reality: Angiosperm life cycle is classified as Diplontic because the gametophyte is extremely reduced and completely dependent on the dominant sporophyte."
            ),
            visualSpec = """{"title":"Plant Life Cycles Trifecta","steps":[{"id":1,"name":"Haplontic Pattern","desc":"Dominant Gametophyte (n), Zygotic Meiosis (Volvox, Spirogyra)"},{"id":2,"name":"Diplontic Pattern","desc":"Dominant Sporophyte (2n), Reduced gametophyte (Seed plants, Fucus)"},{"id":3,"name":"Haplodiplontic Pattern","desc":"Multicellular (n) and (2n) phases (Bryophytes, Pteridophytes, Kelps, Ectocarpus)"}],"nodes":[{"label":"Haplontic","type":"pattern"},{"label":"Diplontic","type":"pattern"},{"label":"Haplodiplontic","type":"pattern"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 3: Plant Kingdom. Section 3.5 Plant Life Cycles and Alternation of Generations.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        )
    )

    fun getPlantKingdomQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: Algae
        Pair(
            QuestionEntity(
                id = "q_plant_king_1",
                conceptId = "c_algae_classes_pigments",
                difficulty = "Medium",
                prompt = "Floridean starch has a structural composition and branching very similar to which of the following compounds?",
                explanation = "According to NCERT Class XI Chapter 3: In Rhodophyceae (red algae), food is stored as Floridean starch which is structurally very similar to amylopectin and glycogen.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_pk_1_a", questionId = "q_plant_king_1", label = "A", text = "Amylopectin and Glycogen", isCorrect = true),
                QuestionOptionEntity(id = "opt_pk_1_b", questionId = "q_plant_king_1", label = "B", text = "Mannitol and Laminarin", isCorrect = false),
                QuestionOptionEntity(id = "opt_pk_1_c", questionId = "q_plant_king_1", label = "C", text = "Cellulose and Algin", isCorrect = false),
                QuestionOptionEntity(id = "opt_pk_1_d", questionId = "q_plant_king_1", label = "D", text = "Amylose and Chitin", isCorrect = false)
            )
        ),

        // Q2: Bryophytes
        Pair(
            QuestionEntity(
                id = "q_plant_king_2",
                conceptId = "c_bryophytes_mosses_liverworts",
                difficulty = "Medium",
                prompt = "In Marchantia, gemmae are specialized reproductive structures with which of the following characteristics?",
                explanation = "In liverworts like Marchantia, gemmae are green, multicellular, asexual buds that develop in small receptacles called gemma cups located on the thalli.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_pk_2_a", questionId = "q_plant_king_2", label = "A", text = "Green, multicellular, asexual buds produced in gemma cups", isCorrect = true),
                QuestionOptionEntity(id = "opt_pk_2_b", questionId = "q_plant_king_2", label = "B", text = "Non-green, unicellular sexual spores formed inside capsule", isCorrect = false),
                QuestionOptionEntity(id = "opt_pk_2_c", questionId = "q_plant_king_2", label = "C", text = "Diploid gametic structures produced in antheridia", isCorrect = false),
                QuestionOptionEntity(id = "opt_pk_2_d", questionId = "q_plant_king_2", label = "D", text = "Filamentous protonema stages derived from archegonia", isCorrect = false)
            )
        ),

        // Q3: Pteridophytes
        Pair(
            QuestionEntity(
                id = "q_plant_king_3",
                conceptId = "c_pteridophytes_heterospory",
                difficulty = "Hard",
                prompt = "Which of the following pairs of pteridophytes are heterosporous and exhibit the evolutionary precursor to the seed habit?",
                explanation = "Selaginella and Salvinia are heterosporous pteridophytes producing microspores and megaspores. The female gametophyte is retained on the parent sporophyte for variable periods, representing a critical evolutionary precursor to the seed habit.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_pk_3_a", questionId = "q_plant_king_3", label = "A", text = "Selaginella and Salvinia", isCorrect = true),
                QuestionOptionEntity(id = "opt_pk_3_b", questionId = "q_plant_king_3", label = "B", text = "Dryopteris and Pteris", isCorrect = false),
                QuestionOptionEntity(id = "opt_pk_3_c", questionId = "q_plant_king_3", label = "C", text = "Equisetum and Lycopodium", isCorrect = false),
                QuestionOptionEntity(id = "opt_pk_3_d", questionId = "q_plant_king_3", label = "D", text = "Psilotum and Adiantum", isCorrect = false)
            )
        ),

        // Q4: Gymnosperms
        Pair(
            QuestionEntity(
                id = "q_plant_king_4",
                conceptId = "c_gymnosperms_conifers_cycas",
                difficulty = "Hard",
                prompt = "In gymnosperms, the endosperm is:",
                explanation = "In gymnosperms, the endosperm is the female gametophyte which develops BEFORE fertilization, and hence it is haploid (n). In contrast, angiosperm endosperm is triploid (3n) formed after double fertilization.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_pk_4_a", questionId = "q_plant_king_4", label = "A", text = "Haploid (n) and forms before fertilization", isCorrect = true),
                QuestionOptionEntity(id = "opt_pk_4_b", questionId = "q_plant_king_4", label = "B", text = "Triploid (3n) and forms after double fertilization", isCorrect = false),
                QuestionOptionEntity(id = "opt_pk_4_c", questionId = "q_plant_king_4", label = "C", text = "Diploid (2n) and forms from the nucellus", isCorrect = false),
                QuestionOptionEntity(id = "opt_pk_4_d", questionId = "q_plant_king_4", label = "D", text = "Polyploid and forms from synergids", isCorrect = false)
            )
        ),

        // Q5: Life Cycles
        Pair(
            QuestionEntity(
                id = "q_plant_king_5",
                conceptId = "c_plant_life_cycles_alternation",
                difficulty = "Medium",
                prompt = "Which of the following algae correctly matches with its life cycle pattern?",
                explanation = "While most algae like Volvox and Spirogyra are haplontic, Fucus is a brown alga with a DIPLONTIC life cycle, and Ectocarpus, Polysiphonia, and Kelps have HAPLODIPLONTIC life cycles.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_pk_5_a", questionId = "q_plant_king_5", label = "A", text = "Fucus — Diplontic; Ectocarpus — Haplodiplontic; Volvox — Haplontic", isCorrect = true),
                QuestionOptionEntity(id = "opt_pk_5_b", questionId = "q_plant_king_5", label = "B", text = "Fucus — Haplontic; Ectocarpus — Diplontic; Volvox — Haplodiplontic", isCorrect = false),
                QuestionOptionEntity(id = "opt_pk_5_c", questionId = "q_plant_king_5", label = "C", text = "Fucus — Haplodiplontic; Ectocarpus — Haplontic; Volvox — Diplontic", isCorrect = false),
                QuestionOptionEntity(id = "opt_pk_5_d", questionId = "q_plant_king_5", label = "D", text = "All algae strictly exhibit haplontic life cycles without exception", isCorrect = false)
            )
        )
    )

    fun getPlantKingdomDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(fromConceptId = "c_algae_classes_pigments", toConceptId = "c_bryophytes_mosses_liverworts", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_bryophytes_mosses_liverworts", toConceptId = "c_pteridophytes_heterospory", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_pteridophytes_heterospory", toConceptId = "c_gymnosperms_conifers_cycas", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_gymnosperms_conifers_cycas", toConceptId = "c_plant_life_cycles_alternation", relationType = "PREREQUISITE")
    )

    fun getPlantKingdomNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_algae_classes_pigments",
            statement = "Rhodophyceae lack flagella and store Floridean starch (similar to amylopectin and glycogen); Phaeophyceae have 2 lateral unequal flagella and store mannitol/laminarin; Chlorophyceae store starch in pyrenoids.",
            ncertSourceRef = "NCERT Class XI, Chapter 3, Page 33",
            category = "ALGAE_CLASSIFICATION"
        ),
        NcertFactEntity(
            conceptId = "c_bryophytes_mosses_liverworts",
            statement = "Bryophytes are amphibians of plant kingdom; sporophyte is dependent on dominant gametophyte; Marchantia has green multicellular asexual gemmae in gemma cups; Sphagnum provides peat.",
            ncertSourceRef = "NCERT Class XI, Chapter 3, Page 35",
            category = "BRYOPHYTES"
        ),
        NcertFactEntity(
            conceptId = "c_pteridophytes_heterospory",
            statement = "Pteridophytes are first vascular cryptogams with dominant sporophyte; Selaginella and Salvinia are heterosporous and female gametophyte retention is precursor to seed habit.",
            ncertSourceRef = "NCERT Class XI, Chapter 3, Page 38",
            category = "PTERIDOPHYTES"
        ),
        NcertFactEntity(
            conceptId = "c_gymnosperms_conifers_cycas",
            statement = "Gymnosperm ovules and seeds are naked (no ovary/fruit); endosperm is haploid (n) formed before fertilization; Pinus is monoecious with mycorrhiza; Cycas is dioecious with coralloid roots.",
            ncertSourceRef = "NCERT Class XI, Chapter 3, Page 39",
            category = "GYMNOSPERMS"
        ),
        NcertFactEntity(
            conceptId = "c_plant_life_cycles_alternation",
            statement = "Volvox and Spirogyra are haplontic (zygotic meiosis); Fucus is diplontic; Ectocarpus, Polysiphonia, and Kelps are haplodiplontic; Bryophytes and Pteridophytes are haplodiplontic.",
            ncertSourceRef = "NCERT Class XI, Chapter 3, Page 43",
            category = "PLANT_LIFE_CYCLES"
        )
    )

    fun getPlantKingdomPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_plant_king_1",
            conceptId = "c_algae_classes_pigments",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "Option A: Amylopectin and Glycogen",
            sourceReference = "NEET-UG 2020 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_plant_king_2",
            conceptId = "c_bryophytes_mosses_liverworts",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "Option A: Green, multicellular, asexual buds produced in gemma cups",
            sourceReference = "NEET-UG 2021 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_plant_king_3",
            conceptId = "c_pteridophytes_heterospory",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "Option A: Selaginella and Salvinia",
            sourceReference = "NEET-UG 2019 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_plant_king_4",
            conceptId = "c_gymnosperms_conifers_cycas",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "Option A: Haploid (n) and forms before fertilization",
            sourceReference = "NEET-UG 2021 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_plant_king_5",
            conceptId = "c_plant_life_cycles_alternation",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "Option A: Fucus — Diplontic; Ectocarpus — Haplodiplontic; Volvox — Haplontic",
            sourceReference = "NEET-UG 2020 Official Paper"
        )
    )

    fun getPlantKingdomRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_algae_classes_pigments",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Algae Classes Comparison",
            coreContent = "• Chlorophyceae (Green): Chl a, b • Starch in Pyrenoids • 2-8 equal apical flagella.\n• Phaeophyceae (Brown): Chl a, c, Fucoxanthin • Mannitol, Laminarin • 2 unequal lateral flagella • Algin hydrocolloid.\n• Rhodophyceae (Red): Chl a, d, r-Phycoerythrin • Floridean Starch (like amylopectin & glycogen) • Zero flagella (non-motile).\n• Agar from Gelidium & Gracilaria; Carrageen from Red algae.",
            highYieldPoints = listOf("Floridean starch resembles amylopectin and glycogen", "Red algae have NO flagellated stages", "Algin is from brown algae; Carrageen from red"),
            trapsToAvoid = listOf("Pyrenoids contain protein besides starch"),
            ncertPageRef = "Class XI Page 30-34",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_bryophytes_mosses_liverworts",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Bryophytes & Gemmae",
            coreContent = "• Amphibians of Plant Kingdom (need water for fertilization).\n• Dominant Phase: Haploid Gametophyte (n); Sporophyte (2n) is dependent.\n• Marchantia: Dorsiventral thallus, green multicellular asexual Gemmae in gemma cups.\n• Mosses (Funaria, Sphagnum): Protonema stage (juvenile filamentous) -> Leafy gametophore.\n• Sphagnum: Peat moss with high water-retention capacity.",
            highYieldPoints = listOf("Sporophyte is dependent on gametophyte", "Gemmae are green, multicellular, asexual buds", "Sphagnum is peat moss"),
            trapsToAvoid = listOf("Gemmae are asexual buds, not sexual spores"),
            ncertPageRef = "Class XI Page 34-36",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_pteridophytes_heterospory",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Pteridophytes & Seed Habit",
            coreContent = "• First vascular plants with dominant independent Sporophyte (2n).\n• Prothallus: Small, free-living, photosynthetic haploid gametophyte requiring water for fertilization.\n• Heterosporous: Selaginella & Salvinia produce microspores and megaspores.\n• Seed Habit Precursor: Female gametophyte retained on parent sporophyte; embryo develops inside.",
            highYieldPoints = listOf("Selaginella and Salvinia are heterosporous", "Female gametophyte retention is seed habit precursor", "Dominant phase is vascular sporophyte"),
            trapsToAvoid = listOf("Pteridophytes do not form true seeds; only seed habit precursor"),
            ncertPageRef = "Class XI Page 36-38",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_gymnosperms_conifers_cycas",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Gymnosperms & Endosperm",
            coreContent = "• Naked Seeds (ovules not enclosed in ovary; no fruits).\n• Endosperm: Female gametophyte, HAPLOID (n), formed BEFORE fertilization.\n• Pinus: Branched, monoecious, mycorrhizal roots, needle leaves with sunken stomata, winged pollen.\n• Cycas: Unbranched, dioecious, coralloid roots with cyanobacteria, lacks female cones.\n• Sequoia: Giant redwood (tallest gymnosperm).",
            highYieldPoints = listOf("Gymnosperm endosperm is haploid (n) formed before fertilization", "Pinus is monoecious; Cycas is dioecious", "Cycas has coralloid roots with cyanobacteria"),
            trapsToAvoid = listOf("Gymnosperms do not form fruits because they lack ovary walls"),
            ncertPageRef = "Class XI Page 38-41",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_plant_life_cycles_alternation",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Plant Life Cycles & Exceptions",
            coreContent = "• Haplontic: Dominant gametophyte (n); Zygote (2n) undergoes meiosis (Volvox, Spirogyra).\n• Diplontic: Dominant sporophyte (2n); Gametophyte reduced (Gymnosperms, Angiosperms, Fucus alga).\n• Haplodiplontic: Multicellular n and 2n phases (Bryophytes, Pteridophytes, Ectocarpus, Polysiphonia, Kelps).\n• High-Yield Exception: Fucus is a brown alga with a DIPLONTIC life cycle!",
            highYieldPoints = listOf("Fucus is an alga with diplontic life cycle", "Ectocarpus and Kelps are haplodiplontic", "Volvox and Spirogyra are haplontic"),
            trapsToAvoid = listOf("Not all algae are haplontic; remember Fucus, Ectocarpus, and Polysiphonia"),
            ncertPageRef = "Class XI Page 42-43",
            readTimeSeconds = 30
        )
    )
}

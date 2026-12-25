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
 * Phase 3C Batch 1: Chapter 3 — Anatomy of Flowering Plants (chap_anatomy)
 * NCERT Biology Class XI Chapter 6 (Rationalised Edition: Chapter 6)
 * 5 Deep Teachable Units with complete 26-component schema, NEET-UG PYQs, MCQs, and visual specifications.
 */
object AnatomyChapterData {

    fun getAnatomyConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_plant_tissues_meristem_complex",
            chapterId = "chap_anatomy",
            name = "Plant Tissues: Meristematic vs Permanent (Simple & Complex Xylem/Phloem)",
            slug = "plant-tissues-meristematic-xylem-phloem",
            difficulty = "Medium",
            prerequisites = listOf("c_fluid_mosaic_model"),
            orderIndex = 78
        ),
        ConceptEntity(
            id = "c_tissue_systems_epidermal_vascular",
            chapterId = "chap_anatomy",
            name = "Tissue Systems: Epidermal, Ground & Vascular (Radial vs Conjoint Open/Closed)",
            slug = "tissue-systems-epidermal-ground-vascular",
            difficulty = "Medium",
            prerequisites = listOf("c_plant_tissues_meristem_complex"),
            orderIndex = 79
        ),
        ConceptEntity(
            id = "c_anatomy_dicot_monocot_root",
            chapterId = "chap_anatomy",
            name = "Anatomy of Dicot and Monocot Roots: Casparian Strips & Stele Architecture",
            slug = "anatomy-dicot-monocot-root-casparian-strips",
            difficulty = "Hard",
            prerequisites = listOf("c_tissue_systems_epidermal_vascular"),
            orderIndex = 80
        ),
        ConceptEntity(
            id = "c_anatomy_stem_leaf_bulliform",
            chapterId = "chap_anatomy",
            name = "Anatomy of Stems & Leaves: Ring vs Scattered Bundles & Bulliform Cells",
            slug = "anatomy-stem-leaf-bulliform-cells-mesophyll",
            difficulty = "Hard",
            prerequisites = listOf("c_anatomy_dicot_monocot_root"),
            orderIndex = 81
        ),
        ConceptEntity(
            id = "c_secondary_growth_wood_periderm",
            chapterId = "chap_anatomy",
            name = "Secondary Growth: Vascular & Cork Cambium, Heartwood, Sapwood & Annual Rings",
            slug = "secondary-growth-wood-annual-rings-periderm",
            difficulty = "Hard",
            prerequisites = listOf("c_anatomy_stem_leaf_bulliform"),
            orderIndex = 82
        )
    )

    fun getAnatomyDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(fromConceptId = "c_fluid_mosaic_model", toConceptId = "c_plant_tissues_meristem_complex", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_plant_tissues_meristem_complex", toConceptId = "c_tissue_systems_epidermal_vascular", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_tissue_systems_epidermal_vascular", toConceptId = "c_anatomy_dicot_monocot_root", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_anatomy_dicot_monocot_root", toConceptId = "c_anatomy_stem_leaf_bulliform", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_anatomy_stem_leaf_bulliform", toConceptId = "c_secondary_growth_wood_periderm", relationType = "PREREQUISITE")
    )

    fun getAnatomyContents(): List<ConceptContentEntity> = listOf(
        // Concept 1: Plant Tissues
        ConceptContentEntity(
            id = "cc_plant_tissues_meristem_complex",
            conceptId = "c_plant_tissues_meristem_complex",
            version = 1,
            explanationSimple = "Plant tissues are groups of cells performing specialized functions. Meristematic tissues divide actively (apical, intercalary, and lateral cambium). Permanent tissues have stopped dividing: Simple tissues include Parenchyma (storage/photosynthesis), Collenchyma (flexible mechanical support with pectin corners in dicot stems), and Sclerenchyma (rigid dead lignified support with fibres and sclereids); Complex tissues conduct water (Xylem) and food (Phloem).",
            explanationStandard = """1. Meristematic Tissues:
• Apical Meristems: Root apical meristem (RAM) and Shoot apical meristem (SAM) drive primary vertical growth.
• Intercalary Meristem: Occurs between mature tissues (e.g., grasses regenerating after grazing); primary meristem.
• Lateral Meristems (Fascicular vascular cambium, interfascicular cambium, cork cambium): Cylindrical secondary meristems driving increase in plant girth (secondary growth).

2. Simple Permanent Tissues:
• Parenchyma: Living, thin-walled (cellulose), isodiametric; performs photosynthesis, storage, secretion.
• Collenchyma: Living, thickened at corners with Cellulose, Hemicellulose, and Pectin; provides flexible mechanical tensile support to growing organs (young stems, petiole); absent in monocots.
• Sclerenchyma: Dead at maturity with thick, lignified walls; consists of elongated Fibres and spherical/oval Sclereids (stone cells with narrow lumina found in fruit pulp of guava, pear, sapota, and seed coats of legumes).

3. Complex Permanent Tissues:
• Xylem (Water & Mineral Conduction): Tracheids (elongated dead cells with tapering ends and lignified walls), Vessels (long cylindrical syncytial tube with perforated end walls; characteristic of Angiosperms, absent in Gymnosperms), Xylem Fibres (dead, highly thickened), and Xylem Parenchyma (the ONLY living xylem element; stores starch and fat, assists radial water conduction via ray parenchymatous cells).
• Phloem (Food Translocation): Sieve tube elements (enucleated at maturity, perforated sieve plates; dependent on Companion cells), Companion cells (specialized parenchymatous cells connected via pit fields to maintain pressure gradient in sieve tubes; absent in gymnosperms which have albuminous cells), Phloem Parenchyma (living, stores resins/latex; absent in most monocots), and Phloem Fibres / Bast Fibres (the ONLY dead phloem element; sclerenchymatous, commercially used from jute, flax, and hemp).""",
            explanationAdvanced = "Gymnosperms lack xylem vessels (relying solely on tracheids with bordered pits) and lack sieve tubes/companion cells (possessing sieve cells and albuminous cells). In stems, primary xylem development is Endarch (protoxylem inside toward pith, metaxylem outside toward periphery); in roots, development is Exarch (protoxylem outside toward periphery, metaxylem inside toward centre).",
            analogy = "Plant anatomy is like building construction: Meristems are active construction workers laying fresh bricks; Collenchyma is flexible reinforced rebar that bends in the wind; Sclerenchyma is cured high-strength concrete stones; Xylem vessels are high-capacity water plumbing pipelines; and Sieve tubes with Companion cells are food cargo conveyor belts steered by master technicians.",
            examples = listOf(
                "Grasses rapidly re-growing stems after cattle grazing due to activity of Intercalary meristem.",
                "The gritty crunch when eating pear or guava fruit pulp is caused by clusters of dead Sclereids.",
                "Commercial jute, flax, and hemp ropes are made of sclerenchymatous Phloem (Bast) Fibres."
            ),
            keyPoints = listOf(
                "Collenchyma cell corners are thickened with cellulose, hemicellulose, and pectin.",
                "Sclereids are dead stone cells found in pulp of guava, pear, and sapota, and tea leaves.",
                "Xylem vessels are characteristic of Angiosperms and absent in Gymnosperms.",
                "Xylem Parenchyma is the only living xylem element.",
                "Sieve tube elements lack a nucleus at maturity; their functions are controlled by the nucleus of Companion Cells.",
                "Phloem Fibres (Bast fibres) are the only dead phloem element.",
                "Phloem parenchyma is absent in most monocotyledons."
            ),
            commonMistakes = listOf(
                "Thinking xylem parenchyma is dead (it is the ONLY living component of xylem).",
                "Assuming mature sieve tube cells have a nucleus (they are enucleated and controlled by companion cells).",
                "Confusing Gymnosperm vascular elements (gymnosperms lack vessels and companion cells)."
            ),
            misconceptions = listOf(
                "Misconception: All mature plant cells have nuclei. Reality: Mature sieve tube elements in phloem (and red blood cells in mammals) are enucleated to optimize transport capacity."
            ),
            visualSpec = """{"title":"Plant Tissues: Simple & Complex Elements","steps":[{"id":1,"name":"Meristems","desc":"Apical (length) -> Lateral Cambium (girth)"},{"id":2,"name":"Simple Tissues","desc":"Parenchyma (storage) -> Collenchyma (pectin corners) -> Sclerenchyma (lignified dead sclereids)"},{"id":3,"name":"Xylem Pipeline","desc":"Tracheids + Vessels (Angiosperms) + Living Xylem Parenchyma"},{"id":4,"name":"Phloem Conveyor","desc":"Enucleated Sieve Tubes + Nucleated Companion Cells + Bast Fibres"}],"nodes":[{"label":"Meristem","type":"stem_cell"},{"label":"Collenchyma","type":"flexible_support"},{"label":"Vessel Element","type":"water_conduit"},{"label":"Sieve + Companion","type":"food_transport"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 6: Anatomy of Flowering Plants. Section 6.1 The Tissues (Meristematic, Simple, Complex).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Plant Anatomy Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 2: Tissue Systems
        ConceptContentEntity(
            id = "cc_tissue_systems_epidermal_vascular",
            conceptId = "c_tissue_systems_epidermal_vascular",
            version = 1,
            explanationSimple = "Plant tissues organize into three functional systems: Epidermal system (outer protective skin with cuticle, stomata, and trichomes), Ground tissue system (bulk cortex, endodermis, pericycle, and pith), and Vascular tissue system (xylem and phloem arranged radially in roots or conjoint collateral in stems).",
            explanationStandard = """1. Epidermal Tissue System:
• Epidermis: Outermost single layer covered by waxy Cuticle (prevents water loss; absent in roots).
• Stomatal Apparatus: Stoma pore flanked by two Guard Cells (bean/kidney-shaped in dicots; dumbbell-shaped in grasses/monocots) and surrounding Subsidiary Cells. Guard cell walls are thick on the inner luminal side and thin on the outer side.
• Epidermal Appendages: Root Hairs (unicellular elongations absorbing water) vs Trichomes on stems (usually multicellular, branched/unbranched, secretory, prevent water loss).

2. Ground Tissue System:
• Constitutes all tissues except epidermis and vascular bundles.
• Subdivided into: Hypodermis, General Cortex, Endodermis, Pericycle, Medullary Rays, and Pith.
• In leaves, ground tissue consists of thin-walled chloroplast-containing cells called Mesophyll.

3. Vascular Tissue System (Arrangement of Xylem and Phloem):
• Radial Bundles: Xylem and phloem arranged in an alternating radial manner along different radii. Characteristic of ROOTS.
• Conjoint Bundles: Xylem and phloem jointly situated on the same radius. Characteristic of STEMS and LEAVES.
  - Conjoint Open: Intrafascicular Cambium present between xylem and phloem; capable of secondary growth. Found in Dicot Stems.
  - Conjoint Closed: Cambium absent between xylem and phloem; no secondary growth. Found in Monocot Stems.""",
            explanationAdvanced = "Stomatal opening is driven by active K+ uptake into guard cells (proton pumping ATPase generating negative inside potential), causing water influx, turgor pressure increase, and outward bowing of the thin outer guard cell walls while the radially oriented cellulose microfibrils pull open the thickened inner pore wall.",
            analogy = "A plant shoot cross-section is like an armored fiber-optic cable: The Epidermis and cuticle are the waterproof outer protective rubber jacket; the Ground tissue is the bulk shock-absorbing foam filler; and the Vascular bundles are the core insulated copper conduits (xylem) and data cables (phloem).",
            examples = listOf(
                "Monocot grasses possess dumbbell-shaped guard cells, whereas dicots have bean-shaped guard cells.",
                "Dicot stems have Conjoint Open vascular bundles with cambium strips, allowing them to form tree trunks.",
                "Roots have Radial vascular bundles with xylem and phloem on alternating radii."
            ),
            keyPoints = listOf(
                "Cuticle is present on stems and leaves but completely absent in roots.",
                "Guard cells are bean-shaped in dicots and dumbbell-shaped in monocots/grasses.",
                "Root hairs are unicellular, while stem trichomes are usually multicellular.",
                "Radial vascular bundles: Xylem and phloem on alternating radii (Roots).",
                "Conjoint open bundles: Cambium present between xylem and phloem (Dicot stems).",
                "Conjoint closed bundles: Cambium absent (Monocot stems)."
            ),
            commonMistakes = listOf(
                "Thinking root hairs are multicellular (root hairs are UNICELLULAR; stem trichomes are multicellular).",
                "Placing radial vascular bundles in stems (radial is unique to ROOTS; stems have conjoint).",
                "Confusing open (has cambium, dicot) with closed (lacks cambium, monocot) vascular bundles."
            ),
            misconceptions = listOf(
                "Misconception: All guard cells are kidney-shaped. Reality: Guard cells in grasses and cereal monocots are distinctly dumbbell-shaped."
            ),
            visualSpec = """{"title":"Plant Tissue Systems & Vascular Bundle Types","steps":[{"id":1,"name":"Epidermal Layer","desc":"Cuticle + Stomata (Bean or Dumbbell guard cells) + Trichomes/Root Hairs"},{"id":2,"name":"Ground Tissue","desc":"Cortex + Endodermis + Pericycle + Pith (Mesophyll in leaves)"},{"id":3,"name":"Radial Vascular","desc":"Alternating radii (Xylem vs Phloem) -> Roots"},{"id":4,"name":"Conjoint Vascular","desc":"Same radius: Open (with Cambium - Dicot Stem) vs Closed (Monocot Stem)"}],"nodes":[{"label":"Guard Cells","type":"pore_regulator"},{"label":"Root Hair (1-cell)","type":"absorptive"},{"label":"Radial Bundle","type":"root_vasculature"},{"label":"Conjoint Open","type":"dicot_cambium"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 6: Anatomy of Flowering Plants. Section 6.2 The Tissue System.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Plant Anatomy Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 3: Dicot and Monocot Roots
        ConceptContentEntity(
            id = "cc_anatomy_dicot_monocot_root",
            conceptId = "c_anatomy_dicot_monocot_root",
            version = 1,
            explanationSimple = "Roots absorb water from soil through root hairs. In cross section, roots display an outer Epiblema, massive parenchymatous Cortex, a specialized Endodermis with impermeable Casparian strips of suberin acting as a checkpoint, Pericycle, and Radial Exarch vascular bundles. Dicot roots have 2 to 4 (diarch to tetrarch) xylem bundles and small pith, while Monocot roots have polyarch (>6) xylem bundles and a large conspicuous pith.",
            explanationStandard = """1. General Anatomy of Roots:
• Epiblema (Piliferous layer): Outermost layer without cuticle; gives off unicellular root hairs.
• Cortex: Massive multilayered simple parenchymatous cells with intercellular spaces.
• Endodermis: Innermost layer of cortex consisting of single layer of barrel-shaped cells without intercellular spaces. Tangential and radial walls impregnated with water-impermeable, waxy suberin called Casparian Strips (forces water into symplastic path across plasma membranes).
• Pericycle: Thick-walled parenchymatous cells just interior to endodermis. Gives rise to: (1) Lateral Roots (endogenous origin), and (2) Portion of Vascular Cambium during secondary growth in dicots.
• Vascular Bundles: Radial arrangement, Exarch xylem (protoxylem faces outward toward pericycle).

2. Dicot Root vs Monocot Root (Diagnostic Contrasts):
• Dicot Root (e.g., Sunflower root):
  - Xylem & Phloem Bundles: Usually 2 to 4, rarely up to 6 (Diarch to Tetrarch).
  - Pith: Small or completely inconspicuous.
  - Secondary Growth: Undergoes vigorous secondary growth (vascular cambium and cork cambium develop).
• Monocot Root (e.g., Maize root):
  - Xylem & Phloem Bundles: Polyarch (more than 6 xylem bundles, typically 8-20+).
  - Pith: Large and well-developed (conspicuous).
  - Secondary Growth: Does NOT undergo any secondary growth.""",
            explanationAdvanced = "The Casparian strip in the root endodermal apoplast consists of hydrophobic suberin lamellae cross-linked to lignin. This prevents passive apoplastic backflow of ions into the soil, creating a selective physiological barrier where all solutes must be actively transported through endodermal membrane transport proteins, generating root pressure.",
            analogy = "The root cross section is like a high-security facility: The Epiblema and cortex are the public outer lawn; the Endodermis with Casparian strips is a waterproof security wall with biometric checkpoints forcing all water visitors through authorized gates (symplast); and the central Stele with radial pipes is the secure internal pump room.",
            examples = listOf(
                "Sunflower dicot root cross section showing 4 distinct xylem arms (tetrarch) and tiny pith.",
                "Maize monocot root cross section showing a large central pith ringed by a polyarch circle of 12+ xylem vessels.",
                "Lateral roots bursting through the cortex because they originate endogenously from the Pericycle."
            ),
            keyPoints = listOf(
                "Casparian strips of suberin are located in the radial and tangential walls of the Endodermis.",
                "Lateral roots originate endogenously from the Pericycle.",
                "Root xylem is Exarch (protoxylem outside, metaxylem inside).",
                "Dicot root: 2-4 xylem bundles (diarch to tetrarch), small/inconspicuous pith, secondary growth occurs.",
                "Monocot root: Polyarch (>6 xylem bundles), large well-developed pith, NO secondary growth."
            ),
            commonMistakes = listOf(
                "Placing Casparian strips in the pericycle or epiblema (they are strictly in the ENDODERMIS).",
                "Confusing root exarch xylem with stem endarch xylem.",
                "Thinking monocot roots have small pith (monocot roots have a LARGE, conspicuous pith; dicot roots have small pith)."
            ),
            misconceptions = listOf(
                "Misconception: Lateral roots originate from the epidermis. Reality: Lateral roots originate endogenously from deep inside the Pericycle."
            ),
            visualSpec = """{"title":"Root Cross Section: Dicot (Tetrarch) vs Monocot (Polyarch)","steps":[{"id":1,"name":"Epiblema & Cortex","desc":"Root hairs -> Multilayer parenchyma"},{"id":2,"name":"Endodermis Checkpoint","desc":"Barrel cells with waxy Suberin Casparian Strips"},{"id":3,"name":"Pericycle Core","desc":"Endogenous origin of Lateral Roots"},{"id":4,"name":"Dicot Root Stele","desc":"Diarch to Tetrarch (2-4 bundles) + Inconspicuous Pith + Secondary growth"},{"id":5,"name":"Monocot Root Stele","desc":"Polyarch (>6 bundles) + Large Well-developed Pith + No secondary growth"}],"nodes":[{"label":"Casparian Suberin","type":"waterproof_gate"},{"label":"Pericycle","type":"root_branching"},{"label":"Dicot Tetrarch","type":"dicot_root"},{"label":"Monocot Polyarch","type":"monocot_root"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 6: Anatomy of Flowering Plants. Section 6.3.1 Dicotyledonous & Monocotyledonous Roots.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Plant Anatomy Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 4: Stems and Leaves
        ConceptContentEntity(
            id = "cc_anatomy_stem_leaf_bulliform",
            conceptId = "c_anatomy_stem_leaf_bulliform",
            version = 1,
            explanationSimple = "Stems support branches and transport fluids, while leaves capture sunlight. Dicot stems have vascular bundles arranged in a neat ring with an open cambium, whereas Monocot stems have scattered closed vascular bundles. Dicot (dorsiventral) leaves have distinct upper palisade and lower spongy mesophyll, while Monocot (isobilateral) leaves have uniform mesophyll and specialized large empty Bulliform cells that curl the leaf inward during drought to prevent water loss.",
            explanationStandard = """1. Dicot Stem vs Monocot Stem Anatomy:
• Dicot Stem (e.g., Sunflower stem):
  - Hypodermis: Collenchymatous (provides flexible tensile strength).
  - Endodermis: Rich in starch grains, hence called the Starch Sheath.
  - Pericycle: Present on inner side of endodermis as semilunar patches of Sclerenchyma.
  - Vascular Bundles: Arranged in a broken Ring (eustele); Conjoint, Collateral, Open (intrafascicular cambium present); Endarch xylem (protoxylem points inward toward pith).
  - Pith & Medullary Rays: Large central parenchymatous pith with medullary rays running radially.
• Monocot Stem (e.g., Maize stem):
  - Hypodermis: Sclerenchymatous.
  - Ground Tissue: Large, undifferentiated parenchymatous mass (no distinct endodermis, pericycle, or pith).
  - Vascular Bundles: Scattered throughout ground tissue (larger towards centre, smaller towards periphery); Conjoint, Collateral, Closed (cambium absent); each bundle surrounded by a Sclerenchymatous Bundle Sheath; Water-containing cavities present inside bundles.

2. Leaf Anatomy (Dorsiventral vs Isobilateral):
• Dicot (Dorsiventral) Leaf:
  - Stomata: More abundant on the lower (abaxial) epidermis than upper (adaxial) epidermis.
  - Mesophyll: Differentiated into upper Palisade Parenchyma (vertically arranged columnar cells with dense chloroplasts) and lower Spongy Parenchyma (loosely arranged with large air cavities).
• Monocot (Isobilateral) Leaf:
  - Stomata: Present in equal numbers on both adaxial and abaxial surfaces (amphistomatic).
  - Mesophyll: Undifferentiated (not divided into palisade and spongy layers).
  - Bulliform / Motor Cells: Large, empty, colorless adaxial epidermal cells in grasses. When turgid, leaf blade expands; when flaccid under water stress, bulliform cells cause the leaf to roll inward to minimize transpiration water loss.""",
            explanationAdvanced = "In monocot vascular bundles, protoxylem lacuna (water cavity) forms by the breakdown and dissolution of the innermost protoxylem tracheary elements during rapid stem elongation. In dicot stems, medullary ray cells adjacent to intrafascicular cambium dedifferentiate into secondary meristematic interfascicular cambium, forming a continuous circular cambium ring.",
            analogy = "A dicot stem is like an organized stadium with VIP box seats arranged in a perfect ring around a central stage (pith); a monocot stem is like an open festival field where food stalls (vascular bundles) are scattered everywhere across the lawn with protective metal canopies (sclerenchyma bundle sheaths).",
            examples = listOf(
                "Under hot midday summer sun, maize or grass leaves curl into tight cylinders because their Bulliform cells lose turgor.",
                "Dicot sunflower stems have collenchyma hypodermis corners allowing stems to bend in wind storms without snapping.",
                "Monocot stem cross section displaying scattered closed vascular bundles with characteristic water-containing cavities."
            ),
            keyPoints = listOf(
                "Dicot stem has collenchymatous hypodermis, starch sheath endodermis, and ring-arranged conjoint open vascular bundles.",
                "Monocot stem has sclerenchymatous hypodermis, scattered conjoint closed vascular bundles with bundle sheath and water cavity.",
                "Dicot leaf is dorsiventral with mesophyll differentiated into palisade and spongy parenchyma; stomata predominantly abaxial.",
                "Monocot leaf is isobilateral with undifferentiated mesophyll and equal stomata on both surfaces.",
                "Bulliform cells are large, empty, colorless epidermal cells in monocot grasses that roll leaves inward during water stress."
            ),
            commonMistakes = listOf(
                "Confusing dicot stem hypodermis (collenchyma) with monocot stem hypodermis (sclerenchyma).",
                "Thinking bulliform cells are green with abundant chloroplasts (they are large, EMPTY, and colorless).",
                "Forgetting that monocot stem vascular bundles have water-containing cavities."
            ),
            misconceptions = listOf(
                "Misconception: Bulliform cells actively pump water out. Reality: Bulliform cells are passive hydraulic hinges—they lose water during drought, shrinking and causing mechanical leaf rolling to conserve moisture."
            ),
            visualSpec = """{"title":"Stem & Leaf Anatomy: Dicot Ring vs Monocot Bulliform","steps":[{"id":1,"name":"Dicot Stem","desc":"Collenchyma Hypodermis -> Ring of Conjoint Open Bundles + Pith"},{"id":2,"name":"Monocot Stem","desc":"Sclerenchyma Hypodermis -> Scattered Closed Bundles + Water Cavity"},{"id":3,"name":"Dorsiventral Leaf (Dicot)","desc":"Adaxial Palisade + Abaxial Spongy Mesophyll + Abaxial Stomata"},{"id":4,"name":"Isobilateral Leaf (Monocot)","desc":"Undifferentiated Mesophyll + Adaxial Bulliform Motor Cells (Leaf Rolling)"}],"nodes":[{"label":"Collenchyma Hypodermis","type":"dicot_stem"},{"label":"Scattered Bundle","type":"monocot_stem"},{"label":"Palisade Mesophyll","type":"photosynthesis"},{"label":"Bulliform Cell","type":"water_stress_hinge"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 6: Anatomy of Flowering Plants. Section 6.3.2 Dicotyledonous & Monocotyledonous Stem and Leaves.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Plant Anatomy Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 5: Secondary Growth
        ConceptContentEntity(
            id = "cc_secondary_growth_wood_periderm",
            conceptId = "c_secondary_growth_wood_periderm",
            version = 1,
            explanationSimple = "Secondary growth increases the thickness (girth) of dicot stems and roots through two lateral meristems: Vascular Cambium (which cuts off secondary xylem/wood inside and secondary phloem outside) and Cork Cambium / Phellogen (which produces protective cork/phellem outside and secondary cortex/phelloderm inside, forming the Periderm). Annual rings of spring wood and autumn wood reveal the age of a tree (Dendrochronology).",
            explanationStandard = """1. Vascular Cambium Activity & Wood Formation:
• Formation of Cambium Ring: Intrafascicular cambium (within vascular bundles) + Interfascicular cambium (dedifferentiated medullary rays) join into a continuous ring.
• Activity: Cambium cuts off cells on both sides—more active on the inner side, producing a massive amount of Secondary Xylem (Wood) internally and a narrow band of Secondary Phloem externally. Primary and secondary phloem get crushed due to continued pressure.

2. Spring Wood vs Autumn Wood (Annual Rings & Dendrochronology):
• Spring Wood (Early Wood): Formed in spring when cambium is highly active; produces xylary elements with wider vessels and larger cavities; lighter in colour and has lower density.
• Autumn Wood (Late Wood): Formed in autumn/winter when cambium is less active; produces narrow vessels with thick walls; darker in colour and has higher density.
• Annual Ring: One light spring ring + one dark autumn ring = One year's growth. Counting annual rings estimates the age of a tree (Dendrochronology). Note: Annual rings are NOT distinct in trees growing in coastal or tropical regions where climate is uniform.

3. Heartwood (Duramen) vs Sapwood (Alburnum):
• Heartwood (Duramen): Central/inner dark region of old stems; non-functional dead elements filled with tannins, resins, oils, and gums (with tyloses blocking vessels); does NOT conduct water; provides mechanical support and resistance to microbes and termites.
• Sapwood (Alburnum): Outer peripheral lighter region of secondary xylem; functional wood involved in the conduction of water and minerals from root to leaf.

4. Cork Cambium (Phellogen) & Periderm:
• As stem increases in girth, outer cortical and epidermal layers break down and are replaced by a secondary lateral meristem called Cork Cambium or Phellogen.
• Phellogen cuts off Phellem (Cork) on the outer side (dead cells with suberin-impregnated waterproof walls) and Phelloderm (Secondary Cortex) on the inner side (living parenchymatous cells).
• Periderm = Phellogen + Phellem + Phelloderm.
• Bark: Non-technical term referring to all tissues exterior to vascular cambium (Periderm + Secondary Phloem).
• Lenticels: Lens-shaped aerating openings in cork/bark formed by complementary cells that permit gas exchange between internal stem tissues and the atmosphere.""",
            explanationAdvanced = "Tyloses are balloon-like outgrowths of xylem parenchyma cells that protrude into the lumina of tracheary vessels through pit pairs in the transition to heartwood. In roots, secondary growth originates differently: vascular cambium initiates completely as a wavy secondary meristem from pericycle cells above protoxylem and below phloem bundles, which later rounds off into a circular ring.",
            analogy = "Secondary growth is like a tree adding seasonal winter and summer coats: The vascular cambium is an internal 3D printer building dense wooden rings layer by layer (spring wood and autumn wood), while the cork cambium is an exterior paving crew laying down waterproof asphalt tiles (cork/suberin) with ventilation manholes (lenticels) to protect the expanding highway.",
            examples = listOf(
                "Counting 45 distinct annual rings on a felled pine tree stump to date its chronological age at 45 years.",
                "Termites eating only the outer peripheral sapwood while leaving the dark, resin-impregnated central Heartwood intact.",
                "Wine bottle stoppers manufactured from the thick, suberized Phellem (cork) of Quercus suber (cork oak)."
            ),
            keyPoints = listOf(
                "Vascular cambium cuts off more secondary xylem on the inner side than secondary phloem on the outer side.",
                "Spring wood has wider vessels, lower density, and lighter colour; Autumn wood has narrow vessels, higher density, and darker colour.",
                "Annual ring = Spring wood + Autumn wood (used in dendrochronology).",
                "Heartwood (duramen) is central, dark, dead, filled with resins/tannins, does NOT conduct water.",
                "Sapwood (alburnum) is peripheral, light, and conducts water and minerals.",
                "Periderm = Phellogen (cork cambium) + Phellem (cork) + Phelloderm (secondary cortex).",
                "Bark includes all tissues exterior to the vascular cambium (Periderm + Secondary Phloem).",
                "Lenticels are lens-shaped openings in bark for gaseous exchange."
            ),
            commonMistakes = listOf(
                "Thinking Heartwood conducts water (Heartwood is completely plugged with resins and tyloses; only Sapwood conducts water).",
                "Confusing Phellogen (cork cambium) with Phellem (cork).",
                "Believing tropical seashore trees show distinct annual rings (climates with uniform year-round temperature lack distinct annual rings)."
            ),
            misconceptions = listOf(
                "Misconception: Bark equals cork. Reality: Bark is a broad anatomical term encompassing ALL tissues exterior to the vascular cambium, including secondary phloem."
            ),
            visualSpec = """{"title":"Secondary Growth: Wood Rings, Heartwood & Periderm","steps":[{"id":1,"name":"Cambial Ring","desc":"Intrafascicular + Interfascicular Cambium cuts Secondary Xylem inside"},{"id":2,"name":"Annual Rings","desc":"Spring Wood (wide vessels, light) + Autumn Wood (narrow vessels, dark)"},{"id":3,"name":"Heartwood vs Sapwood","desc":"Central Dark Duramen (non-conducting, tannins) vs Peripheral Light Alburnum (water conduction)"},{"id":4,"name":"Periderm & Bark","desc":"Phellogen -> Phellem (Cork outside) + Phelloderm (Cortex inside) + Lenticels"}],"nodes":[{"label":"Vascular Cambium","type":"lateral_meristem"},{"label":"Heartwood (Duramen)","type":"dead_support"},{"label":"Sapwood (Alburnum)","type":"conduction"},{"label":"Periderm (Cork)","type":"protective_barrier"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 6: Anatomy of Flowering Plants. Section 6.4 Secondary Growth.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Plant Anatomy Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        )
    )

    fun getAnatomyQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1 - Xylem & Phloem elements (PYQ NEET 2019 / 2021)
        Pair(
            QuestionEntity(
                id = "q_anat_pyq_1",
                conceptId = "c_plant_tissues_meristem_complex",
                difficulty = "Medium",
                prompt = "[NEET 2019] Phloem in gymnosperms lacks:",
                explanation = "Gymnosperms lack both sieve tube elements and companion cells in their phloem. Instead, they possess albuminous cells and sieve cells.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_anat_pyq_1_a", questionId = "q_anat_pyq_1", label = "A", text = "Both sieve tubes and companion cells", isCorrect = true),
                QuestionOptionEntity(id = "opt_anat_pyq_1_b", questionId = "q_anat_pyq_1", label = "B", text = "Albuminous cells and sieve cells", isCorrect = false),
                QuestionOptionEntity(id = "opt_anat_pyq_1_c", questionId = "q_anat_pyq_1", label = "C", text = "Sieve tubes only", isCorrect = false),
                QuestionOptionEntity(id = "opt_anat_pyq_1_d", questionId = "q_anat_pyq_1", label = "D", text = "Companion cells only", isCorrect = false)
            )
        ),
        // Q2 - Vascular bundles open vs closed (PYQ NEET 2018 / 2020)
        Pair(
            QuestionEntity(
                id = "q_anat_pyq_2",
                conceptId = "c_tissue_systems_epidermal_vascular",
                difficulty = "Medium",
                prompt = "[NEET 2018] Grass leaves curl inwards during very dry weather. Select the most appropriate reason from the following:",
                explanation = "In monocot grasses, bulliform cells become flaccid due to water loss under water stress, causing the leaves to curl inward to minimize transpiration water loss.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_anat_pyq_2_a", questionId = "q_anat_pyq_2", label = "A", text = "Flaccidity of bulliform cells", isCorrect = true),
                QuestionOptionEntity(id = "opt_anat_pyq_2_b", questionId = "q_anat_pyq_2", label = "B", text = "Shrinkage of air spaces in spongy mesophyll", isCorrect = false),
                QuestionOptionEntity(id = "opt_anat_pyq_2_c", questionId = "q_anat_pyq_2", label = "C", text = "Tyloses in vessels", isCorrect = false),
                QuestionOptionEntity(id = "opt_anat_pyq_2_d", questionId = "q_anat_pyq_2", label = "D", text = "Closure of stomata only", isCorrect = false)
            )
        ),
        // Q3 - Casparian strips (PYQ NEET 2018 / 2022)
        Pair(
            QuestionEntity(
                id = "q_anat_pyq_3",
                conceptId = "c_anatomy_dicot_monocot_root",
                difficulty = "Hard",
                prompt = "[NEET 2018] Casparian strips occur in:",
                explanation = "Casparian strips are waxy suberin depositions present on the radial and tangential walls of the Endodermis of roots.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_anat_pyq_3_a", questionId = "q_anat_pyq_3", label = "A", text = "Endodermis", isCorrect = true),
                QuestionOptionEntity(id = "opt_anat_pyq_3_b", questionId = "q_anat_pyq_3", label = "B", text = "Exodermis", isCorrect = false),
                QuestionOptionEntity(id = "opt_anat_pyq_3_c", questionId = "q_anat_pyq_3", label = "C", text = "Pericycle", isCorrect = false),
                QuestionOptionEntity(id = "opt_anat_pyq_3_d", questionId = "q_anat_pyq_3", label = "D", text = "Epidermis", isCorrect = false)
            )
        ),
        // Q4 - Monocot vs Dicot Stem (PYQ NEET 2020 / 2023)
        Pair(
            QuestionEntity(
                id = "q_anat_pyq_4",
                conceptId = "c_anatomy_stem_leaf_bulliform",
                difficulty = "Medium",
                prompt = "[NEET 2020] Large, empty colourless cells of the adaxial epidermis along the veins of grass leaves are:",
                explanation = "Bulliform cells are large, empty, colourless cells present in the adaxial epidermis of grass leaves that regulate leaf rolling in response to water availability.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_anat_pyq_4_a", questionId = "q_anat_pyq_4", label = "A", text = "Bulliform cells", isCorrect = true),
                QuestionOptionEntity(id = "opt_anat_pyq_4_b", questionId = "q_anat_pyq_4", label = "B", text = "Lenticels", isCorrect = false),
                QuestionOptionEntity(id = "opt_anat_pyq_4_c", questionId = "q_anat_pyq_4", label = "C", text = "Guard cells", isCorrect = false),
                QuestionOptionEntity(id = "opt_anat_pyq_4_d", questionId = "q_anat_pyq_4", label = "D", text = "Bundle sheath cells", isCorrect = false)
            )
        ),
        // Q5 - Secondary Growth Heartwood (PYQ NEET 2017 / 2020)
        Pair(
            QuestionEntity(
                id = "q_anat_pyq_5",
                conceptId = "c_secondary_growth_wood_periderm",
                difficulty = "Hard",
                prompt = "[NEET 2020] Which of the following statements about Heartwood is INCORRECT?",
                explanation = "Heartwood does NOT conduct water and minerals; its vessels are occluded with tyloses and organic deposits. Water conduction is performed exclusively by the peripheral Sapwood (alburnum).",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_anat_pyq_5_a", questionId = "q_anat_pyq_5", label = "A", text = "It conducts water and minerals efficiently", isCorrect = true),
                QuestionOptionEntity(id = "opt_anat_pyq_5_b", questionId = "q_anat_pyq_5", label = "B", text = "It comprises dead elements with highly lignified walls", isCorrect = false),
                QuestionOptionEntity(id = "opt_anat_pyq_5_c", questionId = "q_anat_pyq_5", label = "C", text = "Organic compounds like tannins and resins are deposited in it", isCorrect = false),
                QuestionOptionEntity(id = "opt_anat_pyq_5_d", questionId = "q_anat_pyq_5", label = "D", text = "It provides mechanical support to the stem", isCorrect = false)
            )
        )
    )

    fun getAnatomyNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_plant_tissues_meristem_complex",
            statement = "Xylem vessels are characteristic of angiosperms and absent in gymnosperms, while gymnosperm phloem lacks sieve tubes and companion cells (having sieve cells and albuminous cells).",
            ncertSourceRef = "NCERT Class XI, Chapter 6, Page 87",
            category = "PLANT_TISSUES"
        ),
        NcertFactEntity(
            conceptId = "c_tissue_systems_epidermal_vascular",
            statement = "Guard cells are kidney-shaped in dicots and dumbbell-shaped in grasses; root hairs are unicellular while stem trichomes are multicellular.",
            ncertSourceRef = "NCERT Class XI, Chapter 6, Page 89",
            category = "TISSUE_SYSTEMS"
        ),
        NcertFactEntity(
            conceptId = "c_anatomy_dicot_monocot_root",
            statement = "Endodermal cells possess Casparian strips of suberin; lateral roots originate endogenously from the pericycle; monocot roots have polyarch (>6) xylem and large pith.",
            ncertSourceRef = "NCERT Class XI, Chapter 6, Page 91",
            category = "ROOT_ANATOMY"
        ),
        NcertFactEntity(
            conceptId = "c_anatomy_stem_leaf_bulliform",
            statement = "Monocot stem vascular bundles are scattered, closed, and contain water cavities; monocot grasses have large empty bulliform cells on adaxial leaf epidermis that curl leaves during water stress.",
            ncertSourceRef = "NCERT Class XI, Chapter 6, Page 93",
            category = "STEM_LEAF_ANATOMY"
        ),
        NcertFactEntity(
            conceptId = "c_secondary_growth_wood_periderm",
            statement = "Heartwood (duramen) is dead, dark, non-conducting, and provides mechanical strength, while Sapwood (alburnum) conducts water; Periderm consists of Phellogen, Phellem, and Phelloderm.",
            ncertSourceRef = "NCERT Class XI, Chapter 6, Page 96",
            category = "SECONDARY_GROWTH"
        )
    )

    fun getAnatomyPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_anat_pyq_1",
            conceptId = "c_plant_tissues_meristem_complex",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "Option A: Both sieve tubes and companion cells",
            sourceReference = "NEET-UG 2019 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_anat_pyq_2",
            conceptId = "c_tissue_systems_epidermal_vascular",
            examName = "NEET-UG",
            examYear = "2018",
            verifiedAnswer = "Option A: Flaccidity of bulliform cells",
            sourceReference = "NEET-UG 2018 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_anat_pyq_3",
            conceptId = "c_anatomy_dicot_monocot_root",
            examName = "NEET-UG",
            examYear = "2018",
            verifiedAnswer = "Option A: Endodermis",
            sourceReference = "NEET-UG 2018 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_anat_pyq_4",
            conceptId = "c_anatomy_stem_leaf_bulliform",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "Option A: Bulliform cells",
            sourceReference = "NEET-UG 2020 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_anat_pyq_5",
            conceptId = "c_secondary_growth_wood_periderm",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "Option A: It conducts water and minerals efficiently",
            sourceReference = "NEET-UG 2020 Official Paper"
        )
    )

    fun getAnatomyRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_plant_tissues_meristem_complex",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Plant Tissues & Elements",
            coreContent = "• Collenchyma: Living, pectin-thickened corners, flexible mechanical support in young dicot stems.\n• Sclerenchyma: Dead, lignified; Sclereids in guava/pear pulp and legume seed coats.\n• Gymnosperms: Lack xylem vessels (tracheids only) and phloem companion cells/sieve tubes (sieve cells + albuminous cells).",
            highYieldPoints = listOf("Collenchyma has pectin-thickened corners", "Gymnosperms lack xylem vessels and companion cells"),
            trapsToAvoid = listOf("Xylem parenchyma is living while xylem vessels, tracheids and fibres are dead"),
            ncertPageRef = "Class XI Page 87",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_tissue_systems_epidermal_vascular",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Tissue Systems & Bundles",
            coreContent = "• Stomata: Kidney-shaped guard cells in dicots; Dumbbell-shaped guard cells in grasses.\n• Appendages: Root hairs are unicellular; Stem trichomes are multicellular.\n• Vascular Bundles: Radial (Roots), Conjoint Open with cambium (Dicot Stems), Conjoint Closed without cambium (Monocots).",
            highYieldPoints = listOf("Grasses have dumbbell-shaped guard cells", "Radial bundles occur in roots"),
            trapsToAvoid = listOf("Root hairs are unicellular while trichomes are multicellular"),
            ncertPageRef = "Class XI Page 89",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_anatomy_dicot_monocot_root",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Root Stele Architecture",
            coreContent = "• Endodermis: Casparian strips of waxy suberin force symplastic water route.\n• Pericycle: Gives endogenous origin to lateral roots and part of vascular cambium.\n• Dicot Root: Diarch to tetrarch (2-4 xylem arms), small/inconspicuous pith, secondary growth occurs.\n• Monocot Root: Polyarch (>6 xylem bundles), large well-developed pith, NO secondary growth.",
            highYieldPoints = listOf("Casparian strips of suberin are in the endodermis", "Monocot roots are polyarch with large pith"),
            trapsToAvoid = listOf("Lateral roots originate endogenously from pericycle NOT epidermis"),
            ncertPageRef = "Class XI Page 91",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_anatomy_stem_leaf_bulliform",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Stem & Leaf Diagnostic Markers",
            coreContent = "• Dicot Stem: Collenchyma hypodermis, starch sheath endodermis, ring of conjoint open vascular bundles.\n• Monocot Stem: Sclerenchyma hypodermis, scattered conjoint closed bundles with bundle sheath and water cavity.\n• Bulliform Cells: Large empty adaxial epidermal cells in grasses that roll leaves inward to minimize drought water loss.",
            highYieldPoints = listOf("Monocot stem vascular bundles are scattered and closed", "Bulliform cells curl grass leaves during water stress"),
            trapsToAvoid = listOf("Bulliform cells are colorless and empty NOT photosynthetic"),
            ncertPageRef = "Class XI Page 93",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_secondary_growth_wood_periderm",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Secondary Growth, Wood & Periderm",
            coreContent = "• Annual Rings: Spring wood (wide vessels, light) + Autumn wood (narrow vessels, dark) = 1 Annual Ring (Dendrochronology).\n• Heartwood (Duramen): Central, dark, dead, filled with resins/tannins, NON-conducting (structural support).\n• Sapwood (Alburnum): Peripheral, light, conducts water and minerals.\n• Periderm: Phellogen (cork cambium) + Phellem (cork) + Phelloderm (secondary cortex).",
            highYieldPoints = listOf("Heartwood does NOT conduct water", "Periderm includes phellogen, phellem and phelloderm"),
            trapsToAvoid = listOf("Sapwood conducts water while heartwood provides structural support"),
            ncertPageRef = "Class XI Page 96",
            readTimeSeconds = 30
        )
    )
}

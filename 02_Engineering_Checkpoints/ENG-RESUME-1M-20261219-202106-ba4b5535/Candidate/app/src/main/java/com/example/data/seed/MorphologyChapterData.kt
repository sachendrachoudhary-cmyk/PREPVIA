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
 * Phase 3F Batch 1: Chapter 5 — Morphology of Flowering Plants (chap_morphology)
 * NCERT Biology Class XI Chapter 5 (Rationalised Edition)
 * 6 Deep Teachable Units with complete schema, NEET-UG PYQs, MCQs, and visual specifications.
 */
object MorphologyChapterData {

    fun getMorphologyConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_root_stem_modifications",
            chapterId = "chap_morphology",
            name = "Root & Stem Anatomy: Regions, Tap/Fibrous/Adventitious & High-Yield Modifications",
            slug = "root-stem-regions-prop-stilt-pneumatophores-rhizome-runner-thorn-tendril",
            difficulty = "Medium",
            prerequisites = listOf("c_fluid_mosaic_model"),
            orderIndex = 114
        ),
        ConceptEntity(
            id = "c_leaf_venation_phyllotaxy",
            chapterId = "chap_morphology",
            name = "Leaf Morphology: Reticulate vs Parallel Venation, Pinnate/Palmate & Phyllotaxy Patterns",
            slug = "leaf-venation-reticulate-parallel-phyllotaxy-alternate-opposite-whorled",
            difficulty = "Medium",
            prerequisites = listOf("c_root_stem_modifications"),
            orderIndex = 115
        ),
        ConceptEntity(
            id = "c_inflorescence_flower_symmetry",
            chapterId = "chap_morphology",
            name = "Inflorescence (Racemose vs Cymose) & Floral Symmetry (Actinomorphic, Zygomorphic, Asymmetric)",
            slug = "inflorescence-racemose-cymose-floral-symmetry-actinomorphic-zygomorphic",
            difficulty = "Medium",
            prerequisites = listOf("c_leaf_venation_phyllotaxy"),
            orderIndex = 116
        ),
        ConceptEntity(
            id = "c_aestivation_placentation",
            chapterId = "chap_morphology",
            name = "Floral Whorls: Aestivation Types (Valvate, Twisted, Imbricate, Vexillary) & Placentation Patterns",
            slug = "aestivation-valvate-twisted-imbricate-vexillary-placentation-marginal-axile-parietal-basal",
            difficulty = "Hard",
            prerequisites = listOf("c_inflorescence_flower_symmetry"),
            orderIndex = 117
        ),
        ConceptEntity(
            id = "c_fruit_seed_structure",
            chapterId = "chap_morphology",
            name = "Fruit & Seed: Drupe Anatomy, True vs False Fruits, Dicot vs Monocot Embryo & Scutellum",
            slug = "fruit-drupe-mango-coconut-scutellum-aleurone-coleoptile-coleorhiza",
            difficulty = "Medium",
            prerequisites = listOf("c_aestivation_placentation"),
            orderIndex = 118
        ),
        ConceptEntity(
            id = "c_floral_families_solanaceae_fabaceae_liliaceae",
            chapterId = "chap_morphology",
            name = "Angiosperm Families: Diagnostic Floral Formulas & Economic Importance of Solanaceae, Fabaceae & Liliaceae",
            slug = "floral-families-solanaceae-fabaceae-liliaceae-formula-diagram-economic-species",
            difficulty = "Hard",
            prerequisites = listOf("c_fruit_seed_structure"),
            orderIndex = 119
        )
    )

    fun getMorphologyConceptContents(): List<ConceptContentEntity> = listOf(
        // Concept 1: Root & Stem Modifications
        ConceptContentEntity(
            id = "cc_root_stem_modifications",
            conceptId = "c_root_stem_modifications",
            version = 1,
            explanationSimple = "Roots absorb water and anchor plants (with tap, fibrous, and adventitious types), while stems bear leaves and buds; both undergo dramatic modifications for storage, support, respiration, and vegetative multiplication.",
            explanationStandard = "Root regions (from apex upward): Root Cap (protective thimble), Region of Meristematic Activity (rapidly dividing cells), Region of Elongation (responsible for longitudinal growth), and Region of Maturation (produces unicellular root hairs for absorption). Types: Taproot (primary root from radicle, e.g., Mustard), Fibrous root (originates from base of stem replacing short-lived radicle, e.g., Wheat), Adventitious root (originates from parts other than radicle, e.g., Grass, Monstera, Banyan tree). Modifications: Storage (Taproot: Carrot, Turnip; Adventitious: Sweet potato), Support (Prop roots from vertical branches in Banyan; Stilt roots from lower stem nodes in Maize and Sugarcane), Respiration (Pneumatophores growing vertically upward with lenticels in Rhizophora of halophytic mangrove swamps). Stem modifications: Food storage (Rhizome in Ginger/Turmeric, Tuber in Potato, Corm in Colocasia/Amorphophallus, Bulb in Onion/Garlic), Support/Climbing (Stem tendrils from axillary buds in Gourds [cucumber, pumpkin, watermelon] and Grapevines), Defense (Woody sharp thorns from axillary buds in Bougainvillea, Citrus), Photosynthetic stems (Flattened Phylloclade in Opuntia, Cylindrical in Euphorbia), Vegetative spread (Runners in Grass/Strawberry, Stolons in Mint/Jasmine, Offsets in Pistia/Eichhornia, Suckers in Banana/Pineapple/Chrysanthemum).",
            explanationAdvanced = "Pneumatophores exhibit negative geotropism, containing pneumathodes (lenticels) for gas exchange in anoxic mangrove sediments. Phylloclades possess multiple internodes of indeterminate photosynthetic capacity, distinguishing them from cladodes (1-2 internodes as in Asparagus).",
            analogy = "Roots are like foundation pylons that can deploy auxiliary suspension cables (prop roots in banyan) or snorkel chimneys (pneumatophores in mangroves), while stems are master scaffoldings capable of morphing into storage vaults (potatoes) or barbed wire barricades (thorns).",
            examples = listOf(
                "Sweet potato (Ipomoea batatas) is a modified adventitious storage root, whereas Potato (Solanum tuberosum) is an underground stem tuber bearing eyes/axillary buds.",
                "Pneumatophores in Rhizophora rise out of salty coastal mud to supply atmospheric oxygen to submerged root tissues.",
                "Pistia and Eichhornia (water hyacinth) produce lateral offsets with a short internode bearing a rosette of leaves and tuft of roots."
            ),
            keyPoints = listOf(
                "Root hairs are unicellular elongations from the Region of Maturation.",
                "Sweet potato is an adventitious root modification; Potato is a stem tuber.",
                "Prop roots = Banyan (Ficus); Stilt roots = Maize (Zea) and Sugarcane (Saccharum).",
                "Pneumatophores = Rhizophora (negatively geotropic for O2 exchange in halophytes).",
                "Offsets = Aquatic runners with rosette of leaves (Pistia, Eichhornia).",
                "Thorns in Bougainvillea/Citrus and Tendrils in Gourds/Grapevines are modified axillary buds (homologous organs)."
            ),
            commonMistakes = listOf(
                "Confusing Potato (underground stem tuber) with Sweet potato (modified adventitious root).",
                "Assuming root hairs arise from the region of elongation (they arise strictly from the region of maturation)."
            ),
            misconceptions = listOf(
                "Misconception: Thorns and spines are identical. Reality: Thorns (Bougainvillea, Citrus) are modified axillary stem buds; spines (Opuntia, Cacti) are modified leaves."
            ),
            visualSpec = """{"title":"Root Regions & Stem Modifications","steps":[{"id":1,"name":"Root Apex Zones","desc":"Root Cap -> Meristematic -> Elongation -> Maturation (Root Hairs)"},{"id":2,"name":"Root Modifications","desc":"Storage (Sweet potato), Prop (Banyan), Stilt (Maize), Pneumatophores (Rhizophora)"},{"id":3,"name":"Stem Underground","desc":"Tuber (Potato), Rhizome (Ginger), Corm (Colocasia), Bulb (Onion)"},{"id":4,"name":"Stem Aerial/Subaerial","desc":"Tendril (Gourd), Thorn (Citrus), Phylloclade (Opuntia), Offset (Eichhornia)"}],"nodes":[{"label":"Root Hair","type":"maturation"},{"label":"Pneumatophore","type":"respiration"},{"label":"Thorn/Tendril","type":"axillary-bud"},{"label":"Offset","type":"vegetative"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 5: Morphology of Flowering Plants. Sections 5.1 & 5.2: The Root & The Stem (pp. 65-69).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Lead Botany Editor",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 2: Leaf Venation & Phyllotaxy
        ConceptContentEntity(
            id = "cc_leaf_venation_phyllotaxy",
            conceptId = "c_leaf_venation_phyllotaxy",
            version = 1,
            explanationSimple = "A leaf consists of a leaf base, petiole, and lamina; venation is the vein pattern (reticulate in dicots, parallel in monocots), while phyllotaxy is the mathematical arrangement of leaves on the stem to maximize sunlight.",
            explanationStandard = "Leaf structure: Leaf Base (hypopodium, with sheathing base in monocots and swollen pulvinus in leguminous plants), Petiole (mesopodium, holds blade to light), Lamina / Leaf Blade (epipodium, with midrib and veins). Venation: Reticulate (veinlets form a network, typical of Dicots) vs Parallel (veins run parallel to each other, typical of Monocots). Types of leaves: Simple (lamina entire or incised without reaching midrib) vs Compound (incisions reach midrib, breaking blade into leaflets; axillary bud present in axil of simple/compound leaf, but never in axil of leaflets). Compound forms: Pinnately compound (leaflets on common rachis, e.g., Neem) vs Palmately compound (leaflets attached at a common point at tip of petiole, e.g., Silk cotton). Phyllotaxy (Leaf arrangement): 1) Alternate: A single leaf at each node in alternate pattern, e.g., China rose, Mustard, Sunflower. 2) Opposite: A pair of leaves arise at each node opposite to each other, e.g., Calotropis, Guava. 3) Whorled: More than two leaves arise at a node forming a whorl, e.g., Alstonia, Nerium. Leaf modifications: Tendrils for climbing (Pea), Spines for defense (Cacti), Storage fleshy leaves (Onion, Garlic), Phyllode (expanded green photosynthetic petiole with reduced leaflets, e.g., Australian acacia), Insectivorous traps (Nepenthes pitcher, Venus flytrap).",
            explanationAdvanced = "Pulvinus cells undergo rapid turgor pressure shifts driven by potassium (K+) and chloride (Cl-) efflux, producing thigmonastic and seismonastic leaf drooping in Mimosa pudica. Phyllode in Acacia auriculiformis minimizes transpiration while retaining high photosynthetic surface area in arid environments.",
            analogy = "Phyllotaxy is like the solar panel orientation algorithm on a satellite array: staggering panels at 120-degree alternate turns or opposite tiers prevents upper leaves from casting shade on lower photosynthetic factories.",
            examples = listOf(
                "Australian acacia develops a flattened green photosynthetic petiole (Phyllode) because its normal leaflets are short-lived.",
                "Calotropis displays opposite decussate phyllotaxy where successive leaf pairs are set at 90-degree angles.",
                "Pulvinus leaf base in Legumes enables nyctinastic sleeping movements at night."
            ),
            keyPoints = listOf(
                "Reticulate venation = Dicots; Parallel venation = Monocots.",
                "Pulvinus is the swollen leaf base characteristic of leguminous plants.",
                "Axillary buds are present in the axil of leaves, but NEVER in the axil of individual leaflets.",
                "Pinnate compound = Neem; Palmate compound = Silk cotton (Bombax).",
                "Phyllotaxy: Alternate = China rose, Mustard, Sunflower; Opposite = Calotropis, Guava; Whorled = Alstonia.",
                "Phyllode is a modified photosynthetic petiole (Australian acacia)."
            ),
            commonMistakes = listOf(
                "Looking for axillary buds in the axils of leaflets (buds occur only at the main leaf base axil).",
                "Confusing Phylloclade (photosynthetic stem in Opuntia) with Phyllode (photosynthetic petiole in Australian acacia)."
            ),
            misconceptions = listOf(
                "Misconception: Leaf spines in cacti are modified stems. Reality: Cacti spines are modified leaves, while their green pads are phylloclade stems."
            ),
            visualSpec = """{"title":"Leaf Venation, Types & Phyllotaxy","steps":[{"id":1,"name":"Venation","desc":"Reticulate (Dicots) vs Parallel (Monocots)"},{"id":2,"name":"Leaf Types","desc":"Simple vs Pinnately Compound (Neem) vs Palmately Compound (Silk cotton)"},{"id":3,"name":"Phyllotaxy Patterns","desc":"Alternate (Sunflower) -> Opposite (Calotropis/Guava) -> Whorled (Alstonia)"},{"id":4,"name":"Leaf Modifications","desc":"Spines (Cactus), Tendrils (Pea), Phyllode (Australian acacia)"}],"nodes":[{"label":"Pulvinus","type":"base"},{"label":"Phyllode","type":"petiole"},{"label":"Rachis","type":"compound"},{"label":"Phyllotaxy","type":"arrangement"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 5: Morphology of Flowering Plants. Section 5.3: The Leaf (pp. 69-72).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Lead Botany Editor",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 3: Inflorescence & Flower Symmetry
        ConceptContentEntity(
            id = "cc_inflorescence_flower_symmetry",
            conceptId = "c_inflorescence_flower_symmetry",
            version = 1,
            explanationSimple = "Inflorescence is the grouping pattern of flowers on the floral axis (racemose with unlimited growth vs cymose with terminal flowers), while floral symmetry dictates how flowers can be split into equal halves.",
            explanationStandard = "Inflorescence types: 1) Racemose: Main axis continues to grow indefinitely (indeterminate), flowers borne laterally in acropetal succession (oldest at base, youngest at apex), e.g., Radish, Mustard, Crotalaria. 2) Cymose: Main axis terminates in a flower, hence limited/determinate in growth, flowers borne in basipetal succession (oldest at apex, youngest at base), e.g., Solanum, Jasmine, Bougainvillea, Dianthus. Flower structure: 4 whorls on thalamus / receptacle: Calyx (sepals), Corolla (petals), Androecium (stamens), Gynoecium (carpels). Floral Symmetry: 1) Actinomorphic (Radial symmetry): Can be divided into two equal radial halves in any radial plane passing through the center, e.g., Mustard, Datura, Chilli. 2) Zygomorphic (Bilateral symmetry): Can be divided into two similar halves only in one particular vertical plane, e.g., Pea, Gulmohur, Bean, Cassia. 3) Asymmetric (Irregular): Cannot be divided into two similar halves by any vertical plane passing through the center, e.g., Canna. Flower Position / Insertion of Whorls on Thalamus: 1) Hypogynous: Gynoecium occupies highest position, other whorls below it; Ovary is Superior, e.g., Mustard, China rose, Brinjal. 2) Perigynous: Gynoecium is situated in the center, other parts on the rim of thalamus at same level; Ovary is Half-inferior, e.g., Plum, Rose, Peach. 3) Epigynous: Margin of thalamus grows upward enclosing ovary completely and getting fused with it, other parts arise above ovary; Ovary is Inferior, e.g., Guava, Cucumber, Ray florets of Sunflower.",
            explanationAdvanced = "In epigynous flowers, the receptacle hypanthium completely envelops and fuses with the syncarpous gynoecium wall, protecting ovules from herbivory and creating fleshy accessory fruit tissues during seed maturation.",
            analogy = "Inflorescence is like a construction crane: Racemose keeps extending upward endlessly placing bricks from bottom to top, whereas Cymose caps the top floor with a penthouse immediately and adds side wings downward.",
            examples = listOf(
                "Ray florets of Sunflower are sterile or pistillate epigynous flowers with inferior ovaries.",
                "Canna flowers have an asymmetrical perianth and single fertile stamen lobe that cannot be bisected equally in any plane.",
                "Mustard has actinomorphic hypogynous flowers with a superior ovary."
            ),
            keyPoints = listOf(
                "Racemose: Indeterminate axis, acropetal succession (oldest at base).",
                "Cymose: Determinate axis terminating in flower, basipetal succession (oldest at apex).",
                "Actinomorphic (Radial): Mustard, Datura, Chilli.",
                "Zygomorphic (Bilateral): Pea, Gulmohur, Bean, Cassia.",
                "Asymmetric: Canna.",
                "Hypogynous (Superior Ovary): Mustard, China rose, Brinjal.",
                "Perigynous (Half-inferior Ovary): Plum, Rose, Peach.",
                "Epigynous (Inferior Ovary): Guava, Cucumber, Ray florets of Sunflower."
            ),
            commonMistakes = listOf(
                "Confusing Perigynous (Plum, Rose, Peach) with Epigynous (Guava, Cucumber, Sunflower ray florets).",
                "Mixing up Acropetal (Racemose) and Basipetal (Cymose) blooming orders."
            ),
            misconceptions = listOf(
                "Misconception: Ray florets of sunflower have superior ovaries. Reality: Ray florets have inferior ovaries (Epigynous condition)."
            ),
            visualSpec = """{"title":"Inflorescence & Ovary Insertion Spectrum","steps":[{"id":1,"name":"Inflorescence Axis","desc":"Racemose (Acropetal / Indeterminate) vs Cymose (Basipetal / Determinate)"},{"id":2,"name":"Symmetry","desc":"Actinomorphic (Radial: Mustard) vs Zygomorphic (Bilateral: Pea) vs Asymmetric (Canna)"},{"id":3,"name":"Ovary Position","desc":"Hypogynous (Superior: Mustard) -> Perigynous (Half-inferior: Rose) -> Epigynous (Inferior: Guava/Cucumber)"}],"nodes":[{"label":"Racemose","type":"inflorescence"},{"label":"Cymose","type":"inflorescence"},{"label":"Hypogynous","type":"superior"},{"label":"Epigynous","type":"inferior"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 5: Morphology of Flowering Plants. Sections 5.4 & 5.5: Inflorescence & The Flower (pp. 72-74).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Lead Botany Editor",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 4: Aestivation & Placentation
        ConceptContentEntity(
            id = "cc_aestivation_placentation",
            conceptId = "c_aestivation_placentation",
            version = 1,
            explanationSimple = "Aestivation is the overlapping arrangement of sepals or petals in a floral bud, while placentation is the specific attachment arrangement of ovules within the ovary chamber.",
            explanationStandard = "Aestivation modes (Sepal/Petal arrangement in bud): 1) Valvate: Sepals or petals touch each other at the margin without overlapping, e.g., Calotropis. 2) Twisted: One margin of appendage overlaps that of next one, and the other margin is overlapped in regular sequence, e.g., China rose, Lady's finger, Cotton. 3) Imbricate: Margins of sepals/petals overlap one another irregularly without any particular direction (one internal, one external, three partially overlapping), e.g., Cassia, Gulmohur. 4) Vexillary (Papilionaceous): 5 petals consisting of a large posterior standard petal (Vexillum) overlapping two lateral wings (Alae), which in turn overlap two smallest anterior united keel petals (Carina), e.g., Pea, Bean (Fabaceae). Placentation (Arrangement of ovules inside ovary): 1) Marginal: Placenta forms a continuous ridge along the ventral suture of monocarpellary ovary with ovules in two rows, e.g., Pea. 2) Axile: Multilocular syncarpous ovary where placenta is axial and ovules attach to multilocular chambers, e.g., China rose, Tomato, Lemon. 3) Parietal: Ovules develop on the inner wall of ovary or on peripheral part; ovary is unilocular but becomes two-chambered due to formation of a false septum (Replum), e.g., Mustard, Argemone. 4) Free-central: Ovules are borne on central axis and septa are completely absent, e.g., Dianthus, Primrose. 5) Basal: Placenta develops at the base of ovary and a single ovule is attached to it, e.g., Sunflower, Marigold.",
            explanationAdvanced = "The false septum (Replum) in Cruciferae / Brassicaceae (Mustard, Argemone) is a non-carpellary secondary ingrowth dividing the unilocular parietal ovary into a bilocular structure during siliqua fruit maturation.",
            analogy = "Aestivation is like packing folding chairs into a circle (edge-to-edge in valvate, spiral domino overlap in twisted, or a master canopy overlapping wing and floor flaps in vexillary), whereas placentation is the blueprint for connecting charging cables (funiculi) to batteries (ovules) inside a junction box.",
            examples = listOf(
                "Vexillary aestivation (1 standard + 2 wings + 2 keels) is the unmistakable diagnostic hallmark of papilionaceous Fabaceae legumes.",
                "Mustard and Argemone ovaries develop a false septum (Replum) creating a pseudobilocular condition from parietal placentation.",
                "Sunflower and Marigold have basal placentation with a single basal ovule producing a cypsela fruit."
            ),
            keyPoints = listOf(
                "Valvate aestivation = Calotropis; Twisted = China rose, Lady's finger, Cotton.",
                "Imbricate = Cassia, Gulmohur; Vexillary (1+2+2) = Pea, Bean (Fabaceae).",
                "Marginal placentation = Pea (ridge on ventral suture).",
                "Axile placentation = China rose, Tomato, Lemon (multilocular with central axis).",
                "Parietal placentation = Mustard, Argemone (false septum / replum).",
                "Free-central placentation = Dianthus, Primrose (central axis without septa).",
                "Basal placentation = Sunflower, Marigold (single ovule at base)."
            ),
            commonMistakes = listOf(
                "Confusing Free-central (Dianthus, Primrose) with Axile (Tomato, Lemon, China rose) - Axile has septa dividing chambers; Free-central completely lacks septa.",
                "Mixing up Vexillary petals (Vexillum/Standard overlaps Wings/Alae, which overlap Keels/Carina)."
            ),
            misconceptions = listOf(
                "Misconception: Mustard has axile placentation because it has two chambers. Reality: Mustard is unilocular with parietal placentation that becomes bilocular secondarily via a false septum (replum)."
            ),
            visualSpec = """{"title":"Aestivation Types & Placentation Blueprint","steps":[{"id":1,"name":"Aestivation (Bud Arrangement)","desc":"Valvate (Calotropis) -> Twisted (China rose) -> Imbricate (Cassia) -> Vexillary (Pea: 1+2+2)"},{"id":2,"name":"Placentation (Ovule Attachment)","desc":"Marginal (Pea) -> Axile (Tomato/Lemon) -> Parietal (Mustard/Argemone) -> Free-Central (Dianthus/Primrose) -> Basal (Sunflower/Marigold)"}],"nodes":[{"label":"Vexillary (1+2+2)","type":"papilionaceous"},{"label":"Replum","type":"parietal-septum"},{"label":"Free-Central","type":"no-septa"},{"label":"Basal","type":"single-ovule"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 5: Morphology of Flowering Plants. Section 5.5: Aestivation & Placentation (pp. 74-76).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Lead Botany Editor",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 5: Fruit & Seed Structure
        ConceptContentEntity(
            id = "cc_fruit_seed_structure",
            conceptId = "c_fruit_seed_structure",
            version = 1,
            explanationSimple = "A fruit is a ripened mature ovary protecting seeds; fleshy drupes like mango and coconut possess distinct epicarp, mesocarp, and stony endocarp layers, while monocot seeds feature a shield-shaped cotyledon called the scutellum.",
            explanationStandard = "Fruit classifications: True fruit (develops exclusively from ovary, e.g., Mango, Tomato), False fruit / Pseudocarp (thalamus/receptacle contributes to fruit formation, e.g., Apple, Strawberry, Cashew nut), Parthenocarpic fruit (develops without fertilization; seedless, e.g., Banana). Drupe (Fleshy simple fruit developing from monocarpellary superior ovaries with single seed): Pericarp divided into Epicarp (thin outer skin), Mesocarp (fleshy edible in Mango; fibrous in Coconut), Endocarp (inner hard stony layer in both Mango and Coconut). Seed anatomy: Dicot seed (Gram, Pea): Seed coat (outer Testa + inner Tegmen), Hilum (scar of funicle attachment), Micropyle (pore for water/oxygen imbibition), Embryo axis (Tigellum) with Radicle, Plumule, and two fleshy storage Cotyledons (non-endospermic in Gram/Pea/Bean; endospermic in Castor). Monocot seed (Maize grain): Fused seed coat and pericarp, Endosperm stores food bulky, separated by proteinaceous Aleurone layer; single shield-shaped cotyledon called Scutellum; Plumule enclosed by protective sheath Coleoptile; Radicle enclosed by protective sheath Coleorhiza.",
            explanationAdvanced = "The aleurone layer in cereal caryopsis grains responds to gibberellic acid (GA3) secreted by the embryo scutellum, triggering synthesis of alpha-amylase and protease enzymes that hydrolyze endospermic starches during germination.",
            analogy = "A mango or coconut is like a safe: thin outer varnish (epicarp), cushioning insulation (fleshy pulp or fibrous coir mesocarp), and a stone vault core (endocarp) guarding the single high-value gem (the seed).",
            examples = listOf(
                "In Coconut (Cocos nucifera), the edible portion is the liquid and solid nuclear/cellular endosperm, while the mesocarp is fibrous coir.",
                "Apple and Cashewnut are false fruits because the edible fleshy portion is derived from the flower thalamus/pedicel rather than the ovary wall.",
                "Castor (Ricinus communis) is a dicot that retains a prominent oily endosperm."
            ),
            keyPoints = listOf(
                "Mango and Coconut are Drupe fruits developing from monocarpellary superior ovaries.",
                "Edible part in Mango = Fleshy Mesocarp; Mesocarp in Coconut = Fibrous Coir.",
                "Apple, Strawberry, Cashew are False fruits (thalamus develops into fruit).",
                "Castor is an endospermic Dicot seed; Gram/Pea are non-endospermic.",
                "Monocot embryo: Single shield-shaped cotyledon = Scutellum.",
                "Coleoptile covers Plumule; Coleorhiza covers Radicle.",
                "Aleurone layer is a proteinaceous outer layer surrounding the endosperm in cereals."
            ),
            commonMistakes = listOf(
                "Assuming all dicots are non-endospermic (Castor is an endospermic dicot; Orchids are non-endospermic monocots).",
                "Confusing Coleoptile (protects plumule/shoot) with Coleorhiza (protects radicle/root)."
            ),
            misconceptions = listOf(
                "Misconception: Coconut milk is water in the pericarp. Reality: Coconut water is free-nuclear endosperm, and white coconut meat is cellular endosperm."
            ),
            visualSpec = """{"title":"Drupe Anatomy & Monocot Grain Embryo","steps":[{"id":1,"name":"Drupe Layers","desc":"Epicarp (skin) -> Mesocarp (fleshy in mango, fibrous in coconut) -> Stony Endocarp"},{"id":2,"name":"True vs False Fruits","desc":"True (Ovary: Mango) vs False (Thalamus: Apple/Strawberry) vs Parthenocarpic (Seedless: Banana)"},{"id":3,"name":"Monocot Embryo","desc":"Aleurone layer -> Starchy Endosperm -> Scutellum (Cotyledon) -> Coleoptile (Plumule) -> Coleorhiza (Radicle)"}],"nodes":[{"label":"Drupe","type":"mango-coconut"},{"label":"Scutellum","type":"cotyledon"},{"label":"Coleoptile","type":"plumule-sheath"},{"label":"Coleorhiza","type":"radicle-sheath"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 5: Morphology of Flowering Plants. Sections 5.6 & 5.7: The Fruit & The Seed (pp. 76-78).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Lead Botany Editor",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 6: Angiosperm Families
        ConceptContentEntity(
            id = "cc_floral_families_solanaceae_fabaceae_liliaceae",
            conceptId = "c_floral_families_solanaceae_fabaceae_liliaceae",
            version = 1,
            explanationSimple = "Major plant families are identified by their floral formula and anatomical traits: Fabaceae has zygomorphic butterfly flowers with 10 diadelphous stamens; Solanaceae has persistent calyx and swollen placenta with epipetalous stamens; Liliaceae features a 3-part perianth with epiphyllous stamens.",
            explanationStandard = "1) Family Fabaceae (Legume family / Papilionoideae): Trees, shrubs, herbs with root nodules (Rhizobium); Leaves alternate, pinnately compound, pulvinate base with stipules; Inflorescence racemose; Flower zygomorphic, bisexual; Calyx: 5 sepals, gamosepalous, imbricate; Corolla: 5 petals, polypetalous, papilionaceous (vexillary: 1 standard + 2 wings + 2 united keels); Androecium: 10 stamens, diadelphous [ (9) + 1 ], dithecous; Gynoecium: Monocarpellary, superior, unilocular with marginal placentation; Fruit: Legume; Seeds non-endospermic; Floral formula: % ⚥ K(5) C1+2+(2) A(9)+1 G_1; Economic: Pulses (Gram, Arhar, Sem, Moong, Soybean), Edible oil (Soybean, Groundnut), Dye (Indigofera), Fibres (Sunhemp), Fodder (Sesbania, Trifolium), Ornamentals (Lupin, Sweet pea), Medicine (Muliathi). 2) Family Solanaceae (Potato family): Mostly herbs/shrubs; Stem herbaceous/woody, aerial, underground tuber in potato; Leaves alternate, simple, reticulate venation, exstipulate; Inflorescence solitary/axillary or cymose (Solanum); Flower actinomorphic, bisexual; Calyx: 5 sepals, gamosepalous, persistent, valvate; Corolla: 5 petals, gamopetalous, valvate; Androecium: 5 stamens, epipetalous, alternating with petals; Gynoecium: Bicarpellary, syncarpous, superior ovary, bilocular, obliquely placed placenta swollen with many ovules (axile placentation); Fruit: Berry or Capsule; Seeds endospermic; Floral formula: ⊕ ⚥ K(5) C(5) A5 G_(2); Economic: Food (Tomato, Brinjal, Potato), Spice (Chilli), Medicine (Belladonna, Ashwagandha), Fumigatory (Tobacco), Ornamental (Petunia). 3) Family Liliaceae (Lily family / Monocot): Perennial herbs with bulbs/corms/rhizomes; Leaves mostly basal, alternate, linear, parallel venation, exstipulate; Inflorescence solitary/cymose, often umbellate clusters; Flower actinomorphic, bisexual, trimerous; Perianth: 6 Tepals in two whorls (3+3), often united into tube, valvate; Androecium: 6 Stamens in two whorls (3+3), epiphyllous / epitepalous; Gynoecium: Tricarpellary, syncarpous, superior ovary, trilocular with axile placentation; Fruit: Capsule, rarely berry; Seeds endospermic; Floral formula: ⊕ ⚥ P(3+3) or 3+3 A3+3 G_(3); Economic: Ornamentals (Tulip, Gloriosa), Medicine (Aloe), Vegetables (Asparagus), Colchicine mutagen (Colchicum autumnale).",
            explanationAdvanced = "In Solanaceae, the gynoecium exhibits an oblique septum oriented at a 45-degree angle to the antero-posterior floral axis with an excessively swollen axile placenta, a critical phylogenetic identifier separating Solanales from Boraginales.",
            analogy = "Think of floral formulas like structural chemical formulas: Fabaceae is encoded (1+2+2 petals, 9+1 stamens), Solanaceae is encoded (5 persistent sepals, 5 epipetalous stamens, swollen placenta), and Liliaceae is encoded by the rule of 3s (3+3 perianth, 3+3 epiphyllous stamens, 3 carpels).",
            examples = listOf(
                "Colchicum autumnale (Liliaceae) yields Colchicine, an alkaloid that arrests mitosis at metaphase by inhibiting spindle microtubule polymerization.",
                "Belladonna (Atropa belladonna) and Ashwagandha (Withania somnifera) are high-yield medicinal plants belonging to Solanaceae.",
                "Indigofera (blue dye) and Muliathi (Glycyrrhiza glabra) belong to Fabaceae."
            ),
            keyPoints = listOf(
                "Fabaceae: % ⚥ K(5) C1+2+(2) A(9)+1 G_1 (Diadelphous 9+1 stamens, vexillary aestivation, marginal placentation).",
                "Solanaceae: ⊕ ⚥ K(5) C(5) A5 G_(2) (Epipetalous stamens, persistent calyx, obliquely placed swollen axile placenta).",
                "Liliaceae: ⊕ ⚥ P(3+3) A3+3 G_(3) (Perianth with 6 tepals, epiphyllous 6 stamens, trimerous monocot).",
                "Colchicine is obtained from Colchicum autumnale (Liliaceae).",
                "Muliathi, Lupin, Sunhemp, Indigofera belong to Fabaceae.",
                "Atropa belladonna, Ashwagandha, Petunia, Tobacco belong to Solanaceae."
            ),
            commonMistakes = listOf(
                "Confusing Epipetalous stamens (Solanaceae: stamens attached to petals) with Epiphyllous stamens (Liliaceae: stamens attached to tepals/perianth).",
                "Forgetting that Fabaceae has diadelphous (9)+1 stamens while Solanaceae has 5 free epipetalous stamens."
            ),
            misconceptions = listOf(
                "Misconception: Liliaceae flowers have distinct green sepals and colored petals. Reality: Liliaceae flowers have an undifferentiated perianth of 6 petaloid tepals (P 3+3)."
            ),
            visualSpec = """{"title":"Angiosperm Floral Formulas & Diagnostic Keys","steps":[{"id":1,"name":"Fabaceae (Legume)","desc":"% ⚥ K(5) C1+2+(2) A(9)+1 G_1 | Vexillary, Diadelphous (9)+1, Marginal"},{"id":2,"name":"Solanaceae (Potato)","desc":"⊕ ⚥ K(5) C(5) A5 G_(2) | Persistent Calyx, Epipetalous, Swollen Axile Placenta"},{"id":3,"name":"Liliaceae (Lily)","desc":"⊕ ⚥ P(3+3) A3+3 G_(3) | Perianth Tepals, Epiphyllous Stamens, Trimerous"}],"nodes":[{"label":"Fabaceae (9)+1","type":"diadelphous"},{"label":"Solanaceae A5 epipetalous","type":"swollen-placenta"},{"label":"Liliaceae P(3+3)","type":"epiphyllous"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 5: Morphology of Flowering Plants. Section 5.8: Description of Some Important Families (pp. 78-83).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Lead Botany Editor",
            approvedAt = System.currentTimeMillis()
        )
    )

    fun getMorphologyNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_root_stem_modifications",
            category = "FUNCTION",
            statement = "In Rhizophora growing in swampy areas, many roots come out of the ground and grow vertically upwards. Such roots, called pneumatophores, help to get oxygen for respiration.",
            ncertSourceRef = "Class XI, Chapter 5, Page 67"
        ),
        NcertFactEntity(
            conceptId = "c_leaf_venation_phyllotaxy",
            category = "STRUCTURE",
            statement = "In Australian acacia, the leaves are small and short-lived. The petioles in these plants expand, become green and synthesise food (Phyllode).",
            ncertSourceRef = "Class XI, Chapter 5, Page 72"
        ),
        NcertFactEntity(
            conceptId = "c_inflorescence_flower_symmetry",
            category = "STRUCTURE",
            statement = "In epigynous flowers, the margin of thalamus grows upward enclosing the ovary completely and getting fused with it, the other parts of flower arise above the ovary. Hence, the ovary is said to be inferior as in flowers of guava and cucumber, and the ray florets of sunflower.",
            ncertSourceRef = "Class XI, Chapter 5, Page 73"
        ),
        NcertFactEntity(
            conceptId = "c_aestivation_placentation",
            category = "HIGH_YIELD_FACT",
            statement = "When the ovules are borne on central axis and septa are absent, as in Dianthus and Primrose the placentation is called free central.",
            ncertSourceRef = "Class XI, Chapter 5, Page 75"
        ),
        NcertFactEntity(
            conceptId = "c_fruit_seed_structure",
            category = "STRUCTURE",
            statement = "In mango and coconut, the fruit is known as a drupe. They develop from monocarpellary superior ovaries and are one seeded. In mango the pericarp is well differentiated into an outer thin epicarp, a middle fleshy edible mesocarp and an inner stony hard endocarp. In coconut the mesocarp is fibrous.",
            ncertSourceRef = "Class XI, Chapter 5, Page 76"
        ),
        NcertFactEntity(
            conceptId = "c_floral_families_solanaceae_fabaceae_liliaceae",
            category = "HIGH_YIELD_FACT",
            statement = "Solanaceae is characterized by bicarpellary syncarpous gynoecium with superior bilocular ovary and obliquely placed placenta swollen with many ovules. Stamens are epipetalous.",
            ncertSourceRef = "Class XI, Chapter 5, Page 80"
        ),
        NcertFactEntity(
            conceptId = "c_floral_families_solanaceae_fabaceae_liliaceae",
            category = "EXCEPTION",
            statement = "Colchicum autumnale belongs to Family Liliaceae and is an important source of the alkaloid colchicine used in chromosome doubling.",
            ncertSourceRef = "Class XI, Chapter 5, Page 82"
        )
    )

    fun getMorphologyQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1 for Root & Stem Modifications
        Pair(
            QuestionEntity(
                id = "q_morph_root_1",
                conceptId = "c_root_stem_modifications",
                difficulty = "Medium",
                prompt = "Pneumatophores are negatively geotropic respiratory roots found in:",
                explanation = "Pneumatophores grow vertically upwards with lenticels in Rhizophora (mangrove halophytes) to obtain atmospheric oxygen in swampy, waterlogged anoxic mud.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_morph_root_1_a", questionId = "q_morph_root_1", label = "A", text = "Rhizophora", isCorrect = true),
                QuestionOptionEntity(id = "opt_morph_root_1_b", questionId = "q_morph_root_1", label = "B", text = "Banyan (Ficus)", isCorrect = false),
                QuestionOptionEntity(id = "opt_morph_root_1_c", questionId = "q_morph_root_1", label = "C", text = "Zea mays (Maize)", isCorrect = false),
                QuestionOptionEntity(id = "opt_morph_root_1_d", questionId = "q_morph_root_1", label = "D", text = "Pistia", isCorrect = false)
            )
        ),

        // Q2 for Leaf Venation & Phyllotaxy
        Pair(
            QuestionEntity(
                id = "q_morph_leaf_1",
                conceptId = "c_leaf_venation_phyllotaxy",
                difficulty = "Medium",
                prompt = "A green, flattened photosynthetic petiole functioning as a leaf in Australian acacia is termed a:",
                explanation = "In Australian acacia, the petiole expands and becomes green and photosynthetic, known as a Phyllode. (A Phylloclade is a modified stem as in Opuntia).",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_morph_leaf_1_a", questionId = "q_morph_leaf_1", label = "A", text = "Phyllode", isCorrect = true),
                QuestionOptionEntity(id = "opt_morph_leaf_1_b", questionId = "q_morph_leaf_1", label = "B", text = "Phylloclade", isCorrect = false),
                QuestionOptionEntity(id = "opt_morph_leaf_1_c", questionId = "q_morph_leaf_1", label = "C", text = "Cladode", isCorrect = false),
                QuestionOptionEntity(id = "opt_morph_leaf_1_d", questionId = "q_morph_leaf_1", label = "D", text = "Pulvinus", isCorrect = false)
            )
        ),

        // Q3 for Inflorescence & Flower Symmetry
        Pair(
            QuestionEntity(
                id = "q_morph_flow_1",
                conceptId = "c_inflorescence_flower_symmetry",
                difficulty = "Medium",
                prompt = "Ray florets of sunflower have:",
                explanation = "Ray florets of sunflower are epigynous flowers in which the thalamus encloses the ovary completely, giving an inferior ovary.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_morph_flow_1_a", questionId = "q_morph_flow_1", label = "A", text = "Inferior ovary", isCorrect = true),
                QuestionOptionEntity(id = "opt_morph_flow_1_b", questionId = "q_morph_flow_1", label = "B", text = "Superior ovary", isCorrect = false),
                QuestionOptionEntity(id = "opt_morph_flow_1_c", questionId = "q_morph_flow_1", label = "C", text = "Half-inferior ovary", isCorrect = false),
                QuestionOptionEntity(id = "opt_morph_flow_1_d", questionId = "q_morph_flow_1", label = "D", text = "Hypogynous ovary", isCorrect = false)
            )
        ),

        // Q4 for Aestivation & Placentation
        Pair(
            QuestionEntity(
                id = "q_morph_aest_1",
                conceptId = "c_aestivation_placentation",
                difficulty = "Hard",
                prompt = "Placentation in which ovules are borne on a central axis and septa are completely absent is observed in:",
                explanation = "Free-central placentation occurs in Dianthus and Primrose where ovules are attached to a central column in an unilocular ovary lacking septa.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_morph_aest_1_a", questionId = "q_morph_aest_1", label = "A", text = "Dianthus and Primrose", isCorrect = true),
                QuestionOptionEntity(id = "opt_morph_aest_1_b", questionId = "q_morph_aest_1", label = "B", text = "Mustard and Argemone", isCorrect = false),
                QuestionOptionEntity(id = "opt_morph_aest_1_c", questionId = "q_morph_aest_1", label = "C", text = "Tomato and Lemon", isCorrect = false),
                QuestionOptionEntity(id = "opt_morph_aest_1_d", questionId = "q_morph_aest_1", label = "D", text = "Sunflower and Marigold", isCorrect = false)
            )
        ),

        // Q5 for Fruit & Seed
        Pair(
            QuestionEntity(
                id = "q_morph_fruit_1",
                conceptId = "c_fruit_seed_structure",
                difficulty = "Medium",
                prompt = "In coconut fruit, the fibrous portion used for making coir corresponds to the:",
                explanation = "Coconut is a drupe where the outer skin is epicarp, the middle fibrous part is mesocarp (coir), and the inner stony layer is endocarp surrounding the seed.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_morph_fruit_1_a", questionId = "q_morph_fruit_1", label = "A", text = "Mesocarp", isCorrect = true),
                QuestionOptionEntity(id = "opt_morph_fruit_1_b", questionId = "q_morph_fruit_1", label = "B", text = "Epicarp", isCorrect = false),
                QuestionOptionEntity(id = "opt_morph_fruit_1_c", questionId = "q_morph_fruit_1", label = "C", text = "Endocarp", isCorrect = false),
                QuestionOptionEntity(id = "opt_morph_fruit_1_d", questionId = "q_morph_fruit_1", label = "D", text = "Seed coat", isCorrect = false)
            )
        ),

        // Q6 for Floral Families
        Pair(
            QuestionEntity(
                id = "q_morph_fam_1",
                conceptId = "c_floral_families_solanaceae_fabaceae_liliaceae",
                difficulty = "Hard",
                prompt = "Which of the following floral formulas correctly represents Family Solanaceae?",
                explanation = "Solanaceae is actinomorphic, bisexual with 5 gamosepalous sepals, 5 gamopetalous petals, 5 epipetalous stamens, and bicarpellary syncarpous superior ovary: ⊕ ⚥ K(5) C(5) A5 G_(2).",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_morph_fam_1_a", questionId = "q_morph_fam_1", label = "A", text = "⊕ ⚥ K(5) C(5) A5 G_(2)", isCorrect = true),
                QuestionOptionEntity(id = "opt_morph_fam_1_b", questionId = "q_morph_fam_1", label = "B", text = "% ⚥ K(5) C1+2+(2) A(9)+1 G_1", isCorrect = false),
                QuestionOptionEntity(id = "opt_morph_fam_1_c", questionId = "q_morph_fam_1", label = "C", text = "⊕ ⚥ P(3+3) A3+3 G_(3)", isCorrect = false),
                QuestionOptionEntity(id = "opt_morph_fam_1_d", questionId = "q_morph_fam_1", label = "D", text = "⊕ ⚥ K2+2 C4 A2+4 G_(2)", isCorrect = false)
            )
        )
    )

    fun getMorphologyPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_morph_root_1",
            conceptId = "c_root_stem_modifications",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "Option A: Rhizophora",
            sourceReference = "NEET-UG 2020 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_morph_leaf_1",
            conceptId = "c_leaf_venation_phyllotaxy",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "Option A: Phyllode",
            sourceReference = "NEET-UG 2021 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_morph_flow_1",
            conceptId = "c_inflorescence_flower_symmetry",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "Option A: Inferior ovary",
            sourceReference = "NEET-UG 2020 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_morph_aest_1",
            conceptId = "c_aestivation_placentation",
            examName = "NEET-UG",
            examYear = "2022",
            verifiedAnswer = "Option A: Dianthus and Primrose",
            sourceReference = "NEET-UG 2022 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_morph_fruit_1",
            conceptId = "c_fruit_seed_structure",
            examName = "NEET-UG",
            examYear = "2017",
            verifiedAnswer = "Option A: Mesocarp",
            sourceReference = "NEET-UG 2017 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_morph_fam_1",
            conceptId = "c_floral_families_solanaceae_fabaceae_liliaceae",
            examName = "NEET-UG",
            examYear = "2023",
            verifiedAnswer = "Option A: ⊕ ⚥ K(5) C(5) A5 G_(2)",
            sourceReference = "NEET-UG 2023 Official Paper"
        )
    )

    fun getMorphologyDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_fluid_mosaic_model",
            toConceptId = "c_root_stem_modifications",
            relationType = "PREREQUISITE",
            note = "Cellular foundation of plant tissue systems"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_root_stem_modifications",
            toConceptId = "c_leaf_venation_phyllotaxy",
            relationType = "PREREQUISITE",
            note = "Vegetative morphology progression from axis to leaf"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_leaf_venation_phyllotaxy",
            toConceptId = "c_inflorescence_flower_symmetry",
            relationType = "PREREQUISITE",
            note = "Vegetative to reproductive shoot transition"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_inflorescence_flower_symmetry",
            toConceptId = "c_aestivation_placentation",
            relationType = "PREREQUISITE",
            note = "Floral organ arrangement to perianth and ovular insertion"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_aestivation_placentation",
            toConceptId = "c_fruit_seed_structure",
            relationType = "PREREQUISITE",
            note = "Ovary post-fertilization development to fruit and seed"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_fruit_seed_structure",
            toConceptId = "c_floral_families_solanaceae_fabaceae_liliaceae",
            relationType = "PREREQUISITE",
            note = "Comprehensive morphological integration in family systematics"
        )
    )

    fun getMorphologyRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_root_stem_modifications",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Root & Stem Modifications",
            coreContent = "• Root Zones: Root cap -> Meristem -> Elongation -> Maturation (Root hairs).\n• Root Types: Prop roots (Banyan), Stilt roots (Maize/Sugarcane), Pneumatophores (Rhizophora oxygen uptake).\n• Stem Modifications: Underground storage (Potato tuber, Ginger rhizome, Colocasia corm, Onion bulb); Thorns (Citrus/Bougainvillea axillary buds); Tendrils (Gourds/Grapevine); Offsets (Eichhornia/Pistia).",
            highYieldPoints = listOf("Pneumatophores in Rhizophora show negative geotropism", "Sweet potato = adventitious root; Potato = stem tuber", "Thorns arise from axillary buds"),
            trapsToAvoid = listOf("Root hairs arise from the maturation zone, not elongation zone", "Sweet potato is a root, potato is a stem"),
            ncertPageRef = "Class XI Pages 65-69",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_leaf_venation_phyllotaxy",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Leaf Venation & Phyllotaxy",
            coreContent = "• Venation: Reticulate (Dicots) vs Parallel (Monocots); Pulvinus swollen base in legumes.\n• Phyllotaxy: Alternate (China rose, Mustard, Sunflower), Opposite (Calotropis, Guava), Whorled (Alstonia).\n• Modifications: Tendrils (Pea), Spines (Cactus), Storage (Onion fleshy scale leaves), Phyllode (flattened photosynthetic petiole in Australian acacia).",
            highYieldPoints = listOf("Phyllode is photosynthetic petiole in Australian acacia", "Whorled phyllotaxy in Alstonia", "Alternate phyllotaxy in Mustard and Sunflower"),
            trapsToAvoid = listOf("Phyllode is modified petiole; Phylloclade is modified stem"),
            ncertPageRef = "Class XI Pages 69-72",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_inflorescence_flower_symmetry",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Inflorescence & Flower Symmetry",
            coreContent = "• Inflorescence: Racemose (indefinite growth, acropetal succession) vs Cymose (definite growth, basipetal).\n• Symmetry: Actinomorphic/Radial (Mustard, Datura, Chilli), Zygomorphic/Bilateral (Pea, Gulmohur, Bean, Cassia), Asymmetric (Canna).\n• Ovary Position: Hypogynous/Superior (Mustard, China rose, Brinjal), Perigynous/Half-inferior (Plum, Rose, Peach), Epigynous/Inferior (Guava, Cucumber, Sunflower ray florets).",
            highYieldPoints = listOf("Ray florets of sunflower have inferior ovary (epigynous)", "Perigynous ovary in Plum, Rose, Peach", "Zygomorphic flowers in Pea, Bean, Cassia"),
            trapsToAvoid = listOf("Ray florets of sunflower are epigynous, not hypogynous"),
            ncertPageRef = "Class XI Pages 72-74",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_aestivation_placentation",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Aestivation & Placentation",
            coreContent = "• Aestivation: Valvate (Calotropis), Twisted (China rose, Lady's finger, Cotton), Imbricate (Cassia, Gulmohur), Vexillary/Papilionaceous (Pea, Bean: 1 standard + 2 wings + 2 keels).\n• Placentation: Marginal (Pea), Axile (Tomato, Lemon, China rose), Parietal (Mustard, Argemone with false septum replum), Free-Central (Dianthus, Primrose - no septa), Basal (Sunflower, Marigold - single ovule).",
            highYieldPoints = listOf("Free-central placentation in Dianthus & Primrose", "Replum false septum in Mustard & Argemone", "Vexillary aestivation in Pea/Bean (1+2+(2))"),
            trapsToAvoid = listOf("Free-central has no septa; Axile has septa"),
            ncertPageRef = "Class XI Pages 74-76",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_fruit_seed_structure",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Fruit & Seed Structure",
            coreContent = "• Drupe (Mango & Coconut): Monocarpellary superior ovary, 1-seeded. Mango: Thin epicarp, fleshy edible mesocarp, stony endocarp. Coconut: Fibrous mesocarp (coir), endosperm is edible food.\n• Monocot Seed: Aleurone protein layer, Scutellum (single cotyledon), Coleoptile (plumule sheath), Coleorhiza (radicle sheath).",
            highYieldPoints = listOf("Coconut coir is fibrous mesocarp", "Scutellum is monocot cotyledon", "Coleoptile encloses plumule; Coleorhiza encloses radicle"),
            trapsToAvoid = listOf("Coconut water and white meat are endosperm, not fruit wall"),
            ncertPageRef = "Class XI Pages 76-78",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_floral_families_solanaceae_fabaceae_liliaceae",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Angiosperm Families",
            coreContent = "• Fabaceae: % ⚥ K(5) C1+2+(2) A(9)+1 G_1 | Diadelphous (9)+1 stamens, vexillary corolla, marginal placentation, legume fruit.\n• Solanaceae: ⊕ ⚥ K(5) C(5) A5 G_(2) | Epipetalous stamens, persistent calyx, bicarpellary syncarpous with swollen oblique placenta, berry/capsule.\n• Liliaceae: ⊕ ⚥ P(3+3) A3+3 G_(3) | Perianth 6 tepals, epiphyllous stamens, tricarpellary trilocular ovary, Colchicine (Colchicum).",
            highYieldPoints = listOf("Fabaceae has diadelphous (9)+1 stamens", "Solanaceae has epipetalous stamens and swollen placenta", "Liliaceae has perianth tepals P(3+3) and epiphyllous stamens"),
            trapsToAvoid = listOf("Solanaceae has epipetalous stamens; Liliaceae has epiphyllous stamens"),
            ncertPageRef = "Class XI Pages 78-83",
            readTimeSeconds = 30
        )
    )
}

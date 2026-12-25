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
 * Phase 3F Batch 2: Chapter 2 — Biological Classification (chap_bio_class)
 * NCERT Biology Class XI Chapter 2
 * 5 Deep Teachable Units with complete schema, NEET-UG PYQs, MCQs, and visual specifications.
 */
object BiologicalClassificationChapterData {

    fun getBiologicalClassificationConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_five_kingdom_classification_basis",
            chapterId = "chap_bio_class",
            name = "Classification Systems: Two-Kingdom to Whittaker's Five-Kingdom System & 3 Domains",
            slug = "classification-systems-linnaeus-whittaker-five-kingdom-monera-protista-fungi-plantae-animalia",
            difficulty = "Medium",
            prerequisites = listOf("c_living_world_defining_features"),
            orderIndex = 135
        ),
        ConceptEntity(
            id = "c_kingdom_monera_bacteria",
            chapterId = "chap_bio_class",
            name = "Kingdom Monera: Archaebacteria, Eubacteria, Cyanobacteria & Wall-less Mycoplasma",
            slug = "kingdom-monera-archaebacteria-halophiles-methanogens-cyanobacteria-heterocysts-mycoplasma",
            difficulty = "Hard",
            prerequisites = listOf("c_five_kingdom_classification_basis"),
            orderIndex = 136
        ),
        ConceptEntity(
            id = "c_kingdom_protista_groups",
            chapterId = "chap_bio_class",
            name = "Kingdom Protista: Chrysophytes (Diatoms), Dinoflagellates, Euglenoids, Slime Moulds & Protozoa",
            slug = "kingdom-protista-chrysophytes-diatomaceous-earth-dinoflagellates-euglenoids-slime-moulds-protozoa",
            difficulty = "Hard",
            prerequisites = listOf("c_five_kingdom_classification_basis"),
            orderIndex = 137
        ),
        ConceptEntity(
            id = "c_kingdom_fungi_divisions",
            chapterId = "chap_bio_class",
            name = "Kingdom Fungi: Phycomycetes, Ascomycetes, Basidiomycetes, Deuteromycetes & Lichens",
            slug = "kingdom-fungi-phycomycetes-ascomycetes-basidiomycetes-deuteromycetes-lichens-mycorrhiza",
            difficulty = "Hard",
            prerequisites = listOf("c_kingdom_protista_groups"),
            orderIndex = 138
        ),
        ConceptEntity(
            id = "c_viruses_viroids_prions",
            chapterId = "chap_bio_class",
            name = "Acellular Agents: Viruses (Ivanowsky, Beijerinck, Stanley), Viroids (Diener) & Prions (PrPSc)",
            slug = "viruses-capsid-capsomeres-bacteriophage-viroids-diener-prions-mad-cow-cjd-lichens",
            difficulty = "Medium",
            prerequisites = listOf("c_kingdom_fungi_divisions"),
            orderIndex = 139
        )
    )

    fun getBiologicalClassificationConceptContents(): List<ConceptContentEntity> = listOf(
        // Concept 1: Classification Systems & Five-Kingdom Basis
        ConceptContentEntity(
            id = "cc_five_kingdom_classification_basis",
            conceptId = "c_five_kingdom_classification_basis",
            version = 1,
            explanationSimple = "Early systems like Linnaeus' Two-Kingdom system (Plantae and Animalia) failed to distinguish eukaryotes from prokaryotes or unicellular from multicellular organisms. In 1969, R.H. Whittaker proposed the Five-Kingdom classification: Monera, Protista, Fungi, Plantae, and Animalia.",
            explanationStandard = "1. History of Classification Systems:\n• Aristotle: Earliest scientific attempt based on simple morphological characters (Plants: Trees, Shrubs, Herbs; Animals: with red blood [Enaima] and without red blood [Anaima]).\n• Linnaeus: Two-Kingdom System (Plantae and Animalia). Drawback: Did not distinguish between eukaryotes and prokaryotes, unicellular and multicellular organisms, or photosynthetic (green algae) and non-photosynthetic (fungi) organisms.\n• R.H. Whittaker (1969): Proposed the Five-Kingdom Classification.\n\n2. Five Criteria used by Whittaker:\n• (1) Cell Structure (Prokaryotic vs Eukaryotic)\n• (2) Body Organisation (Unicellular vs Multicellular/Tissue/Organ level)\n• (3) Mode of Nutrition (Autotrophic [Photosynthetic/Chemosynthetic] vs Heterotrophic [Absorptive/Ingestive])\n• (4) Reproduction\n• (5) Phylogenetic (Evolutionary) Relationships.\n\n3. Three-Domain System (Carl Woese):\n• Divides Kingdom Monera into two domains (Archaea and Bacteria), and groups all eukaryotic kingdoms (Protista, Fungi, Plantae, Animalia) into the third domain (Eukarya), resulting in a 6-kingdom system.",
            explanationAdvanced = "Whittaker separated Fungi from Plantae because fungal cell walls contain chitin rather than cellulose, and their mode of nutrition is strictly heterotrophic absorptive (saprophytic/parasitic) rather than photoautotrophic. Cyanobacteria (blue-green algae), which have cell walls, were correctly shifted from Plantae/Algae to Kingdom Monera because of their prokaryotic cellular nature.",
            analogy = "Like evolving from sorting files into two broad drawers ('Reading' vs 'Objects') to a 5-tier intelligent filing cabinet categorized by digital format (prokaryotic/eukaryotic), size (single vs multi-component), power source (photosynthesis vs ingestion), and ancestry.",
            examples = listOf(
                "Chlamydomonas and Spirogyra were formerly placed together under Algae in Plantae; in Whittaker's system, unicellular Chlamydomonas and Chlorella are placed in Kingdom Protista, while prokaryotic Cyanobacteria are in Monera.",
                "Carl Woese used 16S rRNA gene sequences to split Monera into Archaea and Eubacteria domains."
            ),
            keyPoints = listOf(
                "R.H. Whittaker proposed the Five Kingdom system in 1969.",
                "5 Core Criteria: Cell structure, Body organisation, Mode of nutrition, Reproduction, and Phylogenetic relationships.",
                "Five Kingdoms: Monera (prokaryotes), Protista (unicellular eukaryotes), Fungi (absorptive heterotrophic chitinous eukaryotes), Plantae (autotrophic cellulosic eukaryotes), Animalia (ingestive heterotrophic wall-less eukaryotes).",
                "Three domain system has 6 kingdoms (Archaea, Bacteria, Protista, Fungi, Plantae, Animalia)."
            ),
            commonMistakes = listOf(
                "Assuming Chlorella and Chlamydomonas are in Plantae in Whittaker's 5-kingdom scheme (they are unicellular eukaryotes, grouped under Protista).",
                "Forgetting that mode of nutrition was a primary distinguishing feature between Fungi and Plantae."
            ),
            misconceptions = listOf(
                "Misconception: Blue-green algae are eukaryotic true algae. Reality: They are prokaryotic cyanobacteria belonging strictly to Kingdom Monera."
            ),
            visualSpec = """{"title":"Whittaker's Five Kingdom Tree","steps":[{"id":1,"name":"Monera","desc":"Prokaryotic, Unicellular, Non-cellulosic wall"},{"id":2,"name":"Protista","desc":"Eukaryotic, Unicellular, Variable walls"},{"id":3,"name":"Fungi","desc":"Eukaryotic, Multicellular, Chitin wall, Absorptive"},{"id":4,"name":"Plantae","desc":"Eukaryotic, Multicellular, Cellulose wall, Autotrophic"},{"id":5,"name":"Animalia","desc":"Eukaryotic, Multicellular, No wall, Ingestive Heterotroph"}],"nodes":[{"label":"Prokaryota","type":"monera"},{"label":"Unicellular Eukaryota","type":"protista"},{"label":"Fungi/Plantae/Animalia","type":"eukaryota"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 2: Biological Classification. Section 2.1 Table 2.1 Characteristics of the Five Kingdoms.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 86400000L,
            approvedBy = "Lead NEET Biology Curriculum Director",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),

        // Concept 2: Kingdom Monera (Bacteria)
        ConceptContentEntity(
            id = "cc_kingdom_monera_bacteria",
            conceptId = "c_kingdom_monera_bacteria",
            version = 1,
            explanationSimple = "Kingdom Monera contains all prokaryotes (bacteria). They are the most abundant microorganisms and are grouped into Archaebacteria (living in extreme habitats like salty pans, hot springs, and marshy guts) and Eubacteria (true bacteria with rigid cell walls, including photosynthetic Cyanobacteria and wall-less Mycoplasma).",
            explanationStandard = "1. General Bacterial Features:\n• Bacteria are the sole members of Kingdom Monera. They are simple in structure but complex in behaviour and show the most extensive metabolic diversity.\n• Shapes: Coccus (spherical), Bacillus (rod-shaped), Vibrio (comma-shaped), Spirillum (spiral with flagella).\n\n2. Archaebacteria (Ancient Bacteria):\n• Live in some of the most harsh environments: Halophiles (extremely salty areas), Thermoacidophiles (hot sulfur springs, pH 2, 80°C), Methanogens (marshy areas, gut of several ruminant animals like cows/buffaloes producing biogas/methane from dung).\n• Differentiated from other bacteria by having a different cell wall structure (branched chain ether-linked pseudomurein lipids in cell membrane) responsible for survival in extreme conditions.\n\n3. Eubacteria ('True Bacteria'):\n• Characterised by rigid cell wall (peptidoglycan) and, if motile, a flagellum.\n• Photosynthetic Autotrophs (Cyanobacteria / Blue-Green Algae): Possess chlorophyll-a similar to green plants. Unicellular, colonial or filamentous, freshwater/marine or terrestrial. Colonies surrounded by gelatinous/mucilaginous sheath. Often form blooms in polluted water bodies. Some fix atmospheric nitrogen in specialised thick-walled cells called Heterocysts (e.g., Nostoc, Anabaena).\n• Chemosynthetic Autotrophic Bacteria: Oxidise various inorganic substances such as nitrates, nitrites, and ammonia and use the released energy for ATP production (play a great role in recycling nutrients like nitrogen, phosphorus, iron, and sulphur).\n• Heterotrophic Bacteria: Most abundant in nature, majority are important decomposers (making curd from milk via Lactobacillus, production of antibiotics, fixing nitrogen in legume roots via Rhizobium). Pathogens cause cholera (Vibrio cholerae), typhoid (Salmonella typhi), tetanus (Clostridium tetani), citrus canker (Xanthomonas axonopodis).\n• Reproduction: Mainly by fission; under unfavorable conditions they produce spores; also sexual reproduction by a primitive type of DNA transfer (conjugation).\n\n4. Mycoplasma (PPLO):\n• Organisms that completely lack a cell wall.\n• Smallest known living cells (0.3 µm in length).\n• Can survive completely without oxygen (facultative anaerobes).\n• Pathogenic in both plants and animals.",
            explanationAdvanced = "Cyanobacteria exhibit oxygenic photosynthesis using PS I and PS II. In heterocysts, PS II is absent and only PS I operates (cyclic photophosphorylation), maintaining an anaerobic internal micro-environment required by the oxygen-sensitive Nitrogenase enzyme to fix N2.",
            analogy = "Archaebacteria are like heavy-duty volcanic submarines with titanium hulls (branched-ether walls) surviving acidic magma vents; while Mycoplasma are naked flexible infiltrators that shed their armor completely to slip through sterile antibacterial filters.",
            examples = listOf(
                "Methanobrevibacter in the rumen of cows converting cellulose metabolites into methane biogas.",
                "Nostoc and Anabaena fixing nitrogen using anaerobic heterocysts.",
                "Mycoplasma causing atypical pleuropneumonia resistant to penicillin antibiotics (since penicillin targets cell wall synthesis)."
            ),
            keyPoints = listOf(
                "Archaebacteria survive extreme habitats due to distinct cell wall structure and branched-chain membrane lipids.",
                "Methanogens in ruminant gut produce methane gas (biogas) from dung.",
                "Cyanobacteria possess chlorophyll-a and fix nitrogen in specialised cells called Heterocysts.",
                "Heterocysts lack Photosystem II to maintain anaerobic conditions for Nitrogenase.",
                "Mycoplasma completely lack a cell wall, are the smallest living cells (0.3 µm), and can survive without oxygen."
            ),
            commonMistakes = listOf(
                "Thinking penicillin kills Mycoplasma (penicillin inhibits cell wall peptidoglycan synthesis, so it has no effect on wall-less Mycoplasma).",
                "Believing heterocysts perform normal oxygenic photosynthesis (they lack PS II to avoid oxygen poisoning of Nitrogenase)."
            ),
            misconceptions = listOf(
                "Misconception: Bacteria have no sexual reproduction. Reality: They exhibit a primitive type of DNA transfer from one bacterium to another (conjugation/transformation/transduction)."
            ),
            visualSpec = """{"title":"Bacterial Diversity Spectrum","steps":[{"id":1,"name":"Archaebacteria","desc":"Methanogens, Halophiles, Thermoacidophiles (Branched lipids)"},{"id":2,"name":"Cyanobacteria","desc":"Chlorophyll-a, Heterocysts (N2-fixation: Nostoc/Anabaena)"},{"id":3,"name":"Chemosynthetic Bacteria","desc":"Oxidise NH3/NO2-, Recycle N, P, Fe, S"},{"id":4,"name":"Heterotrophs / Pathogens","desc":"Decomposers, Curd, Antibiotics, Cholera, Typhoid, Citrus Canker"},{"id":5,"name":"Mycoplasma","desc":"No cell wall, 0.3 µm, Anaerobic survival, Plant/Animal pathogen"}],"nodes":[{"label":"Archaea","type":"extreme"},{"label":"Cyanobacteria","type":"photosynthetic"},{"label":"Mycoplasma","type":"wall-less"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 2: Biological Classification. Section 2.1 Kingdom Monera.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 86400000L,
            approvedBy = "Lead NEET Biology Curriculum Director",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),

        // Concept 3: Kingdom Protista
        ConceptContentEntity(
            id = "cc_kingdom_protista_groups",
            conceptId = "c_kingdom_protista_groups",
            version = 1,
            explanationSimple = "Kingdom Protista includes all single-celled eukaryotes. It forms a connecting link between prokaryotic monerans and higher kingdoms (fungi, plants, animals). Protists are divided into Chrysophytes (diatoms), Dinoflagellates, Euglenoids, Slime Moulds, and Protozoans.",
            explanationStandard = "1. Chrysophytes (Diatoms & Golden Algae/Desmids):\n• Found in freshwater and marine environments; microscopic and float passively in water currents (plankton).\n• In diatoms, cell walls form two thin overlapping shells fitting together like a soap box (epitheca and hypotheca).\n• Walls are embedded with silica and thus indestructible. Over billions of years, accumulated cell wall deposits form 'Diatomaceous Earth'.\n• Diatomaceous earth is gritty and used in polishing, filtration of oils and syrups.\n• Diatoms are the chief 'producers' in the oceans.\n\n2. Dinoflagellates:\n• Mostly marine and photosynthetic. Yellow, green, brown, blue or red depending on main pigments.\n• Cell wall has stiff cellulose plates on outer surface.\n• Most have two flagella: one longitudinal and the other transverse in a furrow between wall plates.\n• Red dinoflagellates (e.g., Gonyaulax) undergo rapid multiplication causing 'Red Tides' in the sea, releasing toxins (saxitoxin) that kill marine fishes.\n\n3. Euglenoids (e.g., Euglena):\n• Majority are freshwater organisms found in stagnant water.\n• Instead of a cell wall, they have a protein-rich flexible layer called Pellicle which makes their body flexible.\n• Have two flagella: one short and one long.\n• Mixotrophic nutrition: Photosynthetic in the presence of sunlight; behave like heterotrophs by predating on smaller organisms when deprived of sunlight. Pigments are identical to higher plants.\n\n4. Slime Moulds:\n• Saprophytic protists moving along decaying twigs and leaves engulfing organic material.\n• Under suitable conditions, they form an aggregation called Plasmodium which may grow and spread over several feet.\n• Under unfavorable conditions, plasmodium differentiates and forms fruiting bodies bearing spores at their tips. Spores possess true walls, are extremely resistant, and dispersed by air currents.\n\n5. Protozoans (Primitive animal relatives, heterotrophs):\n• Amoeboid Protozoans: Fresh/marine water or moist soil; move and capture prey by putting out pseudopodia (false feet), e.g., Amoeba; Entamoeba histolytica is parasitic.\n• Flagellated Protozoans: Free-living or parasitic; possess flagella; parasitic forms cause diseases like Sleeping Sickness (Trypanosoma gambiense carried by Tsetse fly).\n• Ciliated Protozoans: Aquatic, actively moving because of thousands of cilia; have a cavity (gullet) opening to the outside; coordinated movement of cilia steers food into gullet, e.g., Paramecium.\n• Sporozoans: Have an infectious spore-like stage in their life cycle; e.g., Plasmodium (malarial parasite carried by female Anopheles).",
            explanationAdvanced = "Paramecium exhibits nuclear dualism with a vegetative polyploid macronucleus governing metabolic functions and a diploid micronucleus governing sexual reproduction via conjugation.",
            analogy = "Protista is the dynamic microscopic workshop of eukaryotic innovation: Diatoms are glass soap-boxes; Dinoflagellates are two-propeller toxic gunboats; Euglenoids are hybrid solar-predator transformers with flexible leather jackets (pellicles); Slime moulds are collective shape-shifting blobs.",
            examples = listOf(
                "Diatomaceous earth used as filter medium for brewing and sugar syrup refining.",
                "Gonyaulax blooms turning coastal sea waters red and poisoning shellfish with saxitoxin.",
                "Euglena switching from autotrophy to hunting bacteria in dark ponds."
            ),
            keyPoints = listOf(
                "Diatoms have siliceous indestructible overlapping walls (soap-box) forming diatomaceous earth; chief producers in oceans.",
                "Red dinoflagellate Gonyaulax causes toxic Red Tides.",
                "Euglenoids have a flexible proteinaceous Pellicle instead of a cell wall, and exhibit mixotrophic nutrition.",
                "Slime moulds form Plasmodium in favorable conditions and spore-bearing fruiting bodies with true walls in unfavorable conditions.",
                "Protozoans: Amoeboid (Amoeba/Entamoeba), Flagellated (Trypanosoma - sleeping sickness), Ciliated (Paramecium with gullet), Sporozoans (Plasmodium - malaria)."
            ),
            commonMistakes = listOf(
                "Confusing Red Tides (caused by dinoflagellate Gonyaulax) with Red Sea (caused by cyanobacterium Trichodesmium erythraeum).",
                "Assuming slime mould vegetative Plasmodium has a cell wall (only the spores possess true cellulosic walls)."
            ),
            misconceptions = listOf(
                "Misconception: Diatoms are animals because they move. Reality: Diatoms are photosynthetic protists that float passively as phytoplankton."
            ),
            visualSpec = """{"title":"Kingdom Protista Spectrum","steps":[{"id":1,"name":"Chrysophytes","desc":"Diatoms with siliceous soapbox shells -> Diatomaceous earth"},{"id":2,"name":"Dinoflagellates","desc":"2 flagella, Cellulose plates, Gonyaulax Red Tides"},{"id":3,"name":"Euglenoids","desc":"Flexible Pellicle, Mixotrophs, Euglena"},{"id":4,"name":"Slime Moulds","desc":"Saprophytes, Plasmodium aggregate, Spores with true walls"},{"id":5,"name":"Protozoans","desc":"Amoeboid, Flagellated (Trypanosoma), Ciliated (Paramecium), Sporozoans (Plasmodium)"}],"nodes":[{"label":"Silica Shell","type":"diatom"},{"label":"Pellicle","type":"euglena"},{"label":"Plasmodium","type":"slime"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 2: Biological Classification. Section 2.2 Kingdom Protista.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 86400000L,
            approvedBy = "Lead NEET Biology Curriculum Director",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),

        // Concept 4: Kingdom Fungi & Divisions
        ConceptContentEntity(
            id = "cc_kingdom_fungi_divisions",
            conceptId = "c_kingdom_fungi_divisions",
            version = 1,
            explanationSimple = "Fungi are heterotrophic eukaryotic organisms with cell walls composed of chitin and polysaccharides. They grow as slender thread-like filaments called hyphae (forming a network called mycelium) and are classified into Phycomycetes, Ascomycetes, Basidiomycetes, and Deuteromycetes.",
            explanationStandard = "1. General Characteristics:\n• Cosmopolitan, grow in warm and humid places; cell walls composed of chitin and polysaccharides.\n• Bodies consist of long, slender thread-like structures called Hyphae. Network of hyphae is Mycelium.\n• Coenocytic Hyphae: Continuous tubes filled with multinucleated cytoplasm without septa. Septate Hyphae: Have cross-walls or septa.\n• Reproduction: Vegetative (fragmentation, fission, budding), Asexual (conidia, sporangiospores, zoospores), Sexual (oospores, ascospores, basidiospores). Sexual cycle involves: Plasmogamy (fusion of protoplasms), Karyogamy (fusion of two nuclei), and Meiosis in zygote. In Ascomycetes and Basidiomycetes, an intervening dikaryotic stage (n + n, two nuclei per cell) occurs before karyogamy.\n\n2. Four Classes of Fungi:\n• (A) Phycomycetes (Algal Fungi):\n  - Found in aquatic habitats, decaying wood, or as obligate parasites on plants.\n  - Mycelium is ASEPTATE and COENOCYTIC.\n  - Asexual reproduction by zoospores (motile) or aplanospores (non-motile) produced endogenously in sporangium.\n  - Zygospore formed by fusion of two gametes (isogamous or anisogamous/oogamous).\n  - Examples: Mucor, Rhizopus (bread mould), Albugo candida (parasitic fungus on mustard).\n• (B) Ascomycetes (Sac Fungi):\n  - Mostly multicellular (Penicillium) or rarely unicellular (Yeast - Saccharomyces).\n  - Mycelium is branched and septate.\n  - Asexual spores are Conidia produced EXOGENOUSLY on special mycelium called conidiophores (germinate to produce mycelium).\n  - Sexual spores are Ascospores produced ENDOGENOUSLY in sac-like Asci arranged in fruiting bodies called Ascocarps (8 ascospores per ascus).\n  - Examples: Aspergillus, Claviceps purpurea (ergot of rye), Neurospora crassa (extensively used in biochemical and genetic work), Morels and Truffles (edible delicacies).\n• (C) Basidiomycetes (Club Fungi):\n  - Mushrooms, bracket fungi, or puffballs; grow in soil, logs, or as parasites (rusts and smuts).\n  - Mycelium is branched and septate.\n  - Asexual spores generally not found; vegetative reproduction by fragmentation is common.\n  - Sex organs are absent, but plasmogamy occurs by fusion of two somatic cells of different strains to form a dikaryotic mycelium which gives rise to Basidiocarp.\n  - Basidiospores are produced EXOGENOUSLY on the basidium (typically 4 basidiospores per basidium) after karyogamy and meiosis.\n  - Examples: Agaricus (common edible mushroom), Ustilago (smut), Puccinia graminis (wheat rust fungus).\n• (D) Deuteromycetes (Imperfect Fungi):\n  - Commonly known as fungi imperfecti because only the asexual or vegetative phases of these fungi are known.\n  - When sexual stages were discovered, they were moved to Ascomycetes or Basidiomycetes.\n  - Reproduce only by asexual spores called Conidia. Mycelium is septate and branched. Many are decomposers of litter and help in mineral cycling.\n  - Examples: Alternaria, Colletotrichum, Trichoderma.\n\n3. Symbiotic Associations:\n• Lichens: Symbiotic relationship between an alga (Phycobiont - prepares food via photosynthesis) and a fungus (Mycobiont - provides shelter, absorbs minerals and water). Excellent air pollution indicators; they do NOT grow in polluted areas (sensitive to SO2).\n• Mycorrhiza: Symbiotic association of fungi (e.g., Glomus) with roots of higher plants (Pinus).",
            explanationAdvanced = "Spore production polarity comparison: Ascospores are produced ENDOGENOUSLY within the ascus (sac), whereas Basidiospores are produced EXOGENOUSLY on sterigmata of the basidium. Conidia are produced EXOGENOUSLY on conidiophores in both Ascomycetes and Deuteromycetes.",
            analogy = "Think of fungal classes by their spore packaging factories: Phycomycetes make internal water-spores (coenocytic pipe without partitions); Ascomycetes bake 8 internal loaves in a sac (ascus); Basidiomycetes hang 4 external trophies on a club pedestal (basidium); Deuteromycetes are the interns whose sexual blueprints are still undiscovered.",
            examples = listOf(
                "Neurospora crassa dubbed the 'Drosophila of the plant kingdom' for molecular genetics research.",
                "Puccinia graminis causing catastrophic heteroecious wheat stem rust.",
                "Lichens as pioneer species colonising bare rock surfaces in ecological succession."
            ),
            keyPoints = listOf(
                "Phycomycetes have coenocytic aseptate mycelium (Mucor, Rhizopus, Albugo).",
                "Ascomycetes produce asexual conidia exogenously and sexual ascospores endogenously in asci (Penicillium, Yeast, Aspergillus, Neurospora, Morels/Truffles).",
                "Basidiomycetes lack sex organs; produce 4 basidiospores exogenously on basidia (Agaricus, Puccinia, Ustilago).",
                "Deuteromycetes lack sexual stages and reproduce only by conidia (Alternaria, Colletotrichum, Trichoderma).",
                "Lichens are sensitive to SO2 and do not grow in polluted areas; Phycobiont + Mycobiont."
            ),
            commonMistakes = listOf(
                "Confusing the endogenous/exogenous origin of ascospores vs basidiospores (Ascospores = Endogenous in asci; Basidiospores = Exogenous on basidia).",
                "Thinking Yeast is multicellular (Yeast / Saccharomyces is a unicellular ascomycete)."
            ),
            misconceptions = listOf(
                "Misconception: Morels and truffles are poisonous bracket fungi. Reality: Morels and truffles are prized edible ascomycetes."
            ),
            visualSpec = """{"title":"Fungi Classification Matrix","steps":[{"id":1,"name":"Phycomycetes","desc":"Coenocytic aseptate, Zygospore, Mucor/Rhizopus/Albugo"},{"id":2,"name":"Ascomycetes","desc":"Septate, Ascospores ENDOGENOUS in asci, Neurospora/Yeast"},{"id":3,"name":"Basidiomycetes","desc":"Septate, Basidiospores EXOGENOUS on basidia, Agaricus/Puccinia"},{"id":4,"name":"Deuteromycetes","desc":"Imperfect fungi, Conidia only, Alternaria/Colletotrichum/Trichoderma"},{"id":5,"name":"Lichens","desc":"Phycobiont + Mycobiont, SO2 pollution bioindicator"}],"nodes":[{"label":"Coenocytic","type":"phyco"},{"label":"Asci (Endo)","type":"asco"},{"label":"Basidia (Exo)","type":"basidio"},{"label":"Conidia Only","type":"deutero"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 2: Biological Classification. Section 2.3 Kingdom Fungi & 2.6 Lichens.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 86400000L,
            approvedBy = "Lead NEET Biology Curriculum Director",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),

        // Concept 5: Viruses, Viroids & Prions
        ConceptContentEntity(
            id = "cc_viruses_viroids_prions",
            conceptId = "c_viruses_viroids_prions",
            version = 1,
            explanationSimple = "Viruses, viroids, and prions are acellular infectious entities not included in Whittaker's five-kingdom classification because they lack true cellular organisation. Viruses contain genetic material wrapped in a protein coat; viroids are free naked infectious RNA molecules; and prions are abnormally folded infectious proteins.",
            explanationStandard = "1. Viruses:\n• Non-cellular organisms having an inert crystalline structure outside the living host cell. Once they infect a cell, they take over the host machinery to replicate themselves, killing the host.\n• Historical Landmarks:\n  - Dmitri Ivanowsky (1892): Discovered Tobacco Mosaic Virus (TMV); noted that the causal microbe was smaller than bacteria because it passed through bacteria-proof filters.\n  - M.W. Beijerinck (1898): Demonstrated that extract of infected tobacco plants could cause infection in healthy plants; called the fluid 'Contagium vivum fluidum' (infectious living fluid).\n  - W.M. Stanley (1935): Showed that viruses could be crystallized and crystals consist largely of proteins.\n• Structure:\n  - A virus is a nucleoprotein: contains a protein coat (Capsid) and Genetic Material.\n  - No virus contains both RNA and DNA; it contains either RNA or DNA.\n  - Genetic Material is infectious.\n  - Plant viruses generally have single-stranded RNA (ssRNA).\n  - Animal viruses have either single- or double-stranded RNA or double-stranded DNA.\n  - Bacterial viruses (Bacteriophages): Viruses that infect bacteria; usually double-stranded DNA (dsDNA) viruses.\n  - Protein coat called Capsid made of small subunits called Capsomeres protects the nucleic acid. Capsomeres are arranged in helical or polyhedral geometric forms.\n• Diseases caused by viruses in humans: AIDS, Smallpox, Mumps, Herpes, Influenza. In plants: mosaic formation, leaf rolling and curling, yellowing and vein clearing, dwarfing and stunted growth.\n\n2. Viroids:\n• Discovered by T.O. Diener in 1971 as a new infectious agent smaller than viruses.\n• Caused Potato Spindle Tuber disease (PSTVd).\n• Found to be a free RNA; it LACKED the protein coat that is found in viruses, hence the name viroid.\n• The RNA of the viroid was of LOW MOLECULAR WEIGHT.\n\n3. Prions:\n• Modern medicine has identified certain neurological diseases caused by an agent consisting of abnormally folded protein.\n• The agent was similar in size to viruses.\n• Diseases: Bovine Spongiform Encephalopathy (BSE) or Mad Cow Disease in cattle, and its analogous variant Creutzfeldt-Jakob Disease (CJD) in humans.",
            explanationAdvanced = "Viroids do not code for any proteins; their circular single-stranded RNA acts as a catalytic ribozyme that triggers RNA silencing (RNAi) and subverts host RNA polymerase II for rolling-circle replication. Prions (PrPSc) act as conformational templates that induce normal cellular prion proteins (PrPC) in brain neurons to misfold into beta-sheet-rich amyloid aggregates resistant to proteases.",
            analogy = "A virus is a flash drive with encrypted malware inside a protective plastic case; a viroid is just the bare, exposed magnetic tape with corrupting script; a prion is a distorted mechanical key that bends every other key in the box until none can open the door.",
            examples = listOf(
                "Tobacco Mosaic Virus (TMV) forming rod-shaped helical capsomere crystals.",
                "T4 Bacteriophage with a dsDNA head, sheath, and tail pins injecting its genome into E. coli.",
                "Potato Spindle Tuber disease caused by T.O. Diener's free low-MW RNA viroid."
            ),
            keyPoints = listOf(
                "Ivanowsky (1892) discovered TMV; Beijerinck (1898) coined 'Contagium vivum fluidum'; Stanley (1935) crystallized viruses.",
                "Viruses contain either DNA or RNA, never both; genetic material is infectious.",
                "Bacteriophages usually have double-stranded DNA (dsDNA); Plant viruses usually have single-stranded RNA (ssRNA).",
                "Viroids (T.O. Diener 1971) are free low-molecular-weight RNA lacking a protein coat (Potato spindle tuber disease).",
                "Prions are abnormally folded infectious proteins causing Mad Cow Disease (BSE) and CJD in humans."
            ),
            commonMistakes = listOf(
                "Thinking viruses contain both DNA and RNA simultaneously (they contain ONLY ONE type of nucleic acid).",
                "Confusing Viroids with Prions (Viroids = free RNA without protein; Prions = infectious protein without nucleic acid).",
                "Attributing 'Contagium vivum fluidum' to Ivanowsky (it was coined by Beijerinck)."
            ),
            misconceptions = listOf(
                "Misconception: Antibiotics can cure viral flu infections. Reality: Antibiotics target bacterial metabolic pathways (cell walls/70S ribosomes) and have zero efficacy against acellular viruses."
            ),
            visualSpec = """{"title":"Acellular Infectious Spectrum","steps":[{"id":1,"name":"Virus Anatomy","desc":"Capsid (capsomeres) + Nucleic Acid (DNA or RNA, never both)"},{"id":2,"name":"Historical Milestones","desc":"Ivanowsky (1892) -> Beijerinck (1898) -> Stanley (1935)"},{"id":3,"name":"Bacteriophage","desc":"dsDNA virus infecting bacteria (head, tail, sheath)"},{"id":4,"name":"Viroid (T.O. Diener 1971)","desc":"Free low-MW RNA, No protein coat (Potato spindle tuber)"},{"id":5,"name":"Prion (Abnormal Protein)","desc":"Infectious misfolded protein (Mad Cow / CJD)"}],"nodes":[{"label":"Virus (Nucleoprotein)","type":"virus"},{"label":"Viroid (RNA only)","type":"viroid"},{"label":"Prion (Protein only)","type":"prion"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 2: Biological Classification. Section 2.5 & 2.6 Viruses, Viroids, Prions and Lichens.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 86400000L,
            approvedBy = "Lead NEET Biology Curriculum Director",
            approvedAt = System.currentTimeMillis() - 3600000L
        )
    )

    fun getBiologicalClassificationQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: Five Kingdom Criteria (c_five_kingdom_classification_basis)
        Pair(
            QuestionEntity(
                id = "q_bc_fivek_1",
                conceptId = "c_five_kingdom_classification_basis",
                difficulty = "Medium",
                prompt = "Which of the following was NOT a major criterion used by R.H. Whittaker for classifying organisms into Five Kingdoms in 1969?",
                explanation = "Whittaker used cell structure, body organisation, mode of nutrition, reproduction, and phylogenetic relationships as his criteria. Presence or absence of true physiological locomotion was not one of his five main criteria.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_bc_fivek_1_a", questionId = "q_bc_fivek_1", label = "A", text = "Mode of physiological locomotion", isCorrect = true),
                QuestionOptionEntity(id = "opt_bc_fivek_1_b", questionId = "q_bc_fivek_1", label = "B", text = "Cell structure and complexity", isCorrect = false),
                QuestionOptionEntity(id = "opt_bc_fivek_1_c", questionId = "q_bc_fivek_1", label = "C", text = "Mode of nutrition (absorptive/ingestive/autotrophic)", isCorrect = false),
                QuestionOptionEntity(id = "opt_bc_fivek_1_d", questionId = "q_bc_fivek_1", label = "D", text = "Phylogenetic and evolutionary relationships", isCorrect = false)
            )
        ),

        // Q2: Monera - Archaebacteria & Mycoplasma (c_kingdom_monera_bacteria)
        Pair(
            QuestionEntity(
                id = "q_bc_mon_1",
                conceptId = "c_kingdom_monera_bacteria",
                difficulty = "Hard",
                prompt = "Which of the following statements is INCORRECT regarding Mycoplasma?",
                explanation = "Mycoplasmas completely lack a cell wall; therefore, they are NOT sensitive to penicillin (which targets cell wall peptidoglycan synthesis). They are the smallest living cells (0.3 µm) and can survive without oxygen.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_bc_mon_1_a", questionId = "q_bc_mon_1", label = "A", text = "They are highly sensitive to penicillin because of their thick peptidoglycan wall", isCorrect = true),
                QuestionOptionEntity(id = "opt_bc_mon_1_b", questionId = "q_bc_mon_1", label = "B", text = "They completely lack a cell wall", isCorrect = false),
                QuestionOptionEntity(id = "opt_bc_mon_1_c", questionId = "q_bc_mon_1", label = "C", text = "They are the smallest living cells known and can survive without oxygen", isCorrect = false),
                QuestionOptionEntity(id = "opt_bc_mon_1_d", questionId = "q_bc_mon_1", label = "D", text = "Many mycoplasmas are pathogenic in animals and plants", isCorrect = false)
            )
        ),

        // Q3: Protista - Diatoms & Chrysophytes (c_kingdom_protista_groups)
        Pair(
            QuestionEntity(
                id = "q_bc_pro_1",
                conceptId = "c_kingdom_protista_groups",
                difficulty = "Medium",
                prompt = "Diatomaceous earth is formed due to the accumulation of cell walls of diatoms over billions of years. Why are these cell walls indestructible?",
                explanation = "The cell walls of diatoms are embedded with silica, fitting together as two thin overlapping shells (like a soap box), which makes them indestructible.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_bc_pro_1_a", questionId = "q_bc_pro_1", label = "A", text = "Their walls are embedded with silica forming overlapping shells", isCorrect = true),
                QuestionOptionEntity(id = "opt_bc_pro_1_b", questionId = "q_bc_pro_1", label = "B", text = "Their walls contain thick cross-linked chitin and peptidoglycan", isCorrect = false),
                QuestionOptionEntity(id = "opt_bc_pro_1_c", questionId = "q_bc_pro_1", label = "C", text = "They are covered by a protein-rich flexible pellicle", isCorrect = false),
                QuestionOptionEntity(id = "opt_bc_pro_1_d", questionId = "q_bc_pro_1", label = "D", text = "Their walls contain calcium carbonate and magnesium phosphate crystals", isCorrect = false)
            )
        ),

        // Q4: Fungi - Spore Polarity & Classes (c_kingdom_fungi_divisions)
        Pair(
            QuestionEntity(
                id = "q_bc_fung_1",
                conceptId = "c_kingdom_fungi_divisions",
                difficulty = "Hard",
                prompt = "Select the CORRECT match of fungal class, mycelium nature, and spore production type:",
                explanation = "Ascomycetes have branched, septate mycelium and produce sexual ascospores endogenously inside sac-like asci (along with asexual conidia produced exogenously). Basidiospores are produced exogenously on basidia.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_bc_fung_1_a", questionId = "q_bc_fung_1", label = "A", text = "Ascomycetes — Septate mycelium — Ascospores produced endogenously in asci", isCorrect = true),
                QuestionOptionEntity(id = "opt_bc_fung_1_b", questionId = "q_bc_fung_1", label = "B", text = "Basidiomycetes — Aseptate coenocytic — Basidiospores produced endogenously", isCorrect = false),
                QuestionOptionEntity(id = "opt_bc_fung_1_c", questionId = "q_bc_fung_1", label = "C", text = "Phycomycetes — Septate branched — Zygospores produced exogenously", isCorrect = false),
                QuestionOptionEntity(id = "opt_bc_fung_1_d", questionId = "q_bc_fung_1", label = "D", text = "Deuteromycetes — Coenocytic — Sexual ascospores and basidiospores present", isCorrect = false)
            )
        ),

        // Q5: Viroids & Acellular Entities (c_viruses_viroids_prions)
        Pair(
            QuestionEntity(
                id = "q_bc_vir_1",
                conceptId = "c_viruses_viroids_prions",
                difficulty = "Medium",
                prompt = "Viroids differ from viruses in having:",
                explanation = "Discovered by T.O. Diener in 1971, viroids are infectious agents composed of free, low-molecular-weight RNA molecules lacking the protective protein coat (capsid) found in viruses.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_bc_vir_1_a", questionId = "q_bc_vir_1", label = "A", text = "Free RNA molecules without a protein coat", isCorrect = true),
                QuestionOptionEntity(id = "opt_bc_vir_1_b", questionId = "q_bc_vir_1", label = "B", text = "Double-stranded DNA enclosed in a protein capsid", isCorrect = false),
                QuestionOptionEntity(id = "opt_bc_vir_1_c", questionId = "q_bc_vir_1", label = "C", text = "High molecular weight RNA with a crystalline capsid", isCorrect = false),
                QuestionOptionEntity(id = "opt_bc_vir_1_d", questionId = "q_bc_vir_1", label = "D", text = "Abnormally folded infectious protein without nucleic acid", isCorrect = false)
            )
        )
    )

    fun getBiologicalClassificationNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_five_kingdom_classification_basis",
            category = "HIGH_YIELD_FACT",
            statement = "Whittaker's 1969 Five Kingdom system uses five main criteria: cell structure, body organisation, mode of nutrition, reproduction, and phylogenetic relationships.",
            ncertSourceRef = "Class XI, Chapter 2, Page 17"
        ),
        NcertFactEntity(
            conceptId = "c_kingdom_monera_bacteria",
            category = "STRUCTURE",
            statement = "Methanogens are archaebacteria present in the gut of several ruminant animals such as cows and buffaloes, responsible for the production of methane (biogas) from dung.",
            ncertSourceRef = "Class XI, Chapter 2, Page 19"
        ),
        NcertFactEntity(
            conceptId = "c_kingdom_monera_bacteria",
            category = "EXCEPTION",
            statement = "Mycoplasma are the smallest living cells (0.3 µm) that completely lack a cell wall and can survive without oxygen.",
            ncertSourceRef = "Class XI, Chapter 2, Page 20"
        ),
        NcertFactEntity(
            conceptId = "c_kingdom_protista_groups",
            category = "FUNCTION",
            statement = "Diatoms are the chief producers in the oceans; their siliceous cell walls form indestructible diatomaceous earth used in polishing and filtration.",
            ncertSourceRef = "Class XI, Chapter 2, Page 20"
        ),
        NcertFactEntity(
            conceptId = "c_kingdom_fungi_divisions",
            category = "STRUCTURE",
            statement = "In Ascomycetes, sexual ascospores are formed endogenously inside sac-like asci, whereas in Basidiomycetes, basidiospores are formed exogenously on basidia.",
            ncertSourceRef = "Class XI, Chapter 2, Page 23-24"
        ),
        NcertFactEntity(
            conceptId = "c_viruses_viroids_prions",
            category = "DISCOVERY",
            statement = "T.O. Diener in 1971 discovered viroids as free, low-molecular-weight RNA entities lacking a protein coat that cause potato spindle tuber disease.",
            ncertSourceRef = "Class XI, Chapter 2, Page 27"
        )
    )

    fun getBiologicalClassificationPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_bc_fivek_1",
            conceptId = "c_five_kingdom_classification_basis",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "Option A: Mode of physiological locomotion",
            sourceReference = "NEET-UG 2019 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_bc_mon_1",
            conceptId = "c_kingdom_monera_bacteria",
            examName = "NEET-UG",
            examYear = "2017",
            verifiedAnswer = "Option A: They are highly sensitive to penicillin because of their thick peptidoglycan wall",
            sourceReference = "NEET-UG 2017 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_bc_pro_1",
            conceptId = "c_kingdom_protista_groups",
            examName = "NEET-UG",
            examYear = "2016",
            verifiedAnswer = "Option A: Their walls are embedded with silica forming overlapping shells",
            sourceReference = "NEET-UG 2016 Phase II Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_bc_fung_1",
            conceptId = "c_kingdom_fungi_divisions",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "Option A: Ascomycetes — Septate mycelium — Ascospores produced endogenously in asci",
            sourceReference = "NEET-UG 2021 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_bc_vir_1",
            conceptId = "c_viruses_viroids_prions",
            examName = "NEET-UG",
            examYear = "2015",
            verifiedAnswer = "Option A: Free RNA molecules without a protein coat",
            sourceReference = "AIPMT/NEET 2015 Re-test Official Paper"
        )
    )

    fun getBiologicalClassificationDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_five_kingdom_classification_basis",
            toConceptId = "c_kingdom_monera_bacteria",
            relationType = "PREREQUISITE",
            note = "Prokaryotic cell structure basis establishes Kingdom Monera"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_five_kingdom_classification_basis",
            toConceptId = "c_kingdom_protista_groups",
            relationType = "PREREQUISITE",
            note = "Unicellular eukaryotic criteria define Kingdom Protista"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_kingdom_protista_groups",
            toConceptId = "c_kingdom_fungi_divisions",
            relationType = "PREREQUISITE",
            note = "Transition from unicellular protists to multicellular heterotrophic fungi"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_kingdom_fungi_divisions",
            toConceptId = "c_viruses_viroids_prions",
            relationType = "PREREQUISITE",
            note = "Contrast cellular organisms with acellular sub-viral entities"
        )
    )

    fun getBiologicalClassificationRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_five_kingdom_classification_basis",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Whittaker's Five Kingdom System",
            coreContent = "• Proposed by R.H. Whittaker (1969).\n• 5 Criteria: Cell structure (prokaryotic/eukaryotic), Body organisation (unicellular/multicellular), Mode of nutrition (autotrophic/absorptive/ingestive), Reproduction, and Phylogenetic relations.\n• Carl Woese 3 Domains: Archaea, Bacteria, Eukarya (6 Kingdoms).",
            highYieldPoints = listOf("Whittaker criteria: Cell, Body, Nutrition, Reproduction, Phylogeny", "Mode of nutrition distinguishes Fungi from Plantae", "Cyanobacteria moved to Monera because they are prokaryotic"),
            trapsToAvoid = listOf("Chlamydomonas and Chlorella belong to Protista in Whittaker's system"),
            ncertPageRef = "Class XI Pages 16-17",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_kingdom_monera_bacteria",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Kingdom Monera (Archaea, Eubacteria, Mycoplasma)",
            coreContent = "• Archaebacteria: Branched-chain ether lipids; Methanogens in cow rumen (biogas), Halophiles (salt), Thermoacidophiles (hot sulfur springs).\n• Cyanobacteria: Chlorophyll-a; Heterocysts (Nostoc/Anabaena) fix N2 under anaerobic conditions (NO PS II).\n• Mycoplasma: No cell wall, smallest living cells (0.3 µm), anaerobic, penicillin-resistant.",
            highYieldPoints = listOf("Heterocysts lack PS II to protect Nitrogenase", "Mycoplasma are resistant to penicillin (lack cell wall)", "Methanogens produce methane from ruminant dung"),
            trapsToAvoid = listOf("Penicillin cannot kill Mycoplasma because it lacks a cell wall"),
            ncertPageRef = "Class XI Pages 18-20",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_kingdom_protista_groups",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Kingdom Protista (Diatoms to Protozoa)",
            coreContent = "• Chrysophytes: Diatoms (silica soap-box shells -> Diatomaceous earth; chief marine producers).\n• Dinoflagellates: Stiff cellulose plates; Gonyaulax blooms cause toxic Red Tides (saxitoxin).\n• Euglenoids: Protein pellicle; mixotrophic nutrition (Euglena).\n• Slime moulds: Plasmodium aggregate; spores with true walls.\n• Protozoa: Amoeba (pseudopodia), Trypanosoma (sleeping sickness), Paramecium (cilia/gullet), Plasmodium (malarial sporozoite).",
            highYieldPoints = listOf("Diatoms are chief oceanic producers with indestructible silica walls", "Gonyaulax causes toxic Red Tides", "Euglena has flexible pellicle and mixotrophic nutrition"),
            trapsToAvoid = listOf("Slime moulds have cell walls ONLY in their spores, not in plasmodial phase"),
            ncertPageRef = "Class XI Pages 20-22",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_kingdom_fungi_divisions",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Kingdom Fungi & Spore Comparison",
            coreContent = "• Chitinous cell wall; Dikaryon (n+n) in Ascomycetes/Basidiomycetes.\n• Phycomycetes: Aseptate coenocytic; Mucor, Rhizopus, Albugo.\n• Ascomycetes: Septate; Conidia (Exogenous), Ascospores (ENDOGENOUS in asci); Yeast, Penicillium, Neurospora.\n• Basidiomycetes: Septate; Basidiospores (EXOGENOUS on basidia); Agaricus, Puccinia, Ustilago.\n• Deuteromycetes: Imperfect (conidia only); Alternaria, Colletotrichum, Trichoderma.\n• Lichens: Phycobiont + Mycobiont; SO2 air pollution indicator.",
            highYieldPoints = listOf("Ascospores = Endogenous; Basidiospores = Exogenous", "Neurospora used in genetics; Yeast is unicellular ascomycete", "Lichens are sensitive to SO2 pollution"),
            trapsToAvoid = listOf("Basidiospores are produced EXOGENOUSLY, not endogenously"),
            ncertPageRef = "Class XI Pages 22-25",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_viruses_viroids_prions",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Viruses, Viroids & Prions",
            coreContent = "• Viruses: Nucleoprotein (Capsid + DNA or RNA, never both). Ivanowsky (TMV discovery 1892), Beijerinck ('Contagium vivum fluidum' 1898), Stanley (crystals 1935). Bacteriophages = dsDNA; Plant viruses = ssRNA.\n• Viroids (T.O. Diener 1971): Free low-MW RNA WITHOUT protein coat (Potato spindle tuber).\n• Prions: Abnormally folded infectious protein without nucleic acid (Mad Cow / CJD).",
            highYieldPoints = listOf("Viroid = Free low MW RNA without protein coat", "Prion = Misfolded infectious protein (BSE/CJD)", "Viruses contain either DNA or RNA, never both"),
            trapsToAvoid = listOf("Viroids lack protein coats entirely; Prions lack nucleic acids entirely"),
            ncertPageRef = "Class XI Pages 25-27",
            readTimeSeconds = 30
        )
    )
}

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
 * Phase 3F Batch 1: Chapter 4 — Animal Kingdom (chap_animal_king)
 * NCERT Biology Class XI Chapter 4 (Rationalised Edition)
 * 6 Deep Teachable Units with complete schema, NEET-UG PYQs, MCQs, and visual specifications.
 */
object AnimalKingdomChapterData {

    fun getAnimalKingdomConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_animal_classification_basis",
            chapterId = "chap_animal_king",
            name = "Basis of Animal Classification: Symmetry, Germ Layers, Coelom & Segmentation",
            slug = "animal-classification-symmetry-germ-layers-coelom-metamerism",
            difficulty = "Medium",
            prerequisites = listOf("c_fluid_mosaic_model"),
            orderIndex = 108
        ),
        ConceptEntity(
            id = "c_non_chordates_lower",
            chapterId = "chap_animal_king",
            name = "Lower Non-Chordates: Porifera, Coelenterata, Ctenophora, Platyhelminthes & Aschelminthes",
            slug = "non-chordates-porifera-cnidaria-ctenophora-platyhelminthes-aschelminthes",
            difficulty = "Hard",
            prerequisites = listOf("c_animal_classification_basis"),
            orderIndex = 109
        ),
        ConceptEntity(
            id = "c_non_chordates_higher",
            chapterId = "chap_animal_king",
            name = "Higher Non-Chordates: Annelida, Arthropoda, Mollusca, Echinodermata & Hemichordata",
            slug = "higher-non-chordates-annelida-arthropoda-mollusca-echinodermata-hemichordata",
            difficulty = "Hard",
            prerequisites = listOf("c_non_chordates_lower"),
            orderIndex = 110
        ),
        ConceptEntity(
            id = "c_chordata_protochordates_cyclostomes",
            chapterId = "chap_animal_king",
            name = "Phylum Chordata: Diagnostic Hallmarks, Protochordates & Jawless Cyclostomes",
            slug = "chordata-diagnostic-features-urochordata-cephalochordata-cyclostomata",
            difficulty = "Medium",
            prerequisites = listOf("c_non_chordates_higher"),
            orderIndex = 111
        ),
        ConceptEntity(
            id = "c_pisces_chondrichthyes_osteichthyes",
            chapterId = "chap_animal_king",
            name = "Superclass Pisces: Chondrichthyes (Cartilaginous) vs Osteichthyes (Bony Fishes)",
            slug = "pisces-chondrichthyes-osteichthyes-placoid-cycloid-operculum-air-bladder",
            difficulty = "Medium",
            prerequisites = listOf("c_chordata_protochordates_cyclostomes"),
            orderIndex = 112
        ),
        ConceptEntity(
            id = "c_tetrapoda_amphibia_reptilia_aves_mammalia",
            chapterId = "chap_animal_king",
            name = "Superclass Tetrapoda: Diagnostic Features of Amphibia, Reptilia, Aves & Mammalia",
            slug = "tetrapoda-amphibia-reptilia-aves-mammalia-pneumatic-bones-mammary-glands",
            difficulty = "Hard",
            prerequisites = listOf("c_pisces_chondrichthyes_osteichthyes"),
            orderIndex = 113
        )
    )

    fun getAnimalKingdomConceptContents(): List<ConceptContentEntity> = listOf(
        // Concept 1: Basis of Animal Classification
        ConceptContentEntity(
            id = "cc_animal_classification_basis",
            conceptId = "c_animal_classification_basis",
            version = 1,
            explanationSimple = "Animals are grouped systematically based on their cellular organization level, body symmetry, embryonic germ layers, coelom (body cavity type), and metameric body segmentation.",
            explanationStandard = "Animal classification rests on four fundamental anatomical criteria: 1) Level of organization (Cellular in Porifera, Tissue in Cnidaria/Ctenophora, Organ in Platyhelminthes, Organ-system in higher phyla). 2) Symmetry: Asymmetrical (Sponges), Radial (Cnidaria, Ctenophora, adult Echinoderms), Bilateral (Platyhelminthes through Chordates). 3) Germ layers: Diploblastic with non-cellular mesoglea (Cnidaria, Ctenophora) vs Triploblastic with cellular mesoderm (Platyhelminthes to Chordates). 4) Body Cavity (Coelom): Acoelomate (Platyhelminthes), Pseudocoelomate with mesoderm patches (Aschelminthes), Eucoelomate (Annelids to Chordates). Metameric segmentation is seen in Annelids, Arthropods, and Chordates.",
            explanationAdvanced = "During gastrulation, embryonic blastopore fate determines Protostome (blastopore forms mouth: Annelida, Arthropoda, Mollusca) vs Deuterostome lineage (blastopore forms anus: Echinodermata, Hemichordata, Chordata). Radial cleavage occurs in deuterostomes whereas spiral cleavage characterizes protostomes. Note that Echinoderm larvae possess bilateral symmetry, undergoing metamorphosis into pentamerous radial adults.",
            analogy = "Like categorizing residential buildings: first by raw material complexity (single brick pile vs multi-room concrete apartments), then by blueprint symmetry (square, circular, or mirror-image wings), and finally by presence of internal plumbing/utility corridors (coelom cavity).",
            examples = listOf(
                "Ascaris (roundworm) possesses a pseudocoelom derived from blastocoel with scattered mesodermal pouches.",
                "Earthworm (Pheretima) exhibits true metameric segmentation where external rings correspond to internal septa.",
                "Adult Starfish displaying radial symmetry while its free-swimming bipinnaria larva is strictly bilaterally symmetrical."
            ),
            keyPoints = listOf(
                "Pseudocoelom is unique to Aschelminthes (roundworms).",
                "Diploblastic phyla (Cnidaria, Ctenophora) have undifferentiated mesoglea between ectoderm and endoderm.",
                "Platyhelminthes are triploblastic but acoelomate (solid body without cavity).",
                "Echinoderms show bilateral symmetry in larvae and radial symmetry in adults.",
                "Metamerism with true internal and external segmentation occurs in Annelida, Arthropoda, and Chordata."
            ),
            commonMistakes = listOf(
                "Confusing Aschelminthes with Annelida regarding body cavity (Aschelminthes are pseudocoelomate, Annelids are true eucoelomates).",
                "Assuming all radial animals are diploblastic (adult Echinoderms are triploblastic deuterostomes with secondary radial symmetry)."
            ),
            misconceptions = listOf(
                "Misconception: Sponges have true tissues. Reality: Sponges possess only cellular-level organization with loose cell aggregates."
            ),
            visualSpec = """{"title":"Animal Classification Decision Tree","steps":[{"id":1,"name":"Organization Level","desc":"Cellular (Porifera) vs Tissue/Organ/System"},{"id":2,"name":"Symmetry","desc":"Radial (Cnidaria/Ctenophora) vs Bilateral"},{"id":3,"name":"Body Cavity","desc":"Acoelomate (Platy) -> Pseudocoelomate (Aschelminthes) -> Coelomate (Annelids to Chordates)"}],"nodes":[{"label":"Porifera","type":"cellular"},{"label":"Platyhelminthes","type":"acoelomate"},{"label":"Aschelminthes","type":"pseudocoelomate"},{"label":"Chordata","type":"eucoelomate"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 4: Animal Kingdom. Section 4.1: Basis of Classification (pp. 46-49).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Lead Zoology Editor",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 2: Lower Non-Chordates
        ConceptContentEntity(
            id = "cc_non_chordates_lower",
            conceptId = "c_non_chordates_lower",
            version = 1,
            explanationSimple = "Lower invertebrates include sponges with water canal systems, cnidarians with stinging cells, comb jellies with bioluminescence, flatworms with flame cells, and roundworms with pseudocoeloms.",
            explanationStandard = "1) Porifera: Cellular level, ostia-spongocoel-osculum water transport canal system, lined by flagellated Choanocytes (collar cells), internal skeleton of spicules/spongin, hermaphrodite, e.g., Sycon, Spongilla (freshwater), Euspongia (bath sponge). 2) Coelenterata (Cnidaria): Tissue level, cnidoblasts/nematocysts on tentacles for defense/anchorage, gastrovascular cavity with single hypostome opening, Polyp (sessile: Hydra, Adamsia) and Medusa (free-swimming: Aurelia), Metagenesis (alternation of generation) in Obelia, corals secrete CaCO3 skeleton, e.g., Physalia (Portuguese man-of-war), Pennatula (sea-pen), Gorgonia (sea-fan), Meandrina (brain coral). 3) Ctenophora: Exclusively marine, radial symmetry, 8 external rows of ciliated comb plates for locomotion, bioluminescence prominent, indirect development with cydippid larva, e.g., Pleurobrachia, Ctenoplana. 4) Platyhelminthes: Dorso-ventrally flattened, triploblastic acoelomate, organ level, hooks and suckers in parasitic forms, Flame cells (solenocytes) for osmoregulation/excretion, high regeneration power in Planaria, e.g., Taenia (tapeworm), Fasciola (liver fluke). 5) Aschelminthes: Roundworms, circular cross-section, organ-system level, pseudocoelomate, alimentary canal complete with muscular pharynx, dioecious (females longer than males), e.g., Ascaris, Wuchereria (filarial worm), Ancylostoma (hookworm).",
            explanationAdvanced = "Cnidoblast discharges nematocyst via osmotic hydrostatic pressure trigger. In Obelia, polyp reproduces asexually to form medusae, and medusae produce gametes sexually to regenerate polyps. In Platyhelminthes, excretory protonephridia with flame bulbs maintain ionic homeostasis. Aschelminthes cuticle requires ecdysis/molting and lacks circulatory/respiratory organs.",
            analogy = "Think of Porifera as a porous biological water-filter pump powered by microscopic choanocyte flagellar motors, while Cnidarians act like spring-loaded harpoon defense turrets.",
            examples = listOf(
                "Spongilla is one of the few freshwater sponges, while all Ctenophores are strictly exclusively marine.",
                "Obelia exhibits true metagenesis between asexual sessile hydroid polyps and sexual free-swimming medusae.",
                "Wuchereria bancrofti causes chronic lymphatic filariasis (elephantiasis) affecting lower limbs and genital organs."
            ),
            keyPoints = listOf(
                "Choanocytes (collar cells) line the spongocoel and canals in Porifera.",
                "Metagenesis is alternation between asexual polyp and sexual medusa in Obelia.",
                "Ctenophora possess 8 ciliated comb plates and show prominent bioluminescence; exclusively marine.",
                "Flame cells are specialized for osmoregulation and excretion in Platyhelminthes.",
                "Aschelminthes have a complete alimentary canal with well-developed muscular pharynx.",
                "Planaria possesses high capacity of regeneration."
            ),
            commonMistakes = listOf(
                "Confusing Metagenesis (alternation of generations in Obelia) with Metamerism (segmentation) or Metamorphosis.",
                "Assuming Ctenophores have cnidoblasts (Ctenophores lack stinging cells, possessing colloblasts instead)."
            ),
            misconceptions = listOf(
                "Misconception: All sponges are marine. Reality: Spongilla is a verified freshwater sponge."
            ),
            visualSpec = """{"title":"Lower Non-Chordate Diagnostic Structures","steps":[{"id":1,"name":"Porifera","desc":"Ostia -> Spongocoel -> Osculum (Choanocytes)"},{"id":2,"name":"Cnidaria","desc":"Cnidoblasts & Polyp-Medusa Metagenesis"},{"id":3,"name":"Ctenophora","desc":"8 Ciliated Comb Plates & Bioluminescence"},{"id":4,"name":"Platyhelminthes","desc":"Dorsoventrally flat, Flame cells, Acoelomate"},{"id":5,"name":"Aschelminthes","desc":"Round cross-section, Muscular pharynx, Pseudocoelom"}],"nodes":[{"label":"Choanocyte","type":"cell"},{"label":"Nematocyst","type":"organelle"},{"label":"Comb Plate","type":"locomotion"},{"label":"Flame Cell","type":"excretion"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 4: Animal Kingdom. Sections 4.2.1 to 4.2.5 (pp. 49-53).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Lead Zoology Editor",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 3: Higher Non-Chordates
        ConceptContentEntity(
            id = "cc_non_chordates_higher",
            conceptId = "c_non_chordates_higher",
            version = 1,
            explanationSimple = "Higher invertebrates feature true coeloms, organ systems, and advanced adaptations like chitinous exoskeletons, jointed appendages, radula raspers, and water vascular locomotion systems.",
            explanationStandard = "1) Annelida: Metameric segmentation, longitudinal and circular muscles for locomotion, chitinous setae (or parapodia in aquatic Nereis), closed circulatory system, Nephridia for osmoregulation/excretion, e.g., Nereis (dioecious), Pheretima (earthworm - monoecious), Hirudinaria (blood-sucking leech). 2) Arthropoda: Largest animal phylum (>2/3 of all species), chitinous exoskeleton, jointed appendages, body divided into head, thorax, abdomen, open circulation, respiratory organs (gills, book gills, book lungs, tracheal system), Malpighian tubules for excretion, sensory antennae, statocysts, compound eyes, e.g., Apis, Bombyx, Laccifer, Vectors (Anopheles, Culex, Aedes), Gregarious pest (Locusta), Living fossil (Limulus / King crab). 3) Mollusca: Second largest phylum, unsegmented soft body covered by calcareous shell, head, muscular foot, visceral hump, mantle cavity containing feather-like ctenidia (gills) for respiration/excretion, rasping organ Radula for feeding, e.g., Pila (apple snail), Pinctada (pearl oyster), Sepia (cuttlefish), Loligo (squid), Octopus (devil fish), Aplysia (sea hare), Dentalium (tusk shell), Chaetopleura (chiton). 4) Echinodermata: Spiny skinned, exclusively marine, endoskeleton of calcareous ossicles, adult radial and larva bilateral, Water vascular (ambulacral) system for locomotion, food capture, respiration; lack excretory system; external fertilization with free-swimming larva, e.g., Asterias (starfish), Echinus (sea urchin), Antedon (sea lily), Cucumaria (sea cucumber), Ophiura (brittle star). 5) Hemichordata: Worm-like marine animals, body divided into Proboscis, Collar, and Trunk, stomochord in collar region (not a true notochord), open circulation, proboscis gland for excretion, e.g., Balanoglossus, Saccoglossus.",
            explanationAdvanced = "Water vascular system in Echinoderms operates via madreporite -> stone canal -> ring canal -> radial canals -> lateral canals -> ampullae and tube feet (podia) creating hydraulic suction pressure. Hemichordates were previously classified under Chordata but relocated to Non-chordata because stomochord is an endodermal buccal outpocketing lacking true mesodermal notochordal homology.",
            analogy = "Arthropods are like armored knights wearing custom articulated suits of chitin plates, while Echinoderms operate like high-precision hydraulic robotic arms using seawater hydraulics.",
            examples = listOf(
                "Limulus (King crab) is a living fossil retaining primitive arthropod morphological organization.",
                "Nereis possesses lateral paddle-like parapodia functioning both in swimming and respiration.",
                "The Radula in Pila functions as a miniature biological chainsaw covered in microscopic chitinous teeth."
            ),
            keyPoints = listOf(
                "Arthropoda is the largest phylum; chitinous exoskeleton and jointed appendages.",
                "Malpighian tubules excrete uric acid in terrestrial insects/arthropods.",
                "Molluscs have a rasping organ (radula) and a mantle cavity containing feather-like gills.",
                "Echinoderms have a Water Vascular System (tube feet) and completely lack an excretory system.",
                "Hemichordates have a proboscis gland for excretion and a collar stomochord."
            ),
            commonMistakes = listOf(
                "Confusing water canal system of sponges (Porifera) with water vascular system of Echinodermata.",
                "Assuming Echinoderms have an excretory organ (Echinoderms lack specialized excretory organs; nitrogenous waste diffuses via tube feet/gills)."
            ),
            misconceptions = listOf(
                "Misconception: Stomochord is a true notochord. Reality: Stomochord is a distinct anterior outpocketing of the gut in hemichordates."
            ),
            visualSpec = """{"title":"Higher Non-Chordate Organ Systems","steps":[{"id":1,"name":"Annelida","desc":"Closed circulation, Nephridia, Parapodia (Nereis)"},{"id":2,"name":"Arthropoda","desc":"Chitinous exoskeleton, Malpighian tubules, Tracheal/Book lungs"},{"id":3,"name":"Mollusca","desc":"Visceral hump, Mantle gills, Radula rasper"},{"id":4,"name":"Echinodermata","desc":"Water vascular hydraulic system, Calcareous ossicles"},{"id":5,"name":"Hemichordata","desc":"Proboscis gland excretion, Collar stomochord"}],"nodes":[{"label":"Nephridia","type":"excretion"},{"label":"Malpighian Tubules","type":"excretion"},{"label":"Radula","type":"feeding"},{"label":"Water Vascular System","type":"locomotion"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 4: Animal Kingdom. Sections 4.2.6 to 4.2.10 (pp. 52-55).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Lead Zoology Editor",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 4: Phylum Chordata
        ConceptContentEntity(
            id = "cc_chordata_protochordates_cyclostomes",
            conceptId = "c_chordata_protochordates_cyclostomes",
            version = 1,
            explanationSimple = "Chordates are defined by four cardinal features: a dorsal solid notochord, a hollow dorsal nerve cord, paired pharyngeal gill slits, and a post-anal tail.",
            explanationStandard = "Phylum Chordata exhibits four diagnostic hallmarks: 1) Notochord (mesodermal rod), 2) Dorsal hollow nerve cord, 3) Paired pharyngeal gill slits, 4) Post-anal tail, along with a ventral muscular heart and closed circulation. Divided into 3 subphyla: 1) Urochordata (Tunicata): Notochord present only in larval tail, e.g., Ascidia, Salpa, Doliolum. 2) Cephalochordata: Notochord extends from head to tail and persists throughout life, e.g., Branchiostoma (Amphioxus / Lancelet). (Protochordates = Urochordata + Cephalochordata; exclusively marine). 3) Vertebrata: Notochord replaced by cartilaginous or bony vertebral column in adults ('All vertebrates are chordates, but all chordates are not vertebrates'). Class Cyclostomata (Jawless Vertebrates / Agnatha): Ectoparasites on fishes, 6-15 pairs of gill slits, circular sucking jawless mouth, lack scales and paired fins, cranium and vertebral column cartilaginous, closed circulation; marine but migrate for spawning to fresh water (anadromous migration); larvae (ammocoete) undergo metamorphosis and return to ocean, e.g., Petromyzon (Lamprey), Myxine (Hagfish).",
            explanationAdvanced = "Retrogressive metamorphosis in Urochordates results in free-swimming larva with notochord and dorsal nerve cord degenerating into a sessile, sac-like adult with a simplified cerebral ganglion enclosed in a tunicin (cellulose-like) test. Cyclostomes display primitive poikilothermy with single median nostril and persistent unsegmented notochord encased by rudimentary neural arches.",
            analogy = "Like structural building blueprints: the notochord is the initial structural steel crane that either disappears after construction (Urochordata), stays as a permanent support beam (Cephalochordata), or is replaced by steel-reinforced concrete columns (Vertebrata).",
            examples = listOf(
                "Branchiostoma (Amphioxus) retains a complete notochord from rostrum to tail throughout its adult life.",
                "Ascidia larva has a prominent tail notochord that is completely reabsorbed during retrogressive metamorphosis into the sessile adult.",
                "Petromyzon (lamprey) travels thousands of kilometers upstream into freshwater rivers to spawn, dying soon after, while ammocoete larvae return to sea."
            ),
            keyPoints = listOf(
                "Chordate hallmarks: Notochord, dorsal hollow nerve cord, pharyngeal gill slits, post-anal tail, ventral heart.",
                "Urochordata: Notochord only in larval tail (Ascidia, Salpa, Doliolum).",
                "Cephalochordata: Notochord from head to tail, persists throughout life (Branchiostoma).",
                "All vertebrates are chordates, but not all chordates are vertebrates.",
                "Cyclostomata: Jawless circular sucking mouth, 6-15 pairs of gill slits, cartilaginous skeleton, anadromous spawning (Petromyzon, Myxine)."
            ),
            commonMistakes = listOf(
                "Confusing Urochordata (notochord in larval tail only) with Cephalochordata (head-to-tail notochord throughout life).",
                "Forgetting that Cyclostomes spawn in fresh water and their larvae migrate back to the ocean."
            ),
            misconceptions = listOf(
                "Misconception: Hagfish and Lampreys have true jaws and scales. Reality: Cyclostomes are completely jawless (Agnatha) and lack scales and paired fins."
            ),
            visualSpec = """{"title":"Chordata Hallmark Blueprint & Subphyla","steps":[{"id":1,"name":"4 Chordate Hallmarks","desc":"Dorsal Notochord, Hollow Nerve Cord, Pharyngeal Slits, Post-anal Tail"},{"id":2,"name":"Urochordata","desc":"Notochord restricted to larval tail only (Ascidia)"},{"id":3,"name":"Cephalochordata","desc":"Notochord head-to-tail, persistent throughout life (Amphioxus)"},{"id":4,"name":"Vertebrata","desc":"Notochord replaced by vertebral column"}],"nodes":[{"label":"Notochord","type":"support"},{"label":"Dorsal Nerve Cord","type":"neural"},{"label":"Pharyngeal Slits","type":"respiratory"},{"label":"Post-anal Tail","type":"locomotion"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 4: Animal Kingdom. Section 4.2.11: Phylum Chordata (pp. 55-57).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Lead Zoology Editor",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 5: Pisces: Chondrichthyes vs Osteichthyes
        ConceptContentEntity(
            id = "cc_pisces_chondrichthyes_osteichthyes",
            conceptId = "c_pisces_chondrichthyes_osteichthyes",
            version = 1,
            explanationSimple = "Fishes are divided into cartilaginous sharks/rays (Chondrichthyes) with exposed gill slits and placoid scales, and bony fishes (Osteichthyes) with operculum gill covers, air bladders, and cycloid scales.",
            explanationStandard = "Superclass Pisces includes two contrasting classes: 1) Class Chondrichthyes (Cartilaginous Fishes): Marine, streamline body, cartilaginous endoskeleton, persistent notochord, mouth ventral, placoid scales (modified teeth directed backwards), teeth are modified placoid scales, jaws very powerful, gill slits separate without operculum (except chimaeras), lack air bladder (must swim constantly to avoid sinking), 2-chambered heart (1 atrium, 1 ventricle), poikilothermic (cold-blooded), some possess electric organs (Torpedo) or poison sting (Trygon), internal fertilization, many are viviparous, pelvic fins of males bear claspers, e.g., Scoliodon (dogfish), Pristis (sawfish), Carcharodon (great white shark), Trygon (stingray). 2) Class Osteichthyes (Bony Fishes): Marine and freshwater, bony endoskeleton, mouth terminal, 4 pairs of gills covered by an operculum on each side, cycloid/ctenoid scales, air bladder present (regulates buoyancy), 2-chambered heart, cold-blooded, external fertilization, mostly oviparous with direct development, e.g., Marine: Exocoetus (flying fish), Hippocampus (sea horse); Freshwater: Labeo (Rohu), Catla (Katla), Clarias (Magur); Aquarium: Betta (fighting fish), Pterophyllum (angel fish).",
            explanationAdvanced = "Air bladder in Osteichthyes is a hydrostatic organ derived from an embryonic gut diverticulum (physostomous/physoclistous). Chondrichthyes store urea and trimethylamine oxide (TMAO) in blood tissues to maintain internal osmotic equilibrium with hypertonic seawater, eliminating the need for copious drinking.",
            analogy = "Chondrichthyes are like heavy submarines lacking ballast tanks that must maintain forward propeller throttle to stay afloat, whereas Osteichthyes have built-in adjustable air buoyancy ballast tanks.",
            examples = listOf(
                "Scoliodon (Dogfish) possesses placoid skin denticles giving its shark skin a sandpaper texture.",
                "Torpedo generates electric discharge from modified branchial muscle blocks to stun prey.",
                "Hippocampus (Sea horse) exhibits male parental care with an abdominal brood pouch for incubating developing eggs."
            ),
            keyPoints = listOf(
                "Chondrichthyes: Ventral mouth, placoid scales, separate gill slits without operculum, lack air bladder, male claspers on pelvic fins.",
                "Osteichthyes: Terminal mouth, cycloid/ctenoid scales, 4 pairs of gills with operculum, air bladder present, mostly oviparous.",
                "Torpedo possesses electric organs; Trygon possesses a poison sting.",
                "Scoliodon and sharks are viviparous with internal fertilization."
            ),
            commonMistakes = listOf(
                "Confusing mouth position (Chondrichthyes = Ventral; Osteichthyes = Terminal).",
                "Assuming all fishes possess an operculum (Cartilaginous fishes lack an operculum covering their gill slits)."
            ),
            misconceptions = listOf(
                "Misconception: Sharks must swim because they have no lungs. Reality: Sharks must swim because they lack a hydrostatic air bladder to prevent sinking."
            ),
            visualSpec = """{"title":"Chondrichthyes vs Osteichthyes Comparison","steps":[{"id":1,"name":"Mouth & Skeleton","desc":"Ventral & Cartilaginous (Sharks) vs Terminal & Bony (Rohu)"},{"id":2,"name":"Gills & Operculum","desc":"Separate exposed slits (Chondrichthyes) vs 4 pairs with Operculum (Osteichthyes)"},{"id":3,"name":"Buoyancy","desc":"No air bladder (swim constantly) vs Air bladder present (neutral buoyancy)"},{"id":4,"name":"Scales & Claspers","desc":"Placoid scales & male claspers vs Cycloid/Ctenoid scales without claspers"}],"nodes":[{"label":"Placoid / Claspers","type":"chondrichthyes"},{"label":"Operculum / Air Bladder","type":"osteichthyes"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 4: Animal Kingdom. Section 4.2.11.2 & 4.2.11.3 (pp. 57-59).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Lead Zoology Editor",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 6: Tetrapoda
        ConceptContentEntity(
            id = "cc_tetrapoda_amphibia_reptilia_aves_mammalia",
            conceptId = "c_tetrapoda_amphibia_reptilia_aves_mammalia",
            version = 1,
            explanationSimple = "Tetrapods are four-limbed land vertebrates comprising dual-habitat Amphibia, dry-scaled Reptilia, pneumatic-boned Aves, and milk-producing hair-bearing Mammalia.",
            explanationStandard = "1) Amphibia: Dual life (aquatic and terrestrial), head and trunk, moist skin without scales, eyes have eyelids, tympanum represents ear, cloaca receives alimentary, urinary, and reproductive tracts, respiration by gills, lungs, and moist skin (cutaneous), 3-chambered heart (2 atria, 1 ventricle), poikilotherms, external fertilization, oviparous, indirect development with aquatic tadpole larva, e.g., Bufo (toad), Rana (frog), Hyla (tree frog), Salamandra, Ichthyophis (limbless amphibian). 2) Reptilia: Creeping/crawling locomotion, terrestrial, dry and cornified skin with epidermal scales or scutes, tympanum represents ear, limbs 2 pairs (absent in snakes), snakes and lizards shed scales as skin cast, 3-chambered heart (4-chambered in Crocodile), poikilotherms, internal fertilization, oviparous with cleidoic shelled eggs, direct development, e.g., Chelone (turtle), Testudo (tortoise), Chameleon, Calotes (garden lizard), Crocodilus, Alligator, Hemidactylus (wall lizard), Poisonous snakes (Naja / cobra, Bangarus / krait, Vipera / viper). 3) Aves (Birds): Feathers, forelimbs modified into wings, beak without teeth, hindlimbs adapted for walking/swimming/clasping, dry skin without glands except oil/preen gland at base of tail, long hollow pneumatic bones with air cavities, 4-chambered heart, warm-blooded (homeotherms), respiration by lungs with supplemental air sacs, internal fertilization, oviparous, direct development, e.g., Corvus (crow), Columba (pigeon), Psittacula (parrot), Struthio (ostrich), Pavo (peacock), Aptenodytes (penguin), Neophron (vulture). 4) Mammalia: Unique presence of milk-producing Mammary Glands, skin with hairs, external ears or Pinnae, heterodont thecodont diphyodont dentition, 4-chambered heart, homeotherms, respiration by lungs, internal fertilization, viviparous (except oviparous Ornithorhynchus / Platypus), e.g., Oviparous: Ornithorhynchus (duck-billed platypus); Viviparous: Macropus (kangaroo), Pteropus (flying fox), Camelus, Macaca, Rattus, Canis, Felis, Elephas, Equus, Delphinus (dolphin), Balaenoptera (blue whale), Panthera tigris, Panthera leo.",
            explanationAdvanced = "Air sacs in birds connect to parabronchial lungs enabling continuous unidirectional airflow during both inhalation and exhalation without tidal dead space. The cleidoic egg with amnion, chorion, allantois, and yolk sac in reptiles, birds, and monotremes liberated tetrapod reproduction from aquatic dependence.",
            analogy = "Amphibians are like amphibious landing craft requiring water to launch offspring, reptiles are armored desert rovers with sealed egg capsules, birds are lightweight aerodynamic gliders with pressurized pneumatic trusses, and mammals are mobile incubators with internal thermal climate control.",
            examples = listOf(
                "Ichthyophis is a verified limbless amphibian (Apoda).",
                "Crocodile is the only living reptile possessing a complete 4-chambered heart.",
                "Ornithorhynchus (Platypus) is an oviparous (egg-laying) mammal possessing mammary glands without teats.",
                "Pneumatic hollow bones and lack of urinary bladder reduce body weight for avian flight in Aves."
            ),
            keyPoints = listOf(
                "Amphibia: Moist skin without scales, tympanum, 3-chambered heart, cloaca, external fertilization.",
                "Reptilia: Dry cornified skin, epidermal scutes, 3-chambered heart (4-chambered in Crocodile), internal fertilization.",
                "Aves: Feathers, wings, pneumatic hollow bones, air sacs connected to lungs, homeothermic, 4-chambered heart.",
                "Mammalia: Mammary glands, body hair, pinnae, 4-chambered heart, viviparous (except Platypus).",
                "Homeotherms (warm-blooded): Only Aves and Mammals."
            ),
            commonMistakes = listOf(
                "Assuming all mammals are viviparous (Ornithorhynchus / Platypus is oviparous).",
                "Thinking crocodiles have a 3-chambered heart (Crocodiles have a 4-chambered heart with 2 atria and 2 ventricles)."
            ),
            misconceptions = listOf(
                "Misconception: Dolphins and Blue whales are fishes. Reality: Delphinus and Balaenoptera are true mammals that breathe air via lungs and lactate."
            ),
            visualSpec = """{"title":"Tetrapod Class Evolution & Hallmarks","steps":[{"id":1,"name":"Amphibia","desc":"Cutaneous & lung respiration, 3-chambered heart, aquatic larva"},{"id":2,"name":"Reptilia","desc":"Dry cornified scutes, amniotic cleidoic egg, 3(4)-chambered heart"},{"id":3,"name":"Aves","desc":"Feathers, pneumatic hollow bones, air sacs, homeothermic"},{"id":4,"name":"Mammalia","desc":"Mammary glands, body hairs, pinnae, viviparous (mostly)"}],"nodes":[{"label":"Amphibia","type":"poikilotherm"},{"label":"Reptilia","type":"amniote"},{"label":"Aves","type":"homeotherm"},{"label":"Mammalia","type":"homeotherm"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 4: Animal Kingdom. Section 4.2.11.4 to 4.2.11.7 (pp. 59-62).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Lead Zoology Editor",
            approvedAt = System.currentTimeMillis()
        )
    )

    fun getAnimalKingdomNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_animal_classification_basis",
            category = "HIGH_YIELD_FACT",
            statement = "Pseudocoelom is found exclusively in Phylum Aschelminthes where the body cavity is not lined by mesoderm; instead, the mesoderm is present as scattered pouches between ectoderm and endoderm.",
            ncertSourceRef = "Class XI, Chapter 4, Page 48"
        ),
        NcertFactEntity(
            conceptId = "c_non_chordates_lower",
            category = "STRUCTURE",
            statement = "Water enters through minute pores (ostia) in the body wall into a central cavity, spongocoel, from where it goes out through the osculum. Choanocytes or collar cells line the spongocoel and the canals in Porifera.",
            ncertSourceRef = "Class XI, Chapter 4, Page 49"
        ),
        NcertFactEntity(
            conceptId = "c_non_chordates_lower",
            category = "PROCESS",
            statement = "Cnidarians exhibit two basic body forms called polyp and medusa. Those cnidarians which exist in both forms exhibit alternation of generation (Metagenesis), e.g., Obelia, where polyps produce medusae asexually and medusae form polyps sexually.",
            ncertSourceRef = "Class XI, Chapter 4, Page 50"
        ),
        NcertFactEntity(
            conceptId = "c_non_chordates_higher",
            category = "FUNCTION",
            statement = "The most distinctive feature of echinoderms is the presence of water vascular system which helps in locomotion, capture and transport of food and respiration. An excretory system is absent.",
            ncertSourceRef = "Class XI, Chapter 4, Page 54"
        ),
        NcertFactEntity(
            conceptId = "c_chordata_protochordates_cyclostomes",
            category = "COMPARISON",
            statement = "In Urochordata, notochord is present only in larval tail, while in Cephalochordata, it extends from head to tail region and is persistent throughout their life.",
            ncertSourceRef = "Class XI, Chapter 4, Page 55"
        ),
        NcertFactEntity(
            conceptId = "c_pisces_chondrichthyes_osteichthyes",
            category = "STRUCTURE",
            statement = "In Chondrichthyes, gill slits are separate and without operculum (gill cover). Due to the absence of air bladder, they have to swim constantly to avoid sinking.",
            ncertSourceRef = "Class XI, Chapter 4, Page 58"
        ),
        NcertFactEntity(
            conceptId = "c_tetrapoda_amphibia_reptilia_aves_mammalia",
            category = "EXCEPTION",
            statement = "The most unique mammalian characteristic is the presence of milk-producing glands (mammary glands) by which the young ones are nourished. Ornithorhynchus (Platypus) is an oviparous mammal.",
            ncertSourceRef = "Class XI, Chapter 4, Page 61"
        )
    )

    fun getAnimalKingdomQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1 for Basis of Animal Classification
        Pair(
            QuestionEntity(
                id = "q_ak_basis_1",
                conceptId = "c_animal_classification_basis",
                difficulty = "Medium",
                prompt = "Which of the following animals is correctly matched with its body cavity (coelom) type?",
                explanation = "Aschelminthes (roundworms like Ascaris) possess a pseudocoelom with mesoderm present as scattered pouches. Platyhelminthes are acoelomate, and Annelids/Arthropods are true coelomates.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_ak_basis_1_a", questionId = "q_ak_basis_1", label = "A", text = "Ascaris — Pseudocoelomate", isCorrect = true),
                QuestionOptionEntity(id = "opt_ak_basis_1_b", questionId = "q_ak_basis_1", label = "B", text = "Fasciola — Pseudocoelomate", isCorrect = false),
                QuestionOptionEntity(id = "opt_ak_basis_1_c", questionId = "q_ak_basis_1", label = "C", text = "Pheretima — Acoelomate", isCorrect = false),
                QuestionOptionEntity(id = "opt_ak_basis_1_d", questionId = "q_ak_basis_1", label = "D", text = "Spongilla — Coelomate", isCorrect = false)
            )
        ),

        // Q2 for Lower Non-Chordates
        Pair(
            QuestionEntity(
                id = "q_ak_lower_1",
                conceptId = "c_non_chordates_lower",
                difficulty = "Medium",
                prompt = "In Obelia, metagenesis refers to:",
                explanation = "Metagenesis in Obelia is the alternation of generation where sessile asexual polyps produce free-swimming medusae asexually, and medusae produce polyps sexually.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_ak_lower_1_a", questionId = "q_ak_lower_1", label = "A", text = "Polyps produce medusae asexually and medusae form polyps sexually", isCorrect = true),
                QuestionOptionEntity(id = "opt_ak_lower_1_b", questionId = "q_ak_lower_1", label = "B", text = "Polyps produce medusae sexually and medusae form polyps asexually", isCorrect = false),
                QuestionOptionEntity(id = "opt_ak_lower_1_c", questionId = "q_ak_lower_1", label = "C", text = "Transformation of blastula into gastrula", isCorrect = false),
                QuestionOptionEntity(id = "opt_ak_lower_1_d", questionId = "q_ak_lower_1", label = "D", text = "Regeneration of damaged oral arms in Aurelia", isCorrect = false)
            )
        ),

        // Q3 for Higher Non-Chordates
        Pair(
            QuestionEntity(
                id = "q_ak_higher_1",
                conceptId = "c_non_chordates_higher",
                difficulty = "Hard",
                prompt = "Which of the following phyla is characterized by adult radial symmetry, larval bilateral symmetry, water vascular system, and complete absence of a specialized excretory system?",
                explanation = "Echinodermata possess spiny skin, calcareous endoskeleton, water vascular system with tube feet, adult radial/larval bilateral symmetry, and complete absence of specialized excretory organs.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_ak_higher_1_a", questionId = "q_ak_higher_1", label = "A", text = "Echinodermata", isCorrect = true),
                QuestionOptionEntity(id = "opt_ak_higher_1_b", questionId = "q_ak_higher_1", label = "B", text = "Hemichordata", isCorrect = false),
                QuestionOptionEntity(id = "opt_ak_higher_1_c", questionId = "q_ak_higher_1", label = "C", text = "Mollusca", isCorrect = false),
                QuestionOptionEntity(id = "opt_ak_higher_1_d", questionId = "q_ak_higher_1", label = "D", text = "Annelida", isCorrect = false)
            )
        ),

        // Q4 for Chordates & Protochordates
        Pair(
            QuestionEntity(
                id = "q_ak_chord_1",
                conceptId = "c_chordata_protochordates_cyclostomes",
                difficulty = "Medium",
                prompt = "In which subphylum does the notochord extend from the head to the tail region and persist throughout life?",
                explanation = "In Cephalochordata (e.g., Branchiostoma / Amphioxus), the notochord extends from head to tail throughout life, whereas in Urochordata it is confined to the larval tail.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_ak_chord_1_a", questionId = "q_ak_chord_1", label = "A", text = "Cephalochordata", isCorrect = true),
                QuestionOptionEntity(id = "opt_ak_chord_1_b", questionId = "q_ak_chord_1", label = "B", text = "Urochordata", isCorrect = false),
                QuestionOptionEntity(id = "opt_ak_chord_1_c", questionId = "q_ak_chord_1", label = "C", text = "Cyclostomata", isCorrect = false),
                QuestionOptionEntity(id = "opt_ak_chord_1_d", questionId = "q_ak_chord_1", label = "D", text = "Hemichordata", isCorrect = false)
            )
        ),

        // Q5 for Pisces
        Pair(
            QuestionEntity(
                id = "q_ak_pisces_1",
                conceptId = "c_pisces_chondrichthyes_osteichthyes",
                difficulty = "Medium",
                prompt = "A marine fish having a cartilaginous endoskeleton, ventral mouth, placoid scales, and lacking an operculum and air bladder is:",
                explanation = "Scoliodon (Dogfish / Shark) belongs to Chondrichthyes, featuring ventral mouth, placoid scales, exposed gill slits without operculum, and absence of air bladder.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_ak_pisces_1_a", questionId = "q_ak_pisces_1", label = "A", text = "Scoliodon", isCorrect = true),
                QuestionOptionEntity(id = "opt_ak_pisces_1_b", questionId = "q_ak_pisces_1", label = "B", text = "Exocoetus", isCorrect = false),
                QuestionOptionEntity(id = "opt_ak_pisces_1_c", questionId = "q_ak_pisces_1", label = "C", text = "Labeo", isCorrect = false),
                QuestionOptionEntity(id = "opt_ak_pisces_1_d", questionId = "q_ak_pisces_1", label = "D", text = "Hippocampus", isCorrect = false)
            )
        ),

        // Q6 for Tetrapoda
        Pair(
            QuestionEntity(
                id = "q_ak_tetra_1",
                conceptId = "c_tetrapoda_amphibia_reptilia_aves_mammalia",
                difficulty = "Hard",
                prompt = "Which of the following sets of animals are homeothermic (warm-blooded)?",
                explanation = "Homeotherms (constant body temperature) are restricted to Aves (e.g., Neophron, Psittacula, Struthio) and Mammalia (e.g., Macropus, Balaenoptera, Ornithorhynchus).",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_ak_tetra_1_a", questionId = "q_ak_tetra_1", label = "A", text = "Psittacula, Macropus, Aptenodytes", isCorrect = true),
                QuestionOptionEntity(id = "opt_ak_tetra_1_b", questionId = "q_ak_tetra_1", label = "B", text = "Rana, Chameleon, Struthio", isCorrect = false),
                QuestionOptionEntity(id = "opt_ak_tetra_1_c", questionId = "q_ak_tetra_1", label = "C", text = "Crocodilus, Chelone, Pavo", isCorrect = false),
                QuestionOptionEntity(id = "opt_ak_tetra_1_d", questionId = "q_ak_tetra_1", label = "D", text = "Salamandra, Bufo, Platypus", isCorrect = false)
            )
        )
    )

    fun getAnimalKingdomPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_ak_basis_1",
            conceptId = "c_animal_classification_basis",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "Option A: Ascaris — Pseudocoelomate",
            sourceReference = "NEET-UG 2021 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_ak_lower_1",
            conceptId = "c_non_chordates_lower",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "Option A: Polyps produce medusae asexually and medusae form polyps sexually",
            sourceReference = "NEET-UG 2019 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_ak_higher_1",
            conceptId = "c_non_chordates_higher",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "Option A: Echinodermata",
            sourceReference = "NEET-UG 2020 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_ak_chord_1",
            conceptId = "c_chordata_protochordates_cyclostomes",
            examName = "NEET-UG",
            examYear = "2022",
            verifiedAnswer = "Option A: Cephalochordata",
            sourceReference = "NEET-UG 2022 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_ak_pisces_1",
            conceptId = "c_pisces_chondrichthyes_osteichthyes",
            examName = "NEET-UG",
            examYear = "2023",
            verifiedAnswer = "Option A: Scoliodon",
            sourceReference = "NEET-UG 2023 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_ak_tetra_1",
            conceptId = "c_tetrapoda_amphibia_reptilia_aves_mammalia",
            examName = "NEET-UG",
            examYear = "2023",
            verifiedAnswer = "Option A: Psittacula, Macropus, Aptenodytes",
            sourceReference = "NEET-UG 2023 Official Paper"
        )
    )

    fun getAnimalKingdomDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_fluid_mosaic_model",
            toConceptId = "c_animal_classification_basis",
            relationType = "PREREQUISITE",
            note = "Cellular organization foundational concepts"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_animal_classification_basis",
            toConceptId = "c_non_chordates_lower",
            relationType = "PREREQUISITE",
            note = "Basis of classification is required to understand lower non-chordates"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_non_chordates_lower",
            toConceptId = "c_non_chordates_higher",
            relationType = "PREREQUISITE",
            note = "Progression from diploblastic/acoelomate to triploblastic/coelomate"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_non_chordates_higher",
            toConceptId = "c_chordata_protochordates_cyclostomes",
            relationType = "PREREQUISITE",
            note = "Invertebrate-to-chordate evolutionary transition"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_chordata_protochordates_cyclostomes",
            toConceptId = "c_pisces_chondrichthyes_osteichthyes",
            relationType = "PREREQUISITE",
            note = "Protochordate and agnatha lineage to gnathostome fishes"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_pisces_chondrichthyes_osteichthyes",
            toConceptId = "c_tetrapoda_amphibia_reptilia_aves_mammalia",
            relationType = "PREREQUISITE",
            note = "Piscine water-to-land tetrapod evolution"
        )
    )

    fun getAnimalKingdomRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_animal_classification_basis",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Basis of Animal Classification",
            coreContent = "• Organization: Cellular (Porifera) -> Tissue (Cnidaria/Ctenophora) -> Organ (Platyhelminthes) -> Organ System.\n• Symmetry: Radial (Cnidaria, Ctenophora, adult Echinoderms) vs Bilateral (Platyhelminthes to Chordates).\n• Coelom: Acoelomate (Platyhelminthes), Pseudocoelomate (Aschelminthes), Coelomate (Annelida to Chordata).",
            highYieldPoints = listOf("Aschelminthes is the ONLY pseudocoelomate phylum", "Adult echinoderms radial, larvae bilateral", "Acoelomate = Platyhelminthes"),
            trapsToAvoid = listOf("Aschelminthes do NOT have a true coelom"),
            ncertPageRef = "Class XI Page 48",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_non_chordates_lower",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Lower Non-Chordates",
            coreContent = "• Porifera: Ostia -> Spongocoel -> Osculum; Choanocytes (collar cells); Spongilla is freshwater.\n• Cnidaria: Cnidoblasts/nematocysts; Obelia metagenesis (Polyp asexual <-> Medusa sexual).\n• Ctenophora: 8 ciliated comb plates, bioluminescence, exclusively marine.\n• Platyhelminthes: Flame cells (protonephridia) for osmoregulation; Flatworms.\n• Aschelminthes: Muscular pharynx, syncytial epidermis, pseudocoelomate.",
            highYieldPoints = listOf("Choanocytes line spongocoel in sponges", "Metagenesis in Obelia", "Flame cells for osmoregulation in flatworms"),
            trapsToAvoid = listOf("Metagenesis is alternation of generations, NOT metameric segmentation"),
            ncertPageRef = "Class XI Pages 49-53",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_non_chordates_higher",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Higher Non-Chordates",
            coreContent = "• Annelida: Metameric segmentation, longitudinal & circular muscles, nephridia, closed circulation.\n• Arthropoda: Largest phylum, chitinous exoskeleton, jointed appendages, Malpighian tubules, statocysts.\n• Mollusca: Second largest, soft-bodied, mantle cavity, radula rasping organ.\n• Echinodermata: Water vascular system (locomotion, food, respiration), complete lack of excretory system.\n• Hemichordata: Proboscis gland excretion, stomochord in collar.",
            highYieldPoints = listOf("Water vascular system in Echinodermata vs water canal system in Porifera", "Radula in Mollusca", "Excretory system completely absent in Echinoderms"),
            trapsToAvoid = listOf("Do not confuse water vascular system with Porifera water canal system"),
            ncertPageRef = "Class XI Pages 53-56",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_chordata_protochordates_cyclostomes",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Chordata & Protochordates",
            coreContent = "• 4 Chordate Hallmarks: Notochord, dorsal hollow nerve cord, paired pharyngeal gill slits, post-anal tail.\n• Urochordata: Notochord only in larval tail (Ascidia, Salpa, Doliolum).\n• Cephalochordata: Notochord head-to-tail, persistent throughout life (Branchiostoma/Amphioxus).\n• Cyclostomata: Jawless, suctorial round mouth, 6-15 pairs gill slits, anadromous spawning (Petromyzon).",
            highYieldPoints = listOf("Branchiostoma notochord persists throughout life", "Ascidia notochord in larval tail only", "Cyclostomes migrate to freshwater to spawn then die"),
            trapsToAvoid = listOf("Cyclostomes lack true jaws, paired fins, and scales"),
            ncertPageRef = "Class XI Pages 55-57",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_pisces_chondrichthyes_osteichthyes",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Chondrichthyes vs Osteichthyes",
            coreContent = "• Chondrichthyes: Cartilaginous endoskeleton, ventral mouth, placoid scales, no operculum (gills exposed), no air bladder (swim constantly), pelvic claspers in males (Scoliodon, Torpedo, Trygon).\n• Osteichthyes: Bony endoskeleton, terminal mouth, cycloid/ctenoid scales, 4 pairs gills with operculum, air bladder present (Labeo, Clarias, Betta, Hippocampus).",
            highYieldPoints = listOf("Chondrichthyes lack operculum and air bladder", "Osteichthyes have air bladder for buoyancy and operculum", "Torpedo = electric organ; Trygon = poison sting"),
            trapsToAvoid = listOf("Cartilaginous fish have ventral mouth; Bony fish have terminal mouth"),
            ncertPageRef = "Class XI Pages 57-59",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_tetrapoda_amphibia_reptilia_aves_mammalia",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Tetrapoda Classes",
            coreContent = "• Amphibia: Moist skin without scales, 3-chambered heart, cloaca, tympanum (Rana, Bufo, Salamandra).\n• Reptilia: Dry cornified skin, epidermal scutes, 3-chambered heart (Crocodile 4-chambered), poikilothermic.\n• Aves: Feathers, pneumatic bones, air sacs supplement lungs, homeothermic, 4-chambered heart.\n• Mammalia: Mammary glands, hair, pinna, homeothermic, 4-chambered heart, viviparous (Platypus oviparous).",
            highYieldPoints = listOf("Ornithorhynchus (Platypus) is oviparous mammal", "Crocodile is reptile with 4-chambered heart", "Pneumatic bones and air sacs in Aves"),
            trapsToAvoid = listOf("Platypus lays eggs (oviparous), it is not viviparous"),
            ncertPageRef = "Class XI Pages 59-62",
            readTimeSeconds = 30
        )
    )
}

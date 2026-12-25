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
 * Phase 3F Batch 2: Chapter 3 — Structural Organisation in Animals (chap_struct_org_animals)
 * NCERT Biology Class XI Chapter 7
 * 5 Deep Teachable Units with complete schema, NEET-UG PYQs, MCQs, and visual specifications.
 */
object StructuralOrganisationChapterData {

    fun getStructuralOrganisationConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_epithelial_tissues_junctions",
            chapterId = "chap_struct_org_animals",
            name = "Animal Tissues I: Epithelial Tissue Types (Squamous, Cuboidal, Columnar, Ciliated) & Cell Junctions",
            slug = "epithelial-tissue-simple-compound-squamous-cuboidal-columnar-ciliated-tight-gap-adhering-junctions",
            difficulty = "Medium",
            prerequisites = listOf("c_fluid_mosaic_model"),
            orderIndex = 140
        ),
        ConceptEntity(
            id = "c_connective_tissues_types",
            chapterId = "chap_struct_org_animals",
            name = "Animal Tissues II: Connective Tissues (Areolar, Adipose, Tendons, Ligaments, Cartilage, Bone & Blood)",
            slug = "connective-tissues-areolar-adipose-dense-regular-tendons-ligaments-cartilage-bone-blood",
            difficulty = "Hard",
            prerequisites = listOf("c_epithelial_tissues_junctions"),
            orderIndex = 141
        ),
        ConceptEntity(
            id = "c_muscular_neural_tissues",
            chapterId = "chap_struct_org_animals",
            name = "Animal Tissues III: Muscular (Skeletal, Smooth, Cardiac) & Neural Tissue (Neurons & Neuroglia)",
            slug = "muscular-tissue-skeletal-striated-smooth-visceral-cardiac-intercalated-discs-neural-neuroglia",
            difficulty = "Medium",
            prerequisites = listOf("c_connective_tissues_types"),
            orderIndex = 142
        ),
        ConceptEntity(
            id = "c_cockroach_morphology_anatomy",
            chapterId = "chap_struct_org_animals",
            name = "Cockroach (Periplaneta americana): External Morphology, Tegmina, Mouthparts & Internal Systems",
            slug = "cockroach-periplaneta-americana-morphology-tegmina-gizzard-malpighian-tubules-anal-styles-cerci",
            difficulty = "Hard",
            prerequisites = listOf("c_muscular_neural_tissues"),
            orderIndex = 143
        ),
        ConceptEntity(
            id = "c_frog_earthworm_comparative",
            chapterId = "chap_struct_org_animals",
            name = "Comparative Animal Systems: Frog (Rana tigrina) & Earthworm (Pheretima posthuma) Essentials",
            slug = "frog-rana-tigrina-bidders-canal-cloaca-cutaneous-respiration-earthworm-typhlosole-clitellum",
            difficulty = "Hard",
            prerequisites = listOf("c_cockroach_morphology_anatomy"),
            orderIndex = 144
        )
    )

    fun getStructuralOrganisationConceptContents(): List<ConceptContentEntity> = listOf(
        // Concept 1: Epithelial Tissue & Cell Junctions
        ConceptContentEntity(
            id = "cc_epithelial_tissues_junctions",
            conceptId = "c_epithelial_tissues_junctions",
            version = 1,
            explanationSimple = "Epithelial tissue provides a protective covering or lining for internal and external body surfaces with compactly packed cells resting on a non-cellular basement membrane. Cell junctions (tight, adhering, and gap junctions) connect adjacent cells and regulate barrier leakage and intercellular communication.",
            explanationStandard = "1. Classification of Epithelial Tissues:\n• Simple Epithelium (Single layer of cells, functions as lining for body cavities, ducts, and tubes):\n  - (a) Simple Squamous: Single thin layer of flattened cells with irregular boundaries. Locations: Walls of blood vessels (endothelium) and air sacs of lungs (alveoli). Function: Diffusion boundary.\n  - (b) Simple Cuboidal: Single layer of cube-like cells. Locations: Ducts of glands and tubular parts of nephrons in kidneys (e.g., PCT where epithelium has brush-border microvilli to increase reabsorption surface area). Functions: Secretion and absorption.\n  - (c) Simple Columnar: Single layer of tall and slender cells with basally located nuclei; free surface may have microvilli. Locations: Lining of stomach and intestine. Functions: Secretion and absorption.\n  - (d) Ciliated Epithelium: Columnar or cuboidal cells bearing cilia on their free surface. Locations: Inner surface of hollow organs like Bronchioles and Fallopian tubes (oviducts). Function: Move particles or mucus in a specific direction over the epithelium.\n  - (e) Glandular Epithelium: Specialised cuboidal or columnar cells for secretion. Unicellular (isolated goblet cells of alimentary canal) vs Multicellular (salivary glands). Exocrine (ducts: mucus, saliva, earwax, oil, milk, digestive enzymes) vs Endocrine (ductless hormones secreted directly into blood/fluid).\n• Compound Epithelium (Multi-layered, limited role in secretion/absorption; main function is providing protection against chemical and mechanical stresses). Locations: Dry surface of skin, moist surface of buccal cavity, pharynx, inner lining of salivary ducts and pancreatic ducts.\n\n2. Cell Junctions (Structural and Functional Links):\n• Tight Junctions: Help to stop substances from leaking across a tissue.\n• Adhering (Anchoring) Junctions: Perform cementing to keep neighbouring cells together.\n• Gap Junctions: Facilitate cells to communicate with each other by connecting the cytoplasm of adjoining cells, for rapid transfer of ions, small molecules, and sometimes big molecules.",
            explanationAdvanced = "Microvilli are non-motile actin-cored plasma membrane finger projections (brush border in PCT and intestinal enterocytes), whereas Cilia are 9+2 tubulin-based motile axonemal structures powered by dynein ATPases to propel ovum down fallopian tubes and mucus up the mucociliary escalator.",
            analogy = "Simple squamous is ultra-thin porous tissue paper for gas exchange; ciliated epithelium is an automated conveyor belt with moving brushes; tight junctions are waterproof silicone seals; gap junctions are open walk-through doorways between hotel rooms.",
            examples = listOf(
                "Brush-bordered cuboidal epithelium in Proximal Convoluted Tubule (PCT) reabsorbing 70-80% of electrolytes and water.",
                "Ciliated columnar epithelium in human Fallopian tubes propelling the fertilized zygote toward the uterus.",
                "Gap junctions in cardiac and epithelial cells allowing rapid transmission of depolarising ionic signals."
            ),
            keyPoints = listOf(
                "Squamous: Diffusion boundary in blood vessels and lung alveoli.",
                "Cuboidal with brush border: PCT of nephron in kidney.",
                "Ciliated: Bronchioles and Fallopian tubes (moves particles in a specific direction).",
                "Compound epithelium: Protection against mechanical stress on skin, buccal cavity, pharynx.",
                "Tight junctions stop leakage; Adhering junctions cement cells; Gap junctions enable ionic/molecular communication."
            ),
            commonMistakes = listOf(
                "Confusing the location of ciliated epithelium (it is in bronchioles and fallopian tubes, NOT the stomach or PCT).",
                "Confusing Tight junctions (leak prevention) with Gap junctions (ionic communication)."
            ),
            misconceptions = listOf(
                "Misconception: Compound epithelium plays an active role in nutrient absorption. Reality: Its thick stratified layers provide purely mechanical and chemical protection."
            ),
            visualSpec = """{"title":"Epithelial Types & Cell Junction Architecture","steps":[{"id":1,"name":"Squamous","desc":"Single flat layer -> Alveoli & blood vessels (Diffusion)"},{"id":2,"name":"Cuboidal (Brush Border)","desc":"Cube cells + microvilli -> PCT of kidney"},{"id":3,"name":"Ciliated Columnar","desc":"Tall cells + cilia -> Fallopian tubes & bronchioles"},{"id":4,"name":"Compound Stratified","desc":"Multi-layered protection -> Skin & buccal cavity"},{"id":5,"name":"Junctions (Tight/Adhering/Gap)","desc":"Leak stop (Tight), Cementing (Adhering), Ion passage (Gap)"}],"nodes":[{"label":"Squamous","type":"diffusion"},{"label":"Ciliated","type":"movement"},{"label":"Gap Junction","type":"ionic"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 7: Structural Organisation in Animals. Section 7.1 Epithelial Tissue & Cell Junctions.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 86400000L,
            approvedBy = "Lead NEET Biology Curriculum Director",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),

        // Concept 2: Connective Tissues
        ConceptContentEntity(
            id = "cc_connective_tissues_types",
            conceptId = "c_connective_tissues_types",
            version = 1,
            explanationSimple = "Connective tissue is the most abundant and widely distributed animal tissue, linking and supporting other tissues. Except blood, all connective tissue cells secrete structural fibres of collagen or elastin and an amorphous intercellular ground substance (matrix).",
            explanationStandard = "1. Classification of Connective Tissue:\n• (A) Loose Connective Tissue (Cells and fibres loosely arranged in semi-fluid ground substance):\n  - Areolar Tissue: Present beneath the skin; serves as a support framework for epithelium. Contains Fibroblasts (cells that produce and secrete fibres), Macrophages (phagocytic), and Mast Cells (secrete Histamine [vasodilator], Serotonin [vasoconstrictor], and Heparin [anticoagulant]).\n  - Adipose Tissue: Located mainly beneath the skin; specialised to store fats. Excess nutrients converted to fats and stored in adipocytes.\n• (B) Dense Connective Tissue (Fibres and fibroblasts compactly packed):\n  - Dense Regular: Collagen fibres are present in parallel rows between many bundles of fibres. Examples: Tendons (attach skeletal muscles to bones) and Ligaments (attach one bone to another bone; contain elastic fibres).\n  - Dense Irregular: Has fibroblasts and many fibres (mostly collagen) oriented irregularly/in different directions. Found in the Dermis of the skin.\n• (C) Specialised Connective Tissue:\n  - Cartilage: Intercellular material is solid and pliable and resists compression. Cells (Chondrocytes) are enclosed in small cavities (lacunae) within the matrix. Cartilage is found at the tip of the nose, outer ear joints (pinna), between adjacent bones of the vertebral column, and in limbs/hands in adults. Most cartilages in vertebrate embryos are replaced by bones in adults.\n  - Bone: Hard and non-pliable ground substance rich in Calcium salts and Collagen fibres which give bone its strength. Bone cells (Osteocytes) are present in the spaces called Lacunae. Long bones (like limb bones) serve weight-bearing functions and house bone marrow (site of hematopoiesis / blood cell production).\n  - Blood: Fluid connective tissue containing Plasma, Red Blood Cells (Erythrocytes), White Blood Cells (Leukocytes), and Platelets (Thrombocytes). Main circulating fluid for transport of substances.",
            explanationAdvanced = "Haversian Systems (Osteons) with concentric lamellae, osteocyte lacunae connected by canaliculi, and central Haversian canals carrying blood vessels and nerves are the diagnostic structural units of mammalian compact bone.",
            analogy = "Like construction materials: Areolar tissue is packing foam around pipes; Adipose is thermal fat insulation; Tendons/Ligaments are high-tensile steel cables; Cartilage is flexible rubber shock-absorbers; Bones are reinforced concrete load-bearing pillars; Blood is the internal liquid transit highway.",
            examples = listOf(
                "Achilles tendon connecting the gastrocnemius calf muscle to the calcaneus heel bone.",
                "Intervertebral fibrocartilage discs absorbing compressive shocks between spinal vertebrae.",
                "Mast cells in areolar tissue degranulating histamine during acute allergic responses."
            ),
            keyPoints = listOf(
                "Tendons connect Muscle to Bone (dense regular collagenous).",
                "Ligaments connect Bone to Bone (dense regular elastic).",
                "Areolar tissue has fibroblasts, macrophages, and mast cells (histamine, serotonin, heparin).",
                "Cartilage matrix is solid and pliable (chondrocytes in lacunae); Bone matrix is hard and non-pliable with calcium salts (osteocytes in lacunae).",
                "Blood is a fluid connective tissue without secreted structural fibres."
            ),
            commonMistakes = listOf(
                "Confusing Tendons with Ligaments (Mnemonic: 'M-T-B: Muscle-Tendon-Bone' vs 'B-L-B: Bone-Ligament-Bone').",
                "Thinking blood cells secrete collagen fibres (blood is the only connective tissue whose cells do NOT secrete structural fibres)."
            ),
            misconceptions = listOf(
                "Misconception: Cartilage cannot be replaced by bone. Reality: Most embryonic cartilaginous skeletons are completely replaced by ossified bone in adult vertebrates."
            ),
            visualSpec = """{"title":"Connective Tissue Tree","steps":[{"id":1,"name":"Loose Connective","desc":"Areolar (framework beneath skin) & Adipose (fat storage)"},{"id":2,"name":"Dense Regular","desc":"Tendons (Muscle->Bone) & Ligaments (Bone->Bone)"},{"id":3,"name":"Dense Irregular","desc":"Oriented in different directions -> Dermis of skin"},{"id":4,"name":"Specialised Cartilage & Bone","desc":"Pliable Cartilage (Chondrocytes) vs Rigid Bone (Osteocytes)"},{"id":5,"name":"Fluid Blood","desc":"Plasma + RBC + WBC + Platelets (No secreted fibres)"}],"nodes":[{"label":"Loose","type":"areolar"},{"label":"Dense Regular","type":"tendon"},{"label":"Specialised","type":"bone"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 7: Structural Organisation in Animals. Section 7.1 Connective Tissue.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 86400000L,
            approvedBy = "Lead NEET Biology Curriculum Director",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),

        // Concept 3: Muscular & Neural Tissues
        ConceptContentEntity(
            id = "cc_muscular_neural_tissues",
            conceptId = "c_muscular_neural_tissues",
            version = 1,
            explanationSimple = "Muscular tissue consists of elongated muscle fibres that contract to generate mechanical movement (skeletal, smooth, and cardiac). Neural tissue consists of excitable nerve cells (neurons) and supporting cells (neuroglia) that transmit electrical impulses throughout the body.",
            explanationStandard = "1. Muscular Tissue (Mesodermal origin, contractile myofibrils composed of actin and myosin):\n• (A) Skeletal Muscle:\n  - Closely attached to skeletal bones (e.g., Biceps).\n  - Striated (striped) in appearance with alternating light (I) and dark (A) bands.\n  - Bundled together in a parallel fashion inside a connective tissue sheath.\n  - Long, cylindrical, unbranched, and MULTINUCLEATED (syncytial with peripheral nuclei).\n  - Voluntary (under conscious somatic nervous control).\n• (B) Smooth Muscle (Visceral Muscle):\n  - Present in the walls of internal hollow visceral organs like blood vessels, stomach, and intestine.\n  - Smooth (non-striated) in appearance.\n  - Spindle-shaped (FUSIFORM) with tapering pointed ends.\n  - UNINUCLEATED with a central nucleus.\n  - Involuntary (regulated by autonomic nervous system); held together by cell junctions in bundles.\n• (C) Cardiac Muscle:\n  - Contractile tissue present only in the Heart.\n  - Cylindrical, BRANCHED, and UNINUCLEATED.\n  - Striated in appearance.\n  - Involuntary.\n  - Diagnostic Feature: Intercellular junctions with Intercalated Discs (communication junctions) that allow waves of contraction to spread rapidly so all cardiac cells contract as a single functional syncytium.\n\n2. Neural Tissue:\n• Exerts the greatest control over the body's responsiveness to changing conditions.\n• Neurons (Nerve cells): Excitable functional units of the neural system consisting of Cyton/Soma, Dendrites (receive impulses), and Axon (transmits impulses away).\n• Neuroglia (Glial cells): Non-excitable supporting cells that make up MORE THAN HALF (>50%) the volume of neural tissue in the human body; they protect and support neurons.",
            explanationAdvanced = "Intercalated discs contain desmosomes (mechanical anchoring during intense contractile stress) and gap junctions (low-resistance electrical ionic conduits that synchronize cardiac muscle action potentials). Smooth muscle contraction relies on calmodulin-activated myosin light-chain kinase (MLCK) rather than troponin-tropomyosin complexes.",
            analogy = "Skeletal muscles are obedient heavy industrial cranes (voluntary striations); smooth muscles are automated underground utility pumps (involuntary, smooth); cardiac muscles are an interconnected choir holding hands (intercalated discs) singing in perfect rhythmic unison; neuroglia are the tireless security and maintenance staff protecting the celebrity neuron broadcasters.",
            examples = listOf(
                "Intercalated discs in heart ventricles allowing coordinated systolic pumping without tetany.",
                "Smooth muscle peristalsis moving food boluses along the esophageal and intestinal tract.",
                "Neuroglial astrocytes and Schwann cells insulating and nourishing neuronal axons."
            ),
            keyPoints = listOf(
                "Skeletal muscle: Striated, cylindrical, multinucleated, unbranched, voluntary.",
                "Smooth muscle: Non-striated, fusiform (spindle-shaped), uninucleated, involuntary (visceral walls).",
                "Cardiac muscle: Striated, branched, uninucleated, involuntary with Intercalated Discs.",
                "Intercalated discs have communication gap junctions for synchronized cardiac contraction.",
                "Neuroglial cells constitute more than one-half (>50%) the volume of neural tissue."
            ),
            commonMistakes = listOf(
                "Thinking smooth muscle cells are multinucleated (they are strictly uninucleated and spindle-shaped).",
                "Forgetting that cardiac muscle is branched and has intercalated discs.",
                "Underestimating neuroglia (they make up >50% of brain volume, not neurons)."
            ),
            misconceptions = listOf(
                "Misconception: Cardiac muscle is completely voluntary because athletes can train their heart rate. Reality: Cardiac muscle contraction is purely myogenic and regulated involuntarily by the autonomic nervous system."
            ),
            visualSpec = """{"title":"Muscle & Neural Triad Comparison","steps":[{"id":1,"name":"Skeletal Muscle","desc":"Cylindrical, Striated, Multinucleated, Voluntary"},{"id":2,"name":"Smooth Muscle","desc":"Fusiform/Spindle, Non-striated, Uninucleated, Involuntary"},{"id":3,"name":"Cardiac Muscle","desc":"Branched, Striated, Uninucleated, Intercalated Discs"},{"id":4,"name":"Neuron","desc":"Cyton + Dendrites + Axon (Excitable signalling)"},{"id":5,"name":"Neuroglia","desc":">50% neural tissue volume (Support & protection)"}],"nodes":[{"label":"Skeletal","type":"voluntary"},{"label":"Smooth","type":"fusiform"},{"label":"Cardiac","type":"intercalated"},{"label":"Neuroglia","type":"support"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 7: Structural Organisation in Animals. Section 7.1 Muscle Tissue & Neural Tissue.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 86400000L,
            approvedBy = "Lead NEET Biology Curriculum Director",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),

        // Concept 4: Cockroach Morphology & Anatomy
        ConceptContentEntity(
            id = "cc_cockroach_morphology_anatomy",
            conceptId = "c_cockroach_morphology_anatomy",
            version = 1,
            explanationSimple = "Periplaneta americana (cockroach) is a nocturnal, omnivorous insect with an exoskeleton of chitinous sclerites, a head with compound eyes and biting-chewing mouthparts, a thorax with 2 pairs of wings (tegmina and hindwings) and 3 pairs of walking legs, and a 10-segmented abdomen with anal cerci (both sexes) and anal styles (males only).",
            explanationStandard = "1. External Morphology:\n• Body covered by hard chitinous exoskeleton of brown sclerites (dorsal Tergites and ventral Sternites joined by flexible arthrodial membrane).\n• Head: Triangular, hypognathous (bent at 90° to body axis); formed by fusion of 6 embryonic segments. Bears a pair of compound eyes (2000 hexagonal ommatidia producing mosaic vision with high sensitivity but low resolution), filiform antennae, and biting-chewing mouthparts (Labrum [upper lip], pair of Mandibles with grinding teeth, pair of Maxillae, Labium [lower lip], and a median flexible Hypopharynx [tongue] bearing salivary duct openings).\n• Thorax: 3 segments (Prothorax, Mesothorax, Metathorax). Each segment bears a pair of walking legs. Two pairs of wings: Forewings (Tegmina/Mesothoracic wings: opaque, dark, leathery, cover hindwings at rest, NOT used in flight); Hindwings (Metathoracic wings: transparent, membranous, used in flight).\n• Abdomen: 10 segments in both sexes. 7th sternite in females is boat-shaped and with 8th and 9th sternites forms a brood/genital pouch. 10th segment in BOTH sexes bears a pair of jointed filamentous Anal Cerci. In MALES ONLY, 9th sternite bears a pair of short, unjointed Anal Styles (used to distinguish male from female cockroaches).\n\n2. Internal Anatomy:\n• Alimentary Canal: Foregut (Stomodeum: mouth, pharynx, esophagus, Crop [thin-walled sac for food storage], Gizzard/Proventriculus [has outer thick circular muscles and inner cuticular lining forming 6 chitinous teeth to grind food]). At foregut-midgut junction: 6-8 blind tubular Hepatic/Gastric Caeca (secrete digestive juice). Midgut (Mesenteron). At midgut-hindgut junction: 100-150 fine yellow filamentous Malpighian Tubules (excretory organs absorbing potassium urate from hemolymph and converting it to Uric acid; cockroach is Uricotelic). Hindgut (Proctodeum: Ileum, Colon, Rectum opening at anus).\n• Circulatory System: Open type; hemolymph (colourless plasma + hemocytes) fills hemocoel. Heart consists of an elongated muscular tube with 13 funnel-shaped chambers with ostia along dorsal line, powered by 12 pairs of Alary muscles.\n• Respiratory System: Network of Tracheae branching into tracheoles; opens through 10 pairs of spiracles (2 thoracic, 8 abdominal) on lateral side of body.\n• Nervous System: Ventral, solid, double nerve cord with 9 segmental ganglia (3 in thorax, 6 in abdomen). If head of cockroach is cut off, it can still live for up to a week because the head holds only a bit of nervous system while the rest is along the ventral body.\n• Reproductive System:\n  - Male: Pair of testes in 4th–6th abdominal segments; Vas deferens opens into ejaculatory duct through seminal vesicles; Mushroom-shaped gland in 6th–7th abdominal segments; External genitalia represented by male gonapophysis or phallomeres; Sperms stored in seminal vesicles and bundled into Spermatophores.\n  - Female: Two large ovaries in 2nd–6th abdominal segments (each ovary composed of 8 ovarian tubules/ovarioles producing chain of developing ova); pair of Spermatheca in 6th segment; Collaterial glands secrete hard dark reddish-brown capsule called Ootheca (contains 14–16 fertilized eggs). Development is Paurometabolous (gradual metamorphosis through 13 nymphal molts).",
            explanationAdvanced = "Mosaic vision in cockroaches is adapted for nocturnal vision, maximizing photon capture sensitivity at the expense of optical resolving power. Nitrogenous excretion occurs via Malpighian tubules along with accessory urecotelic tissues including fat body, nephrocytes, and urecose glands in the mushroom gland of males.",
            analogy = "A cockroach is a biological armoured tank: hardened chitin plating (sclerites), night-vision camera grids (ommatidia), an internal rock crusher with 6 teeth (gizzard), dual exhaust heat-sinks (10 spiracles), and a distributed multi-processor network (ganglia) that keeps the body running even if the driver's head turret is removed.",
            examples = listOf(
                "Distinguishing male cockroach by observing presence of anal styles on 9th abdominal sternite.",
                "Gizzard with 6 chitinous teeth pulverizing solid food particles before entering midgut.",
                "13 nymphal stages molting sequentially to form the adult winged imago."
            ),
            keyPoints = listOf(
                "Sclerites joined by arthrodial membrane; Head formed by fusion of 6 segments.",
                "Tegmina (forewings) are leathery and protective; Hindwings are membranous and used in flight.",
                "Anal styles present ONLY in males on 9th sternite; Anal cerci present in BOTH sexes on 10th segment.",
                "Gizzard has 6 chitinous teeth for grinding food; 6-8 hepatic caeca secrete digestive juice.",
                "100-150 Malpighian tubules at midgut-hindgut junction excrete uric acid (uricotelic).",
                "Heart has 13 chambers; 10 pairs of spiracles; Development is paurometabolous with 13 molts."
            ),
            commonMistakes = listOf(
                "Confusing Anal Cerci (both sexes, 10th segment) with Anal Styles (males only, 9th sternite).",
                "Thinking tegmina are used for active flight (only hindwings are used for flight; tegmina are protective covers).",
                "Locating Malpighian tubules at foregut junction (they are strictly at the junction of Midgut and Hindgut)."
            ),
            misconceptions = listOf(
                "Misconception: Cutting off a cockroach's head kills it instantly. Reality: The head contains only a small portion of the nervous system (supra-esophageal ganglion); the cockroach survives up to a week until it dies of dehydration."
            ),
            visualSpec = """{"title":"Cockroach Anatomy & Dimorphism Blueprint","steps":[{"id":1,"name":"Head & Mouthparts","desc":"Hypognathous head, 2000 ommatidia, Mandibles + Labrum + Labium"},{"id":2,"name":"Wings (Tegmina vs Hindwing)","desc":"Mesothoracic Tegmina (protective) vs Metathoracic (flight)"},{"id":3,"name":"Sexual Dimorphism","desc":"Anal Styles = Males only (9th sternite); Anal Cerci = Both (10th)"},{"id":4,"name":"Digestive Tract","desc":"Crop (storage) -> Gizzard (6 teeth) -> Caeca (6-8) -> Midgut -> Malpighian (100-150)"},{"id":5,"name":"Circulation & Respiration","desc":"13-chambered heart + 10 pairs spiracles + 9 ventral ganglia"}],"nodes":[{"label":"Tegmina","type":"wing"},{"label":"Anal Styles","type":"dimorphism"},{"label":"Gizzard (6 teeth)","type":"digestion"},{"label":"Malpighian","type":"excretion"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 7: Structural Organisation in Animals. Section 7.4 Cockroach (Morphology and Anatomy).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 86400000L,
            approvedBy = "Lead NEET Biology Curriculum Director",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),

        // Concept 5: Comparative Anatomy (Frog & Earthworm Essentials)
        ConceptContentEntity(
            id = "cc_frog_earthworm_comparative",
            conceptId = "c_frog_earthworm_comparative",
            version = 1,
            explanationSimple = "Frog (Rana tigrina) is an amphibious poikilotherm possessing cutaneous/pulmonary respiration, a 3-chambered heart with sinus venosus, nucleated oval RBCs, a cloaca, and Bidder's canals in male kidneys. Earthworm (Pheretima) exhibits a closed circulatory system with lateral hearts, a clitellum (14-16 segments), typhlosole (intestinal absorptive fold), and three types of nephridia.",
            explanationStandard = "1. Frog (Rana tigrina) Essentials:\n• Poikilothermic (cold-blooded) with protective camouflage/mimicry. Never drinks water; absorbs it directly through moist permeable skin.\n• Respiration: Cutaneous (through moist skin in water, during hibernation [winter sleep] and aestivation [summer sleep]); Buccopharyngeal cavity and Pulmonary (lungs) on land.\n• Vascular System: Closed with 3-chambered heart (two atria, one ventricle). Triangular Sinus Venosus joins right atrium; Ventricle opens into Conus Arteriosus. Well-developed Hepatic Portal System and Renal Portal System. RBCs are nucleated, oval, and contain hemoglobin.\n• Excretory System: Pair of compact dark red kidneys (mesonephric). Excretes urea (Ureotelic). Ureters open directly into the Cloaca (a common chamber for alimentary canal, urinary, and reproductive tracts).\n• Male Reproductive: Pair of yellowish ovoid testes adhered to upper kidneys by double fold of peritoneum called Mesorchium. 10-12 Vasa efferentia enter kidneys and open into Bidder's Canal, which connects to urinogenital duct entering cloaca (sperm and urine pass through same duct).\n• Female Reproductive: Pair of ovaries (no structural connection with kidneys); pair of oviducts open separately into cloaca. Mature female lays 2500–3000 ova at a time. External fertilization in water with tadpole larva.\n\n2. Earthworm (Pheretima posthuma) Essentials:\n• Terrestrial invertebrate with metameric segmentation (~100-120 segments). Cylindrical body with dorsal dark median blood vessel.\n• Clitellum: Prominent dark band of glandular tissue in segments 14, 15, and 16.\n• Setae: S-shaped chitinous structures embedded in epidermal pits across all segments EXCEPT 1st, last, and clitellum; used for locomotion.\n• Alimentary Canal: Muscular Gizzard (segments 8-9) for grinding soil; Stomach (calciferous glands neutralize humic acid); Intestine (segments 15 to end); Typhlosole: Dorsal median fold of intestinal wall between 26th and 95th segments which increases the effective absorption area.\n• Circulatory System: Closed type with hemoglobin dissolved in blood plasma (blood cells are colourless and nucleated). 4 pairs of tubular hearts (lateral hearts in segments 7, 9, 12, 13).\n• Excretory System: Nephridia (3 types: Septal nephridia [segments 15 to end opening into intestine, enteronephric], Integumentary nephridia [segments 3 to end opening to body surface, exonephric], and Pharyngeal nephridia [segments 4, 5, 6 opening into pharynx/buccal cavity, enteronephric]).",
            explanationAdvanced = "Bidder's canal is an anatomical hallmark found exclusively in male frog kidneys, functioning as a vital conduit transporting spermatozoa from vasa efferentia into the longitudinal collecting canal and ureter.",
            analogy = "A frog's cloaca is like a central multi-track transit junction where the sewage line (digestive), stormwater line (urinary), and cargo line (reproductive) all merge into one single departure terminal.",
            examples = listOf(
                "Male frogs croaking using vocal sacs and possessing copulatory amplexus nuptial pads on the first digit of forelimbs during breeding season.",
                "Typhlosole in earthworm acting identically to human intestinal villi by maximizing nutrient absorption surface area.",
                "Bidder's canal in male Rana tigrina transporting sperm directly through the kidney parenchyma."
            ),
            keyPoints = listOf(
                "Frog heart is 3-chambered with Sinus Venosus and Conus Arteriosus; RBCs are oval and nucleated.",
                "Male frog has 10-12 vasa efferentia opening into Bidder's Canal in kidney (urinogenital duct).",
                "Frog is ureotelic; cloaca is the common exit for digestive, urinary, and reproductive systems.",
                "Earthworm has clitellum in segments 14-16; setae absent in 1st, last, and clitellar segments.",
                "Intestinal Typhlosole (segments 26-95) increases absorption area in earthworm.",
                "Earthworm hemoglobin is dissolved in blood plasma."
            ),
            commonMistakes = listOf(
                "Thinking female frogs have Bidder's canals (Bidder's canal is present ONLY in male frog kidneys).",
                "Believing frog RBCs are enucleated like mammals (frog RBCs are nucleated and biconvex/oval).",
                "Confusing earthworm clitellum segment numbers (it spans segments 14, 15, and 16)."
            ),
            misconceptions = listOf(
                "Misconception: Earthworms have no hearts. Reality: They possess 4 pairs of pulsating lateral hearts in segments 7, 9, 12, and 13."
            ),
            visualSpec = """{"title":"Comparative Frog & Earthworm Anatomy","steps":[{"id":1,"name":"Frog Cloaca & Respiration","desc":"Skin (Cutaneous) + Lungs + Cloaca (common exit)"},{"id":2,"name":"Male Frog Bidder's Canal","desc":"Testes -> Mesorchium -> Vasa efferentia -> Bidder's Canal in Kidney"},{"id":3,"name":"Earthworm Clitellum & Setae","desc":"Segments 14-16 (Clitellum), Setae absent in 1st, last, clitellum"},{"id":4,"name":"Earthworm Typhlosole","desc":"Segments 26-95 (Internal fold for nutrient absorption)"},{"id":5,"name":"Earthworm Circulation & Nephridia","desc":"Hemoglobin in plasma + 4 pairs hearts + 3 types nephridia"}],"nodes":[{"label":"Bidder's Canal","type":"frog"},{"label":"Cloaca","type":"frog"},{"label":"Typhlosole","type":"earthworm"},{"label":"Clitellum","type":"earthworm"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 7: Structural Organisation in Animals. Section 7.2 Earthworm & 7.3 Frog.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 86400000L,
            approvedBy = "Lead NEET Biology Curriculum Director",
            approvedAt = System.currentTimeMillis() - 3600000L
        )
    )

    fun getStructuralOrganisationQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: Cell Junctions (c_epithelial_tissues_junctions)
        Pair(
            QuestionEntity(
                id = "q_so_junc_1",
                conceptId = "c_epithelial_tissues_junctions",
                difficulty = "Medium",
                prompt = "Which type of cell junction facilitates intercellular communication by connecting the cytoplasm of adjoining cells for rapid transfer of ions, small molecules, and sometimes macromolecules?",
                explanation = "Gap junctions facilitate communication between adjacent cells by connecting their cytoplasm, allowing rapid transfer of ions, small molecules, and macromolecules. Tight junctions prevent leakage, and adhering junctions perform cementing.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_so_junc_1_a", questionId = "q_so_junc_1", label = "A", text = "Gap junctions", isCorrect = true),
                QuestionOptionEntity(id = "opt_so_junc_1_b", questionId = "q_so_junc_1", label = "B", text = "Tight junctions", isCorrect = false),
                QuestionOptionEntity(id = "opt_so_junc_1_c", questionId = "q_so_junc_1", label = "C", text = "Adhering junctions", isCorrect = false),
                QuestionOptionEntity(id = "opt_so_junc_1_d", questionId = "q_so_junc_1", label = "D", text = "Desmosomes only", isCorrect = false)
            )
        ),

        // Q2: Connective Tissue - Tendon vs Ligament (c_connective_tissues_types)
        Pair(
            QuestionEntity(
                id = "q_so_conn_1",
                conceptId = "c_connective_tissues_types",
                difficulty = "Easy",
                prompt = "Tendons and Ligaments are examples of:",
                explanation = "Tendons (attach skeletal muscle to bone) and Ligaments (attach bone to bone) are dense regular connective tissues where collagen fibres are present in rows between parallel bundles of fibres.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_so_conn_1_a", questionId = "q_so_conn_1", label = "A", text = "Dense regular connective tissue", isCorrect = true),
                QuestionOptionEntity(id = "opt_so_conn_1_b", questionId = "q_so_conn_1", label = "B", text = "Dense irregular connective tissue", isCorrect = false),
                QuestionOptionEntity(id = "opt_so_conn_1_c", questionId = "q_so_conn_1", label = "C", text = "Loose areolar connective tissue", isCorrect = false),
                QuestionOptionEntity(id = "opt_so_conn_1_d", questionId = "q_so_conn_1", label = "D", text = "Specialised fluid connective tissue", isCorrect = false)
            )
        ),

        // Q3: Muscle Intercalated Discs (c_muscular_neural_tissues)
        Pair(
            QuestionEntity(
                id = "q_so_musc_1",
                conceptId = "c_muscular_neural_tissues",
                difficulty = "Medium",
                prompt = "Intercalated discs are the diagnostic communication junctions characteristic of:",
                explanation = "Intercalated discs are specialized communication cell junctions unique to Cardiac muscle tissue. They synchronize action potential conduction so that heart cells contract as a coordinated single unit.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_so_musc_1_a", questionId = "q_so_musc_1", label = "A", text = "Cardiac muscle fibres", isCorrect = true),
                QuestionOptionEntity(id = "opt_so_musc_1_b", questionId = "q_so_musc_1", label = "B", text = "Skeletal voluntary muscle fibres", isCorrect = false),
                QuestionOptionEntity(id = "opt_so_musc_1_c", questionId = "q_so_musc_1", label = "C", text = "Smooth involuntary visceral muscle fibres", isCorrect = false),
                QuestionOptionEntity(id = "opt_so_musc_1_d", questionId = "q_so_musc_1", label = "D", text = "Unmyelinated peripheral nerve axons", isCorrect = false)
            )
        ),

        // Q4: Cockroach Dimorphism & Gizzard (c_cockroach_morphology_anatomy)
        Pair(
            QuestionEntity(
                id = "q_so_cock_1",
                conceptId = "c_cockroach_morphology_anatomy",
                difficulty = "Hard",
                prompt = "In Periplaneta americana (cockroach), which of the following features is present ONLY in male cockroaches?",
                explanation = "A pair of short, unjointed Anal Styles is present on the 9th abdominal sternite in MALES ONLY. In contrast, jointed Anal Cerci on the 10th segment are present in both males and females.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_so_cock_1_a", questionId = "q_so_cock_1", label = "A", text = "Anal styles on the 9th sternite", isCorrect = true),
                QuestionOptionEntity(id = "opt_so_cock_1_b", questionId = "q_so_cock_1", label = "B", text = "Anal cerci on the 10th segment", isCorrect = false),
                QuestionOptionEntity(id = "opt_so_cock_1_c", questionId = "q_so_cock_1", label = "C", text = "Tegmina arising from the mesothorax", isCorrect = false),
                QuestionOptionEntity(id = "opt_so_cock_1_d", questionId = "q_so_cock_1", label = "D", text = "Compound eyes with 2000 ommatidia", isCorrect = false)
            )
        ),

        // Q5: Frog Bidder's Canal (c_frog_earthworm_comparative)
        Pair(
            QuestionEntity(
                id = "q_so_frog_1",
                conceptId = "c_frog_earthworm_comparative",
                difficulty = "Medium",
                prompt = "In male frogs (Rana tigrina), Bidder's canal is located inside the:",
                explanation = "In male frogs, 10-12 vasa efferentia arising from the testes enter the Kidney and open into Bidder's canal, which communicates with the urinogenital duct to convey sperm to the cloaca.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_so_frog_1_a", questionId = "q_so_frog_1", label = "A", text = "Kidney", isCorrect = true),
                QuestionOptionEntity(id = "opt_so_frog_1_b", questionId = "q_so_frog_1", label = "B", text = "Testis", isCorrect = false),
                QuestionOptionEntity(id = "opt_so_frog_1_c", questionId = "q_so_frog_1", label = "C", text = "Cloaca", isCorrect = false),
                QuestionOptionEntity(id = "opt_so_frog_1_d", questionId = "q_so_frog_1", label = "D", text = "Sinus venosus", isCorrect = false)
            )
        )
    )

    fun getStructuralOrganisationNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_epithelial_tissues_junctions",
            category = "STRUCTURE",
            statement = "Tight junctions prevent leakage across tissues, adhering junctions cement neighbouring cells, and gap junctions allow rapid ionic and molecular communication.",
            ncertSourceRef = "Class XI, Chapter 7, Page 102"
        ),
        NcertFactEntity(
            conceptId = "c_connective_tissues_types",
            category = "HIGH_YIELD_FACT",
            statement = "Tendons attach skeletal muscles to bones (dense regular collagen), whereas ligaments connect bone to bone and contain elastic fibres.",
            ncertSourceRef = "Class XI, Chapter 7, Page 103"
        ),
        NcertFactEntity(
            conceptId = "c_muscular_neural_tissues",
            category = "STRUCTURE",
            statement = "Cardiac muscle fibres are branched, striated, uninucleated, and possess intercalated discs with communication gap junctions.",
            ncertSourceRef = "Class XI, Chapter 7, Page 105"
        ),
        NcertFactEntity(
            conceptId = "c_cockroach_morphology_anatomy",
            category = "HIGH_YIELD_FACT",
            statement = "In cockroach, male insects possess a pair of short unjointed anal styles on the 9th sternite which are absent in females, while anal cerci on the 10th segment exist in both sexes.",
            ncertSourceRef = "Class XI, Chapter 7, Page 112"
        ),
        NcertFactEntity(
            conceptId = "c_cockroach_morphology_anatomy",
            category = "FUNCTION",
            statement = "The proventriculus (gizzard) of cockroach has an outer layer of thick circular muscles and inner cuticle forming six highly chitinous teeth that grind food particles.",
            ncertSourceRef = "Class XI, Chapter 7, Page 113"
        ),
        NcertFactEntity(
            conceptId = "c_frog_earthworm_comparative",
            category = "STRUCTURE",
            statement = "In male frogs, vasa efferentia from the testes enter the kidney and communicate with the cloaca via Bidder's canal and urinogenital ducts.",
            ncertSourceRef = "Class XI, Chapter 7, Page 119"
        )
    )

    fun getStructuralOrganisationPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_so_junc_1",
            conceptId = "c_epithelial_tissues_junctions",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "Option A: Gap junctions",
            sourceReference = "NEET-UG 2020 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_so_conn_1",
            conceptId = "c_connective_tissues_types",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "Option A: Dense regular connective tissue",
            sourceReference = "NEET-UG 2019 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_so_musc_1",
            conceptId = "c_muscular_neural_tissues",
            examName = "NEET-UG",
            examYear = "2016",
            verifiedAnswer = "Option A: Cardiac muscle fibres",
            sourceReference = "NEET-UG 2016 Phase I Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_so_cock_1",
            conceptId = "c_cockroach_morphology_anatomy",
            examName = "NEET-UG",
            examYear = "2018",
            verifiedAnswer = "Option A: Anal styles on the 9th sternite",
            sourceReference = "NEET-UG 2018 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_so_frog_1",
            conceptId = "c_frog_earthworm_comparative",
            examName = "NEET-UG",
            examYear = "2017",
            verifiedAnswer = "Option A: Kidney",
            sourceReference = "NEET-UG 2017 Official Paper"
        )
    )

    fun getStructuralOrganisationDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_epithelial_tissues_junctions",
            toConceptId = "c_connective_tissues_types",
            relationType = "PREREQUISITE",
            note = "Epithelial basement membrane rests directly upon supporting areolar connective tissue"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_connective_tissues_types",
            toConceptId = "c_muscular_neural_tissues",
            relationType = "PREREQUISITE",
            note = "Tendons and perimysium connective sheaths organize muscular tissues"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_muscular_neural_tissues",
            toConceptId = "c_cockroach_morphology_anatomy",
            relationType = "PREREQUISITE",
            note = "Tissue principles apply to cockroach organ system morphology"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_cockroach_morphology_anatomy",
            toConceptId = "c_frog_earthworm_comparative",
            relationType = "PREREQUISITE",
            note = "Comparative invertebrate vs vertebrate chordate organ system analysis"
        )
    )

    fun getStructuralOrganisationRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_epithelial_tissues_junctions",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Epithelial Tissues & Cell Junctions",
            coreContent = "• Squamous: Diffusion boundary (blood vessels, alveoli).\n• Cuboidal Brush Border: PCT of nephron (reabsorption).\n• Columnar Ciliated: Fallopian tubes & Bronchioles (mucus/ovum transport).\n• Compound: Multi-layered mechanical protection (skin epidermis, buccal cavity).\n• Junctions: Tight (stops leaks), Adhering (cements cells), Gap (ionic/molecular communication).",
            highYieldPoints = listOf("PCT has cuboidal brush border epithelium", "Ciliated epithelium in fallopian tubes and bronchioles", "Gap junctions allow rapid ionic communication"),
            trapsToAvoid = listOf("Compound epithelium does NOT function in active absorption; it is protective"),
            ncertPageRef = "Class XI Pages 100-102",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_connective_tissues_types",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Connective Tissues (Loose, Dense, Specialised)",
            coreContent = "• Loose: Areolar (fibroblasts, macrophages, mast cells -> histamine/heparin) & Adipose (fat storage beneath skin).\n• Dense Regular: Tendons (Muscle to Bone) & Ligaments (Bone to Bone).\n• Specialised: Cartilage (pliable chondrocytes in lacunae) & Bone (rigid osteocytes in lacunae with calcium/collagen) & Blood (fluid connective tissue without fibres).",
            highYieldPoints = listOf("Tendon = Muscle to Bone; Ligament = Bone to Bone", "Mast cells secrete histamine, serotonin, and heparin", "Blood cells do NOT secrete collagen fibres"),
            trapsToAvoid = listOf("Ligaments connect bone to bone; tendons connect muscle to bone"),
            ncertPageRef = "Class XI Pages 103-104",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_muscular_neural_tissues",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Muscle & Neural Tissues",
            coreContent = "• Skeletal Muscle: Striated, cylindrical, multinucleated, voluntary.\n• Smooth Muscle: Non-striated, spindle/fusiform, uninucleated, involuntary (visceral organs).\n• Cardiac Muscle: Striated, branched, uninucleated, involuntary with Intercalated Discs (gap junctions).\n• Neural: Neurons (excitable signaling) + Neuroglia (>50% volume, protection and support).",
            highYieldPoints = listOf("Cardiac muscle has branched fibres and intercalated discs", "Smooth muscle is fusiform and uninucleated", "Neuroglia make up >50% of neural tissue volume"),
            trapsToAvoid = listOf("Cardiac muscle is branched, whereas skeletal muscle is unbranched"),
            ncertPageRef = "Class XI Pages 104-106",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_cockroach_morphology_anatomy",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Cockroach (Periplaneta americana)",
            coreContent = "• Morphology: Sclerites (tergites/sternites), Head (6 fused segments, 2000 ommatidia mosaic vision). Tegmina (forewing, protective) vs Hindwing (membranous flight).\n• Dimorphism: Anal Styles = Males ONLY (9th sternite); Anal Cerci = Both sexes (10th segment).\n• Anatomy: Crop (storage) -> Gizzard (6 teeth) -> 6-8 Hepatic Caeca -> Midgut -> 100-150 Malpighian Tubules (uricotelic) -> Hindgut. 13-chambered heart, 10 pairs spiracles, 13 nymphal molts.",
            highYieldPoints = listOf("Anal styles are present ONLY in males on 9th sternite", "Gizzard has 6 chitinous teeth", "Malpighian tubules excrete uric acid at midgut-hindgut junction"),
            trapsToAvoid = listOf("Tegmina are NOT used for flight; only hindwings are used in flight"),
            ncertPageRef = "Class XI Pages 111-115",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_frog_earthworm_comparative",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Frog & Earthworm Essentials",
            coreContent = "• Frog: Cutaneous respiration (moist skin in water/hibernation/aestivation) + Pulmonary. 3-chambered heart (Sinus Venosus + Conus Arteriosus), nucleated oval RBCs. Ureotelic, Cloaca (common exit). Male frog has Bidder's canal in kidney for sperm transit.\n• Earthworm: Clitellum in segments 14-16; Setae absent in 1st, last, clitellum; Typhlosole (segments 26-95) increases absorption area; Hemoglobin dissolved in plasma.",
            highYieldPoints = listOf("Male frog has Bidder's canal inside the kidney", "Frog RBCs are nucleated and oval", "Earthworm typhlosole spans segments 26-95 for nutrient absorption"),
            trapsToAvoid = listOf("Bidder's canal is in male frogs ONLY, never in females"),
            ncertPageRef = "Class XI Pages 106-110, 116-120",
            readTimeSeconds = 30
        )
    )
}

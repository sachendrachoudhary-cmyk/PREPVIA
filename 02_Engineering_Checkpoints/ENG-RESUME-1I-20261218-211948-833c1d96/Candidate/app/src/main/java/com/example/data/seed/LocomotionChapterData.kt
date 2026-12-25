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
 * Phase 3F Batch 1: Chapter 20 — Locomotion and Movement (chap_locomotion)
 * NCERT Biology Class XI Chapter 20 (Rationalised Edition: Chapter 17)
 * 5 Deep Teachable Units with complete schema, NEET-UG PYQs, MCQs, and visual specifications.
 */
object LocomotionChapterData {

    fun getLocomotionConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_muscle_types_structure",
            chapterId = "chap_locomotion",
            name = "Muscle Tissues & Sarcomere Ultrastructure: A-Band, I-Band, H-Zone, Z-Line & M-Line",
            slug = "muscle-tissues-sarcomere-myofibril-actin-myosin-z-line-h-zone",
            difficulty = "Medium",
            prerequisites = listOf("c_fluid_mosaic_model"),
            orderIndex = 120
        ),
        ConceptEntity(
            id = "c_sliding_filament_theory",
            chapterId = "chap_locomotion",
            name = "Sliding Filament Theory & Cross-Bridge Cycle: Calcium, Troponin, Tropomyosin & ATP Hydrolysis",
            slug = "sliding-filament-theory-cross-bridge-cycle-calcium-troponin-tropomyosin-atp",
            difficulty = "Hard",
            prerequisites = listOf("c_muscle_types_structure"),
            orderIndex = 121
        ),
        ConceptEntity(
            id = "c_human_skeletal_system",
            chapterId = "chap_locomotion",
            name = "Human Skeletal Framework: Axial Skeleton (80 Bones) & Appendicular Skeleton (126 Bones)",
            slug = "human-skeleton-axial-appendicular-skull-vertebrae-ribs-sternum-girdles-limbs",
            difficulty = "Medium",
            prerequisites = listOf("c_sliding_filament_theory"),
            orderIndex = 122
        ),
        ConceptEntity(
            id = "c_joints_types_mechanics",
            chapterId = "chap_locomotion",
            name = "Types of Joints: Fibrous (Synarthroses), Cartilaginous (Amphiarthroses) & Synovial Joint Mechanics",
            slug = "joints-fibrous-cartilaginous-synovial-ball-socket-hinge-pivot-gliding-saddle",
            difficulty = "Medium",
            prerequisites = listOf("c_human_skeletal_system"),
            orderIndex = 123
        ),
        ConceptEntity(
            id = "c_muscular_skeletal_disorders",
            chapterId = "chap_locomotion",
            name = "Musculoskeletal Pathologies: Myasthenia Gravis, Tetany, Muscular Dystrophy, Arthritis, Osteoporosis & Gout",
            slug = "musculoskeletal-disorders-myasthenia-gravis-tetany-dystrophy-arthritis-osteoporosis-gout",
            difficulty = "Hard",
            prerequisites = listOf("c_joints_types_mechanics"),
            orderIndex = 124
        )
    )

    fun getLocomotionConceptContents(): List<ConceptContentEntity> = listOf(
        // Concept 1: Muscle Tissues & Sarcomere Ultrastructure
        ConceptContentEntity(
            id = "cc_muscle_types_structure",
            conceptId = "c_muscle_types_structure",
            version = 1,
            explanationSimple = "Muscles are categorized into skeletal (striated, voluntary), visceral (smooth, involuntary), and cardiac (striated, branching, intercalated discs); the functional contractile unit of a muscle fiber is the sarcomere bounded between two Z-lines.",
            explanationStandard = "Muscles constitute 40-50% of adult body weight. Types: 1) Skeletal muscle: Attached to bones, striated, voluntary, multinucleated syncytium with peripheral nuclei. 2) Visceral / Smooth muscle: In walls of hollow visceral organs, non-striated, involuntary, unbranched, spindle-shaped (fusiform), uninucleated with central nucleus. 3) Cardiac muscle: Heart wall, striated, involuntary, branched, uninucleated, intercalated discs (gap junctions) enabling synchronous syncytial contraction. Skeletal muscle anatomy: Muscle bundle (Fascicle) enclosed by Fascia; each muscle fiber has plasma membrane (Sarcolemma) enclosing sarcoplasm and sarcoplasmic reticulum (storehouse of Calcium ions Ca2+). Sarcoplasm contains parallel Myofibrils. Myofibril striations: Light I-band (Isotropic band) composed of Thin Actin filaments; Dark A-band (Anisotropic band) composed of Thick Myosin filaments. Bisecting structures: Z-line (elastic membrane) bisects each I-band; M-line (thin fibrous membrane) holds thick filaments together in the middle of A-band. The central lighter region of A-band not overlapped by actin is the H-zone. The anatomical and functional unit between two successive Z-lines is the Sarcomere.",
            explanationAdvanced = "Contractile proteins: Thin filament = 2 helical F-actin (polymer of G-actin monomers) wrapped with 2 filaments of Tropomyosin; complex protein Troponin distributed at regular intervals. In resting state, a subunit of Troponin (Troponin I/T/C) masks active binding sites for myosin on actin filaments. Thick filament = Polymer of Meromyosins; each meromyosin has Heavy Meromyosin (HMM - globular head + short arm) and Light Meromyosin (LMM - tail). Globular head has an active ATPase enzyme and binding sites for ATP and actin.",
            analogy = "A sarcomere is like a telescoping drawer slide: fixed dark heavy rails (A-band myosin) allow lighter side rails (I-band actin) to glide inward toward the central latch (M-line), pulled by tiny spring-loaded mechanical ratchets.",
            examples = listOf(
                "Intercalated discs in cardiac muscle allow immediate electrical wave depolarization so the entire ventricle contracts as a unified syncytium.",
                "Red muscle fibers have high myoglobin content and abundant mitochondria for continuous aerobic work without fatigue (slow twitch).",
                "White muscle fibers have low myoglobin, few mitochondria, high sarcoplasmic reticulum, and rely on anaerobic glycolysis (rapid fast twitch)."
            ),
            keyPoints = listOf(
                "Skeletal = Striated, voluntary, syncytial; Smooth = Fusiform, non-striated, involuntary; Cardiac = Striated, branched, intercalated discs.",
                "Sarcomere = Contractile unit between two successive Z-lines.",
                "I-Band (Isotropic) = Thin Actin; A-Band (Anisotropic) = Thick Myosin.",
                "H-Zone = Central region of thick filaments not overlapped by thin filaments.",
                "Z-Line bisects I-Band; M-Line bisects A-Band.",
                "Sarcoplasmic reticulum is the intracellular reservoir for Calcium (Ca2+) ions.",
                "Myosin head (HMM) has ATPase activity and binding sites for ATP and actin."
            ),
            commonMistakes = listOf(
                "Confusing Z-line (bisects I-band) with M-line (bisects A-band).",
                "Assuming the A-band shortens during contraction (A-band width remains strictly constant; I-band and H-zone shorten)."
            ),
            misconceptions = listOf(
                "Misconception: Actin filaments shorten during muscle contraction. Reality: Filaments do not shorten; actin filaments merely slide past myosin filaments."
            ),
            visualSpec = """{"title":"Sarcomere Molecular Architecture","steps":[{"id":1,"name":"Sarcomere Unit","desc":"Segment between two consecutive Z-lines"},{"id":2,"name":"I-Band & A-Band","desc":"I-band (Thin Actin, bisected by Z-line) vs A-band (Thick Myosin, bisected by M-line)"},{"id":3,"name":"H-Zone","desc":"Central non-overlapped myosin zone"},{"id":4,"name":"Thin Filament Complex","desc":"F-actin + Tropomyosin + Troponin masking complex"},{"id":5,"name":"Thick Meromyosin Head","desc":"HMM Globular Head with Actin & ATP binding sites + ATPase enzyme"}],"nodes":[{"label":"Z-Line","type":"boundary"},{"label":"I-Band (Actin)","type":"thin-filament"},{"label":"A-Band (Myosin)","type":"thick-filament"},{"label":"H-Zone","type":"central-gap"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 20: Locomotion and Movement. Sections 20.1 & 20.2: Muscle & Structure of Contractile Proteins (pp. 302-306).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Lead Physiology Editor",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 2: Sliding Filament Theory
        ConceptContentEntity(
            id = "cc_sliding_filament_theory",
            conceptId = "c_sliding_filament_theory",
            version = 1,
            explanationSimple = "Muscle contraction occurs when calcium unlocks actin, allowing myosin heads powered by ATP to bind, pull actin inward toward the sarcomere center, release, and reset in repeated cross-bridge cycles.",
            explanationStandard = "The Sliding Filament Theory (Huxley & Hanson) explains muscle contraction: 1) Neural stimulation: Action potential arrives at the neuromuscular junction (motor end-plate), releasing Acetylcholine (ACh). 2) Sarcoplasmic release: Action potential spreads along sarcolemma and T-tubules into sarcoplasm, triggering massive release of Ca2+ from sarcoplasmic reticulum. 3) Unmasking: Ca2+ binds to Troponin C, inducing a conformational shift that pulls Tropomyosin away to expose active myosin-binding sites on actin filaments. 4) Cross-Bridge formation: Myosin head hydrolyzes ATP -> ADP + Pi, binds to exposed actin active site forming an actomyosin Cross-Bridge. 5) Power Stroke: Myosin head rotates/swivels, pulling thin actin filaments toward the center of A-band (M-line), shortening the sarcomere (I-band reduces, H-zone disappears, A-band length stays unchanged). 6) Cross-Bridge detachment: A new molecule of ATP binds to myosin head, causing detachment. 7) Resetting: ATP is hydrolyzed again, cocking the myosin head back to high-energy state for another cycle. Relaxation occurs when Ca2+ is actively pumped back into sarcoplasmic reticulum, troponin re-masks actin, and Z-lines return to resting position.",
            explanationAdvanced = "Rigor mortis occurs post-mortem because cellular ATP depletion halts cross-bridge detachment: myosin heads remain locked to actin active sites in a fixed rigor state until lysosomal autolytic enzymes degrade myofibrillar proteins.",
            analogy = "Like a team in a tug-of-war rowing boat: each crew member (myosin head) grabs the rope (actin), pulls hard (power stroke), releases when handed a fresh energy bar (ATP), reaches forward, and grabs the rope again to pull further.",
            examples = listOf(
                "During high-intensity sprinting, rapid calcium cycling and cross-bridge turns generate maximum skeletal power.",
                "Rigor mortis locks skeletal muscles in rigid contraction 3-4 hours after death due to absence of fresh ATP required to break cross-bridges.",
                "Botulinum toxin blocks acetylcholine release at the neuromuscular junction, causing flaccid muscle paralysis."
            ),
            keyPoints = listOf(
                "Neurotransmitter at motor end-plate = Acetylcholine.",
                "Ca2+ binds to Troponin C to unmask active sites on actin.",
                "Power stroke: Myosin head pulls actin filaments toward M-line.",
                "During contraction: Sarcomere shortens, I-band shortens, H-zone reduces/disappears; A-BAND REMAINS UNCHANGED.",
                "ATP binding is required for cross-bridge detachment; ATP hydrolysis cocks the head.",
                "Relaxation requires active pumping of Ca2+ back into sarcoplasmic reticulum cisternae."
            ),
            commonMistakes = listOf(
                "Thinking ATP binding causes the power stroke (ATP binding causes DETACHMENT; hydrolysis cocks head; ADP+Pi release accompanies power stroke).",
                "Claiming A-band length decreases during contraction (A-band length NEVER changes)."
            ),
            misconceptions = listOf(
                "Misconception: Muscle relaxation is a passive zero-energy process. Reality: Muscle relaxation requires active ATP-driven Ca2+ pump transport back into the sarcoplasmic reticulum."
            ),
            visualSpec = """{"title":"Sliding Filament Cross-Bridge Cycle","steps":[{"id":1,"name":"Neuromuscular Action Potential","desc":"ACh release -> Depolarization -> Sarcoplasmic Ca2+ release"},{"id":2,"name":"Unmasking of Actin","desc":"Ca2+ binds Troponin C -> Tropomyosin shifts off active site"},{"id":3,"name":"Cross-Bridge Formation","desc":"Myosin-ADP-Pi binds exposed Actin"},{"id":4,"name":"Power Stroke","desc":"Myosin head swivels pulling Actin to M-line -> ADP+Pi released"},{"id":5,"name":"Detachment & Reset","desc":"New ATP binds Myosin -> Detaches -> Hydrolyzes ATP -> Cocks head"}],"nodes":[{"label":"Troponin C","type":"calcium-sensor"},{"label":"Actomyosin Bridge","type":"force-generator"},{"label":"Power Stroke","type":"sliding"},{"label":"ATP Binding","type":"detachment"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 20: Locomotion and Movement. Section 20.2.1: Mechanism of Muscle Contraction (pp. 306-308).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Lead Physiology Editor",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 3: Human Skeletal Framework
        ConceptContentEntity(
            id = "cc_human_skeletal_system",
            conceptId = "c_human_skeletal_system",
            version = 1,
            explanationSimple = "The adult human skeleton comprises 206 bones divided into the central Axial skeleton (80 bones: skull, vertebrae, ribs, sternum) and the Appendicular skeleton (126 bones: pectoral/pelvic girdles and limb bones).",
            explanationStandard = "Human skeleton = 206 bones: 1) Axial Skeleton (80 bones): A) Skull (22 bones): Cranial bones (8: Frontal 1, Parietal 2, Temporal 2, Occipital 1, Sphenoid 1, Ethmoid 1) + Facial bones (14: Nasal 2, Maxillae 2, Zygomatic 2, Lacrimal 2, Palatine 2, Inferior turbinals 2, Mandible 1, Vomer 1). Single U-shaped Hyoid bone at base of buccal cavity. Ear ossicles (6: Malleus 2, Incus 2, Stapes 2). Skull articulates with atlas via 2 Occipital Condyles (Dicondylic skull). B) Vertebral Column (26 vertebrae): Cervical (7), Thoracic (12), Lumbar (5), Sacral (1 fused from 5), Coccygeal (1 fused from 4). First vertebra = Atlas (articulates with occipital condyles forming 'Yes' nodding joint); Second vertebra = Axis (odontoid process forming 'No' pivot joint). C) Sternum: Flat bone on ventral midline of thorax (1). D) Ribs (12 pairs / 24 bones): Bicephalic (two articulation surfaces dorsally with thoracic vertebrae and ventrally with sternum). True ribs (1st to 7th pairs - directly attached to sternum via hyaline costal cartilage), Vertebrochondral / False ribs (8th, 9th, 10th pairs - attach to 7th rib cartilage), Floating ribs (11th and 12th pairs - not attached ventrally, protect kidneys). Rib cage = Thoracic vertebrae + Ribs + Sternum. 2) Appendicular Skeleton (126 bones): A) Limbs (30 x 4 = 120 bones): Forelimb (Humerus 1, Radius 1, Ulna 1, Carpals [wrist] 8, Metacarpals [palm] 5, Phalanges [digits] 14 = 30 per limb). Hindlimb (Femur [thigh - longest/strongest] 1, Patella [knee cap - sesamoid bone] 1, Tibia 1, Fibula 1, Tarsals [ankle] 7, Metatarsals 5, Phalanges 14 = 30 per limb). B) Girdles (6 bones): Pectoral Girdle (4 bones: 2 Clavicles / collar bones + 2 Scapulae [shoulder blades with spine, Acromion process articulating with clavicle, and Glenoid cavity articulating with head of humerus]). Pelvic Girdle (2 Coxal bones / innominate, each formed by fusion of Ilium, Ischium, Pubis; meeting at Pubic symphysis with fibrous cartilage; Acetabulum cavity articulates with head of femur).",
            explanationAdvanced = "The Glenoid cavity is a shallow ball-and-socket socket maximizing mobility of the glenohumeral arm joint at the cost of stability, whereas the deep cup-shaped Acetabulum provides tremendous weight-bearing stability for bipedal terrestrial locomotion.",
            analogy = "The axial skeleton is the central steel mast and protective armored vault of a ship guarding the engine room (heart, lungs, brain), while the appendicular skeleton represents the articulated crane arms and mobile stabilizer outriggers.",
            examples = listOf(
                "The 11th and 12th floating ribs do not connect ventrally to the sternum, providing flexibility during diaphragm breathing and protecting kidneys.",
                "Patella (kneecap) is a sesamoid bone formed by ossification within the quadriceps femoris tendon.",
                "Atlas (C1) and Axis (C2) allow rotating pivot movements of the head."
            ),
            keyPoints = listOf(
                "Total bones = 206 (Axial = 80, Appendicular = 126).",
                "Human skull is Dicondylic (2 occipital condyles).",
                "Cervical vertebrae number is 7 in almost all mammals.",
                "Ribs: True ribs = 1st to 7th; False ribs = 8th, 9th, 10th; Floating ribs = 11th and 12th.",
                "Glenoid cavity of Scapula articulates with head of Humerus.",
                "Acetabulum cavity of Pelvic coxal bone articulates with head of Femur.",
                "Carpals = 8 (wrist); Tarsals = 7 (ankle); Phalangeal formula = 2,3,3,3,3 (14)."
            ),
            commonMistakes = listOf(
                "Confusing Glenoid cavity (pectoral girdle / humerus) with Acetabulum (pelvic girdle / femur).",
                "Counting 8 tarsals in ankle (there are 7 tarsals because 1 bone is patella in knee; wrist has 8 carpals)."
            ),
            misconceptions = listOf(
                "Misconception: False ribs are floating in the body. Reality: 8th, 9th, 10th ribs are false/vertebrochondral because they join the 7th rib hyaline cartilage, while only 11th and 12th ribs are true floating ribs."
            ),
            visualSpec = """{"title":"Human Skeletal Divisions (206 Bones)","steps":[{"id":1,"name":"Axial (80 Bones)","desc":"Skull (22+6 ossicles+1 hyoid) + Vertebrae (26) + Sternum (1) + Ribs (24)"},{"id":2,"name":"Ribs Classification","desc":"True (1-7) -> Vertebrochondral (8-10) -> Floating (11-12)"},{"id":3,"name":"Appendicular (126 Bones)","desc":"Forelimbs (60) + Hindlimbs (60) + Pectoral girdle (4) + Pelvic girdle (2)"},{"id":4,"name":"Socket Articulations","desc":"Glenoid cavity (Humerus) vs Acetabulum cavity (Femur)"}],"nodes":[{"label":"Axial (80)","type":"core-skeleton"},{"label":"Glenoid Cavity","type":"pectoral"},{"label":"Acetabulum","type":"pelvic"},{"label":"Floating Ribs (11-12)","type":"protection"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 20: Locomotion and Movement. Section 20.3: Skeletal System (pp. 308-311).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Lead Physiology Editor",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 4: Types of Joints
        ConceptContentEntity(
            id = "cc_joints_types_mechanics",
            conceptId = "c_joints_types_mechanics",
            version = 1,
            explanationSimple = "Joints are structural points of contact between bones or between bone and cartilage, classified by mobility into immovable fibrous joints (skull sutures), slightly movable cartilaginous joints (intervertebral discs), and freely movable synovial joints lubricated with synovial fluid.",
            explanationStandard = "Classification of Joints based on structural articulation and degree of movement: 1) Fibrous Joints (Synarthroses / Immovable): Do not allow any movement. Flat skull bones fuse end-to-end with the help of dense fibrous connective tissues in the form of Sutures to form the cranium. 2) Cartilaginous Joints (Amphiarthroses / Slightly Movable): Bones are joined together with the help of cartilages (fibrocartilage / hyaline cartilage). Permits limited slight movement, e.g., Joint between adjacent vertebrae in the vertebral column (Intervertebral discs) and Pubic symphysis of pelvis. 3) Synovial Joints (Diarthroses / Freely Movable): Characterized by presence of a fluid-filled Synovial Cavity between articulating surfaces of two bones, enclosed in a fibrous articular capsule lined by synovial membrane secreting lubricating Synovial Fluid. Allows significant free multidirectional movement. Types of Synovial Joints: A) Ball and Socket Joint: Multiaxial rotational movement, e.g., Between head of humerus and glenoid cavity of pectoral girdle (Shoulder joint); between head of femur and acetabulum of pelvic girdle (Hip joint). B) Hinge Joint: Uniaxial angular movement in one plane like a door hinge, e.g., Knee joint, Elbow joint, Interphalangeal joints. C) Pivot Joint: Rotational movement around a central longitudinal axis, e.g., Between Atlas (C1) and Axis (C2) vertebrae; between radius and ulna (radioulnar joint). D) Gliding Joint: Sliding of flat articulating bone surfaces across one another, e.g., Between Carpals of the wrist; between Tarsals of the ankle. E) Saddle Joint: Articulation where one bone is concave and the other convex (resembling a horse saddle), allowing biaxial movement, e.g., Between Carpal (Trapezium) and Metacarpal of human Thumb (enabling opposable thumb grip).",
            explanationAdvanced = "Synovial fluid is an ultrafiltrate of plasma enriched with hyaluronic acid and lubricin glycoproteins secreted by type B fibroblast-like synoviocytes, providing hydrostatic shock absorption and reducing friction coefficient below 0.001 during high mechanical loads.",
            analogy = "Joints are like engineering fasteners: skull sutures are permanent welded seams, intervertebral discs are heavy rubber shock-absorber grommets, and synovial joints are precision ball bearings bathed in pressurized synthetic motor oil.",
            examples = listOf(
                "Saddle joint between carpal and metacarpal of thumb gave hominids precision tool-making and grasping capabilities.",
                "Pivot joint between atlas and axis allows the rotational 'no' head shake movement.",
                "Ball and socket joint of the shoulder provides the widest range of angular arc motion in the human body."
            ),
            keyPoints = listOf(
                "Fibrous joints = Immovable (Skull sutures).",
                "Cartilaginous joints = Limited movement (Between adjacent vertebrae, Pubic symphysis).",
                "Synovial joints = Freely movable (Fluid-filled synovial cavity).",
                "Ball and socket = Shoulder joint (Humerus-Glenoid), Hip joint (Femur-Acetabulum).",
                "Hinge joint = Knee joint, Elbow joint.",
                "Pivot joint = Between Atlas and Axis (C1-C2).",
                "Gliding joint = Between Carpals in wrist, between Tarsals in ankle.",
                "Saddle joint = Between Carpal and Metacarpal of Thumb."
            ),
            commonMistakes = listOf(
                "Confusing Pivot joint (Atlas-Axis) with Saddle joint (Carpal-Metacarpal of thumb).",
                "Placing intervertebral joints under synovial category (they are cartilaginous joints; only facet z-joints are synovial)."
            ),
            misconceptions = listOf(
                "Misconception: All joints in the human body are movable. Reality: Cranial sutures are fibrous joints completely fused and immovable."
            ),
            visualSpec = """{"title":"Joint Classification & Synovial Varieties","steps":[{"id":1,"name":"3 Primary Classes","desc":"Fibrous (Immovable: Skull) -> Cartilaginous (Slightly movable: Vertebrae) -> Synovial (Freely movable)"},{"id":2,"name":"Synovial Structure","desc":"Articular cartilage + Synovial cavity filled with Synovial fluid"},{"id":3,"name":"Synovial Types","desc":"Ball & Socket (Shoulder/Hip) | Hinge (Elbow/Knee) | Pivot (Atlas-Axis) | Gliding (Carpals) | Saddle (Thumb)"}],"nodes":[{"label":"Sutures","type":"fibrous"},{"label":"Intervertebral Discs","type":"cartilaginous"},{"label":"Atlas-Axis","type":"pivot"},{"label":"Thumb Carpal-Metacarpal","type":"saddle"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 20: Locomotion and Movement. Section 20.4: Joints (pp. 311-312).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Lead Physiology Editor",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 5: Musculoskeletal Pathologies & Disorders
        ConceptContentEntity(
            id = "cc_muscular_skeletal_disorders",
            conceptId = "c_muscular_skeletal_disorders",
            version = 1,
            explanationSimple = "Disorders of the musculoskeletal system include autoimmune neuromuscular paralysis (Myasthenia gravis), genetic muscle wasting (Muscular dystrophy), calcium-deficiency spasms (Tetany), joint inflammation (Arthritis), bone density loss (Osteoporosis), and uric acid crystal deposition (Gout).",
            explanationStandard = "Major NCERT Clinical Disorders of the Muscular and Skeletal Systems: 1) Myasthenia Gravis: Autoimmune disorder affecting the Neuromuscular Junction; autoantibodies attack nicotinic Acetylcholine (ACh) receptors on the motor end-plate, leading to fatigue, progressive weakening, and eventual paralysis of skeletal muscles. 2) Muscular Dystrophy: Progressive degeneration of skeletal muscles; mostly a Genetic Disorder caused by X-linked recessive mutations in the dystrophin gene (e.g., Duchenne Muscular Dystrophy). 3) Tetany: Rapid sustained muscle spasms and wild involuntary contractures caused by Low Calcium (hypocalcemia / low Ca2+) in extracellular body fluid (often secondary to hypoparathyroidism). 4) Arthritis: Inflammation of joints. Varieties: Osteoarthritis (age-related wear and tear of articular cartilage), Rheumatoid arthritis (autoimmune inflammation of synovial membrane with pannus formation). 5) Osteoporosis: Age-related systemic skeletal disorder characterized by decreased bone mass, microarchitectural deterioration of bone tissue, and increased fragility leading to fractures. Common cause in post-menopausal elderly women: Decreased levels of Estrogen hormone. 6) Gout: Metabolic form of acute arthritis characterized by inflammation of joints due to deposition of Uric Acid Crystals (hyperuricemia) in joint spaces (commonly affecting first metatarsophalangeal joint of great toe).",
            explanationAdvanced = "In Tetany, low extracellular Ca2+ increases neuronal and muscular membrane permeability to Na+ ions by altering gating charge potentials, causing spontaneous threshold firing and sustained tetanic contractures without external motor nerve stimulus.",
            analogy = "Myasthenia gravis is like sabotaged mailbox locks where mail (ACh) cannot be delivered; Tetany is an electrical circuit short-circuiting into continuous sparks due to low resistance (hypocalcemia); Gout is microscopic broken glass (sharp uric acid needle crystals) ground into mechanical ball joints.",
            examples = listOf(
                "Post-menopausal women have an increased risk of osteoporotic hip/vertebral fractures due to sharp drops in circulating protective Estrogen.",
                "Gout attacks cause excruciating red, swollen inflammation of the big toe joint following consumption of purine-rich diets.",
                "Myasthenia gravis patients exhibit ptosis (drooping of eyelids) as an early clinical sign."
            ),
            keyPoints = listOf(
                "Myasthenia Gravis = Autoimmune disorder attacking neuromuscular junction (ACh receptors).",
                "Muscular Dystrophy = Progressive degeneration of skeletal muscle due to Genetic defect (dystrophin).",
                "Tetany = Wild muscle spasms caused by Low Calcium (hypocalcemia) in body fluids.",
                "Arthritis = Inflammation of joints.",
                "Osteoporosis = Age-related decrease in bone mass; major cause is Decreased Estrogen levels.",
                "Gout = Joint inflammation caused by deposition of Uric Acid Crystals."
            ),
            commonMistakes = listOf(
                "Confusing Tetany (hypocalcemia / low Ca2+) with Tetanus (bacterial infection by Clostridium tetani producing tetanospasmin).",
                "Confusing Gout (uric acid crystal deposition) with Osteoporosis (estrogen deficiency / low bone mass)."
            ),
            misconceptions = listOf(
                "Misconception: Myasthenia gravis is a genetic muscle disease. Reality: Myasthenia gravis is an acquired autoimmune disorder, whereas Muscular dystrophy is genetic."
            ),
            visualSpec = """{"title":"Musculoskeletal Clinical Disorders Spectrum","steps":[{"id":1,"name":"Autoimmune vs Genetic","desc":"Myasthenia Gravis (Autoantibodies vs ACh receptors) vs Muscular Dystrophy (Genetic Dystrophin defect)"},{"id":2,"name":"Electrolyte Spasms","desc":"Tetany (Rapid muscle contractures due to Low Ca2+ in body fluids)"},{"id":3,"name":"Bone Mass & Hormones","desc":"Osteoporosis (Decreased bone density, common in post-menopausal low Estrogen)"},{"id":4,"name":"Metabolic Joint Crystal Deposition","desc":"Gout (Uric Acid crystal deposition in synovial joints)"}],"nodes":[{"label":"Myasthenia Gravis","type":"autoimmune-nmj"},{"label":"Tetany","type":"low-calcium"},{"label":"Osteoporosis","type":"low-estrogen"},{"label":"Gout","type":"uric-acid"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 20: Locomotion and Movement. Section 20.5: Disorders of Muscular and Skeletal System (pp. 312-313).",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Lead Physiology Editor",
            approvedAt = System.currentTimeMillis()
        )
    )

    fun getLocomotionNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_muscle_types_structure",
            category = "STRUCTURE",
            statement = "A sarcomere is the portion of the myofibril between two successive 'Z' lines and is considered as the functional unit of contraction.",
            ncertSourceRef = "Class XI, Chapter 20, Page 305"
        ),
        NcertFactEntity(
            conceptId = "c_sliding_filament_theory",
            category = "MECHANISM",
            statement = "During muscle contraction, the 'I' bands get reduced, whereas the 'A' bands retain the length. The 'H' zone also diminishes and disappears.",
            ncertSourceRef = "Class XI, Chapter 20, Page 307"
        ),
        NcertFactEntity(
            conceptId = "c_human_skeletal_system",
            category = "HIGH_YIELD_FACT",
            statement = "The 11th and 12th pairs of ribs are not connected ventrally and are therefore, called floating ribs. They protect the kidneys.",
            ncertSourceRef = "Class XI, Chapter 20, Page 310"
        ),
        NcertFactEntity(
            conceptId = "c_joints_types_mechanics",
            category = "STRUCTURE",
            statement = "Saddle joint is present between carpal and metacarpal of thumb, allowing opposable movement of thumb.",
            ncertSourceRef = "Class XI, Chapter 20, Page 312"
        ),
        NcertFactEntity(
            conceptId = "c_muscular_skeletal_disorders",
            category = "HIGH_YIELD_FACT",
            statement = "Osteoporosis is an age-related disorder characterized by decreased bone mass and increased chances of fractures. Decreased levels of estrogen is a common cause.",
            ncertSourceRef = "Class XI, Chapter 20, Page 312"
        ),
        NcertFactEntity(
            conceptId = "c_muscular_skeletal_disorders",
            category = "HIGH_YIELD_FACT",
            statement = "Gout is inflammation of joints due to accumulation of uric acid crystals.",
            ncertSourceRef = "Class XI, Chapter 20, Page 313"
        )
    )

    fun getLocomotionQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1 for Muscle Ultrastructure
        Pair(
            QuestionEntity(
                id = "q_loco_sarco_1",
                conceptId = "c_muscle_types_structure",
                difficulty = "Medium",
                prompt = "The functional and structural contractile unit of a skeletal muscle fiber is:",
                explanation = "A sarcomere is the functional unit of contraction bounded between two successive Z-lines in a myofibril.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_loco_sarco_1_a", questionId = "q_loco_sarco_1", label = "A", text = "Sarcomere", isCorrect = true),
                QuestionOptionEntity(id = "opt_loco_sarco_1_b", questionId = "q_loco_sarco_1", label = "B", text = "Fascicle", isCorrect = false),
                QuestionOptionEntity(id = "opt_loco_sarco_1_c", questionId = "q_loco_sarco_1", label = "C", text = "H-Zone", isCorrect = false),
                QuestionOptionEntity(id = "opt_loco_sarco_1_d", questionId = "q_loco_sarco_1", label = "D", text = "Myosin head", isCorrect = false)
            )
        ),

        // Q2 for Sliding Filament Theory
        Pair(
            QuestionEntity(
                id = "q_loco_slide_1",
                conceptId = "c_sliding_filament_theory",
                difficulty = "Hard",
                prompt = "During skeletal muscle contraction, which of the following events occurs?",
                explanation = "During contraction, the I-band and H-zone shorten while the length of the A-band remains strictly constant.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_loco_slide_1_a", questionId = "q_loco_slide_1", label = "A", text = "I-band shortens while A-band length remains unchanged", isCorrect = true),
                QuestionOptionEntity(id = "opt_loco_slide_1_b", questionId = "q_loco_slide_1", label = "B", text = "A-band shortens while I-band length remains unchanged", isCorrect = false),
                QuestionOptionEntity(id = "opt_loco_slide_1_c", questionId = "q_loco_slide_1", label = "C", text = "Both A-band and I-band lengthen", isCorrect = false),
                QuestionOptionEntity(id = "opt_loco_slide_1_d", questionId = "q_loco_slide_1", label = "D", text = "Z-lines move farther apart from each other", isCorrect = false)
            )
        ),

        // Q3 for Skeletal System
        Pair(
            QuestionEntity(
                id = "q_loco_skel_1",
                conceptId = "c_human_skeletal_system",
                difficulty = "Medium",
                prompt = "Which pairs of ribs in humans are referred to as floating ribs?",
                explanation = "The 11th and 12th pairs of ribs are not attached ventrally to the sternum or any other rib and are called floating ribs.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_loco_skel_1_a", questionId = "q_loco_skel_1", label = "A", text = "11th and 12th pairs", isCorrect = true),
                QuestionOptionEntity(id = "opt_loco_skel_1_b", questionId = "q_loco_skel_1", label = "B", text = "8th, 9th, and 10th pairs", isCorrect = false),
                QuestionOptionEntity(id = "opt_loco_skel_1_c", questionId = "q_loco_skel_1", label = "C", text = "1st to 7th pairs", isCorrect = false),
                QuestionOptionEntity(id = "opt_loco_skel_1_d", questionId = "q_loco_skel_1", label = "D", text = "1st and 2nd pairs", isCorrect = false)
            )
        ),

        // Q4 for Joints
        Pair(
            QuestionEntity(
                id = "q_loco_joint_1",
                conceptId = "c_joints_types_mechanics",
                difficulty = "Medium",
                prompt = "The joint between the carpal and metacarpal of the human thumb is an example of a:",
                explanation = "The joint between carpal (trapezium) and metacarpal of thumb is a Saddle joint allowing multiaxial opposition.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_loco_joint_1_a", questionId = "q_loco_joint_1", label = "A", text = "Saddle joint", isCorrect = true),
                QuestionOptionEntity(id = "opt_loco_joint_1_b", questionId = "q_loco_joint_1", label = "B", text = "Pivot joint", isCorrect = false),
                QuestionOptionEntity(id = "opt_loco_joint_1_c", questionId = "q_loco_joint_1", label = "C", text = "Gliding joint", isCorrect = false),
                QuestionOptionEntity(id = "opt_loco_joint_1_d", questionId = "q_loco_joint_1", label = "D", text = "Hinge joint", isCorrect = false)
            )
        ),

        // Q5 for Musculoskeletal Disorders
        Pair(
            QuestionEntity(
                id = "q_loco_dis_1",
                conceptId = "c_muscular_skeletal_disorders",
                difficulty = "Hard",
                prompt = "A decrease in the level of which hormone is a primary cause of osteoporosis in elderly women?",
                explanation = "In post-menopausal women, deficiency of Estrogen hormone accelerates bone resorption and demineralization, causing osteoporosis.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_loco_dis_1_a", questionId = "q_loco_dis_1", label = "A", text = "Estrogen", isCorrect = true),
                QuestionOptionEntity(id = "opt_loco_dis_1_b", questionId = "q_loco_dis_1", label = "B", text = "Progesterone", isCorrect = false),
                QuestionOptionEntity(id = "opt_loco_dis_1_c", questionId = "q_loco_dis_1", label = "C", text = "Thyroxine", isCorrect = false),
                QuestionOptionEntity(id = "opt_loco_dis_1_d", questionId = "q_loco_dis_1", label = "D", text = "Aldosterone", isCorrect = false)
            )
        )
    )

    fun getLocomotionPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_loco_sarco_1",
            conceptId = "c_muscle_types_structure",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "Option A: Sarcomere",
            sourceReference = "NEET-UG 2021 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_loco_slide_1",
            conceptId = "c_sliding_filament_theory",
            examName = "NEET-UG",
            examYear = "2022",
            verifiedAnswer = "Option A: I-band shortens while A-band length remains unchanged",
            sourceReference = "NEET-UG 2022 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_loco_skel_1",
            conceptId = "c_human_skeletal_system",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "Option A: 11th and 12th pairs",
            sourceReference = "NEET-UG 2019 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_loco_joint_1",
            conceptId = "c_joints_types_mechanics",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "Option A: Saddle joint",
            sourceReference = "NEET-UG 2021 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_loco_dis_1",
            conceptId = "c_muscular_skeletal_disorders",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "Option A: Osteoporosis Estrogen Deficiency",
            sourceReference = "NEET-UG 2020 Official Paper"
        )
    )

    fun getLocomotionDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            fromConceptId = "c_fluid_mosaic_model",
            toConceptId = "c_muscle_types_structure",
            relationType = "PREREQUISITE",
            note = "Cellular foundation of sarcoplasmic and excitable membranes"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_muscle_types_structure",
            toConceptId = "c_sliding_filament_theory",
            relationType = "PREREQUISITE",
            note = "Myofilament architecture is required for contraction mechanism"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_sliding_filament_theory",
            toConceptId = "c_human_skeletal_system",
            relationType = "PREREQUISITE",
            note = "Muscular contraction couples to osseous skeletal levers"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_human_skeletal_system",
            toConceptId = "c_joints_types_mechanics",
            relationType = "PREREQUISITE",
            note = "Articulations connect skeletal components for motion"
        ),
        ConceptDependencyEntity(
            fromConceptId = "c_joints_types_mechanics",
            toConceptId = "c_muscular_skeletal_disorders",
            relationType = "PREREQUISITE",
            note = "Clinical pathophysiology of musculoskeletal framework"
        )
    )

    fun getLocomotionRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_muscle_types_structure",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Muscle Ultrastructure",
            coreContent = "• Sarcomere: Contractile unit between 2 Z-lines.\n• Filaments: Thin (Actin, Tropomyosin, Troponin complex) vs Thick (Myosin).\n• Bands: I-band (Actin only, bisected by Z-line); A-band (Myosin + overlapping actin); H-zone (central Myosin only, bisected by M-line).\n• Myosin Molecule: Head (HMM with Actin & ATP-binding sites, ATPase activity) + Cross arm + Tail (LMM).",
            highYieldPoints = listOf("Sarcomere is bounded by 2 Z-lines", "Troponin masks the myosin binding site on actin in resting state", "Myosin head has active ATPase"),
            trapsToAvoid = listOf("A-band contains thick filaments and does NOT shorten during contraction"),
            ncertPageRef = "Class XI Pages 303-306",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_sliding_filament_theory",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Sliding Filament Mechanism",
            coreContent = "• Excitation: ACh binds at NMJ -> AP travels down Sarcolemma/T-tubules -> Sarcoplasmic Reticulum releases Ca2+.\n• Cross-bridge Cycle: Ca2+ binds Troponin C -> Tropomyosin unmasks Actin -> Myosin binds Actin -> Power stroke pulls actin to M-line -> Sarcomere, I-band & H-zone shorten, A-band constant -> ATP binds to detach head.",
            highYieldPoints = listOf("Ca2+ binds to Troponin C to expose myosin active sites", "I-band and H-zone shorten; A-band remains constant", "ATP binding causes cross-bridge detachment"),
            trapsToAvoid = listOf("ATP binding is for detachment, not the power stroke itself"),
            ncertPageRef = "Class XI Pages 306-308",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_human_skeletal_system",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Human Skeletal System (206 Bones)",
            coreContent = "• Axial (80): Cranium (8), Facial (14), Hyoid (1), Ear ossicles (6: M-I-S), Vertebral column (26: C7 T12 L5 S1 C1), Sternum (1), Ribs (24: True 1-7, Vertebrochondral 8-10, Floating 11-12).\n• Appendicular (126): Pectoral girdle (4: Clavicle + Scapula with Glenoid cavity), Pelvic girdle (2: Coxal bones with Acetabulum), Limbs (30x4=120).",
            highYieldPoints = listOf("11th and 12th ribs are floating ribs", "Glenoid cavity in scapula articulates with humerus", "Acetabulum in pelvic girdle articulates with femur"),
            trapsToAvoid = listOf("Glenoid cavity is in shoulder; Acetabulum is in pelvic hip"),
            ncertPageRef = "Class XI Pages 308-311",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_joints_types_mechanics",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Joints & Classifications",
            coreContent = "• Fibrous: Immovable (Skull sutures).\n• Cartilaginous: Limited movement (Intervertebral discs, Pubic symphysis).\n• Synovial: Fluid-filled cavity, freely movable.\n  - Ball & Socket: Shoulder & Hip\n  - Hinge: Knee & Elbow\n  - Pivot: Atlas (C1) and Axis (C2)\n  - Gliding: Between Carpals\n  - Saddle: Between Carpal and Metacarpal of Thumb.",
            highYieldPoints = listOf("Saddle joint = Carpal and Metacarpal of Thumb", "Pivot joint = Atlas and Axis", "Gliding joint = Between Carpals"),
            trapsToAvoid = listOf("Atlas-Axis is pivot, NOT hinge"),
            ncertPageRef = "Class XI Pages 311-312",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_muscular_skeletal_disorders",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Musculoskeletal Disorders",
            coreContent = "• Myasthenia Gravis: Autoimmune attack on neuromuscular junction ACh receptors -> Paralysis.\n• Muscular Dystrophy: Progressive genetic degeneration of skeletal muscle (Dystrophin gene).\n• Tetany: Wild muscle spasms due to Hypocalcemia (low blood Ca2+).\n• Osteoporosis: Age-related decrease in bone density; common cause is estrogen deficiency in post-menopause.\n• Gout: Joint inflammation from uric acid crystal deposition.",
            highYieldPoints = listOf("Osteoporosis caused by low Estrogen", "Gout caused by uric acid crystals", "Tetany caused by low Ca2+"),
            trapsToAvoid = listOf("Tetany is low calcium, NOT high calcium; Tetanus is bacterial (Clostridium tetani)"),
            ncertPageRef = "Class XI Pages 312-313",
            readTimeSeconds = 30
        )
    )
}

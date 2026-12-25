package com.example.data.seed

import com.example.data.model.ChapterEntity
import com.example.data.model.ConceptContentEntity
import com.example.data.model.ConceptEntity
import com.example.data.model.CourseEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import com.example.data.model.SubjectEntity
import java.util.UUID

object PilotData {
    val COURSE_NEET = CourseEntity(
        id = "course_neet",
        name = "Medical Entrance (NEET Prep)",
        description = "Core biological science and human physiology curriculum for medical entrance examinations."
    )

    val COURSE_GENERAL = CourseEntity(
        id = "course_general",
        name = "General High School Science",
        description = "Fundamental principles across biological, physical and chemical sciences."
    )

    val SUBJECT_BIOLOGY = SubjectEntity(
        id = "subj_bio",
        courseId = "course_neet",
        name = "Biology"
    )

    val CHAPTER_PLANT_PHYS = ChapterEntity(
        id = "chap_plant_phys",
        subjectId = "subj_bio",
        name = "Plant Physiology",
        levelLabel = "Class XI"
    )

    val CHAPTER_HUMAN_PHYS = ChapterEntity(
        id = "chap_human_phys",
        subjectId = "subj_bio",
        name = "Human Physiology",
        levelLabel = "Class XI"
    )

    val CHAPTER_GENETICS = ChapterEntity(
        id = "chap_genetics",
        subjectId = "subj_bio",
        name = "Genetics & Variation",
        levelLabel = "Class XII"
    )

    val CHAPTER_MOLECULAR = ChapterEntity(
        id = "chap_molecular",
        subjectId = "subj_bio",
        name = "Molecular Basis of Inheritance",
        levelLabel = "Class XII"
    )

    val CHAPTER_ECOLOGY = ChapterEntity(
        id = "chap_ecology",
        subjectId = "subj_bio",
        name = "Ecology & Environment",
        levelLabel = "Class XII"
    )

    fun getPilotConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_photosynthesis_light",
            chapterId = "chap_plant_phys",
            name = "Light Reactions of Photosynthesis",
            slug = "light-reactions-photosynthesis",
            difficulty = "Hard",
            orderIndex = 1
        ),
        ConceptEntity(
            id = "c_cellular_respiration",
            chapterId = "chap_plant_phys",
            name = "Cellular Respiration & Krebs Cycle",
            slug = "cellular-respiration-krebs",
            difficulty = "Hard",
            orderIndex = 2
        ),
        ConceptEntity(
            id = "c_enzyme_kinetics",
            chapterId = "chap_plant_phys",
            name = "Enzyme Kinetics & Activation Energy",
            slug = "enzyme-kinetics-activation",
            difficulty = "Medium",
            orderIndex = 3
        ),
        ConceptEntity(
            id = "c_cardiac_cycle",
            chapterId = "chap_human_phys",
            name = "Human Cardiac Cycle & Double Circulation",
            slug = "cardiac-cycle-double-circulation",
            difficulty = "Medium",
            orderIndex = 4
        ),
        ConceptEntity(
            id = "c_action_potential",
            chapterId = "chap_human_phys",
            name = "Action Potential & Synaptic Conduction",
            slug = "action-potential-synapse",
            difficulty = "Hard",
            orderIndex = 5
        ),
        ConceptEntity(
            id = "c_mendelian_genetics",
            chapterId = "chap_genetics",
            name = "Mendelian Genetics & Law of Segregation",
            slug = "mendelian-genetics-segregation",
            difficulty = "Medium",
            prerequisites = listOf("c_cell_division"),
            orderIndex = 6
        ),
        ConceptEntity(
            id = "c_cell_division",
            chapterId = "chap_genetics",
            name = "Mitosis vs Meiosis & Crossing Over",
            slug = "mitosis-meiosis-crossing-over",
            difficulty = "Medium",
            orderIndex = 7
        ),
        ConceptEntity(
            id = "c_dna_replication",
            chapterId = "chap_molecular",
            name = "DNA Replication & Semi-Conservative Model",
            slug = "dna-replication-semi-conservative",
            difficulty = "Hard",
            orderIndex = 8
        ),
        ConceptEntity(
            id = "c_protein_synthesis",
            chapterId = "chap_molecular",
            name = "Protein Synthesis: Transcription & Translation",
            slug = "transcription-translation-protein",
            difficulty = "Hard",
            orderIndex = 9
        ),
        ConceptEntity(
            id = "c_ecological_pyramids",
            chapterId = "chap_ecology",
            name = "Ecological Pyramids & Trophic 10% Rule",
            slug = "ecological-pyramids-trophic-energy",
            difficulty = "Easy",
            orderIndex = 10
        )
    ) + BiotechPilotData.getBiotechConcepts() + Batch1ExpansionData.getBatch1Concepts() + Batch2ExpansionData.getBatch2Concepts() + BenchmarkChapterData.getBenchmarkConcepts() + HumanHealthChapterData.getHumanHealthConcepts() + ExcretionChapterData.getExcretionConcepts() + MicrobesChapterData.getMicrobesConcepts() + AnatomyChapterData.getAnatomyConcepts() + BiomoleculesChapterData.getBiomoleculesConcepts() + BreathingChapterData.getBreathingConcepts() + PlantKingdomChapterData.getPlantKingdomConcepts() + ReproductiveHealthChapterData.getReproductiveHealthConcepts() + CellCycleChapterData.getCellCycleConcepts() + AnimalKingdomChapterData.getAnimalKingdomConcepts() + MorphologyChapterData.getMorphologyConcepts() + LocomotionChapterData.getLocomotionConcepts() + ChemicalCoordinationChapterData.getChemicalCoordinationConcepts() + LivingWorldChapterData.getLivingWorldConcepts() + BiologicalClassificationChapterData.getBiologicalClassificationConcepts() + StructuralOrganisationChapterData.getStructuralOrganisationConcepts() + PlantGrowthChapterData.getPlantGrowthConcepts()


    fun getInitialContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cc_photosynthesis_light",
            conceptId = "c_photosynthesis_light",
            version = 1,
            explanationSimple = "Light reactions take in solar energy and water in the thylakoid membranes of chloroplasts to create chemical batteries (ATP and NADPH), releasing oxygen gas as a byproduct.",
            explanationStandard = "The light-dependent reactions take place across the thylakoid membrane. Photosystem II (P680) absorbs photons, driving photolysis of water (2H2O -> 4H+ + 4e- + O2). Electrons travel down an electron transport chain to Photosystem I (P700), establishing a proton gradient across the thylakoid lumen that powers ATP Synthase (photophosphorylation) while Ferredoxin-NADP+ reductase yields NADPH.",
            explanationAdvanced = "Non-cyclic photophosphorylation (Z-scheme) couples photosystems II and I in series. The redox potential difference drives plastoquinone (PQ), cytochrome b6f complex, and plastocyanin (PC). Protons accumulate in the lumen generating a steep electrochemical proton motive force (PMF) with delta-pH ~3 units. Cyclic flow around PSI solely generates ATP without NADPH synthesis when ATP:NADPH ratio needs adjustment.",
            analogy = "Think of solar panels (photosystems) capturing sunlight to pump water up into a high dam (proton gradient in lumen). As water rushes down through a hydroelectric turbine (ATP Synthase), it charges rechargeable batteries (ATP and NADPH) for later use in the factory (Calvin Cycle).",
            examples = listOf(
                "Green leaves in bright sunshine producing visible micro-bubbles of oxygen underwater in an Elodea pondweed experiment.",
                "Herbicides like DCMU block electron transfer at Plastoquinone, preventing NADPH production and starving the plant."
            ),
            keyPoints = listOf(
                "Occurs in thylakoid membranes of chloroplasts.",
                "Photolysis of water occurs strictly at the luminal side of Photosystem II.",
                "Primary products: ATP, NADPH, and O2 (byproduct).",
                "Non-cyclic electron flow produces both ATP and NADPH; cyclic flow produces only ATP."
            ),
            commonMistakes = listOf(
                "Thinking light reactions synthesize glucose directly (glucose is synthesized in the stroma during dark reactions / Calvin cycle).",
                "Confusing cyclic and non-cyclic photophosphorylation products."
            ),
            misconceptions = listOf(
                "Misconception: 'Dark reactions' only occur at night. Reality: Dark reactions require ATP/NADPH from light reactions and occur in daylight.",
                "Misconception: Oxygen comes from CO2. Reality: Rubbing isotopic experiments (Ruben & Kamen 18O) proved oxygen gas originates exclusively from H2O photolysis."
            ),
            visualSpec = """{"title":"Z-Scheme Photophosphorylation","steps":[{"id":1,"name":"Photon Absorption","desc":"PS II (P680) absorbs 680nm light"},{"id":2,"name":"Photolysis of Water","desc":"2H2O -> 4H+ + 4e- + O2"},{"id":3,"name":"Electron Transport Chain","desc":"PQ -> Cytochrome b6f -> PC"},{"id":4,"name":"Photosystem I (P700)","desc":"Re-excitation and reduction of NADP+ to NADPH"},{"id":5,"name":"Chemiosmosis","desc":"Protons rush via ATP Synthase to generate ATP"}],"nodes":[{"label":"PS II (P680)","type":"complex"},{"label":"Cytochrome b6f","type":"carrier"},{"label":"PS I (P700)","type":"complex"},{"label":"ATP Synthase","type":"enzyme"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 13: Photosynthesis in Higher Plants. Sections 13.4 & 13.5 Light Reaction, The Electron Transport System.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 86400000L,
            approvedBy = "Lead Medical Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 3600000L
        ),
        ConceptContentEntity(
            id = "cc_cellular_respiration",
            conceptId = "c_cellular_respiration",
            version = 1,
            explanationSimple = "Cellular respiration is how cells break down glucose into cellular energy (ATP) using oxygen, taking place across the cytoplasm and mitochondria.",
            explanationStandard = """1. Glycolysis (Cytosol - EMP Pathway):
• Anaerobic breakdown of 1 Glucose (6C) into 2 Pyruvate (3C).
• Net Yield: 2 ATP (substrate-level phosphorylation) + 2 NADH.

2. Link Reaction (Mitochondrial Matrix):
• Oxidative decarboxylation catalyzed by Pyruvate Dehydrogenase:
  2 Pyruvate (3C) + 2 CoA + 2 NAD+ -> 2 Acetyl-CoA (2C) + 2 CO2 + 2 NADH.

3. Krebs Cycle / TCA Cycle (Mitochondrial Matrix):
• Acetyl-CoA (2C) condenses with Oxaloacetate (4C) to form Citrate (6C).
• 2 turns per glucose molecule yield: 6 NADH + 2 FADH2 + 2 GTP/ATP + 4 CO2.

4. Electron Transport System (ETS) & Oxidative Phosphorylation (Inner Cristae):
• Electrons from NADH & FADH2 pass through Complexes I–IV.
• Oxygen (O2) acts as the terminal electron acceptor, reduced to H2O.
• Proton gradient in intermembrane space drives F0-F1 ATP Synthase, yielding ~30–32 ATP per glucose.""",
            explanationAdvanced = "The Krebs cycle matrix reactions condense Oxaloacetate (4C) + Acetyl-CoA (2C) -> Citrate (6C). Subsequent oxidative decarboxylations by isocitrate dehydrogenase and alpha-ketoglutarate dehydrogenase generate reducing equivalents. Complex I (NADH dehydrogenase), Complex II (succinate dehydrogenase), Complex III (cytochrome bc1), and Complex IV (cytochrome c oxidase) pump protons into the intermembrane space.",
            analogy = "Like a bank exchange converting foreign checks (glucose, NADH, FADH2) into crisp local currency bills (ATP), with the Krebs cycle serving as the sorting desk and the Electron Transport Chain acting as the high-speed automated ATM.",
            examples = listOf(
                "Muscle fatigue during sprinting when oxygen is scarce, shifting metabolism into lactic acid fermentation.",
                "Cyanide poisoning halting Complex IV (cytochrome oxidase), abruptly shutting down ATP synthesis."
            ),
            keyPoints = listOf(
                "Glycolysis: Cytoplasm (2 net ATP, 2 NADH).",
                "Link Reaction & Krebs Cycle: Mitochondrial Matrix.",
                "Electron Transport Chain: Inner Mitochondrial Membrane (Cristae).",
                "Oxygen is the terminal electron acceptor, forming H2O."
            ),
            commonMistakes = listOf(
                "Placing the Krebs cycle in the intermembrane space instead of the mitochondrial matrix.",
                "Forgetting that 1 molecule of glucose yields 2 turns of the Krebs cycle."
            ),
            misconceptions = listOf(
                "Misconception: Plants only do photosynthesis and not respiration. Reality: Plants respire continuously day and night in their mitochondria."
            ),
            visualSpec = """{"title":"Aerobic Cellular Respiration Stages","steps":[{"id":1,"name":"Glycolysis (Cytosol)","desc":"Glucose (6C) -> 2 Pyruvate (3C) + 2 net ATP + 2 NADH"},{"id":2,"name":"Link Reaction (Matrix)","desc":"Pyruvate -> Acetyl-CoA (2C) + CO2 + NADH"},{"id":3,"name":"Krebs Cycle (Matrix)","desc":"Acetyl-CoA + OAA -> Citrate -> 3 NADH + 1 FADH2 + 1 GTP"},{"id":4,"name":"ETC & Chemiosmosis","desc":"Electrons pump H+ to intermembrane space; ATP Synthase makes ~32 ATP"}],"nodes":[{"label":"Glucose","type":"input"},{"label":"Mitochondrial Matrix","type":"compartment"},{"label":"Inner Membrane ETC","type":"carrier"},{"label":"ATP Energy","type":"output"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 14: Respiration in Plants. Glycolysis, Fermentation, Aerobic Respiration.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 43200000L,
            approvedBy = "Lead Curriculum Editor",
            approvedAt = System.currentTimeMillis() - 1200000L
        ),
        ConceptContentEntity(
            id = "cc_dna_replication",
            conceptId = "c_dna_replication",
            version = 1,
            explanationSimple = "DNA replication is the process where a cell creates an exact duplicate copy of its genetic code before cell division, keeping one old strand and making one new strand in each helix.",
            explanationStandard = "Meselson and Stahl's heavy isotope (15N) experiments proved that DNA replication is semi-conservative. Replication starts at origins of replication (Ori). Helicase unwinds the double helix, Topoisomerase relieves supercoiling, and Single-Strand Binding Proteins stabilize templates. Primase synthesizes short RNA primers. DNA Polymerase III extends strands in the 5' -> 3' direction, producing a continuous Leading Strand and a discontinuous Lagging Strand made of Okazaki fragments, joined by DNA Ligase.",
            explanationAdvanced = "DNA Polymerase III requires a free 3'-OH group to catalyze phosphodiester bond formation. Proofreading occurs via 3' -> 5' exonuclease activity. DNA Polymerase I removes RNA primers via 5' -> 3' exonuclease activity and replaces them with deoxynucleotides before Ligase forms final phosphodiester bonds with ATP/NAD+ consumption.",
            analogy = "Like unzipping a zipper where each open side serves as a template to weave a matching new half, resulting in two complete zippers, each having one original tooth rail and one brand new rail.",
            examples = listOf(
                "Meselson-Stahl cesium chloride gradient centrifugation showing intermediate hybrid density bands after Generation 1.",
                "Chemotherapy drugs inhibiting Topoisomerases/DNA Ligases to stop rapid cancer cell DNA replication."
            ),
            keyPoints = listOf(
                "Direction of synthesis is strictly 5' to 3'.",
                "Leading strand is continuous; lagging strand is discontinuous (Okazaki fragments).",
                "Helicase unwinds; Topoisomerase prevents torsion; Ligase seals nicks.",
                "DNA Polymerase cannot initiate de novo synthesis without an RNA primer."
            ),
            commonMistakes = listOf(
                "Assuming DNA polymerase can synthesize in the 3' to 5' direction.",
                "Confusing the function of DNA Ligase (sealing backbone) with DNA Polymerase (adding nucleotides)."
            ),
            misconceptions = listOf(
                "Misconception: Both strands replicate in continuous fashion. Reality: Anti-parallel orientation forces lagging strand synthesis into Okazaki segments."
            ),
            visualSpec = """{"title":"Replication Fork Mechanics","steps":[{"id":1,"name":"Unwinding Fork","desc":"DNA Helicase splits double helix"},{"id":2,"name":"RNA Priming","desc":"Primase puts down RNA primer with 3'-OH"},{"id":3,"name":"Leading Strand (5'->3')","desc":"DNA Pol III synthesizes continuously towards fork"},{"id":4,"name":"Lagging Strand Synthesis","desc":"Okazaki fragments formed away from fork"},{"id":5,"name":"Primer Replacement & Ligation","desc":"DNA Pol I replaces RNA; DNA Ligase seals phosphodiester nicks"}],"nodes":[{"label":"Helicase","type":"enzyme"},{"label":"Leading Strand","type":"continuous"},{"label":"Okazaki Fragment","type":"discontinuous"},{"label":"DNA Ligase","type":"enzyme"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 6: Molecular Basis of Inheritance. Section 6.4 Replication.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Genetics Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),
        ConceptContentEntity(
            id = "cc_cardiac_cycle",
            conceptId = "c_cardiac_cycle",
            version = 1,
            explanationSimple = "The cardiac cycle is the sequence of alternating muscle contraction (systole) and relaxation (diastole) occurring during a single human heartbeat, pumping blood through two circuits.",
            explanationStandard = "The human heart operates via double circulation: Pulmonary circulation (Right Ventricle -> Lungs -> Left Atrium) and Systemic circulation (Left Ventricle -> Body -> Right Atrium). The cardiac cycle lasts ~0.8 seconds (72 bpm). Joint Diastole (0.4s) fills 70% of ventricles; Atrial Systole (0.1s) tops up remaining 30%; Ventricular Systole (0.3s) pumps blood through semilunar valves into pulmonary trunk and aorta. Heart sounds: S1 ('lub') = AV valve closure; S2 ('dup') = Semilunar valve closure.",
            explanationAdvanced = "Electrical pacing originates at the Sinoatrial (SA) node in the right atrium (action potential rate 70-80/min), travels to the Atrioventricular (AV) node, Bundle of His, and Purkinje fibers. Stroke volume is ~70 mL, yielding a resting cardiac output of ~5.04 Liters/min (Stroke Volume x Heart Rate).",
            analogy = "A dual-chamber smart bicycle pump where the right pump sends air to be purified (oxygenated) and the left high-pressure pump drives the pressure into the bicycle tires (entire body).",
            examples = listOf(
                "A doctor listening through a stethoscope to 'Lub-Dup' sounds to detect leaky valve murmurs.",
                "Athletes having higher stroke volume (~100 mL) and lower resting heart rate (bradycardia)."
            ),
            keyPoints = listOf(
                "Duration of one cardiac cycle: 0.8 seconds.",
                "First heart sound (Lub): Closure of Bicuspid (Mitral) and Tricuspid valves.",
                "Second heart sound (Dup): Closure of Aortic and Pulmonary semilunar valves.",
                "Stroke volume = 70 mL; Cardiac output = 5 L/min."
            ),
            commonMistakes = listOf(
                "Thinking heart sounds are caused by blood rushing, rather than abrupt valve closure.",
                "Confusing systemic circuit high pressure with pulmonary circuit low pressure."
            ),
            misconceptions = listOf(
                "Misconception: Deoxygenated blood is blue. Reality: Deoxygenated human blood is dark crimson red."
            ),
            visualSpec = """{"title":"0.8s Cardiac Cycle Timeline","steps":[{"id":1,"name":"Joint Diastole (0.4s)","desc":"All chambers relaxed, AV valves open, passive 70% ventricular filling"},{"id":2,"name":"Atrial Systole (0.1s)","desc":"SA node fires, atria contract, completes 30% filling"},{"id":3,"name":"Ventricular Systole (0.3s)","desc":"Isovolumetric contraction, AV valves slam shut (LUB), semilunar valves open"},{"id":4,"name":"Ventricular Diastole","desc":"Ventricles relax, semilunar valves slam shut (DUP)"}],"nodes":[{"label":"SA Node Pacer","type":"electrical"},{"label":"Atria (0.1s)","type":"chamber"},{"label":"Ventricles (0.3s)","type":"chamber"},{"label":"LUB / DUP Valves","type":"acoustic"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 18: Body Fluids and Circulation. Cardiac Cycle & Double Circulation.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 3600000L,
            approvedBy = "Lead Physiology Specialist",
            approvedAt = System.currentTimeMillis() - 300000L
        ),
        ConceptContentEntity(
            id = "cc_ecological_pyramids",
            conceptId = "c_ecological_pyramids",
            version = 1,
            explanationSimple = "Ecological pyramids show how energy, biomass, and population numbers decrease as you move up from plants to herbivores and top carnivores in a food chain.",
            explanationStandard = "Ecological pyramids graphically represent trophic structures: Pyramid of Numbers, Pyramid of Biomass, and Pyramid of Energy. Lindeman's 10% Law dictates that only approximately 10% of the energy stored at one trophic level is transferred to the next level, with 90% lost to metabolic respiration and heat. Consequently, pyramids of energy are ALWAYS upright in nature.",
            explanationAdvanced = "Pyramid of biomass can be inverted in aquatic marine ecosystems where a small standing crop of rapidly reproducing phytoplankton supports a larger biomass of longer-lived zooplankton and fish. Similarly, the pyramid of numbers is inverted in a single tree ecosystem harboring hundreds of parasitic insects.",
            analogy = "Like a corporate salary hierarchy where the total budget shrinks drastically by 90% at each layer, allowing only a handful of senior executives (apex predators) at the summit.",
            examples = listOf(
                "A grassland ecosystem requiring 1,000,000 J of sunlight -> 10,000 J in grass -> 1,000 J in deer -> 100 J in lions.",
                "Inverted biomass in open oceans where microscopic diatoms have rapid turnover rates."
            ),
            keyPoints = listOf(
                "Pyramid of Energy is ALWAYS upright (cannot be inverted due to 2nd law of thermodynamics).",
                "Lindeman's 10% Rule: only 10% of energy converts to biomass at the next trophic level.",
                "Pyramid of Biomass in oceans is inverted.",
                "Pyramid of Numbers for a single oak tree is spindle-shaped or inverted."
            ),
            commonMistakes = listOf(
                "Claiming the pyramid of energy can be inverted (it is physically impossible).",
                "Forgetting decomposers and saprophytes are not assigned a distinct place in classical ecological pyramids."
            ),
            misconceptions = listOf(
                "Misconception: Inverted pyramids mean nature creates energy from nowhere. Reality: High turnover rate and rapid reproduction maintain high energy throughput despite low instant biomass."
            ),
            visualSpec = """{"title":"Trophic Energy Pyramid (10% Rule)","steps":[{"id":1,"name":"Primary Producers (Plants)","desc":"10,000 J Energy (Base Level)"},{"id":2,"name":"Primary Consumers (Herbivores)","desc":"1,000 J Energy (10% transferred)"},{"id":3,"name":"Secondary Consumers (Carnivores)","desc":"100 J Energy (10% transferred)"},{"id":4,"name":"Tertiary Consumers (Apex Predators)","desc":"10 J Energy (Apex level)"}],"nodes":[{"label":"Producers 10000J","type":"trophic_base"},{"label":"Herbivores 1000J","type":"trophic_mid"},{"label":"Carnivores 100J","type":"trophic_upper"},{"label":"Apex 10J","type":"trophic_peak"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 14: Ecosystem. Section 14.5 Ecological Pyramids.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 1800000L,
            approvedBy = "Lead Ecology Specialist",
            approvedAt = System.currentTimeMillis() - 150000L
        ),
        ConceptContentEntity(
            id = "cc_enzyme_kinetics",
            conceptId = "c_enzyme_kinetics",
            version = 1,
            explanationSimple = "Enzymes are biological catalysts that dramatically speed up chemical reactions in the body by lowering the activation energy barrier without being consumed in the reaction.",
            explanationStandard = "Enzymes bind substrates at their active site forming an enzyme-substrate complex (ES). According to Michaelis-Menten kinetics, reaction rate increases with substrate concentration until Vmax is reached. Km represents the substrate concentration at 1/2 Vmax; lower Km indicates higher substrate affinity. Competitive inhibitors increase apparent Km without changing Vmax, while non-competitive inhibitors decrease Vmax.",
            explanationAdvanced = "Transition state stabilization occurs through precise amino acid residue orientation, acid-base catalysis, and induced fit conformity. Allosteric enzymes display sigmoidal kinetics due to cooperativity between subunits. Factors affecting rate include optimal temperature (37°C in humans), pH sensitivity, and irreversible covalent modification (e.g., organophosphates inhibiting acetylcholinesterase).",
            analogy = "Like a tunnel cut through a steep mountain: the car (substrate) still gets to the same destination (product) with the same overall altitude drop (free energy change delta-G), but requires vastly less climbing effort (activation energy) to get there quickly.",
            examples = listOf(
                "Carbonic anhydrase accelerating H2CO3 formation 10 million-fold to facilitate rapid CO2 transport in blood.",
                "Malonate acting as a competitive inhibitor of succinate dehydrogenase due to its structural resemblance to succinate."
            ),
            keyPoints = listOf(
                "Enzymes lower activation energy (Ea) but do NOT alter delta-G (Gibbs free energy) of the reaction.",
                "Km is inversely proportional to enzyme-substrate affinity.",
                "Competitive inhibition: Km increases, Vmax remains unchanged (reversible with excess substrate).",
                "Non-competitive inhibition: Vmax decreases, Km remains unchanged."
            ),
            commonMistakes = listOf(
                "Thinking enzymes change the equilibrium constant or delta-G of a reaction (they only accelerate time to reach equilibrium).",
                "Confusing competitive vs non-competitive inhibitor effects on Km and Vmax."
            ),
            misconceptions = listOf(
                "Misconception: All enzymes are proteins. Reality: Ribozymes (e.g. 23S rRNA in peptidyl transferase) are catalytic RNA molecules."
            ),
            visualSpec = """{"title":"Enzyme Activation Energy Curve","steps":[{"id":1,"name":"Substrate Binding","desc":"Substrate binds active site with induced fit"},{"id":2,"name":"Transition State","desc":"Activation energy barrier lowered via ES complex"},{"id":3,"name":"Product Release","desc":"Product leaves; enzyme regenerates unchanged"}],"nodes":[{"label":"Active Site","type":"catalyst"},{"label":"Substrate S","type":"reactant"},{"label":"Lowered Ea","type":"energy"},{"label":"Product P","type":"output"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 9: Biomolecules. Section 9.12 Enzymes & Catalysis.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 5400000L,
            approvedBy = "Lead Biochemistry Specialist",
            approvedAt = System.currentTimeMillis() - 400000L
        ),
        ConceptContentEntity(
            id = "cc_action_potential",
            conceptId = "c_action_potential",
            version = 1,
            explanationSimple = "An action potential is an electrical pulse that travels along a nerve cell when sodium gates open, letting positive ions rush in to flip the electrical charge of the membrane.",
            explanationStandard = "Resting membrane potential is -70 mV maintained by the Na+/K+ ATPase pump (3 Na+ out, 2 K+ in) and K+ leak channels. When a threshold stimulus (-55 mV) is reached, voltage-gated Na+ channels rapidly open, causing Depolarization up to +30 mV. Na+ channels inactivate while voltage-gated K+ channels open, causing Repolarization and temporary Hyperpolarization before resting state returns. Saltatory conduction occurs in myelinated axons via Nodes of Ranvier.",
            explanationAdvanced = "Synaptic transmission: Action potential arrival at axon terminal opens voltage-gated Ca2+ channels. Influx of Ca2+ triggers SNARE-mediated synaptic vesicle fusion, releasing neurotransmitters (e.g., Acetylcholine) into the 20nm synaptic cleft. Binding to ligand-gated ion channels on the post-synaptic membrane triggers EPSP (depolarization) or IPSP (hyperpolarization via GABA/glycine Cl- channels).",
            analogy = "Like a line of falling dominoes where knocking the first one over (threshold stimulus) triggers an unstoppable cascade all the way to the end (All-or-None Law).",
            examples = listOf(
                "Local anesthetics (like Lidocaine) blocking voltage-gated Na+ channels to stop pain signal transmission.",
                "Saltatory conduction speeding nerve impulses up to 120 m/s in myelinated motor neurons compared to 2 m/s in unmyelinated fibers."
            ),
            keyPoints = listOf(
                "Resting potential: -70 mV, interior negative relative to exterior.",
                "Depolarization: rapid Na+ influx; Repolarization: K+ efflux.",
                "Na+/K+ pump transports 3 Na+ out and 2 K+ in with ATP hydrolysis.",
                "Transmission across chemical synapse is strictly unidirectional (presynaptic to postsynaptic)."
            ),
            commonMistakes = listOf(
                "Thinking K+ rushes in during depolarization (Na+ rushes in; K+ rushes OUT during repolarization).",
                "Assuming action potential amplitude changes with stronger stimuli (it obeys the All-or-None law; frequency increases, not amplitude)."
            ),
            misconceptions = listOf(
                "Misconception: Action potential moves backwards. Reality: Refractory period of voltage-gated Na+ channels prevents reverse propagation."
            ),
            visualSpec = """{"title":"Action Potential Voltage Curve (-70mV to +30mV)","steps":[{"id":1,"name":"Resting State (-70mV)","desc":"Na+/K+ pump maintains polarized state"},{"id":2,"name":"Depolarization (+30mV)","desc":"Voltage-gated Na+ channels open, Na+ influx"},{"id":3,"name":"Repolarization","desc":"Na+ channels close, K+ channels open, K+ efflux"},{"id":4,"name":"Hyperpolarization","desc":"Excess K+ efflux before returning to -70mV"}],"nodes":[{"label":"Resting -70mV","type":"base"},{"label":"Threshold -55mV","type":"trigger"},{"label":"Peak +30mV","type":"peak"},{"label":"Synaptic Cleft","type":"output"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 21: Neural Control and Coordination. Generation and Conduction of Nerve Impulse.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Neurobiology Specialist",
            approvedAt = System.currentTimeMillis() - 500000L
        ),
        ConceptContentEntity(
            id = "cc_mendelian_genetics",
            conceptId = "c_mendelian_genetics",
            version = 1,
            explanationSimple = "Gregor Mendel showed that physical traits are inherited as discrete units (genes) passed from parents to offspring, with dominant traits masking recessive ones in the first generation.",
            explanationStandard = "Mendel's monohybrid cross in Pisum sativum demonstrated the Law of Dominance and Law of Segregation. In the F1 generation, heterozygous (Tt) plants exhibit the dominant phenotype. In the F2 generation, self-pollination produces a 3:1 phenotypic ratio and 1:2:1 genotypic ratio (1 TT : 2 Tt : 1 tt). Alleles segregate cleanly during meiosis without blending.",
            explanationAdvanced = "Test cross (crossing F1/unknown dominant with homozygous recessive tt) verifies genotype: a 1:1 ratio reveals heterozygosity, while 100% dominant indicates homozygous dominant. Mendel's Law of Independent Assortment (9:3:3:1 in dihybrid cross) applies strictly to non-linked genes located on different homologous chromosomes or distant loci.",
            analogy = "Like tossing two fair coins: heads (T) is dominant over tails (t). Two coins give HH, Ht, tH, and tt, resulting in 3 combinations with at least one head (dominant) and 1 with double tails (recessive).",
            examples = listOf(
                "Sickle cell trait inheritance where carriers (HbA/HbS) show co-dominance in RBC hemoglobin production.",
                "ABO blood grouping demonstrating multiple alleles and co-dominance (IA and IB co-dominant over i)."
            ),
            keyPoints = listOf(
                "Law of Segregation: alleles separate during gamete formation without blending (universally applicable).",
                "Monohybrid F2 ratio: Phenotypic 3:1, Genotypic 1:2:1.",
                "Dihybrid F2 ratio: 9:3:3:1.",
                "Test cross with homozygous recessive is used to determine unknown dominant genotype."
            ),
            commonMistakes = listOf(
                "Assuming Law of Independent Assortment has no exceptions (genetic linkage discovered by T.H. Morgan is an exception).",
                "Confusing phenotypic ratio with genotypic ratio."
            ),
            misconceptions = listOf(
                "Misconception: Dominant alleles are always more common in populations. Reality: Dominance refers purely to biochemical phenotypic expression, not allele frequency."
            ),
            visualSpec = """{"title":"Mendelian Monohybrid Cross (Tt x Tt)","steps":[{"id":1,"name":"Parental P Generation","desc":"Homozygous Tall (TT) x Dwarf (tt)"},{"id":2,"name":"F1 Heterozygotes","desc":"100% Heterozygous Tall (Tt)"},{"id":3,"name":"F2 Punnett Square","desc":"1 TT (Tall) : 2 Tt (Tall) : 1 tt (Dwarf)"},{"id":4,"name":"Ratios","desc":"Phenotypic 3:1 | Genotypic 1:2:1"}],"nodes":[{"label":"Parent TT x tt","type":"parent"},{"label":"F1 Hybrid Tt","type":"hybrid"},{"label":"F2 Tall (75%)","type":"phenotype_dom"},{"label":"F2 Dwarf (25%)","type":"phenotype_rec"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 5: Principles of Inheritance and Variation. Section 5.2 Mendel's Laws of Inheritance.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 8100000L,
            approvedBy = "Lead Genetics Specialist",
            approvedAt = System.currentTimeMillis() - 650000L
        ),
        ConceptContentEntity(
            id = "cc_cell_division",
            conceptId = "c_cell_division",
            version = 1,
            explanationSimple = "Cell division happens by Mitosis (creating 2 identical body cells for growth/repair) or Meiosis (creating 4 genetically unique gametes with half the chromosomes for reproduction).",
            explanationStandard = "The cell cycle consists of Interphase (G1, S phase with DNA replication, G2) and M phase. Mitosis (Prophase, Metaphase, Anaphase, Telophase) produces 2 diploid (2n) daughter cells. Meiosis consists of two successive divisions: Meiosis I (reductional division, 2n -> n) and Meiosis II (equational division). Crossing over occurs in Pachytene of Prophase I between non-sister chromatids of homologous chromosomes, catalyzed by Recombinase.",
            explanationAdvanced = "Prophase I sub-stages: Leptotene (chromatin condenses), Zygotene (synapsis and synaptonemal complex formation), Pachytene (crossing over / recombination nodule), Diplotene (dissolution of synaptonemal complex, visible X-shaped Chiasmata), and Diakinesis (terminalisation of chiasmata). Chromosome number is halved in Anaphase I when homologous pairs separate without centromere splitting.",
            analogy = "Mitosis is like a photocopy machine reproducing exact duplicates of instruction sheets, while Meiosis is like shuffling and cutting a deck of cards to hand out new unique poker hands to each player.",
            examples = listOf(
                "Skin healing after a cut via mitotic proliferation of basal epidermal cells.",
                "Spermatogenesis in testes producing haploid spermatozoa with genetic variations from crossing over."
            ),
            keyPoints = listOf(
                "DNA replication occurs strictly in the S phase of interphase (chromosome number stays same, DNA amount doubles 2C -> 4C).",
                "Crossing over occurs in Pachytene of Prophase I (Meiosis I).",
                "Chiasmata become visible in Diplotene.",
                "Centromeres split during Anaphase of Mitosis and Anaphase II of Meiosis (NOT Anaphase I)."
            ),
            commonMistakes = listOf(
                "Thinking centromeres split in Anaphase I (homologous chromosomes separate in Anaphase I; centromeres split in Anaphase II).",
                "Confusing chromosome number doubling with DNA content doubling in S phase."
            ),
            misconceptions = listOf(
                "Misconception: Interphase is a 'resting' phase. Reality: Interphase is the most metabolically active phase of cell growth and DNA replication."
            ),
            visualSpec = """{"title":"Stages of Prophase I Meiosis","steps":[{"id":1,"name":"Leptotene","desc":"Chromatin condensation"},{"id":2,"name":"Zygotene","desc":"Synapsis & synaptonemal complex"},{"id":3,"name":"Pachytene","desc":"Crossing over at recombination nodules"},{"id":4,"name":"Diplotene","desc":"Chiasmata visible"},{"id":5,"name":"Diakinesis","desc":"Terminalisation of chiasmata"}],"nodes":[{"label":"Homologs Pair","type":"synapsis"},{"label":"Recombinase Enzyme","type":"crossover"},{"label":"Chiasmata","type":"structure"},{"label":"Haploid Gametes","type":"output"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 10: Cell Cycle and Cell Division. Meiosis and Mitosis.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 9000000L,
            approvedBy = "Lead Cytology Specialist",
            approvedAt = System.currentTimeMillis() - 700000L
        ),
        ConceptContentEntity(
            id = "cc_protein_synthesis",
            conceptId = "c_protein_synthesis",
            version = 1,
            explanationSimple = "Protein synthesis is the cell's 2-step manufacturing process: Transcription copies a gene from DNA into messenger RNA (mRNA), and Translation reads the mRNA code on ribosomes to build a protein chain.",
            explanationStandard = """1. Central Dogma of Molecular Biology:
• Information flows: DNA -> mRNA (Transcription) -> Polypeptide (Translation).

2. Transcription (Pre-mRNA Synthesis & Processing):
• RNA Polymerase binds the promoter and transcribes the template (3'->5') into RNA (5'->3').
• Eukaryotic Post-Transcriptional Processing:
  - 5' Capping (addition of methylguanosine triphosphate).
  - 3' Polyadenylation (tailing of 200–300 adenylate residues).
  - Splicing (spliceosomes excise non-coding introns and join coding exons).

3. Translation (Polypeptide Assembly on Ribosome):
• Aminoacylation: Charging of tRNA with specific amino acid via ATP.
• Initiation: Small ribosomal subunit binds mRNA; initiator tRNA pairs with AUG start codon (coding for Methionine) at the P-site.
• Elongation: Next charged tRNA binds A-site; peptidyl transferase (23S rRNA in bacteria / 28S in eukaryotes) forms peptide bond; ribosome translocates 5'->3'.
• Termination: Stop codons (UAA, UAG, UGA) bind Release Factors, releasing the complete polypeptide chain.""",
            explanationAdvanced = "The genetic code is degenerate (64 codons for 20 amino acids), unambiguous, non-overlapping, and universal. Wobble hypothesis explains why non-standard base pairing can occur at the 3rd codon position. Prokaryotic polycistronic mRNA is regulated via operons (e.g. Lac operon regulated by allolactose inducer binding the lac repressor protein).",
            analogy = "Like a master recipe in an ancient reference library (DNA) that cannot leave the vault. You write a working copy on a notebook page (mRNA), bring it to the kitchen counter (ribosome), and line up ingredient spices (amino acids via tRNA) in exact sequence to bake the cake (protein).",
            examples = listOf(
                "Antibiotics like Tetracycline and Chloramphenicol inhibiting bacterial 70S ribosomes without harming human 80S ribosomes.",
                "Point mutation in beta-globin gene (GAG -> GUG) causing Glutamic acid to Valine substitution in Sickle Cell Anemia."
            ),
            keyPoints = listOf(
                "Start codon: AUG (codes for Methionine / Formyl-methionine).",
                "Stop codons: UAA (ochre), UAG (amber), UGA (opal).",
                "Transcription direction: 5' to 3' on template strand (3' to 5').",
                "Splicing removes non-coding introns and joins coding exons."
            ),
            commonMistakes = listOf(
                "Reading mRNA codons 3' to 5' instead of 5' to 3'.",
                "Thinking stop codons code for an amino acid (they recruit release factors, not aminoacyl-tRNA)."
            ),
            misconceptions = listOf(
                "Misconception: One codon codes for multiple amino acids. Reality: The code is unambiguous: each specific codon codes for only ONE specific amino acid."
            ),
            visualSpec = """{"title":"Central Dogma: Translation on 80S Ribosome","steps":[{"id":1,"name":"Initiation (AUG)","desc":"Small subunit + initiator tRNA at P-site"},{"id":2,"name":"Elongation (A-site)","desc":"Next aminoacyl-tRNA arrives at A-site"},{"id":3,"name":"Peptide Bond Formation","desc":"Peptidyl transferase forms peptide bond"},{"id":4,"name":"Translocation","desc":"Ribosome shifts 3 nucleotides downstream"},{"id":5,"name":"Termination","desc":"Release factor binds stop codon (UAA/UAG/UGA)"}],"nodes":[{"label":"mRNA 5'->3'","type":"template"},{"label":"tRNA Anticodon","type":"adapter"},{"label":"Ribosomal P/A Sites","type":"catalyst"},{"label":"Polypeptide Chain","type":"protein"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 6: Molecular Basis of Inheritance. Section 6.5 Transcription and 6.7 Translation.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 9500000L,
            approvedBy = "Lead Molecular Genetics Specialist",
            approvedAt = System.currentTimeMillis() - 800000L
        )
    ) + BiotechPilotData.getBiotechContents() + Batch1ExpansionData.getBatch1Contents() + Batch2ExpansionContents.getBatch2Contents() + BenchmarkChapterData.getBenchmarkContents() + HumanHealthChapterData.getHumanHealthContents() + ExcretionChapterData.getExcretionContents() + MicrobesChapterData.getMicrobesContents() + AnatomyChapterData.getAnatomyContents() + BiomoleculesChapterData.getBiomoleculesConceptContents() + BreathingChapterData.getBreathingConceptContents() + PlantKingdomChapterData.getPlantKingdomConceptContents() + ReproductiveHealthChapterData.getReproductiveHealthConceptContents() + CellCycleChapterData.getCellCycleConceptContents() + AnimalKingdomChapterData.getAnimalKingdomConceptContents() + MorphologyChapterData.getMorphologyConceptContents() + LocomotionChapterData.getLocomotionConceptContents() + ChemicalCoordinationChapterData.getChemicalCoordinationConceptContents() + LivingWorldChapterData.getLivingWorldConceptContents() + BiologicalClassificationChapterData.getBiologicalClassificationConceptContents() + StructuralOrganisationChapterData.getStructuralOrganisationConceptContents() + PlantGrowthChapterData.getPlantGrowthConceptContents()

    fun getInitialQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Questions for Photosynthesis Light Reactions (3 questions)
        Pair(
            QuestionEntity(
                id = "q_photo_1",
                conceptId = "c_photosynthesis_light",
                difficulty = "Medium",
                prompt = "Where does the photolysis of water specifically take place in the chloroplast?",
                explanation = "Photolysis (splitting) of water is associated with the Oxygen Evolving Complex of Photosystem II, which is located on the inner luminal side of the thylakoid membrane.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_photo_1_a", questionId = "q_photo_1", label = "A", text = "Outer chloroplast membrane", isCorrect = false),
                QuestionOptionEntity(id = "opt_photo_1_b", questionId = "q_photo_1", label = "B", text = "Inner (luminal) surface of the thylakoid membrane", isCorrect = true),
                QuestionOptionEntity(id = "opt_photo_1_c", questionId = "q_photo_1", label = "C", text = "Chloroplast stroma matrix", isCorrect = false),
                QuestionOptionEntity(id = "opt_photo_1_d", questionId = "q_photo_1", label = "D", text = "Intermembrane space of envelope", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_photo_2",
                conceptId = "c_photosynthesis_light",
                difficulty = "Hard",
                prompt = "Which of the following is produced during cyclic photophosphorylation?",
                explanation = "During cyclic electron transport around Photosystem I, only ATP is synthesized. Neither NADPH nor Oxygen is produced.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_photo_2_a", questionId = "q_photo_2", label = "A", text = "Both ATP and NADPH", isCorrect = false),
                QuestionOptionEntity(id = "opt_photo_2_b", questionId = "q_photo_2", label = "B", text = "ATP only", isCorrect = true),
                QuestionOptionEntity(id = "opt_photo_2_c", questionId = "q_photo_2", label = "C", text = "NADPH and Oxygen only", isCorrect = false),
                QuestionOptionEntity(id = "opt_photo_2_d", questionId = "q_photo_2", label = "D", text = "Oxygen and Glucose", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_photo_3",
                conceptId = "c_photosynthesis_light",
                difficulty = "Medium",
                prompt = "The reaction center chlorophyll 'a' in Photosystem I has an absorption maximum at:",
                explanation = "The reaction center of Photosystem I (PSI) has an absorption peak at 700 nm, hence it is designated as P700.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_photo_3_a", questionId = "q_photo_3", label = "A", text = "680 nm", isCorrect = false),
                QuestionOptionEntity(id = "opt_photo_3_b", questionId = "q_photo_3", label = "B", text = "700 nm", isCorrect = true),
                QuestionOptionEntity(id = "opt_photo_3_c", questionId = "q_photo_3", label = "C", text = "400 nm", isCorrect = false),
                QuestionOptionEntity(id = "opt_photo_3_d", questionId = "q_photo_3", label = "D", text = "540 nm", isCorrect = false)
            )
        ),

        // Questions for Cellular Respiration (3 questions)
        Pair(
            QuestionEntity(
                id = "q_resp_1",
                conceptId = "c_cellular_respiration",
                difficulty = "Medium",
                prompt = "What is the primary terminal electron acceptor in aerobic mitochondrial respiration?",
                explanation = "In the electron transport chain, Molecular Oxygen (O2) acts as the final terminal electron acceptor, combining with protons to form H2O.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_resp_1_a", questionId = "q_resp_1", label = "A", text = "NAD+", isCorrect = false),
                QuestionOptionEntity(id = "opt_resp_1_b", questionId = "q_resp_1", label = "B", text = "Cytochrome c", isCorrect = false),
                QuestionOptionEntity(id = "opt_resp_1_c", questionId = "q_resp_1", label = "C", text = "Molecular Oxygen (O2)", isCorrect = true),
                QuestionOptionEntity(id = "opt_resp_1_d", questionId = "q_resp_1", label = "D", text = "Pyruvate", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_resp_2",
                conceptId = "c_cellular_respiration",
                difficulty = "Medium",
                prompt = "Where do the enzymes of the Krebs (TCA) cycle primarily reside in eukaryotic cells?",
                explanation = "All enzymes of the Krebs cycle are located in the Mitochondrial Matrix, except Succinate Dehydrogenase which is bound to the inner mitochondrial membrane.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_resp_2_a", questionId = "q_resp_2", label = "A", text = "Cytosol", isCorrect = false),
                QuestionOptionEntity(id = "opt_resp_2_b", questionId = "q_resp_2", label = "B", text = "Mitochondrial Matrix", isCorrect = true),
                QuestionOptionEntity(id = "opt_resp_2_c", questionId = "q_resp_2", label = "C", text = "Intermembrane space", isCorrect = false),
                QuestionOptionEntity(id = "opt_resp_2_d", questionId = "q_resp_2", label = "D", text = "Outer mitochondrial membrane", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_resp_3",
                conceptId = "c_cellular_respiration",
                difficulty = "Hard",
                prompt = "What is the net ATP yield produced purely by substrate-level phosphorylation during Glycolysis of 1 glucose molecule?",
                explanation = "Glycolysis consumes 2 ATP in investment phase and produces 4 ATP in payoff phase, giving a net yield of 2 ATP per glucose molecule.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_resp_3_a", questionId = "q_resp_3", label = "A", text = "2 net ATP", isCorrect = true),
                QuestionOptionEntity(id = "opt_resp_3_b", questionId = "q_resp_3", label = "B", text = "4 net ATP", isCorrect = false),
                QuestionOptionEntity(id = "opt_resp_3_c", questionId = "q_resp_3", label = "C", text = "32 net ATP", isCorrect = false),
                QuestionOptionEntity(id = "opt_resp_3_d", questionId = "q_resp_3", label = "D", text = "0 ATP", isCorrect = false)
            )
        ),

        // Questions for Enzyme Kinetics (3 questions)
        Pair(
            QuestionEntity(
                id = "q_enz_1",
                conceptId = "c_enzyme_kinetics",
                difficulty = "Medium",
                prompt = "How does a competitive inhibitor affect the kinetic parameters Km and Vmax of an enzyme?",
                explanation = "A competitive inhibitor competes with substrate for the active site, increasing the apparent Km (lowering affinity) while leaving Vmax unchanged at saturating substrate.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_enz_1_a", questionId = "q_enz_1", label = "A", text = "Km increases, Vmax remains unchanged", isCorrect = true),
                QuestionOptionEntity(id = "opt_enz_1_b", questionId = "q_enz_1", label = "B", text = "Km decreases, Vmax decreases", isCorrect = false),
                QuestionOptionEntity(id = "opt_enz_1_c", questionId = "q_enz_1", label = "C", text = "Km remains unchanged, Vmax decreases", isCorrect = false),
                QuestionOptionEntity(id = "opt_enz_1_d", questionId = "q_enz_1", label = "D", text = "Both Km and Vmax increase", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_enz_2",
                conceptId = "c_enzyme_kinetics",
                difficulty = "Easy",
                prompt = "Enzymes speed up biochemical reactions primarily by:",
                explanation = "Enzymes act as biocatalysts by stabilizing transition states and lowering the activation energy barrier of the reaction.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_enz_2_a", questionId = "q_enz_2", label = "A", text = "Lowering the activation energy barrier", isCorrect = true),
                QuestionOptionEntity(id = "opt_enz_2_b", questionId = "q_enz_2", label = "B", text = "Increasing the free energy change delta-G", isCorrect = false),
                QuestionOptionEntity(id = "opt_enz_2_c", questionId = "q_enz_2", label = "C", text = "Increasing the reaction temperature", isCorrect = false),
                QuestionOptionEntity(id = "opt_enz_2_d", questionId = "q_enz_2", label = "D", text = "Changing the chemical equilibrium constant", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_enz_3",
                conceptId = "c_enzyme_kinetics",
                difficulty = "Hard",
                prompt = "Malonate acts as a competitive inhibitor against which Krebs cycle enzyme?",
                explanation = "Malonate is structurally similar to succinate and competitively inhibits Succinate Dehydrogenase in the Krebs cycle.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_enz_3_a", questionId = "q_enz_3", label = "A", text = "Succinate Dehydrogenase", isCorrect = true),
                QuestionOptionEntity(id = "opt_enz_3_b", questionId = "q_enz_3", label = "B", text = "Citrate Synthase", isCorrect = false),
                QuestionOptionEntity(id = "opt_enz_3_c", questionId = "q_enz_3", label = "C", text = "Isocitrate Dehydrogenase", isCorrect = false),
                QuestionOptionEntity(id = "opt_enz_3_d", questionId = "q_enz_3", label = "D", text = "Fumarase", isCorrect = false)
            )
        ),

        // Questions for Cardiac Cycle (3 questions)
        Pair(
            QuestionEntity(
                id = "q_cardiac_1",
                conceptId = "c_cardiac_cycle",
                difficulty = "Medium",
                prompt = "The first heart sound ('Lub') is produced by the closure of which valves?",
                explanation = "The first heart sound ('Lub') corresponds to the closure of the Atrioventricular (AV) valves (Tricuspid and Bicuspid/Mitral) at the onset of ventricular systole.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_cardiac_1_a", questionId = "q_cardiac_1", label = "A", text = "Aortic and Pulmonary semilunar valves", isCorrect = false),
                QuestionOptionEntity(id = "opt_cardiac_1_b", questionId = "q_cardiac_1", label = "B", text = "Bicuspid (Mitral) and Tricuspid AV valves", isCorrect = true),
                QuestionOptionEntity(id = "opt_cardiac_1_c", questionId = "q_cardiac_1", label = "C", text = "Eustachian valve only", isCorrect = false),
                QuestionOptionEntity(id = "opt_cardiac_1_d", questionId = "q_cardiac_1", label = "D", text = "Sinoatrial node firing", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_cardiac_2",
                conceptId = "c_cardiac_cycle",
                difficulty = "Medium",
                prompt = "In a healthy resting human adult, the typical duration of one complete cardiac cycle is approximately:",
                explanation = "At a standard resting heart rate of 72 beats/minute, duration of one cardiac cycle is 60 / 72 ≈ 0.8 seconds.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_cardiac_2_a", questionId = "q_cardiac_2", label = "A", text = "0.8 seconds", isCorrect = true),
                QuestionOptionEntity(id = "opt_cardiac_2_b", questionId = "q_cardiac_2", label = "B", text = "0.3 seconds", isCorrect = false),
                QuestionOptionEntity(id = "opt_cardiac_2_c", questionId = "q_cardiac_2", label = "C", text = "1.2 seconds", isCorrect = false),
                QuestionOptionEntity(id = "opt_cardiac_2_d", questionId = "q_cardiac_2", label = "D", text = "0.1 seconds", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_cardiac_3",
                conceptId = "c_cardiac_cycle",
                difficulty = "Hard",
                prompt = "If stroke volume is 70 mL and heart rate is 72 bpm, what is the resting Cardiac Output?",
                explanation = "Cardiac Output = Stroke Volume x Heart Rate = 70 mL x 72 bpm = 5040 mL/min ≈ 5.04 Liters/minute.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_cardiac_3_a", questionId = "q_cardiac_3", label = "A", text = "5.04 Liters/min", isCorrect = true),
                QuestionOptionEntity(id = "opt_cardiac_3_b", questionId = "q_cardiac_3", label = "B", text = "2.5 Liters/min", isCorrect = false),
                QuestionOptionEntity(id = "opt_cardiac_3_c", questionId = "q_cardiac_3", label = "C", text = "7.2 Liters/min", isCorrect = false),
                QuestionOptionEntity(id = "opt_cardiac_3_d", questionId = "q_cardiac_3", label = "D", text = "10 Liters/min", isCorrect = false)
            )
        ),

        // Questions for Action Potential (3 questions)
        Pair(
            QuestionEntity(
                id = "q_nerve_1",
                conceptId = "c_action_potential",
                difficulty = "Medium",
                prompt = "During the depolarization phase of an action potential, which ion movement takes place?",
                explanation = "Depolarization is caused by rapid influx of Na+ ions through voltage-gated sodium channels into the axoplasm.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_nerve_1_a", questionId = "q_nerve_1", label = "A", text = "Rapid influx of Na+ into axon", isCorrect = true),
                QuestionOptionEntity(id = "opt_nerve_1_b", questionId = "q_nerve_1", label = "B", text = "Rapid efflux of K+ out of axon", isCorrect = false),
                QuestionOptionEntity(id = "opt_nerve_1_c", questionId = "q_nerve_1", label = "C", text = "Efflux of Cl- ions", isCorrect = false),
                QuestionOptionEntity(id = "opt_nerve_1_d", questionId = "q_nerve_1", label = "D", text = "Influx of K+ ions", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_nerve_2",
                conceptId = "c_action_potential",
                difficulty = "Hard",
                prompt = "The resting membrane potential (-70 mV) is actively maintained by the Na+/K+ pump transporting:",
                explanation = "The electrogenic Na+/K+ ATPase pump actively expels 3 Na+ ions outwards and imports 2 K+ ions inwards per ATP consumed.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_nerve_2_a", questionId = "q_nerve_2", label = "A", text = "3 Na+ outwards for 2 K+ inwards", isCorrect = true),
                QuestionOptionEntity(id = "opt_nerve_2_b", questionId = "q_nerve_2", label = "B", text = "2 Na+ outwards for 3 K+ inwards", isCorrect = false),
                QuestionOptionEntity(id = "opt_nerve_2_c", questionId = "q_nerve_2", label = "C", text = "3 K+ outwards for 2 Na+ inwards", isCorrect = false),
                QuestionOptionEntity(id = "opt_nerve_2_d", questionId = "q_nerve_2", label = "D", text = "Equal numbers of Na+ and K+", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_nerve_3",
                conceptId = "c_action_potential",
                difficulty = "Medium",
                prompt = "Saltatory conduction of nerve impulses is characteristic of:",
                explanation = "Saltatory conduction occurs in myelinated nerve fibers where the action potential jumps rapidly between Nodes of Ranvier.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_nerve_3_a", questionId = "q_nerve_3", label = "A", text = "Myelinated nerve fibers", isCorrect = true),
                QuestionOptionEntity(id = "opt_nerve_3_b", questionId = "q_nerve_3", label = "B", text = "Unmyelinated nerve fibers", isCorrect = false),
                QuestionOptionEntity(id = "opt_nerve_3_c", questionId = "q_nerve_3", label = "C", text = "Electrical synapses only", isCorrect = false),
                QuestionOptionEntity(id = "opt_nerve_3_d", questionId = "q_nerve_3", label = "D", text = "Smooth muscle membranes", isCorrect = false)
            )
        ),

        // Questions for Mendelian Genetics (3 questions)
        Pair(
            QuestionEntity(
                id = "q_mendel_1",
                conceptId = "c_mendelian_genetics",
                difficulty = "Medium",
                prompt = "What is the expected genotypic ratio in the F2 generation of a classic Mendelian monohybrid cross (Tt x Tt)?",
                explanation = "A monohybrid heterozygous cross yields 1 TT : 2 Tt : 1 tt, which is a 1:2:1 genotypic ratio (3:1 phenotypic).",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_mendel_1_a", questionId = "q_mendel_1", label = "A", text = "1 : 2 : 1", isCorrect = true),
                QuestionOptionEntity(id = "opt_mendel_1_b", questionId = "q_mendel_1", label = "B", text = "3 : 1", isCorrect = false),
                QuestionOptionEntity(id = "opt_mendel_1_c", questionId = "q_mendel_1", label = "C", text = "9 : 3 : 3 : 1", isCorrect = false),
                QuestionOptionEntity(id = "opt_mendel_1_d", questionId = "q_mendel_1", label = "D", text = "1 : 1", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_mendel_2",
                conceptId = "c_mendelian_genetics",
                difficulty = "Medium",
                prompt = "To determine the unknown genotype of a dominant phenotype plant, Mendel performed a:",
                explanation = "A test cross crosses the unknown dominant individual with a homozygous recessive (tt) partner to test for heterozygosity.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_mendel_2_a", questionId = "q_mendel_2", label = "A", text = "Test cross with homozygous recessive", isCorrect = true),
                QuestionOptionEntity(id = "opt_mendel_2_b", questionId = "q_mendel_2", label = "B", text = "Back cross with homozygous dominant", isCorrect = false),
                QuestionOptionEntity(id = "opt_mendel_2_c", questionId = "q_mendel_2", label = "C", text = "Reciprocal cross", isCorrect = false),
                QuestionOptionEntity(id = "opt_mendel_2_d", questionId = "q_mendel_2", label = "D", text = "Dihybrid selfing", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_mendel_3",
                conceptId = "c_mendelian_genetics",
                difficulty = "Hard",
                prompt = "Which of Mendel's laws has NO exception in diploid sexually reproducing organisms?",
                explanation = "The Law of Segregation (purity of gametes) is universal in diploid organisms because homologous chromosomes must segregate in Meiosis I. Independent Assortment has exceptions due to linkage.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_mendel_3_a", questionId = "q_mendel_3", label = "A", text = "Law of Segregation", isCorrect = true),
                QuestionOptionEntity(id = "opt_mendel_3_b", questionId = "q_mendel_3", label = "B", text = "Law of Independent Assortment", isCorrect = false),
                QuestionOptionEntity(id = "opt_mendel_3_c", questionId = "q_mendel_3", label = "C", text = "Law of Dominance", isCorrect = false),
                QuestionOptionEntity(id = "opt_mendel_3_d", questionId = "q_mendel_3", label = "D", text = "Law of Co-dominance", isCorrect = false)
            )
        ),

        // Questions for Cell Division (3 questions)
        Pair(
            QuestionEntity(
                id = "q_cell_1",
                conceptId = "c_cell_division",
                difficulty = "Medium",
                prompt = "In which sub-stage of Prophase I does crossing over (genetic recombination) occur?",
                explanation = "Crossing over between non-sister chromatids of homologous chromosomes occurs specifically during Pachytene of Prophase I, mediated by Recombinase.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_cell_1_a", questionId = "q_cell_1", label = "A", text = "Pachytene", isCorrect = true),
                QuestionOptionEntity(id = "opt_cell_1_b", questionId = "q_cell_1", label = "B", text = "Zygotene", isCorrect = false),
                QuestionOptionEntity(id = "opt_cell_1_c", questionId = "q_cell_1", label = "C", text = "Diplotene", isCorrect = false),
                QuestionOptionEntity(id = "opt_cell_1_d", questionId = "q_cell_1", label = "D", text = "Leptotene", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_cell_2",
                conceptId = "c_cell_division",
                difficulty = "Medium",
                prompt = "During which phase of the cell cycle does DNA replication take place?",
                explanation = "DNA replication occurs exclusively in the S (Synthesis) phase of Interphase, doubling the DNA content from 2C to 4C.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_cell_2_a", questionId = "q_cell_2", label = "A", text = "S Phase of Interphase", isCorrect = true),
                QuestionOptionEntity(id = "opt_cell_2_b", questionId = "q_cell_2", label = "B", text = "G1 Phase", isCorrect = false),
                QuestionOptionEntity(id = "opt_cell_2_c", questionId = "q_cell_2", label = "C", text = "G2 Phase", isCorrect = false),
                QuestionOptionEntity(id = "opt_cell_2_d", questionId = "q_cell_2", label = "D", text = "M Phase Prophase", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_cell_3",
                conceptId = "c_cell_division",
                difficulty = "Hard",
                prompt = "X-shaped structures known as Chiasmata first become clearly visible during:",
                explanation = "Dissolution of the synaptonemal complex in Diplotene reveals the X-shaped crossover contact points called Chiasmata.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_cell_3_a", questionId = "q_cell_3", label = "A", text = "Diplotene", isCorrect = true),
                QuestionOptionEntity(id = "opt_cell_3_b", questionId = "q_cell_3", label = "B", text = "Zygotene", isCorrect = false),
                QuestionOptionEntity(id = "opt_cell_3_c", questionId = "q_cell_3", label = "C", text = "Diakinesis", isCorrect = false),
                QuestionOptionEntity(id = "opt_cell_3_d", questionId = "q_cell_3", label = "D", text = "Metaphase I", isCorrect = false)
            )
        ),

        // Questions for DNA Replication (3 questions)
        Pair(
            QuestionEntity(
                id = "q_dna_1",
                conceptId = "c_dna_replication",
                difficulty = "Hard",
                prompt = "Why is synthesis of the lagging strand discontinuous during DNA replication?",
                explanation = "Because DNA Polymerase III can only add nucleotides in the 5' -> 3' direction, the anti-parallel lagging template exposing in 5'->3' must be synthesized in short backwards Okazaki segments.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_dna_1_a", questionId = "q_dna_1", label = "A", text = "DNA Polymerase III only synthesizes in the 5' to 3' direction", isCorrect = true),
                QuestionOptionEntity(id = "opt_dna_1_b", questionId = "q_dna_1", label = "B", text = "RNA primase runs out of ribonucleotides", isCorrect = false),
                QuestionOptionEntity(id = "opt_dna_1_c", questionId = "q_dna_1", label = "C", text = "DNA Ligase breaks down the leading template", isCorrect = false),
                QuestionOptionEntity(id = "opt_dna_1_d", questionId = "q_dna_1", label = "D", text = "Helicase stops periodically to cool down", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_dna_2",
                conceptId = "c_dna_replication",
                difficulty = "Medium",
                prompt = "Which enzyme is responsible for removing RNA primers and filling the gaps with DNA in prokaryotes?",
                explanation = "DNA Polymerase I uses its 5'->3' exonuclease activity to remove RNA primers and fills the gaps with deoxynucleotides.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_dna_2_a", questionId = "q_dna_2", label = "A", text = "DNA Polymerase I", isCorrect = true),
                QuestionOptionEntity(id = "opt_dna_2_b", questionId = "q_dna_2", label = "B", text = "DNA Polymerase III", isCorrect = false),
                QuestionOptionEntity(id = "opt_dna_2_c", questionId = "q_dna_2", label = "C", text = "DNA Ligase", isCorrect = false),
                QuestionOptionEntity(id = "opt_dna_2_d", questionId = "q_dna_2", label = "D", text = "Topoisomerase", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_dna_3",
                conceptId = "c_dna_replication",
                difficulty = "Hard",
                prompt = "Meselson and Stahl experimentally proved the semi-conservative replication of DNA using heavy isotope:",
                explanation = "Meselson and Stahl used 15N (heavy nitrogen isotope) and CsCl density gradient centrifugation in E. coli.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_dna_3_a", questionId = "q_dna_3", label = "A", text = "15N (Heavy Nitrogen)", isCorrect = true),
                QuestionOptionEntity(id = "opt_dna_3_b", questionId = "q_dna_3", label = "B", text = "32P (Radioactive Phosphorus)", isCorrect = false),
                QuestionOptionEntity(id = "opt_dna_3_c", questionId = "q_dna_3", label = "C", text = "35S (Radioactive Sulfur)", isCorrect = false),
                QuestionOptionEntity(id = "opt_dna_3_d", questionId = "q_dna_3", label = "D", text = "14C (Carbon-14)", isCorrect = false)
            )
        ),

        // Questions for Protein Synthesis (3 questions)
        Pair(
            QuestionEntity(
                id = "q_trans_1",
                conceptId = "c_protein_synthesis",
                difficulty = "Medium",
                prompt = "Which of the following acts as the universal initiator start codon in translation?",
                explanation = "AUG codes for Methionine (Formyl-methionine in prokaryotes) and serves as the universal start codon.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_trans_1_a", questionId = "q_trans_1", label = "A", text = "AUG", isCorrect = true),
                QuestionOptionEntity(id = "opt_trans_1_b", questionId = "q_trans_1", label = "B", text = "UAA", isCorrect = false),
                QuestionOptionEntity(id = "opt_trans_1_c", questionId = "q_trans_1", label = "C", text = "UAG", isCorrect = false),
                QuestionOptionEntity(id = "opt_trans_1_d", questionId = "q_trans_1", label = "D", text = "UGA", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_trans_2",
                conceptId = "c_protein_synthesis",
                difficulty = "Medium",
                prompt = "The formation of peptide bonds during protein synthesis is catalyzed by:",
                explanation = "Peptidyl transferase (a ribozyme composed of 23S rRNA in prokaryotes and 28S rRNA in eukaryotes) catalyzes peptide bond formation.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_trans_2_a", questionId = "q_trans_2", label = "A", text = "Peptidyl transferase ribozyme", isCorrect = true),
                QuestionOptionEntity(id = "opt_trans_2_b", questionId = "q_trans_2", label = "B", text = "RNA Polymerase II", isCorrect = false),
                QuestionOptionEntity(id = "opt_trans_2_c", questionId = "q_trans_2", label = "C", text = "Aminoacyl-tRNA synthetase", isCorrect = false),
                QuestionOptionEntity(id = "opt_trans_2_d", questionId = "q_trans_2", label = "D", text = "DNA Ligase", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_trans_3",
                conceptId = "c_protein_synthesis",
                difficulty = "Hard",
                prompt = "During mRNA processing in eukaryotes, what is added to the 5' end of the primary transcript?",
                explanation = "During 5' capping, an unusual nucleotide, 7-methylguanosine triphosphate, is added to the 5' end of hnRNA.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_trans_3_a", questionId = "q_trans_3", label = "A", text = "7-methylguanosine triphosphate (Cap)", isCorrect = true),
                QuestionOptionEntity(id = "opt_trans_3_b", questionId = "q_trans_3", label = "B", text = "Poly-A tail (200-300 adenylates)", isCorrect = false),
                QuestionOptionEntity(id = "opt_trans_3_c", questionId = "q_trans_3", label = "C", text = "Spliceosome protein complex", isCorrect = false),
                QuestionOptionEntity(id = "opt_trans_3_d", questionId = "q_trans_3", label = "D", text = "Initiator methionine", isCorrect = false)
            )
        ),

        // Questions for Ecological Pyramids (3 questions)
        Pair(
            QuestionEntity(
                id = "q_eco_1",
                conceptId = "c_ecological_pyramids",
                difficulty = "Easy",
                prompt = "Why is an ecological pyramid of energy ALWAYS upright?",
                explanation = "Due to the Second Law of Thermodynamics and energy loss as heat/metabolism at each step (Lindeman's 10% rule), energy available always decreases at higher trophic levels.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_eco_1_a", questionId = "q_eco_1", label = "A", text = "Energy is lost as metabolic heat at each transfer step", isCorrect = true),
                QuestionOptionEntity(id = "opt_eco_1_b", questionId = "q_eco_1", label = "B", text = "Top predators reproduce faster than plants", isCorrect = false),
                QuestionOptionEntity(id = "opt_eco_1_c", questionId = "q_eco_1", label = "C", text = "Sunlight energy is reflected back into space", isCorrect = false),
                QuestionOptionEntity(id = "opt_eco_1_d", questionId = "q_eco_1", label = "D", text = "Biomass in oceans is always smaller at the base", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_eco_2",
                conceptId = "c_ecological_pyramids",
                difficulty = "Medium",
                prompt = "In an open ocean marine ecosystem, the pyramid of biomass is typically:",
                explanation = "In aquatic ecosystems, the pyramid of biomass is inverted because a small standing crop of phytoplankton supports a larger biomass of zooplankton and fish.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_eco_2_a", questionId = "q_eco_2", label = "A", text = "Inverted", isCorrect = true),
                QuestionOptionEntity(id = "opt_eco_2_b", questionId = "q_eco_2", label = "B", text = "Always upright", isCorrect = false),
                QuestionOptionEntity(id = "opt_eco_2_c", questionId = "q_eco_2", label = "C", text = "Spindle-shaped", isCorrect = false),
                QuestionOptionEntity(id = "opt_eco_2_d", questionId = "q_eco_2", label = "D", text = "Horizontal", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_eco_3",
                conceptId = "c_ecological_pyramids",
                difficulty = "Medium",
                prompt = "According to Lindeman's 10% law, if 10,000 J of net energy is available at the primary producer level, how much reaches the secondary consumer level?",
                explanation = "Producers (10,000 J) -> Primary Consumers (1,000 J) -> Secondary Consumers (100 J).",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_eco_3_a", questionId = "q_eco_3", label = "A", text = "100 Joules", isCorrect = true),
                QuestionOptionEntity(id = "opt_eco_3_b", questionId = "q_eco_3", label = "B", text = "1,000 Joules", isCorrect = false),
                QuestionOptionEntity(id = "opt_eco_3_c", questionId = "q_eco_3", label = "C", text = "10 Joules", isCorrect = false),
                QuestionOptionEntity(id = "opt_eco_3_d", questionId = "q_eco_3", label = "D", text = "1 Joule", isCorrect = false)
            )
        )
    ) + BiotechPilotData.getBiotechQuestions() + Batch1ExpansionData.getBatch1Questions() + Batch2ExpansionContents.getBatch2Questions() + BenchmarkChapterData.getBenchmarkQuestions() + HumanHealthChapterData.getHumanHealthQuestions() + ExcretionChapterData.getExcretionQuestions() + MicrobesChapterData.getMicrobesQuestions() + AnatomyChapterData.getAnatomyQuestions() + BiomoleculesChapterData.getBiomoleculesQuestions() + BreathingChapterData.getBreathingQuestions() + PlantKingdomChapterData.getPlantKingdomQuestions() + ReproductiveHealthChapterData.getReproductiveHealthQuestions() + CellCycleChapterData.getCellCycleQuestions() + AnimalKingdomChapterData.getAnimalKingdomQuestions() + MorphologyChapterData.getMorphologyQuestions() + LocomotionChapterData.getLocomotionQuestions() + ChemicalCoordinationChapterData.getChemicalCoordinationQuestions() + LivingWorldChapterData.getLivingWorldQuestions() + BiologicalClassificationChapterData.getBiologicalClassificationQuestions() + StructuralOrganisationChapterData.getStructuralOrganisationQuestions() + PlantGrowthChapterData.getPlantGrowthQuestions()

    fun getPilotQuestions(): List<QuestionEntity> = getInitialQuestions().map { it.first }
    fun getPilotOptions(): List<QuestionOptionEntity> = getInitialQuestions().flatMap { it.second }

    fun getAllCurriculumChapters(): List<ChapterEntity> =
        CurriculumData.getAllCurriculumChapters(SUBJECT_BIOLOGY.id)

    fun getPilotDependencies(): List<com.example.data.model.ConceptDependencyEntity> =
        BiotechPilotData.getBiotechDependencies() + Batch1ExpansionData.getBatch1Dependencies() + Batch2ExpansionData.getBatch2Dependencies() + BenchmarkChapterData.getBenchmarkDependencies() + HumanHealthChapterData.getHumanHealthDependencies() + ExcretionChapterData.getExcretionDependencies() + MicrobesChapterData.getMicrobesDependencies() + AnatomyChapterData.getAnatomyDependencies() + BiomoleculesChapterData.getBiomoleculesDependencies() + BreathingChapterData.getBreathingDependencies() + PlantKingdomChapterData.getPlantKingdomDependencies() + ReproductiveHealthChapterData.getReproductiveHealthDependencies() + CellCycleChapterData.getCellCycleDependencies() + AnimalKingdomChapterData.getAnimalKingdomDependencies() + MorphologyChapterData.getMorphologyDependencies() + LocomotionChapterData.getLocomotionDependencies() + ChemicalCoordinationChapterData.getChemicalCoordinationDependencies() + LivingWorldChapterData.getLivingWorldDependencies() + BiologicalClassificationChapterData.getBiologicalClassificationDependencies() + StructuralOrganisationChapterData.getStructuralOrganisationDependencies() + PlantGrowthChapterData.getPlantGrowthDependencies()

    fun getPilotNcertFacts(): List<com.example.data.model.NcertFactEntity> =
        BiotechPilotData.getBiotechNcertFacts() + Batch1ExpansionData.getBatch1NcertFacts() + Batch2ExpansionData.getBatch2NcertFacts() + BenchmarkChapterData.getBenchmarkNcertFacts() + HumanHealthChapterData.getHumanHealthNcertFacts() + ExcretionChapterData.getExcretionNcertFacts() + MicrobesChapterData.getMicrobesNcertFacts() + AnatomyChapterData.getAnatomyNcertFacts() + BiomoleculesChapterData.getBiomoleculesNcertFacts() + BreathingChapterData.getBreathingNcertFacts() + PlantKingdomChapterData.getPlantKingdomNcertFacts() + ReproductiveHealthChapterData.getReproductiveHealthNcertFacts() + CellCycleChapterData.getCellCycleNcertFacts() + AnimalKingdomChapterData.getAnimalKingdomNcertFacts() + MorphologyChapterData.getMorphologyNcertFacts() + LocomotionChapterData.getLocomotionNcertFacts() + ChemicalCoordinationChapterData.getChemicalCoordinationNcertFacts() + LivingWorldChapterData.getLivingWorldNcertFacts() + BiologicalClassificationChapterData.getBiologicalClassificationNcertFacts() + StructuralOrganisationChapterData.getStructuralOrganisationNcertFacts() + PlantGrowthChapterData.getPlantGrowthNcertFacts()

    fun getPilotQueueItems(): List<com.example.data.model.ContentQueueItemEntity> =
        BiotechPilotData.getBiotechQueueItems() + Batch1ExpansionData.getBatch1QueueItems() + Batch2ExpansionData.getBatch2QueueItems()

    fun getPilotPyqMappings(): List<com.example.data.model.PyqMappingEntity> =
        BiotechPilotData.getBiotechPyqMappings() + Batch1ExpansionData.getBatch1PyqMappings() + Batch2ExpansionData.getBatch2PyqMappings() + BenchmarkChapterData.getBenchmarkPyqMappings() + HumanHealthChapterData.getHumanHealthPyqMappings() + ExcretionChapterData.getExcretionPyqMappings() + MicrobesChapterData.getMicrobesPyqMappings() + AnatomyChapterData.getAnatomyPyqMappings() + BiomoleculesChapterData.getBiomoleculesPyqMappings() + BreathingChapterData.getBreathingPyqMappings() + PlantKingdomChapterData.getPlantKingdomPyqMappings() + ReproductiveHealthChapterData.getReproductiveHealthPyqMappings() + CellCycleChapterData.getCellCyclePyqMappings() + AnimalKingdomChapterData.getAnimalKingdomPyqMappings() + MorphologyChapterData.getMorphologyPyqMappings() + LocomotionChapterData.getLocomotionPyqMappings() + ChemicalCoordinationChapterData.getChemicalCoordinationPyqMappings() + LivingWorldChapterData.getLivingWorldPyqMappings() + BiologicalClassificationChapterData.getBiologicalClassificationPyqMappings() + StructuralOrganisationChapterData.getStructuralOrganisationPyqMappings() + PlantGrowthChapterData.getPlantGrowthPyqMappings()
}


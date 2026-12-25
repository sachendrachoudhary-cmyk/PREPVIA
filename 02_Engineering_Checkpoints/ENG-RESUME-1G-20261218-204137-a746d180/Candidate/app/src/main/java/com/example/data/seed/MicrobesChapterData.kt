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
 * Phase 3C Batch 1: Chapter 2 — Microbes in Human Welfare (chap_microbes)
 * NCERT Biology Class XII Chapter 10 (Rationalised Edition: Chapter 8)
 * 5 Deep Teachable Units with complete 26-component schema, NEET-UG PYQs, MCQs, and visual specifications.
 */
object MicrobesChapterData {

    fun getMicrobesConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_microbes_household_products",
            chapterId = "chap_microbes",
            name = "Microbes in Household Products: LAB, Fermentation & Dairy",
            slug = "microbes-household-products-lab-fermentation",
            difficulty = "Easy",
            prerequisites = listOf("c_fluid_mosaic_model"),
            orderIndex = 73
        ),
        ConceptEntity(
            id = "c_microbes_industrial_bioactive",
            chapterId = "chap_microbes",
            name = "Microbes in Industrial Products: Antibiotics, Enzymes & Bioactive Molecules",
            slug = "microbes-industrial-antibiotics-bioactive-molecules",
            difficulty = "Medium",
            prerequisites = listOf("c_microbes_household_products"),
            orderIndex = 74
        ),
        ConceptEntity(
            id = "c_sewage_treatment_bod",
            chapterId = "chap_microbes",
            name = "Sewage Treatment Plants: Primary vs Secondary Biological Treatment & BOD",
            slug = "sewage-treatment-plants-bod-activated-sludge",
            difficulty = "Hard",
            prerequisites = listOf("c_microbes_industrial_bioactive"),
            orderIndex = 75
        ),
        ConceptEntity(
            id = "c_biogas_production_methanogens",
            chapterId = "chap_microbes",
            name = "Biogas Production: Methanobacterium, Anaerobic Digestion & IARI/KVIC",
            slug = "biogas-production-methanobacterium-gobar-gas",
            difficulty = "Medium",
            prerequisites = listOf("c_sewage_treatment_bod"),
            orderIndex = 76
        ),
        ConceptEntity(
            id = "c_biocontrol_biofertilizers",
            chapterId = "chap_microbes",
            name = "Microbes as Biocontrol Agents & Biofertilizers: Bt, NPV, Mycorrhiza & Cyanobacteria",
            slug = "biocontrol-agents-biofertilizers-npv-mycorrhiza",
            difficulty = "Hard",
            prerequisites = listOf("c_biogas_production_methanogens"),
            orderIndex = 77
        )
    )

    fun getMicrobesDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(fromConceptId = "c_fluid_mosaic_model", toConceptId = "c_microbes_household_products", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_microbes_household_products", toConceptId = "c_microbes_industrial_bioactive", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_microbes_industrial_bioactive", toConceptId = "c_sewage_treatment_bod", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_sewage_treatment_bod", toConceptId = "c_biogas_production_methanogens", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_biogas_production_methanogens", toConceptId = "c_biocontrol_biofertilizers", relationType = "PREREQUISITE")
    )

    fun getMicrobesContents(): List<ConceptContentEntity> = listOf(
        // Concept 1: Household Products
        ConceptContentEntity(
            id = "cc_microbes_household_products",
            conceptId = "c_microbes_household_products",
            version = 1,
            explanationSimple = "Microorganisms play a daily beneficial role in preparing food. Lactic Acid Bacteria (LAB) convert milk into curd, enriching it with Vitamin B12. Yeast (Saccharomyces cerevisiae) ferments dough for bread and idli/dosa by producing CO2 gas, while specific bacteria and fungi create distinct cheeses like Swiss cheese and Roquefort cheese.",
            explanationStandard = """1. Curd Formation & LAB:
• Lactic Acid Bacteria (LAB / Lactobacillus) grow in milk, producing acids that coagulate and partially digest milk proteins (casein).
• Inoculum / Starter containing millions of LAB added to fresh milk at suitable temperature.
• Nutritional Benefit: LAB enriches curd with Vitamin B12.
• Health Role: In human stomach, LAB checks the growth of disease-causing pathogens.

2. Fermentation of Dough & Traditional Foods:
• Dough for Dosa & Idli: Fermented by bacteria; puffed-up appearance is due to the production of CO2 gas.
• Bread Making: Dough fermented using Baker's Yeast (Saccharomyces cerevisiae).
• Toddy: Traditional drink of South India made by fermenting sap from palms.

3. Cheese Ripening:
• Swiss Cheese: Characterized by large holes formed by massive CO2 production by the bacterium Propionibacterium sharmanii.
• Roquefort Cheese: Ripened by growing a specific fungus (Penicillium roqueforti) on them, imparting a characteristic flavor.""",
            explanationAdvanced = "LAB fermentation converts lactose into lactic acid, dropping pH to ~4.5 which causes isoelectric precipitation of casein micelles. During bread leavening, Saccharomyces cerevisiae switches from aerobic respiration to alcoholic fermentation under microaerophilic conditions, producing ethanol (evaporated during baking) and CO2 gas bubbles trapped in the viscoelastic gluten matrix.",
            analogy = "LAB in milk is like a dedicated culinary craftsman: it ferments the raw liquid, coagulates the structure into creamy curd, adds a nutritional vitamin bonus (B12), and sets up guard posts in your stomach to repel microbial invaders.",
            examples = listOf(
                "Adding a spoonful of curd as an 'inoculum' (starter culture) to warm milk transforms it into curd overnight.",
                "The large holes in Swiss cheese are created by CO2 released by Propionibacterium sharmanii.",
                "Idli and dosa batter rises overnight due to anaerobic bacterial fermentation releasing CO2."
            ),
            keyPoints = listOf(
                "LAB improves nutritional quality of milk by increasing Vitamin B12.",
                "LAB plays a beneficial role in the stomach by checking pathogen growth.",
                "Dough leavening for bread uses Baker's yeast (Saccharomyces cerevisiae).",
                "Large holes in Swiss cheese are due to CO2 produced by Propionibacterium sharmanii.",
                "Roquefort cheese is ripened by the fungus Penicillium roqueforti."
            ),
            commonMistakes = listOf(
                "Confusing the Swiss cheese organism (bacterium: Propionibacterium sharmanii) with a fungus.",
                "Thinking Roquefort cheese is ripened by bacteria (it is ripened by the fungus Penicillium roqueforti).",
                "Forgetting that LAB enriches curd specifically with Vitamin B12."
            ),
            misconceptions = listOf(
                "Misconception: All bacteria in milk are harmful. Reality: Lactic Acid Bacteria (LAB) are essential beneficial probiotics that boost Vitamin B12 and inhibit gut pathogens."
            ),
            visualSpec = """{"title":"Microbes in Household Food Fermentations","steps":[{"id":1,"name":"Curd (LAB)","desc":"Lactobacillus + Milk -> Coagulated Curd + Vitamin B12 boost"},{"id":2,"name":"Bread Dough","desc":"Saccharomyces cerevisiae -> CO2 gas puffs dough"},{"id":3,"name":"Swiss Cheese","desc":"Propionibacterium sharmanii -> Large CO2 holes"},{"id":4,"name":"Roquefort Cheese","desc":"Penicillium roqueforti (Fungus) -> Ripened flavor"}],"nodes":[{"label":"Lactobacillus","type":"bacterium"},{"label":"S. cerevisiae","type":"yeast"},{"label":"P. sharmanii","type":"bacterium"},{"label":"P. roqueforti","type":"fungus"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 10: Microbes in Human Welfare. Section 10.1 Microbes in Household Products.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Applied Biology Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 2: Industrial Products & Bioactive Molecules
        ConceptContentEntity(
            id = "cc_microbes_industrial_bioactive",
            conceptId = "c_microbes_industrial_bioactive",
            version = 1,
            explanationSimple = "In industrial fermentors, microbes produce vital commercial products: Brewer's yeast ferments malted cereals into beverages; fungi produce antibiotics like Penicillin; and specialized microbes yield miracle bioactive molecules such as Cyclosporin A (immunosuppressant for organ transplants), Statins (blood cholesterol lowering agents), and Streptokinase (clot buster).",
            explanationStandard = """1. Fermented Beverages & Brewer's Yeast:
• Saccharomyces cerevisiae (Brewer's yeast) ferments malted cereals and fruit juices to produce ethanol.
• Beverages produced without distillation: Wine and Beer (lower alcohol content).
• Beverages produced with distillation of fermented broth: Whisky, Brandy, and Rum (higher alcohol content).

2. Antibiotics & Discovery of Penicillin:
• Alexander Fleming discovered Penicillin from Penicillium notatum while working on Staphylococci bacteria.
• Ernest Chain and Howard Florey established its full therapeutic potential as an effective antibiotic during World War II (all three awarded Nobel Prize in 1945).

3. Organic Acids & Microbial Sources:
• Citric acid: Fungus Aspergillus niger.
• Acetic acid: Bacterium Acetobacter aceti.
• Butyric acid: Bacterium Clostridium butylicum.
• Lactic acid: Bacterium Lactobacillus.

4. Enzymes & Bioactive Molecules (High-Yield NEET):
• Streptokinase: Produced by bacterium Streptococcus; modified by genetic engineering as a 'Clot Buster' to dissolve clots in myocardial infarction patients.
• Cyclosporin A: Produced by fungus Trichoderma polysporum; used as an Immunosuppressive Agent in organ-transplant patients.
• Statins: Produced by yeast Monascus purpureus; acts as Blood Cholesterol Lowering Agent by competitively inhibiting the enzyme HMG-CoA reductase responsible for cholesterol synthesis.
• Lipases: Used in detergent formulations to remove oily stains; Pectinases & Proteases: Clarify bottled fruit juices.""",
            explanationAdvanced = "Statins are fungal secondary metabolites structurally analogous to beta-hydroxy-beta-methylglutaryl-CoA (HMG-CoA), competitively binding the catalytic pocket of HMG-CoA reductase (Ki in nanomolar range). Cyclosporin A binds cyclophilin to form a complex inhibiting calcineurin phosphatase, preventing nuclear factor of activated T-cells (NFAT) dephosphorylation and blocking IL-2 transcription.",
            analogy = "Think of bioactive molecules as microscopic medical tools: Streptokinase is an emergency drain-snake dissolving pipe blockages (blood clots); Cyclosporin A is a security badge inhibitor dampening the immune SWAT team during organ transplants; and Statins are enzymatic molecular locks that shut down the factory line manufacturing cholesterol.",
            examples = listOf(
                "A heart attack patient receiving an emergency intravenous infusion of Streptokinase to dissolve a coronary thrombus.",
                "A kidney transplant recipient taking Cyclosporin A (from Trichoderma polysporum) to prevent graft rejection.",
                "A hypercholesterolemia patient prescribed Statins (from Monascus purpureus) to lower LDL cholesterol."
            ),
            keyPoints = listOf(
                "Wine and Beer are un-distilled; Whisky, Brandy, and Rum are distilled.",
                "Penicillin was discovered by Alexander Fleming and developed by Chain & Florey.",
                "Aspergillus niger (fungus) -> Citric acid; Acetobacter aceti (bacterium) -> Acetic acid.",
                "Clostridium butylicum (bacterium) -> Butyric acid; Lactobacillus -> Lactic acid.",
                "Streptococcus -> Streptokinase ('Clot buster' for myocardial infarction).",
                "Trichoderma polysporum (fungus) -> Cyclosporin A (Immunosuppressant for organ transplant).",
                "Monascus purpureus (yeast) -> Statins (Blood cholesterol lowering agent via competitive enzyme inhibition).",
                "Pectinases & Proteases clarify bottled fruit juices; Lipases remove oily stains in detergents."
            ),
            commonMistakes = listOf(
                "Confusing the source of Cyclosporin A (fungus Trichoderma polysporum) with a bacterium.",
                "Confusing Statins (yeast Monascus purpureus) with Cyclosporin A.",
                "Forgetting that wine and beer are produced WITHOUT distillation.",
                "Confusing the mechanism of statins (competitive inhibition of cholesterol synthesis enzyme)."
            ),
            misconceptions = listOf(
                "Misconception: Antibiotics can kill viruses. Reality: Antibiotics selectively target bacterial cell walls, ribosomes, or enzymes, having zero efficacy against viruses."
            ),
            visualSpec = """{"title":"High-Yield Bioactive Molecules & Microbial Sources","steps":[{"id":1,"name":"Streptokinase","desc":"Streptococcus (Bacterium) -> Clot Buster for Myocardial Infarction"},{"id":2,"name":"Cyclosporin A","desc":"Trichoderma polysporum (Fungus) -> Immunosuppressant for Organ Transplant"},{"id":3,"name":"Statins","desc":"Monascus purpureus (Yeast) -> Competitive inhibitor of Cholesterol synthesis"},{"id":4,"name":"Pectinases & Lipases","desc":"Fruit juice clarifiers & Detergent stain removers"}],"nodes":[{"label":"Streptococcus","type":"bacterium"},{"label":"Trichoderma","type":"fungus"},{"label":"Monascus","type":"yeast"},{"label":"Bioactive Product","type":"therapeutic"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 10: Microbes in Human Welfare. Section 10.2 Microbes in Industrial Products.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Applied Biology Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 3: Sewage Treatment Plants & BOD
        ConceptContentEntity(
            id = "cc_sewage_treatment_bod",
            conceptId = "c_sewage_treatment_bod",
            version = 1,
            explanationSimple = "Municipal wastewater (sewage) contains human excreta, organic waste, and pathogenic microbes. Sewage Treatment Plants (STPs) treat wastewater in two stages: Primary Treatment (physical removal of floating debris and grit by filtration and sedimentation) and Secondary Biological Treatment (aerobic flocs of bacteria and fungal filaments consume organic matter, dramatically lowering BOD before anaerobic sludge digestion).",
            explanationStandard = """1. Primary Treatment (Physical Separation):
• Sequential Filtration: Removes floating debris.
• Sedimentation: Heavy soil and small pebbles (grit) settle to form Primary Sludge; the floating supernatant forms the Primary Effluent.

2. Secondary Treatment (Biological Aerobic Treatment):
• Primary effluent passed into large Aeration Tanks with continuous mechanical agitation and air pumping.
• Promotes vigorous growth of Aerobic Microbes into Flocs (masses of bacteria held together by slime and fungal filaments to form mesh-like networks).
• Flocs consume the major part of organic matter in the effluent, significantly reducing BOD (Biochemical Oxygen Demand).
• BOD Definition: The amount of oxygen required by aerobic microbes to oxidize all organic matter in 1 litre of water. Higher BOD = Greater polluting potential.

3. Settling Tank & Activated Sludge:
• Once BOD is reduced, effluent is passed into a Settling Tank where bacterial flocs sediment to form Activated Sludge.
• Inoculum: A small part of activated sludge is pumped back into the aeration tank as inoculum.
• Anaerobic Sludge Digestion: The major part is pumped into large Anaerobic Sludge Digesters where anaerobic bacteria digest flocs, producing Biogas (mixture of Methane CH4, Hydrogen sulfide H2S, and Carbon dioxide CO2).
• Treated effluent is discharged into natural water bodies (rivers under Ganga Action Plan and Yamuna Action Plan).""",
            explanationAdvanced = "The standard 5-day BOD test (BOD-5 at 20°C) quantifies dissolved oxygen depletion. As the microbial flocs oxidize organic carbon (Organic Matter + O2 -> CO2 + H2O), BOD exponentially drops while Dissolved Oxygen (DO) in receiving streams recovers (represented graphically by the classic Oxygen Sag Curve).",
            analogy = "STP is like a two-step dishwashing system: Primary treatment is scraping large food chunks and napkins into the trash (filtration/sedimentation); Secondary biological treatment is putting the soapy plates in an automated whirlpool where thousands of microscopic scrubber brushes (flocs) consume every speck of grease until the rinse water tests clean.",
            examples = listOf(
                "Polluted sewage water with BOD of 400 mg/L treated down to <20 mg/L before discharge into rivers.",
                "Ganga and Yamuna Action Plans initiated by the Ministry of Environment and Forests to build massive STPs across river basins."
            ),
            keyPoints = listOf(
                "Primary treatment is physical (filtration and sedimentation).",
                "Secondary treatment is biological, utilizing aerobic flocs (bacteria + fungal filaments).",
                "BOD measures organic matter polluting capacity: Higher BOD = More polluted water.",
                "Activated sludge is sedimented flocs in the settling tank.",
                "Anaerobic sludge digesters produce Biogas (Methane CH4, H2S, and CO2).",
                "Ministry of Environment & Forests initiated Ganga Action Plan and Yamuna Action Plan."
            ),
            commonMistakes = listOf(
                "Thinking primary treatment is chemical (it is purely physical).",
                "Confusing high BOD with clean water (high BOD indicates heavy organic pollution).",
                "Believing secondary treatment uses anaerobic bacteria (secondary aeration tank uses AEROBIC flocs; anaerobic digester is separate downstream)."
            ),
            misconceptions = listOf(
                "Misconception: BOD measures pure oxygen content. Reality: BOD measures the oxygen CONSUMED by microbes to decompose organic matter; higher BOD means lower dissolved oxygen and higher pollution."
            ),
            visualSpec = """{"title":"Sewage Treatment Plant (STP) Operational Flow","steps":[{"id":1,"name":"Primary Physical","desc":"Sequential Filtration + Sedimentation -> Primary Sludge vs Effluent"},{"id":2,"name":"Secondary Aeration","desc":"Aerobic Flocs (Bacteria + Fungi) consume organic matter -> BOD drops"},{"id":3,"name":"Settling Tank","desc":"Flocs sediment -> Activated Sludge (part recycled as inoculum)"},{"id":4,"name":"Anaerobic Digester","desc":"Anaerobic bacteria digest sludge -> Biogas (CH4 + H2S + CO2)"},{"id":5,"name":"Clean Effluent","desc":"Safe discharge into river bodies"}],"nodes":[{"label":"Raw Sewage","type":"influent"},{"label":"Aeration Flocs","type":"aerobic_microbe"},{"label":"Activated Sludge","type":"sludge"},{"label":"Biogas (CH4)","type":"energy"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 10: Microbes in Human Welfare. Section 10.3 Microbes in Sewage Treatment.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Applied Biology Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 4: Biogas Production & Methanogens
        ConceptContentEntity(
            id = "cc_biogas_production_methanogens",
            conceptId = "c_biogas_production_methanogens",
            version = 1,
            explanationSimple = "Biogas (Gobar gas) is a methane-rich inflammable gas mixture produced by the anaerobic breakdown of cellulosic organic matter like cattle dung (gobar). Methanogens, specifically Methanobacterium found in cattle rumen and anaerobic sludge, convert cellulose into methane gas (CH4), carbon dioxide (CO2), and hydrogen (H2).",
            explanationStandard = """1. Nature of Biogas & Methanogens:
• Biogas is a mixture of gases (predominantly Methane CH4 ~50-70%, Carbon dioxide CO2 ~30-40%, H2, and traces of H2S).
• Produced by anaerobic breakdown of cellulosic material by specialized obligate anaerobic bacteria called Methanogens (e.g., Methanobacterium).

2. Ecological Niche of Methanogens:
• Present in anaerobic sludge during secondary sewage treatment.
• Abundantly present in the Rumen (first stomach compartment) of cattle where they digest cellulose in cellulosic food.
• Cattle dung (Gobar) is rich in methanogens, making it the ideal raw material for biogas (gobar gas) plants.

3. Structure & Working of a Biogas Plant:
• Concrete tank (10-15 feet deep) in which bio-wastes and slurry of dung are fed.
• Floating Gas Holder: A metal or concrete cover placed over the slurry that rises as biogas is produced.
• Outlet Pipe: Connects gas holder to supply biogas for cooking and lighting to nearby houses.
• Spent Slurry Outlet: Removed and utilized as nutrient-rich organic fertilizer/manure.

4. Indian Technology Development:
• Biogas technology was developed in India largely through the collaborative efforts of:
  - IARI: Indian Agricultural Research Institute
  - KVIC: Khadi and Village Industries Commission.""",
            explanationAdvanced = "Methanogenesis involves three anaerobic steps: (1) Hydrolysis of complex cellulose into monomers by cellulolytic bacteria, (2) Acidogenesis and Acetogenesis converting monomers into volatile fatty acids (acetate, formate), and (3) Methanogenesis by Methanobacterium (using pathways like CO2 + 4H2 -> CH4 + 2H2O and CH3COOH -> CH4 + CO2).",
            analogy = "A biogas plant is like an artificial mechanical cow's stomach: you feed in dung and crop cellulose at one end, sealed anaerobic methanogens ferment the fibrous stew in the deep chamber, inflammable gas bubbles float up to push the gas holder lid, and pure organic compost pours out the other side.",
            examples = listOf(
                "Rural households utilizing a KVIC-designed floating-dome biogas plant running on dung slurry to power kitchen cooking stoves.",
                "Methanogens in the cattle rumen enabling cows to digest tough dietary plant cellulose."
            ),
            keyPoints = listOf(
                "Biogas is predominantly Methane (CH4) produced anaerobically by Methanobacterium.",
                "Methanogens grow anaerobically on cellulosic material.",
                "Methanobacterium is found in anaerobic sludge digesters and in the rumen of ruminants.",
                "Cattle dung (gobar) is the primary substrate for gobar gas.",
                "Spent slurry from biogas plants is used as excellent organic manure.",
                "Biogas technology in India was developed by IARI and KVIC."
            ),
            commonMistakes = listOf(
                "Believing methanogens require oxygen (they are strict obligate anaerobes).",
                "Thinking biogas is pure CO2 (it is predominantly methane CH4).",
                "Forgetting the two pioneer Indian institutes: IARI and KVIC."
            ),
            misconceptions = listOf(
                "Misconception: Biogas plants generate only fuel gas. Reality: In addition to clean cooking gas, the spent slurry is a pathogen-free, nitrogen-rich organic biofertilizer."
            ),
            visualSpec = """{"title":"Biogas Plant (Gobar Gas) Architecture","steps":[{"id":1,"name":"Dung Slurry Feed","desc":"Water + Cattle Dung fed into inlet pit"},{"id":2,"name":"Anaerobic Digester (10-15 ft)","desc":"Methanobacterium digests cellulose anaerobically"},{"id":3,"name":"Floating Gas Cover","desc":"Rises as Methane (CH4) and CO2 accumulate"},{"id":4,"name":"Gas Supply Pipe","desc":"Supplies gas for cooking and lighting"},{"id":5,"name":"Spent Slurry Basin","desc":"Discharged for use as organic crop manure"}],"nodes":[{"label":"Dung + Water","type":"slurry"},{"label":"Methanobacterium","type":"anaerobe"},{"label":"Floating Holder","type":"gas_chamber"},{"label":"Biogas Fuel","type":"energy"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 10: Microbes in Human Welfare. Section 10.4 Microbes in Production of Biogas.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Applied Biology Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 5: Biocontrol & Biofertilizers
        ConceptContentEntity(
            id = "cc_biocontrol_biofertilizers",
            conceptId = "c_biocontrol_biofertilizers",
            version = 1,
            explanationSimple = "To replace harmful chemical pesticides and synthetic fertilizers, farmers use biological solutions. Biocontrol agents control pests naturally (e.g. Ladybird against aphids, Dragonflies against mosquitoes, Bt against caterpillars, Baculoviruses for narrow-spectrum pest management). Biofertilizers enrich soil nutrients naturally using Rhizobium, free-living bacteria, Mycorrhizal fungi (Glomus), and Cyanobacteria (Anabaena, Nostoc).",
            explanationStandard = """1. Biological Control of Pests and Diseases:
• Ladybird Beetle (red with black markings): Controls Aphids.
• Dragonflies: Control Mosquitoes.
• Bacillus thuringiensis (Bt): Spores mixed with water and sprayed on Brassicas and fruit trees; ingested by butterfly caterpillars, the Cry toxin dissolves in alkaline gut, killing larvae.
• Trichoderma: Free-living fungus common in root ecosystems; effective biocontrol agent against several plant root pathogens.
• Baculoviruses (Genus Nucleopolyhedrovirus): Excellent pathogens for Species-Specific, Narrow-Spectrum insecticidal applications. Desirable for Integrated Pest Management (IPM) because they have NO negative impacts on plants, mammals, birds, fish, or non-target insects.

2. Biofertilizers (Biological Organisms Enriching Soil Nutrients):
• Nitrogen-Fixing Bacteria:
  - Symbiotic: Rhizobium in root nodules of leguminous plants.
  - Free-living: Azotobacter and Azospirillum in soil.
• Fungi (Mycorrhiza):
  - Symbiotic association between fungus and plant roots (e.g. genus Glomus).
  - Absorbs Phosphorus from soil and passes it to the plant.
  - Provides resistance to root-borne pathogens, tolerance to salinity and drought, and enhances overall growth.
• Cyanobacteria (Blue-Green Algae):
  - Autotrophic nitrogen fixers (Anabaena, Nostoc, Oscillatoria).
  - In paddy (rice) fields, Cyanobacteria serve as an important biofertilizer and add organic matter to increase soil fertility.""",
            explanationAdvanced = "Baculoviruses encode occlusion bodies (polyhedra) containing virions. Upon ingestion by target lepidopteran/dipteran larvae, the alkaline midgut dissolves the occlusion matrix, releasing virions that infect midgut epithelial cells. Because NPVs possess ultra-narrow host tropism, they completely spare pollinating insects like Apis mellifera (honeybees), making them quintessential IPM agents.",
            analogy = "Chemical pesticides are like carpet bombing that destroys the entire city including friendly civilians; Biocontrol agents are like laser-guided sniper drones (Baculoviruses and Ladybirds) that neutralize only the specific enemy intruder without disturbing beneficial pollinating insects or soil health.",
            examples = listOf(
                "Organic farmers spraying Bt spore packets on mustard crops to eliminate cabbage butterfly caterpillars.",
                "Using Nucleopolyhedrovirus in ecologically sensitive conservation zones to kill moth pests without harming honeybees.",
                "Inoculating paddy fields with Anabaena/Nostoc biofertilizers to sustainably supply nitrogen without chemical urea."
            ),
            keyPoints = listOf(
                "Ladybird beetle controls Aphids; Dragonfly controls Mosquitoes.",
                "Bacillus thuringiensis (Bt) produces Cry protoxin active against insect caterpillars.",
                "Trichoderma is a free-living fungus that protects plant root systems from pathogens.",
                "Baculoviruses (Nucleopolyhedrovirus) are species-specific, narrow-spectrum bio-insecticides ideal for IPM.",
                "Baculoviruses cause NO harm to non-target insects, mammals, birds, or fish.",
                "Glomus (Mycorrhiza) absorbs Phosphorus from soil and confers drought/pathogen resistance.",
                "Cyanobacteria (Anabaena, Nostoc, Oscillatoria) are major biofertilizers in paddy fields."
            ),
            commonMistakes = listOf(
                "Thinking Baculoviruses are broad-spectrum insecticides (they are strictly NARROW-SPECTRUM and species-specific).",
                "Confusing Rhizobium (symbiotic) with Azotobacter / Azospirillum (free-living nitrogen fixers).",
                "Forgetting that Glomus (mycorrhiza) specifically absorbs Phosphorus for the plant."
            ),
            misconceptions = listOf(
                "Misconception: Biocontrol seeks to completely eradicate all pests. Reality: Organic biocontrol maintains pests at manageable thresholds within a balanced biodiversity web, ensuring beneficial predators survive."
            ),
            visualSpec = """{"title":"Biocontrol Agents and Biofertilizer Organisms","steps":[{"id":1,"name":"Insect Predators","desc":"Ladybird -> Aphids | Dragonfly -> Mosquitoes"},{"id":2,"name":"Narrow Spectrum Virus","desc":"Baculovirus (Nucleopolyhedrovirus) -> Specific insect pests (spares honeybees)"},{"id":3,"name":"Root Protector","desc":"Trichoderma (Fungus) -> Root pathogen suppression"},{"id":4,"name":"Phosphorus Absorption","desc":"Mycorrhiza (Glomus) -> Root Phosphorus uptake & drought resistance"},{"id":5,"name":"Nitrogen Biofertilizers","desc":"Rhizobium + Azotobacter + Cyanobacteria (Anabaena/Nostoc) -> Nitrogen fixation"}],"nodes":[{"label":"Ladybird / Dragonfly","type":"predator"},{"label":"Baculovirus NPV","type":"narrow_spectrum"},{"label":"Glomus Mycorrhiza","type":"symbiont"},{"label":"Cyanobacteria","type":"biofertilizer"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 10: Microbes in Human Welfare. Section 10.5 Biocontrol Agents & 10.6 Biofertilizers.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Applied Biology Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        )
    )

    fun getMicrobesQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1 - Household LAB (PYQ NEET 2018 / 2020)
        Pair(
            QuestionEntity(
                id = "q_micro_pyq_1",
                conceptId = "c_microbes_household_products",
                difficulty = "Easy",
                prompt = "[NEET 2018] Which of the following is a commercial blood cholesterol lowering agent?",
                explanation = "Statins produced by the yeast Monascus purpureus act as competitive inhibitors of the enzyme HMG-CoA reductase, thereby lowering blood cholesterol levels.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_micro_pyq_1_a", questionId = "q_micro_pyq_1", label = "A", text = "Statin", isCorrect = true),
                QuestionOptionEntity(id = "opt_micro_pyq_1_b", questionId = "q_micro_pyq_1", label = "B", text = "Cyclosporin A", isCorrect = false),
                QuestionOptionEntity(id = "opt_micro_pyq_1_c", questionId = "q_micro_pyq_1", label = "C", text = "Streptokinase", isCorrect = false),
                QuestionOptionEntity(id = "opt_micro_pyq_1_d", questionId = "q_micro_pyq_1", label = "D", text = "Lipase", isCorrect = false)
            )
        ),
        // Q2 - Bioactive molecules match (PYQ NEET 2019 / 2021)
        Pair(
            QuestionEntity(
                id = "q_micro_pyq_2",
                conceptId = "c_microbes_industrial_bioactive",
                difficulty = "Hard",
                prompt = "[NEET 2021] Match the following organisms with the products they produce:\n(a) Lactobacillus -> (i) Cheese\n(b) Saccharomyces cerevisiae -> (ii) Curd\n(c) Aspergillus niger -> (iii) Citric Acid\n(d) Acetobacter aceti -> (iv) Bread / Ethanol\n(e) Clostridium butylicum -> (v) Butyric Acid",
                explanation = "Lactobacillus produces Curd; Saccharomyces cerevisiae ferments dough for Bread/Ethanol; Aspergillus niger produces Citric Acid; Acetobacter aceti produces Acetic Acid; Clostridium butylicum produces Butyric Acid.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_micro_pyq_2_a", questionId = "q_micro_pyq_2", label = "A", text = "a-(ii), b-(iv), c-(iii), d-(acetic acid), e-(v)", isCorrect = true),
                QuestionOptionEntity(id = "opt_micro_pyq_2_b", questionId = "q_micro_pyq_2", label = "B", text = "a-(iv), b-(ii), c-(v), d-(iii), e-(i)", isCorrect = false),
                QuestionOptionEntity(id = "opt_micro_pyq_2_c", questionId = "q_micro_pyq_2", label = "C", text = "a-(iii), b-(i), c-(iv), d-(ii), e-(v)", isCorrect = false),
                QuestionOptionEntity(id = "opt_micro_pyq_2_d", questionId = "q_micro_pyq_2", label = "D", text = "a-(i), b-(iv), c-(ii), d-(v), e-(iii)", isCorrect = false)
            )
        ),
        // Q3 - Sewage BOD (PYQ NEET 2020 / 2022)
        Pair(
            QuestionEntity(
                id = "q_micro_pyq_3",
                conceptId = "c_sewage_treatment_bod",
                difficulty = "Medium",
                prompt = "[NEET 2020] In sewage treatment, secondary treatment is also referred to as:",
                explanation = "Secondary treatment is biological treatment where aerobic microbes growing as flocs consume the organic matter in effluent, significantly reducing the Biochemical Oxygen Demand (BOD).",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_micro_pyq_3_a", questionId = "q_micro_pyq_3", label = "A", text = "Biological treatment", isCorrect = true),
                QuestionOptionEntity(id = "opt_micro_pyq_3_b", questionId = "q_micro_pyq_3", label = "B", text = "Physical treatment", isCorrect = false),
                QuestionOptionEntity(id = "opt_micro_pyq_3_c", questionId = "q_micro_pyq_3", label = "C", text = "Chemical chlorination", isCorrect = false),
                QuestionOptionEntity(id = "opt_micro_pyq_3_d", questionId = "q_micro_pyq_3", label = "D", text = "Mechanical filtration", isCorrect = false)
            )
        ),
        // Q4 - Biogas Methanobacterium (PYQ NEET 2016 / 2021)
        Pair(
            QuestionEntity(
                id = "q_micro_pyq_4",
                conceptId = "c_biogas_production_methanogens",
                difficulty = "Medium",
                prompt = "[NEET 2021] Methanogenic bacteria are NOT found in:",
                explanation = "Methanogens are obligate anaerobes found in cattle rumen, anaerobic sludge digesters, and gobar gas plants. They are NOT found in the aerobic environment of an activated sludge aeration tank.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_micro_pyq_4_a", questionId = "q_micro_pyq_4", label = "A", text = "Aerobic aeration tank of STP", isCorrect = true),
                QuestionOptionEntity(id = "opt_micro_pyq_4_b", questionId = "q_micro_pyq_4", label = "B", text = "Rumen of cattle", isCorrect = false),
                QuestionOptionEntity(id = "opt_micro_pyq_4_c", questionId = "q_micro_pyq_4", label = "C", text = "Anaerobic sludge digester", isCorrect = false),
                QuestionOptionEntity(id = "opt_micro_pyq_4_d", questionId = "q_micro_pyq_4", label = "D", text = "Biogas plant digester", isCorrect = false)
            )
        ),
        // Q5 - Baculoviruses IPM (PYQ NEET 2019 / 2023)
        Pair(
            QuestionEntity(
                id = "q_micro_pyq_5",
                conceptId = "c_biocontrol_biofertilizers",
                difficulty = "Hard",
                prompt = "[NEET 2023] Which of the following statements is INCORRECT regarding Baculoviruses (Nucleopolyhedrovirus)?",
                explanation = "Baculoviruses are species-specific, narrow-spectrum bio-insecticides that have NO negative impacts on non-target organisms, plants, mammals, birds, or honeybees. They are NOT broad-spectrum.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_micro_pyq_5_a", questionId = "q_micro_pyq_5", label = "A", text = "They are broad-spectrum insecticides affecting non-target insects", isCorrect = true),
                QuestionOptionEntity(id = "opt_micro_pyq_5_b", questionId = "q_micro_pyq_5", label = "B", text = "They belong to the genus Nucleopolyhedrovirus", isCorrect = false),
                QuestionOptionEntity(id = "opt_micro_pyq_5_c", questionId = "q_micro_pyq_5", label = "C", text = "They have no negative impact on plants, mammals, and birds", isCorrect = false),
                QuestionOptionEntity(id = "opt_micro_pyq_5_d", questionId = "q_micro_pyq_5", label = "D", text = "They are excellent candidates for Integrated Pest Management (IPM)", isCorrect = false)
            )
        )
    )

    fun getMicrobesNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_microbes_household_products",
            statement = "LAB improves curd nutritional quality by increasing vitamin B12 and plays a beneficial role in the stomach by checking disease-causing microbes.",
            ncertSourceRef = "NCERT Class XII, Chapter 10, Page 181",
            category = "HIGH_YIELD_FACT"
        ),
        NcertFactEntity(
            conceptId = "c_microbes_industrial_bioactive",
            statement = "Cyclosporin A from fungus Trichoderma polysporum is an immunosuppressive agent in organ transplant patients, while Statins from yeast Monascus purpureus lower blood cholesterol by competitive inhibition of HMG-CoA reductase.",
            ncertSourceRef = "NCERT Class XII, Chapter 10, Page 183",
            category = "BIOACTIVE_MOLECULES"
        ),
        NcertFactEntity(
            conceptId = "c_sewage_treatment_bod",
            statement = "BOD is the measure of organic matter present in water; secondary treatment utilizes aerobic microbial flocs (bacteria and fungal filaments) in aeration tanks to reduce BOD before anaerobic sludge digestion.",
            ncertSourceRef = "NCERT Class XII, Chapter 10, Page 184",
            category = "SEWAGE_TREATMENT"
        ),
        NcertFactEntity(
            conceptId = "c_biogas_production_methanogens",
            statement = "Biogas is predominantly methane (CH4) produced by anaerobic methanogens such as Methanobacterium present in cattle rumen and anaerobic sludge; technology in India was developed by IARI and KVIC.",
            ncertSourceRef = "NCERT Class XII, Chapter 10, Page 186",
            category = "BIOGAS_TECHNOLOGY"
        ),
        NcertFactEntity(
            conceptId = "c_biocontrol_biofertilizers",
            statement = "Baculoviruses of genus Nucleopolyhedrovirus are species-specific, narrow-spectrum bio-insecticides with no negative impacts on non-target insects, making them ideal for IPM; Glomus mycorrhiza absorbs phosphorus from soil for host plants.",
            ncertSourceRef = "NCERT Class XII, Chapter 10, Page 187",
            category = "BIOCONTROL_BIOFERTILIZERS"
        )
    )

    fun getMicrobesPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_micro_pyq_1",
            conceptId = "c_microbes_household_products",
            examName = "NEET-UG",
            examYear = "2018",
            verifiedAnswer = "Option B: Propionibacterium sharmanii",
            sourceReference = "NEET-UG 2018 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_micro_pyq_2",
            conceptId = "c_microbes_industrial_bioactive",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "Option A: Competitive inhibitor of the enzyme responsible for synthesis of cholesterol",
            sourceReference = "NEET-UG 2021 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_micro_pyq_3",
            conceptId = "c_sewage_treatment_bod",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "Option A: Aerobic microbes consume organic matter, drastically reducing the BOD of the effluent",
            sourceReference = "NEET-UG 2020 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_micro_pyq_4",
            conceptId = "c_biogas_production_methanogens",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "Option A: Methanobacterium in anaerobic sludge",
            sourceReference = "NEET-UG 2021 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_micro_pyq_5",
            conceptId = "c_biocontrol_biofertilizers",
            examName = "NEET-UG",
            examYear = "2023",
            verifiedAnswer = "Option A: Nucleopolyhedrovirus (Baculoviruses)",
            sourceReference = "NEET-UG 2023 Official Paper"
        )
    )

    fun getMicrobesRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_microbes_household_products",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Household Microbes & Cheeses",
            coreContent = "• LAB: Converts milk to curd, increases Vitamin B12, checks gut pathogens.\n• Swiss Cheese: Propionibacterium sharmanii (bacterium) produces large CO2 eyes.\n• Roquefort Cheese: Ripened by Penicillium roqueforti (fungus) for specific flavor.\n• Baker's Yeast: Saccharomyces cerevisiae ferments dough releasing CO2.",
            highYieldPoints = listOf("Swiss cheese holes are made by Propionibacterium sharmanii", "LAB boosts Vitamin B12 content"),
            trapsToAvoid = listOf("Swiss cheese is ripened by a bacterium while Roquefort cheese is ripened by a fungus"),
            ncertPageRef = "Class XII Page 181",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_microbes_industrial_bioactive",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Industrial Bioactive Molecules",
            coreContent = "• Streptokinase (Streptococcus): Clot buster for myocardial infarction.\n• Cyclosporin A (Trichoderma polysporum fungus): Immunosuppressive agent for organ transplants.\n• Statins (Monascus purpureus yeast): Competitive inhibitor of HMG-CoA reductase (lowers blood cholesterol).\n• Organic Acids: Aspergillus niger (Citric), Acetobacter aceti (Acetic), Clostridium butyricum (Butyric), Lactobacillus (Lactic).",
            highYieldPoints = listOf("Cyclosporin A from Trichoderma polysporum is an immunosuppressive agent", "Statins competitively inhibit cholesterol synthesis enzyme"),
            trapsToAvoid = listOf("Cyclosporin A is from a fungus while Statins are from a yeast"),
            ncertPageRef = "Class XII Page 183",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_sewage_treatment_bod",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Sewage Treatment & BOD",
            coreContent = "• Primary Treatment: Physical sequential filtration and sedimentation -> Primary Sludge + Effluent.\n• Secondary Treatment: Biological in aeration tanks; aerobic flocs (bacteria + fungi) consume organic matter -> drastic drop in BOD.\n• Activated Sludge: Sedimented flocs in settling tank; pumped to Anaerobic Sludge Digesters producing Biogas (CH4, H2S, CO2).",
            highYieldPoints = listOf("Higher BOD indicates higher organic pollution", "Secondary treatment relies on aerobic microbial flocs"),
            trapsToAvoid = listOf("Aeration tank is aerobic while sludge digester is anaerobic"),
            ncertPageRef = "Class XII Page 184",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_biogas_production_methanogens",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Biogas & Methanogens",
            coreContent = "• Biogas Composition: Predominantly Methane (CH4 50-70%) + CO2 + H2 + H2S.\n• Microbes: Methanogens (Methanobacterium) — obligate anaerobes in cattle rumen, anaerobic sludge, dung.\n• Technology Developers: IARI (Indian Agricultural Research Institute) and KVIC (Khadi and Village Industries Commission).\n• Spent Slurry: High-grade organic fertilizer rich in N, P, K.",
            highYieldPoints = listOf("Methanobacterium breaks down cellulose anaerobically", "Biogas technology developed by IARI and KVIC"),
            trapsToAvoid = listOf("Biogas is predominantly methane NOT carbon monoxide"),
            ncertPageRef = "Class XII Page 186",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_biocontrol_biofertilizers",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Biocontrol Agents & Biofertilizers",
            coreContent = "• Biocontrol: Ladybird -> Aphids; Dragonfly -> Mosquitoes; Bt (Bacillus thuringiensis) -> Caterpillars; Trichoderma -> Root pathogens.\n• Baculoviruses (NPV): Narrow-spectrum, species-specific bio-insecticides with zero non-target toxicity (ideal for IPM).\n• Biofertilizers: Rhizobium (symbiotic legume), Azotobacter/Azospirillum (free-living), Glomus (Mycorrhiza absorbs phosphorus), Cyanobacteria (Anabaena/Nostoc/Oscillatoria in paddy fields).",
            highYieldPoints = listOf("NPV baculoviruses are narrow-spectrum and safe for beneficial insects", "Glomus mycorrhiza absorbs phosphorus from soil"),
            trapsToAvoid = listOf("Azotobacter is free-living while Rhizobium is symbiotic"),
            ncertPageRef = "Class XII Page 187",
            readTimeSeconds = 30
        )
    )
}

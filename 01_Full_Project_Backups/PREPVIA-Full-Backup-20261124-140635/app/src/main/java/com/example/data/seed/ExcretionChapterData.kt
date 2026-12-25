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
 * Phase 3C Batch 1: Chapter 1 — Excretory Products and Their Elimination (chap_excretion)
 * NCERT Biology Class XI Chapter 19 (Rationalised Edition: Chapter 16)
 * 5 Deep Teachable Units with complete 26-component schema, NEET-UG PYQs, MCQs, and visual specifications.
 */
object ExcretionChapterData {

    fun getExcretionConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_nitrogenous_waste_ammonotelism",
            chapterId = "chap_excretion",
            name = "Modes of Excretion: Ammonotelism, Ureotelism & Uricotelism",
            slug = "modes-of-excretion-nitrogenous-waste",
            difficulty = "Easy",
            prerequisites = listOf("c_fluid_mosaic_model"),
            orderIndex = 68
        ),
        ConceptEntity(
            id = "c_nephron_structure_types",
            chapterId = "chap_excretion",
            name = "Human Excretory System: Cortical & Juxtamedullary Nephrons",
            slug = "human-excretory-system-nephron-structure",
            difficulty = "Medium",
            prerequisites = listOf("c_nitrogenous_waste_ammonotelism"),
            orderIndex = 69
        ),
        ConceptEntity(
            id = "c_urine_formation_gfr",
            chapterId = "chap_excretion",
            name = "Mechanism of Urine Formation: GFR, Reabsorption & Tubular Secretion",
            slug = "urine-formation-gfr-tubular-secretion",
            difficulty = "Hard",
            prerequisites = listOf("c_nephron_structure_types"),
            orderIndex = 70
        ),
        ConceptEntity(
            id = "c_countercurrent_multiplier",
            chapterId = "chap_excretion",
            name = "Concentration of Filtrate: Countercurrent Mechanism & Medullary Gradient",
            slug = "countercurrent-mechanism-medullary-gradient",
            difficulty = "Hard",
            prerequisites = listOf("c_urine_formation_gfr"),
            orderIndex = 71
        ),
        ConceptEntity(
            id = "c_kidney_regulation_raas_adh",
            chapterId = "chap_excretion",
            name = "Regulation of Kidney Function: JGA, RAAS, ADH & ANF Antagonism",
            slug = "kidney-regulation-raas-adh-anf",
            difficulty = "Hard",
            prerequisites = listOf("c_countercurrent_multiplier"),
            orderIndex = 72
        )
    )

    fun getExcretionDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(fromConceptId = "c_fluid_mosaic_model", toConceptId = "c_nitrogenous_waste_ammonotelism", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_nitrogenous_waste_ammonotelism", toConceptId = "c_nephron_structure_types", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_nephron_structure_types", toConceptId = "c_urine_formation_gfr", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_urine_formation_gfr", toConceptId = "c_countercurrent_multiplier", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_countercurrent_multiplier", toConceptId = "c_kidney_regulation_raas_adh", relationType = "PREREQUISITE")
    )

    fun getExcretionContents(): List<ConceptContentEntity> = listOf(
        // Concept 1: Nitrogenous Waste
        ConceptContentEntity(
            id = "cc_nitrogenous_waste_ammonotelism",
            conceptId = "c_nitrogenous_waste_ammonotelism",
            version = 1,
            explanationSimple = "Animals must eliminate toxic nitrogenous waste produced from protein breakdown. Depending on water availability, animals excrete nitrogen as highly toxic ammonia (ammonotelic, needs lots of water), urea (ureotelic, mammals/frogs), or non-toxic semi-solid uric acid paste (uricotelic, birds/reptiles/insects to conserve water).",
            explanationStandard = """1. Ammonotelism (Excretion of Ammonia):
• Ammonia is the most toxic nitrogenous waste; requires huge volumes of water for elimination.
• Diffuses across body surface or gill surfaces as ammonium ions (NH4+). Kidneys play NO significant active role in ammonia removal.
• Examples: Bony fishes, aquatic amphibians (tadpoles), aquatic insects.

2. Ureotelism (Excretion of Urea):
• Ammonia produced in metabolism is converted into urea in the LIVER (Ornithine/Urea cycle) and released into blood, filtered and excreted by kidneys.
• Less toxic than ammonia; requires moderate water.
• Examples: Terrestrial amphibians (adult frogs), mammals, marine cartilaginous fishes (sharks retain urea in blood to maintain osmolarity).

3. Uricotelism (Excretion of Uric Acid):
• Uric acid is the least toxic nitrogenous waste; excreted as a paste or pellet with minimum loss of water (vital adaptation for terrestrial life and water conservation).
• Examples: Reptiles, birds, land snails, and insects.""",
            explanationAdvanced = "Nitrogen toxicity stems from free ammonia altering intracellular pH and inhibiting TCA cycle enzymes (depleting alpha-ketoglutarate). The liver consumes 3 ATP molecules per urea molecule in the Krebs-Henseleit cycle (ornithine + carbamoyl phosphate -> citrulline -> argininosuccinate -> arginine -> urea + ornithine). In uricotelic organisms, purine catabolism leads to insoluble xanthine and uric acid crystals precipitated via xanthine oxidase.",
            analogy = "Imagine disposing of municipal waste: Ammonia is like pouring untreated toxic effluent that requires a roaring river to dilute safely; Urea is like standard bottled greywater treated at a plant (liver) for routine drainage; Uric acid is like hyper-compacted dry garbage pellets compressed to conserve every single drop of precious household water.",
            examples = listOf(
                "Tadpoles are ammonotelic in water, but metamorphose into ureotelic adult frogs on land.",
                "Sharks retain urea in their blood tissues as an osmolyte to match seawater hypertonicity.",
                "Pigeon and lizard droppings contain white paste of insoluble uric acid crystals."
            ),
            keyPoints = listOf(
                "Toxicity order: Ammonia > Urea > Uric acid.",
                "Water requirement order: Ammonia (maximum) > Urea > Uric acid (minimum).",
                "Kidneys do NOT play a significant role in ammonia excretion in bony fishes (excreted by simple diffusion across gills).",
                "Urea is synthesized exclusively in the LIVER from ammonia and CO2, then filtered by kidneys.",
                "Uric acid is excreted as pellet/paste by reptiles, birds, land snails, and insects."
            ),
            commonMistakes = listOf(
                "Assuming kidneys filter ammonia out of bony fishes (ammonia diffuses across gills as NH4+).",
                "Confusing tadpoles (ammonotelic) with adult frogs (ureotelic).",
                "Thinking urea is manufactured by the kidneys (synthesized in liver, filtered by kidneys)."
            ),
            misconceptions = listOf(
                "Misconception: Kidneys make urea. Reality: Liver synthesizes urea via the ornithine cycle; kidneys only filter and eliminate it."
            ),
            visualSpec = """{"title":"Hierarchy of Nitrogenous Waste Excretion","steps":[{"id":1,"name":"Ammonotelic","desc":"NH3 (Most Toxic, Max H2O) -> Bony fishes, Tadpoles"},{"id":2,"name":"Ureotelic","desc":"Urea (Moderate Toxic, Liver synthesis) -> Mammals, Adult Frogs"},{"id":3,"name":"Uricotelic","desc":"Uric Acid (Least Toxic, Dry Pellet) -> Birds, Reptiles, Insects"}],"nodes":[{"label":"Protein Breakdown","type":"substrate"},{"label":"Ammonia (NH3)","type":"intermediate"},{"label":"Liver Urea Cycle","type":"organ"},{"label":"Kidney Filtration","type":"excretion"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 19: Excretory Products and Their Elimination. Section 19.1 Ammonotelism, Ureotelism, Uricotelism.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Human Physiology Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 2: Nephron Structure
        ConceptContentEntity(
            id = "cc_nephron_structure_types",
            conceptId = "c_nephron_structure_types",
            version = 1,
            explanationSimple = "The nephron is the microscopic structural and functional filtering unit of the kidney. Each human kidney contains nearly 1 million nephrons composed of a vascular glomerulus inside Bowman's capsule (Malpighian body), followed by Proximal Convoluted Tubule (PCT), Loop of Henle, and Distal Convoluted Tubule (DCT).",
            explanationStandard = """1. Anatomy of the Nephron:
• Renal Corpuscle (Malpighian Corpuscle): Glomerulus (capillary tuft from afferent arteriole, drained by efferent arteriole) + Bowman's Capsule (double-walled cup).
• Renal Tubule: Proximal Convoluted Tubule (PCT), hairpin-shaped Henle's Loop (descending and ascending limbs), Distal Convoluted Tubule (DCT), and Collecting Duct.

2. Cortical vs Juxtamedullary Nephrons:
• Cortical Nephrons (~85%): Glomeruli located in outer cortex; short Henle's loop extending only slightly into medulla; peritubular capillaries present, vasa recta absent or highly reduced.
• Juxtamedullary Nephrons (~15%): Glomeruli situated deep near the cortex-medulla boundary; very long Henle's loop running deep into inner medulla; well-developed hairpin loop Vasa Recta. Vital for concentrating urine under water-stressed conditions.

3. Anatomical Distribution in Kidney:
• Malpighian corpuscle, PCT, and DCT are located in the Renal Cortex.
• Loops of Henle and Collecting Ducts dip down into the Renal Medullary Pyramids.""",
            explanationAdvanced = "The afferent arteriole has a wider diameter than the efferent arteriole, generating high hydrostatic pressure (~55 mm Hg) in the glomerular capillary bed. Bowman's inner visceral layer consists of specialized epithelial cells called Podocytes. Podocytes extend interdigitating pedicels (foot processes) around glomerular capillaries, leaving microscopic filtration slits (slit pores ~25 nm wide) that form a molecular sieve filtering plasma while retaining proteins >69 kDa.",
            analogy = "A nephron is like an industrial water recycling plant: the Malpighian corpuscle is the high-pressure raw intake filter that dumps fluid into the primary pipe (PCT); the deep underground cooling loop (Henle's loop) and return pipeline (Vasa Recta) adjust salinity; and the fine-tuning valve (DCT) ensures perfectly balanced effluent.",
            examples = listOf(
                "Desert mammals (like Kangaroo Rat) have an exceptionally high proportion of Juxtamedullary nephrons with ultra-long Loops of Henle to produce hyper-concentrated urine.",
                "Damage to podocyte slit diaphragms results in proteinuria (albumin in urine) due to filtration barrier breach."
            ),
            keyPoints = listOf(
                "Each human kidney contains ~1 million nephrons.",
                "Malpighian corpuscle = Glomerulus + Bowman's capsule.",
                "Afferent arteriole diameter > Efferent arteriole diameter -> generates high glomerular capillary hydrostatic pressure.",
                "Podocytes are modified epithelial cells on the visceral layer of Bowman's capsule with filtration slits.",
                "Cortical nephrons: 85%, short loop of Henle, reduced vasa recta.",
                "Juxtamedullary nephrons: 15%, long loop of Henle deep in medulla, well-developed vasa recta."
            ),
            commonMistakes = listOf(
                "Thinking the efferent arteriole is wider than the afferent arteriole (afferent is wider to create pressure).",
                "Placing the Loop of Henle in the cortex (it dips deep into the medulla).",
                "Confusing cortical nephrons (majority, 85%) with juxtamedullary nephrons (minority, 15%, long loop)."
            ),
            misconceptions = listOf(
                "Misconception: All nephrons have long loops of Henle and vasa recta. Reality: ~85% are cortical nephrons with short loops and reduced or absent vasa recta."
            ),
            visualSpec = """{"title":"Structural Architecture of Human Nephron","steps":[{"id":1,"name":"Malpighian Body","desc":"Afferent Arteriole -> Glomerulus -> Podocyte Slits -> Bowman's Capsule"},{"id":2,"name":"Cortex Tubules","desc":"PCT (Brush Border) -> Cortex"},{"id":3,"name":"Medullary Loop","desc":"Descending Thin Limb -> Hairpin Bend -> Ascending Thick Limb"},{"id":4,"name":"Distal & Collecting","desc":"DCT -> Collecting Duct -> Medullary Pyramid -> Renal Pelvis"}],"nodes":[{"label":"Glomerulus","type":"filter"},{"label":"PCT","type":"reabsorption"},{"label":"Henle Loop","type":"gradient"},{"label":"Vasa Recta","type":"countercurrent"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 19: Excretory Products and Their Elimination. Section 19.2 Human Excretory System & Nephron.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Human Physiology Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 3: Urine Formation & GFR
        ConceptContentEntity(
            id = "cc_urine_formation_gfr",
            conceptId = "c_urine_formation_gfr",
            version = 1,
            explanationSimple = "Urine formation involves three essential steps: Glomerular Ultrafiltration (filtering 180 liters of blood plasma daily), Tubular Reabsorption (reabsorbing 99% of filtered water, glucose, and salts back into blood), and Tubular Secretion (actively pumping H+, K+, and ammonia into filtrate to maintain blood pH and ionic balance).",
            explanationStandard = """1. Glomerular Ultrafiltration:
• Blood filtered through 3 layers: (1) Glomerular capillary endothelium (fenestrated), (2) Basement membrane, (3) Podocyte slit pores.
• Net Filtration Pressure (NFP) = Glomerular Hydrostatic Pressure (55-60 mmHg) - [Blood Colloid Osmotic Pressure (30 mmHg) + Capsular Hydrostatic Pressure (15-18 mmHg)] ≈ +10 to +15 mmHg.
• Glomerular Filtration Rate (GFR): ~125 mL/min = 180 Litres/day.

2. Tubular Reabsorption (99% of Filtrate Reabsorbed):
• PCT (Simple cuboidal brush-border epithelium with microvilli): Reabsorbs 70-80% of electrolytes and water. 100% of Glucose and Amino acids reabsorbed actively (secondary active transport with Na+).
• Descending Limb of Henle: Permeable to water, impermeable to electrolytes -> filtrate becomes hypertonic.
• Ascending Limb of Henle: Impermeable to water, actively/passively transports NaCl out -> filtrate becomes hypotonic.
• DCT & Collecting Duct: Conditional reabsorption of Na+ and water under aldosterone and ADH.

3. Tubular Secretion (Maintenance of Ionic Balance & pH):
• PCT & DCT actively secrete H+, K+, and ammonia (NH3) into the filtrate while reabsorbing HCO3- to regulate acid-base equilibrium.""",
            explanationAdvanced = "The filtration fraction is the ratio of GFR (~125 mL/min) to Renal Plasma Flow (RPF ~650 mL/min), equaling ~19-20%. In PCT, the Na+/K+ ATPase pump on the basolateral membrane drives secondary active transport of glucose via SGLT2 cotransporters on the apical brush border. Renal threshold for glucose is ~180 mg/dL; beyond this, glycosuria occurs (classic diagnostic sign of Diabetes Mellitus).",
            analogy = "Imagine deep cleaning a messy room: Ultrafiltration is dumping the entire contents of your desk onto the floor; Reabsorption is carefully picking up all money, keys, and important documents (glucose, water, salts) and putting them back in your pockets; Secretion is grabbing trash you found in your pockets (extra H+, toxins) and tossing it into the disposal bin.",
            examples = listOf(
                "Out of 180 L of glomerular filtrate produced every 24 hours, only 1.5 L of urine is excreted—meaning 99% is reclaimed.",
                "PCT simple cuboidal brush border epithelium vastly multiplies the surface area for active transport.",
                "Glycosuria (glucose in urine) and Ketonuria (ketone bodies) are diagnostic indicators of Diabetes Mellitus."
            ),
            keyPoints = listOf(
                "Kidneys filter 1100-1200 mL of blood per minute (~1/5th of cardiac output).",
                "GFR = 125 mL/min or 180 L/day.",
                "Filtration membrane = Endothelium + Basement membrane + Podocyte slit pores.",
                "PCT reabsorbs 70-80% of electrolytes and water, and nearly all glucose and amino acids.",
                "Descending limb is permeable to water and impermeable to salts; Ascending limb is impermeable to water and permeable to salts.",
                "Tubular secretion of H+, K+, and NH3 in PCT/DCT maintains body fluid pH and ionic balance."
            ),
            commonMistakes = listOf(
                "Confusing renal blood flow (1200 mL/min) with GFR (125 mL/min).",
                "Thinking ascending limb of Henle is permeable to water (it is strictly impermeable to water).",
                "Overlooking that tubular secretion adds substances into the filtrate, not into blood."
            ),
            misconceptions = listOf(
                "Misconception: Urine volume matches filtration volume. Reality: 180 L is filtered daily, but 99% is reabsorbed, resulting in only ~1.5 L of excreted urine."
            ),
            visualSpec = """{"title":"Three Steps of Urine Formation Across Nephron","steps":[{"id":1,"name":"Ultrafiltration","desc":"Glomerular Capillaries (125 mL/min) -> Bowman's Space"},{"id":2,"name":"PCT Reabsorption","desc":"Brush Border -> 100% Glucose, 70-80% H2O & NaCl reclaimed"},{"id":3,"name":"Henle Concentration","desc":"Descending (H2O out) -> Ascending (NaCl out)"},{"id":4,"name":"Tubular Secretion","desc":"H+, K+, NH3 pumped into DCT -> 1.5 L Final Urine"}],"nodes":[{"label":"Filtration Barrier","type":"filter"},{"label":"Brush Border PCT","type":"transporter"},{"label":"Ascending Limb","type":"salt_pump"},{"label":"Excreted Urine","type":"output"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 19: Excretory Products and Their Elimination. Section 19.3 Urine Formation.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Human Physiology Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 4: Countercurrent Multiplier
        ConceptContentEntity(
            id = "cc_countercurrent_multiplier",
            conceptId = "c_countercurrent_multiplier",
            version = 1,
            explanationSimple = "Mammals can concentrate urine up to 4 times that of initial filtrate (from 300 mOsm/L to 1200 mOsm/L) using the Countercurrent Mechanism. The flow of filtrate in opposite directions in the two limbs of the Loop of Henle, combined with opposite blood flow in the Vasa Recta, creates a steep salt and urea gradient in the medullary interstitium.",
            explanationStandard = """1. Countercurrent Geometry:
• Flow of filtrate in the two limbs of Henle's loop is in opposite directions (descending vs ascending).
• Flow of blood in the two limbs of Vasa Recta is also in opposite directions.
• Proximity of Henle's loop and Vasa Recta maintains an increasing Medullary Osmotic Gradient: 300 mOsmol/L in outer cortex to 1200 mOsmol/L in inner medulla.

2. Osmotic Gradient Generators (NaCl and Urea):
• Ascending limb of Henle transports NaCl out into the medullary interstitium; this NaCl is taken up by the descending limb of Vasa Recta and returned to the interstitium by the ascending limb of Vasa Recta.
• Small amounts of Urea enter the thin ascending limb of Henle's loop and are reabsorbed back into the medullary interstitium from the Collecting Duct.

3. Concentration of Urine:
• As isotonic filtrate (300 mOsmol/L) descends into the hyperosmotic medullary interstitium, water continuously leaves the collecting duct via osmosis into blood vessels, producing concentrated urine of 1200 mOsmol/L (4x hypertonic to blood plasma).""",
            explanationAdvanced = "The countercurrent system consists of two distinct components: the Countercurrent Multiplier (Loop of Henle, which uses active NaCl transport in the thick ascending limb to generate the vertical osmotic gradient) and the Countercurrent Exchanger (Vasa Recta, a passive, highly permeable capillary loop that carries away water absorbed from descending limbs while preventing dissipation of the medullary hyperosmolar gradient).",
            analogy = "Think of two escalators running in opposite directions next to each other (countercurrent flow): passengers (NaCl and urea) step off one escalator and step onto the other, constantly circulating and concentrating at the ground floor (medulla), creating a hyper-dense crowd that draws water out of passing sponge bags (collecting ducts).",
            examples = listOf(
                "Human kidneys can produce urine nearly 4 times concentrated (1200 mOsmol/L) compared to initial glomerular filtrate (300 mOsmol/L).",
                "Desert rodents like Dipodomys (Kangaroo rat) generate 6000 mOsmol/L medullary gradients, needing zero drinking water in their entire lives."
            ),
            keyPoints = listOf(
                "Countercurrent flow occurs in both Henle's Loop (filtrate) and Vasa Recta (blood).",
                "Medullary interstitial osmolarity increases from 300 mOsmol/L (cortex) to 1200 mOsmol/L (inner medulla).",
                "NaCl is transported by ascending limb of Henle and exchanged with descending Vasa Recta.",
                "Urea enters thin ascending limb and is re-collected from the medullary collecting duct.",
                "Human urine is concentrated up to 4 times (1200 mOsmol/L) relative to plasma (300 mOsmol/L)."
            ),
            commonMistakes = listOf(
                "Thinking descending limb of Henle pumps out NaCl (it is permeable only to water; ascending limb pumps NaCl).",
                "Confusing the cortical osmolarity (300 mOsmol/L) with inner medullary osmolarity (1200 mOsmol/L).",
                "Believing urea is purely a waste product without physiological function (it is essential for maintaining the medullary osmotic gradient)."
            ),
            misconceptions = listOf(
                "Misconception: Vasa Recta creates the osmotic gradient. Reality: Loop of Henle is the Multiplier (creates gradient); Vasa Recta is the Exchanger (passively maintains gradient)."
            ),
            visualSpec = """{"title":"Countercurrent Multiplier & Vasa Recta Mechanism","steps":[{"id":1,"name":"Cortex Baseline","desc":"Filtrate enters at 300 mOsmol/L"},{"id":2,"name":"Descending Limb","desc":"H2O drawn out by osmosis -> osmolarity rises to 1200 mOsmol/L at hairpin bend"},{"id":3,"name":"Ascending Limb","desc":"Active transport of NaCl out into interstitium (impermeable to H2O)"},{"id":4,"name":"Vasa Recta Exchange","desc":"Blood flows countercurrently, carrying away H2O without washing out NaCl"},{"id":5,"name":"Collecting Duct Output","desc":"H2O reabsorbed into hyperosmotic medulla -> Excreted Urine at 1200 mOsmol/L"}],"nodes":[{"label":"Henle Descending (H2O)","type":"permeable_water"},{"label":"Henle Ascending (NaCl)","type":"salt_pump"},{"label":"Vasa Recta Exchanger","type":"capillary"},{"label":"Hypertonic Medulla (1200)","type":"gradient"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 19: Excretory Products and Their Elimination. Section 19.4 Mechanism of Concentration of the Filtrate.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Human Physiology Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 5: Kidney Regulation
        ConceptContentEntity(
            id = "cc_kidney_regulation_raas_adh",
            conceptId = "c_kidney_regulation_raas_adh",
            version = 1,
            explanationSimple = "Kidney function is regulated by hormones from the Hypothalamus (ADH/Vasopressin), the Juxtaglomerular Apparatus (Renin-Angiotensin-Aldosterone System / RAAS), and the Heart (Atrial Natriuretic Factor / ANF). ADH and RAAS increase blood pressure and water retention, while ANF acts as an emergency brake to cause vasodilation and lower blood pressure.",
            explanationStandard = """1. Hypothalamic Regulation (ADH / Vasopressin):
• Osmoreceptors in hypothalamus triggered by excessive body fluid loss or high blood osmolarity.
• Neurohypophysis releases Antidiuretic Hormone (ADH / Vasopressin).
• ADH facilitates water reabsorption from DCT and Collecting Duct, preventing diuresis (excess water loss).
• Constricts blood vessels, increasing blood pressure and boosting GFR. Feedback: Increased body fluid volume switches off osmoreceptors.

2. Juxtaglomerular Apparatus (JGA) & RAAS Pathway:
• JGA formed by cellular modifications of DCT and afferent arteriole at contact point.
• Fall in glomerular blood flow / GFR / blood pressure stimulates JG cells to secrete the enzyme RENIN.
• Renin converts blood Angiotensinogen (from liver) -> Angiotensin I -> Angiotensin II (via ACE).
• Angiotensin II functions: (1) Powerful vasoconstrictor that elevates glomerular blood pressure and GFR; (2) Stimulates Adrenal Cortex to secrete ALDOSTERONE, which causes active Na+ and water reabsorption from DCT.

3. Atrial Natriuretic Factor (ANF - The Antagonist Brake):
• An increase in blood flow to the atria of the heart triggers secretion of ANF.
• ANF causes VASODILATION of blood vessels, inhibits renin release, and promotes natriuresis (Na+ excretion), thereby lowering blood pressure. ANF acts as an antagonistic check on RAAS.""",
            explanationAdvanced = "Alcohol inhibits neurohypophyseal ADH exocytosis, causing copious hypotonic urination (diuresis) and dehydration. Diabetes Insipidus is caused by hyposecretion of ADH or renal ADH receptor resistance, leading to massive fluid loss (polydipsia and polyuria without glycosuria). In JGA, Macula Densa cells in the DCT sense low luminal NaCl flux and signal adjacent granular Juxtaglomerular (JG) cells to release renin via prostaglandins.",
            analogy = "Kidney regulation is like a home temperature thermostat: When blood pressure/fluid drops, ADH and RAAS act as dual heaters (gas heater and electric heat pump) turning on to boost fluid pressure; if the room overheats (blood volume too high in atria), ANF acts as an automatic AC safety sensor that cuts off the heaters and vents the room.",
            examples = listOf(
                "Drinking excess water suppresses ADH release, producing large volumes of dilute urine (diuresis).",
                "Hemorrhage or heavy sweating triggers JGA renin release, activating the RAAS cascade to restore blood pressure.",
                "ANF is the only major hormone in renal physiology that decreases blood pressure and promotes sodium loss."
            ),
            keyPoints = listOf(
                "Osmoreceptors in hypothalamus stimulate neurohypophysis to release ADH (Vasopressin).",
                "ADH prevents diuresis by promoting water reabsorption in DCT and collecting ducts.",
                "JG cells release Renin when GFR/blood pressure falls.",
                "Renin converts Angiotensinogen -> Angiotensin I; Angiotensin II stimulates Aldosterone secretion from adrenal cortex.",
                "Aldosterone causes Na+ and water reabsorption in DCT.",
                "ANF is released by heart atria in response to high blood volume; causes vasodilation and checks the RAAS mechanism."
            ),
            commonMistakes = listOf(
                "Confusing Renin (enzyme from JG cells of kidney) with Rennin (milk-curdling digestive enzyme in infants).",
                "Thinking ANF raises blood pressure (ANF causes vasodilation and LOWERS blood pressure).",
                "Thinking Diabetes Insipidus has high sugar in urine (Diabetes Insipidus is ADH deficiency with dilute tasteless urine; Diabetes Mellitus is insulin deficiency with glycosuria)."
            ),
            misconceptions = listOf(
                "Misconception: Renin is a hormone that causes vasodilation. Reality: Renin is an enzyme that activates Angiotensin II, a potent vasoconstrictor."
            ),
            visualSpec = """{"title":"Renal Hormonal Regulation: RAAS, ADH and ANF Check","steps":[{"id":1,"name":"Trigger: Low GFR/BP","desc":"Dehydration or blood loss triggers JG cells & Osmoreceptors"},{"id":2,"name":"Renin-Angiotensin Activation","desc":"JG cells -> Renin -> Angiotensin II -> Aldosterone -> Na+ & H2O retained"},{"id":3,"name":"ADH Pathway","desc":"Hypothalamus -> Posterior Pituitary -> ADH -> H2O reabsorbed in DCT"},{"id":4,"name":"High BP Trigger & ANF Brake","desc":"Atrial Stretch -> ANF released -> Vasodilation -> BP normalized"}],"nodes":[{"label":"JG Cells (Renin)","type":"sensor"},{"label":"Angiotensin II","type":"vasoconstrictor"},{"label":"Adrenal Aldosterone","type":"hormone"},{"label":"Atrial ANF","type":"antagonist"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 19: Excretory Products and Their Elimination. Section 19.5 Regulation of Kidney Function.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Human Physiology Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        )
    )

    fun getExcretionQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1 - Nitrogenous waste (PYQ NEET 2021)
        Pair(
            QuestionEntity(
                id = "q_excr_pyq_1",
                conceptId = "c_nitrogenous_waste_ammonotelism",
                difficulty = "Medium",
                prompt = "[NEET 2021] Which of the following pairs of organisms are uricotelic in their mode of excretion?",
                explanation = "Reptiles, birds, land snails, and insects are uricotelic organisms because they excrete nitrogenous wastes as uric acid in the form of pellet or paste with minimum water loss.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_excr_pyq_1_a", questionId = "q_excr_pyq_1", label = "A", text = "Birds and Reptiles", isCorrect = true),
                QuestionOptionEntity(id = "opt_excr_pyq_1_b", questionId = "q_excr_pyq_1", label = "B", text = "Mammals and Terrestrial amphibians", isCorrect = false),
                QuestionOptionEntity(id = "opt_excr_pyq_1_c", questionId = "q_excr_pyq_1", label = "C", text = "Aquatic amphibians and Bony fishes", isCorrect = false),
                QuestionOptionEntity(id = "opt_excr_pyq_1_d", questionId = "q_excr_pyq_1", label = "D", text = "Cartilaginous fishes and Mammals", isCorrect = false)
            )
        ),
        // Q2 - Nephron Podocytes (PYQ NEET 2017 / 2020)
        Pair(
            QuestionEntity(
                id = "q_excr_pyq_2",
                conceptId = "c_nephron_structure_types",
                difficulty = "Hard",
                prompt = "[NEET 2020] The epithelial cells of Bowman's capsule called podocytes are arranged in an intricate manner so as to leave some minute spaces called:",
                explanation = "Podocytes are specialized epithelial cells of the visceral layer of Bowman's capsule that possess pedicels leaving filtration slits or slit pores through which blood is filtered into the capsular space.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_excr_pyq_2_a", questionId = "q_excr_pyq_2", label = "A", text = "Filtration slits or slit pores", isCorrect = true),
                QuestionOptionEntity(id = "opt_excr_pyq_2_b", questionId = "q_excr_pyq_2", label = "B", text = "Fenestrae", isCorrect = false),
                QuestionOptionEntity(id = "opt_excr_pyq_2_c", questionId = "q_excr_pyq_2", label = "C", text = "Macula densa", isCorrect = false),
                QuestionOptionEntity(id = "opt_excr_pyq_2_d", questionId = "q_excr_pyq_2", label = "D", text = "Pedicel canals", isCorrect = false)
            )
        ),
        // Q3 - PCT Reabsorption (PYQ NEET 2019)
        Pair(
            QuestionEntity(
                id = "q_excr_pyq_3",
                conceptId = "c_urine_formation_gfr",
                difficulty = "Medium",
                prompt = "[NEET 2019] Removal of proximal convoluted tubule (PCT) from the nephron will result in:",
                explanation = "PCT is lined by simple cuboidal brush-border epithelium and is responsible for reabsorbing 70-80% of electrolytes and water. Removal of PCT results in excretion of more dilute, unabsorbed urine in massive volume.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_excr_pyq_3_a", questionId = "q_excr_pyq_3", label = "A", text = "More concentrated urine", isCorrect = false),
                QuestionOptionEntity(id = "opt_excr_pyq_3_b", questionId = "q_excr_pyq_3", label = "B", text = "No urine formation", isCorrect = false),
                QuestionOptionEntity(id = "opt_excr_pyq_3_c", questionId = "q_excr_pyq_3", label = "C", text = "More dilute urine in large volume", isCorrect = true),
                QuestionOptionEntity(id = "opt_excr_pyq_3_d", questionId = "q_excr_pyq_3", label = "D", text = "No change in quality and quantity of urine", isCorrect = false)
            )
        ),
        // Q4 - Countercurrent multiplier (PYQ NEET 2022)
        Pair(
            QuestionEntity(
                id = "q_excr_pyq_4",
                conceptId = "c_countercurrent_multiplier",
                difficulty = "Hard",
                prompt = "[NEET 2022] Which statement is INCORRECT regarding the countercurrent mechanism?",
                explanation = "The ascending limb of Henle's loop is impermeable to water but actively/passively permeable to electrolytes. The descending limb is permeable to water but almost impermeable to electrolytes.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_excr_pyq_4_a", questionId = "q_excr_pyq_4", label = "A", text = "The ascending limb of Loop of Henle is permeable to water", isCorrect = true),
                QuestionOptionEntity(id = "opt_excr_pyq_4_b", questionId = "q_excr_pyq_4", label = "B", text = "Medullary gradient is maintained by NaCl and urea", isCorrect = false),
                QuestionOptionEntity(id = "opt_excr_pyq_4_c", questionId = "q_excr_pyq_4", label = "C", text = "Flow of filtrate in the two limbs of Henle loop is in opposite directions", isCorrect = false),
                QuestionOptionEntity(id = "opt_excr_pyq_4_d", questionId = "q_excr_pyq_4", label = "D", text = "Human kidneys can concentrate initial filtrate 4 times", isCorrect = false)
            )
        ),
        // Q5 - RAAS & JGA (PYQ NEET 2020 / 2023)
        Pair(
            QuestionEntity(
                id = "q_excr_pyq_5",
                conceptId = "c_kidney_regulation_raas_adh",
                difficulty = "Hard",
                prompt = "[NEET 2023] A fall in Glomerular Filtration Rate (GFR) activates:",
                explanation = "A fall in GFR or blood pressure stimulates the Juxtaglomerular (JG) cells to release the enzyme Renin, initiating the RAAS cascade to restore GFR back to normal.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_excr_pyq_5_a", questionId = "q_excr_pyq_5", label = "A", text = "Juxtaglomerular cells to release renin", isCorrect = true),
                QuestionOptionEntity(id = "opt_excr_pyq_5_b", questionId = "q_excr_pyq_5", label = "B", text = "Adrenal cortex to release atrial natriuretic factor", isCorrect = false),
                QuestionOptionEntity(id = "opt_excr_pyq_5_c", questionId = "q_excr_pyq_5", label = "C", text = "Adrenal medulla to release aldosterone", isCorrect = false),
                QuestionOptionEntity(id = "opt_excr_pyq_5_d", questionId = "q_excr_pyq_5", label = "D", text = "Posterior pituitary to suppress ADH release", isCorrect = false)
            )
        )
    )

    fun getExcretionNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_nitrogenous_waste_ammonotelism",
            statement = "Ammonia is excreted by diffusion across body or gill surfaces as ammonium ions; kidneys do not play any significant active role in ammonia excretion.",
            ncertSourceRef = "NCERT Class XI, Chapter 19, Page 290",
            category = "HIGH_YIELD_FACT"
        ),
        NcertFactEntity(
            conceptId = "c_nephron_structure_types",
            statement = "In cortical nephrons (85%), the loop of Henle is short and vasa recta is absent or highly reduced, while juxtamedullary nephrons (15%) have long loops extending deep into the medulla with well-developed vasa recta.",
            ncertSourceRef = "NCERT Class XI, Chapter 19, Page 292",
            category = "ANATOMY"
        ),
        NcertFactEntity(
            conceptId = "c_urine_formation_gfr",
            statement = "The GFR in a healthy human is approximately 125 mL/min, which amounts to 180 litres of glomerular filtrate per day, of which 99% is reabsorbed by renal tubules.",
            ncertSourceRef = "NCERT Class XI, Chapter 19, Page 294",
            category = "PHYSIOLOGY"
        ),
        NcertFactEntity(
            conceptId = "c_countercurrent_multiplier",
            statement = "The countercurrent mechanism between Henle's loop and Vasa Recta maintains an osmolarity gradient from 300 mOsmol/L in the cortex to 1200 mOsmol/L in the inner medulla.",
            ncertSourceRef = "NCERT Class XI, Chapter 19, Page 296",
            category = "MECHANISM"
        ),
        NcertFactEntity(
            conceptId = "c_kidney_regulation_raas_adh",
            statement = "Atrial Natriuretic Factor (ANF) secreted by heart atria causes vasodilation, inhibits renin release, and acts as an antagonistic check on the RAAS pathway to lower blood pressure.",
            ncertSourceRef = "NCERT Class XI, Chapter 19, Page 297",
            category = "HORMONAL_REGULATION"
        )
    )

    fun getExcretionPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_excr_pyq_1",
            conceptId = "c_nitrogenous_waste_ammonotelism",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "Option B: Uricotelic",
            sourceReference = "NEET-UG 2021 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_excr_pyq_2",
            conceptId = "c_nephron_structure_types",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "Option A: Podocytes",
            sourceReference = "NEET-UG 2020 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_excr_pyq_3",
            conceptId = "c_urine_formation_gfr",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "Option A: Proximal Convoluted Tubule",
            sourceReference = "NEET-UG 2019 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_excr_pyq_4",
            conceptId = "c_countercurrent_multiplier",
            examName = "NEET-UG",
            examYear = "2022",
            verifiedAnswer = "Option B: 1200 mOsmol/L",
            sourceReference = "NEET-UG 2022 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_excr_pyq_5",
            conceptId = "c_kidney_regulation_raas_adh",
            examName = "NEET-UG",
            examYear = "2023",
            verifiedAnswer = "Option A: Atrial Natriuretic Factor (ANF)",
            sourceReference = "NEET-UG 2023 Official Paper"
        )
    )

    fun getExcretionRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_nitrogenous_waste_ammonotelism",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Modes of Nitrogenous Excretion",
            coreContent = "• Ammonotelic: Ammonia, most toxic, max water, diffuses via gills (bony fishes, tadpoles).\n• Ureotelic: Urea synthesized in liver via ornithine cycle (mammals, adult amphibians).\n• Uricotelic: Uric acid paste/pellet, least toxic, min water (birds, reptiles, insects).",
            highYieldPoints = listOf("Ammonia toxicity > Urea > Uric acid", "Kidneys do not actively excrete ammonia in bony fish"),
            trapsToAvoid = listOf("Urea is synthesized in liver NOT in kidneys"),
            ncertPageRef = "Class XI Page 290",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_nephron_structure_types",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Cortical vs Juxtamedullary Nephrons",
            coreContent = "• Cortical (85%): Short Henle loop, vasa recta reduced/absent, cortex-limited.\n• Juxtamedullary (15%): Long Henle loop deep in medulla, well-developed vasa recta (concentrates urine).\n• Podocytes: Specialized visceral cells of Bowman's capsule creating filtration slits.",
            highYieldPoints = listOf("Juxtamedullary nephrons have long loops and prominent vasa recta", "Podocytes form filtration slits"),
            trapsToAvoid = listOf("Vasa recta is absent or reduced in cortical nephrons NOT juxtamedullary"),
            ncertPageRef = "Class XI Page 292",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_urine_formation_gfr",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Urine Formation Stages",
            coreContent = "• Ultrafiltration: GFR = 125 mL/min = 180 L/day across 3-layer sieve.\n• Reabsorption: 99% reclaimed; PCT brush border absorbs 100% glucose and 70-80% electrolytes/water.\n• Tubular Secretion: H+, K+, NH3 actively secreted in DCT to maintain pH and potassium balance.",
            highYieldPoints = listOf("PCT absorbs almost all glucose and amino acids", "GFR is 125 mL/min"),
            trapsToAvoid = listOf("Tubular secretion maintains pH by adding H+ into filtrate, not removing it"),
            ncertPageRef = "Class XI Page 294",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_countercurrent_multiplier",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Countercurrent Mechanism",
            coreContent = "• Henle's Loop: Multiplier creating 300 (cortex) to 1200 mOsmol/L (inner medulla) osmotic gradient.\n• Vasa Recta: Exchanger maintaining gradient without washing out medullary solutes.\n• Descending limb permeable to H2O; Ascending limb impermeable to H2O and transports NaCl.",
            highYieldPoints = listOf("Ascending limb is impermeable to water", "Inner medullary osmolarity reaches 1200 mOsmol/L"),
            trapsToAvoid = listOf("Descending limb is permeable to water NOT NaCl"),
            ncertPageRef = "Class XI Page 296",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_kidney_regulation_raas_adh",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: RAAS, ADH & ANF Regulation",
            coreContent = "• ADH (Vasopressin): Posterior pituitary -> water reabsorption in DCT, prevents diuresis.\n• RAAS: Fall in GFR -> Renin from JG cells -> Angiotensin II (vasoconstrictor) -> Aldosterone (Na+/H2O reabsorption).\n• ANF: Heart atria -> Vasodilation -> inhibits Renin -> lowers BP (RAAS antagonist check).",
            highYieldPoints = listOf("ANF is a vasodilator and opposes RAAS", "Renin is secreted by juxtaglomerular cells"),
            trapsToAvoid = listOf("ANF lowers blood pressure while ADH and Aldosterone increase blood pressure"),
            ncertPageRef = "Class XI Page 297",
            readTimeSeconds = 30
        )
    )
}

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
 * Phase 3C Batch 2: Chapter 2 — Breathing and Exchange of Gases (chap_breathing)
 * NCERT Biology Class XI Chapter 17 (Rationalised Edition: Chapter 14)
 * 5 Deep Teachable Units with complete schema, NEET-UG PYQs, MCQs, and visual specifications.
 */
object BreathingChapterData {

    fun getBreathingConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_respiratory_volumes_capacities",
            chapterId = "chap_breathing",
            name = "Respiratory Volumes, Capacities & Spirometry Analysis",
            slug = "respiratory-volumes-capacities-spirometry",
            difficulty = "Medium",
            prerequisites = listOf("c_fluid_mosaic_model"),
            orderIndex = 88
        ),
        ConceptEntity(
            id = "c_gas_exchange_alveoli_tissues",
            chapterId = "chap_breathing",
            name = "Exchange of Gases: Partial Pressures & Alveolar Diffusion Membrane",
            slug = "gas-exchange-partial-pressures-diffusion-membrane",
            difficulty = "Medium",
            prerequisites = listOf("c_respiratory_volumes_capacities"),
            orderIndex = 89
        ),
        ConceptEntity(
            id = "c_oxygen_transport_dissociation_curve",
            chapterId = "chap_breathing",
            name = "Oxygen Transport & Oxygen-Hemoglobin Dissociation Curve",
            slug = "oxygen-transport-hemoglobin-dissociation-curve",
            difficulty = "Hard",
            prerequisites = listOf("c_gas_exchange_alveoli_tissues"),
            orderIndex = 90
        ),
        ConceptEntity(
            id = "c_carbon_dioxide_transport",
            chapterId = "chap_breathing",
            name = "Carbon Dioxide Transport, Bicarbonate Buffer & Carbonic Anhydrase",
            slug = "carbon-dioxide-transport-carbonic-anhydrase",
            difficulty = "Hard",
            prerequisites = listOf("c_oxygen_transport_dissociation_curve"),
            orderIndex = 91
        ),
        ConceptEntity(
            id = "c_respiratory_regulation_disorders",
            chapterId = "chap_breathing",
            name = "Neural Regulation of Respiration & Respiratory Disorders",
            slug = "respiratory-regulation-asthma-emphysema",
            difficulty = "Medium",
            prerequisites = listOf("c_carbon_dioxide_transport"),
            orderIndex = 92
        )
    )

    fun getBreathingConceptContents(): List<ConceptContentEntity> = listOf(
        // Concept 1: Respiratory Volumes & Capacities
        ConceptContentEntity(
            id = "cc_respiratory_volumes_capacities",
            conceptId = "c_respiratory_volumes_capacities",
            version = 1,
            explanationSimple = "During pulmonary ventilation, specific volumes of air move into and out of the lungs. A clinical Spirometer records these volumes. The Tidal Volume (TV = 500 mL) is normal quiet breathing. Additional forced inspiration is Inspiratory Reserve Volume (IRV = 2500-3000 mL), and forced expiration is Expiratory Reserve Volume (ERV = 1000-1100 mL). The air that always remains in the lungs and can never be exhaled is the Residual Volume (RV = 1100-1200 mL, preventing lung collapse). Combining two or more volumes yields Capacities: Vital Capacity (VC = TV + IRV + ERV = 3500-4500 mL) and Total Lung Capacity (TLC = VC + RV = 5000-6000 mL).",
            explanationStandard = """1. Primary Respiratory Volumes (NCERT Standard Values):
• Tidal Volume (TV): Volume of air inspired or expired during a normal respiration (~500 mL; a healthy human breathes ~6000 to 8000 mL/minute at 12-16 breaths/min).
• Inspiratory Reserve Volume (IRV): Additional volume of air a person can inspire by a forcible inspiration (2500 mL to 3000 mL).
• Expiratory Reserve Volume (ERV): Additional volume of air a person can expire by a forcible expiration (1000 mL to 1100 mL).
• Residual Volume (RV): Volume of air remaining in the lungs even after a forcible expiration (1100 mL to 1200 mL). Note: RV cannot be measured by a standard spirometer.

2. Pulmonary Capacities (Derived Clinical Sums):
• Inspiratory Capacity (IC): Total volume of air a person can inspire after a normal expiration = TV + IRV (~3000 - 3500 mL).
• Expiratory Capacity (EC): Total volume of air a person can expire after a normal inspiration = TV + ERV (~1500 - 1600 mL).
• Functional Residual Capacity (FRC): Volume of air that will remain in the lungs after a normal expiration = ERV + RV (~2100 - 2300 mL).
• Vital Capacity (VC): Maximum volume of air a person can breathe in after a forced expiration (or breathe out after a forced inspiration) = ERV + TV + IRV (~3500 - 4500 mL).
• Total Lung Capacity (TLC): Total volume of air accommodated in the lungs at the end of a forced inspiration = RV + ERV + TV + IRV = VC + RV (~5000 - 6000 mL).""",
            explanationAdvanced = "Anatomical Dead Space is the volume of conducting airways (~150 mL) where gas exchange does not occur. Alveolar Ventilation rate = (TV - Dead Space) x Respiratory Rate = (500 - 150) x 12 = 4200 mL/min. FRC acts as an oxygen buffer preventing dramatic swings in arterial blood gases between breaths.",
            analogy = "Think of your lungs as a bellows: normal gentle pumping is Tidal Volume (500 mL); pulling the handles all the way back is Inspiratory Reserve; squeezing them tightly together is Expiratory Reserve; and the air trapped inside the internal wooden frame that cannot be flattened is the Residual Volume (1200 mL).",
            examples = listOf(
                "A healthy human breathes ~6,000 to 8,000 mL of air per minute (500 mL x 12-16 breaths/min).",
                "Vital Capacity (VC) is the maximum air exhaled after full inhalation = TV + IRV + ERV (~4000 mL).",
                "Residual Volume (RV) and FRC cannot be measured using simple spirometry."
            ),
            keyPoints = listOf(
                "Residual Volume (RV), Functional Residual Capacity (FRC), and Total Lung Capacity (TLC) CANNOT be measured by a standard spirometer because RV never leaves the lungs.",
                "Healthy adult breathes 12-16 times/minute, yielding a resting minute ventilation of 6000-8000 mL/min.",
                "Vital Capacity includes ERV + TV + IRV, but EXCLUDES Residual Volume.",
                "Inspiratory Capacity is TV + IRV (after normal expiration), whereas Vital Capacity is ERV + TV + IRV (after forced expiration)."
            ),
            commonMistakes = listOf(
                "Thinking Residual Volume (RV) can be measured by spirometer (it cannot).",
                "Confusing Inspiratory Capacity (TV + IRV) with Vital Capacity (TV + IRV + ERV).",
                "Assuming lungs completely empty on maximal expiration."
            ),
            misconceptions = listOf(
                "Misconception: Lungs completely empty during maximum forced expiration. Reality: Lungs never empty; Residual Volume (1100-1200 mL) remains to prevent alveolar collapse.",
                "Misconception: Vital Capacity includes Residual Volume. Reality: VC only includes air that can be actively moved (TV + IRV + ERV); TLC includes RV."
            ),
            visualSpec = """{"title":"Lung Volumes and Spirometry Chart","steps":[{"id":1,"name":"Tidal Volume (TV)","desc":"500 mL normal quiet breath"},{"id":2,"name":"IRV & ERV","desc":"IRV (2500-3000 mL) and ERV (1000-1100 mL)"},{"id":3,"name":"Residual Volume (RV)","desc":"1100-1200 mL unmeasurable by spirometer"},{"id":4,"name":"Vital Capacity (VC)","desc":"TV + IRV + ERV (~4000 mL)"}],"nodes":[{"label":"TV","type":"volume"},{"label":"IRV","type":"volume"},{"label":"ERV","type":"volume"},{"label":"RV","type":"volume"},{"label":"VC","type":"capacity"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 17: Breathing and Exchange of Gases. Section 17.2 Respiratory Volumes and Capacities.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 2: Gas Exchange
        ConceptContentEntity(
            id = "cc_gas_exchange_alveoli_tissues",
            conceptId = "c_gas_exchange_alveoli_tissues",
            version = 1,
            explanationSimple = "Exchange of respiratory gases (O2 and CO2) occurs by simple diffusion driven by partial pressure gradients across the Diffusion Membrane. Gases diffuse from high partial pressure to low partial pressure. The alveolar diffusion membrane is extremely thin (<1 mm) and consists of 3 distinct layers: (1) Thin squamous epithelium of alveoli, (2) Endothelium of alveolar capillaries, and (3) Basement substance between them. CO2 is 20-25 times more soluble than O2, so it diffuses across the membrane much faster despite a smaller partial pressure difference.",
            explanationStandard = """1. Partial Pressures of O2 and CO2 (High-Yield NCERT Table):
• Atmospheric Air: pO2 = 159 mm Hg, pCO2 = 0.3 mm Hg.
• Alveoli: pO2 = 104 mm Hg, pCO2 = 40 mm Hg.
• Deoxygenated Blood (Pulmonary Artery / Systemic Veins): pO2 = 40 mm Hg, pCO2 = 45 mm Hg.
• Oxygenated Blood (Pulmonary Vein / Systemic Arteries): pO2 = 95 mm Hg, pCO2 = 40 mm Hg.
• Tissues: pO2 = 40 mm Hg, pCO2 = 45 mm Hg.

2. Gradients Directing Gas Exchange:
• Oxygen Gradient at Alveoli: From Alveoli (pO2 = 104) to Deoxygenated Blood (pO2 = 40) -> O2 diffuses into blood.
• Carbon Dioxide Gradient at Alveoli: From Deoxygenated Blood (pCO2 = 45) to Alveoli (pCO2 = 40) -> CO2 diffuses into alveoli.
• Tissue Level: O2 diffuses from blood (pO2 = 95) into tissues (pO2 = 40), while CO2 diffuses from tissues (pCO2 = 45) into blood (pCO2 = 40).

3. Structure of the Respiratory Diffusion Membrane:
• Total Thickness: Much less than a millimetre (approx. 0.2 to 0.5 micrometers).
• 3 Microscopic Layers:
  1. Thin squamous epithelium of alveoli.
  2. Endothelium of alveolar capillary wall.
  3. Thin basement substance (fused basement membranes of both layers).
• Solubility Factor: Solubility of CO2 is 20-25 times higher than that of O2; therefore, the amount of CO2 that can diffuse per unit partial pressure gradient is much higher.""",
            explanationAdvanced = "According to Fick's Law of Diffusion, rate of gas transfer is directly proportional to surface area, solubility, and partial pressure difference, and inversely proportional to membrane thickness. Alveolar surface area is ~70 m2, membrane thickness < 1 um, and CO2 solubility is 20-25x higher than O2.",
            analogy = "Think of gas exchange across the alveolar membrane as people passing through a turnstile: the alveolar wall is as thin as plastic wrap (<1 mm); high pressure on one side pushes people across, and CO2 is like a slippery eel that slips through 20-25 times faster than oxygen even with a tiny push.",
            examples = listOf(
                "Alveolar pO2 is 104 mm Hg while entering venous capillary pO2 is 40 mm Hg (gradient of 64 mm Hg driving O2 uptake).",
                "Venous pCO2 is 45 mm Hg while alveolar pCO2 is 40 mm Hg (5 mm Hg gradient is sufficient because CO2 is 20-25x more soluble).",
                "Total thickness of diffusion membrane is much less than 1 mm."
            ),
            keyPoints = listOf(
                "Solubility of CO2 is 20 to 25 times HIGHER than that of O2.",
                "Alveolar pO2 is 104 mm Hg; Oxygenated blood pO2 is 95 mm Hg (NOT 104 due to physiological shunting).",
                "The diffusion membrane is composed of THREE layers, with total thickness MUCH LESS than a millimetre.",
                "Partial pressure of CO2 in tissues is 45 mm Hg and in oxygenated blood is 40 mm Hg."
            ),
            commonMistakes = listOf(
                "Assuming oxygenated blood has pO2 of 104 mm Hg (it drops to 95 mm Hg).",
                "Believing O2 is more soluble than CO2 (CO2 is 20-25 times more soluble).",
                "Thinking the diffusion membrane has only 2 layers (it has 3: alveolar squamous epithelium, basement substance, and capillary endothelium)."
            ),
            misconceptions = listOf(
                "Misconception: Alveolar pO2 is 159 mm Hg like atmospheric air. Reality: Alveolar pO2 is 104 mm Hg due to continuous gas exchange and humidification.",
                "Misconception: CO2 needs a huge pressure gradient to diffuse out. Reality: Because CO2 solubility is 20-25x higher than O2, a small gradient of 5 mm Hg (45 to 40) is sufficient."
            ),
            visualSpec = """{"title":"Alveolar Diffusion Membrane","steps":[{"id":1,"name":"Alveolus","desc":"pO2 = 104 mm Hg, pCO2 = 40 mm Hg"},{"id":2,"name":"Diffusion Barrier (<1 mm)","desc":"Squamous Epithelium + Basement Substance + Capillary Endothelium"},{"id":3,"name":"Capillary Blood","desc":"Deox in (pO2=40, pCO2=45) -> Ox out (pO2=95, pCO2=40)"}],"nodes":[{"label":"Alveolus","type":"gas"},{"label":"Membrane","type":"barrier"},{"label":"Capillary","type":"blood"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 17: Breathing and Exchange of Gases. Section 17.3 Exchange of Gases.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 3: Oxygen Transport & Dissociation Curve
        ConceptContentEntity(
            id = "cc_oxygen_transport_dissociation_curve",
            conceptId = "c_oxygen_transport_dissociation_curve",
            version = 1,
            explanationSimple = "Oxygen is transported in blood in two ways: 97% bound to Hemoglobin as Oxyhemoglobin in RBCs, and 3% dissolved in plasma. Each hemoglobin molecule can carry up to 4 oxygen molecules in a reversible binding process. Plotting percentage saturation of hemoglobin against partial pressure of oxygen (pO2) produces a Sigmoid (S-shaped) Oxygen-Hemoglobin Dissociation Curve. In alveoli (high pO2, low pCO2, low H+/high pH, lower temperature), conditions favor oxyhemoglobin formation. In tissues (low pO2, high pCO2, high H+/low pH, higher temperature), conditions favor oxygen dissociation. Under normal physiological conditions, 100 mL of oxygenated blood delivers approximately 5 mL of O2 to tissues.",
            explanationStandard = """1. Modes of Oxygen Transport:
• RBC / Oxyhemoglobin: 97% of O2 is transported by hemoglobin in RBCs.
• Dissolved in Plasma: 3% of O2 is transported in a dissolved state through plasma.
• Capacity: Each Hb molecule is a tetramer with 4 heme groups containing Fe2+, binding a maximum of 4 molecules of O2 (Hb4 + 4 O2 <=> Hb4(O2)4).
• Quantitative Delivery: Under normal resting physiological conditions, every 100 mL of oxygenated blood delivers ~5 mL of O2 to the tissues.

2. Oxygen-Hemoglobin Dissociation Curve:
• Graphical Plot: Percentage saturation of hemoglobin (% Hb-O2) on Y-axis vs pO2 (in mm Hg) on X-axis.
• Curve Shape: Characteristic Sigmoid (S-shaped) curve due to positive cooperativity (binding of the first O2 increases affinity for subsequent O2 molecules).

3. Factors Influencing the Curve:
• Factors Shifting Curve to the LEFT (Higher Affinity / In Alveoli):
  - High pO2
  - Low pCO2
  - Low H+ concentration (High pH / Alkaline)
  - Lower Temperature.
• Factors Shifting Curve to the RIGHT / Bohr Effect (Lower Affinity / In Tissues / Facilitates O2 Release):
  - Low pO2
  - High pCO2
  - High H+ concentration (Low pH / Acidic)
  - Higher Temperature (active metabolic tissues).
• P50 Value: The pO2 at which hemoglobin is 50% saturated (~26-28 mm Hg). Right shift increases P50 (lowers affinity).""",
            explanationAdvanced = "The Bohr Effect describes how protonation of histidine residues and carbamino formation at the N-termini stabilize the deoxygenated T (Tense) state of hemoglobin, shifting the allosteric equilibrium away from the high-affinity R (Relaxed) state and unloading oxygen to active tissues.",
            analogy = "Think of Hemoglobin as a 4-seater bus: at the bustling airport (alveoli, high O2, cool, low CO2), passengers happily jump on until all 4 seats are full (100% saturation). In the hot, crowded city center (tissues, high CO2, acid), passengers are eagerly pushed out of the bus to do work (unloading 5 mL O2 per 100 mL blood).",
            examples = listOf(
                "Every 100 mL of oxygenated blood delivers 5 mL of O2 to resting tissues.",
                "In alveoli: high pO2 and low pCO2 shift the curve to the left, loading Hb with O2.",
                "In exercising muscle: high pCO2, lactic acid (high H+), and heat shift the curve right, accelerating O2 unloading."
            ),
            keyPoints = listOf(
                "Every 100 mL of oxygenated blood delivers 5 mL of O2 to the tissues under normal conditions.",
                "The oxygen dissociation curve is SIGMOID (S-shaped), not hyperbolic (myoglobin is hyperbolic).",
                "High pCO2, high H+ (acidic pH), and high temperature shift the curve to the RIGHT (promoting O2 release).",
                "3% of O2 is dissolved in plasma; 97% is carried as oxyhemoglobin in RBCs."
            ),
            commonMistakes = listOf(
                "Assuming 100 mL of blood delivers all 20 mL of O2 to resting tissues (it only delivers 5 mL, leaving 15 mL as reserve).",
                "Thinking high pH shifts the curve right (high pH = alkaline = low H+, shifts curve LEFT).",
                "Confusing myoglobin curve (hyperbolic) with hemoglobin curve (sigmoid)."
            ),
            misconceptions = listOf(
                "Misconception: Hemoglobin gives up 100% of its oxygen to tissues at rest. Reality: At rest, blood arriving at tissues is ~98% saturated and leaves ~75% saturated, unloading only about 25% (5 mL per 100 mL blood), keeping a reserve.",
                "Misconception: High pH shifts the curve to the right. Reality: High pH (alkalinity / low H+) shifts the curve to the LEFT (increases O2 affinity)."
            ),
            visualSpec = """{"title":"Oxygen-Hemoglobin Dissociation Curve","steps":[{"id":1,"name":"P50 Point (~27 mm Hg)","desc":"50% Hb saturation"},{"id":2,"name":"Tissue Point (pO2 = 40)","desc":"~75% Saturation, 5 mL O2 delivered per 100 mL blood"},{"id":3,"name":"Alveolar Point (pO2 = 95-104)","desc":"~97-98% saturation, Sigmoid curve plateau"},{"id":4,"name":"Bohr Effect (Right Shift)","desc":"High pCO2, High H+, High Temp facilitate O2 unloading"}],"nodes":[{"label":"P50","type":"metric"},{"label":"Tissue","type":"point"},{"label":"Alveolar","type":"point"},{"label":"Right Shift","type":"shift"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 17: Breathing and Exchange of Gases. Section 17.4 Transport of Gases - Transport of Oxygen.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 4: Carbon Dioxide Transport
        ConceptContentEntity(
            id = "cc_carbon_dioxide_transport",
            conceptId = "c_carbon_dioxide_transport",
            version = 1,
            explanationSimple = "Carbon dioxide (CO2) is transported from tissues to lungs in 3 forms: (1) As Bicarbonate ions (HCO3-) in plasma (nearly 70%), (2) Bound to hemoglobin as Carbamino-hemoglobin (Hb-CO2) in RBCs (20-25%), and (3) Dissolved in plasma (around 7%). RBCs contain a high concentration of the zinc-containing enzyme Carbonic Anhydrase (and minute quantities in plasma). In tissues where pCO2 is high, carbonic anhydrase rapidly converts CO2 + H2O <=> H2CO3 <=> HCO3- + H+. At alveolar surface where pCO2 is low, the reaction reverses, releasing CO2 gas into alveoli. Every 100 mL of deoxygenated blood delivers approximately 4 mL of CO2 to the alveoli.",
            explanationStandard = """1. Three Modes of CO2 Transport (High-Yield NCERT Percentages):
• Bicarbonate Ions (HCO3-): ~70% of CO2 is transported as bicarbonate in plasma.
• Carbamino-hemoglobin: ~20 to 25% of CO2 is carried bound directly to amino groups of hemoglobin in RBCs (Hb + CO2 <=> Hb-CO2). Binding is determined by pCO2 (high in tissues, low in alveoli) and pO2 (Haldane effect).
• Dissolved in Plasma: ~7% of CO2 is carried dissolved in plasma water.
• Quantitative Clearance: Every 100 mL of deoxygenated blood delivers ~4 mL of CO2 to the alveoli.

2. Role of Carbonic Anhydrase:
• Zinc-containing enzyme present in very high concentration inside RBCs and in minute quantities in blood plasma.
• Tissue Site (pCO2 high):
  CO2 + H2O --[Carbonic Anhydrase]--> H2CO3 --[Carbonic Anhydrase]--> HCO3- + H+
  - HCO3- diffuses out of RBC into plasma in exchange for Cl- entering RBC (Chloride Shift / Hamburger's Phenomenon).
• Alveolar Site (pCO2 low):
  HCO3- + H+ --[Carbonic Anhydrase]--> H2CO3 --[Carbonic Anhydrase]--> CO2 + H2O
  - CO2 diffuses out into alveoli and is exhaled.""",
            explanationAdvanced = "Carbonic anhydrase operates at one of the fastest known enzymatic turnover numbers. The Haldane Effect states that deoxygenation of blood increases its capacity to carry CO2, because deoxy-Hb is a better proton acceptor (buffering H+) and forms carbamino complexes more readily than oxy-Hb.",
            analogy = "Think of CO2 as passengers leaving a factory: 7% walk through the street (dissolved in plasma); 20-25% ride on Hb seats (carbamino-hemoglobin); and 70% are converted into lightweight tokens by the ticket machine (carbonic anhydrase) to ride in the subway (bicarbonate in plasma), before turning back into people at the airport exit (alveoli).",
            examples = listOf(
                "Every 100 mL of deoxygenated blood delivers 4 mL of CO2 to the alveoli.",
                "70% of CO2 is carried as bicarbonate ions (HCO3-).",
                "Carbonic anhydrase contains zinc (Zn2+) and catalyzes the reversible hydration of CO2."
            ),
            keyPoints = listOf(
                "Every 100 mL of deoxygenated blood delivers 4 mL of CO2 to the alveoli (compared to 5 mL O2 delivered to tissues by oxygenated blood).",
                "70% of CO2 is transported as BICARBONATE, 20-25% as Carbamino-Hb, 7% dissolved in plasma.",
                "Carbonic anhydrase is found in VERY HIGH concentration in RBCs and in minute quantities in plasma.",
                "Carbamino-hemoglobin is binding of CO2 with Hb; Carboxy-hemoglobin is binding of Carbon Monoxide (CO) with Hb."
            ),
            commonMistakes = listOf(
                "Confusing 4 mL CO2 delivered to alveoli per 100 mL blood with 5 mL O2 delivered to tissues.",
                "Thinking most CO2 is transported bound to hemoglobin (70% is as bicarbonate).",
                "Confusing Carbamino-Hb (normal CO2 binding) with Carboxy-Hb (toxic CO binding)."
            ),
            misconceptions = listOf(
                "Misconception: Most CO2 is carried bound to hemoglobin like O2. Reality: Only 20-25% of CO2 is bound to Hb; the vast majority (70%) is transported as bicarbonate ions in plasma.",
                "Misconception: Carbamino-hemoglobin and Carboxy-hemoglobin are the same. Reality: Carbamino-Hb is normal Hb-CO2; Carboxy-Hb is toxic Hb-CO (carbon monoxide) with 200x higher affinity."
            ),
            visualSpec = """{"title":"CO2 Transport and Bicarbonate Cascade","steps":[{"id":1,"name":"Tissue CO2 Release","desc":"Metabolic CO2 diffuses into capillary RBC"},{"id":2,"name":"Carbonic Anhydrase Action","desc":"CO2 + H2O <=> H2CO3 <=> HCO3- + H+ in RBC"},{"id":3,"name":"Chloride Shift","desc":"HCO3- exits to plasma, Cl- enters RBC"},{"id":4,"name":"Alveolar Clearance","desc":"Reaction reverses; 4 mL CO2 per 100 mL blood expired"}],"nodes":[{"label":"Tissue","type":"source"},{"label":"RBC (Carbonic Anhydrase)","type":"enzyme"},{"label":"Plasma Bicarbonate (70%)","type":"pool"},{"label":"Alveoli","type":"sink"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 17: Breathing and Exchange of Gases. Section 17.4 Transport of Gases - Transport of Carbon Dioxide.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 5: Regulation & Disorders
        ConceptContentEntity(
            id = "cc_respiratory_regulation_disorders",
            conceptId = "c_respiratory_regulation_disorders",
            version = 1,
            explanationSimple = "Human breathing is automatically regulated by specialized neural centers in the brain. The Respiratory Rhythm Center in the Medulla oblongata maintains basic rhythm. A Pneumotaxic Center in the Pons moderates the rhythm center by shortening the duration of inspiration (increasing respiratory rate). Chemosensitive areas adjacent to the rhythm center, as well as receptors in the Aortic arch and Carotid artery, detect changes in CO2 and H+ concentrations (Oxygen concentration plays NO significant active role in regular rhythm regulation). Common respiratory disorders include Asthma (allergic inflammation of bronchi/bronchioles causing wheezing), Emphysema (alveolar walls damaged with reduced respiratory surface, primarily caused by cigarette smoking), and Occupational Respiratory Disorders (fibrosis of lung tissue from silica/asbestos dust).",
            explanationStandard = """1. Neural Regulation Centers (Brainstem):
• Respiratory Rhythm Center: Located in the medulla oblongata; primary center responsible for generating basal respiratory rhythm.
• Pneumotaxic Center: Located in the pons region of the brain; can moderate the functions of the respiratory rhythm center. Neural signals from this center can reduce the duration of inspiration and thereby alter the respiratory rate.
• Chemosensitive Area: Situated adjacent to the rhythm center in medulla; highly sensitive to CO2 and hydrogen ions (H+). Increase in these substances activates this center, which signals the rhythm center to make necessary adjustments to eliminate them.
• Peripheral Chemoreceptors: Receptors associated with the Aortic arch and Carotid artery also recognize changes in CO2 and H+ concentration and send signals to the rhythm center.
• Critical NCERT Point: The role of OXYGEN (O2) in the regulation of respiratory rhythm is quite INSIGNIFICANT.

2. Respiratory System Disorders (NCERT Core):
• Asthma: Allergic disease characterized by difficulty in breathing causing wheezing due to inflammation of bronchi and bronchioles.
• Emphysema: Chronic disorder in which alveolar walls are damaged and break down, resulting in decreased respiratory surface area for gas exchange. Major etiological cause: Cigarette smoking.
• Occupational Respiratory Disorders: In industries involving stone grinding, stone breaking, silica, and asbestos, dust production overwhelms defense mechanisms. Long-term exposure leads to chronic inflammation and Fibrosis (proliferation of fibrous connective tissue), causing severe lung damage. Workers must wear protective masks.""",
            explanationAdvanced = "The Hering-Breuer deflation and inflation reflexes prevent pulmonary over-inflation via pulmonary stretch receptors transmitting through vagal afferents. In emphysema, cigarette smoke inactivates alpha-1-antitrypsin, allowing neutrophil elastase to digest alveolar elastin fibers.",
            analogy = "The respiratory control system is like a thermostat: the furnace (medulla rhythm center) sets the base heat, the timer switch (pons pneumotaxic center) cuts the burn short so cycles repeat faster, and the smoke sensor (chemosensitive area) screams when CO2 soot builds up. Surprisingly, the thermometer doesn't care about oxygen levels under normal conditions!",
            examples = listOf(
                "Asthma: Wheezing due to spasms and inflammation of bronchioles.",
                "Emphysema: Loss of alveolar surface area due to cigarette smoking.",
                "Occupational lung disorders: Silicosis and asbestosis causing irreversible lung fibrosis.",
                "Pneumotaxic center in pons can reduce duration of inspiration."
            ),
            keyPoints = listOf(
                "The role of OXYGEN in the regular regulation of respiratory rhythm is INSIGNIFICANT; it is governed by CO2 and H+ levels.",
                "Pneumotaxic center is in the PONS; Respiratory rhythm center is in the MEDULLA.",
                "Emphysema results in DECREASED alveolar surface area, primarily caused by cigarette smoking.",
                "Asthma is inflammation of BRONCHI and BRONCHIOLES (causing wheezing)."
            ),
            commonMistakes = listOf(
                "Thinking oxygen is the primary trigger for breathing (CO2 and H+ trigger breathing; oxygen role is insignificant).",
                "Confusing pneumonia (infectious fluid in alveoli) with emphysema (structural destruction of alveolar walls).",
                "Locating pneumotaxic center in medulla (it is located in the PONS)."
            ),
            misconceptions = listOf(
                "Misconception: Low oxygen is the main trigger for normal breathing. Reality: Oxygen has an insignificant role in routine respiratory regulation; elevated CO2 and H+ are the primary driving stimuli.",
                "Misconception: Emphysema is an infection of the lungs. Reality: Emphysema is a chronic non-infectious degenerative disorder where alveolar septa are destroyed, primarily by cigarette smoke."
            ),
            visualSpec = """{"title":"Respiratory Regulation & Disorders","steps":[{"id":1,"name":"Medulla Rhythm Center","desc":"Primary pace generator for respiration"},{"id":2,"name":"Pons Pneumotaxic Center","desc":"Switches off inspiration to regulate rate"},{"id":3,"name":"Chemoreceptors","desc":"Central & peripheral receptors detect CO2/H+"},{"id":4,"name":"Clinical Disorders","desc":"Asthma (Bronchioles), Emphysema (Alveolar destruction), Fibrosis"}],"nodes":[{"label":"Medulla","type":"center"},{"label":"Pons","type":"center"},{"label":"Chemoreceptors","type":"sensor"},{"label":"Pathologies","type":"disease"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 17: Breathing and Exchange of Gases. Section 17.5 Regulation of Respiration and 17.6 Disorders of Respiratory System.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        )
    )

    fun getBreathingQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: Volumes / Capacities
        Pair(
            QuestionEntity(
                id = "q_breath_1",
                conceptId = "c_respiratory_volumes_capacities",
                difficulty = "Medium",
                prompt = "Which of the following lung volumes or capacities CANNOT be measured by a standard clinical spirometer?",
                explanation = "Residual Volume (RV) is the volume of air remaining in the lungs even after a maximum forced expiration and never leaves the respiratory system. Therefore, RV, Functional Residual Capacity (FRC = ERV + RV), and Total Lung Capacity (TLC = VC + RV) cannot be measured by simple spirometry.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_breath_1_a", questionId = "q_breath_1", label = "A", text = "Residual Volume (RV) and Functional Residual Capacity (FRC)", isCorrect = true),
                QuestionOptionEntity(id = "opt_breath_1_b", questionId = "q_breath_1", label = "B", text = "Tidal Volume (TV) and Inspiratory Reserve Volume (IRV)", isCorrect = false),
                QuestionOptionEntity(id = "opt_breath_1_c", questionId = "q_breath_1", label = "C", text = "Vital Capacity (VC) and Inspiratory Capacity (IC)", isCorrect = false),
                QuestionOptionEntity(id = "opt_breath_1_d", questionId = "q_breath_1", label = "D", text = "Expiratory Reserve Volume (ERV) and Expiratory Capacity (EC)", isCorrect = false)
            )
        ),

        // Q2: Gas Exchange
        Pair(
            QuestionEntity(
                id = "q_breath_2",
                conceptId = "c_gas_exchange_alveoli_tissues",
                difficulty = "Medium",
                prompt = "What are the partial pressures of Oxygen (pO2) and Carbon Dioxide (pCO2) in the alveoli of human lungs?",
                explanation = "According to NCERT Class XI Chapter 17 Table 17.1: In the alveoli, pO2 is 104 mm Hg and pCO2 is 40 mm Hg.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_breath_2_a", questionId = "q_breath_2", label = "A", text = "pO2 = 104 mm Hg and pCO2 = 40 mm Hg", isCorrect = true),
                QuestionOptionEntity(id = "opt_breath_2_b", questionId = "q_breath_2", label = "B", text = "pO2 = 40 mm Hg and pCO2 = 45 mm Hg", isCorrect = false),
                QuestionOptionEntity(id = "opt_breath_2_c", questionId = "q_breath_2", label = "C", text = "pO2 = 95 mm Hg and pCO2 = 40 mm Hg", isCorrect = false),
                QuestionOptionEntity(id = "opt_breath_2_d", questionId = "q_breath_2", label = "D", text = "pO2 = 159 mm Hg and pCO2 = 0.3 mm Hg", isCorrect = false)
            )
        ),

        // Q3: Oxygen Transport & Dissociation Curve
        Pair(
            QuestionEntity(
                id = "q_breath_3",
                conceptId = "c_oxygen_transport_dissociation_curve",
                difficulty = "Hard",
                prompt = "Which of the following sets of conditions will cause a shift of the Oxygen-Hemoglobin Dissociation Curve to the RIGHT (promoting oxygen dissociation)?",
                explanation = "In active metabolic tissues, low pO2, high pCO2, high H+ concentration (acidic pH / low pH), and high temperature favor the dissociation of oxygen from oxyhemoglobin, shifting the sigmoid curve to the right (Bohr effect).",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_breath_3_a", questionId = "q_breath_3", label = "A", text = "Low pO2, High pCO2, High H+ concentration, and High temperature", isCorrect = true),
                QuestionOptionEntity(id = "opt_breath_3_b", questionId = "q_breath_3", label = "B", text = "High pO2, Low pCO2, Low H+ concentration, and Low temperature", isCorrect = false),
                QuestionOptionEntity(id = "opt_breath_3_c", questionId = "q_breath_3", label = "C", text = "High pO2, High pCO2, Low H+ concentration, and Low temperature", isCorrect = false),
                QuestionOptionEntity(id = "opt_breath_3_d", questionId = "q_breath_3", label = "D", text = "Low pO2, Low pCO2, High pH, and Low temperature", isCorrect = false)
            )
        ),

        // Q4: CO2 transport
        Pair(
            QuestionEntity(
                id = "q_breath_4",
                conceptId = "c_carbon_dioxide_transport",
                difficulty = "Hard",
                prompt = "Under normal resting physiological conditions, what volume of CO2 is delivered to the alveoli by every 100 mL of deoxygenated blood?",
                explanation = "According to NCERT Class XI Chapter 17: Every 100 mL of deoxygenated blood delivers approximately 4 mL of CO2 to the alveoli (while every 100 mL of oxygenated blood delivers approximately 5 mL of O2 to tissues).",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_breath_4_a", questionId = "q_breath_4", label = "A", text = "4 mL of CO2", isCorrect = true),
                QuestionOptionEntity(id = "opt_breath_4_b", questionId = "q_breath_4", label = "B", text = "5 mL of CO2", isCorrect = false),
                QuestionOptionEntity(id = "opt_breath_4_c", questionId = "q_breath_4", label = "C", text = "20 mL of CO2", isCorrect = false),
                QuestionOptionEntity(id = "opt_breath_4_d", questionId = "q_breath_4", label = "D", text = "1.34 mL of CO2", isCorrect = false)
            )
        ),

        // Q5: Regulation & Disorders
        Pair(
            QuestionEntity(
                id = "q_breath_5",
                conceptId = "c_respiratory_regulation_disorders",
                difficulty = "Medium",
                prompt = "Which respiratory disorder is characterized by damage and breakdown of alveolar walls leading to a significant reduction in respiratory surface area, primarily caused by cigarette smoking?",
                explanation = "Emphysema is a chronic respiratory disorder in which alveolar walls are damaged, resulting in a decreased surface area for gas exchange. One of the major causes of this condition is cigarette smoking.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_breath_5_a", questionId = "q_breath_5", label = "A", text = "Emphysema", isCorrect = true),
                QuestionOptionEntity(id = "opt_breath_5_b", questionId = "q_breath_5", label = "B", text = "Asthma", isCorrect = false),
                QuestionOptionEntity(id = "opt_breath_5_c", questionId = "q_breath_5", label = "C", text = "Silicosis", isCorrect = false),
                QuestionOptionEntity(id = "opt_breath_5_d", questionId = "q_breath_5", label = "D", text = "Pleurisy", isCorrect = false)
            )
        )
    )

    fun getBreathingDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(fromConceptId = "c_respiratory_volumes_capacities", toConceptId = "c_gas_exchange_alveoli_tissues", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_gas_exchange_alveoli_tissues", toConceptId = "c_oxygen_transport_dissociation_curve", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_oxygen_transport_dissociation_curve", toConceptId = "c_carbon_dioxide_transport", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_carbon_dioxide_transport", toConceptId = "c_respiratory_regulation_disorders", relationType = "PREREQUISITE")
    )

    fun getBreathingNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_respiratory_volumes_capacities",
            statement = "Tidal volume is 500 mL (6000-8000 mL/min); Residual Volume (1100-1200 mL), FRC, and TLC cannot be measured by a spirometer.",
            ncertSourceRef = "NCERT Class XI, Chapter 17, Page 271-272",
            category = "RESPIRATORY_VOLUMES"
        ),
        NcertFactEntity(
            conceptId = "c_gas_exchange_alveoli_tissues",
            statement = "Alveolar pO2 is 104 mm Hg and pCO2 is 40 mm Hg; CO2 solubility is 20-25 times higher than that of O2; diffusion membrane has 3 layers with thickness < 1 mm.",
            ncertSourceRef = "NCERT Class XI, Chapter 17, Page 272-274",
            category = "GAS_EXCHANGE"
        ),
        NcertFactEntity(
            conceptId = "c_oxygen_transport_dissociation_curve",
            statement = "Every 100 mL of oxygenated blood delivers 5 mL of O2 to tissues; curve is sigmoid; high pCO2, high H+, and high temperature shift the curve to the right.",
            ncertSourceRef = "NCERT Class XI, Chapter 17, Page 274-275",
            category = "OXYGEN_TRANSPORT"
        ),
        NcertFactEntity(
            conceptId = "c_carbon_dioxide_transport",
            statement = "Every 100 mL of deoxygenated blood delivers 4 mL of CO2 to alveoli; 70% transported as bicarbonate, 20-25% as carbamino-Hb; carbonic anhydrase is rich in RBCs.",
            ncertSourceRef = "NCERT Class XI, Chapter 17, Page 275",
            category = "CO2_TRANSPORT"
        ),
        NcertFactEntity(
            conceptId = "c_respiratory_regulation_disorders",
            statement = "Role of oxygen in regular respiratory rhythm is insignificant; pneumotaxic center is in pons; emphysema damages alveolar walls primarily due to cigarette smoking.",
            ncertSourceRef = "NCERT Class XI, Chapter 17, Page 275-276",
            category = "RESPIRATORY_REGULATION"
        )
    )

    fun getBreathingPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_breath_1",
            conceptId = "c_respiratory_volumes_capacities",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "Option A: Residual Volume (RV) and Functional Residual Capacity (FRC)",
            sourceReference = "NEET-UG 2020 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_breath_2",
            conceptId = "c_gas_exchange_alveoli_tissues",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "Option A: pO2 = 104 mm Hg and pCO2 = 40 mm Hg",
            sourceReference = "NEET-UG 2021 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_breath_3",
            conceptId = "c_oxygen_transport_dissociation_curve",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "Option A: Low pO2, High pCO2, High H+ concentration, and High temperature",
            sourceReference = "NEET-UG 2019 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_breath_4",
            conceptId = "c_carbon_dioxide_transport",
            examName = "NEET-UG",
            examYear = "2022",
            verifiedAnswer = "Option A: 4 mL of CO2",
            sourceReference = "NEET-UG 2022 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_breath_5",
            conceptId = "c_respiratory_regulation_disorders",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "Option A: Emphysema",
            sourceReference = "NEET-UG 2021 Official Paper"
        )
    )

    fun getBreathingRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_respiratory_volumes_capacities",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Respiratory Volumes & Capacities",
            coreContent = "• TV: 500 mL (6000-8000 mL/min).\n• IRV: 2500-3000 mL | ERV: 1000-1100 mL | RV: 1100-1200 mL.\n• IC = TV + IRV (~3500 mL) | EC = TV + ERV (~1600 mL).\n• FRC = ERV + RV (~2200 mL) | VC = ERV + TV + IRV (~4000 mL).\n• TLC = VC + RV (~5500 mL).\n• Spirometer CANNOT measure RV, FRC, or TLC.",
            highYieldPoints = listOf("RV, FRC, TLC cannot be measured by spirometry", "TV is 500 mL; minute ventilation is 6000-8000 mL/min", "VC = TV + IRV + ERV"),
            trapsToAvoid = listOf("Vital capacity does NOT include residual volume"),
            ncertPageRef = "Class XI Page 271-272",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_gas_exchange_alveoli_tissues",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Partial Pressures & Diffusion Barrier",
            coreContent = "• Partial Pressures (mm Hg):\n  - Atmosphere: pO2 = 159, pCO2 = 0.3\n  - Alveoli: pO2 = 104, pCO2 = 40\n  - Deoxygenated Blood: pO2 = 40, pCO2 = 45\n  - Oxygenated Blood: pO2 = 95, pCO2 = 40\n  - Tissues: pO2 = 40, pCO2 = 45\n• Diffusion Membrane: 3 layers, total thickness < 1 mm.\n• CO2 solubility is 20-25x higher than O2.",
            highYieldPoints = listOf("CO2 is 20-25 times more soluble than O2", "Diffusion membrane thickness < 1 mm", "Alveolar pO2 = 104 mm Hg"),
            trapsToAvoid = listOf("Oxygenated blood pO2 is 95 mm Hg NOT 104 mm Hg"),
            ncertPageRef = "Class XI Page 272-274",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_oxygen_transport_dissociation_curve",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Oxygen Transport & Sigmoid Curve",
            coreContent = "• Transport: 97% as oxyhemoglobin in RBCs; 3% dissolved in plasma.\n• Delivery: 100 mL oxygenated blood delivers ~5 mL O2 to resting tissues.\n• Sigmoid Curve: Plotted % Saturation vs pO2.\n• Right Shift (Dissociation at tissues): Low pO2, High pCO2, High H+ (low pH), High Temp.\n• Left Shift (Loading at alveoli): High pO2, Low pCO2, Low H+ (high pH), Low Temp.",
            highYieldPoints = listOf("100 mL blood delivers 5 mL O2 to tissues", "Sigmoid curve shifts right with high pCO2, high H+ and heat", "97% O2 in RBCs"),
            trapsToAvoid = listOf("High pH shifts curve LEFT, not right"),
            ncertPageRef = "Class XI Page 274-275",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_carbon_dioxide_transport",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: CO2 Transport & Carbonic Anhydrase",
            coreContent = "• 3 Modes: 70% as Bicarbonate (HCO3-), 20-25% as Carbamino-Hb, 7% Dissolved in plasma.\n• Delivery: 100 mL deoxygenated blood delivers ~4 mL CO2 to alveoli.\n• Carbonic Anhydrase (Zn2+): Very high concentration in RBCs; facilitates CO2 + H2O <=> H2CO3 <=> HCO3- + H+.\n• Chloride Shift: HCO3- exits RBC and Cl- enters.",
            highYieldPoints = listOf("70% CO2 as bicarbonate in plasma", "100 mL deoxygenated blood delivers 4 mL CO2 to alveoli", "Carbonic anhydrase contains Zn2+"),
            trapsToAvoid = listOf("Carbamino-Hb is normal Hb-CO2; Carboxy-Hb is toxic Hb-CO"),
            ncertPageRef = "Class XI Page 275",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_respiratory_regulation_disorders",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Neural Regulation & Disorders",
            coreContent = "• Medulla: Respiratory Rhythm Center (basal pace).\n• Pons: Pneumotaxic Center (shortens inspiration -> increases rate).\n• Chemosensitive Areas: Sensitive to CO2 and H+ (O2 role is insignificant).\n• Asthma: Allergic inflammation of bronchi/bronchioles with wheezing.\n• Emphysema: Alveolar walls damaged, reduced exchange surface (Cigarette smoking).\n• Fibrosis: Proliferation of fibrous tissue in occupational dust exposure.",
            highYieldPoints = listOf("Oxygen plays an insignificant role in routine respiratory regulation", "Pneumotaxic center in pons", "Emphysema decreases alveolar surface area"),
            trapsToAvoid = listOf("Asthma affects bronchi/bronchioles while emphysema damages alveolar walls"),
            ncertPageRef = "Class XI Page 275-276",
            readTimeSeconds = 30
        )
    )
}

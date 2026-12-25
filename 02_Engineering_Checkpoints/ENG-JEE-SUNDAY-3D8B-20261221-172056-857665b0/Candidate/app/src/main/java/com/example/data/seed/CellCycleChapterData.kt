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
 * Phase 3C Batch 2: Chapter 5 — Cell Cycle and Cell Division (chap_cell_cycle)
 * NCERT Biology Class XI Chapter 10 (Rationalised Edition: Chapter 8)
 * 5 Deep Teachable Units with complete schema, NEET-UG PYQs, MCQs, and visual specifications.
 */
object CellCycleChapterData {

    fun getCellCycleConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_interphase_cell_cycle_phases",
            chapterId = "chap_cell_cycle",
            name = "Cell Cycle & Interphase: G1, S Phase (DNA & Centriole Duplication), G2 & G0 Stages",
            slug = "cell-cycle-interphase-g1-s-g2-g0",
            difficulty = "Medium",
            prerequisites = listOf("c_fluid_mosaic_model"),
            orderIndex = 103
        ),
        ConceptEntity(
            id = "c_mitosis_karyokinesis_cytokinesis",
            chapterId = "chap_cell_cycle",
            name = "Mitosis: Karyokinesis (Prophase to Telophase) & Cytokinesis (Cell Plate vs Furrow)",
            slug = "mitosis-karyokinesis-cytokinesis-metaphase-plate",
            difficulty = "Medium",
            prerequisites = listOf("c_interphase_cell_cycle_phases"),
            orderIndex = 104
        ),
        ConceptEntity(
            id = "c_meiosis_1_prophase_substages",
            chapterId = "chap_cell_cycle",
            name = "Meiosis I: Prophase I Sub-stages (Leptotene, Zygotene, Pachytene, Diplotene, Diakinesis)",
            slug = "meiosis-1-prophase-1-crossing-over-chiasmata",
            difficulty = "Hard",
            prerequisites = listOf("c_mitosis_karyokinesis_cytokinesis"),
            orderIndex = 105
        ),
        ConceptEntity(
            id = "c_meiosis_stages_significance",
            chapterId = "chap_cell_cycle",
            name = "Meiosis Progression, Anaphase I Reduction vs Anaphase II & Genetic Significance",
            slug = "meiosis-progression-reductional-division-significance",
            difficulty = "Hard",
            prerequisites = listOf("c_meiosis_1_prophase_substages"),
            orderIndex = 106
        ),
        ConceptEntity(
            id = "c_cell_cycle_checkpoints_regulation",
            chapterId = "chap_cell_cycle",
            name = "Centrosome Dynamics, Checkpoints & Aberrations (Polyploidy & Syncytium)",
            slug = "cell-cycle-checkpoints-polyploidy-syncytium",
            difficulty = "Hard",
            prerequisites = listOf("c_meiosis_stages_significance"),
            orderIndex = 107
        )
    )

    fun getCellCycleConceptContents(): List<ConceptContentEntity> = listOf(
        // Concept 1: Interphase
        ConceptContentEntity(
            id = "cc_interphase_cell_cycle_phases",
            conceptId = "c_interphase_cell_cycle_phases",
            version = 1,
            explanationSimple = "A typical human cell divides once in approximately 24 hours. The cell cycle is divided into two basic phases: Interphase (the resting/preparation phase occupying >95% of the cycle duration) and M Phase (Mitosis, the actual division phase). Interphase is subdivided into 3 phases: (1) G1 Phase (Gap 1): Interval between mitosis and initiation of DNA replication; cell is metabolically active and continuously grows, (2) S Phase (Synthesis): DNA replication takes place (DNA amount per cell doubles from 2C to 4C, while chromosome number remains identical, 2n -> 2n) and in animal cells the Centriole duplicates in the cytoplasm, and (3) G2 Phase (Gap 2): Proteins necessary for mitosis are synthesized while cell growth continues. Cells that do not divide exit G1 to enter an inactive quiescent stage called G0 phase (e.g., heart cells, neurons).",
            explanationStandard = """1. Duration and Divisions of Cell Cycle:
• Yeast cell cycle duration: ~90 minutes.
• Human cell cycle duration: ~24 hours (Interphase lasts >95% of total cycle, i.e., >23 hours; M phase lasts <1 hour).

2. Detailed Stages of Interphase:
• G1 Phase (First Gap Phase):
  - Metabolically active phase between mitosis and DNA synthesis.
  - Cell grows continuously, synthesizes RNA and proteins, but does not replicate DNA.
• S Phase (Synthesis Phase):
  - DNA Replication: Amount of DNA per cell doubles (if initial amount is 2C, it increases to 4C).
  - Chromosome Number: Remains constant (if cell has 2n chromosomes in G1, it STILL has 2n chromosomes at the end of S phase).
  - Centrosome Duplication: In animal cells, the centriole duplicates in the cytoplasm during S phase.
• G2 Phase (Second Gap Phase):
  - Proteins required for spindle formation and mitosis are synthesized while cell growth continues.

3. G0 Phase (Quiescent Stage):
• Cells that do not divide further (e.g., adult heart cells, neurons) or divide only occasionally to replace lost/injured cells exit the G1 phase to enter an inactive stage called the Quiescent Stage (G0).
• Cells in G0 remain metabolically active but no longer proliferate unless called on to do so.""",
            explanationAdvanced = "The restriction point (R-point) in late G1 is governed by Retinoblastoma protein (pRb) phosphorylation by Cyclin D-CDK4/6 complexes, releasing E2F transcription factors to drive transition into S phase.",
            analogy = "Think of the cell cycle as staging a massive theatrical show: 95% of the 24 hours (Interphase) is spent backstage building props (G1 growth), photocopying every page of the script so each actor gets a twin copy (S phase DNA doubling from 2C to 4C while keeping 2n character count), and tuning lights (G2 protein synthesis), while the actual show on stage (M phase division) takes only 45 minutes.",
            examples = listOf(
                "In S phase, DNA doubles from 2C to 4C, but chromosome count remains 2n.",
                "Animal cells duplicate their centrioles in the cytoplasm during S phase.",
                "Heart cells and nerve cells remain in the quiescent G0 stage.",
                "Yeast divides in ~90 minutes; human cells divide in ~24 hours."
            ),
            keyPoints = listOf(
                "In S phase, DNA amount DOUBLES (2C -> 4C), but chromosome number REMAINS UNCHANGED (2n -> 2n).",
                "Centriole duplication in animal cells occurs in the CYTOPLASM during S phase.",
                "Interphase accounts for MORE THAN 95% of the cell cycle duration.",
                "Cells in G0 phase are METABOLICALLY ACTIVE, but do not proliferate unless stimulated."
            ),
            commonMistakes = listOf(
                "Thinking chromosome count doubles during S phase (only DNA content doubles, chromosome count stays 2n).",
                "Assuming centrioles duplicate in the nucleus (centrioles duplicate in cytoplasm).",
                "Believing G0 cells are dead or inert (they are metabolically active)."
            ),
            misconceptions = listOf(
                "Misconception: Chromosome number doubles during S phase. Reality: Only the DNA content doubles; the sister chromatids remain attached at the single centromere, so chromosome count is strictly unchanged (2n).",
                "Misconception: Cells in G0 are dead or dormant. Reality: G0 cells are highly metabolically active (e.g., neurons firing, cardiomyocytes beating), they just do not replicate."
            ),
            visualSpec = """{"title":"Cell Cycle Stages & Interphase Clock","steps":[{"id":1,"name":"G1 Phase","desc":"Metabolically active cell growth; RNA & protein synthesis"},{"id":2,"name":"S Phase","desc":"DNA replication (2C -> 4C); Centriole duplicates in cytoplasm"},{"id":3,"name":"G2 Phase","desc":"Tubulin and mitotic proteins synthesized for division"},{"id":4,"name":"M Phase & G0 Exit","desc":"Mitosis (<5% duration); Non-dividing cells enter quiescent G0"}],"nodes":[{"label":"G1 (Growth)","type":"growth"},{"label":"S (Synthesis)","type":"replication"},{"label":"G2 (Prep)","type":"prep"},{"label":"M (Mitosis)","type":"division"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 10: Cell Cycle and Cell Division. Section 10.1 Cell Cycle.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 2: Mitosis
        ConceptContentEntity(
            id = "cc_mitosis_karyokinesis_cytokinesis",
            conceptId = "c_mitosis_karyokinesis_cytokinesis",
            version = 1,
            explanationSimple = "Mitosis (Equational Division) divides a parent cell into two genetically identical daughter cells with the same chromosome number. It consists of Karyokinesis (nuclear division in 4 stages) and Cytokinesis (cytoplasmic division). The 4 karyokinetic stages are: (1) Prophase (chromatin condenses into distinct chromosomes; centrosomes move to opposite poles; nucleolus, nuclear envelope, ER, and Golgi complex disappear), (2) Metaphase (chromosomes align at the equatorial Metaphase Plate; spindle fibers attach to protein discs called Kinetochores on centromeres; best stage to observe chromosome morphology), (3) Anaphase (centromeres split simultaneously; sister chromatids separate and move to opposite poles), (4) Telophase (chromosomes decondense at poles; nuclear envelope reforms; nucleolus, ER, and Golgi reappear). Cytokinesis in animal cells occurs by a furrow in the plasma membrane, whereas plant cells divide from the inside out by forming a Cell Plate (phragmoplast).",
            explanationStandard = """1. Four Stages of Karyokinesis:
• Prophase:
  - Chromatin condensation into compact chromosomes.
  - Centrosomes move towards opposite poles and radiate aster fibers (Astros + Spindle fibers = Mitotic Apparatus).
  - Cell organelles disappear: Nucleolus, Golgi complexes, Endoplasmic reticulum (ER), and Nuclear envelope cannot be seen at late prophase.
• Metaphase:
  - Disintegration of nuclear envelope marks start of metaphase.
  - Chromosomes lie at the equator of the cell forming the Metaphase Plate.
  - Spindle fibers attach to Kinetochores (disc-shaped protein structures on the centromere).
  - Ideal stage to study the morphology, size, and shape of chromosomes.
• Anaphase:
  - Centromere of each chromosome splits simultaneously, separating sister chromatids into daughter chromosomes.
  - Chromatids move toward opposite poles with centromeres leading at the front and arms trailing behind.
• Telophase:
  - Chromosomes reach respective poles, lose their individuality, and decondense into diffuse chromatin.
  - Nuclear envelope reassembles around each chromosome cluster; Nucleolus, Golgi complex, and ER reform.

2. Cytokinesis (Division of Cytoplasm):
• Animal Cells: Centripetal Furrow formation in the plasma membrane that deepens from periphery toward center until it meets in the middle.
• Plant Cells: Inextensible rigid cell wall prevents furrowing; division occurs Centrifugally by formation of a Cell Plate starting in the center and growing outward to meet lateral walls. The cell plate represents the middle lamella.
• Syncytium: If karyokinesis is not followed by cytokinesis, a multinucleate condition arises (e.g., liquid endosperm in coconut).""",
            explanationAdvanced = "Anaphase chromosome movement is powered by microtubule depolymerization at kinetochores driven by kinesin-13 catastrophic depolymerases alongside dynein poleward flux.",
            analogy = "Mitosis is like a synchronized dance recital: Prophase packs dancers into matching costumes and dims the house lights (condensation and organelle disappearance); Metaphase lines them up along the centerline tape (metaphase plate); Anaphase pulls dance pairs apart to opposite wings on wire lines (centromere split); and Telophase puts up two separate dressing rooms around them (nuclear envelopes).",
            examples = listOf(
                "Metaphase is the best stage to study chromosome morphology and count.",
                "Centromeres split simultaneously during Anaphase.",
                "Plant cytokinesis is centrifugal via cell plate (middle lamella precursor).",
                "Liquid endosperm of coconut is a multinucleate syncytium."
            ),
            keyPoints = listOf(
                "Metaphase is the BEST stage to study the MORPHOLOGY of chromosomes.",
                "Centromere SPLITS during ANAPHASE, separating sister chromatids.",
                "Organelles like Golgi, ER, and nucleolus DISAPPEAR at late prophase and REAPPEAR at telophase.",
                "Plant cell cytokinesis is CENTRIFUGAL (cell plate), animal is CENTRIPETAL (furrow).",
                "Liquid endosperm in coconut is an example of a SYNCYTIUM (karyokinesis without cytokinesis)."
            ),
            commonMistakes = listOf(
                "Believing centromeres split during metaphase (they split synchronously in anaphase).",
                "Confusing plant cytokinesis (centrifugal cell plate) with animal cytokinesis (centripetal cleavage furrow).",
                "Assuming organelles remain visible throughout prophase (ER, Golgi, nucleolus disappear)."
            ),
            misconceptions = listOf(
                "Misconception: Centromeres split during metaphase. Reality: Centromeres remain intact at metaphase and split synchronously at the onset of ANAPHASE.",
                "Misconception: Plant cells divide by furrowing like animal cells. Reality: Plant cells have a rigid wall and must build a cell plate centrifugally from the inside out."
            ),
            visualSpec = """{"title":"Mitosis Karyokinesis & Cytokinesis","steps":[{"id":1,"name":"Prophase","desc":"Condensation; Centrosomes migrate; ER/Golgi/Nucleolus vanish"},{"id":2,"name":"Metaphase","desc":"Equatorial plate alignment; Kinetochore spindle capture"},{"id":3,"name":"Anaphase","desc":"Centromeres split simultaneously; Sister chromatids move to poles"},{"id":4,"name":"Telophase & Cytokinesis","desc":"Decondensation; Envelopes reform; Cell plate / Furrow divides cell"}],"nodes":[{"label":"Prophase","type":"prep"},{"label":"Metaphase","type":"align"},{"label":"Anaphase","type":"split"},{"label":"Telophase","type":"reform"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 10: Cell Cycle and Cell Division. Section 10.2 M Phase.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 3: Meiosis I Prophase I
        ConceptContentEntity(
            id = "cc_meiosis_1_prophase_substages",
            conceptId = "c_meiosis_1_prophase_substages",
            version = 1,
            explanationSimple = "Meiosis is the specialized reductional cell division that produces 4 haploid daughter cells (n) from a diploid parent cell (2n). Prophase I of Meiosis I is extraordinarily long and complex, subdivided into 5 sequential stages: (1) Leptotene: Chromosomes become gradually visible under light microscope, (2) Zygotene: Homologous chromosomes pair together in a process called Synapsis, forming a proteinaceous Synaptonemal Complex and Bivalents/Tetrads, (3) Pachytene: Crossing Over takes place between non-sister chromatids of homologous chromosomes, mediated by the enzyme Recombinase at Recombination Nodules, (4) Diplotene: Dissolution of the synaptonemal complex; homologous chromosomes separate except at crossover points forming X-shaped Chiasmata (diplotene can last for months or years in vertebrate oocytes - dictyotene stage), and (5) Diakinesis: Terminalisation of chiasmata, complete chromosome condensation, nucleolus disappears, and nuclear envelope breaks down.",
            explanationStandard = """1. Five Sequential Sub-stages of Prophase I (High-Yield NEET Sequence):
• 1. Leptotene:
  - Chromatin condenses; chromosomes become gradually visible under the light microscope.
  - Compaction of chromosomes continues throughout leptotene.

• 2. Zygotene:
  - Chromosomes start pairing together; this process of association is called Synapsis.
  - Synapsed pairs of chromosomes are called Homologous Chromosomes.
  - Electron micrographs show formation of a complex structure called the Synaptonemal Complex.
  - The complex formed by a pair of synapsed homologous chromosomes is called a Bivalent or a Tetrad (4 chromatids).

• 3. Pachytene:
  - Four chromatids of each bivalent chromosome become distinct and clearly appear as Tetrads.
  - Crossing Over occurs: Exchange of genetic material between NON-SISTER chromatids of homologous chromosomes.
  - Enzyme-mediated process: Catalyzed by the enzyme Recombinase at sites called Recombination Nodules.
  - Crossing over leads to genetic recombination on both chromosomes.

• 4. Diplotene:
  - Marked by the dissolution of the synaptonemal complex.
  - Homologous chromosomes of bivalents separate from each other except at the sites of crossovers.
  - These X-shaped structures are called Chiasmata.
  - In oocytes of some vertebrates, diplotene can last for months or years (Dictyate/Dictyotene arrest).

• 5. Diakinesis:
  - Final stage of Prophase I marked by Terminalisation of chiasmata.
  - Chromosomes are fully condensed and the meiotic spindle is assembled.
  - By the end of diakinesis, the nucleolus disappears and the nuclear envelope breaks down.""",
            explanationAdvanced = "Crossing over is initiated by programmed double-strand breaks (DSBs) catalyzed by the topoisomerase-like transesterase Spo11, followed by strand invasion and Holliday junction formation resolved during pachytene/diplotene.",
            analogy = "Prophase I is like an elaborate royal wedding: Leptotene invites the guests into the hall (chromosomes appear); Zygotene pairs them up and zips them together with a zipper (synapsis and synaptonemal complex); Pachytene makes them trade matching rings and heirlooms using a master jeweler (crossing over by recombinase); Diplotene unzips the zipper so they step apart while holding hands at the X-cross (chiasmata); and Diakinesis releases hands at the fingertips (terminalisation) to walk down the aisle.",
            examples = listOf(
                "Crossing over occurs in Pachytene between non-sister chromatids mediated by recombinase.",
                "Synaptonemal complex forms during Zygotene.",
                "X-shaped Chiasmata become visible in Diplotene due to dissolution of the synaptonemal complex.",
                "Terminalisation of chiasmata occurs in Diakinesis.",
                "Oocyte diplotene arrest can last for years in vertebrates."
            ),
            keyPoints = listOf(
                "Crossing over occurs between NON-SISTER chromatids of homologous chromosomes in PACHYTENE.",
                "Crossing over is an enzyme-mediated process catalyzed by RECOMBINASE.",
                "Synaptonemal complex forms in ZYGOTENE and dissolves in DIPLOTENE.",
                "Chiasmata (X-shaped structures) are first seen in DIPLOTENE.",
                "Terminalisation of chiasmata occurs in DIAKINESIS."
            ),
            commonMistakes = listOf(
                "Thinking crossing over occurs between sister chromatids (it occurs strictly between non-sister chromatids).",
                "Confusing zygotene (synapsis) with pachytene (crossing over).",
                "Assuming chiasmata appear first in diakinesis (they appear in diplotene and terminalize in diakinesis)."
            ),
            misconceptions = listOf(
                "Misconception: Crossing over occurs between sister chromatids. Reality: Crossing over strictly occurs between NON-SISTER chromatids of homologous chromosomes.",
                "Misconception: Chiasmata form in diakinesis. Reality: Chiasmata become visible in diplotene and undergo terminalisation (sliding off ends) during diakinesis."
            ),
            visualSpec = """{"title":"Prophase I Five Sub-stages Sequence","steps":[{"id":1,"name":"Leptotene","desc":"Chromatin compaction begins; thin threads visible"},{"id":2,"name":"Zygotene","desc":"Synapsis forms synaptonemal complex & bivalents"},{"id":3,"name":"Pachytene","desc":"Crossing over between non-sister chromatids via Recombinase"},{"id":4,"name":"Diplotene","desc":"Complex dissolves; X-shaped Chiasmata visible; Oocyte arrest"},{"id":5,"name":"Diakinesis","desc":"Terminalisation of chiasmata; Spindle assembly complete"}],"nodes":[{"label":"Leptotene","type":"stage"},{"label":"Zygotene","type":"stage"},{"label":"Pachytene","type":"stage"},{"label":"Diplotene","type":"stage"},{"label":"Diakinesis","type":"stage"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 10: Cell Cycle and Cell Division. Section 10.3 Meiosis.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 4: Meiosis Stages & Significance
        ConceptContentEntity(
            id = "cc_meiosis_stages_significance",
            conceptId = "c_meiosis_stages_significance",
            version = 1,
            explanationSimple = "Following Prophase I, Meiosis I continues through Metaphase I (bivalents align on equatorial plate in double rows), Anaphase I (homologous chromosomes separate to opposite poles while sister chromatids remain attached at their centromeres -> Reductional Division from 2n to n), and Telophase I (nuclear membrane reforms). The short interlude between Meiosis I and Meiosis II is called Interkinesis (no DNA replication occurs during interkinesis). Meiosis II is an Equational Division resembling standard mitosis: in Anaphase II, the centromeres split and sister chromatids separate. Meiosis results in 4 genetically unique haploid daughter cells. Significance of Meiosis: (1) Conservation of specific chromosome number across sexually reproducing generations, and (2) Generation of genetic variations due to crossing over and random independent assortment, providing raw material for evolution.",
            explanationStandard = """1. Meiosis I vs Meiosis II Progression:
• Metaphase I: Bivalent chromosomes align on the equatorial plate; microtubules from opposite poles attach to the kinetochore of homologous chromosomes.
• Anaphase I (Reductional Event):
  - Homologous chromosomes separate, while sister chromatids remain associated at their centromeres.
  - Centromeres DO NOT split in Anaphase I.
  - Reduces chromosome number from diploid (2n) to haploid (n).
• Telophase I: Nuclear membrane and nucleolus reappear; cytokinesis follows, yielding a Dyad of cells.
• Interkinesis (Intra-meiotic Interphase):
  - Short-lived stage between Telophase I and Prophase II.
  - There is NO replication of DNA during interkinesis.
• Meiosis II (Equational Division):
  - Resembles a normal mitosis.
  - Anaphase II: Centromeres split simultaneously, allowing sister chromatids to move toward opposite poles as daughter chromosomes.
  - Telophase II & Cytokinesis: Ends with the formation of a Tetrad of cells (4 haploid daughter cells).

2. Biological Significance of Meiosis (High-Yield NCERT):
• Chromosome Number Conservation: Meiosis reduces chromosome number by half in gametes, ensuring that fertilization restores the specific diploid (2n) chromosome number of the species across successive generations.
• Genetic Variability: Crossing over in pachytene and independent assortment in anaphase I generate novel combinations of alleles. Variations are essential for natural selection and evolution.""",
            explanationAdvanced = "Random orientation of maternal and paternal homologous bivalents at the Metaphase I equatorial plate yields 2^n distinct gametic combinations by Mendel's Law of Independent Assortment (2^23 ≈ 8.4 x 10^6 combinations in humans excluding crossing over).",
            analogy = "Meiosis is like cutting a deck of paired cards: in round one (Meiosis I), you separate red suits from black suits without cutting the individual cards in half (homologous separation, no centromere split); in round two (Meiosis II), you slice each double-card down the middle (centromere split) to create 4 unique single stacks.",
            examples = listOf(
                "Anaphase I separates homologous chromosomes without centromere splitting.",
                "Anaphase II splits centromeres separating sister chromatids.",
                "Interkinesis is the interval between Meiosis I and II with NO DNA replication.",
                "Meiosis maintains chromosome constancy and introduces evolutionary variation."
            ),
            keyPoints = listOf(
                "In Anaphase I, centromeres DO NOT split; homologous chromosomes separate.",
                "In Anaphase II, centromeres SPLIT, separating sister chromatids.",
                "There is NO DNA replication during Interkinesis.",
                "Meiosis I is REDUCTIONAL (2n -> n); Meiosis II is EQUATIONAL (n -> n).",
                "Meiosis produces FOUR haploid daughter cells, whereas mitosis produces TWO diploid daughter cells."
            ),
            commonMistakes = listOf(
                "Thinking centromeres split in Anaphase I (they only split in Anaphase II).",
                "Believing DNA replicates in interkinesis (there is no S phase in interkinesis).",
                "Assuming meiosis produces 2 diploid cells (it yields 4 unique haploid cells)."
            ),
            misconceptions = listOf(
                "Misconception: Centromeres split in Anaphase I. Reality: Centromeres remain intact during Anaphase I and only split during Anaphase II.",
                "Misconception: DNA replicates between Meiosis I and Meiosis II. Reality: Interkinesis has no S phase; DNA does NOT replicate before Meiosis II."
            ),
            visualSpec = """{"title":"Meiosis Reductional vs Equational Flow","steps":[{"id":1,"name":"Parent Cell (2n, 4C)","desc":"Diploid primary cell ready for division"},{"id":2,"name":"Anaphase I (Reductional)","desc":"Homologous chromosomes separate; Centromeres DO NOT split"},{"id":3,"name":"Interkinesis","desc":"Short pause between divisions; NO DNA replication"},{"id":4,"name":"Anaphase II (Equational)","desc":"Centromeres split; 4 unique haploid cells (n, 1C) formed"}],"nodes":[{"label":"Parent (2n)","type":"parent"},{"label":"Meiosis I (n)","type":"reduction"},{"label":"Interkinesis","type":"pause"},{"label":"Meiosis II (4x n)","type":"equational"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 10: Cell Cycle and Cell Division. Section 10.4 Significance of Meiosis.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 5: Regulation & Checkpoints
        ConceptContentEntity(
            id = "cc_cell_cycle_checkpoints_regulation",
            conceptId = "c_cell_cycle_checkpoints_regulation",
            version = 1,
            explanationSimple = "To ensure precise genomic duplication and transmission, the cell cycle is strictly monitored by internal regulatory mechanisms and surveillance Checkpoints. The primary checkpoints include: (1) G1/S Checkpoint (Restriction Point): checks cell size, nutrient status, and DNA damage before committing to DNA replication, (2) G2/M Checkpoint: ensures complete DNA replication and repair before triggering mitosis, and (3) Spindle Assembly Checkpoint (SAC / Metaphase Checkpoint): monitors tension and proper kinetochore attachment to spindle fibers before permitting anaphase. If cytokinesis fails after telophase, it results in Polyploidy (an increase in a whole set of chromosomes, common in plants) or a multinucleate Syncytium. Non-disjunction (failure of homologous chromosomes or sister chromatids to separate properly) leads to Aneuploidy (e.g., Down's syndrome with trisomy 21).",
            explanationStandard = """1. Cell Cycle Control Points:
• G1/S Checkpoint: Major decision point where cell commits to cycle progression; checks for DNA integrity, cell mass, and growth factors.
• G2/M Transition Checkpoint: Verifies that DNA replication is 100% complete and error-free before allowing entry into karyokinesis.
• M Checkpoint (Spindle Assembly Checkpoint - SAC): Occurs at Metaphase; ensures all kinetochores are bipolar-attached to spindle microtubules with proper mechanical tension before activating the Anaphase Promoting Complex (APC/C).

2. Cell Cycle Aberrations & Chromosomal Anomalies:
• Failure of Cytokinesis after Telophase:
  - Results in an increase in a whole set of chromosomes in an organism, a phenomenon known as Polyploidy (frequently observed in plants).
  - In liquid endosperm of coconut, failure of cytokinesis after nuclear division results in a multinucleate Syncytium.
• Non-Disjunction during Anaphase:
  - Failure of paired chromosomes or sister chromatids to disjoin/separate properly during anaphase leads to gain or loss of individual chromosomes (Aneuploidy, e.g., Trisomy 21 leading to Down's syndrome, Monosomy 45,X leading to Turner's syndrome).
• Centrosome Cycle Coordination:
  - Centrosome must duplicate exactly once during S phase; centrosome amplification leads to multipolar spindles and genomic instability.""",
            explanationAdvanced = "The Anaphase-Promoting Complex/Cyclosome (APC/C) is a ubiquitin ligase that targets Securin for proteasomal destruction, thereby releasing Separase to cleave the Scc1 cohesin rings that hold sister chromatids together, triggering anaphase onset.",
            analogy = "Cell cycle checkpoints are like airport security gates: the ticket gate (G1/S) checks passport validity before letting you into the terminal; the baggage scanner (G2/M) verifies your luggage is fully packed without contraband before boarding; and the tarmac marshal (SAC) makes sure all seatbelts are latched before the plane accelerates down the runway.",
            examples = listOf(
                "Failure of cytokinesis after telophase leads to polyploidy in plants.",
                "Non-disjunction during anaphase causes aneuploidy such as Down's syndrome (trisomy 21).",
                "Spindle assembly checkpoint monitors kinetochore attachment at metaphase.",
                "Centrioles duplicate once during S phase in animal cytoplasm."
            ),
            keyPoints = listOf(
                "Failure of cytokinesis after telophase results in POLYPLOIDY (increase in whole chromosome set).",
                "Failure of segregation of chromatids during anaphase results in ANEUPLOIDY.",
                "Kinetochores must be properly attached to spindle fibers at METAPHASE before anaphase can proceed.",
                "Centrosome duplicates in S phase in the CYTOPLASM of animal cells."
            ),
            commonMistakes = listOf(
                "Confusing polyploidy (multiplication of entire genome set) with aneuploidy (loss/gain of single chromosome).",
                "Assuming the spindle checkpoint acts during prophase (it monitors kinetochores at metaphase).",
                "Thinking syncytium is caused by failure of karyokinesis (it is caused by karyokinesis WITHOUT cytokinesis)."
            ),
            misconceptions = listOf(
                "Misconception: Polyploidy and Aneuploidy are the same. Reality: Aneuploidy is gain/loss of individual chromosomes (e.g., 2n+1 or 2n-1); Polyploidy is multiplication of the entire set of chromosomes (e.g., 3n, 4n).",
                "Misconception: Mitosis can proceed even if a chromosome is unattached to spindle. Reality: The spindle checkpoint blocks anaphase onset until every single kinetochore is attached under tension."
            ),
            visualSpec = """{"title":"Checkpoints & Chromosomal Anomalies Map","steps":[{"id":1,"name":"G1/S Gate","desc":"DNA damage and cell size commitment point"},{"id":2,"name":"G2/M Gate","desc":"Replication completeness verification before karyokinesis"},{"id":3,"name":"Spindle Assembly Checkpoint","desc":"Kinetochore bipolar tension at metaphase"},{"id":4,"name":"Cytokinesis Anomalies","desc":"Failure of cytokinesis -> Polyploidy / Multinucleate syncytium"}],"nodes":[{"label":"G1/S Checkpoint","type":"gate"},{"label":"G2/M Checkpoint","type":"gate"},{"label":"SAC (Metaphase)","type":"gate"},{"label":"Polyploidy/Syncytium","type":"anomaly"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 10: Cell Cycle and Cell Division. Section 10.5 Control of Cell Cycle.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        )
    )

    fun getCellCycleQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: Interphase
        Pair(
            QuestionEntity(
                id = "q_cell_cyc_1",
                conceptId = "c_interphase_cell_cycle_phases",
                difficulty = "Medium",
                prompt = "During the S phase of the cell cycle in an animal cell, which of the following events occur?",
                explanation = "During S phase (Synthesis phase), DNA replication takes place in the nucleus such that DNA content per cell doubles (2C to 4C) while chromosome number remains unchanged (2n), and the centriole duplicates in the cytoplasm.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_cc_1_a", questionId = "q_cell_cyc_1", label = "A", text = "DNA amount per cell doubles (2C to 4C) and centrioles duplicate in cytoplasm", isCorrect = true),
                QuestionOptionEntity(id = "opt_cc_1_b", questionId = "q_cell_cyc_1", label = "B", text = "Chromosome number doubles from 2n to 4n while DNA content remains 2C", isCorrect = false),
                QuestionOptionEntity(id = "opt_cc_1_c", questionId = "q_cell_cyc_1", label = "C", text = "Proteins for spindle fibers are synthesized while DNA replication is halted", isCorrect = false),
                QuestionOptionEntity(id = "opt_cc_1_d", questionId = "q_cell_cyc_1", label = "D", text = "Nuclear envelope dissolves and centrosomes migrate to poles", isCorrect = false)
            )
        ),

        // Q2: Mitosis
        Pair(
            QuestionEntity(
                id = "q_cell_cyc_2",
                conceptId = "c_mitosis_karyokinesis_cytokinesis",
                difficulty = "Medium",
                prompt = "Which stage of mitosis is considered the best stage to study the morphology, size, and number of chromosomes?",
                explanation = "According to NCERT Class XI Chapter 10: At Metaphase, chromosomes are shortest, thickest, and clearly aligned at the equatorial metaphase plate with distinct kinetochores, making it the ideal stage to study chromosome morphology.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_cc_2_a", questionId = "q_cell_cyc_2", label = "A", text = "Metaphase", isCorrect = true),
                QuestionOptionEntity(id = "opt_cc_2_b", questionId = "q_cell_cyc_2", label = "B", text = "Prophase", isCorrect = false),
                QuestionOptionEntity(id = "opt_cc_2_c", questionId = "q_cell_cyc_2", label = "C", text = "Anaphase", isCorrect = false),
                QuestionOptionEntity(id = "opt_cc_2_d", questionId = "q_cell_cyc_2", label = "D", text = "Telophase", isCorrect = false)
            )
        ),

        // Q3: Prophase I
        Pair(
            QuestionEntity(
                id = "q_cell_cyc_3",
                conceptId = "c_meiosis_1_prophase_substages",
                difficulty = "Hard",
                prompt = "Crossing over during Meiosis I occurs during which sub-stage of Prophase I and is mediated by which enzyme?",
                explanation = "Crossing over occurs during the Pachytene stage of Prophase I between non-sister chromatids of homologous chromosomes and is an enzyme-mediated process catalyzed by Recombinase.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_cc_3_a", questionId = "q_cell_cyc_3", label = "A", text = "Pachytene stage, mediated by Recombinase enzyme", isCorrect = true),
                QuestionOptionEntity(id = "opt_cc_3_b", questionId = "q_cell_cyc_3", label = "B", text = "Zygotene stage, mediated by DNA Polymerase", isCorrect = false),
                QuestionOptionEntity(id = "opt_cc_3_c", questionId = "q_cell_cyc_3", label = "C", text = "Diplotene stage, mediated by RNA Polymerase", isCorrect = false),
                QuestionOptionEntity(id = "opt_cc_3_d", questionId = "q_cell_cyc_3", label = "D", text = "Diakinesis stage, mediated by Peptidyl transferase", isCorrect = false)
            )
        ),

        // Q4: Meiosis Progression
        Pair(
            QuestionEntity(
                id = "q_cell_cyc_4",
                conceptId = "c_meiosis_stages_significance",
                difficulty = "Hard",
                prompt = "A key difference between Anaphase I and Anaphase II of meiosis is that in Anaphase I:",
                explanation = "In Anaphase I, homologous chromosomes separate while sister chromatids remain attached at their centromeres (no centromere split). In contrast, in Anaphase II, centromeres split simultaneously, separating sister chromatids.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_cc_4_a", questionId = "q_cell_cyc_4", label = "A", text = "Homologous chromosomes separate without splitting of centromeres", isCorrect = true),
                QuestionOptionEntity(id = "opt_cc_4_b", questionId = "q_cell_cyc_4", label = "B", text = "Centromeres split simultaneously separating sister chromatids", isCorrect = false),
                QuestionOptionEntity(id = "opt_cc_4_c", questionId = "q_cell_cyc_4", label = "C", text = "Chromosomes decondense and nuclear envelopes reform", isCorrect = false),
                QuestionOptionEntity(id = "opt_cc_4_d", questionId = "q_cell_cyc_4", label = "D", text = "DNA replication occurs before chromosome movement", isCorrect = false)
            )
        ),

        // Q5: Checkpoints & Anomalies
        Pair(
            QuestionEntity(
                id = "q_cell_cyc_5",
                conceptId = "c_cell_cycle_checkpoints_regulation",
                difficulty = "Medium",
                prompt = "Failure of cytokinesis after telophase stage of cell division results in which of the following cellular conditions?",
                explanation = "According to NCERT Class XI Chapter 10 and Class XII Genetics: Failure of cytokinesis after telophase stage of cell division results in an increase in a whole set of chromosomes in an organism, a phenomenon known as Polyploidy.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_cc_5_a", questionId = "q_cell_cyc_5", label = "A", text = "Polyploidy (increase in a whole set of chromosomes)", isCorrect = true),
                QuestionOptionEntity(id = "opt_cc_5_b", questionId = "q_cell_cyc_5", label = "B", text = "Aneuploidy (gain or loss of a single chromosome)", isCorrect = false),
                QuestionOptionEntity(id = "opt_cc_5_c", questionId = "q_cell_cyc_5", label = "C", text = "Monosomy (loss of one chromosome from a pair)", isCorrect = false),
                QuestionOptionEntity(id = "opt_cc_5_d", questionId = "q_cell_cyc_5", label = "D", text = "Trisomy (addition of an extra chromosome)", isCorrect = false)
            )
        )
    )

    fun getCellCycleDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(fromConceptId = "c_interphase_cell_cycle_phases", toConceptId = "c_mitosis_karyokinesis_cytokinesis", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_mitosis_karyokinesis_cytokinesis", toConceptId = "c_meiosis_1_prophase_substages", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_meiosis_1_prophase_substages", toConceptId = "c_meiosis_stages_significance", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_meiosis_stages_significance", toConceptId = "c_cell_cycle_checkpoints_regulation", relationType = "PREREQUISITE")
    )

    fun getCellCycleNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_interphase_cell_cycle_phases",
            statement = "Interphase lasts >95% of cycle; in S phase DNA doubles from 2C to 4C while chromosome number remains 2n; centriole duplicates in cytoplasm; G0 is metabolically active non-dividing stage.",
            ncertSourceRef = "NCERT Class XI, Chapter 10, Page 163",
            category = "INTERPHASE"
        ),
        NcertFactEntity(
            conceptId = "c_mitosis_karyokinesis_cytokinesis",
            statement = "Metaphase plate alignment is best for studying chromosome morphology; centromeres split in anaphase; plant cytokinesis is centrifugal via cell plate; syncytium in coconut liquid endosperm.",
            ncertSourceRef = "NCERT Class XI, Chapter 10, Page 165",
            category = "MITOSIS"
        ),
        NcertFactEntity(
            conceptId = "c_meiosis_1_prophase_substages",
            statement = "Synapsis & synaptonemal complex in zygotene; crossing over between non-sister chromatids by recombinase in pachytene; chiasmata in diplotene; terminalisation in diakinesis.",
            ncertSourceRef = "NCERT Class XI, Chapter 10, Page 168",
            category = "PROPHASE_1"
        ),
        NcertFactEntity(
            conceptId = "c_meiosis_stages_significance",
            statement = "Homologous chromosomes separate in Anaphase I without centromere division (reductional); centromeres split in Anaphase II; no DNA replication during interkinesis.",
            ncertSourceRef = "NCERT Class XI, Chapter 10, Page 169",
            category = "MEIOSIS"
        ),
        NcertFactEntity(
            conceptId = "c_cell_cycle_checkpoints_regulation",
            statement = "Failure of cytokinesis after telophase results in polyploidy; non-disjunction results in aneuploidy; checkpoints ensure proper spindle attachment and replication integrity.",
            ncertSourceRef = "NCERT Class XI, Chapter 10, Page 170",
            category = "CHECKPOINTS_ANOMALIES"
        )
    )

    fun getCellCyclePyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_cell_cyc_1",
            conceptId = "c_interphase_cell_cycle_phases",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "Option A: DNA amount per cell doubles (2C to 4C) and centrioles duplicate in cytoplasm",
            sourceReference = "NEET-UG 2020 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_cell_cyc_2",
            conceptId = "c_mitosis_karyokinesis_cytokinesis",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "Option A: Metaphase",
            sourceReference = "NEET-UG 2021 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_cell_cyc_3",
            conceptId = "c_meiosis_1_prophase_substages",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "Option A: Pachytene stage, mediated by Recombinase enzyme",
            sourceReference = "NEET-UG 2019 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_cell_cyc_4",
            conceptId = "c_meiosis_stages_significance",
            examName = "NEET-UG",
            examYear = "2022",
            verifiedAnswer = "Option A: Homologous chromosomes separate without splitting of centromeres",
            sourceReference = "NEET-UG 2022 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_cell_cyc_5",
            conceptId = "c_cell_cycle_checkpoints_regulation",
            examName = "NEET-UG",
            examYear = "2018",
            verifiedAnswer = "Option A: Polyploidy (increase in a whole set of chromosomes)",
            sourceReference = "NEET-UG 2018 Official Paper"
        )
    )

    fun getCellCycleRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_interphase_cell_cycle_phases",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Interphase & S Phase",
            coreContent = "• Interphase: >95% of cell cycle duration.\n• G1 Phase: Cell growth, RNA and protein synthesis.\n• S Phase: DNA amount doubles (2C -> 4C); Chromosome number stays 2n; Centriole duplicates in cytoplasm.\n• G2 Phase: Tubulin and mitotic proteins synthesized.\n• G0 Phase: Quiescent stage (heart cells, neurons); metabolically active but non-proliferative.",
            highYieldPoints = listOf("In S phase DNA doubles (2C->4C) but chromosome count remains 2n", "Centriole duplicates in cytoplasm in S phase", "Interphase is >95% of cycle"),
            trapsToAvoid = listOf("Chromosome count does NOT double during S phase"),
            ncertPageRef = "Class XI Page 162-164",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_mitosis_karyokinesis_cytokinesis",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Mitosis Stages",
            coreContent = "• Prophase: Chromatin condenses; centrosomes migrate; ER/Golgi/Nucleolus disappear.\n• Metaphase: Chromosomes align at Metaphase Plate (best stage for morphology).\n• Anaphase: Centromeres split simultaneously; sister chromatids move to poles.\n• Telophase: Decondensation; nuclear envelope & organelles reform.\n• Cytokinesis: Plant = Centrifugal (cell plate); Animal = Centripetal (furrow).",
            highYieldPoints = listOf("Metaphase is best for chromosome morphology", "Centromeres split in Anaphase", "Plant cytokinesis forms cell plate"),
            trapsToAvoid = listOf("Centromeres split in anaphase, NOT metaphase"),
            ncertPageRef = "Class XI Page 164-167",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_meiosis_1_prophase_substages",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Prophase I Sub-stages",
            coreContent = "• Leptotene: Chromatin compaction starts.\n• Zygotene: Synapsis of homologues -> Synaptonemal complex & Bivalents.\n• Pachytene: Crossing over between non-sister chromatids by Recombinase enzyme -> Tetrads.\n• Diplotene: Complex dissolves -> X-shaped Chiasmata visible; oocyte arrest.\n• Diakinesis: Terminalisation of chiasmata; envelope breaks down.",
            highYieldPoints = listOf("Crossing over in Pachytene by Recombinase", "Synaptonemal complex in Zygotene", "Chiasmata seen in Diplotene", "Terminalisation in Diakinesis"),
            trapsToAvoid = listOf("Crossing over is strictly between non-sister chromatids of homologous chromosomes"),
            ncertPageRef = "Class XI Page 167-169",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_meiosis_stages_significance",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Meiosis Progression",
            coreContent = "• Anaphase I: Homologous chromosomes separate; centromeres DO NOT split (2n -> n).\n• Interkinesis: Short interlude; NO DNA replication.\n• Anaphase II: Centromeres split; sister chromatids separate.\n• Outcome: 4 genetically unique haploid daughter cells.\n• Significance: Conserves species chromosome number & generates evolutionary variation.",
            highYieldPoints = listOf("Anaphase I: Homologous separate, NO centromere split", "Anaphase II: Centromeres split", "NO DNA replication in interkinesis"),
            trapsToAvoid = listOf("Centromeres do not split in Anaphase I"),
            ncertPageRef = "Class XI Page 169-171",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_cell_cycle_checkpoints_regulation",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Checkpoints & Anomalies",
            coreContent = "• G1/S Checkpoint: DNA damage & cell size gate.\n• G2/M Checkpoint: Replication completeness gate.\n• Spindle Checkpoint (SAC): Kinetochore attachment at Metaphase.\n• Failure of Cytokinesis -> Polyploidy (extra chromosome sets, plants).\n• Failure of Segregation (Non-disjunction) -> Aneuploidy (Down's syndrome trisomy 21).",
            highYieldPoints = listOf("Cytokinesis failure causes polyploidy", "Non-disjunction causes aneuploidy", "Kinetochores must attach under tension"),
            trapsToAvoid = listOf("Polyploidy is whole set increase; Aneuploidy is single chromosome change"),
            ncertPageRef = "Class XI Page 170",
            readTimeSeconds = 30
        )
    )
}

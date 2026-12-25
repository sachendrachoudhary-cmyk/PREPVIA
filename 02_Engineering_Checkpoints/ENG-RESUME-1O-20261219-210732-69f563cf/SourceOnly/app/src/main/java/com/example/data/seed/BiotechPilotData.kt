package com.example.data.seed

import com.example.data.model.ConceptContentEntity
import com.example.data.model.ConceptDependencyEntity
import com.example.data.model.ConceptEntity
import com.example.data.model.ContentQueueItemEntity
import com.example.data.model.NcertFactEntity
import com.example.data.model.PyqMappingEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity
import java.util.UUID

object BiotechPilotData {
    val CHAPTER_ID = "chap_biotech_principles"

    fun getBiotechConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_restriction_enzymes",
            chapterId = CHAPTER_ID,
            name = "Restriction Endonucleases & Molecular Scissors",
            slug = "restriction-endonucleases-molecular-scissors",
            difficulty = "Hard",
            prerequisites = listOf("c_dna_replication"),
            orderIndex = 11
        ),
        ConceptEntity(
            id = "c_cloning_vectors",
            chapterId = CHAPTER_ID,
            name = "Cloning Vectors & pBR322 Plasmid Architecture",
            slug = "cloning-vectors-pbr322-plasmid",
            difficulty = "Hard",
            prerequisites = listOf("c_restriction_enzymes"),
            orderIndex = 12
        ),
        ConceptEntity(
            id = "c_competent_hosts",
            chapterId = CHAPTER_ID,
            name = "Competent Host Transformation & Gene Transfer",
            slug = "competent-host-transformation-gene-transfer",
            difficulty = "Medium",
            prerequisites = listOf("c_cloning_vectors"),
            orderIndex = 13
        ),
        ConceptEntity(
            id = "c_pcr_amplification",
            chapterId = CHAPTER_ID,
            name = "Polymerase Chain Reaction (PCR) & Taq Polymerase",
            slug = "pcr-amplification-taq-polymerase",
            difficulty = "Medium",
            prerequisites = listOf("c_dna_replication"),
            orderIndex = 14
        ),
        ConceptEntity(
            id = "c_bioreactors_downstream",
            chapterId = CHAPTER_ID,
            name = "Bioreactors & Downstream Processing",
            slug = "bioreactors-downstream-processing",
            difficulty = "Medium",
            prerequisites = listOf("c_competent_hosts"),
            orderIndex = 15
        )
    )

    fun getBiotechDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(
            id = "dep_re_dna",
            fromConceptId = "c_dna_replication",
            toConceptId = "c_restriction_enzymes",
            relationType = "PREREQUISITE",
            note = "Phosphodiester backbone and double helix polarity are essential to understand restriction cleavage."
        ),
        ConceptDependencyEntity(
            id = "dep_vec_re",
            fromConceptId = "c_restriction_enzymes",
            toConceptId = "c_cloning_vectors",
            relationType = "PREREQUISITE",
            note = "Restriction enzyme cleavage creates matching sticky ends required for vector ligation."
        ),
        ConceptDependencyEntity(
            id = "dep_host_vec",
            fromConceptId = "c_cloning_vectors",
            toConceptId = "c_competent_hosts",
            relationType = "PREREQUISITE",
            note = "Recombinant vector must be introduced into a competent host for replication."
        ),
        ConceptDependencyEntity(
            id = "dep_pcr_dna",
            fromConceptId = "c_dna_replication",
            toConceptId = "c_pcr_amplification",
            relationType = "PREREQUISITE",
            note = "PCR relies on primer annealing and DNA polymerase 5' to 3' extension."
        ),
        ConceptDependencyEntity(
            id = "dep_bio_host",
            fromConceptId = "c_competent_hosts",
            toConceptId = "c_bioreactors_downstream",
            relationType = "PREREQUISITE",
            note = "Transformed host cultures are scaled up in large bioreactors for commercial product extraction."
        ),
        ConceptDependencyEntity(
            id = "dep_confused_re_exo",
            fromConceptId = "c_restriction_enzymes",
            toConceptId = "c_cloning_vectors",
            relationType = "COMMONLY_CONFUSED",
            note = "Exonucleases cut at ends; Endonucleases cut internally at specific palindromic recognition sequences."
        )
    )

    fun getBiotechNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            id = "fact_re_1",
            conceptId = "c_restriction_enzymes",
            category = "DEFINITION",
            statement = "Restriction endonucleases inspect the length of DNA and bind to specific recognition palindromic nucleotide sequences.",
            ncertSourceRef = "NCERT Biology Class XII, Page 195"
        ),
        NcertFactEntity(
            id = "fact_re_2",
            conceptId = "c_restriction_enzymes",
            category = "SEQUENCE",
            statement = "EcoRI recognizes 5'-GAATTC-3' and cuts between G and A on both strands, generating 5' single-stranded overhanging sticky ends.",
            ncertSourceRef = "NCERT Biology Class XII, Page 196"
        ),
        NcertFactEntity(
            id = "fact_re_3",
            conceptId = "c_restriction_enzymes",
            category = "EXCEPTION",
            statement = "HindII was the first isolated restriction endonuclease; it always cuts DNA at a specific point by recognizing a specific sequence of 6 base pairs.",
            ncertSourceRef = "NCERT Biology Class XII, Page 195"
        ),
        NcertFactEntity(
            id = "fact_vec_1",
            conceptId = "c_cloning_vectors",
            category = "STRUCTURE",
            statement = "pBR322 plasmid contains origin of replication (ori), antibiotic resistance genes (ampR and tetR), and rop gene encoding proteins for plasmid replication.",
            ncertSourceRef = "NCERT Biology Class XII, Page 199"
        ),
        NcertFactEntity(
            id = "fact_vec_2",
            conceptId = "c_cloning_vectors",
            category = "PROCESS",
            statement = "Insertional inactivation of beta-galactosidase gene (lacZ) in presence of chromogenic substrate produces white recombinant colonies and blue non-recombinant colonies.",
            ncertSourceRef = "NCERT Biology Class XII, Page 200"
        ),
        NcertFactEntity(
            id = "fact_host_1",
            conceptId = "c_competent_hosts",
            category = "PROCESS",
            statement = "Bacterial cells are made competent by treating with divalent calcium ions (Ca2+) followed by heat shock at 42°C and rapid ice chilling.",
            ncertSourceRef = "NCERT Biology Class XII, Page 200"
        ),
        NcertFactEntity(
            id = "fact_host_2",
            conceptId = "c_competent_hosts",
            category = "COMPARISON",
            statement = "Microinjection directly introduces recombinant DNA into animal egg nucleus, whereas Biolistics (Gene Gun) shoots gold/tungsten coated micro-particles into plant cells.",
            ncertSourceRef = "NCERT Biology Class XII, Page 201"
        ),
        NcertFactEntity(
            id = "fact_pcr_1",
            conceptId = "c_pcr_amplification",
            category = "SEQUENCE",
            statement = "PCR consists of 3 sequential steps: 1. Denaturation (94°C), 2. Annealing (54°C), 3. Extension (72°C) catalyzed by thermostable Taq DNA polymerase.",
            ncertSourceRef = "NCERT Biology Class XII, Page 202"
        ),
        NcertFactEntity(
            id = "fact_pcr_2",
            conceptId = "c_pcr_amplification",
            category = "FACT",
            statement = "Taq polymerase is isolated from the thermophilic bacterium Thermus aquaticus and remains active during high temperature denaturation.",
            ncertSourceRef = "NCERT Biology Class XII, Page 202"
        ),
        NcertFactEntity(
            id = "fact_bio_1",
            conceptId = "c_bioreactors_downstream",
            category = "STRUCTURE",
            statement = "Sparged stirred-tank bioreactor bubbles sterile air through sparger to increase surface area for oxygen transfer compared to simple stirred tanks.",
            ncertSourceRef = "NCERT Biology Class XII, Page 204"
        ),
        NcertFactEntity(
            id = "fact_bio_2",
            conceptId = "c_bioreactors_downstream",
            category = "PROCESS",
            statement = "Downstream processing refers to separation and purification of biosynthetic products followed by quality control testing and formulation with preservatives.",
            ncertSourceRef = "NCERT Biology Class XII, Page 205"
        )
    )

    fun getBiotechQueueItems(): List<ContentQueueItemEntity> = listOf(
        ContentQueueItemEntity(
            id = "q_item_re",
            conceptId = "c_restriction_enzymes",
            conceptName = "Restriction Endonucleases & Molecular Scissors",
            chapterName = "Biotechnology: Principles and Processes",
            unitName = "Unit IX: Biotechnology",
            status = "PUBLISHED",
            qualityScore = 98.4,
            tokensUsed = 2450,
            costUsd = 0.015
        ),
        ContentQueueItemEntity(
            id = "q_item_vec",
            conceptId = "c_cloning_vectors",
            conceptName = "Cloning Vectors & pBR322 Plasmid Architecture",
            chapterName = "Biotechnology: Principles and Processes",
            unitName = "Unit IX: Biotechnology",
            status = "PUBLISHED",
            qualityScore = 97.8,
            tokensUsed = 2620,
            costUsd = 0.016
        ),
        ContentQueueItemEntity(
            id = "q_item_host",
            conceptId = "c_competent_hosts",
            conceptName = "Competent Host Transformation & Gene Transfer",
            chapterName = "Biotechnology: Principles and Processes",
            unitName = "Unit IX: Biotechnology",
            status = "PUBLISHED",
            qualityScore = 96.5,
            tokensUsed = 2100,
            costUsd = 0.013
        ),
        ContentQueueItemEntity(
            id = "q_item_pcr",
            conceptId = "c_pcr_amplification",
            conceptName = "Polymerase Chain Reaction (PCR) & Taq Polymerase",
            chapterName = "Biotechnology: Principles and Processes",
            unitName = "Unit IX: Biotechnology",
            status = "PUBLISHED",
            qualityScore = 99.1,
            tokensUsed = 2780,
            costUsd = 0.017
        ),
        ContentQueueItemEntity(
            id = "q_item_bio",
            conceptId = "c_bioreactors_downstream",
            conceptName = "Bioreactors & Downstream Processing",
            chapterName = "Biotechnology: Principles and Processes",
            unitName = "Unit IX: Biotechnology",
            status = "PUBLISHED",
            qualityScore = 97.2,
            tokensUsed = 2300,
            costUsd = 0.014
        )
    )

    fun getBiotechPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            id = "pyq_map_1",
            questionId = "q_biotech_re_1",
            conceptId = "c_restriction_enzymes",
            examName = "NEET-UG",
            examYear = "2023",
            verifiedAnswer = "EcoRI cuts between G and A in 5'-GAATTC-3'"
        ),
        PyqMappingEntity(
            id = "pyq_map_2",
            questionId = "q_biotech_vec_1",
            conceptId = "c_cloning_vectors",
            examName = "NEET-UG",
            examYear = "2022",
            verifiedAnswer = "White colonies indicate recombinant insert in beta-galactosidase gene"
        ),
        PyqMappingEntity(
            id = "pyq_map_3",
            questionId = "q_biotech_pcr_1",
            conceptId = "c_pcr_amplification",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "Correct sequence is Denaturation -> Annealing -> Extension"
        )
    )

    fun getBiotechContents(): List<ConceptContentEntity> = listOf(
        ConceptContentEntity(
            id = "cnt_restriction_enzymes",
            conceptId = "c_restriction_enzymes",
            version = 1,
            explanationSimple = "Restriction endonucleases are molecular scissors found naturally in bacteria to defend against viral bacteriophages. They recognize a specific symmetrical DNA sequence called a palindrome and cut both sugar-phosphate backbones precisely, leaving overhanging sticky ends that can bind to matching foreign DNA using DNA ligase.",
            explanationStandard = "Restriction endonucleases belong to a larger class of nucleases. Unlike exonucleases which chew nucleotides from the free ends, endonucleases make internal cuts at specific recognition sites. In bacterial immune defense, bacteria protect their own DNA by methylating adenine or cytosine bases, while unmethylated viral DNA is cleaved. EcoRI, isolated from Escherichia coli RY 13, recognizes 5'-GAATTC-3' and cuts between G and A on both anti-parallel strands, creating single-stranded overhangs known as sticky ends. When vector DNA and passenger gene DNA are cut by the same restriction enzyme, their sticky ends form complementary hydrogen bonds and are covalently joined by T4 DNA Ligase via phosphodiester bonds.",
            explanationAdvanced = "Nomenclature rule for restriction enzymes: The first letter represents genus (E for Escherichia), next two letters represent species (co for coli), fourth letter is strain (R for RY 13), and Roman numeral indicates the order of discovery in that organism (I for first enzyme). Cleavage mechanism: Type II restriction endonucleases do not require ATP and cleave within or adjacent to their symmetrical palindromic recognition sequence. The generated 5'-phosphate and 3'-hydroxyl overhangs facilitate directional cloning. If both ends are cleaved by non-compatible restriction enzymes, directional cloning is enforced and self-ligation of the plasmid vector is prevented.",
            analogy = "Imagine cutting two pieces of puzzle with the exact same zigzag cookie cutter. Because both edges have identical zigzags (sticky ends), they snap together seamlessly, and molecular glue (DNA ligase) seals them permanently.",
            examples = listOf(
                "EcoRI cleavage site: 5'-G|AATTC-3' and 3'-CTTAA|G-5' yielding 5'-AATT overhangs",
                "HindII cleavage site: recognizes specific 6-bp sequence producing blunt ends",
                "BamHI (isolated from Bacillus amyloliquefaciens) cutting at 5'-G|GATCC-3'",
                "Bacterial host methylation: EcoRI methylase protects host chromosome against EcoRI digestion"
            ),
            keyPoints = listOf(
                "Belong to nuclease class; cut internally at specific palindromic recognition sequences",
                "EcoRI recognizes 5'-GAATTC-3' and cuts between Guanine and Adenine",
                "Sticky ends facilitate hydrogen bonding with matching complementary sticky ends",
                "DNA ligase catalyzes phosphodiester bond formation between adjacent 3'-OH and 5'-PO4",
                "HindII was the first isolated restriction endonuclease recognizing a specific 6-bp motif",
                "Host bacterial chromosome is protected by DNA methyltransferase adding methyl groups"
            ),
            misconceptions = listOf(
                "Misconception: Exonucleases and endonucleases cut at the same sites. Fact: Exonucleases cut nucleotides sequentially from free 5' or 3' ends; endonucleases cut internal phosphodiester bonds.",
                "Misconception: All restriction endonucleases produce sticky ends. Fact: Some like SmaI and EcoRV produce flush/blunt ends.",
                "Misconception: Restriction enzymes cut RNA. Fact: Standard restriction endonucleases act specifically on double-stranded DNA."
            ),
            commonMistakes = listOf(
                "Confusing palindromic DNA reading direction: Palindrome means reading 5' to 3' on one strand matches 5' to 3' on the complementary strand",
                "Assuming restriction enzymes require cellular ATP: Type II restriction endonucleases require only Mg2+ cofactors, not ATP for cleavage",
                "Selecting different enzymes for vector and insert: Using two different non-compatible enzymes prevents sticky end pairing"
            ),
            visualSpec = """{"title":"Restriction Digestion & Ligation Flow","steps":[{"id":1,"name":"Palindromic Recognition","desc":"EcoRI binds to 5'-GAATTC-3' recognition sequence on both vector and target DNA"},{"id":2,"name":"Staggered Cleavage","desc":"Cleaves phosphodiester bond between G and A on both strands, creating sticky ends"},{"id":3,"name":"Sticky End Annealing","desc":"Complementary base pairs form hydrogen bonds between vector and foreign gene"},{"id":4,"name":"DNA Ligase Sealing","desc":"DNA ligase forms covalent phosphodiester bonds to create recombinant plasmid"}],"nodes":[{"label":"Target Foreign DNA","type":"input"},{"label":"EcoRI Endonuclease","type":"enzyme"},{"label":"Sticky Ends (5'-AATT)","type":"process"},{"label":"DNA Ligase","type":"enzyme"},{"label":"Recombinant DNA","type":"output"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 11 (Biotechnology: Principles and Processes), Section 11.2.1",
            sourceTier = 1,
            status = "published",
            approvedBy = "NCERT Curriculum Lead",
            approvedAt = System.currentTimeMillis()
        ),
        ConceptContentEntity(
            id = "cnt_cloning_vectors",
            conceptId = "c_cloning_vectors",
            version = 1,
            explanationSimple = "A cloning vector is a DNA vehicle (like the famous pBR322 bacterial plasmid) used to deliver a foreign gene into a host cell. It has an origin of replication (ori) so it multiplies inside the bacteria, and antibiotic resistance genes (like ampicillin and tetracycline resistance) which act as selectable markers to identify which bacteria successfully took up the recombinant DNA.",
            explanationStandard = """1. Origin of Replication (ori):
• Specific sequence where DNA replication initiates.
• Dictates and controls the copy number of the linked foreign DNA.

2. Selectable Markers:
• Genes conferring resistance to antibiotics (ampicillin ampR, tetracycline tetR, chloramphenicol, kanamycin).
• Function: Eliminates non-transformants and selectively permits growth of transformants.

3. Unique Cloning / Recognition Sites:
• Unique sites prevent vector fragmentation into multiple pieces.
• Example pBR322: PstI and PvuI sites reside within ampR; BamHI and SalI sites reside within tetR.

4. Insertional Inactivation (Selection of Recombinants):
• Ligation of foreign DNA at the BamHI site disrupts the tetR gene.
• Result: Recombinants grow on ampicillin plates but perish on tetracycline plates (AmpR / TetS), cleanly distinguishing recombinants from non-recombinants.""",
            explanationAdvanced = "Alternative selectable markers utilize chromogenic substrates via insertional inactivation of the beta-galactosidase gene (lacZ). In non-recombinants, intact beta-galactosidase converts X-gal (5-bromo-4-chloro-3-indolyl-beta-D-galactopyranoside) into a blue pigment. In recombinants, the inserted foreign gene disrupts lacZ coding sequence, yielding white colonies. This one-step blue-white screening eliminates tedious replica plating required for antibiotic selection. Additionally, plasmid pBR322 contains a rop gene which codes for proteins involved in the regulation and control of plasmid copy number.",
            analogy = "Think of a plasmid vector as a delivery cargo truck with a tracking GPS (ori) and two security badges (ampR and tetR). If you load cargo into the tetracycline compartment, you disable that security badge, allowing security guards to distinguish cargo-loaded trucks from empty ones.",
            examples = listOf(
                "pBR322 plasmid engineered by Bolivar and Rodriguez",
                "Insertional inactivation of tetR using BamHI restriction site",
                "Blue-white selection using lacZ gene and X-gal chromogenic substrate",
                "Ti plasmid (Tumor-inducing) of Agrobacterium tumefaciens modified as a disarmed cloning vector for plant cells"
            ),
            keyPoints = listOf(
                "ori determines origin of replication and controls copy number of linked foreign DNA",
                "Selectable markers (ampR, tetR) eliminate non-transformants and selectively permit transformants",
                "Unique restriction sites prevent vector fragmentation into multiple pieces",
                "Insertional inactivation of tetR by BamHI makes recombinant cells ampicillin resistant and tetracycline sensitive",
                "Blue-white screening uses insertional inactivation of beta-galactosidase (lacZ) with X-gal substrate",
                "rop codes for proteins involved in the control of plasmid copy number"
            ),
            misconceptions = listOf(
                "Misconception: Transformants and recombinants are identical. Fact: Transformants took up plasmid vector; Recombinants took up vector containing the foreign insert.",
                "Misconception: Blue colonies are recombinants. Fact: White colonies are recombinants because lacZ is inactivated by the foreign insert.",
                "Misconception: A vector should have multiple restriction sites for the same enzyme. Fact: Multiple sites generate fragments, complicating cloning."
            ),
            commonMistakes = listOf(
                "Mixing up pBR322 sites: BamHI and SalI are in tetR; PstI and PvuI are in ampR; PvuII is in rop",
                "Forgetting that non-transformants die on both ampicillin and tetracycline media",
                "Confusing Ti plasmid host: Agrobacterium tumefaciens naturally infects dicot plants, not monocots or humans"
            ),
            visualSpec = """{"title":"pBR322 Plasmid Architecture","steps":[{"id":1,"name":"Ori & Copy Control","desc":"Origin of replication (ori) initiates replication; rop encodes copy number regulatory proteins"},{"id":2,"name":"Selectable Markers","desc":"ampR (PstI, PvuI) and tetR (BamHI, SalI) confer antibiotic selection"},{"id":3,"name":"Insertional Inactivation","desc":"Foreign gene ligated at BamHI disrupts tetR, causing tetracycline sensitivity"},{"id":4,"name":"Blue-White Screen","desc":"Recombinant insert in lacZ gene prevents beta-galactosidase synthesis, forming white colonies"}],"nodes":[{"label":"ori (Origin)","type":"input"},{"label":"ampR Gene","type":"process"},{"label":"tetR Gene (BamHI)","type":"process"},{"label":"rop Gene (PvuII)","type":"process"},{"label":"Recombinant Transformant","type":"output"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 11 (Biotechnology: Principles and Processes), Section 11.2.2",
            sourceTier = 1,
            status = "published",
            approvedBy = "NCERT Curriculum Lead",
            approvedAt = System.currentTimeMillis()
        ),
        ConceptContentEntity(
            id = "cnt_competent_hosts",
            conceptId = "c_competent_hosts",
            version = 1,
            explanationSimple = "DNA is a hydrophilic, negatively charged molecule and cannot pass across hydrophobic cell membranes. To force host bacteria to take up recombinant plasmids, cells are made 'competent' by treating them with calcium chloride (Ca2+) and subjecting them to a rapid heat shock at 42°C. For plants, a Gene Gun shoots gold microparticles coated with DNA, while animal cells receive DNA via direct microinjection.",
            explanationStandard = "Because DNA possesses a negatively charged phosphate backbone, it cannot spontaneously traverse the hydrophobic phospholipid bilayer of bacterial cell walls and membranes. Competence is chemically induced by incubating bacterial cells in a cold solution of divalent cations like calcium chloride (CaCl2). Divalent Ca2+ ions neutralize electrostatic repulsion between the negatively charged DNA and the negatively charged lipopolysaccharide membrane. The mixture is then subjected to heat shock at 42°C for 90 seconds, followed by immediate return to ice. This thermal shock creates transient pores in the membrane through which recombinant plasmids enter. Alternative vectorless gene transfer methods: 1. Microinjection: Recombinant DNA is directly injected into the nucleus of an animal cell using a microneedle. 2. Biolistics (Gene Gun): High-velocity micro-projectiles of gold or tungsten (0.5 to 1.5 um) coated with DNA are bombarded into plant cells. 3. Disarmed Vectors: Modified Agrobacterium tumefaciens (for plants) and retroviruses (for animals) transfer genes without causing disease.",
            explanationAdvanced = "Electroporation is another biophysical technique creating reversible hydrophilic nanopores in host membranes using high-voltage electric pulses (10-20 kV/cm). In plant biotechnology, Agrobacterium tumefaciens possesses a large Ti (Tumor-Inducing) plasmid containing T-DNA. In natural infection, T-DNA integrates into plant nuclear genomes causing crown gall tumors. In genetic engineering, oncogenes in T-DNA are removed (disarmed) and replaced with genes of interest, creating a natural vector system for dicotyledonous crops.",
            analogy = "Think of a bacterial cell as a locked fortress. Calcium ions act as grease on the hinges, heat shock is a sudden gust that blows the doors open briefly, and ice chill locks the door shut with the recombinant DNA inside.",
            examples = listOf(
                "Calcium chloride (CaCl2) + 42°C heat shock in Escherichia coli",
                "Microinjection of cloned genes into fertilized mouse zygote pronucleus",
                "Biolistic gene gun delivery of Bt-endotoxin genes into tobacco and maize leaf discs",
                "Disarmed Ti-plasmid of Agrobacterium tumefaciens transferring nematode-resistance RNAi vectors"
            ),
            keyPoints = listOf(
                "DNA is hydrophilic and negatively charged; requires competence induction to enter cells",
                "Divalent Ca2+ increases membrane permeability by neutralizing charge repulsion",
                "Heat shock cycle: Cold CaCl2 (0°C) -> 42°C (90 sec) -> Ice chill (0°C)",
                "Microinjection delivers DNA directly into animal cell nuclei",
                "Biolistics/Gene Gun bombards plant cells using DNA-coated gold or tungsten microparticles",
                "Disarmed Agrobacterium Ti plasmid is the natural vector for plant transformation"
            ),
            misconceptions = listOf(
                "Misconception: Gene gun is used for animal cells. Fact: Biolistics/Gene gun is specifically preferred for plant cells with thick cellulose cell walls.",
                "Misconception: Microinjection injects DNA into cytoplasm. Fact: Microinjection precisely targets the nucleus of the animal cell.",
                "Misconception: Heat shock temperature is 100°C. Fact: Heat shock is strictly at 42°C; boiling destroys cells and DNA."
            ),
            commonMistakes = listOf(
                "Confusing particle composition in Gene Gun: Only heavy inert metals (gold or tungsten) are used, never iron or copper",
                "Omitting the post-heat shock ice incubation step: Returning to ice stabilizes membrane pores",
                "Forgetting why divalent Ca2+ is required: Neutralizes negative charge of DNA phosphate backbone"
            ),
            visualSpec = """{"title":"Competent Host Transformation Cycle","steps":[{"id":1,"name":"Divalent Cation Treatment","desc":"Incubate E. coli with CaCl2 on ice; Ca2+ neutralizes DNA and LPS charge repulsion"},{"id":2,"name":"Heat Shock (42°C)","desc":"Expose cells to 42°C for 90 seconds to create transient membrane pores"},{"id":3,"name":"Ice Quench","desc":"Rapid return to 0°C ice seals pores, trapping recombinant plasmid inside host"},{"id":4,"name":"Plant/Animal Alternatives","desc":"Gene Gun (Gold/Tungsten) for plants; Microinjection into nucleus for animal cells"}],"nodes":[{"label":"E. coli Host Cells","type":"input"},{"label":"CaCl2 Divalent Cation","type":"process"},{"label":"Heat Shock at 42°C","type":"process"},{"label":"Ice Quench","type":"process"},{"label":"Transformed Host","type":"output"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 11 (Biotechnology: Principles and Processes), Section 11.2.3",
            sourceTier = 1,
            status = "published",
            approvedBy = "NCERT Curriculum Lead",
            approvedAt = System.currentTimeMillis()
        ),
        ConceptContentEntity(
            id = "cnt_pcr_amplification",
            conceptId = "c_pcr_amplification",
            version = 1,
            explanationSimple = "Polymerase Chain Reaction (PCR) is in-vitro DNA amplification invented by Kary Mullis. In just 30 thermal cycles, a single gene segment is multiplied into over 1 billion copies. It requires DNA template, oligonucleotide primers, dNTP building blocks, and a heat-resistant enzyme called Taq DNA polymerase isolated from the hot-spring bacterium Thermus aquaticus.",
            explanationStandard = "PCR replicates a target DNA sequence in an automated thermal cycler through repeated cycles of 3 steps: 1. Denaturation (94°C to 96°C): High thermal energy breaks hydrogen bonds between complementary base pairs, separating double-stranded DNA into single strands. 2. Primer Annealing (54°C to 56°C): Two sets of chemically synthesized oligonucleotide primers (15-25 nucleotides long) anneal to complementary sequences at the 3' ends of each single-stranded DNA template. 3. Extension (72°C): Thermostable Taq DNA polymerase synthesizes new complementary strands by adding deoxyribonucleotides (dATP, dCTP, dGTP, dTTP) in the 5' to 3' direction using Mg2+ as a cofactor. In 30 cycles, target DNA is amplified 2^30 (~1.07 billion) times.",
            explanationAdvanced = "Thermostability of Taq polymerase: Derived from the thermophilic bacterium Thermus aquaticus living in geothermal hot springs (>80°C), its polypeptide structure resists irreversible thermal denaturation at 95°C. Reaction components: 1. Template DNA containing target sequence, 2. Forward and reverse primers in molar excess to prevent template re-annealing, 3. dNTP master mix, 4. MgCl2 buffer (essential cofactor for polymerase activity), 5. Taq DNA polymerase. Modern high-fidelity variants like Pfu DNA polymerase (from Pyrococcus furiosus) possess 3' to 5' exonuclease proofreading activity.",
            analogy = "PCR is like an automated high-speed photocopier that doubles the number of pages every cycle: 1 copy -> 2 -> 4 -> 8 -> 16 -> over 1 billion in 30 photocopying runs.",
            examples = listOf(
                "Amplification of trace DNA from crime scene hair follicle for forensic DNA fingerprinting",
                "Early detection of HIV-1 viral cDNA in asymptomatic patients before antibody seroconversion",
                "Amplification of fossil Neanderthal bone DNA fragments for paleogenomics",
                "Screening for genetic mutations in thalassemia and sickle-cell anemia prenatal diagnostics"
            ),
            keyPoints = listOf(
                "PCR invented by Kary Mullis (1983) for in-vitro DNA amplification",
                "Step 1: Denaturation at 94°C separates double-stranded DNA into single strands",
                "Step 2: Annealing at 54°C binds forward and reverse oligonucleotide primers to 3' ends",
                "Step 3: Extension at 72°C catalyzed by thermostable Taq DNA polymerase",
                "Taq polymerase isolated from thermophilic bacterium Thermus aquaticus",
                "30 amplification cycles generate ~1 billion (2^30) copies of the target DNA sequence"
            ),
            misconceptions = listOf(
                "Misconception: RNA polymerase is used in PCR. Fact: Taq is a DNA-dependent DNA polymerase requiring dNTPs and DNA template.",
                "Misconception: Primers bind to 5' ends of template strands. Fact: Primers anneal to complementary 3' ends so synthesis proceeds 5' to 3'.",
                "Misconception: Human DNA polymerase can replace Taq in PCR. Fact: Human DNA polymerase denatures irreversibly at 94°C during the first cycle."
            ),
            commonMistakes = listOf(
                "Incorrect step order: Correct sequence is Denaturation -> Annealing -> Extension",
                "Incorrect temperature matching: 94°C (Denaturation), 54°C (Annealing), 72°C (Extension)",
                "Forgetting cofactor: Taq polymerase strictly requires divalent Mg2+ ions for catalytic activity"
            ),
            visualSpec = """{"title":"PCR Thermal Amplification Cycle","steps":[{"id":1,"name":"Denaturation (94°C)","desc":"High temperature disrupts hydrogen bonds, yielding two single-stranded DNA templates"},{"id":2,"name":"Primer Annealing (54°C)","desc":"Forward and reverse oligonucleotide primers anneal to complementary 3' ends of template"},{"id":3,"name":"Taq Extension (72°C)","desc":"Thermostable Taq polymerase extends primers in 5' to 3' direction using dNTPs and Mg2+"},{"id":4,"name":"Exponential Yield (2^n)","desc":"30 cycles produce over 1 billion copies (2^30) of the target gene"}],"nodes":[{"label":"Target dsDNA Template","type":"input"},{"label":"Denaturation (94°C)","type":"process"},{"label":"Primers + Annealing (54°C)","type":"process"},{"label":"Taq Polymerase + dNTPs (72°C)","type":"enzyme"},{"label":"1 Billion DNA Copies","type":"output"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 11 (Biotechnology: Principles and Processes), Section 11.2.4",
            sourceTier = 1,
            status = "published",
            approvedBy = "NCERT Curriculum Lead",
            approvedAt = System.currentTimeMillis()
        ),
        ConceptContentEntity(
            id = "cnt_bioreactors_downstream",
            conceptId = "c_bioreactors_downstream",
            version = 1,
            explanationSimple = "To produce large quantities of medical recombinant proteins (like human insulin), transformed cells are grown in huge stainless steel vessels called bioreactors (100 to 1000 liters). Bioreactors provide optimal temperature, pH, oxygen, and nutrients. After fermentation, Downstream Processing separates and purifies the protein, adds preservatives, and conducts rigorous clinical quality testing before commercial sale.",
            explanationStandard = "Small-scale laboratory culture cannot yield commercially viable quantities of recombinant proteins. Bioreactors are large cylindrical culture vessels (100-1000 liters) designed to culture microorganisms, plant, or animal cells under optimal growth conditions (temperature, pH, substrate concentration, dissolved oxygen, vitamins, and salts). The most common types are Stirred-Tank Bioreactors: 1. Simple Stirred-Tank Bioreactor: Features a curved bottom to facilitate mixing, a motor-driven impeller for uniform distribution, temperature control jacket, pH regulation system, and foam control. 2. Sparged Stirred-Tank Bioreactor: Sterile air is bubbled (sparged) through the culture medium, creating tiny bubbles that dramatically increase surface area for oxygen transfer. Following fermentation, the broth undergoes Downstream Processing: 1. Separation of biomass/cells from culture broth, 2. Purification of the active therapeutic protein, 3. Formulation with preservatives, 4. Strict quality control testing and clinical trials for biosafety.",
            explanationAdvanced = "Bioprocess kinetics: Fermentation is maintained in the log/exponential growth phase using continuous culture systems (fresh medium added continuously while spent medium is removed) to maximize yield of secondary metabolites. In downstream processing, product recovery uses fractional precipitation, ultrafiltration, and high-performance liquid chromatography (HPLC). Strict GMP (Good Manufacturing Practices) regulatory compliance governs clinical drug formulation.",
            analogy = "A flask in a lab is like baking one cupcake at home. A bioreactor is an automated industrial bakery that churns out 10,000 cupcakes an hour with precise ovens, giant mixers, and packaging lines.",
            examples = listOf(
                "Industrial production of Humulin (recombinant human insulin) by Eli Lilly in 1000-liter bioreactors",
                "Recombinant Hepatitis B surface antigen vaccine production in transgenic yeast (Saccharomyces cerevisiae)",
                "Downstream filtration and chromatographic purification of recombinant erythropoietin",
                "Streptokinase enzyme production for dissolving blood clots in myocardial infarction patients"
            ),
            keyPoints = listOf(
                "Bioreactors scale up biological production to 100 - 1000 liter industrial capacities",
                "Maintains optimal growth parameters: Temperature, pH, Substrate, Dissolved Oxygen, Salts",
                "Curved base in stirred-tank facilitates complete homogeneous mixing without dead zones",
                "Sparged stirred tank bubbles sterile air to dramatically increase oxygen transfer surface area",
                "Downstream Processing consists of product separation, purification, and preservation",
                "Quality control testing and clinical trials are mandatory before marketing human therapeutics"
            ),
            misconceptions = listOf(
                "Misconception: Bioreactors only grow bacteria. Fact: Bioreactors culture bacteria, fungi, algae, plant cells, and mammalian cell lines.",
                "Misconception: Downstream processing includes the fermentation step. Fact: Downstream processing begins ONLY after the fermentation phase is completed.",
                "Misconception: Simple stirred tanks have spargers. Fact: Sparged bioreactors specifically feature sterile air bubble sparging rings."
            ),
            commonMistakes = listOf(
                "Confusing upstream vs downstream: Upstream is gene cloning and fermentation; Downstream is separation, purification, and formulation",
                "Assuming bioreactors are open systems: Bioreactors operate under strict aseptic, sterile, closed conditions",
                "Forgetting the purpose of the curved base: Prevents stagnation and sedimentation of cells at bottom corners"
            ),
            visualSpec = """{"title":"Bioreactor Scale-up & Downstream Processing","steps":[{"id":1,"name":"Bioreactor Inoculation","desc":"Transformant cells cultured in 100-1000L vessel with optimal pH, temp, and nutrients"},{"id":2,"name":"Sparged Aeration","desc":"Sterile air bubbles sparged to maximize surface area for oxygen transfer"},{"id":3,"name":"Downstream Separation","desc":"Centrifugation and microfiltration separate cell biomass from liquid culture broth"},{"id":4,"name":"Purification & QC Testing","desc":"Chromatographic purification, preservative formulation, and clinical quality control"}],"nodes":[{"label":"Recombinant Host Culture","type":"input"},{"label":"Stirred-Tank Bioreactor","type":"process"},{"label":"Sparged Oxygenation","type":"process"},{"label":"Downstream Purification","type":"process"},{"label":"Therapeutic Product (e.g. Insulin)","type":"output"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 11 (Biotechnology: Principles and Processes), Section 11.2.5 & 11.2.6",
            sourceTier = 1,
            status = "published",
            approvedBy = "NCERT Curriculum Lead",
            approvedAt = System.currentTimeMillis()
        )
    )

    fun getBiotechQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Concept 1: Restriction Enzymes (5 MCQs)
        Pair(
            QuestionEntity(
                id = "q_biotech_re_1",
                conceptId = "c_restriction_enzymes",
                difficulty = "Medium",
                prompt = "The specific recognition sequence of the restriction endonuclease EcoRI is:",
                explanation = "EcoRI recognizes the 6-base pair palindromic sequence 5'-GAATTC-3' and cleaves between G and A on both anti-parallel strands, generating 5' sticky ends.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_re_1_a", questionId = "q_biotech_re_1", label = "A", text = "5'-GAATTC-3'", isCorrect = true),
                QuestionOptionEntity(id = "opt_re_1_b", questionId = "q_biotech_re_1", label = "B", text = "5'-GGATCC-3'", isCorrect = false),
                QuestionOptionEntity(id = "opt_re_1_c", questionId = "q_biotech_re_1", label = "C", text = "5'-AAGCTT-3'", isCorrect = false),
                QuestionOptionEntity(id = "opt_re_1_d", questionId = "q_biotech_re_1", label = "D", text = "5'-CTGCAG-3'", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_biotech_re_2",
                conceptId = "c_restriction_enzymes",
                difficulty = "Hard",
                prompt = "Assertion (A): EcoRI produces sticky ends on both vector and passenger DNA.\nReason (R): Sticky ends form complementary hydrogen bonds that facilitate joining by DNA ligase.",
                explanation = "Both (A) and (R) are true, and (R) is the correct explanation of (A). The sticky ends have unpaired bases that form complementary H-bonds, stabilizing the junction for DNA ligase covalent joining.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_re_2_a", questionId = "q_biotech_re_2", label = "A", text = "Both (A) and (R) are true and (R) is the correct explanation of (A)", isCorrect = true),
                QuestionOptionEntity(id = "opt_re_2_b", questionId = "q_biotech_re_2", label = "B", text = "Both (A) and (R) are true but (R) is NOT the correct explanation of (A)", isCorrect = false),
                QuestionOptionEntity(id = "opt_re_2_c", questionId = "q_biotech_re_2", label = "C", text = "(A) is true but (R) is false", isCorrect = false),
                QuestionOptionEntity(id = "opt_re_2_d", questionId = "q_biotech_re_2", label = "D", text = "Both (A) and (R) are false", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_biotech_re_3",
                conceptId = "c_restriction_enzymes",
                difficulty = "Easy",
                prompt = "Which of the following was the FIRST restriction endonuclease to be isolated?",
                explanation = "HindII was the first isolated restriction endonuclease; its functioning was characterized five years after discovery. It recognizes a specific sequence of 6 base pairs.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_re_3_a", questionId = "q_biotech_re_3", label = "A", text = "HindII", isCorrect = true),
                QuestionOptionEntity(id = "opt_re_3_b", questionId = "q_biotech_re_3", label = "B", text = "EcoRI", isCorrect = false),
                QuestionOptionEntity(id = "opt_re_3_c", questionId = "q_biotech_re_3", label = "C", text = "BamHI", isCorrect = false),
                QuestionOptionEntity(id = "opt_re_3_d", questionId = "q_biotech_re_3", label = "D", text = "PstI", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_biotech_re_4",
                conceptId = "c_restriction_enzymes",
                difficulty = "Medium",
                prompt = "In the nomenclature of the enzyme EcoRI, what does the Roman numeral 'I' indicate?",
                explanation = "The Roman numeral indicates the order in which the enzyme was isolated from that particular strain of bacterium (RY 13).",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_re_4_a", questionId = "q_biotech_re_4", label = "A", text = "Order in which the enzyme was isolated from the bacterial strain", isCorrect = true),
                QuestionOptionEntity(id = "opt_re_4_b", questionId = "q_biotech_re_4", label = "B", text = "Number of restriction sites it recognizes", isCorrect = false),
                QuestionOptionEntity(id = "opt_re_4_c", questionId = "q_biotech_re_4", label = "C", text = "Subunit count of the enzyme protein", isCorrect = false),
                QuestionOptionEntity(id = "opt_re_4_d", questionId = "q_biotech_re_4", label = "D", text = "Order of species classification", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_biotech_re_5",
                conceptId = "c_restriction_enzymes",
                difficulty = "Hard",
                prompt = "A restriction endonuclease cuts DNA by hydrolyzing which of the following chemical bonds?",
                explanation = "Restriction endonucleases cleave the internal phosphodiester bonds of the sugar-phosphate backbone on each of the two DNA strands.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_re_5_a", questionId = "q_biotech_re_5", label = "A", text = "Phosphodiester bonds in sugar-phosphate backbone", isCorrect = true),
                QuestionOptionEntity(id = "opt_re_5_b", questionId = "q_biotech_re_5", label = "B", text = "Hydrogen bonds between nitrogenous bases", isCorrect = false),
                QuestionOptionEntity(id = "opt_re_5_c", questionId = "q_biotech_re_5", label = "C", text = "N-glycosidic bonds between ribose and base", isCorrect = false),
                QuestionOptionEntity(id = "opt_re_5_d", questionId = "q_biotech_re_5", label = "D", text = "Peptide bonds between amino acid residues", isCorrect = false)
            )
        ),

        // Concept 2: Cloning Vectors (5 MCQs)
        Pair(
            QuestionEntity(
                id = "q_biotech_vec_1",
                conceptId = "c_cloning_vectors",
                difficulty = "Medium",
                prompt = "In plasmid vector pBR322, insertional inactivation of the tetracycline resistance gene (tetR) occurs when a foreign DNA fragment is ligated at the recognition site of:",
                explanation = "In pBR322, the restriction sites BamHI and SalI reside within the tetR gene. Ligation of foreign DNA at either site disrupts tetR, causing tetracycline sensitivity.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_vec_1_a", questionId = "q_biotech_vec_1", label = "A", text = "BamHI or SalI", isCorrect = true),
                QuestionOptionEntity(id = "opt_vec_1_b", questionId = "q_biotech_vec_1", label = "B", text = "PstI or PvuI", isCorrect = false),
                QuestionOptionEntity(id = "opt_vec_1_c", questionId = "q_biotech_vec_1", label = "C", text = "EcoRI or ClaI", isCorrect = false),
                QuestionOptionEntity(id = "opt_vec_1_d", questionId = "q_biotech_vec_1", label = "D", text = "HindIII or PvuII", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_biotech_vec_2",
                conceptId = "c_cloning_vectors",
                difficulty = "Hard",
                prompt = "In blue-white screening, why do recombinant bacterial colonies appear white on medium containing X-gal chromogenic substrate?",
                explanation = "The foreign DNA insert disrupts the coding sequence of the beta-galactosidase gene (lacZ). Non-functional enzyme cannot hydrolyze X-gal, so no blue color is formed, producing white colonies.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_vec_2_a", questionId = "q_biotech_vec_2", label = "A", text = "Insertional inactivation of beta-galactosidase prevents X-gal hydrolysis", isCorrect = true),
                QuestionOptionEntity(id = "opt_vec_2_b", questionId = "q_biotech_vec_2", label = "B", text = "Beta-galactosidase is overexpressed and bleaches the medium", isCorrect = false),
                QuestionOptionEntity(id = "opt_vec_2_c", questionId = "q_biotech_vec_2", label = "C", text = "Ampicillin antibiotic destroys the blue chromogen", isCorrect = false),
                QuestionOptionEntity(id = "opt_vec_2_d", questionId = "q_biotech_vec_2", label = "D", text = "Taq polymerase inhibits bacterial pigment pathways", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_biotech_vec_3",
                conceptId = "c_cloning_vectors",
                difficulty = "Medium",
                prompt = "What is the primary function of the 'rop' gene located in plasmid pBR322?",
                explanation = "The rop (repressor of primer) gene codes for proteins involved in the regulation and control of plasmid copy number.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_vec_3_a", questionId = "q_biotech_vec_3", label = "A", text = "Codes for proteins involved in the replication and copy number control of the plasmid", isCorrect = true),
                QuestionOptionEntity(id = "opt_vec_3_b", questionId = "q_biotech_vec_3", label = "B", text = "Confers resistance to streptomycin", isCorrect = false),
                QuestionOptionEntity(id = "opt_vec_3_c", questionId = "q_biotech_vec_3", label = "C", text = "Enables bacterial conjugation with male pilus", isCorrect = false),
                QuestionOptionEntity(id = "opt_vec_3_d", questionId = "q_biotech_vec_3", label = "D", text = "Degrades host chromosomal DNA", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_biotech_vec_4",
                conceptId = "c_cloning_vectors",
                difficulty = "Easy",
                prompt = "Which bacterium is famously utilized as a natural genetic engineer for introducing genes into dicotyledonous plants?",
                explanation = "Agrobacterium tumefaciens delivers its Ti plasmid into dicot plant cells. Disarmed Ti plasmids transfer foreign genes without forming crown gall tumors.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_vec_4_a", questionId = "q_biotech_vec_4", label = "A", text = "Agrobacterium tumefaciens", isCorrect = true),
                QuestionOptionEntity(id = "opt_vec_4_b", questionId = "q_biotech_vec_4", label = "B", text = "Bacillus thuringiensis", isCorrect = false),
                QuestionOptionEntity(id = "opt_vec_4_c", questionId = "q_biotech_vec_4", label = "C", text = "Thermus aquaticus", isCorrect = false),
                QuestionOptionEntity(id = "opt_vec_4_d", questionId = "q_biotech_vec_4", label = "D", text = "Salmonella typhimurium", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_biotech_vec_5",
                conceptId = "c_cloning_vectors",
                difficulty = "Hard",
                prompt = "Which feature of a cloning vector is responsible for controlling the copy number of the linked alien DNA?",
                explanation = "The Origin of Replication (ori) is the sequence from where replication starts. Any piece of DNA linked to ori can replicate within host cells, and ori also controls the copy number.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_vec_5_a", questionId = "q_biotech_vec_5", label = "A", text = "Origin of replication (ori)", isCorrect = true),
                QuestionOptionEntity(id = "opt_vec_5_b", questionId = "q_biotech_vec_5", label = "B", text = "Selectable marker gene", isCorrect = false),
                QuestionOptionEntity(id = "opt_vec_5_c", questionId = "q_biotech_vec_5", label = "C", text = "Polylinker recognition site", isCorrect = false),
                QuestionOptionEntity(id = "opt_vec_5_d", questionId = "q_biotech_vec_5", label = "D", text = "Promoter box sequence", isCorrect = false)
            )
        ),

        // Concept 3: Competent Hosts (5 MCQs)
        Pair(
            QuestionEntity(
                id = "q_biotech_host_1",
                conceptId = "c_competent_hosts",
                difficulty = "Medium",
                prompt = "Bacterial cells are made chemically competent to take up foreign plasmid DNA by treatment with:",
                explanation = "Treatment with a specific concentration of a divalent cation such as calcium (Ca2+) increases the efficiency with which DNA enters the bacterium through membrane pores.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_host_1_a", questionId = "q_biotech_host_1", label = "A", text = "Divalent cations like Ca2+", isCorrect = true),
                QuestionOptionEntity(id = "opt_host_1_b", questionId = "q_biotech_host_1", label = "B", text = "Monovalent cations like Na+", isCorrect = false),
                QuestionOptionEntity(id = "opt_host_1_c", questionId = "q_biotech_host_1", label = "C", text = "Trivalent cations like Al3+", isCorrect = false),
                QuestionOptionEntity(id = "opt_host_1_d", questionId = "q_biotech_host_1", label = "D", text = "Hydrochloric acid (HCl)", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_biotech_host_2",
                conceptId = "c_competent_hosts",
                difficulty = "Medium",
                prompt = "The temperature used for the 'Heat Shock' step during bacterial transformation is strictly:",
                explanation = "Recombinant DNA and competent cells are incubated on ice, transferred briefly to 42°C (heat shock), and immediately returned to ice.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_host_2_a", questionId = "q_biotech_host_2", label = "A", text = "42°C", isCorrect = true),
                QuestionOptionEntity(id = "opt_host_2_b", questionId = "q_biotech_host_2", label = "B", text = "65°C", isCorrect = false),
                QuestionOptionEntity(id = "opt_host_2_c", questionId = "q_biotech_host_2", label = "C", text = "94°C", isCorrect = false),
                QuestionOptionEntity(id = "opt_host_2_d", questionId = "q_biotech_host_2", label = "D", text = "37°C", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_biotech_host_3",
                conceptId = "c_competent_hosts",
                difficulty = "Medium",
                prompt = "In Biolistics or Gene Gun method, micro-particles used to bombard plant cells are coated with DNA and made of:",
                explanation = "In the biolistic or gene gun method, plant cells are bombarded with high-velocity micro-particles of heavy inert metals, specifically gold or tungsten.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_host_3_a", questionId = "q_biotech_host_3", label = "A", text = "Gold or Tungsten", isCorrect = true),
                QuestionOptionEntity(id = "opt_host_3_b", questionId = "q_biotech_host_3", label = "B", text = "Silver or Platinum", isCorrect = false),
                QuestionOptionEntity(id = "opt_host_3_c", questionId = "q_biotech_host_3", label = "C", text = "Copper or Aluminum", isCorrect = false),
                QuestionOptionEntity(id = "opt_host_3_d", questionId = "q_biotech_host_3", label = "D", text = "Iron or Zinc", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_biotech_host_4",
                conceptId = "c_competent_hosts",
                difficulty = "Easy",
                prompt = "Direct delivery of recombinant DNA into the nucleus of an animal cell is accomplished via:",
                explanation = "In microinjection, recombinant DNA is directly injected into the nucleus of an animal cell using an ultra-fine glass microneedle.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_host_4_a", questionId = "q_biotech_host_4", label = "A", text = "Microinjection", isCorrect = true),
                QuestionOptionEntity(id = "opt_host_4_b", questionId = "q_biotech_host_4", label = "B", text = "Biolistics", isCorrect = false),
                QuestionOptionEntity(id = "opt_host_4_c", questionId = "q_biotech_host_4", label = "C", text = "Heat shock", isCorrect = false),
                QuestionOptionEntity(id = "opt_host_4_d", questionId = "q_biotech_host_4", label = "D", text = "Lysozyme digestion", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_biotech_host_5",
                conceptId = "c_competent_hosts",
                difficulty = "Hard",
                prompt = "Why is recombinant DNA unable to cross cell membranes by simple passive diffusion?",
                explanation = "DNA is a hydrophilic molecule with a negatively charged phosphate backbone, preventing it from passing through the hydrophobic lipid bilayer of biological membranes.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_host_5_a", questionId = "q_biotech_host_5", label = "A", text = "DNA is a hydrophilic, negatively charged molecule", isCorrect = true),
                QuestionOptionEntity(id = "opt_host_5_b", questionId = "q_biotech_host_5", label = "B", text = "DNA is completely hydrophobic and insoluble", isCorrect = false),
                QuestionOptionEntity(id = "opt_host_5_c", questionId = "q_biotech_host_5", label = "C", text = "Membrane lipid heads are positively charged", isCorrect = false),
                QuestionOptionEntity(id = "opt_host_5_d", questionId = "q_biotech_host_5", label = "D", text = "DNA is rapidly digested by external ATPases", isCorrect = false)
            )
        ),

        // Concept 4: PCR (5 MCQs)
        Pair(
            QuestionEntity(
                id = "q_biotech_pcr_1",
                conceptId = "c_pcr_amplification",
                difficulty = "Medium",
                prompt = "What is the correct sequential order of steps involved in a single cycle of Polymerase Chain Reaction (PCR)?",
                explanation = "The 3 sequential steps of PCR are: 1. Denaturation (high temperature separates strands), 2. Annealing (primers bind to complementary 3' ends), 3. Extension (Taq polymerase synthesizes new strands).",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_pcr_1_a", questionId = "q_biotech_pcr_1", label = "A", text = "Denaturation -> Annealing -> Extension", isCorrect = true),
                QuestionOptionEntity(id = "opt_pcr_1_b", questionId = "q_biotech_pcr_1", label = "B", text = "Annealing -> Denaturation -> Extension", isCorrect = false),
                QuestionOptionEntity(id = "opt_pcr_1_c", questionId = "q_biotech_pcr_1", label = "C", text = "Extension -> Annealing -> Denaturation", isCorrect = false),
                QuestionOptionEntity(id = "opt_pcr_1_d", questionId = "q_biotech_pcr_1", label = "D", text = "Denaturation -> Extension -> Annealing", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_biotech_pcr_2",
                conceptId = "c_pcr_amplification",
                difficulty = "Easy",
                prompt = "Thermostable Taq DNA polymerase used in PCR is isolated from which organism?",
                explanation = "Taq polymerase is isolated from the thermophilic bacterium Thermus aquaticus which thrives in geothermal hot springs and hydrothermal vents.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_pcr_2_a", questionId = "q_biotech_pcr_2", label = "A", text = "Thermus aquaticus", isCorrect = true),
                QuestionOptionEntity(id = "opt_pcr_2_b", questionId = "q_biotech_pcr_2", label = "B", text = "Escherichia coli", isCorrect = false),
                QuestionOptionEntity(id = "opt_pcr_2_c", questionId = "q_biotech_pcr_2", label = "C", text = "Agrobacterium tumefaciens", isCorrect = false),
                QuestionOptionEntity(id = "opt_pcr_2_d", questionId = "q_biotech_pcr_2", label = "D", text = "Bacillus thuringiensis", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_biotech_pcr_3",
                conceptId = "c_pcr_amplification",
                difficulty = "Hard",
                prompt = "If a target DNA fragment undergoes 30 repeated cycles of PCR amplification, what is the approximate theoretical number of copies produced?",
                explanation = "Each cycle doubles the DNA copies (2^n). For n = 30 cycles, 2^30 = 1,073,741,824 copies (~1 billion copies) are generated.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_pcr_3_a", questionId = "q_biotech_pcr_3", label = "A", text = "Approximately 1 Billion (2^30 copies)", isCorrect = true),
                QuestionOptionEntity(id = "opt_pcr_3_b", questionId = "q_biotech_pcr_3", label = "B", text = "Approximately 1 Million (2^20 copies)", isCorrect = false),
                QuestionOptionEntity(id = "opt_pcr_3_d", questionId = "q_biotech_pcr_3", label = "C", text = "30,000 copies", isCorrect = false),
                QuestionOptionEntity(id = "opt_pcr_3_e", questionId = "q_biotech_pcr_3", label = "D", text = "60 copies", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_biotech_pcr_4",
                conceptId = "c_pcr_amplification",
                difficulty = "Medium",
                prompt = "During the primer annealing step of PCR, the oligonucleotide primers attach to the:",
                explanation = "Primers anneal to the complementary 3' ends of both single-stranded template DNA strands so that Taq polymerase can synthesize new strands in the 5' to 3' direction.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_pcr_4_a", questionId = "q_biotech_pcr_4", label = "A", text = "3' ends of the template strands", isCorrect = true),
                QuestionOptionEntity(id = "opt_pcr_4_b", questionId = "q_biotech_pcr_4", label = "B", text = "5' ends of the template strands", isCorrect = false),
                QuestionOptionEntity(id = "opt_pcr_4_c", questionId = "q_biotech_pcr_4", label = "C", text = "Internal palindrome sequences only", isCorrect = false),
                QuestionOptionEntity(id = "opt_pcr_4_d", questionId = "q_biotech_pcr_4", label = "D", text = "Ori locus of the template", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_biotech_pcr_5",
                conceptId = "c_pcr_amplification",
                difficulty = "Hard",
                prompt = "Which of the following reaction components provides the essential divalent cofactor required by Taq DNA polymerase?",
                explanation = "Magnesium chloride (MgCl2 / Mg2+ ions) acts as an essential cofactor for Taq DNA polymerase catalytic activity and stabilization of primer-template duplexes.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_pcr_5_a", questionId = "q_biotech_pcr_5", label = "A", text = "Mg2+ ions", isCorrect = true),
                QuestionOptionEntity(id = "opt_pcr_5_b", questionId = "q_biotech_pcr_5", label = "B", text = "Fe3+ ions", isCorrect = false),
                QuestionOptionEntity(id = "opt_pcr_5_c", questionId = "q_biotech_pcr_5", label = "C", text = "Cu2+ ions", isCorrect = false),
                QuestionOptionEntity(id = "opt_pcr_5_d", questionId = "q_biotech_pcr_5", label = "D", text = "Na+ ions", isCorrect = false)
            )
        ),

        // Concept 5: Bioreactors & Downstream (5 MCQs)
        Pair(
            QuestionEntity(
                id = "q_biotech_bio_1",
                conceptId = "c_bioreactors_downstream",
                difficulty = "Medium",
                prompt = "What is the distinct structural advantage of a sparged stirred-tank bioreactor over a simple stirred-tank bioreactor?",
                explanation = "In a sparged stirred-tank bioreactor, sterile air bubbles are sparged through the medium, which dramatically increases the surface area for oxygen transfer across the culture broth.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_bio_1_a", questionId = "q_biotech_bio_1", label = "A", text = "Sparging sterile air bubbles increases surface area for oxygen transfer", isCorrect = true),
                QuestionOptionEntity(id = "opt_bio_1_b", questionId = "q_biotech_bio_1", label = "B", text = "Operates without an agitation motor", isCorrect = false),
                QuestionOptionEntity(id = "opt_bio_1_c", questionId = "q_biotech_bio_1", label = "C", text = "Requires no temperature or pH regulation jacket", isCorrect = false),
                QuestionOptionEntity(id = "opt_bio_1_d", questionId = "q_biotech_bio_1", label = "D", text = "Functions purely under anaerobic conditions", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_biotech_bio_2",
                conceptId = "c_bioreactors_downstream",
                difficulty = "Hard",
                prompt = "Which of the following processes is NOT a component of Downstream Processing in biotechnology?",
                explanation = "Downstream processing strictly includes separation and purification of the product, quality control, and formulation with preservatives. Biosynthetic fermentation inside the bioreactor is Upstream processing.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_bio_2_a", questionId = "q_biotech_bio_2", label = "A", text = "Biosynthetic fermentation of cells in bioreactor", isCorrect = true),
                QuestionOptionEntity(id = "opt_bio_2_b", questionId = "q_biotech_bio_2", label = "B", text = "Separation of product from biomass", isCorrect = false),
                QuestionOptionEntity(id = "opt_bio_2_c", questionId = "q_biotech_bio_2", label = "C", text = "Purification of active therapeutic protein", isCorrect = false),
                QuestionOptionEntity(id = "opt_bio_2_d", questionId = "q_biotech_bio_2", label = "D", text = "Quality control testing and clinical validation", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_biotech_bio_3",
                conceptId = "c_bioreactors_downstream",
                difficulty = "Easy",
                prompt = "What is the typical commercial operating volume of an industrial stirred-tank bioreactor?",
                explanation = "Large-scale industrial bioreactors typically process volumes ranging between 100 and 1000 liters of culture broth.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_bio_3_a", questionId = "q_biotech_bio_3", label = "A", text = "100 to 1000 Liters", isCorrect = true),
                QuestionOptionEntity(id = "opt_bio_3_b", questionId = "q_biotech_bio_3", label = "B", text = "1 to 5 Liters", isCorrect = false),
                QuestionOptionEntity(id = "opt_bio_3_c", questionId = "q_biotech_bio_3", label = "C", text = "10,000 to 50,000 Liters", isCorrect = false),
                QuestionOptionEntity(id = "opt_bio_3_d", questionId = "q_biotech_bio_3", label = "D", text = "100 to 500 Milliliters", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_biotech_bio_4",
                conceptId = "c_bioreactors_downstream",
                difficulty = "Medium",
                prompt = "The curved base in a cylindrical stirred-tank bioreactor is specifically engineered to:",
                explanation = "The curved base facilitates complete and even mixing of reactor contents without stagnation or settling of microbial cells in corner dead zones.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_bio_4_a", questionId = "q_biotech_bio_4", label = "A", text = "Facilitate mixing and prevent dead stagnation zones", isCorrect = true),
                QuestionOptionEntity(id = "opt_bio_4_b", questionId = "q_biotech_bio_4", label = "B", text = "Increase electrical conductivity", isCorrect = false),
                QuestionOptionEntity(id = "opt_bio_4_c", questionId = "q_biotech_bio_4", label = "C", text = "Reduce manufacturing cost of stainless steel", isCorrect = false),
                QuestionOptionEntity(id = "opt_bio_4_d", questionId = "q_biotech_bio_4", label = "D", text = "Filter out large clumps automatically", isCorrect = false)
            )
        ),
        Pair(
            QuestionEntity(
                id = "q_biotech_bio_5",
                conceptId = "c_bioreactors_downstream",
                difficulty = "Hard",
                prompt = "Continuous culture systems in bioreactors maintain cells in which growth phase to maximize product yield?",
                explanation = "Continuous addition of fresh medium and removal of spent medium maintains the microbial culture in its physiologically most active exponential/logarithmic growth phase.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_bio_5_a", questionId = "q_biotech_bio_5", label = "A", text = "Exponential (Log) phase", isCorrect = true),
                QuestionOptionEntity(id = "opt_bio_5_b", questionId = "q_biotech_bio_5", label = "B", text = "Lag phase", isCorrect = false),
                QuestionOptionEntity(id = "opt_bio_5_c", questionId = "q_biotech_bio_5", label = "C", text = "Stationary phase", isCorrect = false),
                QuestionOptionEntity(id = "opt_bio_5_d", questionId = "q_biotech_bio_5", label = "D", text = "Decline/Death phase", isCorrect = false)
            )
        )
    )
}

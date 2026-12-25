package com.example.data.seed

import com.example.data.model.ConceptContentEntity
import com.example.data.model.QuestionEntity
import com.example.data.model.QuestionOptionEntity

/**
 * Phase 2A-B Batch 2 Concept Content Packages & NEET-style MCQs
 * 22 Concepts across 6 Chapters with full 15 educational components and visual specifications.
 */
object Batch2ExpansionContents {

    fun getBatch2Contents(): List<ConceptContentEntity> = listOf(
        // 1. Incomplete Dominance & Codominance
        ConceptContentEntity(
            id = "cc_incomplete_dominance_codominance",
            conceptId = "c_incomplete_dominance_codominance",
            version = 1,
            explanationSimple = "Incomplete dominance gives an intermediate blend (red + white = pink flowers in Snapdragon), while codominance expresses both alleles equally side-by-side (like AB blood type with both A and B glycoproteins).",
            explanationStandard = "In incomplete dominance (e.g. Antirrhinum majus / Mirabilis jalapa), the heterozygous F1 phenotype does not resemble either parent; crossing pure red (RR) and pure white (rr) produces pink (Rr) with identical genotypic and phenotypic ratios of 1:2:1 (1 Red : 2 Pink : 1 White). In codominance (e.g. ABO blood group system governed by gene I with IA, IB, i alleles), IA and IB produce their respective sugar polymers on red cell surfaces; IAIB individuals express both sugars simultaneously. Gene I has 3 alleles yielding 6 genotypes and 4 phenotypes.",
            explanationAdvanced = "Molecularly, incomplete dominance arises when the wild-type allele produces an enzyme with normal catalytic efficiency, whereas the modified/mutated allele produces a non-functional enzyme or no enzyme, making one copy insufficient (haploinsufficiency). In codominance, both alleles produce active, structurally distinct glycosyltransferases that transfer N-acetylgalactosamine (IA) and galactose (IB) onto the H-antigen core oligosaccharide.",
            analogy = "Incomplete dominance is like mixing red and white paint to create pink paint. Codominance is like a zebra having distinct black and white stripes together without blending into grey.",
            examples = listOf(
                "Antirrhinum majus (snapdragon or dog flower) flower color inheritance.",
                "Human ABO blood groups (IA, IB codominance producing AB blood group; multiple allelism in population).",
                "Coat color in Andalusian fowl and roan coat in cattle."
            ),
            keyPoints = listOf(
                "F2 phenotypic ratio in incomplete dominance is 1:2:1, exactly matching the 1:2:1 genotypic ratio.",
                "Mendel's monohybrid phenotypic 3:1 ratio is modified to 1:2:1 in incomplete dominance.",
                "Multiple alleles (3 in ABO) can be detected only when population studies are made, as an individual can possess only two alleles.",
                "Allele 'i' does not produce any surface antigen sugar."
            ),
            commonMistakes = listOf(
                "Assuming pink color in F1 is due to blending of genetic factors (blending inheritance was disproved when parental red and white re-emerged in F2).",
                "Confusing incomplete dominance with codominance in ABO blood grouping."
            ),
            misconceptions = listOf(
                "Misconception: Pink flowers mean the red and white alleles have physically fused. Reality: Alleles segregate unaltered in gametogenesis according to the Law of Segregation.",
                "Misconception: IA and IB alleles mutate into each other. Reality: They are discrete codominant alleles encoding distinct transferase enzymes."
            ),
            visualSpec = """{"title":"Incomplete Dominance vs Codominance","type":"genetic_cross","p_generation":"RR (Red) x rr (White)","f1":"Rr (100% Pink)","f2_ratio":"1 RR (Red) : 2 Rr (Pink) : 1 rr (White)","blood_group_table":[{"genotype":"IA IA, IA i","phenotype":"Type A"},{"genotype":"IB IB, IB i","phenotype":"Type B"},{"genotype":"IA IB","phenotype":"Type AB (Codominant)"},{"genotype":"i i","phenotype":"Type O"}]}""",
            sourceNotes = "NCERT Biology Class XII Chapter 5: Principles of Inheritance and Variation. Section 5.2.2 Incomplete Dominance and Co-dominance.",
            sourceTier = 1,
            status = "published"
        ),

        // 2. Dihybrid Cross & Law of Independent Assortment
        ConceptContentEntity(
            id = "cc_dihybrid_independent_assortment",
            conceptId = "c_dihybrid_independent_assortment",
            version = 1,
            explanationSimple = "A dihybrid cross tracks two independent traits simultaneously (like seed shape and seed color). Mendel found that round/wrinkled sorts completely independently from yellow/green, giving a classic 9:3:3:1 ratio.",
            explanationStandard = "Mendel crossed pea plants differing in two traits: Round Yellow seeds (RRYY) and Wrinkled Green seeds (rryy). The F1 generation was 100% Round Yellow (RrYy). Selfing F1 produced 16 combinations with 4 distinct phenotypes in the ratio of 9 Round Yellow : 3 Round Green : 3 Wrinkled Yellow : 1 Wrinkled Green. This led to the Law of Independent Assortment: when two pairs of traits are combined in a hybrid, segregation of one pair of characters is independent of the other pair during gamete formation.",
            explanationAdvanced = "The mathematical basis of 9:3:3:1 is the product of two independent 3:1 monohybrid crosses: (3 Round + 1 Wrinkled) x (3 Yellow + 1 Green) = 9 Round Yellow + 3 Round Green + 3 Wrinkled Yellow + 1 Wrinkled Green. Cytologically, independent assortment is governed by the random orientation and separation of non-homologous bivalents on the equatorial metaphase plate during Meiosis I.",
            analogy = "Flipping a coin for heads/tails has zero influence on rolling a 6-sided die. Seed shape and seed color are two independent coin flips happening at the same time.",
            examples = listOf(
                "Mendel's pea seed cross: Round/Wrinkled (R/r) and Yellow/Green (Y/y).",
                "Dihybrid test cross (RrYy x rryy) yields equal 1:1:1:1 phenotypic and genotypic ratio."
            ),
            keyPoints = listOf(
                "F2 phenotypic ratio: 9:3:3:1 (9 parental, 3 recombinant, 3 recombinant, 1 parental).",
                "Recombinant phenotypes (Round Green and Wrinkled Yellow) make up 6/16 = 37.5% of F2 progeny.",
                "Dihybrid test cross ratio is 1:1:1:1.",
                "Law of Independent Assortment holds true strictly for genes located on different non-homologous chromosomes (unlinked genes)."
            ),
            commonMistakes = listOf(
                "Applying the law of independent assortment to syntenic linked genes on the same chromosome.",
                "Confusing dihybrid phenotypic ratio (9:3:3:1) with dihybrid genotypic ratio (1:2:1:2:4:2:1:2:1)."
            ),
            misconceptions = listOf(
                "Misconception: Independent assortment is a universal biological law. Reality: Linkage is a major biological exception discovered by Morgan.",
                "Misconception: 9:3:3:1 means exactly 16 plants must grow. Reality: It is a statistical probability ratio requiring large sample sizes."
            ),
            visualSpec = """{"title":"Mendelian Dihybrid Punnett Square","type":"punnett_16_grid","gametes":["RY","Ry","rY","ry"],"phenotypes":{"Round Yellow":9,"Round Green":3,"Wrinkled Yellow":3,"Wrinkled Green":1},"recombination_pct":37.5}""",
            sourceNotes = "NCERT Class XII Chapter 5 Section 5.3: Inheritance of Two Genes, Law of Independent Assortment.",
            sourceTier = 1,
            status = "published"
        ),

        // 3. Chromosomal Theory of Inheritance & Linkage
        ConceptContentEntity(
            id = "cc_chromosomal_theory_linkage",
            conceptId = "c_chromosomal_theory_linkage",
            version = 1,
            explanationSimple = "Genes reside at specific addresses on chromosomes. When two genes are close together on the same chromosome, they travel together into gametes as a linked package, violating Mendel's 9:3:3:1 ratio.",
            explanationStandard = "Sutton and Boveri (1902) noted the parallelism between chromosome behavior during Meiosis and Mendelian factor segregation, establishing the Chromosomal Theory of Inheritance. T.H. Morgan provided experimental verification using Drosophila melanogaster. In crosses involving X-linked genes (yellow body, white eyes vs wild type), Morgan found the F2 ratio deviated significantly from 9:3:3:1 because the genes were physically linked on the X chromosome. Alfred Sturtevant utilized recombination frequencies to construct the first genetic linkage maps.",
            explanationAdvanced = "Linkage strength is inversely proportional to the physical distance between two gene loci. Tight linkage (e.g. yellow body and white eye in Drosophila) yields only 1.3% recombination, whereas loose linkage (white eye and miniature wing) exhibits 37.2% recombination. Maximum observable recombination frequency between two linked loci is 50%, beyond which genes behave as if assorting independently.",
            analogy = "Two passengers sitting in the same car (linked genes on a chromosome) will almost always arrive at the same destination together, unless an accident splits the car (crossing over). Passengers in separate cars travel independently.",
            examples = listOf(
                "Morgan's Drosophila cross of Yellow body/white eye (1.3% recombination - tight linkage).",
                "Morgan's Drosophila cross of White eye/miniature wing (37.2% recombination - loose linkage).",
                "Genetic mapping in Drosophila and Human Genome Project using centimorgans (cM)."
            ),
            keyPoints = listOf(
                "Why Drosophila: breeds year-round, 2-week life cycle, single mating yields hundreds of progeny, clear sexual dimorphism, easily viewed under low-power microscope.",
                "1% recombination frequency = 1 map unit = 1 centiMorgan (cM).",
                "Sutton & Boveri united Mendelian genetics with cytological cytology of meiotic chromosome reduction.",
                "Recombination occurs during Pachytene stage of Meiosis I via homologous non-sister chromatid crossing over."
            ),
            commonMistakes = listOf(
                "Thinking recombination frequency can exceed 50% for two genes on the same chromosome.",
                "Confusing Sutton & Boveri (theorists) with Morgan (experimental proof)."
            ),
            misconceptions = listOf(
                "Misconception: Linkage creates new alleles. Reality: Linkage preserves parental combinations; crossing over generates recombinants.",
                "Misconception: All genes on the same chromosome show 0% recombination. Reality: Only complete linkage shows 0%; most show partial linkage."
            ),
            visualSpec = """{"title":"Morgan's Linkage & Recombination in Drosophila","type":"chromosome_map","cross_a":{"genes":"Yellow body (y), White eye (w)","parental_pct":98.7,"recombinant_pct":1.3,"linkage":"Tightly Linked"},"cross_b":{"genes":"White eye (w), Miniature wing (m)","parental_pct":62.8,"recombinant_pct":37.2,"linkage":"Loosely Linked"}}""",
            sourceNotes = "NCERT Class XII Chapter 5 Section 5.3.2 & 5.3.3: Chromosomal Theory of Inheritance, Linkage and Recombination.",
            sourceTier = 1,
            status = "published"
        ),

        // 4. Pedigree Analysis & Genetic Disorders
        ConceptContentEntity(
            id = "cc_genetic_disorders_pedigree",
            conceptId = "c_genetic_disorders_pedigree",
            version = 1,
            explanationSimple = "Pedigree charts track hereditary diseases across family trees. Mendelian disorders are single-gene mutations (like Sickle-cell and Hemophilia), while chromosomal disorders involve whole missing or extra chromosomes (like Down syndrome).",
            explanationStandard = "Pedigree analysis uses standard symbols (squares for males, circles for females, shaded for affected) to determine inheritance modes: Autosomal Dominant (Myotonic dystrophy), Autosomal Recessive (Sickle-cell anemia, Phenylketonuria, Thalassemia), and Sex-linked Recessive (Hemophilia, Color blindness). Sickle-cell anemia involves a point mutation converting GAG codon to GUG at position 6 of the beta-globin chain, substituting Glutamic acid with Valine. Down's syndrome is an aneuploidy caused by Trisomy 21 (47, XX/XY +21).",
            explanationAdvanced = "In Sickle-cell anemia, deoxygenation induces mutant HbS polymerization into rigid fibrous polymers that distort erythrocytes into sickle shapes, causing vaso-occlusive crises and hemolytic anemia. Phenylketonuria (PKU) is an inborn error of metabolism lacking hepatic phenylalanine hydroxylase, accumulating phenylalanine and phenylpyruvate causing mental retardation. Klinefelter's syndrome (47, XXY) features gynecomastia and sterility, while Turner's syndrome (45, X0) features rudimentary ovaries and short stature.",
            analogy = "A pedigree chart is like an electrical schematic diagram of a house wiring system, allowing engineers to pinpoint exactly which circuit breaker (gene locus) has tripped.",
            examples = listOf(
                "Royal family pedigree of Hemophilia ('Christmas disease' / Queen Victoria's carrier lineage).",
                "Sickle-cell carrier advantage (HbA/HbS) conferring resistance to Plasmodium falciparum malaria in endemic zones.",
                "Karyotyping of Down syndrome (Trisomy 21), Turner syndrome (45, X0), and Klinefelter syndrome (47, XXY)."
            ),
            keyPoints = listOf(
                "Hemophilia & Color blindness: X-linked recessive, showing criss-cross inheritance from father to carrier daughter to grandson.",
                "Sickle-cell point mutation: GAG (Glutamic acid) -> GUG (Valine) at 6th position of beta-globin chain.",
                "Thalassemia is quantitative (reduced synthesis of normal globin chains); Sickle-cell is qualitative (defective globin synthesis).",
                "Aneuploidy arises from non-disjunction of chromatids during cell division."
            ),
            commonMistakes = listOf(
                "Thinking Sickle-cell anemia is sex-linked (it is strictly Autosomal Recessive on Chromosome 11).",
                "Confusing Thalassemia (quantitative disorder) with Sickle-cell (qualitative disorder)."
            ),
            misconceptions = listOf(
                "Misconception: Down syndrome only affects boys. Reality: Autosomal trisomy 21 affects both males and females equally.",
                "Misconception: A carrier of an autosomal recessive disease shows severe symptoms. Reality: Heterozygous carriers are clinically asymptomatic."
            ),
            visualSpec = """{"title":"Pedigree Analysis & Sickle Cell Point Mutation","type":"pedigree_flow","symbols":{"square":"Male","circle":"Female","filled":"Affected","horizontal_line":"Mating"},"mutation":{"dna_normal":"CTC -> GAG (Glu)","dna_mutant":"CAC -> GUG (Val)","position":6,"chain":"Beta-globin"}}""",
            sourceNotes = "NCERT Class XII Chapter 5 Section 5.8: Genetic Disorders, Mendelian & Chromosomal Disorders.",
            sourceTier = 1,
            status = "published"
        ),

        // 5. DNA Packaging & Nucleosome Structure
        ConceptContentEntity(
            id = "cc_dna_packaging_nucleosome",
            conceptId = "c_dna_packaging_nucleosome",
            version = 1,
            explanationSimple = "A human cell contains 2.2 meters of DNA packed into a microscopic 6-micrometer nucleus by winding negatively charged DNA around spool-like positively charged histone protein balls called nucleosomes.",
            explanationStandard = "The total length of human diploid DNA is approximately 2.2 meters (6.6 x 10^9 bp x 0.34 x 10^-9 m). In eukaryotes, packaging is achieved via basic proteins called histones, rich in positively charged basic amino acids lysine and arginine. Eight histone molecules form a histone octamer (two each of H2A, H2B, H3, H4). Negatively charged DNA (due to phosphate backbone) is wrapped around the octamer to form a nucleosome containing 200 bp of DNA. H1 histone seals the entry/exit points of linker DNA.",
            explanationAdvanced = "Nucleosomes repeat to form a 'beads-on-a-string' structure (10 nm chromatin fiber) visible under electron microscopy. This coils into a 30 nm solenoid fiber and further condenses via Non-Histone Chromosomal (NHC) proteins into metaphase chromosomes. In interphase nuclei, Euchromatin is loosely packed, light-staining, and transcriptionally active, whereas Heterochromatin is densely packed, dark-staining, and transcriptionally inactive.",
            analogy = "Wrapping 2.2 meters of kite string neatly around hundreds of small wooden spools (histone octamers) so it fits into a tiny matchbox without tangling.",
            examples = listOf(
                "Human diploid cell containing 6.6 x 10^9 bp compacted into 46 chromosomes.",
                "Prokaryotic nucleoid packaging using positively charged polyamines in E. coli."
            ),
            keyPoints = listOf(
                "Histone octamer: 2x (H2A + H2B + H3 + H4). H1 is the linker histone outside the core.",
                "DNA core wraps ~1.65 turns (146 bp core + linker = 200 bp total per nucleosome).",
                "Histones carry positive charge due to basic amino acids Lysine and Arginine.",
                "Euchromatin: active, light staining. Heterochromatin: inactive, dark staining."
            ),
            commonMistakes = listOf(
                "Including H1 inside the histone octamer core (H1 is external linker histone).",
                "Thinking prokaryotes possess histone octamers (prokaryotes lack histones, using non-histone basic proteins/polyamines)."
            ),
            misconceptions = listOf(
                "Misconception: DNA is positively charged. Reality: Phosphate groups make DNA strongly negatively charged.",
                "Misconception: Heterochromatin is actively transcribed. Reality: Heterochromatin is transcriptionally silent."
            ),
            visualSpec = """{"title":"Nucleosome Core Particle & Chromatin Fiber","type":"molecular_structure","octamer":["H2A (x2)","H2B (x2)","H3 (x2)","H4 (x2)"],"linker_histone":"H1","dna_turns":"1.65 turns (200 bp)","fiber_stages":["2 nm DNA duplex","10 nm beads-on-string","30 nm solenoid","300 nm loops","700 nm chromatid","1400 nm chromosome"]}""",
            sourceNotes = "NCERT Class XII Chapter 6 Section 6.2: Packaging of DNA Helix.",
            sourceTier = 1,
            status = "published"
        ),

        // 6. Meselson-Stahl Experiment
        ConceptContentEntity(
            id = "cc_meselson_stahl_replication",
            conceptId = "c_meselson_stahl_replication",
            version = 1,
            explanationSimple = "Meselson and Stahl proved that when DNA copies itself, each new DNA double helix keeps one original strand and makes one new strand (semi-conservative replication) using heavy nitrogen (15N) labeling.",
            explanationStandard = "Matthew Meselson and Franklin Stahl (1958) grew E. coli in a medium containing heavy isotope 15NH4Cl for many generations until 15N was incorporated into DNA. Cells were then transferred to a light 14NH4Cl medium. Samples were taken at 20-minute generation intervals and DNA was analyzed on a Cesium Chloride (CsCl) density gradient. Generation 1 (20 min) showed a single intermediate hybrid density (15N-14N), ruling out conservative replication. Generation 2 (40 min) showed equal proportions of hybrid (15N-14N) and light (14N-14N) DNA in a 1:1 ratio, proving semi-conservative replication.",
            explanationAdvanced = "Taylor et al. (1958) independently proved semi-conservative replication in eukaryotic chromosomes using radioactive tritiated thymidine (3H-thymidine) in Vicia faba (broad bean) root tip cells. CsCl equilibrium density gradient centrifugation separates nucleic acids strictly on buoyant density: Heavy 15N-15N > Hybrid 15N-14N > Light 14N-14N.",
            analogy = "Tearing a zipper in half and using each half as a template to build a matching new zipper half, so every new zipper consists of one vintage half and one brand new half.",
            examples = listOf(
                "E. coli replication in 15N and 14N media with 20-minute cell division cycles.",
                "Taylor's 3H-thymidine autoradiography in Vicia faba root tips."
            ),
            keyPoints = listOf(
                "15N is a heavy stable isotope, NOT radioactive (detected by CsCl buoyant density, not Geiger counter).",
                "Gen 0 (0 min): 100% Heavy (15N-15N).",
                "Gen 1 (20 min): 100% Intermediate Hybrid (15N-14N).",
                "Gen 2 (40 min): 50% Hybrid (15N-14N) and 50% Light (14N-14N) -> 1:1 ratio.",
                "Gen 3 (60 min): 25% Hybrid and 75% Light -> 1:3 ratio."
            ),
            commonMistakes = listOf(
                "Describing 15N as a radioactive isotope (15N is a stable non-radioactive heavy isotope).",
                "Confusing Meselson & Stahl (E. coli, 15N, CsCl) with Taylor (Vicia faba, radioactive thymidine)."
            ),
            misconceptions = listOf(
                "Misconception: Generation 1 yielded two separate heavy and light bands. Reality: Gen 1 yielded exactly one hybrid band.",
                "Misconception: Dispersive replication was proved. Reality: Dispersive was eliminated because Gen 2 yielded two distinct discrete bands rather than a shifted single diffuse band."
            ),
            visualSpec = """{"title":"Meselson-Stahl Centrifugation Density Profiles","type":"density_gradient","timeline":[{"time":"0 min (Gen 0)","medium":"15N","bands":[{"type":"Heavy (15N-15N)","pct":100}]},{"time":"20 min (Gen 1)","medium":"14N","bands":[{"type":"Hybrid (15N-14N)","pct":100}]},{"time":"40 min (Gen 2)","medium":"14N","bands":[{"type":"Light (14N-14N)","pct":50},{"type":"Hybrid (15N-14N)","pct":50}]},{"time":"60 min (Gen 3)","medium":"14N","bands":[{"type":"Light (14N-14N)","pct":75},{"type":"Hybrid (15N-14N)","pct":25}]}]}""",
            sourceNotes = "NCERT Class XII Chapter 6 Section 6.4.2: The Experimental Proof of DNA Replication.",
            sourceTier = 1,
            status = "published"
        ),

        // 7. Transcription in Prokaryotes vs Eukaryotes
        ConceptContentEntity(
            id = "cc_transcription_prokaryote_eukaryote",
            conceptId = "c_transcription_prokaryote_eukaryote",
            version = 1,
            explanationSimple = "Transcription copies DNA's code into RNA. In bacteria, transcription and translation happen simultaneously, while in human cells, immature pre-mRNA must be capped, spliced (removing non-coding introns), and given a poly-A tail.",
            explanationStandard = "Transcription involves copying genetic information from the template strand (3'->5') of DNA into RNA (synthesized 5'->3') by RNA Polymerase. The transcription unit comprises a Promoter, Structural Gene, and Terminator. In prokaryotes, a single RNA polymerase catalyzes all transcription, initiating with sigma factor and terminating with rho factor. In eukaryotes, three distinct RNA polymerases operate: Pol I (rRNAs 28S, 18S, 5.8S), Pol II (precursor mRNA / hnRNA), and Pol III (tRNA, 5S rRNA, snRNA). Eukaryotic hnRNA undergoes post-transcriptional modifications: 5'-capping (7-methylguanosine triphosphate), Splicing (snRNPs remove introns and join exons), and 3'-polyadenylation (200-300 adenylate residues).",
            explanationAdvanced = "The coding strand (5'->3') does not code for RNA but is used by convention to define promoter coordinates (-10 TATA box, -35 sequence). Split-gene arrangement with exons (expressed sequences) and introns (intervening sequences) is an ancient eukaryotic hallmark. Alternative splicing enables a single gene to encode multiple protein isoforms.",
            analogy = "Editing a raw movie recording: non-essential outtakes and bloopers (introns) are snipped out, meaningful story scenes (exons) are spliced together, and a title card (5' cap) and end credits (poly-A tail) are attached before cinema release.",
            examples = listOf(
                "Coupled transcription-translation in E. coli cytoplasm lacking nuclear envelope.",
                "Eukaryotic split-gene processing in nucleus prior to nuclear pore export into cytoplasm."
            ),
            keyPoints = listOf(
                "RNA polymerase synthesizes RNA strictly in the 5' -> 3' direction, reading the template strand in the 3' -> 5' direction.",
                "Coding strand sequence is identical to mRNA except T is replaced by U.",
                "Eukaryotic RNA Polymerase II transcribes hnRNA (heterogeneous nuclear RNA).",
                "Splicing removes introns (non-coding) and ligates exons (coding)."
            ),
            commonMistakes = listOf(
                "Using the coding strand as the template for transcription (template is 3'->5'; coding is 5'->3').",
                "Assigning tRNA transcription to RNA Pol II (tRNA is transcribed by RNA Pol III)."
            ),
            misconceptions = listOf(
                "Misconception: Introns are present in mature cytoplasmic mRNA. Reality: Introns are strictly removed in the nucleus by spliceosomes.",
                "Misconception: Prokaryotes undergo post-transcriptional capping and tailing. Reality: Bacterial mRNA is directly functional without processing."
            ),
            visualSpec = """{"title":"Transcription Unit & Eukaryotic Post-Transcriptional Splicing","type":"molecular_pathway","transcription_unit":{"promoter":"5'-end (upstream)","template_strand":"3' -> 5'","coding_strand":"5' -> 3'","terminator":"3'-end (downstream)"},"eukaryotic_processing":["Synthesis of hnRNA by RNA Pol II","5' Capping with 7-methylguanosine (7-mG)","Spliceosome excision of introns & exon ligation","3' Polyadenylation (200-300 poly-A tail)","Mature mRNA export to cytoplasm"]}""",
            sourceNotes = "NCERT Class XII Chapter 6 Section 6.5: Transcription in Prokaryotes and Eukaryotes.",
            sourceTier = 1,
            status = "published"
        ),

        // 8. Genetic Code & Translation Mechanism
        ConceptContentEntity(
            id = "cc_genetic_code_translation",
            conceptId = "c_genetic_code_translation",
            version = 1,
            explanationSimple = "The genetic code is a triplet dictionary where 64 three-letter RNA codons translate into 20 amino acids. tRNA act as adapter trucks carrying specific amino acids to ribosomes to build protein chains.",
            explanationStandard = """1. Deciphering the Genetic Code:
• George Gamow proposed triplet code logic. Marshall Nirenberg, Severo Ochoa, and Har Gobind Khorana experimentally cracked the codons.

2. Salient Properties of the Genetic Code:
• Triplet: 61 sense codons code for 20 amino acids; 3 stop/nonsense codons (UAA, UAG, UGA) terminate translation.
• Degenerate: Most amino acids are specified by more than one codon.
• Unambiguous & Specific: Each codon codes for only ONE amino acid.
• Universal: UUU codes for Phenylalanine from bacteria to human (minor mitochondrial/protozoan exceptions).
• Dual Function of AUG: Initiator codon + codes for Methionine (Met).
• Commaless & Non-Overlapping: Read continuously 5'->3' without punctuation.

3. Four Stages of Translation:
• Aminoacylation: Charging of tRNA with amino acid + ATP via Aminoacyl-tRNA synthetase.
• Initiation: Small ribosomal subunit & initiator tRNA-Met bind mRNA at AUG in the P-site.
• Elongation: Next aminoacyl-tRNA binds A-site; peptidyl transferase (23S rRNA in bacteria) forms peptide bonds.
• Termination: Stop codon in A-site binds Release Factors, cleaving and releasing polypeptide.""",
            explanationAdvanced = "Cloverleaf 2D structure of tRNA folds into an inverted L-shaped 3D structure. The amino acid attaches at the 3'-CCA end, while the anticodon loop pairs antiparallel with the mRNA codon. Wobble hypothesis allows non-Watson-Crick base pairing at the 3rd codon position (e.g. Inosine pairing with U, C, A), reducing the number of required tRNAs from 61 to ~31-45.",
            analogy = "A multilingual dictionary where three-letter Morse code words (codons) are matched by an adapter translator (tRNA) to place the exact puzzle pieces (amino acids) onto a conveyor belt (ribosome).",
            examples = listOf(
                "AUG coding for formyl-methionine in prokaryotes and methionine in eukaryotes.",
                "Severo Ochoa enzyme (polynucleotide phosphorylase) synthesizing RNA without DNA template."
            ),
            keyPoints = listOf(
                "Total 64 codons: 61 sense codons + 3 stop/nonsense codons (UAA - Ochre, UAG - Amber, UGA - Opal).",
                "Non-overlapping and commaless reading frame.",
                "23S rRNA in prokaryotic 50S ribosome acts as a ribozyme (peptidyl transferase) forming peptide bonds.",
                "Aminoacyl-tRNA synthetase requires ATP for tRNA charging."
            ),
            commonMistakes = listOf(
                "Thinking stop codons code for special terminator amino acids (stop codons bind protein release factors, not aminoacyl-tRNAs).",
                "Reading the anticodon in 5'->3' parallel instead of 3'->5' antiparallel to mRNA."
            ),
            misconceptions = listOf(
                "Misconception: One amino acid has only one codon. Reality: 18 out of 20 amino acids have multiple codons (degeneracy).",
                "Misconception: Ribosomes are made purely of proteins. Reality: Ribosomes are catalytic ribonucleoproteins where rRNA provides peptidyl transferase ribozyme activity."
            ),
            visualSpec = """{"title":"Genetic Code Triplet & Translation Elongation Cycle","type":"translation_cycle","stages":[{"step":"1. Aminoacylation","desc":"Amino Acid + ATP + tRNA -> Aminoacyl-tRNA + AMP + PPi"},{"step":"2. Initiation","desc":"AUG binds initiator tRNA-Met at ribosomal P-site"},{"step":"3. Elongation","desc":"Incoming charged tRNA enters A-site; 23S rRNA catalyzes peptide bond"},{"step":"4. Translocation","desc":"Ribosome moves 1 codon 5'->3'; uncharged tRNA exits via E-site"},{"step":"5. Termination","desc":"Release factor binds stop codon (UAA/UAG/UGA), releasing polypeptide"}]}""",
            sourceNotes = "NCERT Class XII Chapter 6 Section 6.6 & 6.7: Genetic Code, tRNA, and Translation Mechanism.",
            sourceTier = 1,
            status = "published"
        ),

        // 9. Lac Operon Regulation
        ConceptContentEntity(
            id = "cc_lac_operon_regulation",
            conceptId = "c_lac_operon_regulation",
            version = 1,
            explanationSimple = "The Lac Operon is an on/off gene switch in E. coli. When lactose sugar is absent, a repressor locks the switch OFF. When lactose is present, it pulls the repressor off, turning the switch ON to digest lactose.",
            explanationStandard = "Elucidated by François Jacob and Jacques Monod, the Lac Operon in E. coli is a polycistronic inducible operon regulating lactose catabolism. It comprises: Regulator gene (i gene) encoding Lac Repressor, Promoter (P), Operator (O), and three Structural genes (Z, Y, A). In absence of lactose (inducer), repressor protein binds operator, blocking RNA polymerase from transcribing structural genes (OFF state). When lactose (or allolactose) enters via basal permease, it binds repressor, causing an allosteric conformational change that releases it from operator. RNA polymerase transcribes lacZ (beta-galactosidase: hydrolyzes lactose to glucose + galactose), lacY (permease: increases beta-galactoside permeability), and lacA (transacetylase).",
            explanationAdvanced = "Lac operon is primarily under negative inducible control. It is also subject to positive catabolite control via CAP-cAMP complex: when glucose is low, cAMP rises, CAP-cAMP binds upstream promoter enhancing RNA polymerase recruitment. If glucose is present, catabolite repression keeps operon transcription minimal even if lactose is available (diauxic growth).",
            analogy = "A security guard (repressor) blocking a doorway (operator). When a VIP with a pastry (lactose inducer) offers it to the guard, the guard steps away to eat, allowing workers (RNA polymerase) into the factory.",
            examples = listOf(
                "E. coli switching from glucose to lactose medium in laboratory culture.",
                "IPTG (isopropyl-beta-D-thiogalactopyranoside) used as non-metabolizable gratuitous inducer."
            ),
            keyPoints = listOf(
                "i gene does NOT mean inducer; 'i' stands for 'inhibitor'.",
                "Constitutive expression of i gene maintains repressor pool.",
                "Allolactose is the physiological inducer.",
                "lacZ = beta-galactosidase, lacY = permease, lacA = transacetylase."
            ),
            commonMistakes = listOf(
                "Thinking lac operon is 100% turned off when no lactose is present (a very low basal expression of permease must exist for initial entry).",
                "Confusing functions of lacZ and lacY."
            ),
            misconceptions = listOf(
                "Misconception: Glucose induces the lac operon. Reality: Glucose is the preferred carbon source and represses the lac operon.",
                "Misconception: The repressor binds the promoter. Reality: The repressor specifically binds the operator locus."
            ),
            visualSpec = """{"title":"Lac Operon Gene Regulation Circuit","type":"operon_circuit","states":{"repressed":{"inducer":"Absent","repressor_state":"Bound to Operator (O)","transcription":"Blocked (OFF)"},"induced":{"inducer":"Present (Allolactose)","repressor_state":"Inactivated & Detached","transcription":"Active (ON) -> Z (Beta-gal), Y (Permease), A (Transacetylase)"}}}""",
            sourceNotes = "NCERT Class XII Chapter 6 Section 6.8: Regulation of Gene Expression - The Lac Operon.",
            sourceTier = 1,
            status = "published"
        ),

        // 10. Origin of Life & Miller-Urey Experiment
        ConceptContentEntity(
            id = "cc_origin_of_life_miller_urey",
            conceptId = "c_origin_of_life_miller_urey",
            version = 1,
            explanationSimple = "Life began from non-living chemicals (chemical evolution). Stanley Miller and Harold Urey proved this in 1953 by sparking an artificial primitive atmosphere of methane, ammonia, hydrogen, and water vapor to create amino acids.",
            explanationStandard = "The Big Bang theory (20 billion years ago) explains universe origin; Earth formed ~4.5 billion years ago. Primitive reducing atmosphere lacked free O2 and contained CH4, NH3, H2O vapor, and H2. Oparin (Russia) and Haldane (England) proposed that the first forms of life arose from non-living organic molecules (chemical evolution). In 1953, S.L. Miller created similar reducing conditions in a closed laboratory setup: electric spark discharge (75,000V) at 800°C in a gas mixture of CH4 : NH3 : H2 (ratio 2:1:2) with water vapor. After one week, analysis revealed amino acids (Glycine, Alanine, Aspartic acid), supporting abiogenesis.",
            explanationAdvanced = "First non-cellular forms of life originated 3 billion years ago as giant self-replicating macromolecules (RNA, proteins, polysaccharides). First cellular forms arose ~2 billion years ago as anaerobic heterotrophs. Evolution of oxygenic photosynthesis by cyanobacteria converted Earth's reducing atmosphere into an oxidizing atmosphere ('Oxygen Catastrophe' and ozone layer formation).",
            analogy = "Simulating primordial lightning storms in a sealed chemistry flask to show how lifeless kitchen ingredients can naturally bake the building blocks of bread (amino acids).",
            examples = listOf(
                "Miller-Urey experiment yielding amino acids, sugars, nitrogen bases, and pigments.",
                "Analysis of Murchison meteorite revealing identical organic compounds formed in interstellar space."
            ),
            keyPoints = listOf(
                "Miller's gas ratio: Methane (CH4), Ammonia (NH3), Hydrogen (H2) in 2:1:2 ratio.",
                "Temperature in spark chamber was exactly 800°C.",
                "Amino acids formed in Miller's original experiment: Glycine, Alanine, and Aspartic acid.",
                "Primitive atmosphere was reducing (devoid of free molecular oxygen O2)."
            ),
            commonMistakes = listOf(
                "Including oxygen (O2) in Miller's gas flask (presence of O2 would oxidize reactants and prevent amino acid synthesis).",
                "Stating Miller created living cells (Miller synthesized non-living amino acid building blocks, not living cells)."
            ),
            misconceptions = listOf(
                "Misconception: Life originated on land. Reality: Life originated in primordial aquatic oceanic broth ('hot dilute soup' of Haldane).",
                "Misconception: Early organisms were aerobic autotrophs. Reality: First organisms were anaerobic chemoheterotrophs."
            ),
            visualSpec = """{"title":"Miller-Urey Closed Spark-Discharge Apparatus","type":"experimental_setup","components":[{"name":"Spark Chamber","gases":"CH4, NH3, H2, H2O vapor","temp":"800°C","energy":"Tungsten Electrodes"},{"name":"Condenser","action":"Cools steam into liquid runoff"},{"name":"Boiling Flask","action":"Supplies continuous water vapor"},{"name":"U-Trap / Sample Port","products":"Glycine, Alanine, Aspartic Acid"}]}""",
            sourceNotes = "NCERT Class XII Chapter 7 Section 7.1 & 7.2: Origin of Life and Evolution of Life Forms.",
            sourceTier = 1,
            status = "published"
        ),

        // 11. Homology, Analogy & Adaptive Radiation
        ConceptContentEntity(
            id = "cc_homology_analogy_adaptive_radiation",
            conceptId = "c_homology_analogy_adaptive_radiation",
            version = 1,
            explanationSimple = "Homologous organs share identical internal bones/anatomy but do different jobs (divergent evolution, like human arm and bat wing). Analogous organs look similar and do the same job but have completely different anatomy (convergent evolution, like bird wing and insect wing).",
            explanationStandard = "Comparative anatomy provides compelling evidence for evolution. Homology indicates common ancestry: structures having the same anatomical origin and embryonic plan but modified for different functions, resulting from Divergent Evolution (e.g. forelimbs of whales, bats, cheetah, and humans; vertebrate hearts/brains; Bougainvillea thorns and Cucurbita tendrils). Analogy indicates different ancestry: anatomically distinct structures evolving similar functions to adapt to similar habitats, resulting from Convergent Evolution (e.g. wings of butterfly and birds; eye of octopus and mammal; sweet potato root and potato stem). Adaptive Radiation is the evolutionary process of divergent diversification of an ancestral stock into different ecological niches (e.g. Darwin's Finches in Galapagos Islands and Australian Marsupials).",
            explanationAdvanced = "Convergent evolution of multiple adaptive radiations in isolated geographical areas produces parallel evolution (e.g. Australian marsupials mirroring placental mammals: Tasmanian wolf and Placental wolf, Marsupial mole and Placental mole, Sugar glider and Flying squirrel).",
            analogy = "Homology is like custom-modifying a single standard chassis into a racecar, tractor, and boat. Analogy is like a submarine and a dolphin having similar torpedo shapes because both swim through water.",
            examples = listOf(
                "Homology in plants: Thorns of Bougainvillea and Tendrils of Cucurbita (both are modified axillary buds).",
                "Analogy in plants: Sweet potato (root modification) and Potato (stem modification) storing starch.",
                "Adaptive Radiation: Darwin's finches evolving crushing, probing, and vegetarian beaks from an ancestral seed-eating finch."
            ),
            keyPoints = listOf(
                "Homology = Divergent Evolution = Common Ancestry = Same Anatomy, Different Function.",
                "Analogy = Convergent Evolution = Different Ancestry = Different Anatomy, Same Function.",
                "Darwin's Finches radiated on Galapagos Islands from an original seed-eating stock.",
                "Placental mammals and Australian marsupials illustrate convergent adaptive radiation."
            ),
            commonMistakes = listOf(
                "Classifying sweet potato and potato as homologous (they are analogous: root vs stem).",
                "Confusing divergent evolution (homology) with convergent evolution (analogy)."
            ),
            misconceptions = listOf(
                "Misconception: Fins of sharks and dolphins are homologous. Reality: Shark is a cartilaginous fish and dolphin is a mammal; their fins/flippers are analogous.",
                "Misconception: Adaptive radiation takes place over a single generation. Reality: It requires millions of years of geographic isolation and niche adaptation."
            ),
            visualSpec = """{"title":"Homology vs Analogy & Adaptive Radiation Spectrum","type":"evolutionary_tree","homology":{"pattern":"Divergent Evolution","ancestor":"Pentadactyl Limb","descendants":["Human Hand (Grasping)","Cheetah Forelimb (Running)","Whale Flipper (Swimming)","Bat Wing (Flying)"]},"analogy":{"pattern":"Convergent Evolution","converged_function":"Flight","sources":["Butterfly (Chitinous wing membrane)","Bird (Feathered bony forelimb)"]},"adaptive_radiation":"Darwin's Finches (Galapagos Islands seed-eating ancestor -> 14 beak morphs)"}""",
            sourceNotes = "NCERT Class XII Chapter 7 Section 7.3 & 7.4: Evidences for Evolution, Adaptive Radiation.",
            sourceTier = 1,
            status = "published"
        ),

        // 12. Hardy-Weinberg Equilibrium
        ConceptContentEntity(
            id = "cc_hardy_weinberg_equilibrium",
            conceptId = "c_hardy_weinberg_equilibrium",
            version = 1,
            explanationSimple = "Hardy-Weinberg equilibrium states that allele frequencies in a large random-mating population stay completely constant (p^2 + 2pq + q^2 = 1) unless evolution forces like mutation, migration, or natural selection disrupt it.",
            explanationStandard = "G.H. Hardy and Wilhelm Weinberg (1908) stated that allele frequencies in a population are stable and constant from generation to generation in the absence of evolutionary influences. For a gene with two alleles (A and a) with frequencies p and q respectively: p + q = 1. The binomial expansion of genotype frequencies is p^2 (AA) + 2pq (Aa) + q^2 (aa) = 1. Five key evolutionary factors disturb genetic equilibrium and cause evolution: 1) Gene migration / Gene flow, 2) Genetic drift (Sewall Wright effect in small populations, Founder effect, Bottleneck effect), 3) Mutation, 4) Genetic recombination, and 5) Natural selection (Stabilizing, Directional, or Disruptive).",
            explanationAdvanced = "Natural selection acting on quantitative polygenic traits produces three distinct curves: 1) Stabilizing selection: favors intermediate phenotypes and narrows curve peak (e.g. human birth weight ~3kg). 2) Directional selection: shifts peak toward one extreme (e.g. industrial melanism in Biston betularia, antibiotic/pesticide resistance). 3) Disruptive selection: favors both extremes and forms two distinct peaks / bimodal distribution.",
            analogy = "A sealed jar containing 600 red and 400 blue marbles. If you draw pairs randomly with replacement forever without adding or discarding marbles, the proportions of red and blue will never change.",
            examples = listOf(
                "Calculating carrier frequency of cystic fibrosis or sickle-cell: if recessive homozygote frequency q^2 = 0.04, then q = 0.2, p = 0.8, and carriers 2pq = 2(0.8)(0.2) = 0.32 (32%).",
                "Founder effect in isolated island populations where rare alleles become predominant."
            ),
            keyPoints = listOf(
                "p = frequency of dominant allele A; q = frequency of recessive allele a; p + q = 1.",
                "p^2 = homozygous dominant (AA); 2pq = heterozygous carriers (Aa); q^2 = homozygous recessive (aa).",
                "Genetic drift operates strictly in small populations due to chance sampling errors.",
                "Stabilizing selection reduces phenotypic variance; Disruptive selection splits population into two morphs."
            ),
            commonMistakes = listOf(
                "Confusing allele frequency (p, q) with genotype frequency (p^2, 2pq, q^2).",
                "Assuming Hardy-Weinberg equilibrium applies to small or assortatively mating populations."
            ),
            misconceptions = listOf(
                "Misconception: Dominant alleles automatically increase in frequency over time. Reality: In equilibrium, allele frequencies remain constant regardless of dominance.",
                "Misconception: Evolution is occurring if p + q = 1. Reality: p + q always equals 1; evolution occurs when p and q change from one generation to the next."
            ),
            visualSpec = """{"title":"Hardy-Weinberg Mathematical Model & Selection Curves","type":"selection_curves","formula":"p^2 (AA) + 2pq (Aa) + q^2 (aa) = 1","selection_types":[{"name":"Stabilizing","effect":"Peak higher and narrower (favors mean)"},{"name":"Directional","effect":"Peak shifts in one direction (favors one extreme)"},{"name":"Disruptive","effect":"Two peaks form (favors both extremes, disfavors mean)"}]}""",
            sourceNotes = "NCERT Class XII Chapter 7 Section 7.6 & 7.7: Hardy-Weinberg Principle and Mechanism of Evolution.",
            sourceTier = 1,
            status = "published"
        ),

        // 13. Human Evolution Stages
        ConceptContentEntity(
            id = "cc_human_evolution_stages",
            conceptId = "c_human_evolution_stages",
            version = 1,
            explanationSimple = "Human ancestors evolved in Africa over 15 million years: from ape-like Dryopithecus to tool-making Homo habilis (650-800cc), upright meat-eating Homo erectus (900cc), cave-dwelling Neanderthal (1400cc), to modern Homo sapiens.",
            explanationStandard = "Chronological human evolutionary timeline: 1) Dryopithecus (15 mya, ape-like, hairy, walked on all fours) & Ramapithecus (15 mya, more man-like). 2) Australopithecus (3-4 mya, lived in East African grasslands, walked upright/bipedal, ate fruits, brain ~400-500cc; 'Lucy'). 3) Homo habilis (2 mya, first human-like hominid, 'handy man', tool maker, brain 650-800 cc, did NOT eat meat). 4) Homo erectus (1.5 mya, fossils in Java 1891, brain 900 cc, upright posture, ate meat). 5) Homo neanderthalensis (100,000 - 40,000 years ago, brain 1400 cc, used hides, buried their dead). 6) Homo sapiens (arose in Africa during ice age 75,000 - 10,000 years ago; cave art 18,000 years ago in Bhimbetka, agriculture ~10,000 years ago).",
            explanationAdvanced = "Major anatomical transformations during hominization: expansion of cranial capacity from ~400cc to ~1400cc (encephalization quotient), acquisition of obligate bipedalism, development of lumbar vertebral curve, reduction of supraorbital brow ridges and jaw prognathism, emergence of chin, and precision grip of opposable thumb.",
            analogy = "A multi-stage technological upgrade of a mobile device: starting from a bulky basic communicator with low RAM (Australopithecus 400cc) up to an ultra-fast high-memory supercomputer (Homo sapiens 1400cc).",
            examples = listOf(
                "Homo habilis: tool maker, 650-800cc cranial capacity, non-meat eater.",
                "Java Man (Homo erectus): 900cc cranial capacity, controlled use of fire, meat eater.",
                "Bhimbetka rock shelters in Madhya Pradesh with prehistoric Homo sapiens cave paintings."
            ),
            keyPoints = listOf(
                "Cranial capacities (NEET Must Know): Homo habilis (650-800 cc), Homo erectus (900 cc), Neanderthal man (1400 cc), Modern human (1350-1400 cc).",
                "First hominid tool maker: Homo habilis.",
                "First to bury dead with rituals: Neanderthal man.",
                "Homo erectus was the first confirmed meat eater."
            ),
            commonMistakes = listOf(
                "Assigning 900cc cranial capacity to Homo habilis instead of Homo erectus.",
                "Assuming Neanderthal is direct ancestor of Homo sapiens (they were distinct coexisting hominid branches)."
            ),
            misconceptions = listOf(
                "Misconception: Humans evolved directly from chimpanzees. Reality: Humans and chimpanzees shared a common ancestral hominoid ancestor ~6-7 million years ago.",
                "Misconception: Homo habilis ate meat. Reality: NCERT explicitly states Homo habilis probably did not eat meat."
            ),
            visualSpec = """{"title":"Chronological Hominid Evolution & Cranial Capacity Scale","type":"evolutionary_timeline","hominids":[{"name":"Dryopithecus / Ramapithecus","era":"15 mya","brain":"Ape-like","traits":"Hairy, arboreal/quadrupedal"},{"name":"Australopithecus","era":"3-4 mya","brain":"450 cc","traits":"Bipedal walking, fruit eater"},{"name":"Homo habilis","era":"2 mya","brain":"650-800 cc","traits":"First tool maker, vegetarian"},{"name":"Homo erectus (Java)","era":"1.5 mya","brain":"900 cc","traits":"Meat eater, upright posture"},{"name":"Neanderthal","era":"100k-40k ya","brain":"1400 cc","traits":"Buried dead, cave dwellers"},{"name":"Homo sapiens","era":"75k-10k ya","brain":"1350-1400 cc","traits":"Cave art (18k ya), Agriculture (10k ya)"}]}""",
            sourceNotes = "NCERT Class XII Chapter 7 Section 7.9: Origin and Evolution of Man.",
            sourceTier = 1,
            status = "published"
        ),

        // 14. Plant Growth Regulators (PGRs)
        ConceptContentEntity(
            id = "cc_plant_growth_regulators",
            conceptId = "c_plant_growth_regulators",
            version = 1,
            explanationSimple = "Plant hormones (PGRs) direct plant life: Auxin drives stem tip growth and root formation; Gibberellin increases stem length and fruit size; Cytokinin divides cells and delays aging; Ethylene ripens fruit; ABA pauses growth during drought.",
            explanationStandard = "Plant Growth Regulators are divided into Growth Promoters (Auxins, Gibberellins, Cytokinins) and Growth Inhibitors (Abscisic Acid, Ethylene). 1) Auxins (IAA, IBA natural; NAA, 2,4-D synthetic): promote apical dominance, cell elongation, root initiation in stem cuttings, parthenocarpy in tomatoes, and 2,4-D acts as selective weedicide for broad-leaved dicots. 2) Gibberellins (GA3): cause stem/internode elongation, bolting in rosette plants (cabbage, beet), and delay senescence. 3) Cytokinins (Zeatin, Kinetin): promote cytokinesis, overcome apical dominance, promote lateral shoot growth, and delay leaf senescence (Richmond-Lang effect). 4) Ethylene (gas, Ethephon): accelerates fruit ripening, promotes female flowers in cucumbers, induces root hair formation, and causes respiratory climacteric. 5) Abscisic Acid (ABA): 'stress hormone', stimulates stomatal closure during water deficit, induces seed dormancy, and acts antagonistically to GA.",
            explanationAdvanced = "Auxin action depends on polar auxin transport (PAT) mediated by PIN efflux carrier proteins. ABA-induced stomatal closure triggers rapid efflux of potassium (K+) and chloride (Cl-) ions from guard cells, collapsing turgor pressure. Gibberellins mobilize aleurone layer alpha-amylase in germinating cereal seeds to hydrolyze endosperm starch into maltose.",
            analogy = "Auxin and Gibberellin are the gas pedals accelerating growth; Abscisic Acid is the emergency brake halting development when danger (drought) appears.",
            examples = listOf(
                "2,4-D used by farmers as selective weedicide to clear dicot weeds in cereal monocot fields.",
                "Ethephon spray in orchards to synchronize fruit ripening in apples and tomatoes.",
                "Spraying sugarcane with gibberellins increasing stem yield by 20 tonnes per acre."
            ),
            keyPoints = listOf(
                "Auxin discovery: Charles & Francis Darwin (canary grass coleoptile phototropism); isolated by F.W. Went from oat coleoptile tips.",
                "Gibberellin discovery: E. Kurosawa from 'bakanae' (foolish seedling) disease of rice caused by Gibberella fujikuroi.",
                "Cytokinin discovery: Skoog and Miller discovered Kinetin from autoclaved herring sperm DNA.",
                "Ethylene: only gaseous plant growth regulator; ABA is the primary stress hormone."
            ),
            commonMistakes = listOf(
                "Assuming 2,4-D kills grass monocots (it selectively kills broad-leaved dicot weeds, sparing monocots).",
                "Confusing apical dominance promoter (Auxin) with apical dominance overcomer (Cytokinin)."
            ),
            misconceptions = listOf(
                "Misconception: Ethylene is a liquid hormone. Reality: Ethylene is a hydrocarbon gas (C2H4); Ethephon is an aqueous formulation releasing ethylene gas.",
                "Misconception: ABA and GA work together. Reality: ABA and GA are classic physiological antagonists."
            ),
            visualSpec = """{"title":"Plant Growth Regulator Hormonal Axis & Physiological Functions","type":"hormone_grid","promoters":[{"hormone":"Auxin (IAA, 2,4-D)","key_action":"Apical dominance, rooting, 2,4-D weedicide"},{"hormone":"Gibberellin (GA3)","key_action":"Internode elongation, bolting, alpha-amylase"},{"hormone":"Cytokinin (Zeatin)","key_action":"Cell division, overcomes apical dominance, delays senescence"}],"inhibitors":[{"hormone":"Ethylene (Gas)","key_action":"Fruit ripening, respiratory climacteric, root hair promotion"},{"hormone":"Abscisic Acid (ABA)","key_action":"Stomatal closure (stress), seed dormancy, GA antagonist"}]}""",
            sourceNotes = "NCERT Class XI Chapter 15 Section 15.4: Plant Growth Regulators.",
            sourceTier = 1,
            status = "published"
        ),

        // 15. Photoperiodism & Critical Day Length
        ConceptContentEntity(
            id = "cc_photoperiodism_critical_day_length",
            conceptId = "c_photoperiodism_critical_day_length",
            version = 1,
            explanationSimple = "Photoperiodism is how plants use day length (light duration) to decide when to flower. Leaves perceive the light signals and send a flowering signal (florigen) to the shoot tips.",
            explanationStandard = "Photoperiodism is the physiological response of plants to the relative lengths of light and dark periods. Plants are categorized into: 1) Short-Day Plants (SDP / Long-Night Plants, e.g. Tobacco, Chrysanthemum): flower only when exposed to light periods shorter than a critical duration and require an uninterrupted long dark period. 2) Long-Day Plants (LDP / Short-Night Plants, e.g. Wheat, Radish, Spinach): flower when photoperiod exceeds critical day length. 3) Day-Neutral Plants (DNP, e.g. Tomato, Cucumber, Cotton): flowering is independent of day length. The site of light perception is the leaves (via phytochrome photoreceptors), which synthesize a hypothetical mobile hormone (florigen) that migrates through phloem to the shoot apex to trigger floral transition.",
            explanationAdvanced = "Phytochrome pigment exists in two interconvertible conformational forms: Pr (absorbs red light at 660 nm, converting to Pfr) and Pfr (absorbs far-red light at 730 nm, converting to Pr). Pfr is the physiologically active form. A brief flash of red light during the critical dark period inhibits flowering in SDP but promotes flowering in LDP.",
            analogy = "An astronomical alarm clock: the leaves read the solar clock daily; once the correct season arrives, they send a chemical text message (florigen) to the buds commanding them to blossom.",
            examples = listOf(
                "Maryland Mammoth tobacco behaving as an obligate short-day plant.",
                "Winter wheat varieties requiring long spring days following winter cold."
            ),
            keyPoints = listOf(
                "Leaves (not shoot apices) are the primary organs that perceive photoperiodic stimuli.",
                "Uninterrupted continuous darkness is critical for Short-Day Plants (a light flash in the night prevents flowering in SDP).",
                "Florigen is synthesized in leaves and translocated to the shoot apex.",
                "Phytochrome red (Pr) and far-red (Pfr) reversible photoreversible system mediates photoperiodism."
            ),
            commonMistakes = listOf(
                "Thinking shoot apex perceives photoperiodic light (leaves perceive the light; shoot apex receives florigen).",
                "Believing long-day plants require continuous darkness."
            ),
            misconceptions = listOf(
                "Misconception: Day length alone controls flowering. Reality: For short-day plants, the length of uninterrupted darkness (night) is the decisive factor.",
                "Misconception: Day-neutral plants never flower. Reality: Day-neutral plants flower readily upon reaching vegetative maturity."
            ),
            visualSpec = """{"title":"Photoperiodism & Critical Day Length Regimes","type":"photoperiod_chart","regimes":[{"plant_type":"Short-Day Plant (SDP)","day_above_critical":"No Flowers","day_below_critical":"Flowering Occurs","night_interrupted":"Flowering Blocked"},{"plant_type":"Long-Day Plant (LDP)","day_above_critical":"Flowering Occurs","day_below_critical":"No Flowers","night_interrupted":"Flowering Induced"},{"plant_type":"Day-Neutral Plant (DNP)","day_above_critical":"Flowering Occurs","day_below_critical":"Flowering Occurs","night_interrupted":"Flowering Occurs"}]}""",
            sourceNotes = "NCERT Class XI Chapter 15 Section 15.5: Photoperiodism.",
            sourceTier = 1,
            status = "published"
        ),

        // 16. Vernalization & Seed Dormancy
        ConceptContentEntity(
            id = "cc_vernalization_seed_dormancy",
            conceptId = "c_vernalization_seed_dormancy",
            version = 1,
            explanationSimple = "Vernalization is cold treatment (chilling) required by certain plants before they can flower. Seed dormancy is a resting stage caused by hard seed coats or inhibitors like ABA that prevents premature germination.",
            explanationStandard = "Vernalization is the qualitative or quantitative dependence of flowering on low-temperature (chilling 0-5°C) exposure. It prevents precocious reproductive development late in the growing season, giving the plant adequate time to reach vegetative maturity. Examples: Winter varieties of wheat, barley, and rye planted in autumn germinate, overwinter as seedlings, resume spring growth, and are harvested in summer (spring varieties planted in spring harvest before season end). Biennial plants (cabbage, sugarbeet, carrot) grow vegetatively in year 1, undergo winter chilling, and flower/die in year 2. Seed dormancy is a state where viable seeds fail to germinate even under favorable conditions due to impermeable seed coats, immature embryos, or chemical inhibitors like ABA, phenolic acids, and coumarins. Dormancy is broken naturally by microbial action, digestive enzymes of animals, or artificial chilling (stratification) and gibberellin application.",
            explanationAdvanced = "The site of vernalization perception is the dividing cells of the shoot apical meristem or embryo. Cold exposure stimulates synthesis of a hypothetical mobile substance, 'vernalin', which can be transmitted across graft junctions. Vernalization epigenetically silences floral repressor genes (e.g. FLC in Arabidopsis) via histone methylation.",
            analogy = "A safety lock on a fire sprinkler: the seed will not sprout in warm autumn because it requires a cold winter countdown first, preventing the baby plant from being killed by sub-zero frost.",
            examples = listOf(
                "Winter wheat failing to flower if sown in spring because it missed winter cold chilling.",
                "Biennial carrots bolting and flowering only after experiencing winter temperatures.",
                "Using GA3 or cold stratification to break seed dormancy in peach and apple seeds."
            ),
            keyPoints = listOf(
                "Vernalization site of perception: shoot apical meristem / actively dividing embryonic cells.",
                "Winter cereal varieties: planted in autumn, harvested in summer.",
                "Biennials are monocarpic plants that flower and die in their second season following cold chilling.",
                "Gibberellins can substitute for cold requirement in both vernalization and breaking seed dormancy."
            ),
            commonMistakes = listOf(
                "Thinking vernalization perception occurs in mature leaves (leaves perceive photoperiod; shoot meristems perceive vernalization).",
                "Confusing spring and winter varieties of wheat."
            ),
            misconceptions = listOf(
                "Misconception: Vernalization speeds up seed germination directly. Reality: Vernalization specifically induces floral competence.",
                "Misconception: Dormant seeds are dead. Reality: Dormant seeds are fully viable with low basal metabolic rates."
            ),
            visualSpec = """{"title":"Vernalization & Biennial Flowering Cycle","type":"life_cycle_chart","wheat_varieties":{"spring_variety":"Sown Spring -> Harvested Autumn (No cold needed)","winter_variety":"Sown Autumn -> Overwinter Seedling -> Flowers Spring -> Harvested Mid-Summer"},"biennial_cycle":["Year 1: Vegetative Rosette Growth","Winter: Chilling Exposure (0-5°C Vernalization Perception at Shoot Apex)","Year 2: Stem Elongation (Bolting), Flowering & Seed Production"]}""",
            sourceNotes = "NCERT Class XI Chapter 15 Section 15.6 & 15.7: Vernalization and Seed Dormancy.",
            sourceTier = 1,
            status = "published"
        ),

        // 17. Abiotic Factors & Adaptations
        ConceptContentEntity(
            id = "cc_abiotic_factors_adaptations",
            conceptId = "c_abiotic_factors_adaptations",
            version = 1,
            explanationSimple = "Living organisms cope with extreme temperature, water, light, and soil through adaptations: Regulators maintain constant internal body conditions (warm-blooded mammals), while Conformers fluctuate with the external environment.",
            explanationStandard = "Key abiotic environmental factors are Temperature, Water, Light, and Soil. Temperature governs enzyme kinetics; organisms are Eurythermal (wide temperature tolerance) or Stenothermal (narrow tolerance). Salinity tolerance categorizes organisms into Euryhaline or Stenohaline. Organismic responses include: 1) Regulate (homeostasis via physiological thermoregulation/osmoregulation, e.g. mammals, birds). 2) Conform (internal environment changes with ambient conditions; 99% animals and nearly all plants). 3) Migrate (temporary relocation to hospitable areas, e.g. Keoladeo National Park Bharatpur hosting Siberian cranes). 4) Suspend (hibernation in bears, aestivation in snails/fish, diapause in zooplankton, spores in bacteria/fungi). Morphological adaptations include Allen's Rule (colder climate mammals have shorter ears and limbs to minimize heat loss) and Blubber in seals.",
            explanationAdvanced = "Small animals (shrews, hummingbirds) have a large surface-area-to-volume ratio, causing rapid body heat loss in cold environments; generating heat metabolically is energetically expensive, explaining why very small animals are rarely found in polar regions. Xerophytic adaptations include sunken stomata, thick cuticle, CAM photosynthetic pathway, and leaves modified into spines (Opuntia).",
            analogy = "Regulators are like houses with active central air conditioning running constantly at high electrical cost. Conformers are like open-air tents that stay the same temperature as the outside weather.",
            examples = listOf(
                "Kangaroo rat in North American deserts meeting 90% water needs via internal fat oxidation and excreting highly concentrated urine.",
                "Allen's Rule: Polar foxes with short ears vs Desert fennec foxes with massive ears.",
                "Altitude sickness acclimatization: body increases RBC production, decreases hemoglobin binding affinity, and increases breathing rate."
            ),
            keyPoints = listOf(
                "Thermoregulation is energetically expensive, especially for small animals with high surface area to volume ratios.",
                "Allen's Rule: Shorter ears and limbs in cold-climate mammals.",
                "Diapause: a stage of suspended development in zooplankton in lakes/ponds.",
                "Keoladeo National Park (Bharatpur, Rajasthan) hosts thousands of migratory Siberian cranes."
            ),
            commonMistakes = listOf(
                "Classifying plants as regulators (all plants are conformers).",
                "Confusing Aestivation (summer sleep to avoid heat/desiccation) with Hibernation (winter sleep to avoid cold)."
            ),
            misconceptions = listOf(
                "Misconception: Conformers are evolutionary failures. Reality: Conformation saves immense metabolic energy when fluctuating ranges are tolerable.",
                "Misconception: Kangaroo rats drink sea water. Reality: Kangaroo rats drink no water, synthesizing metabolic water internally."
            ),
            visualSpec = """{"title":"Organismal Homeostatic Responses to Abiotic Gradients","type":"homeostasis_chart","strategies":[{"name":"Regulators","internal_state":"Constant","energy_cost":"High (Mammals/Birds)"},{"name":"Conformers","internal_state":"Matches Ambient","energy_cost":"Low (99% Invertebrates/Fish/Plants)"},{"name":"Partial Regulators","internal_state":"Regulates up to limit, then conforms"}],"adaptations":{"desert":"Kangaroo rat (fat oxidation, concentrated urine), Opuntia CAM","polar":"Allen's rule, Seal blubber (insulation)","altitude":"High RBCs, increased breathing, lower Hb affinity"}}""",
            sourceNotes = "NCERT Class XII Chapter 13 Section 13.1: Organism and Its Environment, Responses to Abiotic Factors.",
            sourceTier = 1,
            status = "published"
        ),

        // 18. Population Growth Models
        ConceptContentEntity(
            id = "cc_population_growth_models",
            conceptId = "c_population_growth_models",
            version = 1,
            explanationSimple = "Populations grow exponentially (J-curve) when resources are infinite. In the real world where food and space are limited, population growth slows down and levels off at the environment's Carrying Capacity K (S-shaped logistic curve).",
            explanationStandard = "Population density (N) changes over time based on Natality (B), Mortality (D), Immigration (I), and Emigration (E): N(t+1) = Nt + [(B + I) - (D + E)]. 1) Exponential Growth Model: Occurs when resources (food/space) are unlimited. Differential equation: dN/dt = rN (or integral form Nt = N0 * e^(rt)), yielding a J-shaped curve, where r is the intrinsic rate of natural increase (r for Norway rat = 0.015, flour beetle = 0.12, human population in India 1981 = 0.0205). 2) Logistic Growth Model (Verhulst-Pearl Logistic Growth): Resources are finite and limiting. Growth reaches Carrying Capacity (K), the maximum population size an environment can sustain. Equation: dN/dt = rN * ((K - N) / K), generating a Sigmoid (S-shaped) curve with Lag phase, Acceleration phase, Deceleration phase, and Asymptote.",
            explanationAdvanced = "When N << K, (K-N)/K approaches 1.0 (near-exponential rate). As N approaches K, (K-N)/K approaches 0, reducing population growth rate to zero. Because resources in nature are always finite, logistic growth is biologically more realistic than exponential growth. Life history traits are categorized into r-selected species (small, produce many offspring, semelparous, e.g. Pacific salmon, oysters) and K-selected species (large, produce few offspring, iteroparous, e.g. mammals, birds).",
            analogy = "An empty parking garage with 100 spots (K=100). Cars park freely with no delay at first (exponential phase), but as 95 spots fill up, drivers circle slowly searching for spots until growth stops completely (asymptote).",
            examples = listOf(
                "Reindeer introduced onto an island with unlimited lichen crashing after surpassing carrying capacity.",
                "Bacterial culture in a closed chemostat exhibiting classic S-shaped logistic sigmoid curve."
            ),
            keyPoints = listOf(
                "Vital equation: N(t+1) = Nt + [(B + I) - (D + E)]. B and I increase density; D and E decrease it.",
                "Exponential growth formula: dN/dt = rN (J-shaped curve).",
                "Verhulst-Pearl Logistic growth formula: dN/dt = rN((K - N)/K) (S-shaped sigmoid curve).",
                "Carrying capacity (K) is the ceiling beyond which no further population growth is possible."
            ),
            commonMistakes = listOf(
                "Writing the logistic term as (K/N) instead of ((K - N)/K).",
                "Assuming 'r' is constant across all species (r values vary dramatically between beetles and humans)."
            ),
            misconceptions = listOf(
                "Misconception: Exponential growth continues indefinitely in nature. Reality: Resource depletion or disease invariably triggers population crash.",
                "Misconception: Carrying capacity K is fixed forever. Reality: Environmental changes (drought, new food sources) can alter K."
            ),
            visualSpec = """{"title":"Population Growth Dynamics: Exponential vs Logistic Curves","type":"growth_curves","exponential":{"equation":"dN/dt = rN","shape":"J-Shaped","condition":"Unlimited Resources"},"logistic":{"equation":"dN/dt = rN((K - N)/K)","shape":"S-Shaped Sigmoid","phases":["Lag Phase","Log/Acceleration Phase","Deceleration Phase","Asymptote (N = K)"]}}""",
            sourceNotes = "NCERT Class XII Chapter 13 Section 13.2: Populations, Population Growth Models.",
            sourceTier = 1,
            status = "published"
        ),

        // 19. Population Interactions
        ConceptContentEntity(
            id = "cc_population_interactions",
            conceptId = "c_population_interactions",
            version = 1,
            explanationSimple = "Species interact in biological communities: Mutualism (+/+, both benefit like bees and flowers), Competition (-/-, both harmed), Predation (+/-, predator eats prey), Parasitism (+/-, parasite harms host), Commensalism (+/0), and Amensalism (-/0).",
            explanationStandard = "Interspecific interactions arise from the interaction of populations of two different species: 1) Mutualism (+/+): Lichens (fungus + alga/cyanobacteria), Mycorrhizae (fungus + higher plant roots), Fig tree and Fig wasp (obligate pollination and oviposition with pseudocopulation in Ophrys orchid mimicking female bee Colpa). 2) Competition (-/-): Interference competition (Abingdon tortoise on Galapagos became extinct within a decade after goats were introduced due to greater browsing efficiency). Gause's Competitive Exclusion Principle: two closely related species competing for identical limiting resources cannot coexist indefinitely. MacArthur showed 5 species of warblers coexisting on the same tree via Resource Partitioning. 3) Predation (+/-): Prickly pear cactus in Australia controlled by introducing cactoblastis moth; Pisaster starfish removal in rocky intertidal communities caused extinction of >10 invertebrate species. 4) Parasitism (+/-): Brood parasitism in cuckoo (koel) laying eggs in crow's nest. 5) Commensalism (+/0): Orchid growing as epiphyte on mango branch, Barnacles on whale back, Sea anemone and Clownfish. 6) Amensalism (-/0): Penicillium mould secreting penicillin antibiotic inhibiting bacterial growth.",
            explanationAdvanced = "Sexual deception in Mediterranean orchid Ophrys: one petal resembles female Colpa bee in shape, color, and scent; male bee pseudocopulates, picking up pollinia and depositing them on another flower. If female bee morphology changes slightly during evolution, orchid must co-evolve to maintain pollination.",
            analogy = "A community roommate situation: Mutualism is splitting chores evenly; Competition is fighting over the last slice of pizza; Parasitism is a freeloader stealing food; Commensalism is studying next to someone who doesn't notice you.",
            examples = listOf(
                "Ophrys orchid using sexual deceit (pseudocopulation) to achieve pollination by male Colpa bees.",
                "Gause's competitive exclusion: Paramecium aurelia outcompeting Paramecium caudatum.",
                "Brood parasitism: Asian Koel laying eggs in Crow's nest."
            ),
            keyPoints = listOf(
                "Interaction Signs: Mutualism (+/+), Competition (-/-), Predation (+/-), Parasitism (+/-), Commensalism (+/0), Amensalism (-/0).",
                "Pisaster predator keystone role: removal caused 10+ invertebrate extinctions.",
                "MacArthur's Warblers: avoided competition through behavioral resource partitioning.",
                "Cuckoo & Crow: classic example of Brood Parasitism."
            ),
            commonMistakes = listOf(
                "Classifying Penicillium-bacteria interaction as parasitism (it is Amensalism: -/0).",
                "Assuming competition only occurs between closely related species (Flamingoes and resident fishes compete for zooplankton in South American lakes)."
            ),
            misconceptions = listOf(
                "Misconception: Predators always wipe out all their prey. Reality: Efficient predators prudently maintain prey population stability.",
                "Misconception: Gause's exclusion is absolute in all ecosystems. Reality: Resource partitioning frequently permits stable coexistence."
            ),
            visualSpec = """{"title":"Matrix of Interspecific Population Interactions","type":"interaction_matrix","interactions":[{"species_a":"+","species_b":"+","name":"Mutualism","example":"Lichen, Mycorrhiza, Fig & Wasp, Ophrys & Bee"},{"species_a":"-","species_b":"-","name":"Competition","example":"Abingdon Tortoise & Goats, Flamingo & Fish"},{"species_a":"+","species_b":"-","name":"Predation","example":"Tiger & Deer, Prickly Pear & Moth, Pisaster"},{"species_a":"+","species_b":"-","name":"Parasitism","example":"Cuscuta, Liver fluke, Brood parasitism (Koel/Crow)"},{"species_a":"+","species_b":"0","name":"Commensalism","example":"Epiphytic Orchid on Mango, Barnacles on Whale"},{"species_a":"-","species_b":"0","name":"Amensalism","example":"Penicillium inhibiting bacteria, Black walnut juglone"}]}""",
            sourceNotes = "NCERT Class XII Chapter 13 Section 13.3: Population Interactions.",
            sourceTier = 1,
            status = "published"
        ),

        // 20. Bt Crops & Cry Proteins
        ConceptContentEntity(
            id = "cc_bt_crops_cry_proteins",
            conceptId = "c_bt_crops_cry_proteins",
            version = 1,
            explanationSimple = "Bt cotton produces a natural bacterial protein (Cry toxin) from Bacillus thuringiensis. In the pest's alkaline gut, the harmless protein dissolves and turns into a lethal pore-forming toxin that kills bollworms without harming humans.",
            explanationStandard = "Bacillus thuringiensis is a soil bacterium that produces crystalline insecticidal proteins (Cry proteins / endotoxins) during sporulation. The crystal protein exists as an inactive protoxin and does not harm the bacterium. When ingested by targeted insect pests (Lepidopterans like cotton bollworm, Coleopterans like beetles, Dipterans like flies/mosquitoes), the protoxin is solubilized by the alkaline pH of the insect midgut. Midgut proteases cleave the protoxin into active toxin. The activated toxin binds to receptors on midgut epithelial cells, creating pores that cause cell swelling, lysis, and insect death. Specific genes: cryIAc and cryIIAb control cotton bollworms; cryIAb controls corn borer.",
            explanationAdvanced = "Transgenic Bt cotton was created by cloning cry genes under the control of plant promoters (e.g. CaMV 35S) and transforming cotton cells via Agrobacterium tumefaciens Ti-plasmid vectors. Because mammalian stomach pH is highly acidic (pH 1.5-2.0) and human gut cells lack specific Cry toxin surface receptors, Bt proteins are rapidly digested and completely non-toxic to humans and non-target wildlife.",
            analogy = "A biological landmine that stays inert in neutral storage, but arms and explodes specifically when placed in an alkaline tank.",
            examples = listOf(
                "Bt cotton expressing cryIAc and cryIIAb resisting cotton bollworm infestation.",
                "Bt corn expressing cryIAb conferring resistance against European corn borer."
            ),
            keyPoints = listOf(
                "Protoxin activation requires the alkaline pH of insect midgut.",
                "Mechanism of death: pore formation in midgut epithelial cells causing osmotic lysis.",
                "cryIAc and cryIIAb control cotton bollworms.",
                "cryIAb controls corn borer."
            ),
            commonMistakes = listOf(
                "Swapping cryIAb (corn borer) with cryIAc/cryIIAb (cotton bollworm).",
                "Stating Bt toxin kills bacteria (it exists as inactive crystals in bacteria; only activated in insect gut)."
            ),
            misconceptions = listOf(
                "Misconception: Bt toxin is toxic to humans. Reality: Alkaline pH and specific insect receptors are absent in humans, rendering Cry proteins harmless.",
                "Misconception: Bt cotton is resistant to all insects. Reality: Bt toxins are highly target-specific."
            ),
            visualSpec = """{"title":"Bt Endotoxin Activation & Midgut Lysis Pathway","type":"toxicology_pathway","steps":[{"stage":"1. Ingestion","desc":"Insect larva feeds on Bt cotton tissue containing crystalline protoxin"},{"stage":"2. Solubilization","desc":"Alkaline pH (>9.0) in insect midgut dissolves crystal protoxin"},{"stage":"3. Cleavage","desc":"Midgut proteases cleave protoxin into active 60 kDa endotoxin"},{"stage":"4. Binding","desc":"Activated toxin binds specific cadherin receptors on midgut epithelial brush border"},{"stage":"5. Lysis & Death","desc":"Oligomer pore formation causes ion leakage, swelling, lysis, and larval death"}]}""",
            sourceNotes = "NCERT Class XII Chapter 12 Section 12.2.1: Biotechnological Applications in Agriculture - Bt Cotton.",
            sourceTier = 1,
            status = "published"
        ),

        // 21. RNA Interference (RNAi)
        ConceptContentEntity(
            id = "cc_rna_interference_rnai",
            conceptId = "c_rna_interference_rnai",
            version = 1,
            explanationSimple = "RNA interference (RNAi) is a cellular defense mechanism where double-stranded RNA (dsRNA) chops up and silences a matching viral or parasite mRNA, preventing harmful parasite proteins from ever being produced.",
            explanationStandard = "RNA interference (RNAi) is a natural eukaryotic gene-silencing mechanism for cellular defense against viruses and mobile genetic elements (transposons). It involves sequence-specific post-transcriptional silencing of target mRNA initiated by double-stranded RNA (dsRNA). In agricultural biotechnology, RNAi was used to protect tobacco plant roots from the nematode parasite Meloidogyne incognita (which causes severe root knots and yield loss). Using Agrobacterium vectors, nematode-specific genes were introduced into the host tobacco plant such that they produced both sense and antisense RNA. These two complementary RNAs hybridized to form double-stranded RNA (dsRNA). In the host and ingested nematode, Dicer endonuclease cleaves dsRNA into small interfering RNAs (siRNAs). siRNAs incorporate into RNA-Induced Silencing Complex (RISC), which guides sequence-specific degradation of the nematode's vital mRNA, preventing parasite survival in transgenic host.",
            explanationAdvanced = "MicroRNAs (miRNAs) and short interfering RNAs (siRNAs) are ~21-25 nucleotides long. RISC contains Argonaute (Ago) family endonuclease protein that cleaves the phosphodiester backbone of the target mRNA precisely opposite the guide strand, achieving complete translational knockdown.",
            analogy = "Intercepting an enemy military order paper (mRNA) and feeding it through a shredder (RISC complex) before the field army (ribosomes) can read it and execute the attack.",
            examples = listOf(
                "Transgenic tobacco roots resistant to Meloidogyne incognita nematode infection.",
                "Flavr Savr tomato where antisense RNA silences polygalacturonase enzyme gene to delay fruit softening."
            ),
            keyPoints = listOf(
                "Nematode parasite: Meloidogyne incognita infecting roots of tobacco plants.",
                "Vector used: Agrobacterium tumefaciens.",
                "Source of dsRNA: Transgenic DNA expressing both sense and antisense RNA simultaneously.",
                "Result: Nematode cannot survive in transgenic host because its essential mRNA is silenced."
            ),
            commonMistakes = listOf(
                "Believing RNAi destroys the host's own DNA (RNAi specifically degrades target parasite mRNA in cytoplasm).",
                "Confusing sense/antisense RNA mechanism with restriction enzyme DNA cleavage."
            ),
            misconceptions = listOf(
                "Misconception: RNAi alters the parasite genome sequence. Reality: RNAi silences gene expression post-transcriptionally without mutating DNA.",
                "Misconception: dsRNA directly kills the worm. Reality: dsRNA triggers mRNA cleavage, preventing essential protein synthesis."
            ),
            visualSpec = """{"title":"RNA Interference (RNAi) Gene Silencing Cascade","type":"rnai_pathway","stages":[{"step":"1. Vector Delivery","desc":"Agrobacterium delivers nematode cDNA under bidirectional promoter"},{"step":"2. dsRNA Formation","desc":"Transcription produces sense + antisense strands that hybridize into dsRNA"},{"step":"3. Dicer Processing","desc":"Host Dicer enzyme cleaves dsRNA into 21-23 nt siRNA duplexes"},{"step":"4. RISC Assembly","desc":"siRNA unwinds and binds Argonaute protein to form active RISC"},{"step":"5. Target Cleavage","desc":"RISC pairs with nematode target mRNA and cleaves it, blocking translation"}]}""",
            sourceNotes = "NCERT Class XII Chapter 12 Section 12.2.1: RNA Interference (RNAi) in Tobacco Plants.",
            sourceTier = 1,
            status = "published"
        ),

        // 22. Recombinant Insulin (Humulin) & ADA Gene Therapy
        ConceptContentEntity(
            id = "cc_genetically_engineered_insulin_ada",
            conceptId = "c_genetically_engineered_insulin_ada",
            version = 1,
            explanationSimple = "In 1983, Eli Lilly created pure human insulin (Humulin) by growing separate A and B protein chains in E. coli bacteria and linking them with disulfide bridges. In 1990, the first human gene therapy cured a girl of ADA immune deficiency using retroviruses to insert healthy genes into her white blood cells.",
            explanationStandard = "1) Genetically Engineered Insulin: Human proinsulin contains an A chain (21 amino acids), a B chain (30 amino acids), and an extra connecting C-peptide (33 amino acids) which is cleaved during maturation. In 1983, American company Eli Lilly prepared two synthetic DNA sequences corresponding to A and B chains of human insulin, inserted them into plasmids of E. coli, and produced chains A and B separately. The extracted chains were combined by creating disulfide bonds to form mature human insulin (Humulin), eliminating allergic reactions caused by slaughterhouse bovine/porcine insulin. 2) Gene Therapy for ADA Deficiency: Adenosine Deaminase (ADA) deficiency causes severe combined immunodeficiency (SCID) due to accumulation of toxic deoxyadenosine metabolites killing T-lymphocytes. In 1990, a 4-year-old girl received the first clinical gene therapy: lymphocytes from the patient's blood were grown in culture, a functional ADA cDNA was introduced using a disarmed retroviral vector, and returned to patient. Because lymphocytes are mortal, periodic infusions are required; permanent cure is possible only if functional ADA gene is introduced into bone marrow stem cells at early embryonic stages.",
            explanationAdvanced = "Mature insulin has a molecular weight of 5.8 kDa with 51 amino acids joined by two interchain disulfide bonds (A7-B7, A20-B19) and one intrachain disulfide bond (A6-A11). Enzyme Replacement Therapy (ERT) with PEG-ADA and Bone Marrow Transplantation (BMT) are alternative non-curative/curative treatments.",
            analogy = "Recombinant insulin is manufacturing key parts in two separate workshops (Chain A and Chain B) and bolting them together with steel brackets (disulfide bonds). Gene therapy is installing a permanent replacement electrical fuse in a house instead of replacing blown lightbulbs every week.",
            examples = listOf(
                "Eli Lilly producing Humulin without C-peptide in 1983.",
                "First gene therapy in 1990 for 4-year-old girl with SCID ADA deficiency."
            ),
            keyPoints = listOf(
                "Proinsulin contains C-peptide; mature functional insulin lacks C-peptide.",
                "Mature insulin: Chain A (21 AA) + Chain B (30 AA) = 51 AA total, linked by disulfide bridges.",
                "Eli Lilly (1983) synthesized A and B chains separately in E. coli.",
                "First gene therapy: 1990 for ADA deficiency using retroviral vector in lymphocytes.",
                "Permanent cure for ADA deficiency requires introducing gene into bone marrow stem cells during early embryonic development."
            ),
            commonMistakes = listOf(
                "Assuming Eli Lilly expressed proinsulin with C-peptide in bacteria (they expressed separate A and B chains to avoid requiring eukaryotic C-peptide cleavage enzymes).",
                "Claiming lymphocyte gene therapy is a one-time permanent cure in adults (lymphocytes have finite lifespans, requiring periodic infusions)."
            ),
            misconceptions = listOf(
                "Misconception: Animal insulin from cattle/pigs works identically with zero side effects. Reality: Animal insulin caused severe immune allergic responses in human patients.",
                "Misconception: Gene therapy uses live infectious viruses. Reality: Gene therapy utilizes disarmed replication-defective viral vectors."
            ),
            visualSpec = """{"title":"Humulin Production & Retroviral ADA Gene Therapy Architecture","type":"biotech_flow","insulin_production":{"chain_a":"21 Amino Acids (synthesized in E. coli)","chain_b":"30 Amino Acids (synthesized in E. coli)","assembly":"Chemical disulfide bond linkage (A7-B7, A20-B19) -> Mature Humulin (51 AA)"},"gene_therapy_steps":["1. Isolate patient lymphocytes from peripheral blood","2. Clone functional human ADA cDNA into disarmed retroviral vector","3. Transduce lymphocytes with recombinant retrovirus in vitro","4. Re-infuse genetically engineered lymphocytes into patient bloodstream","Note: Permanent cure requires embryonic bone marrow stem cell insertion"]}""",
            sourceNotes = "NCERT Class XII Chapter 12 Section 12.2.2: Transgenic Animals & Gene Therapy (Humulin & ADA).",
            sourceTier = 1,
            status = "published"
        )
    )

    fun getBatch2Questions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: ABO Blood Grouping
        QuestionEntity(
            id = "q_b2_abo_1",
            conceptId = "c_incomplete_dominance_codominance",
            difficulty = "Medium",
            prompt = "A man with blood group 'A' marries a woman with blood group 'B'. What are all the possible blood groups of their offspring if both parents are heterozygous?",
            explanation = "Heterozygous father genotype is IA i and heterozygous mother genotype is IB i. The gametic cross produces IA IB (AB), IA i (A), IB i (B), and i i (O). Thus, all four blood groups (A, B, AB, and O) are possible in equal 25% ratios.",
            status = "published"
        ) to listOf(
            QuestionOptionEntity(questionId = "q_b2_abo_1", label = "A", text = "A, B, AB, and O", isCorrect = true),
            QuestionOptionEntity(questionId = "q_b2_abo_1", label = "B", text = "Only AB and O", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_abo_1", label = "C", text = "Only A and B", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_abo_1", label = "D", text = "Only AB", isCorrect = false)
        ),

        // Q2: Dihybrid Cross
        QuestionEntity(
            id = "q_b2_dihybrid_1",
            conceptId = "c_dihybrid_independent_assortment",
            difficulty = "Hard",
            prompt = "In a dihybrid cross between RRYY (Round Yellow) and rryy (Wrinkled Green) pea plants, what proportion of the F2 generation will have recombinant phenotypes?",
            explanation = "In the F2 generation (9:3:3:1), the parental phenotypes are Round Yellow (9/16) and Wrinkled Green (1/16). The recombinant phenotypes are Round Green (3/16) and Wrinkled Yellow (3/16). Total recombinant proportion = 3/16 + 3/16 = 6/16 (37.5%).",
            status = "published"
        ) to listOf(
            QuestionOptionEntity(questionId = "q_b2_dihybrid_1", label = "A", text = "9/16 (56.25%)", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_dihybrid_1", label = "B", text = "6/16 (37.5%)", isCorrect = true),
            QuestionOptionEntity(questionId = "q_b2_dihybrid_1", label = "C", text = "10/16 (62.5%)", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_dihybrid_1", label = "D", text = "1/16 (6.25%)", isCorrect = false)
        ),

        // Q3: Morgan's Linkage
        QuestionEntity(
            id = "q_b2_link_1",
            conceptId = "c_chromosomal_theory_linkage",
            difficulty = "Medium",
            prompt = "Who among the following used the frequency of recombination between gene pairs on the same chromosome as a measure of the distance between genes and mapped their position on the chromosome?",
            explanation = "Alfred Sturtevant, a student of T.H. Morgan, utilized the frequency of recombination between gene pairs on the same chromosome to construct the first genetic linkage maps.",
            status = "published"
        ) to listOf(
            QuestionOptionEntity(questionId = "q_b2_link_1", label = "A", text = "Thomas Hunt Morgan", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_link_1", label = "B", text = "Alfred Sturtevant", isCorrect = true),
            QuestionOptionEntity(questionId = "q_b2_link_1", label = "C", text = "Sutton and Boveri", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_link_1", label = "D", text = "Gregor Johann Mendel", isCorrect = false)
        ),

        // Q4: Sickle Cell Mutation
        QuestionEntity(
            id = "q_b2_sickle_1",
            conceptId = "c_genetic_disorders_pedigree",
            difficulty = "Medium",
            prompt = "Sickle-cell anemia is caused by a point mutation leading to the substitution of which amino acid at the 6th position of the beta-globin chain?",
            explanation = "Sickle-cell anemia results from single base substitution at 6th codon of beta-globin gene from GAG to GUG, causing substitution of Glutamic acid by Valine.",
            status = "published"
        ) to listOf(
            QuestionOptionEntity(questionId = "q_b2_sickle_1", label = "A", text = "Valine by Glutamic acid", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_sickle_1", label = "B", text = "Glutamic acid by Lysine", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_sickle_1", label = "C", text = "Glutamic acid by Valine", isCorrect = true),
            QuestionOptionEntity(questionId = "q_b2_sickle_1", label = "D", text = "Leucine by Valine", isCorrect = false)
        ),

        // Q5: Nucleosome Composition
        QuestionEntity(
            id = "q_b2_nucl_1",
            conceptId = "c_dna_packaging_nucleosome",
            difficulty = "Easy",
            prompt = "A typical nucleosome core particle contains how many base pairs of DNA wrapped around the histone octamer?",
            explanation = "A typical nucleosome contains approximately 200 base pairs of DNA wrapped around a histone octamer (two molecules each of H2A, H2B, H3, and H4).",
            status = "published"
        ) to listOf(
            QuestionOptionEntity(questionId = "q_b2_nucl_1", label = "A", text = "200 bp", isCorrect = true),
            QuestionOptionEntity(questionId = "q_b2_nucl_1", label = "B", text = "400 bp", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_nucl_1", label = "C", text = "100 bp", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_nucl_1", label = "D", text = "146 bp only", isCorrect = false)
        ),

        // Q6: Meselson-Stahl Experiment
        QuestionEntity(
            id = "q_b2_mes_1",
            conceptId = "c_meselson_stahl_replication",
            difficulty = "Medium",
            prompt = "If E. coli cells grown in 15N medium are transferred to 14N medium for 40 minutes (2 generations), what will be the ratio of hybrid (15N-14N) DNA to light (14N-14N) DNA?",
            explanation = "After 40 minutes (2 generations), out of 4 DNA molecules, 2 are hybrid (15N-14N) and 2 are light (14N-14N), giving an exact ratio of 1:1 (50% hybrid : 50% light).",
            status = "published"
        ) to listOf(
            QuestionOptionEntity(questionId = "q_b2_mes_1", label = "A", text = "1:3", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_mes_1", label = "B", text = "1:1", isCorrect = true),
            QuestionOptionEntity(questionId = "q_b2_mes_1", label = "C", text = "3:1", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_mes_1", label = "D", text = "0:1", isCorrect = false)
        ),

        // Q7: RNA Polymerase in Eukaryotes
        QuestionEntity(
            id = "q_b2_poly_1",
            conceptId = "c_transcription_prokaryote_eukaryote",
            difficulty = "Hard",
            prompt = "In eukaryotic transcription, which enzyme is specifically responsible for transcribing precursor messenger RNA (hnRNA)?",
            explanation = "RNA Polymerase II transcribes precursor of mRNA, known as heterogeneous nuclear RNA (hnRNA). RNA Pol I transcribes 28S, 18S, and 5.8S rRNAs, while RNA Pol III transcribes tRNA, 5S rRNA, and snRNAs.",
            status = "published"
        ) to listOf(
            QuestionOptionEntity(questionId = "q_b2_poly_1", label = "A", text = "RNA Polymerase I", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_poly_1", label = "B", text = "RNA Polymerase III", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_poly_1", label = "C", text = "DNA Polymerase I", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_poly_1", label = "D", text = "RNA Polymerase II", isCorrect = true)
        ),

        // Q8: Lac Operon
        QuestionEntity(
            id = "q_b2_lac_1",
            conceptId = "c_lac_operon_regulation",
            difficulty = "Medium",
            prompt = "In the Lac operon of E. coli, what is the role of the product synthesized by the 'lacZ' gene?",
            explanation = "The lacZ gene codes for beta-galactosidase, which is primarily responsible for the hydrolysis of the disaccharide lactose into its monomeric units galactose and glucose.",
            status = "published"
        ) to listOf(
            QuestionOptionEntity(questionId = "q_b2_lac_1", label = "A", text = "Hydrolyzing lactose into glucose and galactose", isCorrect = true),
            QuestionOptionEntity(questionId = "q_b2_lac_1", label = "B", text = "Increasing cell permeability to beta-galactosides", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_lac_1", label = "C", text = "Binding to the operator as a repressor", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_lac_1", label = "D", text = "Transferring an acetyl group to beta-galactosides", isCorrect = false)
        ),

        // Q9: Miller-Urey
        QuestionEntity(
            id = "q_b2_miller_1",
            conceptId = "c_origin_of_life_miller_urey",
            difficulty = "Easy",
            prompt = "In his classic 1953 experiment simulating primitive Earth conditions, S.L. Miller maintained a spark discharge temperature of:",
            explanation = "S.L. Miller created electric discharge in a closed flask containing CH4, H2, NH3, and water vapor at exactly 800°C.",
            status = "published"
        ) to listOf(
            QuestionOptionEntity(questionId = "q_b2_miller_1", label = "A", text = "1000°C", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_miller_1", label = "B", text = "600°C", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_miller_1", label = "C", text = "800°C", isCorrect = true),
            QuestionOptionEntity(questionId = "q_b2_miller_1", label = "D", text = "37°C", isCorrect = false)
        ),

        // Q10: Homology
        QuestionEntity(
            id = "q_b2_homol_1",
            conceptId = "c_homology_analogy_adaptive_radiation",
            difficulty = "Easy",
            prompt = "Which of the following pairs of plant structures represents an example of homology resulting from divergent evolution?",
            explanation = "Thorns of Bougainvillea and tendrils of Cucurbita are both modified axillary buds (same embryonic origin/anatomy) adapted for different functions (protection vs climbing), representing homology.",
            status = "published"
        ) to listOf(
            QuestionOptionEntity(questionId = "q_b2_homol_1", label = "A", text = "Sweet potato and Potato", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_homol_1", label = "B", text = "Thorns of Bougainvillea and Tendrils of Cucurbita", isCorrect = true),
            QuestionOptionEntity(questionId = "q_b2_homol_1", label = "C", text = "Eyes of Octopus and Mammals", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_homol_1", label = "D", text = "Flippers of Penguin and Dolphin", isCorrect = false)
        ),

        // Q11: Hardy-Weinberg
        QuestionEntity(
            id = "q_b2_hardy_1",
            conceptId = "c_hardy_weinberg_equilibrium",
            difficulty = "Hard",
            prompt = "In a population in Hardy-Weinberg equilibrium, the frequency of an autosomal recessive trait (aa) is 4% (0.04). What is the percentage of heterozygous carriers (Aa) in this population?",
            explanation = "q^2 = 0.04 => q = sqrt(0.04) = 0.2. Since p + q = 1, p = 1 - 0.2 = 0.8. Heterozygous carrier frequency 2pq = 2 * (0.8) * (0.2) = 0.32 = 32%.",
            status = "published"
        ) to listOf(
            QuestionOptionEntity(questionId = "q_b2_hardy_1", label = "A", text = "32%", isCorrect = true),
            QuestionOptionEntity(questionId = "q_b2_hardy_1", label = "B", text = "16%", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_hardy_1", label = "C", text = "48%", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_hardy_1", label = "D", text = "64%", isCorrect = false)
        ),

        // Q12: Human Evolution
        QuestionEntity(
            id = "q_b2_human_ev_1",
            conceptId = "c_human_evolution_stages",
            difficulty = "Medium",
            prompt = "Match the hominid ancestor with its correct cranial capacity: Homo habilis, Homo erectus, Neanderthal man.",
            explanation = "According to NCERT, Homo habilis cranial capacity was 650-800 cc, Homo erectus had 900 cc, and Neanderthal man had 1400 cc.",
            status = "published"
        ) to listOf(
            QuestionOptionEntity(questionId = "q_b2_human_ev_1", label = "A", text = "Habilis 900cc, Erectus 650cc, Neanderthal 1400cc", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_human_ev_1", label = "B", text = "Habilis 1400cc, Erectus 900cc, Neanderthal 650cc", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_human_ev_1", label = "C", text = "Habilis 650-800cc, Erectus 900cc, Neanderthal 1400cc", isCorrect = true),
            QuestionOptionEntity(questionId = "q_b2_human_ev_1", label = "D", text = "Habilis 450cc, Erectus 900cc, Neanderthal 1200cc", isCorrect = false)
        ),

        // Q13: Plant Growth Regulators
        QuestionEntity(
            id = "q_b2_pgr_1",
            conceptId = "c_plant_growth_regulators",
            difficulty = "Medium",
            prompt = "Which plant growth regulator is widely sprayed on sugarcane crops to increase stem length, thereby boosting yield by up to 20 tonnes per acre?",
            explanation = "Spraying sugarcane with Gibberellins (GA) increases the length of the stem, increasing yield by as much as 20 tonnes per acre.",
            status = "published"
        ) to listOf(
            QuestionOptionEntity(questionId = "q_b2_pgr_1", label = "A", text = "Auxin", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_pgr_1", label = "B", text = "Cytokinin", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_pgr_1", label = "C", text = "Abscisic Acid", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_pgr_1", label = "D", text = "Gibberellin", isCorrect = true)
        ),

        // Q14: Population Growth
        QuestionEntity(
            id = "q_b2_pop_gr_1",
            conceptId = "c_population_growth_models",
            difficulty = "Medium",
            prompt = "In the Verhulst-Pearl logistic growth equation dN/dt = rN((K - N)/K), what does the term 'K' represent?",
            explanation = "'K' stands for Carrying Capacity, which is the maximum population size that a given environment's resources can sustainably support.",
            status = "published"
        ) to listOf(
            QuestionOptionEntity(questionId = "q_b2_pop_gr_1", label = "A", text = "Intrinsic rate of natural increase", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_pop_gr_1", label = "B", text = "Carrying capacity of the habitat", isCorrect = true),
            QuestionOptionEntity(questionId = "q_b2_pop_gr_1", label = "C", text = "Environmental resistance constant", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_pop_gr_1", label = "D", text = "Population biomass at time t", isCorrect = false)
        ),

        // Q15: Bt Cotton
        QuestionEntity(
            id = "q_b2_bt_1",
            conceptId = "c_bt_crops_cry_proteins",
            difficulty = "Medium",
            prompt = "What causes the inactive crystal protoxin of Bacillus thuringiensis to become an active toxin inside the targeted insect pest?",
            explanation = "The inactive protoxin is solubilized and converted into its active form due to the alkaline pH of the insect midgut, which also activates specific gut proteases.",
            status = "published"
        ) to listOf(
            QuestionOptionEntity(questionId = "q_b2_bt_1", label = "A", text = "Alkaline pH of the insect midgut", isCorrect = true),
            QuestionOptionEntity(questionId = "q_b2_bt_1", label = "B", text = "Acidic pH of the insect stomach", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_bt_1", label = "C", text = "High body temperature of the larva", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_bt_1", label = "D", text = "Electrolyte imbalance in hemolymph", isCorrect = false)
        ),

        // Q16: RNAi
        QuestionEntity(
            id = "q_b2_rnai_1",
            conceptId = "c_rna_interference_rnai",
            difficulty = "Hard",
            prompt = "In RNA interference (RNAi), genes from Meloidogyne incognita were introduced into tobacco host plants using which vector?",
            explanation = "Using Agrobacterium tumefaciens vectors, nematode-specific genes were introduced into the tobacco plant to produce both sense and antisense RNA.",
            status = "published"
        ) to listOf(
            QuestionOptionEntity(questionId = "q_b2_rnai_1", label = "A", text = "Bacteriophage lambda", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_rnai_1", label = "B", text = "pBR322 plasmid", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_rnai_1", label = "C", text = "Agrobacterium tumefaciens vector", isCorrect = true),
            QuestionOptionEntity(questionId = "q_b2_rnai_1", label = "D", text = "Retroviral vector", isCorrect = false)
        ),

        // Q17: Recombinant Insulin
        QuestionEntity(
            id = "q_b2_ins_1",
            conceptId = "c_genetically_engineered_insulin_ada",
            difficulty = "Medium",
            prompt = "How did American company Eli Lilly produce mature human insulin in 1983 using recombinant DNA technology?",
            explanation = "Eli Lilly synthesized two DNA sequences corresponding to chains A and B separately in E. coli, extracted them, and joined them by creating chemical disulfide bonds.",
            status = "published"
        ) to listOf(
            QuestionOptionEntity(questionId = "q_b2_ins_1", label = "A", text = "Produced chains A and B separately in E. coli and joined them via disulfide bonds", isCorrect = true),
            QuestionOptionEntity(questionId = "q_b2_ins_1", label = "B", text = "Synthesized single proinsulin chain with C-peptide in yeast", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_ins_1", label = "C", text = "Extracted human insulin directly from cultured pancreatic beta cells", isCorrect = false),
            QuestionOptionEntity(questionId = "q_b2_ins_1", label = "D", text = "Cloned bovine insulin gene into mammalian expression vectors", isCorrect = false)
        )
    )
}

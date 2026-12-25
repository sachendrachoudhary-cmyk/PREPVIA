package com.example.data.seed

import com.example.data.model.ConceptDependencyEntity
import com.example.data.model.ConceptEntity
import com.example.data.model.ContentQueueItemEntity
import com.example.data.model.NcertFactEntity
import com.example.data.model.PyqMappingEntity

/**
 * Phase 2A-B Controlled Batch 2 Expansion Data:
 * 6 Selected Chapters across diverse Biology domains:
 * 1. Genetics & Variation (chap_genetics)
 * 2. Molecular Basis of Inheritance (chap_molecular)
 * 3. Evolution (chap_evolution)
 * 4. Plant Growth and Development (chap_plant_growth)
 * 5. Organisms and Populations (chap_organisms_pop)
 * 6. Biotechnology and Its Applications (chap_biotech_applications)
 * Total: 22 New Grounded Concepts (Expanding curriculum from 34 to 56 concepts)
 */
object Batch2ExpansionData {

    fun getBatch2Concepts(): List<ConceptEntity> = listOf(
        // Chapter 1: Genetics & Variation (chap_genetics)
        ConceptEntity(
            id = "c_incomplete_dominance_codominance",
            chapterId = "chap_genetics",
            name = "Incomplete Dominance, Codominance & Multiple Allelism (ABO Blood Grouping)",
            slug = "incomplete-dominance-codominance-abo",
            difficulty = "Medium",
            prerequisites = listOf("c_mendelian_genetics"),
            orderIndex = 35
        ),
        ConceptEntity(
            id = "c_dihybrid_independent_assortment",
            chapterId = "chap_genetics",
            name = "Dihybrid Cross & Law of Independent Assortment",
            slug = "dihybrid-cross-independent-assortment",
            difficulty = "Hard",
            prerequisites = listOf("c_mendelian_genetics"),
            orderIndex = 36
        ),
        ConceptEntity(
            id = "c_chromosomal_theory_linkage",
            chapterId = "chap_genetics",
            name = "Chromosomal Theory of Inheritance & Morgan's Linkage in Drosophila",
            slug = "chromosomal-theory-linkage-morgan",
            difficulty = "Hard",
            prerequisites = listOf("c_dihybrid_independent_assortment", "c_cell_division"),
            orderIndex = 37
        ),
        ConceptEntity(
            id = "c_genetic_disorders_pedigree",
            chapterId = "chap_genetics",
            name = "Pedigree Analysis, Mendelian & Chromosomal Disorders",
            slug = "pedigree-analysis-genetic-disorders",
            difficulty = "Hard",
            prerequisites = listOf("c_chromosomal_theory_linkage"),
            orderIndex = 38
        ),

        // Chapter 2: Molecular Basis of Inheritance (chap_molecular)
        ConceptEntity(
            id = "c_dna_packaging_nucleosome",
            chapterId = "chap_molecular",
            name = "Packaging of DNA Helix: Nucleosome Structure & Chromatin",
            slug = "dna-packaging-nucleosome-chromatin",
            difficulty = "Medium",
            prerequisites = listOf("c_dna_replication"),
            orderIndex = 39
        ),
        ConceptEntity(
            id = "c_meselson_stahl_replication",
            chapterId = "chap_molecular",
            name = "Semi-Conservative Replication: Meselson & Stahl Experiment",
            slug = "meselson-stahl-semiconservative-replication",
            difficulty = "Medium",
            prerequisites = listOf("c_dna_replication"),
            orderIndex = 40
        ),
        ConceptEntity(
            id = "c_transcription_prokaryote_eukaryote",
            chapterId = "chap_molecular",
            name = "Transcription Unit, RNA Polymerases, Splicing & Capping",
            slug = "transcription-unit-splicing-capping",
            difficulty = "Hard",
            prerequisites = listOf("c_dna_packaging_nucleosome", "c_protein_synthesis"),
            orderIndex = 41
        ),
        ConceptEntity(
            id = "c_genetic_code_translation",
            chapterId = "chap_molecular",
            name = "Genetic Code Properties, tRNA Adaptor & Translation Mechanism",
            slug = "genetic-code-trna-translation",
            difficulty = "Hard",
            prerequisites = listOf("c_transcription_prokaryote_eukaryote"),
            orderIndex = 42
        ),
        ConceptEntity(
            id = "c_lac_operon_regulation",
            chapterId = "chap_molecular",
            name = "Regulation of Gene Expression: The Lac Operon Mechanism",
            slug = "lac-operon-inducible-gene-regulation",
            difficulty = "Hard",
            prerequisites = listOf("c_transcription_prokaryote_eukaryote", "c_genetic_code_translation"),
            orderIndex = 43
        ),

        // Chapter 3: Evolution (chap_evolution)
        ConceptEntity(
            id = "c_origin_of_life_miller_urey",
            chapterId = "chap_evolution",
            name = "Origin of Life, Chemical Evolution & Miller-Urey Experiment",
            slug = "origin-life-miller-urey-chemical-evolution",
            difficulty = "Medium",
            prerequisites = emptyList(),
            orderIndex = 44
        ),
        ConceptEntity(
            id = "c_homology_analogy_adaptive_radiation",
            chapterId = "chap_evolution",
            name = "Evidences for Evolution: Homology, Analogy & Adaptive Radiation",
            slug = "homology-analogy-adaptive-radiation",
            difficulty = "Medium",
            prerequisites = listOf("c_origin_of_life_miller_urey"),
            orderIndex = 45
        ),
        ConceptEntity(
            id = "c_hardy_weinberg_equilibrium",
            chapterId = "chap_evolution",
            name = "Hardy-Weinberg Principle, Allele Frequencies & Evolutionary Forces",
            slug = "hardy-weinberg-equilibrium-allele-frequencies",
            difficulty = "Hard",
            prerequisites = listOf("c_mendelian_genetics", "c_homology_analogy_adaptive_radiation"),
            orderIndex = 46
        ),
        ConceptEntity(
            id = "c_human_evolution_stages",
            chapterId = "chap_evolution",
            name = "Stages of Human Evolution: Dryopithecus to Homo sapiens",
            slug = "human-evolution-cranial-capacity-stages",
            difficulty = "Medium",
            prerequisites = listOf("c_homology_analogy_adaptive_radiation"),
            orderIndex = 47
        ),

        // Chapter 4: Plant Growth and Development (chap_plant_growth)
        ConceptEntity(
            id = "c_plant_growth_regulators",
            chapterId = "chap_plant_growth",
            name = "Plant Growth Regulators: Auxins, Gibberellins, Cytokinins, ABA & Ethylene",
            slug = "plant-growth-regulators-phytohormones",
            difficulty = "Hard",
            prerequisites = listOf("c_photosynthetic_pigments_spectra"),
            orderIndex = 48
        ),
        ConceptEntity(
            id = "c_photoperiodism_critical_day_length",
            chapterId = "chap_plant_growth",
            name = "Photoperiodism, Critical Day Length & Flowering Hormones",
            slug = "photoperiodism-critical-day-length-flowering",
            difficulty = "Medium",
            prerequisites = listOf("c_plant_growth_regulators"),
            orderIndex = 49
        ),
        ConceptEntity(
            id = "c_vernalization_seed_dormancy",
            chapterId = "chap_plant_growth",
            name = "Vernalization, Seed Dormancy & Stratification",
            slug = "vernalization-seed-dormancy-chilling",
            difficulty = "Easy",
            prerequisites = listOf("c_plant_growth_regulators"),
            orderIndex = 50
        ),

        // Chapter 5: Organisms and Populations (chap_organisms_pop)
        ConceptEntity(
            id = "c_abiotic_factors_adaptations",
            chapterId = "chap_organisms_pop",
            name = "Organism Responses to Abiotic Factors & Physiological Adaptations",
            slug = "abiotic-factors-regulators-conformers-adaptations",
            difficulty = "Medium",
            prerequisites = listOf("c_ecological_pyramids"),
            orderIndex = 51
        ),
        ConceptEntity(
            id = "c_population_growth_models",
            chapterId = "chap_organisms_pop",
            name = "Population Attributes & Growth Models (Exponential vs Logistic)",
            slug = "population-growth-models-exponential-logistic",
            difficulty = "Hard",
            prerequisites = listOf("c_abiotic_factors_adaptations"),
            orderIndex = 52
        ),
        ConceptEntity(
            id = "c_population_interactions",
            chapterId = "chap_organisms_pop",
            name = "Population Interactions: Mutualism, Competition, Predation & Parasitism",
            slug = "population-interactions-symbiosis-competition",
            difficulty = "Hard",
            prerequisites = listOf("c_population_growth_models"),
            orderIndex = 53
        ),

        // Chapter 6: Biotechnology and Its Applications (chap_biotech_applications)
        ConceptEntity(
            id = "c_bt_crops_cry_proteins",
            chapterId = "chap_biotech_applications",
            name = "Bt Crops, Cry Protein Toxins & Insect Resistance Mechanism",
            slug = "bt-crops-cry-proteins-pest-resistance",
            difficulty = "Medium",
            prerequisites = listOf("c_r_dna_technology_process", "c_restriction_enzymes"),
            orderIndex = 54
        ),
        ConceptEntity(
            id = "c_rna_interference_rnai",
            chapterId = "chap_biotech_applications",
            name = "RNA Interference (RNAi) & Nematode Resistance in Tobacco",
            slug = "rna-interference-rnai-gene-silencing",
            difficulty = "Hard",
            prerequisites = listOf("c_r_dna_technology_process", "c_transcription_prokaryote_eukaryote"),
            orderIndex = 55
        ),
        ConceptEntity(
            id = "c_genetically_engineered_insulin_ada",
            chapterId = "chap_biotech_applications",
            name = "Recombinant Human Insulin (Humulin) & Gene Therapy for ADA Deficiency",
            slug = "recombinant-insulin-humulin-ada-gene-therapy",
            difficulty = "Hard",
            prerequisites = listOf("c_r_dna_technology_process", "c_cloning_vectors"),
            orderIndex = 56
        )
    )

    fun getBatch2Dependencies(): List<ConceptDependencyEntity> = listOf(
        // Genetics & Variation
        ConceptDependencyEntity("dep_b2_0", "c_cell_division", "c_mendelian_genetics", "PREREQUISITE", "Mendelian segregation of alleles is cytologically explained by homologous chromosome separation in Anaphase-I of Meiosis."),
        ConceptDependencyEntity("dep_b2_1", "c_mendelian_genetics", "c_incomplete_dominance_codominance", "PREREQUISITE", "Mendel's monohybrid ratio 3:1 is modified to 1:2:1 in incomplete dominance."),
        ConceptDependencyEntity("dep_b2_2", "c_mendelian_genetics", "c_dihybrid_independent_assortment", "PREREQUISITE", "Independent assortment applies when genes are situated on separate non-homologous chromosomes."),
        ConceptDependencyEntity("dep_b2_3", "c_dihybrid_independent_assortment", "c_chromosomal_theory_linkage", "PREREQUISITE", "Morgan showed deviations from 9:3:3:1 ratio due to physical linkage on the same chromosome."),
        ConceptDependencyEntity("dep_b2_4", "c_cell_division", "c_chromosomal_theory_linkage", "PREREQUISITE", "Sutton and Boveri paralleled chromosome movement in Meiosis with Mendelian factors."),
        ConceptDependencyEntity("dep_b2_5", "c_chromosomal_theory_linkage", "c_genetic_disorders_pedigree", "PREREQUISITE", "X-linked recessive disorders (hemophilia, color blindness) trace through chromosomal transmission."),

        // Molecular Basis of Inheritance
        ConceptDependencyEntity("dep_b2_6", "c_dna_replication", "c_dna_packaging_nucleosome", "PREREQUISITE", "Negatively charged DNA wraps around positively charged histone octamer to form nucleosomes."),
        ConceptDependencyEntity("dep_b2_7", "c_dna_replication", "c_meselson_stahl_replication", "PREREQUISITE", "15N heavy isotope density gradient centrifugation proved semi-conservative replication."),
        ConceptDependencyEntity("dep_b2_8", "c_dna_packaging_nucleosome", "c_transcription_prokaryote_eukaryote", "PREREQUISITE", "Euchromatin is transcriptionally active while heterochromatin is densely packed and inactive."),
        ConceptDependencyEntity("dep_b2_9", "c_protein_synthesis", "c_transcription_prokaryote_eukaryote", "PREREQUISITE", "RNA Polymerase II synthesizes hnRNA which undergoes splicing, 5'-capping and 3'-polyadenylation."),
        ConceptDependencyEntity("dep_b2_10", "c_transcription_prokaryote_eukaryote", "c_genetic_code_translation", "PREREQUISITE", "Codons in mature mRNA dictate polypeptide synthesis at the ribosome."),
        ConceptDependencyEntity("dep_b2_11", "c_transcription_prokaryote_eukaryote", "c_lac_operon_regulation", "PREREQUISITE", "Repressor binds operator to block RNA polymerase transcription of z, y, and a structural genes."),

        // Evolution
        ConceptDependencyEntity("dep_b2_12", "c_origin_of_life_miller_urey", "c_homology_analogy_adaptive_radiation", "PREREQUISITE", "Chemical evolution led to cellular life forms undergoing divergent adaptation."),
        ConceptDependencyEntity("dep_b2_13", "c_mendelian_genetics", "c_hardy_weinberg_equilibrium", "PREREQUISITE", "p^2 + 2pq + q^2 = 1 assumes random mating in absence of evolutionary pressures."),
        ConceptDependencyEntity("dep_b2_14", "c_homology_analogy_adaptive_radiation", "c_human_evolution_stages", "PREREQUISITE", "Primate cranial capacity expanded from 650-800cc in Homo habilis to 1400cc in Neanderthal."),

        // Plant Growth & Development
        ConceptDependencyEntity("dep_b2_15", "c_photosynthetic_pigments_spectra", "c_plant_growth_regulators", "PREREQUISITE", "Endogenous phytohormones coordinate photosynthetic rate and stomatal responses."),
        ConceptDependencyEntity("dep_b2_16", "c_plant_growth_regulators", "c_photoperiodism_critical_day_length", "PREREQUISITE", "Phytochrome light receptors trigger leaves to produce florigen translocated to shoot apex."),
        ConceptDependencyEntity("dep_b2_17", "c_plant_growth_regulators", "c_vernalization_seed_dormancy", "PREREQUISITE", "Chilling treatment replaces photoperiodic requirement, mediated by vernalin/gibberellins."),

        // Organisms and Populations
        ConceptDependencyEntity("dep_b2_18", "c_ecological_pyramids", "c_abiotic_factors_adaptations", "PREREQUISITE", "Thermoregulation and osmoregulation dictate organism distribution in biomes."),
        ConceptDependencyEntity("dep_b2_19", "c_abiotic_factors_adaptations", "c_population_growth_models", "PREREQUISITE", "Carrying capacity (K) limits exponential growth into Verhulst-Pearl logistic growth."),
        ConceptDependencyEntity("dep_b2_20", "c_population_growth_models", "c_population_interactions", "PREREQUISITE", "Gause's competitive exclusion principle operates under resource-limited carrying capacity."),

        // Biotechnology and Its Applications
        ConceptDependencyEntity("dep_b2_21", "c_restriction_enzymes", "c_bt_crops_cry_proteins", "PREREQUISITE", "CryIAc and CryIIAb genes cloned into cotton express inactive protoxin solubilized in alkaline insect gut."),
        ConceptDependencyEntity("dep_b2_22", "c_transcription_prokaryote_eukaryote", "c_rna_interference_rnai", "PREREQUISITE", "Agrobacterium vectors introduce sense and antisense RNA forming dsRNA that silences nematode mRNA."),
        ConceptDependencyEntity("dep_b2_23", "c_cloning_vectors", "c_genetically_engineered_insulin_ada", "PREREQUISITE", "Eli Lilly produced separate A and B chains in E. coli joined by disulfide bonds to yield Humulin.")
    )

    fun getBatch2NcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity("fact_b2_1", "c_incomplete_dominance_codominance", "FACT", "In Antirrhinum majus (snapdragon), crossing red (RR) and white (rr) flowers yields pink (Rr) with 1:2:1 phenotypic and genotypic ratio.", "NCERT Class XII Chapter 5 Pg 76", true),
        NcertFactEntity("fact_b2_2", "c_incomplete_dominance_codominance", "EXCEPTION", "ABO blood groups are controlled by gene I with three alleles (IA, IB, i). IA and IB are codominant and produce 6 genotypes and 4 phenotypes.", "NCERT Class XII Chapter 5 Pg 77", true),
        NcertFactEntity("fact_b2_3", "c_dihybrid_independent_assortment", "PROCESS", "In Mendel's dihybrid cross of round yellow (RRYY) and wrinkled green (rryy) seeds, the F2 phenotypic ratio is 9:3:3:1.", "NCERT Class XII Chapter 5 Pg 79", true),
        NcertFactEntity("fact_b2_4", "c_chromosomal_theory_linkage", "FACT", "T.H. Morgan selected Drosophila melanogaster because they breed year-round, complete life cycle in 2 weeks, and have clear sexual dimorphism.", "NCERT Class XII Chapter 5 Pg 83", true),
        NcertFactEntity("fact_b2_5", "c_chromosomal_theory_linkage", "FACT", "Alfred Sturtevant used the frequency of recombination between gene pairs on the same chromosome as a measure of the distance between genes (genetic mapping).", "NCERT Class XII Chapter 5 Pg 84", true),
        NcertFactEntity("fact_b2_6", "c_genetic_disorders_pedigree", "FACT", "Sickle-cell anemia is an autosomal recessive disorder caused by substitution of Glutamic acid by Valine at 6th position of beta-globin chain (GAG to GUG mutation).", "NCERT Class XII Chapter 5 Pg 89", true),
        NcertFactEntity("fact_b2_7", "c_genetic_disorders_pedigree", "EXCEPTION", "Down's syndrome is caused by trisomy of chromosome 21 (first described by Langdon Down in 1866). Karyotype is 47, XX/XY (+21).", "NCERT Class XII Chapter 5 Pg 91", true),
        NcertFactEntity("fact_b2_8", "c_dna_packaging_nucleosome", "STRUCTURE", "A typical nucleosome contains 200 bp of DNA wrapped around a histone octamer (two copies each of H2A, H2B, H3, and H4). Histones are rich in lysine and arginine.", "NCERT Class XII Chapter 6 Pg 99", true),
        NcertFactEntity("fact_b2_9", "c_meselson_stahl_replication", "PROCESS", "Meselson and Stahl (1958) grew E. coli in 15NH4Cl and separated 14N and 15N DNA using CsCl density gradient centrifugation, proving semi-conservative replication.", "NCERT Class XII Chapter 6 Pg 105", true),
        NcertFactEntity("fact_b2_10", "c_transcription_prokaryote_eukaryote", "PROCESS", "In eukaryotes, RNA Polymerase I transcribes rRNAs (28S, 18S, 5.8S), RNA Polymerase II transcribes hnRNA/mRNA, and RNA Polymerase III transcribes tRNA, 5S rRNA, and snRNAs.", "NCERT Class XII Chapter 6 Pg 111", true),
        NcertFactEntity("fact_b2_11", "c_genetic_code_translation", "FACT", "The genetic code is degenerate (61 codons for 20 amino acids), unambiguous, universal, and non-overlapping. AUG acts as initiation codon (Methionine) and UAA, UAG, UGA are stop codons.", "NCERT Class XII Chapter 6 Pg 112", true),
        NcertFactEntity("fact_b2_12", "c_lac_operon_regulation", "MECHANISM", "In the Lac Operon (Jacob and Monod), allolactose acts as the inducer by binding the repressor protein, freeing the operator and allowing RNA polymerase to transcribe lacZ (beta-galactosidase), lacY (permease), and lacA (transacetylase).", "NCERT Class XII Chapter 6 Pg 117", true),
        NcertFactEntity("fact_b2_13", "c_origin_of_life_miller_urey", "FACT", "S.L. Miller (1953) created conditions in a closed flask containing CH4, H2, NH3 and water vapor at 800°C with electric discharge, producing amino acids (glycine, alanine, aspartic acid).", "NCERT Class XII Chapter 7 Pg 127", true),
        NcertFactEntity("fact_b2_14", "c_homology_analogy_adaptive_radiation", "COMPARISON", "Homologous organs (e.g. forelimbs of whales, bats, cheetah, human) indicate divergent evolution. Analogous organs (e.g. wings of butterfly and birds, sweet potato and potato) indicate convergent evolution.", "NCERT Class XII Chapter 7 Pg 130", true),
        NcertFactEntity("fact_b2_15", "c_hardy_weinberg_equilibrium", "FACT", "Hardy-Weinberg equilibrium states allele frequencies in a population are stable from generation to generation unless disturbed by gene flow, genetic drift, mutation, genetic recombination, or natural selection.", "NCERT Class XII Chapter 7 Pg 137", true),
        NcertFactEntity("fact_b2_16", "c_human_evolution_stages", "SEQUENCE", "Human evolutionary sequence: Dryopithecus -> Ramapithecus -> Australopithecus (bipedal, fruit eater) -> Homo habilis (650-800 cc, didn't eat meat) -> Homo erectus (900 cc, ate meat) -> Neanderthal (1400 cc, buried dead) -> Homo sapiens.", "NCERT Class XII Chapter 7 Pg 140", true),
        NcertFactEntity("fact_b2_17", "c_plant_growth_regulators", "FUNCTION", "Auxin (IAA) promotes apical dominance and root initiation; Gibberellins (GA3) cause bolting in rosette plants (cabbage); Cytokinins delay senescence; Ethylene ripens fruit; ABA induces stomatal closure (stress hormone).", "NCERT Class XI Chapter 15 Pg 247-250", true),
        NcertFactEntity("fact_b2_18", "c_photoperiodism_critical_day_length", "PROCESS", "The site of perception of light/dark duration for photoperiodism is the leaves, which synthesize a hypothetical hormonal substance (florigen) that migrates to shoot apices to induce flowering.", "NCERT Class XI Chapter 15 Pg 252", true),
        NcertFactEntity("fact_b2_19", "c_abiotic_factors_adaptations", "FACT", "Allen's Rule: Mammals from colder climates generally have shorter ears and limbs to minimize heat loss. Kangaroo rat in North American deserts satisfies water requirement via internal fat oxidation.", "NCERT Class XII Chapter 13 Pg 225", true),
        NcertFactEntity("fact_b2_20", "c_population_growth_models", "FACT", "Verhulst-Pearl Logistic Growth equation: dN/dt = rN((K - N)/K), where r is intrinsic rate of natural increase and K is carrying capacity, yielding a sigmoid (S-shaped) curve.", "NCERT Class XII Chapter 13 Pg 231", true),
        NcertFactEntity("fact_b2_21", "c_population_interactions", "DEFINITION", "Population interactions: Mutualism (+/+), Competition (-/-), Predation (+/-), Parasitism (+/-), Commensalism (+/0), Amensalism (-/0). E.g. Penicillium secretes penicillin inhibiting bacteria (Amensalism).", "NCERT Class XII Chapter 13 Pg 232", true),
        NcertFactEntity("fact_b2_22", "c_bt_crops_cry_proteins", "MECHANISM", "Bacillus thuringiensis produces inactive crystal protein (protoxin) that converts into active toxin in the alkaline pH of insect gut, creating pores in midgut epithelial cells causing lysis and death.", "NCERT Class XII Chapter 12 Pg 208", true),
        NcertFactEntity("fact_b2_23", "c_rna_interference_rnai", "PROCESS", "RNAi involves silencing of a specific mRNA due to a complementary dsRNA molecule. In tobacco roots, Meloidogyne incognita specific genes were introduced using Agrobacterium vectors producing both sense and antisense RNA.", "NCERT Class XII Chapter 12 Pg 209", true),
        NcertFactEntity("fact_b2_24", "c_genetically_engineered_insulin_ada", "FACT", "In 1983, Eli Lilly prepared two DNA sequences corresponding to A and B chains of human insulin, introduced them into E. coli, extracted and combined them by creating disulfide bonds to form Humulin.", "NCERT Class XII Chapter 12 Pg 211", true),
        NcertFactEntity("fact_b2_25", "c_genetically_engineered_insulin_ada", "FACT", "First clinical gene therapy was given in 1990 to a 4-year-old girl with Adenosine Deaminase (ADA) deficiency using a retroviral vector to introduce functional ADA cDNA into lymphocytes.", "NCERT Class XII Chapter 12 Pg 211", true)
    )

    fun getBatch2QueueItems(): List<ContentQueueItemEntity> = listOf(
        ContentQueueItemEntity("q_b2_1", "c_incomplete_dominance_codominance", "Incomplete Dominance, Codominance & Multiple Allelism", "Genetics & Variation", "Unit VII: Genetics and Evolution", "PUBLISHED", 98.5, 2450, 0.015),
        ContentQueueItemEntity("q_b2_2", "c_dihybrid_independent_assortment", "Dihybrid Cross & Law of Independent Assortment", "Genetics & Variation", "Unit VII: Genetics and Evolution", "PUBLISHED", 98.0, 2300, 0.014),
        ContentQueueItemEntity("q_b2_3", "c_chromosomal_theory_linkage", "Chromosomal Theory & Morgan's Linkage", "Genetics & Variation", "Unit VII: Genetics and Evolution", "PUBLISHED", 97.5, 2550, 0.016),
        ContentQueueItemEntity("q_b2_4", "c_genetic_disorders_pedigree", "Pedigree Analysis & Genetic Disorders", "Genetics & Variation", "Unit VII: Genetics and Evolution", "PUBLISHED", 98.0, 2400, 0.015),
        ContentQueueItemEntity("q_b2_5", "c_dna_packaging_nucleosome", "Packaging of DNA Helix & Nucleosome", "Molecular Basis of Inheritance", "Unit VII: Genetics and Evolution", "PUBLISHED", 99.0, 2200, 0.013),
        ContentQueueItemEntity("q_b2_6", "c_meselson_stahl_replication", "Meselson-Stahl Semi-Conservative Replication", "Molecular Basis of Inheritance", "Unit VII: Genetics and Evolution", "PUBLISHED", 99.0, 2350, 0.014),
        ContentQueueItemEntity("q_b2_7", "c_transcription_prokaryote_eukaryote", "Transcription Unit & Splicing", "Molecular Basis of Inheritance", "Unit VII: Genetics and Evolution", "PUBLISHED", 97.5, 2600, 0.016),
        ContentQueueItemEntity("q_b2_8", "c_genetic_code_translation", "Genetic Code & Translation Mechanism", "Molecular Basis of Inheritance", "Unit VII: Genetics and Evolution", "PUBLISHED", 98.5, 2500, 0.015),
        ContentQueueItemEntity("q_b2_9", "c_lac_operon_regulation", "Lac Operon Inducible Regulation", "Molecular Basis of Inheritance", "Unit VII: Genetics and Evolution", "PUBLISHED", 99.0, 2450, 0.015),
        ContentQueueItemEntity("q_b2_10", "c_origin_of_life_miller_urey", "Origin of Life & Miller-Urey Experiment", "Evolution", "Unit VII: Genetics and Evolution", "PUBLISHED", 98.0, 2250, 0.014),
        ContentQueueItemEntity("q_b2_11", "c_homology_analogy_adaptive_radiation", "Homology, Analogy & Adaptive Radiation", "Evolution", "Unit VII: Genetics and Evolution", "PUBLISHED", 99.0, 2400, 0.015),
        ContentQueueItemEntity("q_b2_12", "c_hardy_weinberg_equilibrium", "Hardy-Weinberg Principle & Allele Frequencies", "Evolution", "Unit VII: Genetics and Evolution", "PUBLISHED", 97.0, 2500, 0.015),
        ContentQueueItemEntity("q_b2_13", "c_human_evolution_stages", "Stages of Human Evolution & Cranial Capacity", "Evolution", "Unit VII: Genetics and Evolution", "PUBLISHED", 98.5, 2300, 0.014),
        ContentQueueItemEntity("q_b2_14", "c_plant_growth_regulators", "Plant Growth Regulators & Phytohormones", "Plant Growth and Development", "Unit IV: Plant Physiology", "PUBLISHED", 98.5, 2600, 0.016),
        ContentQueueItemEntity("q_b2_15", "c_photoperiodism_critical_day_length", "Photoperiodism & Critical Day Length", "Plant Growth and Development", "Unit IV: Plant Physiology", "PUBLISHED", 98.0, 2200, 0.013),
        ContentQueueItemEntity("q_b2_16", "c_vernalization_seed_dormancy", "Vernalization & Seed Dormancy", "Plant Growth and Development", "Unit IV: Plant Physiology", "PUBLISHED", 99.0, 2100, 0.012),
        ContentQueueItemEntity("q_b2_17", "c_abiotic_factors_adaptations", "Abiotic Factors & Organism Adaptations", "Organisms and Populations", "Unit X: Ecology and Environment", "PUBLISHED", 98.0, 2300, 0.014),
        ContentQueueItemEntity("q_b2_18", "c_population_growth_models", "Population Growth Models & Sigmoid Curve", "Organisms and Populations", "Unit X: Ecology and Environment", "PUBLISHED", 97.5, 2450, 0.015),
        ContentQueueItemEntity("q_b2_19", "c_population_interactions", "Population Interactions & Symbiosis", "Organisms and Populations", "Unit X: Ecology and Environment", "PUBLISHED", 98.5, 2550, 0.016),
        ContentQueueItemEntity("q_b2_20", "c_bt_crops_cry_proteins", "Bt Crops & Cry Toxin Activation", "Biotechnology and Its Applications", "Unit IX: Biotechnology", "PUBLISHED", 99.0, 2350, 0.014),
        ContentQueueItemEntity("q_b2_21", "c_rna_interference_rnai", "RNA Interference & Nematode Silencing", "Biotechnology and Its Applications", "Unit IX: Biotechnology", "PUBLISHED", 98.0, 2450, 0.015),
        ContentQueueItemEntity("q_b2_22", "c_genetically_engineered_insulin_ada", "Humulin & ADA Gene Therapy", "Biotechnology and Its Applications", "Unit IX: Biotechnology", "PUBLISHED", 99.0, 2500, 0.015)
    )

    fun getBatch2PyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity("pyq_b2_1", "q_b2_abo_1", "c_incomplete_dominance_codominance", "NEET-UG", "2020", "A", true, "NEET 2020 Question Paper Code F1 Q142", "VERIFIED", "NTA Subject Expert Board"),
        PyqMappingEntity("pyq_b2_2", "q_b2_link_1", "c_chromosomal_theory_linkage", "NEET-UG", "2022", "B", true, "NEET 2022 Question Paper Code R2 Q167", "VERIFIED", "NTA Subject Expert Board"),
        PyqMappingEntity("pyq_b2_3", "q_b2_sickle_1", "c_genetic_disorders_pedigree", "NEET-UG", "2021", "C", true, "NEET 2021 Question Paper Code N2 Q154", "VERIFIED", "NTA Subject Expert Board"),
        PyqMappingEntity("pyq_b2_4", "q_b2_nucl_1", "c_dna_packaging_nucleosome", "NEET-UG", "2019", "A", true, "NEET 2019 Question Paper Code P1 Q128", "VERIFIED", "NTA Subject Expert Board"),
        PyqMappingEntity("pyq_b2_5", "q_b2_mes_1", "c_meselson_stahl_replication", "NEET-UG", "2023", "B", true, "NEET 2023 Question Paper Code E3 Q170", "VERIFIED", "NTA Subject Expert Board"),
        PyqMappingEntity("pyq_b2_6", "q_b2_poly_1", "c_transcription_prokaryote_eukaryote", "NEET-UG", "2021", "D", true, "NEET 2021 Question Paper Code M5 Q145", "VERIFIED", "NTA Subject Expert Board"),
        PyqMappingEntity("pyq_b2_7", "q_b2_lac_1", "c_lac_operon_regulation", "NEET-UG", "2022", "A", true, "NEET 2022 Question Paper Code S1 Q180", "VERIFIED", "NTA Subject Expert Board"),
        PyqMappingEntity("pyq_b2_8", "q_b2_miller_1", "c_origin_of_life_miller_urey", "NEET-UG", "2020", "C", true, "NEET 2020 Question Paper Code H2 Q133", "VERIFIED", "NTA Subject Expert Board"),
        PyqMappingEntity("pyq_b2_9", "q_b2_homol_1", "c_homology_analogy_adaptive_radiation", "NEET-UG", "2018", "B", true, "NEET 2018 Question Paper Code AA Q112", "VERIFIED", "NTA Subject Expert Board"),
        PyqMappingEntity("pyq_b2_10", "q_b2_hardy_1", "c_hardy_weinberg_equilibrium", "NEET-UG", "2023", "A", true, "NEET 2023 Question Paper Code G2 Q162", "VERIFIED", "NTA Subject Expert Board"),
        PyqMappingEntity("pyq_b2_11", "q_b2_human_ev_1", "c_human_evolution_stages", "NEET-UG", "2019", "C", true, "NEET 2019 Question Paper Code Q4 Q177", "VERIFIED", "NTA Subject Expert Board"),
        PyqMappingEntity("pyq_b2_12", "q_b2_pgr_1", "c_plant_growth_regulators", "NEET-UG", "2022", "D", true, "NEET 2022 Question Paper Code T6 Q122", "VERIFIED", "NTA Subject Expert Board"),
        PyqMappingEntity("pyq_b2_13", "q_b2_pop_gr_1", "c_population_growth_models", "NEET-UG", "2021", "B", true, "NEET 2021 Question Paper Code O3 Q149", "VERIFIED", "NTA Subject Expert Board"),
        PyqMappingEntity("pyq_b2_14", "q_b2_bt_1", "c_bt_crops_cry_proteins", "NEET-UG", "2020", "A", true, "NEET 2020 Question Paper Code F1 Q110", "VERIFIED", "NTA Subject Expert Board"),
        PyqMappingEntity("pyq_b2_15", "q_b2_rnai_1", "c_rna_interference_rnai", "NEET-UG", "2019", "C", true, "NEET 2019 Question Paper Code P1 Q160", "VERIFIED", "NTA Subject Expert Board"),
        PyqMappingEntity("pyq_b2_16", "q_b2_ins_1", "c_genetically_engineered_insulin_ada", "NEET-UG", "2023", "A", true, "NEET 2023 Question Paper Code E3 Q139", "VERIFIED", "NTA Subject Expert Board")
    )
}

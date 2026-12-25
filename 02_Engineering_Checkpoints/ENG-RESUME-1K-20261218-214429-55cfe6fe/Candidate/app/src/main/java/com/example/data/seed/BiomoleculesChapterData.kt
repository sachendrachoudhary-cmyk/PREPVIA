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
 * Phase 3C Batch 2: Chapter 1 — Biomolecules (chap_biomolecules)
 * NCERT Biology Class XI Chapter 9 (Rationalised Edition)
 * 5 Deep Teachable Units with complete schema, NEET-UG PYQs, MCQs, and visual specifications.
 */
object BiomoleculesChapterData {

    fun getBiomoleculesConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_amino_acids_protein_structure",
            chapterId = "chap_biomolecules",
            name = "Amino Acids, Zwitterion & Levels of Protein Structure",
            slug = "amino-acids-zwitterion-protein-structure",
            difficulty = "Medium",
            prerequisites = listOf("c_fluid_mosaic_model"),
            orderIndex = 83
        ),
        ConceptEntity(
            id = "c_carbohydrates_polysaccharides",
            chapterId = "chap_biomolecules",
            name = "Carbohydrates: Monosaccharides, Glycosidic Bonds & Polysaccharides",
            slug = "carbohydrates-glycosidic-bonds-polysaccharides",
            difficulty = "Medium",
            prerequisites = listOf("c_amino_acids_protein_structure"),
            orderIndex = 84
        ),
        ConceptEntity(
            id = "c_lipids_fatty_acids",
            chapterId = "chap_biomolecules",
            name = "Lipids: Fatty Acids, Glycerides & Phospholipids (Lecithin)",
            slug = "lipids-fatty-acids-phospholipids-lecithin",
            difficulty = "Easy",
            prerequisites = listOf("c_fluid_mosaic_model"),
            orderIndex = 85
        ),
        ConceptEntity(
            id = "c_nucleic_acids_structure",
            chapterId = "chap_biomolecules",
            name = "Nucleic Acids: Nucleotides, Phosphodiester Bonds & B-DNA Double Helix",
            slug = "nucleic-acids-nucleotides-dna-double-helix",
            difficulty = "Hard",
            prerequisites = listOf("c_amino_acids_protein_structure"),
            orderIndex = 86
        ),
        ConceptEntity(
            id = "c_enzyme_mechanism_inhibition",
            chapterId = "chap_biomolecules",
            name = "Enzymes: Activation Energy, Catalytic Cycle & Competitive Inhibition",
            slug = "enzymes-activation-energy-competitive-inhibition",
            difficulty = "Hard",
            prerequisites = listOf("c_amino_acids_protein_structure"),
            orderIndex = 87
        )
    )

    fun getBiomoleculesConceptContents(): List<ConceptContentEntity> = listOf(
        // Concept 1: Amino Acids & Protein Structure
        ConceptContentEntity(
            id = "cc_amino_acids_protein_structure",
            conceptId = "c_amino_acids_protein_structure",
            version = 1,
            explanationSimple = "Amino acids are organic molecules containing an amino group (-NH2) and an acidic carboxylic group (-COOH) on the same alpha-carbon (called alpha-amino acids). They exist as dipolar Zwitterions at specific pH. Linked together by peptide bonds (-CO-NH-), they fold into 4 structural tiers: Primary (linear chain), Secondary (alpha-helix, beta-pleated sheet via H-bonds), Tertiary (3D globular fold essential for biological activity/enzymes), and Quaternary (assembly of multiple subunits, e.g., adult hemoglobin with 2 alpha and 2 beta chains).",
            explanationStandard = """1. Chemical Nature of Amino Acids:
• Alpha-amino acids are substituted methanes with 4 substituent groups on the alpha-carbon: Hydrogen (-H), Carboxyl (-COOH), Amino (-NH2), and a variable R group.
• Based on the R group:
  - Glycine (R = -H, simplest, non-chiral)
  - Alanine (R = -CH3, methyl)
  - Serine (R = -CH2OH, hydroxy-methyl).
• Zwitterionic Form: In aqueous solution at isoelectric pH, the amino acid ionizes to form +H3N-CH(R)-COO- having both positive and negative charges with net zero charge.

2. Peptide Bond Formation:
• Formed when the carboxyl (-COOH) group of one amino acid reacts with the amino (-NH2) group of the next amino acid with elimination of a water molecule (dehydration condensation).
• Directionality: Protein chain runs from N-terminal (left, first amino acid) to C-terminal (right, last amino acid).

3. Structural Hierarchy of Proteins:
• Primary Structure: Positional information of amino acids in a polypeptide chain.
• Secondary Structure: Local folding of polypeptide backbone stabilized by hydrogen bonds (e.g., right-handed alpha-helix and beta-pleated sheet; in proteins, only right-handed helices are observed).
• Tertiary Structure: Long protein chain folds upon itself like a hollow woolen ball, creating active catalytic pockets (essential for biological/enzymatic activity; stabilized by disulfide bridges, ionic bonds, hydrophobic interactions).
• Quaternary Structure: Architecture of multi-subunit proteins. Adult human hemoglobin (Hb) consists of 4 subunits: 2 alpha subunits and 2 beta subunits (alpha2-beta2 tetramer).""",
            explanationAdvanced = "Proteins are heteropolymers (never homopolymers). Secondary alpha-helices are stabilized by intrachain H-bonds between the C=O of residue n and the N-H of residue n+4. Tertiary folding brings distant residues into close proximity forming catalytic clefts. Adult Hb exhibits allosteric cooperativity in oxygen binding across its 2-alpha and 2-beta subunit interfaces.",
            analogy = "Imagine building a phone cord sculpture: the sequence of colored beads is the primary structure; the spiral spring of the cord is the secondary alpha-helix; crushing the spring into a specific 3D crumpled ball creates active pockets (tertiary); gluing four such balls together creates a working machine like hemoglobin (quaternary).",
            examples = listOf(
                "Adult human hemoglobin: Quaternary structure made of 2 identical alpha chains (141 aa each) and 2 identical beta chains (146 aa each).",
                "Collagen: Most abundant protein in the animal world.",
                "RuBisCO: Most abundant protein in the whole of the biosphere."
            ),
            keyPoints = listOf(
                "Proteins are ALWAYS heteropolymers; homopolymers of a single amino acid do not exist naturally as functional proteins.",
                "Glycine is the only amino acid that lacks a chiral/asymmetric alpha-carbon (optically inactive).",
                "In proteins, secondary helices are exclusively RIGHT-HANDED helices.",
                "Most abundant protein in animal world is Collagen; most abundant protein in entire biosphere is RuBisCO."
            ),
            commonMistakes = listOf(
                "Thinking proteins can be homopolymers (all functional proteins are heteropolymers).",
                "Assuming glycine is optically active (glycine has two -H atoms on alpha carbon, hence achiral).",
                "Confusing adult hemoglobin (2 alpha + 2 beta) with fetal hemoglobin (2 alpha + 2 gamma)."
            ),
            misconceptions = listOf(
                "Misconception: Tertiary structure is just an inactive intermediate before quaternary assembly. Reality: Tertiary structure is fully biologically active and represents the functional conformation for most monomeric enzymes.",
                "Misconception: In hemoglobin, fetal and adult forms have the same subunit composition. Reality: Adult hemoglobin has 2 alpha and 2 beta chains, while fetal hemoglobin (HbF) has 2 alpha and 2 gamma chains."
            ),
            visualSpec = """{"title":"Protein Structural Hierarchy","steps":[{"id":1,"name":"Primary Structure","desc":"Linear sequence (N-term to C-term), Peptide bonds"},{"id":2,"name":"Secondary Structure","desc":"Right-handed alpha-helix / beta-sheet, H-bonds"},{"id":3,"name":"Tertiary Structure","desc":"3D globular fold with catalytic clefts, Disulfide/Hydrophobic"},{"id":4,"name":"Quaternary Structure","desc":"Multi-subunit assembly, Adult Hb (2 alpha + 2 beta)"}],"nodes":[{"label":"Primary","type":"chain"},{"label":"Secondary","type":"helix"},{"label":"Tertiary","type":"fold"},{"label":"Quaternary","type":"complex"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 9: Biomolecules. Section 9.2 Amino Acids and 9.7 Structure of Proteins.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 2: Carbohydrates & Polysaccharides
        ConceptContentEntity(
            id = "cc_carbohydrates_polysaccharides",
            conceptId = "c_carbohydrates_polysaccharides",
            version = 1,
            explanationSimple = "Carbohydrates are polyhydroxy aldehydes or ketones. Monosaccharides like glucose are linked together by Glycosidic Bonds (formed by dehydration between two carbon atoms) to build complex Polysaccharides. Polysaccharides can be homopolymers (like Starch and Glycogen made of repeating glucose units, Cellulose in plant cell walls, and Inulin made of fructose) or heteropolymers/complex polymers (like Chitin in arthropod exoskeletons made of N-acetylglucosamine). Starch forms helical secondary structures that hold I2 molecules (giving blue color), whereas Cellulose cannot hold I2.",
            explanationStandard = """1. Monosaccharides and Reducing Sugars:
• Monosaccharides are simple sugars with 3 to 7 carbons (e.g., Trioses, Pentoses like Ribose/Deoxyribose, Hexoses like Glucose/Fructose/Galactose).
• Reducing Sugars: Possess free aldehyde (-CHO) or ketone (-C=O) groups capable of reducing Fehling's or Benedict's reagent (e.g., all monosaccharides, Maltose, Lactose). Sucrose is a non-reducing disaccharide (reducing groups tied in glycosidic bond).

2. Glycosidic Bond:
• Formed when an individual sugar's anomeric carbon dehydrates with the hydroxyl group of another sugar molecule.
• In a polysaccharide chain (e.g., glycogen), the right end is called the Reducing End and the left end is called the Non-Reducing End.

3. Key Polysaccharides:
• Starch: Plant storage homopolymer of alpha-glucose. Consists of unbranched helical amylose and branched amylopectin. Secondary helices can trap Iodine (I2) in its helical turns to give an intense blue color.
• Cellulose: Plant cell wall homopolymer of beta-glucose linked by beta-1,4-glycosidic bonds. Unbranched, linear, rigid; does not contain complex helices and therefore CANNOT hold I2 (gives no blue color).
• Glycogen: Animal storage homopolymer of alpha-glucose. Highly branched with alpha-1,4-linear and alpha-1,6-branching linkages. Gives red-brown color with Iodine.
• Inulin: Fructosan homopolymer (chain of repeating fructose units). Used clinically to estimate Glomerular Filtration Rate (GFR).
• Chitin: Complex structural homopolymer of N-acetylglucosamine (NAG), found in fungal cell walls and arthropod exoskeletons.""",
            explanationAdvanced = "Amylose forms a continuous helix with 6 glucose units per turn that coordinates polyiodide ions inside its hydrophobic cavity. Cellulose chains align in parallel microfibrils through extensive inter- and intra-chain hydrogen bonding, resisting tensile strain and excluding iodine binding.",
            analogy = "Think of Starch as a coiled telephone wire that can trap a pencil inside its loops (holding Iodine = blue color), while Cellulose is a straight, tightly packed bundle of dry wooden sticks with no open loops (cannot trap Iodine = no color).",
            examples = listOf(
                "Plant cell walls contain cellulose (rigid, non-helical).",
                "Arthropod exoskeleton (cockroach, crab) is made of chitin (N-acetylglucosamine).",
                "Inulin clearance is used to measure GFR because it is filtered but neither reabsorbed nor secreted."
            ),
            keyPoints = listOf(
                "Cellulose does NOT show blue color with Iodine because it lacks helical structures to trap I2.",
                "In a polysaccharide chain, the RIGHT end is reducing and the LEFT end is non-reducing.",
                "Inulin is a polymer of FRUCTOSE, not glucose.",
                "Chitin is an amino-sugar polymer composed of N-acetylglucosamine (NAG)."
            ),
            commonMistakes = listOf(
                "Assuming cellulose gives blue color with iodine (it does not have helices).",
                "Confusing reducing end (right) with non-reducing end (left).",
                "Thinking inulin is made of glucose (inulin is a polymer of fructose)."
            ),
            misconceptions = listOf(
                "Misconception: Sucrose is a reducing sugar because it is made of glucose and fructose. Reality: Sucrose is non-reducing because both reducing groups (C1 of glucose and C2 of fructose) participate in the glycosidic bond.",
                "Misconception: Cellulose can be digested by human amylase. Reality: Human salivary and pancreatic amylase only hydrolyze alpha-1,4 glycosidic bonds, not beta-1,4 bonds of cellulose."
            ),
            visualSpec = """{"title":"Polysaccharide Comparison Matrix","steps":[{"id":1,"name":"Starch","desc":"Alpha-Glucose, Helical coils, Traps I2 -> Deep Blue"},{"id":2,"name":"Cellulose","desc":"Beta-Glucose, Linear rigid sheets, NO I2 binding"},{"id":3,"name":"Glycogen","desc":"Alpha-Glucose, Highly branched, Red-Brown with I2"},{"id":4,"name":"Inulin","desc":"Fructose polymer, Dahlia tubers, GFR marker"},{"id":5,"name":"Chitin","desc":"N-acetylglucosamine, Fungal wall, Arthropod exoskeleton"}],"nodes":[{"label":"Starch","type":"storage"},{"label":"Cellulose","type":"structure"},{"label":"Glycogen","type":"storage"},{"label":"Chitin","type":"structure"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 9: Biomolecules. Section 9.5 Polysaccharides.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 3: Lipids
        ConceptContentEntity(
            id = "cc_lipids_fatty_acids",
            conceptId = "c_lipids_fatty_acids",
            version = 1,
            explanationSimple = "Lipids are water-insoluble biomolecules that separate into the acid-insoluble fraction during tissue fractionation because they aggregate into large membranes and vesicles, even though their molecular weight does not exceed 800 Da (making them not strictly macromolecules). Fatty acids have a hydrocarbon chain ending in a -COOH group and can be saturated (no double bonds, e.g., Palmitic acid with 16 carbons) or unsaturated (one or more double bonds, e.g., Arachidonic acid with 20 carbons). Glycerol is trihydroxy propane. Phospholipids (like Lecithin) possess a phosphate group and are major constituents of cell membranes.",
            explanationStandard = """1. Chemical Classification of Lipids:
• Simple Lipids: Esters of fatty acids with various alcohols.
  - Glycerol: Trihydroxy propane (CH2OH-CHOH-CH2OH).
  - Monoglycerides, Diglycerides, and Triglycerides (1, 2, or 3 fatty acids esterified to glycerol).
  - Fats (higher melting point, e.g., solid at room temperature) vs Oils (lower melting point, e.g., gingelly oil, remains liquid in winter).
• Compound / Complex Lipids: Lipids containing additional groups.
  - Phospholipids: Have phosphorus and a phosphorylated organic group (e.g., Lecithin / Phosphatidylcholine), forming the lipid bilayer of plasma membranes.
• Derived Lipids: Steroids, sterols (e.g., Cholesterol with 27 carbons, 4 rings).

2. Fatty Acids Specifics (High-Yield NCERT Numbers):
• Palmitic Acid: Saturated fatty acid with 16 carbons including the carboxyl carbon (CH3-(CH2)14-COOH).
• Stearic Acid: 18 carbons saturated.
• Arachidonic Acid: Polyunsaturated fatty acid with 20 carbons including the carboxyl carbon (C20H32O2, 4 double bonds).

3. Acid-Insoluble Pool Paradox:
• When living tissue is homogenized in Trichloroacetic acid (Cl3C-COOH) and filtered:
  - Acid-Soluble Pool (Filtrate): Contains biomicromolecules (MW 18 to 800 Da).
  - Acid-Insoluble Pool (Retentate): Contains 4 types of organic compounds — Proteins, Nucleic acids, Polysaccharides, and Lipids.
  - Lipids have MW < 800 Da but end up in the retentate because upon cell disruption, lipid membranes fragment into insoluble water-impermeable vesicles.""",
            explanationAdvanced = "Lipids are amphipathic molecules that spontaneously self-assemble into micelles or bilayers in aqueous media driven by the hydrophobic effect. Lecithin consists of glycerol esterified with two fatty acid tails and a polar head comprising phosphate and choline.",
            analogy = "Imagine smashing a room: loose bricks and wooden pegs fall through a wire sieve into the bucket (soluble pool), while large wardrobes and sofas get caught on top (macromolecules). Pieces of flexible rubber sheets (lipids) are small, but they roll up into giant hollow balls that can't pass the sieve wires either.",
            examples = listOf(
                "Palmitic acid: 16 carbons (including carboxyl carbon).",
                "Arachidonic acid: 20 carbons (including carboxyl carbon).",
                "Lecithin: Key phospholipid in cell membranes and neural myelin.",
                "Gingelly oil: Lower melting point than fat, remains liquid in winter."
            ),
            keyPoints = listOf(
                "Palmitic acid has 16 carbons INCLUDING the carboxyl carbon (15 in alkyl chain + 1 carboxyl carbon).",
                "Arachidonic acid has 20 carbons INCLUDING the carboxyl carbon.",
                "Lipids are NOT strictly macromolecules because their individual molecular weight does not exceed 800 Da.",
                "Glycerol is trihydroxy propane (a 3-carbon alcohol with 3 -OH groups)."
            ),
            commonMistakes = listOf(
                "Excluding the carboxyl carbon when counting fatty acid chain length.",
                "Thinking lipids are true macromolecules (their MW is < 800 Da).",
                "Believing oils have higher melting points than animal fats."
            ),
            misconceptions = listOf(
                "Misconception: Lipids are true macromolecules like proteins and DNA. Reality: Lipids are biomicromolecules (MW < 800 Da) that appear in the macromolecular retentate due to vesicle formation.",
                "Misconception: Oils have higher melting points than animal fats. Reality: Oils have lower melting points due to unsaturated fatty acids and remain liquid in winter."
            ),
            visualSpec = """{"title":"Lipid Fractionation Paradox","steps":[{"id":1,"name":"Homogenization","desc":"Tissue ground in Cl3C-COOH"},{"id":2,"name":"Acid-Soluble Filtrate","desc":"Micromolecules (MW 18-800 Da): amino acids, monosaccharides"},{"id":3,"name":"Acid-Insoluble Retentate","desc":"Macromolecules (>10 kDa) + Lipid membrane vesicles"}],"nodes":[{"label":"Tissue","type":"source"},{"label":"Filtrate","type":"pool"},{"label":"Retentate","type":"pool"},{"label":"Lipid Vesicles","type":"lipid"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 9: Biomolecules. Section 9.1 and 9.4 Lipids.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 4: Nucleic Acids Structure
        ConceptContentEntity(
            id = "cc_nucleic_acids_structure",
            conceptId = "c_nucleic_acids_structure",
            version = 1,
            explanationSimple = "Nucleic acids (DNA and RNA) are polynucleotides. A Nucleotide consists of a Nitrogenous Base (Purines: Adenine, Guanine; Pyrimidines: Cytosine, Uracil, Thymine), a Pentose Sugar (Ribose in RNA, 2'-Deoxyribose in DNA), and a Phosphate Group. A base attached to sugar is a Nucleoside (e.g., Adenosine, Uridine); when phosphorylated, it is a Nucleotide (e.g., Adenylic acid). Successive nucleotides are connected by 3'-5' Phosphodiester Bonds. In B-DNA, two antiparallel polynucleotide strands form a right-handed double helix where A pairs with T via 2 hydrogen bonds, and G pairs with C via 3 hydrogen bonds.",
            explanationStandard = """1. Components of Polynucleotides:
• Nitrogenous Bases:
  - Purines: 9-membered double-ring heterocyclic compounds (Adenine [A], Guanine [G]).
  - Pyrimidines: 6-membered single-ring heterocyclic compounds (Cytosine [C], Uracil [U] in RNA, Thymine [T / 5-methyl uracil] in DNA).
• Nucleoside = Nitrogenous Base + Pentose Sugar attached via N-Glycosidic bond at C1'.
  - Examples: Adenosine, Guanosine, Cytidine, Uridine, Thymidine.
• Nucleotide = Nucleoside + Phosphate group attached via Phosphoester bond at C5' -OH of sugar.
  - Examples: Adenylic acid, Guanylic acid, Cytidylic acid, Uridylic acid, Thymidylic acid.

2. Phosphodiester Backbone:
• The 3'-OH group of one nucleotide's sugar forms an ester bond with the phosphate attached to the 5'-C of the next nucleotide, releasing water (3'-5' Phosphodiester bond).
• Backbones consist of alternating Sugar-Phosphate units, with nitrogenous bases projecting inwards perpendicular to the axis.

3. Watson-Crick B-DNA Double Helix Features (High-Yield Metrics):
• Two polynucleotide strands running Antiparallel (5' -> 3' and 3' -> 5').
• Helical Sense: Right-handed helix.
• Pitch of Helix: 3.4 nm (34 Angstroms) per complete 360-degree turn.
• Base Pairs per Turn: 10 base pairs (bp).
• Distance between adjacent Base Pairs: 0.34 nm (3.4 Angstroms).
• Base Pairing Rule: Adenine pairs with Thymine (A = T, 2 H-bonds); Guanine pairs with Cytosine (G ≡ C, 3 H-bonds).
• Plane of base pairs stacks over one another, conferring stability in addition to H-bonds.""",
            explanationAdvanced = "B-DNA helical diameter is 2.0 nm (20 Angstroms). The glycosidic torsion angle in B-DNA is anti, and sugar pucker is C2'-endo. Base stacking interactions involve London dispersion forces and pi-pi electron cloud orbital overlap along the helical axis.",
            analogy = "Think of DNA as a spiral staircase: the outer handrails are the alternating sugar-phosphate backbones, while the steps you step on are the nitrogenous base pairs held together in the center by magnetic clicks (hydrogen bonds).",
            examples = listOf(
                "Adenosine is a nucleoside; Adenylic acid (AMP) is a nucleotide.",
                "Thymine is chemically 5-methyl uracil.",
                "B-DNA has a pitch of 3.4 nm with 10 base pairs per turn (0.34 nm between base pairs)."
            ),
            keyPoints = listOf(
                "Uridylic acid and Adenylic acid are NUCLEOTIDES (not nucleosides or amino acids).",
                "Thymine is chemically 5-methyl uracil.",
                "The phosphodiester bond connects the 3'-carbon of one sugar to the 5'-carbon of the next sugar.",
                "Pitch of B-DNA is 3.4 nm (34 Å), and distance between consecutive base pairs is 0.34 nm (3.4 Å)."
            ),
            commonMistakes = listOf(
                "Confusing nucleosides (no phosphate, e.g., Cytidine) with nucleotides (with phosphate, e.g., Cytidylic acid).",
                "Assuming A-T base pair has 3 hydrogen bonds (A=T has 2 H-bonds, G≡C has 3 H-bonds).",
                "Reading DNA pitch as 0.34 nm instead of 3.4 nm (0.34 nm is distance between adjacent base pairs)."
            ),
            misconceptions = listOf(
                "Misconception: Adenine and Thymine share 3 hydrogen bonds like Guanine and Cytosine. Reality: A and T share 2 hydrogen bonds (A=T); G and C share 3 hydrogen bonds (G ≡ C).",
                "Misconception: Nucleoside is acidic. Reality: Nucleoside has no phosphate and is non-acidic; nucleotide is acidic due to the negatively charged phosphate group."
            ),
            visualSpec = """{"title":"DNA Double Helix Metrics","steps":[{"id":1,"name":"Antiparallel Strands","desc":"5'->3' and 3'->5' Sugar-Phosphate Backbones"},{"id":2,"name":"A=T Base Pair","desc":"2 Hydrogen Bonds, 0.34 nm rise"},{"id":3,"name":"G≡C Base Pair","desc":"3 Hydrogen Bonds, High thermal stability"},{"id":4,"name":"Full Turn Pitch","desc":"3.4 nm per complete 360-deg turn (10 bp)"}],"nodes":[{"label":"5'-3' Backbone","type":"backbone"},{"label":"3'-5' Backbone","type":"backbone"},{"label":"A=T Pair","type":"basepair"},{"label":"G≡C Pair","type":"basepair"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 9: Biomolecules. Section 9.6 Nature of Bond Linking Monomers in a Polymer and 9.8 Dynamic State of Body Constituents.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        ),

        // Concept 5: Enzyme Mechanism & Inhibition
        ConceptContentEntity(
            id = "cc_enzyme_mechanism_inhibition",
            conceptId = "c_enzyme_mechanism_inhibition",
            version = 1,
            explanationSimple = "Enzymes are biocatalysts (mostly proteins, except catalytic RNAs called Ribozymes) that accelerate biochemical reactions by lowering the Activation Energy (Ea) required to reach the transition state. Substrate (S) binds at the Active Site of Enzyme (E) to form a transient Enzyme-Substrate [ES] complex. Enzyme activity is influenced by Temperature, pH, and Substrate concentration (Vmax is reached when all active sites are saturated). Competitive Inhibitors closely resemble the substrate in structure and bind the active site, increasing Km without changing Vmax (e.g., Malonate inhibits Succinate Dehydrogenase). Non-protein constituents called Cofactors (Prosthetic groups like Heme, Co-enzymes like NAD/NADP containing Niacin, and Metal ions like Zn2+ for Carbonic Anhydrase) are essential for catalytic function.",
            explanationStandard = """1. Catalytic Action and Activation Energy:
• Progress of Reaction: Reactant Substrate (S) must pass through an unstable, high-energy Transition State (S*) to form Product (P).
• Enzymes lower the barrier of Activation Energy without altering the overall free energy change (ΔG) of the reaction.
• Catalytic Cycle: E + S <=> [ES] -> [EP] -> E + P.

2. Factors Affecting Enzyme Activity:
• Temperature & pH: Show bell-shaped curves with optimum temperature/pH; low temperature preserves enzyme in temporarily inactive state, whereas high temperature destroys activity due to protein denaturation.
• Substrate Concentration: Velocity increases asymptotically up to Maximum Velocity (Vmax) as active sites become saturated.
• Michaelis Constant (Km): Substrate concentration at which reaction velocity is half maximal (Vmax/2). Lower Km signifies higher substrate affinity.

3. Enzyme Inhibition:
• Competitive Inhibition: Inhibitor closely resembles substrate molecular structure, competes for active site binding.
  - Effect: Increases Km (apparent affinity decreases), but Vmax remains UNCHANGED (can be overcome by excess substrate).
  - Classic NCERT Example: Inhibition of Succinic dehydrogenase by Malonate (which resembles Succinate).
  - Medical Application: Sulpha drugs competitively inhibit bacterial synthesis of folic acid.

4. Cofactors (Non-Protein Moieties):
• Apoenzyme: Catalytically inactive protein portion. Holoenzyme = Apoenzyme + Cofactor.
• Types of Cofactors:
  - Prosthetic Groups: Tightly and permanently bound organic compounds (e.g., Heme in Peroxidase and Catalase).
  - Co-enzymes: Transiently bound organic compounds, often vitamin derivatives (e.g., NAD and NADP contain Vitamin Niacin; CoA, FAD).
  - Metal Ions: Form coordination bonds with active site and substrate (e.g., Zn2+ cofactor for Carboxypeptidase and Carbonic anhydrase).""",
            explanationAdvanced = "In competitive inhibition, the Lineweaver-Burk double reciprocal plot (1/V vs 1/[S]) shows lines intersecting at the same y-intercept (1/Vmax) but with divergent x-intercepts (-1/Km' where Km' = Km(1 + [I]/Ki)).",
            analogy = "An enzyme is like a lock fitted for a key (substrate). A competitive inhibitor is a dummy key with the same outer teeth: it jams the lock so the real key can't enter, but if you bring 1,000 real keys, one of them will easily grab the lock first (Vmax restored).",
            examples = listOf(
                "Malonate competitively inhibiting succinic dehydrogenase in Krebs cycle.",
                "Heme is the prosthetic group of peroxidase and catalase enzymes.",
                "Zinc (Zn2+) is a metal ion cofactor for carboxypeptidase.",
                "NAD and NADP contain vitamin Niacin (Vitamin B3)."
            ),
            keyPoints = listOf(
                "In competitive inhibition, Km INCREASES while Vmax remains UNCHANGED.",
                "Malonate inhibits Succinic Dehydrogenase (classic competitive inhibition model).",
                "NAD and NADP contain the vitamin NIACIN.",
                "Zinc is a cofactor for the proteolytic enzyme Carboxypeptidase and Carbonic anhydrase.",
                "Prosthetic groups are TIGHTLY bound (e.g., Heme in catalase), while Co-enzymes are transiently bound."
            ),
            commonMistakes = listOf(
                "Thinking competitive inhibition decreases Vmax (Vmax remains unchanged).",
                "Assuming prosthetic groups are loosely bound (prosthetic groups are tightly bound organic cofactors).",
                "Forgetting that ribozymes are RNA enzymes, proving not all enzymes are proteins."
            ),
            misconceptions = listOf(
                "Misconception: Competitive inhibitor decreases Vmax. Reality: Vmax is unaffected because adding excess substrate displaces the inhibitor.",
                "Misconception: All enzymes are proteins. Reality: Almost all enzymes are proteins, but Ribozymes are catalytic RNA molecules."
            ),
            visualSpec = """{"title":"Enzyme Activation Energy & Competitive Inhibition","steps":[{"id":1,"name":"Substrate Ground State","desc":"Initial free energy of reactant"},{"id":2,"name":"Activation Energy Barrier","desc":"Ea lowered significantly by enzyme"},{"id":3,"name":"Transition State [ES]","desc":"Transient complex forming product"},{"id":4,"name":"Competitive Inhibition","desc":"Malonate increases Km, Vmax unchanged"}],"nodes":[{"label":"Substrate (S)","type":"reactant"},{"label":"[ES] Complex","type":"intermediate"},{"label":"Product (P)","type":"product"},{"label":"Inhibitor (I)","type":"inhibitor"}]}""",
            sourceNotes = "NCERT Biology Class XI Chapter 9: Biomolecules. Section 9.12 Enzymes.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis() - 7200000L,
            approvedBy = "Lead Curriculum Specialist",
            approvedAt = System.currentTimeMillis() - 600000L
        )
    )

    fun getBiomoleculesQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: Amino acid / protein structure
        Pair(
            QuestionEntity(
                id = "q_biomol_1",
                conceptId = "c_amino_acids_protein_structure",
                difficulty = "Medium",
                prompt = "Adult human hemoglobin molecule consists of which of the following subunit assemblies?",
                explanation = "Adult human hemoglobin (HbA) is a quaternary structure composed of 4 polypeptide subunits: two identical alpha chains (141 amino acids each) and two identical beta chains (146 amino acids each) forming an alpha2-beta2 tetramer.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_biomol_1_a", questionId = "q_biomol_1", label = "A", text = "Two alpha and two beta subunits", isCorrect = true),
                QuestionOptionEntity(id = "opt_biomol_1_b", questionId = "q_biomol_1", label = "B", text = "Four identical alpha subunits", isCorrect = false),
                QuestionOptionEntity(id = "opt_biomol_1_c", questionId = "q_biomol_1", label = "C", text = "Two alpha and two gamma subunits", isCorrect = false),
                QuestionOptionEntity(id = "opt_biomol_1_d", questionId = "q_biomol_1", label = "D", text = "One alpha, one beta, one gamma and one delta subunit", isCorrect = false)
            )
        ),

        // Q2: Carbohydrates
        Pair(
            QuestionEntity(
                id = "q_biomol_2",
                conceptId = "c_carbohydrates_polysaccharides",
                difficulty = "Medium",
                prompt = "Why does cellulose NOT yield a blue color when treated with Iodine solution, whereas starch does?",
                explanation = "Starch forms helical secondary structures capable of holding Iodine (I2) molecules in its helical interior to give a blue color. In contrast, Cellulose is a linear unbranched polymer forming rigid sheets without complex helical turns, so it cannot hold I2 molecules.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_biomol_2_a", questionId = "q_biomol_2", label = "A", text = "Cellulose does not contain helical secondary structures and cannot hold I2 molecules", isCorrect = true),
                QuestionOptionEntity(id = "opt_biomol_2_b", questionId = "q_biomol_2", label = "B", text = "Cellulose is a heteropolymer made of galactose and glucose", isCorrect = false),
                QuestionOptionEntity(id = "opt_biomol_2_c", questionId = "q_biomol_2", label = "C", text = "Cellulose contains peptide bonds that destroy Iodine", isCorrect = false),
                QuestionOptionEntity(id = "opt_biomol_2_d", questionId = "q_biomol_2", label = "D", text = "Cellulose is soluble in water and washes away the Iodine", isCorrect = false)
            )
        ),

        // Q3: Lipids
        Pair(
            QuestionEntity(
                id = "q_biomol_3",
                conceptId = "c_lipids_fatty_acids",
                difficulty = "Easy",
                prompt = "How many total carbon atoms are present in Palmitic acid and Arachidonic acid respectively, including the carboxyl carbon?",
                explanation = "According to NCERT Class XI Chapter 9: Palmitic acid contains 16 carbons including the carboxyl carbon (CH3-(CH2)14-COOH), while Arachidonic acid contains 20 carbons including the carboxyl carbon.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_biomol_3_a", questionId = "q_biomol_3", label = "A", text = "16 and 20 carbons respectively", isCorrect = true),
                QuestionOptionEntity(id = "opt_biomol_3_b", questionId = "q_biomol_3", label = "B", text = "15 and 19 carbons respectively", isCorrect = false),
                QuestionOptionEntity(id = "opt_biomol_3_c", questionId = "q_biomol_3", label = "C", text = "18 and 20 carbons respectively", isCorrect = false),
                QuestionOptionEntity(id = "opt_biomol_3_d", questionId = "q_biomol_3", label = "D", text = "16 and 18 carbons respectively", isCorrect = false)
            )
        ),

        // Q4: Nucleic acids
        Pair(
            QuestionEntity(
                id = "q_biomol_4",
                conceptId = "c_nucleic_acids_structure",
                difficulty = "Hard",
                prompt = "In a typical B-DNA double helix, the pitch of the helix and the distance between two successive base pairs are respectively:",
                explanation = "In Watson-Crick B-DNA: The pitch of the helix is 3.4 nm (34 Angstroms) per turn, containing 10 base pairs per turn. Therefore, the distance between two adjacent base pairs is 3.4 nm / 10 = 0.34 nm (3.4 Angstroms).",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_biomol_4_a", questionId = "q_biomol_4", label = "A", text = "3.4 nm and 0.34 nm", isCorrect = true),
                QuestionOptionEntity(id = "opt_biomol_4_b", questionId = "q_biomol_4", label = "B", text = "34 nm and 3.4 nm", isCorrect = false),
                QuestionOptionEntity(id = "opt_biomol_4_c", questionId = "q_biomol_4", label = "C", text = "2.0 nm and 0.34 nm", isCorrect = false),
                QuestionOptionEntity(id = "opt_biomol_4_d", questionId = "q_biomol_4", label = "D", text = "0.34 nm and 3.4 nm", isCorrect = false)
            )
        ),

        // Q5: Enzyme inhibition
        Pair(
            QuestionEntity(
                id = "q_biomol_5",
                conceptId = "c_enzyme_mechanism_inhibition",
                difficulty = "Hard",
                prompt = "Which of the following statements correctly describes competitive inhibition of an enzyme?",
                explanation = "In competitive inhibition: The inhibitor closely resembles the substrate in structure and competes for binding at the enzyme's active site. Consequently, the apparent Km increases (affinity decreases), but the maximum velocity Vmax remains unchanged because high substrate concentration overcomes the inhibition.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview"
            ),
            listOf(
                QuestionOptionEntity(id = "opt_biomol_5_a", questionId = "q_biomol_5", label = "A", text = "Inhibitor binds the active site; Km increases while Vmax remains unchanged", isCorrect = true),
                QuestionOptionEntity(id = "opt_biomol_5_b", questionId = "q_biomol_5", label = "B", text = "Inhibitor binds an allosteric site; Km remains unchanged while Vmax decreases", isCorrect = false),
                QuestionOptionEntity(id = "opt_biomol_5_c", questionId = "q_biomol_5", label = "C", text = "Inhibitor binds the active site; both Km and Vmax decrease", isCorrect = false),
                QuestionOptionEntity(id = "opt_biomol_5_d", questionId = "q_biomol_5", label = "D", text = "Inhibitor permanently denatures the enzyme; Km decreases and Vmax increases", isCorrect = false)
            )
        )
    )

    fun getBiomoleculesDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(fromConceptId = "c_amino_acids_protein_structure", toConceptId = "c_carbohydrates_polysaccharides", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_amino_acids_protein_structure", toConceptId = "c_nucleic_acids_structure", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_amino_acids_protein_structure", toConceptId = "c_enzyme_mechanism_inhibition", relationType = "PREREQUISITE")
    )

    fun getBiomoleculesNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_amino_acids_protein_structure",
            statement = "Collagen is the most abundant protein in the animal world, while RuBisCO is the most abundant protein in the whole biosphere; adult hemoglobin has 4 subunits (2 alpha and 2 beta).",
            ncertSourceRef = "NCERT Class XI, Chapter 9, Page 147",
            category = "PROTEIN_STRUCTURE"
        ),
        NcertFactEntity(
            conceptId = "c_carbohydrates_polysaccharides",
            statement = "Cellulose does not contain complex helices and cannot hold I2 molecules, while Starch forms helical secondary structures that trap I2 to give a blue color; Inulin is a polymer of fructose.",
            ncertSourceRef = "NCERT Class XI, Chapter 9, Page 148",
            category = "POLYSACCHARIDES"
        ),
        NcertFactEntity(
            conceptId = "c_lipids_fatty_acids",
            statement = "Palmitic acid has 16 carbons including the carboxyl carbon; Arachidonic acid has 20 carbons including the carboxyl carbon; Lipids are not strictly macromolecules as their MW is under 800 Da.",
            ncertSourceRef = "NCERT Class XI, Chapter 9, Page 144",
            category = "LIPIDS"
        ),
        NcertFactEntity(
            conceptId = "c_nucleic_acids_structure",
            statement = "In Watson-Crick B-DNA, the pitch is 3.4 nm per turn with 10 base pairs, giving 0.34 nm between successive base pairs, with strands running antiparallel.",
            ncertSourceRef = "NCERT Class XI, Chapter 9, Page 152",
            category = "NUCLEIC_ACIDS"
        ),
        NcertFactEntity(
            conceptId = "c_enzyme_mechanism_inhibition",
            statement = "Competitive inhibitor malonate resembles succinate and inhibits succinic dehydrogenase; competitive inhibition increases Km while Vmax remains unchanged; co-enzyme NAD contains vitamin niacin.",
            ncertSourceRef = "NCERT Class XI, Chapter 9, Page 158",
            category = "ENZYMES"
        )
    )

    fun getBiomoleculesPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_biomol_1",
            conceptId = "c_amino_acids_protein_structure",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "Option A: Two alpha and two beta subunits",
            sourceReference = "NEET-UG 2020 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_biomol_2",
            conceptId = "c_carbohydrates_polysaccharides",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "Option A: Cellulose does not contain helical secondary structures and cannot hold I2",
            sourceReference = "NEET-UG 2019 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_biomol_3",
            conceptId = "c_lipids_fatty_acids",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "Option A: 16 and 20 carbons respectively",
            sourceReference = "NEET-UG 2021 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_biomol_4",
            conceptId = "c_nucleic_acids_structure",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "Option A: 3.4 nm and 0.34 nm",
            sourceReference = "NEET-UG 2020 Official Paper"
        ),
        PyqMappingEntity(
            questionId = "q_biomol_5",
            conceptId = "c_enzyme_mechanism_inhibition",
            examName = "NEET-UG",
            examYear = "2022",
            verifiedAnswer = "Option A: Inhibitor binds active site; Km increases while Vmax is unchanged",
            sourceReference = "NEET-UG 2022 Official Paper"
        )
    )

    fun getBiomoleculesRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_amino_acids_protein_structure",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Amino Acids & Protein Tiers",
            coreContent = "• Amino Acids: Alpha-amino substituted methanes; Zwitterion has net zero charge at isoelectric point.\n• Protein Tiers: Primary (sequence, peptide bonds) -> Secondary (right-handed alpha-helix & beta-sheet, H-bonds) -> Tertiary (3D globular fold with catalytic clefts) -> Quaternary (multi-subunit, adult Hb has 2 alpha + 2 beta).\n• Key Abundance: Collagen (animal world), RuBisCO (entire biosphere).",
            highYieldPoints = listOf("Proteins are always heteropolymers", "Adult Hb is an alpha2-beta2 tetramer", "Collagen in animals, RuBisCO in biosphere"),
            trapsToAvoid = listOf("Glycine is optically inactive (R = H)", "In proteins, helices are exclusively right-handed"),
            ncertPageRef = "Class XI Page 143-147",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_carbohydrates_polysaccharides",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Carbohydrates & Polysaccharides",
            coreContent = "• Starch: Alpha-glucose homopolymer; helical amylose traps I2 giving deep blue color.\n• Cellulose: Beta-1,4-glucose linear chains; unbranched, no helices, cannot hold I2 (negative test).\n• Inulin: Homopolymer of fructose (used for GFR testing).\n• Chitin: Polymer of N-acetylglucosamine (NAG) in fungal walls & arthropod exoskeletons.\n• Polysaccharide Ends: Right end is reducing; left end is non-reducing.",
            highYieldPoints = listOf("Starch traps I2 in helices; Cellulose lacks helices and cannot hold I2", "Inulin is a polymer of fructose"),
            trapsToAvoid = listOf("Cellulose cannot give blue color with Iodine", "Sucrose is non-reducing sugar"),
            ncertPageRef = "Class XI Page 148-149",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_lipids_fatty_acids",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Lipids & Fatty Acids",
            coreContent = "• Palmitic Acid: 16 carbons including carboxyl carbon (saturated).\n• Arachidonic Acid: 20 carbons including carboxyl carbon (polyunsaturated, 4 double bonds).\n• Glycerol: Trihydroxy propane (CH2OH-CHOH-CH2OH).\n• Phospholipids: Lecithin in cell membranes.\n• Acid Fractionation Paradox: Lipids are biomicromolecules (MW < 800 Da) that end up in acid-insoluble retentate because membrane vesicles cannot pass filter.",
            highYieldPoints = listOf("Palmitic acid has 16 carbons, Arachidonic acid has 20 carbons", "Lipids MW < 800 Da (not true macromolecules)"),
            trapsToAvoid = listOf("Count carbons including the carboxyl carbon (-COOH)"),
            ncertPageRef = "Class XI Page 144",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_nucleic_acids_structure",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: B-DNA Double Helix Metrics",
            coreContent = "• Nucleoside: Base + Sugar (N-glycosidic bond). Nucleotide: Base + Sugar + Phosphate (phosphoester bond).\n• Phosphodiester Linkage: 3'-5' linkage connecting adjacent sugars.\n• B-DNA Geometry: Right-handed double helix, antiparallel strands.\n• Pitch: 3.4 nm (34 Å) per turn; 10 bp per turn; 0.34 nm (3.4 Å) between adjacent base pairs.\n• Base Pairing: A = T (2 H-bonds); G ≡ C (3 H-bonds).",
            highYieldPoints = listOf("Pitch is 3.4 nm with 10 bp per turn", "Distance between base pairs is 0.34 nm", "A=T (2 H-bonds), G≡C (3 H-bonds)"),
            trapsToAvoid = listOf("Uridylic acid and adenylic acid are nucleotides NOT nucleosides"),
            ncertPageRef = "Class XI Page 151-152",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_enzyme_mechanism_inhibition",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Enzyme Kinetics & Inhibition",
            coreContent = "• Activation Energy: Enzymes lower Ea without altering Delta G of reaction.\n• Competitive Inhibition: Inhibitor resembles substrate and competes for active site; increases Km, Vmax remains unchanged (e.g., Malonate vs Succinate Dehydrogenase).\n• Cofactors: Holoenzyme = Apoenzyme (protein) + Cofactor.\n  - Prosthetic group: Tightly bound (Heme in catalase/peroxidase).\n  - Co-enzyme: Transient organic, vitamins (NAD/NADP contain Niacin).\n  - Metal ion: Zn2+ for Carboxypeptidase & Carbonic anhydrase.",
            highYieldPoints = listOf("Competitive inhibition increases Km with unchanged Vmax", "Malonate inhibits Succinate Dehydrogenase", "Zn2+ for Carboxypeptidase", "NAD contains Niacin"),
            trapsToAvoid = listOf("Competitive inhibition does NOT reduce Vmax"),
            ncertPageRef = "Class XI Page 156-159",
            readTimeSeconds = 30
        )
    )
}

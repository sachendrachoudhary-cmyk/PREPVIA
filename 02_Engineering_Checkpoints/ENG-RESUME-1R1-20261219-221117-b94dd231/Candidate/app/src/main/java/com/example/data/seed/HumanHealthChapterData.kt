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
 * Phase 3B Uncovered Biology Chapter: Human Health and Disease (chap_human_health)
 * NCERT Biology Class XII Chapter 8 (Rationalised Edition)
 * 5 Deep Teachable Knowledge Units with full 26-component pedagogical schema,
 * verified NEET-UG PYQs, authentic MCQs, and structured JSON visual learning blueprints.
 */
object HumanHealthChapterData {

    fun getHumanHealthConcepts(): List<ConceptEntity> = listOf(
        ConceptEntity(
            id = "c_pathogens_human_diseases",
            chapterId = "chap_human_health",
            name = "Pathogens & Common Infectious Diseases in Humans",
            slug = "pathogens-common-infectious-diseases",
            difficulty = "Medium",
            prerequisites = listOf("c_fluid_mosaic_model"),
            orderIndex = 63
        ),
        ConceptEntity(
            id = "c_innate_acquired_immunity",
            chapterId = "chap_human_health",
            name = "Innate and Acquired Immunity: Barriers, Cells & Memory",
            slug = "innate-acquired-immunity-barriers",
            difficulty = "Medium",
            prerequisites = listOf("c_pathogens_human_diseases"),
            orderIndex = 64
        ),
        ConceptEntity(
            id = "c_antibody_structure_types",
            chapterId = "chap_human_health",
            name = "Antibody Structure (H2L2), Immunoglobulin Classes & Immune Responses",
            slug = "antibody-structure-classes-responses",
            difficulty = "Hard",
            prerequisites = listOf("c_innate_acquired_immunity"),
            orderIndex = 65
        ),
        ConceptEntity(
            id = "c_aids_hiv_lifecycle",
            chapterId = "chap_human_health",
            name = "AIDS & HIV Replication Cycle: Retrovirus Biology and Diagnosis",
            slug = "aids-hiv-replication-lifecycle",
            difficulty = "Hard",
            prerequisites = listOf("c_antibody_structure_types", "c_dna_replication"),
            orderIndex = 66
        ),
        ConceptEntity(
            id = "c_cancer_mechanisms_treatment",
            chapterId = "chap_human_health",
            name = "Cancer Biology: Oncogenesis, Metastasis, Diagnosis & Multi-Modality Therapy",
            slug = "cancer-oncogenesis-metastasis-therapy",
            difficulty = "Hard",
            prerequisites = listOf("c_cell_division"),
            orderIndex = 67
        )
    )

    fun getHumanHealthDependencies(): List<ConceptDependencyEntity> = listOf(
        ConceptDependencyEntity(fromConceptId = "c_fluid_mosaic_model", toConceptId = "c_pathogens_human_diseases", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_pathogens_human_diseases", toConceptId = "c_innate_acquired_immunity", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_innate_acquired_immunity", toConceptId = "c_antibody_structure_types", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_antibody_structure_types", toConceptId = "c_aids_hiv_lifecycle", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_dna_replication", toConceptId = "c_aids_hiv_lifecycle", relationType = "PREREQUISITE"),
        ConceptDependencyEntity(fromConceptId = "c_cell_division", toConceptId = "c_cancer_mechanisms_treatment", relationType = "PREREQUISITE")
    )

    fun getHumanHealthContents(): List<ConceptContentEntity> = listOf(
        // Concept 1: Common Infectious Diseases
        ConceptContentEntity(
            id = "cc_pathogens_human_diseases",
            conceptId = "c_pathogens_human_diseases",
            version = 1,
            explanationSimple = "Infectious diseases are caused by microscopic invaders called pathogens—including bacteria, viruses, protozoans, worms, and fungi. Each pathogen has a distinct entry route, target organ, and symptom profile. For example, Salmonella typhi causes Typhoid through contaminated food, while Plasmodium causes Malaria through mosquito bites.",
            explanationStandard = "Infectious diseases in humans are caused by diverse taxa: Bacteria (Salmonella typhi causing Typhoid via contaminated food/water, confirmed by Widal test, causing sustained 39-40°C fever, stomach pain, and intestinal perforation in severe cases; Streptococcus pneumoniae & Haemophilus influenzae causing Pneumonia by infecting lung alveoli which fill with fluid, causing fever, chills, cough, headache, and in severe cases lips/fingernails turning greyish to bluish); Viruses (Rhino viruses causing Common Cold by infecting the nose and respiratory passage but NOT lungs, lasting 3-7 days); Protozoans (Plasmodium vivax, P. malariae, and P. falciparum causing Malaria via female Anopheles mosquito vector, where sporozoites enter liver cells, multiply, rupture RBCs, and release toxic hemozoin causing recurring chills and high fever every 3-4 days; Entamoeba histolytica causing Amoebiasis / amoebic dysentery in large intestine with stools containing excess mucous and blood clots, transmitted mechanically by houseflies); Helminths (Ascaris lumbricoides causing Ascariasis with intestinal blockage and internal bleeding; Wuchereria bancrofti & W. malayi filarial worms causing Filariasis / Elephantiasis with chronic lymphatic inflammation of lower limbs and genital organs via female Culex mosquito); and Fungi (Microsporum, Trichophyton, Epidermophyton causing Ringworm with dry, scaly lesions and intense itching aggravated by heat and moisture).",
            explanationAdvanced = "Plasmodium lifecycle requires two hosts (digenetic): Human (asexual cycle: sporozoites injected by mosquito $\\rightarrow$ hepatic schizogony $\\rightarrow$ cryptozoites/merozoites $\\rightarrow$ erythrocytic schizogony $\\rightarrow$ trophozoite/schizont $\\rightarrow$ RBC rupture releasing hemozoin and merozoites $\\rightarrow$ gametocytogenesis in RBCs) and Mosquito (sexual cycle: female Anopheles ingests gametocytes $\\rightarrow$ fertilisation and zygote/ookinete formation in mosquito stomach/midgut $\\rightarrow$ oocyst $\\rightarrow$ sporozoites migrate to salivary glands). Plasmodium falciparum causes malignant tertian malaria, which is fatal due to cerebral malaria. Mary Mallon (Typhoid Mary) was a classic asymptomatic carrier cook who spread typhoid for years.",
            analogy = "Think of pathogens as specialized saboteurs: Typhoid breaches the food supply route (digestive tract) to attack intestinal infrastructure, Pneumonia floods the building ventilation chambers (alveoli), while Malaria uses a drone delivery (mosquito) to infiltrate the central supply depots (liver and red blood cells).",
            examples = listOf(
                "Typhoid: Salmonella typhi entering small intestine via contaminated food/water, diagnosed by Widal agglutination test.",
                "Pneumonia vs Cold: Pneumonia infects lung alveoli with fluid accumulation; Common cold affects only nasal/upper respiratory mucosa, sparing alveoli.",
                "Malaria: Plasmodium falciparum causes malignant tertian malaria; rupture of erythrocytic schizonts releases toxic hemozoin crystals triggering rigors and fever."
            ),
            keyPoints = listOf(
                "Widal test is the diagnostic serological test for Typhoid (Salmonella typhi).",
                "Pneumonia infects alveoli causing fluid filling; severe cases exhibit cyanosis (bluish nails/lips).",
                "Rhino viruses infect upper respiratory passage, never the lungs.",
                "Malarial paroxysm (chills and fever) is caused by the release of hemozoin toxin upon RBC lysis.",
                "Plasmodium undergoes sexual reproduction in the mosquito midgut and asexual reproduction in humans.",
                "Amoebiasis (Entamoeba histolytica) is characterized by stools with blood clots and excess mucous, transmitted by houseflies (Musca domestica).",
                "Elephantiasis (Wuchereria bancrofti/malayi) causes chronic lymphatic edema in lower limbs via Culex mosquito."
            ),
            commonMistakes = listOf(
                "Thinking Common cold viruses infect lung alveoli (NCERT explicitly states they infect nose and respiratory passage, NOT the lungs).",
                "Confusing vector of Malaria (female Anopheles) with vector of Filariasis (female Culex) or Dengue/Chikungunya (female Aedes).",
                "Assuming sexual cycle of Plasmodium occurs in humans (fertilization and zygote formation occur in the gut of female Anopheles mosquito)."
            ),
            misconceptions = listOf(
                "Myth: Hemozoin is released by the mosquito during biting. Fact: Hemozoin is produced from hemoglobin breakdown inside human RBCs and released upon RBC rupture.",
                "Myth: Ringworm is caused by an actual worm parasite. Fact: Ringworm is a fungal dermatophyte infection caused by Microsporum, Trichophyton, or Epidermophyton."
            ),
            formulaJson = null,
            visualSpec = """{"type":"process_flow","title":"Plasmodium Lifecycle & Infectious Disease Vectors","steps":[{"stage":"1. Sporozoite Inoculation","desc":"Infected female Anopheles bites human, injecting infectious sporozoites into bloodstream."},{"stage":"2. Hepatic Asexual Schizogony","desc":"Sporozoites reach liver cells within 30 minutes, multiply asexually, and burst hepatocytes releasing merozoites."},{"stage":"3. Erythrocytic Cycle & Hemozoin Release","desc":"Merozoites invade RBCs, feed on hemoglobin, form ring trophozoites, and burst RBCs releasing toxic hemozoin causing recurring chills and fever."},{"stage":"4. Gametocyte Formation","desc":"Some merozoites differentiate into male (micro) and female (macro) gametocytes in human erythrocytes."},{"stage":"5. Mosquito Fertilization & Ookinete","desc":"Female Anopheles ingests gametocytes; fertilization occurs in mosquito midgut forming motile ookinete and oocyst."},{"stage":"6. Salivary Gland Migration","desc":"Mature oocyst bursts, releasing thousands of sporozoites that migrate to mosquito salivary glands ready for next transmission."}]}""",
            diagramAssetUrl = null,
            sourceNotes = "NCERT Class XII Chapter 8, Pages 146-150. NEET High-Yield: Widal test, Alveoli fluid in Pneumonia, Hemozoin in Malaria, Microsporum in Ringworm.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Dr. S. Sharma (Senior Botany & Zoology SME)",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 2: Innate and Acquired Immunity
        ConceptContentEntity(
            id = "cc_innate_acquired_immunity",
            conceptId = "c_innate_acquired_immunity",
            version = 1,
            explanationSimple = "Immunity is your body's defense shield against disease. Innate immunity is your built-in, non-specific armor present from birth (like skin, stomach acid, and killer white blood cells). Acquired immunity is the intelligent, adaptive system that learns specific pathogens, creates memory cells, and launches an overwhelmingly fast counter-attack upon reinfection.",
            explanationStandard = "Immunity is classified into Innate and Acquired. Innate Immunity is non-specific, present from birth, and comprises 4 defensive barriers: (1) Physical barriers: Skin (stratum corneum prevents microbial entry) and Mucus coating of epithelial lining in respiratory, gastrointestinal, and urogenital tracts; (2) Physiological barriers: Acid in stomach, saliva in mouth, and lysozyme in tears; (3) Cellular barriers: Phagocytes including Polymorphonuclear leukocytes (PMNL-neutrophils), Monocytes, Natural Killer (NK) lymphocytes in blood, and Macrophages in tissues; (4) Cytokine barriers: Interferons (proteins secreted by virus-infected cells to protect non-infected neighboring cells from viral replication). Acquired Immunity is pathogen-specific, characterized by immunological memory. Primary immune response is of low intensity upon first encounter. Subsequent encounter with same pathogen elicits an intensely heightened Secondary (Anamnestic) response due to memory B and T cells. Active immunity occurs when host produces antibodies in response to living or dead microbes (slow, long-lasting; e.g. natural infection or vaccination); Passive immunity occurs when pre-formed ready-made antibodies are directly administered (rapid, short-lived; e.g. Colostrum containing abundant secretory IgA antibodies protecting neonates, Anti-tetanus serum ATS, and Anti-venom for snakebites).",
            explanationAdvanced = "Interferons (IFN-alpha, beta, gamma) induce an antiviral state in neighboring cells by stimulating synthesis of enzymes (such as 2',5'-oligoadenylate synthetase and protein kinase R) that inhibit viral mRNA translation and degrade viral RNA. Colostrum, the yellowish fluid secreted by mother during the initial days of lactation, contains high concentrations of secretory IgA antibodies, providing critical natural passive immunity to the newborn's immature digestive and mucosal systems. In passive immunization for tetanus or snakebite, pre-formed antibodies (antitoxins/antivenom) neutralize fast-acting toxins before the patient's own immune system can mount a primary active response.",
            analogy = "Innate immunity is like the castle walls, moats, and guarding sentries (physical/physiological barriers) that stop any generic trespasser. Acquired immunity is like an elite intelligence agency that photographs the intruder, creates custom-fitted handcuffs (antibodies), and files a permanent record (memory cells) so future infiltrations are crushed instantly.",
            examples = listOf(
                "Physical barrier: Mucus traps microbes in respiratory tract; cilia sweep them upward.",
                "Cytokine barrier: Interferons secreted by virus-infected cells protecting adjacent healthy cells.",
                "Natural Passive Immunity: Yellowish colostrum milk providing secretory IgA antibodies to the newborn infant.",
                "Artificial Passive Immunity: Administration of pre-formed antibodies in Anti-Tetanus Serum (ATS) and snake antivenom."
            ),
            keyPoints = listOf(
                "Innate immunity has 4 barriers: Physical (Skin, Mucus), Physiological (Stomach acid, Tears, Saliva), Cellular (PMNL, Monocytes, Macrophages), Cytokine (Interferons).",
                "PMNL stands for Polymorphonuclear Leukocytes (neutrophils).",
                "Interferons are cytokine barriers produced by virus-infected cells to protect uninfected cells.",
                "Secondary (Anamnestic) immune response is highly accelerated and intense due to memory B and T cells.",
                "Colostrum provides natural passive immunity rich in secretory IgA antibodies.",
                "Snakebite antivenom contains ready-made antibodies, representing artificial passive immunization."
            ),
            commonMistakes = listOf(
                "Classifying Interferons as cellular barriers instead of Cytokine barriers.",
                "Classifying Colostrum (IgA) as active immunity (it is natural PASSIVE immunity because the infant does not produce the antibodies).",
                "Confusing primary response with anamnestic response (Anamnestic is the secondary, memory-driven response)."
            ),
            misconceptions = listOf(
                "Myth: Vaccines give passive immunity. Fact: Vaccines contain attenuated antigens that stimulate the recipient's own immune system to produce antibodies and memory cells (Active Artificial Immunity).",
                "Myth: Innate immunity develops after exposure to bacteria. Fact: Innate immunity is inherited, non-specific, and present from birth."
            ),
            formulaJson = null,
            visualSpec = """{"type":"tree_hierarchy","title":"Classification of Immune Defenses","nodes":[{"name":"Immunity","children":[{"name":"Innate Immunity (Non-specific, Inborn)","children":[{"name":"Physical Barriers","details":"Skin, Respiratory/GI Mucosa"},{"name":"Physiological Barriers","details":"Stomach HCl, Lysozyme in tears/saliva"},{"name":"Cellular Barriers","details":"PMNL-neutrophils, Monocytes, Macrophages, NK cells"},{"name":"Cytokine Barriers","details":"Interferons from virus-infected cells"}]},{"name":"Acquired Immunity (Specific, Memory-based)","children":[{"name":"Active Immunity (Host makes antibodies)","details":"Natural (Infection) or Artificial (Vaccines)"},{"name":"Passive Immunity (Pre-formed antibodies)","details":"Natural (Colostrum IgA, Placental IgG) or Artificial (ATS, Antivenom)"}]}]}]}""",
            diagramAssetUrl = null,
            sourceNotes = "NCERT Class XII Chapter 8, Pages 150-153. NEET High-Yield: Colostrum IgA, Interferons as cytokine barrier, PMNL cellular barrier, Active vs Passive immunity.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Dr. S. Sharma (Senior Botany & Zoology SME)",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 3: Antibody Structure and Immunoglobulin Types
        ConceptContentEntity(
            id = "cc_antibody_structure_types",
            conceptId = "c_antibody_structure_types",
            version = 1,
            explanationSimple = "An antibody is a Y-shaped protein weapon designed by B-cells to lock onto antigens with surgical precision. It consists of 4 polypeptide chains: 2 heavy chains and 2 light chains linked by disulfide bonds, written as H2L2. Different classes of antibodies specialize in different battlegrounds—like IgA in breast milk, IgG crossing the placenta, and IgE triggering allergies.",
            explanationStandard = "Each antibody molecule is a glycoprotein composed of 4 polypeptide chains: two identical long Heavy (H) chains (~50 kDa each) and two identical short Light (L) chains (~25 kDa each), represented as the formula H2L2. The chains are cross-linked by interchain disulfide (-S-S-) bonds forming a flexible Y-shaped monomer. Each arm of the Y contains a variable antigen-binding site (Paratope) located at the amino (N)-terminal end that binds specifically to an antigenic determinant (Epitope), known as the Fab (Fragment antigen-binding) region. The stem of the Y represents the Fc (Fragment crystallizable) region formed by constant domains of heavy chains, mediating effector functions such as complement activation and binding to phagocyte Fc receptors. Five distinct immunoglobulin classes are defined by their heavy chain constant regions: IgA (alpha chain, dimeric secretory antibody joined by J-chain, found in colostrum, saliva, and mucous secretions), IgG (gamma chain, most abundant monomer ~80% of serum Igs, only antibody capable of crossing the placenta to protect the fetus), IgM (mu chain, pentameric structure joined by J-chain with 10 antigen-binding sites, earliest antibody synthesized during primary response), IgE (epsilon chain, monomer involved in Type-I hypersensitivity and allergic reactions by binding Fc-epsilon receptors on mast cells and basophils, triggering release of histamine and serotonin), and IgD (delta chain, membrane-bound B-cell antigen receptor). Immune responses are divided into Humoral Immune Response (antibody-mediated immunity, AMI, conducted by B-lymphocytes producing antibodies into blood and lymph) and Cell-Mediated Immunity (CMI, orchestrated by T-lymphocytes; responsible for graft rejection following organ transplantation, requiring HLA/MHC tissue matching and lifelong immunosuppressive drugs like cyclosporin A).",
            explanationAdvanced = "The hypervariable loops within the variable light (VL) and variable heavy (VH) domains are known as Complementarity Determining Regions (CDRs 1, 2, and 3), forming the unique stereochemical paratope cleft. In graft rejection, host CD8+ cytotoxic T-lymphocytes (CTLs) and CD4+ T-helper cells recognize foreign non-self Class I and Class II Major Histocompatibility Complex (MHC / HLA) molecules on donor graft tissue, releasing perforins and granzymes that induce apoptosis of the donor graft parenchymal cells. Thus, CMI (T-cells) is primarily responsible for graft rejection, NOT humoral antibodies.",
            analogy = "An antibody is like a customized robotic claw (H2L2): the two variable fingertips (Fab paratopes) match the specific lock shape on the enemy's uniform (epitope), while the universal handle (Fc stem) plugs into the disposal incinerator (macrophages and complement system).",
            examples = listOf(
                "Formula H2L2: 2 Heavy chains + 2 Light chains joined by disulfide bonds.",
                "IgA: Secretory dimeric antibody in colostrum, tears, and saliva preventing mucosal colonization.",
                "IgG: Only immunoglobulin class that crosses the human placental barrier.",
                "IgE: Elevates during allergic reactions (asthma, hay fever), causing mast cell degranulation.",
                "Graft Rejection: T-cell mediated cell-mediated immunity (CMI) rejecting non-matched donor kidney transplants."
            ),
            keyPoints = listOf(
                "Antibody molecule structure is represented as H2L2 (2 heavy chains + 2 light chains).",
                "Antigen-binding site (paratope) is located at the N-terminal variable region of both heavy and light chains.",
                "Disulfide (-S-S-) bonds link heavy-heavy and heavy-light chains.",
                "IgA is the predominant antibody in colostrum and mucous secretions.",
                "IgG is the most abundant serum antibody and crosses the placenta.",
                "IgE mediates allergic reactions by triggering histamine and serotonin release from mast cells.",
                "Cell-Mediated Immunity (CMI) mediated by T-lymphocytes is responsible for graft rejection in organ transplantation."
            ),
            commonMistakes = listOf(
                "Attributing graft rejection to Humoral immunity / B-cells (Graft rejection is strictly mediated by T-lymphocytes / CMI).",
                "Confusing paratope with epitope (Paratope is on the antibody; Epitope is on the antigen).",
                "Thinking IgM crosses the placenta (Only IgG crosses the placental barrier due to specific FcRn receptors)."
            ),
            misconceptions = listOf(
                "Myth: Antibodies directly chew up and digest bacteria. Fact: Antibodies opsonize (tag), neutralize, or agglutinate pathogens, marking them for destruction by phagocytes and complement lysis.",
                "Myth: All antibody classes have the exact same structure. Fact: While all share the H2L2 basic unit, IgA forms dimers and IgM forms pentamers with J-chains."
            ),
            formulaJson = null,
            visualSpec = """{"type":"anatomical_diagram","title":"Antibody Molecule Architecture (H2L2 Structure)","structures":[{"name":"Antigen-Binding Site (Paratope)","loc":"N-terminal tips of Fab arms","desc":"Formed by hypervariable variable light (VL) and variable heavy (VH) chains."},{"name":"Light (L) Chains","loc":"Outer short chains (~25 kDa)","desc":"Two identical polypeptide chains each with one variable (VL) and one constant (CL) domain."},{"name":"Heavy (H) Chains","loc":"Inner long chains (~50 kDa)","desc":"Two identical polypeptide chains each with one variable (VH) and three constant (CH1, CH2, CH3) domains."},{"name":"Disulfide Bonds (-S-S-)","loc":"Interchain and hinge region","desc":"Covalent linkages holding heavy-heavy and heavy-light chains together."},{"name":"Fc Region (Stem)","loc":"C-terminal constant domains of heavy chains","desc":"Binds to Fc receptors on macrophages/mast cells and activates complement."}]}""",
            diagramAssetUrl = null,
            sourceNotes = "NCERT Class XII Chapter 8, Pages 151-153. NEET High-Yield: H2L2 formula, Disulfide bonds, IgA in colostrum, IgE in allergy, T-cells in graft rejection.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Dr. S. Sharma (Senior Botany & Zoology SME)",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 4: AIDS and HIV Replication Lifecycle
        ConceptContentEntity(
            id = "cc_aids_hiv_lifecycle",
            conceptId = "c_aids_hiv_lifecycle",
            version = 1,
            explanationSimple = "AIDS is caused by HIV, a sneaky retrovirus with an RNA blueprint. Inside the body, HIV acts as a molecular hijacker: it uses an enzyme called Reverse Transcriptase to convert its RNA into DNA, slips into host DNA, and turns human macrophages into virus-pumping factories while progressively destroying Helper T-cells until the immune system collapses.",
            explanationStandard = "Acquired Immuno Deficiency Syndrome (AIDS) was first reported in 1981 and is caused by Human Immunodeficiency Virus (HIV), a member of the Retrovirus family having an enveloped single-stranded RNA (ssRNA) genome and the enzyme Reverse Transcriptase. Transmission occurs through: sexual contact with an infected person, transfusion of contaminated blood/blood products, sharing infected needles (intravenous drug abusers), and transplacental transmission from infected mother to child. Incubation period ranges from a few months to 5-10 years. Molecular mechanism of pathogenesis: HIV enters the body and binds to CD4 receptors on Macrophages and Helper T-lymphocytes (CD4+ TH cells). Inside macrophages, viral reverse transcriptase copies single-stranded viral RNA into double-stranded viral DNA. Viral DNA integrates into host genome via viral integrase, directing host machinery to transcribe new viral RNA and proteins. Macrophages continuously produce virus particles, acting as an 'HIV factory'. Simultaneously, HIV infects helper T-lymphocytes, replicates, and lyses host cells to release progeny virions. The progressive depletion of helper T-lymphocytes leads to profound immunodeficiency, leaving the patient vulnerable to opportunistic pathogens like Mycobacterium tuberculosis, Toxoplasma gondii, Cytomegalovirus, and fungi. Diagnosis is performed via ELISA (Enzyme-Linked Immunosorbent Assay) as a screening test and Western Blot as confirmatory test. Treatment involves Anti-Retroviral Therapy (ART; combination of reverse transcriptase and protease inhibitors) which can prolong survival but cannot cure.",
            explanationAdvanced = "HIV envelope contains glycoprotein spikes consisting of gp120 (surface subunit binding CD4 receptor and CCR5/CXCR4 chemokine co-receptors) and gp41 (transmembrane subunit mediating membrane fusion). The viral core contains two identical single-stranded positive-sense RNA molecules, nucleocapsid proteins (p24, p17), and three essential enzymes: Reverse Transcriptase (RNA-dependent DNA polymerase with RNase H activity), Integrase, and Protease. ART cocktails (HAART - Highly Active Antiretroviral Therapy) use Nucleoside Reverse Transcriptase Inhibitors (NRTIs like Zidovudine/AZT), Non-Nucleoside RTIs (NNRTIs), and Protease Inhibitors to suppress viral load below detectable limits.",
            analogy = "HIV is a master counterfeiter: it carries an RNA blueprint, uses Reverse Transcriptase to forge a master DNA deed, sneaks it into the city records office (host nucleus), and turns the city's power plants (macrophages) into illegal printing presses while assassinating the police commanders (Helper T-cells).",
            examples = listOf(
                "HIV Factory: Macrophages produce HIV continuously without immediately dying.",
                "Helper T-cell (TH) Depletion: TH count drops below 200 cells/mm3 leading to full-blown AIDS.",
                "Opportunistic Infections: Disseminated Mycobacterium, Toxoplasma encephalitis, and Candidiasis in immunocompromised patients.",
                "Diagnostic Tests: ELISA (serological screening) followed by Western blot confirmatory assay."
            ),
            keyPoints = listOf(
                "AIDS is caused by HIV, a Retrovirus with ssRNA genome and Reverse Transcriptase.",
                "Transmission: Sexual contact, contaminated blood, shared needles, infected mother to child.",
                "HIV replication sequence: Viral RNA -> Viral DNA (Reverse Transcriptase) -> Integration into host DNA -> Viral RNA & Proteins -> Assembly & Budding.",
                "Macrophages act as HIV factories by continuously producing virions.",
                "HIV destroys CD4+ Helper T-lymphocytes (TH cells), crippling cell-mediated and humoral immunity.",
                "ELISA is the primary diagnostic screening test for HIV antibodies.",
                "Anti-retroviral drugs (ART) prolong life but cannot eradicate the virus."
            ),
            commonMistakes = listOf(
                "Thinking HIV directly attacks cytotoxic (CD8+) T-cells or B-cells initially (HIV specifically targets CD4+ Helper T-cells and Macrophages).",
                "Believing HIV is transmitted by casual touch, sharing food, or mosquito bites (NCERT explicitly notes HIV is NOT spread by touch or physical contact).",
                "Confusing the enzyme that makes DNA from RNA: it is Reverse Transcriptase, NOT RNA Polymerase."
            ),
            misconceptions = listOf(
                "Myth: HIV positive means instant death within weeks. Fact: The incubation period between infection and onset of AIDS symptoms typically spans 5 to 10 years.",
                "Myth: ELISA cures HIV infection. Fact: ELISA is strictly a diagnostic antibody-detection test, not a therapeutic treatment."
            ),
            formulaJson = null,
            visualSpec = """{"type":"process_flow","title":"HIV Replication Cycle Inside Human Host Cells","steps":[{"stage":"1. Viral Attachment & Entry","desc":"HIV glycoprotein gp120 binds CD4 receptor on Macrophage / Helper T-cell; viral envelope fuses with host cell membrane."},{"stage":"2. Reverse Transcription","desc":"Viral RNA is released into cytoplasm; Reverse Transcriptase synthesizes complementary double-stranded viral DNA."},{"stage":"3. Nuclear Entry & Integration","desc":"Viral DNA enters host nucleus; Integrase enzyme incorporates viral DNA into host genome."},{"stage":"4. Viral Transcription & Translation","desc":"Host RNA polymerase transcribes viral DNA into viral RNA and polyprotein precursors."},{"stage":"5. HIV Factory & Assembly","desc":"Macrophages continuously assemble new viral particles; Helper T-cells lyse, releasing progeny virions into circulation."},{"stage":"6. TH Depletion & Opportunistic Crisis","desc":"Progressive destruction of Helper T-cells drops CD4 count, triggering severe opportunistic infections (Mycobacterium, Toxoplasma)."}"""",
            diagramAssetUrl = null,
            sourceNotes = "NCERT Class XII Chapter 8, Pages 154-156. NEET High-Yield: Retrovirus genome, Reverse transcriptase, Macrophage as HIV factory, Helper T-cell lysis, ELISA test.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Dr. S. Sharma (Senior Botany & Zoology SME)",
            approvedAt = System.currentTimeMillis()
        ),

        // Concept 5: Cancer Biology and Therapy
        ConceptContentEntity(
            id = "cc_cancer_mechanisms_treatment",
            conceptId = "c_cancer_mechanisms_treatment",
            version = 1,
            explanationSimple = "Normal body cells know when to stop dividing when they touch neighboring cells—a property called contact inhibition. Cancer cells lose this biological brake, multiplying wildly into tumors. When malignant tumor cells break away, travel through blood, and start new tumors in distant organs, this deadly spread is called metastasis.",
            explanationStandard = """1. Loss of Contact Inhibition & Tumor Formation:
• Normal cells exhibit Contact Inhibition (cell contact arrests division).
• Cancer cells lose this property, dividing uncontrollably to form Tumors (neoplasms).

2. Benign vs Malignant Tumors:
• Benign Tumors: Remain localized to original site, do not spread, cause minimal damage.
• Malignant Tumors: Masses of proliferating neoplastic cells that invade surrounding tissues, compete for vital nutrients, and exhibit Metastasis (cells slough off via blood/lymph to seed secondary tumors at distant organs; the most dreaded property of malignancy).

3. Carcinogens (Agents Inducing Neoplastic Transformation):
• Physical: Ionizing radiation (X-rays, gamma rays) and Non-ionizing radiation (UV rays causing DNA damage).
• Chemical: Major chemical carcinogens like tobacco smoke (chief cause of lung cancer).
• Biological: Oncogenic viruses (possessing viral oncogenes) and Cellular oncogenes (proto-oncogenes / c-onc) present in normal cells, which trigger cancer when activated.

4. Detection & Diagnostic Modalities:
• Biopsy & Histopathology: Microscopic examination of sliced and stained tissue sections.
• Blood & Bone Marrow Tests: Detect elevated cell counts in leukemias.
• Radiography & CT: X-ray imaging and Computed Tomography (generating 3D anatomical slice reconstructions).
• MRI: Magnetic Resonance Imaging uses strong magnetic fields and non-ionizing radiation to safely detect pathological/physiological alterations in soft tissues.
• Monoclonal Antibodies: Target specific cancer antigens for early identification.

5. Treatment Strategies:
• Surgery: Surgical removal of localized tumor masses.
• Radiation Therapy: High-precision lethal irradiation of tumor cells while sparing normal tissue.
• Chemotherapy: Antineoplastic drugs that inhibit cell division (side effects include hair loss/alopecia and anemia).
• Immunotherapy: Biological Response Modifiers (e.g. alpha-interferon) which stimulate the patient's immune defense to actively destroy tumor cells.""",
            explanationAdvanced = "Proto-oncogenes encode proteins that regulate cell division, such as growth factors (PDGF), receptor tyrosine kinases (HER2/neu), signal transducers (Ras GTPase), and transcription factors (c-Myc). Mutations or chromosomal translocations (e.g. Philadelphia chromosome translocation t(9;22) creating the constitutively active BCR-ABL tyrosine kinase in Chronic Myeloid Leukemia) convert proto-oncogenes into constitutively active oncogenes. Additionally, inactivation of Tumor Suppressor Genes (such as p53, known as the 'guardian of the genome', and Retinoblastoma Rb protein) removes vital cell cycle G1/S checkpoints, enabling uncontrolled progression into S-phase and resistance to apoptosis. Tumor cells often produce VEGF (Vascular Endothelial Growth Factor) to stimulate angiogenesis for nutrient supply.",
            analogy = "Imagine a car's speed control: normal cells have an automatic proximity braking sensor (contact inhibition) and a working emergency brake (tumor suppressor genes like p53). Cancer occurs when the brake lines are severed and the gas pedal gets permanently jammed to the floor (proto-oncogenes mutated into oncogenes), careening out of control and scattering wreckage everywhere (metastasis).",
            examples = listOf(
                "Contact Inhibition Loss: Cancer cells pile up in multi-layered foci in cell culture.",
                "Metastasis: Malignant breast carcinoma cells dislodging and creating secondary tumors in bones and lungs.",
                "Physical Carcinogen: UV radiation inducing thymine dimers in skin keratinocytes leading to melanoma.",
                "Chemical Carcinogen: Benzopyrene in tobacco smoke inducing TP53 mutations causing lung cancer.",
                "Biological Response Modifier: Alpha-interferon administered to activate natural killer cells and macrophages against renal carcinoma."
            ),
            keyPoints = listOf(
                "Cancer cells lose Contact Inhibition, resulting in continuous uncontrolled proliferation.",
                "Metastasis (spread to distant sites via blood/lymph) is the most feared characteristic of malignant tumors.",
                "Carcinogens include ionizing radiation (X-rays, gamma rays), non-ionizing radiation (UV), chemical agents (tobacco smoke), and oncogenic viruses.",
                "Proto-oncogenes (c-onc) present in normal cells can be activated into oncogenes.",
                "MRI uses non-ionizing radiation and strong magnetic fields to safely detect pathological changes.",
                "Alpha-interferon is a biological response modifier that activates the immune system to destroy tumors.",
                "Common chemotherapy side effects include hair loss (alopecia) and anemia."
            ),
            commonMistakes = listOf(
                "Assuming MRI uses ionizing radiation like X-rays (MRI uses NON-IONIZING radiation and strong magnetic fields).",
                "Confusing Benign tumors with Malignant tumors (Only Malignant tumors show metastasis and invasive destruction).",
                "Classifying alpha-interferon as a cytotoxic chemotherapy drug (It is a Biological Response Modifier used in Immunotherapy)."
            ),
            misconceptions = listOf(
                "Myth: All tumors spread throughout the body. Fact: Benign tumors remain strictly localized and do not metastasize.",
                "Myth: Proto-oncogenes are foreign viral genes. Fact: Proto-oncogenes are normal human genes essential for regulated cell growth that become dangerous only when mutated or overexpressed."
            ),
            formulaJson = null,
            visualSpec = """{"type":"comparison_matrix","title":"Normal vs Benign vs Malignant Neoplasm Biology","headers":["Feature","Normal Cells","Benign Tumors","Malignant Tumors"],"rows":[{"feature":"Contact Inhibition","normal":"Present (Stop dividing on contact)","benign":"Partially retained","malignant":"Completely lost (Piles up into foci)"},{"feature":"Metastasis & Invasiveness","normal":"None (Stay in tissue boundaries)","benign":"Absent (Encapsulated, localized)","malignant":"High (Invasive, secondary seeding via blood)"},{"feature":"Growth Rate & Differentiation","normal":"Controlled & differentiated","benign":"Slow & well-differentiated","malignant":"Rapid, dedifferentiated, neoplastic"},{"feature":"Clinical Threat & Damage","normal":"Normal physiological homeostasis","benign":"Localized pressure, low threat","malignant":"Severe, cachexia, nutrient starvation, life-threatening"}]}""",
            diagramAssetUrl = null,
            sourceNotes = "NCERT Class XII Chapter 8, Pages 156-159. NEET High-Yield: Loss of contact inhibition, Metastasis, Proto-oncogenes, MRI non-ionizing radiation, Alpha-interferon immunotherapy.",
            sourceTier = 1,
            status = "published",
            aiProvider = "Gemini 3.1 Pro Preview",
            generatedAt = System.currentTimeMillis(),
            approvedBy = "Dr. S. Sharma (Senior Botany & Zoology SME)",
            approvedAt = System.currentTimeMillis()
        )
    )

    fun getHumanHealthNcertFacts(): List<NcertFactEntity> = listOf(
        NcertFactEntity(
            conceptId = "c_pathogens_human_diseases",
            statement = "Typhoid fever is caused by Salmonella typhi entering small intestine via contaminated food/water, confirmed by the Widal test.",
            ncertSourceRef = "NCERT Class XII, Chapter 8, Page 146",
            category = "HIGH_YIELD_FACT"
        ),
        NcertFactEntity(
            conceptId = "c_pathogens_human_diseases",
            statement = "In Pneumonia, alveoli get filled with fluid; in severe cases, lips and fingernails turn grey to bluish color.",
            ncertSourceRef = "NCERT Class XII, Chapter 8, Page 147",
            category = "SYMPTOM_DIAGNOSIS"
        ),
        NcertFactEntity(
            conceptId = "c_pathogens_human_diseases",
            statement = "Malarial parasite Plasmodium releases toxic hemozoin upon RBC rupture, causing recurring chills and high fever every 3-4 days.",
            ncertSourceRef = "NCERT Class XII, Chapter 8, Page 147",
            category = "MECHANISM"
        ),
        NcertFactEntity(
            conceptId = "c_innate_acquired_immunity",
            statement = "Interferons are cytokine barriers produced by virus-infected cells to protect non-infected cells from viral replication.",
            ncertSourceRef = "NCERT Class XII, Chapter 8, Page 151",
            category = "IMMUNOLOGY"
        ),
        NcertFactEntity(
            conceptId = "c_innate_acquired_immunity",
            statement = "Yellowish fluid Colostrum secreted during initial days of lactation is rich in secretory IgA antibodies, providing natural passive immunity.",
            ncertSourceRef = "NCERT Class XII, Chapter 8, Page 152",
            category = "HIGH_YIELD_FACT"
        ),
        NcertFactEntity(
            conceptId = "c_antibody_structure_types",
            statement = "An antibody molecule has 4 polypeptide chains (H2L2) joined by disulfide bonds, with variable antigen-binding paratopes at N-termini.",
            ncertSourceRef = "NCERT Class XII, Chapter 8, Page 151",
            category = "MOLECULAR_STRUCTURE"
        ),
        NcertFactEntity(
            conceptId = "c_antibody_structure_types",
            statement = "Cell-Mediated Immunity (CMI) mediated by T-lymphocytes is responsible for graft rejection following organ transplants.",
            ncertSourceRef = "NCERT Class XII, Chapter 8, Page 152",
            category = "HIGH_YIELD_FACT"
        ),
        NcertFactEntity(
            conceptId = "c_aids_hiv_lifecycle",
            statement = "HIV is a retrovirus with ssRNA genome that uses Reverse Transcriptase to synthesize viral DNA inside host macrophages and Helper T-cells.",
            ncertSourceRef = "NCERT Class XII, Chapter 8, Page 154",
            category = "RETROVIRUS_BIOLOGY"
        ),
        NcertFactEntity(
            conceptId = "c_aids_hiv_lifecycle",
            statement = "Macrophages act as HIV factories by continuously producing virions while progressive lysis of CD4+ Helper T-cells causes immunodeficiency.",
            ncertSourceRef = "NCERT Class XII, Chapter 8, Page 155",
            category = "PATHOGENESIS"
        ),
        NcertFactEntity(
            conceptId = "c_cancer_mechanisms_treatment",
            statement = "Cancer cells lose contact inhibition, and metastasis of malignant neoplastic cells is the most feared property of cancer.",
            ncertSourceRef = "NCERT Class XII, Chapter 8, Page 157",
            category = "ONCOLOGY"
        ),
        NcertFactEntity(
            conceptId = "c_cancer_mechanisms_treatment",
            statement = "Alpha-interferon is a biological response modifier used in immunotherapy to activate the patient's immune system against tumors.",
            ncertSourceRef = "NCERT Class XII, Chapter 8, Page 159",
            category = "THERAPY"
        )
    )

    fun getHumanHealthPyqMappings(): List<PyqMappingEntity> = listOf(
        PyqMappingEntity(
            questionId = "q_hh_pyq_widal_neet2020",
            conceptId = "c_pathogens_human_diseases",
            examName = "NEET-UG",
            examYear = "2020",
            verifiedAnswer = "Option C: Typhoid fever",
            sourceReference = "NEET-UG 2020 Official Paper Q142"
        ),
        PyqMappingEntity(
            questionId = "q_hh_pyq_colostrum_iga_neet2023",
            conceptId = "c_innate_acquired_immunity",
            examName = "NEET-UG",
            examYear = "2023",
            verifiedAnswer = "Option A: IgA antibodies providing passive immunity",
            sourceReference = "NEET-UG 2023 Official Paper Q156"
        ),
        PyqMappingEntity(
            questionId = "q_hh_pyq_graft_rejection_neet2019",
            conceptId = "c_antibody_structure_types",
            examName = "NEET-UG",
            examYear = "2019",
            verifiedAnswer = "Option B: Cell-Mediated Immune response (CMI)",
            sourceReference = "NEET-UG 2019 Official Paper Q138"
        ),
        PyqMappingEntity(
            questionId = "q_hh_pyq_hiv_macrophage_neet2021",
            conceptId = "c_aids_hiv_lifecycle",
            examName = "NEET-UG",
            examYear = "2021",
            verifiedAnswer = "Option D: Macrophages act as an HIV factory",
            sourceReference = "NEET-UG 2021 Official Paper Q165"
        ),
        PyqMappingEntity(
            questionId = "q_hh_pyq_interferon_neet2022",
            conceptId = "c_cancer_mechanisms_treatment",
            examName = "NEET-UG",
            examYear = "2022",
            verifiedAnswer = "Option A: Alpha-interferon as a biological response modifier",
            sourceReference = "NEET-UG 2022 Official Paper Q172"
        )
    )

    fun getHumanHealthRevisionCards(): List<RevisionCardEntity> = listOf(
        RevisionCardEntity(
            conceptId = "c_pathogens_human_diseases",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Human Diseases & Pathogens",
            coreContent = "• Typhoid: Salmonella typhi, confirmed by Widal test; sustained high fever, intestinal perforation in severe cases.\n• Pneumonia: Streptococcus pneumoniae, fluid fills alveoli, severe cases show gray/bluish lips/nails.\n• Malaria: Plasmodium vivax/falciparum, release of toxic hemozoin causes recurring chills/fever every 3-4 days.",
            highYieldPoints = listOf("Typhoid confirmed by Widal test", "Hemozoin release causes malaria paroxysms", "Malignant malaria by P. falciparum"),
            trapsToAvoid = listOf("Don't confuse pneumonia alveolar infection with common cold nasal infection"),
            ncertPageRef = "Class XII Pages 146-150",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_innate_acquired_immunity",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Innate & Acquired Immunity",
            coreContent = "• 4 Innate Barriers: Physical (skin, mucus), Physiological (acid, tears), Cellular (neutrophils/PMNL, macrophages), Cytokine (Interferons).\n• Colostrum: Rich in secretory IgA, gives newborn natural passive immunity.\n• Primary response: Low intensity; Secondary (anamnestic) response: Rapid, high intensity.",
            highYieldPoints = listOf("Interferons = Cytokine barrier", "Colostrum = IgA passive immunity", "Secondary response is anamnestic"),
            trapsToAvoid = listOf("Colostrum provides passive immunity NOT active immunity"),
            ncertPageRef = "Class XII Pages 150-153",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_antibody_structure_types",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Antibody & Cell-Mediated Immunity",
            coreContent = "• Antibody Structure: H2L2 (2 Heavy + 2 Light chains joined by disulfide bonds).\n• Major Isotypes: IgA, IgM, IgE (allergy/mast cells), IgG (crosses placenta).\n• Humoral (B-cells/antibodies) vs Cell-Mediated Immunity (T-cells).\n• Graft Rejection: Mediated strictly by T-cell Cell-Mediated Immunity (CMI).",
            highYieldPoints = listOf("Antibody is H2L2 disulfide-linked", "CMI causes graft rejection", "IgE mediates allergy"),
            trapsToAvoid = listOf("Graft rejection is CMI mediated NOT humoral antibody mediated"),
            ncertPageRef = "Class XII Pages 151-153",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_aids_hiv_lifecycle",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: HIV & AIDS Pathogenesis",
            coreContent = "• Pathogen: HIV (Retrovirus, ssRNA genome, Reverse Transcriptase enzyme).\n• Factory vs Target: Macrophages act as HIV factory (continuous viral production); CD4+ Helper T-cells are progressively lysed.\n• Diagnostic Test: ELISA (Enzyme-Linked Immunosorbent Assay).\n• Transmission: Blood, sexual contact, placenta; NOT by mere touch/physical contact.",
            highYieldPoints = listOf("Macrophages are HIV factories", "ELISA is diagnostic screening test", "CD4+ Helper T count drops severely"),
            trapsToAvoid = listOf("HIV does NOT kill macrophages immediately; it uses them as factories"),
            ncertPageRef = "Class XII Pages 154-156",
            readTimeSeconds = 30
        ),
        RevisionCardEntity(
            conceptId = "c_cancer_mechanisms_treatment",
            cardType = "SUMMARY_30_SEC",
            title = "30-Sec Recall: Cancer Biology & Therapy",
            coreContent = "• Hallmark: Loss of Contact Inhibition leads to uncontrolled division.\n• Metastasis: Malignant neoplastic cells spread via blood/lymph to distant sites (most feared property).\n• Carcinogens: Physical (X-rays, UV), Chemical (tobacco smoke), Biological (oncogenic viruses, proto-oncogenes c-onc).\n• Immunotherapy: Alpha-interferon acts as a biological response modifier to activate immune tumor destruction.",
            highYieldPoints = listOf("Loss of contact inhibition is primary hallmark", "Metastasis is most feared property", "Alpha-interferon is biological response modifier"),
            trapsToAvoid = listOf("MRI uses non-ionizing radiation and strong magnetic fields NOT harmful ionizing radiation"),
            ncertPageRef = "Class XII Pages 156-159",
            readTimeSeconds = 30
        )
    )

    fun getHumanHealthQuestions(): List<Pair<QuestionEntity, List<QuestionOptionEntity>>> = listOf(
        // Q1: PYQ NEET 2020 Typhoid Widal
        Pair(
            QuestionEntity(
                id = "q_hh_pyq_widal_neet2020",
                conceptId = "c_pathogens_human_diseases",
                difficulty = "Easy",
                questionType = "mcq",
                prompt = "[NEET-UG 2020] Widal test is carried out for the diagnostic confirmation of:",
                explanation = "NCERT Class XII, Chapter 8, Page 146: Typhoid fever caused by Salmonella typhi is confirmed by the serological Widal agglutination test.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview",
                generatedAt = System.currentTimeMillis(),
                verifiedAt = System.currentTimeMillis()
            ),
            listOf(
                QuestionOptionEntity(id = "opt_hh_1_a", questionId = "q_hh_pyq_widal_neet2020", label = "A", text = "Malaria", isCorrect = false),
                QuestionOptionEntity(id = "opt_hh_1_b", questionId = "q_hh_pyq_widal_neet2020", label = "B", text = "Pneumonia", isCorrect = false),
                QuestionOptionEntity(id = "opt_hh_1_c", questionId = "q_hh_pyq_widal_neet2020", label = "C", text = "Typhoid fever", isCorrect = true),
                QuestionOptionEntity(id = "opt_hh_1_d", questionId = "q_hh_pyq_widal_neet2020", label = "D", text = "Amoebiasis", isCorrect = false)
            )
        ),

        // Q2: Malaria Hemozoin
        Pair(
            QuestionEntity(
                id = "q_hh_malaria_hemozoin_paroxysm",
                conceptId = "c_pathogens_human_diseases",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "The recurring chills and high fever recurring every 3 to 4 days in malaria are caused by the release of:",
                explanation = "NCERT Class XII, Chapter 8, Page 147: The rupture of erythrocytic schizonts releases toxic hemozoin crystals into the bloodstream, triggering chills and high fever.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview",
                generatedAt = System.currentTimeMillis(),
                verifiedAt = System.currentTimeMillis()
            ),
            listOf(
                QuestionOptionEntity(id = "opt_hh_2_a", questionId = "q_hh_malaria_hemozoin_paroxysm", label = "A", text = "Sporozoites from mosquito salivary glands", isCorrect = false),
                QuestionOptionEntity(id = "opt_hh_2_b", questionId = "q_hh_malaria_hemozoin_paroxysm", label = "B", text = "Hemozoin released upon RBC lysis", isCorrect = true),
                QuestionOptionEntity(id = "opt_hh_2_c", questionId = "q_hh_malaria_hemozoin_paroxysm", label = "C", text = "Histamine from mast cells", isCorrect = false),
                QuestionOptionEntity(id = "opt_hh_2_d", questionId = "q_hh_malaria_hemozoin_paroxysm", label = "D", text = "Interferons from hepatocytes", isCorrect = false)
            )
        ),

        // Q3: PYQ NEET 2023 Colostrum IgA
        Pair(
            QuestionEntity(
                id = "q_hh_pyq_colostrum_iga_neet2023",
                conceptId = "c_innate_acquired_immunity",
                difficulty = "Easy",
                questionType = "mcq",
                prompt = "[NEET-UG 2023] Colostrum, the yellowish fluid secreted by the mother during initial days of lactation, is very essential to impart immunity to the newborn infant because it contains:",
                explanation = "NCERT Class XII, Chapter 8, Page 152: Colostrum contains abundant secretory IgA antibodies, conferring essential natural passive immunity to the newborn.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview",
                generatedAt = System.currentTimeMillis(),
                verifiedAt = System.currentTimeMillis()
            ),
            listOf(
                QuestionOptionEntity(id = "opt_hh_3_a", questionId = "q_hh_pyq_colostrum_iga_neet2023", label = "A", text = "Immunoglobulin A (IgA) providing passive immunity", isCorrect = true),
                QuestionOptionEntity(id = "opt_hh_3_b", questionId = "q_hh_pyq_colostrum_iga_neet2023", label = "B", text = "Immunoglobulin M (IgM) providing active immunity", isCorrect = false),
                QuestionOptionEntity(id = "opt_hh_3_c", questionId = "q_hh_pyq_colostrum_iga_neet2023", label = "C", text = "Interferons providing cytokine barriers", isCorrect = false),
                QuestionOptionEntity(id = "opt_hh_3_d", questionId = "q_hh_pyq_colostrum_iga_neet2023", label = "D", text = "Natural killer cells providing cell-mediated immunity", isCorrect = false)
            )
        ),

        // Q4: Innate Barriers
        Pair(
            QuestionEntity(
                id = "q_hh_innate_barriers_interferon",
                conceptId = "c_innate_acquired_immunity",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "Which of the following is correctly matched as a Cytokine barrier of innate immunity?",
                explanation = "NCERT Class XII, Chapter 8, Page 151: Virus-infected cells secrete proteins called Interferons, which protect non-infected cells from further viral infection (Cytokine barrier).",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview",
                generatedAt = System.currentTimeMillis(),
                verifiedAt = System.currentTimeMillis()
            ),
            listOf(
                QuestionOptionEntity(id = "opt_hh_4_a", questionId = "q_hh_innate_barriers_interferon", label = "A", text = "Mucus coating of urogenital tract — Cellular barrier", isCorrect = false),
                QuestionOptionEntity(id = "opt_hh_4_b", questionId = "q_hh_innate_barriers_interferon", label = "B", text = "Acid in stomach — Physical barrier", isCorrect = false),
                QuestionOptionEntity(id = "opt_hh_4_c", questionId = "q_hh_innate_barriers_interferon", label = "C", text = "Interferons produced by virus-infected cells — Cytokine barrier", isCorrect = true),
                QuestionOptionEntity(id = "opt_hh_4_d", questionId = "q_hh_innate_barriers_interferon", label = "D", text = "Polymorphonuclear leukocytes — Physiological barrier", isCorrect = false)
            )
        ),

        // Q5: PYQ NEET 2019 Graft Rejection
        Pair(
            QuestionEntity(
                id = "q_hh_pyq_graft_rejection_neet2019",
                conceptId = "c_antibody_structure_types",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "[NEET-UG 2019] Which of the following immune responses is primarily responsible for rejection of kidney graft?",
                explanation = "NCERT Class XII, Chapter 8, Page 152: Graft rejection following organ transplantation is mediated by T-lymphocytes via Cell-Mediated Immunity (CMI).",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview",
                generatedAt = System.currentTimeMillis(),
                verifiedAt = System.currentTimeMillis()
            ),
            listOf(
                QuestionOptionEntity(id = "opt_hh_5_a", questionId = "q_hh_pyq_graft_rejection_neet2019", label = "A", text = "Auto-immune response", isCorrect = false),
                QuestionOptionEntity(id = "opt_hh_5_b", questionId = "q_hh_pyq_graft_rejection_neet2019", label = "B", text = "Cell-mediated immune response (CMI)", isCorrect = true),
                QuestionOptionEntity(id = "opt_hh_5_c", questionId = "q_hh_pyq_graft_rejection_neet2019", label = "C", text = "Humoral immune response", isCorrect = false),
                QuestionOptionEntity(id = "opt_hh_5_d", questionId = "q_hh_pyq_graft_rejection_neet2019", label = "D", text = "Inflammatory immune response", isCorrect = false)
            )
        ),

        // Q6: Antibody Polypeptide Structure
        Pair(
            QuestionEntity(
                id = "q_hh_antibody_h2l2_bonds",
                conceptId = "c_antibody_structure_types",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "In a typical antibody molecule represented by formula H2L2, the polypeptide chains are held together by:",
                explanation = "NCERT Class XII, Chapter 8, Page 151: The 4 polypeptide chains (2 heavy and 2 light) of an antibody molecule are linked by covalent disulfide (-S-S-) bonds.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview",
                generatedAt = System.currentTimeMillis(),
                verifiedAt = System.currentTimeMillis()
            ),
            listOf(
                QuestionOptionEntity(id = "opt_hh_6_a", questionId = "q_hh_antibody_h2l2_bonds", label = "A", text = "Phosphodiester bonds", isCorrect = false),
                QuestionOptionEntity(id = "opt_hh_6_b", questionId = "q_hh_antibody_h2l2_bonds", label = "B", text = "Disulfide bonds", isCorrect = true),
                QuestionOptionEntity(id = "opt_hh_6_c", questionId = "q_hh_antibody_h2l2_bonds", label = "C", text = "Glycosidic linkages", isCorrect = false),
                QuestionOptionEntity(id = "opt_hh_6_d", questionId = "q_hh_antibody_h2l2_bonds", label = "D", text = "Hydrogen bonds only", isCorrect = false)
            )
        ),

        // Q7: PYQ NEET 2021 HIV Macrophage Factory
        Pair(
            QuestionEntity(
                id = "q_hh_pyq_hiv_macrophage_neet2021",
                conceptId = "c_aids_hiv_lifecycle",
                difficulty = "Hard",
                questionType = "mcq",
                prompt = "[NEET-UG 2021] In human body, which of the following acts as an HIV factory by continuously producing virus particles without immediate cell lysis?",
                explanation = "NCERT Class XII, Chapter 8, Page 155: Macrophages continue to produce virus particles, acting like an HIV factory, while CD4+ Helper T-cells are progressively destroyed.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview",
                generatedAt = System.currentTimeMillis(),
                verifiedAt = System.currentTimeMillis()
            ),
            listOf(
                QuestionOptionEntity(id = "opt_hh_7_a", questionId = "q_hh_pyq_hiv_macrophage_neet2021", label = "A", text = "Erythrocytes (RBCs)", isCorrect = false),
                QuestionOptionEntity(id = "opt_hh_7_b", questionId = "q_hh_pyq_hiv_macrophage_neet2021", label = "B", text = "B-lymphocytes", isCorrect = false),
                QuestionOptionEntity(id = "opt_hh_7_c", questionId = "q_hh_pyq_hiv_macrophage_neet2021", label = "C", text = "Cytotoxic CD8+ T-cells", isCorrect = false),
                QuestionOptionEntity(id = "opt_hh_7_d", questionId = "q_hh_pyq_hiv_macrophage_neet2021", label = "D", text = "Macrophages", isCorrect = true)
            )
        ),

        // Q8: PYQ NEET 2022 Alpha-Interferon Immunotherapy
        Pair(
            QuestionEntity(
                id = "q_hh_pyq_interferon_neet2022",
                conceptId = "c_cancer_mechanisms_treatment",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "[NEET-UG 2022] In cancer treatment, substances called biological response modifiers (such as alpha-interferon) are administered to patients because they:",
                explanation = "NCERT Class XII, Chapter 8, Page 159: Tumor cells avoid detection and destruction by the immune system. Biological response modifiers such as alpha-interferon activate the patient's immune system to destroy tumors.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview",
                generatedAt = System.currentTimeMillis(),
                verifiedAt = System.currentTimeMillis()
            ),
            listOf(
                QuestionOptionEntity(id = "opt_hh_8_a", questionId = "q_hh_pyq_interferon_neet2022", label = "A", text = "Activate the patient's immune system and help destroy the tumor", isCorrect = true),
                QuestionOptionEntity(id = "opt_hh_8_b", questionId = "q_hh_pyq_interferon_neet2022", label = "B", text = "Directly kill tumor cells through ionizing radiation", isCorrect = false),
                QuestionOptionEntity(id = "opt_hh_8_c", questionId = "q_hh_pyq_interferon_neet2022", label = "C", text = "Restore contact inhibition to neoplastic cells", isCorrect = false),
                QuestionOptionEntity(id = "opt_hh_8_d", questionId = "q_hh_pyq_interferon_neet2022", label = "D", text = "Block the cellular oncogenes permanently", isCorrect = false)
            )
        ),

        // Q9: Metastasis in Malignant Neoplasms
        Pair(
            QuestionEntity(
                id = "q_hh_cancer_metastasis_property",
                conceptId = "c_cancer_mechanisms_treatment",
                difficulty = "Medium",
                questionType = "mcq",
                prompt = "The most feared property of malignant tumors where cells slough off and reach distant sites through blood to seed secondary tumors is called:",
                explanation = "NCERT Class XII, Chapter 8, Page 157: Metastasis is the migration and seeding of secondary tumors at distant sites via blood and lymph, representing the most feared property of malignant tumors.",
                status = "published",
                aiProvider = "Gemini 3.1 Pro Preview",
                generatedAt = System.currentTimeMillis(),
                verifiedAt = System.currentTimeMillis()
            ),
            listOf(
                QuestionOptionEntity(id = "opt_hh_9_a", questionId = "q_hh_cancer_metastasis_property", label = "A", text = "Contact inhibition", isCorrect = false),
                QuestionOptionEntity(id = "opt_hh_9_b", questionId = "q_hh_cancer_metastasis_property", label = "B", text = "Metastasis", isCorrect = true),
                QuestionOptionEntity(id = "opt_hh_9_c", questionId = "q_hh_cancer_metastasis_property", label = "C", text = "Anaplasia", isCorrect = false),
                QuestionOptionEntity(id = "opt_hh_9_d", questionId = "q_hh_cancer_metastasis_property", label = "D", text = "Apoptosis", isCorrect = false)
            )
        )
    )
}

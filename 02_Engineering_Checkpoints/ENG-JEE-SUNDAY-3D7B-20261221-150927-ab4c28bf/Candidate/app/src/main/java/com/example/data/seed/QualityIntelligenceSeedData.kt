package com.example.data.seed

import com.example.data.model.ContentClaimEntity
import com.example.data.model.ContentHealthEntity
import com.example.data.model.ContentVersionEntity
import com.example.data.model.HumanAuditEntity
import com.example.data.model.QualityAuditQueueItemEntity
import com.example.data.model.QualitySignalEntity
import com.example.data.model.SourceEvidenceEntity

object QualityIntelligenceSeedData {

    fun getSourceEvidence(): List<SourceEvidenceEntity> = listOf(
        // Chapter: Cell Unit
        SourceEvidenceEntity(
            evidenceId = "ev_cell_fm_1",
            conceptId = "c_fluid_mosaic_model",
            sourceType = "NCERT",
            sourceTitle = "NCERT Biology Class XI",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 8: Cell - The Unit of Life",
            section = "8.5.1 Cell Membrane",
            page = "Page 131-132",
            sourceReference = "NCERT Class XI Pg 131 Para 2",
            evidenceText = "The human erythrocyte membrane has approximately 52 per cent protein and 40 per cent lipids. Singer and Nicolson (1972) proposed the fluid mosaic model.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Direct Text Alignment",
            verifiedBy = "Dr. S. Sharma (Senior SME)",
            confidence = 0.99
        ),
        SourceEvidenceEntity(
            evidenceId = "ev_cell_endo_1",
            conceptId = "c_endomembrane_system",
            sourceType = "NCERT",
            sourceTitle = "NCERT Biology Class XI",
            chapter = "Chapter 8: Cell - The Unit of Life",
            section = "8.5.3 Endomembrane System",
            page = "Page 133",
            sourceReference = "NCERT Class XI Pg 133 Para 1",
            evidenceText = "While each of the membranous organelles is distinct in terms of its structure and function, many of these are considered together as an endomembrane system because their functions are coordinated. The endomembrane system includes endoplasmic reticulum (ER), golgi complex, lysosomes and vacuoles. Mitochondria, chloroplast and peroxisomes are not part of this system.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Direct Text Alignment",
            verifiedBy = "Dr. S. Sharma (Senior SME)",
            confidence = 0.99
        ),

        // Chapter: Photosynthesis
        SourceEvidenceEntity(
            evidenceId = "ev_photo_pigm_1",
            conceptId = "c_photosynthetic_pigments_spectra",
            sourceType = "NCERT",
            sourceTitle = "NCERT Biology Class XI",
            chapter = "Chapter 13: Photosynthesis in Higher Plants",
            section = "13.4 How many pigments are involved in Photosynthesis?",
            page = "Page 209-210",
            sourceReference = "NCERT Class XI Pg 210 Fig 13.3",
            evidenceText = "Chlorophyll a is the chief pigment associated with photosynthesis. Chromatographic separation shows chlorophyll a (bright/blue green), chlorophyll b (yellow green), xanthophylls (yellow) and carotenoids (yellow to yellow-orange).",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Direct Text Alignment",
            verifiedBy = "Prof. R. Varma (Photosynthesis SME)",
            confidence = 0.99
        ),
        SourceEvidenceEntity(
            evidenceId = "ev_photo_z_1",
            conceptId = "c_z_scheme_photophosphorylation",
            sourceType = "NCERT",
            sourceTitle = "NCERT Biology Class XI",
            chapter = "Chapter 13: Photosynthesis in Higher Plants",
            section = "13.5 The Electron Transport & Splitting of Water",
            page = "Page 211-212",
            sourceReference = "NCERT Class XI Pg 212 Para 3",
            evidenceText = "Water splitting complex is associated with PS II, which itself is physically located on the inner side of the membrane of the thylakoid. Oxygen is released into the lumen.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Direct Text Alignment",
            verifiedBy = "Prof. R. Varma (Photosynthesis SME)",
            confidence = 0.99
        ),
        SourceEvidenceEntity(
            evidenceId = "ev_photo_calvin_1",
            conceptId = "c_calvin_c3_cycle",
            sourceType = "NCERT",
            sourceTitle = "NCERT Biology Class XI",
            chapter = "Chapter 13: Photosynthesis in Higher Plants",
            section = "13.6 The Calvin Cycle",
            page = "Page 216-218",
            sourceReference = "NCERT Class XI Pg 218 Table 13.1",
            evidenceText = "For every CO2 molecule entering the Calvin cycle, 3 molecules of ATP and 2 of NADPH are required. To make one molecule of glucose, 6 turns of the cycle are required, consuming 18 ATP and 12 NADPH.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Direct Text Alignment",
            verifiedBy = "Prof. R. Varma (Photosynthesis SME)",
            confidence = 0.99
        ),

        // Chapter: Biological Classification
        SourceEvidenceEntity(
            evidenceId = "ev_bio_fivek_1",
            conceptId = "c_five_kingdom_whittaker",
            sourceType = "NCERT",
            sourceTitle = "NCERT Biology Class XI",
            chapter = "Chapter 2: Biological Classification",
            section = "2.1 Kingdom Monera / Five Kingdom",
            page = "Page 16-17",
            sourceReference = "NCERT Class XI Pg 17 Table 2.1",
            evidenceText = "R.H. Whittaker (1969) proposed a Five Kingdom Classification. The main criteria include cell structure, body organisation, mode of nutrition, reproduction and phylogenetic relationships.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Direct Text Alignment",
            verifiedBy = "Dr. S. Sharma (Senior SME)",
            confidence = 0.99
        ),
        SourceEvidenceEntity(
            evidenceId = "ev_bio_virus_1",
            conceptId = "c_viruses_viroids_prions_lichens",
            sourceType = "NCERT",
            sourceTitle = "NCERT Biology Class XI",
            chapter = "Chapter 2: Biological Classification",
            section = "2.6 Viruses, Viroids, Prions and Lichens",
            page = "Page 26-27",
            sourceReference = "NCERT Class XI Pg 27 Para 2",
            evidenceText = "In 1971, T.O. Diener discovered a new infectious agent smaller than viruses: Viroids. It lacked the protein coat and consisted of free low molecular weight RNA.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Direct Text Alignment",
            verifiedBy = "Dr. S. Sharma (Senior SME)",
            confidence = 0.99
        ),

        // Chapter: Human Reproduction
        SourceEvidenceEntity(
            evidenceId = "ev_repro_menst_1",
            conceptId = "c_menstrual_cycle_hormones",
            sourceType = "NCERT",
            sourceTitle = "NCERT Biology Class XII",
            chapter = "Chapter 3: Human Reproduction",
            section = "3.4 Menstrual Cycle",
            page = "Page 49-51",
            sourceReference = "NCERT Class XII Pg 50 Fig 3.9",
            evidenceText = "Both LH and FSH attain a peak level in the middle of cycle (about 14th day). Rapid secretion of LH leading to its maximum level during the mid-cycle called LH surge induces rupture of Graafian follicle and thereby the release of ovum (ovulation).",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Direct Text Alignment",
            verifiedBy = "Dr. M. Kulkarni (Human Physiology SME)",
            confidence = 0.99
        ),
        SourceEvidenceEntity(
            evidenceId = "ev_repro_gam_1",
            conceptId = "c_spermatogenesis_vs_oogenesis",
            sourceType = "NCERT",
            sourceTitle = "NCERT Biology Class XII",
            chapter = "Chapter 3: Human Reproduction",
            section = "3.3 Gametogenesis",
            page = "Page 47-49",
            sourceReference = "NCERT Class XII Pg 48 Fig 3.8",
            evidenceText = "Oogenesis is initiated during the embryonic development stage. Primary oocytes remain arrested at prophase-I of the meiotic division until puberty. One primary oocyte produces one ovum and polar bodies.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Direct Text Alignment",
            verifiedBy = "Dr. M. Kulkarni (Human Physiology SME)",
            confidence = 0.99
        ),

        // Chapter: Biotechnology
        SourceEvidenceEntity(
            evidenceId = "ev_biotech_re_1",
            conceptId = "c_restriction_enzymes",
            sourceType = "NCERT",
            sourceTitle = "NCERT Biology Class XII",
            chapter = "Chapter 11: Biotechnology - Principles and Processes",
            section = "11.2.1 Restriction Enzymes",
            page = "Page 195-197",
            sourceReference = "NCERT Class XII Pg 196 Para 2",
            evidenceText = "Hind II was the first discovered restriction endonuclease. EcoRI recognizes the palindromic sequence 5'-GAATTC-3' and cuts between G and A, producing sticky ends.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Direct Text Alignment",
            verifiedBy = "Lead Molecular Genetics Specialist",
            confidence = 0.99
        )
    ) + Batch2QualityData.getBatch2SourceEvidence() + BenchmarkChapterQualityData.getBenchmarkSourceEvidences() + HumanHealthChapterQualityData.getHumanHealthSourceEvidences()

    fun getContentClaims(): List<ContentClaimEntity> = listOf(
        // Fluid Mosaic Model Claims
        ContentClaimEntity(
            id = "cl_fm_1",
            conceptId = "c_fluid_mosaic_model",
            claimText = "Human erythrocyte membrane consists of 52% protein and 40% lipids.",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = true,
            evidenceId = "ev_cell_fm_1",
            verificationStatus = "SUPPORTED",
            ncertPageRef = "NCERT XI Pg 131"
        ),
        ContentClaimEntity(
            id = "cl_fm_2",
            conceptId = "c_fluid_mosaic_model",
            claimText = "Fluid mosaic model was proposed by Singer and Nicolson in 1972.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = true,
            evidenceId = "ev_cell_fm_1",
            verificationStatus = "SUPPORTED",
            ncertPageRef = "NCERT XI Pg 131"
        ),
        ContentClaimEntity(
            id = "cl_fm_3",
            conceptId = "c_fluid_mosaic_model",
            claimText = "Quasi-fluid nature of lipids enables lateral movement of proteins within the overall bilayer.",
            claimType = "PROCESS",
            priorityLevel = "P1",
            isHighRisk = false,
            evidenceId = "ev_cell_fm_1",
            verificationStatus = "SUPPORTED",
            ncertPageRef = "NCERT XI Pg 132"
        ),
        ContentClaimEntity(
            id = "cl_fm_4",
            conceptId = "c_fluid_mosaic_model",
            claimText = "FRAP (Fluorescence Recovery After Photobleaching) experimentally proves membrane lipid diffusion rates.",
            claimType = "EXPERIMENTAL",
            priorityLevel = "P3",
            isHighRisk = false,
            evidenceId = null,
            verificationStatus = "SUPPORTED",
            ncertPageRef = "Enrichment Context"
        ),

        // Endomembrane System Claims
        ContentClaimEntity(
            id = "cl_endo_1",
            conceptId = "c_endomembrane_system",
            claimText = "The endomembrane system strictly includes ER, Golgi apparatus, Lysosomes, and Vacuoles.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            evidenceId = "ev_cell_endo_1",
            verificationStatus = "SUPPORTED",
            ncertPageRef = "NCERT XI Pg 133"
        ),
        ContentClaimEntity(
            id = "cl_endo_2",
            conceptId = "c_endomembrane_system",
            claimText = "Peroxisomes, Chloroplasts, and Mitochondria are EXCLUDED from the endomembrane system as their functions are not coordinated.",
            claimType = "EXCEPTION",
            priorityLevel = "P0",
            isHighRisk = true,
            evidenceId = "ev_cell_endo_1",
            verificationStatus = "SUPPORTED",
            ncertPageRef = "NCERT XI Pg 133"
        ),

        // Photosynthesis Pigments & Z-Scheme
        ContentClaimEntity(
            id = "cl_photo_1",
            conceptId = "c_photosynthetic_pigments_spectra",
            claimText = "Chlorophyll a is the chief photosynthetic pigment in reaction centers.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = false,
            evidenceId = "ev_photo_pigm_1",
            verificationStatus = "SUPPORTED",
            ncertPageRef = "NCERT XI Pg 210"
        ),
        ContentClaimEntity(
            id = "cl_photo_2",
            conceptId = "c_z_scheme_photophosphorylation",
            claimText = "Water splitting (photolysis) occurs on the inner surface of the thylakoid membrane facing the lumen.",
            claimType = "PROCESS",
            priorityLevel = "P0",
            isHighRisk = true,
            evidenceId = "ev_photo_z_1",
            verificationStatus = "SUPPORTED",
            ncertPageRef = "NCERT XI Pg 212"
        ),
        ContentClaimEntity(
            id = "cl_photo_3",
            conceptId = "c_calvin_c3_cycle",
            claimText = "Synthesis of 1 Glucose molecule in Calvin cycle requires 18 ATP and 12 NADPH (6 turns).",
            claimType = "NUMERICAL",
            priorityLevel = "P0",
            isHighRisk = true,
            evidenceId = "ev_photo_calvin_1",
            verificationStatus = "SUPPORTED",
            ncertPageRef = "NCERT XI Pg 218"
        ),

        // Acellular Entities & Viroids
        ContentClaimEntity(
            id = "cl_bio_1",
            conceptId = "c_viruses_viroids_prions_lichens",
            claimText = "Viroids were discovered by T.O. Diener in 1971 as free RNA lacking a protein capsid with low molecular weight.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = true,
            evidenceId = "ev_bio_virus_1",
            verificationStatus = "SUPPORTED",
            ncertPageRef = "NCERT XI Pg 27"
        ),
        ContentClaimEntity(
            id = "cl_bio_2",
            conceptId = "c_viruses_viroids_prions_lichens",
            claimText = "Lichens are sensitive bioindicators of SO2 air pollution and do not grow in polluted areas.",
            claimType = "FACTUAL",
            priorityLevel = "P1",
            isHighRisk = false,
            evidenceId = "ev_bio_virus_1",
            verificationStatus = "SUPPORTED",
            ncertPageRef = "NCERT XI Pg 27"
        ),

        // Menstrual Cycle & Gametogenesis
        ContentClaimEntity(
            id = "cl_repro_1",
            conceptId = "c_menstrual_cycle_hormones",
            claimText = "Rapid LH surge at Day 14 of a 28-day cycle triggers rupture of Graafian follicle and ovulation.",
            claimType = "PROCESS",
            priorityLevel = "P0",
            isHighRisk = true,
            evidenceId = "ev_repro_menst_1",
            verificationStatus = "SUPPORTED",
            ncertPageRef = "NCERT XII Pg 50"
        ),
        ContentClaimEntity(
            id = "cl_repro_2",
            conceptId = "c_spermatogenesis_vs_oogenesis",
            claimText = "Primary oocytes are formed during fetal life and arrested at diplotene stage of prophase-I until puberty.",
            claimType = "PROCESS",
            priorityLevel = "P0",
            isHighRisk = true,
            evidenceId = "ev_repro_gam_1",
            verificationStatus = "SUPPORTED",
            ncertPageRef = "NCERT XII Pg 48"
        ),

        // Biotechnology
        ContentClaimEntity(
            id = "cl_biotech_1",
            conceptId = "c_restriction_enzymes",
            claimText = "Hind II was the first discovered restriction endonuclease isolating sequence of 6 base pairs.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = true,
            evidenceId = "ev_biotech_re_1",
            verificationStatus = "SUPPORTED",
            ncertPageRef = "NCERT XII Pg 196"
        )
    ) + Batch2QualityData.getBatch2ContentClaims() + BenchmarkChapterQualityData.getBenchmarkContentClaims() + HumanHealthChapterQualityData.getHumanHealthContentClaims()

    fun getHumanAudits(): List<HumanAuditEntity> = listOf(
        HumanAuditEntity(
            id = "ha_cell_fm_1",
            conceptId = "c_fluid_mosaic_model",
            reviewerName = "Dr. S. Sharma (NEET Biology Lead)",
            decision = "APPROVE",
            scientificCorrectnessScore = 25.0,
            sourceAccuracyScore = 20.0,
            neetRelevanceScore = 15.0,
            clarityScore = 15.0,
            pedagogicalScore = 10.0,
            questionCorrectnessScore = 5.0,
            visualCorrectnessScore = 5.0,
            priorityScore = 5.0,
            totalHumanScore = 100.0,
            notes = "Flawless NCERT Class XI page 131 alignment. Ratios (52% protein, 40% lipid) strictly verified against official syllabus.",
            contentVersion = 1
        ),
        HumanAuditEntity(
            id = "ha_photo_z_1",
            conceptId = "c_z_scheme_photophosphorylation",
            reviewerName = "Prof. R. Varma (Photosynthesis SME)",
            decision = "APPROVE",
            scientificCorrectnessScore = 24.5,
            sourceAccuracyScore = 20.0,
            neetRelevanceScore = 15.0,
            clarityScore = 14.5,
            pedagogicalScore = 9.5,
            questionCorrectnessScore = 5.0,
            visualCorrectnessScore = 5.0,
            priorityScore = 5.0,
            totalHumanScore = 98.5,
            notes = "Electron flow stoichiometry and lumen proton accumulation verified. Distinction between cyclic and non-cyclic clear.",
            contentVersion = 1
        ),
        HumanAuditEntity(
            id = "ha_repro_menst_1",
            conceptId = "c_menstrual_cycle_hormones",
            reviewerName = "Dr. M. Kulkarni (Human Physiology SME)",
            decision = "APPROVE",
            scientificCorrectnessScore = 25.0,
            sourceAccuracyScore = 20.0,
            neetRelevanceScore = 15.0,
            clarityScore = 15.0,
            pedagogicalScore = 9.5,
            questionCorrectnessScore = 5.0,
            visualCorrectnessScore = 4.5,
            priorityScore = 5.0,
            totalHumanScore = 99.0,
            notes = "Feedback loops of LH, FSH, Estrogen, Progesterone rigorously mapped to NCERT Class XII Fig 3.9.",
            contentVersion = 1
        ),
        HumanAuditEntity(
            id = "ha_biotech_re_1",
            conceptId = "c_restriction_enzymes",
            reviewerName = "Lead Molecular Genetics Specialist",
            decision = "APPROVE",
            scientificCorrectnessScore = 25.0,
            sourceAccuracyScore = 20.0,
            neetRelevanceScore = 15.0,
            clarityScore = 15.0,
            pedagogicalScore = 10.0,
            questionCorrectnessScore = 5.0,
            visualCorrectnessScore = 5.0,
            priorityScore = 5.0,
            totalHumanScore = 100.0,
            notes = "Palindromic cleavage, sticky ends vs blunt ends verified against NCERT Class XII Chapter 11.",
            contentVersion = 1
        )
    ) + Batch2QualityData.getBatch2HumanAudits() + BenchmarkChapterQualityData.getBenchmarkHumanAudits() + HumanHealthChapterQualityData.getHumanHealthAudits()

    fun getQualityAuditQueue(): List<QualityAuditQueueItemEntity> = listOf(
        QualityAuditQueueItemEntity(
            id = "qitem_1",
            conceptId = "c_fluid_mosaic_model",
            conceptName = "Fluid Mosaic Model & Membrane Dynamics",
            chapterName = "Cell: The Unit of Life",
            priorityReason = "HIGH_RISK_CLAIM",
            urgencyScore = 95,
            status = "COMPLETED",
            sampleType = "HIGH_RISK_50_PCT"
        ),
        QualityAuditQueueItemEntity(
            id = "qitem_2",
            conceptId = "c_calvin_c3_cycle",
            conceptName = "Calvin C3 Cycle & RuBisCO Carboxylation Kinetics",
            chapterName = "Photosynthesis in Higher Plants",
            priorityReason = "P0_MUST_KNOW",
            urgencyScore = 90,
            status = "PENDING",
            sampleType = "P0_20_PCT"
        ),
        QualityAuditQueueItemEntity(
            id = "qitem_3",
            conceptId = "c_viruses_viroids_prions_lichens",
            conceptName = "Acellular Entities: Viruses, Viroids, Prions & Lichens",
            chapterName = "Biological Classification",
            priorityReason = "PYQ_VERIFICATION",
            urgencyScore = 88,
            status = "PENDING",
            sampleType = "PYQ_100_PCT"
        ),
        QualityAuditQueueItemEntity(
            id = "qitem_4",
            conceptId = "c_menstrual_cycle_hormones",
            conceptName = "Menstrual Cycle Phases & Gonadotropin Feedback Loops",
            chapterName = "Human Reproduction",
            priorityReason = "HIGH_RISK_CLAIM",
            urgencyScore = 92,
            status = "COMPLETED",
            sampleType = "HIGH_RISK_50_PCT"
        ),
        QualityAuditQueueItemEntity(
            id = "qitem_5",
            conceptId = "c_c4_hatch_slack_pathway",
            conceptName = "C4 Hatch-Slack Pathway & Kranz Leaf Anatomy",
            chapterName = "Photosynthesis in Higher Plants",
            priorityReason = "RANDOM_SAMPLE",
            urgencyScore = 75,
            status = "PENDING",
            sampleType = "RANDOM_20_PCT"
        )
    )

    fun getContentHealthList(): List<ContentHealthEntity> {
        val pilotConcepts = PilotData.getPilotConcepts()
        return pilotConcepts.map { concept ->
            ContentHealthEntity(
                conceptId = concept.id,
                healthStatus = "HEALTHY",
                sourceScore = 98.5,
                scienceScore = 98.0,
                pedagogyScore = 96.0,
                questionScore = 96.5,
                visualScore = 95.0,
                studentFeedbackScore = 95.0,
                stabilityScore = 100.0,
                confusionIndex = 8.5,
                trustScore = 97.4,
                lastEvaluatedAt = System.currentTimeMillis()
            )
        }
    }

    fun getContentVersions(): List<ContentVersionEntity> {
        val pilotConcepts = PilotData.getPilotConcepts()
        return pilotConcepts.map { concept ->
            ContentVersionEntity(
                id = "ver_${concept.id}_1",
                conceptId = concept.id,
                versionNumber = 1,
                changeSummary = "Tier-1 NCERT Grounded Release (Phase 2A-C Verified)",
                changedBy = "Lead Biology SME Review Board",
                previousVersionId = null,
                explanationStandardSnapshot = "Standard explanation verified for ${concept.name}",
                status = "PUBLISHED"
            )
        }
    }

    fun getQualitySignals(): List<QualitySignalEntity> = listOf(
        QualitySignalEntity(
            id = "sig_1",
            entityType = "CONCEPT",
            entityId = "c_calvin_c3_cycle",
            signalType = "HIGH_WRONG_RATE",
            description = "Higher rate of distractor selection on 18 ATP vs 12 NADPH stoichiometry (NEET Trap).",
            severity = "LOW",
            isResolved = true
        ),
        QualitySignalEntity(
            id = "sig_2",
            entityType = "QUESTION",
            entityId = "q_b1_fm_2",
            signalType = "OPTION_SKEW",
            description = "Students occasionally invert 52% protein and 40% lipid ratio.",
            severity = "MEDIUM",
            isResolved = true
        )
    )
}

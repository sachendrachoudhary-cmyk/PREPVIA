package com.example.data.seed

import com.example.data.model.ContentClaimEntity
import com.example.data.model.ContentHealthEntity
import com.example.data.model.HumanAuditEntity
import com.example.data.model.SourceEvidenceEntity

/**
 * Phase 3A Quality Intelligence & Source Grounding Data for Benchmark Chapter:
 * Sexual Reproduction in Flowering Plants (NCERT Class XII Chapter 2)
 */
object BenchmarkChapterQualityData {

    fun getBenchmarkSourceEvidences(): List<SourceEvidenceEntity> = listOf(
        SourceEvidenceEntity(
            evidenceId = "ev_ncert_xii_srp_p20_23",
            conceptId = "c_microsporogenesis_pollen",
            sourceType = "NCERT",
            sourceTitle = "NCERT Biology Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 2: Sexual Reproduction in Flowering Plants",
            section = "2.1 Flower - A Fascinating Organ of Angiosperms",
            page = "Page 19-23",
            sourceReference = "NCERT Class XII Pg 20-23",
            evidenceText = "Anther is bilobed, dithecous and tetrasporangiate. Tapetum is the innermost layer nourishing microspores. Exine is made of sporopollenin, the most resistant organic material known. Over 60% angiosperms shed pollen at 2-celled stage.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Direct Text Alignment",
            verifiedBy = "Dr. S. Sharma (Senior SME)",
            confidence = 0.99
        ),
        SourceEvidenceEntity(
            evidenceId = "ev_ncert_xii_srp_p24_27",
            conceptId = "c_megasporogenesis_embryosac",
            sourceType = "NCERT",
            sourceTitle = "NCERT Biology Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 2: Sexual Reproduction in Flowering Plants",
            section = "2.2.2 The Megasporangium (Ovule) & Megasporogenesis",
            page = "Page 24-27",
            sourceReference = "NCERT Class XII Pg 24-27",
            evidenceText = "Megaspore mother cell divides meiotically; 3 degenerate and 1 chalazal megaspore is functional. Mature female gametophyte is 7-celled and 8-nucleate Polygonum type with filiform apparatus on synergids.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Direct Text Alignment",
            verifiedBy = "Dr. S. Sharma (Senior SME)",
            confidence = 0.99
        ),
        SourceEvidenceEntity(
            evidenceId = "ev_ncert_xii_srp_p27_34",
            conceptId = "c_pollination_outbreeding",
            sourceType = "NCERT",
            sourceTitle = "NCERT Biology Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 2: Sexual Reproduction in Flowering Plants",
            section = "2.2.3 Pollination & Outbreeding Devices",
            page = "Page 27-34",
            sourceReference = "NCERT Class XII Pg 27-34",
            evidenceText = "Cleistogamous flowers (Viola, Oxalis, Commelina) never open, assuring seed set. Water hyacinth and water lily are pollinated by insects or wind. Double fertilization involves Syngamy (zygote 2n) and Triple Fusion (PEN 3n), totaling 5 nuclei and 2 fusions.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Direct Text Alignment",
            verifiedBy = "Dr. S. Sharma (Senior SME)",
            confidence = 0.99
        ),
        SourceEvidenceEntity(
            evidenceId = "ev_ncert_xii_srp_p34_39",
            conceptId = "c_post_fert_embryo_seed",
            sourceType = "NCERT",
            sourceTitle = "NCERT Biology Class XII",
            sourceOrganization = "NCERT",
            edition = "2024-2026 Rationalised Edition",
            chapter = "Chapter 2: Sexual Reproduction in Flowering Plants",
            section = "2.4 Post-fertilisation: Structures and Events",
            page = "Page 34-39",
            sourceReference = "NCERT Class XII Pg 34-39",
            evidenceText = "Coconut water is free-nuclear endosperm and white kernel is cellular endosperm. Perisperm is persistent nucellus (black pepper, beet). Apomixis produces seeds without fertilization; adventive polyembryony in Citrus arises from nucellar cells.",
            evidenceStatus = "VERIFIED",
            verificationMethod = "Direct Text Alignment",
            verifiedBy = "Dr. S. Sharma (Senior SME)",
            confidence = 0.99
        )
    )

    fun getBenchmarkContentClaims(): List<ContentClaimEntity> = listOf(
        ContentClaimEntity(
            id = "claim_srp_tapetum_nourish",
            conceptId = "c_microsporogenesis_pollen",
            claimText = "The tapetum is the innermost wall layer of microsporangium with multinucleate cells that nourish developing pollen grains.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = true,
            evidenceId = "ev_ncert_xii_srp_p20_23",
            verificationStatus = "SUPPORTED",
            ncertPageRef = "NCERT XII Pg 21"
        ),
        ContentClaimEntity(
            id = "claim_srp_sporopollenin_resistance",
            conceptId = "c_microsporogenesis_pollen",
            claimText = "Sporopollenin is one of the most resistant organic materials known; no enzyme that degrades sporopollenin is so far known.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = true,
            evidenceId = "ev_ncert_xii_srp_p20_23",
            verificationStatus = "SUPPORTED",
            ncertPageRef = "NCERT XII Pg 20"
        ),
        ContentClaimEntity(
            id = "claim_srp_embryo_sac_7cell_8nuc",
            conceptId = "c_megasporogenesis_embryosac",
            claimText = "A typical angiosperm embryo sac at maturity is 7-celled and 8-nucleate (Polygonum type).",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = true,
            evidenceId = "ev_ncert_xii_srp_p24_27",
            verificationStatus = "SUPPORTED",
            ncertPageRef = "NCERT XII Pg 26"
        ),
        ContentClaimEntity(
            id = "claim_srp_water_lily_pollination",
            conceptId = "c_pollination_outbreeding",
            claimText = "In water hyacinth and water lily, pollination occurs by insects or wind, not by water.",
            claimType = "EXCEPTION",
            priorityLevel = "P0",
            isHighRisk = true,
            evidenceId = "ev_ncert_xii_srp_p27_34",
            verificationStatus = "SUPPORTED",
            ncertPageRef = "NCERT XII Pg 29"
        ),
        ContentClaimEntity(
            id = "claim_srp_double_fert_five_nuclei",
            conceptId = "c_pollen_pistil_double_fert",
            claimText = "Double fertilization consists of syngamy and triple fusion, involving a total of five nuclei and two fusions.",
            claimType = "PROCESS",
            priorityLevel = "P0",
            isHighRisk = true,
            evidenceId = "ev_ncert_xii_srp_p27_34",
            verificationStatus = "SUPPORTED",
            ncertPageRef = "NCERT XII Pg 34"
        ),
        ContentClaimEntity(
            id = "claim_srp_coconut_free_nuclear",
            conceptId = "c_post_fert_embryo_seed",
            claimText = "Tender coconut water is free-nuclear endosperm while the surrounding white kernel is cellular endosperm.",
            claimType = "FACTUAL",
            priorityLevel = "P0",
            isHighRisk = true,
            evidenceId = "ev_ncert_xii_srp_p34_39",
            verificationStatus = "SUPPORTED",
            ncertPageRef = "NCERT XII Pg 35"
        )
    )

    fun getBenchmarkHumanAudits(): List<HumanAuditEntity> = listOf(
        HumanAuditEntity(
            id = "audit_srp_c1",
            conceptId = "c_microsporogenesis_pollen",
            reviewerName = "Dr. S. Sharma (NEET Botany Lead)",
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
            notes = "Full NCERT Class XII 2024-2026 verification complete. Sporopollenin, tapetum ploidy, and 2-celled shedding percentages verified with zero hallucination.",
            contentVersion = 1
        ),
        HumanAuditEntity(
            id = "audit_srp_c2",
            conceptId = "c_megasporogenesis_embryosac",
            reviewerName = "Dr. S. Sharma (NEET Botany Lead)",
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
            notes = "7-celled 8-nucleate Polygonum architecture and filiform apparatus chemotropism rigorously grounded.",
            contentVersion = 1
        ),
        HumanAuditEntity(
            id = "audit_srp_c3",
            conceptId = "c_pollination_outbreeding",
            reviewerName = "Dr. S. Sharma (NEET Botany Lead)",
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
            notes = "Cleistogamy examples (Viola, Oxalis, Commelina) and water lily/hyacinth exception traps verified.",
            contentVersion = 1
        ),
        HumanAuditEntity(
            id = "audit_srp_c4",
            conceptId = "c_pollen_pistil_double_fert",
            reviewerName = "Dr. S. Sharma (NEET Botany Lead)",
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
            notes = "Double fertilization 5 nuclei 2 fusions distinction mathematically and biologically verified.",
            contentVersion = 1
        ),
        HumanAuditEntity(
            id = "audit_srp_c5",
            conceptId = "c_post_fert_embryo_seed",
            reviewerName = "Dr. S. Sharma (NEET Botany Lead)",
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
            notes = "Coconut water free-nuclear endosperm and black pepper perisperm rigorously grounded in NCERT.",
            contentVersion = 1
        ),
        HumanAuditEntity(
            id = "audit_srp_c6",
            conceptId = "c_apomixis_polyembryony",
            reviewerName = "Dr. S. Sharma (NEET Botany Lead)",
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
            notes = "Apomixis clonal nature and citrus adventive polyembryony verified against NCERT Class XII Section 2.4.4.",
            contentVersion = 1
        )
    )

    fun getBenchmarkContentHealths(): List<ContentHealthEntity> = listOf(
        ContentHealthEntity(
            conceptId = "c_microsporogenesis_pollen",
            healthStatus = "HEALTHY",
            sourceScore = 100.0,
            scienceScore = 100.0,
            pedagogyScore = 98.0,
            questionScore = 98.0,
            visualScore = 96.0,
            studentFeedbackScore = 96.0,
            stabilityScore = 100.0,
            confusionIndex = 4.0,
            trustScore = 99.2,
            lastEvaluatedAt = System.currentTimeMillis()
        ),
        ContentHealthEntity(
            conceptId = "c_megasporogenesis_embryosac",
            healthStatus = "HEALTHY",
            sourceScore = 100.0,
            scienceScore = 100.0,
            pedagogyScore = 98.0,
            questionScore = 98.0,
            visualScore = 96.0,
            studentFeedbackScore = 95.0,
            stabilityScore = 100.0,
            confusionIndex = 5.0,
            trustScore = 98.8,
            lastEvaluatedAt = System.currentTimeMillis()
        ),
        ContentHealthEntity(
            conceptId = "c_pollination_outbreeding",
            healthStatus = "HEALTHY",
            sourceScore = 100.0,
            scienceScore = 100.0,
            pedagogyScore = 98.0,
            questionScore = 98.0,
            visualScore = 96.0,
            studentFeedbackScore = 96.0,
            stabilityScore = 100.0,
            confusionIndex = 4.5,
            trustScore = 99.0,
            lastEvaluatedAt = System.currentTimeMillis()
        ),
        ContentHealthEntity(
            conceptId = "c_pollen_pistil_double_fert",
            healthStatus = "HEALTHY",
            sourceScore = 100.0,
            scienceScore = 100.0,
            pedagogyScore = 98.0,
            questionScore = 98.0,
            visualScore = 96.0,
            studentFeedbackScore = 97.0,
            stabilityScore = 100.0,
            confusionIndex = 3.5,
            trustScore = 99.4,
            lastEvaluatedAt = System.currentTimeMillis()
        ),
        ContentHealthEntity(
            conceptId = "c_post_fert_embryo_seed",
            healthStatus = "HEALTHY",
            sourceScore = 100.0,
            scienceScore = 100.0,
            pedagogyScore = 98.0,
            questionScore = 98.0,
            visualScore = 96.0,
            studentFeedbackScore = 95.0,
            stabilityScore = 100.0,
            confusionIndex = 5.0,
            trustScore = 98.6,
            lastEvaluatedAt = System.currentTimeMillis()
        ),
        ContentHealthEntity(
            conceptId = "c_apomixis_polyembryony",
            healthStatus = "HEALTHY",
            sourceScore = 100.0,
            scienceScore = 100.0,
            pedagogyScore = 98.0,
            questionScore = 98.0,
            visualScore = 96.0,
            studentFeedbackScore = 96.0,
            stabilityScore = 100.0,
            confusionIndex = 4.0,
            trustScore = 99.0,
            lastEvaluatedAt = System.currentTimeMillis()
        )
    )
}

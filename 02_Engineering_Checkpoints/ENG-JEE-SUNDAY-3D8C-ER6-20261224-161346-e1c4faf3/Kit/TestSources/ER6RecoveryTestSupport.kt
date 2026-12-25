package com.example

import android.content.Context
import android.database.Cursor
import androidx.room.Room
import androidx.room.withTransaction
import androidx.test.core.app.ApplicationProvider
import com.example.data.ace.AceAssessmentSnapshotStore
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.repository.*
import com.example.data.seed.*
import java.security.MessageDigest
import java.util.UUID
import org.junit.Assert.*

/** TEST-SOURCE ONLY. No runtime injection, no real assessment/question writes, no authority. */
internal const val FX = "er6_fixture_"
internal const val NOW = 1_800_000_000_000L
internal const val LEARNER_A = "er6_fixture_learner_a"
internal const val LEARNER_B = "er6_fixture_learner_b"
internal fun hashFields(vararg fields: Any?): String {
    val s = fields.joinToString("") { field ->
        if (field == null) "N;" else field.toString().let { "V" + it.toByteArray(Charsets.UTF_8).size + ":" + it }
    }
    return MessageDigest.getInstance("SHA-256").digest(s.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it.toInt() and 255) }
}
internal data class TargetMeta(val id:String,val provider:String,val subject:String,val exam:String,val type:String,val mode:String,
    val oldChapter:String,val count:Int,val marks:Int,val positive:Int,val negative:Int,val duration:Int,
    val disposition:String,val deficit:Int,val legacy:Boolean,val proposedChapter:String,val special:Boolean,val pyqGap:Int,val holds:Set<String>)
internal val targets = listOf(
    TargetMeta("asmt_adaptive_mastery_recovery", "AssessmentSeedData", "subj_bio", "NEET", "MISTAKE_TEST", "MISTAKE_BASED", "-", 15, 60, 4, 1, 1500, "HOLD_PERSONALIZED_MODE", 0, false, "-", true, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PERSONALIZED_MODE_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
    TargetMeta("asmt_anatomy_core", "AssessmentSeedData", "subj_bio", "NEET", "CHAPTER_TEST", "CURRICULUM", "ch_anatomy_flowering_plants", 15, 60, 4, 1, 1800, "HOLD_INSUFFICIENT_TECHNICAL_POOL", 10, true, "chap_anatomy", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "COUNT_OR_MARKS_MISMATCH", "MAPPING_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
    TargetMeta("asmt_biomolecules_core", "AssessmentSeedData", "subj_bio", "NEET", "CHAPTER_TEST", "CURRICULUM", "ch_biomolecules", 15, 60, 4, 1, 1800, "HOLD_INSUFFICIENT_TECHNICAL_POOL", 10, true, "chap_biomolecules", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "COUNT_OR_MARKS_MISMATCH", "MAPPING_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
    TargetMeta("asmt_biotech_core", "AssessmentSeedData", "subj_bio", "NEET", "CHAPTER_TEST", "CURRICULUM", "ch_biotech_principles", 15, 60, 4, 1, 1800, "TECHNICAL_CAPACITY_ONLY", 0, false, "chap_biotech_principles", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
    TargetMeta("asmt_breathing_core", "AssessmentSeedData", "subj_bio", "NEET", "CHAPTER_TEST", "CURRICULUM", "ch_breathing_exchange", 15, 60, 4, 1, 1800, "HOLD_INSUFFICIENT_TECHNICAL_POOL", 10, true, "chap_breathing", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "COUNT_OR_MARKS_MISMATCH", "MAPPING_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD")),
    TargetMeta("asmt_cell_cycle_core", "AssessmentSeedData", "subj_bio", "NEET", "CHAPTER_TEST", "CURRICULUM", "ch_cell_cycle", 15, 60, 4, 1, 1800, "HOLD_INSUFFICIENT_TECHNICAL_POOL", 10, true, "chap_cell_cycle", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "COUNT_OR_MARKS_MISMATCH", "MAPPING_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
    TargetMeta("asmt_excretion_core", "AssessmentSeedData", "subj_bio", "NEET", "CHAPTER_TEST", "CURRICULUM", "ch_excretory_products", 15, 60, 4, 1, 1800, "HOLD_INSUFFICIENT_TECHNICAL_POOL", 10, true, "chap_excretion", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "COUNT_OR_MARKS_MISMATCH", "MAPPING_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD")),
    TargetMeta("asmt_human_health_core", "AssessmentSeedData", "subj_bio", "NEET", "CHAPTER_TEST", "CURRICULUM", "ch_human_health_disease", 15, 60, 4, 1, 1800, "HOLD_INSUFFICIENT_TECHNICAL_POOL", 6, true, "chap_human_health", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "COUNT_OR_MARKS_MISMATCH", "MAPPING_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
    TargetMeta("asmt_microbes_core", "AssessmentSeedData", "subj_bio", "NEET", "CHAPTER_TEST", "CURRICULUM", "ch_microbes_human_welfare", 15, 60, 4, 1, 1800, "HOLD_INSUFFICIENT_TECHNICAL_POOL", 10, true, "chap_microbes", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "COUNT_OR_MARKS_MISMATCH", "MAPPING_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
    TargetMeta("asmt_neet_biology_grand_simulation", "AssessmentSeedData", "subj_bio", "NEET", "FULL_SYLLABUS_TEST", "MIXED", "-", 45, 180, 4, 1, 2700, "HOLD_FULL_SYLLABUS_COVERAGE", 0, false, "-", true, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "GRAND_COVERAGE_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
    TargetMeta("asmt_plant_kingdom_core", "AssessmentSeedData", "subj_bio", "NEET", "CHAPTER_TEST", "CURRICULUM", "ch_plant_kingdom", 15, 60, 4, 1, 1800, "HOLD_INSUFFICIENT_TECHNICAL_POOL", 10, true, "chap_plant_king", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "COUNT_OR_MARKS_MISMATCH", "MAPPING_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
    TargetMeta("asmt_pyq_special_sprint", "AssessmentSeedData", "subj_bio", "NEET", "PYQ_TEST", "PYQ", "-", 20, 80, 4, 1, 1800, "HOLD_PYQ_PROVENANCE", 0, false, "-", true, 20, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "PYQ_EXACT_AUTHENTICATION_HOLD", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
    TargetMeta("asmt_reproductive_health_core", "AssessmentSeedData", "subj_bio", "NEET", "CHAPTER_TEST", "CURRICULUM", "ch_reproductive_health", 15, 60, 4, 1, 1800, "HOLD_INSUFFICIENT_TECHNICAL_POOL", 10, true, "chap_repro_health", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "COUNT_OR_MARKS_MISMATCH", "MAPPING_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD")),
    TargetMeta("test_chem_atomic_structure_mastery", "ChemistryBatch1SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_atomic_structure", 4, 16, 4, 1, 1200, "TECHNICAL_CAPACITY_ONLY", 0, false, "chap_chem_atomic_structure", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
    TargetMeta("test_chem_basic_concepts_mastery", "ChemistryBatch1SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_basic_concepts", 5, 20, 4, 1, 1200, "TECHNICAL_CAPACITY_ONLY", 0, false, "chap_chem_basic_concepts", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
    TargetMeta("test_chem_batch1_grand_assessment", "ChemistryBatch1SeedData", "subj_chem", "NEET", "SUBJECT_TEST", "CURRICULUM", "-", 20, 80, 4, 1, 2700, "TECHNICAL_CAPACITY_ONLY", 0, false, "-", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
    TargetMeta("test_chem_batch2_grand_assessment", "ChemistryBatch2SeedData", "subj_chem", "NEET", "SUBJECT_TEST", "CURRICULUM", "-", 25, 100, 4, 1, 3000, "HOLD_EXACT_BATCH_CAPACITY", 5, false, "-", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "COUNT_OR_MARKS_MISMATCH", "EXACT_BATCH_SCOPE_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
    TargetMeta("test_chem_chemical_bonding_mastery", "ChemistryBatch1SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_chemical_bonding", 4, 16, 4, 1, 1200, "TECHNICAL_CAPACITY_ONLY", 0, false, "chap_chem_chemical_bonding", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
    TargetMeta("test_chem_class12_batch1_grand_diagnostic", "ChemistryBatch3SeedData", "subj_chem", "NEET", "SUBJECT_TEST", "CURRICULUM", "-", 16, 64, 4, 1, 2700, "TECHNICAL_CAPACITY_ONLY", 0, false, "-", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
    TargetMeta("test_chem_coordination_mastery", "ChemistryBatch3SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_coordination_compounds", 3, 12, 4, 1, 720, "TECHNICAL_CAPACITY_ONLY", 0, false, "chap_chem_coordination_compounds", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD")),
    TargetMeta("test_chem_df_block_mastery", "ChemistryBatch3SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_df_block", 3, 12, 4, 1, 720, "TECHNICAL_CAPACITY_ONLY", 0, false, "chap_chem_df_block", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD")),
    TargetMeta("test_chem_electrochem_mastery", "ChemistryBatch3SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_electrochemistry", 3, 12, 4, 1, 720, "TECHNICAL_CAPACITY_ONLY", 0, false, "chap_chem_electrochemistry", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
    TargetMeta("test_chem_equilibrium_mastery", "ChemistryBatch2SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_equilibrium", 5, 20, 4, 1, 1500, "TECHNICAL_CAPACITY_ONLY", 0, false, "chap_chem_equilibrium", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD")),
    TargetMeta("test_chem_goc_mastery", "ChemistryBatch2SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_organic_basic_principles", 5, 20, 4, 1, 1500, "TECHNICAL_CAPACITY_ONLY", 0, false, "chap_chem_organic_basic_principles", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
    TargetMeta("test_chem_hydrocarbons_mastery", "ChemistryBatch2SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_hydrocarbons", 5, 20, 4, 1, 1500, "TECHNICAL_CAPACITY_ONLY", 0, false, "chap_chem_hydrocarbons", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
    TargetMeta("test_chem_kinetics_mastery", "ChemistryBatch3SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_chemical_kinetics", 3, 12, 4, 1, 720, "TECHNICAL_CAPACITY_ONLY", 0, false, "chap_chem_chemical_kinetics", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD")),
    TargetMeta("test_chem_periodic_table_mastery", "ChemistryBatch1SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_periodic_table", 3, 12, 4, 1, 900, "TECHNICAL_CAPACITY_ONLY", 0, false, "chap_chem_periodic_table", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD")),
    TargetMeta("test_chem_redox_reactions_mastery", "ChemistryBatch2SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_redox_reactions", 5, 20, 4, 1, 1200, "TECHNICAL_CAPACITY_ONLY", 0, false, "chap_chem_redox_reactions", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
    TargetMeta("test_chem_solutions_mastery", "ChemistryBatch3SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_solutions", 4, 16, 4, 1, 900, "TECHNICAL_CAPACITY_ONLY", 0, false, "chap_chem_solutions", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD", "UNRESOLVED_EXCEPTION")),
    TargetMeta("test_chem_states_of_matter_mastery", "ChemistryBatch2SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_states_of_matter", 5, 20, 4, 1, 1200, "HOLD_ROUTE", 0, false, "chap_chem_states_of_matter", true, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "EXAM_ROUTE_HOLD", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD")),
    TargetMeta("test_chem_thermodynamics_mastery", "ChemistryBatch1SeedData", "subj_chem", "NEET", "CHAPTER_TEST", "CURRICULUM", "chap_chem_thermodynamics", 4, 16, 4, 1, 1200, "TECHNICAL_CAPACITY_ONLY", 0, false, "chap_chem_thermodynamics", false, 0, setOf("ACADEMIC_RELEASE_HOLD", "AUTHORITY_MISSING_OR_STALE", "ORIGIN_RIGHTS_HOLD", "PUBLICATION_NOT_AUTHORIZED", "REGRESSION_OR_ISOLATION_HOLD", "TEACHER_APPROVAL_HOLD"))
)
internal data class ProviderRow(val provider:String,val definition:AssessmentDefinitionEntity)
internal fun providerRows(): List<ProviderRow> =
    listOf("AssessmentSeedData" to AssessmentSeedData.getDefaultAssessments(),
        "ChemistryBatch1SeedData" to ChemistryBatch1SeedData.getDefaultAssessments(),
        "ChemistryBatch2SeedData" to ChemistryBatch2SeedData.getDefaultAssessments(),
        "ChemistryBatch3SeedData" to ChemistryBatch3SeedData.getDefaultAssessments())
        .flatMap { (p, ds) -> ds.map { ProviderRow(p,it) } }

internal data class CatalogEntry(val meta:TargetMeta,val stableDefinition:AssessmentDefinitionEntity) {
    val digest: String get() = hashFields("ER6-CATALOG-V1",meta.id,meta.provider,stableDefinition.toString(),meta.holds.sorted())
}
internal fun catalog(rows:List<ProviderRow> = providerRows()):List<CatalogEntry> {
    require(rows.size==31 && rows.map { it.definition.id }.toSet().size==31)
    require(rows.map { it.definition.id }.toSet()==targets.map { it.id }.toSet())
    return rows.map { (provider,d) ->
        val t=targets.single { it.id==d.id }
        // Exact known provider spellings only; not a substring/canonical remap.
        val subject=when(d.subjectId) {"BIOLOGY" -> "subj_bio"; "subj_chem" -> "subj_chem"; else -> error("subject")}
        require(provider==t.provider && subject==t.subject && d.examType==t.exam &&
            d.assessmentType==t.type && d.selectionMode==t.mode && (d.chapterId?:"-")==t.oldChapter &&
            d.questionCount==t.count && d.maximumMarks==t.marks && d.marksPerQuestion==t.positive &&
            d.negativeMarks==t.negative && d.durationSeconds==t.duration && d.isPublished)
        // CreatedAt is the provider's only default clock field; no row inserted.
        CatalogEntry(t,d.copy(createdAt=0L))
    }.sortedBy { it.meta.id }
}
internal fun catalogDigest(rows:List<CatalogEntry>)=hashFields("ER6-CATALOG-V1",rows.map { it.digest })
internal data class Held(val id:String,val reasons:Set<String>,val requested:Int,val deficit:Int,val eligible:Int=0,val credit:Int=0,val activated:Boolean=false)
internal fun realHold(t:TargetMeta,technicalCount:Int,proposedChapter:String=t.oldChapter):Held {
    require(t.id in targets.map { it.id } && t in targets && technicalCount>=0)
    val reasons=t.holds.toMutableSet()
    if(technicalCount<t.count) reasons.add("INSUFFICIENT_POOL")
    if(proposedChapter!=t.oldChapter) reasons.add("UNAUTHORIZED_MAPPING")
    require(reasons.isNotEmpty())
    return Held(t.id,reasons,t.count,t.deficit)
}
internal fun assertHeld(h:Held,t:TargetMeta) {
    assertEquals(t.id,h.id); assertEquals(t.count,h.requested); assertEquals(t.deficit,h.deficit)
    assertEquals(0,h.eligible); assertEquals(0,h.credit); assertFalse(h.activated); assertTrue(h.reasons.containsAll(t.holds))
}
internal data class Choice(val label:String,val text:String,val key:Boolean)
internal data class ItemEvidence(val id:String,val lineage:String,val concept:String,val chapter:String,val subject:String,val exam:String,
    val batch:String,val prompt:String,val options:List<Choice>,val explanation:String,val version:Int=1) {
    val digest:String get()=hashFields("ER6-ITEM-V1",id,lineage,concept,chapter,subject,exam,batch,prompt,explanation,version,
        options.map { hashFields(it.label,it.text,it.key) })
}
internal val requiredDecisions=setOf("ORIGIN","RIGHTS","TEACHER","SCOPE","ACADEMIC_RELEASE","AUTHORIZATION")
internal val requiredGates=(1..9).map { "G%02d".format(it) }.toSet()
internal data class ItemDecision(val itemId:String,val lineage:String,val digest:String,val granted:Set<String>,val reviewer:String)
internal data class Request(val id:String, val exam:String="NEET",val subject:String="CHEMISTRY",val requested:Int=2,
    val positive:Int=4,val negative:Int=1,val duration:Int=600,val mode:String="CURRICULUM",
    val exactChapters:Set<String> = setOf(FX+"chapter"),val exactConcepts:Set<String> = setOf(FX+"concept"),
    val batch:String=FX+"batch",val learner:String=LEARNER_A,val coverage:Set<String> = emptySet(),val revision:Int=1)
internal data class Token(val requestDigest:String,val revision:Int,val validUntil:Long,val revoked:Boolean=false)
internal data class Evidence(val decisions:List<ItemDecision>,val gates:Set<String>,val publicationPermission:Boolean,
    val token:Token,val adaptiveOwner:String?=null,val mastery:Boolean=false,val mistake:Boolean=false,val mixedAuthority:Boolean=false)
internal data class Plan(val request:Request,val items:List<ItemEvidence>,val digest:String)
internal fun requestDigest(r:Request,items:List<ItemEvidence>)=hashFields("ER6-PLAN-V1",r.id,r.exam,r.subject,r.requested,r.positive,r.negative,
    r.duration,r.mode,r.exactChapters.sorted(),r.exactConcepts.sorted(),r.batch,r.learner,r.coverage.sorted(),r.revision,
    items.map { it.digest })
internal fun fixtureItem(i:Int,subject:String="CHEMISTRY",chapter:String=FX+"chapter",concept:String=FX+"concept",
    batch:String=FX+"batch",exam:String="NEET"):ItemEvidence =
    ItemEvidence(FX+"q"+i,FX+"lineage"+i,concept,chapter,subject,exam,batch,"Synthetic prompt "+i,
        listOf(Choice("A","alpha",true),Choice("B","beta",false),Choice("C","gamma",false),Choice("D","delta",false)),
        "Synthetic explanation "+i)
internal fun approvals(r:Request, items:List<ItemEvidence>):Evidence=Evidence(
    items.map { ItemDecision(it.id,it.lineage,it.digest,requiredDecisions,FX+"reviewer") },requiredGates,true,
    Token(requestDigest(r,items),r.revision,NOW+100000L))
internal fun releaseControl(gates:Set<String>,publicationPermission:Boolean)=gates==requiredGates && publicationPermission
internal fun exactRoute(exam:String,subject:String)=exam=="NEET" && subject in setOf("CHEMISTRY","BIOLOGY")
internal fun plan(r:Request,items:List<ItemEvidence>,e:Evidence,now:Long=NOW):Plan {
    require(r.id.startsWith(FX) && r.learner.startsWith(FX) && exactRoute(r.exam,r.subject)) {"fixture/exam scope"}
    require(r.requested>0 && r.positive>0 && r.negative>=0 && r.duration>0 && items.size==r.requested) {"count/marks"}
    require(releaseControl(e.gates,e.publicationPermission)) {"gate"}
    require(e.token.revision==r.revision && !e.token.revoked && e.token.validUntil>now &&
        e.token.requestDigest==requestDigest(r,items)) {"authority"}
    require(items.map { it.id }.distinct().size==items.size && items.map { it.lineage }.distinct().size==items.size) {"lineage"}
    require(r.mode in setOf("CURRICULUM","ADAPTIVE","MISTAKE_BASED","MIXED")) {"mode"}
    if(r.mode in setOf("ADAPTIVE","MISTAKE_BASED")) require(e.adaptiveOwner==r.learner && e.mastery && e.mistake) {"learner evidence"}
    if(r.mode=="MIXED") require(e.mixedAuthority) {"mixed authority"}
    require(items.map { it.chapter }.toSet().containsAll(r.coverage)) {"coverage"}
    require(e.decisions.size==items.size && e.decisions.map { it.itemId }.toSet()==items.map { it.id }.toSet()) {"decision set"}
    for(i in items) {
        require(i.id.startsWith(FX) && i.lineage.startsWith(FX) && i.subject==r.subject && i.exam==r.exam &&
            i.chapter in r.exactChapters && i.concept in r.exactConcepts && i.batch==r.batch) {"exact scope"}
        require(i.prompt.isNotBlank() && i.explanation.isNotBlank() && i.options.size==4 &&
            i.options.map { it.label }.toSet()==setOf("A","B","C","D") &&
            i.options.all { it.text.isNotBlank() } && i.options.map { it.text.trim() }.distinct().size==4 &&
            i.options.count { it.key }==1) { "MCQ" }
        val d=e.decisions.single { it.itemId==i.id }
        require(d.lineage==i.lineage && d.digest==i.digest && d.granted==requiredDecisions && d.reviewer.startsWith(FX)) {"item approval"}
    }
    return Plan(r,items.toList(),requestDigest(r,items))
}
internal data class PyqEvidence(val verified:Boolean,val exam:String?,val edition:String?,val locator:String?,val paperSha:String?,val itemSha:String?,val licence:String?,val exact:Boolean)
internal fun pyqBound(p:PyqEvidence,expectedExam:String,expectedEdition:String,expectedLocator:String,expectedItem:String):Boolean =
    p.verified && p.exam==expectedExam && p.edition==expectedEdition && p.locator==expectedLocator &&
        p.paperSha?.matches(Regex("[0-9a-f]{64}"))==true && p.itemSha==expectedItem &&
        !p.licence.isNullOrBlank() && p.exact

internal suspend fun rejected(message:String?=null,action:suspend ()->Unit) {
    // Do not catch AssertionError or generic Throwable; a failure of assertions cannot become a pass.
    val ex=try {action();null} catch(e:IllegalArgumentException){e} catch(e:IllegalStateException){e}
    assertNotNull("Expected explicit rejection",ex)
    if(message!=null) assertTrue("Unexpected rejection: "+ex?.message,ex?.message?.contains(message)==true)
}
internal fun database()=Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),AppDatabase::class.java)
    .allowMainThreadQueries().build()

internal val auditTables=listOf("courses","subjects","chapters","concepts","questions","question_options","assessment_definitions",
    "assessment_questions","ace_assessment_snapshots","ace_assessment_question_snapshots","ace_assessment_option_snapshots",
    "assessment_sessions","assessment_attempts","assessment_results","sunday_exam_definitions","sunday_exam_participations",
    "er6_fixture_approval_input","er6_fixture_commit_authority")
internal fun tableExists(db:AppDatabase,t:String):Boolean =
    db.openHelper.writableDatabase.query("SELECT name FROM sqlite_master WHERE type='table' AND name=?",arrayOf<Any>(t)).use {it.moveToFirst()}
internal fun rows(db:AppDatabase,table:String):List<String> {
    require(table in auditTables)
    if(!tableExists(db,table)) {
        require(table.startsWith("er6_fixture_")) {"Missing actual Room audit table: "+table}
        return emptyList()
    }
    return db.openHelper.writableDatabase.query("SELECT * FROM "+table).use { c ->
        val result=mutableListOf<String>()
        while(c.moveToNext()) {
            val cells=(0 until c.columnCount).map { i ->
                when(c.getType(i)) {
                    Cursor.FIELD_TYPE_NULL -> null
                    Cursor.FIELD_TYPE_BLOB -> c.getBlob(i).joinToString("") { "%02x".format(it.toInt() and 255) }
                    else -> c.getString(i)
                }
            }
            result.add(hashFields(c.columnNames.toList(),*cells.toTypedArray()))
        }
        result.sorted()
    }
}
internal fun dump(db:AppDatabase)=auditTables.associateWith { rows(db,it) }
internal fun assertHeldAbsent(db:AppDatabase) {
    db.openHelper.writableDatabase.query("SELECT id FROM assessment_definitions").use { c ->
        while(c.moveToNext()) assertFalse(c.getString(0) in targets.map { it.id })
    }
}
internal suspend fun seedQuestions(db:AppDatabase,items:List<ItemEvidence>) {
    require(items.all { it.id.startsWith(FX) && it.concept==FX+"concept" && it.chapter==FX+"chapter" })
    db.courseDao().insertCourse(CourseEntity(FX+"course","Synthetic course"))
    db.subjectDao().insertSubjects(listOf(SubjectEntity(FX+"subject",FX+"course","Synthetic Chemistry")))
    db.chapterDao().insertChapters(listOf(ChapterEntity(FX+"chapter",FX+"subject","Synthetic chapter")))
    db.conceptDao().insertConcept(ConceptEntity(FX+"concept",FX+"chapter","Synthetic concept","synthetic"))
    db.questionDao().insertQuestions(items.map { QuestionEntity(id=it.id,conceptId=it.concept,prompt=it.prompt,
        explanation=it.explanation,status="published",aiProvider="ER6 synthetic",generatedAt=NOW) })
    db.questionOptionDao().insertOptions(items.flatMap { i -> i.options.map { QuestionOptionEntity(i.id+"_"+it.label,i.id,it.label,it.text,it.key) } })
    assertEquals(items.map {it.id}.toSet(), db.questionDao().getEligiblePublishedQuestionsSync().map {it.id}.toSet())
}
internal fun syntheticDefinition(id:String,count:Int=2,subject:String="CHEMISTRY",exam:String="NEET",published:Boolean=false,duration:Int=600):AssessmentDefinitionEntity {
    require(id.startsWith(FX) || (id.startsWith("learner_paper_") && id.endsWith(FX+"paper")))
    return AssessmentDefinitionEntity(id=id,title="Synthetic only",subjectId=subject,examType=exam,
        questionCount=count,maximumMarks=count*4,marksPerQuestion=4,negativeMarks=1,
        durationSeconds=duration,isPublished=published,createdAt=NOW)
}
internal fun links(id:String,items:List<ItemEvidence>,positive:Int=4,negative:Int=1)=items.mapIndexed { idx,i ->
    AssessmentQuestionEntity(id=id+"_link_"+idx,assessmentId=id,questionId=i.id,orderIndex=idx+1,marks=positive,negativeMarks=negative,conceptId=i.concept)
}
internal suspend fun insertPaper(db:AppDatabase,d:AssessmentDefinitionEntity,items:List<ItemEvidence>,freeze:Boolean=true) {
    db.assessmentDao().insertAssessment(d)
    db.assessmentDao().insertAssessmentQuestions(links(d.id,items))
    if(freeze) AceAssessmentSnapshotStore(db).capture(d.id,NOW)
}
internal suspend fun history(db:AppDatabase,id:String,items:List<ItemEvidence>) {
    val d=requireNotNull(db.assessmentDao().getAssessmentById(id))
    val sid=id+"_session"
    db.assessmentDao().insertSession(AssessmentSessionEntity(id=sid,assessmentId=id,studentId=LEARNER_A,
        startedAt=NOW,durationSeconds=d.durationSeconds,expiresAt=NOW+d.durationSeconds*1000L,maximumMarks=d.maximumMarks,createdAt=NOW))
    db.assessmentDao().insertOrUpdateAttempt(AssessmentAttemptEntity(id=sid+"_attempt",sessionId=sid,questionId=items.first().id,
        conceptId=items.first().concept,selectedOptionId=items.first().id+"_A",isCorrect=true,answeredAt=NOW))
    db.assessmentDao().insertResult(AssessmentResultEntity(id=sid+"_result",assessmentId=id,sessionId=sid,studentId=LEARNER_A,
        assessmentTitle=d.title,maximumMarks=d.maximumMarks,evaluatedAt=NOW))
}
internal fun engine(db:AppDatabase):AssessmentEngineService {
    val prerequisite=AdaptivePrerequisiteService(db)
    return AssessmentEngineService(db,AssessmentScoringService(),AssessmentQuestionSelectionService(db),AdaptiveMasteryService(db),
        AdaptiveMistakeDiagnosisService(db,prerequisite),AdaptiveSpacedRepetitionService(db),
        assessmentIdGenerator={FX+"engine_paper"},sessionIdGenerator={FX+"engine_session"})
}
internal fun learnerPaperId(owner:String) = "learner_paper_"+UUID.nameUUIDFromBytes(owner.toByteArray(Charsets.UTF_8))+"_"+FX+"paper"
internal enum class Fault { NONE, LINK_THROW, LINK_IGNORE, SNAPSHOT_THROW, BAD_OPTIONS, AUTH_THROW }
internal enum class Commit { INSERTED, EXACT_NOOP }
internal class FixtureCommit(private val db:AppDatabase) {
    init {
        db.openHelper.writableDatabase.execSQL("CREATE TABLE IF NOT EXISTS er6_fixture_approval_input (assessmentId TEXT NOT NULL, planDigest TEXT NOT NULL, revision INTEGER NOT NULL, owner TEXT NOT NULL, revoked INTEGER NOT NULL, PRIMARY KEY(assessmentId,planDigest))")
        db.openHelper.writableDatabase.execSQL("CREATE TABLE IF NOT EXISTS er6_fixture_commit_authority (assessmentId TEXT PRIMARY KEY NOT NULL, planDigest TEXT NOT NULL, snapshotDigest TEXT NOT NULL, revision INTEGER NOT NULL, owner TEXT NOT NULL)")
    }
    fun grant(p:Plan) {
        require(p.request.id.startsWith(FX))
        db.openHelper.writableDatabase.execSQL("INSERT INTO er6_fixture_approval_input VALUES (?,?,?,?,0)",
            arrayOf<Any>(p.request.id,p.digest,p.request.revision,p.request.learner))
    }
    fun revise(p:Plan) {
        db.openHelper.writableDatabase.execSQL("UPDATE er6_fixture_approval_input SET revision=revision+1 WHERE assessmentId=? AND planDigest=?",arrayOf<Any>(p.request.id,p.digest))
    }
    fun revoke(p:Plan) {
        db.openHelper.writableDatabase.execSQL("UPDATE er6_fixture_approval_input SET revoked=1 WHERE assessmentId=? AND planDigest=?",arrayOf<Any>(p.request.id,p.digest))
    }
    private fun inputMatches(p:Plan):Boolean =
        db.openHelper.writableDatabase.query("SELECT planDigest,revision,owner,revoked FROM er6_fixture_approval_input WHERE assessmentId=? AND planDigest=?",arrayOf<Any>(p.request.id,p.digest)).use { c ->
            c.moveToFirst() && c.getString(0)==p.digest && c.getInt(1)==p.request.revision && c.getString(2)==p.request.learner && c.getInt(3)==0
        }
    private fun authMatches(p:Plan,sha:String):Boolean =
        db.openHelper.writableDatabase.query("SELECT planDigest,snapshotDigest,revision,owner FROM er6_fixture_commit_authority WHERE assessmentId=?",arrayOf<Any>(p.request.id)).use { c ->
            c.moveToFirst() && c.getString(0)==p.digest && c.getString(1)==sha && c.getInt(2)==p.request.revision && c.getString(3)==p.request.learner
        }
    private suspend fun actualItemsMatch(p:Plan) {
        val active=db.questionDao().getEligiblePublishedQuestionsSync().associateBy {it.id}
        for(i in p.items) {
            val q=requireNotNull(active[i.id]) {"question eligibility"}
            require(q.conceptId==i.concept && q.prompt==i.prompt && q.explanation==i.explanation && q.questionType.uppercase()=="MCQ") {"item readback"}
            val actual=db.questionOptionDao().getOptionsForQuestionSync(i.id).map { Choice(it.label,it.text,it.isCorrect) }.sortedBy {it.label}
            require(actual==i.options.sortedBy {it.label}) {"option readback"}
        }
    }
    suspend fun commit(p:Plan,fault:Fault=Fault.NONE):Commit=db.withTransaction {
        val r=p.request
        require(r.id.startsWith(FX) && p.items.all {it.id.startsWith(FX)} && r.id !in targets.map {it.id})
        require(p.digest==requestDigest(r,p.items) && p.items.size==r.requested && p.items.map{it.lineage}.distinct().size==r.requested) {"plan digest"}
        val dao=db.assessmentDao()
        val desired=syntheticDefinition(r.id,r.requested,r.subject,r.exam,false,r.duration).copy(maximumMarks=r.requested*r.positive,marksPerQuestion=r.positive,negativeMarks=r.negative)
        val desiredLinks=links(r.id,p.items,r.positive,r.negative)
        val existing=dao.getAssessmentById(r.id)
        // An existing divergent row is always a conflict, even if today's synthetic input is no longer valid.
        if(existing!=null) {
            require(existing==desired && dao.getQuestionsForAssessment(r.id)==desiredLinks) {"conflict"}
            val snap=requireNotNull(AceAssessmentSnapshotStore(db).read(r.id)) {"conflict missing snapshot"}
            require(authMatches(p,snap.header.sha256) && inputMatches(p)) {"conflict or stale authority"}
            return@withTransaction Commit.EXACT_NOOP
        }
        require(inputMatches(p)) {"stale authority"}
        actualItemsMatch(p)
        dao.insertAssessment(desired)
        val toInsert=if(fault==Fault.LINK_IGNORE) desiredLinks.map {it.copy(id=desiredLinks.first().id)} else desiredLinks
        dao.insertAssessmentQuestions(toInsert)
        if(fault==Fault.LINK_THROW) error("injected link throw")
        require(dao.getQuestionsForAssessment(r.id)==desiredLinks) {"link readback"}
        if(fault==Fault.BAD_OPTIONS) {
            db.openHelper.writableDatabase.execSQL("UPDATE question_options SET text='duplicate' WHERE questionId=?",arrayOf<Any>(p.items.first().id))
        }
        val snap=AceAssessmentSnapshotStore(db).capture(r.id,NOW)
        if(fault==Fault.SNAPSHOT_THROW) error("injected snapshot throw")
        val read=requireNotNull(AceAssessmentSnapshotStore(db).read(r.id))
        require(snap.header==read.header && snap.questions.toSet()==read.questions.toSet() && snap.options.toSet()==read.options.toSet() && read.header.questionCount==r.requested && read.header.maximumMarks==r.requested*r.positive &&
            read.questions.map {it.questionId}==p.items.map {it.id}) {"snapshot readback"}
        db.openHelper.writableDatabase.execSQL("INSERT INTO er6_fixture_commit_authority VALUES (?,?,?,?,?)",
            arrayOf<Any>(r.id,p.digest,read.header.sha256,r.revision,r.learner))
        if(fault==Fault.AUTH_THROW) error("injected authorization throw")
        require(authMatches(p,read.header.sha256)) {"authorization readback"}
        Commit.INSERTED
    }
    suspend fun startAuthorized(p:Plan,learner:String):AssessmentSessionState {
        require(learner==p.request.learner && inputMatches(p)) {"revoked or stale authority"}
        val snap=requireNotNull(AceAssessmentSnapshotStore(db).read(p.request.id)) {"missing snapshot"}
        require(authMatches(p,snap.header.sha256)) {"authorization mismatch"}
        return engine(db).startOrResumeSession(p.request.id,learner,NOW+1000L)
    }
}
internal class HeldAccess(private val db:AppDatabase,private val reserved:Set<String>) {
    private fun guard(id:String){require(id !in reserved) {"held target"}}
    suspend fun list()=db.assessmentDao().getAllPublishedAssessmentsSync().filter {it.id !in reserved}
    suspend fun get(id:String):AssessmentDefinitionEntity? {guard(id);return db.assessmentDao().getAssessmentById(id)}
    suspend fun start(id:String):AssessmentSessionState {guard(id);return engine(db).startOrResumeSession(id,LEARNER_A,NOW)}
    suspend fun create(d:AssessmentDefinitionEntity) {guard(d.id);require(d.id.startsWith(FX));db.assessmentDao().insertAssessment(d)}
    suspend fun deepLink(id:String)=start(id)
}

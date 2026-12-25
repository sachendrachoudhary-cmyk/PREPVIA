package com.example.data.ace

import androidx.room.*

@Entity(tableName="ace_syllabus_versions", primaryKeys=["exam","year","revision"])
data class AceSyllabusVersionEntity(val exam:String,val year:Int,val revision:Int,val authority:String,val sourceUrl:String,val sourceSha:String,val status:String)
@Entity(tableName="ace_syllabus_topics", primaryKeys=["exam","year","revision","topicId"])
data class AceSyllabusTopicEntity(val exam:String,val year:Int,val revision:Int,val topicId:String,val subject:String,val reference:String)
@Entity(tableName="ace_learning_units")
data class AceLearningUnitEntity(@PrimaryKey val unitId:String,val subject:String,val title:String)
@Entity(tableName="ace_concept_units")
data class AceConceptLearningUnitEntity(@PrimaryKey val conceptId:String,val unitId:String)
@Entity(tableName="ace_syllabus_mappings", primaryKeys=["exam","year","revision","unitId"])
data class AceSyllabusMappingEntity(val exam:String,val year:Int,val revision:Int,val unitId:String,val topicId:String,val status:String,val evidenceRef:String)

@Dao
interface AceSyllabusDao {
    @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insertVersion(row:AceSyllabusVersionEntity)
    @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insertTopic(row:AceSyllabusTopicEntity)
    @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insertUnit(row:AceLearningUnitEntity)
    @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insertLink(row:AceConceptLearningUnitEntity)
    @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insertMapping(row:AceSyllabusMappingEntity)
    @Query("SELECT * FROM ace_syllabus_versions WHERE exam=:exam AND year=:year ORDER BY revision DESC LIMIT 1") suspend fun latest(exam:String,year:Int):AceSyllabusVersionEntity?
    @Query("SELECT * FROM ace_syllabus_versions WHERE exam=:exam AND year=:year AND revision=:revision") suspend fun version(exam:String,year:Int,revision:Int):AceSyllabusVersionEntity?
    @Query("SELECT * FROM ace_syllabus_topics WHERE exam=:exam AND year=:year AND revision=:revision AND topicId=:topicId") suspend fun topic(exam:String,year:Int,revision:Int,topicId:String):AceSyllabusTopicEntity?
    @Query("SELECT * FROM ace_learning_units WHERE unitId=:id") suspend fun unit(id:String):AceLearningUnitEntity?
    @Query("SELECT * FROM ace_concept_units WHERE conceptId=:id") suspend fun link(id:String):AceConceptLearningUnitEntity?
    @Query("SELECT * FROM ace_syllabus_mappings WHERE exam=:exam AND year=:year AND revision=:revision AND unitId=:unitId") suspend fun mapping(exam:String,year:Int,revision:Int,unitId:String):AceSyllabusMappingEntity?
    @Query("SELECT * FROM ace_syllabus_topics WHERE exam=:exam AND year=:year AND revision=:revision ORDER BY topicId") suspend fun topics(exam:String,year:Int,revision:Int):List<AceSyllabusTopicEntity>
    @Query("SELECT * FROM ace_learning_units ORDER BY unitId") suspend fun units():List<AceLearningUnitEntity>
    @Query("SELECT * FROM ace_concept_units ORDER BY conceptId") suspend fun links():List<AceConceptLearningUnitEntity>
}

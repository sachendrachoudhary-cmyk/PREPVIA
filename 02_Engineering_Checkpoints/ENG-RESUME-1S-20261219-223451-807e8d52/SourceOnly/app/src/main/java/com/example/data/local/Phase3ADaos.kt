package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.BookmarkEntity
import com.example.data.model.ExamAttemptEntity
import com.example.data.model.ExamDefinitionEntity
import com.example.data.model.ExamQuestionEntity
import com.example.data.model.ExamSessionEntity
import com.example.data.model.RevisionCardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RevisionCardDao {
    @Query("SELECT * FROM revision_cards WHERE conceptId = :conceptId ORDER BY readTimeSeconds ASC")
    fun getRevisionCardsForConcept(conceptId: String): Flow<List<RevisionCardEntity>>

    @Query("SELECT * FROM revision_cards WHERE conceptId = :conceptId ORDER BY readTimeSeconds ASC")
    suspend fun getRevisionCardsForConceptSync(conceptId: String): List<RevisionCardEntity>

    @Query("SELECT * FROM revision_cards WHERE conceptId = :conceptId AND cardType = :cardType LIMIT 1")
    suspend fun getCardByType(conceptId: String, cardType: String): RevisionCardEntity?

    @Query("SELECT * FROM revision_cards")
    fun getAllRevisionCards(): Flow<List<RevisionCardEntity>>

    @Query("SELECT * FROM revision_cards")
    suspend fun getAllRevisionCardsSync(): List<RevisionCardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRevisionCards(cards: List<RevisionCardEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRevisionCard(card: RevisionCardEntity)
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM student_bookmarks WHERE studentId = :studentId ORDER BY bookmarkedAt DESC")
    fun getBookmarksForStudent(studentId: String): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM student_bookmarks WHERE studentId = :studentId ORDER BY bookmarkedAt DESC")
    suspend fun getBookmarksForStudentSync(studentId: String): List<BookmarkEntity>

    @Query("SELECT * FROM student_bookmarks WHERE studentId = :studentId AND itemId = :itemId LIMIT 1")
    suspend fun getBookmarkByItem(studentId: String, itemId: String): BookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM student_bookmarks WHERE studentId = :studentId AND itemId = :itemId")
    suspend fun removeBookmark(studentId: String, itemId: String)

    @Query("DELETE FROM student_bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: String)
}

@Dao
interface ExamDao {
    @Query("SELECT * FROM exam_definitions WHERE isPublished = 1 ORDER BY scheduledStartTime ASC")
    fun getPublishedExams(): Flow<List<ExamDefinitionEntity>>

    @Query("SELECT * FROM exam_definitions WHERE id = :examId LIMIT 1")
    suspend fun getExamById(examId: String): ExamDefinitionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamDefinition(exam: ExamDefinitionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamQuestions(questions: List<ExamQuestionEntity>)

    @Query("SELECT * FROM exam_questions WHERE examId = :examId ORDER BY orderIndex ASC")
    suspend fun getQuestionsForExam(examId: String): List<ExamQuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun createExamSession(session: ExamSessionEntity)

    @Query("SELECT * FROM exam_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getExamSession(sessionId: String): ExamSessionEntity?

    @Query("SELECT * FROM exam_sessions WHERE examId = :examId AND studentId = :studentId ORDER BY startedAt DESC LIMIT 1")
    suspend fun getLatestSessionForExam(examId: String, studentId: String): ExamSessionEntity?

    @Update
    suspend fun updateExamSession(session: ExamSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamAttempt(attempt: ExamAttemptEntity)

    @Query("SELECT * FROM exam_attempts WHERE sessionId = :sessionId")
    suspend fun getAttemptsForSession(sessionId: String): List<ExamAttemptEntity>
}

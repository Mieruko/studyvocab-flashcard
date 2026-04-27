package com.buidung.flashcard.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.buidung.flashcard.data.local.entity.WordEntity

@Dao
interface WordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWord(word: WordEntity)

    @Update
    suspend fun updateWord(word: WordEntity)

    @Delete
    suspend fun deleteWord(word: WordEntity)

    @Query("SELECT * FROM words WHERE status != 'archived' ORDER BY createdAt DESC")
    fun getAllWords(): LiveData<List<WordEntity>>

    @Query("SELECT * FROM words WHERE status = 'active' ORDER BY createdAt DESC")
    fun getActiveWords(): LiveData<List<WordEntity>>

    @Query("SELECT * FROM words WHERE status = 'inbox' ORDER BY createdAt DESC")
    fun getInboxWords(): LiveData<List<WordEntity>>

    @Query("SELECT * FROM words WHERE id = :id LIMIT 1")
    suspend fun getWordById(id: String): WordEntity?

    @Query("""
        SELECT * FROM words 
        WHERE word LIKE '%' || :keyword || '%' 
           OR meaning LIKE '%' || :keyword || '%'
           OR definitionEn LIKE '%' || :keyword || '%'
        ORDER BY createdAt DESC
    """)
    fun searchWords(keyword: String): LiveData<List<WordEntity>>

    @Query("""
        SELECT * FROM words 
        WHERE status = 'active'
        AND (nextReviewAt IS NULL OR nextReviewAt <= :now)
        ORDER BY nextReviewAt ASC, createdAt DESC
    """)
    fun getWordsForReview(now: Long): LiveData<List<WordEntity>>

    @Query("SELECT COUNT(*) FROM words WHERE status != 'archived'")
    fun getTotalWordCount(): LiveData<Int>

    @Query("""
        SELECT COUNT(*) FROM words
        WHERE status = 'active'
        AND (nextReviewAt IS NULL OR nextReviewAt <= :now)
    """)
    fun getReviewTodayCount(now: Long): LiveData<Int>

    @Query("""
    SELECT * FROM words
    WHERE source = 'extension'
    AND status = 'inbox'
    ORDER BY createdAt DESC
""")
    fun getExtensionInboxWords(): LiveData<List<WordEntity>>

    @Query("""
    SELECT COUNT(*) FROM words
    WHERE source = 'extension'
    AND status = 'inbox'
""")
    fun getExtensionInboxCount(): LiveData<Int>

    @Query("""
    SELECT * FROM words
    WHERE LOWER(word) = LOWER(:wordText)
    AND status != 'archived'
    LIMIT 1
""")
    suspend fun findExistingWordByText(wordText: String): WordEntity?
}
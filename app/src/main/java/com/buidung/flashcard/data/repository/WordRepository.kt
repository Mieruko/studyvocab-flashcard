package com.buidung.flashcard.data.repository

import androidx.lifecycle.LiveData
import com.buidung.flashcard.data.local.dao.WordDao
import com.buidung.flashcard.data.local.entity.WordEntity
import com.buidung.flashcard.data.remote.dictionary.DictionaryRepository
import com.buidung.flashcard.data.remote.firebase.FirestoreWordDataSource
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class WordRepository(
    private val wordDao: WordDao,
    private val firestoreWordDataSource: FirestoreWordDataSource = FirestoreWordDataSource(),
    private val dictionaryRepository: DictionaryRepository = DictionaryRepository()
) {

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun getAllWords(): LiveData<List<WordEntity>> {
        return wordDao.getAllWords()
    }

    fun getActiveWords(): LiveData<List<WordEntity>> {
        return wordDao.getActiveWords()
    }

    fun getWordsForReview(): LiveData<List<WordEntity>> {
        return wordDao.getWordsForReview(System.currentTimeMillis())
    }

    fun getInboxWords(): LiveData<List<WordEntity>> {
        return wordDao.getInboxWords()
    }

    fun getExtensionInboxWords(): LiveData<List<WordEntity>> {
        return wordDao.getExtensionInboxWords()
    }

    fun getTotalWordCount(): LiveData<Int> {
        return wordDao.getTotalWordCount()
    }

    fun getReviewTodayCount(now: Long): LiveData<Int> {
        return wordDao.getReviewTodayCount(now)
    }

    fun getExtensionInboxCount(): LiveData<Int> {
        return wordDao.getExtensionInboxCount()
    }

    suspend fun insertWord(word: WordEntity) {
        val currentUser = FirebaseAuth.getInstance().currentUser

        val wordToSave = word.copy(
            userId = currentUser?.uid,
            syncStatus = if (currentUser != null) "pending" else "local",
            updatedAt = System.currentTimeMillis()
        )

        wordDao.insertWord(wordToSave)

        if (currentUser != null) {
            syncWordToFirestoreInBackground(currentUser.uid, wordToSave)
        }
    }

    suspend fun syncExtensionInboxFromFirestore() {
        val currentUser = FirebaseAuth.getInstance().currentUser ?: return

        val cloudWords = firestoreWordDataSource.getExtensionInboxWords(
            uid = currentUser.uid
        )

        cloudWords.forEach { cloudWord ->
            val existingWord = wordDao.findExistingWordByText(cloudWord.word)

            if (existingWord != null && existingWord.id != cloudWord.id) {
                firestoreWordDataSource.markWordAsDuplicated(
                    uid = currentUser.uid,
                    wordId = cloudWord.id,
                    duplicateOf = existingWord.id
                )
            } else {
                wordDao.insertWord(
                    cloudWord.copy(
                        userId = currentUser.uid,
                        syncStatus = "synced"
                    )
                )
            }
        }
    }

    suspend fun approveExtensionWordWithDictionary(word: WordEntity): WordEntity {
        val currentUser = FirebaseAuth.getInstance().currentUser

        val dictionaryData = dictionaryRepository
            .lookup(word.word)
            .getOrNull()

        val finalDefinitionEn = word.definitionEn
            ?: dictionaryData?.definitionEn

        val finalMeaning = word.meaning.ifBlank {
            finalDefinitionEn ?: ""
        }

        if (finalMeaning.isBlank()) {
            throw Exception("Không lấy được nghĩa từ API. Vui lòng nhập nghĩa thủ công.")
        }

        val updatedWord = word.copy(
            userId = currentUser?.uid ?: word.userId,

            meaning = finalMeaning,
            definitionEn = finalDefinitionEn,
            phonetic = word.phonetic ?: dictionaryData?.phonetic,
            audioUrl = word.audioUrl ?: dictionaryData?.audioUrl,
            example = word.example ?: dictionaryData?.example,
            partOfSpeech = word.partOfSpeech ?: dictionaryData?.partOfSpeech,

            status = "active",
            nextReviewAt = null,
            syncStatus = if (currentUser != null) "pending" else "local",
            updatedAt = System.currentTimeMillis()
        )

        wordDao.updateWord(updatedWord)

        if (currentUser != null) {
            firestoreWordDataSource.saveWord(
                uid = currentUser.uid,
                word = updatedWord.copy(syncStatus = "synced")
            )

            wordDao.updateWord(
                updatedWord.copy(
                    syncStatus = "synced",
                    updatedAt = System.currentTimeMillis()
                )
            )
        }

        return updatedWord
    }

    suspend fun updateWord(word: WordEntity) {
        wordDao.updateWord(
            word.copy(updatedAt = System.currentTimeMillis())
        )
    }

    suspend fun deleteWord(word: WordEntity) {
        wordDao.deleteWord(word)
    }

    fun searchWords(keyword: String): LiveData<List<WordEntity>> {
        return wordDao.searchWords(keyword)
    }

    private fun syncWordToFirestoreInBackground(uid: String, word: WordEntity) {
        repositoryScope.launch {
            try {
                firestoreWordDataSource.saveWord(
                    uid = uid,
                    word = word
                )

                wordDao.updateWord(
                    word.copy(
                        syncStatus = "synced",
                        updatedAt = System.currentTimeMillis()
                    )
                )
            } catch (e: Exception) {
                wordDao.updateWord(
                    word.copy(
                        syncStatus = "failed",
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }
}
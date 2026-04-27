package com.buidung.flashcard.ui.wordlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buidung.flashcard.data.local.entity.WordEntity
import com.buidung.flashcard.data.remote.dictionary.DictionaryRepository
import com.buidung.flashcard.data.remote.translate.TranslateRepository
import com.buidung.flashcard.data.repository.WordRepository
import kotlinx.coroutines.launch

class WordListViewModel(
    private val repository: WordRepository
) : ViewModel() {

    private val dictRepo = DictionaryRepository()
    private val translateRepo = TranslateRepository()

    val words = repository.getAllWords()

    fun insertWord(text: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()

            var meaningVi: String? = null
            var definitionEn: String? = null
            var phonetic: String? = null
            var audioUrl: String? = null
            var example: String? = null
            var partOfSpeech: String? = null

            try {
                val dictResult = dictRepo.lookup(text)
                if (dictResult.isSuccess) {
                    val r = dictResult.getOrNull()!!
                    definitionEn = r.definitionEn
                    phonetic = r.phonetic
                    audioUrl = r.audioUrl
                    example = r.example
                    partOfSpeech = r.partOfSpeech

                    val toTranslate = r.definitionEn ?: r.word
                    try {
                        val trans = translateRepo.translate(toTranslate)
                        meaningVi = trans.getOrNull()
                    } catch (e: Exception) {
                        // Translation failed, try translating word itself
                        try {
                            val trans = translateRepo.translate(text)
                            meaningVi = trans.getOrNull()
                        } catch (e2: Exception) {
                            // All translations failed, meaningVi stays null
                        }
                    }
                } else {
                    // fallback: translate the word itself
                    try {
                        val trans = translateRepo.translate(text)
                        meaningVi = trans.getOrNull()
                    } catch (e: Exception) {
                        // Translation failed
                    }
                }
            } catch (e: Exception) {
                // Dictionary lookup failed; proceed without translation
            }

            val autoTag = inferTag(definitionEn ?: meaningVi, text, partOfSpeech)

            val word = WordEntity(
                word = text,
                meaning = meaningVi ?: "",
                definitionEn = definitionEn,
                phonetic = phonetic,
                audioUrl = audioUrl,
                example = example,
                partOfSpeech = partOfSpeech,
                tag = autoTag,
                createdAt = now,
                updatedAt = now
            )

            repository.insertWord(word)
        }
    }

    fun updateWord(word: WordEntity) {
        viewModelScope.launch {
            repository.updateWord(word)
        }
    }

    // Simple rule-based tag inference (POC). Returns null if no tag matched.
    private fun inferTag(definitionEn: String?, wordText: String?, partOfSpeech: String?): String? {
        val text = listOfNotNull(definitionEn, wordText, partOfSpeech).joinToString(" ").lowercase()

        val rules = listOf(
            "deadline" to "Work",
            "work" to "Work",
            "job" to "Work",
            "project" to "Work",
            "office" to "Work",
            "study" to "Study",
            "learn" to "Study",
            "school" to "Study",
            "curious" to "Thinking",
            "think" to "Thinking",
            "knowledge" to "Thinking",
            "goal" to "Goal",
            "achieve" to "Goal",
            "success" to "Goal",
            "friend" to "People",
            "person" to "People",
            "people" to "People",
            "food" to "Life",
            "eat" to "Life",
            "animal" to "Animals",
            "cat" to "Animals",
            "dog" to "Animals",
            "verb" to "Grammar",
            "noun" to "Grammar",
            "adjective" to "Grammar",
            "urgent" to "Urgent",
            "important" to "Important"
        )

        for ((k, v) in rules) {
            if (text.contains(k)) return v
        }

        return null
    }
}
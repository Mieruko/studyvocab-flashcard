package com.buidung.flashcard.ui.addword

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buidung.flashcard.data.local.entity.WordEntity
import com.buidung.flashcard.data.remote.dictionary.DictionaryRepository
import com.buidung.flashcard.data.remote.dictionary.DictionaryResult
import com.buidung.flashcard.data.repository.WordRepository
import com.buidung.flashcard.data.remote.translate.TranslateRepository
import kotlinx.coroutines.launch

class AddWordViewModel(
    private val wordRepository: WordRepository,
    private val dictionaryRepository: DictionaryRepository = DictionaryRepository()
) : ViewModel() {

    private val _dictionaryState = MutableLiveData<DictionaryUiState>()
    val dictionaryState: LiveData<DictionaryUiState> = _dictionaryState
    private val translateRepository: TranslateRepository = TranslateRepository()

    fun autoFill(word: String) {
        val cleanWord = word.trim()

        if (cleanWord.isEmpty()) {
            _dictionaryState.value = DictionaryUiState.Error("Vui lòng nhập từ trước")
            return
        }

        _dictionaryState.value = DictionaryUiState.Loading

        viewModelScope.launch {
            val result = dictionaryRepository.lookup(cleanWord)

            result
                .onSuccess { data ->
                    // try translate definition (or word) to Vietnamese
                    val toTranslate = data.definitionEn ?: data.word
                    var translated: String? = null
                    
                    try {
                        val tr = translateRepository.translate(toTranslate)
                        translated = tr.getOrNull()
                    } catch (e: Exception) {
                        // Translation failed, proceed without it
                    }

                    val enriched = data.copy(meaningVi = translated)

                    _dictionaryState.value = DictionaryUiState.Success(enriched)
                }
                .onFailure { error ->
                    _dictionaryState.value = DictionaryUiState.Error(
                        error.message ?: "Không lấy được dữ liệu từ điển"
                    )
                }
        }
    }

    fun addWord(
        word: String,
        meaning: String,
        definitionEn: String?,
        phonetic: String?,
        audioUrl: String?,
        example: String?,
        partOfSpeech: String?,
        tag: String?,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val cleanWord = word.trim()
        val cleanMeaning = meaning.trim()

        if (cleanWord.isEmpty()) {
            onError("Vui lòng nhập từ vựng")
            return
        }

        if (cleanMeaning.isEmpty()) {
            onError("Vui lòng nhập nghĩa tiếng Việt")
            return
        }

        viewModelScope.launch {
            try {
                val entity = WordEntity(
                    word = cleanWord,
                    meaning = cleanMeaning,
                    definitionEn = definitionEn?.trim()?.ifEmpty { null },
                    phonetic = phonetic?.trim()?.ifEmpty { null },
                    audioUrl = audioUrl?.trim()?.ifEmpty { null },
                    example = example?.trim()?.ifEmpty { null },
                    partOfSpeech = partOfSpeech?.trim()?.ifEmpty { null },
                    tag = tag?.trim()?.ifEmpty { null },
                    source = "manual",
                    status = "active"
                )

                wordRepository.insertWord(entity)

                // Lưu Room xong là cho thoát ngay.
                onSuccess()

            } catch (e: Exception) {
                onError(e.message ?: "Lưu từ thất bại")
            }
        }
    }
}

sealed class DictionaryUiState {
    data object Loading : DictionaryUiState()
    data class Success(val data: DictionaryResult) : DictionaryUiState()
    data class Error(val message: String) : DictionaryUiState()
}
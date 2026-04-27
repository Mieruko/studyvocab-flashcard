package com.buidung.flashcard.ui.inbox

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buidung.flashcard.data.local.entity.WordEntity
import com.buidung.flashcard.data.repository.WordRepository
import kotlinx.coroutines.launch

class ExtensionInboxViewModel(
    private val repository: WordRepository
) : ViewModel() {

    val inboxWords = repository.getExtensionInboxWords()

    fun syncFromCloud(
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.syncExtensionInboxFromFirestore()
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Không thể đồng bộ dữ liệu từ Firestore")
            }
        }
    }

    fun approveWord(
        word: WordEntity,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (word.word.isBlank()) {
            onError("Từ vựng không được để trống")
            return
        }

        viewModelScope.launch {
            try {
                repository.approveExtensionWordWithDictionary(word)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Không thể lưu từ vào flashcard")
            }
        }
    }

    fun updateInboxWord(
        word: WordEntity,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (word.word.isBlank()) {
            onError("Từ vựng không được để trống")
            return
        }

        viewModelScope.launch {
            try {
                repository.updateWord(
                    word.copy(
                        updatedAt = System.currentTimeMillis()
                    )
                )
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Không thể cập nhật từ")
            }
        }
    }

    fun deleteWord(
        word: WordEntity,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.deleteWord(word)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Không thể xóa từ")
            }
        }
    }
}
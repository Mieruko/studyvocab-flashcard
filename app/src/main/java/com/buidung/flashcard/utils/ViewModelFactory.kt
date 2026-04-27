package com.buidung.flashcard.utils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.buidung.flashcard.data.repository.WordRepository
import com.buidung.flashcard.ui.addword.AddWordViewModel
import com.buidung.flashcard.ui.flashcard.FlashcardViewModel
import com.buidung.flashcard.ui.home.HomeViewModel
import com.buidung.flashcard.ui.inbox.ExtensionInboxViewModel
import com.buidung.flashcard.ui.wordlist.WordListViewModel

class ViewModelFactory(
    private val repository: WordRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AddWordViewModel::class.java) -> {
                AddWordViewModel(repository) as T
            }

            modelClass.isAssignableFrom(WordListViewModel::class.java) -> {
                WordListViewModel(repository) as T
            }

            modelClass.isAssignableFrom(FlashcardViewModel::class.java) -> {
                FlashcardViewModel(repository) as T
            }

            modelClass.isAssignableFrom(HomeViewModel::class.java) -> {
                HomeViewModel(repository) as T
            }

            modelClass.isAssignableFrom(ExtensionInboxViewModel::class.java) -> {
                ExtensionInboxViewModel(repository) as T
            }

            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
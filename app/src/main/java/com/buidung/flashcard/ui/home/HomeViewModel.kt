package com.buidung.flashcard.ui.home

import androidx.lifecycle.ViewModel
import com.buidung.flashcard.data.repository.WordRepository

class HomeViewModel(
    repository: WordRepository
) : ViewModel() {

    val totalWords = repository.getTotalWordCount()

    val reviewTodayCount = repository.getReviewTodayCount(
        now = System.currentTimeMillis()
    )

    val extensionInboxCount = repository.getExtensionInboxCount()
}
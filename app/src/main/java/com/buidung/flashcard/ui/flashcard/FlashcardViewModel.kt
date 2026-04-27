package com.buidung.flashcard.ui.flashcard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buidung.flashcard.data.local.entity.WordEntity
import com.buidung.flashcard.data.repository.WordRepository
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class FlashcardViewModel(
    private val repository: WordRepository
) : ViewModel() {

    val reviewWords = repository.getWordsForReview()

    fun scheduleReview(word: WordEntity, days: Int) {
        val now = System.currentTimeMillis()

        // Interval progression: user-visible options -> automatic promotions
        val intervals = listOf(1, 2, 5, 7, 14, 30) // days
        val maxIndex = intervals.lastIndex

        // map stored reviewLevel (1..n) to index in intervals (0-based).
        val currentIndex = when (word.reviewLevel) {
            1 -> 0
            2 -> 1
            3 -> 2
            4 -> 3
            5 -> 4
            6 -> 5
            else -> -1
        }

        val chosenIndex = intervals.indexOf(days).let { if (it >= 0) it else 0 }

        // Promotion rules:
        // - If user chooses a larger interval than current, accept that interval.
        // - If user chooses the same interval as current repeatedly, promote to next interval (e.g. 7 -> 14 -> 30).
        // - If user chooses a smaller interval, set to that smaller level (demote/reset).
        val newIndex = when {
            currentIndex == -1 -> chosenIndex
            chosenIndex > currentIndex -> chosenIndex
            chosenIndex == currentIndex -> (currentIndex + 1).coerceAtMost(maxIndex)
            else -> chosenIndex
        }

        val daysToSchedule = intervals[newIndex]
        val nextReviewTime = now + TimeUnit.DAYS.toMillis(daysToSchedule.toLong())

        val newReviewLevel = newIndex + 1 // store as 1-based level

        val updatedWord = word.copy(
            reviewLevel = newReviewLevel,
            nextReviewAt = nextReviewTime,
            updatedAt = now
        )

        viewModelScope.launch {
            repository.updateWord(updatedWord)
        }
    }
}
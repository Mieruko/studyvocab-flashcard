package com.buidung.flashcard.ui.flashcard

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.buidung.flashcard.R
import com.buidung.flashcard.data.local.database.AppDatabase
import com.buidung.flashcard.data.local.entity.WordEntity
import com.buidung.flashcard.data.repository.WordRepository
import com.buidung.flashcard.utils.ViewModelFactory
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class FlashcardFragment : Fragment(R.layout.fragment_flashcard) {

    private lateinit var viewModel: FlashcardViewModel

    private lateinit var tvProgress: TextView
    private lateinit var progressReview: ProgressBar
    private lateinit var cardFlashcard: MaterialCardView
    private lateinit var tvCardWord: TextView
    private lateinit var tvCardPhonetic: TextView
    private lateinit var tvCardPartOfSpeech: TextView
    private lateinit var tvCardMeaning: TextView
    private lateinit var tvCardExample: TextView
    private lateinit var tvEmptyMessage: TextView

    private lateinit var btnFlipCard: MaterialButton
    private lateinit var btnReview1Day: MaterialButton
    private lateinit var btnReview2Days: MaterialButton
    private lateinit var btnReview5Days: MaterialButton
    private lateinit var btnReview7Days: MaterialButton

    private var reviewWords: List<WordEntity> = emptyList()
    private var currentIndex = 0
    private var sessionTotal = 0
    private var isBackSide = false
    private var isScheduling = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupViewModel()
        bindViews(view)
        setupClicks()
        observeWords()
    }

    private fun setupViewModel() {
        val dao = AppDatabase.getDatabase(requireContext()).wordDao()
        val repository = WordRepository(dao)
        val factory = ViewModelFactory(repository)

        viewModel = ViewModelProvider(this, factory)[FlashcardViewModel::class.java]
    }

    private fun bindViews(view: View) {
        tvProgress = view.findViewById(R.id.tvProgress)
        progressReview = view.findViewById(R.id.progressReview)
        cardFlashcard = view.findViewById(R.id.cardFlashcard)

        tvCardWord = view.findViewById(R.id.tvCardWord)
        tvCardPhonetic = view.findViewById(R.id.tvCardPhonetic)
        tvCardPartOfSpeech = view.findViewById(R.id.tvCardPartOfSpeech)
        tvCardMeaning = view.findViewById(R.id.tvCardMeaning)
        tvCardExample = view.findViewById(R.id.tvCardExample)
        tvEmptyMessage = view.findViewById(R.id.tvEmptyMessage)

        btnFlipCard = view.findViewById(R.id.btnFlipCard)
        btnReview1Day = view.findViewById(R.id.btnReview1Day)
        btnReview2Days = view.findViewById(R.id.btnReview2Days)
        btnReview5Days = view.findViewById(R.id.btnReview5Days)
        btnReview7Days = view.findViewById(R.id.btnReview7Days)
    }

    private fun setupClicks() {
        cardFlashcard.setOnClickListener {
            flipCard()
        }

        btnFlipCard.setOnClickListener {
            flipCard()
        }

        btnReview1Day.setOnClickListener {
            scheduleCurrentWord(1)
        }

        btnReview2Days.setOnClickListener {
            scheduleCurrentWord(2)
        }

        btnReview5Days.setOnClickListener {
            scheduleCurrentWord(5)
        }

        btnReview7Days.setOnClickListener {
            scheduleCurrentWord(7)
        }
    }

    private fun observeWords() {
        viewModel.reviewWords.observe(viewLifecycleOwner) { words ->
            reviewWords = words

            if (sessionTotal == 0) {
                sessionTotal = words.size
            }

            if (currentIndex >= reviewWords.size) {
                currentIndex = 0
            }

            showCurrentWord()
        }
    }

    private fun showCurrentWord() {
        isScheduling = false
        setReviewButtonsEnabled(true)

        if (reviewWords.isEmpty()) {
            showEmptyState()
            return
        }

        showReviewState()

        val currentWord = reviewWords[currentIndex]
        isBackSide = false

        tvCardWord.text = currentWord.word
        tvCardPhonetic.text = currentWord.phonetic ?: ""
        tvCardPartOfSpeech.text = currentWord.partOfSpeech ?: ""
        tvCardMeaning.text = "Tap to reveal meaning"
        tvCardExample.text = ""

        val currentNumber = currentIndex + 1
        val total = reviewWords.size

        tvProgress.text = "$currentNumber / $total"

        val percent = if (total > 0) {
            ((currentNumber - 1).toFloat() / total.toFloat() * 100).toInt()
        } else {
            0
        }

        progressReview.progress = percent
    }

    private fun showEmptyState() {
        tvProgress.text = "0 / 0"
        progressReview.progress = 100

        tvCardWord.text = "Hoàn thành"
        tvCardPhonetic.text = ""
        tvCardPartOfSpeech.text = ""
        tvCardMeaning.text = "Hôm nay chưa có từ nào cần ôn."
        tvCardExample.text = ""

        tvEmptyMessage.text = "Bạn có thể thêm từ mới hoặc quay lại sau."

        setReviewButtonsEnabled(false)
        btnFlipCard.isEnabled = false
        cardFlashcard.isEnabled = false
    }

    private fun showReviewState() {
        tvEmptyMessage.text = ""

        btnFlipCard.isEnabled = true
        cardFlashcard.isEnabled = true
    }

    private fun flipCard() {
        if (reviewWords.isEmpty()) return

        val currentWord = reviewWords[currentIndex]
        isBackSide = !isBackSide

        if (isBackSide) {
            showBackSide(currentWord)
        } else {
            showFrontSide(currentWord)
        }
    }

    private fun showFrontSide(word: WordEntity) {
        tvCardWord.text = word.word
        tvCardPhonetic.text = word.phonetic ?: ""
        tvCardPartOfSpeech.text = word.partOfSpeech ?: ""
        tvCardMeaning.text = "Tap to reveal meaning"
        tvCardExample.text = ""
    }

    private fun showBackSide(word: WordEntity) {
        tvCardWord.text = word.word
        tvCardPhonetic.text = word.phonetic ?: ""
        tvCardPartOfSpeech.text = word.partOfSpeech ?: ""

        val meaningText = buildString {
            append(word.meaning)

            if (!word.definitionEn.isNullOrBlank()) {
                append("\n\n")
                append(word.definitionEn)
            }
        }

        tvCardMeaning.text = meaningText

        tvCardExample.text = if (!word.example.isNullOrBlank()) {
            "Example: ${word.example}"
        } else {
            ""
        }
    }

    private fun scheduleCurrentWord(days: Int) {
        if (reviewWords.isEmpty()) return
        if (isScheduling) return

        isScheduling = true
        setReviewButtonsEnabled(false)

        val currentWord = reviewWords[currentIndex]

        viewModel.scheduleReview(currentWord, days)

        Toast.makeText(
            requireContext(),
            "Sẽ ôn lại sau $days ngày",
            Toast.LENGTH_SHORT
        ).show()

        val mutableWords = reviewWords.toMutableList()
        mutableWords.removeAt(currentIndex)
        reviewWords = mutableWords

        if (currentIndex >= reviewWords.size) {
            currentIndex = 0
        }

        showCurrentWord()
    }

    private fun setReviewButtonsEnabled(enabled: Boolean) {
        btnReview1Day.isEnabled = enabled
        btnReview2Days.isEnabled = enabled
        btnReview5Days.isEnabled = enabled
        btnReview7Days.isEnabled = enabled
    }
}
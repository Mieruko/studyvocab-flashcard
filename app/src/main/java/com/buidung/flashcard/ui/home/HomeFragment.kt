package com.buidung.flashcard.ui.home

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.buidung.flashcard.R
import com.buidung.flashcard.data.local.database.AppDatabase
import com.buidung.flashcard.data.repository.WordRepository
import com.buidung.flashcard.ui.addword.AddWordFragment
import com.buidung.flashcard.ui.flashcard.FlashcardFragment
import com.buidung.flashcard.ui.inbox.ExtensionInboxFragment
import com.buidung.flashcard.ui.wordlist.WordListFragment
import com.buidung.flashcard.utils.ViewModelFactory
import com.google.android.material.button.MaterialButton

class HomeFragment : Fragment(R.layout.fragment_home) {

    private lateinit var viewModel: HomeViewModel

    private lateinit var tvTotalWords: TextView
    private lateinit var tvReviewToday: TextView
    private lateinit var tvStreak: TextView
    private lateinit var tvInboxBadge: TextView
    private lateinit var tvTodayReviewTitle: TextView
    private lateinit var tvTodayInboxTitle: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        setupViewModel()
        bindViews(view)
        observeData()
        setupClicks(view)
    }

    private fun setupViewModel() {
        val dao = AppDatabase.getDatabase(requireContext()).wordDao()
        val repository = WordRepository(dao)
        val factory = ViewModelFactory(repository)

        viewModel = ViewModelProvider(this, factory)[HomeViewModel::class.java]
    }

    private fun bindViews(view: View) {
        tvTotalWords = view.findViewById(R.id.tvTotalWords)
        tvReviewToday = view.findViewById(R.id.tvReviewToday)
        tvStreak = view.findViewById(R.id.tvStreak)
        tvInboxBadge = view.findViewById(R.id.tvInboxBadge)
        tvTodayReviewTitle = view.findViewById(R.id.tvTodayReviewTitle)
        tvTodayInboxTitle = view.findViewById(R.id.tvTodayInboxTitle)

        val prefs = requireContext().getSharedPreferences("study_stats", 0)
        val streak = prefs.getInt("learning_streak", 0)
        tvStreak.text = streak.toString()
    }

    private fun observeData() {
        viewModel.totalWords.observe(viewLifecycleOwner) { count ->
            tvTotalWords.text = count.toString()
        }

        viewModel.reviewTodayCount.observe(viewLifecycleOwner) { count ->
            tvReviewToday.text = count.toString()
            tvTodayReviewTitle.text = "$count words to review"
        }

        viewModel.extensionInboxCount.observe(viewLifecycleOwner) { count ->
            tvInboxBadge.text = count.toString()
            tvInboxBadge.visibility = if (count > 0) View.VISIBLE else View.GONE
            tvTodayInboxTitle.text = "$count new words from extension"
        }
    }

    private fun setupClicks(view: View) {
        val btnStartReview = view.findViewById<MaterialButton>(R.id.btnStartReview)

        val cardAddWord = view.findViewById<View>(R.id.cardAddWord)
        val cardWordList = view.findViewById<View>(R.id.cardWordList)
        val cardFlashcards = view.findViewById<View>(R.id.cardFlashcards)
        val cardInbox = view.findViewById<View>(R.id.cardInbox)

        val cardTodayReview = view.findViewById<View>(R.id.cardTodayReview)
        val cardTodayInbox = view.findViewById<View>(R.id.cardTodayInbox)

        btnStartReview.setOnClickListener {
            openFragment(FlashcardFragment())
        }

        cardAddWord.setOnClickListener {
            openFragment(AddWordFragment())
        }

        cardWordList.setOnClickListener {
            openFragment(WordListFragment())
        }

        cardFlashcards.setOnClickListener {
            openFragment(FlashcardFragment())
        }

        cardInbox.setOnClickListener {
            openFragment(ExtensionInboxFragment())
        }

        cardTodayReview.setOnClickListener {
            openFragment(FlashcardFragment())
        }

        cardTodayInbox.setOnClickListener {
            openFragment(ExtensionInboxFragment())
        }
    }

    private fun openFragment(fragment: Fragment) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.mainContainer, fragment)
            .addToBackStack(null)
            .commit()
    }
}
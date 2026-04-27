package com.buidung.flashcard.ui.addword

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.ViewModelProvider
import com.buidung.flashcard.R
import com.buidung.flashcard.data.local.database.AppDatabase
import com.buidung.flashcard.data.repository.WordRepository
import com.buidung.flashcard.ui.home.HomeFragment
import com.buidung.flashcard.utils.ViewModelFactory
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class AddWordFragment : Fragment(R.layout.fragment_add_word) {

    private lateinit var viewModel: AddWordViewModel

    private lateinit var edtWord: TextInputEditText
    private lateinit var edtMeaning: TextInputEditText
    private lateinit var edtDefinitionEn: TextInputEditText
    private lateinit var edtPhonetic: TextInputEditText
    private lateinit var edtPartOfSpeech: TextInputEditText
    private lateinit var edtExample: TextInputEditText
    private lateinit var edtAudioUrl: TextInputEditText
    private lateinit var edtTag: TextInputEditText

    private lateinit var btnAutoFill: MaterialButton
    private lateinit var btnSaveWord: MaterialButton
    private lateinit var progressDictionary: ProgressBar
    private lateinit var btnUseAutoTranslation: MaterialButton
    private lateinit var tvSuggestedTranslation: android.widget.TextView
    private lateinit var tvSuggestedLabel: android.widget.TextView

    private var isSaving = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupViewModel()
        bindViews(view)
        setupClicks()
        observeDictionary()
    }

    private fun setupViewModel() {
        val dao = AppDatabase.getDatabase(requireContext()).wordDao()
        val repository = WordRepository(dao)
        val factory = ViewModelFactory(repository)

        viewModel = ViewModelProvider(this, factory)[AddWordViewModel::class.java]
    }

    private fun bindViews(view: View) {
        edtWord = view.findViewById(R.id.edtWord)
        edtMeaning = view.findViewById(R.id.edtMeaning)
        edtDefinitionEn = view.findViewById(R.id.edtDefinitionEn)
        edtPhonetic = view.findViewById(R.id.edtPhonetic)
        edtPartOfSpeech = view.findViewById(R.id.edtPartOfSpeech)
        edtExample = view.findViewById(R.id.edtExample)
        edtAudioUrl = view.findViewById(R.id.edtAudioUrl)
        edtTag = view.findViewById(R.id.edtTag)

        btnAutoFill = view.findViewById(R.id.btnAutoFill)
        btnSaveWord = view.findViewById(R.id.btnSaveWord)
        progressDictionary = view.findViewById(R.id.progressDictionary)
        btnUseAutoTranslation = view.findViewById(R.id.btnUseAutoTranslation)
        tvSuggestedTranslation = view.findViewById(R.id.tvSuggestedTranslation)
        tvSuggestedLabel = view.findViewById(R.id.tvSuggestedLabel)
    }

    private fun setupClicks() {
        btnAutoFill.setOnClickListener {
            if (isSaving) return@setOnClickListener
            viewModel.autoFill(edtWord.text.toString())
        }

        btnUseAutoTranslation.setOnClickListener {
            val suggestion = tvSuggestedTranslation.text?.toString()
            if (!suggestion.isNullOrBlank()) {
                edtMeaning.setText(suggestion)
                tvSuggestedTranslation.visibility = View.GONE
                tvSuggestedLabel.visibility = View.GONE
                btnUseAutoTranslation.visibility = View.GONE
            }
        }

        btnSaveWord.setOnClickListener {
            if (isSaving) return@setOnClickListener

            setSavingState(true)

            viewModel.addWord(
                word = edtWord.text.toString(),
                meaning = edtMeaning.text.toString(),
                definitionEn = edtDefinitionEn.text.toString(),
                phonetic = edtPhonetic.text.toString(),
                audioUrl = edtAudioUrl.text.toString(),
                example = edtExample.text.toString(),
                partOfSpeech = edtPartOfSpeech.text.toString(),
                tag = edtTag.text.toString(),
                onSuccess = {
                    if (!isAdded) return@addWord

                    Toast.makeText(
                        requireContext(),
                        "Đã lưu từ",
                        Toast.LENGTH_SHORT
                    ).show()

                    navigateToHome()
                },
                onError = { message ->
                    if (!isAdded) return@addWord

                    setSavingState(false)

                    Toast.makeText(
                        requireContext(),
                        message,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }
    }

    private fun observeDictionary() {
        viewModel.dictionaryState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is DictionaryUiState.Loading -> {
                    progressDictionary.visibility = View.VISIBLE
                    btnAutoFill.isEnabled = false
                }

                is DictionaryUiState.Success -> {
                    progressDictionary.visibility = View.GONE
                    btnAutoFill.isEnabled = true

                    val data = state.data

                        edtWord.setText(data.word)
                        edtDefinitionEn.setText(data.definitionEn ?: "")
                        edtPhonetic.setText(data.phonetic ?: "")
                        edtPartOfSpeech.setText(data.partOfSpeech ?: "")
                        edtExample.setText(data.example ?: "")
                        edtAudioUrl.setText(data.audioUrl ?: "")

                        // show suggested translation but don't overwrite user input
                        if (!data.meaningVi.isNullOrBlank()) {
                            tvSuggestedLabel.visibility = View.VISIBLE
                            tvSuggestedTranslation.visibility = View.VISIBLE
                            tvSuggestedTranslation.text = data.meaningVi
                            btnUseAutoTranslation.visibility = View.VISIBLE
                            btnUseAutoTranslation.isEnabled = true
                        } else {
                            tvSuggestedLabel.visibility = View.GONE
                            tvSuggestedTranslation.visibility = View.GONE
                            btnUseAutoTranslation.visibility = View.GONE
                        }

                    Toast.makeText(
                        requireContext(),
                        "Đã tự điền dữ liệu",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                is DictionaryUiState.Error -> {
                    progressDictionary.visibility = View.GONE
                    btnAutoFill.isEnabled = true

                    Toast.makeText(
                        requireContext(),
                        state.message,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun setSavingState(saving: Boolean) {
        isSaving = saving

        btnSaveWord.isEnabled = !saving
        btnAutoFill.isEnabled = !saving

        btnSaveWord.text = if (saving) {
            "Saving..."
        } else {
            "Save Word"
        }
    }

    private fun navigateToHome() {
        parentFragmentManager.popBackStack(
            null,
            FragmentManager.POP_BACK_STACK_INCLUSIVE
        )

        parentFragmentManager.beginTransaction()
            .replace(R.id.mainContainer, HomeFragment())
            .commit()
    }
}
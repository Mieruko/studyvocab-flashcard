package com.buidung.flashcard.ui.inbox

import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.buidung.flashcard.R
import com.buidung.flashcard.data.local.database.AppDatabase
import com.buidung.flashcard.data.local.entity.WordEntity
import com.buidung.flashcard.data.repository.WordRepository
import com.buidung.flashcard.utils.ViewModelFactory

class ExtensionInboxFragment : Fragment(R.layout.fragment_extension_inbox) {

    private lateinit var viewModel: ExtensionInboxViewModel
    private lateinit var adapter: InboxWordAdapter
    private lateinit var rvInboxWords: RecyclerView
    private lateinit var tvEmptyInbox: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        setupViewModel()
        bindViews(view)
        setupRecyclerView()
        observeData()
        setupToolbar(view)
        syncFromCloud()
    }

    private fun setupViewModel() {
        val dao = AppDatabase.getDatabase(requireContext()).wordDao()
        val repository = WordRepository(dao)
        val factory = ViewModelFactory(repository)

        viewModel = ViewModelProvider(this, factory)[ExtensionInboxViewModel::class.java]
    }

    private fun bindViews(view: View) {
        rvInboxWords = view.findViewById(R.id.rvInboxWords)
        tvEmptyInbox = view.findViewById(R.id.tvEmptyInbox)
    }

    private fun setupRecyclerView() {
        adapter = InboxWordAdapter(
            onReview = { word ->
                showReviewDialog(word)
            },
            onEdit = { word ->
                showEditDialog(word)
            },
            onApprove = { word ->
                approveWord(word)
            },
            onDelete = { word ->
                confirmDelete(word)
            }
        )

        rvInboxWords.layoutManager = LinearLayoutManager(requireContext())
        rvInboxWords.adapter = adapter
    }

    private fun observeData() {
        viewModel.inboxWords.observe(viewLifecycleOwner) { words ->
            adapter.submitList(words)

            val isEmpty = words.isEmpty()
            tvEmptyInbox.visibility = if (isEmpty) View.VISIBLE else View.GONE
            rvInboxWords.visibility = if (isEmpty) View.GONE else View.VISIBLE
        }
    }

    private fun setupToolbar(view: View) {
        val toolbar = view.findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)

        toolbar.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    private fun showReviewDialog(word: WordEntity) {
        val message = buildString {
            append("Word: ${word.word}\n\n")
            append("Meaning VI: ${word.meaning.ifBlank { "Chưa có" }}\n\n")

            if (!word.phonetic.isNullOrBlank()) {
                append("Phonetic: ${word.phonetic}\n\n")
            }

            if (!word.partOfSpeech.isNullOrBlank()) {
                append("Part of speech: ${word.partOfSpeech}\n\n")
            }

            if (!word.definitionEn.isNullOrBlank()) {
                append("Definition EN: ${word.definitionEn}\n\n")
            }

            if (!word.example.isNullOrBlank()) {
                append("Example: ${word.example}\n\n")
            }

            if (!word.sourceTitle.isNullOrBlank()) {
                append("Source title: ${word.sourceTitle}\n\n")
            }

            if (!word.sourceUrl.isNullOrBlank()) {
                append("Source URL: ${word.sourceUrl}")
            }
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Review imported word")
            .setMessage(message)
            .setPositiveButton("Save to Flashcard") { _, _ ->
                approveWord(word)
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showEditDialog(word: WordEntity) {
        val context = requireContext()

        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 24, 32, 8)
        }

        val edtWord = createInput("Word", word.word)
        val edtMeaning = createInput("Meaning Vietnamese", word.meaning)
        val edtDefinition = createInput("Definition English", word.definitionEn ?: "")
        val edtPhonetic = createInput("Phonetic", word.phonetic ?: "")
        val edtPartOfSpeech = createInput("Part of speech", word.partOfSpeech ?: "")
        val edtExample = createInput("Example", word.example ?: "", multiLine = true)
        val edtTag = createInput("Tag", word.tag ?: "")
        val edtSourceTitle = createInput("Source title", word.sourceTitle ?: "")
        val edtSourceUrl = createInput("Source URL", word.sourceUrl ?: "")

        container.addView(edtWord)
        container.addView(edtMeaning)
        container.addView(edtDefinition)
        container.addView(edtPhonetic)
        container.addView(edtPartOfSpeech)
        container.addView(edtExample)
        container.addView(edtTag)
        container.addView(edtSourceTitle)
        container.addView(edtSourceUrl)

        val scrollView = ScrollView(context).apply {
            addView(container)
        }

        AlertDialog.Builder(context)
            .setTitle("Edit imported word")
            .setView(scrollView)
            .setPositiveButton("Save") { _, _ ->
                val updatedWord = word.copy(
                    word = edtWord.text.toString().trim(),
                    meaning = edtMeaning.text.toString().trim(),
                    definitionEn = edtDefinition.text.toString().trim().ifEmpty { null },
                    phonetic = edtPhonetic.text.toString().trim().ifEmpty { null },
                    partOfSpeech = edtPartOfSpeech.text.toString().trim().ifEmpty { null },
                    example = edtExample.text.toString().trim().ifEmpty { null },
                    tag = edtTag.text.toString().trim().ifEmpty { null },
                    sourceTitle = edtSourceTitle.text.toString().trim().ifEmpty { null },
                    sourceUrl = edtSourceUrl.text.toString().trim().ifEmpty { null },
                    updatedAt = System.currentTimeMillis()
                )

                viewModel.updateInboxWord(
                    word = updatedWord,
                    onSuccess = {
                        Toast.makeText(requireContext(), "Đã cập nhật từ", Toast.LENGTH_SHORT).show()
                    },
                    onError = { message ->
                        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                    }
                )
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun createInput(
        hint: String,
        value: String,
        multiLine: Boolean = false
    ): EditText {
        return EditText(requireContext()).apply {
            this.hint = hint
            this.setText(value)
            this.textSize = 14f

            inputType = if (multiLine) {
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            } else {
                InputType.TYPE_CLASS_TEXT
            }

            if (multiLine) {
                minLines = 2
            }
        }
    }

    private fun approveWord(word: WordEntity) {
        viewModel.approveWord(
            word = word,
            onSuccess = {
                Toast.makeText(
                    requireContext(),
                    "Đã lưu vào Flashcard",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onError = { message ->
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                showEditDialog(word)
            }
        )
    }

    private fun confirmDelete(word: WordEntity) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete word?")
            .setMessage("Bạn có chắc muốn xóa từ \"${word.word}\" khỏi Inbox không?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteWord(
                    word = word,
                    onSuccess = {
                        Toast.makeText(requireContext(), "Đã xóa từ", Toast.LENGTH_SHORT).show()
                    },
                    onError = { message ->
                        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                    }
                )
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun syncFromCloud() {
        viewModel.syncFromCloud(
            onSuccess = {
                Toast.makeText(
                    requireContext(),
                    "Đã đồng bộ Extension Inbox",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onError = { message ->
                Toast.makeText(
                    requireContext(),
                    message,
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }
}
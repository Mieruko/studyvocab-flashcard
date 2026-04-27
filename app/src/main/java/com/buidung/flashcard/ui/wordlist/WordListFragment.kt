package com.buidung.flashcard.ui.wordlist

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.buidung.flashcard.R
import com.buidung.flashcard.data.local.database.AppDatabase
import com.buidung.flashcard.data.local.entity.WordEntity
import com.buidung.flashcard.data.repository.WordRepository
import com.buidung.flashcard.utils.ViewModelFactory
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class WordListFragment : Fragment(R.layout.fragment_word_list) {

    private lateinit var viewModel: WordListViewModel
    private lateinit var adapter: WordAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val dao = AppDatabase.getDatabase(requireContext()).wordDao()
        val repository = WordRepository(dao)
        val factory = ViewModelFactory(repository)

        viewModel = ViewModelProvider(this, factory)[WordListViewModel::class.java]

        // adapter with callbacks
        adapter = WordAdapter(
            onEdit = { word -> showEditDialog(word) },
            onClick = { /* future: open detail */ }
        )

        val rvWords = view.findViewById<RecyclerView>(R.id.rvWords)
        rvWords.layoutManager = LinearLayoutManager(requireContext())
        rvWords.adapter = adapter

        // Quick add
        val edtQuickAdd = view.findViewById<TextInputEditText>(R.id.edtQuickAdd)
        val btnQuickAdd = view.findViewById<MaterialButton>(R.id.btnQuickAdd)

        btnQuickAdd.setOnClickListener {
            val text = edtQuickAdd.text?.toString()?.trim()
            if (text.isNullOrBlank()) {
                Toast.makeText(requireContext(), "Please enter a word", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.insertWord(text)
            edtQuickAdd.setText("")
            Toast.makeText(requireContext(), "Added: $text", Toast.LENGTH_SHORT).show()
        }

        viewModel.words.observe(viewLifecycleOwner) { words ->
            adapter.submitList(words)
        }
    }

    private fun showEditDialog(word: WordEntity) {
        val ctx = requireContext()

        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (16 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad)
        }

        val edtWord = EditText(ctx).apply { setText(word.word) }
        val edtMeaning = EditText(ctx).apply { setText(word.meaning) }
        val edtTag = EditText(ctx).apply { setText(word.tag ?: "") }

        container.addView(edtWord)
        container.addView(edtMeaning)
        container.addView(edtTag)

        AlertDialog.Builder(ctx)
            .setTitle("Edit word")
            .setView(container)
            .setPositiveButton("Save") { _, _ ->
                val newWord = edtWord.text.toString().trim()
                val newMeaning = edtMeaning.text.toString().trim()
                val newTag = edtTag.text.toString().trim().ifBlank { null }

                val updated = word.copy(
                    word = newWord,
                    meaning = newMeaning,
                    tag = newTag,
                    updatedAt = System.currentTimeMillis()
                )

                viewModel.updateWord(updated)
                Toast.makeText(requireContext(), "Saved", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
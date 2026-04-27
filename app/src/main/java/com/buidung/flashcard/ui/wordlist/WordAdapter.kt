package com.buidung.flashcard.ui.wordlist

import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.buidung.flashcard.R
import com.buidung.flashcard.data.local.entity.WordEntity
import com.google.android.material.chip.Chip

class WordAdapter(
    private val onEdit: (WordEntity) -> Unit = {},
    private val onDelete: (WordEntity) -> Unit = {},
    private val onClick: (WordEntity) -> Unit = {}
) : ListAdapter<WordEntity, WordAdapter.WordViewHolder>(WordDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_word, parent, false)
        return WordViewHolder(view, onEdit, onDelete, onClick)
    }

    override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class WordViewHolder(
        itemView: View,
        private val onEdit: (WordEntity) -> Unit,
        private val onDelete: (WordEntity) -> Unit,
        private val onClick: (WordEntity) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val tvWord = itemView.findViewById<TextView>(R.id.tvWord)
        private val tvMeaning = itemView.findViewById<TextView>(R.id.tvMeaning)
        private val tvPhonetic = itemView.findViewById<TextView>(R.id.tvPhonetic)
        private val tvNextReview = itemView.findViewById<TextView>(R.id.tvNextReview)
        private val btnEdit = itemView.findViewById<ImageButton>(R.id.btnEditWord)
        private val btnDelete = itemView.findViewById<ImageButton?>(R.id.btnDeleteWord)
        private val tvDefinition = itemView.findViewById<TextView?>(R.id.tvDefinition)
        private val tvExample = itemView.findViewById<TextView?>(R.id.tvExample)
        private val chipTag = itemView.findViewById<Chip?>(R.id.chipTag)
        private val chipStatus = itemView.findViewById<Chip?>(R.id.chipStatus)

        fun bind(word: WordEntity) {
            tvWord.text = word.word
            tvMeaning.text = word.meaning
            tvPhonetic.text = word.phonetic ?: ""
            // Definition
            tvDefinition?.text = word.definitionEn ?: ""
            // Example
            tvExample?.text = word.example ?: ""
            // Tag
            chipTag?.apply {
                text = word.tag ?: "No tag"
                visibility = if (word.tag.isNullOrBlank()) View.GONE else View.VISIBLE
            }
            // Status
            chipStatus?.apply {
                text = when (word.status) {
                    "inbox" -> "Inbox"
                    "active" -> "Active"
                    "learned" -> "Learned"
                    "archived" -> "Archived"
                    else -> word.status
                }
                setChipBackgroundColorResource(
                    when (word.status) {
                        "inbox" -> R.color.accent_orange
                        "active" -> R.color.primary
                        "learned" -> R.color.accent_green
                        "archived" -> R.color.text_muted
                        else -> R.color.text_secondary
                    }
                )
            }
            // Next review
            val nextText = if (word.nextReviewAt == null || word.nextReviewAt == 0L) {
                "Next: not scheduled"
            } else {
                val fmt = DateFormat.getMediumDateFormat(itemView.context)
                val timeFmt = DateFormat.getTimeFormat(itemView.context)
                val date = java.util.Date(word.nextReviewAt)
                "Next: ${fmt.format(date)} ${timeFmt.format(date)}"
            }
            tvNextReview.text = nextText
            // Actions
            itemView.setOnClickListener { onClick(word) }
            btnEdit.setOnClickListener { onEdit(word) }
            btnDelete?.setOnClickListener { onDelete(word) }
        }
    }

    class WordDiffCallback : DiffUtil.ItemCallback<WordEntity>() {
        override fun areItemsTheSame(oldItem: WordEntity, newItem: WordEntity): Boolean {
            return oldItem.id == newItem.id
        }
        override fun areContentsTheSame(oldItem: WordEntity, newItem: WordEntity): Boolean {
            return oldItem == newItem
        }
    }
}
package com.buidung.flashcard.ui.inbox

import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.buidung.flashcard.R
import com.buidung.flashcard.data.local.entity.WordEntity
import com.google.android.material.button.MaterialButton
import java.util.Date

class InboxWordAdapter(
    private val onReview: (WordEntity) -> Unit,
    private val onEdit: (WordEntity) -> Unit,
    private val onApprove: (WordEntity) -> Unit,
    private val onDelete: (WordEntity) -> Unit
) : RecyclerView.Adapter<InboxWordAdapter.InboxWordViewHolder>() {

    private val words = mutableListOf<WordEntity>()

    fun submitList(newWords: List<WordEntity>) {
        words.clear()
        words.addAll(newWords)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InboxWordViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_inbox_word, parent, false)

        return InboxWordViewHolder(
            itemView = view,
            onReview = onReview,
            onEdit = onEdit,
            onApprove = onApprove,
            onDelete = onDelete
        )
    }

    override fun getItemCount(): Int = words.size

    override fun onBindViewHolder(holder: InboxWordViewHolder, position: Int) {
        holder.bind(words[position])
    }

    class InboxWordViewHolder(
        itemView: View,
        private val onReview: (WordEntity) -> Unit,
        private val onEdit: (WordEntity) -> Unit,
        private val onApprove: (WordEntity) -> Unit,
        private val onDelete: (WordEntity) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val tvInboxWord = itemView.findViewById<TextView>(R.id.tvInboxWord)
        private val tvInboxMeaning = itemView.findViewById<TextView>(R.id.tvInboxMeaning)
        private val tvInboxDefinition = itemView.findViewById<TextView>(R.id.tvInboxDefinition)
        private val tvInboxSourceTitle = itemView.findViewById<TextView>(R.id.tvInboxSourceTitle)
        private val tvInboxSourceUrl = itemView.findViewById<TextView>(R.id.tvInboxSourceUrl)
        private val tvInboxTime = itemView.findViewById<TextView>(R.id.tvInboxTime)

        private val btnInboxReview = itemView.findViewById<MaterialButton>(R.id.btnInboxReview)
        private val btnInboxEdit = itemView.findViewById<MaterialButton>(R.id.btnInboxEdit)
        private val btnInboxApprove = itemView.findViewById<MaterialButton>(R.id.btnInboxApprove)
        private val btnInboxDelete = itemView.findViewById<MaterialButton>(R.id.btnInboxDelete)

        fun bind(word: WordEntity) {
            tvInboxWord.text = word.word

            tvInboxMeaning.text = if (word.meaning.isBlank()) {
                "Chưa có nghĩa tiếng Việt"
            } else {
                word.meaning
            }

            tvInboxDefinition.text = word.definitionEn ?: "Chưa có định nghĩa tiếng Anh"
            tvInboxSourceTitle.text = word.sourceTitle ?: "Chrome Extension"
            tvInboxSourceUrl.text = word.sourceUrl ?: "No source URL"

            val date = Date(word.createdAt)
            val dateFmt = DateFormat.getMediumDateFormat(itemView.context)
            val timeFmt = DateFormat.getTimeFormat(itemView.context)
            tvInboxTime.text = "Imported: ${dateFmt.format(date)} ${timeFmt.format(date)}"

            btnInboxReview.setOnClickListener { onReview(word) }
            btnInboxEdit.setOnClickListener { onEdit(word) }
            btnInboxApprove.setOnClickListener { onApprove(word) }
            btnInboxDelete.setOnClickListener { onDelete(word) }
        }
    }
}
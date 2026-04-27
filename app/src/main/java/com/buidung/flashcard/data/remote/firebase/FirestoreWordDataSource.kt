package com.buidung.flashcard.data.remote.firebase

import com.buidung.flashcard.data.local.entity.WordEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirestoreWordDataSource {

    private val firestore = FirebaseFirestore.getInstance()

    suspend fun saveWord(uid: String, word: WordEntity) {
        val data = hashMapOf(
            "id" to word.id,
            "userId" to uid,

            "word" to word.word,
            "meaning" to word.meaning,

            "definitionEn" to word.definitionEn,
            "phonetic" to word.phonetic,
            "audioUrl" to word.audioUrl,
            "example" to word.example,
            "partOfSpeech" to word.partOfSpeech,
            "tag" to word.tag,

            "source" to word.source,
            "sourceUrl" to word.sourceUrl,
            "sourceTitle" to word.sourceTitle,

            "status" to word.status,
            "reviewLevel" to word.reviewLevel,
            "nextReviewAt" to word.nextReviewAt,

            "syncStatus" to word.syncStatus,

            "createdAt" to word.createdAt,
            "updatedAt" to word.updatedAt
        )

        firestore
            .collection("users")
            .document(uid)
            .collection("words")
            .document(word.id)
            .set(data)
            .await()
    }

    suspend fun getExtensionInboxWords(uid: String): List<WordEntity> {
        val snapshot = firestore
            .collection("users")
            .document(uid)
            .collection("words")
            .whereEqualTo("source", "extension")
            .whereEqualTo("status", "inbox")
            .get()
            .await()

        return snapshot.documents.mapNotNull { doc ->
            val wordText = doc.getString("word") ?: return@mapNotNull null

            WordEntity(
                id = doc.getString("id") ?: doc.id,
                userId = doc.getString("userId") ?: uid,

                word = wordText,
                meaning = doc.getString("meaning") ?: "",

                definitionEn = doc.getString("definitionEn"),
                phonetic = doc.getString("phonetic"),
                audioUrl = doc.getString("audioUrl"),
                example = doc.getString("example"),
                partOfSpeech = doc.getString("partOfSpeech"),
                tag = doc.getString("tag"),

                source = doc.getString("source") ?: "extension",
                sourceUrl = doc.getString("sourceUrl"),
                sourceTitle = doc.getString("sourceTitle"),

                status = doc.getString("status") ?: "inbox",
                reviewLevel = doc.getLong("reviewLevel")?.toInt() ?: 0,
                nextReviewAt = doc.getLong("nextReviewAt"),

                syncStatus = doc.getString("syncStatus") ?: "synced",

                createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                updatedAt = doc.getLong("updatedAt") ?: System.currentTimeMillis()
            )
        }
    }

    suspend fun markWordAsDuplicated(
        uid: String,
        wordId: String,
        duplicateOf: String
    ) {
        firestore
            .collection("users")
            .document(uid)
            .collection("words")
            .document(wordId)
            .update(
                mapOf(
                    "status" to "duplicated",
                    "duplicateOf" to duplicateOf,
                    "updatedAt" to System.currentTimeMillis()
                )
            )
            .await()
    }
}
package com.buidung.flashcard.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val userId: String? = null,

    val word: String,
    val meaning: String,

    val definitionEn: String? = null,
    val phonetic: String? = null,
    val audioUrl: String? = null,
    val example: String? = null,
    val partOfSpeech: String? = null,
    val tag: String? = null,

    val source: String = "manual",

    val sourceUrl: String? = null,
    val sourceTitle: String? = null,

    val status: String = "active",

    val reviewLevel: Int = 0,

    val nextReviewAt: Long? = null,

    val syncStatus: String = "local",

    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
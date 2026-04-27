package com.buidung.flashcard.data.remote.dictionary

data class DictionaryEntryDto(
    val word: String?,
    val phonetic: String?,
    val phonetics: List<PhoneticDto>?,
    val meanings: List<MeaningDto>?
)

data class PhoneticDto(
    val text: String?,
    val audio: String?
)

data class MeaningDto(
    val partOfSpeech: String?,
    val definitions: List<DefinitionDto>?
)

data class DefinitionDto(
    val definition: String?,
    val example: String?
)

data class DictionaryResult(
    val word: String,
    val definitionEn: String?,
    val phonetic: String?,
    val audioUrl: String?,
    val example: String?,
    val partOfSpeech: String?,
    val meaningVi: String? = null
)
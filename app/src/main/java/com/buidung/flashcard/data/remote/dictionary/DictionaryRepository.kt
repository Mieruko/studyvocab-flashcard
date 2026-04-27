package com.buidung.flashcard.data.remote.dictionary

class DictionaryRepository(
    private val api: DictionaryApiService = DictionaryClient.api
) {

    suspend fun lookup(word: String): Result<DictionaryResult> {
        return try {
            val cleanWord = word.trim()

            if (cleanWord.isEmpty()) {
                return Result.failure(Exception("Vui lòng nhập từ cần tra"))
            }

            val response = api.getWordInfo(cleanWord)

            if (!response.isSuccessful) {
                return Result.failure(Exception("Không tìm thấy từ này trong từ điển"))
            }

            val entry = response.body()?.firstOrNull()
                ?: return Result.failure(Exception("Không có dữ liệu từ điển"))

            val firstMeaning = entry.meanings?.firstOrNull()
            val firstDefinition = firstMeaning?.definitions?.firstOrNull()

            val phoneticText = entry.phonetics
                ?.firstOrNull { !it.text.isNullOrBlank() }
                ?.text
                ?: entry.phonetic

            val audio = entry.phonetics
                ?.firstOrNull { !it.audio.isNullOrBlank() }
                ?.audio

            val result = DictionaryResult(
                word = entry.word ?: cleanWord,
                definitionEn = firstDefinition?.definition,
                phonetic = phoneticText,
                audioUrl = audio,
                example = firstDefinition?.example,
                partOfSpeech = firstMeaning?.partOfSpeech
            )

            Result.success(result)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
package com.buidung.flashcard.data.remote.translate

import com.buidung.flashcard.BuildConfig

class TranslateRepository(
    private val api: TranslateApiService = TranslateClient.api
) {

    suspend fun translate(
        text: String,
        source: String = "en",
        target: String = "vi",
        alternatives: Int? = null,
        apiKey: String? = null
    ): Result<String> {
        return try {
            val keyToUse = apiKey?.takeIf { it.isNotBlank() }
                ?: BuildConfig.LIBRETRANSLATE_API_KEY.takeIf { it.isNotBlank() }

            val req = TranslateRequest(
                q = text,
                source = source,
                target = target,
                format = "text",
                alternatives = alternatives,
                api_key = keyToUse
            )

            val response = api.translate(req)
            if (!response.isSuccessful) return Result.failure(Exception("Translate failed: ${response.code()}"))

            val body = response.body() ?: return Result.failure(Exception("Empty translate response"))
            Result.success(body.translatedText)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

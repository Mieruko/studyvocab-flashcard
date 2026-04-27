package com.buidung.flashcard.data.remote.translate

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

data class TranslateRequest(
    val q: String,
    val source: String = "en",
    val target: String = "vi",
    val format: String = "text",
    val alternatives: Int? = null,
    val api_key: String? = null
)

data class TranslateResponse(
    val translatedText: String
)

interface TranslateApiService {
    @Headers("Content-Type: application/json")
    @POST("translate")
    suspend fun translate(@Body request: TranslateRequest): Response<TranslateResponse>
}

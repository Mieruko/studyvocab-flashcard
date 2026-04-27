package com.buidung.flashcard.data.remote.translate

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object TranslateClient {

    // Use libretranslate.com public instance by default (subject to rate limits / API key policies)
    private const val BASE_URL = "https://libretranslate.com/"

    val api: TranslateApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TranslateApiService::class.java)
    }
}

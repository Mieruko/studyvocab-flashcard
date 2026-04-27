package com.buidung.flashcard.data.remote.dictionary

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object DictionaryClient {

    private const val BASE_URL = "https://api.dictionaryapi.dev/"

    val api: DictionaryApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DictionaryApiService::class.java)
    }
}
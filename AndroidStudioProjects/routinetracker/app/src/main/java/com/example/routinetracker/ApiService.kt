package com.example.routinetracker

import retrofit2.http.GET

interface ApiService {

    @GET("api/random")
    suspend fun getQuote(): List<QuoteResponse>
}